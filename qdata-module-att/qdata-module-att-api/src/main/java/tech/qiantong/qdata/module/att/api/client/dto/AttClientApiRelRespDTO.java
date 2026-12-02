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

package tech.qiantong.qdata.module.att.api.client.dto;

import lombok.Data;

import java.util.Date;

/**
 * App-API Service Relation DTO ATT_CLIENT_API_REL
 *
 * @author FXB
 * @date 2025-08-21
 */
@Data
public class AttClientApiRelRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** App ID */
    private Long clientId;

    /** API Service ID */
    private Long apiId;

    /** Permanent Valid Flag */
    private String pvFlag;

    /** Start Time */
    private Date startTime;

    /** End Time */
    private Date endTime;

    /** Authorization Status */
    private String status;

    /** Valid Flag */
    private Boolean validFlag;

    /** Deletion Flag */
    private Boolean delFlag;


}
