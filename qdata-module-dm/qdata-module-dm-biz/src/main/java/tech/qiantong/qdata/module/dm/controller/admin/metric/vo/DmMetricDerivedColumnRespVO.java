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
import tech.qiantong.qdata.common.annotation.Excel;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRespVO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 指标-派生指标字段 Response VO
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-派生指标字段 Response VO")
@Data
public class DmMetricDerivedColumnRespVO extends DmModelColumnRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "数据时效", readConverterExp = "统计时效")
    @Schema(description = "数据时效", example = "")
    private String dataTimeliness;

    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Schema(description = "逻辑模型名称", example = "")
    private String modelName;

    @Excel(name = "原子指标ID")
    @Schema(description = "原子指标ID", example = "")
    private Long atomicId;

    @Excel(name = "原子指标名称")
    @Schema(description = "原子指标名称", example = "")
    private String atomicName;

    @Excel(name = "业务限定json")
    @Schema(description = "业务限定json", example = "")
    private String bizConditionStr;
    @Schema(description = "业务限定ID集合")
    private List<Long> bizConditionIds = new ArrayList<>();

    @Schema(description = "业务限定名称集合")
    private List<String> conditions = new ArrayList<>();

    @Excel(name = "业务限定名称")
    @Schema(description = "业务限定名称", example = "")
    private String bizConditionName;


    @Schema(description = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：暂时不设计", example = "")
    private String statisticPeriod;

    @Excel(name = "度量单位类型ID")
    @Schema(description = "度量单位类型ID", example = "")
    private Long unitTypeId;

    @Excel(name = "度量单位类型编码")
    @Schema(description = "度量单位类型编码", example = "")
    private String unitTypeCode;

    @Excel(name = "度量单位ID")
    @Schema(description = "度量单位ID", example = "")
    private Long unitId;

    @Excel(name = "度量单位编码")
    @Schema(description = "度量单位编码", example = "")
    private String unitCode;

    @Excel(name = "度量单位名称")
    @Schema(description = "度量单位名称", example = "")
    private String unitName;

    @Excel(name = "指标口径")
    @Schema(description = "指标口径", example = "")
    private String caliber;
}
