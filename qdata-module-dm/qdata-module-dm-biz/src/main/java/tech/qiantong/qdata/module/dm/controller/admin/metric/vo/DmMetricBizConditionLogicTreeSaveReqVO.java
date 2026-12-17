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
 * 指标-业务限定-计算逻辑-组合计算 创建/修改 Request VO DM_METRIC_BIZ_CONDITION_LOGIC_TREE
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-业务限定-计算逻辑-组合计算 Response VO")
@Data
public class DmMetricBizConditionLogicTreeSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "父ID", example = "")
    private Long parentId;

    @Schema(description = "业务限定ID", example = "")
    private Long bizConditionId;

    @Schema(description = "时段逻辑ID;该值如果为空时则是基础业务限定下的，如果非空则是组合业务限定的", example = "")
    private Long segmentLogicId;

    @Schema(description = "类型;1：规则 2:关系", example = "")
    @Size(max = 512, message = "类型;1：规则 2:关系长度不能超过512个字符")
    private String type;

    @Schema(description = "关系;AND:满足全部；OR:满足任一；EXPRESSION：表达式", example = "")
    @Size(max = 512, message = "关系;AND:满足全部；OR:满足任一；EXPRESSION：表达式长度不能超过512个字符")
    private String relation;

    @Schema(description = "运算符;不符合时为not", example = "")
    @Size(max = 512, message = "运算符;不符合时为not长度不能超过512个字符")
    private String operator;

    @Schema(description = "基础限定ID", example = "")
    private Long baseBizConditionId;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
