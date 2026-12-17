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

import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;
import tech.qiantong.qdata.common.enums.HiveColumnTypeEnum;
import tech.qiantong.qdata.common.utils.StringUtils;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-20 16:44
 **/
@Slf4j
public class HiveDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // Hive 3/4 需部署 sys 元数据库并授予读取权限；声明的主键不保证被 Hive 强制执行。
        return "SELECT t.TBL_NAME AS TABLENAME, c.COLUMN_NAME AS COLNAME " +
                "FROM sys.KEY_CONSTRAINTS k JOIN sys.TBLS t ON t.TBL_ID = k.PARENT_TBL_ID " +
                "JOIN sys.DBS d ON d.DB_ID = t.DB_ID " +
                "JOIN sys.COLUMNS_V2 c ON k.PARENT_CD_ID = c.CD_ID " +
                "AND k.PARENT_INTEGER_IDX = c.INTEGER_IDX " +
                "WHERE k.CONSTRAINT_TYPE = '0' AND d.NAME = :dbName " +
                "AND t.TBL_NAME IN (:tableNames) ORDER BY t.TBL_NAME, k.POSITION";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "org.apache.hive.jdbc.HiveDriver";
    }

    // 匹配带数值参数的简单 Hive 类型，如 decimal(9,6)、varchar(100)。
    private static final Pattern TYPE_WITH_ARGS_PATTERN = Pattern.compile("^([a-zA-Z]+)\\s*\\(([^)]*)\\)$");

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_DATE";
        }
        if ("SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "uuid()";
        }
        return defaultValue;
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        return toStandardColumn(column, HiveColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
    }

    @Override
    public String getDbName() {
        return "SELECT current_database()";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            return "SHOW DATABASES";
        }
        throw new UnsupportedOperationException("Hive only supports one-level namespace (database)");
    }

    @Override
    public RowMapper<DbName> firstLevelMapper(int level) {
        return (rs, rowNum) -> DbName.builder()
                .dbName(rs.getString(1))
                .level(1)
                .totalLevels(1)
                .children(null)
                .build();
    }

    @Override
    public String tables(String dbName) {
        return "SHOW TABLES IN " + dbName ;
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return "SHOW TABLES IN " + dbQueryProperty.getDbName() ;
    }

    @Override
    public String tablesComment(DbQueryProperty dbQueryProperty, String tableName) {
        return "DESCRIBE FORMATTED `" + dbQueryProperty.getDbName() + "`.`" + tableName + "`";
    }


    @Override
    public String columns(String dbName, String tableName) {
        return "DESCRIBE `" + dbName + "`.`" + tableName + "`";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "DESCRIBE `" + dbQueryProperty.getDbName() + "`.`" + tableName + "`";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        return "SELECT " +
                "table_name AS TABLENAME, " +
                "column_name AS COLNAME, " +
                "ordinal_position AS COLPOSITION, " +
                "column_default AS DATADEFAULT, " +
                "is_nullable AS NULLABLE, " +
                "data_type AS DATATYPE, " +
                "character_maximum_length AS DATALENGTH, " +
                "numeric_precision AS DATAPRECISION, " +
                "numeric_scale AS DATASCALE, " +
                "0 AS COLKEY, " +
                "comment AS COLCOMMENT " +
                "FROM information_schema.columns " +
                "WHERE table_schema = '" + dbQueryProperty.getDbName() + "' " +
                "ORDER BY table_name, ordinal_position";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        String fullTableName = dbQueryProperty.getDbName() + "." + tableName;

        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + fullTableName;
        }

        // Hive 中字段若包含保留字或特殊字符，需加反引号保护
        String fields = columns.stream()
                .map(col -> "`" + col.getColName() + "`")
                .collect(Collectors.joining(", "));

        return "SELECT " + fields + " FROM " + fullTableName;
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SHOW TABLES IN `" + dbQueryProperty.getDbName() + "` LIKE '" + tableName + "'";
    }


    @Override
    public RowMapper<DbTable> tableMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbTable entity = new DbTable();
            entity.setTableName(rs.getString(1));
