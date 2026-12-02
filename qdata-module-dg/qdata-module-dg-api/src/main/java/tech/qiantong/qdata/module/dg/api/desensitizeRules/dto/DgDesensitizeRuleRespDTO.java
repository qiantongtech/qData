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

package tech.qiantong.qdata.module.dg.api.desensitizeRules.dto;

import lombok.*;

/**
 * Desensitization Rule DTO Object DG_DESENSITIZE_RULE
 *
 * @author qdata
 * @date 2026-04-10
 */
@Data
public class DgDesensitizeRuleRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Level Name */
    private String name;

    /** Data Category ID */
    private Long dataCategoryId;

    /** Application Scene; 1: Data Asset 2: Data Query 3: Data Service */
    private String applicationScene;

    /** Mask Type; 1: Underlying Desensitization 2: Display Desensitization */
    private String maskType;

    /** Replace Rule */
    private String replaceRule;

    /** Replace Content */
    private String replaceContent;

    /** Sort Order */
    private Long sortOrder;

    /** Description */
    private String description;

    /** Valid Flag; 0: Invalid, 1: Valid */
    private Boolean validFlag;

    /** Delete Flag; 1: Deleted, 0: Not Deleted */
    private Boolean delFlag;


}
