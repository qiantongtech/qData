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
 * 指标-原子指标 创建/修改 Request VO DM_METRIC_ATOMIC
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-原子指标 Response VO")
@Data
public class DmMetricAtomicSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "变更说明")
    @Size(max = 512, message = "变更说明长度不能超过512个字符")
    private String updateMsg;

    @Schema(description = "中文名称", example = "")
    @Size(max = 512, message = "中文名称长度不能超过512个字符")
    private String name;

    @Schema(description = "英文名称", example = "")
    @Size(max = 512, message = "英文名称长度不能超过512个字符")
    private String engName;

    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Schema(description = "所属主题域ID", example = "")
    private Long themeDomainId;

    @Schema(description = "所属主题域层级编码", example = "")
    @Size(max = 512, message = "所属主题域层级编码长度不能超过512个字符")
    private String themeDomainCode;

    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    @Size(max = 512, message = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type长度不能超过512个字符")
    private String entityType;

    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    @Size(max = 512, message = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type长度不能超过512个字符")
    private String objType;

    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    @Size(max = 512, message = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type长度不能超过512个字符")
    private String businessType;

    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    @Size(max = 512, message = "联系电话长度不能超过512个字符")
    private String ownerUserContactNumber;

    @Schema(description = "数据时效;1:天", example = "")
    @Size(max = 512, message = "数据时效;1:天长度不能超过512个字符")
    private String dataTimeliness;

    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Schema(description = "聚合方式;count():计算 count(distinct):去重计数 sum():求和 max():最大值 min():最小值 avg():平均值；字典：dm_metric_atomic_aggregate_fun", example = "")
    @Size(max = 512, message = "聚合方式;count():计算 count(distinct):去重计数 sum():求和 max():最大值 min():最小值 avg():平均值；字典：dm_metric_atomic_aggregate_fun长度不能超过512个字符")
    private String aggregateFun;

    @Schema(description = "计算字段ID", example = "")
    private Long calculateColumnId;

    @Schema(description = "计算字段", example = "")
    @Size(max = 512, message = "计算字段长度不能超过512个字符")
    private String calculateColumn;

    @Schema(description = "指标表达式", example = "")
    @Size(max = 512, message = "指标表达式长度不能超过512个字符")
    private String exoression;

    @Schema(description = "统计时间字段ID", example = "")
    private Long timeColumnId;

    @Schema(description = "统计时间字段", example = "")
    @Size(max = 512, message = "统计时间字段长度不能超过512个字符")
    private String timeColumn;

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

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    @Schema(description = "是否有效;0：无效，1：有效", example = "true")
    private Boolean validFlag;
}
