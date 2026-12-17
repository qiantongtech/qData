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
 * Doris 数据库字段类型枚举（物理类型 → DM 逻辑类型）。
 *
 * <p>供反向导入（物理表 → 逻辑模型，DaDatasourceServiceImpl#getColumnsList）使用。
 *
 * <p>DM 无直接对应的类型按"最近承接"：BOOLEAN→TINYINT、SMALLINT→INTEGER、
 * LARGEINT→DECIMAL、JSON→TEXT。
 */
@Getter
public enum DorisColumnTypeEnum {
    BOOLEAN("BOOLEAN", DmColumnTypeEnum.TINYINT),
    TINYINT("TINYINT", DmColumnTypeEnum.TINYINT),
    SMALLINT("SMALLINT", DmColumnTypeEnum.INTEGER),
    INT("INT", DmColumnTypeEnum.INTEGER),
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),
    LARGEINT("LARGEINT", DmColumnTypeEnum.DECIMAL),
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),
    DATE("DATE", DmColumnTypeEnum.DATE),
    DATEV2("DATEV2", DmColumnTypeEnum.DATE),
    DATETIME("DATETIME", DmColumnTypeEnum.DATETIME),
    DATETIMEV2("DATETIMEV2", DmColumnTypeEnum.DATETIME),
    CHAR("CHAR", DmColumnTypeEnum.CHAR),
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR),
    STRING("STRING", DmColumnTypeEnum.TEXT),
    JSON("JSON", DmColumnTypeEnum.TEXT),
    // 兼容元数据中的数值版本名与布尔别名。
    BOOL("BOOL", DmColumnTypeEnum.TINYINT),
    DECIMALV2("DECIMALV2", DmColumnTypeEnum.DECIMAL),
    DECIMALV3("DECIMALV3", DmColumnTypeEnum.DECIMAL),
    DECIMAL32("DECIMAL32", DmColumnTypeEnum.DECIMAL),
    DECIMAL64("DECIMAL64", DmColumnTypeEnum.DECIMAL),
    DECIMAL128("DECIMAL128", DmColumnTypeEnum.DECIMAL),
    DECIMAL256("DECIMAL256", DmColumnTypeEnum.DECIMAL),
    NUMERIC("NUMERIC", DmColumnTypeEnum.DECIMAL),
    TIME("TIME", DmColumnTypeEnum.VARCHAR),
    TIMEV2("TIMEV2", DmColumnTypeEnum.VARCHAR),
    IPV4("IPV4", DmColumnTypeEnum.VARCHAR),
    IPV6("IPV6", DmColumnTypeEnum.VARCHAR),
    // 复杂值及聚合状态只归类为文本，实际值的序列化由数据读写链路负责。
    JSONB("JSONB", DmColumnTypeEnum.TEXT),
    VARIANT("VARIANT", DmColumnTypeEnum.TEXT),
    ARRAY("ARRAY", DmColumnTypeEnum.TEXT),
    MAP("MAP", DmColumnTypeEnum.TEXT),
    STRUCT("STRUCT", DmColumnTypeEnum.TEXT),
    BITMAP("BITMAP", DmColumnTypeEnum.TEXT),
    HLL("HLL", DmColumnTypeEnum.TEXT),
    QUANTILE_STATE("QUANTILE_STATE", DmColumnTypeEnum.TEXT);

    private final String type;
    private final DmColumnTypeEnum dmType;

    DorisColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    public static String convertToDmType(String type) {
        if (type == null || type.trim().isEmpty()) {
            return type;
        }
        // 尖括号内是复杂类型的元素定义，仅使用最外层类型参与映射。
        String dorisType = type.replaceAll("\\([^)]*\\)", "")
                .replaceAll("<.*>", "").trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        for (DorisColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(dorisType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return dorisType;
    }
}
