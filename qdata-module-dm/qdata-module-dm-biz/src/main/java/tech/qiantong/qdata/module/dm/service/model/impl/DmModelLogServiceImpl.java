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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityOperationType;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.*;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelColumnRelLogMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelLogMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.dm.IDmThemeDomainService;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricDerivedService;
import tech.qiantong.qdata.module.dm.service.model.*;
import tech.qiantong.qdata.module.dm.service.recentActivity.DmRecentActivityRecorder;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 逻辑模型-日志Service业务层处理
 *
 * @author FXB
 * @date 2026-10-12
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmModelLogServiceImpl extends ServiceImpl<DmModelLogMapper, DmModelLogDO> implements IDmModelLogService {
    @Resource
    private DmRecentActivityRecorder activityRecorder;

    @Resource
    private DmModelLogMapper dmModelLogMapper;

    @Resource
    private DmModelMapper dmModelMapper;

    @Resource
    private DmModelColumnRelLogMapper dmModelColumnRelLogMapper;

    @Resource
    private IDmModelColumnService dmModelColumnService;

    @Resource
    private IDmModelColumnLogService dmModelColumnLogService;

    @Resource
    private IDmModelColumnRelLogService dmModelColumnRelLogService;

    @Resource
    private IDmMetricDerivedService dmMetricDerivedService;

    @Resource
    private IDmEntityService dmEntityService;

    @Resource
    private IDmThemeDomainService dmThemeDomainService;

    @Resource
    private IDmModelColumnLogicModelRelService dmModelColumnLogicModelRelService;

    @Resource
    private IDmModelColumnLogicModelRelLogService dmModelColumnLogicModelRelLogService;

    @Override
    public Boolean createModelLog(DmModelDO dmModel, List<DmModelColumnDO> dmModelColumnList) {
        // 先创建模型并回填主键，模型及字段的初始版本统一从 1 开始。
        dmModel.setVersion(1L);
        if (dmModelMapper.insert(dmModel) <= 0) {
            throw new ServiceException("创建模型失败");
        }
        Long modelId = dmModel.getId();
        List<DmModelColumnLogDO> columnLogs = new ArrayList<>();
        List<DmModelColumnRelLogDO> columnRelLogs = new ArrayList<>();
        List<DmModelColumnLogicModelRelDO> columnLogicModelRel = new ArrayList<>();
        List<DmModelColumnLogicModelRelLogDO> columnLogicModelRelLogs = new ArrayList<>();

        for (DmModelColumnDO modelColumn : dmModelColumnList) {
            modelColumn.setModelId(modelId);
            modelColumn.setVersion(1L);
            if (!dmModelColumnService.save(modelColumn)) {
                throw new ServiceException("创建模型字段失败：" + modelColumn.getEngName());
            }

            // 保存完整字段快照，包括分类分级、数据元等属性，日志使用独立主键。
            DmModelColumnLogDO columnLog = BeanUtils.toBean(modelColumn, DmModelColumnLogDO.class);
            columnLog.setId(null);
            columnLog.setColumnId(modelColumn.getId());
            columnLogs.add(columnLog);

            // 关联快照使用已入库的字段主键，记录模型与字段的初始版本对应关系。
            columnRelLogs.add(DmModelColumnRelLogDO.builder()
                    .modelId(modelId)
                    .modelVersion(dmModel.getVersion())
                    .columnId(modelColumn.getId())
                    .columnVersion(modelColumn.getVersion())
                    .validFlag(Boolean.TRUE)
                    .build());

            // 保存属性信息维度逻辑模型关联关系及其版本日志。
            List<DmModelColumnLogicModelRelDO> dimensionRelations = modelColumn.getDimensionRelations();
            if (dimensionRelations == null || dimensionRelations.isEmpty()) {
                continue;
            }
            for (DmModelColumnLogicModelRelDO dimensionRelation : dimensionRelations) {
                if (dimensionRelation == null) {
                    continue;
                }
                dimensionRelation.setModelId(modelId);
                dimensionRelation.setColumnId(modelColumn.getId());
                dimensionRelation.setVersion(modelColumn.getVersion());
                dimensionRelation.setValidFlag(Boolean.TRUE);
                dimensionRelation.setDelFlag(Boolean.FALSE);
                columnLogicModelRel.add(dimensionRelation);
                columnLogicModelRelLogs.add(DmModelColumnLogicModelRelLogDO.builder()
                        .version(modelColumn.getVersion())
                        .columnId(modelColumn.getId())
                        .modelId(modelId)
                        .logicModelId(dimensionRelation.getLogicModelId())
                        .logicModelName(dimensionRelation.getLogicModelName())
                        .validFlag(Boolean.TRUE)
                        .build());
            }
        }
        if (!columnLogs.isEmpty() && !dmModelColumnLogService.saveBatch(columnLogs)) {
            throw new ServiceException("保存模型字段版本日志失败");
        }

        // 创建流程仅记录新增数量；即使没有字段，也保留模型初始版本日志。
        DmModelLogDO modelLog = BeanUtils.toBean(dmModel, DmModelLogDO.class);
        modelLog.setId(null);
        modelLog.setModelId(modelId);
        modelLog.setUpdateType("1");
        modelLog.setColumnCount(Integer.valueOf(dmModelColumnList.size()).longValue());
        modelLog.setUpdateMsg("新增" + dmModelColumnList.size());
        if (!this.save(modelLog)) {
            throw new ServiceException("保存模型版本日志失败");
        }
        if (!columnRelLogs.isEmpty() && !dmModelColumnRelLogService.saveBatch(columnRelLogs)) {
            throw new ServiceException("保存模型字段关联版本日志失败");
        }

        if (!columnLogicModelRel.isEmpty() && !dmModelColumnLogicModelRelService.saveBatch(columnLogicModelRel)) {
            throw new ServiceException("保存模型字段关联版本日志失败");
        }

        if (!columnLogicModelRelLogs.isEmpty() && !dmModelColumnLogicModelRelLogService.saveBatch(columnLogicModelRelLogs)) {
            throw new ServiceException("保存模型字段关联版本日志失败");
        }
        activityRecorder.recordModel(dmModelMapper.selectById(modelId), DmRecentActivityOperationType.CREATE);
        return Boolean.TRUE;
    }

    @Override
    public Boolean updateModelLog(DmModelDO dmModel, List<DmModelColumnDO> dmModelColumnList, String updateType) {
        return this.updateModelLog(dmModel, dmModelColumnList, updateType, true);
    }

    @Override
    public Boolean updateModelLog(DmModelDO dmModel, List<DmModelColumnDO> dmModelColumnList, String updateType, Boolean changeColumn) {
        Long id = dmModel.getId();
        List<DmModelColumnDO> oldColumnList = dmModelColumnService.list(Wrappers.lambdaQuery(DmModelColumnDO.class)
                .eq(DmModelColumnDO::getModelId, id));
        // 批量回填旧字段的有效维度关联，确保字段变更比较包含关联配置。
        if (!oldColumnList.isEmpty()) {
            List<DmModelColumnLogicModelRelDO> oldDimensionRelations = dmModelColumnLogicModelRelService.list(
                    Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class)
                            .eq(DmModelColumnLogicModelRelDO::getModelId, id)
                            .eq(DmModelColumnLogicModelRelDO::getValidFlag, Boolean.TRUE));
            Map<Long, List<DmModelColumnLogicModelRelDO>> relationsByColumnId = oldDimensionRelations.stream()
                    .collect(Collectors.groupingBy(DmModelColumnLogicModelRelDO::getColumnId));
            for (DmModelColumnDO oldColumn : oldColumnList) {
                oldColumn.setDimensionRelations(relationsByColumnId.getOrDefault(oldColumn.getId(), Collections.emptyList()));
            }
        }
        Map<String, DmModelColumnDO> existingColumns = oldColumnList.stream()
                .collect(Collectors.toMap(DmModelColumnDO::getEngName, column -> column));
        Map<Long, DmModelColumnDO> idMapColumns = oldColumnList.stream()
                .collect(Collectors.toMap(DmModelColumnDO::getId, column -> column));
        Boolean isChange = false;
        //获取模型的老数据
        DmModelDO oldDmModelDO = dmModelMapper.selectById(id);
        if (!oldDmModelDO.equals(dmModel)) {
            isChange = true;
        }
        // 修改数独立统计，避免后续新增字段日志混入修改数量。
        int modifiedColumnCount = 0;
        List<DmModelColumnDO> newColumns = new ArrayList<>();
        List<DmModelColumnLogDO> columnLogs = new ArrayList<>();
        List<DmModelColumnLogicModelRelDO> columnLogicModelRels = new ArrayList<>();
        List<DmModelColumnLogicModelRelLogDO> columnLogicModelRelLogs = new ArrayList<>();
        if (changeColumn && dmModelColumnList != null) {
            for (DmModelColumnDO modelColumn : dmModelColumnList) {
                // 移除已匹配的字段，剩余记录即为来源表中已不存在的字段。
                DmModelColumnDO existingColumn = existingColumns.remove(modelColumn.getEngName());
                if (existingColumn == null && modelColumn.getId() != null) {
                    //根据id进行匹配
                    existingColumn = idMapColumns.get(modelColumn.getId());
                    if (existingColumn != null) {
                        existingColumns.remove(existingColumn.getEngName());
                    }
                }
                if (existingColumn == null) {
                    isChange = true;
                    newColumns.add(modelColumn);
                    continue;
                }

                //判断数据是否相同
                if (modelColumn.equals(existingColumn)) {
                    continue;
                }
                //获取当前最大的版本
                Long currentVersion = dmModelColumnLogService.getMaxVersionByColumnId(existingColumn.getId());
                //新版本
                Long newVersion = currentVersion + 1;
                // 仅更新来源元数据，保留字段 ID、数据元及分类分级；显式写入空值以清除旧长度和默认值。
                boolean updated = dmModelColumnService.update(Wrappers.lambdaUpdate(DmModelColumnDO.class)
                        .eq(DmModelColumnDO::getId, existingColumn.getId())
                        .set(DmModelColumnDO::getVersion, newVersion)
                        .set(DmModelColumnDO::getEngName, modelColumn.getEngName())
                        .set(DmModelColumnDO::getCnName, modelColumn.getCnName())
                        .set(DmModelColumnDO::getColumnType, modelColumn.getColumnType())
                        .set(DmModelColumnDO::getColumnLength, modelColumn.getColumnLength())
                        .set(DmModelColumnDO::getColumnScale, modelColumn.getColumnScale())
                        .set(DmModelColumnDO::getDefaultValue, modelColumn.getDefaultValue())
                        .set(DmModelColumnDO::getPkFlag, modelColumn.getPkFlag())
                        .set(DmModelColumnDO::getNullableFlag, modelColumn.getNullableFlag())
                        .set(DmModelColumnDO::getDataCategoryId, modelColumn.getDataCategoryId())
                        .set(DmModelColumnDO::getDataLevelId, modelColumn.getDataLevelId())
                        .set(DmModelColumnDO::getDataElemId, modelColumn.getDataElemId())
                        .set(DmModelColumnDO::getDataElemCodeId, modelColumn.getDataElemCodeId())
                        .set(DmModelColumnDO::getColumnCat, modelColumn.getColumnCat())
                        .set(DmModelColumnDO::getEntityId, modelColumn.getEntityId())
                        .set(DmModelColumnDO::getMetricId, modelColumn.getMetricId())
                        .set(DmModelColumnDO::getSortOrder, modelColumn.getSortOrder())
                        .set(DmModelColumnDO::getDescription, modelColumn.getDescription()));

                // 同步字段维度关联数据；关联列表为空时表示明确清空关联。
                if (modelColumn.getDimensionRelations() != null) {
                    // 先删除当前字段的旧关联，避免保留已经取消的维度。
                    final Long relationColumnId = existingColumn.getId();
                    dmModelColumnLogicModelRelService.remove(Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class)
                            .eq(DmModelColumnLogicModelRelDO::getColumnId, relationColumnId));
                    List<DmModelColumnLogicModelRelDO> relations = modelColumn.getDimensionRelations().stream()
                            .filter(Objects::nonNull)
                            .peek(relation -> {
                                relation.setId(null);
                                relation.setModelId(id);
                                relation.setColumnId(relationColumnId);
                                relation.setVersion(newVersion);
                                relation.setValidFlag(Boolean.TRUE);
                                relation.setDelFlag(Boolean.FALSE);
                            })
                            .collect(Collectors.toList());
                    columnLogicModelRels.addAll(relations);
                    // 记录字段维度关联日志，保存动作统一在字段处理完成后执行。
                    for (DmModelColumnLogicModelRelDO relation : relations) {
                        columnLogicModelRelLogs.add(DmModelColumnLogicModelRelLogDO.builder()
                                .columnId(relationColumnId).version(newVersion)
                                .modelId(id)
                                .logicModelId(relation.getLogicModelId())
                                .logicModelName(relation.getLogicModelName())
                                .validFlag(Boolean.TRUE)
                                .build());
                    }
                }

                if (!updated) {
                    throw new ServiceException("同步模型字段失败：" + modelColumn.getEngName());
                }
                modifiedColumnCount++;
                isChange = true;
                //新增字段日志
                DmModelColumnLogDO columnLog = BeanUtils.toBean(modelColumn, DmModelColumnLogDO.class);
                columnLog.setId(null);
                columnLog.setModelId(id);
                columnLog.setVersion(newVersion);
                columnLog.setColumnId(existingColumn.getId());
                columnLogs.add(columnLog);
            }
            // 补充来源新增字段，与更新、删除操作共用事务。
            if (!newColumns.isEmpty()) {
                for (DmModelColumnDO newColumn : newColumns) {
                    dmModelColumnService.save(newColumn);
                    DmModelColumnLogDO columnLog = BeanUtils.toBean(newColumn, DmModelColumnLogDO.class);
                    columnLog.setId(null);
                    columnLog.setModelId(id);
                    columnLog.setVersion(1L);
                    columnLog.setColumnId(newColumn.getId());
                    columnLogs.add(columnLog);
                    // 新增字段保存成功后，再写入字段维度关联，确保关联具备字段 ID。
                    if (newColumn.getDimensionRelations() != null
                            && !newColumn.getDimensionRelations().isEmpty()) {
                        List<DmModelColumnLogicModelRelDO> relations = newColumn.getDimensionRelations().stream()
                                .filter(Objects::nonNull)
                                .peek(relation -> {
                                    relation.setId(null);
                                    relation.setModelId(id);
                                    relation.setColumnId(newColumn.getId());
                                    relation.setVersion(newColumn.getVersion());
                                    relation.setValidFlag(Boolean.TRUE);
                                    relation.setDelFlag(Boolean.FALSE);
                                })
                                .collect(Collectors.toList());
                        columnLogicModelRels.addAll(relations);
                        // 记录新增字段的维度关联日志，保存动作统一在字段处理完成后执行。
                        for (DmModelColumnLogicModelRelDO relation : relations) {
                            columnLogicModelRelLogs.add(DmModelColumnLogicModelRelLogDO.builder()
                                    .columnId(newColumn.getId())
                                    .version(newColumn.getVersion())
                                    .modelId(id)
                                    .logicModelId(relation.getLogicModelId())
                                    .logicModelName(relation.getLogicModelName())
                                    .validFlag(Boolean.TRUE)
                                    .build());
                        }
                    }
                }
            }
            if (!existingColumns.isEmpty()) {
                List<Long> removedColumnIds = existingColumns.values()
                        .stream()
                        .map(DmModelColumnDO::getId)
                        .collect(Collectors.toList());
                // 仅删除当前模型中来源已消失的字段，遵循实体已有的逻辑删除配置。
                boolean removed = dmModelColumnService.remove(Wrappers.lambdaQuery(DmModelColumnDO.class)
                        .in(DmModelColumnDO::getId, removedColumnIds));
                // 删除字段维度关联关系数据
                dmModelColumnLogicModelRelService.remove(Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class)
                        .in(DmModelColumnLogicModelRelDO::getColumnId, removedColumnIds));
                if (!removed) {
                    throw new ServiceException("删除来源已不存在的模型字段失败");
                }
                // 来源字段减少同样属于模型变更，需要生成新的模型版本快照。
                isChange = true;
            }
            //字段日志是否不为空
            if (isChange && !columnLogs.isEmpty()) {
                dmModelColumnLogService.saveBatch(columnLogs);
            }
            // 字段及其维度关联统一保存，确保字段处理和关联日志处于同一事务中。
            if (!columnLogicModelRels.isEmpty()
                    && !dmModelColumnLogicModelRelService.saveBatch(columnLogicModelRels)) {
                throw new ServiceException("保存字段维度关联数据失败");
            }
            if (!columnLogicModelRelLogs.isEmpty()
                    && !dmModelColumnLogicModelRelLogService.saveBatch(columnLogicModelRelLogs)) {
                throw new ServiceException("保存字段维度关联日志失败");
            }
        }
        if (isChange) {
            // 模型版本只在同步结果发生变化时递增，历史版本通过日志表保留。
            Long modelVersion = oldDmModelDO.getVersion() == null ? 1L : oldDmModelDO.getVersion() + 1;
            dmModel.setVersion(modelVersion);
            if (dmModelMapper.updateById(dmModel) <= 0) {
                throw new ServiceException("更新模型版本失败");
            }

            DmModelLogDO modelLog = BeanUtils.toBean(dmModel, DmModelLogDO.class);
            modelLog.setId(null);
            modelLog.setModelId(id);
            modelLog.setColumnCount(changeColumn ? Integer.valueOf(dmModelColumnList.size())
                                                           .longValue() : Integer.valueOf(oldColumnList.size())
                                                                          .longValue());
            modelLog.setVersion(modelVersion);
            if (changeColumn) {
                // 仅拼接实际发生的字段变更，数量为零的类型不写入说明。
                List<String> changeMessages = new ArrayList<>();
                if (!newColumns.isEmpty()) {
                    changeMessages.add("新增" + newColumns.size());
                }
                if (!existingColumns.isEmpty()) {
                    changeMessages.add("删除" + existingColumns.size());
                }
                if (modifiedColumnCount > 0) {
                    changeMessages.add("修改" + modifiedColumnCount);
                }
                modelLog.setUpdateMsg(String.join(" / ", changeMessages));
            }
            modelLog.setUpdateType(updateType);
            if (!this.save(modelLog)) {
                throw new ServiceException("保存模型版本日志失败");
            }

            // 使用同步后的最新字段生成当前模型版本的字段关联快照，字段版本保留自身版本。
            List<DmModelColumnDO> latestColumns = dmModelColumnService.list(Wrappers.lambdaQuery(DmModelColumnDO.class)
                    .eq(DmModelColumnDO::getModelId, id));
            List<DmModelColumnRelLogDO> relationLogs = latestColumns.stream()
                    .map(column -> DmModelColumnRelLogDO.builder()
                            .modelId(id)
                            .modelVersion(modelVersion)
                            .columnId(column.getId())
                            .columnVersion(column.getVersion())
                            .validFlag(Boolean.TRUE)
                            .build())
                    .collect(Collectors.toList());
            if (!relationLogs.isEmpty() && !dmModelColumnRelLogService.saveBatch(relationLogs)) {
                throw new ServiceException("保存模型字段关联版本日志失败");
            }
            activityRecorder.recordModel(dmModelMapper.selectById(id), DmRecentActivityOperationType.UPDATE);
        }
        return Boolean.TRUE;
    }

    @Override
    public PageResult<DmModelLogDO> getDmModelLogPage(DmModelLogPageReqVO pageReqVO) {
        return dmModelLogMapper.selectPage(pageReqVO);
    }

    @Override
    public int removeDmModelLog(Collection<Long> idList) {
        // 批量删除逻辑模型-日志
        return dmModelLogMapper.deleteBatchIds(idList);
    }

    @Override
    public DmModelLogDO getDmModelLogById(Long id) {
        return dmModelLogMapper.selectById(id);
    }

    @Override
    public List<DmModelLogDO> getDmModelLogList() {
        return dmModelLogMapper.selectList();
    }

    @Override
    public Map<Long, DmModelLogDO> getDmModelLogMap() {
        List<DmModelLogDO> dmModelLogList = dmModelLogMapper.selectList();
        return dmModelLogList.stream().collect(Collectors.toMap(DmModelLogDO::getId, dmModelLogDO -> dmModelLogDO,
                // 保留已存在的值
                (existing, replacement) -> existing));
    }


    @Override
    public DmModelLogCompareRespVO compareLog(DmModelLogCompareVersionReqVO dmModelLogCompareVersionReqVO) {
        if (dmModelLogCompareVersionReqVO == null || dmModelLogCompareVersionReqVO.getId() == null || dmModelLogCompareVersionReqVO.getVersion() == null || dmModelLogCompareVersionReqVO.getCompareVersion() == null) {
            throw new ServiceException("模型ID和比对版本不能为空");
        }
        Long modelId = dmModelLogCompareVersionReqVO.getId();
        Long currentVersion = dmModelLogCompareVersionReqVO.getVersion();
        Long compareVersion = dmModelLogCompareVersionReqVO.getCompareVersion();
        DmModelLogRespVO current = findModelLog(modelId, currentVersion);
        DmModelLogRespVO compare = findModelLog(modelId, compareVersion);
        if (current == null || compare == null) {
            throw new ServiceException("模型版本日志不存在");
        }
        current.setColumnLogList(loadVersionColumns(modelId, currentVersion));
        compare.setColumnLogList(loadVersionColumns(modelId, compareVersion));
        compareColumnChangeType(current, compare);
        DmModelLogCompareRespVO result = new DmModelLogCompareRespVO();
        result.setCurrent(current);
        result.setCompare(compare);
        return result;
    }

    /**
     * 查询指定模型的指定版本日志，避免不同模型间发生版本号串查。
     */
    private DmModelLogRespVO findModelLog(Long modelId, Long version) {
        DmModelLogDO dmModelDO = this.getOne(Wrappers.lambdaQuery(DmModelLogDO.class)
                .select(DmModelLogDO::getTableType)
                .eq(DmModelLogDO::getModelId, modelId)
                .eq(DmModelLogDO::getVersion, version));
        if (dmModelDO == null) {
            throw new ServiceException("暂无数据");
        }
        MPJLambdaWrapperX<DmModelLogDO> lambdaWrapper = new MPJLambdaWrapperX();
        lambdaWrapper.eqIfPresent(DmModelLogDO::getModelId, modelId)
                .eqIfPresent(DmModelLogDO::getVersion, version);

        //查询字段数量
        lambdaWrapper
                .selectAll(DmModelLogDO.class)
                .select("(SELECT COUNT(c.id)  FROM DM_MODEL_COLUMN c WHERE c.MODEL_ID = t.MODEL_ID AND c.DEL_FLAG ='0') AS columnCount")
                .selectAs(DmDataSectionDO::getName,"dataSectionName")
                .selectAs(DmDataSectionDO::getIcon,"dataSectionIcon")
                .selectAs(DmThemeDomainDO::getName,"themeDomainName")
                .selectAs(DmEntityDO::getName,"entityName")
                .select("u.NICK_NAME AS ownerName", "u.PHONENUMBER AS ownerPhone")
                .select("cu.NICK_NAME AS creatorName", "cu.PHONENUMBER AS creatorPhone")
                .select("uu.PHONENUMBER AS updateUserPhoneNumber");

        lambdaWrapper.leftJoin(DmDataSectionDO.class, "m", DmDataSectionDO::getId, DmModelLogDO::getDataSectionId)
                .leftJoin(DmThemeDomainDO.class, "e", DmThemeDomainDO::getId, DmModelLogDO::getThemeDomainId)
                .leftJoin(DmEntityDO.class, "n", DmEntityDO::getId, DmModelLogDO::getEntityId)
                .leftJoin("SYSTEM_USER u ON t.CONTACT = CAST(u.USER_ID AS VARCHAR(64)) AND u.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER cu ON t.CREATOR_ID = cu.USER_ID AND cu.DEL_FLAG = '0'")
                .leftJoin("SYSTEM_USER uu ON t.UPDATER_ID = uu.USER_ID AND uu.DEL_FLAG = '0'")
                // 关联标准信息登记表，带出名称/编码/类型
                .select("doc.NAME AS documentName", "doc.CODE AS documentCode", "doc.TYPE AS documentType")
                .leftJoin("DP_DOCUMENT doc ON t.DOCUMENT_ID = doc.ID AND doc.DEL_FLAG = '0'");


        if (StringUtils.equals("DWS", dmModelDO.getTableType())) {
            //指标数量
            lambdaWrapper.select("(SELECT COUNT(dmd.ID) FROM DM_METRIC_DERIVED dmd WHERE dmd.MODEL_ID = t.MODEL_ID AND dmd.DEL_FLAG = '0' ) AS metricCount");
            //statisticsStr 统计粒度,多个以逗号拼接
            String statisticsStrSql;
            String dbType = MasterDataSourceConfig.getDatabaseType();

            if (StringUtils.equals("mysql", dbType)) {
                statisticsStrSql = "(SELECT CONCAT('[', GROUP_CONCAT(DISTINCT CONCAT('{\"id\":\"', de.ID, '\",\"name\":\"', de.NAME, '\"}') ORDER BY de.NAME SEPARATOR ','), ']') "
                        + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                        + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                        + "WHERE r.MODEL_ID = t.MODEL_ID AND r.DEL_FLAG = '0' "
                        + "HAVING COUNT(de.ID) > 0) AS statisticsStr";
            } else if (StringUtils.equalsAny(dbType, "kingbase8", "highgo")) {
                statisticsStrSql = "(SELECT '[' || STRING_AGG(DISTINCT '{\"id\":\"' || de.ID || '\",\"name\":\"' || de.NAME || '\"}', ',' ORDER BY '{\"id\":\"' || de.ID || '\",\"name\":\"' || de.NAME || '\"}') || ']' "
                        + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                        + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                        + "WHERE r.MODEL_ID = t.MODEL_ID AND r.DEL_FLAG = '0' "
                        + "HAVING COUNT(de.ID) > 0) AS statisticsStr";
            } else {
                statisticsStrSql = "(SELECT '[' || LISTAGG('{\"id\":\"' || de.ID || '\",\"name\":\"' || de.NAME || '\"}', ',') WITHIN GROUP (ORDER BY de.NAME) || ']' "
                        + "FROM DM_MODEL_COLLECT_STATISTICS_REL r "
                        + "JOIN DM_ENTITY de ON de.ID = r.ENTITY_ID AND de.DEL_FLAG = '0' "
                        + "WHERE r.MODEL_ID = t.MODEL_ID AND r.DEL_FLAG = '0' "
                        + "HAVING COUNT(de.ID) > 0) AS statisticsStr";
            }
            lambdaWrapper.select(statisticsStrSql);
        }
        DmModelLogRespVO result = dmModelLogMapper.selectJoinOne(DmModelLogRespVO.class,lambdaWrapper);
        return result;
    }

    /**
     * 根据模型版本关联快照还原该版本实际包含的字段。
     */
    private List<DmModelColumnLogRespVO> loadVersionColumns(Long modelId, Long modelVersion) {
        // 通过字段关联日志将模型版本与字段版本一次关联查询，保证字段快照和模型版本一致。
        MPJLambdaWrapperX<DmModelColumnRelLogDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.selectAll(DmModelColumnLogDO.class);
        wrapper.innerJoin(DmModelColumnLogDO.class, "columnLog", DmModelColumnLogDO::getColumnId, DmModelColumnRelLogDO::getColumnId)
                .eq(DmModelColumnLogDO::getVersion, DmModelColumnRelLogDO::getColumnVersion);
        // 使用字段版本快照中的标准引用翻译名称，左连接保留引用已删除的历史字段。
        wrapper.selectAs(DmMetricDerivedDO::getName,"metricName")
                .selectAs(DmMetricDerivedDO::getUnitName,"unitName")
                .select("dc.NAME AS dataCategoryName")
                .select("de.NAME AS dataElemName")
                .select("codeElem.NAME AS dataElemCodeName")
                .selectAs(DmEntityDO::getName,"entityName")
                .selectAs(DmEntityDO::getEntityType,"entityType")
                .selectAs(DmEntityDO::getObjType,"objType")
                .selectAs(DmEntityDO::getBusinessType,"businessType")
                .leftJoin("DG_DATA_CATEGORY dc ON columnLog.DATA_CATEGORY_ID = dc.ID AND dc.DEL_FLAG = '0'")
                .leftJoin("DP_DATA_ELEM de ON columnLog.DATA_ELEM_ID = de.ID AND de.DEL_FLAG = '0'")
                .leftJoin("DP_DATA_ELEM codeElem ON columnLog.DATA_ELEM_CODE_ID = codeElem.ID AND codeElem.DEL_FLAG = '0'")
                .leftJoin(DmEntityDO.class, "n", DmEntityDO::getId, DmModelColumnLogDO::getEntityId)
                .leftJoin(DmMetricDerivedDO.class, "m", DmMetricDerivedDO::getId, DmModelColumnLogDO::getMetricId);

        wrapper.eq(DmModelColumnRelLogDO::getModelId, modelId)
                .eq(DmModelColumnRelLogDO::getModelVersion, modelVersion);
        // 使用数据库 JSON 函数处理名称中的特殊字符，固定聚合顺序保证版本比较结果稳定。
        String relationOrderSql = "r.LOGIC_MODEL_ID, r.LOGIC_MODEL_NAME";
        String dbType = MasterDataSourceConfig.getDatabaseType();
        String dimensionRelationsSql;
        if (StringUtils.equals("mysql", dbType)) {
            dimensionRelationsSql = "CONCAT('[', GROUP_CONCAT("
                    + "CONCAT('{\"id\":\"', r.LOGIC_MODEL_ID, '\",\"name\":\"', r.LOGIC_MODEL_NAME, '\"}')"
                    + " ORDER BY " + relationOrderSql + " SEPARATOR ','), ']')";
        } else if (StringUtils.equalsAny(dbType, "kingbase8", "highgo")) {
            dimensionRelationsSql = "'[' || STRING_AGG("
                    + "'{\"id\":\"' || r.LOGIC_MODEL_ID || '\",\"name\":\"' || r.LOGIC_MODEL_NAME || '\"}'"
                    + ", ',' ORDER BY " + relationOrderSql + ") || ']'";
        } else {
            // 达梦数据库等使用字符串拼接构造关联对象，再通过 LISTAGG 聚合为数组字符串
            dimensionRelationsSql = "'[' || LISTAGG("
                    + "'{\"id\":\"' || r.LOGIC_MODEL_ID || '\",\"name\":\"' || r.LOGIC_MODEL_NAME || '\"}'"
                    + ", ',') WITHIN GROUP (ORDER BY " + relationOrderSql + ") || ']'";
        }
        wrapper.select("(SELECT " + dimensionRelationsSql
                + " FROM DM_MODEL_COLUMN_LOGIC_MODEL_REL_LOG r"
                + " WHERE r.MODEL_ID = t.MODEL_ID AND r.VERSION = t.COLUMN_VERSION"
                + " AND r.COLUMN_ID = t.COLUMN_ID AND r.DEL_FLAG = '0') AS dimensionRelations");
        return dmModelColumnRelLogMapper.selectJoinList(DmModelColumnLogRespVO.class, wrapper);
    }

    /**
     * 按字段英文名比较两个版本，并分别标记新增、修改、删除和无变化。
     */
    private void compareColumnChangeType(DmModelLogRespVO current, DmModelLogRespVO compare) {
        List<DmModelColumnLogRespVO> currentList = current.getColumnLogList() == null ? new ArrayList<>() : current.getColumnLogList();
        List<DmModelColumnLogRespVO> compareList = compare.getColumnLogList() == null ? new ArrayList<>() : compare.getColumnLogList();
        Map<String, DmModelColumnLogRespVO> currentMap = currentList.stream()
                .filter(item -> item.getEngName() != null)
                .collect(Collectors.toMap(DmModelColumnLogRespVO::getEngName, item -> item, (left, right) -> left));
        Map<String, DmModelColumnLogRespVO> compareMap = compareList.stream()
                .filter(item -> item.getEngName() != null)
                .collect(Collectors.toMap(DmModelColumnLogRespVO::getEngName, item -> item, (left, right) -> left));
        for (DmModelColumnLogRespVO item : currentList) {
            DmModelColumnLogRespVO history = compareMap.get(item.getEngName());
            item.setChangeType(history == null ? "1" : isColumnChanged(item, history) ? "2" : "0");
        }
        for (DmModelColumnLogRespVO item : compareList) {
            if (!currentMap.containsKey(item.getEngName())) {
                item.setChangeType("3");
            }
        }
    }

    private boolean isColumnChanged(DmModelColumnLogRespVO current, DmModelColumnLogRespVO history) {
        return !current.equals(history);
    }
}


