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
 * DB2数据库字段类型枚举（映射到达梦DM类型）
 */
@Getter
public enum Db2ColumnTypeEnum {
    // 1. 整数类型
    SMALLINT("SMALLINT", DmColumnTypeEnum.INTEGER),          // SMALLINT 的范围超出 TINYINT，使用 INTEGER 避免溢出
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),            // DB2整数 → 达梦INTEGER
    INT("INT", DmColumnTypeEnum.INTEGER),                    // DB2 INT（别名）→ 达梦INTEGER
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),               // DB2大整数 → 达梦BIGINT
    // 2. 小数/数值类型
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),            // DB2高精度小数 → 达梦DECIMAL
    DEC("DEC", DmColumnTypeEnum.DECIMAL),                    // DB2 DEC（别名）→ 达梦DECIMAL
    NUMERIC("NUMERIC", DmColumnTypeEnum.NUMERIC),            // DB2 NUMERIC → 达梦NUMERIC
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),                  // DB2单精度浮点 → 达梦FLOAT
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),               // DB2双精度浮点 → 达梦DOUBLE
    REAL("REAL", DmColumnTypeEnum.FLOAT),                    // DB2 REAL → 达梦FLOAT
    DOUBLE_PRECISION("DOUBLE PRECISION", DmColumnTypeEnum.DOUBLE), // DB2双精度 → 达梦DOUBLE
    // 3. 字符类型
    CHAR("CHAR", DmColumnTypeEnum.CHAR),                     // DB2定长字符 → 达梦CHAR
    CHARACTER("CHARACTER", DmColumnTypeEnum.CHAR),           // DB2 CHARACTER（别名）→ 达梦CHAR
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR2),           // DB2变长字符 → 达梦VARCHAR2
    VARCHAR2("VARCHAR2", DmColumnTypeEnum.VARCHAR2),         // DB2 VARCHAR2（兼容）→ 达梦VARCHAR2
    CLOB("CLOB", DmColumnTypeEnum.TEXT),                     // DB2大文本 → 达梦TEXT
    // 4. 日期时间类型
    DATE("DATE", DmColumnTypeEnum.DATE),                     // DB2日期 → 达梦DATE
    TIME("TIME", DmColumnTypeEnum.TIMESTAMP),                // DB2时间 → 达梦TIMESTAMP
    TIMESTAMP("TIMESTAMP", DmColumnTypeEnum.TIMESTAMP),      // DB2时间戳 → 达梦TIMESTAMP
    // 标准字符别名与双字节字符类型分别沿用 CHAR、VARCHAR 及大文本映射。
    CHARACTER_VARYING("CHARACTER VARYING", DmColumnTypeEnum.VARCHAR2),
    CHAR_VARYING("CHAR VARYING", DmColumnTypeEnum.VARCHAR2),
    GRAPHIC("GRAPHIC", DmColumnTypeEnum.CHAR),
    VARGRAPHIC("VARGRAPHIC", DmColumnTypeEnum.VARCHAR2),
    LONG_VARCHAR("LONG VARCHAR", DmColumnTypeEnum.TEXT),
    LONG_VARGRAPHIC("LONG VARGRAPHIC", DmColumnTypeEnum.TEXT),
    DBCLOB("DBCLOB", DmColumnTypeEnum.TEXT),
    CHARACTER_LARGE_OBJECT("CHARACTER LARGE OBJECT", DmColumnTypeEnum.TEXT),
    CHAR_LARGE_OBJECT("CHAR LARGE OBJECT", DmColumnTypeEnum.TEXT),
    DECFLOAT("DECFLOAT", DmColumnTypeEnum.DECIMAL),
    BOOLEAN("BOOLEAN", DmColumnTypeEnum.TINYINT),
    TIMESTAMP_WITH_TIME_ZONE("TIMESTAMP WITH TIME ZONE", DmColumnTypeEnum.TIMESTAMP),
    TIMESTAMP_WITHOUT_TIME_ZONE("TIMESTAMP WITHOUT TIME ZONE", DmColumnTypeEnum.TIMESTAMP),
    // 当前逻辑类型枚举没有二进制类型，按现有模型约定降级为文本，不代表二进制编码转换。
    BINARY("BINARY", DmColumnTypeEnum.TEXT),
    VARBINARY("VARBINARY", DmColumnTypeEnum.TEXT),
    BLOB("BLOB", DmColumnTypeEnum.TEXT),
    BINARY_LARGE_OBJECT("BINARY LARGE OBJECT", DmColumnTypeEnum.TEXT),
    CHAR_FOR_BIT_DATA("CHAR FOR BIT DATA", DmColumnTypeEnum.TEXT),
    CHARACTER_FOR_BIT_DATA("CHARACTER FOR BIT DATA", DmColumnTypeEnum.TEXT),
    VARCHAR_FOR_BIT_DATA("VARCHAR FOR BIT DATA", DmColumnTypeEnum.TEXT),
    CHARACTER_VARYING_FOR_BIT_DATA("CHARACTER VARYING FOR BIT DATA", DmColumnTypeEnum.TEXT),
    LONG_VARCHAR_FOR_BIT_DATA("LONG VARCHAR FOR BIT DATA", DmColumnTypeEnum.TEXT),
    XML("XML", DmColumnTypeEnum.TEXT);
//    // 5. 二进制类型（可选，按需扩展）
//    BLOB("BLOB", DmColumnTypeEnum.BLOB),                     // DB2二进制大对象 → 达梦BLOB
//    BINARY("BINARY", DmColumnTypeEnum.BINARY),               // DB2二进制 → 达梦BINARY
//    VARBINARY("VARBINARY", DmColumnTypeEnum.VARBINARY);      // DB2变长二进制 → 达梦VARBINARY

    // DB2类型标识
    private final String type;
    // 对应的达梦类型枚举
    private final DmColumnTypeEnum dmType;

    /**
     * 构造方法
     * @param type DB2字段类型名称
     * @param dmType 映射的达梦类型枚举
     */
    Db2ColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    /**
     * 将DB2类型转换为达梦类型
     * @param type DB2字段类型字符串（支持带长度/精度，如VARCHAR(50)、DECIMAL(10,2)）
     * @return 达梦DM对应的类型字符串
     */
    public static String convertToDmType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return DmColumnTypeEnum.VARCHAR2.getType(); // 空值默认返回VARCHAR2
        }
        // 去除长度及精度但保留时区、FOR BIT DATA 等限定符，统一多词类型的空白。
        String db2Type = type.replaceAll("\\([^)]*\\)", "")
                .trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        // 兼容DOUBLE PRECISION（处理可能的空格缺失，如DOUBLEPRECISION）
        db2Type = db2Type.replaceAll("DOUBLEPRECISION", "DOUBLE PRECISION");
        // 2. 遍历枚举匹配DB2类型
        for (Db2ColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(db2Type)) {
                return typeEnum.getDmType().getType();
            }
        }
        // 3. 无匹配时默认返回达梦VARCHAR2（可根据业务调整）
        return DmColumnTypeEnum.VARCHAR2.getType();
    }
}
