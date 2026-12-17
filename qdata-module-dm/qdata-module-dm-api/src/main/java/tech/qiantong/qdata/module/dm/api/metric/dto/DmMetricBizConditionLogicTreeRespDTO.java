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

package tech.qiantong.qdata.module.dm.api.metric.dto;

import lombok.Data;

/**
 * 指标-业务限定-计算逻辑-组合计算 DTO 对象 DM_METRIC_BIZ_CONDITION_LOGIC_TREE
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
public class DmMetricBizConditionLogicTreeRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 版本号 */
    private Long version;

    /** 父ID */
    private Long parentId;

    /** 业务限定ID */
    private Long bizConditionId;

    /** 时段逻辑ID;该值如果为空时则是基础业务限定下的，如果非空则是组合业务限定的 */
    private Long segmentLogicId;

    /** 类型;1：规则 2:关系 */
    private String type;

    /** 关系;AND:满足全部；OR:满足任一；EXPRESSION：表达式（关系） */
    private String relation;

    /** 运算符;不符合时为not */
    private String operator;

    /** 基础限定ID */
    private Long baseBizConditionId;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
