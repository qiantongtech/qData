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

import tech.qiantong.qdata.common.database.constants.DbQueryProperty;

/** GBase 8a 使用独立 JDBC 驱动，按库名限定信息模式中的表和主键。 */
public class GBase8aDialect extends MySqlDialect {

    @Override
    public String getDriver() {
        return "com.gbase.jdbc.Driver";
    }

    @Override
    public String trainToJdbcUrl(DbQueryProperty property) {
        return "jdbc:gbase://" + property.getHost() + ":" + property.getPort() + "/" + property.getDbName();
    }
}
