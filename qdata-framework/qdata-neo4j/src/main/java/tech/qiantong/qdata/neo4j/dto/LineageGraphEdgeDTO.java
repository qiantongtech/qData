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

package tech.qiantong.qdata.neo4j.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class LineageGraphEdgeDTO {

    /**
     * 前端使用的稳定边 ID。
     */
    private String id;

    /**
     * Neo4j 内部关系 ID，仅用于调试和后端排查。
     */
    private Long neo4jId;

    /**
     * 起点节点 ID。
     */
    private String source;

    /**
     * 终点节点 ID。
     */
    private String target;

    /**
     * 关系类型：TABLE_TO_TASK、TASK_TO_TABLE。
     */
    private String type;

    /**
     * 边展示文案，默认使用关系类型。
     */
    private String label;

    /**
     * Neo4j 原始关系属性。
     */
    private Map<String, Object> properties = new HashMap<>();
}
