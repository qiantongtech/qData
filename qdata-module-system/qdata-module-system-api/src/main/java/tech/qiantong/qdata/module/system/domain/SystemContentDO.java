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

package tech.qiantong.qdata.module.system.domain;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * System configuration DO object system_content
 *
 * @author qdata
 * @date 2024-12-31
 */
@Data
@TableName(value = "system_content")
// Auto-increment for Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Not needed for MySQL, etc.
// @KeySequence("system_content_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SystemContentDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** System name */
    private String sysName;

    /** logo */
    private String loginLogo;

    private String logo;

    /** Carousel images */
    private String carouselImage;

    /** Contact number */
    private String contactNumber;

    /** Email address */
    private String email;

    /** Copyright holder */
    private String copyright;

    /** Record number (ICP filing) */
    private String recordNumber;

    /** Deletion flag */
    @TableLogic
    private Boolean delFlag;

    /** Status */
    private Integer status;

    /** Remarks */
    private String remark;


}
