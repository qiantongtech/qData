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

package tech.qiantong.qdata.module.dp.dal.dataobject.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * Logical Model Column DO - DP_MODEL_COLUMN
 *
 * @author qdata
 * @date 2025-01-21
 */
@Data
@TableName(value = "DP_MODEL_COLUMN")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DP_MODEL_COLUMN_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DpModelColumnDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** Logical model table ID */
    private Long modelId;

    /** English name */
    private String engName;

    /** Chinese name */
    private String cnName;

    /** Data type */
    private String columnType;

    /** Attribute length */
    private Long columnLength;

    /** Decimal length */
    private Long columnScale;

    /** Default value */
    private String defaultValue;

    /** Whether the column is a primary key */
    private String pkFlag;

    /** Whether the column is required */
    private String nullableFlag;

    /** Sort order */
    private Long sortOrder;

    /** Authoritative department */
    private Long authorityDept;

    /** Data element ID */
    private Long dataElemId;

    /** Data element name */
    @TableField(exist = false)
    private String dataElemName;

    /** Whether the record is active */
    private Boolean validFlag;

    /** Deletion flag */
    @TableLogic
    private Boolean delFlag;


}
