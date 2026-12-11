/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

package tech.qiantong.qdata.quality.service.quality.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.httpClient.HttpTaskLogger;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityLogSaveReqVO;
import tech.qiantong.qdata.quality.controller.qa.vo.DppQualityTaskRespVO;
import tech.qiantong.qdata.quality.controller.quality.vo.CheckErrorDataReqDTO;
import tech.qiantong.qdata.quality.controller.quality.vo.QualityRuleQueryReqDTO;
import tech.qiantong.qdata.quality.controller.quality.vo.ValidationSqlResult;
import tech.qiantong.qdata.quality.dal.dataobject.datasource.DaDatasourceDO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppEvaluateLogDO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppQualityLogDO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppQualityTaskEvaluateDO;
import tech.qiantong.qdata.quality.dal.dataobject.qa.DppQualityTaskObjDO;
import tech.qiantong.qdata.quality.dal.dataobject.quality.CheckErrorData;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityCheckResult;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityRuleEntity;
import tech.qiantong.qdata.quality.repository.CheckErrorDataRepository;
import tech.qiantong.qdata.quality.service.datasource.IDaDatasourceQualityService;
import tech.qiantong.qdata.quality.service.qa.*;
import tech.qiantong.qdata.quality.service.quality.QualityTaskExecutorService;
import tech.qiantong.qdata.quality.utils.quality.QualitySqlGenerateFactory;
import tech.qiantong.qdata.quality.utils.quality.QualitySqlGenerator;
import tech.qiantong.qdata.quality.utils.quality.QualitySelectSql;
import tech.qiantong.qdata.quality.utils.quality.enums.CharacterValidationGenerator;
import tech.qiantong.qdata.redis.service.IRedisService;

import java.sql.Timestamp;
import java.util.*;

