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

package tech.qiantong.qdata.common.database.utils;


import org.apache.commons.collections4.MapUtils;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.MessageUtils;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Data connection tool methods
 */
public class DatabaseUtil {

    private static final Pattern SQL_STRING_LITERAL = Pattern.compile("'(?:[^']|'')*'");
    private static final Pattern SQL_NUMERIC_LITERAL =
            Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");

    private static final Pattern SYNC_IDENTIFIER = Pattern.compile("[\\p{L}\\p{N}_$#-]+");

    /** 整库同步的单段库、模式和表名。路径分隔符由调用方添加，不接收引号、通配符或配置占位符。 */
    public static boolean isSyncIdentifier(String name) {
        return name != null && !name.contains("--") && SYNC_IDENTIFIER.matcher(name).matches();
    }

    public static String unwrapSqlStringLiteral(String value) {
        if (value != null && SQL_STRING_LITERAL.matcher(value).matches()) {
            return value.substring(1, value.length() - 1).replace("''", "'");
        }
        return value;
    }

    public static boolean isSqlNumericLiteral(String value) {
        return value != null && SQL_NUMERIC_LITERAL.matcher(value).matches();
    }

    /**
     * Convert a string to type Long. If the string is empty or cannot be converted, 0L is returned.
     *
     * @param dataLength The string to be converted
     * @return converted Long type value
     */
    public static Long getStringToLong(String dataLength) {
        if (StringUtils.isEmpty(dataLength)) {
            return 0L;
        }
        try {
            return Long.parseLong(dataLength);
        } catch (NumberFormatException e) {
            // If the conversion fails, 0L is returned
            return 0L;
        }
    }

    /**
     * Escape single quotes in strings to avoid errors when splicing SQL
     */
    public static String escapeSingleQuotes(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("'", "''");
    }



    /**
     * If the input string is all lowercase, it will be converted to uppercase and returned; otherwise, the original string will be returned directly.
     *
     * @param input input string
     * @return If it is all lowercase, return all uppercase string; otherwise return the original string
     */
    public static String convertIfLowercase(String input) {
        if (input == null) {
            return null;
        }
        // If the string is the same as its lowercase counterpart, it means all lowercase
        if (input.equals(input.toLowerCase())) {
            return input.toUpperCase();
        }
        return input;
    }


    /**
     * 将 qData 数据源类型转换为 DolphinScheduler 的 DbType 枚举名称。
     *
     * @param dbType 数据源类型，匹配时忽略大小写
     * @return 对应的调度器枚举名称，无对应关系时返回原值
     * @throws IllegalArgumentException 数据源类型为 null 或空字符串
     */
    public static String getNormalizedDbType(String dbType) {
        if (dbType == null || dbType.isEmpty()) {
            throw new IllegalArgumentException(MessageUtils.messageWithFallback(
                    "sys.error.database.type.empty", "Database type cannot be empty"));
        }
        for (DbType type : DbType.values()) {
            if (!type.getDb().equalsIgnoreCase(dbType)) {
                continue;
            }
            switch (type) {
                case ORACLE:
                case ORACLE_12C:
                    return "ORACLE";
                case POSTGRE_SQL:
                    return "POSTGRESQL";
                case SQL_SERVER:
                case SQL_SERVER2008:
                    return "SQLSERVER";
                case DM8:
                    return "DAMENG";
                case KINGBASE8:
                    return "KINGBASE";
                case CLICK_HOUSE:
                    return "CLICKHOUSE";
                case STAR_ROCKS:
                    return "STARROCKS";
                case SAP_HANA:
                    return "HANA";
                case OCEAN_BASE:
                case OCEAN_BASE_ORACLE:
                    // 两种 OceanBase 租户共用调度器类型，由 compatibleMode 区分。
                    return "OCEANBASE";
                case MYSQL:
                case HIVE:
                case DORIS:
                case OSCAR:
                case DB2:
                case ODPS:
                case PRESTO:
                case TIDB:
                    return type.name();
                default:
                    return dbType;
            }
        }
        return dbType;
    }


    /**
     * Create object
     *
     * @param datasource
     * @return
     */
    public static DbQueryProperty buildJobDatasource(Map<String, Object> datasource) {
        String ip = MapUtils.getString(datasource, "ip");
        Long port = MapUtils.getLong(datasource, "port");
        String datasourceConfig = MapUtils.getString(datasource, "datasourceConfig");
        String datasourceType = MapUtils.getString(datasource, "datasourceType");
//
//        JSONObject configJson;
//        try {
//            configJson = JSON.parseObject(datasourceConfig);
//        } catch (Exception e) {
// throw new DataQueryException("db.error.datasource.config.json", "The data source configuration format is wrong and should be legal JSON");
//        }
//        DbQueryProperty dbQueryProperty = new DbQueryProperty(datasourceType, ip,
//                configJson.getString("username"), configJson.getString("password"), port,
//                configJson.getString("dbname"), configJson.getString("sid"));
        DbQueryProperty dbQueryProperty = new DbQueryProperty(datasourceType, ip, port, datasourceConfig);

        return dbQueryProperty;
    }



    public static boolean hasColumn(ResultSet rs, String columnName) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();
        for (int i = 1; i <= count; i++) {
            if (columnName.equalsIgnoreCase(meta.getColumnLabel(i))) {
                return true;
            }
        }
        return false;
    }
}
