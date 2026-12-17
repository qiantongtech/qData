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

package tech.qiantong.qdata.module.dm.service.entity.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.api.dataSection.dto.DmDataSectionRespDTO;
import tech.qiantong.qdata.module.dm.api.dm.dto.DmThemeDomainRespDTO;
import tech.qiantong.qdata.module.dm.api.entity.dto.DmEntityLogReqDTO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnDO;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityFlowEventRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityProcessRelMapper;
import tech.qiantong.qdata.module.dm.dal.mapper.entity.DmEntityRelMapper;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionService;
import tech.qiantong.qdata.module.dm.service.dm.IDmThemeDomainService;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityLogService;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityService;
import tech.qiantong.qdata.mybatis.core.query.MPJLambdaWrapperX;
import tech.qiantong.qdata.neo4j.node.EntityNode;
import tech.qiantong.qdata.neo4j.service.LineageDataService;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 实体Service业务层处理
 *
 * @author qdata
 * @date 2026-09-11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class DmEntityServiceImpl  extends ServiceImpl<DmEntityMapper,DmEntityDO> implements IDmEntityService {
    @Resource
    private DmEntityMapper dmEntityMapper;
    @Resource
    private DmEntityRelMapper dmEntityRelMapper;
    @Resource
    private DmEntityProcessRelMapper dmEntityProcessRelMapper;
    @Resource
    private DmEntityFlowEventRelMapper dmEntityFlowEventRelMapper;
    @Resource
    private LineageDataService lineageDataService;
    @Resource
    private IDmDataSectionService dmDataSectionService;
    @Resource
    private IDmThemeDomainService dmThemeDomainService;
    @Resource
    private IDmEntityLogService dmEntityLogService;

    @Override
    public List<TreeData> getCatTree() {
        List<DmDataSectionRespDTO> dataSectionList = dmDataSectionService.listValid();
        if (dataSectionList == null || dataSectionList.isEmpty()) {
            return Collections.emptyList();
        }

        // 构建 dataSectionId -> icon 的快速查找映射，供主题域、实体节点回填所属板块图标
        // （HashMap.merge 不允许 null value，不能用 Collectors.toMap，这里手动 put 允许 icon 为空）
        Map<Long, String> sectionIdToIconMap = new LinkedHashMap<>();
        for (DmDataSectionRespDTO section : dataSectionList) {
            sectionIdToIconMap.put(section.getId(), section.getIcon());
        }

        // 构建数据板块节点 Map（LinkedHashMap 保证根节点按 createTime 倒序）
        // 使用 new JSONObject + put 避免 fastjson2 的 JSONObject.of 重载参数上限
        Map<Long, TreeData> treeDataMap = dataSectionList.stream()
                .collect(Collectors.toMap(DmDataSectionRespDTO::getId, dataSection -> {
                    JSONObject other = new JSONObject();
                    other.put("dataSectionId", dataSection.getId());
                    other.put("dataSectionIcon", dataSection.getIcon());
                    other.put("count", 0L);
                    return TreeData.builder()
                            .name(dataSection.getName())
                            .otherData(other)
                            .type("1")
                            .build();
                }, (a, b) -> a, LinkedHashMap::new));

        // 构建主题域节点 Map（LinkedHashMap 保证同层子节点按 createTime 倒序）
        List<DmThemeDomainRespDTO> dataDomainList = dmThemeDomainService.listValid();
        Map<Long, TreeData> treeDataDomainIdMap = dataDomainList.stream()
                .collect(Collectors.toMap(DmThemeDomainRespDTO::getId, themeDomain -> {
                    JSONObject other = new JSONObject();
                    other.put("dataSectionId", themeDomain.getDataSectionId());
                    other.put("dataSectionIcon", sectionIdToIconMap.get(themeDomain.getDataSectionId()));
                    other.put("themeDomainId", themeDomain.getId());
                    other.put("themeDomainCode", themeDomain.getLevelCode());
                    other.put("themeDomainParentId", themeDomain.getParentId());
                    other.put("count", 0L);
                    return TreeData.builder()
                            .name(themeDomain.getName())
                            .otherData(other)
                            .type("2")
                            .build();
                }, (a, b) -> a, LinkedHashMap::new));

        // 按 listValid 返回顺序（createTime 倒序）挂载主题域到父节点
        for (DmThemeDomainRespDTO themeDomain : dataDomainList) {
            TreeData parentThemeDomain = treeDataDomainIdMap.get(themeDomain.getParentId());
            if (parentThemeDomain == null) {
                TreeData dataSection = treeDataMap.get(themeDomain.getDataSectionId());
                if (dataSection != null) {
                    List<TreeData> children = dataSection.getChildren();
                    if (children == null) {
                        children = new ArrayList<>();
                        dataSection.setChildren(children);
                    }
                    children.add(treeDataDomainIdMap.get(themeDomain.getId()));
                }
                continue;
            }
            List<TreeData> children = parentThemeDomain.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                parentThemeDomain.setChildren(children);
            }
            children.add(treeDataDomainIdMap.get(themeDomain.getId()));
        }

        // 实体为主题域下的叶子节点；Mapper 使用 @TableLogic 默认排除已删除记录，且按 createTime 倒序查询
        List<DmEntityDO> entityList = dmEntityMapper.selectCatTreeEntities();
        for (DmEntityDO entity : entityList) {
            // 板块按全部所属实体统计，包含主题域已删除的历史实体
            TreeData sectionNode = treeDataMap.get(entity.getDataSectionId());
            if (sectionNode != null) {
                JSONObject sectionData = sectionNode.getOtherData();
                sectionData.put("count", sectionData.getLongValue("count") + 1L);
            }
            TreeData themeDomainNode = treeDataDomainIdMap.get(entity.getThemeDomainId());
            if (themeDomainNode == null) {
                continue;
            }

            // 主题域节点 count 累加
            JSONObject themeData = themeDomainNode.getOtherData();
            themeData.put("count", themeData.getLongValue("count") + 1L);
            // 实体节点也携带所属板块的 dataSectionIcon，方便前端统一渲染
            JSONObject otherData = new JSONObject();
            otherData.put("dataSectionId", entity.getDataSectionId());
            otherData.put("dataSectionIcon", sectionIdToIconMap.get(entity.getDataSectionId()));
            otherData.put("themeDomainId", entity.getThemeDomainId());
            otherData.put("entityId", entity.getId());
            otherData.put("engName", entity.getEngName());
            otherData.put("entityType", entity.getEntityType());
            // 业务对象节点不展示类目数量，上层板块与主题域仍正常统计
            otherData.put("showCount", false);
            otherData.put("themeDomainCode", themeDomainNode.getOtherData().get("themeDomainCode"));
            otherData.put("objType", entity.getObjType());
            otherData.put("businessType", entity.getBusinessType());
            otherData.put("validFlag", entity.getValidFlag());

            List<TreeData> children = themeDomainNode.getChildren();
            if (children == null) {
                children = new ArrayList<>();
                themeDomainNode.setChildren(children);
            }
            children.add(TreeData.builder()
                    .name(entity.getName())
                    .otherData(otherData)
                    .type("3")
                    .build());
        }

        TreeData.generateCatTreeIds(treeDataMap.values());
        return new ArrayList<>(treeDataMap.values());
    }

    @Override
    public PageResult<DmEntityDO> getDmEntityPage(DmEntityPageReqVO pageReqVO) {
        PageResult<DmEntityDO> page = dmEntityMapper.selectPage(pageReqVO);
        List<DmEntityDO> rows = page.getRows();
        if (rows == null || rows.isEmpty()) {
            return page;
        }

        List<Long> entityIds = rows.stream()
                .map(DmEntityDO::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (entityIds.isEmpty()) {
            rows.forEach(entity -> entity.setRelationCount(0L));
            return page;
        }
        Map<Long, Long> modelCountMap = dmEntityMapper.selectRelatedModelCounts(entityIds).stream()
                .collect(Collectors.toMap(
                        DmEntityModelCountDO::getEntityId,
                        count -> Optional.ofNullable(count.getRelationCount()).orElse(0L),
                        Long::max));
        rows.forEach(entity -> entity.setRelationCount(modelCountMap.getOrDefault(entity.getId(), 0L)));
        return page;
    }

    @Override
    public PageResult<DmEntityRespVO> getDmEntityRelationTree(DmEntityPageReqVO pageReqVO) {
        // 先取完整筛选结果，再按根节点分页，避免父子节点被分页拆开。
        int requestedPageNum = Optional.ofNullable(pageReqVO.getPageNum()).orElse(1);
        int requestedPageSize = Optional.ofNullable(pageReqVO.getPageSize()).orElse(10);
        // 临时关闭分页，把符合筛选条件的全部实体一次性取出
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        PageResult<DmEntityDO> page = getDmEntityPage(pageReqVO);
        List<DmEntityDO> entities = page.getRows();
        if (entities == null || entities.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L);
        }

        // 用 LinkedHashMap 保留查询顺序，方便后续按 id 排序后构建树
        Map<Long, DmEntityDO> entityMap = entities.stream()
                .filter(entity -> entity.getId() != null)
                .collect(Collectors.toMap(DmEntityDO::getId, entity -> entity, (left, right) -> left,
                        LinkedHashMap::new));
        List<Long> candidateIds = new ArrayList<>(entityMap.keySet());
        loadRelationTargets(entityMap);
        List<Long> entityIds = new ArrayList<>(entityMap.keySet());

        // 批量查询每个实体关联的逻辑表数量，回填 relationCount（同一实体多条记录取最大值）
        Map<Long, Long> modelCountMap = dmEntityMapper.selectRelatedModelCounts(entityIds).stream()
                .collect(Collectors.toMap(DmEntityModelCountDO::getEntityId,
                        count -> Optional.ofNullable(count.getRelationCount()).orElse(0L), Long::max));
        entityMap.values().forEach(entity -> entity.setRelationCount(modelCountMap.getOrDefault(entity.getId(), 0L)));

        // ---- 构建两类父子关系 ----
        // 1. 继承关系（INHERIT）：依据主表 PARENT_ENTITY_ID，父实体 -> 直接继承子实体列表
        Map<Long, List<Long>> inheritChildren = new HashMap<>();
        // relationChildren 记录所有"作为别人子节点"的实体，用于反向识别根节点
        Set<Long> relationChildren = new HashSet<>();
        for (DmEntityDO entity : entityMap.values()) {
            Long parentId = entity.getParentEntityId();
            // 仅当父实体存在于当前筛选结果中时才纳入树中，避免出现悬空节点
            if (parentId != null && !parentId.equals(entity.getId()) && entityMap.containsKey(parentId)) {
                inheritChildren.computeIfAbsent(parentId, key -> new ArrayList<>()).add(entity.getId());
                relationChildren.add(entity.getId());
            }
        }

        // 2. 流程包含关系（CONTAIN）：依据 DM_ENTITY_FLOW_EVENT_REL，流程实体 -> 其包含的事件实体列表
        Map<Long, List<Long>> containChildren = new HashMap<>();
        List<DmEntityFlowEventRelDO> flowRelations = dmEntityFlowEventRelMapper.selectByFlowEntityIds(entityIds);
        for (DmEntityFlowEventRelDO relation : flowRelations) {
            // 过滤脏数据：两端为空、自关联、或任意一端不在当前筛选结果中
            if (relation.getFlowEntityId() == null || relation.getEventEntityId() == null
                    || relation.getFlowEntityId().equals(relation.getEventEntityId())
                    || !entityMap.containsKey(relation.getFlowEntityId())
                    || !entityMap.containsKey(relation.getEventEntityId())
                    || !"2".equals(entityMap.get(relation.getFlowEntityId()).getEntityType())
                    || !"2".equals(entityMap.get(relation.getFlowEntityId()).getBusinessType())
                    || !"2".equals(entityMap.get(relation.getEventEntityId()).getEntityType())
                    || !"1".equals(entityMap.get(relation.getEventEntityId()).getBusinessType())) {
                continue;
            }
            containChildren.computeIfAbsent(relation.getFlowEntityId(), key -> new ArrayList<>())
                    .add(relation.getEventEntityId());
            relationChildren.add(relation.getEventEntityId());
        }
        // 子节点按实体 id 升序，保证树展示顺序稳定
        inheritChildren.values().forEach(ids -> ids.sort(Comparator.comparing(entityMap::get,
                Comparator.comparing(DmEntityDO::getId))));
        containChildren.values().forEach(ids -> ids.sort(Comparator.comparing(entityMap::get,
                Comparator.comparing(DmEntityDO::getId))));

        // 根节点 = 没有任何父节点（既不是继承子，也不是被包含的事件）的实体
        List<Long> rootIds = candidateIds.stream()
                .filter(id -> !relationChildren.contains(id))
                .collect(Collectors.toList());
        // 根节点只能来自筛选入口；环或向下路径回到入口时，也不能丢失入口实体。
        Set<Long> covered = new HashSet<>();
        for (Long rootId : rootIds) {
            collectRelationDescendants(rootId, inheritChildren, containChildren, covered);
        }
        for (Long candidateId : candidateIds) {
            if (!covered.contains(candidateId)) {
                rootIds.add(candidateId);
                collectRelationDescendants(candidateId, inheritChildren, containChildren, covered);
            }
        }

        // 从根节点递归构建整棵关系树
        List<DmEntityRespVO> roots = rootIds.stream()
                .map(id -> buildRelationTreeNode(id, "ROOT", null, entityMap, inheritChildren,
                        containChildren, new HashSet<>()))
                .collect(Collectors.toList());
        // 只对根节点做分页，子节点全部挂载在对应根节点下返回
        if (requestedPageSize == PageParam.PAGE_SIZE_NONE) {
            return new PageResult<>(roots, (long) roots.size());
        }
        if (requestedPageSize <= 0) requestedPageSize = 10;
        int from = (int) Math.min((long) Math.max(requestedPageNum - 1, 0) * requestedPageSize, roots.size());
        int to = Math.min(from + requestedPageSize, roots.size());
        return new PageResult<>(roots.subList(from, to), (long) roots.size());
    }

    /** 仅向下加载继承子实体和流程事件，跨主题域时仍限定在入口数据板块内。 */
    private void loadRelationTargets(Map<Long, DmEntityDO> entityMap) {
        Set<Long> sectionIds = entityMap.values().stream()
                .map(DmEntityDO::getDataSectionId).collect(Collectors.toSet());
        Set<Long> checked = new HashSet<>();
        while (true) {
            Set<Long> pending = new LinkedHashSet<>(entityMap.keySet());
            pending.removeAll(checked);
            if (pending.isEmpty()) return;
            checked.addAll(pending);
            // 按已保存的继承关系加载，不因父实体已有包含关系或属于业务活动而遗漏子实体。
            for (DmEntityDO child : dmEntityMapper.selectInheritanceChildren(pending)) {
                if (sectionIds.contains(child.getDataSectionId())) {
                    entityMap.putIfAbsent(child.getId(), child);
                }
            }
            List<Long> flowIds = pending.stream()
                    .filter(id -> "2".equals(entityMap.get(id).getEntityType())
                            && "2".equals(entityMap.get(id).getBusinessType()))
                    .collect(Collectors.toList());
            Set<Long> eventIds = dmEntityFlowEventRelMapper.selectByFlowEntityIds(flowIds).stream()
                    .map(DmEntityFlowEventRelDO::getEventEntityId)
                    .filter(Objects::nonNull)
                    .filter(id -> !entityMap.containsKey(id))
                    .collect(Collectors.toSet());
            if (!eventIds.isEmpty()) {
                for (DmEntityDO event : dmEntityMapper.selectByIdsWithNames(eventIds)) {
                    if (sectionIds.contains(event.getDataSectionId())
                            && "2".equals(event.getEntityType()) && "1".equals(event.getBusinessType())) {
                        entityMap.putIfAbsent(event.getId(), event);
                    }
                }
            }
        }
    }

    private void collectRelationDescendants(Long id, Map<Long, List<Long>> inheritChildren,
                                             Map<Long, List<Long>> containChildren, Set<Long> covered) {
        Deque<Long> pending = new ArrayDeque<>();
        pending.add(id);
        while (!pending.isEmpty()) {
            Long current = pending.removeFirst();
            if (!covered.add(current)) continue;
            pending.addAll(inheritChildren.getOrDefault(current, Collections.emptyList()));
            pending.addAll(containChildren.getOrDefault(current, Collections.emptyList()));
        }
    }

    /**
     * 递归构建单个实体对应的关系树节点。
     *
     * @param entityId        当前节点实体ID
     * @param relationType    当前节点与父节点的关系类型：ROOT / INHERIT / CONTAIN
     * @param relationParentId 当前节点在关系树中的父实体ID（根节点为 null）
     * @param entityMap       全部实体的 id -> DO 映射
     * @param inheritChildren 继承关系：父实体 -> 直接继承子实体列表
     * @param containChildren 流程包含关系：流程实体 -> 包含的事件实体列表
     * @param path            当前递归路径上的实体ID集合，用于检测并跳过环路
     */
    private DmEntityRespVO buildRelationTreeNode(Long entityId, String relationType, Long relationParentId,
                                                  Map<Long, DmEntityDO> entityMap,
                                                  Map<Long, List<Long>> inheritChildren,
                                                  Map<Long, List<Long>> containChildren,
                                                  Set<Long> path) {
        DmEntityDO entity = entityMap.get(entityId);
        DmEntityRespVO node = BeanUtils.toBean(entity, DmEntityRespVO.class);
        // treeKey 需保证全局唯一：关系类型 + 实体ID + 父实体ID（同一实体可能出现在多个父节点下）
        node.setTreeKey(relationType.toLowerCase() + "-" + entityId
                + (relationParentId == null ? "" : "-" + relationParentId));
        node.setRelationType(relationType);
        node.setRelationParentId(relationParentId);
        // 统计直接子节点数量，供前端展示展开/收起标识
        List<Long> inheritIds = inheritChildren.getOrDefault(entityId, Collections.emptyList());
        List<Long> containIds = containChildren.getOrDefault(entityId, Collections.emptyList());
        node.setInheritChildCount(0);
        node.setContainChildCount(0);
        node.setHasChildren(false);
        node.setDisplayRelationCount(0);

        // 环路保护：当前路径已包含本实体，说明出现循环关系，停止向下递归
        if (!path.add(entityId)) {
            node.setChildren(Collections.emptyList());
            return node;
        }
        List<DmEntityRespVO> children = new ArrayList<>();
        // 先挂继承子节点（INHERIT），再挂流程包含的事件子节点（CONTAIN）
        for (Long childId : inheritIds) {
            if (!path.contains(childId)) {
                children.add(buildRelationTreeNode(childId, "INHERIT", entityId, entityMap,
                        inheritChildren, containChildren, new HashSet<>(path)));
            }
        }
        for (Long childId : containIds) {
            if (!path.contains(childId)) {
                children.add(buildRelationTreeNode(childId, "CONTAIN", entityId, entityMap,
                        inheritChildren, containChildren, new HashSet<>(path)));
            }
        }
        node.setInheritChildCount((int) children.stream()
                .filter(child -> "INHERIT".equals(child.getRelationType())).count());
        node.setContainChildCount((int) children.stream()
                .filter(child -> "CONTAIN".equals(child.getRelationType())).count());
        // 标签优先展示包含关系，真实继承数量与子节点关系类型保持不变。
        if (node.getContainChildCount() > 0) {
            node.setDisplayRelationType("CONTAIN");
            node.setDisplayRelationCount(node.getContainChildCount());
        } else if (node.getInheritChildCount() > 0) {
            node.setDisplayRelationType("INHERIT");
            node.setDisplayRelationCount(node.getInheritChildCount());
        }
        node.setHasChildren(!children.isEmpty());
        node.setChildren(children);
        return node;
    }

    /**
     * 新增实体 —— 主表 insert + 三张 REL 表批量 insert
     * <p>继承实体是单值关系，直接保存到 DM_ENTITY.PARENT_ENTITY_ID。</p>
     */
    @Override
    public Long createDmEntity(DmEntitySaveReqVO createReqVO) {
        normalizeEntityNames(createReqVO);
        validateEntityNameUnique(createReqVO, null);

        // 1. 主表：BeanUtils 把 SaveReqVO → DO（只会映射同名字段，List<Long> 的新字段不会映射过去）
        DmEntityDO entityDO = BeanUtils.toBean(createReqVO, DmEntityDO.class);
        // 新增时状态默认下线(validFlag=false)，避免依赖数据库默认值 '1'(上线)
        if (entityDO.getValidFlag() == null) {
            entityDO.setValidFlag(Boolean.FALSE);
        }
        // 关联实体、前序流程改由 REL 表维护；继承实体仍保存在主表 PARENT_ENTITY_ID
        entityDO.setRelEntityId(null);
        entityDO.setBeforeEntityId(null);
        entityDO.setVersion(1L);
        dmEntityMapper.insert(entityDO);
        Long entityId = entityDO.getId();

        // 2. 保存关系前统一校验；校验失败时主表 insert 随当前事务回滚
        validateEntityRelations(entityId, createReqVO);

        // 3. 批量保存关联关系到三张 REL 表
        saveEntityRelations(entityId, 1L, createReqVO);

        // 4. 保存版本快照：1=初次新增
        DmEntityLogReqDTO logReqDTO = new DmEntityLogReqDTO();
        logReqDTO.setEntityId(entityId);
        logReqDTO.setVersion(1L);
        logReqDTO.setUpdateType("1");
        logReqDTO.setUpdateMsg("初次新增");
        logReqDTO.setOperatorId(createReqVO.getCreatorId());
        logReqDTO.setOperatorName(createReqVO.getCreateBy());
        logReqDTO.setOperationTime(createReqVO.getCreateTime());
        dmEntityLogService.saveVersionSnapshot(logReqDTO);

        // 5. 关系库保存完成后，同步当前实体负责维护的概念模型
        syncEntityConceptModel(entityId);

        return entityId;
    }

    /**
     * 修改实体 —— 主表 update + 三张 REL 表先删旧再批量 insert 新
     * <p>继承实体是单值关系，直接更新 DM_ENTITY.PARENT_ENTITY_ID。</p>
     */
    @Override
    public int updateDmEntity(DmEntitySaveReqVO updateReqVO) {
        Long entityId = updateReqVO.getId();
        if (entityId == null) {
            throw new ServiceException("业务实体ID不能为空");
        }
        DmEntityDO currentEntity = dmEntityMapper.selectById(entityId);
        if (currentEntity == null) {
            throw new ServiceException("业务实体不存在");
        }

        normalizeEntityNames(updateReqVO);
        validateEntityNameUnique(updateReqVO, entityId);

        // 删除旧关系之前校验，并排除当前实体自己的旧关系
        validateEntityRelations(entityId, updateReqVO);

        // 1. 主表 update：关联实体、前序流程不再维护主表单值字段
        DmEntityDO updateObj = BeanUtils.toBean(updateReqVO, DmEntityDO.class);
        // 状态及旧版单值关系字段由其他入口维护；继承实体字段则支持显式清空。
        updateObj.setValidFlag(null);
        updateObj.setRelEntityId(null);
        updateObj.setBeforeEntityId(null);
        DmEntityDO effectiveEntity = mergeEntityForComparison(currentEntity, updateObj, true);
        // 内容没有变化时不重建关系，也不重复生成同版本快照。
        if (currentEntity.equals(effectiveEntity) && !hasEntityRelationChanges(entityId, updateReqVO)) {
            return 1;
        }

        long nextVersion = Math.max(Optional.ofNullable(currentEntity.getVersion()).orElse(0L),
                Optional.ofNullable(dmEntityLogService.getLatestVersion(entityId)).orElse(0L)) + 1L;
        updateObj.setVersion(nextVersion);
        // 状态变更走专用 updateEntityStatus 接口，update 场景不允许修改 validFlag
        int rows = dmEntityMapper.updateById(updateObj);
        // MyBatis-Plus 默认不会用 null 覆盖字段，显式 set 以支持清空继承实体
        dmEntityMapper.update(null, Wrappers.lambdaUpdate(DmEntityDO.class)
                .eq(DmEntityDO::getId, entityId)
                .set(DmEntityDO::getParentEntityId, updateReqVO.getParentEntityId()));

        // 2. 先删三张 REL 表该实体的所有旧数据
        dmEntityRelMapper.deleteBySourceEntityId(entityId);
        dmEntityProcessRelMapper.deleteByEntityId(entityId);
        dmEntityFlowEventRelMapper.delete(
                Wrappers.lambdaQuery(DmEntityFlowEventRelDO.class)
                        .eq(DmEntityFlowEventRelDO::getFlowEntityId, entityId));

        // 3. 重新批量保存 REL 表
        saveEntityRelations(entityId, nextVersion, updateReqVO);

        // 4. 保存版本快照：2=手动修改
        DmEntityLogReqDTO logReqDTO = new DmEntityLogReqDTO();
        logReqDTO.setEntityId(entityId);
        logReqDTO.setVersion(nextVersion);
        logReqDTO.setUpdateType("2");
        logReqDTO.setUpdateMsg("手动修改");
        logReqDTO.setOperatorId(updateReqVO.getUpdatorId());
        logReqDTO.setOperatorName(updateReqVO.getUpdateBy());
        logReqDTO.setOperationTime(updateReqVO.getUpdateTime());
        dmEntityLogService.saveVersionSnapshot(logReqDTO);

        // 5. 删除当前 owner 的旧图关系并按关系库最新状态重建
        syncEntityConceptModel(entityId);

        return rows;
    }

    /**
     * 同一数据板块、主题域内，中文名称和英文名称分别唯一。
     * MyBatis-Plus 会自动为该查询追加逻辑删除条件，仅比较未删除数据。
     */
    private void validateEntityNameUnique(DmEntitySaveReqVO reqVO, Long currentId) {
        if (reqVO.getDataSectionId() == null) {
            throw new ServiceException("数据板块不能为空");
        }
        if (reqVO.getThemeDomainId() == null) {
            throw new ServiceException("所属主题域不能为空");
        }
        if (reqVO.getName() == null) {
            throw new ServiceException("实体中文名称不能为空");
        }
        if (reqVO.getEngName() == null) {
            throw new ServiceException("实体英文名称不能为空");
        }

        List<DmEntityDO> entities = dmEntityMapper.selectList(
                Wrappers.lambdaQuery(DmEntityDO.class)
                        .select(DmEntityDO::getId, DmEntityDO::getName, DmEntityDO::getEngName)
                        .eq(DmEntityDO::getDataSectionId, reqVO.getDataSectionId())
                        .eq(DmEntityDO::getThemeDomainId, reqVO.getThemeDomainId())
                        .ne(currentId != null, DmEntityDO::getId, currentId));
        String normalizedName = normalizeForCompare(reqVO.getName());
        String normalizedEngName = normalizeForCompare(reqVO.getEngName());
        for (DmEntityDO entity : entities) {
            if (normalizedName.equals(normalizeForCompare(entity.getName()))) {
                throw new ServiceException("当前数据板块、主题域下实体中文名称已存在");
            }
            if (normalizedEngName.equals(normalizeForCompare(entity.getEngName()))) {
                throw new ServiceException("当前数据板块、主题域下实体英文名称已存在");
            }
        }
    }

    private static void normalizeEntityNames(DmEntitySaveReqVO reqVO) {
        reqVO.setName(trimToNull(reqVO.getName()));
        reqVO.setEngName(trimToNull(reqVO.getEngName()));
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static String normalizeForCompare(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 统一把多选数组写入三张 REL 表
     * <p>排序按勾选顺序：数组下标即 sortOrder（仅 ProcessRel / FlowEventRel 有 sortOrder）</p>
     */
    private void saveEntityRelations(Long entityId, Long version, DmEntitySaveReqVO reqVO) {
        // === 关联实体 → DM_ENTITY_REL ===
        // 继承实体为单值，保存在 DM_ENTITY.PARENT_ENTITY_ID，不写关系表
        saveEntityRelBatch(entityId, version, reqVO.getRelEntityIds());

        // === 前序业务流程 → DM_ENTITY_PROCESS_REL ===
        if (reqVO.getBeforeEntityIds() != null && !reqVO.getBeforeEntityIds().isEmpty()) {
            List<DmEntityProcessRelDO> processRels = new ArrayList<>();
            List<Long> list = reqVO.getBeforeEntityIds();
            for (int i = 0; i < list.size(); i++) {
                processRels.add(DmEntityProcessRelDO.builder()
                        .version(version)
                        .entityId(entityId)
                        .beforeEntityId(list.get(i))
                        .sortOrder((long) i)
                        .validFlag(Boolean.TRUE)
                        .delFlag(Boolean.FALSE)
                        .build());
            }
            processRels.forEach(dmEntityProcessRelMapper::insert);
        }

        // === 流程事件 → DM_ENTITY_FLOW_EVENT_REL ===
        if (reqVO.getFlowEventIds() != null && !reqVO.getFlowEventIds().isEmpty()) {
            List<DmEntityFlowEventRelDO> flowRels = new ArrayList<>();
            List<Long> list = reqVO.getFlowEventIds();
            for (int i = 0; i < list.size(); i++) {
                flowRels.add(DmEntityFlowEventRelDO.builder()
                        .version(version)
                        .flowEntityId(entityId)
                        .eventEntityId(list.get(i))
                        .sortOrder((long) i)
                        .validFlag(Boolean.TRUE)
                        .delFlag(Boolean.FALSE)
                        .build());
            }
            flowRels.forEach(dmEntityFlowEventRelMapper::insert);
        }
    }

    /**
     * 批量保存 DM_ENTITY_REL（PDM 表结构无 relType/sortOrder，只有 source + target）
     */
    private void saveEntityRelBatch(Long sourceEntityId, Long version, List<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) return;
        List<DmEntityRelDO> rels = new ArrayList<>();
        for (Long targetId : targetIds) {
            rels.add(DmEntityRelDO.builder()
                    .version(version)
                    .sourceEntityId(sourceEntityId)
                    .targetEntityId(targetId)
                    .validFlag(Boolean.TRUE)
                    .delFlag(Boolean.FALSE)
                    .build());
        }
        rels.forEach(dmEntityRelMapper::insert);
    }

    /**
     * 保存关系的最终防线，防止绕过前端直接提交非法关系。
     */
    private void validateEntityRelations(Long entityId, DmEntitySaveReqVO reqVO) {
        if (entityId != null && Objects.equals(entityId, reqVO.getParentEntityId())) {
            throw new ServiceException("实体不能继承自身");
        }

        List<Long> relEntityIds = nonNullIds(reqVO.getRelEntityIds());
        validateRelationIds(reqVO.getRelEntityIds(), "关联实体");
        validateRelationIds(reqVO.getBeforeEntityIds(), "前序业务流程");
        validateRelationIds(reqVO.getFlowEventIds(), "流程事件");
        if (hasDuplicateIds(relEntityIds)) {
            throw new ServiceException("不能重复选择同一个关联实体");
        }
        if (relEntityIds.contains(entityId)) {
            throw new ServiceException("实体不能关联自身");
        }

        List<Long> flowEventIds = nonNullIds(reqVO.getFlowEventIds());
        if (hasDuplicateIds(flowEventIds)) {
            throw new ServiceException("同一流程不能重复选择同一个业务事件");
        }

        List<Long> beforeEntityIds = nonNullIds(reqVO.getBeforeEntityIds());
        if (beforeEntityIds.contains(entityId)) {
            throw new ServiceException("业务流程不能将自身设置为前序流程");
        }
        if (hasDuplicateIds(beforeEntityIds)) {
            throw new ServiceException("同一流程不能重复选择同一个前序流程");
        }

        if (flowEventIds.contains(entityId)) {
            throw new ServiceException("业务流程不能将自身设置为流程事件");
        }
        boolean normalObject = "1".equals(reqVO.getEntityType()) && "1".equals(reqVO.getObjType());
        boolean process = "2".equals(reqVO.getEntityType()) && "2".equals(reqVO.getBusinessType());
        boolean hierarchicalObject = "1".equals(reqVO.getEntityType()) && "2".equals(reqVO.getObjType());
        if (reqVO.getParentEntityId() != null && !normalObject) {
            throw new ServiceException("仅普通业务对象可以配置继承实体");
        }
        if (hierarchicalObject && !relEntityIds.isEmpty()) {
            throw new ServiceException("层级对象不能配置关联实体");
        }
        if (!process && (!beforeEntityIds.isEmpty() || !flowEventIds.isEmpty())) {
            throw new ServiceException("仅业务流程可以配置前序流程和流程事件");
        }
        if (process && flowEventIds.size() < 2) {
            throw new ServiceException("业务流程至少需要选择两个不同的流程事件");
        }

        Set<Long> targetIds = new LinkedHashSet<>(relEntityIds);
        targetIds.addAll(beforeEntityIds);
        targetIds.addAll(flowEventIds);
        if (reqVO.getParentEntityId() != null) targetIds.add(reqVO.getParentEntityId());
        Map<Long, DmEntityDO> targets = targetIds.isEmpty() ? Collections.emptyMap()
                : dmEntityMapper.selectBatchIds(targetIds).stream().collect(Collectors.toMap(
                        DmEntityDO::getId, target -> target, (left, right) -> left));
        for (Long targetId : targetIds) {
            DmEntityDO target = targets.get(targetId);
            if (target == null || Boolean.TRUE.equals(target.getDelFlag())) {
                throw new ServiceException("所选关系实体不存在或已删除，请重新选择");
            }
        }
        if (reqVO.getParentEntityId() != null) {
            DmEntityDO parent = targets.get(reqVO.getParentEntityId());
            if (!"1".equals(parent.getEntityType())) {
                throw new ServiceException("继承目标必须是业务对象");
            }
            if (!Objects.equals(parent.getThemeDomainId(), reqVO.getThemeDomainId())) {
                throw new ServiceException("继承实体必须属于当前主题域");
            }
            if (relEntityIds.contains(reqVO.getParentEntityId())) {
                throw new ServiceException("继承实体不能同时作为关联实体");
            }
            validateInheritanceChain(entityId, parent);
        }
        for (Long id : beforeEntityIds) {
            DmEntityDO target = targets.get(id);
            if (!"2".equals(target.getEntityType()) || !"2".equals(target.getBusinessType())) {
                throw new ServiceException("前序业务流程必须选择业务流程类型的实体");
            }
        }
        for (Long id : flowEventIds) {
            DmEntityDO target = targets.get(id);
            if (!"2".equals(target.getEntityType()) || !"1".equals(target.getBusinessType())) {
                throw new ServiceException("流程事件必须选择业务事件类型的实体");
            }
        }

        Set<Long> exclusiveTargetIds = new TreeSet<>();
        exclusiveTargetIds.addAll(flowEventIds);
        exclusiveTargetIds.addAll(beforeEntityIds);
        dmEntityMapper.lockRelationTargets(exclusiveTargetIds);

        List<DmEntityFlowEventRelDO> occupiedEvents =
                dmEntityFlowEventRelMapper.selectByEventEntityIds(flowEventIds, entityId);
        if (!occupiedEvents.isEmpty()) {
            throw new ServiceException("业务事件" + formatEntityNames(occupiedEvents.stream()
                    .map(DmEntityFlowEventRelDO::getEventEntityId).collect(Collectors.toList()))
                    + "已被其他流程包含，不能重复选择");
        }

        List<DmEntityProcessRelDO> occupiedProcesses =
                dmEntityProcessRelMapper.selectByBeforeEntityIds(beforeEntityIds, entityId);
        if (!occupiedProcesses.isEmpty()) {
            throw new ServiceException("业务流程" + formatEntityNames(occupiedProcesses.stream()
                    .map(DmEntityProcessRelDO::getBeforeEntityId).collect(Collectors.toList()))
                    + "已作为其他流程的前序，不能重复选择");
        }
    }

    private void validateRelationIds(List<Long> ids, String label) {
        if (ids != null && ids.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ServiceException(label + "包含无效实体ID，请重新选择");
        }
    }

    /** 导入只更新主表字段，校验合并后的实体及保留的关系，防止通过导入制造非法继承。 */
    private void validateImportedEntityRelations(DmEntityDO effective, boolean existing) {
        DmEntitySaveReqVO request = BeanUtils.toBean(effective, DmEntitySaveReqVO.class);
        if (existing) {
            request.setRelEntityIds(dmEntityRelMapper.selectBySourceEntityId(effective.getId()).stream()
                    .map(DmEntityRelDO::getTargetEntityId).collect(Collectors.toList()));
            request.setBeforeEntityIds(dmEntityProcessRelMapper.selectByEntityId(effective.getId()).stream()
                    .map(DmEntityProcessRelDO::getBeforeEntityId).collect(Collectors.toList()));
            request.setFlowEventIds(dmEntityFlowEventRelMapper.selectByFlowEntityId(effective.getId()).stream()
                    .map(DmEntityFlowEventRelDO::getEventEntityId).collect(Collectors.toList()));
        }
        validateEntityRelations(effective.getId(), request);
    }

    /** 沿完整父链检查，停用实体同样参与，避免只校验直接子实体而遗漏多级闭环。 */
    private void validateInheritanceChain(Long entityId, DmEntityDO parent) {
        Set<Long> visited = new HashSet<>();
        DmEntityDO current = parent;
        while (current != null) {
            if (Objects.equals(entityId, current.getId())) {
                throw new ServiceException("继承关系形成闭环，不能继承当前实体的后代");
            }
            if (!visited.add(current.getId())) {
                throw new ServiceException("所选继承实体的继承链存在闭环，请先修复");
            }
            Long parentId = current.getParentEntityId();
            if (parentId == null) return;
            current = dmEntityMapper.selectById(parentId);
            if (current == null || Boolean.TRUE.equals(current.getDelFlag())) {
                throw new ServiceException("所选继承实体的继承链存在已删除实体，请先修复");
            }
        }
    }

    private List<Long> nonNullIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptyList();
        return ids.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    private boolean hasDuplicateIds(List<Long> ids) {
        return ids.size() != new HashSet<>(ids).size();
    }

    private String formatEntityNames(Collection<Long> entityIds) {
        List<Long> distinctIds = entityIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) return "";
        Map<Long, String> nameMap = dmEntityMapper.selectBatchIds(distinctIds).stream()
                .collect(Collectors.toMap(DmEntityDO::getId, DmEntityDO::getName, (left, right) -> left));
        return distinctIds.stream()
                .map(id -> "【" + nameMap.getOrDefault(id, String.valueOf(id)) + "】")
                .collect(Collectors.joining("、"));
    }

    @Override
    public DmEntityRelationConstraintRespVO getRelationConstraints(Long entityId) {
        DmEntityRelationConstraintRespVO result = new DmEntityRelationConstraintRespVO();
        result.setUnavailableFlowEventIds(dmEntityFlowEventRelMapper.selectUsedByOtherFlows(entityId).stream()
                .map(DmEntityFlowEventRelDO::getEventEntityId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));
        result.setUnavailableBeforeEntityIds(dmEntityProcessRelMapper.selectUsedByOtherEntities(entityId).stream()
                .map(DmEntityProcessRelDO::getBeforeEntityId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));
        return result;
    }
    @Override
    public int removeDmEntity(Collection<Long> idList) {
        if (idList == null || idList.isEmpty()) {
            return 0;
        }
        List<Long> requestedIds = idList.stream().filter(Objects::nonNull).distinct()
                .collect(Collectors.toList());
        if (requestedIds.isEmpty()) {
            return 0;
        }
        List<DmEntityDO> entities = dmEntityMapper.selectBatchIds(requestedIds);
        boolean containsOnlineEntity = entities.stream()
                .anyMatch(entity -> Boolean.TRUE.equals(entity.getValidFlag()));
        if (containsOnlineEntity) {
            throw new ServiceException("在线状态的业务实体不可删除，请先下线");
        }
        List<Long> deletedIds = entities.stream().map(DmEntityDO::getId).collect(Collectors.toList());
        if (deletedIds.isEmpty()) {
            return 0;
        }
        // 删除事件会改变所属流程的事件顺序，清理前记录需要重新同步的存活流程。
        Set<Long> affectedFlowIds = dmEntityFlowEventRelMapper.selectByEventEntityIds(deletedIds, null)
                .stream().map(DmEntityFlowEventRelDO::getFlowEntityId)
                .filter(Objects::nonNull).filter(id -> !deletedIds.contains(id))
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // 批量删除实体
        int rows = dmEntityMapper.deleteBatchIds(deletedIds);
        if (rows == 0) {
            return 0;
        }
        // 无论实体位于关系的哪一端，都解除关系；沿用关系表的逻辑删除。
        dmEntityRelMapper.delete(Wrappers.lambdaQuery(DmEntityRelDO.class)
                .and(wrapper -> wrapper.in(DmEntityRelDO::getSourceEntityId, deletedIds)
                        .or().in(DmEntityRelDO::getTargetEntityId, deletedIds)));
        dmEntityProcessRelMapper.delete(Wrappers.lambdaQuery(DmEntityProcessRelDO.class)
                .and(wrapper -> wrapper.in(DmEntityProcessRelDO::getEntityId, deletedIds)
                        .or().in(DmEntityProcessRelDO::getBeforeEntityId, deletedIds)));
        dmEntityFlowEventRelMapper.delete(Wrappers.lambdaQuery(DmEntityFlowEventRelDO.class)
                .and(wrapper -> wrapper.in(DmEntityFlowEventRelDO::getFlowEntityId, deletedIds)
                        .or().in(DmEntityFlowEventRelDO::getEventEntityId, deletedIds)));

        // 显式置空其他实体的继承引用，同时兼容旧版单值关联字段。
        dmEntityMapper.update(null, Wrappers.lambdaUpdate(DmEntityDO.class)
                .in(DmEntityDO::getParentEntityId, deletedIds).set(DmEntityDO::getParentEntityId, null));
        dmEntityMapper.update(null, Wrappers.lambdaUpdate(DmEntityDO.class)
                .in(DmEntityDO::getRelEntityId, deletedIds).set(DmEntityDO::getRelEntityId, null));
        dmEntityMapper.update(null, Wrappers.lambdaUpdate(DmEntityDO.class)
                .in(DmEntityDO::getBeforeEntityId, deletedIds).set(DmEntityDO::getBeforeEntityId, null));

        lineageDataService.deleteEntityConceptModel(deletedIds);
        affectedFlowIds.forEach(this::syncEntityConceptModel);
        return rows;
    }

    @Override
    public DmEntityDO getDmEntityById(Long id) {
        return dmEntityMapper.selectByIdWithNames(id);
    }

    /**
     * 获得实体详情 —— 主表 DO + 三张 REL 表关联配置
     * <p>用于编辑弹窗回填多选下拉的值</p>
     */
    @Override
    public DmEntityRespVO getDmEntityDetail(Long id) {
        DmEntityDO entityDO = getDmEntityById(id);
        if (entityDO == null) return null;
        // 1. 主表字段 → RespVO
        DmEntityRespVO respVO = BeanUtils.toBean(entityDO, DmEntityRespVO.class);

        // 2. DM_ENTITY_REL：按 sourceEntityId 查所有关联实体；继承实体已由主表字段映射
        List<DmEntityRelDO> rels = dmEntityRelMapper.selectBySourceEntityId(id);
        respVO.setRelEntityIds(rels.stream().map(DmEntityRelDO::getTargetEntityId).collect(Collectors.toList()));
        List<Long> incomingIds = dmEntityRelMapper.selectByTargetEntityId(id).stream()
                .map(DmEntityRelDO::getSourceEntityId).filter(Objects::nonNull)
                .filter(sourceId -> !Objects.equals(id, sourceId)).distinct().collect(Collectors.toList());
        Set<Long> displayIds = new LinkedHashSet<>(respVO.getRelEntityIds());
        displayIds.addAll(incomingIds);
        displayIds.remove(null);
        displayIds.remove(id);
        Map<Long, String> relatedNames = displayIds.isEmpty() ? Collections.emptyMap()
                : dmEntityMapper.selectBatchIds(displayIds).stream()
                .filter(target -> !Boolean.TRUE.equals(target.getDelFlag()))
                .collect(Collectors.toMap(DmEntityDO::getId,
                        target -> StringUtils.isBlank(target.getName()) ? String.valueOf(target.getId()) : target.getName(),
                        (left, right) -> left, LinkedHashMap::new));
        respVO.setRelatedByEntityIds(incomingIds.stream().filter(relatedNames::containsKey).collect(Collectors.toList()));
        respVO.setRelatedEntityNames(relatedNames);

        // 3. DM_ENTITY_PROCESS_REL：前序业务流程（已按 sortOrder 排序）
        List<DmEntityProcessRelDO> processRels = dmEntityProcessRelMapper.selectByEntityId(id);
        respVO.setBeforeEntityIds(processRels.stream()
                .map(DmEntityProcessRelDO::getBeforeEntityId)
                .collect(Collectors.toList()));

        // 4. DM_ENTITY_FLOW_EVENT_REL：流程事件（已按 sortOrder 排序）
        List<DmEntityFlowEventRelDO> flowRels = dmEntityFlowEventRelMapper.selectByFlowEntityId(id);
        respVO.setFlowEventIds(flowRels.stream()
                .map(DmEntityFlowEventRelDO::getEventEntityId)
                .collect(Collectors.toList()));

        return respVO;
    }

    @Override
    public List<DmEntityDO> getDmEntityList() {
        return dmEntityMapper.selectList();
    }

    @Override
    public Map<Long, DmEntityDO> getDmEntityMap() {
        List<DmEntityDO> dmEntityList = dmEntityMapper.selectList();
        return dmEntityList.stream()
                .collect(Collectors.toMap(
                        DmEntityDO::getId,
                        dmEntityDO -> dmEntityDO,
                        // 保留已存在的值
                        (existing, replacement) -> existing
                ));
    }


        /**
         * 导入实体数据
         *
         * @param importExcelList 实体数据列表
         * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
         * @param operName 操作用户
         * @return 结果
         */
        @Override
        public String importDmEntity(List<DmEntityRespVO> importExcelList, boolean isUpdateSupport, String operName) {
            if (StringUtils.isNull(importExcelList) || importExcelList.size() == 0) {
                throw new ServiceException("导入数据不能为空！");
            }

            int successNum = 0;
            int failureNum = 0;
            List<String> successMessages = new ArrayList<>();
            List<String> failureMessages = new ArrayList<>();

            for (DmEntityRespVO respVO : importExcelList) {
                try {
                    DmEntityDO dmEntityDO = BeanUtils.toBean(respVO, DmEntityDO.class);
                    Long dmEntityId = respVO.getId();
                    if (isUpdateSupport) {
                        if (dmEntityId != null) {
                            DmEntityDO existingDmEntity = dmEntityMapper.selectById(dmEntityId);
                            if (existingDmEntity != null) {
                                // 状态不参与内容版本判断；导入空字段仍按非空更新策略保留现值。
                                DmEntityDO effectiveEntity = mergeEntityForComparison(existingDmEntity, dmEntityDO, false);
                                validateImportedEntityRelations(effectiveEntity, true);
                                boolean statusChanged = !Objects.equals(existingDmEntity.getValidFlag(), effectiveEntity.getValidFlag());
                                effectiveEntity.setValidFlag(existingDmEntity.getValidFlag());
                                boolean contentChanged = !existingDmEntity.equals(effectiveEntity);
                                if (contentChanged) {
                                    long nextVersion = Math.max(
                                            Optional.ofNullable(existingDmEntity.getVersion()).orElse(0L),
                                            Optional.ofNullable(dmEntityLogService.getLatestVersion(dmEntityId)).orElse(0L)) + 1L;
                                    dmEntityDO.setVersion(nextVersion);
                                    fillEntityUpdateAudit(dmEntityDO, operName);
                                    dmEntityMapper.updateById(dmEntityDO);
                                    DmEntityLogReqDTO logReqDTO = new DmEntityLogReqDTO();
                                    logReqDTO.setEntityId(dmEntityId);
                                    logReqDTO.setVersion(nextVersion);
                                    logReqDTO.setUpdateType("2");
                                    logReqDTO.setUpdateMsg("手动修改");
                                    logReqDTO.setOperatorName(operName);
                                    logReqDTO.setOperationTime(new Date());
                                    dmEntityLogService.saveVersionSnapshot(logReqDTO);
                                    syncEntityConceptModel(dmEntityId);
                                } else if (statusChanged) {
                                    // 仅改状态时使用稀疏更新，避免导入数据中的版本等字段覆盖主表。
                                    DmEntityDO statusUpdate = new DmEntityDO();
                                    statusUpdate.setId(dmEntityId);
                                    statusUpdate.setValidFlag(dmEntityDO.getValidFlag());
                                    fillEntityUpdateAudit(statusUpdate, operName);
                                    if (dmEntityMapper.updateById(statusUpdate) <= 0) {
                                        throw new ServiceException("业务实体状态更新失败");
                                    }
                                    syncEntityConceptModel(dmEntityId);
                                }
                                successNum++;
                                successMessages.add("数据更新成功，ID为 " + dmEntityId + " 的实体记录。");
                            } else {
                                failureNum++;
                                failureMessages.add("数据更新失败，ID为 " + dmEntityId + " 的实体记录不存在。");
                            }
                        } else {
                            failureNum++;
                            failureMessages.add("数据更新失败，某条记录的ID不存在。");
                        }
                    } else {
                        QueryWrapper<DmEntityDO> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("id", dmEntityId);
                        DmEntityDO existingDmEntity = dmEntityMapper.selectOne(queryWrapper);
                        if (existingDmEntity == null) {
                            validateImportedEntityRelations(dmEntityDO, false);
                            dmEntityDO.setVersion(1L);
                            dmEntityMapper.insert(dmEntityDO);
                            DmEntityLogReqDTO logReqDTO = new DmEntityLogReqDTO();
                            logReqDTO.setEntityId(dmEntityDO.getId());
                            logReqDTO.setVersion(1L);
                            logReqDTO.setUpdateType("1");
                            logReqDTO.setUpdateMsg("初次新增");
                            logReqDTO.setOperatorName(operName);
                            logReqDTO.setOperationTime(new Date());
                            dmEntityLogService.saveVersionSnapshot(logReqDTO);
                            syncEntityConceptModel(dmEntityDO.getId());
                            successNum++;
                            successMessages.add("数据插入成功，ID为 " + dmEntityId + " 的实体记录。");
                        } else {
                            failureNum++;
                            failureMessages.add("数据插入失败，ID为 " + dmEntityId + " 的实体记录已存在。");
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
    public List<DmEntityColumnRespVO> listColumnByModelId(Long modelId) {
        MPJLambdaWrapperX<DmEntityDO> lambdaWrapper = new MPJLambdaWrapperX();

        lambdaWrapper
                .selectAs(DmModelColumnDO::getId, "id")
                .selectAll(DmEntityDO.class)
                .selectAs(DmModelColumnDO::getEngName, "engName")
                .selectAs(DmModelColumnDO::getCnName, "cnName")
                .selectAs(DmModelColumnDO::getColumnType, "columnType")
                .selectAs(DmModelColumnDO::getColumnLength, "columnLength")
                .selectAs(DmModelColumnDO::getColumnScale, "columnScale")
                .selectAs(DmModelColumnDO::getDefaultValue, "defaultValue")
                .selectAs(DmModelColumnDO::getPkFlag, "pkFlag")
                .selectAs(DmModelColumnDO::getNullableFlag, "nullableFlag")
                .selectAs(DmModelColumnDO::getColumnCat, "columnCat");

        //实体关联字段
        lambdaWrapper.leftJoin(DmModelColumnDO.class, DmModelColumnDO::getEntityId, DmEntityDO::getId);

        lambdaWrapper.eq(DmModelColumnDO::getModelId, modelId)
                .eq(DmModelColumnDO::getColumnCat, "1");//查询粒度字段
        return baseMapper.selectJoinList(DmEntityColumnRespVO.class, lambdaWrapper);
    }

    /**
     * 更新实体状态（上线/下线）
     * <p>参考 DmModelServiceImpl.updateStatus 的实现风格，status 传 "1"/"0"，
     * 在内部转为 Boolean 写入 validFlag 字段，状态变更不增加业务版本或生成快照</p>
     *
     * @param id     实体ID
     * @param status "1"=上线(true)，"0"=下线(false)
     * @return 是否更新成功
     */
    @Override
    public Boolean updateEntityStatus(Long id, String status) {
        if (!"1".equals(status) && !"0".equals(status)) {
            throw new ServiceException("实体状态只能为1（上线）或0（下线）");
        }
        boolean validFlag = "1".equals(status);
        DmEntityDO currentEntity = dmEntityMapper.selectById(id);
        if (currentEntity == null) {
            return false;
        }
        // 相同状态的重复提交不写库，也不重复同步图谱。
        if (Objects.equals(currentEntity.getValidFlag(), validFlag)) {
            return true;
        }
        DmEntityDO updateObj = new DmEntityDO();
        updateObj.setId(id);
        updateObj.setValidFlag(validFlag);
        fillEntityUpdateAudit(updateObj, SecurityUtils.getLoginUser().getUser().getNickName());
        boolean updated = dmEntityMapper.updateById(updateObj) > 0;
        if (updated) {
            syncEntityConceptModel(id);
        }
        return updated;
    }

    @Override
    public List<DmEntityRespVO> hasCreatedModelList(DmEntityPageReqVO dmEntity) {
        MPJLambdaWrapperX<DmEntityDO> wrapper = new MPJLambdaWrapperX<>();
        wrapper.select(DmEntityDO::getId, DmEntityDO::getName, DmEntityDO::getEngName, DmEntityDO::getEntityType, DmEntityDO::getObjType, DmEntityDO::getBusinessType, DmEntityDO::getDataSectionId, DmEntityDO::getThemeDomainId)
                .select("(CASE WHEN (SELECT COUNT(1) FROM DM_MODEL m WHERE m.ENTITY_ID = t.ID AND m.DEL_FLAG = '0') > 0 THEN 1 ELSE 0 END) AS hasCreatedModel")
                .eq(StringUtils.isNotBlank(dmEntity.getEntityType()), DmEntityDO::getEntityType, dmEntity.getEntityType())
                .eq(dmEntity.getDataSectionId() != null, DmEntityDO::getDataSectionId, dmEntity.getDataSectionId())
                .eq(dmEntity.getThemeDomainId() != null, DmEntityDO::getThemeDomainId, dmEntity.getThemeDomainId())
                .likeRight(StringUtils.isNotBlank(dmEntity.getThemeDomainCode()), DmEntityDO::getThemeDomainCode, dmEntity.getThemeDomainCode())
                .eq(DmEntityDO::getValidFlag, "1");
        return baseMapper.selectJoinList(DmEntityRespVO.class, wrapper);
    }

    /** 填充实体修改审计信息，与业务版本记录独立维护。 */
    private void fillEntityUpdateAudit(DmEntityDO entity, String operatorName) {
        entity.setUpdatorId(SecurityUtils.getUserId());
        entity.setUpdateBy(operatorName);
        entity.setUpdateTime(new Date());
    }

    /**
     * 实体快照包含三类关系；实体关联按无序集合比较，前序流程和流程事件按保存顺序比较。
     */
    private boolean hasEntityRelationChanges(Long entityId, DmEntitySaveReqVO reqVO) {
        List<Long> currentRelEntityIds = dmEntityRelMapper.selectBySourceEntityId(entityId).stream()
                .map(DmEntityRelDO::getTargetEntityId)
                .filter(Objects::nonNull)
                .sorted()
                .collect(Collectors.toList());
        List<Long> requestedRelEntityIds = nonNullIds(reqVO.getRelEntityIds()).stream()
                .sorted()
                .collect(Collectors.toList());
        if (!currentRelEntityIds.equals(requestedRelEntityIds)) {
            return true;
        }

        List<Long> currentBeforeEntityIds = dmEntityProcessRelMapper.selectByEntityId(entityId).stream()
                .map(DmEntityProcessRelDO::getBeforeEntityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!currentBeforeEntityIds.equals(nonNullIds(reqVO.getBeforeEntityIds()))) {
            return true;
        }

        List<Long> currentFlowEventIds = dmEntityFlowEventRelMapper.selectByFlowEntityId(entityId).stream()
                .map(DmEntityFlowEventRelDO::getEventEntityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return !currentFlowEventIds.equals(nonNullIds(reqVO.getFlowEventIds()));
    }

    /**
     * 按 updateById 的非空更新策略合并提交值，得到实际写入后的业务字段状态。
     * 实体编辑接口会显式更新继承实体，因此该字段允许通过 null 清空。
     */
    private DmEntityDO mergeEntityForComparison(DmEntityDO currentEntity, DmEntityDO submittedEntity,
                                                boolean clearParentEntityIdWhenNull) {
        DmEntityDO effectiveEntity = BeanUtils.toBean(currentEntity, DmEntityDO.class);
        if (submittedEntity.getDataSectionId() != null) {
            effectiveEntity.setDataSectionId(submittedEntity.getDataSectionId());
        }
        if (submittedEntity.getThemeDomainId() != null) {
            effectiveEntity.setThemeDomainId(submittedEntity.getThemeDomainId());
        }
        if (submittedEntity.getThemeDomainCode() != null) {
            effectiveEntity.setThemeDomainCode(submittedEntity.getThemeDomainCode());
        }
        if (submittedEntity.getName() != null) {
            effectiveEntity.setName(submittedEntity.getName());
        }
        if (submittedEntity.getEngName() != null) {
            effectiveEntity.setEngName(submittedEntity.getEngName());
        }
        if (submittedEntity.getEntityType() != null) {
            effectiveEntity.setEntityType(submittedEntity.getEntityType());
        }
        if (submittedEntity.getObjType() != null) {
            effectiveEntity.setObjType(submittedEntity.getObjType());
        }
        if (submittedEntity.getBusinessType() != null) {
            effectiveEntity.setBusinessType(submittedEntity.getBusinessType());
        }
        if (submittedEntity.getOwnerUserId() != null) {
            effectiveEntity.setOwnerUserId(submittedEntity.getOwnerUserId());
        }
        if (submittedEntity.getOwnerUserContactNumber() != null) {
            effectiveEntity.setOwnerUserContactNumber(submittedEntity.getOwnerUserContactNumber());
        }
        if (clearParentEntityIdWhenNull || submittedEntity.getParentEntityId() != null) {
            effectiveEntity.setParentEntityId(submittedEntity.getParentEntityId());
        }
        if (submittedEntity.getRelEntityId() != null) {
            effectiveEntity.setRelEntityId(submittedEntity.getRelEntityId());
        }
        if (submittedEntity.getBeforeEntityId() != null) {
            effectiveEntity.setBeforeEntityId(submittedEntity.getBeforeEntityId());
        }
        if (submittedEntity.getValidFlag() != null) {
            effectiveEntity.setValidFlag(submittedEntity.getValidFlag());
        }
        if (submittedEntity.getDescription() != null) {
            effectiveEntity.setDescription(submittedEntity.getDescription());
        }
        return effectiveEntity;
    }

    /**
     * 读取关系库中的最新实体及关系，维护当前实体负责的 Neo4j 概念模型。
     *
     * <p>继承来自 DM_ENTITY.PARENT_ENTITY_ID；关联、前序流程、流程事件分别来自对应关系表。
     * 前序流程和流程事件 Mapper 已按 SORT_ORDER 排序，传入 Neo4j 后保留该顺序。</p>
     */
    private void syncEntityConceptModel(Long entityId) {
        if (entityId == null) {
            return;
        }
        DmEntityDO currentEntity = dmEntityMapper.selectById(entityId);
        if (currentEntity == null) {
            return;
        }

        List<Long> relatedEntityIds = dmEntityRelMapper.selectBySourceEntityId(entityId).stream()
                .map(DmEntityRelDO::getTargetEntityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<Long> beforeEntityIds = dmEntityProcessRelMapper.selectByEntityId(entityId).stream()
                .map(DmEntityProcessRelDO::getBeforeEntityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        List<Long> flowEventIds = dmEntityFlowEventRelMapper.selectByFlowEntityId(entityId).stream()
                .map(DmEntityFlowEventRelDO::getEventEntityId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Set<Long> referencedEntityIds = new LinkedHashSet<>();
        if (currentEntity.getParentEntityId() != null) {
            referencedEntityIds.add(currentEntity.getParentEntityId());
        }
        referencedEntityIds.addAll(relatedEntityIds);
        referencedEntityIds.addAll(beforeEntityIds);
        referencedEntityIds.addAll(flowEventIds);

        Map<Long, DmEntityDO> referencedEntityMap = referencedEntityIds.isEmpty()
                ? Collections.emptyMap()
                : dmEntityMapper.selectBatchIds(referencedEntityIds).stream()
                .collect(Collectors.toMap(DmEntityDO::getId, entity -> entity, (left, right) -> left));

        EntityNode parentEntity = buildEntityNode(referencedEntityMap.get(currentEntity.getParentEntityId()));
        List<EntityNode> relatedEntities = buildEntityNodes(relatedEntityIds, referencedEntityMap);
        List<EntityNode> beforeProcesses = buildEntityNodes(beforeEntityIds, referencedEntityMap);
        List<EntityNode> flowEvents = buildEntityNodes(flowEventIds, referencedEntityMap);

        lineageDataService.saveEntityConceptModel(buildEntityNode(currentEntity), parentEntity,
                relatedEntities, beforeProcesses, flowEvents);
    }

    /** 按关系表中的 ID 顺序转换节点，避免 selectBatchIds 返回顺序不稳定。 */
    private List<EntityNode> buildEntityNodes(List<Long> orderedIds, Map<Long, DmEntityDO> entityMap) {
        if (orderedIds == null || orderedIds.isEmpty()) {
            return Collections.emptyList();
        }
        return orderedIds.stream()
                .map(entityMap::get)
                .filter(Objects::nonNull)
                .map(this::buildEntityNode)
                .collect(Collectors.toList());
    }

    private EntityNode buildEntityNode(DmEntityDO entity) {
        if (entity == null) {
            return null;
        }
        return EntityNode.builder()
                .entityId(entity.getId())
                .name(entity.getName())
                .engName(entity.getEngName())
                .entityType(entity.getEntityType())
                .objType(entity.getObjType())
                .businessType(entity.getBusinessType())
                .dataSectionId(entity.getDataSectionId())
                .themeDomainId(entity.getThemeDomainId())
                .themeDomainCode(entity.getThemeDomainCode())
                .validFlag(entity.getValidFlag())
                .version(entity.getVersion())
                .description(entity.getDescription())
                .graphScope("CONCEPT_MODEL")
                .build();
    }
}
