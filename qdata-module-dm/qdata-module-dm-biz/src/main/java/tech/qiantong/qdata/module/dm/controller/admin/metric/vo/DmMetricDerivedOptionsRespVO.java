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
package tech.qiantong.qdata.module.dm.controller.admin.metric.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "派生指标按统计粒度查询选项响应")
public class DmMetricDerivedOptionsRespVO {
    @Schema(description = "统计粒度和时效匹配的直接逻辑表及其一层关联逻辑表ID并集")
    private List<Long> modelIds = new ArrayList<>();
    private List<Option> atomicOptions = new ArrayList<>();
    private List<Option> conditionOptions = new ArrayList<>();

    @Data
    @Schema(description = "原子指标或业务限定下拉选项")
    public static class Option {
        private Long id;
        private String name;
        private String engName;
        private Long modelId;
        @Schema(description = "来源逻辑表英文名称")
        private String tableNameNotation;
        private String modelComment;
        @Schema(description = "原子指标数据类型")
        private String dataType;
        @Schema(description = "原子指标度量单位类型ID")
        private Long unitTypeId;
        @Schema(description = "原子指标度量单位类型编码")
        private String unitTypeCode;
        @Schema(description = "原子指标度量单位ID")
        private Long unitId;
        @Schema(description = "原子指标度量单位编码")
        private String unitCode;
        @Schema(description = "原子指标度量单位名称")
        private String unitName;
    }
}