import javax.annotation.Resource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class QualityTaskExecutorServiceImpl implements QualityTaskExecutorService {

//    @Autowired
//    private QualityRuleService qualityRuleService;

    @Autowired
    private QualitySqlGenerateFactory qualitySqlGenerateFactory;

    @Autowired(required = false)
    @Lazy
    private MongoTemplate mongoTemplate;

    @Autowired
    private DataSourceFactory dataSourceFactory;

    @Autowired
    private CheckErrorDataRepository checkErrorDataRepository;

    @Autowired
    private IDppQualityTaskService iDppQualityTaskService;

    @Autowired
    private IDppQualityTaskObjService iDppQualityTaskObjService;

    @Autowired
    private IDppQualityTaskEvaluateService iDppQualityTaskEvaluateService;

    @Autowired
    private IDppQualityLogService iDppQualityLogService;

    @Autowired
    private IDppEvaluateLogService iDppEvaluateLogService;

    @Resource
    @Lazy
    private IDaDatasourceQualityService iDaDatasourceQualityService;

    @Autowired
    @Qualifier("threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor qualityTaskExecutor;

    @Autowired
    private IRedisService redisService;
    // Local file path prefix
    private static String prefixUrl;

    @Value("${file.job.log.qualitytask_prefix_url}")
    private void setPrefixUrl(String prefixUrl) {
        this.prefixUrl = prefixUrl;
    }


    @Override
    public void executeTask(String taskId) {
        String key = "executeQualityTask-" + taskId;
        String status = redisService.get(key);
        if (StringUtils.isEmpty(status) && StringUtils.equals("1", status)) {
            throw new ServiceException("quality.error.task.running", "Previous task is still running, please try again later");
        }
        redisService.set(key, "1", 1200);

        qualityTaskExecutor.submit(() -> executeQualityTask(taskId,key));
    }

    public void executeQualityTask(String taskId,String key) {

        // Create a TaskLogger instance and specify the folder and file name where the log file is stored.
        String tmpFilePath = "taskLog-" + IdUtil.simpleUUID() + ".txt";
        HttpTaskLogger logger = new HttpTaskLogger(prefixUrl, tmpFilePath);
        logger.log(MessageUtils.messageEn("quality.log.task.start"));

        //1. Query basic information of the task
        DppQualityTaskRespVO dppQualityTaskById = iDppQualityTaskService.getDppQualityTaskById(JSONUtils.convertToLong(taskId));
        if(dppQualityTaskById == null){
            logger.log(MessageUtils.messageEn("quality.log.task.query.empty"));
            logger.log(MessageUtils.messageEn("quality.log.task.end"));
            // After the task is completed, close the logger and release resources
            logger.close();
            redisService.set(key, "3", 300);
            return;
        }

        logger.log(MessageUtils.messageEn("quality.log.task.info", dppQualityTaskById.toString()));
        //2. Generate this batch number
        String batch = DateUtil.format(new Date(), "yyyyMMddHHmmss");
        logger.log(MessageUtils.messageEn("quality.log.batch.generate", batch));

        //Get file address path
        String filePath = logger.getFilePath();
        //Create a log for this task. Create the log first and then execute it.
        DppQualityLogSaveReqVO dppQualityLogSaveReqVO = new DppQualityLogSaveReqVO(dppQualityTaskById);
        dppQualityLogSaveReqVO.setPath(filePath);
        Long taskLogId = iDppQualityLogService.createDppQualityLog(dppQualityLogSaveReqVO);
        logger.log(MessageUtils.messageEn("quality.log.log.created", taskLogId));

        // 3. Query the list of data sources required for this task
        logger.log(MessageUtils.messageEn("quality.log.datasource.list.start"));
        List<DppQualityTaskObjDO> qualityTaskObjDOList = iDppQualityTaskObjService.getDppQualityTaskObjList(taskId);
        if (CollectionUtils.isEmpty(qualityTaskObjDOList)) {
            logger.log(MessageUtils.messageEn("quality.log.datasource.list.empty"));
            logger.log(MessageUtils.messageEn("quality.log.task.end"));
            updateQualityLog(taskLogId,"1");
            // After the task is completed, close the logger and release resources
            logger.close();
            redisService.set(key, "3", 300);
            return;
        }
        logger.log(MessageUtils.messageEn("quality.log.datasource.list.count", qualityTaskObjDOList.size()));

        logger.log(MessageUtils.messageEn("quality.log.group.start"));
        //4. Group according to data source ID, no need to repeatedly create data source links
        Map<Long, List<Long>> groupIdsByDatasourceId = groupIdsByDatasourceId(qualityTaskObjDOList);
        logger.log(MessageUtils.messageEn("quality.log.group.end", groupIdsByDatasourceId.size()));
        Map<Long, DppQualityTaskObjDO> objectsById = qualityTaskObjDOList.stream()
                .collect(Collectors.toMap(DppQualityTaskObjDO::getId, object -> object));
        boolean ruleFailed = false;
        for (Map.Entry<Long, List<Long>> entry : groupIdsByDatasourceId.entrySet()) {
            Long datasourceId = entry.getKey();          // I.e. daDatasourceById
            List<Long> idList = entry.getValue();        // id collection

            logger.log(MessageUtils.messageEn("quality.log.datasource.connecting"));
            //5. Obtain basic information about data sources
            DaDatasourceDO daDatasourceById = iDaDatasourceQualityService.getDaDatasourceById(datasourceId);
            if (daDatasourceById == null){
                logger.log(MessageUtils.messageEn("quality.log.datasource.fetch.fail", datasourceId));
                logger.log(MessageUtils.messageEn("quality.log.rule.skip.by.datasource", datasourceId));
                continue;
            }
            logger.log(MessageUtils.messageEn("quality.log.datasource.fetch.success", daDatasourceById.getDatasourceName(), daDatasourceById.getId()));
            //6. Test whether the data source is normal. If not, end and proceed to the next step.
            DbQueryProperty dbQueryProperty = new DbQueryProperty(
                    daDatasourceById.getDatasourceType(),
                    daDatasourceById.getIp(),
                    daDatasourceById.getPort(),
                    daDatasourceById.getDatasourceConfig()
            );
            DbQuery dbQuery;
            try {
                dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
                if (!dbQuery.valid()) {
                    logger.log(MessageUtils.messageEn("quality.log.datasource.connection.fail"));
                    logger.log(MessageUtils.messageEn("quality.log.rule.skip.by.name", daDatasourceById.getDatasourceName(), daDatasourceById.getId()));
                    continue;
                }
            }catch (Exception e){
                logger.log(MessageUtils.messageEn("quality.log.datasource.connection.error", e.getMessage()));
                logger.log(MessageUtils.messageEn("quality.log.datasource.connection.error.skip"));
                logger.log(MessageUtils.messageEn("quality.log.rule.skip.by.name", daDatasourceById.getDatasourceName(), daDatasourceById.getId()));
                continue;
            }
            logger.log(MessageUtils.messageEn("quality.log.datasource.connection.success"));

            logger.log(MessageUtils.messageEn("quality.log.rules.fetch"));
            //7. Retrieve rules from the data source for rule query
            List<DppQualityTaskEvaluateDO> dppQualityTaskEvaluateList = iDppQualityTaskEvaluateService.getDppQualityTaskEvaluateList(idList);

            logger.log(MessageUtils.messageEn("quality.log.rules.process"));
            //Round robin rules
            for (DppQualityTaskEvaluateDO dppQualityTaskEvaluateDO : dppQualityTaskEvaluateList) {
                //8. Encapsulation rule retrieval method
                QualityRuleEntity qualityRuleEntity = new QualityRuleEntity(dppQualityTaskEvaluateDO);
                logger.log(MessageUtils.messageEn("quality.log.rule.prepare"));
                qualityRuleEntity.setTaskLogId(taskLogId);
                DppQualityTaskObjDO object = objectsById.get(dppQualityTaskEvaluateDO.getObjId());
                if (object == null || !datasourceId.equals(object.getDatasourceId())
                        || !Objects.equals(object.getTaskId(), dppQualityTaskEvaluateDO.getTaskId())
                        || StringUtils.isBlank(object.getTableName())) {
                    logger.log(MessageUtils.messageEn("quality.log.rule.columns.fail"));
                    ruleFailed = true;
                    continue;
                }
                qualityRuleEntity.setTableName(object.getTableName());
                qualityRuleEntity.setDaDatasourceById(daDatasourceById);
                logger.log(MessageUtils.messageEn("quality.log.rule.ready"));
                try {
                    RuleExecutorTask ruleExecutorTask = new RuleExecutorTask(qualityRuleEntity, batch,
                            dbQuery, dbQueryProperty, qualitySqlGenerateFactory, mongoTemplate, logger,
                            iDppEvaluateLogService);
                    logger.log(MessageUtils.messageEn("quality.log.rule.executing"));
                    QualityCheckResult result = ruleExecutorTask.call();
                    if (result.getErrorMessage() != null) {
                        ruleFailed = true;
                        continue;
                    }
                } catch (Exception e) {
                    ruleFailed = true;
                    logger.log(MessageUtils.messageEn("quality.log.rule.execute.fail"));
                    logger.log(e.getMessage());
                    continue;
                }
                logger.log(MessageUtils.messageEn("quality.log.rule.done"));
            }
        }
        //Update and improve log
        updateQualityLog(taskLogId, ruleFailed ? "1" : "0");
        logger.log(MessageUtils.messageEn("quality.log.task.end"));
        // After the task is completed, close the logger and release resources
        logger.close();
        redisService.set(key, "2", 300);
    }

    public static Map<Long, List<Long>> groupIdsByDatasourceId(List<DppQualityTaskObjDO> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyMap();
        }

        return list.stream()
                .filter(obj -> obj.getDatasourceId() != null && obj.getId() != null)
                .collect(Collectors.groupingBy(
                        DppQualityTaskObjDO::getDatasourceId,
                        Collectors.mapping(DppQualityTaskObjDO::getId, Collectors.toList())
                ));
    }


    /**
     * Update data quality log status (only update successFlag and end time)
     * @param id log ID
     * @param successFlag status flag (1: success, 2: failure)
     */
    public void updateQualityLog(Long id, String successFlag) {
        DppQualityLogSaveReqVO vo = new DppQualityLogSaveReqVO();
        vo.setId(id);
        vo.setSuccessFlag(successFlag);
        vo.setEndTime(DateUtil.date());

        iDppQualityLogService.updateDppQualityLog(vo);
    }

//
//    public void executeTask2(QualityRuleEntity taskId) {
// // 1. Query task details (simulation or from task table)
// // Contains data source information, table names, task batches, etc.
//        String batch = DateUtil.format(new Date(), "yyyyMMddHHmmss");
//
// // 2. Query quality rules (executable)
////        List<QualityRuleEntity> rules = qualityRuleService.getRulesByTaskId(taskId);
//        List<QualityRuleEntity> rules =new ArrayList<>();
//        rules.add(taskId);
//        if (CollectionUtils.isEmpty(rules)) {
//            return;
//        }
//
//        ExecutorService executor = Executors.newFixedThreadPool(5);
//
//        List<Future<QualityCheckResult>> futures = new ArrayList<>();
//        for (QualityRuleEntity rule : rules) {
//            DaDatasourceDO daDatasourceById = iDaDatasourceQualityService.getDaDatasourceById(JSONUtils.convertToLong(rule.getDataId()));
//            rule.setDaDatasourceById(daDatasourceById);
//            futures.add(executor.submit(new RuleExecutorTask(rule, batch, qualitySqlGenerateFactory, mongoTemplate,dataSourceFactory)));
//        }
//
//        try {
//            for (Future<QualityCheckResult> future : futures) {
//                QualityCheckResult result = future.get();
//                System.out.println(result.toString());
// //Save the result report, expandable logic
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            executor.shutdown();
//        }
//    }



    @Override
    public ValidationSqlResult generateValidationValidDataSql(QualityRuleQueryReqDTO queryReqDTO) {
        DaDatasourceDO daDatasourceById = iDaDatasourceQualityService.getDaDatasourceById(JSONUtils.convertToLong(queryReqDTO.getDataId()));
        if (daDatasourceById == null){
            throw new ServiceException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");
        }
        DbQueryProperty dbQueryProperty = new DbQueryProperty(
                daDatasourceById.getDatasourceType(),
                daDatasourceById.getIp(),
                daDatasourceById.getPort(),
                daDatasourceById.getDatasourceConfig()
        );
        DbQuery dbQuery;
        try {
            dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
            if (!dbQuery.valid()) {
                throw new DataQueryException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");            }
        }catch (Exception e){
            throw new DataQueryException("db.error.datasource.realtime.error", "Error establishing real-time datasource connection!");
        }
        ValidationSqlResult validationSqlResult = new ValidationSqlResult();

        QualitySqlGenerator generator = qualitySqlGenerateFactory.getGenerator(queryReqDTO.getRuleType());
        QualityRuleEntity rule = new QualityRuleEntity(queryReqDTO);
        rule.setDaDatasourceById(daDatasourceById);
        // 2. Execute SQL
        try (Connection conn = dbQuery.getConnection()) {
            QualitySelectSql.Parameters parameters = new QualitySelectSql.Parameters();
            validationSqlResult.setShowErrorColumns(QualitySelectSql.resolveRule(conn, dbQuery, dbQueryProperty, rule, parameters));
            String checkSql = generator.generateValidDataSql(rule, parameters, queryReqDTO.getLimit(),queryReqDTO.getOffset());
            List<JSONObject> errorList = new ArrayList<>();
            try (PreparedStatement stmt = parameters.prepare(conn, checkSql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    JSONObject row = new JSONObject();
                    for (String col : rule.getShowErrorColumns()) {
                        row.put(col, rs.getObject(col));
                    }
                    errorList.add(row);
                }
            }
            validationSqlResult.setDataList(errorList);
        } catch (SQLException e) {
            throw new DataQueryException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");
        }

        validationSqlResult.setLimit(queryReqDTO.getLimit());
        validationSqlResult.setOffset(queryReqDTO.getOffset());
        validationSqlResult.setPageNum(queryReqDTO.getPageNum());
        validationSqlResult.setPageSize(queryReqDTO.getPageSize());
        return validationSqlResult;
    }

    @Override
    public ValidationSqlResult generateValidationErrorDataSql(QualityRuleQueryReqDTO queryReqDTO) {
        DaDatasourceDO daDatasourceById = iDaDatasourceQualityService.getDaDatasourceById(JSONUtils.convertToLong(queryReqDTO.getDataId()));
        if (daDatasourceById == null){
            throw new ServiceException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");
        }
        DbQueryProperty dbQueryProperty = new DbQueryProperty(
                daDatasourceById.getDatasourceType(),
                daDatasourceById.getIp(),
                daDatasourceById.getPort(),
                daDatasourceById.getDatasourceConfig()
        );
        DbQuery dbQuery;
        try {
            dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
            if (!dbQuery.valid()) {
                throw new DataQueryException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");            }
        }catch (Exception e){
            throw new DataQueryException("db.error.datasource.realtime.error", "Error establishing real-time datasource connection!");
        }
        ValidationSqlResult validationSqlResult = new ValidationSqlResult();

        QualitySqlGenerator generator = qualitySqlGenerateFactory.getGenerator(queryReqDTO.getRuleType());
        QualityRuleEntity rule = new QualityRuleEntity(queryReqDTO);
        rule.setDaDatasourceById(daDatasourceById);
        // 2. Execute SQL
        try (Connection conn = dbQuery.getConnection()) {
            QualitySelectSql.Parameters parameters = new QualitySelectSql.Parameters();
            validationSqlResult.setShowErrorColumns(QualitySelectSql.resolveRule(conn, dbQuery, dbQueryProperty, rule, parameters));
            String checkSql = generator.generateErrorSql(rule, parameters);
            List<JSONObject> errorList = new ArrayList<>();
            try (PreparedStatement stmt = parameters.prepare(conn, checkSql);
                 ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    JSONObject row = new JSONObject();
                    for (String col : rule.getShowErrorColumns()) {
                        row.put(col, rs.getObject(col));
                    }
                    errorList.add(row);
                }
            }
            validationSqlResult.setDataList(errorList);
        } catch (SQLException e) {
            throw new DataQueryException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");
        }
        return validationSqlResult;
    }

//    @Override
//    public Page<CheckErrorData> pageErrorData(PageRequest of,  CheckErrorDataReqDTO checkErrorDataReqDTO) {
//        CheckErrorData person =  this.convertFrom(checkErrorDataReqDTO);
//        Example<CheckErrorData> example = Example.of(person);
//        Page<CheckErrorData> page = checkErrorDataRepository.findAll(example, of);
// System.out.println("Total number of items: " + page.getTotalElements());
// System.out.println("Total number of pages: " + page.getTotalPages());
//        page.getContent().forEach(s -> {
//            s.setJsonData(JSONObject.parseObject(s.getDataJsonStr()));
//        });
//        return page;
//    }
//
//    public static CheckErrorData convertFrom(CheckErrorDataReqDTO dto) {
//        CheckErrorData data = new CheckErrorData();
//        data.setReportId(dto.getReportId());
//
//        if (dto.getRepair() != null){
//            data.setRepair(dto.getRepair());
//        }
//
//
//
//        return data;
//    }

    @Override
    public Page<CheckErrorData> pageErrorData(PageRequest pageRequest, CheckErrorDataReqDTO dto) {
        Query query = new Query();

        query.addCriteria(Criteria.where("reportId").is(dto.getReportId()));


        // data_json subfield conditions
        Map<String, Object> keyWordData = dto.getKeyWordData();
        if (keyWordData != null && !keyWordData.isEmpty()) {
            List<Criteria> orCriteriaList = new ArrayList<>();
            for (Map.Entry<String, Object> entry : keyWordData.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (value != null) {
                    orCriteriaList.add(Criteria.where("json_data." + key)
                            .regex(Pattern.compile(value.toString(), Pattern.CASE_INSENSITIVE)));
                }
            }
            if (!orCriteriaList.isEmpty()) {
                query.addCriteria(new Criteria().orOperator(orCriteriaList.toArray(new Criteria[0])));
            }
        }
        // Pagination information
        long total = mongoTemplate.count(query, CheckErrorData.class);
        List<CheckErrorData> content = mongoTemplate.find(query.with(pageRequest), CheckErrorData.class);
        content.forEach(s -> {
            s.setJsonData(JSONObject.parseObject(s.getDataJsonStr()));
        });

        return new PageImpl<>(content, pageRequest, total);
    }

    @Override
    public boolean updateErrorData(CheckErrorDataReqDTO dto) {
        if (dto == null || mongoTemplate == null || StringUtils.isBlank(dto.getReportId())
                || dto.getUpdateType() == null) {
            return false;
        }

        Query query = Query.query(Criteria.where("reportId").is(dto.getReportId()));
        Update update = new Update();
        switch (dto.getUpdateType()) {
            case "1":
                return repairErrorRow(dto, query);
            case "2":
                if (dto.getId() == null) {
                    return false;
                }
                query.addCriteria(Criteria.where("id").is(dto.getId())); // Mongo primary key
                update.set("remark", dto.getRemark() == null ? "" : dto.getRemark());
                break;
            case "3": // Modify status (repair field)
                if (CollectionUtils.isEmpty(dto.getErrorDataId())) {
                    return false;
                }
                query.addCriteria(Criteria.where("id").in(dto.getErrorDataId()));
                update.set("repair", "2");
                break;
            default:
                return false;
        }

        return mongoTemplate.updateFirst(query, update, CheckErrorData.class).getModifiedCount() > 0;
    }

    /** Resolves the repair target and original values from saved reports and problem records before updating one business row. */
    private boolean repairErrorRow(CheckErrorDataReqDTO dto, Query query) {
        Map<String, Object> changes = dto.getKeyWordData();
        String rowId = MapUtils.getString(dto.getOldData(), "id");
        if (StringUtils.isBlank(rowId) || changes == null || changes.isEmpty()) {
            return false;
        }

        query.addCriteria(Criteria.where("id").is(rowId).and("repair").is(0));
        boolean businessRowUpdated = false;
        try {
            CheckErrorData saved = mongoTemplate.findOne(query, CheckErrorData.class);
            if (saved == null || StringUtils.isBlank(saved.getDataJsonStr())) {
                return false;
            }
            JSONObject before = JSONObject.parseObject(saved.getDataJsonStr());
            if (before == null || before.isEmpty() || !before.keySet().containsAll(changes.keySet())) {
                return false;
            }

            DppEvaluateLogDO report = iDppEvaluateLogService.getDppEvaluateLogById(
                    Long.valueOf(dto.getReportId()));
            if (report == null || StringUtils.isAnyBlank(report.getEvaluateId(), report.getTaskLogId(),
                    report.getTableName(), report.getColumnName())) {
                return false;
            }
            DppQualityTaskEvaluateDO rule = iDppQualityTaskEvaluateService.getDppQualityTaskEvaluateById(
                    Long.valueOf(report.getEvaluateId()));
            DppQualityLogDO run = iDppQualityLogService.getDppQualityLogById(Long.valueOf(report.getTaskLogId()));
            if (rule == null || rule.getObjId() == null || rule.getTaskId() == null || run == null
                    || !StringUtils.equals(run.getQualityId(), rule.getTaskId().toString())) {
                return false;
            }
            DppQualityTaskObjDO target = iDppQualityTaskObjService.getDppQualityTaskObjById(rule.getObjId());
            if (target == null || target.getDatasourceId() == null
                    || !Objects.equals(target.getTaskId(), rule.getTaskId())
                    || !StringUtils.equals(target.getTableName(), report.getTableName())
                    || (dto.getDatasourceId() != null && !Objects.equals(dto.getDatasourceId(), target.getDatasourceId()))
                    || (StringUtils.isNotBlank(dto.getTableName()) && !StringUtils.equals(dto.getTableName(), target.getTableName()))) {
                return false;
            }

            Set<String> editable = repairColumns(report.getColumnName());
            editable.retainAll(repairColumns(rule.getEvaColumn()));
            for (Map.Entry<String, Object> change : changes.entrySet()) {
                Object value = change.getValue();
                if (change.getKey() == null || !editable.contains(change.getKey().toLowerCase(Locale.ROOT))
                        || (value != null && !(value instanceof CharSequence)
                        && !(value instanceof Number) && !(value instanceof Boolean))) {
                    return false;
                }
            }

            DaDatasourceDO datasource = iDaDatasourceQualityService.getDaDatasourceById(target.getDatasourceId());
            if (datasource == null) {
                return false;
            }
            DbQueryProperty property = new DbQueryProperty(datasource.getDatasourceType(), datasource.getIp(),
                    datasource.getPort(), datasource.getDatasourceConfig());
            DbQuery dbQuery = dataSourceFactory.createDbQuery(property);
            // The structured snapshot can retain JDBC types that were rendered as strings for the page.
            Map<String, Object> oldValues = new LinkedHashMap<>(before);
            if (saved.getJsonData() != null) {
                before.keySet().stream().filter(saved.getJsonData()::containsKey)
                        .forEach(column -> oldValues.put(column, saved.getJsonData().get(column)));
            }
            JSONObject after = new JSONObject();
            after.putAll(before);
            after.putAll(changes);
            Update mongoUpdate = new Update()
                    .set("data_json", after.toJSONString())
                    .set("json_data", after)
                    .set("data_json_old", saved.getDataJsonStr())
                    .set("json_data_old", saved.getJsonData() == null ? before : saved.getJsonData())
                    .set("repair", 1);

            try (Connection connection = dbQuery.getConnection()) {
                businessRowUpdated = updatePhysicalTable(connection, property, target.getTableName(), changes, oldValues);
            }
            if (!businessRowUpdated) {
                return false;
            }
            if (mongoTemplate.updateFirst(query, mongoUpdate, CheckErrorData.class).getModifiedCount() == 1) {
                return true;
            }
            log.warn("Quality repair row was updated but report {} could not be synchronized", dto.getReportId());
        } catch (SQLException | RuntimeException e) {
            log.warn("Quality repair failed for report {} (business row updated: {}, error: {})",
                    dto.getReportId(), businessRowUpdated, e.getClass().getSimpleName());
        }
        return false;
    }

    /** Normalizes the editable column names stored in the report and current rule. */
    private static Set<String> repairColumns(String columns) {
        if (StringUtils.isBlank(columns)) {
            return new HashSet<>();
        }
        return Arrays.stream(columns.split(","))
                .map(String::trim)
                .filter(column -> !column.isEmpty())
                .map(column -> column.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    /** Binds new and original values and commits a transactional repair only when exactly one row is updated. */
    private static boolean updatePhysicalTable(Connection connection, DbQueryProperty property, String tableName,
                                               Map<String, Object> changes, Map<String, Object> oldValues) throws SQLException {
        if (changes == null || changes.isEmpty() || oldValues == null || oldValues.isEmpty()) {
            return false;
        }
        DbType dbType = DbType.getDbType(property.getDbType());
        // Doris key metadata alone does not establish that the target enforces row uniqueness.
        if (dbType == DbType.DORIS || !hasRepairPrimaryKey(connection, dbType, property, tableName, oldValues)) {
            return false;
        }
        boolean transactional = connection.getMetaData().supportsTransactions();

        List<Object> params = new ArrayList<>();
        StringJoiner set = new StringJoiner(", ");
        changes.forEach((column, value) -> {
            set.add(quoteRepairIdentifier(dbType, column) + " = ?");
            params.add(value);
        });
        StringJoiner where = new StringJoiner(" AND ");
        oldValues.forEach((column, value) -> {
            String identifier = quoteRepairIdentifier(dbType, column);
            if (value == null) {
                where.add(identifier + " IS NULL");
            } else {
                where.add(identifier + " = ?");
                params.add(value);
            }
        });
        String sql = String.format("UPDATE %s SET %s WHERE %s",
                buildFullTableName(property, tableName), set, where);
        if (transactional) {
            connection.setAutoCommit(false);
        }
        try {
            int rows;
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (int index = 0; index < params.size(); index++) {
                    bindRepairValue(statement, index + 1, params.get(index));
                }
                rows = statement.executeUpdate();
            }
            if (transactional) {
                if (rows == 1) {
                    connection.commit();
                } else {
                    connection.rollback();
                }
            }
            return rows == 1;
        } catch (SQLException | RuntimeException e) {
            if (transactional) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
            }
            throw e;
        }
    }

    /** Verifies that the snapshot contains every primary key value of the target table. */
    private static boolean hasRepairPrimaryKey(Connection connection, DbType dbType, DbQueryProperty property,
                                               String tableName, Map<String, Object> oldValues) throws SQLException {
        String catalog = connection.getCatalog();
        String schema = null;
        if (dbType == DbType.MYSQL || dbType == DbType.MARIADB) {
            catalog = StringUtils.defaultIfBlank(property.getDbName(), catalog);
            if (StringUtils.isBlank(catalog)) {
                return false;
            }
        } else if (dbType == DbType.SQL_SERVER || dbType == DbType.SQL_SERVER2008) {
            String targetCatalog = StringUtils.defaultIfBlank(property.getDbName(), catalog);
            schema = property.getSid();
            if (StringUtils.isBlank(schema) && !Objects.equals(catalog, targetCatalog)) {
                return false;
            }
            catalog = targetCatalog;
            schema = StringUtils.isNotBlank(schema) ? schema : connection.getSchema();
        } else if (dbType == DbType.POSTGRE_SQL || dbType == DbType.KINGBASE8) {
            schema = StringUtils.isNotBlank(property.getSid()) ? property.getSid() : connection.getSchema();
        } else {
            schema = StringUtils.isNotBlank(property.getDbName()) ? property.getDbName() : connection.getSchema();
            if (dbType == DbType.ORACLE || dbType == DbType.ORACLE_12C || dbType == DbType.DM8) {
                catalog = null;
            }
        }
        // Do not search across schemas when the update target cannot be identified.
        if (dbType != DbType.MYSQL && dbType != DbType.MARIADB && StringUtils.isBlank(schema)) {
            return false;
        }
        try (ResultSet keys = connection.getMetaData().getPrimaryKeys(catalog, schema, tableName)) {
            boolean found = false;
            while (keys.next()) {
                if (!tableName.equals(keys.getString("TABLE_NAME"))
                        || (catalog != null && !catalog.equals(keys.getString("TABLE_CAT")))
                        || (schema != null && !schema.equals(keys.getString("TABLE_SCHEM")))
                        || oldValues.get(keys.getString("COLUMN_NAME")) == null) {
                    return false;
                }
                found = true;
            }
            return found;
        }
    }

    /** Binds snapshot values while preserving dates and serializing structured values. */
    private static void bindRepairValue(PreparedStatement statement, int index, Object value) throws SQLException {
        if (value instanceof Date && !(value instanceof java.sql.Date) && !(value instanceof java.sql.Time)
                && !(value instanceof Timestamp)) {
            statement.setTimestamp(index, new Timestamp(((Date) value).getTime()));
        } else if (value instanceof Map<?, ?> || value instanceof Collection<?>) {
            statement.setString(index, JSONObject.toJSONString(value));
        } else {
            statement.setObject(index, value);
        }
    }

    /** Quotes the configured catalog, schema, and target table using the database dialect. */
    public static String buildFullTableName(DbQueryProperty property, String tableName) {
        DbType dbType = DbType.getDbType(property.getDbType());
        String table = quoteRepairIdentifier(dbType, tableName);
        String catalog = property.getDbName();
        String schema = property.getSid();
        if (dbType == DbType.SQL_SERVER || dbType == DbType.SQL_SERVER2008) {
            if (StringUtils.isNotBlank(catalog)) {
                String qualifier = StringUtils.isNotBlank(schema) ? quoteRepairIdentifier(dbType, schema) : "";
                return quoteRepairIdentifier(dbType, catalog) + "." + qualifier + "." + table;
            }
        } else if (dbType != DbType.POSTGRE_SQL && dbType != DbType.KINGBASE8) {
            schema = catalog;
        }
        return StringUtils.isNotBlank(schema) ? quoteRepairIdentifier(dbType, schema) + "." + table : table;
    }

    /** Escapes identifier delimiters so a name cannot introduce additional SQL syntax. */
    private static String quoteRepairIdentifier(DbType dbType, String name) {
        if (StringUtils.isBlank(name) || name.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Invalid database identifier");
        }
        if (dbType == DbType.SQL_SERVER || dbType == DbType.SQL_SERVER2008) {
            return "[" + name.replace("]", "]]") + "]";
        }
        String quote = dbType == DbType.MYSQL || dbType == DbType.MARIADB || dbType == DbType.DORIS
                ? "`" : "\"";
        return quote + name.replace(quote, quote + quote) + quote;
    }

    @Override
    public String generateDataCheck(QualityRuleQueryReqDTO queryReqDTO) {
        DaDatasourceDO daDatasourceById = iDaDatasourceQualityService.getDaDatasourceById(JSONUtils.convertToLong(queryReqDTO.getDataId()));
        if (daDatasourceById == null) {
            throw new ServiceException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");
        }
        DbQueryProperty dbQueryProperty = new DbQueryProperty(
                daDatasourceById.getDatasourceType(),
                daDatasourceById.getIp(),
                daDatasourceById.getPort(),
                daDatasourceById.getDatasourceConfig()
        );
        DbQuery dbQuery;
        try {
            dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
            if (!dbQuery.valid()) {
                throw new DataQueryException("db.error.datasource.realtime.fail", "Failed to establish real-time datasource connection!");
            }
        } catch (Exception e) {
            throw new DataQueryException("db.error.datasource.realtime.error", "Error establishing real-time datasource connection!");
        }

        QualityRuleEntity rule = new QualityRuleEntity(queryReqDTO);
        rule.setDaDatasourceById(daDatasourceById);
        QualitySelectSql.Parameters parameters = new QualitySelectSql.Parameters();
        String inputValue = queryReqDTO.getInputValue();
        if (inputValue == null || rule.getConfig() == null || !(rule.getConfig().get("regex") instanceof String)) {
            throw new ServiceException("Quality sample value or pattern is missing", 400);
        }
        CharacterValidationGenerator characterValidationGenerator = new CharacterValidationGenerator();
        String checkSql = characterValidationGenerator.generateDataCheckSql(rule, parameters, inputValue);
        try (Connection conn = dbQuery.getConnection();
             PreparedStatement stmt = parameters.prepare(conn, checkSql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                Object val = rs.getObject(1);
                // Uniformly returns the string "0" / "1"
                return val == null ? "0" : String.valueOf(val);
            }
            return "0";
        } catch (SQLException e) {
            throw new DataQueryException("db.error.datasource.realtime.fail",
                    "Failed to establish real-time datasource connection!");
        }
    }
}
