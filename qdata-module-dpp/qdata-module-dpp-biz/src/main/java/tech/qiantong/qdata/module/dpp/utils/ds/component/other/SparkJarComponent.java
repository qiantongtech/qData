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

import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class SparkJarComponent implements ComponentItem {

    @Override
    public Map<String, Object> parse(Map<String, Object> input) {
        Map<String, Object> params = new LinkedHashMap<>();
        ResourceTaskParameters.applyJar(input, params, true);
        String mode = ResourceTaskParameters.text(input, "deployMode", "client");
        if (!Arrays.asList("client", "cluster", "local").contains(mode)) {
            throw new ServiceException("不支持的 Spark 部署模式");
        }
        String master = ResourceTaskParameters.text(input, "master", "");
        if (!master.isEmpty() && !master.matches("spark://[A-Za-z0-9_.:,\\[\\]-]+|yarn|local(\\[[0-9*]+])?")) {
            throw new ServiceException("Spark 集群地址不合法");
        }
        params.put("localParams", input.getOrDefault("localParams", Collections.emptyList()));
        params.put("deployMode", mode);
        params.put("master", master);
        params.put("driverCores", ResourceTaskParameters.positiveInt(input, "driverCores", DEFAULT_DRIVER_CORES));
        params.put("driverMemory", ResourceTaskParameters.memory(input, "driverMemory", DEFAULT_DRIVER_MEMORY));
        params.put("numExecutors", ResourceTaskParameters.positiveInt(input, "numExecutors", DEFAULT_NUM_EXECUTORS));
        params.put("executorMemory", ResourceTaskParameters.memory(input, "executorMemory", DEFAULT_EXECUTOR_MEMORY));
        params.put("executorCores", ResourceTaskParameters.positiveInt(input, "executorCores", DEFAULT_EXECUTOR_CORES));
        return params;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.SPARK_JAR_DEV.getCode();
    }
}
