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

import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;
import tech.qiantong.qdata.common.database.utils.DatabaseUtil;
import tech.qiantong.qdata.common.enums.Gbase8sColumnTypeEnum;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * GBase 8s 数据库方言
 *
 * @author QianTongDC
 * @date 2024-XX-XX
 */
public class GBase8sDialect extends AbstractDbDialect {

    @Override
    public String getPrimaryKeys(DbQueryProperty property) {
        // GBase 8s 的索引目录以 part1 至 part16 保存键顺序，负值表示降序列。
        StringBuilder keyColumns = new StringBuilder();
        StringBuilder keyPosition = new StringBuilder("CASE");
        for (int position = 1; position <= 16; position++) {
            if (position > 1) {
                keyColumns.append(", ");
            }
            keyColumns.append("ABS(i.part").append(position).append(")");
            keyPosition.append(" WHEN c.colno = ABS(i.part").append(position)
                    .append(") THEN ").append(position);
        }
        keyPosition.append(" END");
        return "SELECT t.tabname AS TABLENAME, c.colname AS COLNAME " +
                "FROM systables t JOIN sysconstraints k ON k.tabid = t.tabid AND k.constrtype = 'P' " +
                "JOIN sysindexes i ON i.tabid = k.tabid AND i.idxname = k.idxname " +
                "JOIN syscolumns c ON c.tabid = t.tabid AND c.colno IN (" + keyColumns + ") " +
                "WHERE t.owner = COALESCE(NULLIF(:dbName, ''), :username) " +
                "AND t.tabname IN (:tableNames) ORDER BY t.tabname, " + keyPosition;
    }

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.gbasedbt.jdbc.Driver";
    }

    @Override
    protected String fromStandardDefaultFunction(String defaultValue) {
        if ("CURRENT_DATE".equalsIgnoreCase(defaultValue)) {
            return "TODAY";
        }
        if ("SYSDATE".equalsIgnoreCase(defaultValue)) {
            return "TODAY";
        }
        if ("SYSTIMESTAMP".equalsIgnoreCase(defaultValue)) {
            return "CURRENT YEAR TO FRACTION(5)";
        }
        if ("SYS_GUID".equalsIgnoreCase(defaultValue)) {
            return "SYS_GUID()";
        }
        if ("CURRENT_TIME".equalsIgnoreCase(defaultValue)) {
            return "CURRENT HOUR TO SECOND";
        }
        return defaultValue;
    }

    public static final String VALIDATION_QUERY = "SELECT FIRST 1 1 FROM systables";

    @Override
    public DbColumn toStandardColumn(DbColumn column) {
        return toStandardColumn(column, Gbase8sColumnTypeEnum.convertToDmType(column == null ? null : column.getDataType()));
    }

    /**
     * 查询表字段信息（默认public模式）
     */
    @Override
    public String columns(String dbName, String tableName) {
        String normalizedTableName = normalizeTableName(tableName);
        return "SELECT " +
                "c.colname AS COLNAME, " +
                "CASE " +
                "WHEN c.coltype = 2061 THEN 'IDSSECURITYLABEL' " +
                "WHEN MOD(c.coltype, 256) = 0  THEN 'CHAR' " +
                "WHEN MOD(c.coltype, 256) = 1  THEN 'SMALLINT' " +
                "WHEN MOD(c.coltype, 256) = 2  THEN 'INTEGER' " +
                "WHEN MOD(c.coltype, 256) = 3  THEN 'FLOAT' " +
                "WHEN MOD(c.coltype, 256) = 4  THEN 'SMALLFLOAT' " +
                "WHEN MOD(c.coltype, 256) = 5  THEN 'DECIMAL' " +
                "WHEN MOD(c.coltype, 256) = 6  THEN 'SERIAL' " +
                "WHEN MOD(c.coltype, 256) = 7  THEN 'DATE' " +
                "WHEN MOD(c.coltype, 256) = 8  THEN 'MONEY' " +
                "WHEN MOD(c.coltype, 256) = 10 THEN 'DATETIME' " +
                "WHEN MOD(c.coltype, 256) = 11 THEN 'NVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 12 THEN 'TEXT' " +
                "WHEN MOD(c.coltype, 256) = 13 THEN 'VARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 14 THEN 'INTERVAL' " +
                "WHEN MOD(c.coltype, 256) = 15 THEN 'NCHAR' " +
                "WHEN MOD(c.coltype, 256) = 16 THEN 'NVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 17 THEN 'INT8' " +
                "WHEN MOD(c.coltype, 256) = 18 THEN 'SERIAL8' " +
                "WHEN MOD(c.coltype, 256) = 19 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 40 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 41 THEN 'BSON' " +
                "WHEN MOD(c.coltype, 256) = 43 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 45 THEN 'BOOLEAN' " +
                "WHEN MOD(c.coltype, 256) = 52 THEN 'BIGINT' " +
                "WHEN MOD(c.coltype, 256) = 53 THEN 'BIGSERIAL' " +
                "ELSE 'UNKNOWN(' || c.coltype || ')' " +
                "END AS DATATYPE, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST((c.collength - MOD(c.collength, 256)) / 256 AS INTEGER) ELSE c.collength END AS DATALENGTH, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST((c.collength - MOD(c.collength, 256)) / 256 AS INTEGER) ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST(MOD(c.collength, 256) AS INTEGER) ELSE NULL END AS DATASCALE, " +
                "CASE WHEN EXISTS (SELECT 1 FROM sysconstraints sc JOIN sysindexes si ON si.tabid = sc.tabid AND si.idxname = sc.idxname WHERE sc.tabid = c.tabid AND sc.constrtype = 'P' AND c.colno IN (ABS(si.part1), ABS(si.part2), ABS(si.part3), ABS(si.part4), ABS(si.part5), ABS(si.part6), ABS(si.part7), ABS(si.part8), ABS(si.part9), ABS(si.part10), ABS(si.part11), ABS(si.part12), ABS(si.part13), ABS(si.part14), ABS(si.part15), ABS(si.part16))) THEN 1 ELSE 0 END AS COLKEY, " +
                "CASE WHEN MOD(c.coltype, 512) >= 256 THEN 0 ELSE 1 END AS NULLABLE, " +
                "c.colno AS COLPOSITION, " +
                "NVL((SELECT FIRST 1 sd.default FROM sysdefaults sd WHERE sd.tabid = c.tabid AND sd.colno = c.colno), '') AS DATADEFAULT, " +
                "NVL((SELECT FIRST 1 scc.comments FROM syscolcomms scc WHERE scc.tabid = c.tabid AND scc.colno = c.colno), '') AS COLCOMMENT " +
                "FROM syscolumns c " +
                "JOIN systables t ON c.tabid = t.tabid " +
                "WHERE t.tabname = '" + normalizedTableName + "' " +
                "AND t.owner = '" + dbName + "' " +
                "AND t.tabtype = 'T' " +
                "AND t.tabname NOT LIKE 'sys%' " +
                "ORDER BY c.colno";
    }

    /**
     * 查询表或视图字段信息（指定模式）
     */
    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        String owner = ownerOf(dbQueryProperty);
        String normalizedTableName = normalizeTableName(tableName);
        return "SELECT " +
                "c.colname AS COLNAME, " +
                "CASE " +
                "WHEN c.coltype = 2061 THEN 'IDSSECURITYLABEL' " +
                "WHEN MOD(c.coltype, 256) = 0  THEN 'CHAR' " +
                "WHEN MOD(c.coltype, 256) = 1  THEN 'SMALLINT' " +
                "WHEN MOD(c.coltype, 256) = 2  THEN 'INTEGER' " +
                "WHEN MOD(c.coltype, 256) = 3  THEN 'FLOAT' " +
                "WHEN MOD(c.coltype, 256) = 4  THEN 'SMALLFLOAT' " +
                "WHEN MOD(c.coltype, 256) = 5  THEN 'DECIMAL' " +
                "WHEN MOD(c.coltype, 256) = 6  THEN 'SERIAL' " +
                "WHEN MOD(c.coltype, 256) = 7  THEN 'DATE' " +
                "WHEN MOD(c.coltype, 256) = 8  THEN 'MONEY' " +
                "WHEN MOD(c.coltype, 256) = 10 THEN 'DATETIME' " +
                "WHEN MOD(c.coltype, 256) = 11 THEN 'NVARCHAR' " + // NVARCHAR/NVARCHAR2
                "WHEN MOD(c.coltype, 256) = 12 THEN 'TEXT' " +
                "WHEN MOD(c.coltype, 256) = 13 THEN 'VARCHAR' " + // VARCHAR/VARCHAR2
                "WHEN MOD(c.coltype, 256) = 14 THEN 'INTERVAL' " +
                "WHEN MOD(c.coltype, 256) = 15 THEN 'NCHAR' " +
                "WHEN MOD(c.coltype, 256) = 16 THEN 'NVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 17 THEN 'INT8' " +
                "WHEN MOD(c.coltype, 256) = 18 THEN 'SERIAL8' " +
                "WHEN MOD(c.coltype, 256) = 19 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 40 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 41 THEN 'BSON' " +  // 也包含JSON/BSON
                "WHEN MOD(c.coltype, 256) = 43 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 45 THEN 'BOOLEAN' " +
                "WHEN MOD(c.coltype, 256) = 52 THEN 'BIGINT' " +
                "WHEN MOD(c.coltype, 256) = 53 THEN 'BIGSERIAL' " +
                "ELSE 'UNKNOWN(' || c.coltype || ')' " +
                "END AS DATATYPE, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST((c.collength - MOD(c.collength, 256)) / 256 AS INTEGER) ELSE c.collength END AS DATALENGTH, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST((c.collength - MOD(c.collength, 256)) / 256 AS INTEGER) ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST(MOD(c.collength, 256) AS INTEGER) ELSE NULL END AS DATASCALE, " +
                "CASE WHEN EXISTS (SELECT 1 FROM sysconstraints sc JOIN sysindexes si ON si.tabid = sc.tabid AND si.idxname = sc.idxname WHERE sc.tabid = c.tabid AND sc.constrtype = 'P' AND c.colno IN (ABS(si.part1), ABS(si.part2), ABS(si.part3), ABS(si.part4), ABS(si.part5), ABS(si.part6), ABS(si.part7), ABS(si.part8), ABS(si.part9), ABS(si.part10), ABS(si.part11), ABS(si.part12), ABS(si.part13), ABS(si.part14), ABS(si.part15), ABS(si.part16))) THEN 1 ELSE 0 END AS COLKEY, " +
                "CASE WHEN MOD(c.coltype, 512) >= 256 THEN 0 ELSE 1 END AS NULLABLE, " +
                "c.colno AS COLPOSITION, " +
                "NVL((SELECT FIRST 1 sd.default FROM sysdefaults sd WHERE sd.tabid = c.tabid AND sd.colno = c.colno), '') AS DATADEFAULT, " +
                "NVL((SELECT FIRST 1 scc.comments FROM syscolcomms scc WHERE scc.tabid = c.tabid AND scc.colno = c.colno), '') AS COLCOMMENT " +
                "FROM syscolumns c " +
                "JOIN systables t ON c.tabid = t.tabid " +
                "WHERE t.tabname = '" + normalizedTableName + "' " +
                "AND t.owner = '" + owner + "' " +
                // syscolumns 同时记录普通表和视图的列定义；这里不能限制为 T，
                // 否则通过数据集成表输入选择视图时无法读取字段。
                "AND t.tabtype IN ('T', 'V') " +
                "AND t.tabname NOT LIKE 'sys%' " +
                "ORDER BY c.colno";
    }

    /**
     * 批量查询指定模式下所有表字段信息
     */
    @Override
    public String getDbColumns(DbQueryProperty dbQueryProperty) {
        String owner = ownerOf(dbQueryProperty);
        return "SELECT " +
                "t.tabname AS TABLENAME, " +
                "c.colname AS COLNAME, " +
                "CASE " +
                "WHEN c.coltype = 2061 THEN 'IDSSECURITYLABEL' " +
                "WHEN MOD(c.coltype, 256) = 0  THEN 'CHAR' " +
                "WHEN MOD(c.coltype, 256) = 1  THEN 'SMALLINT' " +
                "WHEN MOD(c.coltype, 256) = 2  THEN 'INTEGER' " +
                "WHEN MOD(c.coltype, 256) = 3  THEN 'FLOAT' " +
                "WHEN MOD(c.coltype, 256) = 4  THEN 'SMALLFLOAT' " +
                "WHEN MOD(c.coltype, 256) = 5  THEN 'DECIMAL' " +
                "WHEN MOD(c.coltype, 256) = 6  THEN 'SERIAL' " +
                "WHEN MOD(c.coltype, 256) = 7  THEN 'DATE' " +
                "WHEN MOD(c.coltype, 256) = 8  THEN 'MONEY' " +
                "WHEN MOD(c.coltype, 256) = 10 THEN 'DATETIME' " +
                "WHEN MOD(c.coltype, 256) = 11 THEN 'NVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 12 THEN 'TEXT' " +
                "WHEN MOD(c.coltype, 256) = 13 THEN 'VARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 14 THEN 'INTERVAL' " +
                "WHEN MOD(c.coltype, 256) = 15 THEN 'NCHAR' " +
                "WHEN MOD(c.coltype, 256) = 16 THEN 'NVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 17 THEN 'INT8' " +
                "WHEN MOD(c.coltype, 256) = 18 THEN 'SERIAL8' " +
                "WHEN MOD(c.coltype, 256) = 19 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 40 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 41 THEN 'BSON' " +
                "WHEN MOD(c.coltype, 256) = 43 THEN 'LVARCHAR' " +
                "WHEN MOD(c.coltype, 256) = 45 THEN 'BOOLEAN' " +
                "WHEN MOD(c.coltype, 256) = 52 THEN 'BIGINT' " +
                "WHEN MOD(c.coltype, 256) = 53 THEN 'BIGSERIAL' " +
                "ELSE 'UNKNOWN(' || c.coltype || ')' " +
                "END AS DATATYPE, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST((c.collength - MOD(c.collength, 256)) / 256 AS INTEGER) ELSE c.collength END AS DATALENGTH, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST((c.collength - MOD(c.collength, 256)) / 256 AS INTEGER) ELSE NULL END AS DATAPRECISION, " +
                "CASE WHEN MOD(c.coltype, 256) IN (5, 8) THEN CAST(MOD(c.collength, 256) AS INTEGER) ELSE NULL END AS DATASCALE, " +
                "CASE WHEN EXISTS (SELECT 1 FROM sysconstraints sc JOIN sysindexes si ON si.tabid = sc.tabid AND si.idxname = sc.idxname WHERE sc.tabid = c.tabid AND sc.constrtype = 'P' AND c.colno IN (ABS(si.part1), ABS(si.part2), ABS(si.part3), ABS(si.part4), ABS(si.part5), ABS(si.part6), ABS(si.part7), ABS(si.part8), ABS(si.part9), ABS(si.part10), ABS(si.part11), ABS(si.part12), ABS(si.part13), ABS(si.part14), ABS(si.part15), ABS(si.part16))) THEN 1 ELSE 0 END AS COLKEY, " +
                "CASE WHEN MOD(c.coltype, 512) >= 256 THEN 0 ELSE 1 END AS NULLABLE, " +
                "c.colno AS COLPOSITION, " +
                "TRIM(NVL((SELECT FIRST 1 sd.default FROM sysdefaults sd WHERE sd.tabid = c.tabid AND sd.colno = c.colno), '')) AS DATADEFAULT, " +
                "NVL((SELECT FIRST 1 scc.comments FROM syscolcomms scc WHERE scc.tabid = c.tabid AND scc.colno = c.colno), '') AS COLCOMMENT " +
                "FROM syscolumns c " +
                "JOIN systables t ON c.tabid = t.tabid " +
                "WHERE t.owner = '" + owner + "' " +
                "AND t.tabtype = 'T' " +
                "AND t.tabname NOT LIKE 'sys%' " +
                "ORDER BY t.tabname, c.colno";
    }

    /**
     * 构建带模式的表名
     */
    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        return getTableName(dbQueryProperty, tableName);
    }

    /**
     * 生成检查表是否存在的SQL
     */
    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        String owner = ownerOf(dbQueryProperty);
        return "SELECT COUNT(1) FROM systables " +
                "WHERE tabname = '" + normalizeTableName(tableName) + "' " +
                "AND owner = '" + owner + "' " +
                "AND tabtype = 'T' " +
                "AND tabname NOT LIKE 'sys%'";
    }

    /**
     * 生成建表SQL
     */
    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        return generateGBase8sCreateSql(getTableName(dbQueryProperty, tableName), tableComment, dbColumnList);
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> errors = new ArrayList<>();
        if (StringUtils.isBlank(tableName)) {
            errors.add("表名不能为空");
        }
        if (columns == null || columns.isEmpty()) {
            errors.add("表必须至少包含一个字段");
            return errors;
        }
        boolean hasPk = false;
        for (DbColumn column : columns) {
            if (column == null || StringUtils.isBlank(column.getColName())) {
                errors.add("存在空字段名");
                continue;
            }
            if (Boolean.TRUE.equals(column.getColKey())) {
                hasPk = true;
            }
        }
        if (!hasPk) {
            errors.add("建议为表 " + tableName + " 设置主键");
        }
        return errors;
    }

    @Override
    public Boolean validConnection(DataSource dataSource, DbQueryProperty dbQueryProperty) {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(VALIDATION_QUERY)) {
            return rs.next();
        } catch (SQLException e) {
            throw new DataQueryException("数据库连接失败，稍后重试");
        }
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        return "COMMENT ON TABLE " + getTableName(dbQueryProperty, tableName)
                + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
    }

    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        return "ALTER TABLE " + getTableName(dbQueryProperty, tableName) + " DROP COLUMN " + colName;
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" MODIFY ")
                .append(column.getColName()).append(" ")
                .append(mapGBase8sColumnType(column));
        if (!Boolean.TRUE.equals(column.getNullable())) {
            sql.append(" NOT NULL");
        }
        if (StringUtils.isNotBlank(column.getDataDefault())) {
            sql.append(" DEFAULT ").append(wrapDefault(column.getDataDefault(), column.getDataType()));
        }
        sqlList.add(sql.toString());
        if (StringUtils.isNotBlank(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + column.getColName()
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }
        return sqlList;
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        // 已有表新增必填字段且没有默认值时，历史数据无法满足非空约束。
        if (!Boolean.TRUE.equals(column.getNullable()) && StringUtils.isBlank(column.getDataDefault())) {
            throw new DataQueryException("增量发布失败:字段 " + column.getColName() + " 为必填且无默认值,已有表不允许直接新增 NOT NULL 列");
        }
        StringBuilder sql = new StringBuilder();
        sql.append("ALTER TABLE ").append(fullTableName).append(" ADD ")
                .append(column.getColName()).append(" ")
                .append(mapGBase8sColumnType(column));
        if (StringUtils.isNotBlank(column.getDataDefault())) {
            sql.append(" DEFAULT ").append(wrapDefault(column.getDataDefault(), column.getDataType()));
        }
        if (!Boolean.TRUE.equals(column.getNullable())) {
            sql.append(" NOT NULL");
        }
        sqlList.add(sql.toString());
        if (StringUtils.isNotBlank(column.getColComment())) {
            sqlList.add("COMMENT ON COLUMN " + fullTableName + "." + column.getColName()
                    + " IS '" + DatabaseUtil.escapeSingleQuotes(column.getColComment()) + "'");
        }
        return sqlList;
    }

    @Override
    public List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList) {
        List<String> sqlList = new ArrayList<>();
        String fullTableName = getTableName(dbQueryProperty, tableName);
        String constraintName = primaryKeyName(tableName);
        sqlList.add("ALTER TABLE " + fullTableName + " DROP CONSTRAINT " + constraintName);
        if (colKeyDbColumnList != null && !colKeyDbColumnList.isEmpty()) {
            StringBuilder addSql = new StringBuilder();
            addSql.append("ALTER TABLE ").append(fullTableName).append(" ADD CONSTRAINT ").append(constraintName).append(" PRIMARY KEY (");
            for (int i = 0; i < colKeyDbColumnList.size(); i++) {
                if (i > 0) {
                    addSql.append(", ");
                }
                addSql.append(colKeyDbColumnList.get(i).getColName());
            }
            addSql.append(")");
            sqlList.add(addSql.toString());
        }
        return sqlList;
    }

    @Override
    public String getColumnType(DbColumn column) {
        String columnType = mapGBase8sColumnType(column);
        int idx = columnType.indexOf('(');
        return idx > 0 ? columnType.substring(0, idx) : columnType;
    }

    /**
     * 生成GBase 8s建表语句（含注释）
     */
    private List<String> generateGBase8sCreateSql(String tableName, String tableComment, List<DbColumn> columns) {
        List<String> sqlList = new ArrayList<>();
        StringBuilder createSql = new StringBuilder();

        createSql.append("CREATE TABLE ").append(tableName).append(" (");
        List<String> pkList = new ArrayList<>();

        for (DbColumn col : columns) {
            createSql.append("\n  ").append(col.getColName()).append(" ");
            createSql.append(mapGBase8sColumnType(col));

            if (!Boolean.TRUE.equals(col.getNullable())) {
                createSql.append(" NOT NULL");
            }
            if (StringUtils.isNotEmpty(col.getDataDefault())) {
                createSql.append(" DEFAULT ").append(wrapDefault(col.getDataDefault(), col.getDataType()));
            }
            if (Boolean.TRUE.equals(col.getColKey())) {
                pkList.add(col.getColName());
            }
            createSql.append(",");
        }

        // 移除最后一个逗号
        if (createSql.lastIndexOf(",") == createSql.length() - 1) {
            createSql.deleteCharAt(createSql.length() - 1);
        }

        // 添加主键
        if (!pkList.isEmpty()) {
            createSql.append(",\n  CONSTRAINT ").append(primaryKeyName(tableName)).append(" PRIMARY KEY(");
            createSql.append(String.join(",", pkList));
            createSql.append(")");
        }

        createSql.append("\n) LOCK MODE ROW");
        sqlList.add(createSql.toString());

        // 表注释
        if (StringUtils.isNotEmpty(tableComment)) {
            String tableCmt = "COMMENT ON TABLE " + tableName + " IS '" + DatabaseUtil.escapeSingleQuotes(tableComment) + "'";
            sqlList.add(tableCmt);
        }

        // 字段注释
        for (DbColumn col : columns) {
            if (StringUtils.isNotEmpty(col.getColComment())) {
                String colCmt = "COMMENT ON COLUMN " + tableName + "." + col.getColName()
                        + " IS '" + DatabaseUtil.escapeSingleQuotes(col.getColComment()) + "'";
                sqlList.add(colCmt);
            }
        }

        return sqlList;
    }

    /**
     * 映射GBase 8s数据类型
     */
    private static String mapGBase8sColumnType(DbColumn col) {
        String type = col.getDataType().toUpperCase(Locale.ROOT);
        Long length = DatabaseUtil.getStringToLong(col.getDataLength());
        Long precision = DatabaseUtil.getStringToLong(col.getDataPrecision());
        Long scale = DatabaseUtil.getStringToLong(col.getDataScale());
        Long effectivePrecision = precision != null ? precision : length;

        switch (type) {
            // 字符串类型
            case "VARCHAR":
            case "VARCHAR2":
                if (length == null || length < 1) {
                    return "VARCHAR(255)";
                }
                return "VARCHAR(" + length + ")";
            case "CHAR":
                return "CHAR(" + (length != null ? length : 1) + ")";
            case "NCHAR":
                return "NCHAR(" + (length != null ? length : 1) + ")";
            case "NVARCHAR":
            case "NVARCHAR2":
                if (length == null || length < 1) {
                    return "NVARCHAR(255)";
                }
                return "NVARCHAR(" + length + ")";
            case "LVARCHAR":
                if (length == null || length < 1) {
                    return "LVARCHAR(2048)";
                }
                return "LVARCHAR(" + length + ")";
            case "TEXT":
                return "TEXT";
            case "CLOB":
                return "CLOB";
            // 整数类型
            case "SMALLINT":
                return "SMALLINT";
            case "INTEGER":
            case "INT":
                return "INTEGER";
            case "BIGINT":
                return "BIGINT";
            case "INT8":
                return "INT8";
            case "SERIAL":
                return "SERIAL";
            case "SERIAL8":
                return "SERIAL8";
            case "BIGSERIAL":
                return "BIGSERIAL";
            // 浮点类型
            case "REAL":
                return "REAL";
            case "SMALLFLOAT":
                return "SMALLFLOAT";
            case "FLOAT":
                return "FLOAT";
            case "DOUBLE PRECISION":
                return "DOUBLE PRECISION";
            // 精确数值
            case "DECIMAL":
                return "DECIMAL(" + (effectivePrecision != null ? effectivePrecision : 10) + "," + (scale != null ? scale : 0) + ")";
            case "NUMERIC":
                return "NUMERIC(" + (effectivePrecision != null ? effectivePrecision : 10) + "," + (scale != null ? scale : 0) + ")";
            case "MONEY":
                return "MONEY(" + (effectivePrecision != null ? effectivePrecision : 16) + "," + (scale != null ? scale : 2) + ")";
            // 布尔
            case "BOOLEAN":
                return "BOOLEAN";
            // 日期时间
            case "DATE":
                return "DATE";
            case "DATETIME":
                return "DATETIME YEAR TO FRACTION(3)";
            case "TIMESTAMP":
                return "DATETIME YEAR TO FRACTION(3)";
            case "INTERVAL":
                return "INTERVAL HOUR TO FRACTION(3)";
            // 二进制
            case "BYTE":
                return "BYTE";
            case "BLOB":
                return "BLOB";
            // JSON
            case "JSON":
                return "JSON";
            case "BSON":
                return "BSON";
            default:
                return type;
        }
    }

    /**
     * 查询指定数据库下的表（默认public模式）
     */
    @Override
    public String tables(String dbName) {
        return "SELECT " +
                "t.tabname AS TABLENAME, " +
                "'' AS TABLECOMMENT " +
                "FROM systables t " +
                "WHERE t.tabtype = 'T' " +
                "AND t.owner = '" + dbName + "' " +
                "AND t.tabname NOT LIKE 'sys%' " +
                "ORDER BY t.tabname";
    }

    /**
     * 查询指定模式下的表
     */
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
                ? ", t.ncols AS COLUMNCOUNT"
                : "";
        if (!includeView) {
            String owner = StringUtils.isNotEmpty(dbQueryProperty.getDbName()) ? dbQueryProperty.getDbName() : dbQueryProperty.getUsername();
            owner = DatabaseUtil.escapeSingleQuotes(owner);

            return "SELECT t.tabname AS TABLENAME,NVL(c.comments, '') AS TABLECOMMENT" +
                    columnCountSql +
                    " FROM systables t LEFT JOIN syscomments c ON t.tabname = c.tabname   WHERE  t.tabtype = 'T' " +
                    "AND t.owner = " +
                    "'" +
                    owner +
                    "' AND t.tabname NOT LIKE 'sys%' ORDER BY t.created desc";
        }

        String owner = StringUtils.isNotEmpty(dbQueryProperty.getDbName())
                ? dbQueryProperty.getDbName() : dbQueryProperty.getUsername();
        owner = DatabaseUtil.escapeSingleQuotes(owner);
        return "SELECT t.tabname AS TABLENAME, NVL(c.comments, '') AS TABLECOMMENT" +
                columnCountSql +
                ", CASE WHEN t.tabtype = 'V' THEN 'VIEW' ELSE 'TABLE' END AS TABLETYPE FROM systables t LEFT " +
                "JOIN " +
                "syscomments c ON t.tabname = c.tabname WHERE t.tabtype IN ('T', 'V') AND t.owner = '" +
                owner +
                "' AND t.tabname NOT LIKE 'sys%' ORDER BY t.tabname";
    }



    /**
     * 构建查询字段的SQL
     */
    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        String owner = StringUtils.isNotEmpty(dbQueryProperty.getDbName()) ? dbQueryProperty.getDbName() : dbQueryProperty.getUsername();
        if (columns == null || columns.isEmpty()) {
            return "SELECT * FROM " + owner + "." + tableName;
        }

        String fields = columns.stream()
                .map(DbColumn::getColName)
                .collect(Collectors.joining(", "));

        return "SELECT " + fields + " FROM " + owner + "." + tableName;
    }

    /**
     * 构建分页SQL（GBase 8s使用SKIP/LIMIT语法）
     */
    @Override
    public String buildPaginationSql(String originalSql, long offset, long count) {
        if (StringUtils.startsWithIgnoreCase(originalSql.trim(), "SELECT ")) {
            return "SELECT SKIP " + offset + " FIRST " + count + " " + originalSql.trim().substring(7);
        }
        return originalSql;
    }

    /**
     * 获取数据库存储大小
     */
    @Override
    public String getDataStorageSize(String dbName) {
        return "SELECT (SUM(pagesize * npages) / 1024 / 1024) AS used_size_mb FROM syschunks WHERE dbsname = '" + dbName + "'";
    }

    /**
     * 获取当前数据库名
     */
    @Override
    public String getDbName() {
        return "SELECT DBINFO('dbname') AS current_database";
    }

    /**
     * 分级获取数据库/模式名称
     */
    @Override
    public String getDbName(DbName dbName) {
        int level = dbName == null ? 1 : dbName.getLevel() + 1;
        if (level == 1) {
            // 仅排除内置管理库，不按 sys 前缀误过滤业务库。
            return "SELECT name AS DBNAME, 1 AS TOTALLEVELS FROM sysdatabases " +
                    "WHERE name NOT IN ('sysmaster','sysutils','sysuser','sysadmin') ORDER BY name";
        } else if (level == 2) {
            return "SELECT DISTINCT owner AS DBNAME, 2 AS TOTALLEVELS FROM systables " +
                    "WHERE tabtype = 'T' " +
                    "AND owner NOT LIKE 'sys%' " +
                    "AND owner <> 'informix' " +
                    "ORDER BY owner";
        }
        throw new UnsupportedOperationException("仅支持 level=1/2");
    }

    @Override
    public RowMapper<DbName> firstLevelMapper(int level) {
        return (ResultSet rs, int rowNum) -> DbName.builder()
                .dbName(StringUtils.trim(rs.getString(1)))
                .level(level)
                .totalLevels(rs.getInt(2))
                .children(null)
                .build();
    }

    /**
     * 生成新增或更新SQL（GBase 8s支持MERGE语法）
     */
    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        String sql = "MERGE INTO {tableName} t USING (SELECT 1 FROM dual) s ON ({where}) " +
                "WHEN MATCHED THEN UPDATE SET {setValue} " +
                "WHEN NOT MATCHED THEN INSERT ({tableFieldName}) VALUES ({tableFieldValue})";
        return sql.replace("{tableName}", tableName)
                .replace("{where}", where)
                .replace("{tableFieldName}", tableFieldName)
                .replace("{tableFieldValue}", tableFieldValue)
                .replace("{setValue}", setValue);
    }

    /**
     * 字段映射器
     */
    @Override
    public RowMapper<DbColumn> columnMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbColumn entity = new DbColumn();
            if (DatabaseUtil.hasColumn(rs, "tablename")) {
                entity.setTableName(rs.getString("tablename"));
            }
            entity.setColName(rs.getString("colname"));
            entity.setDataType(rs.getString("datatype"));
            entity.setDataLength(rs.getString("datalength"));
            entity.setDataPrecision(rs.getString("dataprecision"));
            entity.setDataScale(rs.getString("datascale"));
            entity.setColKey(rs.getBoolean("colkey"));
            entity.setNullable(rs.getBoolean("nullable"));
            entity.setColPosition(rs.getInt("colposition"));
            entity.setDataDefault(rs.getString("datadefault"));
            entity.setColComment(rs.getString("colcomment"));
            return entity;
        };
    }

    /**
     * 表映射器
     */
    @Override
    public RowMapper<DbTable> tableMapper() {
        return (ResultSet rs, int rowNum) -> {
            DbTable entity = new DbTable();
            entity.setTableName(rs.getString("tablename"));
            entity.setTableComment(rs.getString("tablecomment"));
            // 未开启统计时结果集没有该列；SQL NULL 不能映射成零。
            if (DatabaseUtil.hasColumn(rs, "COLUMNCOUNT")) {
                int columnCount = rs.getInt("COLUMNCOUNT");
                entity.setColumnCount(rs.wasNull() ? null : columnCount);
            }
            return entity;
        };
    }

    /**
     * 获取带命名空间的表名
     */
    @Override
    public String getTableName(DbQueryProperty property, String tableName) {
        return ownerOf(property) + "." + tableName;
    }

    private static String normalizeTableName(String tableName) {
        return tableName == null ? null : tableName.toLowerCase(Locale.ROOT);
    }

    private static String ownerOf(DbQueryProperty dbQueryProperty) {
        String owner = StringUtils.isNotEmpty(dbQueryProperty.getDbName()) ? dbQueryProperty.getDbName() : dbQueryProperty.getUsername();
        return owner == null ? "" : owner;
    }

    private static String wrapDefault(String def, String logicType) {
        String d = def == null ? "" : def.trim();
        String up = d.toUpperCase(Locale.ROOT);
        if (up.equals("NULL") || up.startsWith("CURRENT") || up.equals("TODAY") || up.equals("NOW") || up.equals("SYSDATE")
                || isDefaultFunctionExpression(d)) {
            return d;
        }
        if (isNumericType(logicType)) {
            return d;
        }
        return "'" + DatabaseUtil.escapeSingleQuotes(d) + "'";
    }

    private static boolean isNumericType(String logicType) {
        if (logicType == null) {
            return false;
        }
        switch (logicType.trim().toUpperCase(Locale.ROOT)) {
            case "TINYINT":
            case "SMALLINT":
            case "INT":
            case "INTEGER":
            case "BIGINT":
            case "DECIMAL":
            case "NUMERIC":
            case "NUMBER":
            case "FLOAT":
            case "DOUBLE":
            case "REAL":
                return true;
            default:
                return false;
        }
    }

    @Override
    public String quoteIdentifier(String identifier) {
        return identifier;
    }

    private static String primaryKeyName(String tableName) {
        String name = "pk_" + (tableName == null ? "table" : tableName.replaceAll("[^a-zA-Z0-9_]", "_"));
        return name.length() > 128 ? name.substring(0, 128) : name;
    }
}
