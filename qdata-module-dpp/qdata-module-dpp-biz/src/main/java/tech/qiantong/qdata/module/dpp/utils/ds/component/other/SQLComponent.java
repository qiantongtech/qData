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

package tech.qiantong.qdata.module.dpp.utils.ds.component.other;

import com.alibaba.fastjson2.JSON;
import org.apache.commons.collections4.MapUtils;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.utils.*;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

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
        DbQueryProperty dbQueryProperty = DatabaseUtil.buildJobDatasource(map);

        Map<String, Object> taskParams = new LinkedHashMap<>();
        taskParams.put("localParams", params.getOrDefault("localParams", new ArrayList<>()));
        taskParams.put("resourceList", params.getOrDefault("resourceList", new ArrayList<>()));
        taskParams.put("type", DatabaseUtil.getNormalizedDbType(dbQueryProperty.getDbType()));
        taskParams.put("sql", params.getOrDefault("sql", "")); // Default empty string
        taskParams.put("sqlType", params.getOrDefault("sqlType", "")); // Default empty string

        taskParams.put("preStatements", params.getOrDefault("preStatements", new ArrayList<>()));
        taskParams.put("postStatements", params.getOrDefault("postStatements", new ArrayList<>()));
        taskParams.put("displayRows", params.getOrDefault("displayRows", 10));

        Map<String, Object> datasources = new HashMap<>();
        datasources.put("type", DatabaseUtil.getNormalizedDbType(dbQueryProperty.getDbType()));
        datasources.put("host", dbQueryProperty.getHost());
        datasources.put("port", dbQueryProperty.getPort());
        datasources.put("userName", dbQueryProperty.getUsername());
        datasources.put("password", dbQueryProperty.getPassword());
        datasources.put("database", MD5Util.wrapDsDatabaseParams(dbQueryProperty));

        datasources.put("connectType", MD5Util.wrapDsConnectTypeParams(dbQueryProperty));
        datasources.put("other", MD5Util.wrapOtherParams(dbQueryProperty));
        // 补充调度器数据源插件需要的特殊参数，具体差异由 common 统一维护。
        datasources.putAll(MD5Util.wrapDsExtraParams(dbQueryProperty));
        fillOdpsDatasource(datasources, map);
        taskParams.put("datasources", datasources);
        return taskParams;
    }

    /**
     * 填充ODPS数据源配置信息
     * 从数据源配置读取Endpoint、AccessId、AccessKey，兼容多种project名称入参字段
     * @param datasources 待填充的数据源主信息Map，最终对外输出完整ODPS连接参数
     * @param source 上游传入的原始数据源扩展参数Map，兼容projectName/project_name/dbname多种字段名
     */
    private void fillOdpsDatasource(Map<String, Object> datasources, Map<String, Object> source) {
        // 非ODPS类型数据源直接返回，无需填充配置
        if (!"ODPS".equalsIgnoreCase(String.valueOf(datasources.get("type")))) {
            return;
        }
        // 空值保护：上游source为null时初始化空Map，避免空指针
        Map<String, Object> safeSource = source == null ? new HashMap<>() : source;
        Map<String, Object> datasourceConfig = parseDatasourceConfig(safeSource.get("datasourceConfig"));
        // 按优先级依次取项目名：projectName > project_name > dbname > datasources.database
        String projectName = firstNotBlank(
                stringValue(safeSource.get("projectName")),
                stringValue(safeSource.get("project_name")),
                stringValue(safeSource.get("dbname")),
                stringValue(datasources.get("database")),
                stringValue(datasourceConfig.get("projectName")),
                stringValue(datasourceConfig.get("project_name")),
                stringValue(datasourceConfig.get("dbname")));
        String endpoint = firstNotBlank(
                stringValue(safeSource.get("endpoint")),
                stringValue(safeSource.get("endPoint")),
                stringValue(safeSource.get("end_point")),
                stringValue(safeSource.get("host")),
                stringValue(datasources.get("host")),
                stringValue(datasourceConfig.get("endpoint")),
                stringValue(datasourceConfig.get("endPoint")),
                stringValue(datasourceConfig.get("end_point")),
                stringValue(datasourceConfig.get("host")));
        String accessId = firstNotBlank(
                stringValue(safeSource.get("accessId")),
                stringValue(safeSource.get("access_id")),
                stringValue(safeSource.get("accessKeyId")),
                stringValue(safeSource.get("username")),
                stringValue(safeSource.get("userName")),
                stringValue(datasources.get("userName")),
                stringValue(datasourceConfig.get("accessId")),
                stringValue(datasourceConfig.get("access_id")),
                stringValue(datasourceConfig.get("accessKeyId")),
                stringValue(datasourceConfig.get("username")),
                stringValue(datasourceConfig.get("userName")));
        String accessKey = firstNotBlank(
                stringValue(safeSource.get("accessKey")),
                stringValue(safeSource.get("access_key")),
                stringValue(safeSource.get("accessKeySecret")),
                stringValue(safeSource.get("password")),
                stringValue(datasources.get("password")),
                stringValue(datasourceConfig.get("accessKey")),
                stringValue(datasourceConfig.get("access_key")),
                stringValue(datasourceConfig.get("accessKeySecret")),
                stringValue(datasourceConfig.get("password")));
        validateOdpsDatasource(projectName, endpoint, accessId, accessKey);
        // 填充ODPS连接地址
        datasources.put("host", endpoint);
        // 填充账号AccessId作为用户名
        datasources.put("userName", accessId);
        // 填充密钥AccessKey作为密码
        datasources.put("password", accessKey);
        // 数据库字段映射为ODPS项目名
        datasources.put("database", projectName);
        // 单独暴露endpoint参数，供上层组件读取
        datasources.put("endpoint", endpoint);
        // 原始ODPS项目名字段赋值
        datasources.put("projectName", projectName);
        // 单独暴露accessId参数
        datasources.put("accessId", accessId);
        // 单独暴露accessKey参数
        datasources.put("accessKey", accessKey);
    }

    /**
     * 将数据源扩展配置统一转换为Map，兼容JSON字符串和Map两种存储格式。
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseDatasourceConfig(Object value) {
        if (value == null) {
            return new HashMap<>();
        }
        if (value instanceof Map) {
            return new HashMap<>((Map<String, Object>) value);
        }
        String config = stringValue(value).trim();
        if (config.isEmpty()) {
            return new HashMap<>();
        }
        try {
            Map<String, Object> parsed = JSON.parseObject(config, Map.class);
            return parsed == null ? new HashMap<>() : parsed;
        } catch (RuntimeException ex) {
            throw new ServiceException("ODPS数据源配置格式错误，请重新选择数据源");
        }
    }

    private void validateOdpsDatasource(String projectName, String endpoint, String accessId, String accessKey) {
        if (projectName.isEmpty()) {
            throw new ServiceException("ODPS项目名称不能为空");
        }
        if (endpoint.isEmpty()) {
            throw new ServiceException("ODPS Endpoint不能为空");
        }
        if (accessId.isEmpty()) {
            throw new ServiceException("ODPS AccessKey ID不能为空");
        }
        if (accessKey.isEmpty()) {
            throw new ServiceException("ODPS AccessKey Secret不能为空");
        }
    }

    /**
     * 获取第一个非空、非空白字符串参数。
     */
    private String firstNotBlank(String... values) {
        for (String value : values) {
            // 判空+去除首尾空格后判断是否为空串
            if (value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return "";
    }

    /**
     * 对象安全转字符串工具方法
     * 对象为null时返回空字符串，否则直接调用String.valueOf转换
     * @param value 任意Object对象
     * @return 对象对应字符串，null返回""
     */
    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.SQL_DEV.getCode();
    }
}
