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

package tech.qiantong.qdata.module.dm.dal.dataobject.metric;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.Objects;

/**
 * 指标-业务限定-计算逻辑-组合计算 DO 对象 DM_METRIC_BIZ_CONDITION_LOGIC_TREE
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
@TableName(value = "DM_METRIC_BIZ_CONDITION_LOGIC_TREE")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_METRIC_BIZ_CONDITION_LOGIC_TREE_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmMetricBizConditionLogicTreeDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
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
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;


    /** 判断局部更新是否改变限定语义，未传入的字段保持原值；不比较中文名称、负责人及审计信息。 */
    public boolean changesDefinition(DmMetricBizConditionLogicTreeDO patch) {
        return patch.getParentId() != null && !Objects.equals(getParentId(), patch.getParentId())
                || patch.getSegmentLogicId() != null && !Objects.equals(getSegmentLogicId(), patch.getSegmentLogicId())
                || patch.getType() != null && !Objects.equals(getType(), patch.getType())
                || patch.getRelation() != null && !Objects.equals(getRelation(), patch.getRelation())
                || patch.getOperator() != null && !Objects.equals(getOperator(), patch.getOperator())
                || patch.getBaseBizConditionId() != null && !Objects.equals(getBaseBizConditionId(), patch.getBaseBizConditionId());
    }

    /** 比较完整子配置的语义，忽略主键、版本、描述和审计字段。 */
    public boolean hasSameDefinition(DmMetricBizConditionLogicTreeDO other) {
        return other != null
                && Objects.equals(getParentId(), other.getParentId())
                && Objects.equals(getSegmentLogicId(), other.getSegmentLogicId())
                && Objects.equals(getType(), other.getType())
                && Objects.equals(getRelation(), other.getRelation())
                && Objects.equals(getOperator(), other.getOperator())
                && Objects.equals(getBaseBizConditionId(), other.getBaseBizConditionId())
                && Objects.equals(getValidFlag(), other.getValidFlag());
    }
}
