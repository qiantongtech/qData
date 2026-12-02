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

package tech.qiantong.qdata.module.system.ca.service;

import tech.qiantong.qdata.module.system.ca.domain.CaSubject;

import java.util.List;

/**
 * Subject management service interface
 *
 * @author qdata
 * @date 2024-08-18
 */
public interface ICaSubjectService
{
    /**
     * Query subject
     *
     * @param id subject primary key
     * @return subject
     */
    public CaSubject selectCaSubjectById(Long id);

    /**
     * Query subject list
     *
     * @param caSubject subject
     * @return subject collection
     */
    public List<CaSubject> selectCaSubjectList(CaSubject caSubject);

    /**
     * Insert subject
     *
     * @param caSubject subject
     * @return result
     */
    public int insertCaSubject(CaSubject caSubject);

    /**
     * Update subject
     *
     * @param caSubject subject
     * @return result
     */
    public int updateCaSubject(CaSubject caSubject);

    /**
     * Batch delete subjects
     *
     * @param ids primary keys to delete
     * @return result
     */
    public int deleteCaSubjectByIds(Long[] ids);

    /**
     * Delete subject
     *
     * @param id subject primary key
     * @return result
     */
    public int deleteCaSubjectById(Long id);
}
