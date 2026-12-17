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

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.fieldtypes.DM8FieldType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;
import tech.qiantong.qdata.common.enums.Db2ColumnTypeEnum;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DB2 数据库方言
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
@Slf4j
public class DB2Dialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 从主键约束目录批量读取列，按约束列序号排序。
        return "SELECT k.TABNAME AS TABLENAME, k.COLNAME AS COLNAME " +
                "FROM SYSCAT.TABCONST c JOIN SYSCAT.KEYCOLUSE k " +
                "ON k.TABSCHEMA = c.TABSCHEMA AND k.TABNAME = c.TABNAME AND k.CONSTNAME = c.CONSTNAME " +
                "WHERE c.TYPE = 'P' AND c.TABSCHEMA = COALESCE(NULLIF(CAST(:sid AS VARCHAR(128)), ''), CAST(:username AS VARCHAR(128))) " +
                "AND k.TABNAME IN (:tableNames) ORDER BY k.TABNAME, k.COLSEQ";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.ibm.db2.jcc.DB2Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("CURRENT_DATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT DATE";
        }
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "CURRENT DATE";
        }
        if ("SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "CURRENT TIMESTAMP";
        }
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CURRENT TIME";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "GENERATE_UUID()";
        }
        return defaultValue;
    }

    @Override
    public String formatDateTimeLiteral(String value) {
        // DB2 使用 TIMESTAMP 字面量，避免依赖字符串隐式转换
        return "TIMESTAMP('" + value + "')";
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        return toStandardColumn(column, Db2ColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
    }

    public static final String VALIDATION_QUERY = "SELECT 1 FROM SYSIBM.SYSDUMMY1";

    /**
     * db2 参数需要是sid
     *
     * @param sid
     * @return
     */
    @Override
    public String columns(String sid, String tableName) {
        return "SELECT  " +
                "    COLNAME, " +
                "    COLNO AS COLPOSITION," +
                "    DEFAULT AS DATADEFAULT, " +
                "    NULLS AS NULLABLE, " +
                "    TYPENAME AS DATATYPE, " +
                "    LENGTH AS DATALENGTH, " +
                "    SCALE AS DATASCALE, " +
                "(CASE WHEN KEYSEQ IS NOT NULL THEN 1 ELSE 0 END) AS COLKEY, " +
                "    REMARKS AS COLCOMMENT " +
                "FROM  " +
                "    SYSCAT.COLUMNS " +
                "WHERE  " +
                "    TABSCHEMA = '" + sid + "'" +
                "    AND TABNAME = '" + tableName + "'" +
                "ORDER BY COLNO";
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT  " +
                "    COLNAME, " +
                "    COLNO AS COLPOSITION," +
                "    DEFAULT AS DATADEFAULT, " +
                "    NULLS AS NULLABLE, " +
                "    TYPENAME AS DATATYPE, " +
                "    LENGTH AS DATALENGTH, " +
                "    SCALE AS DATASCALE, " +
                "(CASE WHEN KEYSEQ IS NOT NULL THEN 1 ELSE 0 END) AS COLKEY, " +
                "    REMARKS AS COLCOMMENT " +
                "FROM  " +
                "    SYSCAT.COLUMNS " +
                "WHERE  " +
                "    TABSCHEMA = '" + dbQueryProperty.getSid() + "'" +
                "    AND TABNAME = '" + tableName + "'" +
                "ORDER BY COLNO";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        String schemaName = StringUtils.defaultIfBlank(dbQueryProperty.getSid(), dbQueryProperty.getUsername());
        return "SELECT  " +
                "    TABNAME AS TABLENAME, " +
                "    COLNAME, " +
                "    COLNO AS COLPOSITION," +
                "    DEFAULT AS DATADEFAULT, " +
                "    NULLS AS NULLABLE, " +
                "    TYPENAME AS DATATYPE, " +
                "    LENGTH AS DATALENGTH, " +
                "    null AS DATAPRECISION, " +
                "    SCALE AS DATASCALE, " +
                "(CASE WHEN KEYSEQ IS NOT NULL THEN 1 ELSE 0 END) AS COLKEY, " +
                "    REMARKS AS COLCOMMENT " +
                "FROM  " +
                "    SYSCAT.COLUMNS " +
                "WHERE  " +
                "    TABSCHEMA = '" + schemaName + "' " +
                "ORDER BY TABNAME, COLNO";
    }


    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM SYSCAT.TABLES WHERE TABSCHEMA = '" + dbQueryProperty.getSid() + "' AND TABNAME = '" + tableName + "'";

    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        List<String> sqlList = generateCreateSql(getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);
        return sqlList;
    }

    private List<String> generateCreateSql(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();

        createSql.append("CREATE TABLE ").append(tableName).append(" (");
        List<String> pkList = new ArrayList<>();
        for (DbColumn col : columns) {
            createSql.append("\n  ").append(quoteIdentifier(col.getColName())).append(" ");
            createSql.append(mapColumnType(col));

            // N false 不能为空  Y true 可以为空
            if (!col.getNullable()) {
                createSql.append(" NOT NULL");
            }
            if (StringUtils.isNotEmpty(col.getDataDefault())) {
                createSql.append(" DEFAULT ").append(col.getDataDefault());
            }
            if (col.getColKey()) {
                pkList.add(col.getColName());
            }
            createSql.append(",");
        }
        if (createSql.lastIndexOf(",") == createSql.length() - 1) {
            createSql.deleteCharAt(createSql.length() - 1);
        }
        if (!pkList.isEmpty()) {
            createSql.append(",\n  PRIMARY KEY(");
            for (String pk : pkList) {
                createSql.append(quoteIdentifier(pk)).append(",");
            }
            createSql.deleteCharAt(createSql.length() - 1);
            createSql.append(")");
        }
        createSql.append("\n)");
        sqlList.add(createSql.toString());

        if (StringUtils.isNotEmpty(tableComment)) {
            String tableCmt = "COMMENT ON TABLE " + tableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
            sqlList.add(tableCmt);
        }
        for (DbColumn col : columns) {
            if (StringUtils.isNotEmpty(col.getColComment())) {
                String colCmt = "COMMENT ON COLUMN " + tableName + "." + quoteIdentifier(col.getColName())
                        + " IS '" + DatabaseUtil.escapeSingleQuotes(col.getColComment()) + "'";
                sqlList.add(colCmt);
            }
        }

        //处理主键
        return sqlList;
    }

    private static boolean isStringTypeSwitchDEFAULT(String columnType) {
        switch (columnType) {
            case "VARCHAR":
            case "VARCHAR2":
            case "CHAR":
            case "CLOB":
            case "TEXT":
                return true;
            default:
                return false;
        }
    }

    private static String mapColumnType(DbColumn col) {
        // 1. 空值校验：避免空指针异常
        if (col == null || col.getDataType() == null) {
            return "VARCHAR(255)"; // 空值默认返回通用类型
        }
        // 2. 统一格式化DM类型：转大写、去空格，避免大小写/空格导致的匹配失败
        String dmType = col.getDataType().trim().toUpperCase();
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());
        String db2Type;
        switch (dmType) {
            // 变长字符：DM的VARCHAR/VARCHAR2 → DB2 VARCHAR
            case "VARCHAR":
            case "VARCHAR2":
                db2Type = String.format("VARCHAR(%d)", length);
                break;
            // 定长字符：DM CHAR → DB2 CHAR（至少1个字符）
            case "CHAR":
                db2Type = String.format("CHAR(%d)", Math.max(length, 1L));
                break;
            // 整数类型
            case "SMALLINT":
                db2Type = "SMALLINT";
                break;
            case "INT":
            case "INTEGER":
                db2Type = "INTEGER";
                break;
            case "BIGINT":
                db2Type = "BIGINT";
                break;
            case "REAL":
                db2Type = "REAL";
                break;
            case "FLOAT":
                db2Type = "FLOAT";
                break;
            case "DOUBLE":
                db2Type = "DOUBLE PRECISION"; // DB2标准写法
                break;
            // 高精度数值类型（精度≤长度，避免逻辑错误）
            case "DECIMAL":
                db2Type = String.format("DECIMAL(%d,%d)", Math.max(length, 10L), Math.min(scale, length));
                break;
            case "NUMBER":
            case "NUMERIC":
                db2Type = String.format("NUMERIC(%d,%d)", Math.max(length, 10L), Math.min(scale, length));
                break;
            // 日期时间类型
            case "DATE":
                db2Type = "DATE";
                break;
            case "DATETIME":
            case "TIMESTAMP":
                db2Type = "TIMESTAMP";
                break;
            // 大对象类型（DB2标准写法，不指定2GB）
            case "TEXT":
            case "BLOB":
                db2Type = "BLOB";
                break;
            case "CLOB":
                db2Type = "CLOB";
                break;
            // 二进制类型（补充适配）
            case "BINARY":
                db2Type = String.format("BINARY(%d)", length);
                break;
            case "VARBINARY":
                db2Type = String.format("VARBINARY(%d)", length);
                break;
            // 未匹配类型：返回标准化后的DM类型
            default:
                db2Type = dmType;
                break;
        }
        return db2Type;
    }

    /**
     * db2 参数需要是sid
     *
     * @param sid
     * @return
     */
    @Override
    public String tables(String sid) {
        return "SELECT TABNAME AS TABLENAME,REMARKS AS TABLECOMMENT " +
                "FROM SYSCAT.TABLES " +
                "WHERE TABSCHEMA = '" + sid + "' " +
                "ORDER BY TABNAME";
    }

    @Override
    public String buildPaginationSql(String originalSql, long offset, long pageSize) {
        long pageNo = offset / pageSize + 1;
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT tmp.* FROM (SELECT temp_table.*, ROW_NUMBER() OVER (ORDER BY 1) AS rownum FROM ( ");
        sqlBuilder.append(originalSql).append(" ) AS temp_table) tmp ");
        sqlBuilder.append("WHERE tmp.rownum BETWEEN  ").append((pageNo - 1) * pageSize + 1).append(" AND ").append((pageNo - 1) * pageSize + pageSize);
        return sqlBuilder.toString();
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        return tables(dbQueryProperty, false, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView) {
        return tables(dbQueryProperty, includeView, false);
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty, boolean includeView, boolean includeColumnCount) {
        // 关闭统计时不访问字段目录，保持原表列表查询的开销。
        String columnCountSql = includeColumnCount
                ? ", COLCOUNT AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            String schema = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getSid());
            return "SELECT TABNAME AS TABLENAME,REMARKS AS TABLECOMMENT" +
                    columnCountSql +
                    " FROM SYSCAT.TABLES WHERE TABSCHEMA = '" +
                    schema +
                    "' AND TYPE = 'T' ORDER BY TABNAME";
        }

        String schema = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getSid());
        return "SELECT TABNAME AS TABLENAME, REMARKS AS TABLECOMMENT" +
                columnCountSql +
                ", CASE WHEN TYPE = 'V' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM SYSCAT.TABLES WHERE " +
                "TABSCHEMA = '" +
                schema +
                "' AND TYPE IN ('T', 'V') ORDER BY TABNAME";
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        // 如果没有传入字段，则默认使用 * 查询所有字段
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + tableName;
        }

        // 根据传入的 DbColumn 列表获取所有字段名，并用逗号分隔
        String fields = columns.stream()
                .map(DbColumn::getColName)
                .collect(Collectors.joining(", "));

        // 构造最终的 SQL 查询语句
        return "SELECT " + fields + " FROM " + dbQueryProperty.getSid() + "." + tableName;
    }

    /**
     * db2 参数需要是sid
     *
     * @param sid
     * @return
     */
    @Override
    public String getDataStorageSize(String sid) {
        return "SELECT " +
                "    TABSCHEMA AS OWNER," +
                "    SUM(DATA_OBJECT_P_SIZE + INDEX_OBJECT_P_SIZE + LOB_OBJECT_P_SIZE + " +
                "     LONG_OBJECT_P_SIZE + XML_OBJECT_P_SIZE) AS usedSizeMb" +
                "FROM " +
                "    SYSIBMADM.ADMINTABINFO " +
                "WHERE " +
                "    TABSCHEMA = '" + sid + "' " +
                "GROUP BY TABSCHEMA";
    }

    @Override
    public String getDbName() {
        return "SELECT CURRENT SERVER AS \"databaseName\" FROM SYSIBM.SYSDUMMY1";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            return "SELECT CURRENT SERVER AS DBNAME, 2 AS TOTALLEVELS FROM SYSIBM.SYSDUMMY1";
        } else if (level == 2) {
            return "SELECT SCHEMANAME AS DBNAME, 2 AS TOTALLEVELS " +
                    "FROM SYSCAT.SCHEMATA " +
                    "WHERE SCHEMANAME NOT LIKE 'SYS%' " +
                    "AND SCHEMANAME NOT IN ('NULLID','SQLJ','SYSCAT','SYSFUN','SYSIBM','SYSIBMADM','SYSIBMINTERNAL','SYSIBMTS','SYSPROC','SYSPUBLIC','SYSSTAT','SYSTOOLS') " +
                    "ORDER BY SCHEMANAME";
        }
        throw new UnsupportedOperationException("DB2 only supports database/schema levels");
    }


    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            entity.setColName(rs.getString("COLNAME"));
            entity.setDataType(rs.getString("DATATYPE"));
            entity.setDataLength(rs.getString("DATALENGTH"));
            entity.setDataScale(rs.getString("DATASCALE"));
            entity.setColKey("1".equals(rs.getString("COLKEY")));
            entity.setNullable("Y".equals(rs.getString("NULLABLE")));
            entity.setColPosition(rs.getInt("COLPOSITION"));
            entity.setDataDefault(rs.getString("DATADEFAULT"));
            entity.setColComment(rs.getString("COLCOMMENT"));
            if (DatabaseUtil.hasColumn(rs, "TABLENAME")) {
                entity.setTableName(rs.getString("TABLENAME"));
            }
            return entity;
        };
    }

    @Override
    public RowMapper<DbTable> tableMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbTable entity = new DbTable();
            entity.setTableName(rs.getString("TABLENAME"));
            entity.setTableComment(rs.getString("TABLECOMMENT"));
            // 未开启统计时结果集没有该列；SQL NULL 不能映射成零。
            if (DatabaseUtil.hasColumn(rs, "COLUMNCOUNT")) {
                int columnCount = rs.getInt("COLUMNCOUNT");
                entity.setColumnCount(rs.wasNull() ? null : columnCount);
            }
            return entity;
        };
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        return this.validateDm8Specification(tableName, tableComment, columns);
    }


    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        String jdbcUrl = trainToJdbcUrl(dbQueryProperty);
        try (Connection conn = DriverManager.getConnection(jdbcUrl, dbQueryProperty.getUsername(),
                dbQueryProperty.getPassword());
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(VALIDATION_QUERY)) {
            return rs.next();
        } catch (SQLException e) {
            log.error("数据库连接失败", e);
            throw new DataQueryException("数据库连接失败,稍后重试");
        }
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        String sql = "MERGE INTO {tableName} USING (SELECT COUNT(1) count FROM {tableName}  WHERE {where}) c ON (c.count > 0) WHEN MATCHED THEN UPDATE SET {setValue} WHERE {where} WHEN NOT MATCHED THEN INSERT ({tableFieldName}) VALUES ({tableFieldValue})";
        sql = StringUtils
                .replace(sql, "{tableName}", tableName)
                .replace("{where}", where)
                .replace("{tableFieldName}", tableFieldName)
                .replace("{tableFieldValue}", tableFieldValue)
                .replace("{setValue}", setValue);
        return sql;
    }

    @Override
    public String getInsertOrUpdateSql(DbQueryProperty writerProperty, String tableName, List<String> selectedColumns, List<String> column) {
        tableName = getTableName(writerProperty, tableName);
        List<String> valueHolders = new ArrayList<>(column.size());
        for (int i = 0; i < column.size(); i++) {
            valueHolders.add("?");
        }
        List<String> quotedColumns = new ArrayList<>(column.size());
        for (String col : column) {
            quotedColumns.add(quoteIdentifier(col));
        }
        String writeDataSqlTemplate = new StringBuilder()
                .append(onMergeIntoDB2DoString(selectedColumns, column))
                .append("INSERT (")
                .append(StringUtils.join(quotedColumns, ","))
                .append(") VALUES(")
                .append(StringUtils.join(valueHolders, ","))
                .append(")")
                .toString();
        return String.format(writeDataSqlTemplate, tableName);
    }

    private String onMergeIntoDB2DoString(List<String> selectedColumns, List<String> column) {
        StringBuilder sb = new StringBuilder();
        sb.append("MERGE INTO %s A USING ( SELECT ");

        boolean first = true;
        boolean first1 = true;
        StringBuilder str = new StringBuilder();
        StringBuilder update = new StringBuilder();
        for (String columnHolder : column) {
            if (selectedColumns.contains(columnHolder)) {
                if (!first) {
                    sb.append(",");
                    str.append(" AND ");
                } else {
                    first = false;
                }
                String quoted = quoteIdentifier(columnHolder);
                str.append("TMP.").append(quoted);
                sb.append("?");
                str.append(" = ");
                sb.append(" AS ");
                str.append("A.").append(quoted);
                sb.append(quoted);
            }
        }

        for (String columnHolder : column) {
            if (!selectedColumns.contains(columnHolder)) {
                if (!first1) {
                    update.append(",");
                } else {
                    first1 = false;
                }
                update.append(quoteIdentifier(columnHolder));
                update.append(" = ");
                update.append("?");
            }
        }

        sb.append(" FROM SYSIBM.SYSDUMMY1 ) TMP ON (");
        sb.append(str);
        sb.append(" ) WHEN MATCHED THEN UPDATE SET ");
        sb.append(update);
        sb.append(" WHEN NOT MATCHED THEN ");
        return sb.toString();
    }

    /**
     * 检验表名、表注释和字段是否符合 DM8 数据库规范
     *
     * @param tableName    表名
     * @param tableComment 表注释
     * @param columns      字段列表
     * @return 如果有错误，则返回错误信息列表；若无错误则返回空列表
     */
    public static List<String> validateDm8Specification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();

        // 1. 校验表名
        if (tableName == null || tableName.trim().isEmpty()) {
            errors.add("表名不能为空");
        } else {
            String tn = tableName.trim();
            // DM8 规范：表名必须以大写字母开头，只能包含大写字母、数字和下划线
            if (!tn.matches("^[A-Z][A-Z0-9_]*$")) {
                errors.add("表名格式不符合DM8规范，必须以大写字母开头，且只能包含大写字母、数字和下划线");
            }
            if (tn.length() > 30) {
                errors.add("表名长度不能超过30个字符");
            }
        }

        // 2. 校验表注释
        if (tableComment == null || tableComment.trim().isEmpty()) {
            errors.add("表注释不能为空");
        }

        // 3. 校验字段列表
        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
        } else {
            for (DbColumn column : columns) {
                List<String> strings = DM8FieldType.validateColumn(column);
                if (CollectionUtils.isNotEmpty(strings)) {
                    errors.addAll(strings);
                }
            }
        }
        return errors;
    }

    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return quoteIdentifier(property.getSid()) + "." + quoteIdentifier(tableName);
    }
}
