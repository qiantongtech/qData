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
package tech.qiantong.qdata.module.dpp.service.script.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DSExecuteDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlExecutorService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.enums.ExecuteType;
import tech.qiantong.qdata.common.enums.WorkflowExecutionStatus;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.httpClient.DsRequestUtils;
import tech.qiantong.qdata.common.httpClient.constants.QianTongDCApiType;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeInstanceDO;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlNodeInstanceService;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.redis.service.IRedisService;

import javax.annotation.Resource;
import java.util.Map;
import java.util.UUID;

/** 临时工作流独立于正式任务，页面关闭后仍由后台跟踪并回收。 */
@Slf4j
@Service
public class TemplateRunManager {
    private static final String PREFIX = "dpp:template:run:";
    private static final String ACTIVE = PREFIX + "active";

    @Resource
    private IDsEtlTaskService tasks;
    @Resource
    private IDsEtlExecutorService executors;
    @Resource
    private IRedisService redis;
    @Resource
    private IDppEtlNodeInstanceService nodes;

    public String start(String projectCode, Long userId, DsTaskSaveReqDTO definition) {
        String id = UUID.randomUUID().toString();
        DsTaskSaveRespDTO response = tasks.createTask(definition, Long.valueOf(projectCode));
        if (response == null || !Boolean.TRUE.equals(response.getSuccess()) || response.getData() == null
                || response.getData().getCode() == null) {
            throw new ServiceException("调度端创建临时工作流失败");
        }
        String code = response.getData().getCode();
        JSONObject run = new JSONObject();
        run.put("projectCode", projectCode);
        run.put("userId", userId);
        run.put("code", code);
        run.put("created", System.currentTimeMillis());
        run.put("state", "SUBMITTED_SUCCESS");
        run.put("message", "等待调度实例");
        run.put("finished", false);
        boolean submitted = false;
        try {
            redis.hashPut(ACTIVE, id, run.toJSONString());
            requireSuccess(tasks.releaseTask("ONLINE", projectCode, code), "临时工作流上线失败");
            // 网络超时无法判断是否已受理。只轮询原定义，绝不重发启动命令。
            submitted = true;
            DsStatusRespDTO started = tasks.startTask(TaskConverter.createDsStartTaskReqDTO(code), projectCode);
            if (started != null && Boolean.FALSE.equals(started.getSuccess())) {
                submitted = false;
                throw new ServiceException("临时工作流启动失败");
            }
        } catch (RuntimeException ex) {
            if (submitted) {
                log.warn("模板运行请求结果未知，将继续查询实例，runId={}", id, ex);
                return id;
            }
            finish(run, "FAILURE", "临时工作流启动失败");
            try {
                cleanup(id, run);
            } catch (RuntimeException cleanupError) {
                log.error("临时工作流回收失败，runId={}, code={}", id, code, cleanupError);
            }
            throw ex;
        }
        return id;
    }

    private JSONObject ownedRun(String projectCode, Long userId, String runId) {
        String value = redis.hashGet(ACTIVE, runId);
        if (value == null) {
            value = redis.get(PREFIX + "done:" + runId);
        }
        JSONObject run = JSON.parseObject(value);
        if (run == null || !projectCode.equals(run.getString("projectCode")) || !userId.equals(run.getLong("userId"))) {
            throw new ServiceException("运行记录不存在或已过期");
        }
        return run;
    }

    public String runLog(String projectCode, Long userId, String runId) {
        JSONObject run = ownedRun(projectCode, userId, runId);
        String snapshot = redis.get(PREFIX + "log:" + runId);
        return snapshot != null ? snapshot : readWorkerLog(run);
    }

    // 模板工作流只有一个节点。节点 ID 只从当前运行对应的 DS 流程中取。
    private String readWorkerLog(JSONObject run) {
        Long processId = run.getLong("instanceId");
        if (processId == null) {
            return "";
        }
        Long nodeId = run.getLong("nodeId");
        if (nodeId == null) {
            QianTongDCApiType api = QianTongDCApiType.GET_PROCESS_INSTANCE_BY_ID;
            String url = DsRequestUtils.replaceProjectCodeAndId(api.getUrl(), run.getString("projectCode"), processId);
            JSONObject response = DsRequestUtils.request(url + "/tasks", api.getMethod(), null, null, JSONObject.class);
            JSONObject data = response == null ? null : response.getJSONObject("data");
            JSONArray list = data == null ? null : data.getJSONArray("taskList");
            if (list == null || list.isEmpty()) {
                return "";
            }
            JSONObject task = list.getJSONObject(0);
            if (list.size() != 1 || !processId.equals(task.getLong("processInstanceId")) || task.getLong("id") == null) {
                throw new ServiceException("临时工作流节点不匹配");
            }
            nodeId = task.getLong("id");
            run.put("nodeId", nodeId);
        }
        DppEtlNodeInstanceDO node = new DppEtlNodeInstanceDO();
        node.setDsId(nodeId);
        return nodes.getFullNodeInstanceLog(node);
    }

    public Map<String, Object> status(String projectCode, Long userId, String runId) {
        JSONObject run = ownedRun(projectCode, userId, runId);
        return JSONObject.of("state", run.getString("state"), "message", run.getString("message"),
                "finished", run.getBooleanValue("finished"), "instanceId", run.getString("instanceId"));
    }

