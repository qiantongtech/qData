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

package tech.qiantong.qdata.ai.core.prompt;

import org.springframework.stereotype.Component;
import tech.qiantong.qdata.ai.core.prompt.params.DimensionTable;
import tech.qiantong.qdata.ai.core.prompt.params.FactTable;

import java.util.List;

/**
 * <P>
 * Purpose: Fact table and dimension table matching prompt word construction
 * </p>
 *
 * @author: FXB
 * @create: 2026-04-09 10:55
 **/
@Component
public class MatchPromptBuilder {

    private static final String SYSTEM_PROMPT = """
            你是专业数据仓库建模工程师。
            我将以 JSON 格式提供 1 张事实表和多张维度表,每个字段包含:字段名称、字段类型、字段注释、是否主键。

            请你:
            1. 根据主键字段和字段名称语义,自动匹配事实表外键与维度表主键的关联关系。
            2. 只输出标准 JSON,不输出任何多余文字、解释、说明。
            3. 不编造字段,不虚构关联。

            输入 JSON 结构:
            {
              "fact_table": {
                "tableName": "事实表名",
                "alias": "别名",
                "description": "表注释/标识",
                "columns": [
                  {
                    "name": "字段名",
                    "type": "字段类型",
                    "description": "注释"
                  }
                ],
                "primaryKeys":["主键"]
              },
              "dimension_tables": [
                {
                "tableName": "事实表名",
                "alias": "别名",
                "description": "表注释/标识",
                "columns": [
                  {
                    "name": "字段名",
                    "type": "字段类型",
                    "description": "注释"
                  }
                ],
                "primaryKeys":["主键"]
                }
              ]
            }

            输出 JSON 结构:
            {
              "success":"是否匹配成功;false:否 false:是",
              "associations": [
                {
                  "dimensionTable": "维度表名",
                  "factColumnName": "事实表外键字段名",
                  "dimensionColumnName": "维度表主键字段名",
                  "matchReason": "匹配依据"
                }
              ]
            }

            现在接收我的输入 JSON 并只返回结果 JSON。
            """;

