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

package tech.qiantong.qdata.module.dpp.dal.dataobject.instance;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * 任务实例统计 DO 对象 DPP_TASK_INSTANCE_STAT
 *
 * @author qdata
 * @date 2026-08-24
 */
@Data
@TableName(value = "DPP_TASK_INSTANCE_STAT")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DPP_TASK_INSTANCE_STAT_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DppTaskInstanceStatDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 项目id */
    private String projectId;

    /** 项目名称 */
    private String projectName;

    /** 任务id */
    private String taskId;

    /** 任务名称 */
    private String taskName;

    /** 任务类型，详见 DppTaskTypeEnum */
    private String taskType;

    /** 实例id */
    private String instanceId;

    /** 执行开始时间 */
    private Date startTime;

    /** 执行结束时间 */
    private Date endTime;

    /** 执行耗时 */
    private Long duration;

    /** 执行引擎，详见 DppTaskExecuteEngineEnum */
    private String executeEngine;

    /** 调度器，详见 DppTaskSchedulerEnum */
    private String scheduler;

    /** 触发方式，详见 DppTaskTriggerTypeEnum */
    private String triggerType;

    /** 抽取量 */
    private Long readCount;

    /** 写入量 */
    private Long writeCount;

    /** 执行人id */
    private String executorId;

    /** 执行人名称 */
    private String executorName;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
