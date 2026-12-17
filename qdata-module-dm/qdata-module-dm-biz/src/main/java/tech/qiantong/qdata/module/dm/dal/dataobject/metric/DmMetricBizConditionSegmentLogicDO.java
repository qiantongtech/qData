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

import java.util.Date;
import java.util.Objects;

/**
 * 指标-业务限定-时段逻辑 DO 对象 DM_METRIC_BIZ_CONDITION_SEGMENT_LOGIC
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
@TableName(value = "DM_METRIC_BIZ_CONDITION_SEGMENT_LOGIC")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_METRIC_BIZ_CONDITION_SEGMENT_LOGIC_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmMetricBizConditionSegmentLogicDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 版本号 */
    private Long version;

    /** 业务限定ID */
    private Long bizConditionId;

    /** 计算逻辑;基础业务限定是才有该值 */
    private String computationalLogic;

    /** 开始时间 */
    private Date beginDate;

    /** 结束时间 */
    private Date endDate;

    /** 是否默认;0：否，1：是 */
    private String defaultFlag;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;


    /** 判断局部更新是否改变限定语义，未传入的字段保持原值；不比较中文名称、负责人及审计信息。 */
    public boolean changesDefinition(DmMetricBizConditionSegmentLogicDO patch) {
        return patch.getComputationalLogic() != null && !Objects.equals(getComputationalLogic(), patch.getComputationalLogic())
                || patch.getBeginDate() != null && !Objects.equals(getBeginDate(), patch.getBeginDate())
                || patch.getEndDate() != null && !Objects.equals(getEndDate(), patch.getEndDate())
                || patch.getDefaultFlag() != null && !Objects.equals(getDefaultFlag(), patch.getDefaultFlag());
    }

    /** 比较完整子配置的语义，忽略主键、版本、描述和审计字段。 */
    public boolean hasSameDefinition(DmMetricBizConditionSegmentLogicDO other) {
        return other != null
                && Objects.equals(getComputationalLogic(), other.getComputationalLogic())
                && Objects.equals(getBeginDate(), other.getBeginDate())
                && Objects.equals(getEndDate(), other.getEndDate())
                && Objects.equals(getDefaultFlag(), other.getDefaultFlag())
                && Objects.equals(getValidFlag(), other.getValidFlag());
    }
}
