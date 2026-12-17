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

package tech.qiantong.qdata.neo4j.repository;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tech.qiantong.qdata.neo4j.node.EntityNode;

/** 业务实体概念模型的 Neo4j 操作。 */
@Repository
public interface EntityRepository extends Neo4jRepository<EntityNode, Long> {

    /** 合并业务实体节点；传入 null 时同步清空 Neo4j 中对应的可空属性。 */
    @Query("MERGE (e:Entity {entityId: $entityId}) " +
            "SET e.name = $name, e.engName = $engName, e.entityType = $entityType, " +
            "e.objType = $objType, e.businessType = $businessType, " +
            "e.dataSectionId = $dataSectionId, e.themeDomainId = $themeDomainId, " +
            "e.themeDomainCode = $themeDomainCode, e.validFlag = $validFlag, " +
            "e.version = $version, e.description = $description, " +
            "e.graphScope = 'CONCEPT_MODEL'")
    void mergeEntity(@Param("entityId") Long entityId,
                     @Param("name") String name,
                     @Param("engName") String engName,
                     @Param("entityType") String entityType,
                     @Param("objType") String objType,
                     @Param("businessType") String businessType,
                     @Param("dataSectionId") Long dataSectionId,
                     @Param("themeDomainId") Long themeDomainId,
                     @Param("themeDomainCode") String themeDomainCode,
                     @Param("validFlag") Boolean validFlag,
                     @Param("version") Long version,
                     @Param("description") String description);

    /** 仅删除当前实体负责维护的概念模型边，不影响血缘地图和其他实体的边。 */
    @Query("MATCH ()-[r]->() " +
            "WHERE type(r) IN ['INHERITS_FROM', 'RELATED_TO', 'PRECEDES', 'CONTAINS_EVENT', 'EVENT_FLOW'] " +
            "AND r.graphScope = 'CONCEPT_MODEL' AND r.ownerEntityId = $ownerEntityId " +
            "DELETE r")
    void deleteOwnedConceptRelations(@Param("ownerEntityId") Long ownerEntityId);

    @Query("MATCH (source:Entity {entityId: $entityId}) " +
            "MATCH (target:Entity {entityId: $parentEntityId}) " +
            "MERGE (source)-[r:INHERITS_FROM {graphScope: 'CONCEPT_MODEL', ownerEntityId: $ownerEntityId}]->(target)")
    void mergeInheritsFrom(@Param("ownerEntityId") Long ownerEntityId,
                           @Param("entityId") Long entityId,
                           @Param("parentEntityId") Long parentEntityId);

    @Query("MATCH (source:Entity {entityId: $entityId}) " +
            "MATCH (target:Entity {entityId: $targetEntityId}) " +
            "MERGE (source)-[r:RELATED_TO {graphScope: 'CONCEPT_MODEL', ownerEntityId: $ownerEntityId}]->(target)")
    void mergeRelatedTo(@Param("ownerEntityId") Long ownerEntityId,
                        @Param("entityId") Long entityId,
                        @Param("targetEntityId") Long targetEntityId);

    /** 前序流程指向当前流程。 */
    @Query("MATCH (beforeProcess:Entity {entityId: $beforeEntityId}) " +
            "MATCH (currentProcess:Entity {entityId: $entityId}) " +
            "MERGE (beforeProcess)-[r:PRECEDES {graphScope: 'CONCEPT_MODEL', ownerEntityId: $ownerEntityId}]->(currentProcess) " +
            "SET r.processEntityId = $entityId, r.sortOrder = $sortOrder")
    void mergePrecedes(@Param("ownerEntityId") Long ownerEntityId,
                       @Param("entityId") Long entityId,
                       @Param("beforeEntityId") Long beforeEntityId,
                       @Param("sortOrder") Long sortOrder);

    @Query("MATCH (process:Entity {entityId: $processEntityId}) " +
            "MATCH (event:Entity {entityId: $eventEntityId}) " +
            "MERGE (process)-[r:CONTAINS_EVENT {graphScope: 'CONCEPT_MODEL', ownerEntityId: $ownerEntityId}]->(event) " +
            "SET r.processEntityId = $processEntityId, r.sortOrder = $sortOrder")
    void mergeContainsEvent(@Param("ownerEntityId") Long ownerEntityId,
                            @Param("processEntityId") Long processEntityId,
                            @Param("eventEntityId") Long eventEntityId,
                            @Param("sortOrder") Long sortOrder);

    /** 事件流转方向固定为前一个事件指向后一个事件。 */
    @Query("MATCH (fromEvent:Entity {entityId: $fromEventId}) " +
            "MATCH (toEvent:Entity {entityId: $toEventId}) " +
            "MERGE (fromEvent)-[r:EVENT_FLOW {graphScope: 'CONCEPT_MODEL', ownerEntityId: $ownerEntityId}]->(toEvent) " +
            "SET r.processEntityId = $processEntityId, r.flowType = $flowType, " +
            "r.fromOrder = $fromOrder, r.toOrder = $toOrder")
    void mergeEventFlow(@Param("ownerEntityId") Long ownerEntityId,
                        @Param("processEntityId") Long processEntityId,
                        @Param("fromEventId") Long fromEventId,
                        @Param("toEventId") Long toEventId,
                        @Param("flowType") String flowType,
                        @Param("fromOrder") Long fromOrder,
                        @Param("toOrder") Long toOrder);

    /** 只删除 Entity 标签的指定节点及其直接关系。 */
    @Query("MATCH (e:Entity {entityId: $entityId}) DETACH DELETE e")
    void deleteEntityByEntityId(@Param("entityId") Long entityId);
}
