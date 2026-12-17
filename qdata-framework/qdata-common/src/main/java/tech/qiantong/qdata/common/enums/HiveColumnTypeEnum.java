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
 * Hive 数据库字段类型枚举（Hive 物理类型 → DM 逻辑类型）。
 *
 * <p>供反向导入（物理表 → 逻辑模型，DaDatasourceServiceImpl#getColumnsList）使用，
 * 与 ClickHouseColumnTypeEnum / DorisColumnTypeEnum 等结构一致。
 *
 * <p>Hive DESCRIBE 返回的类型名称经过 parseDataType() 提取后做映射，
 * DM 无直接对应的类型按"最近承接"：STRING→TEXT、BOOLEAN→TINYINT、
 * BINARY→TEXT。
 */
@Getter
public enum HiveColumnTypeEnum {
    STRING("STRING", DmColumnTypeEnum.TEXT),
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR),
    CHAR("CHAR", DmColumnTypeEnum.CHAR),
    INT("INT", DmColumnTypeEnum.INTEGER),
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),
    SMALLINT("SMALLINT", DmColumnTypeEnum.INTEGER),
    TINYINT("TINYINT", DmColumnTypeEnum.TINYINT),
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),
    NUMERIC("NUMERIC", DmColumnTypeEnum.NUMERIC),
    BOOLEAN("BOOLEAN", DmColumnTypeEnum.TINYINT),
    DATE("DATE", DmColumnTypeEnum.DATE),
    TIMESTAMP("TIMESTAMP", DmColumnTypeEnum.TIMESTAMP),
    DATETIME("DATETIME", DmColumnTypeEnum.DATETIME),
    BINARY("BINARY", DmColumnTypeEnum.TEXT),
    DOUBLE_PRECISION("DOUBLE PRECISION", DmColumnTypeEnum.DOUBLE),
    // Hive 的复杂类型在逻辑模型中按文本承接，保留由读写链路处理其内容。
    ARRAY("ARRAY", DmColumnTypeEnum.TEXT),
    MAP("MAP", DmColumnTypeEnum.TEXT),
    STRUCT("STRUCT", DmColumnTypeEnum.TEXT),
    UNIONTYPE("UNIONTYPE", DmColumnTypeEnum.TEXT),
    TIMESTAMP_WITH_LOCAL_TIME_ZONE("TIMESTAMP WITH LOCAL TIME ZONE", DmColumnTypeEnum.TIMESTAMP),
    TIMESTAMPLOCALTZ("TIMESTAMPLOCALTZ", DmColumnTypeEnum.TIMESTAMP),
    // 逻辑类型未提供间隔类型，使用字符串承接。
    INTERVAL_YEAR_MONTH("INTERVAL_YEAR_MONTH", DmColumnTypeEnum.VARCHAR),
    INTERVAL_DAY_TIME("INTERVAL_DAY_TIME", DmColumnTypeEnum.VARCHAR),
    INTERVAL_YEAR_TO_MONTH("INTERVAL YEAR TO MONTH", DmColumnTypeEnum.VARCHAR),
    INTERVAL_DAY_TO_SECOND("INTERVAL DAY TO SECOND", DmColumnTypeEnum.VARCHAR);

    private final String type;
    private final DmColumnTypeEnum dmType;

    HiveColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    public static String convertToDmType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return type;
        }
        // 去除精度及复杂类型的元素定义，并合并多词类型中的空白。
        String hiveType = type.replaceAll("\\([^)]*\\)", "")
                .replaceAll("<.*>", "").trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        for (HiveColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(hiveType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return hiveType;
    }
}
