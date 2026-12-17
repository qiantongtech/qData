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
import java.util.List;

@Data
public class LineageMaintenanceResultDTO {

    private List<GraphResult> graphs = new ArrayList<>();

    @Data
    public static class GraphResult {
        private Integer graphIndex;
        private Integer addedCount = 0;
        private Integer updatedCount = 0;
        private Integer deletedCount = 0;
        private Integer unchangedCount = 0;
        private List<Long> addedRelIds = new ArrayList<>();
        private List<Long> deletedRelIds = new ArrayList<>();
        private List<UpdatedRel> updatedRels = new ArrayList<>();
        private RefreshNode refreshNode;
    }

    @Data
    public static class RefreshNode {
        private String graphNodeId;
        private String nodeType;
        private String sceneType;
    }

    @Data
    public static class UpdatedRel {
        private Long oldRelId;
        private Long newRelId;
    }
}
