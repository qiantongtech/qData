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

package tech.qiantong.qdata.module.dpp.utils.ds.component;

import org.apache.commons.collections4.MapUtils;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.utils.MD5Util;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <P>
 * Purpose: SQL - relational database component
 * </p>
 **/
public class SQLComponent implements ComponentItem {

    /**
     * taskParams SQL (relational database)
     * {
     * "localParams": [], // Default []
     * "resourceList": [], // Default []
     * "type":"MYSQL", // Database type; currently supports MYSQL, ORACLE, DM8, KINGBASE
     * "sql":"", // SQL statement
     * "sqlType":"",
     * "preStatements":[], // Default []
     * "postStatements":[], // Default []
     * "displayRows":10, // Default 10
     * "datasources":{
     * "type":"MYSQL", // Database type; currently supports MYSQL, ORACLE, DM8, KINGBASE
     * "host":"", // IP
     * "port":1521, // Port
     * "userName":"", // Account
     * "password":"", // Password
     * "database":"" // Database name
     * }
     * }
     *
     * @param params
     * @return
     */
    @Override
    public Map<String, Object> parse(Map<String, Object> params) {

        Map<String, Object> map = (Map<String, Object>) MapUtils.getObject(params, "datasources");
        DbQueryProperty dbQueryProperty = MD5Util.buildJobDatasource(map);

        Map<String, Object> taskParams = new LinkedHashMap<>();
        taskParams.put("localParams", params.getOrDefault("localParams", new ArrayList<>()));
        taskParams.put("resourceList", params.getOrDefault("resourceList", new ArrayList<>()));
        taskParams.put("type", MD5Util.getNormalizedDbType(dbQueryProperty.getDbType()));
        taskParams.put("sql", params.getOrDefault("sql", "")); // Default empty string
        taskParams.put("sqlType", params.getOrDefault("sqlType", "")); // Default empty string

        taskParams.put("preStatements", params.getOrDefault("preStatements", new ArrayList<>()));
        taskParams.put("postStatements", params.getOrDefault("postStatements", new ArrayList<>()));
        taskParams.put("displayRows", params.getOrDefault("displayRows", 10));

        Map<String, Object> datasources = new HashMap<>();
        datasources.put("type", MD5Util.getNormalizedDbType(dbQueryProperty.getDbType()));
        datasources.put("host", dbQueryProperty.getHost());
        datasources.put("port", dbQueryProperty.getPort());
        datasources.put("userName", dbQueryProperty.getUsername());
        datasources.put("password", dbQueryProperty.getPassword());
        datasources.put("database", MD5Util.wrapDsDatabaseParams(dbQueryProperty));

        datasources.put("connectType", MD5Util.wrapDsConnectTypeParams(dbQueryProperty));
        datasources.put("other", MD5Util.wrapOtherParams(dbQueryProperty));
        taskParams.put("datasources", datasources);
        return taskParams;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.SQL_DEV.getCode();
    }
}
