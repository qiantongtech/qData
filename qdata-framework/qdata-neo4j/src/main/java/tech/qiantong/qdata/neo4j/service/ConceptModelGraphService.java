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

package tech.qiantong.qdata.neo4j.service;

import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.neo4j.dto.ConceptModelGraphDTO;
import tech.qiantong.qdata.neo4j.dto.ConceptModelGraphReqDTO;

import javax.annotation.Resource;
import java.util.*;

/** 按关系密度选取连通簇（种子+一跳填充），再查询累计节点集合内的实际关系，不执行多跳路径扩展。 */
@Service
public class ConceptModelGraphService {
    /** 限制累计画布规模；超限直接报错，避免截断关系后仍推进游标而丢失数据。 */
    private static final int MAX_VISIBLE_NODES = 1000;
    private static final int MAX_EDGES = 20000;
    /** 只查询概念模型的五种关系，不混入 Task/Table/Column 的数据血缘关系。 */
    private static final List<String> REL_TYPES = Arrays.asList(
            "INHERITS_FROM", "RELATED_TO", "CONTAINS_EVENT", "PRECEDES", "EVENT_FLOW");
    /** 所有节点查询共用同一范围：可选条件按 AND 组合，实体 ID 为精确筛选。 */
    private static final String SCOPE = "e.graphScope = 'CONCEPT_MODEL' "
            + "AND ($dataSectionId IS NULL OR e.dataSectionId = $dataSectionId) "
            + "AND ($themeDomainId IS NULL OR e.themeDomainId = $themeDomainId) "
            + "AND ($entityId IS NULL OR e.entityId = $entityId) ";
    @Resource
    private Neo4jClient neo4jClient;

