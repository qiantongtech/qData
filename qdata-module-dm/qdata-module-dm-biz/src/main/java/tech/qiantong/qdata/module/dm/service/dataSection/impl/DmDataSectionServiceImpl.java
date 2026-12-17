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

package tech.qiantong.qdata.module.dm.service.dataSection.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.entity.SysDictData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.dataSection.dto.DmDataSectionRespDTO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionNamingRuleDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionNamingRuleMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmDataLayerMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionService;
import tech.qiantong.qdata.module.system.service.ISysDictTypeService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据板块Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmDataSectionServiceImpl  extends ServiceImpl<DmDataSectionMapper,DmDataSectionDO> implements IDmDataSectionService {
    private static final String NAMING_RULE_DICT_TYPE = "dm_data_section_naming_rule_type";
    private static final List<Long> NAMING_RULE_TYPE_ORDER = Arrays.asList(1L, 2L, 3L, 4L);
    private static final Set<Long> NAMING_RULE_TYPES = new HashSet<>(NAMING_RULE_TYPE_ORDER);

    @Resource
    private DmDataSectionMapper dmDataSectionMapper;
    @Resource
    private DmDataSectionNamingRuleMapper dmDataSectionNamingRuleMapper;
    @Resource
    private DmDataLayerMapper dmDataLayerMapper;
    @Resource
    private ISysDictTypeService sysDictTypeService;
    @Resource
    private DmThemeDomainMapper dmThemeDomainMapper;
    @Resource
    private DmModelMapper dmModelMapper;

    @Override
    public PageResult<DmDataSectionDO> getDmDataSectionPage(DmDataSectionPageReqVO pageReqVO) {
        return dmDataSectionMapper.selectPage(pageReqVO);
    }

    @Override
    public Long createDmDataSection(DmDataSectionSaveReqVO createReqVO) {
        validateSaveRequest(createReqVO);
        validateEngNameUnique(createReqVO.getEngName(), null);
        DmDataSectionDO dataSection = BeanUtils.toBean(createReqVO, DmDataSectionDO.class);
        dataSection.setIcon(normalizeIcon(createReqVO.getIcon()));
        if (dataSection.getValidFlag() == null) {
            dataSection.setValidFlag(true);
        }
        dmDataSectionMapper.insert(dataSection);
        insertNamingRules(dataSection.getId(), createReqVO.getNamingRules(), createReqVO, false);
        return dataSection.getId();
    }

    @Override
    public int updateDmDataSection(DmDataSectionSaveReqVO updateReqVO) {
        DmDataSectionDO existingDataSection = updateReqVO.getId() == null
                ? null : dmDataSectionMapper.selectById(updateReqVO.getId());
        if (existingDataSection == null) {
            return 0;
        }
        validateSaveRequest(updateReqVO);
        validateEngNameUnique(updateReqVO.getEngName(), updateReqVO.getId());
        validateDisableDataSection(existingDataSection, updateReqVO.getValidFlag());
        DmDataSectionDO updateObj = BeanUtils.toBean(updateReqVO, DmDataSectionDO.class);
        updateObj.setIcon(null);
        int updated = dmDataSectionMapper.update(updateObj, Wrappers.<DmDataSectionDO>lambdaUpdate()
                .eq(DmDataSectionDO::getId, updateReqVO.getId())
                .set(DmDataSectionDO::getIcon, normalizeIcon(updateReqVO.getIcon())));
        upsertNamingRules(updateReqVO);
        return updated;
    }

    @Override
    public int updateDmDataSectionStatus(DmDataSectionStatusReqVO statusReqVO) {
        DmDataSectionDO existingDataSection = dmDataSectionMapper.selectById(statusReqVO.getId());
        if (existingDataSection == null) {
            return 0;
        }
        validateDisableDataSection(existingDataSection, statusReqVO.getValidFlag());
        DmDataSectionDO update = new DmDataSectionDO();
        update.setId(statusReqVO.getId());
        update.setValidFlag(statusReqVO.getValidFlag());
        update.setUpdatorId(statusReqVO.getUpdatorId());
        update.setUpdateBy(statusReqVO.getUpdateBy());
        update.setUpdateTime(statusReqVO.getUpdateTime());
        return dmDataSectionMapper.updateById(update);
    }

    private void validateDisableDataSection(DmDataSectionDO dataSection, Boolean validFlag) {
        if (!Boolean.TRUE.equals(dataSection.getValidFlag()) || !Boolean.FALSE.equals(validFlag)) {
            return;
        }
        List<DmDataSectionRespVO> statistics = dmDataSectionMapper.selectStatistics(
                Collections.singletonList(dataSection.getId()));
        if (statistics != null && statistics.stream().anyMatch(item ->
                defaultZero(item.getThemeDomainCount()) > 0
                        || defaultZero(item.getBusinessObjectCount()) > 0
                        || defaultZero(item.getBusinessActivityCount()) > 0)) {
            throw new ServiceException("数据板块存在主题域、业务对象或业务活动引用，不能禁用");
        }
        Long modelCount = dmModelMapper.selectCount(Wrappers.<DmModelDO>lambdaQuery()
                .eq(DmModelDO::getDataSectionId, dataSection.getId())
                .eq(DmModelDO::getDelFlag, false));
        if (modelCount != null && modelCount > 0) {
            throw new ServiceException("数据板块已被逻辑表引用，不能禁用");
        }
    }

    @Override
    public void fillStatistics(List<DmDataSectionRespVO> dataSections) {
        if (dataSections == null || dataSections.isEmpty()) {
            return;
        }
        Map<Long, DmDataSectionRespVO> dataSectionMap = new LinkedHashMap<>();
        for (DmDataSectionRespVO dataSection : dataSections) {
            dataSection.setThemeDomainCount(0L);
            dataSection.setBusinessObjectCount(0L);
            dataSection.setBusinessActivityCount(0L);
            if (dataSection.getId() != null) {
                dataSectionMap.put(dataSection.getId(), dataSection);
            }
        }
        if (dataSectionMap.isEmpty()) {
            return;
        }
        List<Long> ids = new ArrayList<>(dataSectionMap.keySet());
        List<DmDataSectionRespVO> statistics = dmDataSectionMapper.selectStatistics(ids);
        if (statistics == null) {
            return;
        }
        for (DmDataSectionRespVO item : statistics) {
            DmDataSectionRespVO target = dataSectionMap.get(item.getId());
            if (target != null) {
                target.setThemeDomainCount(defaultZero(item.getThemeDomainCount()));
                target.setBusinessObjectCount(defaultZero(item.getBusinessObjectCount()));
                target.setBusinessActivityCount(defaultZero(item.getBusinessActivityCount()));
            }
        }
    }

    @Override
    public int removeDmDataSection(Collection<Long> idList) {
        List<Long> canDeleteIds = (List<Long>) checkBatchDelete(idList).get("canDeleteIds");
        if (canDeleteIds.isEmpty()) {
            return 0;
        }
        dmDataSectionNamingRuleMapper.deleteByDataSectionIds(canDeleteIds);
        return dmDataSectionMapper.deleteBatchIds(canDeleteIds);
    }

    @Override
    public Map<String, Object> checkBatchDelete(Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) {
            return emptyBatchDeleteResult();
        }
        Set<Long> requestedIds = new LinkedHashSet<>(idList);
        Set<Long> cannotDeleteIds = dmThemeDomainMapper.selectList(Wrappers.lambdaQuery(DmThemeDomainDO.class)
                        .select(DmThemeDomainDO::getDataSectionId)
                        .in(DmThemeDomainDO::getDataSectionId, requestedIds)).stream()
                .map(DmThemeDomainDO::getDataSectionId)
                .collect(Collectors.toSet());
        List<Long> canDeleteIds = new ArrayList<>();
        for (DmDataSectionDO dataSection : dmDataSectionMapper.selectBatchIds(requestedIds)) {
            if (Boolean.TRUE.equals(dataSection.getValidFlag()) || cannotDeleteIds.contains(dataSection.getId())) {
                cannotDeleteIds.add(dataSection.getId());
            } else {
                canDeleteIds.add(dataSection.getId());
            }
        }
        return buildBatchDeleteResult(canDeleteIds, cannotDeleteIds.size());
    }

    private Map<String, Object> emptyBatchDeleteResult() {
        return buildBatchDeleteResult(new ArrayList<>(), 0);
    }

    private Map<String, Object> buildBatchDeleteResult(List<Long> canDeleteIds, int cannotDeleteCount) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("canDeleteCount", canDeleteIds.size());
        result.put("cannotDeleteCount", cannotDeleteCount);
        result.put("canDeleteIds", canDeleteIds);
        return result;
    }

    @Override
    public DmDataSectionDO getDmDataSectionById(Long id) {
        return dmDataSectionMapper.selectById(id);
    }

    @Override
    public DmDataSectionRespVO getDmDataSectionDetailById(Long id) {
        DmDataSectionDO dataSection = dmDataSectionMapper.selectById(id);
        if (dataSection == null) {
            return null;
        }
        DmDataSectionRespVO detail = BeanUtils.toBean(dataSection, DmDataSectionRespVO.class);
        List<DmDataSectionNamingRuleDO> rules = dmDataSectionNamingRuleMapper.selectByDataSectionId(id);
        if (rules != null && !rules.isEmpty()) {
            List<SysDictData> dictList = sysDictTypeService.selectDictDataByType(NAMING_RULE_DICT_TYPE);
            Map<String, String> typeNames = new LinkedHashMap<>();
            if (dictList != null) {
                for (SysDictData dict : dictList) {
                    typeNames.put(dict.getDictValue(), dict.getDictLabel());
                }
            }
            rules.sort((left, right) -> Integer.compare(
                    getNamingRuleTypeOrder(left.getType()), getNamingRuleTypeOrder(right.getType())));
            List<DmDataSectionNamingRuleRespVO> ruleResponses = new ArrayList<>(rules.size());
            for (DmDataSectionNamingRuleDO rule : rules) {
                DmDataSectionNamingRuleRespVO ruleResponse =
                        BeanUtils.toBean(rule, DmDataSectionNamingRuleRespVO.class);
                ruleResponse.setTypeName(typeNames.getOrDefault(String.valueOf(ruleResponse.getType()), ""));
                ruleResponses.add(ruleResponse);
            }
            detail.setNamingRules(ruleResponses);
        } else {
            detail.setNamingRules(getLayerNamingRules());
        }
        fillStatistics(Collections.singletonList(detail));
        return detail;
    }

    @Override
    public List<DmDataSectionDO> getDmDataSectionList() {
        return dmDataSectionMapper.selectList();
    }

    @Override
    public Map<Long, DmDataSectionDO> getDmDataSectionMap() {
        List<DmDataSectionDO> dmDataSectionList = dmDataSectionMapper.selectList();
        return dmDataSectionList.stream()
                .collect(Collectors.toMap(
                        DmDataSectionDO::getId,
                        dmDataSectionDO -> dmDataSectionDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }

    @Override
    public List<DmDataSectionNamingRuleRespVO> getLayerNamingRules() {
        List<SysDictData> dictList = sysDictTypeService.selectDictDataByType(NAMING_RULE_DICT_TYPE);
        if (dictList == null || dictList.isEmpty()) {
            throw new ServiceException("命名规则类型字典未配置，请检查字典并刷新缓存");
        }
        List<DmDataLayerDO> layers = dmDataLayerMapper.selectList(new LambdaQueryWrapper<DmDataLayerDO>()
                .orderByAsc(DmDataLayerDO::getId));
        List<DmDataSectionNamingRuleRespVO> result = new ArrayList<>();
        Set<Long> ruleTypes = new HashSet<>();
        for (SysDictData dict : dictList) {
            String dictValue = dict.getDictValue();
            if (dictValue == null) {
                throw new ServiceException("命名规则类型字典值不能为空");
            }
            // 按字典值关联分层编码，避免中文名称变化影响命名规则。
            String layerCode;
            switch (dictValue) {
                case "1":
                    layerCode = "DIM";
                    break;
                case "2":
                case "3":
                    layerCode = "DWD";
                    break;
                case "4":
                    layerCode = "DWS";
                    break;
                default:
                    throw new ServiceException("不支持的命名规则类型：" + dictValue);
            }
            Long type = Long.valueOf(dictValue);
            if (!ruleTypes.add(type)) {
                throw new ServiceException("命名规则类型字典值重复：" + dictValue);
            }
            if (isBlank(dict.getDictLabel())) {
                throw new ServiceException("命名规则类型字典标签不能为空：" + dictValue);
            }
            DmDataLayerDO matchedLayer = null;
            for (DmDataLayerDO layer : layers) {
                if (layer.getEngName() != null
                        && layerCode.equalsIgnoreCase(layer.getEngName().trim())) {
                    if (matchedLayer != null) {
                        throw new ServiceException("数仓分层编码重复：" + layerCode);
                    }
                    matchedLayer = layer;
                }
            }
            if (matchedLayer == null) {
                throw new ServiceException("缺少数仓分层配置：" + layerCode);
            }
            result.add(createLayerRule(matchedLayer, type, dict.getDictLabel()));
        }
        result.sort((left, right) -> Integer.compare(
                getNamingRuleTypeOrder(left.getType()), getNamingRuleTypeOrder(right.getType())));
        return result;
    }

    private DmDataSectionNamingRuleRespVO createLayerRule(DmDataLayerDO layer, Long type, String typeName) {
        if (isBlank(layer.getEngName())) {
            throw new ServiceException("数仓分层缺少英文缩写：" + layer.getName());
        }
        DmDataSectionNamingRuleRespVO rule = new DmDataSectionNamingRuleRespVO();
        rule.setType(type);
        rule.setTypeName(typeName);
        rule.setTableNamePrefix(layer.getEngName().trim().toLowerCase(Locale.ROOT).replaceAll("_+$", "") + "_");
        DmDataSectionNamingRuleDO suffixDefaults = new DmDataSectionNamingRuleDO();
        suffixDefaults.setType(type);
        applyDefaultSuffix(suffixDefaults);
        rule.setDayPrefix(suffixDefaults.getDayPrefix());
        rule.setHourPrefix(suffixDefaults.getHourPrefix());
        rule.setMinutesPrefix(suffixDefaults.getMinutesPrefix());
        rule.setThemeDomainFlag(Long.valueOf(2L).equals(type) || Long.valueOf(3L).equals(type) ? "1" : "0");
        return rule;
    }

    private int getNamingRuleTypeOrder(Long type) {
        int index = NAMING_RULE_TYPE_ORDER.indexOf(type);
        return index >= 0 ? index : Integer.MAX_VALUE;
    }

    private void validateSaveRequest(DmDataSectionSaveReqVO request) {
        if (isBlank(request.getName()) || request.getName().length() > 32) {
            throw new ServiceException("板块名称不能为空且长度不能超过32个字符");
        }
        if (isBlank(request.getEngName()) || request.getEngName().length() > 64
                || !request.getEngName().matches("^[A-Za-z0-9_]+$")) {
            throw new ServiceException("板块英文名称不能为空，且只能包含64位以内的字母、数字和下划线");
        }
        if (request.getArchitectUserId() == null) {
            throw new ServiceException("板块架构师不能为空");
        }
        if (request.getArchitectUserContactNumber() != null
                && request.getArchitectUserContactNumber().length() > 32) {
            throw new ServiceException("板块架构师联系方式长度不能超过32个字符");
        }
        if (request.getDescription() != null && request.getDescription().length() > 256) {
            throw new ServiceException("描述长度不能超过256个字符");
        }
        validateOwnerIds(request.getBusinessOwnerUserIds(), "业务负责人");
        validateOwnerIds(request.getDataOwnerUserIds(), "数据负责人");
        validateNamingRules(request.getNamingRules());
    }

    private void validateOwnerIds(String ownerIds, String fieldName) {
        if (!isBlank(ownerIds) && !ownerIds.matches("^[0-9]+(?:,[0-9]+){0,2}$")) {
            throw new ServiceException(fieldName + "最多选择3人，且必须为逗号分隔的ID");
        }
    }

    private void validateNamingRules(List<DmDataSectionNamingRuleSaveReqVO> namingRules) {
        if (namingRules == null || namingRules.size() != NAMING_RULE_TYPES.size()) {
            throw new ServiceException("命名规则必须包含维度、事实流程、事实事件、汇总4类");
        }
        Set<Long> types = new HashSet<>();
        for (DmDataSectionNamingRuleSaveReqVO namingRule : namingRules) {
            if (namingRule == null || !NAMING_RULE_TYPES.contains(namingRule.getType())
                    || !types.add(namingRule.getType())) {
                throw new ServiceException("命名规则类型必须为1至4且不能重复");
            }
            if (!isBlank(namingRule.getTableNamePrefix()) && namingRule.getTableNamePrefix().length() > 64) {
                throw new ServiceException("命名规则表前缀长度不能超过64个字符");
            }
            if (!("0".equals(namingRule.getThemeDomainFlag()) || "1".equals(namingRule.getThemeDomainFlag()))) {
                throw new ServiceException("主题域缩写标识只能为0或1");
            }
        }
        if (!types.equals(NAMING_RULE_TYPES)) {
            throw new ServiceException("命名规则必须包含维度、事实流程、事实事件、汇总4类");
        }
    }

    private void validateEngNameUnique(String engName, Long excludedId) {
        LambdaQueryWrapper<DmDataSectionDO> query = new LambdaQueryWrapper<DmDataSectionDO>()
                .eq(DmDataSectionDO::getEngName, engName)
                .ne(excludedId != null, DmDataSectionDO::getId, excludedId);
        Long count = dmDataSectionMapper.selectCount(query);
        if (count != null && count > 0) {
            throw new ServiceException("板块英文名称已存在");
        }
    }

    private void insertNamingRules(Long dataSectionId, List<DmDataSectionNamingRuleSaveReqVO> namingRules,
                                   DmDataSectionSaveReqVO auditSource, boolean createdDuringUpdate) {
        for (DmDataSectionNamingRuleSaveReqVO namingRule : namingRules) {
            DmDataSectionNamingRuleDO rule = buildNamingRule(dataSectionId, namingRule);
            rule.setValidFlag(true);
            if (createdDuringUpdate) {
                rule.setCreatorId(auditSource.getUpdatorId());
                rule.setCreateBy(auditSource.getUpdateBy());
                rule.setCreateTime(auditSource.getUpdateTime());
            } else {
                rule.setCreatorId(auditSource.getCreatorId());
                rule.setCreateBy(auditSource.getCreateBy());
                rule.setCreateTime(auditSource.getCreateTime());
            }
            dmDataSectionNamingRuleMapper.insert(rule);
        }
    }

    private void upsertNamingRules(DmDataSectionSaveReqVO request) {
        List<DmDataSectionNamingRuleDO> existingRules =
                dmDataSectionNamingRuleMapper.selectByDataSectionId(request.getId());
        Map<Long, DmDataSectionNamingRuleDO> existingByType = new LinkedHashMap<>();
        List<Long> obsoleteRuleIds = new ArrayList<>();
        if (existingRules != null) {
            for (DmDataSectionNamingRuleDO existingRule : existingRules) {
                Long type = existingRule.getType();
                if (!NAMING_RULE_TYPES.contains(type) || existingByType.containsKey(type)) {
                    obsoleteRuleIds.add(existingRule.getId());
                } else {
                    existingByType.put(type, existingRule);
                }
            }
        }
        if (!obsoleteRuleIds.isEmpty()) {
            dmDataSectionNamingRuleMapper.deleteBatchIds(obsoleteRuleIds);
        }
        for (DmDataSectionNamingRuleSaveReqVO namingRule : request.getNamingRules()) {
            DmDataSectionNamingRuleDO existing = existingByType.get(namingRule.getType());
            if (existing == null) {
                insertNamingRules(request.getId(), Arrays.asList(namingRule), request, true);
                continue;
            }
            DmDataSectionNamingRuleDO update = buildNamingRule(request.getId(), namingRule);
            update.setId(existing.getId());
            update.setUpdatorId(request.getUpdatorId());
            update.setUpdateBy(request.getUpdateBy());
            update.setUpdateTime(request.getUpdateTime());
            dmDataSectionNamingRuleMapper.updateById(update);
        }
    }

    private DmDataSectionNamingRuleDO buildNamingRule(Long dataSectionId,
                                                       DmDataSectionNamingRuleSaveReqVO request) {
        DmDataSectionNamingRuleDO rule = BeanUtils.toBean(request, DmDataSectionNamingRuleDO.class);
        rule.setId(null);
        rule.setDataSectionId(dataSectionId);
        if (isBlank(rule.getTableNamePrefix())) {
            throw new ServiceException("命名规则表前缀不能为空，请检查数仓分层配置");
        }
        return rule;
    }

    private void applyDefaultSuffix(DmDataSectionNamingRuleDO rule) {
        if (Long.valueOf(1L).equals(rule.getType())) {
            rule.setDayPrefix(defaultIfBlank(rule.getDayPrefix(), null));
            rule.setHourPrefix(defaultIfBlank(rule.getHourPrefix(), "_hf"));
            rule.setMinutesPrefix(defaultIfBlank(rule.getMinutesPrefix(), "_mf"));
        } else if (Long.valueOf(2L).equals(rule.getType())) {
            rule.setDayPrefix(defaultIfBlank(rule.getDayPrefix(), "_da"));
            rule.setHourPrefix(defaultIfBlank(rule.getHourPrefix(), null));
            rule.setMinutesPrefix(defaultIfBlank(rule.getMinutesPrefix(), null));
        } else if (Long.valueOf(3L).equals(rule.getType())) {
            rule.setDayPrefix(defaultIfBlank(rule.getDayPrefix(), "_di"));
            rule.setHourPrefix(defaultIfBlank(rule.getHourPrefix(), "_hi"));
            rule.setMinutesPrefix(defaultIfBlank(rule.getMinutesPrefix(), "_mi"));
        } else if (Long.valueOf(4L).equals(rule.getType())) {
            rule.setDayPrefix(defaultIfBlank(rule.getDayPrefix(), null));
            rule.setHourPrefix(defaultIfBlank(rule.getHourPrefix(), "_hh"));
            rule.setMinutesPrefix(defaultIfBlank(rule.getMinutesPrefix(), "_mm"));
        }
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value;
    }

    private Long defaultZero(Long value) {
        return value == null ? 0L : value;
    }

    private String normalizeIcon(String icon) {
        return isBlank(icon) ? null : icon;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }


        /**
         * 导入数据板块数据
         *
         * @param importExcelList 数据板块数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmDataSection(List<DmDataSectionRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmDataSectionRespVO respVO : importExcelList) {
                try {
                    DmDataSectionDO dmDataSectionDO = BeanUtils.toBean(respVO, DmDataSectionDO.class);
                    Long dmDataSectionId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmDataSectionId != null) {
                            DmDataSectionDO existingDmDataSection = dmDataSectionMapper.selectById(dmDataSectionId);
                            if (existingDmDataSection != null) {
                                dmDataSectionMapper.updateById(dmDataSectionDO);
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmDataSectionId + " 的数据板块记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmDataSectionId + " 的数据板块记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmDataSectionDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmDataSectionId);
                        DmDataSectionDO existingDmDataSection = dmDataSectionMapper.selectOne(queryWrapper);
                        if (existingDmDataSection == null) {
                            dmDataSectionMapper.insert(dmDataSectionDO);
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmDataSectionId + " 的数据板块记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmDataSectionId + " 的数据板块记录已存在。");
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

    @Override
    public List<DmDataSectionRespDTO> listValid() {
        // 按创建时间倒序，保证目录树根节点的展示顺序稳定（最新创建的排在前面）
        List<DmDataSectionDO> dataSectionList = this.list(Wrappers.lambdaQuery(DmDataSectionDO.class)
                .eq(DmDataSectionDO::getValidFlag, "1")
                .orderByDesc(DmDataSectionDO::getCreateTime));
        return BeanUtils.toBean(dataSectionList, DmDataSectionRespDTO.class);
    }
}
