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

package tech.qiantong.qdata.generator.mapper;

import tech.qiantong.qdata.generator.domain.GenTable;

import java.util.List;

/**
 * Business data layer
 *
 * @author qdata
 */
public interface GenTableMapper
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
     * Query table ID business information
     *
     * @param id business ID
     * @return business information
     */
    public GenTable selectGenTableById(Long id);

    /**
     * Query table name business information
     *
     * @param tableName table name
     * @return business information
     */
    public GenTable selectGenTableByName(String tableName);

    /**
     * New business
     *
     * @param genTable business information
     * @return result
     */
    public int insertGenTable(GenTable genTable);

    /**
     * Modify business
     *
     * @param genTable business information
     * @return result
     */
    public int updateGenTable(GenTable genTable);

    /**
     * Delete businesses in batches
     *
     * @param ids data ID to be deleted
     * @return result
     */
    public int deleteGenTableByIds(Long[] ids);

    /**
     * Create table
     *
     * @param sql table structure
     * @return result
     */
    public int createTable(String sql);
}
