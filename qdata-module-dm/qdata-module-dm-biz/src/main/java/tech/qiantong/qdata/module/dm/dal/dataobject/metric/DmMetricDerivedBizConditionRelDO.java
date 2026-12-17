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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/** 派生指标与业务限定的当前关联，派生指标ID与主表统一为Long。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("DM_METRIC_DERIVED_BIZ_CONDITION_REL")
public class DmMetricDerivedBizConditionRelDO extends BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long version;
    private Long derivedId;
    private Long bizConditionId;
    private Boolean validFlag;
    @TableLogic
    private Boolean delFlag;
    private String description;
}
