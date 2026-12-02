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

package tech.qiantong.qdata.module.ds.dal.dataobject.apiLog;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.time.LocalDateTime;

/**
 * API service call log DO DS_API_LOG
 *
 * @author lhs
 * @date 2025-02-12
 */
@Data
@TableName(value = "DS_API_LOG")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, and H2; optional for databases such as MySQL.
// @KeySequence("DS_API_LOG_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DsApiLogDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Category ID */
    private Long catId;

    /** Category code */
    private String catCode;

    /** Category name */
    @TableField(exist = false)
    private String catName;

    /** Called API service ID */
    private Long apiId;

    @TableField(exist = false)
    private String apiName;

    @TableField(exist = false)
    private String reqMethod;

    /** Caller ID */
    private String callerId;

    /** Caller */
    private String callerBy;

    /** Caller IP */
    private String callerIp;

    /** Called URL */
    private String callerUrl;

    /** Call parameters */
    private String callerParams;

    /** Call start time */
    private LocalDateTime callerStartDate;

    /** Call end time */
    private LocalDateTime callerEndDate;

    /** Called record count */
    private int callerSize;

    /** Call duration in milliseconds */
    private Long callerTime;

    /** Information record */
    private String msg;

    /** Status */
    private Integer status;

    /** Whether the record is active */
    private Boolean validFlag;

    /**
     * Response parameters
     */
    private String fieldParameters;

    /** Deletion flag */
    @TableLogic
    private Boolean delFlag;



}
