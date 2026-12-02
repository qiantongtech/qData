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

import tech.qiantong.qdata.module.system.ca.domain.CaCert;

import java.util.List;

/**
 * Certificate management service interface
 *
 * @author qdata
 * @date 2024-08-18
 */
public interface ICaCertService
{
    /**
     * Query certificate
     *
     * @param id certificate primary key
     * @return certificate
     */
    public CaCert selectCaCertById(Long id);

    /**
     * Query certificate list
     *
     * @param caCert certificate
     * @return certificate collection
     */
    public List<CaCert> selectCaCertList(CaCert caCert);

    /**
     * Insert certificate
     *
     * @param caCert certificate
     * @return result
     */
    public int insertCaCert(CaCert caCert);

    /**
     * Update certificate
     *
     * @param caCert certificate
     * @return result
     */
    public int updateCaCert(CaCert caCert);

    /**
     * Batch delete certificates
     *
     * @param ids primary keys to delete
     * @return result
     */
    public int deleteCaCertByIds(Long[] ids);

    /**
     * Delete certificate
     *
     * @param id certificate primary key
     * @return result
     */
    public int deleteCaCertById(Long id);
}