    /**
     * 查询一批实体及节点集合内部的实际关系。
     *
     * <p>首屏/筛选查询按关系密度选点：先取度数最高的种子，再用一跳邻居填满 limit，
     * 返回围绕种子的连通簇及集合内全量关系（诱导子图），避免孤立节点堆叠。
     * 拖动查询显式传 excludeNodeIds 时优先扩展累计集合的 frontier（未加载直接邻居），
     * 不足时用高度数未加载节点补齐；不传时兼容旧的按 entityId 升序恢复与分页。
     * 返回新节点及至少一端为新节点的关系，以补齐跨批关系。</p>
     * <p>游标为纯数字字符串；密度选点后仅代表本批最大 entityId，不再表示顺序分页边界。
     * 同一次调用使用 Neo4j 读事务；跨次调用不保存历史快照，数据变更后应刷新画布。</p>
     *
     * @param input 查询条件；为空时按无条件首屏处理
     * @return 本批新增节点、集合内关系及下一批游标，结构与概念模型附件一致
     */
    @Transactional(value = "neo4jTransactionManager", readOnly = true)
    public ConceptModelGraphDTO query(ConceptModelGraphReqDTO input) {
        ConceptModelGraphReqDTO req = input == null ? new ConceptModelGraphReqDTO() : input;
        validateId(req.getDataSectionId());
        validateId(req.getThemeDomainId());
        validateId(req.getEntityId());
        // 先确定加载场景和分页起点：无游标时 after=-1，从筛选范围的最小 ID 开始。
        String mode = resolveMode(req);
        long after = decodeCursor(req);
        // 指定实体采用“一跳直接关系”语义；其余查询继续按实体 ID 顺序分页。
        if (req.getEntityId() != null) {
            return queryEntityNeighbors(req, mode, after);
        }
        // 所有查询场景未指定 limit 时统一每批最多 6 个实体；指定时使用请求值。
        int limit = req.getLimit() == null ? 6 : req.getLimit();
        if (req.getLimit() != null && (req.getLimit() < 1 || req.getLimit() > 100)) {
            throw new ServiceException("limit 必须在 1 到 100 之间");
        }
        // 两个 exclude 集合均可省略。传入时校验格式与规模；显式 excludeNodeIds 时
        // 累计集合由前端画布决定，cursor 仅作为 DRAG 标识，不再约束 ID 边界。
        Set<Long> loadedIds = parseLoadedIds(req.getExcludeNodeIds());
        if (!"DRAG".equals(mode) && (!loadedIds.isEmpty() || !empty(req.getExcludeEdgeIds()).isEmpty())) {
            throw new ServiceException("首屏或重新筛选时请清空已加载节点和关系");
        }
        Set<String> loadedEdges = new HashSet<>(empty(req.getExcludeEdgeIds()));
        if (loadedEdges.size() > MAX_EDGES || loadedEdges.stream().anyMatch(id -> id == null || !id.startsWith("rel:"))) {
            throw new ServiceException("已加载关系 ID 格式错误或数量超限");
        }
        Map<String, Object> params = new HashMap<>();
        params.put("dataSectionId", req.getDataSectionId());
        params.put("themeDomainId", req.getThemeDomainId());
        params.put("entityId", req.getEntityId());
        params.put("after", after);
        // 多取一个节点只用于探测下一页，不能将这个探测节点写入返回结果或游标。
        params.put("limit", limit + 1);
        params.put("loadedIds", new ArrayList<>(loadedIds));
        params.put("types", REL_TYPES);
        params.put("visibleLimit", MAX_VISIBLE_NODES + 1);

        // visibleIds 表示累计节点集合，既包含此前已加载节点，也会加入本批新节点。
        // 显式传入节点 ID 时回查数据库；已删除或移出筛选范围的节点会使查询报错并提示刷新。
        Set<Long> visibleIds = new LinkedHashSet<>();
        if (!loadedIds.isEmpty()) {
            for (Map<String, Object> row : rows("MATCH (e:Entity) WHERE " + SCOPE
                    + "AND e.entityId IN $loadedIds RETURN e.entityId AS entityId", params)) {
                visibleIds.add(number(row.get("entityId")));
            }
            if (!visibleIds.equals(loadedIds)) {
                throw new ServiceException("已加载节点已删除或不属于当前筛选范围，请刷新图谱");
            }
        } else if ("DRAG".equals(mode)) {
            // 与血缘地图调用一致：不传 exclude 数组时，按同一筛选条件及游标恢复此前节点范围。
            // 节点始终从筛选结果最小 entityId 开始顺序加载，因此 <= after 即此前累计范围。
            // 此处基于当前数据恢复范围，不保证实体变更后的集合与上次画布完全一致。
            for (Map<String, Object> row : rows("MATCH (e:Entity) WHERE " + SCOPE
                    + "AND e.entityId <= $after RETURN e.entityId AS entityId "
                    + "ORDER BY e.entityId LIMIT $visibleLimit", params)) {
                visibleIds.add(number(row.get("entityId")));
            }
            if (visibleIds.size() > MAX_VISIBLE_NODES) {
                throw new ServiceException("累计图谱节点超过 1000 个，请缩小筛选范围");
            }
        }
        ConceptModelGraphDTO graph = new ConceptModelGraphDTO();
        if ("DRAG".equals(mode) && !loadedIds.isEmpty()) {
            // 拖动（显式累计集合）：frontier 优先扩展，不足时用高度数未加载节点补齐新簇。
            List<Long> batchIds = selectDragBatch(params, loadedIds, limit);
            appendBatchNodes(graph, visibleIds, batchIds, params);
            graph.setHasMore(countScope(params, visibleIds) > 0);
            if (graph.isHasMore()) {
                graph.setNextCursor(String.valueOf(batchIds.stream().mapToLong(Long::longValue).max().orElse(after)));
            }
        } else if ("DRAG".equals(mode)) {
            // 兼容路径：不传 excludeNodeIds 时按 entityId 边界恢复累计范围并顺序取下一批；
            // 探测行仅用于判断 hasMore，不写入返回结果或游标。
            List<Map<String, Object>> page = new ArrayList<>(rows("MATCH (e:Entity) WHERE " + SCOPE
                    + "AND e.entityId > $after AND NOT e.entityId IN $loadedIds "
                    + "RETURN properties(e) AS node ORDER BY e.entityId LIMIT $limit", params));
            graph.setHasMore(page.size() > limit);
            if (graph.isHasMore()) {
                page = page.subList(0, limit);
            }
            // 只用实际返回节点更新 lastId，保证下一批不会跳过额外查询的探测节点。
            long lastId = after;
            for (Map<String, Object> row : page) {
                @SuppressWarnings("unchecked")
                Map<String, Object> node = (Map<String, Object>) row.get("node");
                ConceptModelGraphDTO.Node dto = toNode(node);
                graph.getNodes().add(dto);
                visibleIds.add(dto.getEntityId());
                lastId = dto.getEntityId();
            }
            // 末页保留默认 nextCursor=null；前端根据 hasMore 决定是否继续拖动请求。
            if (graph.isHasMore()) {
                graph.setNextCursor(encodeCursor(req, lastId));
            }
        } else {
            // 首屏/筛选：关系密度种子 + 一跳填充，返回围绕种子的连通簇及集合内全量关系。
            List<Long> batchIds = selectInitialBatch(params, limit);
            appendBatchNodes(graph, visibleIds, batchIds, params);
            graph.setHasMore(countScope(params, null) > batchIds.size());
            if (graph.isHasMore()) {
                graph.setNextCursor(String.valueOf(batchIds.stream().mapToLong(Long::longValue).max().orElse(0L)));
            }
        }
        if (visibleIds.size() > MAX_VISIBLE_NODES) {
            throw new ServiceException("累计图谱节点超过 1000 个，请缩小筛选范围");
        }
        params.put("visibleIds", new ArrayList<>(visibleIds));
        params.put("edgeLimit", MAX_EDGES + 1);
        Set<String> newGraphIds = new HashSet<>();
        graph.getNodes().forEach(node -> newGraphIds.add(node.getGraphId()));
        // 两端必须都在累计集合中。拖动只返回至少一端为新节点的边，避免依赖 excludeEdgeIds 去重。
        Collection<Map<String, Object>> relations = rows("MATCH (a:Entity)-[r]->(b:Entity) "
                + "WHERE a.entityId IN $visibleIds AND b.entityId IN $visibleIds "
                + "AND a.graphScope = 'CONCEPT_MODEL' AND b.graphScope = 'CONCEPT_MODEL' "
                + "AND r.graphScope = 'CONCEPT_MODEL' AND type(r) IN $types "
                + "RETURN DISTINCT a.entityId AS source, a.name AS sourceName, b.entityId AS target, b.name AS targetName, type(r) AS type, "
                + "properties(r) AS props ORDER BY type, source, target LIMIT $edgeLimit", params);
        if (relations.size() > MAX_EDGES) {
            throw new ServiceException("图谱关系超过 20000 条，请缩小筛选范围");
        }
        // 使用业务 graphId 去重并保留查询顺序，不向前端暴露 Neo4j 内部关系 ID。
        Map<String, ConceptModelGraphDTO.Rel> distinctRels = new LinkedHashMap<>();
        for (Map<String, Object> row : relations) {
            ConceptModelGraphDTO.Rel rel = toRel(row);
            if ("DRAG".equals(mode) && !newGraphIds.contains(rel.getSource())
                    && !newGraphIds.contains(rel.getTarget())) {
                continue;
            }
            if (!loadedEdges.contains(rel.getGraphId())) {
                distinctRels.put(rel.getGraphId(), rel);
            }
        }
        graph.getRels().addAll(distinctRels.values());
        List<Long> newIds = new ArrayList<>();
        graph.getNodes().forEach(node -> newIds.add(node.getEntityId()));
        params.put("newIds", newIds);
        // expandable 只提示范围内是否还有未加载的直接关联节点，不把这些邻居加入返回图谱。
        Set<Long> expandableIds = new HashSet<>();
        for (Map<String, Object> row : rows("MATCH (e:Entity)-[r]-(other:Entity) WHERE " + SCOPE
                + "AND e.entityId IN $newIds AND r.graphScope = 'CONCEPT_MODEL' AND type(r) IN $types "
                + "AND other.graphScope = 'CONCEPT_MODEL' AND NOT other.entityId IN $visibleIds "
                + "AND ($dataSectionId IS NULL OR other.dataSectionId = $dataSectionId) "
                + "AND ($themeDomainId IS NULL OR other.themeDomainId = $themeDomainId) "
                + "AND ($entityId IS NULL OR other.entityId = $entityId) RETURN DISTINCT e.entityId AS entityId", params)) {
            expandableIds.add(number(row.get("entityId")));
        }
        graph.getNodes().forEach(node -> node.setExpandable(expandableIds.contains(node.getEntityId())));
        // empty 描述本次增量响应，而非前端累计画布是否为空。
        graph.setEmpty(graph.getNodes().isEmpty() && graph.getRels().isEmpty());
        return graph;
    }

