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

package tech.qiantong.qdata.module.dm.api.dm.dto;

import lombok.*;

/**
 * Theme Domain DTO - DM_THEME_DOMAIN
 *
 * @author FXB
 * @date 2026-03-24
 */
@Data
public class DmThemeDomainRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Layer Code */
    private String code;

    /** Name */
    private String name;

    /** English Abbreviation */
    private String engName;

    /** Parent ID */
    private Long parentId;

    /** Owner User ID */
    private Long ownerUserId;

    /** Data Warehouse Layer ID */
    private Long dataLayerId;

    /** Description */
    private String description;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;


}
