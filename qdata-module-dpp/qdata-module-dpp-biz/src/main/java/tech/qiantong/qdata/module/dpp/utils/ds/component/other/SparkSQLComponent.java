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

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <P>
 * 用途:sparksql开发 组件
 * </p>
 **/
@Slf4j
public class SparkSQLComponent implements ComponentItem {

    /**
     * taskParams SPARK（sparksql开发）
     * {
     * "localParams": [],//默认 []
     * "resourceList": [],//默认 []
     * "programType": "SQL",//默认"SQL"
     * "mainClass": "",//默认 ""
     * "deployMode": "client",//默认 "client"
     * "master": "",//默认""
     * "driverCores": 1,//driver核心数 默认 1
     * "driverMemory": "512M",//driver内存数 默认 "512M"
     * "numExecutors": 1,//executor数量 默认 1
     * "executorMemory": "1G",//executor内存数 默认 1G
     * "executorCores": 1,//executor核心数 默认 1
     * "sqlExecutionType": "SCRIPT",//默认"SCRIPT"
     * "yarnQueue":""//yarn队列 默认 ""
     * "sql": "脚本",//脚本
     * }
     *
     * @param params
     * @return
     */
    @Override
    public Map<String, Object> parse(Map<String, Object> params) {
        Map<String, Object> taskParams = new LinkedHashMap<>();

        taskParams.put("localParams", params.getOrDefault("localParams", new ArrayList<>())); // 默认空列表
        taskParams.put("rawScript", params.getOrDefault("sql", "")); // 默认空字符串
        taskParams.put("resourceList", params.getOrDefault("resourceList", new ArrayList<>())); // 默认空列表
        taskParams.put("programType", "SQL"); // 默认程序类型为 "JAVA"
        taskParams.put("mainClass", ""); // 默认主类
        taskParams.put("deployMode", params.getOrDefault("deployMode", DEFAULT_DEPLOY_MODE)); // 默认部署模式为 "client"
        taskParams.put("master", params.getOrDefault("master", "")); // 默认Spark master URL
        taskParams.put("sqlExecutionType", DEFAULT_SQL_EXECUTION_TYPE); // 默认SQL执行类型为 "SCRIPT"


        taskParams.put("driverCores", MapUtils.getObject(params, "driverCores", DEFAULT_DRIVER_CORES)); // 默认驱动核心数
        taskParams.put("driverMemory", MapUtils.getObject(params, "driverMemory", DEFAULT_DRIVER_MEMORY)); // 默认驱动内存
        taskParams.put("numExecutors", MapUtils.getObject(params, "numExecutors", DEFAULT_NUM_EXECUTORS)); // 默认执行器数量
        taskParams.put("executorMemory", MapUtils.getObject(params, "executorMemory", DEFAULT_EXECUTOR_MEMORY)); // 默认执行器内存
        taskParams.put("executorCores", MapUtils.getObject(params, "executorCores", DEFAULT_EXECUTOR_CORES)); // 默认执行器核心数
        taskParams.put("yarnQueue", MapUtils.getObject(params, "yarnQueue", "")); // 默认执行器核心数
        log.info("taskParams:>>>>>>>>>>>>>>>>>>>>>>>"+taskParams);
        return taskParams;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.SPARK_SQL_DEV.getCode();
    }
}