    /**
     * 首屏/筛选选点：按五种关系度数降序取种子，再按种子顺序用其一跳邻居（度数降序）填满 limit。
     * 返回节点围绕种子形成若干连通簇，避免按 entityId 顺序取点导致的孤立节点堆叠。
     * 度数为 0 的种子没有可填充邻居，稀疏图自然退化为按 ID 顺序返回。
     */
    private List<Long> selectInitialBatch(Map<String, Object> base, int limit) {
        Map<String, Object> params = new HashMap<>(base);
        params.put("seedLimit", limit);
        List<Long> seeds = new ArrayList<>();
        Map<Long, Long> degrees = new HashMap<>();
        for (Map<String, Object> row : rows("MATCH (e:Entity) WHERE " + SCOPE
                + "OPTIONAL MATCH (e)-[r]-(o:Entity) "
                + "WHERE r.graphScope = 'CONCEPT_MODEL' AND type(r) IN $types AND o.graphScope = 'CONCEPT_MODEL' "
                + "AND ($dataSectionId IS NULL OR o.dataSectionId = $dataSectionId) "
                + "AND ($themeDomainId IS NULL OR o.themeDomainId = $themeDomainId) "
                + "RETURN e.entityId AS entityId, count(DISTINCT o) AS degree "
                + "ORDER BY degree DESC, e.entityId LIMIT $seedLimit", params)) {
            Long id = number(row.get("entityId"));
            seeds.add(id);
            degrees.put(id, number(row.get("degree")));
        }
        List<Long> batch = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (Long seed : seeds) {
            if (batch.size() >= limit) {
                break;
            }
            if (seen.add(seed)) {
                batch.add(seed);
            }
            if (degrees.get(seed) == null || degrees.get(seed) == 0) {
                continue;
            }
            Map<String, Object> neighborParams = new HashMap<>(base);
            neighborParams.put("seedId", seed);
            for (Map<String, Object> row : rows("MATCH (s:Entity {entityId: $seedId})-[r]-(o:Entity) "
                    + "WHERE s.graphScope = 'CONCEPT_MODEL' "
                    + "AND r.graphScope = 'CONCEPT_MODEL' AND type(r) IN $types AND o.graphScope = 'CONCEPT_MODEL' "
                    + "AND ($dataSectionId IS NULL OR o.dataSectionId = $dataSectionId) "
                    + "AND ($themeDomainId IS NULL OR o.themeDomainId = $themeDomainId) "
                    + "OPTIONAL MATCH (o)-[r2]-(o2:Entity) "
                    + "WHERE r2.graphScope = 'CONCEPT_MODEL' AND type(r2) IN $types AND o2.graphScope = 'CONCEPT_MODEL' "
                    + "AND ($dataSectionId IS NULL OR o2.dataSectionId = $dataSectionId) "
                    + "AND ($themeDomainId IS NULL OR o2.themeDomainId = $themeDomainId) "
                    + "RETURN o.entityId AS entityId, count(DISTINCT o2) AS degree "
                    + "ORDER BY degree DESC, o.entityId", neighborParams)) {
                if (batch.size() >= limit) {
                    break;
                }
                Long id = number(row.get("entityId"));
                if (seen.add(id)) {
                    batch.add(id);
                }
            }
        }
        return batch;
    }

