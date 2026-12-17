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

@Data
public class LineageTableSeedDTO {

    /**
     * 数据源连接标识，对应 Neo4j Table.datasourceHostPort。
     */
    private String datasourceHostPort;

    /**
     * Neo4j 中保存的全限定表名。
     */
    private String tableName;

    /**
     * 以下字段来自元数据树，用于补齐图谱表节点展示信息。
     */
    private Long datasourceId;
    private String datasourceName;
    private String datasourceType;
    private String dbName;
    private String dbComment;
    private String schemaName;
    private Long tableId;
    private String tableComment;
}
