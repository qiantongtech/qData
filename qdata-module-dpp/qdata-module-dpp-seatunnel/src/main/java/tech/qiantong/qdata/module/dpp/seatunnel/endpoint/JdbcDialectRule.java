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

package tech.qiantong.qdata.module.dpp.seatunnel.endpoint;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * JDBC 方言的标识符引用与库表路径写法。
 *
 * <p>引用符号依据 v3.0.0 各方言 quoteIdentifier() 实现（connector-jdbc/.../internal/dialect）：
 * MysqlDialect、OceanBaseMysqlDialect 使用反引号，SqlServerDialect 使用方括号，
 * PostgresDialect、OracleDialect、DB2Dialect、DmdbDialect、KingbaseDialect 等使用双引号。
 * table_path 写法依据 docs/en/connectors/source/Jdbc.md 的示例：MySQL {@code db.table}，
 * PostgreSQL 与 SQL Server {@code db.schema.table}，Oracle 与 IRIS {@code schema.table}；
 * 文档未给出写法的方言只生成 query，不推测 table_path。
 */
public enum JdbcDialectRule {

    MYSQL("`", "`", PathStyle.DATABASE_TABLE, "jdbc:mysql:", "jdbc:mariadb:", "jdbc:oceanbase:"),
    POSTGRES("\"", "\"", PathStyle.DATABASE_SCHEMA_TABLE, "jdbc:postgresql:"),
    SQLSERVER("[", "]", PathStyle.DATABASE_SCHEMA_TABLE, "jdbc:sqlserver:"),
    ORACLE("\"", "\"", PathStyle.SCHEMA_TABLE, "jdbc:oracle:", "jdbc:iris:"),
    SCHEMA_QUOTED("\"", "\"", PathStyle.QUERY_SCHEMA_TABLE,
            "jdbc:db2:", "jdbc:dm:", "jdbc:kingbase8:", "jdbc:pivotal:greenplum:", "jdbc:opengauss:",
            "jdbc:highgo:", "jdbc:redshift:", "jdbc:vertica:", "jdbc:sap:", "jdbc:xugu:", "jdbc:yasdb:",
            "jdbc:duckdb:"),
    BACKTICK_DATABASE("`", "`", PathStyle.QUERY_DATABASE_TABLE, "jdbc:hive2:", "jdbc:clickhouse:", "jdbc:sqlite:"),
    UNQUOTED("", "", PathStyle.QUERY_DATABASE_TABLE, "jdbc:phoenix:", "jdbc:snowflake:", "jdbc:teradata:",
            "jdbc:presto:", "jdbc:trino:", "jdbc:gbase:", "jdbc:ots:");

    /**
     * 库表路径写法。
     */
    public enum PathStyle {
        /** 官方 table_path 为 database.table。 */
        DATABASE_TABLE,
        /** 官方 table_path 为 database.schema.table。 */
        DATABASE_SCHEMA_TABLE,
        /** 官方 table_path 为 schema.table。 */
        SCHEMA_TABLE,
        /** 文档无 table_path 约定，按 schema.table 生成 query。 */
        QUERY_SCHEMA_TABLE,
        /** 文档无 table_path 约定，按 database.table 生成 query。 */
        QUERY_DATABASE_TABLE
    }

    private static final Pattern SIMPLE_IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_$]*");

    private final String open;
    private final String close;
    private final PathStyle pathStyle;
    private final List<String> prefixes;

    JdbcDialectRule(String open, String close, PathStyle pathStyle, String... prefixes) {
        this.open = open;
        this.close = close;
        this.pathStyle = pathStyle;
        this.prefixes = Arrays.asList(prefixes);
    }

    public PathStyle getPathStyle() {
        return pathStyle;
    }

    /**
     * 是否有官方 table_path 写法。
     */
    public boolean supportsTablePath() {
        return pathStyle == PathStyle.DATABASE_TABLE || pathStyle == PathStyle.DATABASE_SCHEMA_TABLE
                || pathStyle == PathStyle.SCHEMA_TABLE;
    }

    /**
     * 表名是否需要包含 schema（schema.table）。
     */
    public boolean requiresSchema() {
        return pathStyle == PathStyle.DATABASE_SCHEMA_TABLE || pathStyle == PathStyle.SCHEMA_TABLE
                || pathStyle == PathStyle.QUERY_SCHEMA_TABLE;
    }

    /**
     * 按方言引用标识符，标识符中的引用符号按 SQL 规则加倍转义。
     */
    public String quote(String identifier) {
        if (open.isEmpty()) {
            if (!SIMPLE_IDENTIFIER.matcher(identifier).matches()) {
                throw new IllegalArgumentException("该 JDBC 方言在官方实现中不引用标识符，"
                        + "标识符 " + identifier + " 含特殊字符，请在 config 中直接填写 query");
            }
            return identifier;
        }
        return open + identifier.replace(close, close + close) + close;
    }

    /**
     * 根据 JDBC URL 前缀识别方言；无法识别时返回 null。
     */
    public static JdbcDialectRule fromUrl(String url) {
        if (url == null) {
            return null;
        }
        String lower = url.toLowerCase(Locale.ROOT);
        for (JdbcDialectRule rule : values()) {
            for (String prefix : rule.prefixes) {
                if (lower.startsWith(prefix)) {
                    return rule;
                }
            }
        }
        return null;
    }
}