    /**
     * 拖动扩展选点：优先返回累计集合的未加载直接邻居（frontier，度数降序），
     * 让已有连通簇继续生长；不足 limit 时用范围内度数最高的未加载节点补齐，逐步引入新簇。
     */
    private List<Long> selectDragBatch(Map<String, Object> base, Set<Long> loadedIds, int limit) {
        List<Long> batch = new ArrayList<>();
        Set<Long> exclude = new HashSet<>(loadedIds);
        Map<String, Object> params = new HashMap<>(base);
        params.put("loadedIds", new ArrayList<>(loadedIds));
        params.put("frontierLimit", limit);
        for (Map<String, Object> row : rows("MATCH (e:Entity)-[r]-(o:Entity) "
                + "WHERE e.entityId IN $loadedIds AND e.graphScope = 'CONCEPT_MODEL' "
                + "AND r.graphScope = 'CONCEPT_MODEL' AND type(r) IN $types "
                + "AND o.graphScope = 'CONCEPT_MODEL' AND NOT o.entityId IN $loadedIds "
                + "AND ($dataSectionId IS NULL OR o.dataSectionId = $dataSectionId) "
                + "AND ($themeDomainId IS NULL OR o.themeDomainId = $themeDomainId) "
                + "OPTIONAL MATCH (o)-[r2]-(o2:Entity) "
                + "WHERE r2.graphScope = 'CONCEPT_MODEL' AND type(r2) IN $types AND o2.graphScope = 'CONCEPT_MODEL' "
                + "RETURN o.entityId AS entityId, count(DISTINCT o2) AS degree "
                + "ORDER BY degree DESC, o.entityId LIMIT $frontierLimit", params)) {
            Long id = number(row.get("entityId"));
            if (exclude.add(id)) {
                batch.add(id);
            }
        }
        if (batch.size() < limit) {
            Map<String, Object> padParams = new HashMap<>(base);
            padParams.put("loadedIds", new ArrayList<>(exclude));
            padParams.put("padLimit", limit - batch.size());
            for (Map<String, Object> row : rows("MATCH (e:Entity) WHERE " + SCOPE
                    + "AND NOT e.entityId IN $loadedIds "
                    + "OPTIONAL MATCH (e)-[r]-(o:Entity) "
                    + "WHERE r.graphScope = 'CONCEPT_MODEL' AND type(r) IN $types AND o.graphScope = 'CONCEPT_MODEL' "
                    + "RETURN e.entityId AS entityId, count(DISTINCT o) AS degree "
                    + "ORDER BY degree DESC, e.entityId LIMIT $padLimit", padParams)) {
                Long id = number(row.get("entityId"));
                if (exclude.add(id)) {
                    batch.add(id);
                }
            }
        }
        return batch;
    }

