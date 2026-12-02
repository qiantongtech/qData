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

package tech.qiantong.qdata.module.da.utils;

import lombok.Getter;
import tech.qiantong.qdata.common.database.core.DbColumn;

/**
 * <P>
 * Purpose: Generate temporary table columns (non-relational database)
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-25 10:04
 **/
public class ToTableColumnsUtils {

    public enum Type {
        EXCEL(1),
        KAFKA(2);

        @Getter
        private Integer type;

        Type(Integer type) {
            this.type = type;
        }
    }


    /**
     * excel
     *
     * @param columnType
     * @param dbColumn
     */
    public static void excel(String columnType, DbColumn dbColumn) {
        switch (columnType) {
            case "long":
                dbColumn.setDataType("BIGINT");
                break;
            case "boolean":
                dbColumn.setDataType("VARCHAR2");
                dbColumn.setDataLength("1");
                break;
            case "double":
                dbColumn.setDataType("DECIMAL");
                dbColumn.setDataPrecision("20");
                dbColumn.setDataScale("10");
                break;
            case "string":
                dbColumn.setDataType("VARCHAR2");
                dbColumn.setDataLength("1000");
                break;
            case "date":
                dbColumn.setDataType("DATETIME");
                break;
        }
    }

    /**
     * kafka
     *
     * @param columnType
     * @param dbColumn
     */
    public static void kafka(String columnType, DbColumn dbColumn) {
        switch (columnType) {
            case "LONG":
                dbColumn.setDataType("BIGINT");
                break;
            case "BOOL":
                dbColumn.setDataType("VARCHAR2");
                dbColumn.setDataLength("10");
                break;
            case "DOUBLE":
                dbColumn.setDataType("DECIMAL");
                dbColumn.setDataPrecision("20");
                dbColumn.setDataScale("10");
                break;
            case "STRING":
                dbColumn.setDataType("VARCHAR2");
                dbColumn.setDataLength("1000");
                break;
            case "DATE":
                dbColumn.setDataType("DATETIME");
                break;
        }
    }
}
