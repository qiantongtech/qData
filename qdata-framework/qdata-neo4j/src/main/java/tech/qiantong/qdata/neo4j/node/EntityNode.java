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

package tech.qiantong.qdata.neo4j.node;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

/**
 * 业务实体概念模型节点。
 *
 * <p>关系使用显式 Cypher 维护，不在节点对象中声明关系集合，避免 SDN 对象图保存影响
 * 现有血缘关系或其他实体负责维护的概念模型关系。</p>
 */
@Node("Entity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntityNode {

    @Id
    @GeneratedValue
    private Long id;

    private Long entityId;
    private String name;
    private String engName;
    private String entityType;
    private String objType;
    private String businessType;
    private Long dataSectionId;
    private Long themeDomainId;
    private String themeDomainCode;
    private Boolean validFlag;
    private Long version;
    private String description;
    private String graphScope;
}
