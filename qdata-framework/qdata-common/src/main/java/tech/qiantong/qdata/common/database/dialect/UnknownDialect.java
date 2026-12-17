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

import org.springframework.jdbc.core.RowMapper;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.database.core.DbName;
import tech.qiantong.qdata.common.database.core.DbTable;
import tech.qiantong.qdata.common.database.exception.DataQueryException;

import java.util.List;
import java.util.Map;

/**
 * 未知 数据库方言
 *
 * @author QianTongDC
 * @date 2022-11-14
 */
public class UnknownDialect extends AbstractDbDialect {

    @Override
    public String columns(String dbName, String tableName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String columns(DbQueryProperty dbQueryProperty, String tableName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String getPkColumnNames(DbQueryProperty dbQueryProperty, String tableName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String generateCheckTableExistsSQL(DbQueryProperty dbQueryProperty, String tableName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }


    @Override
    public String buildTableNameByDbType(DbQueryProperty dbQueryProperty, String tableName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public List<String> someInternalSqlGenerator(DbQueryProperty dbQueryProperty, String tableName, String tableComment, List<DbColumn> dbColumnList) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public List<String> validateSpecification(String tableName, String tableComment, List<DbColumn> columns) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String tables(String dbName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String tables(DbQueryProperty dbQueryProperty) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String table(DbQueryProperty dbQueryProperty, String tableName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String buildQuerySqlFields(List<DbColumn> columns, String tableName, DbQueryProperty dbQueryProperty) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String buildPaginationSql(String sql, long offset, long count) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String count(String sql) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String countNew(String sql, Map<String, Object> params) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String getDataStorageSize(String dbName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String getDbName() {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String getDbName(DbName dbName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String getInsertOrUpdateSql(String tableName, String where, String tableFieldName, String tableFieldValue, String setValue) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String updateTableComment(DbQueryProperty dbQueryProperty, String tableName, String tableComment) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public RowMapper<DbColumn> columnMapper() {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public RowMapper<DbTable> tableMapper() {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String dropColumn(DbQueryProperty dbQueryProperty, String tableName, String colName) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public List<String> modifyColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public List<String> addColumn(DbQueryProperty dbQueryProperty, String tableName, DbColumn column) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public List<String> updateColKey(DbQueryProperty dbQueryProperty, String tableName, List<DbColumn> colKeyDbColumnList) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }

    @Override
    public String getColumnType(DbColumn column) {
        throw new DataQueryException("db.error.unsupported.dbtype", "Unsupported database type");
    }
}
