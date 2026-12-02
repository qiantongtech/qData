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

package tech.qiantong.qdata.module.dg.api.dataCategory.dto;

import lombok.*;

/**
 * Data Category DTO Object DG_DATA_CATEGORY
 *
 * @author qdata
 * @date 2026-04-07
 */
@Data
public class DgDataCategoryRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Category ID */
    private Long catId;

    /** Category code */
    private String catCode;

    /** Category name */
    private String name;

    /** Category short name */
    private String shortName;

    /** Data level */
    private Long dataLevelId;

    /** Task priority;HIGHEST,HIGH,MEDIUM,LOW,LOWEST */
    private String priority;

    /** Description */
    private String description;

    /** Valid flag;0: invalid, 1: valid */
    private Boolean validFlag;

    /** Delete flag;1: deleted, 0: not deleted */
    private Boolean delFlag;


}
