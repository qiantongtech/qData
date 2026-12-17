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

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.exception.DataQueryException;

/** OceanBase Oracle 兼容租户方言。 */
public class OceanBaseOracleDialect extends OracleDialect {

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.oceanbase.jdbc.Driver";
    }

    private static final String URL_TEMPLATE =
            "jdbc:oceanbase:oracle://${host}:${port}/${dbName}?useUnicode=true&characterEncoding=utf8&useSSL=false";

    @Override
    public String trainToJdbcUrl(DbQueryProperty property) {
        if (StringUtils.isBlank(property.getDbName())) {
            throw new DataQueryException("OceanBase Oracle 模式的 Schema 不能为空");
        }
        return URL_TEMPLATE
                .replace("${host}", property.getHost())
                .replace("${port}", String.valueOf(property.getPort()))
                .replace("${dbName}", property.getDbName());
    }

    /** OceanBase Oracle 实时 CDC 需要 OMS 或单独方案，不复用 Oracle CDC。 */
}
