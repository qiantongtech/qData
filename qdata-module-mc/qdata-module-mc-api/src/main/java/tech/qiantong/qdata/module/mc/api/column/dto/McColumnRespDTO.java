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

package tech.qiantong.qdata.module.mc.api.column.dto;

import lombok.Data;

/**
 * <P>
 * Purpose: metadata field information - log DTO object MC_COLUMN
 * </p>
 *
 * @author: FXB
 * @create: 2026-04-28 14:05
 **/
@Data
public class McColumnRespDTO {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * Field ID
     */
    private Long columnId;

    /**
     * Version
     */
    private Integer version;

    /**
     * Table information ID
     */
    private Long tableId;

    /**
     * Field name
     */
    private String columnName;

    /**
     * Field comment
     */
    private String columnComment;

    /**
     * Field type
     */
    private String columnType;

    /**
     * Data length
     */
    private Integer columnLength;

    /**
     * Data precision
     */
    private Integer columnPrecision;

    /**
     * Data scale
     */
    private Integer columnScale;

    /**
     * Data default value
     */
    private String defaultValue;

    /**
     * Whether it is a primary key; 0: no, 1: yes
     */
    private String pkFlag;

    /**
     * Whether it is a foreign key; 0: no, 1: yes
     */
    private String fkFlag;

    /**
     * Whether it is nullable; 0: no, 1: yes
     */
    private String nullableFlag;
}
