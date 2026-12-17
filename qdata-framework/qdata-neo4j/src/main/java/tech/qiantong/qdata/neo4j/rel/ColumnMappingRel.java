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

package tech.qiantong.qdata.neo4j.rel;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;
import tech.qiantong.qdata.neo4j.node.ColumnNode;

/** 字段级血缘关系。taskId 是关系隔离键，避免不同任务互相覆盖映射。 */
@RelationshipProperties
@Data
@Builder
public class ColumnMappingRel {

    /** Neo4j 关系内部 ID。 */
    @Id
    @GeneratedValue
    private Long id;

    /** 产生该字段映射的任务 ID，用于隔离不同任务的同名映射。 */
    private Long taskId;

    /** 任务类型；用于区分不同类型任务产生的字段映射关系。 */
    private String type;

    /** 源字段名称。 */
    private String sourceColumnName;

    /** 目标字段名称。 */
    private String targetColumnName;

    /**
     * 源字段到目标字段的稳定组合键，例如 USER_INFO1.ID->USER_INFO2.ID。
     */
    private String mappingKey;

    /** 字段在任务映射中的顺序。 */
    private Integer ordinal;

    /** 关系指向的目标字段节点。 */
    @TargetNode
    private ColumnNode targetColumn;
}
