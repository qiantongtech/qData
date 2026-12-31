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

import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.module.dpp.utils.ds.DppFlinkConnectionProperties;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <P>
 * 用途:Flink组件
 * </p>
 *
 * @author: FXB
 * @create: 2025-06-17 09:15
 **/
public class FlinkComponent implements ComponentItem {

    public static final String CONNECTION_PROPERTIES = "_flinkConnectionProperties";
    /**
     * taskParams FLINK（FLINK开发）
     * {
     * "localParams": [],//默认 []（直接默认）
     * "initScript": "初始化脚本",//初始化脚本（无需赋值）
     * "resourceList": [],//默认 []（直接默认）
     * "programType": "SQL",//默认"SQL"（直接默认）
     * "deployMode": "local",//默认 "local"（直接默认）
     * "yarnQueue":"",//Yarn队列 默认 ""
     * "flinkVersion": ">=1.13",//默认">=1.13"
     * "jobManagerMemory": "1G",//JobManager内存数 默认 "1G"
     * "taskManagerMemory": "2G",//TaskManager内存数 默认 "2G"
     * "slot": 1,//Slot数量 默认 1
     * "taskManager": 2,//默认 2（直接默认）
     * "parallelism": 1//并行度 默认 1
     * "sql": "脚本",//脚本
     * "executeMode": "STREAM"//执行模式 STREAM：流模式  BATCH：批处理
     * }
     *
     * @param params
     * @return
     */
    @Override
    public Map<String, Object> parse(Map<String, Object> params) {
        Map<String, Object> taskParams = new LinkedHashMap<>();

        taskParams.put("localParams", params.getOrDefault("localParams", new ArrayList<>())); // 默认空列表
        //脚本
        taskParams.put("rawScript", params.getOrDefault("sql", "")); // 默认空字符串
        taskParams.put("resourceList", params.getOrDefault("resourceList", new ArrayList<>())); // 默认空列表
        taskParams.put("programType", params.getOrDefault("programType", "SQL")); // 默认程序类型为 "SQL"
        taskParams.put("mainClass", ""); // 默认主类
        taskParams.put("deployMode", params.getOrDefault("deployMode", "local")); // 默认部署模式为 "local"
        taskParams.put("yarnQueue", params.getOrDefault("yarnQueue", "")); // 默认空字符串

        taskParams.put("flinkVersion", params.getOrDefault("flinkVersion", ">=1.13")); // 默认空字符串
        taskParams.put("jobManagerMemory", params.getOrDefault("jobManagerMemory", "1G")); // 默认1G
        taskParams.put("taskManagerMemory", params.getOrDefault("taskManagerMemory", "2G")); // 默认2G
        //并行度
        taskParams.put("slot", params.getOrDefault("slot", 1)); // 默认1
        taskParams.put("taskManager", params.getOrDefault("taskManager", 2)); // 默认2
        taskParams.put("parallelism", params.getOrDefault("parallelism", 1)); // 并行度默认1
        String executeMode = String.valueOf(params.getOrDefault("executeMode", "STREAM"));
        taskParams.put("executeMode", executeMode);
        boolean batch = StringUtils.equals(executeMode, "BATCH");
        StringBuilder initScript = new StringBuilder();
        Object configured = params.get(CONNECTION_PROPERTIES);
        if (configured instanceof DppFlinkConnectionProperties) {
            DppFlinkConnectionProperties connection = (DppFlinkConnectionProperties) configured;
            appendSetting(initScript, "rest.address", connection.getRestAddress());
            appendSetting(initScript, "rest.port", connection.getRestPort());
            if (!batch) {
                appendSetting(initScript, "jobmanager.rpc.address", connection.getRpcAddress());
                appendSetting(initScript, "jobmanager.rpc.port", connection.getRpcPort());
            }
        }
        if (batch && initScript.length() == 0) {
            initScript.append("SET execution.runtime-mode = batch;");
        } else {
            initScript.append("SET 'execution.runtime-mode' = '").append(batch ? "batch" : "streaming").append("';");
        }
        taskParams.put("initScript", initScript.toString());
        ResourceTaskParameters.applySql(params, taskParams, false);
        return taskParams;
    }

    private void appendSetting(StringBuilder script, String key, Object value) {
        if (value != null && StringUtils.isNotBlank(value.toString())) {
            script.append("SET '").append(key).append("' = '")
                    .append(value.toString().replace("'", "''")).append("';\n");
        }
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.FLINK_DEV.getCode();
    }

}
