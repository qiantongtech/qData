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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 已完成业务节点解析的血缘维护数据。
 * DA 模块负责把 treeId 转成稳定图节点，Neo4j 模块只处理关系差异和事务写入。
 */
@Data
public class LineageMaintenanceDTO {

    private List<Graph> graphs = new ArrayList<>();

    @Data
    public static class Graph {
        private Integer graphIndex;
        private List<Long> originalRelIds = new ArrayList<>();
        private List<Edge> edges = new ArrayList<>();
    }

    @Data
    public static class Edge {
        private Long originalRelId;
        private Node source;
        private Node target;
        private String type;
    }

    @Data
    public static class Node {
        private String nodeType;
        private String graphId;
        private Long neo4jId;
        private Map<String, Object> properties = new HashMap<>();
    }
}
