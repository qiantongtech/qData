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

package tech.qiantong.qdata.common.enums;

import lombok.Getter;

import java.util.Locale;

/**
 * Phoenix 数据库字段类型枚举（Phoenix 物理类型 → DM 逻辑类型）。
 *
 * <p>供反向导入（物理表 → 逻辑模型，DaDatasourceServiceImpl#getColumnsList）使用。
 *
 * <p>基于 PhoenixDataTypeEnum.fromCode() 返回的类型名称做映射，
 * BOOLEAN→TINYINT、BINARY/VARBINARY→TEXT、TIME→VARCHAR、ARRAY→TEXT。
 */
@Getter
public enum PhoenixColumnTypeEnum {
    TINYINT("TINYINT", DmColumnTypeEnum.TINYINT),
    SMALLINT("SMALLINT", DmColumnTypeEnum.INTEGER),
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),
    BOOLEAN("BOOLEAN", DmColumnTypeEnum.TINYINT),
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR),
    CHAR("CHAR", DmColumnTypeEnum.CHAR),
    BINARY("BINARY", DmColumnTypeEnum.TEXT),
    VARBINARY("VARBINARY", DmColumnTypeEnum.TEXT),
    DATE("DATE", DmColumnTypeEnum.DATE),
    TIME("TIME", DmColumnTypeEnum.VARCHAR),
    TIMESTAMP("TIMESTAMP", DmColumnTypeEnum.TIMESTAMP),
    ARRAY("ARRAY", DmColumnTypeEnum.TEXT),
    INT("INT", DmColumnTypeEnum.INTEGER),
    // Phoenix 的无符号类型沿用对应基础类型的逻辑映射。
    UNSIGNED_TINYINT("UNSIGNED_TINYINT", DmColumnTypeEnum.TINYINT),
    UNSIGNED_SMALLINT("UNSIGNED_SMALLINT", DmColumnTypeEnum.INTEGER),
    UNSIGNED_INT("UNSIGNED_INT", DmColumnTypeEnum.INTEGER),
    UNSIGNED_LONG("UNSIGNED_LONG", DmColumnTypeEnum.BIGINT),
    UNSIGNED_FLOAT("UNSIGNED_FLOAT", DmColumnTypeEnum.FLOAT),
    UNSIGNED_DOUBLE("UNSIGNED_DOUBLE", DmColumnTypeEnum.DOUBLE),
    UNSIGNED_DATE("UNSIGNED_DATE", DmColumnTypeEnum.DATE),
    UNSIGNED_TIME("UNSIGNED_TIME", DmColumnTypeEnum.VARCHAR),
    UNSIGNED_TIMESTAMP("UNSIGNED_TIMESTAMP", DmColumnTypeEnum.TIMESTAMP),
    VARBINARY_ENCODED("VARBINARY_ENCODED", DmColumnTypeEnum.TEXT);

    private final String type;
    private final DmColumnTypeEnum dmType;

    PhoenixColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    public static String convertToDmType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return type;
        }
        String phoenixType = type.replaceAll("\\([^)]*\\)", "")
                .trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        // JDBC 及建表表达式可携带元素类型、数组容量或方括号，统一归为 ARRAY。
        if (phoenixType.matches(".*\\sARRAY(?:\\s*\\[\\s*\\d*\\s*\\])?$")
                || phoenixType.endsWith("[]")) {
            phoenixType = "ARRAY";
        }
        for (PhoenixColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(phoenixType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return phoenixType;
    }
}
