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

package tech.qiantong.qdata.module.dpp.service.etl.task;

import lombok.Getter;

/**
 * JDBC SQL execution result for data development.
 * <p>
 * Transfers execution statistics for a single SQL node between the executor and caller.
 *
 * @author qdata
 */
@Getter
public class JdbcExecuteResult {

    /**
     * Total rows affected by DML statements.
     * -- GETTER --
     * Returns the affected row count.
     */
    private final int updateCount;

    /**
     * Number of rows returned by a query or an invocation with a result set.
     * -- GETTER --
     * Returns the result row count.
     */
    private final int resultCount;

    /**
     * Creates a JDBC execution result.
     *
     * @param updateCount affected row count
     * @param resultCount result row count
     */
    public JdbcExecuteResult(int updateCount, int resultCount) {
        this.updateCount = updateCount;
        this.resultCount = resultCount;
    }

}
