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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.domain.entity.SysDictData;
import tech.qiantong.qdata.common.core.domain.entity.SysUser;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityBizType;
import tech.qiantong.qdata.module.dm.api.recentActivity.enums.DmRecentActivityOperationType;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.*;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelDwsMatchRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricAtomicDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedBizConditionRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricDerivedDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelCollectStatisticsRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnLogicModelRelDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelDO;
import tech.qiantong.qdata.module.dm.dal.mapper.dataSection.DmDataSectionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.dm.DmThemeDomainMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricAtomicMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricBizConditionMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricDerivedBizConditionRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.metric.DmMetricDerivedMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelCollectStatisticsRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelColumnLogicModelRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.model.DmModelMapper;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricDerivedLogService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricDerivedService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelLogService;
import tech.qiantong.qdata.module.dm.service.recentActivity.DmRecentActivityRecorder;
import tech.qiantong.qdata.module.dm.utils.category.DmCategoryCountUtils;
import tech.qiantong.qdata.module.dm.utils.model.DmModelColumnSizeUtils;
import tech.qiantong.qdata.module.system.api.category.dto.SystemCategoryRespDTO;
import tech.qiantong.qdata.module.system.service.ISysDictDataService;
import tech.qiantong.qdata.module.system.service.ISysUserService;
import tech.qiantong.qdata.mybatis.config.MasterDataSourceConfig;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 指标-派生指标Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmMetricDerivedServiceImpl  extends ServiceImpl<DmMetricDerivedMapper,DmMetricDerivedDO> implements IDmMetricDerivedService {
    @Resource
    private DmRecentActivityRecorder activityRecorder;

    @Resource
    private DmMetricDerivedMapper dmMetricDerivedMapper;

    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private IDmMetricDerivedLogService dmMetricDerivedLogService;

    @Resource
    @Lazy
    private IDmModelLogService dmModelLogService;

    @Resource
    private IDmModelColumnService dmModelColumnService;

    @Resource
    private Validator validator;
    @Resource
    private DmMetricDerivedBizConditionRelMapper bizConditionRelMapper;
    @Resource
    private DmModelMapper dmModelMapper;
    @Resource
    private DmModelColumnLogicModelRelMapper logicModelRelMapper;
    @Resource
    private DmMetricAtomicMapper dmMetricAtomicMapper;
    @Resource
    private DmMetricBizConditionMapper dmMetricBizConditionMapper;
    @Resource
    private DmModelCollectStatisticsRelMapper statisticsRelMapper;
    @Resource
    private DmEntityMapper dmEntityMapper;
    @Resource
    private DmThemeDomainMapper themeDomainMapper;
    @Resource
    private DmDataSectionMapper dataSectionMapper;
    @Resource
    private ISysDictDataService sysDictDataService;
    @Resource
    private ISysUserService sysUserService;

    @Override
    @Transactional(readOnly = true)
    public DmMetricDerivedOptionsRespVO getOptionsByGrains(List<Long> statisticsEntityIds, String dataTimeliness) {
        DmMetricDerivedOptionsRespVO result = new DmMetricDerivedOptionsRespVO();
        Map<Long, DmModelDO> modelMap = findDependencyModels(statisticsEntityIds, dataTimeliness);
        if (modelMap.isEmpty()) return result;
        List<Long> modelIds = new ArrayList<>(modelMap.keySet());
        result.setModelIds(modelIds);
        result.setAtomicOptions(dmMetricAtomicMapper.selectList(Wrappers.lambdaQuery(DmMetricAtomicDO.class)
                .select(DmMetricAtomicDO::getId, DmMetricAtomicDO::getName, DmMetricAtomicDO::getEngName,
                        DmMetricAtomicDO::getModelId, DmMetricAtomicDO::getDataType,
                        DmMetricAtomicDO::getUnitTypeId, DmMetricAtomicDO::getUnitTypeCode,
                        DmMetricAtomicDO::getUnitId, DmMetricAtomicDO::getUnitCode, DmMetricAtomicDO::getUnitName)
                .in(DmMetricAtomicDO::getModelId, modelIds)
                .orderByAsc(DmMetricAtomicDO::getName, DmMetricAtomicDO::getId))
                .stream().map(item -> {
                    DmMetricDerivedOptionsRespVO.Option option = toOption(item.getId(), item.getName(), item.getEngName(), modelMap.get(item.getModelId()));
                    option.setDataType(item.getDataType());
                    option.setUnitTypeId(item.getUnitTypeId());
                    option.setUnitTypeCode(item.getUnitTypeCode());
                    option.setUnitId(item.getUnitId());
                    option.setUnitCode(item.getUnitCode());
                    option.setUnitName(item.getUnitName());
                    return option;
                }).collect(Collectors.toList()));
        result.setConditionOptions(dmMetricBizConditionMapper.selectList(Wrappers.lambdaQuery(DmMetricBizConditionDO.class)
                .select(DmMetricBizConditionDO::getId, DmMetricBizConditionDO::getName, DmMetricBizConditionDO::getEngName, DmMetricBizConditionDO::getModelId)
                .in(DmMetricBizConditionDO::getModelId, modelIds)
                .orderByAsc(DmMetricBizConditionDO::getName, DmMetricBizConditionDO::getId))
                .stream().map(item -> toOption(item.getId(), item.getName(), item.getEngName(), modelMap.get(item.getModelId())))
                .collect(Collectors.toList()));
        return result;
    }

    /** 下拉选项和上游依赖共用模型范围，按 ID 去重，避免两处查询口径漂移。 */
    private Map<Long, DmModelDO> findDependencyModels(List<Long> statisticsEntityIds, String dataTimeliness) {
        if (statisticsEntityIds == null || statisticsEntityIds.isEmpty() || StringUtils.isBlank(dataTimeliness)) return Collections.emptyMap();
        List<Long> entityIds = statisticsEntityIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (entityIds.isEmpty()) return Collections.emptyMap();

        // 直接表按粒度和时效匹配；失效状态不排除，@TableLogic 自动排除已删除数据。
        List<DmModelDO> models = dmModelMapper.selectList(Wrappers.lambdaQuery(DmModelDO.class)
                .in(DmModelDO::getEntityId, entityIds)
                .eq(DmModelDO::getDataTimeliness, dataTimeliness)
                .orderByAsc(DmModelDO::getId));
        Map<Long, DmModelDO> modelMap = models.stream().collect(Collectors.toMap(
                DmModelDO::getId, model -> model, (first, second) -> first, LinkedHashMap::new));
        if (modelMap.isEmpty()) return modelMap;
        // 只扩展直接表已保存的一层关联；关联表时效不受限制，失效记录保留，逻辑删除记录自动排除。
        Set<Long> relatedIds = logicModelRelMapper.selectList(Wrappers.lambdaQuery(DmModelColumnLogicModelRelDO.class)
                .in(DmModelColumnLogicModelRelDO::getModelId, modelMap.keySet())).stream()
                .map(DmModelColumnLogicModelRelDO::getLogicModelId).filter(Objects::nonNull)
                .map(id -> { try { return Long.valueOf(id); } catch (NumberFormatException ex) { return null; } })
                .filter(Objects::nonNull).filter(id -> !modelMap.containsKey(id)).collect(Collectors.toSet());
        if (!relatedIds.isEmpty()) {
            dmModelMapper.selectList(Wrappers.lambdaQuery(DmModelDO.class).in(DmModelDO::getId, relatedIds)
                    .orderByAsc(DmModelDO::getId)).forEach(model -> modelMap.putIfAbsent(model.getId(), model));
        }
        return modelMap;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DmModelRespVO> getUpstreamDependencies(Long id) {
        DmMetricDerivedDO derived = dmMetricDerivedMapper.selectById(id);
        if (derived == null) throw new ServiceException("派生指标不存在或已删除");
        DmModelDO summary = derived.getModelId() == null ? null : dmModelMapper.selectById(derived.getModelId());
        if (summary == null) return Collections.emptyList();
        // 统计粒度从指标已保存的归属汇总表读取，不信任客户端重新传入的粒度和时效。
        List<Long> grains = statisticsRelMapper.selectList(Wrappers.lambdaQuery(DmModelCollectStatisticsRelDO.class)
                .eq(DmModelCollectStatisticsRelDO::getModelId, summary.getId())).stream()
                .map(DmModelCollectStatisticsRelDO::getEntityId).collect(Collectors.toList());
        Collection<DmModelDO> models = findDependencyModels(grains, derived.getDataTimeliness()).values();
        if (models.isEmpty()) return Collections.emptyList();
        // 展示属性由 Mapper 一次关联查询，避免按负责人逐个访问用户表。
        return dmModelMapper.selectUpstreamModelsByIds(models.stream().map(DmModelDO::getId).collect(Collectors.toList()));
    }

    private DmMetricDerivedOptionsRespVO.Option toOption(Long id, String name, String engName, DmModelDO model) {
        DmMetricDerivedOptionsRespVO.Option option = new DmMetricDerivedOptionsRespVO.Option();
        option.setId(id);
        option.setName(name);
        option.setEngName(engName);
        option.setModelId(model.getId());
        option.setTableNameNotation(model.getTableNameNotation());
        option.setModelComment(model.getModelComment());
        return option;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<DmMetricDerivedRespVO> getDmMetricDerivedPage(DmMetricDerivedPageReqVO pageReqVO) {
        PageResult<DmMetricDerivedRespVO> page = dmMetricDerivedMapper.selectPage(pageReqVO);
        List<DmMetricDerivedRespVO> rows = page.getRows();
        if (rows.isEmpty()) return page;
        Set<Long> modelIds = rows.stream().map(DmMetricDerivedRespVO::getModelId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        List<DmModelCollectStatisticsRelDO> relations = modelIds.isEmpty() ? Collections.emptyList()
                : statisticsRelMapper.selectList(Wrappers.lambdaQuery(DmModelCollectStatisticsRelDO.class)
                        .in(DmModelCollectStatisticsRelDO::getModelId, modelIds)
                        .orderByAsc(DmModelCollectStatisticsRelDO::getEntityId));
        Set<Long> entityIds = relations.stream().map(DmModelCollectStatisticsRelDO::getEntityId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> entityNames = entityIds.isEmpty() ? Collections.emptyMap()
                : dmEntityMapper.selectList(Wrappers.lambdaQuery(DmEntityDO.class)
                        .in(DmEntityDO::getId, entityIds)).stream()
                        .collect(Collectors.toMap(DmEntityDO::getId, DmEntityDO::getName));
        Map<Long, List<Long>> modelGrains = relations.stream().filter(rel -> rel.getEntityId() != null)
                .collect(Collectors.groupingBy(DmModelCollectStatisticsRelDO::getModelId,
                        Collectors.mapping(DmModelCollectStatisticsRelDO::getEntityId, Collectors.toList())));
        Map<String, String> periodLabels = getDictionaryLabels("dm_metric_derived_statistic_period");
        for (DmMetricDerivedRespVO row : rows) {
            List<Long> grains = modelGrains.getOrDefault(row.getModelId(), Collections.emptyList())
                    .stream().distinct().collect(Collectors.toList());
            row.setStatisticsEntityIds(grains);
            row.setGrains(grains.stream().map(entityNames::get).filter(Objects::nonNull).collect(Collectors.toList()));
            row.setStatisticsPeriod(periodLabels.getOrDefault(row.getStatisticPeriod(), row.getStatisticPeriod()));
        }
        fillBizConditions(rows);
        return page;
    }

    /** 分页后批量回填业务限定，当前关系表是唯一来源，不回退旧单选字段。 */
    private void fillBizConditions(List<DmMetricDerivedRespVO> rows) {
        if (rows.isEmpty()) {
            return;
        }
        List<Long> derivedIds = rows.stream().map(DmMetricDerivedRespVO::getId).collect(Collectors.toList());
        Map<Long, List<Long>> relationIds = bizConditionRelMapper.selectList(
                Wrappers.lambdaQuery(DmMetricDerivedBizConditionRelDO.class)
                        .in(DmMetricDerivedBizConditionRelDO::getDerivedId, derivedIds)
                        .eq(DmMetricDerivedBizConditionRelDO::getValidFlag, true)
                        .orderByAsc(DmMetricDerivedBizConditionRelDO::getId)).stream()
                .collect(Collectors.groupingBy(DmMetricDerivedBizConditionRelDO::getDerivedId,
                        Collectors.mapping(DmMetricDerivedBizConditionRelDO::getBizConditionId, Collectors.toList())));
        Set<Long> conditionIds = new HashSet<>();
        for (DmMetricDerivedRespVO row : rows) {
            List<Long> ids = relationIds.getOrDefault(row.getId(), Collections.emptyList());
            row.setBizConditionIds(ids.stream().distinct().sorted().collect(Collectors.toList()));
            conditionIds.addAll(row.getBizConditionIds());
        }
        Map<Long, String> names = conditionIds.isEmpty() ? Collections.emptyMap()
                : dmMetricBizConditionMapper.selectList(Wrappers.lambdaQuery(DmMetricBizConditionDO.class)
                        .in(DmMetricBizConditionDO::getId, conditionIds)).stream()
                        .collect(Collectors.toMap(DmMetricBizConditionDO::getId, DmMetricBizConditionDO::getName));
        for (DmMetricDerivedRespVO row : rows) {
            row.setConditions(row.getBizConditionIds().stream().map(names::get)
                    .filter(Objects::nonNull).collect(Collectors.toList()));
            row.setBizConditionName(String.join("、", row.getConditions()));
            row.setBizConditionIdsText(row.getBizConditionIds().stream()
                    .map(String::valueOf).collect(Collectors.joining(",")));
        }
    }

    /** 完整保存时空数组或未传均表示不关联业务限定，不再兼容旧单选字段。 */
    private List<Long> normalizeBizConditions(DmMetricDerivedSaveReqVO reqVO) {
        List<Long> ids = reqVO.getBizConditionIds();
        if (ids == null) {
            ids = Collections.emptyList();
        }
        if (ids.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ServiceException("业务限定ID无效");
        }
        ids = ids.stream().distinct().sorted().collect(Collectors.toList());
        reqVO.setBizConditionIds(ids);
        return ids;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEngNameAvailable(String engName) {
        return StringUtils.isNotBlank(engName) && dmMetricDerivedMapper.isEngNameAvailable(engName.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEngNameAvailable(String engName, Long excludeId) {
        if (StringUtils.isBlank(engName)) return false;
        return dmMetricDerivedMapper.selectCount(Wrappers.lambdaQuery(DmMetricDerivedDO.class)
                .apply("LOWER(ENG_NAME) = LOWER({0})", engName.trim())
                .ne(excludeId != null, DmMetricDerivedDO::getId, excludeId)) == 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DmModelDwsMatchRespVO> getSummaryTableOptions() {
        return dmModelMapper.selectList(Wrappers.lambdaQuery(DmModelDO.class)
                .select(DmModelDO::getId, DmModelDO::getTableNameNotation, DmModelDO::getModelComment)
                .eq(DmModelDO::getTableType, "DWS").orderByAsc(DmModelDO::getTableNameNotation))
                .stream().map(model -> BeanUtils.toBean(model, DmModelDwsMatchRespVO.class)).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TreeData> getCatTree() {
        List<DmDataSectionDO> sections = dataSectionMapper.selectList(Wrappers.lambdaQuery(DmDataSectionDO.class)
                .eq(DmDataSectionDO::getValidFlag, true).orderByAsc(DmDataSectionDO::getId));
        if (sections.isEmpty()) return Collections.emptyList();

        Map<Long, TreeData> sectionNodes = sections.stream().collect(Collectors.toMap(
                DmDataSectionDO::getId,
                section -> TreeData.builder().name(section.getName())
                        .otherData(JSONObject.of("dataSectionId", section.getId()))
                        .type("1").build(),
                (first, second) -> first, LinkedHashMap::new));
        List<DmThemeDomainDO> domains = themeDomainMapper.selectList(Wrappers.lambdaQuery(DmThemeDomainDO.class)
                .eq(DmThemeDomainDO::getValidFlag, true).orderByAsc(DmThemeDomainDO::getId));
        Map<Long, TreeData> domainNodes = domains.stream().collect(Collectors.toMap(
                DmThemeDomainDO::getId,
                domain -> TreeData.builder().name(domain.getName())
                        .otherData(JSONObject.of("themeDomainId", domain.getId(),
                                "themeDomainCode", domain.getLevelCode(), "themeDomainParentId", domain.getParentId()))
                        .type("2").build(),
                (first, second) -> first, LinkedHashMap::new));

        for (DmThemeDomainDO domain : domains) {
            TreeData parent = domainNodes.get(domain.getParentId());
            if (parent == null) parent = sectionNodes.get(domain.getDataSectionId());
            if (parent != null) {
                if (parent.getChildren() == null) parent.setChildren(new ArrayList<>());
                parent.getChildren().add(domainNodes.get(domain.getId()));
            }
        }

        List<Long> linkedModelIds = dmMetricDerivedMapper.selectList(Wrappers.lambdaQuery(DmMetricDerivedDO.class)
                        .select(DmMetricDerivedDO::getModelId)
                        .isNotNull(DmMetricDerivedDO::getModelId)).stream()
                .map(DmMetricDerivedDO::getModelId).distinct().collect(Collectors.toList());
        List<DmModelDO> summaryModels = linkedModelIds.isEmpty() ? Collections.emptyList()
                : dmModelMapper.selectList(Wrappers.lambdaQuery(DmModelDO.class)
                        .select(DmModelDO::getId, DmModelDO::getThemeDomainId, DmModelDO::getTableNameNotation)
                        .in(DmModelDO::getId, linkedModelIds)
                        .eq(DmModelDO::getTableType, "DWS")
                        .orderByAsc(DmModelDO::getTableNameNotation, DmModelDO::getId));
        for (DmModelDO model : summaryModels) {
            TreeData domain = domainNodes.get(model.getThemeDomainId());
            if (domain == null) continue;
            if (domain.getChildren() == null) domain.setChildren(new ArrayList<>());
            domain.getChildren().add(TreeData.builder().name(model.getTableNameNotation())
                    .otherData(JSONObject.of("modelId", model.getId()))
                    .type("3").build());
        }
        DmCategoryCountUtils.fillByThemeDomainIds(sectionNodes.values(), categoryCountService.countDerivedMetrics());
        TreeData.generateCatTreeIds(sectionNodes.values());
        return new ArrayList<>(sectionNodes.values());
    }

    @Override
    public Long createDmMetricDerived(DmMetricDerivedSaveReqVO createReqVO) {
        validateSaveRequest(createReqVO, DmMetricDerivedSaveReqVO.Create.class);
        createReqVO.setEngName(createReqVO.getEngName().trim());
        createReqVO.setName(createReqVO.getName().trim());
        createReqVO.setCaliber(createReqVO.getCaliber().trim());
        createReqVO.setDescription(createReqVO.getDescription() == null ? null : createReqVO.getDescription().trim());
        if (!isEngNameAvailable(createReqVO.getEngName())) throw new ServiceException("指标英文名已存在！");
        validateDerivedRelations(createReqVO, true);
        validateDictionaryValue("dm_model_data_timeliness", createReqVO.getDataTimeliness(), "统计时效");
        validateDictionaryValue("dm_metric_derived_statistic_period", createReqVO.getStatisticPeriod(), "统计周期");
        validateDictionaryValue("column_type", createReqVO.getDataType(), "数据类型");
        fillOwnerAndUnit(createReqVO);
        DmMetricDerivedDO derived = BeanUtils.toBean(createReqVO, DmMetricDerivedDO.class);
        // 创建审计由入口赋值，主键和首版版本由日志服务统一处理并保存四张表。
        dmMetricDerivedLogService.createDerivedLog(derived, createReqVO.getBizConditionIds());
        ensureDerivedMetricColumn(derived);
        activityRecorder.record(derived.getId(), DmRecentActivityBizType.DERIVED, DmRecentActivityOperationType.CREATE, derived.getName());
        return derived.getId();
    }

    private void ensureDerivedMetricColumn(DmMetricDerivedDO derived) {
        if (derived == null || derived.getId() == null || derived.getModelId() == null) {
            throw new ServiceException("派生指标及归属汇总逻辑表不能为空");
        }
        DmModelDO model = dmModelMapper.selectById(derived.getModelId());
        if (model == null || !"DWS".equals(model.getTableType())) {
            throw new ServiceException("归属汇总逻辑表不存在或不是DWS表");
        }
        // @TableLogic 排除已删除字段；停用字段仍占用指标关联，避免重复创建。
        List<DmModelColumnDO> columns = new ArrayList<>(dmModelColumnService.list(
                Wrappers.lambdaQuery(DmModelColumnDO.class)
                        .eq(DmModelColumnDO::getModelId, model.getId())));
        List<DmModelColumnDO> linked = columns.stream()
                .filter(column -> Objects.equals(column.getMetricId(), derived.getId()))
                .collect(Collectors.toList());
        if (linked.size() > 1) {
            throw new ServiceException("该派生指标已关联多个汇总表字段，请先处理重复数据");
        }
        if (!linked.isEmpty()) {
            if (!"2".equals(linked.get(0).getColumnCat())) {
                throw new ServiceException("派生指标关联字段的字段类别异常");
            }
            return;
        }
        if (columns.stream().anyMatch(column -> column.getEngName() != null
                && column.getEngName().trim().equalsIgnoreCase(derived.getEngName()))) {
            throw new ServiceException("汇总逻辑表已存在同名字段：" + derived.getEngName());
        }
        // DWS 字段没有维度关联，统一为空列表，与模型日志读取旧字段的比较口径一致。
        columns.forEach(column -> column.setDimensionRelations(Collections.emptyList()));

        Long length = DmModelColumnSizeUtils.precision(derived.getDataType(), null, derived.getEngName());
        DmModelColumnDO column = DmModelColumnDO.builder()
                .modelId(model.getId()).metricId(derived.getId())
                .engName(derived.getEngName()).cnName(derived.getName())
                .columnType(derived.getDataType()).columnLength(length)
                .columnScale(DmModelColumnSizeUtils.scale(derived.getDataType(), length, null, derived.getEngName()))
                .columnCat("2").pkFlag("0").nullableFlag("0")
                .sortOrder(columns.stream().map(DmModelColumnDO::getSortOrder)
                        .filter(Objects::nonNull).max(Long::compareTo).orElse(0L) + 1)
                .version(1L).validFlag(Boolean.TRUE).delFlag(Boolean.FALSE)
                .description(derived.getDescription()).build();
        Long operatorId = derived.getUpdatorId() == null ? derived.getCreatorId() : derived.getUpdatorId();
        String operatorName = derived.getUpdatorId() == null ? derived.getCreateBy() : derived.getUpdateBy();
        column.setCreatorId(operatorId);
        column.setCreateBy(operatorName);
        column.setCreateTime(new Date());
        columns.add(column);
        model.setUpdatorId(operatorId);
        model.setUpdateBy(operatorName);
        model.setUpdateTime(new Date());
        if (!Boolean.TRUE.equals(dmModelLogService.updateModelLog(model, columns, "2"))) {
            throw new ServiceException("同步派生指标字段及模型版本失败");
        }
    }

    private void validateDerivedRelations(DmMetricDerivedSaveReqVO reqVO, boolean creating) {
        DmThemeDomainDO domain = themeDomainMapper.selectById(reqVO.getThemeDomainId());
        DmDataSectionDO section = dataSectionMapper.selectById(reqVO.getDataSectionId());
        if (section == null || !Boolean.TRUE.equals(section.getValidFlag()) || domain == null
                || !Boolean.TRUE.equals(domain.getValidFlag())
                || !Objects.equals(domain.getDataSectionId(), reqVO.getDataSectionId())) {
            throw new ServiceException("数据板块与主题域不存在或归属不一致");
        }
        reqVO.setThemeDomainCode(domain.getLevelCode());
        List<Long> grains = reqVO.getStatisticsEntityIds().stream().distinct().sorted().collect(Collectors.toList());
        List<DmEntityDO> entities = dmEntityMapper.selectList(Wrappers.lambdaQuery(DmEntityDO.class)
                .in(DmEntityDO::getId, grains));
        // 新增仅允许启用粒度；编辑允许已停用但未删除的原有粒度。
        if (entities.size() != grains.size() || entities.stream().anyMatch(entity ->
                (creating && !Boolean.TRUE.equals(entity.getValidFlag()))
                        || !("1".equals(entity.getEntityType()) || "2".equals(entity.getEntityType()))
                        || !Objects.equals(entity.getThemeDomainId(), reqVO.getThemeDomainId()))) {
            throw new ServiceException("统计粒度已失效或不属于当前主题域，请重新选择");
        }
        // 复用matchDws的同一条完整集合查询，避免模型服务与指标服务互相注入。
        List<DmModelDO> matches = dmModelMapper.selectDwsByTimelinessAndGrains(
                reqVO.getDataTimeliness(), grains, grains.size(), null);
        if (matches.size() > 1) throw new ServiceException("当前统计时效和统计粒度对应多张汇总逻辑表，请先处理重复数据");
        if (matches.isEmpty() || !Objects.equals(matches.get(0).getId(), reqVO.getModelId())) {
            throw new ServiceException("归属DWS汇总表与统计时效、统计粒度不匹配，请重新选择");
        }
        // 保存校验与下拉使用相同的粒度、时效及一层关联范围，失效状态不影响选择。
        DmMetricDerivedOptionsRespVO options = getOptionsByGrains(grains, reqVO.getDataTimeliness());
        DmMetricDerivedOptionsRespVO.Option atomicOption = options.getAtomicOptions().stream()
                .filter(option -> Objects.equals(option.getId(), reqVO.getAtomicId())).findFirst()
                .orElseThrow(() -> new ServiceException("原子指标已删除或不在当前统计粒度和统计时效范围内"));
        Set<Long> allowedConditions = options.getConditionOptions().stream()
                .map(DmMetricDerivedOptionsRespVO.Option::getId).collect(Collectors.toSet());
        if (!allowedConditions.containsAll(normalizeBizConditions(reqVO))) {
            throw new ServiceException("业务限定已删除或不在当前统计粒度和统计时效范围内");
        }
        // 新建只允许使用原子指标来源逻辑表下的限定；编辑兼容历史跨表数据。
        if (creating) {
            Set<Long> atomicModelConditions = options.getConditionOptions().stream()
                    .filter(option -> atomicOption.getModelId() != null
                            && Objects.equals(option.getModelId(), atomicOption.getModelId()))
                    .map(DmMetricDerivedOptionsRespVO.Option::getId).collect(Collectors.toSet());
            if (!atomicModelConditions.containsAll(normalizeBizConditions(reqVO))) {
                throw new ServiceException("业务限定不属于所选原子指标对应的逻辑表，请重新选择");
            }
        }
    }

    private Map<String, String> getDictionaryLabels(String dictType) {
        SysDictData query = new SysDictData();
        query.setDictType(dictType);
        query.setStatus("0");
        return sysDictDataService.selectDictDataList(query).stream().collect(Collectors.toMap(
                SysDictData::getDictValue, SysDictData::getDictLabel, (first, second) -> first));
    }

    private void validateDictionaryValue(String dictType, String value, String label) {
        if (!getDictionaryLabels(dictType).containsKey(value)) throw new ServiceException(label + "选项已失效，请重新选择");
    }

    private void fillOwnerAndUnit(DmMetricDerivedSaveReqVO reqVO) {
        reqVO.setOwnerUserContactNumber(null);
        if (reqVO.getOwnerUserId() != null) {
            SysUser owner = sysUserService.selectUserById(reqVO.getOwnerUserId());
            if (owner == null || !"0".equals(owner.getDelFlag())) throw new ServiceException("负责人不存在或已删除");
            reqVO.setOwnerUserContactNumber(owner.getPhonenumber());
        }
        // 单位编码、名称和分类由后端回填，清空单位时也清空所有快照字段。
        reqVO.setUnitCode(null);
        reqVO.setUnitName(null);
        reqVO.setUnitTypeId(null);
        reqVO.setUnitTypeCode(null);
        if (reqVO.getUnitId() != null) {
            SystemCategoryRespDTO unit = dmMetricDerivedMapper.selectUnitCategory(reqVO.getUnitId());
            SystemCategoryRespDTO unitType = unit == null ? null : dmMetricDerivedMapper.selectUnitCategory(unit.getParentId());
            if (unit == null || unitType == null) throw new ServiceException("度量单位已失效，请重新选择");
            reqVO.setUnitCode(unit.getCode());
            reqVO.setUnitName(unit.getName());
            reqVO.setUnitTypeId(unitType.getId());
            reqVO.setUnitTypeCode(unitType.getCode());
        }
    }

    @Override
    public int updateDmMetricDerived(DmMetricDerivedSaveReqVO updateReqVO) {
        validateSaveRequest(updateReqVO, DmMetricDerivedSaveReqVO.Update.class);
        DmMetricDerivedDO before = updateReqVO.getId() == null ? null
                : getDmMetricDerivedById(updateReqVO.getId());
        if (before == null) {
            throw new ServiceException("派生指标不存在");
        }
        if (Boolean.TRUE.equals(before.getValidFlag())) {
            throw new ServiceException("已启用的派生指标不能修改，请先禁用");
        }
        updateReqVO.setEngName(updateReqVO.getEngName().trim());
        updateReqVO.setName(updateReqVO.getName().trim());
        updateReqVO.setCaliber(updateReqVO.getCaliber().trim());
        updateReqVO.setDescription(updateReqVO.getDescription() == null ? null : updateReqVO.getDescription().trim());
        if (!isEngNameAvailable(updateReqVO.getEngName(), updateReqVO.getId())) {
            throw new ServiceException("指标英文名已存在！");
        }
        validateDerivedRelations(updateReqVO, false);
        validateDictionaryValue("dm_model_data_timeliness", updateReqVO.getDataTimeliness(), "统计时效");
        validateDictionaryValue("dm_metric_derived_statistic_period", updateReqVO.getStatisticPeriod(), "统计周期");
        validateDictionaryValue("column_type", updateReqVO.getDataType(), "数据类型");
        fillOwnerAndUnit(updateReqVO);
        DmMetricDerivedDO updateObj = BeanUtils.toBean(updateReqVO, DmMetricDerivedDO.class);
        // 使用数据库版本作为基线，不使用请求中的版本；日志服务仅在实际变更时递增它。
        updateObj.setVersion(before.getVersion());
        // 日志服务比较旧内容，仅在业务字段或限定集合变化时递增版本。
        boolean saved = dmMetricDerivedLogService.updateDerivedLog(
                updateObj, updateReqVO.getBizConditionIds(), "2");
        // 即使指标内容未变，也补齐历史缺失字段；字段存在时不新增模型版本。
        if (saved) {
            ensureDerivedMetricColumn(updateObj);
            // 无变化保存也返回成功，只有日志服务生成新版本时才记录修改动态。
            if (!Objects.equals(before.getVersion(), updateObj.getVersion())) {
                DmMetricDerivedDO persisted = dmMetricDerivedMapper.selectById(updateReqVO.getId());
                activityRecorder.record(persisted.getId(), DmRecentActivityBizType.DERIVED,
                        DmRecentActivityOperationType.UPDATE, persisted.getName());
            }
        }
        return saved ? 1 : 0;
    }

    /** 导入会直接调用Service，因此在业务入口也执行与Controller相同的完整参数校验。 */
    private void validateSaveRequest(DmMetricDerivedSaveReqVO request, Class<?> group) {
        if (request == null) {
            throw new ServiceException("派生指标保存参数不能为空");
        }
        Set<ConstraintViolation<DmMetricDerivedSaveReqVO>> violations = validator.validate(request, group);
        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .sorted()
                    .collect(Collectors.joining("；"));
            throw new ServiceException(message);
        }
    }

    @Override
    public Boolean updateStatus(Long id, Boolean validFlag) {
        if (validFlag == null) {
            throw new ServiceException("派生指标状态不能为空");
        }
        DmMetricDerivedDO current = dmMetricDerivedMapper.selectById(id);
        if (current == null) {
            throw new ServiceException("派生指标不存在");
        }
        if (Objects.equals(current.getValidFlag(), validFlag)) {
            return Boolean.TRUE;
        }
        // 使用独立对象仅更新状态和审计字段，不修改查询缓存对象或生成业务版本。
        DmMetricDerivedDO updateObj = new DmMetricDerivedDO();
        updateObj.setId(id);
        updateObj.setValidFlag(validFlag);
        updateObj.setUpdatorId(SecurityUtils.getUserId());
        updateObj.setUpdateBy(SecurityUtils.getLoginUser().getUser().getNickName());
        updateObj.setUpdateTime(new Date());
        return dmMetricDerivedMapper.updateById(updateObj) > 0;
    }

    @Override
    public int removeDmMetricDerived(Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) return 0;
        List<DmMetricDerivedDO> records = dmMetricDerivedMapper.selectBatchIds(idList);
        if (records.stream().anyMatch(record -> Boolean.TRUE.equals(record.getValidFlag()))) {
            throw new ServiceException("已启用的派生指标不能删除，请先禁用");
        }
        // 删除当前业务限定关系，历史版本和历史关系日志保留。
        bizConditionRelMapper.delete(Wrappers.lambdaQuery(DmMetricDerivedBizConditionRelDO.class)
                .in(DmMetricDerivedBizConditionRelDO::getDerivedId, idList));
        // 逐条删除当前指标，仅为删除成功的记录生成活动动态。
        int deleted = 0;
        for (DmMetricDerivedDO record : records) {
            int count = dmMetricDerivedMapper.deleteById(record.getId());
            if (count > 0) {
                activityRecorder.record(record.getId(), DmRecentActivityBizType.DERIVED,
                        DmRecentActivityOperationType.DELETE, record.getName());
            }
            deleted += count;
        }
        return deleted;
    }

    @Override
    public DmMetricDerivedDO getDmMetricDerivedById(Long id) {
        return dmMetricDerivedMapper.selectById(id);
    }

    @Override
    public List<DmMetricDerivedDO> getDmMetricDerivedList() {
        return dmMetricDerivedMapper.selectList();
    }

    @Override
    public Map<Long, DmMetricDerivedDO> getDmMetricDerivedMap() {
        List<DmMetricDerivedDO> dmMetricDerivedList = dmMetricDerivedMapper.selectList();
        return dmMetricDerivedList.stream()
                .collect(Collectors.toMap(
                        DmMetricDerivedDO::getId,
                        dmMetricDerivedDO -> dmMetricDerivedDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 导入与页面保存使用同一条业务链路，防止直接写Mapper绕过关系和版本日志。
     * 任意一条失败最终抛出异常，整个批次由事务回滚。
     */
    @Override
    public String importDmMetricDerived(List<DmMetricDerivedRespVO> importExcelList,
                                       boolean isUpdateSupport, String operName) {
        if (importExcelList == null || importExcelList.isEmpty()) {
            throw new ServiceException("导入数据不能为空！");
        }
        int successCount = 0;
        List<String> failures = new ArrayList<>();
        for (int index = 0; index < importExcelList.size(); index++) {
            DmMetricDerivedRespVO row = importExcelList.get(index);
            try {
                DmMetricDerivedSaveReqVO request = prepareImportRequest(row);
                if (isUpdateSupport) {
                    request.setUpdatorId(SecurityUtils.getUserId());
                    request.setUpdateBy(SecurityUtils.getLoginUser().getUser().getNickName());
                    request.setUpdateTime(new Date());
                    updateDmMetricDerived(request);
                } else {
                    request.setCreatorId(SecurityUtils.getUserId());
                    request.setCreateBy(SecurityUtils.getLoginUser().getUser().getNickName());
                    request.setCreateTime(new Date());
                    createDmMetricDerived(request);
                }
                successCount++;
            } catch (Exception exception) {
                failures.add("第" + (index + 1) + "条：" + exception.getMessage());
                log.error("导入派生指标失败，行号：{}，操作人：{}", index + 1, operName, exception);
            }
        }
        if (!failures.isEmpty()) {
            throw new ServiceException("导入失败，所有变更已回滚：" + String.join("；", failures));
        }
        return "成功导入" + successCount + "条派生指标。";
    }

    /** Excel使用逗号分隔的多选ID；粒度从归属汇总表读取，再走正常匹配校验。 */
    private DmMetricDerivedSaveReqVO prepareImportRequest(DmMetricDerivedRespVO row) {
        if (row == null) {
            throw new ServiceException("导入记录不能为空");
        }
        DmMetricDerivedSaveReqVO request = BeanUtils.toBean(row, DmMetricDerivedSaveReqVO.class);
        if (row.getBizConditionIdsText() != null) {
            List<Long> conditionIds = new ArrayList<>();
            if (StringUtils.isNotBlank(row.getBizConditionIdsText())) {
                try {
                    for (String value : row.getBizConditionIdsText().split("[,，]", -1)) {
                        conditionIds.add(Long.valueOf(value.trim()));
                    }
                } catch (NumberFormatException exception) {
                    throw new ServiceException("业务限定ID集合必须为逗号分隔的数字");
                }
            }
            request.setBizConditionIds(conditionIds);
        }
        if (request.getModelId() != null) {
            List<Long> grains = statisticsRelMapper.selectList(
                    Wrappers.lambdaQuery(DmModelCollectStatisticsRelDO.class)
                            .eq(DmModelCollectStatisticsRelDO::getModelId, request.getModelId()))
                    .stream()
                    .map(DmModelCollectStatisticsRelDO::getEntityId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());
            request.setStatisticsEntityIds(grains);
        }
        return request;
    }

    @Override
    public List<DmMetricDerivedColumnRespVO> listColumnByModelId(Long modelId) {
        MPJLambdaWrapperX<DmMetricDerivedDO> lambdaWrapper = new MPJLambdaWrapperX();

        lambdaWrapper
                .selectAs(DmModelColumnDO::getId, "id")
                .selectAll(DmMetricDerivedDO.class)
                .selectAs(DmModelDO::getModelComment, "modelName")//逻辑模型名称
                .selectAs(DmMetricAtomicDO::getName, "atomicName")//原子指标名称
                .selectAs(DmModelColumnDO::getMetricId, "metricId")
                .selectAs(DmModelColumnDO::getEngName, "engName")
                .selectAs(DmModelColumnDO::getCnName, "cnName")
                .selectAs(DmModelColumnDO::getColumnType, "columnType")
                .selectAs(DmModelColumnDO::getColumnLength, "columnLength")
                .selectAs(DmModelColumnDO::getColumnScale, "columnScale")
                .selectAs(DmModelColumnDO::getDefaultValue, "defaultValue")
                .selectAs(DmModelColumnDO::getPkFlag, "pkFlag")
                .selectAs(DmModelColumnDO::getNullableFlag, "nullableFlag")
                .selectAs(DmModelColumnDO::getColumnCat, "columnCat");

        // 在关联子查询中聚合业务限定，避免一个指标关联多个限定时重复返回模型字段。
        String conditionOrderSql = "c.ID, c.NAME";
        String dbType = MasterDataSourceConfig.getDatabaseType();
        String bizConditionSql;
        if (StringUtils.equals("mysql", dbType)) {
            bizConditionSql = "CONCAT('[', GROUP_CONCAT("
                    + "CONCAT('{\"id\":\"', c.ID, '\",\"name\":\"', c.NAME, '\"}')"
                    + " ORDER BY " + conditionOrderSql + " SEPARATOR ','), ']')";
        } else if (StringUtils.equalsAny(dbType, "kingbase8", "highgo")) {
            bizConditionSql = "'[' || STRING_AGG("
                    + "'{\"id\":\"' || c.ID || '\",\"name\":\"' || c.NAME || '\"}'"
                    + ", ',' ORDER BY " + conditionOrderSql + ") || ']'";
        } else {
            // 达梦等数据库使用 LISTAGG，按业务限定 ID 和名称排序以保持输出稳定。
            bizConditionSql = "'[' || LISTAGG("
                    + "'{\"id\":\"' || c.ID || '\",\"name\":\"' || c.NAME || '\"}'"
                    + ", ',') WITHIN GROUP (ORDER BY " + conditionOrderSql + ") || ']'";
        }
        lambdaWrapper.select("(SELECT " + bizConditionSql
                + " FROM DM_METRIC_DERIVED_BIZ_CONDITION_REL r"
                + " INNER JOIN DM_METRIC_BIZ_CONDITION c ON c.ID = r.BIZ_CONDITION_ID AND c.DEL_FLAG = '0'"
                + " WHERE r.DERIVED_ID = t.ID AND r.DEL_FLAG = '0') AS bizConditionStr");

        lambdaWrapper.innerJoin(DmModelColumnDO.class, DmModelColumnDO::getMetricId, DmMetricDerivedDO::getId)
                .leftJoin(DmModelDO.class, DmModelDO::getId, DmMetricDerivedDO::getModelId)
                .leftJoin(DmMetricAtomicDO.class, DmMetricAtomicDO::getId, DmMetricDerivedDO::getAtomicId);

        lambdaWrapper.eq(DmMetricDerivedDO::getModelId, modelId);
        List<DmMetricDerivedColumnRespVO> rows = baseMapper.selectJoinList(DmMetricDerivedColumnRespVO.class, lambdaWrapper);
        fillColumnBizConditions(rows);
        return rows;
    }

    void fillColumnBizConditions(List<DmMetricDerivedColumnRespVO> rows) {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        List<Long> derivedIds = rows.stream().map(DmMetricDerivedColumnRespVO::getMetricId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (derivedIds.isEmpty()) {
            rows.forEach(row -> {
                row.setBizConditionIds(Collections.emptyList());
                row.setConditions(Collections.emptyList());
                row.setBizConditionName("");
            });
            return;
        }
        Map<Long, List<Long>> conditionIdsByDerivedId = bizConditionRelMapper.selectList(
                        Wrappers.lambdaQuery(DmMetricDerivedBizConditionRelDO.class)
                                .in(DmMetricDerivedBizConditionRelDO::getDerivedId, derivedIds)
                                .eq(DmMetricDerivedBizConditionRelDO::getValidFlag, Boolean.TRUE)
                                .orderByAsc(DmMetricDerivedBizConditionRelDO::getId)).stream()
                .filter(relation -> relation.getDerivedId() != null && relation.getBizConditionId() != null)
                .collect(Collectors.groupingBy(DmMetricDerivedBizConditionRelDO::getDerivedId,
                        Collectors.mapping(DmMetricDerivedBizConditionRelDO::getBizConditionId, Collectors.toList())));
        Set<Long> conditionIds = conditionIdsByDerivedId.values().stream()
                .flatMap(Collection::stream).collect(Collectors.toSet());
        Map<Long, String> conditionNames = conditionIds.isEmpty() ? Collections.emptyMap()
                : dmMetricBizConditionMapper.selectBatchIds(conditionIds).stream()
                        .collect(Collectors.toMap(DmMetricBizConditionDO::getId,
                                DmMetricBizConditionDO::getName, (first, second) -> first));
        for (DmMetricDerivedColumnRespVO row : rows) {
            List<Long> ids = conditionIdsByDerivedId.getOrDefault(row.getMetricId(), Collections.emptyList())
                    .stream().distinct().sorted().collect(Collectors.toList());
            List<String> names = ids.stream().map(conditionNames::get)
                    .filter(Objects::nonNull).collect(Collectors.toList());
            row.setBizConditionIds(ids);
            row.setConditions(names);
            row.setBizConditionName(String.join("、", names));
        }
    }
}