    /** 按选定 ID 顺序取回节点属性、追加到结果并并入累计集合；节点在两次查询之间被删除时提示刷新。 */
    private void appendBatchNodes(ConceptModelGraphDTO graph, Set<Long> visibleIds,
                                  List<Long> batchIds, Map<String, Object> base) {
        if (batchIds.isEmpty()) {
            return;
        }
        Map<String, Object> params = new HashMap<>(base);
        params.put("batchIds", batchIds);
        Map<Long, Map<String, Object>> props = new HashMap<>();
        for (Map<String, Object> row : rows("MATCH (e:Entity) WHERE e.entityId IN $batchIds "
                + "RETURN properties(e) AS node", params)) {
            @SuppressWarnings("unchecked")
            Map<String, Object> node = (Map<String, Object>) row.get("node");
            props.put(number(node.get("entityId")), node);
        }
        for (Long id : batchIds) {
            Map<String, Object> node = props.get(id);
            if (node == null) {
                throw new ServiceException("已加载节点已删除或不属于当前筛选范围，请刷新图谱");
            }
            ConceptModelGraphDTO.Node dto = toNode(node);
            graph.getNodes().add(dto);
            visibleIds.add(id);
        }
    }

    /** 统计筛选范围内节点数；传入排除集合时统计尚未加载的剩余数量，用于 hasMore 判断。 */
    private long countScope(Map<String, Object> base, Collection<Long> excludeIds) {
        Map<String, Object> params = new HashMap<>(base);
        params.put("skipIds", excludeIds == null ? Collections.emptyList() : new ArrayList<>(excludeIds));
        for (Map<String, Object> row : rows("MATCH (e:Entity) WHERE " + SCOPE
                + "AND NOT e.entityId IN $skipIds RETURN count(e) AS total", params)) {
            Long total = number(row.get("total"));
            return total == null ? 0 : total;
        }
        return 0;
    }

    /** 统一执行参数化 Cypher；绑定筛选值，避免直接拼接用户输入。 */
    protected Collection<Map<String, Object>> rows(String cypher, Map<String, Object> params) {
        return neo4jClient.query(cypher).bindAll(params).fetch().all();
    }

