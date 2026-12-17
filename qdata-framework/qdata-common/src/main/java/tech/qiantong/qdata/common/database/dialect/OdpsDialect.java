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

package tech.qiantong.qdata.common.database.dialect;

import com.aliyun.odps.Column;
import com.aliyun.odps.Instance;
import com.aliyun.odps.Odps;
import com.aliyun.odps.Table;
import com.aliyun.odps.account.Account;
import com.aliyun.odps.account.AliyunAccount;
import com.aliyun.odps.data.Record;
import com.aliyun.odps.data.ResultSet;
import com.aliyun.odps.task.SQLTask;
import com.aliyun.odps.security.CheckPermissionConstants;
import com.aliyun.odps.security.SecurityManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.core.PageResult;
import tech.qiantong.qdata.common.exception.ServiceException;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ODPS(MaxCompute) 的方言实现。
 * 这里不创建 JDBC 连接，统一由 DbQuery 调到本类，再用官方 SDK 读取元数据或执行 SQLTask。
 */
@Slf4j
public class OdpsDialect extends AbstractDbDialect {

    @Override
    public List<DbTable> getTables(DbQueryProperty property, Object client, Map<String, Object> clientData,
                                   boolean includeView, boolean includeColumnCount) {
        return getTables(property);
    }

    @Override
    public Object createClient(DbQueryProperty property, Map<String, Object> clientData) {
        OdpsConfig config = parseConfig(property);
        clientData.put("projectName", config.projectName);
        return createOdps(config);
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        Map<String, Object> clientData = new LinkedHashMap<>();
        return validClient(dbQueryProperty, createClient(dbQueryProperty, clientData), clientData);
    }

    @Override
    public Boolean validClient(DbQueryProperty property, Object client, Map<String, Object> clientData) {
        try {
            ((Odps) client).projects().get((String) clientData.get("projectName")).reload();
            return true;
        } catch (Exception e) {
            log.error("ODPS连接失败", e);
            throw new ServiceException("ODPS连接失败：" + e.getMessage());
        }
    }

    /**
     * 读取 ODPS 项目空间下的表列表，供数据源表选择、数据查询等统一入口使用。
     */
    public static List<DbTable> getTables(DbQueryProperty dbQueryProperty) {
        try {
            OdpsConfig config = parseConfig(dbQueryProperty);
            List<DbTable> tables = new ArrayList<>();
            for (Table table : createOdps(config).tables()) {
                DbTable dbTable = new DbTable();
                dbTable.setTableName(table.getName());
                dbTable.setTableComment(table.getComment());
                tables.add(dbTable);
            }
            return tables;
        } catch (Exception e) {
            throw new ServiceException("获取ODPS表列表失败：" + e.getMessage());
        }
    }

