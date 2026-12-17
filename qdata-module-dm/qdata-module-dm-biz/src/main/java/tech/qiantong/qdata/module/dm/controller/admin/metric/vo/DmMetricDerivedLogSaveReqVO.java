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
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * 指标-派生指标-日志 创建/修改 Request VO DM_METRIC_DERIVED_LOG
 *
 * @author liuhaoyu
 * @date 2026-10-19
 */
@Schema(description = "指标-派生指标-日志 Response VO")
@Data
public class DmMetricDerivedLogSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "派生指标ID", example = "")
    private Long derivedId;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "中文名称", example = "")
    @Size(max = 512, message = "中文名称长度不能超过512个字符")
    private String name;

    @Schema(description = "英文名称", example = "")
    @Size(max = 512, message = "英文名称长度不能超过512个字符")
    private String engName;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "所属主题域id", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    @Size(max = 512, message = "所属主题域层级编码长度不能超过512个字符")
    private String themeDomainCode;

    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Schema(description = "数据时效", example = "")
    @Size(max = 512, message = "数据时效长度不能超过512个字符")
    private String dataTimeliness;

    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    @Size(max = 512, message = "联系电话长度不能超过512个字符")
    private String ownerUserContactNumber;

    @Schema(description = "原子指标ID", example = "")
    private Long atomicId;

    @Schema(description = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：dm_metric_derived_statistic_period", example = "")
    @Size(max = 512, message = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：dm_metric_derived_statistic_period长度不能超过512个字符")
    private String statisticPeriod;

    @Schema(description = "数据类型", example = "")
    @Size(max = 512, message = "数据类型长度不能超过512个字符")
    private String dataType;

    @Schema(description = "度量单位类型ID", example = "")
    private Long unitTypeId;

    @Schema(description = "度量单位类型编码", example = "")
    @Size(max = 512, message = "度量单位类型编码长度不能超过512个字符")
    private String unitTypeCode;

    @Schema(description = "度量单位ID", example = "")
    private Long unitId;

    @Schema(description = "度量单位编码", example = "")
    @Size(max = 512, message = "度量单位编码长度不能超过512个字符")
    private String unitCode;

    @Schema(description = "度量单位名称", example = "")
    @Size(max = 512, message = "度量单位名称长度不能超过512个字符")
    private String unitName;

    @Schema(description = "指标口径", example = "")
    @Size(max = 512, message = "指标口径长度不能超过512个字符")
    private String caliber;

    @Schema(description = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type", example = "")
    @Size(max = 512, message = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type长度不能超过512个字符")
    private String updateType;

    @Schema(description = "变更说明", example = "")
    @Size(max = 512, message = "变更说明长度不能超过512个字符")
    private String updateMsg;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
