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
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dm.api.dataSection.dto.DmDataSectionRespDTO;
import tech.qiantong.qdata.module.dm.api.dm.dto.DmThemeDomainRespDTO;
import tech.qiantong.qdata.module.dm.api.model.enums.*;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityOperationType;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.category.DmCategoryCountDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityFlowEventRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.*;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityFlowEventRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMaterializedMapper;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionService;
import tech.qiantong.qdata.module.dm.service.dm.IDmDataLayerService;
import tech.qiantong.qdata.module.dm.service.dm.IDmThemeDomainService;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricAtomicService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricDerivedService;
import tech.qiantong.qdata.module.dm.service.model.*;
import tech.qiantong.qdata.module.dm.service.recentActivity.DmRecentActivityRecorder;
import tech.qiantong.qdata.module.dm.utils.category.DmCategoryCountUtils;
import tech.qiantong.qdata.module.dm.utils.model.DmModelColumnSizeUtils;
import tech.qiantong.qdata.module.system.mapper.SysUserMapper;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 逻辑模型Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmModelServiceImpl extends ServiceImpl<DmModelMapper, DmModelDO> implements IDmModelService {
    @Resource
    private DmRecentActivityRecorder activityRecorder;

    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private DmModelMapper dmModelMapper;

    @Resource
    private DmEntityMapper entityMapper;

    @Resource
    private DmEntityRelMapper entityRelMapper;

    @Resource
    private DmEntityFlowEventRelMapper flowEventMapper;

    @Resource
    private DmModelMaterializedMapper dmModelMaterializedMapper;

    @Resource
    private IDmDataLayerService dmDataLayerService;

    @Resource
    private SysUserMapper sysUserMapper;

    @Resource
    private IDaDatasourceApiService daDatasourceApiService;

    @Resource
    private IDmModelColumnService dmModelColumnService;

    @Resource
    private IDmModelColumnLogicModelRelService dmModelColumnLogicModelRelService;

    @Resource
    private IDmDataSectionService dmDataSectionService;

    @Resource
    private IDmMetricDerivedService dmMetricDerivedService;

    @Resource
    private IDmEntityService dmEntityService;

    @Resource
    private IDmThemeDomainService dmThemeDomainService;

    @Resource
    private IDmModelCollectStatisticsRelService dmModelCollectStatisticsRelService;

    @Resource
    private IDmMetricAtomicService dmMetricAtomicService;

    @Resource
    private IDmMetricBizConditionService dmMetricBizConditionService;

    @Resource
    private IDmModelLogService dmModelLogService;

    @Resource
    private IDmModelCollectStatisticsRelLogService dmModelCollectStatisticsRelLogService;

    @Override
    public PageResult<DmModelRespVO> getDmModelPage(DmModelPageReqVO pageReqVO) {
        return dmModelMapper.selectPage(pageReqVO);
    }

    @Override
    public PageResult<DmModelReleaseRespVO> getReleaseListPage(DmModelPageReqVO pageReqVO) {
        normalizeReleaseLayerFilter(pageReqVO);
        PageResult<DmModelRespVO> modelPage = dmModelMapper.selectReleasePage(pageReqVO);
        List<DmModelRespVO> models = modelPage.getRows();
        if (models.isEmpty()) {
            return new PageResult<>(new ArrayList<>(), modelPage.getTotal());
        }

        Set<Long> modelIds = models.stream().map(DmModelRespVO::getId).collect(Collectors.toSet());
        List<DmModelMaterializedDO> records = dmModelMaterializedMapper.selectByModelIdsNewestFirst(modelIds);
        Map<Long, DmModelMaterializedDO> latestByModel = new HashMap<>();
        Map<Long, Map<String, Map<String, String>>> successfulTargets = new HashMap<>();
        for (DmModelMaterializedDO record : records) {
            latestByModel.putIfAbsent(record.getModelId(), record);
            if (PublishStatus.SUCCESS.getCode().equals(record.getStatus())) {
                Map<String, String> target = new HashMap<>();
                target.put("DATASOURCE_NAME", record.getDatasourceName());
                target.put("DATASOURCE_TYPE", record.getDatasourceType());
                successfulTargets.computeIfAbsent(record.getModelId(), id -> new LinkedHashMap<>())
                        .putIfAbsent(String.valueOf(record.getDatasourceName()) + '\u0000' + record.getDatasourceType(), target);
            }
        }

        Map<String, DmDataLayerDO> layers = dmDataLayerService.getDmDataLayerList().stream()
                .filter(layer -> layer.getEngName() != null)
                .collect(Collectors.toMap(DmDataLayerDO::getEngName, layer -> layer, (first, second) -> first));
        Map<Long, DaDatasourceRespDTO> targetDatasources = new HashMap<>();
        Map<Long, SysUser> publishers = new HashMap<>();
        List<DmModelReleaseRespVO> rows = new ArrayList<>(models.size());
        for (DmModelRespVO model : models) {
            DmModelReleaseRespVO row = BeanUtils.toBean(model, DmModelReleaseRespVO.class);
            DmDataLayerDO layer = layers.get(model.getTableType());
            if (layer != null) {
                row.setDataLayerId(layer.getId());
                row.setDataLayerName(layer.getName());
            }
            DmModelMaterializedDO record = latestByModel.get(model.getId());
            row.setReleaseStatus(record == null ? PublishStatus.UNPUBLISHED.getCode() : record.getStatus());
            Map<String, Map<String, String>> targets = successfulTargets.get(model.getId());
            row.setReleaseDatabaseList(JSON.toJSONString(targets == null
                    ? Collections.emptyList() : targets.values()));
            if (record != null) {
                row.setMaterializedId(record.getId());
                // 当前发布记录没有版本快照，返回当前模型版本供列表展示。
                row.setReleaseVersion(model.getVersion());
                row.setLatestReleaseTime(record.getCreateTime());
                row.setTargetDbType(record.getDatasourceType());
                row.setTargetDatasourceId(record.getDatasourceId());
                row.setTargetDatasourceName(record.getDatasourceName());
                row.setPublisherName(record.getCreateBy());
                if (record.getDatasourceId() != null) {
                    DaDatasourceRespDTO datasource = targetDatasources.computeIfAbsent(record.getDatasourceId(),
                            daDatasourceApiService::getDatasourceById);
                    if (datasource != null && StringUtils.isNotBlank(datasource.getDatasourceConfig())) {
                        try {
                            row.setTargetDbName(JSONObject.parseObject(datasource.getDatasourceConfig()).getString("dbname"));
                        } catch (Exception ex) {
                            log.warn("无法读取发布目标库名, datasourceId={}", record.getDatasourceId());
                        }
                    }
                }
                if (record.getCreatorId() != null) {
                    SysUser publisher = publishers.computeIfAbsent(record.getCreatorId(), sysUserMapper::selectUserById);
                    if (publisher != null) {
                        row.setPublisherName(publisher.getNickName());
                        row.setPublisherPhone(publisher.getPhonenumber());
                    }
                }
            }
            rows.add(row);
        }
        return new PageResult<>(rows, modelPage.getTotal());
    }

    /** 兼容数仓分层下拉框传来的 ID；树节点直接传 treeTableType。 */
    private void normalizeReleaseLayerFilter(DmModelPageReqVO reqVO) {
        Long layerId = reqVO.getDataLayerId();
        if (layerId != null) {
            DmDataLayerDO layer = dmDataLayerService.getById(layerId);
            String type = layer == null ? "__NO_SUCH_LAYER__" : layer.getEngName();
            if (StringUtils.isBlank(reqVO.getTreeTableType())) {
                reqVO.setTreeTableType(type);
            } else if (!Arrays.asList(reqVO.getTreeTableType().split(",")).contains(type)) {
                reqVO.setTreeTableType("__NO_MATCH__");
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public Long createDmModel(DmModelSaveReqVO createReqVO) {
        if ((DmModelTableType.DIM.getCode().equals(createReqVO.getTableType()) || DmModelTableType.DWD.getCode().equals(createReqVO.getTableType()))
                && (createReqVO.getColumnList() == null || createReqVO.getColumnList().isEmpty()
                || !DmModelColumnFlag.YES.getCode().equals(createReqVO.getColumnList().get(0).getPkFlag())
                || !DmModelColumnCategory.PRIMARY_KEY.getCode().equals(createReqVO.getColumnList().get(0).getColumnCat()))) {
            throw new ServiceException("维度逻辑表和事实逻辑表的第一个字段必须为主键");
        }

        DmModelDO dmModelDO = BeanUtils.toBean(createReqVO, DmModelDO.class);
        //保存字段数据
        List<DmModelColumnDO> columnList = createReqVO.getColumnList() == null ? new ArrayList<>()
                : BeanUtils.toBean(createReqVO.getColumnList(), DmModelColumnDO.class);
        for (DmModelColumnDO dmModelColumnDO : columnList) {
            dmModelColumnDO.setId(null);
            dmModelColumnDO.setEntityId(dmModelDO.getEntityId());
            validateStandardReference(dmModelColumnDO);
            dmModelColumnDO.setModelId(dmModelDO.getId());
        }
        //处理日志
        dmModelLogService.createModelLog(dmModelDO, columnList);
//        // 字段保存后再同步维度关系，确保新增字段已取得数据库 ID；新建表字段和关联配置在同一事务中提交。
//        dmModelColumnLogicModelRelService.syncDimensionRelations(dmModelDO.getId(), columnList,
//                createReqVO.getColumnList(), dmModelDO.getVersion());
        return dmModelDO.getId();
    }

    private void validateStandardReference(DmModelColumnDO reqVO) {
        if (reqVO.getDataElemId() != null && reqVO.getDataElemCodeId() != null) {
            throw new ServiceException("标准数据元和标准代码表不能同时选择");
        }
        String name = reqVO.getEngName();
        Long length = DmModelColumnSizeUtils.precision(reqVO.getColumnType(), reqVO.getColumnLength(), name);
        Long scale = DmModelColumnSizeUtils.scale(reqVO.getColumnType(), length, reqVO.getColumnScale(), name);
        reqVO.setColumnLength(length);
        reqVO.setColumnScale(scale);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public Long createDmModelWithColumns(DmModelSaveWithColumnsReqVO reqVO) {
        DmModelSaveReqVO modelReqVO = reqVO.getModel();
        if ((DmModelTableType.DIM.getCode().equals(modelReqVO.getTableType()) || DmModelTableType.DWD.getCode().equals(modelReqVO.getTableType()))
                && (reqVO.getColumns().isEmpty()
                || !DmModelColumnFlag.YES.getCode().equals(reqVO.getColumns().get(0).getPkFlag())
                || !DmModelColumnCategory.PRIMARY_KEY.getCode().equals(reqVO.getColumns().get(0).getColumnCat()))) {
            throw new ServiceException("维度逻辑表和事实逻辑表的第一个字段必须为主键");
        }
        Long modelId = createDmModel(modelReqVO);
        List<DmModelColumnDO> savedColumns = new ArrayList<>();
        for (DmModelColumnSaveReqVO column : reqVO.getColumns()) {
            column.setId(null);
            column.setModelId(modelId);
            column.setEntityId(modelReqVO.getEntityId());
            column.setCreatorId(modelReqVO.getCreatorId());
            column.setCreateBy(modelReqVO.getCreateBy());
            column.setCreateTime(modelReqVO.getCreateTime());
            Long columnId = dmModelColumnService.createDmModelColumn(column);
            DmModelColumnDO savedColumn = BeanUtils.toBean(column, DmModelColumnDO.class);
            savedColumn.setId(columnId);
            savedColumns.add(savedColumn);
        }
        // 关联记录依赖字段主键，因此在原有字段循环全部完成后同步本次新增字段的关联。
        DmModelDO savedModel = dmModelMapper.selectById(modelId);
        dmModelColumnLogicModelRelService.syncDimensionRelations(modelId, savedColumns, reqVO.getColumns(),
                savedModel == null ? null : savedModel.getVersion());
        return modelId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public int updateDmModel(DmModelSaveReqVO updateReqVO) {
        validateDwsUpdate(updateReqVO);

        // 更新逻辑模型
        DmModelDO dmModelDO = BeanUtils.toBean(updateReqVO, DmModelDO.class);
        //保存字段数据
        List<DmModelColumnDO> columnList = BeanUtils.toBean(updateReqVO.getColumnList(), DmModelColumnDO.class);
        if (columnList != null) {
            for (DmModelColumnDO dmModelColumnDO : columnList) {
                validateStandardReference(dmModelColumnDO);
                dmModelColumnDO.setModelId(dmModelDO.getId());
            }
        }
        boolean modelUpdated = dmModelLogService.updateModelLog(dmModelDO, columnList, "2", true);
        return modelUpdated ? 1 : 0;
    }

    /** 汇总逻辑表编辑时只校验统计时效和原统计粒度组合的唯一性。 */
    private void validateDwsUpdate(DmModelSaveReqVO reqVO) {
        DmModelDO existing = dmModelMapper.selectById(reqVO.getId());
        if (existing == null || !DmModelTableType.DWS.getCode().equalsIgnoreCase(existing.getTableType())) {
            return;
        }
        if (StringUtils.isNotBlank(reqVO.getTableType())
                && !DmModelTableType.DWS.getCode().equalsIgnoreCase(reqVO.getTableType())) {
            throw new ServiceException("汇总逻辑表创建后不可修改表类型");
        }

        List<Long> grains = normalizeDwsGrains(dmModelCollectStatisticsRelService.list(
                        Wrappers.lambdaQuery(DmModelCollectStatisticsRelDO.class)
                                .eq(DmModelCollectStatisticsRelDO::getModelId, existing.getId()))
                .stream().map(DmModelCollectStatisticsRelDO::getEntityId).collect(Collectors.toList()));
        if (reqVO.getStatisticsEntityIds() != null
                && !grains.equals(normalizeDwsGrains(reqVO.getStatisticsEntityIds()))) {
            throw new ServiceException("汇总逻辑表统计粒度创建后不可修改");
        }

        String timeliness = reqVO.getDataTimeliness() == null
                ? existing.getDataTimeliness() : reqVO.getDataTimeliness();
        reqVO.setDataTimeliness(normalizeDwsTimeliness(timeliness));
        validateDwsUnique(reqVO.getDataTimeliness(), grains, existing.getId());
    }

    @Override
    public int removeDmModel(Collection<Long> idList) {
        // 已启用模型无论单删还是批量删除均不可删除，后端再次校验防止绕过前端。
        Map<String, Object> deleteCheck = checkBatchDelete(idList);
        List<Long> deletableIds = (List<Long>) deleteCheck.get("canDeleteIds");
        if (deletableIds.isEmpty()) {
            List<String> reasons = (List<String>) deleteCheck.get("cannotDeleteReasons");
            throw new ServiceException(reasons.isEmpty() ? "未找到可删除的逻辑模型，模型可能不存在或已被删除"
                    : "逻辑模型不可删除：" + String.join("；", reasons));
        }
        List<DmModelDO> records = dmModelMapper.selectBatchIds(deletableIds);
        //删除字段
        dmModelColumnService.removeByModelIds(deletableIds);
        //删除统计粒度关联表
        dmModelCollectStatisticsRelService.removeByModelIds(deletableIds);
        // 批量删除逻辑模型
        int deleted = 0;
        for (DmModelDO record : records) {
            int count = dmModelMapper.deleteById(record.getId());
            if (count > 0) activityRecorder.recordModel(record, DmRecentActivityOperationType.DELETE);
            deleted += count;
        }
        return deleted;
    }

    @Override
    public Map<String, Object> checkBatchDelete(Collection<Long> idList) {
        // 接口可能传入 Arrays.asList 等定长集合；在内部副本上筛选，不修改调用方集合。
        Set<Long> remainingIds = new LinkedHashSet<>(idList);
        List<Long> canDeleteIds = new ArrayList<>();
        List<String> cannotDeleteReasons = new ArrayList<>();
        int cannotDeleteCount = 0;

        //查询原子自指标,判断是否能删除
        List<DmMetricAtomicDO> dmMetricAtomicDOList = remainingIds.isEmpty() ? Collections.emptyList()
                : dmMetricAtomicService.list(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                        .select(DmMetricAtomicDO::getModelId)
                .in(DmMetricAtomicDO::getModelId, remainingIds));
        if (dmMetricAtomicDOList.size() > 0) {
            for (DmMetricAtomicDO dmMetricAtomicDO : dmMetricAtomicDOList) {
                if (remainingIds.remove(dmMetricAtomicDO.getModelId())) {
                    cannotDeleteCount++;
                    cannotDeleteReasons.add("模型[" + dmMetricAtomicDO.getModelId() + "]被原子指标引用，请先解除引用");
                }
            }
        }

        //查询业务限定自指标,判断是否能删除
        List<DmMetricBizConditionDO> dmMetricBizConditionDOList = remainingIds.isEmpty() ? Collections.emptyList()
                : dmMetricBizConditionService.list(Wrappers.lambdaQuery(DmMetricBizConditionDO.class)
                .select(DmMetricBizConditionDO::getModelId)
                .in(DmMetricBizConditionDO::getModelId, remainingIds));
        if (dmMetricBizConditionDOList.size() > 0) {
            for (DmMetricBizConditionDO metricBizConditionDO : dmMetricBizConditionDOList) {
                if (remainingIds.remove(metricBizConditionDO.getModelId())) {
                    cannotDeleteCount++;
                    cannotDeleteReasons.add("模型[" + metricBizConditionDO.getModelId() + "]被业务限定引用，请先解除引用");
                }
            }
        }

        for (DmModelDO model : remainingIds.isEmpty() ? Collections.<DmModelDO>emptyList() : dmModelMapper.selectBatchIds(remainingIds)) {
            if (DmModelStatus.ENABLED.getCode().equals(model.getStatus())) {
                cannotDeleteCount++;
                cannotDeleteReasons.add("模型[" + model.getId() + "]已启用，请先停用");
            } else {
                canDeleteIds.add(model.getId());
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("canDeleteCount", canDeleteIds.size());
        result.put("cannotDeleteCount", cannotDeleteCount);
        result.put("cannotDeleteReasons", cannotDeleteReasons);
        result.put("canDeleteIds", canDeleteIds);
        return result;
    }

    @Override
    public DmModelRespVO getDmModelById(Long id) {
        DmModelDO dmModelDO = this.getOne(Wrappers.lambdaQuery(DmModelDO.class)
                .select(DmModelDO::getTableType)
                .eq(DmModelDO::getId, id));
        if (dmModelDO == null) {
            throw new ServiceException("暂无数据");
        }
        MPJLambdaWrapperX<DmModelDO> lambdaWrapper = new MPJLambdaWrapperX();
        lambdaWrapper.eqIfPresent(DmModelDO::getId, id);

        //查询字段数量
        lambdaWrapper
                .selectAll(DmModelDO.class)
                .select("(SELECT COUNT(c.id)  FROM DM_MODEL_COLUMN c WHERE c.MODEL_ID = t.id AND c.DEL_FLAG ='0') AS columnCount")
                .selectAs(DmDataSectionDO::getName,"dataSectionName")
                .selectAs(DmDataSectionDO::getIcon,"dataSectionIcon")
                .selectAs(DmThemeDomainDO::getName,"themeDomainName")
                .selectAs(DmEntityDO::getName,"entityName")
                .select("u.NICK_NAME AS ownerName", "u.PHONENUMBER AS ownerPhone")
                .select("cu.NICK_NAME AS creatorName", "cu.PHONENUMBER AS creatorPhone")
                .select("uu.PHONENUMBER AS updateUserPhoneNumber");

        lambdaWrapper.leftJoin(DmDataSectionDO.class, "m", DmDataSectionDO::getId, DmModelDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, "e", DmThemeDomainDO::getId, DmModelDO::getThemeDomainId)
                .leftJoin(DmEntityDO.class, "n", DmEntityDO::getId, DmModelDO::getEntityId)
                .leftJoin("SYSTEM_USER u ON t.CONTACT = CAST(u.USER_ID AS VARCHAR(64)) AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu ON t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER uu ON t.UPDATER_ID = uu.USER_ID AND uu.DEL_FLAG = '0'")
                // 关联标准信息登记表，带出名称/编码/类型
                .select("doc.NAME AS documentName", "doc.CODE AS documentCode", "doc.TYPE AS documentType")
                .leftJoin("DP_DOCUMENT doc ON t.DOCUMENT_ID = doc.ID AND doc.DEL_FLAG = '0'");


        if (org.apache.commons.lang3.StringUtils.equals(DmModelTableType.DWS.getCode(), dmModelDO.getTableType())) {
            //指标数量
            lambdaWrapper.select("(SELECT COUNT(dmd.ID) FROM DM_METRIC_DERIVED dmd WHERE dmd.MODEL_ID = t.id AND dmd.DEL_FLAG = '0' ) AS metricCount");
            //statisticsStr 统计粒度,多个以逗号拼接
            String statisticsStrSql;
            String dbType = MasterDataSourceConfig.getDatabaseType();

            if (StringUtils.equals("mysql", dbType)) {
                statisticsStrSql = "(SELECT CONCAT('[', GROUP_CONCAT(DISTINCT CONCAT('{\"id\":\"', de.ID, '\",\"name\":\"', de.NAME, '\"}') ORDER BY de.NAME SEPARATOR ','), ']') "
                        + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                        + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                        + "WHERE r.MODEL_ID = t.ID AND r.DEL_FLAG = '0' "
                        + "HAVING COUNT(de.ID) > 0) AS statisticsStr";
            } else if (StringUtils.equalsAny(dbType, "kingbase8", "highgo")) {
                statisticsStrSql = "(SELECT '[' || STRING_AGG(DISTINCT '{\"id\":\"' || de.ID || '\",\"name\":\"' || de.NAME || '\"}', ',' ORDER BY '{\"id\":\"' || de.ID || '\",\"name\":\"' || de.NAME || '\"}') || ']' "
                        + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                        + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                        + "WHERE r.MODEL_ID = t.ID AND r.DEL_FLAG = '0' "
                        + "HAVING COUNT(de.ID) > 0) AS statisticsStr";
            } else {
                statisticsStrSql = "(SELECT '[' || LISTAGG('{\"id\":\"' || de.ID || '\",\"name\":\"' || de.NAME || '\"}', ',') WITHIN GROUP (ORDER BY de.NAME) || ']' "
                        + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                        + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                        + "WHERE r.MODEL_ID = t.ID AND r.DEL_FLAG = '0' "
                        + "HAVING COUNT(de.ID) > 0) AS statisticsStr";
            }
            lambdaWrapper.select(statisticsStrSql);
        }
        DmModelRespVO result = dmModelMapper.selectJoinOne(DmModelRespVO.class,lambdaWrapper);
        if (result != null) {
            List<DmModelMaterializedDO> records = dmModelMaterializedMapper.selectByModelIdsNewestFirst(Collections.singleton(id));
            result.setReleaseStatus(records.isEmpty()
                    ? PublishStatus.UNPUBLISHED.getCode() : records.get(0).getStatus());
            if (StringUtils.equals(DmModelTableType.DWS.getCode(), dmModelDO.getTableType())) {
                //查询统计粒度字段
                result.setStatisticsColumnList(dmEntityService.listColumnByModelId(id));
                //查询派生字段
                result.setMetricColumnList(dmMetricDerivedService.listColumnByModelId(id));
            }
        }
        return result;
    }

    @Override
    public List<DmModelDO> getDmModelList() {
        return dmModelMapper.selectList();
    }

    @Override
    public Map<Long, DmModelDO> getDmModelMap() {
        List<DmModelDO> dmModelList = dmModelMapper.selectList();
        return dmModelList.stream().collect(Collectors.toMap(DmModelDO::getId, dmModelDO -> dmModelDO,
                // 保留已存在的值
                (existing, replacement) -> existing));
    }

    @Override
    public Boolean updateStatus(Long id, String status) {
        boolean updated = this.update(Wrappers.lambdaUpdate(DmModelDO.class)
                .eq(DmModelDO::getId, id)
                .set(DmModelDO::getStatus, status));
        if (updated) activityRecorder.recordModel(dmModelMapper.selectById(id), DmRecentActivityOperationType.UPDATE);
        return updated;
    }

    @Override
    public Boolean unbindDocument(Long id, Long documentId, Long updatorId, String updateBy, Date updateTime) {
        // 校验逻辑模型是否存在
        DmModelDO model = dmModelMapper.selectById(id);
        if (model == null) {
            throw new ServiceException("逻辑模型不存在");
        }
        // 防御性校验：确保该逻辑模型当前确实关联了指定的数据标准，避免误解除
        if (documentId != null && !documentId.equals(model.getDocumentId())) {
            throw new ServiceException("该逻辑模型未关联当前数据标准，无需解除");
        }
        // 使用 UpdateWrapper 显式将 DOCUMENT_ID 置空（全局 field-strategy 为 not_empty，updateById 无法置空 null 字段）。
        // 注意：BaseEntity 中字段名为 updaterId（一个d），getter 为 getUpdatorId（两个d），LambdaUpdateWrapper 无法解析其 lambda 缓存，
        // 因此统一使用字符串列名，避免 lambda 缓存问题。
        boolean updated = this.update(new UpdateWrapper<DmModelDO>()
                .eq("ID", id)
                .set("DOCUMENT_ID", null)
                .set("UPDATER_ID", updatorId)
                .set("UPDATE_BY", updateBy)
                .set("UPDATE_TIME", updateTime));
        if (updated) activityRecorder.recordModel(model, DmRecentActivityOperationType.UPDATE);
        return updated;
    }

    @Override
    public List<TreeData> getDwsCatTree() {
        return getDataSectionThemeDomainTree(DmModelTableType.DWS.getCode());
    }

    @Override
    public List<TreeData> getDimCatTree() {
        return getDataSectionThemeDomainTree(DmModelTableType.DIM.getCode());
    }

    @Override
    public List<TreeData> getDwdCatTree() {
        return getDataSectionThemeDomainTree(DmModelTableType.DWD.getCode());
    }

    @Override
    public List<TreeData> getTree() {
        List<DmCategoryCountDO> counts = categoryCountService.countReleaseModels();
        List<TreeData> roots = new ArrayList<>();
        roots.add(TreeData.builder().name("按数据板块").type(DmModelTreeNodeType.DATA_SECTION.getCode())
                .children(getDataSectionThemeDomainTree(null, counts)).build());

        List<TreeData> layerChildren = new ArrayList<>();
        layerChildren.add(TreeData.builder().name("公共层").type(DmModelTreeNodeType.COMMON.getCode())
                .otherData(JSONObject.of("tableType", String.join(",", DmModelTableType.DIM.getCode(),
                        DmModelTableType.DWD.getCode(), DmModelTableType.DWS.getCode())))
                .children(Arrays.asList(
                TreeData.builder().name(DmModelTableType.DIM.getLayerName() + " / " + DmModelTableType.DIM.getCode())
                        .type(DmModelTableType.DIM.getCode())
                        .otherData(JSONObject.of("tableType", DmModelTableType.DIM.getCode()))
                        .children(getDataSectionThemeDomainTree(DmModelTableType.DIM.getCode(), counts)).build(),
                TreeData.builder().name(DmModelTableType.DWD.getLayerName() + " / " + DmModelTableType.DWD.getCode())
                        .type(DmModelTableType.DWD.getCode())
                        .otherData(JSONObject.of("tableType", DmModelTableType.DWD.getCode()))
                        .children(getDataSectionThemeDomainTree(DmModelTableType.DWD.getCode(), counts)).build(),
                TreeData.builder().name(DmModelTableType.DWS.getLayerName() + " / " + DmModelTableType.DWS.getCode())
                        .type(DmModelTableType.DWS.getCode())
                        .otherData(JSONObject.of("tableType", DmModelTableType.DWS.getCode()))
                        .children(getDataSectionThemeDomainTree(DmModelTableType.DWS.getCode(), counts)).build())).build());
        for (TreeData layerNode : layerChildren) {
            if (DmModelTreeNodeType.COMMON.getCode().equals(layerNode.getType())) {
                for (TreeData child : layerNode.getChildren()) {
                    if (child.getOtherData() != null && child.getOtherData().get("tableType") != null) {
                        markLayerContext(child.getChildren(), String.valueOf(child.getOtherData().get("tableType")));
                    }
                }
            }
        }
        roots.add(TreeData.builder().name("按数仓分层").type(DmModelTreeNodeType.DATA_LAYER.getCode()).children(layerChildren).build());
        DmCategoryCountUtils.fill(roots, counts, null);
        TreeData.generateCatTreeIds(roots);
        return roots;
    }

    private void markLayerContext(List<TreeData> nodes, String tableType) {
        if (nodes == null) {
            return;
        }
        for (TreeData node : nodes) {
            if (node.getOtherData() != null) {
                node.getOtherData().put("tableType", tableType);
            }
            markLayerContext(node.getChildren(), tableType);
        }
    }

    /**
     * 组装数据板块、主题域两级类目树。
     */
    private List<TreeData> getDataSectionThemeDomainTree(String tableType) {
        return getDataSectionThemeDomainTree(tableType, categoryCountService.countModels());
    }

    private List<TreeData> getDataSectionThemeDomainTree(String tableType, List<DmCategoryCountDO> counts) {
        //获取所有有效的版本
        List<DmDataSectionRespDTO> dataSectionList = dmDataSectionService.listValid();
        if (CollectionUtils.isEmpty(dataSectionList)) {
            return Lists.newArrayList();
        }
        //组装来源系统数据分类树
        Map<Long, TreeData> treeDataMap = dataSectionList.stream()
                .collect(Collectors.toMap(k -> k.getId(), v -> TreeData.builder()
                        .name(v.getName())
                        .otherData(JSONObject.of("dataSectionId", v.getId()))
                        .type("1")
                        .build()));
        //获取所有有效的主题域
        List<DmThemeDomainRespDTO> dataDomainList = dmThemeDomainService.listValid();

        //主题域map
        Map<Long, TreeData> treeDataDomainIdMap = dataDomainList.stream()
                .collect(Collectors.toMap(k -> k.getId(), v -> TreeData.builder()
                        .name(v.getName())
                        .otherData(JSONObject.of("dataSectionId", v.getDataSectionId(),
                                "themeDomainId", v.getId(), "themeDomainCode", v.getLevelCode(),
                                "themeDomainParentId", v.getParentId()))
                        .type("2")
                        .build()));

        //组装主题域数据
        if (dataDomainList.size() > 0) {
            for (DmThemeDomainRespDTO dmThemeDomainRespDTO : dataDomainList) {
                TreeData treeData = treeDataDomainIdMap.get(dmThemeDomainRespDTO.getParentId());
                if (treeData == null) {
                    //如果为根目录的主题域则将主题域组装到板块上
                    TreeData dataSectionTreeData = treeDataMap.get(dmThemeDomainRespDTO.getDataSectionId());
                    if(dataSectionTreeData!=null){
                        List<TreeData> dataSectionChildren = dataSectionTreeData.getChildren();
                        if (dataSectionChildren == null) {
                            dataSectionChildren = new ArrayList<>();
                            dataSectionTreeData.setChildren(dataSectionChildren);
                        }
                        dataSectionChildren.add(treeDataDomainIdMap.get(dmThemeDomainRespDTO.getId()));
                    }
                    continue;
                }
                List<TreeData> children = treeData.getChildren();
                if (children == null) {
                    children = new ArrayList<>();
                    treeData.setChildren(children);
                }
                children.add(treeDataDomainIdMap.get(dmThemeDomainRespDTO.getId()));
            }
        }
        DmCategoryCountUtils.fill(treeDataMap.values(), counts, tableType);
        TreeData.generateCatTreeIds(treeDataMap.values());
        return new ArrayList<>(treeDataMap.values());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveDws(DmModelDwsSaveReqVO reqVO) {
        List<Long> grains = normalizeDwsGrains(reqVO.getStatisticsEntityIds());
        String timeliness = normalizeDwsTimeliness(reqVO.getDataTimeliness());
        reqVO.setStatisticsEntityIds(grains);
        reqVO.setDataTimeliness(timeliness);
        validateDwsUnique(timeliness, grains, null);

        DmModelDO dictType = BeanUtils.toBean(reqVO, DmModelDO.class);
        //数据时效 1:天 ds 2：小时 hh 3：分钟 mm
        String dataTimeliness = reqVO.getDataTimeliness();

        List<DmModelColumnDO> saveModelColumnList=new ArrayList<>();
        //生成时间字段
        saveModelColumnList.add(DmModelColumnDO.builder()
                .cnName("统计日期")
                .engName(getEngNameByDataTimeliness(dataTimeliness))
                .columnType("DATE")
                .pkFlag("1")
                .nullableFlag("1")
                .columnCat("3")
                .sortOrder(1L)
                .description("汇总数据所属业务日期")
                .build());

        //获取指定统计粒度实体列表数据
        List<DmEntityDO> dmEntityDOList = dmEntityService.list(Wrappers.lambdaQuery(DmEntityDO.class)
                .in(DmEntityDO::getId, reqVO.getStatisticsEntityIds()));

        //字段列表
        Long sortOrder = 2L;
        for (DmEntityDO dmEntityDO : dmEntityDOList) {
            saveModelColumnList.add(DmModelColumnDO.builder()
                    .entityId(dmEntityDO.getId())
                    .cnName(dmEntityDO.getName() + "编码")
                    .engName(dmEntityDO.getEngName().toLowerCase() + "_id")
                    .columnType("VARCHAR2")
                    .columnLength(32L)
                    .pkFlag("1")
                    .nullableFlag("1")
                    .columnCat("1")
                    .sortOrder(sortOrder)
                    .description(dmEntityDO.getDescription())
                    .build());
            sortOrder++;
        }
        // 统一创建模型、字段及初始版本日志，由日志服务回填模型主键。
        dmModelLogService.createModelLog(dictType, saveModelColumnList);

        // 模型创建成功后再保存统计粒度关联，确保使用已入库的模型主键。
        List<DmModelCollectStatisticsRelDO> modelCollectStatisticsRelDOList = new ArrayList<>();
        for (Long statisticsEntityId : reqVO.getStatisticsEntityIds()) {
            modelCollectStatisticsRelDOList.add(DmModelCollectStatisticsRelDO.builder()
                    .modelId(dictType.getId())
                    .entityId(statisticsEntityId)
                    .build());
        }
        dmModelCollectStatisticsRelService.saveBatch(modelCollectStatisticsRelDOList);
        //新增log
        List<DmModelCollectStatisticsRelLogDO> dmModelCollectStatisticsRelLogDOList = BeanUtils.toBean(modelCollectStatisticsRelDOList, DmModelCollectStatisticsRelLogDO.class);
        for (DmModelCollectStatisticsRelLogDO dmModelCollectStatisticsRelLogDO : dmModelCollectStatisticsRelLogDOList) {
            dmModelCollectStatisticsRelLogDO.setId(null);
        }
        dmModelCollectStatisticsRelLogService.saveBatch(dmModelCollectStatisticsRelLogDOList);
        return dictType.getId();
    }

    @Override
    @Transactional(readOnly = true)
    public DmModelDwsMatchRespVO matchDws(DmModelDwsMatchReqVO reqVO) {
        List<Long> grains = normalizeDwsGrains(reqVO.getStatisticsEntityIds());
        String timeliness = normalizeDwsTimeliness(reqVO.getDataTimeliness());
        List<DmModelDO> matches = dmModelMapper.selectDwsByTimelinessAndGrains(timeliness, grains, grains.size(), null);
        if (matches.size() > 1) {
            throw new ServiceException("当前统计时效和统计粒度对应多张汇总逻辑表，请先处理重复数据");
        }
        return matches.isEmpty() ? null : BeanUtils.toBean(matches.get(0), DmModelDwsMatchRespVO.class);
    }

    private void validateDwsUnique(String timeliness, List<Long> grains, Long excludeModelId) {
        if (!dmModelMapper.selectDwsByTimelinessAndGrains(timeliness, grains, grains.size(), excludeModelId).isEmpty()) {
            throw new ServiceException("当前统计时效和统计粒度的组合已存在！");
        }
    }

    /**
     * 判断业务实体在指定分层、指定数据时效下是否已创建逻辑模型。
     * 编辑场景传入当前模型ID时排除自身，避免把当前模型判为重复建模。
     * 逻辑删除由 DM_MODEL 的 DEL_FLAG 自动过滤，无需额外处理。
     */
    @Override
    @Transactional(readOnly = true)
    public Boolean hasCreatedModel(String tableType, Long entityId, String dataTimeliness, Long id) {
        if (entityId == null) {
            return Boolean.FALSE;
        }
        String normalizedTableType = StringUtils.isBlank(tableType) ? null : tableType.trim().toUpperCase();
        String normalizedTimeliness = StringUtils.isBlank(dataTimeliness) ? null : dataTimeliness.trim();
        long count = this.count(Wrappers.lambdaQuery(DmModelDO.class)
                .eq(DmModelDO::getEntityId, entityId)
                .eq(normalizedTableType != null, DmModelDO::getTableType, normalizedTableType)
                .eq(normalizedTimeliness != null, DmModelDO::getDataTimeliness, normalizedTimeliness)
                .ne(id != null, DmModelDO::getId, id));
        return count > 0;
    }

    /**
     * 校验并规范化 DWS 统计粒度，用于新增、编辑校验和汇总表匹配。
     * 此处只校验 ID 格式，不校验对应实体是否存在。
     *
     * @param grains 统计粒度实体 ID 列表
     * @return 去重并升序排列后的统计粒度 ID 列表
     */
    static List<Long> normalizeDwsGrains(List<Long> grains) {
        if (grains == null || grains.isEmpty()) throw new ServiceException("统计粒度不能为空！");
        if (grains.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ServiceException("统计粒度ID必须为有效的正整数");
        }
        return grains.stream().distinct().sorted().collect(Collectors.toList());
    }

    /**
     * 校验并规范化 DWS 统计时效，用于组合唯一性校验和汇总表匹配。
     * 拒绝空值，去除首尾空白，仅接受现有统计时效编码：1（天）、2（小时）、3（分钟）。
     *
     * @param timeliness 统计时效编码
     * @return 去除首尾空白后的合法统计时效编码
     */
    static String normalizeDwsTimeliness(String timeliness) {
        if (StringUtils.isBlank(timeliness)) throw new ServiceException("统计时效不能为空！");
        String value = timeliness.trim();
        if (!Arrays.asList("1", "2", "3").contains(value)) {
            throw new ServiceException("统计时效无效，请选择天、小时或分钟");
        }
        return value;
    }

    String getEngNameByDataTimeliness(String dataTimeliness){
        switch (dataTimeliness) {
            case "1":
                return "ds";
            case "2":
                return "hh";
            case "3":
                return "mm";
        }
        throw new ServiceException("暂无匹配的数据时效");
    }

    /** 根据当前实体关系生成默认字段和维度关联，仅预览不落库。 */
    @Override
    @Transactional(readOnly = true)
    public DmModelGenerateColumnsRespVO generateDefaultColumns(DmModelGenerateColumnsReqVO req) {
        DmEntityDO entity = entityMapper.selectById(req.getEntityId());
        requireEntity(entity);
        if (!("DIM".equals(req.getTableType()) && "1".equals(entity.getEntityType()))
                && !("DWD".equals(req.getTableType()) && "2".equals(entity.getEntityType()))) {
            throw new ServiceException("逻辑表类型与业务实体类型不匹配");
        }
        if (req.getModelId() != null) {
            DmModelDO current = dmModelMapper.selectById(req.getModelId());
            if (current == null || !Objects.equals(current.getEntityId(), req.getEntityId())
                    || !Objects.equals(current.getTableType(), req.getTableType())) {
                throw new ServiceException("当前逻辑表与业务实体或表类型不匹配");
            }
        }
        DmModelGenerateColumnsRespVO result = new DmModelGenerateColumnsRespVO();
        Set<String> names = new HashSet<>();
        // 主键由现有页面生成；将其名称先加入集合，后续默认字段重名时可在预览阶段直接报错。
        names.add(code(entity) + "_id");
        List<DmEntityRelDO> relations = entityRelMapper.selectList(Wrappers.lambdaQuery(DmEntityRelDO.class)
                .eq(DmEntityRelDO::getSourceEntityId, entity.getId())
                .eq(DmEntityRelDO::getValidFlag, true).orderByAsc(DmEntityRelDO::getId));
        Map<Long, DmEntityDO> targets = entities(relations.stream().map(DmEntityRelDO::getTargetEntityId).collect(Collectors.toList()));
        List<Long> relatedEntityIds = targets.values().stream()
                .filter(e -> "1".equals(e.getEntityType()) || "2".equals(e.getEntityType()))
                .map(DmEntityDO::getId).collect(Collectors.toList());
        // DIM、DWD 均可作为关联目标；失效数据仍参与匹配，已删除数据由逻辑删除过滤。
        Map<Long, List<DmModelDO>> dimensions = new HashMap<>();
        if (!relatedEntityIds.isEmpty()) {
            List<DmModelDO> models = dmModelMapper.selectList(Wrappers.lambdaQuery(DmModelDO.class)
                    .in(DmModelDO::getEntityId, relatedEntityIds).in(DmModelDO::getTableType, "DIM", "DWD")
                    .ne(req.getModelId() != null, DmModelDO::getId, req.getModelId())
                    .eq(entity.getDataSectionId() != null, DmModelDO::getDataSectionId, entity.getDataSectionId()));
            dimensions = models.stream().collect(Collectors.groupingBy(DmModelDO::getEntityId));
        }
        Set<Long> seen = new HashSet<>();
        for (DmEntityRelDO rel : relations) {
            DmEntityDO target = targets.get(rel.getTargetEntityId());
            if (target == null) {
                continue;
            }
            // 业务对象、业务活动均生成关联 ID；同一目标实体即使有多条关系也只生成一个字段。
            if (!("1".equals(target.getEntityType()) || "2".equals(target.getEntityType()))
                    || !seen.add(target.getId())) continue;
            String generationType = "1".equals(target.getEntityType()) ? "RELATED_OBJECT_ID" : "RELATED_ACTIVITY_ID";
            DmModelGenerateColumnsRespVO.Column column = column(entity, target, generationType, code(target) + "_id", target.getName() + "ID");
            column.setSourceRelationId(rel.getId());
            column.setColumnType("NUMBER");
            column.setColumnLength(19L);
            column.setColumnScale(0L);
            column.setColumnCat("2");
            List<DmModelDO> matches = dimensions.getOrDefault(target.getId(), Collections.emptyList());
            column.setDimensionCandidateCount(matches.size());
            column.setDimensionMatchStatus(matches.isEmpty() ? "NO_MATCH" : matches.size() == 1 ? "MATCHED" : "MULTIPLE_MATCHES");
            // 唯一 DIM/DWD 逻辑表可以默认关联；零个或多个候选仅返回 ID 字段，交由用户明确选择。
            if (matches.size() == 1) {
                DmModelColumnLogicModelRelSaveReqVO relation = new DmModelColumnLogicModelRelSaveReqVO();
                relation.setDimEntityId(target.getId());
                relation.setDimModelId(matches.get(0).getId());
                relation.setDimensionName(matches.get(0).getModelComment());
                relation.setEntityName(target.getName());
                relation.setDimensionRole(target.getName());
                column.getDimensionRelations().add(relation);
            } else {
                result.getWarnings().add(target.getName() + (matches.isEmpty() ? "暂无可关联维度" : "存在多个维度，请手动选择"));
            }
            add(result, names, column);
        }
        // 事实表的时间字段由业务活动类型决定：事件本身一个时间，流程按包含事件生成时间并补总起止时间。
        if ("DWD".equals(req.getTableType())) {
            if ("1".equals(entity.getBusinessType())) {
                add(result, names, column(entity, entity, "EVENT_TIME", code(entity) + "_time", entity.getName() + "时间"));
            } else if ("2".equals(entity.getBusinessType())) {
                List<DmEntityFlowEventRelDO> events = flowEventMapper.selectList(Wrappers.lambdaQuery(DmEntityFlowEventRelDO.class)
                        .eq(DmEntityFlowEventRelDO::getFlowEntityId, entity.getId()).eq(DmEntityFlowEventRelDO::getValidFlag, true)
                        .orderByAsc(DmEntityFlowEventRelDO::getSortOrder, DmEntityFlowEventRelDO::getId));
                Map<Long, DmEntityDO> eventEntities = entities(events.stream().map(DmEntityFlowEventRelDO::getEventEntityId).collect(Collectors.toList()));
                for (DmEntityFlowEventRelDO eventRel : events) {
                    DmEntityDO event = eventEntities.get(eventRel.getEventEntityId());
                    requireEntity(event);
                    if (!"2".equals(event.getEntityType()) || !"1".equals(event.getBusinessType())) throw new ServiceException("流程包含的实体不是业务事件");
                    DmModelGenerateColumnsRespVO.Column column = column(entity, event, "EVENT_TIME", code(event) + "_time", event.getName() + "时间");
                    column.setSourceRelationId(eventRel.getId());
                    add(result, names, column);
                }
                add(result, names, column(entity, entity, "FLOW_BEGIN_TIME", "event_begin_time", "业务流程总开始时间"));
                add(result, names, column(entity, entity, "FLOW_END_TIME", "event_end_time", "业务流程总结束时间"));
            } else throw new ServiceException("不支持的业务活动类型");
        }
        return result;
    }

    private Map<Long, DmEntityDO> entities(List<Long> ids) {
        if (ids.isEmpty()) return Collections.emptyMap();
        return entityMapper.selectBatchIds(new HashSet<>(ids)).stream().collect(Collectors.toMap(DmEntityDO::getId, e -> e));
    }

    private void requireEntity(DmEntityDO entity) {
        // 有效状态不影响建模，仅排除不存在或已逻辑删除的实体。
        if (entity == null) throw new ServiceException("业务实体不存在或已删除");
    }

    private String code(DmEntityDO entity) {
        String code = entity.getEngName() == null ? "" : entity.getEngName().trim().toLowerCase(Locale.ROOT);
        if (!code.matches("[a-z][a-z0-9_]*")) throw new ServiceException("业务实体编码不符合字段命名规则：" + entity.getName());
        return code;
    }

    private DmModelGenerateColumnsRespVO.Column column(DmEntityDO owner, DmEntityDO source, String kind, String name, String comment) {
        DmModelGenerateColumnsRespVO.Column column = new DmModelGenerateColumnsRespVO.Column();
        column.setGenerationType(kind);
        column.setSourceEntityId(source.getId());
        column.setEntityId(owner.getId());
        column.setEngName(name);
        column.setCnName(comment);
        // 时间字段沿用现有 DATE 类型及类别编码，不增加新的字段类型或字典值。
        column.setColumnType("DATE");
        column.setColumnCat("4");
        column.setPkFlag("0");
        column.setNullableFlag("0");
        column.setDimensionMatchStatus("NOT_APPLICABLE");
        column.setDimensionRelations(new ArrayList<>());
        return column;
    }

    private void add(DmModelGenerateColumnsRespVO result, Set<String> names, DmModelGenerateColumnsRespVO.Column column) {
        if (!names.add(column.getEngName())) throw new ServiceException("自动生成字段名称冲突：" + column.getEngName());
        // 页面主键占首位，因此生成字段排序从第二位开始。
        column.setSortOrder((long) result.getColumns().size() + 2);
        result.getColumns().add(column);
    }
}
