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

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;
import java.util.Date;

/**
 * Data Integration Task DO - DPP_ETL_TASK
 *
 * @author qdata
 * @date 2025-02-13
 */
@Data
@TableName(value = "DPP_ETL_TASK")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DPP_ETL_TASK_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DppEtlTaskDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Category ID
     */
    private Long catId;

    /**
     * Category code
     */
    private String catCode;

    @TableField(exist = false)
    private String catName;

    /**
     * Datasource type
     */
    @TableField(exist = false)
    private String datasourceType;

    /**
     * 1: Offline task 2: Real-time task 3: Data development task 4: Job task 5：整库同步
     */
    private String type;

    /**
     * Task name
     */
    private String name;

    /**
     * Task code
     */
    private String code;

    /**
     * ext任务编码
     */
    @TableField(exist = false)
    private String extCode;

    /**
     * Task version
     */
    private Long version;

    /**
     * Project ID
     */
    private Long projectId;

    /**
     * Project code
     */
    private String projectCode;

    /**
     * Person in charge
     */
    private String personCharge;

    /**
     * Person in charge name
     */
    @TableField(exist = false)
    private String personChargeName;

    /**
     * Contact number
     */
    private String contactNumber;


    /**
     * Node location info
     */
    private String locations;

    @Schema(description = "任务的执行策略", example = "")
    private String executionType;

    /**
     * Description
     */
    private String description;

    /**
     * Timeout
     */
    private Long timeout;

    /**
     * Extraction count
     */
    private Long extractionCount;

    /**
     * Write count
     */
    private Long writeCount;

    /**
     * Task status
     * -1:草稿，0:未上线，1:已上线
     */
    private String status;

    /**
     * DolphinScheduler ID
     */
    private Long dsId;

    /**
     * Whether the record is active
     */
    private Boolean validFlag;

    /**
     * Delete flag
     */
    @TableLogic
    private Boolean delFlag;

    /**
     * Cron expression
     */
    @TableField(exist = false)
    private String cronExpression;

    /**
     * Scheduler state
     */
    @TableField(exist = false)
    private String schedulerState;

    /**
     * Last execute time
     */
    @TableField(exist = false)
    private Date lastExecuteTime;

    @TableField(exist = false)
    private String lastExecuteStatus;

    @Schema(description = "草稿任务配置信息", example = "")
    private String draftJson;

    @Schema(description = "执行方式 1:Cron表单式 2:手动执行", example = "")
    private String runMode;

    /** 整库同步任务的输入数据源名称 */
    @TableField(exist = false)
    private String originDb;

    /** 整库同步任务的输出数据源名称 */
    @TableField(exist = false)
    private String targetDb;

    /** 整库同步任务的输入数据源类型 */
    @TableField(exist = false)
    private String originType;

    /** 整库同步任务的输出数据源类型 */
    @TableField(exist = false)
    private String targetType;
}
