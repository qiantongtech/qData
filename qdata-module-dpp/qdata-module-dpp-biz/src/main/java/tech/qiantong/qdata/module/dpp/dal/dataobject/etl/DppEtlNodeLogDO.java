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

package tech.qiantong.qdata.module.dpp.dal.dataobject.etl;

import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * Data Integration Node-Log DO - DPP_ETL_NODE_LOG
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
@TableName(value = "DPP_ETL_NODE_LOG")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DPP_ETL_NODE_LOG_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DppEtlNodeLogDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** Task type; 1: Offline task 2: Real-time task 3: Data development task 4: Job task 5：整库同步 */
    private String taskType;

    /** Node type */
    private String type;

    /** Node name */
    private String name;

    /** Node code */
    private String code;

    /** Node version */
    private Long version;

    /** Project ID */
    private Long projectId;

    /** Project code */
    private String projectCode;

    /** Node parameters */
    private String parameters;

    /** Task priority */
    private String priority;

    /** Fail retry times */
    private Long failRetryTimes;

    /** Fail retry interval (minutes) */
    private Long failRetryInterval;

    /** Timeout */
    private Long timeout;

    /** Delay execution time (minutes) */
    private Long delayTime;

    /** CPU quota */
    private Long cpuQuota;

    /** Max memory */
    private Long memoryMax;

    /** Description */
    private String description;

    /** Component type */
    private String componentType;

    /** DolphinScheduler ID */
    private Long dsId;

    /** Valid flag */
    private Boolean validFlag;

    /** Delete flag */
    @TableLogic
    private Boolean delFlag;


}
