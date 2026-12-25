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
import tech.qiantong.qdata.common.database.utils.MD5Util;
import java.util.Locale;

/**
 * NPC Jincang database field type enumeration
 */
@Getter
public enum KingbaseColumnTypeEnum {
    // 兼容金仓返回的布尔类型别名。
    BOOL("BOOL", DmColumnTypeEnum.VARCHAR),

    TINYINT("TINYINT", DmColumnTypeEnum.TINYINT),
    SMALLINT("SMALLINT", DmColumnTypeEnum.TINYINT),
    INTEGER("INTEGER", DmColumnTypeEnum.INTEGER),
    INT("INT", DmColumnTypeEnum.INTEGER),
    BIGINT("BIGINT", DmColumnTypeEnum.BIGINT),
    DECIMAL("DECIMAL", DmColumnTypeEnum.DECIMAL),
    NUMERIC("NUMERIC", DmColumnTypeEnum.NUMERIC),
    FLOAT("FLOAT", DmColumnTypeEnum.FLOAT),
    DOUBLE("DOUBLE", DmColumnTypeEnum.DOUBLE),
    NUMBER("NUMBER", DmColumnTypeEnum.NUMBER),
    CHAR("CHAR", DmColumnTypeEnum.CHAR),
    VARCHAR("VARCHAR", DmColumnTypeEnum.VARCHAR),
    VARCHAR2("VARCHAR2", DmColumnTypeEnum.VARCHAR2),
    TEXT("TEXT", DmColumnTypeEnum.TEXT),
    CLOB("CLOB", DmColumnTypeEnum.TEXT),
    DATE("DATE", DmColumnTypeEnum.DATE),
    TIMESTAMP("TIMESTAMP", DmColumnTypeEnum.TIMESTAMP),
    DATETIME("DATETIME", DmColumnTypeEnum.DATETIME);

    private final String type;
    private final DmColumnTypeEnum dmType;

    KingbaseColumnTypeEnum(String type, DmColumnTypeEnum dmType) {
        this.type = type;
        this.dmType = dmType;
    }

    /**
     * Convert Renmin University Jincang type to Dameng type
     */
    public static String convertToDmType(String type) {
        String kingbaseType = MD5Util.convertIfLowercase(type);
        kingbaseType = kingbaseType.replaceAll("\\(.*\\)", "").trim().toUpperCase(Locale.ROOT);
        for (KingbaseColumnTypeEnum typeEnum : values()) {
            if (typeEnum.getType().equals(kingbaseType)) {
                return typeEnum.getDmType().getType();
            }
        }
        return kingbaseType;
// return DmColumnTypeEnum.VARCHAR.getType(); // Convert to VARCHAR by default
    }
}