    public void stop(String projectCode, Long userId, String runId) {
        if (!ownedRun(projectCode, userId, runId).getBooleanValue("finished")) {
            redis.set(PREFIX + "stop:" + runId, "1", 86400);
        }
    }

    @Scheduled(fixedDelay = 3000)
    public void monitor() {
        for (String id : redis.hashGetAll(ACTIVE).keySet()) {
            String lock = PREFIX + "lock:" + id;
            String token = UUID.randomUUID().toString();
            if (!redis.setIfAbsent(lock, token, 120)) {
                continue;
            }
            try {
                JSONObject run = JSON.parseObject(redis.hashGet(ACTIVE, id));
                if (run != null) {
                    poll(id, run);
                }
            } catch (RuntimeException ex) {
                log.warn("模板实例查询或回收失败，稍后重试，runId={}", id, ex);
            } finally {
                redis.deleteIfValue(lock, token);
            }
        }
    }

    private void poll(String id, JSONObject run) {
        if (run.getBooleanValue("finished")) {
            cleanup(id, run);
            return;
        }
        String project = run.getString("projectCode");
        String code = run.getString("code");
        Long instanceId = run.getLong("instanceId");
        if (instanceId == null) {
            instanceId = findInstance(project, code);
            if (instanceId == null) {
                if (System.currentTimeMillis() - run.getLongValue("created") > 600000L) {
                    finish(run, "FAILURE", "调度端十分钟内未生成实例");
                    cleanup(id, run);
                }
                return;
            }
            run.put("instanceId", instanceId);
        }
        ProcessInstance instance = tasks.getProcessInstanceById(project, instanceId);
        if (instance == null || !code.equals(instance.getProcessDefinitionCode()) || instance.getState() == null) {
            return;
        }
        WorkflowExecutionStatus state = instance.getState();
        if (state.isSuccess() || state.isFailure() || state.isStop()) {
            // 删除定义前保存末次日志，读取失败不阻塞工作流回收。
            try {
                String content = readWorkerLog(run);
                if (content != null && !content.trim().isEmpty()) {
                    redis.set(PREFIX + "log:" + id, content, 3600);
                }
            } catch (RuntimeException ex) {
                log.warn("模板运行日志暂不可用，runId={}", id, ex);
            }
            finish(run, state.name(), state.isSuccess() ? "运行成功" : state.isStop() ? "已停止" : "运行失败");
            cleanup(id, run);
            return;
        }
        run.put("state", state.name());
        run.put("message", state.isReadyStop() ? "正在停止" : "调度实例运行中");
        if (redis.hasKey(PREFIX + "stop:" + id) && state.canStop() && !state.isReadyStop()) {
            DSExecuteDTO command = DSExecuteDTO.builder().processInstanceId(instanceId).executeType(ExecuteType.STOP).build();
            requireSuccess(executors.execute(command, project), "停止失败");
            run.put("message", "正在停止");
            redis.delete(PREFIX + "stop:" + id);
        }
        redis.hashPut(ACTIVE, id, run.toJSONString());
    }

    // 每次运行单独创建定义。按定义编码精确匹配，不能按名称或最新一条记录停止实例。
    private Long findInstance(String project, String code) {
        QianTongDCApiType api = QianTongDCApiType.GET_PROCESS_INSTANCE_LIST;
        Map<String, Object> params = JSONObject.of("processDefineCode", code, "pageNo", 1, "pageSize", 10);
        JSONObject response = DsRequestUtils.request(DsRequestUtils.replaceProjectCode(api.getUrl(), project),
                api.getMethod(), null, params, JSONObject.class);
        JSONObject data = response == null ? null : response.getJSONObject("data");
        JSONArray rows = data == null ? null : data.getJSONArray("totalList");
        if (rows == null) {
            throw new ServiceException("未取得调度实例列表");
        }
        for (int i = 0; i < rows.size(); i++) {
            JSONObject row = rows.getJSONObject(i);
            if (code.equals(row.getString("processDefinitionCode"))) {
                return row.getLong("id");
            }
        }
        return null;
    }

    private void finish(JSONObject run, String state, String message) {
        run.put("state", state);
        run.put("message", message);
        run.put("finished", true);
    }

    private void cleanup(String id, JSONObject run) {
        String project = run.getString("projectCode");
        String code = run.getString("code");
        redis.hashPut(ACTIVE, id, run.toJSONString());
        if (!run.getBooleanValue("offline")) {
            requireSuccess(tasks.releaseTask("OFFLINE", project, code), "临时工作流下线失败");
            run.put("offline", true);
            redis.hashPut(ACTIVE, id, run.toJSONString());
        }
        requireSuccess(tasks.deleteTask(project, code), "临时工作流删除失败");
        redis.set(PREFIX + "done:" + id, run.toJSONString(), 3600);
        redis.hashDelete(ACTIVE, id);
        redis.delete(PREFIX + "stop:" + id);
    }

    private void requireSuccess(DsStatusRespDTO response, String message) {
        if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
            throw new ServiceException(message);
        }
    }
}
