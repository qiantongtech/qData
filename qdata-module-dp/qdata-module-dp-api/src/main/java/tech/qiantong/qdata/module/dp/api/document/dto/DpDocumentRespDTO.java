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

package tech.qiantong.qdata.module.dp.api.document.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * Standard Document Registration DTO - DP_DOCUMENT
 *
 * @author qdata
 * @date 2025-08-21
 */
@Data
public class DpDocumentRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Code */
    private String code;

    /** Name */
    private String name;

    /** Category Code */
    private String catCode;
    private String catName;

    /** Document Standard Type */
    private String type;

    /** Document Status */
    private String status;

    /** Issuing Agency, e.g. “Standardization Administration of China” */
    private String issuingAgency;

    /** Version */
    private String version;

    /** Release Date */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date releaseDate;

    /** Implementation Date */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date implementationDate;

    /** Abolition Date */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date abolitionDate;

    /** File URL */

    private String fileUrl;
    private String fileName;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;


    /** Description */
    private String description;


}
