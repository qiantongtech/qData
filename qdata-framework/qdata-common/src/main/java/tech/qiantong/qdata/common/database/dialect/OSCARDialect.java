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
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.fieldtypes.DM8FieldType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.*;
import tech.qiantong.qdata.common.enums.OscarColumnTypeEnum;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2024-08-07 10:28
 **/
@Slf4j
public class OSCARDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // 使用主键目录视图批量查询，并保留联合主键顺序。
        return "SELECT TABLE_NAME AS TABLENAME, COLUMN_NAME AS COLNAME FROM v_sys_primary_keys " +
                "WHERE TABLE_SCHEM = COALESCE(NULLIF(:sid, ''), :username) " +
                "AND TABLE_NAME IN (:tableNames) ORDER BY TABLE_NAME, KEY_SEQ";
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.oscar.Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CURRENT_TIMESTAMP";
        }
        return defaultValue;
    }

    @Override
    public String formatDateTimeLiteral(String value) {
        // 神舟通用兼容 Oracle，使用 TO_DATE 显式指定格式，避免隐式解析歧义
        return "TO_DATE('" + value + "', 'YYYY-MM-DD HH24:MI:SS')";
    }

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        // 类型别名统一由枚举处理，保留 INT8 等整数类型的实际宽度。
        return toStandardColumn(column, OscarColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
    }

    /**
     * @param sid
     * @param tableName
     * @return
     */
    @Override
    public String columns(String sid, String tableName) {
        return "SELECT " +
                "A.COLUMN_NAME AS COLNAME, " +
                "A.ORDINAL_POSITION AS COLPOSITION, " +
                "A.COLUMN_DEF AS DATADEFAULT, " +
                "(CASE WHEN A.NULLABLE = 1 THEN 'Y' ELSE 'N' END) AS NULLABLE, " +
                "A.TYPE_NAME AS DATATYPE, " +
                "A.COLUMN_SIZE AS DATALENGTH, " +
                "null AS DATAPRECISION, " +
                "A.DECIMAL_DIGITS AS DATASCALE, " +
                "(CASE WHEN B.COLUMN_NAME IS NOT NULL THEN '1' ELSE '0' END) AS COLKEY, " +
                "A.REMARKS  AS COLCOMMENT " +
                "FROM v_sys_columns A " +
                "LEFT JOIN " +
                "    v_sys_primary_keys B " +
                "    ON A.TABLE_SCHEM = B.TABLE_SCHEM " +
                "    AND A.TABLE_NAME = B.TABLE_NAME " +
                "    AND A.COLUMN_NAME = B.COLUMN_NAME " +
                "WHERE A.TABLE_SCHEM = '" + sid + "' " +
                "  AND A.TABLE_NAME = '" + tableName + "' " +
                "  AND A.ORDINAL_POSITION >= 0 " +
                "ORDER BY A.ORDINAL_POSITION";
    }
    //
    //    @Override
    //    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
    //        return "SELECT " +
    //                "atc.COLUMN_NAME AS COLNAME, " +
    //                "atc.COLUMN_ID AS COLPOSITION, " +
    //                "atc.DATA_DEFAULT AS DATADEFAULT, " +
    //                "atc.NULLABLE AS NULLABLE, " +
    //                "atc.DATA_TYPE AS DATATYPE, " +
    //                "atc.DATA_LENGTH AS DATALENGTH, " +
    //                "atc.DATA_PRECISION AS DATAPRECISION, " +
    //                "atc.DATA_SCALE AS DATASCALE, " +
    //                "(CASE WHEN ac.CONSTRAINT_TYPE = 'p' THEN 1 ELSE 0 END) AS COLKEY, " +
    //                "acc.COMMENTS AS COLCOMMENT " +
    //                "FROM " +
    //                "ALL_TAB_COLUMNS atc " +
    //                "INNER JOIN ALL_COL_COMMENTS acc ON acc.COLUMN_NAME = atc.COLUMN_NAME AND acc.Table_Name = atc.Table_Name AND acc.OWNER = atc.OWNER " +
    //                "LEFT JOIN DBA_CONS_COLUMNS dcc ON dcc.COLUMN_NAME = atc.COLUMN_NAME AND dcc.Table_Name = atc.Table_Name AND dcc.OWNER = atc.OWNER " +
    //                "LEFT JOIN ALL_CONSTRAINTS ac ON ac.CONSTRAINT_NAME = dcc.CONSTRAINT_NAME AND ac.Table_Name = atc.Table_Name AND ac.OWNER = atc.OWNER " +
    //                "WHERE " +
    //                "atc.OWNER =  '" + dbQueryProperty.getDbName() + "'" +
    //                "AND atc.TABLE_NAME = '" + tableName + "' " +
    //                "ORDER BY atc.COLUMN_ID ASC";
    //    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT " +
                "A.COLUMN_NAME AS COLNAME, " +
                "A.ORDINAL_POSITION AS COLPOSITION, " +
                "A.COLUMN_DEF AS DATADEFAULT, " +
                "(CASE WHEN A.NULLABLE = 1 THEN 'Y' ELSE 'N' END) AS NULLABLE, " +
                "A.TYPE_NAME AS DATATYPE, " +
                "A.COLUMN_SIZE AS DATALENGTH, " +
                "null AS DATAPRECISION, " +
                "A.DECIMAL_DIGITS AS DATASCALE, " +
                "(CASE WHEN B.COLUMN_NAME IS NOT NULL THEN '1' ELSE '0' END) AS COLKEY, " +
                "A.REMARKS  AS COLCOMMENT " +
                "FROM v_sys_columns A " +
                "LEFT JOIN " +
                "    v_sys_primary_keys B " +
                "    ON A.TABLE_SCHEM = B.TABLE_SCHEM " +
                "    AND A.TABLE_NAME = B.TABLE_NAME " +
                "    AND A.COLUMN_NAME = B.COLUMN_NAME " +
                "WHERE A.TABLE_SCHEM = '" + dbQueryProperty.getSid() + "' " +
                "  AND A.TABLE_NAME = '" + tableName + "' " +
                "  AND A.ORDINAL_POSITION >= 0 " +
                "ORDER BY A.ORDINAL_POSITION";
    }

    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        String schemaName = StringUtils.defaultIfBlank(dbQueryProperty.getSid(), dbQueryProperty.getUsername());
        return "SELECT " +
                "A.TABLE_NAME AS TABLENAME, " +
                "A.COLUMN_NAME AS COLNAME, " +
                "A.ORDINAL_POSITION AS COLPOSITION, " +
                "A.COLUMN_DEF AS DATADEFAULT, " +
                "(CASE WHEN A.NULLABLE = 1 THEN 'Y' ELSE 'N' END) AS NULLABLE, " +
                "A.TYPE_NAME AS DATATYPE, " +
                "A.COLUMN_SIZE AS DATALENGTH, " +
                "null AS DATAPRECISION, " +
                "A.DECIMAL_DIGITS AS DATASCALE, " +
                "(CASE WHEN B.COLUMN_NAME IS NOT NULL THEN '1' ELSE '0' END) AS COLKEY, " +
                "A.REMARKS  AS COLCOMMENT " +
                "FROM v_sys_columns A " +
                "LEFT JOIN " +
                "    v_sys_primary_keys B " +
                "    ON A.TABLE_SCHEM = B.TABLE_SCHEM " +
                "    AND A.TABLE_NAME = B.TABLE_NAME " +
                "    AND A.COLUMN_NAME = B.COLUMN_NAME " +
                "WHERE A.TABLE_SCHEM = '" + schemaName + "' " +
                "  AND A.ORDINAL_POSITION >= 0 " +
                "ORDER BY A.TABLE_NAME, A.ORDINAL_POSITION";
    }


    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        return "SELECT COUNT(*) FROM sys_class A INNER JOIN sys_namespace B ON A.RELNAMESPACE = B.OID WHERE (A.RELKIND = 'r' OR A.RELKIND = 'f') AND B.NSPNAME = '" + dbQueryProperty.getSid() + "' AND A.RELNAME = '" + tableName + "'";
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        String sid = dbQueryProperty.getSid();
        List<String> sqlList = generateCreateSql(sid, getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);
        return sqlList;
    }

    private List<String> generateCreateSql(String sid, String tableName, String tableComment, List<DbColumn> columns) {
        // 达梦在语法上与 Oracle 类似，但也有差异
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
            String tableCmt = "COMMENT ON TABLE "+ tableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
            sqlList.add(tableCmt);
        }
        for (DbColumn col : columns) {
            if (StringUtils.isNotEmpty(col.getColComment())) {
                String colCmt = "COMMENT ON COLUMN " + tableName + "." + quoteIdentifier(col.getColName())
                        + " IS '" + DatabaseUtil.escapeSingleQuotes(col.getColComment()) + "'";
                sqlList.add(colCmt);
            }
        }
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
        if (col == null || col.getDataType() == null) {
            return "VARCHAR(255)"; // 空值默认返回OSCAR通用类型
        }
        // 2. 统一格式化DM类型：转大写、去空格，消除大小写/空格导致的匹配失败
        String dmType = col.getDataType().trim().toUpperCase();
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());
        // 4. 核心类型映射逻辑（JDK 1.8传统switch语句）
        String oscarType;
        switch (dmType) {
            // 变长字符：DM VARCHAR/VARCHAR2 → OSCAR VARCHAR
            case "VARCHAR":
            case "VARCHAR2":
                oscarType = String.format("VARCHAR(%d)", length);
                break;
            // 定长字符：DM CHAR → OSCAR CHAR（至少1个字符）
            case "CHAR":
                oscarType = String.format("CHAR(%d)", Math.max(length, 1L));
                break;
            // 整数类型
            case "TINYINT":
                oscarType = "TINYINT";
                break;
            case "SMALLINT":
                oscarType = "SMALLINT";
                break;
            case "INT":
            case "INTEGER":
                oscarType = "INT"; // OSCAR中INT等价于INT4/INTEGER
                break;
            case "BIGINT":
                oscarType = "BIGINT";
                break;
            // 浮点类型
            case "FLOAT":
                oscarType = "FLOAT";
                break;
            case "DOUBLE":
                oscarType = "DOUBLE PRECISION";
                break;
            case "REAL":
                oscarType = "FLOAT"; // OSCAR中REAL是FLOAT的别名，统一返回FLOAT
                break;
            // 高精度数值类型
            case "DECIMAL":
                // 精度不能超过长度，长度默认10，精度默认0
                oscarType = String.format("DECIMAL(%d,%d)", Math.max(length, 10L), Math.min(scale, length));
                break;
            case "NUMBER":
            case "NUMERIC":
                oscarType = String.format("NUMERIC(%d,%d)", Math.max(length, 10L), Math.min(scale, length));
                break;
            // 日期时间类型
            case "DATE":
                oscarType = "DATE";
                break;
            case "TIME":
                oscarType = "TIME";
                break;
            case "DATETIME":
            case "TIMESTAMP":
                oscarType = "TIMESTAMP";
                break;
            // 大文本/二进制类型
            case "TEXT":
            case "CLOB":
                oscarType = "TEXT"; // OSCAR优先用TEXT，兼容CLOB
                break;
            case "BLOB":
                oscarType = "BLOB";
                break;
            // 二进制类型
            case "BINARY":
                oscarType = String.format("BINARY(%d)", length);
                break;
            case "VARBINARY":
                oscarType = String.format("VARBINARY(%d)", length);
                break;
            // 未匹配类型：返回标准化后的DM类型，便于排查
            default:
                oscarType = dmType;
                break;
        }
        return oscarType;
    }

    @Override
    public String tables(String sid) {
        return "SELECT " +
                "    A.RELNAME AS TABLENAME, " +
                "    C.DESCRIPTION AS TABLECOMMENT " +
                "FROM  " +
                "    sys_class A " +
                "INNER JOIN  " +
                "    sys_namespace B ON A.RELNAMESPACE = B.OID " +
                "LEFT JOIN  " +
                "sys_description C ON A.OID = C.OBJOID  " +
                "                   AND C.CLASSOID = 'sys_class'::regclass  " +
                "                   AND C.OBJSUBID = 0 " +
                "WHERE  " +
                "    (A.RELKIND = 'r' OR A.RELKIND = 'f')" +
                "    AND B.NSPNAME = '" + sid + "'";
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
                ? ", (SELECT COUNT(*) FROM sys_attribute attr WHERE attr.attrelid = A.OID AND attr.attnum > 0 " +
                        "AND NOT attr.attisdropped) AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            return "SELECT     A.RELNAME AS TABLENAME,     C.DESCRIPTION AS TABLECOMMENT" +
                    columnCountSql +
                    " FROM      sys_class A INNER JOIN      sys_namespace B ON A.RELNAMESPACE = B.OID LEFT JOIN  " +
                    "sys_description C ON A.OID = C.OBJOID                     AND C.CLASSOID = " +
                    "'sys_class'::regclass          " +
                    "           AND C.OBJSUBID = 0 WHERE      (A.RELKIND = 'r' OR A.RELKIND = 'f')     AND " +
                    "B.NSPNAME = '" +
                    dbQueryProperty.getSid() +
                    "'";
        }

        String schema = DatabaseUtil.escapeSingleQuotes(dbQueryProperty.getSid());
        return "SELECT     A.RELNAME AS TABLENAME,     C.DESCRIPTION AS TABLECOMMENT" +
                columnCountSql +
                ",     CASE WHEN A.RELKIND = 'v' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM sys_class A " +
                "INNER JOIN " +
                "sys_namespace B ON A.RELNAMESPACE = B.OID LEFT JOIN sys_description C ON A.OID = C.OBJOID    " +
                " AND " +
                "C.CLASSOID = 'sys_class'::regclass     AND C.OBJSUBID = 0 WHERE A.RELKIND IN ('r', 'f', 'v') " +
                "    AND " +
                "B.NSPNAME = '" +
                schema +
                "' ORDER BY A.RELNAME";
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

    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT OWNER, SUM(BYTES) / 1024 / 1024 AS \"usedSizeMb\" FROM DBA_SEGMENTS WHERE OWNER = '" + dbName + "' AND SEGMENT_TYPE = 'TABLE' GROUP BY OWNER";
    }

    @Override
    public String getDbName() {
        return "SELECT current_database() AS \"databaseName\"";
    }

    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            return "SELECT current_database() AS DBNAME, 2 AS TOTALLEVELS";
        } else if (level == 2) {
            // 下划线按字面前缀处理，避免把 sysapp 等业务模式当成系统模式。
            return "SELECT NSPNAME AS DBNAME, 2 AS TOTALLEVELS " +
                    "FROM sys_namespace " +
                    "WHERE NSPNAME NOT IN ('information_schema','sys_catalog','sys_toast') " +
                    "AND LEFT(NSPNAME, 4) <> 'sys_' " +
                    "ORDER BY NSPNAME";
        }
        throw new UnsupportedOperationException("OSCAR only supports database/schema levels");
    }


    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            entity.setColName(rs.getString("COLNAME"));
            entity.setDataType(rs.getString("DATATYPE"));
            entity.setDataLength(rs.getString("DATALENGTH"));
            entity.setDataPrecision(rs.getString("DATAPRECISION"));
            if (rs.getString("DATAPRECISION") != null) {
                entity.setDataLength(rs.getString("DATAPRECISION"));
            }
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
                dbQueryProperty.getPassword())) {
            return conn.isValid(0);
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
                .append(buildMergeIntoFromDual(selectedColumns, column))
                .append("INSERT (")
                .append(StringUtils.join(quotedColumns, ","))
                .append(") VALUES(")
                .append(StringUtils.join(valueHolders, ","))
                .append(")")
                .toString();
        return String.format(writeDataSqlTemplate, tableName);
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