    /**
     * 查询指定实体及其直接一跳关系节点。流程节点的包含事件按关系 sortOrder 排在其他邻居之前，
     * 其余邻居按 entityId 排序；cursor 是邻居位置的纯数字字符串，根节点不计入位置。
     */
    private ConceptModelGraphDTO queryEntityNeighbors(ConceptModelGraphReqDTO req, String mode, long after) {
        int limit = req.getLimit() == null ? 6 : req.getLimit();
        if (req.getLimit() != null && (req.getLimit() < 1 || req.getLimit() > 100)) {
            throw new ServiceException("limit 必须在 1 到 100 之间");
        }
        if (after < -1) throw new ServiceException("cursor 无效");
        Map<String, Object> params = new HashMap<>();
        params.put("entityId", req.getEntityId());
        params.put("dataSectionId", req.getDataSectionId());
        params.put("themeDomainId", req.getThemeDomainId());
        params.put("types", REL_TYPES);
        Collection<Map<String, Object>> records = rows(
                "MATCH (root:Entity {entityId: $entityId}) "
                        + "WHERE root.graphScope = 'CONCEPT_MODEL' "
                        + "AND ($dataSectionId IS NULL OR root.dataSectionId = $dataSectionId) "
                        + "AND ($themeDomainId IS NULL OR root.themeDomainId = $themeDomainId) "
                        + "OPTIONAL MATCH (root)-[r]-(other:Entity) "
                        + "WHERE other.graphScope = 'CONCEPT_MODEL' AND r.graphScope = 'CONCEPT_MODEL' "
                        + "AND type(r) IN $types "
                        + "AND ($dataSectionId IS NULL OR other.dataSectionId = $dataSectionId) "
                        + "AND ($themeDomainId IS NULL OR other.themeDomainId = $themeDomainId) "
                        + "RETURN properties(root) AS root, properties(other) AS node, "
                        + "type(r) AS type, properties(r) AS props", params);
        ConceptModelGraphDTO graph = new ConceptModelGraphDTO();
        if (records.isEmpty()) {
            graph.setEmpty(true);
            return graph;
        }
        Map<String, Object> rootProps = null;
        Map<Long, Map<String, Object>> neighbors = new LinkedHashMap<>();
        Map<Long, Long> eventOrder = new HashMap<>();
        for (Map<String, Object> record : records) {
            @SuppressWarnings("unchecked") Map<String, Object> root = (Map<String, Object>) record.get("root");
            if (rootProps == null) rootProps = root;
            @SuppressWarnings("unchecked") Map<String, Object> node = (Map<String, Object>) record.get("node");
            if (node == null) continue;
            Long id = number(node.get("entityId"));
            neighbors.put(id, node);
            if ("CONTAINS_EVENT".equals(record.get("type"))) {
                @SuppressWarnings("unchecked") Map<String, Object> relProps = (Map<String, Object>) record.get("props");
                eventOrder.put(id, number(relProps.get("sortOrder")) == null ? Long.MAX_VALUE : number(relProps.get("sortOrder")));
            }
        }
        if (rootProps == null) {
            graph.setEmpty(true);
            return graph;
        }
        List<Map.Entry<Long, Map<String, Object>>> ordered = new ArrayList<>(neighbors.entrySet());
        boolean process = "2".equals(rootProps.get("entityType")) && "2".equals(rootProps.get("businessType"));
        ordered.sort((left, right) -> {
            if (process) {
                boolean le = eventOrder.containsKey(left.getKey()), re = eventOrder.containsKey(right.getKey());
                if (le != re) return le ? -1 : 1;
                if (le && !Objects.equals(eventOrder.get(left.getKey()), eventOrder.get(right.getKey()))) {
                    return Long.compare(eventOrder.get(left.getKey()), eventOrder.get(right.getKey()));
                }
            }
            return Long.compare(left.getKey(), right.getKey());
        });
        List<Map.Entry<Long, Map<String, Object>>> selected = new ArrayList<>();
        long offset = after < 0 ? 0 : after;
        if (offset > ordered.size()) throw new ServiceException("cursor 超出关联节点范围，请重新查询");
        int batchSize = "DRAG".equals(mode) ? limit : Math.max(0, limit - 1);
        for (int i = 0; i < ordered.size(); i++) {
            if (i >= offset && selected.size() < batchSize) selected.add(ordered.get(i));
        }
        graph.setHasMore(offset + selected.size() < ordered.size());
        if (graph.isHasMore()) graph.setNextCursor(String.valueOf(offset + selected.size()));
        ConceptModelGraphDTO.Node rootNode = toNode(rootProps);
        graph.setRootGraphId(rootNode.getGraphId());
        if (!"DRAG".equals(mode)) graph.getNodes().add(rootNode);
        Set<Long> visibleIds = new LinkedHashSet<>();
        visibleIds.add(rootNode.getEntityId());
        for (int i = 0; i < offset; i++) visibleIds.add(ordered.get(i).getKey());
        for (Map.Entry<Long, Map<String, Object>> entry : selected) {
            graph.getNodes().add(toNode(entry.getValue()));
            visibleIds.add(entry.getKey());
        }
        Map<String, Object> relationParams = new HashMap<>(params);
        relationParams.put("visibleIds", new ArrayList<>(visibleIds));
        relationParams.put("edgeLimit", MAX_EDGES + 1);
        Collection<Map<String, Object>> relationRows = rows("MATCH (a:Entity)-[r]->(b:Entity) "
                + "WHERE a.entityId IN $visibleIds AND b.entityId IN $visibleIds "
                + "AND a.graphScope = 'CONCEPT_MODEL' AND b.graphScope = 'CONCEPT_MODEL' "
                + "AND r.graphScope = 'CONCEPT_MODEL' AND type(r) IN $types "
                + "RETURN DISTINCT a.entityId AS source, a.name AS sourceName, b.entityId AS target, b.name AS targetName, type(r) AS type, properties(r) AS props "
                + "ORDER BY type, source, target LIMIT $edgeLimit", relationParams);
        if (relationRows.size() > MAX_EDGES) throw new ServiceException("图谱关系超过 20000 条，请缩小筛选范围");
        Map<String, ConceptModelGraphDTO.Rel> relationMap = new LinkedHashMap<>();
        Set<String> newIds = new HashSet<>();
        graph.getNodes().forEach(node -> newIds.add(node.getGraphId()));
        for (Map<String, Object> row : relationRows) {
            ConceptModelGraphDTO.Rel rel = toRel(row);
            if (!"DRAG".equals(mode) || newIds.contains(rel.getSource()) || newIds.contains(rel.getTarget())) {
                relationMap.put(rel.getGraphId(), rel);
            }
        }
        graph.getRels().addAll(relationMap.values());
        graph.setEmpty(graph.getNodes().isEmpty() && graph.getRels().isEmpty());
        return graph;
    }

