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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 指标-派生指标 Response VO 对象 DM_METRIC_DERIVED
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-派生指标 Response VO")
@Data
public class DmMetricDerivedRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "数据板块名称")
    private String dataSectionName;

    @Schema(description = "主题域名称")
    private String themeDomainName;

    @Schema(description = "DWS汇总表英文名，来源tableNameNotation")
    private String summaryTableName;

    @Schema(description = "DWS汇总表中文说明")
    private String summaryTableComment;

    @Schema(description = "原子指标中文名")
    private String atomicName;

    @Schema(description = "原子指标英文名")
    private String atomicEngName;

    @Schema(description = "业务限定名称")
    private String bizConditionName;

    @Schema(description = "业务限定标签")
    private List<String> conditions = new ArrayList<>();

    @Schema(description = "统计周期字典标签")
    private String statisticsPeriod;

    @Schema(description = "DWS统计粒度实体ID集合")
    private List<Long> statisticsEntityIds = new ArrayList<>();

    @Schema(description = "统计粒度名称标签")
    private List<String> grains = new ArrayList<>();

    @Schema(description = "创建人联系方式")
    private String createUserContactNumber;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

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

    @Schema(description = "业务限定ID集合")
    private List<Long> bizConditionIds = new ArrayList<>();

    @Excel(name = "业务限定ID集合（逗号分隔）")
    @Schema(description = "导入导出使用的业务限定ID集合，以英文逗号分隔")
    private String bizConditionIdsText;

    @Excel(name = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：暂时不设计")
    @Schema(description = "统计周期;1:周初截止当日 2:季度初截止当日 3:月初截止当日 4:自然年至当日 5:历史截止当日 6:最近7天 7:最近1天 8:最近30天 9:最近90天;字典：暂时不设计", example = "")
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
