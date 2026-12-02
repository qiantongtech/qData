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

package tech.qiantong.qdata.module.mc.service.metadata.dialect;

import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.mc.dal.dataobject.metadata.McDbDO;

import java.util.HashMap;
import java.util.Map;

/**
 * Database Dialect Factory
 * Used to obtain the corresponding dialect implementation based on the database type
 */
public class DatabaseDialectFactory {

    private static final Map<String, DatabaseDialect> dialectMap = new HashMap<>();

    static {
        // Register supported database dialect implementations
        dialectMap.put("mysql", new MySqlDialect());
        dialectMap.put("hive", new HiveDialect());
        dialectMap.put("dm8", new DamengDialect());
        // Other database types are used as pseudo code placeholders.
        dialectMap.put("oracle", new AbstractDialect());
        dialectMap.put("postgresql", new AbstractDialect());
        dialectMap.put("sqlserver", new AbstractDialect());
    }

    /**
     * Get the corresponding dialect implementation based on the database type
     */
    public static DatabaseDialect getDialect(McDbDO mcDbDO) {
        if (mcDbDO == null || StringUtils.isBlank(mcDbDO.getDbType())) {
            return null;
        }
        return dialectMap.get(mcDbDO.getDbType().toLowerCase());
    }

    /**
     * Register a new dialect implementation
     */
    public static void registerDialect(String dbType, DatabaseDialect dialect) {
        if (StringUtils.isNotBlank(dbType) && dialect != null) {
            dialectMap.put(dbType.toLowerCase(), dialect);
        }
    }
}
