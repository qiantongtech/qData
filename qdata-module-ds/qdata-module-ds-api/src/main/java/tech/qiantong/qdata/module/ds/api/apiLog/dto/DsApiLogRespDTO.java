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

package tech.qiantong.qdata.module.ds.api.apiLog.dto;

import lombok.Data;

import java.util.Date;

/**
 * API service call log DTO DS_API_LOG
 *
 * @author lhs
 * @date 2025-02-12
 */
@Data
public class DsApiLogRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long ID;

    /** Called API service ID */
    private String apiId;

    /** Caller ID */
    private String callerId;

    /** Caller */
    private Long callerBy;

    /** Caller IP */
    private String callerIp;

    /** Called URL */
    private String callerUrl;

    /** Call parameters */
    private String callerParams;

    /** Call start time */
    private Date callerStartDate;

    /** Call end time */
    private Date callerEndDate;

    /** Called record count */
    private Long callerSize;

    /** Call duration in milliseconds */
    private Long callerTime;

    /** Information record */
    private String MSG;

    /** Status */
    private String STATUS;

    /** Whether the record is active */
    private Boolean validFlag;

    /** Deletion flag */
    private Boolean delFlag;


}