    /**
     * 读取 ODPS 表字段，替代原来本项目里的专用元数据读取逻辑。
     */
    public static List<DbColumn> getTableColumns(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isBlank(tableName)) {
            throw new ServiceException("ODPS表名不能为空");
        }
        try {
            OdpsConfig config = parseConfig(dbQueryProperty);
            Table table = createOdps(config).tables().get(tableName);
            table.reload();
            return toDbColumns(table);
        } catch (Exception e) {
            throw new ServiceException("获取ODPS表字段失败：" + e.getMessage());
        }
    }

    /**
     * 合并表结构和扩展元数据中的主键标记，供字段查询与主键过滤共用。
     */
    static List<DbColumn> toDbColumns(Table table) {
        List<String> primaryKeys = table.getPrimaryKey();
        Set<String> primaryKeyNames = primaryKeys == null
                ? Collections.emptySet() : new HashSet<>(primaryKeys);
        return table.getSchema().getColumns().stream()
                .map(column -> {
                    DbColumn dbColumn = toDbColumn(column);
                    dbColumn.setColKey(primaryKeyNames.contains(column.getName()));
                    return dbColumn;
                })
                .collect(Collectors.toList());
    }

    public static List<DbColumn> listDbColumns(DbQueryProperty dbQueryProperty) {
        List<DbColumn> columns = new ArrayList<>();
        for (DbTable table : getTables(dbQueryProperty)) {
            columns.addAll(getTableColumns(dbQueryProperty, table.getTableName()));
        }
        return columns;
    }

    /**
     * 通过 SQLTask 获取查询结果结构，供 SQL 解析/查询预览使用。
     */
    public static List<DbColumn> getColumnsByQuerySql(DbQueryProperty dbQueryProperty, String querySql) {
        try {
            ResultSet resultSet = runSql(dbQueryProperty, querySql);
            return resultSet.getTableSchema().getColumns().stream()
                    .map(OdpsDialect::toDbColumn)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("ODPS SQL解析失败：" + e.getMessage());
        }
    }

    public static List<Map<String, Object>> queryList(DbQueryProperty dbQueryProperty, String sql) {
        return queryByPage(dbQueryProperty, sql, 0, Integer.MAX_VALUE).getData();
    }

    /**
     * 使用 ODPS 授权接口检查目标表的写入和清理权限，不执行任何数据变更。
     */
    public static Map<String, Boolean> checkPermissions(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isBlank(tableName)) {
            throw new ServiceException("ODPS目标表不能为空");
        }
        try {
            OdpsConfig config = parseConfig(dbQueryProperty);
            SecurityManager securityManager = createOdps(config).projects()
                    .get(config.projectName).getSecurityManager();
            Map<String, Boolean> permissions = new LinkedHashMap<>();
            permissions.put("INSERT_PERMISSION", isAllowed(securityManager,
                    CheckPermissionConstants.ObjectType.Table, tableName,
                    CheckPermissionConstants.ActionType.Write));
            permissions.put("TRUNCATE_DELETE_PERMISSION", isAllowed(securityManager,
                    CheckPermissionConstants.ObjectType.Table, tableName,
                    CheckPermissionConstants.ActionType.Delete));
            return permissions;
        } catch (Exception e) {
            throw new ServiceException("ODPS权限检查失败：" + e.getMessage());
        }
    }

    private static boolean isAllowed(SecurityManager securityManager,
                                     CheckPermissionConstants.ObjectType objectType,
                                     String objectName,
                                     CheckPermissionConstants.ActionType actionType) throws Exception {
        return securityManager.checkPermission(objectType, objectName, actionType)
                == CheckPermissionConstants.CheckPermissionResult.Allow;
    }

    public static PageResult<Map<String, Object>> queryByPage(DbQueryProperty dbQueryProperty, String sql, long offset, long size) {
        List<Map<String, Object>> rows = queryAll(dbQueryProperty, sql);
        int safeOffset = (int) Math.max(offset, 0);
        int safeSize = size > 0 ? (int) size : 20;
        int fromIndex = Math.min(safeOffset, rows.size());
        int toIndex = Math.min(fromIndex + safeSize, rows.size());
        return new PageResult<>(rows.size(), new ArrayList<>(rows.subList(fromIndex, toIndex)));
    }

    public static int count(DbQueryProperty dbQueryProperty, String sql) {
        return queryAll(dbQueryProperty, sql).size();
    }

    public static int executeCountSql(DbQueryProperty dbQueryProperty, String sql) {
        List<Map<String, Object>> rows = queryAll(dbQueryProperty, sql);
        if (rows.isEmpty() || rows.get(0).isEmpty()) {
            return 0;
        }
        Object value = rows.get(0).values().iterator().next();
        return value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(String.valueOf(value));
    }

    private static List<Map<String, Object>> queryAll(DbQueryProperty dbQueryProperty, String sql) {
        try {
            ResultSet resultSet = runSql(dbQueryProperty, sql);
            List<Column> columns = resultSet.getTableSchema().getColumns();
            List<Map<String, Object>> rows = new ArrayList<>();
            for (Record record : resultSet) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 0; i < columns.size(); i++) {
                    row.put(columns.get(i).getName(), convertCellValue(record.get(i)));
                }
                rows.add(row);
            }
            return rows;
        } catch (Exception e) {
            throw new ServiceException("ODPS SQL查询失败：" + e.getMessage());
        }
    }

    private static ResultSet runSql(DbQueryProperty dbQueryProperty, String sql) throws Exception {
        Instance instance = SQLTask.run(createOdps(parseConfig(dbQueryProperty)), normalizeSql(sql));
        instance.waitForSuccess();
        return SQLTask.getResultSet(instance);
    }

    private static DbColumn toDbColumn(Column column) {
        DbColumn dbColumn = new DbColumn();
        dbColumn.setColName(column.getName());
        dbColumn.setColComment(column.getComment());
        dbColumn.setDataType(column.getTypeInfo().getTypeName());
        return dbColumn;
    }

    private static Odps createOdps(OdpsConfig config) {
        Account account = new AliyunAccount(config.accessId, config.accessKey);
        Odps odps = new Odps(account);
        odps.setEndpoint(config.endpoint);
        odps.setDefaultProject(config.projectName);
        return odps;
    }

    private static OdpsConfig parseConfig(DbQueryProperty dbQueryProperty) {
        Map<String, Object> configMap = dbQueryProperty.getDatasourceConfig();
        if (configMap == null || configMap.isEmpty()) {
            throw new ServiceException("ODPS数据源配置不能为空");
        }
        OdpsConfig config = new OdpsConfig();
        config.projectName = firstNotBlank(configMap, "projectName", "project_name", "dbname");
        config.endpoint = firstNotBlank(configMap, "endpoint", "endPoint", "end_point");
        config.accessId = firstNotBlank(configMap, "accessId", "access_id", "accessKeyId", "username");
        config.accessKey = firstNotBlank(configMap, "accessKey", "access_key", "accessKeySecret", "password");
        if (StringUtils.isBlank(config.accessId)) {
            config.accessId = dbQueryProperty.getUsername();
        }
        if (StringUtils.isBlank(config.accessKey)) {
            config.accessKey = dbQueryProperty.getPassword();
        }
        validate(config);
        return config;
    }

    private static String firstNotBlank(Map<String, Object> configMap, String... keys) {
        for (String key : keys) {
            Object value = configMap.get(key);
            if (value != null && StringUtils.isNotBlank(String.valueOf(value))) {
                return String.valueOf(value);
            }
        }
        return null;
    }

    private static void validate(OdpsConfig config) {
        if (StringUtils.isBlank(config.projectName)) {
            throw new ServiceException("ODPS项目名称不能为空");
        }
        if (StringUtils.isBlank(config.endpoint)) {
            throw new ServiceException("ODPS Endpoint不能为空");
        }
        if (StringUtils.isBlank(config.accessId)) {
            throw new ServiceException("ODPS AccessKey ID不能为空");
        }
        if (StringUtils.isBlank(config.accessKey)) {
            throw new ServiceException("ODPS AccessKey Secret不能为空");
        }
    }

    private static String normalizeSql(String sql) {
        String normalizedSql = StringUtils.trimToEmpty(sql);
        if (StringUtils.isBlank(normalizedSql) || normalizedSql.endsWith(";")) {
            return normalizedSql;
        }
        return normalizedSql + ";";
    }

    private static Object convertCellValue(Object value) {
        return value instanceof byte[] ? new String((byte[]) value, StandardCharsets.UTF_8) : value;
    }

    private static class OdpsConfig {
        private String projectName;
        private String endpoint;
        private String accessId;
        private String accessKey;
    }
}
