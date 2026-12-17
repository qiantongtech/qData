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

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;

/**
 * 指标-派生指标-日志 Response VO 对象 DM_METRIC_DERIVED_LOG
 *
 * @author liuhaoyu
 * @date 2026-10-19
 */
@Schema(description = "指标-派生指标-日志 Response VO")
@Data
public class DmMetricDerivedLogRespVO implements Serializable {

    @Schema(description = "版本操作人联系电话")
    private String contactNumber;

    @Schema(description = "版本比对详情，业务限定来自该版本关系日志，关联名称按当前数据回填")
    private JSONObject snapshot;

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "派生指标ID")
    @Schema(description = "派生指标ID", example = "")
    private Long derivedId;

    @Excel(name = "版本号")
    @Schema(description = "版本号", example = "")
    private Long version;

    @Excel(name = "中文名称")
    @Schema(description = "中文名称", example = "")
    private String name;

    @Excel(name = "英文名称")
    @Schema(description = "英文名称", example = "")
    private String engName;

    @Excel(name = "数据板块ID")
    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Excel(name = "所属主题域id")
    @Schema(description = "所属主题域id", example = "")
    private Long themeDomainId;

    @Excel(name = "所属主题域层级编码")
    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Excel(name = "逻辑模型ID", readConverterExp = "汇=总逻辑表ID")
    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Excel(name = "数据时效", readConverterExp = "统=计时效")
    @Schema(description = "数据时效", example = "")
    private String dataTimeliness;

    @Excel(name = "负责人ID")
    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Excel(name = "联系电话")
    @Schema(description = "联系电话", example = "")
    private String ownerUserContactNumber;

    @Excel(name = "原子指标ID")
    @Schema(description = "原子指标ID", example = "")
    private Long atomicId;

    @Excel(name = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：dm_metric_derived_statistic_period")
    @Schema(description = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：dm_metric_derived_statistic_period", example = "")
    private String statisticPeriod;

    @Excel(name = "数据类型")
    @Schema(description = "数据类型", example = "")
    private String dataType;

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

    @Excel(name = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type")
    @Schema(description = "变更类型;1:初次新增 2:手动修改；字典：dm_update_type", example = "")
    private String updateType;

    @Excel(name = "变更说明")
    @Schema(description = "变更说明", example = "")
    private String updateMsg;

    @Excel(name = "是否有效;0：无效，1：有效")
    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志;1：已删除，0：未删除")
    @Schema(description = "删除标志;1：已删除，0：未删除", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

}
