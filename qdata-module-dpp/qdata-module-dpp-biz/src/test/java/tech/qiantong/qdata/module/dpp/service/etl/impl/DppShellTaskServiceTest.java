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

package tech.qiantong.qdata.module.dpp.service.etl.impl;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.Test;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppShellConfig;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.utils.ds.DppShellProperties;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DppShellTaskServiceTest {

    @Test
    void exposesShellOutputsToTheParentWorkflow() {
        DppEtlTaskDO task = new DppEtlTaskDO();
        task.setName("shell");
        task.setProjectId(1L);
        task.setProjectCode("10");
        DppShellConfig config = new DppShellConfig();
        config.setRawScript("echo ok");
        config.setGlobalParams(Collections.singletonList(parameter("region", "IN", "test")));
        config.setLocalParams(Arrays.asList(parameter("input", "IN", "${region}"), parameter("result", "OUT", "")));

        DppEtlNewNodeSaveReqVO request = DppShellTaskService.definition(task, config, "42", "shell-prod", 5);

        JSONArray workflow = JSONArray.parseArray(request.getGlobalParams());
        assertEquals("region", workflow.getJSONObject(0).getString("prop"));
        assertEquals("result", workflow.getJSONObject(1).getString("prop"));
        assertEquals("OUT", workflow.getJSONObject(1).getString("direct"));
        JSONObject node = JSONArray.parseArray(request.getTaskDefinitionList()).getJSONObject(0);
        assertEquals("SHELL", node.getString("taskType"));
        assertEquals("shell-prod", node.getString("workerGroup"));
        assertEquals("${region}", node.getJSONObject("taskParams").getJSONArray("localParams").getJSONObject(0).getString("value"));
        assertEquals("SERIAL_WAIT", request.getExecutionType());
    }

    @Test
    void defaultsToTheSharedWorkerForShellExecution() {
        DppEtlTaskDO task = new DppEtlTaskDO();
        task.setProjectCode("10");
        DppShellConfig config = new DppShellConfig();
        config.setRawScript("echo ok");
        DppShellProperties properties = new DppShellProperties();

        DppEtlNewNodeSaveReqVO request = DppShellTaskService.definition(task, config, "42",
                properties.getWorkerGroup(), -1);
        JSONObject node = JSONArray.parseArray(request.getTaskDefinitionList()).getJSONObject(0);
        assertEquals("default", node.getString("workerGroup"));
        assertEquals("default", properties.getDebugWorkerGroup());
        properties.setWorkerGroup("shell-prod");
        assertEquals("shell-prod", properties.getDebugWorkerGroup());
        properties.getDebug().setWorkerGroup("shell-debug");
        assertEquals("shell-debug", properties.getDebugWorkerGroup());
    }

    private DppShellConfig.Parameter parameter(String name, String direction, String value) {
        DppShellConfig.Parameter param = new DppShellConfig.Parameter();
        param.setProp(name);
        param.setDirect(direction);
        param.setValue(value);
        return param;
    }
}
