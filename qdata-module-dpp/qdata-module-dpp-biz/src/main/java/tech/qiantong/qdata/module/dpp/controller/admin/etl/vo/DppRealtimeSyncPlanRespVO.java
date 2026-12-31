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

package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 预检清单。仅包含可展示信息，不保存连接串和引擎脚本。 */
@Data
public class DppRealtimeSyncPlanRespVO {

    @Schema(description = "任务 ID")
    private Long id;
    @Schema(description = "实际连接器能力，与组合能力查询一致")
    private Map<String, Object> capabilities;
    @Schema(description = "来源库名")
    private String sourceDatabase;
    @Schema(description = "来源模式")
    private String sourceSchema;
    @Schema(description = "目标库名")
    private String targetDatabase;
    @Schema(description = "目标模式")
    private String targetSchema;
    @Schema(description = "本次预检通过的表映射清单")
    private List<Table> tables = new ArrayList<>();
    @Schema(description = "排除的无主键来源表名")
    private List<String> excludedTables = new ArrayList<>();
    @Schema(description = "排除原因，NO_PRIMARY_KEY 表示缺少主键")
    private String exclusionReason;
    @Schema(description = "按来源表名返回同名字段映射，自动建表的类型为方言预估，最终由 JDBC 连接器确定")
    private Map<String, List<Column>> fieldMappings = new LinkedHashMap<>();

    @Data
    public static class Column {
        @Schema(description = "字段名")
        private String name;
        @Schema(description = "来源字段类型")
        private String sourceType;
        @Schema(description = "目标字段类型")
        private String targetType;
        @Schema(description = "字段长度")
        private String length;
        @Schema(description = "数值精度")
        private String precision;
        @Schema(description = "小数位数")
        private String scale;
        @Schema(description = "是否允许为空")
        private Boolean nullable;
        @Schema(description = "是否属于来源主键")
        private boolean primaryKey;
    }

    @Data
    public static class Table {
        @Schema(description = "来源表名")
        private String sourceTable;
        @Schema(description = "映射后的目标表名")
        private String targetTable;
        @Schema(description = "按元数据顺序列出的全部主键列")
        private List<String> primaryKeys;
        @Schema(description = "是否需要自动建表")
        private boolean createTable;
    }
}
