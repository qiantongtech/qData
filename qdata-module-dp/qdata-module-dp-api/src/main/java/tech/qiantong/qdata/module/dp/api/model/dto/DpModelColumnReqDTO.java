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

package tech.qiantong.qdata.module.dp.api.model.dto;

import lombok.Data;
import tech.qiantong.qdata.common.database.core.DbColumn;

/**
 * Logical Model Column DTO - DP_MODEL_COLUMN
 *
 * @author qdata
 * @date 2025-01-21
 */
@Data
public class DpModelColumnReqDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Logical Model Table ID */
    private Long modelId;

    /** English Name */
    private String engName;

    /** Chinese Name */
    private String cnName;

    /** Data Type */
    private String columnType;

    /** Column Length */
    private Long columnLength;

    /** Decimal Scale */
    private Long columnScale;

    /** Default Value */
    private String defaultValue;

    /** Primary Key Flag */
    private String pkFlag;

    /** Nullable Flag */
    private String nullableFlag;

    /** Sort Order */
    private Long sortOrder;

    /** Authority Department */
    private String authorityDept;

    /** Data Element ID */
    private Long dataElemId;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;

    // Constructor
    public DpModelColumnReqDTO(DbColumn column) {
        if (column != null) {
            this.columnLength = (column.getDataLength() != null) ? Long.valueOf(column.getDataLength()) : null;
            this.engName = column.getColName();
            this.cnName = column.getColComment();
            this.columnType = column.getDataType();
            this.columnScale = (column.getDataScale() != null) ? Long.valueOf(column.getDataScale()) : null;
            this.defaultValue = column.getDataDefault();
            this.pkFlag = column.getColKey() ? "1" : "0";
            this.nullableFlag = column.getNullable() ? "0" : "1";
            this.sortOrder = (column.getColPosition() != null) ? Long.valueOf(column.getColPosition()) : null;
        }
    }
}
