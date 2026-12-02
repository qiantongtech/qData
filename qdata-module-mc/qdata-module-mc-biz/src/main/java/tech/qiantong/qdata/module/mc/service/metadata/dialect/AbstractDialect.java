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

import lombok.extern.slf4j.Slf4j;
import tech.qiantong.qdata.module.mc.dal.dataobject.metadata.McDbDO;

/**
 * Abstract database dialect implementation
 * Implemented as a placeholder for other database types
 */
@Slf4j
public class AbstractDialect implements DatabaseDialect {

    @Override
    public String getStorageEngine(McDbDO mcDbDO) {
        log.info("Getting database storage engine (placeholder implementation)");
        return null;
    }

    @Override
    public Long getTableRowCount(McDbDO mcDbDO, String tableName) {
        log.info("Getting row count for table {} (placeholder implementation)", tableName);
        return 0L;
    }

    @Override
    public String getTableIndexes(McDbDO mcDbDO, String tableName) {
        log.info("Getting index information for table {} (placeholder implementation)", tableName);
        return "";
    }

    @Override
    public String getTablePartitionFields(McDbDO mcDbDO, String tableName) {
        log.info("Getting partition-column information for table {} (placeholder implementation)", tableName);
        return "";
    }

    @Override
    public boolean isColumnAutoIncrement(McDbDO mcDbDO, String tableName, String columnName) {
        log.info("Getting auto-increment information for table {} column {} (placeholder implementation)", tableName, columnName);
        return false;
    }

    @Override
    public boolean isPartitionField(McDbDO mcDbDO, String tableName, String columnName) {
        log.info("Checking whether table {} column {} is a partition column (placeholder implementation)", tableName, columnName);
        return false;
    }

    @Override
    public DbMetadata getDbMetadata(McDbDO mcDbDO) {
        return null;
    }

    @Override
    public TableMetadata getTableMetadata(McDbDO mcDbDO, String tableName) {
        log.info("Fetching metadata for table {} in batch (placeholder implementation)", tableName);
        TableMetadata metadata = new TableMetadata();
        metadata.setRowCount(getTableRowCount(mcDbDO, tableName));
        metadata.setIndexes(getTableIndexes(mcDbDO, tableName));
        metadata.setPartitionFields(getTablePartitionFields(mcDbDO, tableName));
        metadata.setTableSize(0); // Default is 0
        metadata.setStorageEngine(getStorageEngine(mcDbDO));
        return metadata;
    }

    @Override
    public ColumnMetadata getColumnMetadata(McDbDO mcDbDO, String tableName, String columnName) {
        log.info("Fetching metadata for column {} in batch (placeholder implementation)", columnName);
        ColumnMetadata metadata = new ColumnMetadata();
        metadata.setAutoIncrement(isColumnAutoIncrement(mcDbDO, tableName, columnName));
        metadata.setPartitionField(isPartitionField(mcDbDO, tableName, columnName));
        return metadata;
    }
}
