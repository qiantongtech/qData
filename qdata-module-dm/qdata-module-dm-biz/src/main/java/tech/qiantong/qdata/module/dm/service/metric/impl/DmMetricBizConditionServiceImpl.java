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

package tech.qiantong.qdata.module.dm.service.metric.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.metric.enums.DmMetricBizConditionTreeNodeType;
import tech.qiantong.qdata.module.dm.api.metric.enums.DmMetricConfigurationType;
import tech.qiantong.qdata.module.dm.api.metric.enums.DmMetricLogicWay;
import tech.qiantong.qdata.module.dm.api.metric.enums.DmMetricUpdateType;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityBizType;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityOperationType;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.*;
import tech.qiantong.qdata.module.dm.convert.metric.DmMetricBizConditionConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogicTreeDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionSegmentLogicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.*;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelColumnMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionService;
import tech.qiantong.qdata.module.dm.service.recentActivity.DmRecentActivityRecorder;
import tech.qiantong.qdata.module.dm.utils.category.DmCategoryCountUtils;
import tech.qiantong.qdata.module.dm.utils.metric.SqlConditionValidator;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标-业务限定Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmMetricBizConditionServiceImpl  extends ServiceImpl<DmMetricBizConditionMapper,DmMetricBizConditionDO> implements IDmMetricBizConditionService {
    @Resource
    private DmRecentActivityRecorder activityRecorder;

    @Resource
    private DmMetricBizConditionLogMapper dmMetricBizConditionLogMapper;

    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private DmMetricBizConditionMapper dmMetricBizConditionMapper;
    @Resource
    private DmDataSectionMapper dmDataSectionMapper;
    @Resource
    private DmThemeDomainMapper dmThemeDomainMapper;
    @Resource
    private DmModelMapper dmModelMapper;
    @Resource
    private DmModelColumnMapper dmModelColumnMapper;
    @Resource
    private DmMetricDerivedMapper dmMetricDerivedMapper;
    @Resource
    private DmMetricBizConditionLogicTreeMapper dmMetricBizConditionLogicTreeMapper;
    @Resource
    private DmMetricBizConditionSegmentLogicMapper dmMetricBizConditionSegmentLogicMapper;

    @Override
    public PageResult<DmMetricBizConditionRespVO> getDmMetricBizConditionPage(DmMetricBizConditionPageReqVO pageReqVO) {
        return dmMetricBizConditionMapper.selectPage(pageReqVO);
    }

    @Override
    public Map<String, Object> checkModelByEntityAndTimeliness(Long entityId, String dataTimeliness) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (entityId == null || StringUtils.isBlank(dataTimeliness)) {
            result.put("exists", false);
            result.put("modelId", null);
            result.put("message", "请选择业务实体和数据时效");
            return result;
        }
        DmModelDO model = dmModelMapper.selectFirstActiveByEntityAndTimeliness(entityId, dataTimeliness);
        boolean exists = model != null;
        result.put("exists", exists);
        result.put("modelId", exists ? model.getId() : null);
        result.put("tableNameNotation", exists ? model.getTableNameNotation() : null);
        result.put("message", exists ? "该业务实体在此数据时效下已选择逻辑表" : "该数据时效尚未选择逻辑表");
        return result;
    }

    @Override
    public Long createDmMetricBizCondition(DmMetricBizConditionSaveReqVO createReqVO) {
        DmMetricBizConditionDO dictType = BeanUtils.toBean(createReqVO, DmMetricBizConditionDO.class);
        validateSavedLogic(dictType, createReqVO);
        dictType.setId(null);
        dictType.setVersion(1L);
        dmMetricBizConditionMapper.insert(dictType);
        saveChildren(dictType, createReqVO);
        writeCondition(dmMetricBizConditionMapper.selectById(dictType.getId()), DmMetricUpdateType.INITIAL, null);
        activityRecorder.record(dictType.getId(), DmRecentActivityBizType.BIZ_CONDITION, DmRecentActivityOperationType.CREATE, dictType.getName());
        return dictType.getId();
    }

    @Override
    public int updateDmMetricBizCondition(DmMetricBizConditionSaveReqVO updateReqVO) {
        if (updateReqVO.getId() == null) {
            throw new ServiceException("业务限定ID不能为空");
        }
        DmMetricBizConditionDO before = dmMetricBizConditionMapper.selectOne(Wrappers.lambdaQuery(DmMetricBizConditionDO.class)
                .eq(DmMetricBizConditionDO::getId, updateReqVO.getId()).last("FOR UPDATE"));
        if (before == null) {
            throw new ServiceException("业务限定不存在");
        }
        validateDependencyUpdate(before, updateReqVO);
        long currentVersion = before.getVersion() == null || before.getVersion() < 1 ? 1L : before.getVersion();
        if (updateReqVO.getVersion() != null && !Objects.equals(currentVersion, updateReqVO.getVersion())) {
            throw new ServiceException("数据已被其他人修改，请刷新后重新编辑");
        }
        if (updateReqVO.getComputationalLogic() != null || updateReqVO.getModelId() != null
                || updateReqVO.getConfigurationType() != null || updateReqVO.getComputationalLogicWay() != null
                || updateReqVO.getSegmentLogicList() != null) {
            DmMetricBizConditionDO effective = BeanUtils.toBean(before, DmMetricBizConditionDO.class);
            if (updateReqVO.getModelId() != null) effective.setModelId(updateReqVO.getModelId());
            if (updateReqVO.getConfigurationType() != null) effective.setConfigurationType(updateReqVO.getConfigurationType());
            if (updateReqVO.getComputationalLogicWay() != null) effective.setComputationalLogicWay(updateReqVO.getComputationalLogicWay());
            if (updateReqVO.getComputationalLogic() != null) effective.setComputationalLogic(updateReqVO.getComputationalLogic());
            validateSavedLogic(effective, updateReqVO);
        }
        // 更新指标-业务限定
        DmMetricBizConditionDO updateObj = BeanUtils.toBean(updateReqVO, DmMetricBizConditionDO.class);
        updateObj.setVersion(null);
        updateObj.setCreateBy(null);
        updateObj.setCreatorId(null);
        updateObj.setCreateTime(null);
        int count = dmMetricBizConditionMapper.updateById(updateObj);
        DmMetricBizConditionDO saved = dmMetricBizConditionMapper.selectById(updateObj.getId());
        // 审计字段由自动填充处理；只有基本信息不相等才新增当前版本。
        if (!DmMetricBizConditionConvert.INSTANCE.convertToLogDO(before).equals(DmMetricBizConditionConvert.INSTANCE.convertToLogDO(saved))) {
            saved.setVersion(currentVersion + 1);
            DmMetricBizConditionDO versionUpdate = new DmMetricBizConditionDO();
            versionUpdate.setId(saved.getId());
            versionUpdate.setVersion(saved.getVersion());
            dmMetricBizConditionMapper.updateById(versionUpdate);
            writeCondition(saved, DmMetricUpdateType.MANUAL, updateReqVO.getUpdateMsg());
        }
        if (count > 0) {
            saveChildren(saved, updateReqVO);
            activityRecorder.record(saved.getId(), DmRecentActivityBizType.BIZ_CONDITION, DmRecentActivityOperationType.UPDATE, saved.getName());
        }
        return count;
    }

    @Override
    public void validateDefinitionMutable(Long id) {
        if (hasDownstreamReferences(id)) {
            throw new ServiceException("业务限定已被下游使用，不能修改限定语义、删除或禁用，请先解除下游引用");
        }
    }

    private boolean hasDownstreamReferences(Long id) {
        List<Long> ids = Collections.singletonList(id);
        return !dmMetricDerivedMapper.selectReferencedBizConditionIds(ids).isEmpty()
                || !dmMetricBizConditionLogicTreeMapper.selectDownstreamReferencedBizConditionIds(ids).isEmpty();
    }

    /** 元数据仍可维护；完整表单原样提交子配置也不应误判为语义变更。 */
    private void validateDependencyUpdate(DmMetricBizConditionDO before, DmMetricBizConditionSaveReqVO request) {
        if (!hasDownstreamReferences(before.getId())) return;
        // 完整表单会带回原状态；已禁用记录原样保存不属于禁用操作。
        if (Boolean.TRUE.equals(before.getValidFlag()) && Boolean.FALSE.equals(request.getValidFlag())) {
            throw new ServiceException("业务限定已被下游使用，不能禁用，请先解除下游引用");
        }
        if (before.changesDefinition(BeanUtils.toBean(request, DmMetricBizConditionDO.class))) {
            throw new ServiceException("业务限定已被下游使用，不能修改第二步的限定定义，请先解除下游引用");
        }
        if (request.getSegmentLogicList() != null) {
            List<DmMetricBizConditionSegmentLogicDO> existing = dmMetricBizConditionSegmentLogicMapper.selectList(
                    Wrappers.lambdaQuery(DmMetricBizConditionSegmentLogicDO.class)
                            .eq(DmMetricBizConditionSegmentLogicDO::getBizConditionId, before.getId()));
            Map<Long, DmMetricBizConditionSegmentLogicDO> byId = existing.stream()
                    .collect(Collectors.toMap(DmMetricBizConditionSegmentLogicDO::getId, row -> row));
            Set<Long> submittedIds = new HashSet<>();
            boolean unchanged = existing.size() == request.getSegmentLogicList().size();
            for (DmMetricBizConditionSegmentLogicSaveReqVO item : request.getSegmentLogicList()) {
                DmMetricBizConditionSegmentLogicDO row = BeanUtils.toBean(item, DmMetricBizConditionSegmentLogicDO.class);
                row.setValidFlag(true);
                unchanged &= submittedIds.add(row.getId()) && row.hasSameDefinition(byId.get(row.getId()));
            }
            if (!unchanged) throw new ServiceException("业务限定已被下游使用，不能增删或修改分时段限定条件");
        }
        if (request.getLogicTreeList() != null) {
            List<DmMetricBizConditionLogicTreeDO> existing = dmMetricBizConditionLogicTreeMapper.selectList(
                    Wrappers.lambdaQuery(DmMetricBizConditionLogicTreeDO.class)
                            .eq(DmMetricBizConditionLogicTreeDO::getBizConditionId, before.getId()));
            Map<Long, DmMetricBizConditionLogicTreeDO> byId = existing.stream()
                    .collect(Collectors.toMap(DmMetricBizConditionLogicTreeDO::getId, row -> row));
            Set<Long> submittedIds = new HashSet<>();
            boolean unchanged = existing.size() == request.getLogicTreeList().size();
            for (DmMetricBizConditionLogicTreeSaveReqVO item : request.getLogicTreeList()) {
                DmMetricBizConditionLogicTreeDO row = BeanUtils.toBean(item, DmMetricBizConditionLogicTreeDO.class);
                row.setValidFlag(true);
                unchanged &= submittedIds.add(row.getId()) && row.hasSameDefinition(byId.get(row.getId()));
            }
            if (!unchanged) throw new ServiceException("业务限定已被下游使用，不能增删或修改组合限定条件");
        }
    }

    @Override
    public void validateComputationalLogic(Long modelId, String computationalLogic) {
        if (modelId == null || dmModelMapper.selectById(modelId) == null) {
            throw new ServiceException("请选择有效的来源逻辑表");
        }
        Set<String> fields = dmModelColumnMapper.selectList(Wrappers.<DmModelColumnDO>lambdaQuery()
                .eq(DmModelColumnDO::getModelId, modelId)).stream()
                .map(DmModelColumnDO::getEngName).filter(Objects::nonNull).collect(Collectors.toSet());
        try {
            SqlConditionValidator.validate(computationalLogic, fields);
        } catch (IllegalArgumentException e) {
            throw new ServiceException(e.getMessage());
        }
    }

    private void validateSavedLogic(DmMetricBizConditionDO condition, DmMetricBizConditionSaveReqVO request) {
        if (!DmMetricConfigurationType.BASIC.getCode().equals(condition.getConfigurationType())) return;
        if (DmMetricLogicWay.SEGMENTED.getCode().equals(condition.getComputationalLogicWay())) {
            if (request.getSegmentLogicList() != null) {
                for (DmMetricBizConditionSegmentLogicSaveReqVO segment : request.getSegmentLogicList()) {
                    validateComputationalLogic(condition.getModelId(), segment.getComputationalLogic());
                }
            }
        } else {
            validateComputationalLogic(condition.getModelId(), condition.getComputationalLogic());
        }
    }

    @Override
    public Boolean updateStatus(Long id, Boolean validFlag) {
        DmMetricBizConditionSaveReqVO request = new DmMetricBizConditionSaveReqVO();
        request.setId(id);
        request.setValidFlag(validFlag);
        return updateDmMetricBizCondition(request) > 0;
    }

    @Override
    public int removeDmMetricBizCondition(Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        // 确认弹窗打开后状态可能变化。加锁读取当前记录，再校验是否仍可删除。
        List<DmMetricBizConditionDO> conditions = dmMetricBizConditionMapper.selectList(
                Wrappers.lambdaQuery(DmMetricBizConditionDO.class)
                        .in(DmMetricBizConditionDO::getId, new LinkedHashSet<>(idList))
                        .orderByAsc(DmMetricBizConditionDO::getId).last("FOR UPDATE"));
        Set<Long> referencedIds = findReferencedConditionIds(conditions);
        int deleted = 0;
        for (DmMetricBizConditionDO condition : conditions) {
            if (!canDelete(condition, referencedIds)) {
                continue;
            }
            int count = dmMetricBizConditionMapper.deleteById(condition.getId());
            if (count == 0) {
                continue;
            }
            long version = condition.getVersion() == null ? 1L : Math.max(1L, condition.getVersion());
            condition.setVersion(version + 1);
            writeCondition(condition, DmMetricUpdateType.MANUAL, "删除业务限定");
            activityRecorder.record(condition.getId(), DmRecentActivityBizType.BIZ_CONDITION,
                    DmRecentActivityOperationType.DELETE, condition.getName());
            deleted += count;
        }
        return deleted;
    }

    @Override
    public Map<String, Object> checkBatchDelete(Collection<Long> idList) {
        Set<Long> requestedIds = idList == null ? Collections.emptySet() : new LinkedHashSet<>(idList);
        List<DmMetricBizConditionDO> conditions = requestedIds.isEmpty()
                ? Collections.emptyList() : dmMetricBizConditionMapper.selectBatchIds(requestedIds);
        Set<Long> referencedIds = findReferencedConditionIds(conditions);
        List<Long> canDeleteIds = conditions.stream()
                .filter(condition -> canDelete(condition, referencedIds))
                .map(DmMetricBizConditionDO::getId).collect(Collectors.toList());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("canDeleteCount", canDeleteIds.size());
        result.put("cannotDeleteCount", requestedIds.size() - canDeleteIds.size());
        result.put("canDeleteIds", canDeleteIds);
        result.put("referencedCount", referencedIds.size());
        result.put("enabledCount", conditions.size() - referencedIds.size() - canDeleteIds.size());
        result.put("missingCount", requestedIds.size() - conditions.size());
        return result;
    }

    private Set<Long> findReferencedConditionIds(List<DmMetricBizConditionDO> conditions) {
        if (conditions.isEmpty()) {
            return Collections.emptySet();
        }
        List<Long> ids = conditions.stream().map(DmMetricBizConditionDO::getId).collect(Collectors.toList());
        Set<Long> referencedIds = new HashSet<>(dmMetricDerivedMapper.selectReferencedBizConditionIds(ids));
        referencedIds.addAll(dmMetricBizConditionLogicTreeMapper.selectDownstreamReferencedBizConditionIds(ids));
        return referencedIds;
    }

    private boolean canDelete(DmMetricBizConditionDO condition, Set<Long> referencedIds) {
        return !Boolean.TRUE.equals(condition.getValidFlag()) && !referencedIds.contains(condition.getId());
    }

    @Override
    public DmMetricBizConditionRespVO getDmMetricBizConditionById(Long id) {
        DmMetricBizConditionRespVO detail = dmMetricBizConditionMapper.selectDetailById(id);
        if (detail != null) {
            detail.setLogicTreeList(dmMetricBizConditionLogicTreeMapper.selectList(Wrappers.lambdaQuery(DmMetricBizConditionLogicTreeDO.class)
                    .eq(DmMetricBizConditionLogicTreeDO::getBizConditionId, id).orderByAsc(DmMetricBizConditionLogicTreeDO::getId)));
            detail.setSegmentLogicList(dmMetricBizConditionSegmentLogicMapper.selectList(Wrappers.lambdaQuery(DmMetricBizConditionSegmentLogicDO.class)
                    .eq(DmMetricBizConditionSegmentLogicDO::getBizConditionId, id).orderByAsc(DmMetricBizConditionSegmentLogicDO::getId)));
        }
        return detail;
    }

    @Override
    public List<DmMetricBizConditionDO> getDmMetricBizConditionList() {
        return dmMetricBizConditionMapper.selectList();
    }

    @Override
    public Map<Long, DmMetricBizConditionDO> getDmMetricBizConditionMap() {
        List<DmMetricBizConditionDO> dmMetricBizConditionList = dmMetricBizConditionMapper.selectList();
        return dmMetricBizConditionList.stream()
                .collect(Collectors.toMap(
                        DmMetricBizConditionDO::getId,
                        dmMetricBizConditionDO -> dmMetricBizConditionDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public List<TreeData> getBizConditionTree() {
        List<DmDataSectionDO> dataSections = dmDataSectionMapper.selectActiveForBizConditionTree();
        if (dataSections.isEmpty()) {
            return new ArrayList<>();
        }

        // 该树是来源逻辑表的选择树，不应依赖业务限定是否已经存在。
        List<DmThemeDomainDO> domains = dmThemeDomainMapper.selectActiveForBizConditionTree();
        List<DmModelDO> models = dmModelMapper.selectActiveBizConditionModels();

        Map<Long, TreeData> sectionNodes = new LinkedHashMap<>();
        for (DmDataSectionDO section : dataSections) {
            sectionNodes.put(section.getId(), TreeData.builder()
                    .id(section.getId()).name(section.getName())
                    .type(DmMetricBizConditionTreeNodeType.DATA_SECTION.getCode())
                    .otherData(JSONObject.of("dataSectionId", section.getId()))
                    .children(new ArrayList<>()).build());
        }

        Map<Long, DmThemeDomainDO> domainMap = domains.stream()
                .filter(domain -> sectionNodes.containsKey(domain.getDataSectionId()))
                .collect(Collectors.toMap(DmThemeDomainDO::getId, domain -> domain,
                        (existing, replacement) -> existing, LinkedHashMap::new));
        Map<Long, TreeData> domainNodes = new LinkedHashMap<>();
        for (DmThemeDomainDO domain : domainMap.values()) {
            domainNodes.put(domain.getId(), TreeData.builder()
                    .id(domain.getId()).name(domain.getName())
                    .type(DmMetricBizConditionTreeNodeType.THEME_DOMAIN.getCode())
                    .otherData(JSONObject.of("dataSectionId", domain.getDataSectionId(),
                            "themeDomainId", domain.getId(), "themeDomainCode", domain.getLevelCode()))
                    .children(new ArrayList<>()).build());
        }

        // 一级为业务板块，二级为根主题域；三级及以后同时可包含子主题域和来源逻辑表。
        for (DmThemeDomainDO domain : domainMap.values()) {
            TreeData domainNode = domainNodes.get(domain.getId());
            DmThemeDomainDO parentDomain = domainMap.get(domain.getParentId());
            if (parentDomain != null
                    && Objects.equals(parentDomain.getDataSectionId(), domain.getDataSectionId())
                    && !Objects.equals(parentDomain.getId(), domain.getId())) {
                domainNode.setParentId(parentDomain.getId());
                domainNodes.get(parentDomain.getId()).getChildren().add(domainNode);
            } else {
                TreeData sectionNode = sectionNodes.get(domain.getDataSectionId());
                domainNode.setParentId(domain.getDataSectionId());
                sectionNode.getChildren().add(domainNode);
            }
        }

        for (DmModelDO model : models) {
            DmThemeDomainDO domain = domainMap.get(model.getThemeDomainId());
            if (domain == null || !Objects.equals(domain.getDataSectionId(), model.getDataSectionId())) {
                continue;
            }
            String modelName = StringUtils.isNotEmpty(model.getTableNameNotation())
                    ? model.getTableNameNotation() : model.getModelName();
            domainNodes.get(domain.getId()).getChildren().add(TreeData.builder()
                    .id(model.getId()).parentId(domain.getId())
                    .name(modelName)
                    .type(DmMetricBizConditionTreeNodeType.LOGICAL_MODEL.getCode())
                    .otherData(JSONObject.of("dataSectionId", domain.getDataSectionId(),
                            "themeDomainId", domain.getId(),
                            "modelId", model.getId(), "modelComment", model.getModelComment())).build());
        }
        DmCategoryCountUtils.fill(sectionNodes.values(), categoryCountService.countBizConditions(), null);
        return new ArrayList<>(sectionNodes.values());
    }


        /**
         * 导入指标-业务限定数据
         *
         * @param importExcelList 指标-业务限定数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmMetricBizCondition(List<DmMetricBizConditionRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmMetricBizConditionRespVO respVO : importExcelList) {
                try {
                    DmMetricBizConditionDO dmMetricBizConditionDO = BeanUtils.toBean(respVO, DmMetricBizConditionDO.class);
                    Long dmMetricBizConditionId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmMetricBizConditionId != null) {
                            DmMetricBizConditionDO existingDmMetricBizCondition = dmMetricBizConditionMapper.selectById(dmMetricBizConditionId);
                            if (existingDmMetricBizCondition != null) {
                                updateDmMetricBizCondition(BeanUtils.toBean(respVO, DmMetricBizConditionSaveReqVO.class));
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmMetricBizConditionId + " 的指标-业务限定记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmMetricBizConditionId + " 的指标-业务限定记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmMetricBizConditionDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmMetricBizConditionId);
                        DmMetricBizConditionDO existingDmMetricBizCondition = dmMetricBizConditionMapper.selectOne(queryWrapper);
                        if (existingDmMetricBizCondition == null) {
                            createDmMetricBizCondition(BeanUtils.toBean(respVO, DmMetricBizConditionSaveReqVO.class));
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmMetricBizConditionId + " 的指标-业务限定记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmMetricBizConditionId + " 的指标-业务限定记录已存在。");
                        }
                    }
                } catch (Exception e) {
                    failureNum++;
                    String errorMsg = "数据导入失败，错误信息：" + e.getMessage();
                    failureMessages.add(errorMsg);
                    log.error(errorMsg, e);
                    throw new ServiceException(errorMsg);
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

    /**
     * 在主表事务中保存限定子记录，基本信息版本在全部保存成功后判断并记录。
     *
     * @param parent 当前业务限定主表记录
     * @param request 子记录列表；相应配置仍启用时，null表示保留，空列表表示清空
     */
    private void saveChildren(DmMetricBizConditionDO parent, DmMetricBizConditionSaveReqVO request) {
        Long id = parent.getId();
        boolean composite = DmMetricConfigurationType.COMPOSITE.getCode().equals(parent.getConfigurationType());
        boolean segmented = DmMetricLogicWay.SEGMENTED.getCode().equals(parent.getComputationalLogicWay());
        Map<Long, Long> segmentIds = new HashMap<>();
        if (!segmented || request.getSegmentLogicList() != null) {
            dmMetricBizConditionSegmentLogicMapper.delete(Wrappers.lambdaQuery(DmMetricBizConditionSegmentLogicDO.class)
                    .eq(DmMetricBizConditionSegmentLogicDO::getBizConditionId, id));
            if (segmented) for (DmMetricBizConditionSegmentLogicSaveReqVO item : request.getSegmentLogicList()) {
                DmMetricBizConditionSegmentLogicDO row = BeanUtils.toBean(item, DmMetricBizConditionSegmentLogicDO.class);
                Long oldId = row.getId();
                row.setId(null);
                row.setBizConditionId(id);
                row.setVersion(parent.getVersion());
                row.setDelFlag(false);
                if (row.getValidFlag() == null) row.setValidFlag(true);
                if (row.getBeginDate() != null && row.getEndDate() != null && row.getBeginDate().after(row.getEndDate())) {
                    throw new ServiceException("时段开始时间不能晚于结束时间");
                }
                dmMetricBizConditionSegmentLogicMapper.insert(row);
                if (oldId != null) segmentIds.put(oldId, row.getId());
            }
        }
        if (!composite || request.getLogicTreeList() != null) {
            dmMetricBizConditionLogicTreeMapper.delete(Wrappers.lambdaQuery(DmMetricBizConditionLogicTreeDO.class)
                    .eq(DmMetricBizConditionLogicTreeDO::getBizConditionId, id));
            if (composite) {
                Map<Long, Long> parents = new HashMap<>();
                for (DmMetricBizConditionLogicTreeSaveReqVO node : request.getLogicTreeList()) {
                    if (node.getId() != null && parents.containsKey(node.getId())) {
                        throw new ServiceException("逻辑树节点ID重复");
                    }
                    if (node.getId() != null) parents.put(node.getId(), node.getParentId());
                }
                for (Long nodeId : parents.keySet()) {
                    Set<Long> visited = new HashSet<>();
                    Long current = nodeId;
                    while (current != null && current != 0L) {
                        if (!visited.add(current)) {
                            throw new ServiceException("组合限定逻辑树不能包含循环");
                        }
                        current = parents.get(current);
                    }
                }
                Map<Long, Long> treeIds = new HashMap<>();
                List<DmMetricBizConditionLogicTreeDO> rows = new ArrayList<>();
                for (DmMetricBizConditionLogicTreeSaveReqVO item : request.getLogicTreeList()) {
                    DmMetricBizConditionLogicTreeDO row = BeanUtils.toBean(item, DmMetricBizConditionLogicTreeDO.class);
                    Long oldId = row.getId();
                    row.setId(null);
                    row.setParentId(null);
                    row.setBizConditionId(id);
                    row.setVersion(parent.getVersion());
                    row.setDelFlag(false);
                    if (row.getValidFlag() == null) row.setValidFlag(true);
                    if (row.getBaseBizConditionId() != null && Objects.equals(row.getBaseBizConditionId(), id)) {
                        throw new ServiceException("组合限定不能引用自身");
                    }
                    if (row.getSegmentLogicId() != null && request.getSegmentLogicList() != null) {
                        row.setSegmentLogicId(segmentIds.get(row.getSegmentLogicId()));
                        if (row.getSegmentLogicId() == null) {
                            throw new ServiceException("组合逻辑引用的时段不存在");
                        }
                    }
                    dmMetricBizConditionLogicTreeMapper.insert(row);
                    if (oldId != null) treeIds.put(oldId, row.getId());
                    rows.add(row);
                }
                for (int i = 0; i < rows.size(); i++) {
                    Long oldParent = request.getLogicTreeList().get(i).getParentId();
                    if (oldParent == null || oldParent == 0L) continue;
                    Long newParent = treeIds.get(oldParent);
                    if (newParent == null || Objects.equals(newParent, rows.get(i).getId())) {
                        throw new ServiceException("组合限定逻辑树的父节点无效");
                    }
                    rows.get(i).setParentId(newParent);
                    dmMetricBizConditionLogicTreeMapper.updateById(rows.get(i));
                }
            }
        } else if (request.getSegmentLogicList() != null) {
            // 只更换时段时，已有逻辑树关联也必须指向新的时段ID。
            for (DmMetricBizConditionLogicTreeDO node : dmMetricBizConditionLogicTreeMapper.selectList(
                    Wrappers.lambdaQuery(DmMetricBizConditionLogicTreeDO.class).eq(DmMetricBizConditionLogicTreeDO::getBizConditionId, id))) {
                if (!segmented && node.getSegmentLogicId() != null) {
                    dmMetricBizConditionLogicTreeMapper.update(null, Wrappers.lambdaUpdate(DmMetricBizConditionLogicTreeDO.class)
                            .eq(DmMetricBizConditionLogicTreeDO::getId, node.getId())
                            .set(DmMetricBizConditionLogicTreeDO::getSegmentLogicId, null));
                } else if (node.getSegmentLogicId() != null) {
                    Long replacement = segmentIds.get(node.getSegmentLogicId());
                    if (replacement == null) {
                        throw new ServiceException("删除时段前请同步修改该时段的组合逻辑");
                    }
                    node.setSegmentLogicId(replacement);
                    dmMetricBizConditionLogicTreeMapper.updateById(node);
                }
            }
        }
    }

    /** 保存当前基本信息版本，审计字段由 MyBatis 自动填充。 */
    private void writeCondition(DmMetricBizConditionDO data, DmMetricUpdateType type, String message) {
        DmMetricBizConditionLogDO record = DmMetricBizConditionConvert.INSTANCE.convertToLogDO(data);
        record.setId(null);
        record.setBizConditionId(data.getId());
        record.setVersion(Math.toIntExact(data.getVersion()));
        record.setDelFlag(false);
        record.setUpdateType(type.getCode());
        record.setUpdateMsg(message);
        dmMetricBizConditionLogMapper.insert(record);
    }
}
