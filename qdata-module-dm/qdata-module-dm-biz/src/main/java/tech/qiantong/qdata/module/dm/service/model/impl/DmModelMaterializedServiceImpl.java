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

package tech.qiantong.qdata.module.dm.service.model.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.database.DataSourceFactory;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DbQuery;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.utils.HiveKerberosRefManagerUtil;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.api.asset.dto.DaAssetReqDTO;
import tech.qiantong.qdata.module.da.api.asset.dto.DaAssetRespDTO;
import tech.qiantong.qdata.module.da.api.asset.enums.DaAssetSource;
import tech.qiantong.qdata.module.da.api.assetColumn.dto.DaAssetColumnReqDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaAssetApiOutService;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelReleaseMode;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelStatus;
import tech.qiantong.qdata.module.dm.api.model.enums.PublishStatus;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelMaterializedDO;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMaterializedMapper;
import tech.qiantong.qdata.module.dm.service.dm.IDmDataLayerService;
import tech.qiantong.qdata.module.dm.service.dm.IDmThemeDomainService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelMaterializedService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelService;
import tech.qiantong.qdata.module.dm.service.recentActivity.DmRecentActivityRecorder;
import tech.qiantong.qdata.module.dm.utils.model.DmModelColumnSizeUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 物化模型记录Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmModelMaterializedServiceImpl  extends ServiceImpl<DmModelMaterializedMapper,DmModelMaterializedDO> implements IDmModelMaterializedService {
    @Resource
    private DmModelMaterializedMapper dmModelMaterializedMapper;

    @Resource
    private DmRecentActivityRecorder activityRecorder;

    @Resource
    private IDmModelColumnService dmModelColumnService;

    @Resource
    private IDmModelService dmModelService;

    @Resource
    private IDmDataLayerService dmDataLayerService;

    @Resource
    private IDmThemeDomainService dmThemeDomainService;

    @Resource
    private IDaAssetApiOutService iDaAssetApiService;

    @Autowired
    private DataSourceFactory dataSourceFactory;

    /**
     * 物化建表
     *
     * @param dmModelMaterialized
     * @return
     */
    @Override
    public Long createMaterializedTable(DmMaterializedMethodReqVO dmModelMaterialized) {
        batchPublish(dmModelMaterialized);
        return 1L;
    }

    @Override
    public DmBatchPublishRespVO batchPublish(DmMaterializedMethodReqVO dmModelMaterialized) {
        List<Long> modelIdList = dmModelMaterialized.getModelId();
        if (CollectionUtils.isEmpty(modelIdList)) {
            throw new RuntimeException("获取信息失败,原因:发布信息为空");
        }
        if (modelIdList.contains(null) || new HashSet<>(modelIdList).size() != modelIdList.size()) {
            throw new IllegalArgumentException("模型ID列表不能包含空值或重复值");
        }
        if (dmModelMaterialized.getDatasourceId() == null
                || StringUtils.isBlank(dmModelMaterialized.getDatasourceType())
                || StringUtils.isBlank(dmModelMaterialized.getDatasourceName())
                || DmModelReleaseMode.getByCode(dmModelMaterialized.getReleaseMode()) == null) {
            throw new IllegalArgumentException("目标数据源或发布模式无效");
        }
        Map<Long, DmModelRespVO> models = new LinkedHashMap<>();
        for (Long modelId : modelIdList) {
            DmModelRespVO model = checkAndGetModel(modelId);
            if (!DmModelStatus.ENABLED.getCode().equals(model.getStatus())) {
                throw new IllegalArgumentException("模型未启用，不能发布, modelId=" + modelId);
            }
            if (StringUtils.isBlank(model.getTableNameNotation())
                    || StringUtils.isBlank(model.getModelName())) {
                throw new IllegalArgumentException("模型缺少物理表名或模型编码, modelId=" + modelId);
            }
            models.put(modelId, model);
        }

        DmBatchPublishRespVO result = new DmBatchPublishRespVO();
        result.setTotal(modelIdList.size());

        boolean kerberosApplied = applyKerberos(dmModelMaterialized);

        DbQueryProperty dbQueryProperty = buildDbQueryProperty(dmModelMaterialized);
        DbQuery dbQuery = null;
        try {
            dbQuery = dataSourceFactory.createDbQuery(dbQueryProperty);
            if (!dbQuery.valid()) {
                throw new RuntimeException("数据库连接失败！");
            }
            for (Long modelId : modelIdList) {
                DmModelRespVO model = models.get(modelId);
                DmModelMaterializedDO record = buildLogRecord(model, dmModelMaterialized);
                try {
                    record = anotherAsyncTaskSingle(model, dmModelMaterialized, dbQuery, dbQueryProperty);
                    if (StringUtils.equals(PublishStatus.SUCCESS.getCode(), record.getStatus())) {
                        writeAssetOnSuccess(record, dmModelMaterialized, model);
                    }
                } catch (Exception ex) {
                    log.error("批量发布模型失败, modelId={}", modelId, ex);
                    record.setStatus(PublishStatus.FAIL.getCode());
                    record.setMessage("发布失败：" + ex.getMessage());
                }
                applyAuditFields(record, dmModelMaterialized);
                if (dmModelMaterializedMapper.insert(record) <= 0) {
                    throw new ServiceException("保存模型发布记录失败");
                }
                // 单条和批量发布共用此入口；失败项仅保留发布日志，不生成成功动态。
                if (StringUtils.equals(PublishStatus.SUCCESS.getCode(), record.getStatus())) {
                    activityRecorder.recordModelPublish(BeanUtils.toBean(model, DmModelDO.class));
                }

                DmBatchPublishRespVO.Item item = new DmBatchPublishRespVO.Item();
                item.setModelId(modelId);
                item.setMaterializedId(record.getId());
                item.setStatus(record.getStatus());
                item.setMessage(record.getMessage());
                result.getItems().add(item);
                if (StringUtils.equals(PublishStatus.SUCCESS.getCode(), record.getStatus())) {
                    result.setSuccessCount(result.getSuccessCount() + 1);
                } else {
                    result.setFailCount(result.getFailCount() + 1);
                }
            }
        } finally {
            if (dbQuery != null) {
                dbQuery.close();
            }
            if (kerberosApplied) {
                releaseKerberos(dmModelMaterialized);
            }
        }

        return result;
    }

    private DbQueryProperty buildDbQueryProperty(DmMaterializedMethodReqVO req) {
        String datasourceType = normalizeDatasourceType(req.getDatasourceType());
        return new DbQueryProperty(datasourceType, req.getIp(), req.getPort(), req.getDatasourceConfig());
    }

    private String normalizeDatasourceType(String datasourceType) {
        if (datasourceType != null && ("gbase8s".equalsIgnoreCase(datasourceType)
                || "gbase".equalsIgnoreCase(datasourceType)
                || DbType.GBase.getDb().equalsIgnoreCase(datasourceType))) {
            return DbType.GBase.getDb();
        }
        return datasourceType;
    }

    /**
     * Hive 发布到 Kerberos 集群:连接前注册 UGI(jar {@link HiveKerberosRefManagerUtil})。
     * datasourceConfig 需含:haveKerberos / kerberosRealm / kerberosKdc / kerberosPrincipal / kerberosKeytab。
     *
     * @return 是否已注册(需在发布完成后调用 {@link #releaseKerberos} 配对释放)
     */
    private boolean applyKerberos(DmMaterializedMethodReqVO req) {
        if (!isHiveDatasource(req.getDatasourceType()) || req.getDatasourceConfig() == null) {
            return false;
        }
        JSONObject cfg = JSONObject.parse(req.getDatasourceConfig());
        if (!Boolean.TRUE.equals(cfg.getBoolean("haveKerberos"))) {
            return false;
        }
        String realm = cfg.getString("kerberosRealm");
        String kdc = cfg.getString("kerberosKdc");
        String principal = cfg.getString("kerberosPrincipal");
        String keytab = cfg.getString("kerberosKeytab");
        if (realm == null || kdc == null || principal == null || keytab == null) {
            log.warn("Hive Kerberos 参数不全(需 realm/kdc/principal/keytab),跳过认证");
            return false;
        }
        try {
            HiveKerberosRefManagerUtil.register(realm, kdc, principal, keytab);
            log.info("Hive Kerberos 认证已注册, principal={}", principal);
            return true;
        } catch (Exception e) {
            log.error("Hive Kerberos 认证失败", e);
            throw new RuntimeException("Kerberos 认证失败:" + e.getMessage());
        }
    }

    private boolean isHiveDatasource(String datasourceType) {
        return datasourceType != null && DbType.HIVE.getDb().equalsIgnoreCase(datasourceType);
    }

    private void releaseKerberos(DmMaterializedMethodReqVO req) {
        try {
            JSONObject cfg = JSONObject.parse(req.getDatasourceConfig());
            HiveKerberosRefManagerUtil.release(
                    cfg.getString("kerberosRealm"), cfg.getString("kerberosKdc"), cfg.getString("kerberosPrincipal"));
        } catch (Exception e) {
            log.warn("Kerberos release 失败(忽略):{}", e.getMessage());
        }
    }

    /** 单模型物化发布处理。 */
    private DmModelMaterializedDO anotherAsyncTaskSingle(DmModelRespVO dmModel, DmMaterializedMethodReqVO dmModelMaterialized, DbQuery dbQuery, DbQueryProperty dbQueryProperty) {
        Long modelId = dmModel.getId();
        DmModelReleaseMode releaseMode = DmModelReleaseMode.getByCode(dmModelMaterialized.getReleaseMode());
        DmModelMaterializedDO dmModelMaterializedDO = buildLogRecord(dmModel, dmModelMaterialized);

        dmModelMaterializedDO.setStatus(PublishStatus.CREATING.getCode());
        try {
            List<DmModelColumnDO> columnList = checkAndGetModelColumns(modelId);
            dmModelMaterializedDO.setFieldCount(Long.valueOf(columnList.size()));
            // 先规范长度，再执行可能删除物理表的发布操作。
            List<DbColumn> dbColumns = this.setColumnsListFromDmModelColumns(columnList);
            String tableName = dmModel.getTableNameNotation();
            int tableStatus = dbQuery.generateCheckTableExistsSQL(dbQueryProperty, tableName);

            Boolean createTable = true;
            if (tableStatus > 0) {
                if (StringUtils.equals(DmModelReleaseMode.DELETE_REBUILD.getCode(), releaseMode.getCode())) {
                    dbQuery.deleteTable(dbQueryProperty, tableName);
                } else if (StringUtils.equals(DmModelReleaseMode.INCREMENT_RELEASE.getCode(), releaseMode.getCode())) {
                    createTable = false;
                }
            }
            int creatInt;
            // schema 预检只做提示，不阻断发布
            List<String> specIssues = validateSchema(
                    dmModelMaterialized.getDatasourceType(), tableName, dmModel.getModelComment(), dbColumns);
            appendSpecRemark(dmModelMaterializedDO, specIssues);
            if (createTable) {
                List<String> tableSQLList = dbQuery.generateCreateTableSQL(dbQueryProperty, tableName, dmModel.getModelComment(), dbColumns);
                if (CollectionUtils.isNotEmpty(tableSQLList)) {
                    dmModelMaterializedDO.setSqlCommand(tableSQLList.toString());
                }

                creatInt = dbQuery.createCollectionWithSchema(dbQueryProperty, tableName, dmModel.getModelComment(), dbColumns);
            } else {
                List<String> updateTableSQLList = dbQuery.generateUpdateTableSQL(dbQueryProperty, tableName, dmModel.getModelComment(), dbColumns);
                if (CollectionUtils.isNotEmpty(updateTableSQLList)) {
                    dmModelMaterializedDO.setSqlCommand(updateTableSQLList.toString());
                }
                if (updateTableSQLList.size() == 0) {
                    creatInt = 1;
                } else {
                    creatInt = 0;
                    for (String sql : updateTableSQLList) {
                        dbQuery.execute(sql);
                        creatInt++;
                    }
                }
            }
            if (creatInt > 0) {
                dmModelMaterializedDO.setStatus(PublishStatus.SUCCESS.getCode());
                dmModelMaterializedDO.setMessage("建表成功");
            } else {
                dmModelMaterializedDO.setStatus(PublishStatus.FAIL.getCode());
                dmModelMaterializedDO.setMessage("建表失败：请联系管理员");
            }
        } catch (Exception ex) {
            log.error("物化建表失败, modelId={}", modelId, ex);
            dmModelMaterializedDO.setStatus(PublishStatus.FAIL.getCode());
            dmModelMaterializedDO.setMessage("建表失败：" + ex.getMessage());
        }

        return dmModelMaterializedDO;
    }

    /**
     * 将 DmModelColumnDO 转换为 DbColumn，并赋值给 columnsList
     *
     * @param columnList DmModelColumnDO 列表
     */
    public List<DbColumn> setColumnsListFromDmModelColumns(List<DmModelColumnDO> columnList) {
        return columnList.stream()
                .map(dmColumn -> {
                    Long length = DmModelColumnSizeUtils.precision(dmColumn.getColumnType(), dmColumn.getColumnLength(), dmColumn.getEngName());
                    Long scale = DmModelColumnSizeUtils.scale(dmColumn.getColumnType(), length, dmColumn.getColumnScale(), dmColumn.getEngName());
                    return DbColumn.builder()
                        .colName(dmColumn.getEngName())
                        .dataType(dmColumn.getColumnType())
                        .dataLength(length != null ? length.toString() : null)
                        .dataScale(scale != null ? scale.toString() : null)
                        .colKey("1".equals(dmColumn.getPkFlag()))
                        .nullable("0".equals(dmColumn.getNullableFlag()))
                        .colPosition(dmColumn.getSortOrder() == null ? 1 : dmColumn.getSortOrder().intValue())
                        .dataDefault(dmColumn.getDefaultValue())
                        .colComment(dmColumn.getCnName())
                        .build();
                })
                .collect(Collectors.toList());
    }


    /** 把预检提示追加到 remark。 */
    private static void appendSpecRemark(DmModelMaterializedDO rec, List<String> issues) {
        if (issues == null || issues.isEmpty()) {
            return;
        }
        String tip = "预检:" + String.join("; ", issues);
        String cur = rec.getRemark();
        rec.setRemark(cur == null || cur.isEmpty() ? tip : cur + " " + tip);
    }

    private List<String> validateSchema(String datasourceType, String tableName, String tableComment, List<DbColumn> columns) {
        try {
            DbType dbType = DbType.getDbType(normalizeDatasourceType(datasourceType));
            DbDialect dialect = DialectFactory.getDialect(dbType);
            List<String> issues = dialect.validateSpecification(tableName, tableComment, columns);
            return issues == null ? Collections.emptyList() : issues;
        } catch (Exception e) {
            log.warn("schema 预检异常({}):{}", datasourceType, e.getMessage(), e);
            return Collections.emptyList();
        }
    }

    /** 发布成功时创建数据资产并回写 assetId。 */
    private void writeAssetOnSuccess(DmModelMaterializedDO rec, DmMaterializedMethodReqVO req, DmModelRespVO model) {
        List<DmModelColumnDO> modelColumns = checkAndGetModelColumns(model.getId());
        DmThemeDomainDO theme = model.getThemeDomainId() == null ? null
                : dmThemeDomainService.getDmThemeDomainById(model.getThemeDomainId());
        DaAssetReqDTO daAssetReqDTO = buildAssetRequest(model, theme);
        for (DmDataLayerDO layer : dmDataLayerService.getDmDataLayerList()) {
            if (StringUtils.equals(layer.getEngName(), model.getTableType())) {
                daAssetReqDTO.setDataLayerId(layer.getId());
                break;
            }
        }
        daAssetReqDTO.setDatasourceId(req.getDatasourceId());
        daAssetReqDTO.setFieldCount(rec.getFieldCount());
        List<DaAssetColumnReqDTO> assetColumns = modelColumns.stream().map(column -> {
            Long length = DmModelColumnSizeUtils.precision(column.getColumnType(), column.getColumnLength(), column.getEngName());
            Long scale = DmModelColumnSizeUtils.scale(column.getColumnType(), length, column.getColumnScale(), column.getEngName());
            DaAssetColumnReqDTO assetColumn = new DaAssetColumnReqDTO();
            assetColumn.setColumnName(column.getEngName());
            assetColumn.setColumnComment(column.getCnName());
            assetColumn.setColumnType(column.getColumnType());
            assetColumn.setColumnLength(length);
            assetColumn.setColumnScale(scale);
            assetColumn.setNullableFlag(column.getNullableFlag());
            assetColumn.setPkFlag(column.getPkFlag());
            assetColumn.setDefaultValue(column.getDefaultValue());
            if (column.getDataElemCodeId() != null) {
                assetColumn.setDataElemCodeId(String.valueOf(column.getDataElemCodeId()));
            }
            return assetColumn;
        }).collect(Collectors.toList());
        DaAssetRespDTO daAssetRespDTO = iDaAssetApiService.insertDmModelAsset(
                daAssetReqDTO, assetColumns, StringUtils.equals(DmModelReleaseMode.DELETE_REBUILD.getCode(), req.getReleaseMode()));
        rec.setAssetId(daAssetRespDTO.getId());
    }

    static DaAssetReqDTO buildAssetRequest(DmModelRespVO model, DmThemeDomainDO theme) {
        DaAssetReqDTO daAssetReqDTO = new DaAssetReqDTO();
        daAssetReqDTO.setSource(DaAssetSource.DATA_MODEL.getCode());
        daAssetReqDTO.setName(StringUtils.isBlank(model.getModelComment())
                || model.getModelComment().length() > 256 ? model.getModelName() : model.getModelComment());
        daAssetReqDTO.setTableName(model.getTableNameNotation());
        daAssetReqDTO.setTableComment(model.getModelComment());
        daAssetReqDTO.setTableType(model.getTableType());
        daAssetReqDTO.setDataTimeliness(model.getDataTimeliness());
        if ("DWS".equals(model.getTableType())) {
            // 模型详情的 statisticsStr 为包含 id、name 的 JSON 数组，资产侧保存逗号分隔的实体 ID。
            daAssetReqDTO.setStatisticsGranularity(StringUtils.isBlank(model.getStatisticsStr()) ? ""
                    : JSON.parseArray(model.getStatisticsStr(), JSONObject.class).stream()
                            .filter(Objects::nonNull).map(item -> item.getLong("id"))
                            .filter(Objects::nonNull).distinct().sorted()
                            .map(String::valueOf).collect(Collectors.joining(",")));
        }

        daAssetReqDTO.setDataSectionId(model.getDataSectionId());
        daAssetReqDTO.setThemeDomainId(model.getThemeDomainId());
        daAssetReqDTO.setThemeDomainCode(model.getThemeDomainCode());
        if (theme != null) {
            // 模型只保存主题域 ID 的旧数据，也要同步资产所需的层级编码和板块。
            if (StringUtils.isNotBlank(theme.getLevelCode())) {
                daAssetReqDTO.setThemeDomainCode(theme.getLevelCode());
            }
            if (daAssetReqDTO.getDataSectionId() == null) {
                daAssetReqDTO.setDataSectionId(theme.getDataSectionId());
            }
        }
        daAssetReqDTO.setTableCase(model.getTableCase());
        return daAssetReqDTO;
    }

    private void applyAuditFields(DmModelMaterializedDO rec, DmMaterializedMethodReqVO req) {
        rec.setCreatorId(req.getCreatorId());
        rec.setCreateBy(req.getCreateBy());
        rec.setCreateTime(req.getCreateTime());
    }

    private DmModelMaterializedDO buildLogRecord(DmModelRespVO model, DmMaterializedMethodReqVO dmModelMaterialized) {
        DmModelMaterializedDO logRecord = new DmModelMaterializedDO();
        logRecord.setModelId(model.getId());
        logRecord.setModelName(model.getModelName());
        logRecord.setModelAlias(StringUtils.isBlank(model.getModelComment())
                ? model.getModelName() : model.getModelComment());
        logRecord.setDatasourceId(dmModelMaterialized.getDatasourceId());
        logRecord.setDatasourceType(dmModelMaterialized.getDatasourceType());
        logRecord.setDatasourceName(dmModelMaterialized.getDatasourceName());
        logRecord.setReleaseMode(dmModelMaterialized.getReleaseMode());
        logRecord.setValidFlag(true);
        logRecord.setDelFlag(false);
        logRecord.setRemark(dmModelMaterialized.getRemark());
        return logRecord;
    }

    /**
     * 查询并校验 DmModelDO，不存在则抛异常
     */
    private DmModelRespVO checkAndGetModel(Long modelId) {
        DmModelRespVO dmModelDO = dmModelService.getDmModelById(modelId);
        if (dmModelDO == null) {
            throw new RuntimeException("逻辑模型不存在, modelId=" + modelId);
        }
        return dmModelDO;
    }


    /**
     * 查询并校验字段列表，不存在则抛异常
     */
    private List<DmModelColumnDO> checkAndGetModelColumns(Long modelId) {
        DmModelColumnSaveReqVO reqVO = new DmModelColumnSaveReqVO();
        reqVO.setModelId(modelId);
        List<DmModelColumnDO> columnList = dmModelColumnService.getDmModelColumnList(reqVO);
        if (CollectionUtils.isEmpty(columnList)) {
            throw new RuntimeException("逻辑模型无字段，无法建表, modelId=" + modelId);
        }
        // 校验重复字段名(SQL 列名必须唯一,大小写不敏感;模型有重复会导致建表失败)
        Set<String> seen = new HashSet<>();
        List<String> dups = new ArrayList<>();
        for (DmModelColumnDO col : columnList) {
            if (col.getEngName() == null || col.getEngName().trim().isEmpty()) {
                continue;
            }
            String lower = col.getEngName().trim().toLowerCase();
            if (!seen.add(lower)) {
                dups.add(col.getEngName());
            }
        }
        if (!dups.isEmpty()) {
            throw new RuntimeException("逻辑模型有重复字段名: " + String.join(", ", dups) + ", 请去重后再发布, modelId=" + modelId);
        }
        return columnList;
    }


    @Override
    public PageResult<DmModelMaterializedDO> getDmModelMaterializedPage(DmModelMaterializedPageReqVO pageReqVO) {
        return dmModelMaterializedMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmModelMaterialized(DmModelMaterializedSaveReqVO createReqVO) {
        DmModelMaterializedDO dictType = BeanUtils.toBean(createReqVO, DmModelMaterializedDO.class);
        dmModelMaterializedMapper.insert(dictType);
        return dictType.getId();
    }

    @Override
    public int updateDmModelMaterialized(DmModelMaterializedSaveReqVO updateReqVO) {
        DmModelMaterializedDO updateObj = BeanUtils.toBean(updateReqVO, DmModelMaterializedDO.class);
        return dmModelMaterializedMapper.updateById(updateObj);
    }

    @Override
    public int removeDmModelMaterialized(Collection<Long> idList) {
        return dmModelMaterializedMapper.deleteBatchIds(idList);
    }

    @Override
    public DmModelMaterializedDO getDmModelMaterializedById(Long id) {
        return dmModelMaterializedMapper.selectById(id);
    }

    @Override
    public List<DmModelMaterializedDO> getDmModelMaterializedList() {
        return dmModelMaterializedMapper.selectList();
    }

    @Override
    public Map<Long, DmModelMaterializedDO> getDmModelMaterializedMap() {
        List<DmModelMaterializedDO> dmModelMaterializedList = dmModelMaterializedMapper.selectList();
        return dmModelMaterializedList.stream()
                .collect(Collectors.toMap(DmModelMaterializedDO::getId, dmModelMaterializedDO -> dmModelMaterializedDO,
                        (existing, replacement) -> existing));
    }


    /**
     * 导入物化模型记录数据
     *
     * @param importExcelList 物化模型记录数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName        操作用户
     * @return 结果
     */
    @Override
    public String importDmModelMaterialized(List<DmModelMaterializedRespVO> importExcelList, boolean isUpdateSupport, String operName) {
        if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
            throw new ServiceException("导入数据不能为空！");
        }

        int successNum = 0;
        int failureNum = 0;
        List<String> successMessages = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();

        for (DmModelMaterializedRespVO respVO : importExcelList) {
            try {
                DmModelMaterializedDO dmModelMaterializedDO = BeanUtils.toBean(respVO, DmModelMaterializedDO.class);
                Long dmModelMaterializedId = respVO.getId();
                if (isUpdateSupport) {
                    if (dmModelMaterializedId != null) {
                        DmModelMaterializedDO existingDmModelMaterialized = dmModelMaterializedMapper.selectById(dmModelMaterializedId);
                        if (existingDmModelMaterialized != null) {
                            dmModelMaterializedMapper.updateById(dmModelMaterializedDO);
                            successNum++;
                            successMessages.add("数据更新成功，ID为 " + dmModelMaterializedId + " 的物化模型记录记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，ID为 " + dmModelMaterializedId + " 的物化模型记录记录不存在。");
                        }
                    } else {
                        failureNum++;
                        failureMessages.add("数据更新失败，某条记录的ID不存在。");
                    }
                } else {
                    QueryWrapper<DmModelMaterializedDO> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", dmModelMaterializedId);
                    DmModelMaterializedDO existingDmModelMaterialized = dmModelMaterializedMapper.selectOne(queryWrapper);
                    if (existingDmModelMaterialized == null) {
                        dmModelMaterializedMapper.insert(dmModelMaterializedDO);
                        successNum++;
                        successMessages.add("数据插入成功，ID为 " + dmModelMaterializedId + " 的物化模型记录记录。");
                    } else {
                        failureNum++;
                        failureMessages.add("数据插入失败，ID为 " + dmModelMaterializedId + " 的物化模型记录记录已存在。");
                    }
                }
            } catch (Exception e) {
                failureNum++;
                String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                failureMessages.add(errorMsg);
                log.error(errorMsg, e);
            }
        }
        StringBuilder resultMsg = new StringBuilder();
        if (failureNum > 0) {
            resultMsg.append("很抱歉，导入失败！共 ").append(failureNum).append(" 条数据格式不正确，错误如下：");
            resultMsg.append("<br/>").append(String.join("<br/>", failureMessages));
            throw new ServiceException(resultMsg.toString());
        } else {
            resultMsg.append("恭喜您，数据已全部导入成功！共 ").append(successNum).append(" 条。");
        }
        return resultMsg.toString();
    }
}