    public String buildPrompt(FactTable factTable, List<DimensionTable> dimensions) {
        StringBuilder prompt = new StringBuilder();

        // Build fact table JSON
        StringBuilder factTableJson = new StringBuilder();
        factTableJson.append("{\n");
        factTableJson.append(String.format("  \"tableName\": \"%s\",\n", escapeJson(factTable.getTableName())));
        factTableJson.append(String.format("  \"alias\": \"%s\",\n", escapeJson(factTable.getAlias())));
        factTableJson.append(String.format("  \"description\": \"%s\",\n", escapeJson(factTable.getDescription())));
        factTableJson.append("  \"columns\": [\n");

        for (int i = 0; i < factTable.getColumns().size(); i++) {
            FactTable.Column col = factTable.getColumns().get(i);
            factTableJson.append("    {\n");
            factTableJson.append(String.format("      \"name\": \"%s\",\n", escapeJson(col.getName())));
            factTableJson.append(String.format("      \"type\": \"%s\",\n", escapeJson(col.getType())));
            factTableJson.append(String.format("      \"description\": \"%s\"\n", escapeJson(col.getDescription())));
            factTableJson.append("    }");
            if (i < factTable.getColumns().size() - 1) {
                factTableJson.append(",");
            }
            factTableJson.append("\n");
        }

        factTableJson.append("  ],\n");

        // Add primary key information
        factTableJson.append("  \"primaryKeys\": [");
        if (factTable.getPrimaryKeys() != null && !factTable.getPrimaryKeys().isEmpty()) {
            for (int i = 0; i < factTable.getPrimaryKeys().size(); i++) {
                factTableJson.append(String.format("\"%s\"", escapeJson(factTable.getPrimaryKeys().get(i))));
                if (i < factTable.getPrimaryKeys().size() - 1) {
                    factTableJson.append(", ");
                }
            }
        }
        factTableJson.append("]\n");
        factTableJson.append("}");

        // Build dimension table JSON array
        StringBuilder dimensionTablesJson = new StringBuilder();
        dimensionTablesJson.append("[\n");

        for (int d = 0; d < dimensions.size(); d++) {
            DimensionTable dim = dimensions.get(d);
            dimensionTablesJson.append("  {\n");
            dimensionTablesJson.append(String.format("    \"tableName\": \"%s\",\n", escapeJson(dim.getTableName())));
            dimensionTablesJson.append(String.format("    \"alias\": \"%s\",\n", escapeJson(dim.getAlias())));
            dimensionTablesJson.append(String.format("    \"description\": \"%s\",\n", escapeJson(dim.getDescription())));
            dimensionTablesJson.append("    \"columns\": [\n");

            for (int i = 0; i < dim.getColumns().size(); i++) {
                DimensionTable.Column col = dim.getColumns().get(i);
                dimensionTablesJson.append("      {\n");
                dimensionTablesJson.append(String.format("        \"name\": \"%s\",\n", escapeJson(col.getName())));
                dimensionTablesJson.append(String.format("        \"type\": \"%s\",\n", escapeJson(col.getType())));
                dimensionTablesJson.append(String.format("        \"description\": \"%s\"\n", escapeJson(col.getDescription())));
                dimensionTablesJson.append("      }");
                if (i < dim.getColumns().size() - 1) {
                    dimensionTablesJson.append(",");
                }
                dimensionTablesJson.append("\n");
            }

            dimensionTablesJson.append("    ],\n");

            // Add primary key information
            dimensionTablesJson.append("    \"primaryKeys\": [");
            if (dim.getPrimaryKeys() != null && !dim.getPrimaryKeys().isEmpty()) {
                for (int i = 0; i < dim.getPrimaryKeys().size(); i++) {
                    dimensionTablesJson.append(String.format("\"%s\"", escapeJson(dim.getPrimaryKeys().get(i))));
                    if (i < dim.getPrimaryKeys().size() - 1) {
                        dimensionTablesJson.append(", ");
                    }
                }
            }
            dimensionTablesJson.append("]\n");

            dimensionTablesJson.append("  }");
            if (d < dimensions.size() - 1) {
                dimensionTablesJson.append(",");
            }
            dimensionTablesJson.append("\n");
        }

        dimensionTablesJson.append("]");

        prompt.append(
                """
                你是专业数据仓库建模工程师。
                我将以 JSON 格式提供 1 张事实表和多张维度表,每个字段包含:字段名称、字段类型、字段注释、是否主键。

                请你:
                1. 根据主键字段和字段名称语义,自动匹配事实表外键与维度表主键的关联关系。
                2. 只输出标准 JSON,不输出任何多余文字、解释、说明。
                3. 不编造字段,不虚构关联。

                输入 JSON 结构:
                """
        );
        // Assemble complete JSON input
        prompt.append("{\n");
        prompt.append("  \"fact_table\": ").append(factTableJson.toString().replaceAll("\n", "\n  ")).append(",\n");
        prompt.append("  \"dimension_tables\": ").append(dimensionTablesJson.toString().replaceAll("\n", "\n  ")).append("\n");
        prompt.append("}\n");

        prompt.append("""
                    输出 JSON 结构:
                {
                  "success":"是否匹配成功;false:否 false:是",
                  "associations": [
                    {
                      "dimensionTable": "维度表名",
                      "factColumnName": "事实表外键字段名",
                      "dimensionColumnName": "维度表主键字段名",
                      "matchReason": "匹配依据"
                    }
                  ]
                }

                现在接收我的输入 JSON 并只返回结果 JSON。
                    """);

        return prompt.toString();
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private boolean containsAny(String text, String... keywords) {
        if (text == null || keywords.length == 0) {
            return false;
        }
        String lowerText = text.toLowerCase();
        for (String keyword : keywords) {
            if (keyword != null && lowerText.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
