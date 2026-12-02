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

package tech.qiantong.qdata.ai.core.prompt.params;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * <P>
 * Purpose: fact table structure
 * </p>
 *
 * @author: FXB
 * @create: 2026-04-07 09:48
 **/
@Data
@Builder
public class FactTable {
    private String tableName;
    //Database name
    private String databaseName;
    //Schema name
    private String schemaName;
    private String alias;
    private String description;
    private List<Column> columns;
    private List<String> primaryKeys;
    private String timeColumn; // Time dimension field

    @Data
    @Builder
    public static class Column {
        //Field name
        private String name;
        //Field type
        private String type;
        //Field annotation
        private String description;
        private String aggregation; // SUM, COUNT, AVG, etc.
// private boolean isMeasure; // Whether to measure the value
    }
}
