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

package tech.qiantong.qdata.module.att.dal.dataobject.schedulerTemp;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * Scheduler Temp DO ATT_SCHEDULER_TEMP
 */
@Data
@TableName(value = "att_scheduler_temp")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AttSchedulerTempDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Name
     */
    private String name;

    /**
     * Cron expression
     */
    private String content;

    /**
     * Owner user ID
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long ownerUserId;

    /**
     * Contact number
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String contactNumber;

    /**
     * Sort order
     */
    private Integer sortOrder;

    /**
     * Description
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String description;

    /**
     * Valid flag
     */
    private Boolean validFlag;

    /**
     * Delete flag
     */
    @TableLogic
    private Boolean delFlag;

    /**
     * Owner name
     */
    @TableField(exist = false)
    private String ownerName;

    /**
     * Creator name
     */
    @TableField(exist = false)
    private String creatorName;

    /**
     * Creator contact number
     */
    @TableField(exist = false)
    private String creatorContact;
}