    /**
     * 推断加载模式：有游标为 DRAG，有筛选为 CLICK，其余为 INITIAL。
     * 显式指定模式时校验其与游标一致，避免重新筛选误用上一范围的分页位置。
     */
    static String resolveMode(ConceptModelGraphReqDTO req) {
        String mode = req.getMode() == null ? "" : req.getMode().trim().toUpperCase(Locale.ROOT);
        boolean cursor = req.getCursor() != null && !req.getCursor().trim().isEmpty();
        if (!mode.isEmpty() && !Arrays.asList("INITIAL", "CLICK", "DRAG").contains(mode)) {
            throw new ServiceException("mode 仅支持 INITIAL、CLICK、DRAG");
        }
        if (cursor && !mode.isEmpty() && !"DRAG".equals(mode)) {
            throw new ServiceException("重新筛选时必须清空 cursor");
        }
        if ("DRAG".equals(mode) && !cursor) {
            throw new ServiceException("拖动查询必须传入 cursor");
        }
        if (cursor) return "DRAG";
        if (!mode.isEmpty()) return mode;
        return req.getDataSectionId() != null || req.getThemeDomainId() != null || req.getEntityId() != null
                ? "CLICK" : "INITIAL";
    }

    /**
     * 返回纯数字游标。普通查询表示最后实体 ID，指定实体查询表示已返回的邻居位置。
     */
    static String encodeCursor(ConceptModelGraphReqDTO req, long lastId) {
        return String.valueOf(lastId);
    }

    /**
     * 解码分页起点，并拒绝非法游标或变更筛选条件后沿用的旧游标。
     * 无游标返回 -1，确保首次查询能够选中所有正数业务 ID。
     */
    static long decodeCursor(ConceptModelGraphReqDTO req) {
        if (req.getCursor() == null || req.getCursor().trim().isEmpty()) return -1L;
        try {
            if (!req.getCursor().matches("[0-9]+")) throw new IllegalArgumentException();
            long id = Long.parseLong(req.getCursor());
            if (id < 0) throw new IllegalArgumentException();
            return id;
        } catch (IllegalArgumentException ex) {
            throw new ServiceException("cursor 无效或与当前筛选条件不一致，请重新查询");
        }
    }

