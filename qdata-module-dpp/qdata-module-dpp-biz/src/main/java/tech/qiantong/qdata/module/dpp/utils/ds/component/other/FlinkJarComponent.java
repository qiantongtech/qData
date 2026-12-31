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

public class FlinkJarComponent implements ComponentItem {

    @Override
    public Map<String, Object> parse(Map<String, Object> input) {
        Map<String, Object> params = new LinkedHashMap<>();
        ResourceTaskParameters.applyJar(input, params, false);
        String mode = ResourceTaskParameters.text(input, "deployMode", "standalone");
        if (!Arrays.asList("standalone", "local", "cluster", "application").contains(mode)) {
            throw new ServiceException("不支持的 Flink 部署模式");
        }
        String address = ResourceTaskParameters.text(input, "jobManagerAddress", "");
        if ("standalone".equals(mode) && !address.isEmpty()) {
            if (!address.matches("[A-Za-z0-9_.-]+:[0-9]{1,5}|\\[[0-9A-Fa-f:]+]:[0-9]{1,5}")) {
                throw new ServiceException("Flink 集群地址不合法");
            }
            params.put("jobManagerAddress", address);
        }
        params.put("localParams", input.getOrDefault("localParams", Collections.emptyList()));
        params.put("deployMode", mode);
        params.put("flinkVersion", ">=1.13");
        params.put("parallelism", ResourceTaskParameters.positiveInt(input, "parallelism", 1));
        params.put("slot", ResourceTaskParameters.positiveInt(input, "slot", 1));
        params.put("taskManager", ResourceTaskParameters.positiveInt(input, "taskManager", 2));
        params.put("jobManagerMemory", ResourceTaskParameters.memory(input, "jobManagerMemory", "1G"));
        params.put("taskManagerMemory", ResourceTaskParameters.memory(input, "taskManagerMemory", "2G"));
        return params;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.FLINK_JAR_DEV.getCode();
    }
}
