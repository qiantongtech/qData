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

import tech.qiantong.qdata.generator.domain.GenTableColumn;

import java.util.List;

/**
 * Business field data layer
 *
 * @author qdata
 */
public interface GenTableColumnMapper
{
    /**
     * Query column information based on table name
     *
     * @param tableName table name
     * @return column information
     */
    public List<GenTableColumn> selectDbTableColumnsByName(String tableName);

    /**
     * Query business field list
     *
     * @param tableId business field number
     * @return business field collection
     */
    public List<GenTableColumn> selectGenTableColumnListByTableId(Long tableId);

    /**
     * Add new business fields
     *
     * @param genTableColumn business field information
     * @return result
     */
    public int insertGenTableColumn(GenTableColumn genTableColumn);

    /**
     * Modify business fields
     *
     * @param genTableColumn business field information
     * @return result
     */
    public int updateGenTableColumn(GenTableColumn genTableColumn);

    /**
     * Delete business fields
     *
     * @param genTableColumns column data
     * @return result
     */
    public int deleteGenTableColumns(List<GenTableColumn> genTableColumns);

    /**
     * Delete business fields in batches
     *
     * @param ids data ID to be deleted
     * @return result
     */
    public int deleteGenTableColumnByIds(Long[] ids);
}