    /** 将可选的 entity:ID 集合转为业务 ID，校验格式并去重；不接受 Neo4j 内部 ID。 */
    private static Set<Long> parseLoadedIds(List<String> ids) {
        if (ids != null && ids.size() > MAX_VISIBLE_NODES) throw new ServiceException("已加载节点数量超限");
        Set<Long> result = new LinkedHashSet<>();
        for (String id : empty(ids)) {
            try {
                if (id == null || !id.matches("entity:[1-9][0-9]*")) throw new IllegalArgumentException();
                result.add(Long.parseLong(id.substring(7)));
            } catch (IllegalArgumentException ex) {
                throw new ServiceException("excludeNodeIds 必须使用 entity:实体ID 格式");
            }
        }
        return result;
    }

    /**
     * 将 Neo4j 实体属性映射为附件节点：entityType 区分对象/活动，子类型确定四种 nodeType。
     * validFlag=true 为 ONLINE，其余为 OFFLINE；非法类型提示修正业务实体。
     */
    static ConceptModelGraphDTO.Node toNode(Map<String, Object> props) {
        ConceptModelGraphDTO.Node node = new ConceptModelGraphDTO.Node();
        node.setEntityId(number(props.get("entityId")));
        node.setGraphId("entity:" + node.getEntityId());
        node.setName((String) props.get("name"));
        node.setEngName((String) props.get("engName"));
        String entityType = (String) props.get("entityType");
        String subtype = (String) props.get("1".equals(entityType) ? "objType" : "businessType");
        if ("1".equals(entityType) && "1".equals(subtype)) {
            node.setNodeType("COMMON_OBJECT"); node.setNodeTypeLabel("普通对象");
        } else if ("1".equals(entityType) && "2".equals(subtype)) {
            node.setNodeType("HIERARCHICAL_OBJECT"); node.setNodeTypeLabel("层级对象");
        } else if ("2".equals(entityType) && "1".equals(subtype)) {
            node.setNodeType("BUSINESS_EVENT"); node.setNodeTypeLabel("业务事件");
        } else if ("2".equals(entityType) && "2".equals(subtype)) {
            node.setNodeType("BUSINESS_PROCESS"); node.setNodeTypeLabel("业务流程");
        } else {
            throw new ServiceException("实体 " + node.getEntityId() + " 的类型配置无效，请修正业务实体后重试");
        }
        node.setStatus(Boolean.TRUE.equals(props.get("validFlag")) ? "ONLINE" : "OFFLINE");
        return node;
    }

    /**
     * 保留数据库中的关系方向，映射关系类型、标签及各类型专有属性。
     * 普通边以类型和两端业务 ID 标识；流转边额外包含所属流程 ID，区分不同流程中的同向流转。
     */
    static ConceptModelGraphDTO.Rel toRel(Map<String, Object> row) {
        String type = (String) row.get("type");
        int index = REL_TYPES.indexOf(type);
        if (index < 0) throw new ServiceException("不支持的概念模型关系类型");
        ConceptModelGraphDTO.Rel rel = new ConceptModelGraphDTO.Rel();
        Long source = number(row.get("source")), target = number(row.get("target"));
        @SuppressWarnings("unchecked")
        Map<String, Object> props = (Map<String, Object>) row.get("props");
        rel.setType(type);
        rel.setLabel(Arrays.asList("继承关系", "关联关系", "包含关系", "前序后续关系", "流转关系").get(index));
        rel.setSource("entity:" + source); rel.setTarget("entity:" + target);
        rel.setSourceName((String) row.get("sourceName"));
        rel.setTargetName((String) row.get("targetName"));
        String prefix = "rel:" + type + ":";
        if ("EVENT_FLOW".equals(type)) {
            Long process = number(props.get("processEntityId"));
            if (process == null) throw new ServiceException("流转关系缺少 processEntityId，请重新保存所属流程");
            rel.setProcessEntityId(process); prefix += process + ":";
        }
        rel.setGraphId(prefix + source + ":" + target);
        if ("CONTAINS_EVENT".equals(type) || "PRECEDES".equals(type)) rel.setSortOrder(number(props.get("sortOrder")));
        return rel;
    }

    /** 统一将 Neo4j 返回的数值属性转为 Long，可空属性保留 null。 */
    private static Long number(Object value) { return value == null ? null : ((Number) value).longValue(); }
    /** 缺省的可选数组按空集合处理，便于统一遍历和去重。 */
    private static <T> List<T> empty(List<T> value) { return value == null ? Collections.emptyList() : value; }
    /** 筛选 ID 可省略，传入时必须是正数业务 ID。 */
    private static void validateId(Long id) {
        if (id != null && id <= 0) throw new ServiceException("筛选 ID 必须大于 0");
    }
}
