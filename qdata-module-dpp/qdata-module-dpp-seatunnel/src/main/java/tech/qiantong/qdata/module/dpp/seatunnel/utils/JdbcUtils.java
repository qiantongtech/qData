/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package tech.qiantong.qdata.module.dpp.seatunnel.utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.seatunnel.shade.com.google.common.net.PercentEscaper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 生成任务连接地址时按 JDBC 驱动的语法设置目标数据库。
 */
public class JdbcUtils {

    private static final Pattern DATABASE_PATH_PROTOCOL = Pattern.compile(
            "^jdbc:(?:mysql|postgresql|kingbase8|opengauss|highgo|gbase):", Pattern.CASE_INSENSITIVE);
    private static final PercentEscaper DATABASE_SEGMENT = new PercentEscaper("-._~", false);
    // SQL Server 的属性值可以用大括号包住分号，值中的右大括号写作 }}。
    private static final Pattern SQLSERVER_PROPERTY = Pattern.compile(
            ";([^;=]+)=\\s*(\\{(?:[^}]++|}})*+\\}|[^;]*)");

    /** 按整库同步目标驱动的 URL 语法替换固定库名。 */
    public static String replicaTargetUrl(String url, String database) {
        if (DATABASE_PATH_PROTOCOL.matcher(url).lookingAt()) {
            return replaceDatabase(url, DATABASE_SEGMENT.escape(database));
        }
        if (StringUtils.startsWithIgnoreCase(url, "jdbc:sqlserver:")) {
            return replaceSqlServerDatabase(url, database);
        }
        if (StringUtils.startsWithIgnoreCase(url, "jdbc:db2://")) {
            // DB2 用 /库名:属性=值;，从库名开始找冒号才能跳过 IPv6 地址和端口。
            int pathStart = url.indexOf('/', "jdbc:db2://".length());
            if (pathStart < 0) {
                return url + "/" + database;
            }
            int properties = url.indexOf(':', pathStart);
            return url.substring(0, pathStart + 1) + database + (properties < 0 ? "" : url.substring(properties));
        }
        return url;
    }

    /** OceanBase 同一 URL 协议支持两种租户；仅 MySQL 模式可替换 URL 中的库名。 */
    public static String replicaTargetUrl(String url, String database, Object compatibleMode) {
        if (StringUtils.startsWithIgnoreCase(url, "jdbc:oceanbase:")
                && "mysql".equalsIgnoreCase(String.valueOf(compatibleMode))) {
            return replaceDatabase(url, DATABASE_SEGMENT.escape(database));
        }
        return replicaTargetUrl(url, database);
    }

    private static String replaceSqlServerDatabase(String url, String database) {
        String value = database.matches("[\\p{L}\\p{N}_.-]+") ? database : "{" + database.replace("}", "}}") + "}";
        Matcher properties = SQLSERVER_PROPERTY.matcher(url);
        StringBuilder updated = new StringBuilder();
        int copied = 0;
        while (properties.find()) {
            String key = properties.group(1).trim();
            if ("databaseName".equalsIgnoreCase(key) || "database".equalsIgnoreCase(key)) {
                updated.append(url, copied, properties.start(2)).append(value);
                copied = properties.end(2);
            }
        }
        if (copied == 0) {
            return url + (url.endsWith(";") ? "" : ";") + "databaseName=" + value;
        }
        return updated.append(url, copied, url.length()).toString();
    }

    /**
     * 替换 JDBC 地址中的数据库名称，并保留已有查询参数。
     */
    public static String replaceDatabase(String jdbcUrl, String databaseName) {
        if (databaseName == null) {
            return jdbcUrl;
        }
        int queryStart = jdbcUrl.indexOf('?');
        String address = queryStart < 0 ? jdbcUrl : jdbcUrl.substring(0, queryStart);
        String parameters = queryStart < 0 ? "" : jdbcUrl.substring(queryStart);
        int authorityStart = address.indexOf("://");
        if (authorityStart >= 0) {
            int pathStart = address.indexOf('/', authorityStart + 3);
            String server = pathStart < 0 ? address : address.substring(0, pathStart);
            return server + "/" + databaseName + parameters;
        }
        // PostgreSQL 的本机连接也可写作 jdbc:postgresql:dbname。
        return address.substring(0, address.lastIndexOf(':') + 1) + databaseName + parameters;
    }
}