//            entity.setTableComment(rs.getString("TABLECOMMENT"));
            // 未开启统计时结果集没有该列；SQL NULL 不能映射成零。
            if (DatabaseUtil.hasColumn(rs, "COLUMNCOUNT")) {
                int columnCount = rs.getInt("COLUMNCOUNT");
                entity.setColumnCount(rs.wasNull() ? null : columnCount);
            }
            return entity;
        };
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            String colName = DatabaseUtil.hasColumn(rs, "COLNAME") ? rs.getString("COLNAME") : rs.getString(1);
            if (colName == null || colName.trim().isEmpty() || colName.startsWith("#")) {
                return null; // 忽略分隔符行等
            }

            DbColumn entity = new DbColumn();
            if (DatabaseUtil.hasColumn(rs, "TABLENAME")) {
                entity.setTableName(rs.getString("TABLENAME"));
            }
            String rawDataType = DatabaseUtil.hasColumn(rs, "DATATYPE") ? rs.getString("DATATYPE") : rs.getString(2);
            // Hive DESCRIBE 会把长度、精度、小数位放在字段类型字符串中。
            HiveTypeInfo typeInfo = parseHiveType(rawDataType);
            entity.setColName(colName);
            entity.setDataType(typeInfo.dataType);
            entity.setColComment(DatabaseUtil.hasColumn(rs, "COLCOMMENT") ? rs.getString("COLCOMMENT") : rs.getString(3));
            entity.setColPosition(rowNum + 1); // Hive 无列ID，手动填序号

            // 以下字段 Hive 不支持，设默认
            entity.setDataLength(DatabaseUtil.hasColumn(rs, "DATALENGTH") ? rs.getString("DATALENGTH") : typeInfo.dataLength);
            entity.setDataPrecision(DatabaseUtil.hasColumn(rs, "DATAPRECISION") ? rs.getString("DATAPRECISION") : typeInfo.dataPrecision);
            entity.setDataScale(DatabaseUtil.hasColumn(rs, "DATASCALE") ? rs.getString("DATASCALE") : typeInfo.dataScale);
            entity.setColKey(false);
            entity.setNullable(true);
            entity.setDataDefault(DatabaseUtil.hasColumn(rs, "DATADEFAULT") ? rs.getString("DATADEFAULT") : null);

            return entity;
        };
    }

    private HiveTypeInfo parseHiveType(String rawDataType) {
        if (StringUtils.isBlank(rawDataType)) {
            return new HiveTypeInfo(rawDataType, null, null, null);
        }
        String dataType = rawDataType.trim();
        Matcher matcher = TYPE_WITH_ARGS_PATTERN.matcher(dataType);
        if (!matcher.matches()) {
            // 复杂类型保持原样，如 array<string>、struct<a:int>。
            return new HiveTypeInfo(dataType, null, null, null);
        }

        String typeName = matcher.group(1).trim();
        String[] args = matcher.group(2).split(",");
        if ("decimal".equalsIgnoreCase(typeName)) {
            // decimal(p,s)：p 存入精度，s 存入小数位，字段类型去掉括号。
            String precision = args.length > 0 ? args[0].trim() : null;
            String scale = args.length > 1 ? args[1].trim() : null;
            return new HiveTypeInfo(typeName, null, precision, scale);
        }
        if ("varchar".equalsIgnoreCase(typeName) || "char".equalsIgnoreCase(typeName)) {
            // char(n)、varchar(n)：n 存入长度，字段类型去掉括号。
            String length = args.length > 0 ? args[0].trim() : null;
            return new HiveTypeInfo(typeName, length, null, null);
        }
        return new HiveTypeInfo(dataType, null, null, null);
    }

    private static class HiveTypeInfo {
        private final String dataType;
        private final String dataLength;
        private final String dataPrecision;
        private final String dataScale;

        private HiveTypeInfo(String dataType, String dataLength, String dataPrecision, String dataScale) {
            this.dataType = dataType;
            this.dataLength = dataLength;
            this.dataPrecision = dataPrecision;
            this.dataScale = dataScale;
        }
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();

        // 1. 表名校验：推荐小写字母开头，仅允许小写字母、数字、下划线
        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            if (!tn.matches("^[a-zA-Z][a-zA-Z0-9_]*$")) {
                errors.add("表名格式不符合Hive规范，需以字母开头，且只能包含字母、数字和下划线（Hive 大小写不敏感，大写会被归一化为小写）");
            }
            if (tn.length() > 128) {
                errors.add("表名长度不能超过128个字符（Hive推荐限制）");
            }
        }

        // 2. 表注释建议提供
        if (tableComment == null || tableComment.trim().isEmpty()) {
            errors.add("建议填写表注释");
        }

        // 3. 字段列表校验
        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            for (DbColumn column : columns) {
                List<String> colErrors = validateHiveColumn(column);
                if (!colErrors.isEmpty()) {
                    errors.addAll(colErrors);
                }
            }
        }

        return errors;
    }

    private static List<String> validateHiveColumn(DbColumn column) {
        List<String> errors = new ArrayList<>();

        String colName = column.getColName();
        if (colName == null || colName.trim().isEmpty()) {
            errors.add("字段名不能为空");
        } else if (!colName.matches("^[a-zA-Z][a-zA-Z0-9_]*$")) {
            errors.add("字段名需以字母开头，且只能包含字母、数字和下划线（Hive 大小写不敏感，大写会被归一化为小写）");
        }

        if (column.getDataType() == null || column.getDataType().trim().isEmpty()) {
            errors.add("字段 " + colName + " 的数据类型不能为空");
        }

        if (column.getColComment() == null || column.getColComment().trim().isEmpty()) {
            errors.add("字段 " + colName + " 的注释不能为空");
        }

        return errors;
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        return generateHiveCreateSql(dbQueryProperty, tableName, tableComment, dbColumnList);
    }

    private List<String> generateHiveCreateSql(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();

        createSql.append("CREATE TABLE IF NOT EXISTS ").append(getTableName(dbQueryProperty, tableName)).append(" (\n");

        for (int i = 0; i < columns.size(); i++) {
            DbColumn col = columns.get(i);
            createSql.append("  ").append(buildHiveColumnDefinition(col));
            if (i < columns.size() - 1) {
                createSql.append(",");
            }
            createSql.append("\n");
        }

        createSql.append(")");

        if (StringUtils.isNotEmpty(tableComment)) {
            createSql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(tableComment)).append("'");
        }

        createSql.append(" STORED AS ORC"); // 默认使用 ORC，可根据需求调整

        sqlList.add(createSql.toString());

        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String sql = "ALTER TABLE " + quoteTableName(dbQueryProperty, tableName)
                + " ADD COLUMNS (" + buildHiveColumnDefinition(column) + ")";
        sqlList.add(sql);
        return sqlList;
    }

    private String buildHiveColumnDefinition(DbColumn col) {
        StringBuilder sql = new StringBuilder();
        sql.append(quoteIdentifier(col.getColName())).append(" ")
                .append(mapHiveColumnType(col));
        if (StringUtils.isNotEmpty(col.getColComment())) {
            sql.append(" COMMENT '").append(DatabaseUtil.escapeSingleQuotes(col.getColComment())).append("'");
        }
        return sql.toString();
    }

    private String quoteTableName(DbQueryProperty dbQueryProperty, String tableName) {
        if (StringUtils.isNotEmpty(dbQueryProperty.getDbName())) {
            return "`" + dbQueryProperty.getDbName() + "`.`" + tableName + "`";
        }
        return "`" + tableName + "`";
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteTableName(property, tableName);
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return "`" + identifier + "`";
    }

    private static String mapHiveColumnType(DbColumn col) {
        String type = col.getDataType().toUpperCase();

        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());

        switch (type) {
            case "VARCHAR":
            case "VARCHAR2":
            case "CHAR":
            case "STRING":
            case "TEXT":
                return "STRING";
            case "TINYINT":
                return "TINYINT";
            case "SMALLINT":
                return "SMALLINT";
            case "INT":
            case "INTEGER":
                return "INT";
            case "BIGINT":
                return "BIGINT";
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
                return "DECIMAL(" + (length != null ? length : 10) + "," + (scale != null ? scale : 0) + ")";
            case "DOUBLE":
            case "FLOAT":
                return "DOUBLE";
            case "DATE":
            case "DATETIME":
            case "TIMESTAMP":
                return "TIMESTAMP";
            default:
                return "STRING"; // 默认用 STRING 容错
        }
    }

    @Override
    public String getDataStorageSize(String dbName) {
        return null;
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        return null;
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        try (Connection conn = DriverManager.getConnection(
                trainToJdbcUrl(dbQueryProperty),
                dbQueryProperty.getUsername(),
                dbQueryProperty.getPassword())
        ) {
            // Hive JDBC 某些版本不实现 isValid，手动执行简单查询更保险
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("SELECT 1");
            }
            return true;
        } catch (SQLException e) {
            log.error("数据库连接验证失败: {}", e.getMessage(), e);
            throw new DataQueryException("数据库连接失败，请稍后重试");
        }
    }

    public String trainToJdbcUrl(DbQueryProperty property) {
        String baseUrl = DbType.getDbType(property.getDbType()).getUrl();
        if (org.springframework.util.StringUtils.isEmpty(baseUrl)) {
            throw new DataQueryException("无效数据库类型!");
        }

        StringBuilder url = new StringBuilder(baseUrl);

        // 基础替换
        replace(url, "${host}", property.getHost());
        replace(url, "${port}", String.valueOf(property.getPort()));
        replace(url, "${dbName}", property.getDbName());

        // Kerberos 参数（Hive 扩展参数，用 ;）
        if (checkUseKerberos(property)) {
            JSONObject kerberosConfig = (JSONObject) property.getDatasourceConfig().get("kerberosConfig");
            String principal = MapUtils.getString(kerberosConfig, "principal", "");
            String realm = MapUtils.getString(kerberosConfig, "realm", "");

            url.append(";principal=").append(principal)
                    .append(";auth=KERBEROS")
                    .append(";kerberosRealm=").append(realm);
        }

        // JDBC 参数（用 ? / &）
        if (url.indexOf("?") > -1) {
            url.append("&");
        } else {
            url.append("?");
        }
        url.append("hive.resultset.use.unique.column.names=false");

        return url.toString();
    }

    private void replace(StringBuilder sb, String target, String value) {
        int index;
        while ((index = sb.indexOf(target)) != -1) {
            sb.replace(index, index + target.length(), value);
        }
    }

    public static void registerKerberosIfNeeded(DbQueryProperty property) {
        if (property == null) {
            return;
        }

        if (!checkUseKerberos(property)) {
            return;
        }
        JSONObject kerberosConfig = (JSONObject) property.getDatasourceConfig().get("kerberosConfig");

        String realm = MapUtils.getString(kerberosConfig, "realm", "");
        String kdc = MapUtils.getString(kerberosConfig, "kdc", "");
        String clientPrincipal = MapUtils.getString(kerberosConfig, "clientPrincipal", "");
        String keytabPath = MapUtils.getString(kerberosConfig, "keytabPath", "");

        HiveKerberosRefManagerUtil.register(
                realm,
                kdc,
                clientPrincipal,
                keytabPath
        );
    }
}
