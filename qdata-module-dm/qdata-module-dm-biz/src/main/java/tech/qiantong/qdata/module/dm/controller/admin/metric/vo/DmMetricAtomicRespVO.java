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
import java.util.Date;

/**
 * 指标-原子指标 Response VO 对象 DM_METRIC_ATOMIC
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-原子指标 Response VO")
@Data
public class DmMetricAtomicRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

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

    @Excel(name = "所属主题域ID")
    @Schema(description = "所属主题域ID", example = "")
    private Long themeDomainId;

    @Excel(name = "所属主题域层级编码")
    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Excel(name = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type")
    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Excel(name = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type")
    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Excel(name = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type")
    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Excel(name = "实体ID")
    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Excel(name = "负责人ID")
    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Excel(name = "联系电话")
    @Schema(description = "联系电话", example = "")
    private String ownerUserContactNumber;

    @Excel(name = "数据时效;1:天", readConverterExp = "T=+1")
    @Schema(description = "数据时效;1:天", example = "")
    private String dataTimeliness;

    @Excel(name = "逻辑模型ID", readConverterExp = "来=源逻辑表ID")
    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Excel(name = "聚合方式;count():计算 count(distinct):去重计数 sum():求和 max():最大值 min():最小值 avg():平均值；字典：dm_metric_atomic_aggregate_fun")
    @Schema(description = "聚合方式;count():计算 count(distinct):去重计数 sum():求和 max():最大值 min():最小值 avg():平均值；字典：dm_metric_atomic_aggregate_fun", example = "")
    private String aggregateFun;

    @Excel(name = "计算字段ID")
    @Schema(description = "计算字段ID", example = "")
    private Long calculateColumnId;

    @Excel(name = "计算字段")
    @Schema(description = "计算字段", example = "")
    private String calculateColumn;

    @Excel(name = "指标表达式")
    @Schema(description = "指标表达式", example = "")
    private String exoression;

    @Excel(name = "统计时间字段ID")
    @Schema(description = "统计时间字段ID", example = "")
    private Long timeColumnId;

    @Excel(name = "统计时间字段")
    @Schema(description = "统计时间字段", example = "")
    private String timeColumn;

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

    @Schema(description = "创建人联系方式", example = "")
    private String createUserContactNumber;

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

    @Schema(description = "板块名称")
    private String dataSectionName;

    @Schema(description = "板块图标")
    private String dataSectionIcon;

    @Schema(description = "主题域名称")
    private String themeDomainName;

    @Schema(description = "实体名")
    private String entityName;

    @Schema(description = "实体英文名")
    private String entityEngName;

    @Schema(description = "模型编码", example = "")
    private String modelName;

    @Schema(description = "模型名称", example = "")
    private String modelComment;

    @Schema(description = "表命名规范，自动拼接后的表名", example = "")
    private String tableNameNotation;

    @Schema(description = "关联派生指数数量", example = "")
    private String metricDerivedCount;
}
