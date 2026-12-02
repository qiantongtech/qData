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

package tech.qiantong.qdata.generator.service;

import tech.qiantong.qdata.common.core.domain.entity.SysDictType;
import tech.qiantong.qdata.generator.domain.GenTable;

import java.util.List;
import java.util.Map;

/**
 * Business service layer
 *
 * @author qdata
 */
public interface IGenTableService
{
    /**
     * Query business list
     *
     * @param genTable business information
     * @return business collection
     */
    public List<GenTable> selectGenTableList(GenTable genTable);

    /**
     * Query database list
     *
     * @param genTable business information
     * @return database table collection
     */
    public List<GenTable> selectDbTableList(GenTable genTable);

    /**
     * Query database list
     *
     * @param tableNames table name group
     * @return database table collection
     */
    public List<GenTable> selectDbTableListByNames(String[] tableNames);

    /**
     * Query all table information
     *
     * @return table information collection
     */
    public List<GenTable> selectGenTableAll();

    /**
     * Query business information
     *
     * @param id business ID
     * @return business information
     */
    public GenTable selectGenTableById(Long id);

    /**
     * Modify business
     *
     * @param genTable business information
     * @return result
     */
    public void updateGenTable(GenTable genTable);

    /**
     * Delete business information
     *
     * @param tableIds table data ID to be deleted
     * @return result
     */
    public void deleteGenTableByIds(Long[] tableIds);

    /**
     * Create table
     *
     * @param sql create table statement
     * @return result
     */
    public boolean createTable(String sql);

    /**
     * Import table structure
     *
     * @param tableList import table list
     * @param operName operator
     */
    public void importGenTable(List<GenTable> tableList, String operName);

    /**
     * Preview code
     *
     * @param tableId table number
     * @return preview data list
     */
    public Map<String, String> previewCode(Long tableId);

    /**
     * Generate code (download method)
     *
     * @param tableName table name
     * @return data
     */
    public byte[] downloadCode(String tableName);

    /**
     * Generate code (custom path)
     *
     * @param tableName table name
     * @return data
     */
    public void generatorCode(String tableName);

    /**
     * Sync database
     *
     * @param tableName table name
     */
    public void synchDb(String tableName);

    /**
     * Generate codes in batches (download method)
     *
     * @param tableNames table array
     * @return data
     */
    public byte[] downloadCode(String[] tableNames);

    /**
     * Modify and save parameter verification
     *
     * @param genTable business information
     */
    public void validateEdit(GenTable genTable);

    /**
     * Batch generation of dictionary enumeration classes (download method)
     *
     * @param dictTypesList dictionary type array
     * @return data
     */
    byte[] downloadEnums(List<SysDictType> dictTypesList);
}
