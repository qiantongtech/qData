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

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import org.springframework.data.mongodb.core.MongoTemplate;
import tech.qiantong.qdata.common.httpClient.HttpTaskLogger;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.quality.controller.qa.vo.DppEvaluateLogSaveReqVO;
import tech.qiantong.qdata.quality.dal.dataobject.datasource.DaDatasourceDO;
import tech.qiantong.qdata.quality.dal.dataobject.quality.CheckErrorData;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityCheckResult;
import tech.qiantong.qdata.quality.dal.dataobject.quality.QualityRuleEntity;
import tech.qiantong.qdata.quality.service.qa.IDppEvaluateLogService;
import tech.qiantong.qdata.quality.utils.quality.MongoUtil;
import tech.qiantong.qdata.quality.utils.quality.QualitySqlGenerateFactory;
import tech.qiantong.qdata.quality.utils.quality.QualitySqlGenerator;
import tech.qiantong.qdata.quality.utils.quality.QualitySelectSql;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

public class RuleExecutorTask implements Callable<QualityCheckResult> {

    private final QualityRuleEntity rule;
    private final String batch;
    private final DbQuery dbQuery;
    private final DbQueryProperty dbQueryProperty;
    private final QualitySqlGenerateFactory sqlFactory;
    private final MongoTemplate mongoTemplate;
    private final HttpTaskLogger logger;
    private final IDppEvaluateLogService iDppEvaluateLogService;

    public RuleExecutorTask(QualityRuleEntity rule, String batch,
                            DbQuery dbQuery,
                            DbQueryProperty dbQueryProperty,
                            QualitySqlGenerateFactory sqlFactory,
                            MongoTemplate mongoTemplate,
                            HttpTaskLogger logger,
                            IDppEvaluateLogService iDppEvaluateLogService) {
        this.rule = rule;
        this.batch = batch;
        this.dbQuery = dbQuery;
        this.dbQueryProperty = dbQueryProperty;
        this.sqlFactory = sqlFactory;
        this.mongoTemplate = mongoTemplate;
        this.logger = logger;
        this.iDppEvaluateLogService = iDppEvaluateLogService;
    }

    @Override
    public QualityCheckResult call() {
        try {
            DppEvaluateLogSaveReqVO createReqVO = new DppEvaluateLogSaveReqVO(rule);
            logger.log(MessageUtils.messageEn("quality.log.rule.exec.start", rule.getId(), rule.getRuleType()));
            // 1. Generate SQL script (strategy mode)
            logger.log(MessageUtils.messageEn("quality.log.sql.generating"));
            QualitySqlGenerator generator = sqlFactory.getGenerator(rule.getRuleType());
            // 2. Execute SQL
            try (Connection conn = dbQuery.getConnection()) {
                QualitySelectSql.Parameters parameters = new QualitySelectSql.Parameters();
                QualitySelectSql.resolveRule(conn, dbQuery, dbQueryProperty, rule, parameters);
                String checkSql = generator.generateSql(rule, parameters);
                String errorSql = generator.generateErrorSql(rule, parameters);
                logger.log(MessageUtils.messageEn("quality.log.sql.generated", "COUNT", "DETAIL"));

                logger.log(MessageUtils.messageEn("quality.log.sql.executing"));
                // Query the number of exceptions & total number
                int errorCount = 0;
                int totalCount = 0;
                try (PreparedStatement stmt = parameters.prepare(conn, checkSql);
                     ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
//                        errorCount = rs.getInt(1);
//                        totalCount = rs.getInt(2);
                        totalCount = ((Number) rs.getObject("totalCount")).intValue();
                        errorCount = ((Number) rs.getObject("errorCount")).intValue();
                    }
                }
                logger.log(MessageUtils.messageEn("quality.log.sql.executed", errorCount, totalCount));
                // Query exception details
                logger.log(MessageUtils.messageEn("quality.log.error.query"));
                List<JSONObject> errorList = new ArrayList<>();
                try (PreparedStatement stmt = parameters.prepare(conn, errorSql);
                     ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        JSONObject row = new JSONObject();
                        for (String col : rule.getShowErrorColumns()) {
                            row.put(col, rs.getObject(col));
                        }
                        errorList.add(row);
                    }
                }

                logger.log(MessageUtils.messageEn("quality.log.error.count", errorList.size()));

                createReqVO.setTotal((long)totalCount);
                createReqVO.setProblemTotal((long)errorCount);
                Long dppEvaluateLog = iDppEvaluateLogService.createDppEvaluateLog(createReqVO);

                // Save Mongo errors
                logger.log(MessageUtils.messageEn("quality.log.mongo.writing"));
                for (JSONObject obj : errorList) {
                    CheckErrorData doc = CheckErrorData.builder()
                            .reportId(String.valueOf(dppEvaluateLog))
//                            .reportId(rule.getId())
                            .dataJsonStr(obj.toJSONString())
                            .dataJsonStrOLd(obj.toJSONString())
                            .jsonData(obj)
                            .jsonDataOld(obj)
                            .count(totalCount)
                            .errorCount(errorCount)
                            .time(new Date())
                            .repair(0)
                            .remark("")
                            .build();
                    MongoUtil.safeSave(mongoTemplate, doc, "quality_error_data");
                }
                logger.log(MessageUtils.messageEn("quality.log.mongo.done"));
                // Build returns
                logger.log(MessageUtils.messageEn("quality.log.result.build"));
                return new QualityCheckResult(rule.getId(), batch, errorCount, totalCount);
            }
        } catch (Exception e) {
            logger.log(MessageUtils.messageEn("quality.log.rule.exception", rule.getId(), e.getMessage()));
            e.printStackTrace();
            return new QualityCheckResult(rule.getId(), batch, e.getMessage());
        }
    }

    private DbQuery getConn(QualityRuleEntity rule, DbQuery dbQuery) {







        return dbQuery;
    }

}
