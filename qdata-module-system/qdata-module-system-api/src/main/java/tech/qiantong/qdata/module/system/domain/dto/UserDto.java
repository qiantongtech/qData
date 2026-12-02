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

package tech.qiantong.qdata.module.system.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    /**
     * User ID, required
     */
    private String id;
    /**
     * Direct Leader ID
     */
    private String parentId;

    /**
     * User Name, required
     */
    private String name;
    /**
     * User Avatar URL, required
     */
    private String avatarUrl;
    /**
     * Department ID List, optional
     */
    private List<String> deptIdList;
    /**
     * User Status: 0 = Disabled, 1 = Enabled
     */
    private Integer status;
    private String token;

    /**
     * Phone Number
     */
    private String phone;
    /**
     * Department Name
     */
    private String deptName;


}
