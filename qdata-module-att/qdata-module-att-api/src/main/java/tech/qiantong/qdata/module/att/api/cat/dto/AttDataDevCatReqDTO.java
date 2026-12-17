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

package tech.qiantong.qdata.module.att.api.cat.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Development Category Management DTO ATT_DATA_DEV_CAT
 *
 * @author qdata
 * @date 2025-03-11
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AttDataDevCatReqDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Category Name */
    private String name;

    /** Parent ID */
    private Long parentId;

    /** Sort Order */
    private Long sortOrder;

    /** Description */
    private String description;

    /** Level Code */
    private String code;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;

    /** project id */
    private Long projectId;

    /**  project code */
    private String projectCode;

}
