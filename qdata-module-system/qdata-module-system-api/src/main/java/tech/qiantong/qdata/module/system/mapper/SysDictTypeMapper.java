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

package tech.qiantong.qdata.module.system.mapper;

import tech.qiantong.qdata.common.core.domain.entity.SysDictType;

import java.util.List;

/**
 * Dictionary table data layer
 *
 * @author qdata
 */
public interface SysDictTypeMapper
{
    /**
     * Query dictionary types with pagination by conditions
     *
     * @param dictType dictionary type information
     * @return dictionary type collection
     */
    public List<SysDictType> selectDictTypeList(SysDictType dictType);

    /**
     * Query all dictionary types
     *
     * @return dictionary type collection
     */
    public List<SysDictType> selectDictTypeAll();

    /**
     * Query information by dictionary type ID
     *
     * @param dictId dictionary type ID
     * @return dictionary type
     */
    public SysDictType selectDictTypeById(Long dictId);

    /**
     * Query information by dictionary type
     *
     * @param dictType dictionary type
     * @return dictionary type
     */
    public SysDictType selectDictTypeByType(String dictType);

    /**
     * Delete dictionary information by dictionary ID
     *
     * @param dictId dictionary ID
     * @return result
     */
    public int deleteDictTypeById(Long dictId);

    /**
     * Batch delete dictionary type information
     *
     * @param dictIds dictionary IDs to delete
     * @return result
     */
    public int deleteDictTypeByIds(Long[] dictIds);

    /**
     * Insert dictionary type information
     *
     * @param dictType dictionary type information
     * @return result
     */
    public int insertDictType(SysDictType dictType);

    /**
     * Update dictionary type information
     *
     * @param dictType dictionary type information
     * @return result
     */
    public int updateDictType(SysDictType dictType);

    /**
     * Validate whether dictionary type name is unique
     *
     * @param dictType dictionary type
     * @return result
     */
    public SysDictType checkDictTypeUnique(String dictType);
}
