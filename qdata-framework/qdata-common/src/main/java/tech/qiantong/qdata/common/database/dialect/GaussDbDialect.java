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

/**
 * GaussDB(DWS) 数据库方言。
 *
 * @author chentangwen
 */
public class GaussDbDialect extends PostgreDialect {

    /**
     * 返回当前数据库使用的 JDBC 驱动类名。
     */
    @Override
    public String getDriver() {
        return "com.huawei.gauss200.jdbc.Driver";
    }

    @Override
    public String trainToJdbcUrl(DbQueryProperty property) {
        String jdbcUrl = StringUtils.defaultIfBlank(property.getJdbcUrl(), super.trainToJdbcUrl(property));
        jdbcUrl = appendParameter(jdbcUrl, "connectTimeout", property.getConnectTimeout());
        return appendParameter(jdbcUrl, "socketTimeout", property.getSocketTimeout());
    }

    private String appendParameter(String url, String name, Integer value) {
        if (value == null || url.matches(".*[?&]" + name + "=.*")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + name + "=" + value;
    }
}
