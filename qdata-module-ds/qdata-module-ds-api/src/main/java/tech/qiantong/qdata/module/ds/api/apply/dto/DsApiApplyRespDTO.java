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

package tech.qiantong.qdata.module.ds.api.apply.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * API service application DTO DS_API_APPLY
 *
 * @author qdata
 * @date 2025-04-22
 */
@Data
public class DsApiApplyRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    private List<Long> idList;

    /** API id */
    private String apiId;

    /** Applicant */
    private String applyBy;

    /** Applicant mobile number */
    private String applyByPhone;

    /** Applicant department */
    private String applyByDeptName;

    /** Applicant department collection */
    private List<Long> applyByDeptIdList;

    /** Application time */
    private Date applyTime;

    /** Application reason */
    private String applyReason;

    /** Approver */
    private String approverBy;

    /** Approval time */
    private Date approvalTime;

    /** Approval reason */
    private String approvalReason;

    /** Validity period type */
    private String validType;

    /** Validity start time */
    private Date validStartTime;

    /** Validity end time */
    private Date validEndTime;

    /** Process status (0: pending approval, 1: pending approval, 2: approved, 3: rejected, 4: withdrawn, 5: approval error) */
    private String status;

    /** Whether the record is active */
    private Boolean validFlag;

    /** Deletion flag */
    private Boolean delFlag;

    private String apiName;

    private String apiUrl;

    /** Process business instance ID */
    private String processInstanceId;


    private Long creatorId;

    /**
     * Creator
     */
    private String createBy;

    /**
     * Creation time
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;


    /** Region ID */
    private String rpAreaDictId;

    /** Region ID */
    private List<Long> rpAreaDictIdList;

    /** Region ID */
    private String rpAreaDictName;

    private Object dsApi;
}
