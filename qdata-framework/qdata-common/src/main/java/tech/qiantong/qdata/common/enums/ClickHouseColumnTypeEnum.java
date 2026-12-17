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
 * ClickHouse数据库字段类型枚举（映射到达梦DM类型）
 */
@Getter
public enum ClickHouseColumnTypeEnum {
    // 1. 整数类型（ClickHouse无符号类型映射至对应有符号大类型）
    INT8("INT8", DmColumnTypeEnum.TINYINT),                // ClickHouse 1字节整数 → 达梦TINYINT
    UINT8("UINT8", DmColumnTypeEnum.INTEGER),              // UInt8 的上界超出有符号 TINYINT，使用 INTEGER 承接
    INT16("INT16", DmColumnTypeEnum.INTEGER),              // ClickHouse 2字节整数 → 达梦INTEGER
    UINT16("UINT16", DmColumnTypeEnum.INTEGER),            // ClickHouse 2字节无符号整数 → 达梦INTEGER
    INT32("INT32", DmColumnTypeEnum.INTEGER),              // ClickHouse 4字节整数 → 达梦INTEGER
    UINT32("UINT32", DmColumnTypeEnum.BIGINT),             // ClickHouse 4字节无符号整数 → 达梦BIGINT
    INT64("INT64", DmColumnTypeEnum.BIGINT),               // ClickHouse 8字节整数 → 达梦BIGINT
    UINT64("UINT64", DmColumnTypeEnum.DECIMAL),            // ClickHouse 8字节无符号整数 → 达梦DECIMAL(20)
    INT128("INT128", DmColumnTypeEnum.DECIMAL),            // ClickHouse 16字节整数 → 达梦DECIMAL(38)
    UINT128("UINT128", DmColumnTypeEnum.DECIMAL),          // ClickHouse 16字节无符号整数 → 达梦DECIMAL(38)
    // 2. 浮点/小数类型
    FLOAT32("FLOAT32", DmColumnTypeEnum.FLOAT),            // ClickHouse单精度浮点 → 达梦FLOAT
    FLOAT64("FLOAT64", DmColumnTypeEnum.DOUBLE),           // ClickHouse双精度浮点 → 达梦DOUBLE
    DECIMAL32("DECIMAL32", DmColumnTypeEnum.DECIMAL),      // ClickHouse 32位小数 → 达梦DECIMAL
    DECIMAL64("DECIMAL64", DmColumnTypeEnum.DECIMAL),      // ClickHouse 64位小数 → 达梦DECIMAL
    DECIMAL128("DECIMAL128", DmColumnTypeEnum.DECIMAL),    // ClickHouse 128位小数 → 达梦DECIMAL
    DECIMAL256("DECIMAL256", DmColumnTypeEnum.DECIMAL),    // ClickHouse 256位小数 → 达梦DECIMAL
    // 3. 字符串类型
    STRING("STRING", DmColumnTypeEnum.TEXT),               // 无长度上限的字符串使用 TEXT，避免缩窄为有限长 VARCHAR2
    FIXEDSTRING("FIXEDSTRING", DmColumnTypeEnum.CHAR),     // ClickHouse定长字符串 → 达梦CHAR
    // 4. 日期时间类型
    DATE("DATE", DmColumnTypeEnum.DATE),                   // ClickHouse日期(天级) → 达梦DATE
    DATE32("DATE32", DmColumnTypeEnum.DATE),               // ClickHouse日期(年范围扩展) → 达梦DATE
    DATETIME("DATETIME", DmColumnTypeEnum.TIMESTAMP),      // ClickHouse时间戳(秒级) → 达梦TIMESTAMP
    DATETIME64("DATETIME64", DmColumnTypeEnum.TIMESTAMP),  // ClickHouse时间戳(高精度) → 达梦TIMESTAMP
    // 5. 布尔类型（ClickHouse布尔本质是UInt8）
    BOOL("BOOL", DmColumnTypeEnum.TINYINT),                // ClickHouse布尔 → 达梦TINYINT
    BOOLEAN("BOOLEAN", DmColumnTypeEnum.TINYINT),          // ClickHouse Boolean(别名) → 达梦TINYINT
    // 6. 枚举类型
    ENUM8("ENUM8", DmColumnTypeEnum.VARCHAR2),             // ClickHouse 8位枚举 → 达梦VARCHAR2
    ENUM16("ENUM16", DmColumnTypeEnum.VARCHAR2),           // ClickHouse 16位枚举 → 达梦VARCHAR2
    // 7. 二进制类型
// BINARY("BINARY", DmColumnTypeEnum.VARBINARY),          // ClickHouse二进制 → 达梦VARBINARY
// 8. 数组/复合类型（降级映射为文本）
    ARRAY("ARRAY", DmColumnTypeEnum.TEXT),                 // ClickHouse数组 → 达梦TEXT（JSON格式存储）
    TUPLE("TUPLE", DmColumnTypeEnum.TEXT),                 // ClickHouse元组 → 达梦TEXT（JSON格式存储）
    MAP("MAP", DmColumnTypeEnum.TEXT),                     // ClickHouse键值对 → 达梦TEXT（JSON格式存储）
    // 补齐普通小数、超大整数及常见 SQL 别名；实际可存储精度仍受目标数据库限制。
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),
    INT256("INT256", DmColumnTypeEnum.DECIMAL),
    UINT256("UINT256", DmColumnTypeEnum.DECIMAL),
    TINYINT("TINYINT", DmColumnTypeEnum.TINYINT),
    SMALLINT("SMALLINT", DmColumnTypeEnum.INTEGER),
    INT("INT", DmColumnTypeEnum.INTEGER),
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),
    // ClickHouse 的这些 SQL 字符类型名称均为无界 String 的别名，并非 FixedString。
    CHAR("CHAR", DmColumnTypeEnum.TEXT),
    VARCHAR("VARCHAR", DmColumnTypeEnum.TEXT),
    TEXT("TEXT", DmColumnTypeEnum.TEXT),
    UUID("UUID", DmColumnTypeEnum.VARCHAR2),
    IPV4("IPV4", DmColumnTypeEnum.VARCHAR2),
    IPV6("IPV6", DmColumnTypeEnum.VARCHAR2),
    // 复杂值及聚合状态归为文本，此处不执行其序列化或反序列化。
    JSON("JSON", DmColumnTypeEnum.TEXT),
    OBJECT("OBJECT", DmColumnTypeEnum.TEXT),
    NESTED("NESTED", DmColumnTypeEnum.TEXT),
    AGGREGATEFUNCTION("AGGREGATEFUNCTION", DmColumnTypeEnum.TEXT),
    VARIANT("VARIANT", DmColumnTypeEnum.TEXT),
    DYNAMIC("DYNAMIC", DmColumnTypeEnum.TEXT);

    // ClickHouse类型标识
    private final String type;
    // 对应的达梦类型枚举
    private final DmColumnTypeEnum dmType;

    /**
     * 构造方法
     * @param type ClickHouse字段类型名称
     * @param dmType 映射的达梦类型枚举
     */
    ClickHouseColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    /**
     * 将 ClickHouse 类型转换为达梦类型，先剥离不改变基础类型的包装。
     */
    public static String convertToDmType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return type; // 空值返回原始值（对齐MySQL逻辑）
        }
        String clickHouseType = unwrapType(type).replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        clickHouseType = clickHouseType.replaceAll("\\(.*\\)", "").trim();
        for (ClickHouseColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(clickHouseType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return clickHouseType; // 无匹配返回原始类型（对齐MySQL逻辑）
//        return DmColumnTypeEnum.VARCHAR2.getType(); // 如需默认兜底可启用此行
    }

    /**
     * 逐层剥离 Nullable、LowCardinality 与简单聚合包装，保留真正的字段类型。
     */
    public static String unwrapType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return type;
        }
        String currentType = type.trim();
        int argumentIndex = currentType.indexOf('(');
        while (argumentIndex > 0 && currentType.endsWith(")")) {
            String wrapper = currentType.substring(0, argumentIndex).trim().toUpperCase(Locale.ROOT);
            String arguments = currentType.substring(argumentIndex + 1, currentType.length() - 1).trim();
            if ("NULLABLE".equals(wrapper) || "LOWCARDINALITY".equals(wrapper)) {
                currentType = arguments;
            } else if ("SIMPLEAGGREGATEFUNCTION".equals(wrapper)) {
                // 聚合函数本身也可能带参数，仅以最外层逗号分隔函数和字段类型。
                int depth = 0;
                int separatorIndex = -1;
                for (int index = 0; index < arguments.length(); index++) {
                    char character = arguments.charAt(index);
                    if (character == '(') {
                        depth++;
                    } else if (character == ')') {
                        depth--;
                    } else if (character == ',' && depth == 0) {
                        separatorIndex = index;
                        break;
                    }
                }
                if (separatorIndex < 0) {
                    break;
                }
                currentType = arguments.substring(separatorIndex + 1).trim();
            } else {
                break;
            }
            argumentIndex = currentType.indexOf('(');
        }
        return currentType;
    }
}
