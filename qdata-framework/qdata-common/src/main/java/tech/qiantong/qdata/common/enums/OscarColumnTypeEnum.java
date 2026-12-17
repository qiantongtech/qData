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
 * OSCAR（神舟通用）数据库字段类型枚举（映射到达梦DM类型）
 */
@Getter
public enum OscarColumnTypeEnum {
    // 1. 整数类型
    TINYINT("TINYINT", DmColumnTypeEnum.TINYINT),          // OSCAR微整数 → 达梦TINYINT
    SMALLINT("SMALLINT", DmColumnTypeEnum.INTEGER),        // SMALLINT 的范围超出 TINYINT，使用 INTEGER 避免溢出
    INT("INT", DmColumnTypeEnum.INTEGER),                  // OSCAR整数 → 达梦INTEGER
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),          // OSCAR INTEGER（别名）→ 达梦INTEGER
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),             // OSCAR大整数 → 达梦BIGINT
    // 2. 小数/数值类型
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),          // OSCAR高精度小数 → 达梦DECIMAL
    DEC("DEC", DmColumnTypeEnum.DECIMAL),                  // OSCAR DEC（别名）→ 达梦DECIMAL
    NUMERIC("NUMERIC", DmColumnTypeEnum.NUMERIC),          // OSCAR NUMERIC → 达梦NUMERIC
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),                // OSCAR单精度浮点 → 达梦FLOAT
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),             // OSCAR双精度浮点 → 达梦DOUBLE
    REAL("REAL", DmColumnTypeEnum.FLOAT),                  // OSCAR REAL → 达梦FLOAT
    // 3. 字符类型
    CHAR("CHAR", DmColumnTypeEnum.CHAR),                   // OSCAR定长字符 → 达梦CHAR
    CHARACTER("CHARACTER", DmColumnTypeEnum.CHAR),         // OSCAR CHARACTER（别名）→ 达梦CHAR
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR2),         // OSCAR变长字符 → 达梦VARCHAR2
    VARCHAR2("VARCHAR2", DmColumnTypeEnum.VARCHAR2),       // OSCAR VARCHAR2（兼容）→ 达梦VARCHAR2
    TINYTEXT("TINYTEXT", DmColumnTypeEnum.TEXT),           // OSCAR微文本 → 达梦TEXT
    TEXT("TEXT", DmColumnTypeEnum.TEXT),                   // OSCAR文本 → 达梦TEXT
    MEDIUMTEXT("MEDIUMTEXT", DmColumnTypeEnum.TEXT),       // OSCAR中等文本 → 达梦TEXT
    LONGTEXT("LONGTEXT", DmColumnTypeEnum.TEXT),           // OSCAR长文本 → 达梦TEXT
    CLOB("CLOB", DmColumnTypeEnum.TEXT),                   // OSCAR大文本 → 达梦TEXT
    // 4. 日期时间类型
    DATE("DATE", DmColumnTypeEnum.DATE),                   // OSCAR日期 → 达梦DATE
    TIME("TIME", DmColumnTypeEnum.TIMESTAMP),              // OSCAR时间 → 达梦TIMESTAMP
    TIMESTAMP("TIMESTAMP", DmColumnTypeEnum.TIMESTAMP),    // OSCAR时间戳 → 达梦TIMESTAMP
    DATETIME("DATETIME", DmColumnTypeEnum.DATETIME),       // OSCAR日期时间 → 达梦DATETIME
    // 在枚举内精确区分整数宽度，避免方言层把带数字的整数别名统一降为 INT。
    INT1("INT1", DmColumnTypeEnum.TINYINT),
    INT2("INT2", DmColumnTypeEnum.INTEGER),
    INT4("INT4", DmColumnTypeEnum.INTEGER),
    INT8("INT8", DmColumnTypeEnum.BIGINT),
    DOUBLE_PRECISION("DOUBLE PRECISION", DmColumnTypeEnum.DOUBLE),
    CHARACTER_VARYING("CHARACTER VARYING", DmColumnTypeEnum.VARCHAR2),
    CHAR_VARYING("CHAR VARYING", DmColumnTypeEnum.VARCHAR2),
    NCHAR("NCHAR", DmColumnTypeEnum.CHAR),
    NVARCHAR("NVARCHAR", DmColumnTypeEnum.VARCHAR2),
    NVARCHAR2("NVARCHAR2", DmColumnTypeEnum.VARCHAR2),
    NATIONAL_CHAR("NATIONAL CHAR", DmColumnTypeEnum.CHAR),
    NATIONAL_CHARACTER("NATIONAL CHARACTER", DmColumnTypeEnum.CHAR),
    NATIONAL_CHAR_VARYING("NATIONAL CHAR VARYING", DmColumnTypeEnum.VARCHAR2),
    NATIONAL_CHARACTER_VARYING("NATIONAL CHARACTER VARYING", DmColumnTypeEnum.VARCHAR2),
    NCLOB("NCLOB", DmColumnTypeEnum.TEXT),
    BOOL("BOOL", DmColumnTypeEnum.TINYINT),
    BOOLEAN("BOOLEAN", DmColumnTypeEnum.TINYINT),
    TIMESTAMP_WITH_TIME_ZONE("TIMESTAMP WITH TIME ZONE", DmColumnTypeEnum.TIMESTAMP),
    TIMESTAMP_WITHOUT_TIME_ZONE("TIMESTAMP WITHOUT TIME ZONE", DmColumnTypeEnum.TIMESTAMP),
    // 当前枚举不含二进制逻辑类型，沿用大文本的承接策略。
    BINARY("BINARY", DmColumnTypeEnum.TEXT),
    VARBINARY("VARBINARY", DmColumnTypeEnum.TEXT),
    BLOB("BLOB", DmColumnTypeEnum.TEXT);
//    // 5. 二进制类型
//    BINARY("BINARY", DmColumnTypeEnum.BINARY),             // OSCAR二进制 → 达梦BINARY
//    VARBINARY("VARBINARY", DmColumnTypeEnum.VARBINARY),    // OSCAR变长二进制 → 达梦VARBINARY
//    BLOB("BLOB", DmColumnTypeEnum.BLOB),                   // OSCAR二进制大对象 → 达梦BLOB
//    TINYBLOB("TINYBLOB", DmColumnTypeEnum.BLOB),           // OSCAR微二进制对象 → 达梦BLOB
//    MEDIUMBLOB("MEDIUMBLOB", DmColumnTypeEnum.BLOB),       // OSCAR中等二进制对象 → 达梦BLOB
//    LONGBLOB("LONGBLOB", DmColumnTypeEnum.BLOB);           // OSCAR长二进制对象 → 达梦BLOB

    // OSCAR类型标识
    private final String type;
    // 对应的达梦类型枚举
    private final DmColumnTypeEnum dmType;

    /**
     * 构造方法
     * @param type OSCAR字段类型名称
     * @param dmType 映射的达梦类型枚举
     */
    OscarColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    /**
     * 将OSCAR类型转换为达梦类型（对齐MySQL转换方法逻辑）
     */
    public static String convertToDmType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return type; // 空值返回原始值（对齐MySQL逻辑）
        }
        // 保留长度参数后的时区限定符，并统一多词别名的空白。
        String oscarType = type.replaceAll("\\([^)]*\\)", "")
                .trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        for (OscarColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(oscarType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return oscarType; // 无匹配返回原始类型（对齐MySQL逻辑）
//        return DmColumnTypeEnum.VARCHAR2.getType(); // 如需默认兜底可启用此行
    }
}
