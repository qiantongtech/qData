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

import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DSExecuteDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsNodeGenCodeRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsPythonDebugNodeDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsStartTaskReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessTaskRelation;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlExecutorService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;
import tech.qiantong.qdata.common.enums.ExecuteType;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.enums.WorkflowExecutionStatus;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.config.PythonEnvironmentConfig;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.PythonDebugLogRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.PythonDebugReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.PythonDebugRespVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDebugDO;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskDebugMapper;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskMapper;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlNodeInstanceService;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlTaskService;
import tech.qiantong.qdata.module.dpp.utils.PythonScheduleParams;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.redis.service.IRedisService;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 一次调试独占一套 DS 定义。远端操作前分别落库，避免事务回滚后失去实例归属。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PythonDebugService {

    private static final long SUBMIT_TIMEOUT_MILLIS = 5 * 60 * 1000L;

    private final DppEtlTaskMapper tasks;
    private final DppEtlTaskDebugMapper records;
    private final IDppEtlTaskService taskService;
    private final PythonEnvironmentConfig environments;
    private final IDsEtlNodeService nodes;
    private final IDsEtlTaskService scheduler;
    private final IRedisService redis;
    private final IDsEtlExecutorService executor;
    private final IDppEtlNodeInstanceService nodeInstances;

    public PythonDebugRespVO start(Long id, Long userId, PythonDebugReqVO request) {
        DppEtlTaskDO task = authorizedTask(id);
        Long project = task.getProjectId();
        List<String> groups = environments.getDebugWorkerGroups().get(project);
        if (groups == null || groups.isEmpty()) {
            throw unavailable();
        }
        DppEtlTaskDebugDO previous = findRequest(id, userId, request.getRequestId());
        if (previous != null) {
            return response(previous);
        }
        if (!StringUtils.equalsAny(task.getStatus(), "-1", "0")) {
            throw new ServiceException("dpp.python.debugOffline", "请在未上线的 Python 脚本中调试");
        }
        String source;
        try {
            source = AesEncryptUtil.desEncrypt(request.getSource());
        } catch (Exception e) {
            throw invalid();
        }
        if (StringUtils.isBlank(source) || source.indexOf(0) >= 0) {
            throw invalid();
        }
        JSONObject draft = JSONObject.of("datasourceType", "7", "processType", "BATCH",
                "schedulePanel", JSONObject.of("scheduleParams", request.getScheduleParams()),
                "pythonResources", request.getPythonResources(), "pythonRequirements", request.getPythonRequirements());
        if (request.getPythonEnvironment() != null) {
            draft.put("pythonEnvironment", request.getPythonEnvironment());
        }
        String draftJson = draft.toJSONString();
        PythonEnvironmentConfig.RuntimeSettings settings = environments.resolveSettings(project, draftJson,
                path -> scheduler.getResourceFullName("default", path));
        String group = settings.getEnvironment() == null ? "default" : settings.getEnvironment().getWorkerGroup();
        if (!groups.contains(group)) {
            throw unavailable();
        }
        String overrides = PythonScheduleParams.buildOverrides(draftJson, request.getOverrides());
        DppEtlTaskDebugDO record = new DppEtlTaskDebugDO();
        record.setId(UUID.randomUUID().toString().replace("-", ""));
        record.setProjectId(project);
        record.setProjectCode(task.getProjectCode());
        record.setTaskId(id);
        record.setCreatorId(userId);
        record.setRequestId(request.getRequestId());
        record.setSourceHash(DigestUtil.sha256Hex(source));
        record.setActiveKey(userId + ":" + id);
        record.setCreateTime(new Date());
        record.setUpdateTime(record.getCreateTime());
        record.setStatus("CREATING");
        record.setCleanupState("PENDING");
        DsNodeGenCodeRespDTO generated = nodes.genCode(Long.valueOf(task.getProjectCode()));
        if (generated == null || !Boolean.TRUE.equals(generated.getSuccess()) || generated.getData() == null
                || generated.getData().size() != 1 || generated.getData().get(0) == null || generated.getData().get(0) <= 0) {
            throw unavailable();
        }
        record.setNodeCode(String.valueOf(generated.getData().get(0)));
        DsTaskSaveReqDTO definition = buildDefinition(record, request, draftJson, source, settings);
        try {
            records.insert(record);
        } catch (DuplicateKeyException conflict) {
            previous = findRequest(id, userId, request.getRequestId());
            if (previous != null) {
                return response(previous);
            }
            throw new ServiceException("dpp.python.debugBusy", "该脚本已有试运行，请等待结束");
        }
        submit(record, definition, group, overrides, task.getCode());
        return response(record);
    }

    private DppEtlTaskDO authorizedTask(Long id) {
        DppEtlTaskDO task = tasks.selectById(id);
        if (task == null || !TaskConverter.isPythonScript(task.getType(), task.getDraftJson())
                || "STREAM".equalsIgnoreCase(JSON.parseObject(task.getDraftJson()).getString("processType"))) {
            throw invalid();
        }
        taskService.checkOfflineScriptAccess(task.getProjectId());
        return task;
    }

    private DppEtlTaskDebugDO findRequest(Long id, Long userId, String requestId) {
        return records.selectOne(Wrappers.lambdaQuery(DppEtlTaskDebugDO.class)
                .eq(DppEtlTaskDebugDO::getTaskId, id).eq(DppEtlTaskDebugDO::getCreatorId, userId)
                .eq(DppEtlTaskDebugDO::getRequestId, requestId));
    }

    // 只重建一个 PYTHON 节点，不接收正式定义、连接关系、重试、延迟或调度策略。
    static DsTaskSaveReqDTO buildDefinition(DppEtlTaskDebugDO record, PythonDebugReqVO request, String draftJson,
                                            String source, PythonEnvironmentConfig.RuntimeSettings settings) {
        String code = record.getNodeCode();
        String name = "qdata_python_debug_" + record.getId();
        JSONObject params = JSONObject.of("sql", source, "localParams", request.getLocalParams(),
                "scriptArgs", request.getScriptArgs());
        JSONObject node = JSONObject.of("code", code, "name", name, "taskType", "PYTHON",
                "componentType", TaskComponentTypeEnum.SHELL_DEV.getCode(), "taskParams", params);
        node.put("taskPriority", StringUtils.defaultIfBlank(request.getTaskPriority(), "MEDIUM"));
        DppEtlNewNodeSaveReqVO snapshot = new DppEtlNewNodeSaveReqVO();
        snapshot.setType("3");
        snapshot.setName(name);
        snapshot.setExecutionType("PARALLEL");
        snapshot.setDraftJson(draftJson);
        snapshot.setTaskDefinitionList(JSONArray.of(node).toJSONString());
        snapshot.setTaskRelationJson(JSONArray.of(JSONObject.of("postTaskCode", code)).toJSONString());
        snapshot.setLocations(Collections.singletonList(JSONObject.of("taskCode", code)));
        return TaskConverter.buildDsTaskSaveReq(snapshot, settings, record.getId());
    }

    private void submit(DppEtlTaskDebugDO record, DsTaskSaveReqDTO definition, String group,
                        String overrides, String formalCode) {
        String project = record.getProjectCode();
        boolean starting = false;
        try {
            DsTaskSaveRespDTO created = scheduler.createTask(definition, Long.valueOf(project));
            ProcessDefinition data = created != null && Boolean.TRUE.equals(created.getSuccess()) ? created.getData() : null;
            if (data == null || !definition.getName().equals(data.getName()) || !project.equals(data.getProjectCode())
                    || !StringUtils.isNumeric(data.getCode()) || data.getCode().equals(formalCode)) {
                throw unavailable();
            }
            if (data.getTaskRelationList() == null || data.getTaskRelationList().size() != 1) {
                throw unavailable();
            }
            ProcessTaskRelation relation = data.getTaskRelationList().get(0);
            if (!record.getNodeCode().equals(relation.getPostTaskCode())
                    || !project.equals(relation.getProjectCode()) || !data.getCode().equals(relation.getProcessDefinitionCode())
                    || data.getVersion() <= 0 || data.getVersion() != relation.getProcessDefinitionVersion()) {
                throw unavailable();
            }
            record.setDefinitionCode(data.getCode());
            record.setDefinitionVersion(data.getVersion());
            save(record);
            DsStatusRespDTO published = scheduler.releaseTask("ONLINE", project, data.getCode());
            if (published == null || !Boolean.TRUE.equals(published.getSuccess())) {
                throw unavailable();
            }
            DsStartTaskReqDTO start = TaskConverter.createDsStartTaskReqDTO(data.getCode());
            start.setStartParams(overrides);
            record.setStatus("SUBMITTING");
            save(record);
            starting = true;
            Long trigger = scheduler.startPythonTask(start, project, group);
            if (Long.valueOf(0).equals(trigger)) {
                finish(record, "REJECTED");
                return;
            }
            record.setTriggerCode(trigger);
            record.setStatus(trigger == null ? "UNKNOWN" : "WAITING");
            save(record);
        } catch (RuntimeException e) {
            log.warn("Python 调试 {} 提交异常 {}", record.getId(), e.getClass().getSimpleName());
            if (!starting) {
                finish(record, "REJECTED");
                return;
            }
            // 响应丢失不代表 DS 没有启动，禁止重发、下线或删除。
            record.setStatus("UNKNOWN");
            save(record);
        }
    }

    public PythonDebugRespVO latest(Long id, Long userId) {
        DppEtlTaskDO task = authorizedTask(id);
        List<DppEtlTaskDebugDO> recent = records.selectPage(new Page<DppEtlTaskDebugDO>(1, 1, false),
                Wrappers.lambdaQuery(DppEtlTaskDebugDO.class)
                        .eq(DppEtlTaskDebugDO::getTaskId, id).eq(DppEtlTaskDebugDO::getCreatorId, userId)
                        .eq(DppEtlTaskDebugDO::getProjectId, task.getProjectId())
                        .eq(DppEtlTaskDebugDO::getProjectCode, task.getProjectCode())
                        .orderByDesc(DppEtlTaskDebugDO::getCreateTime)).getRecords();
        return recent.isEmpty() ? null : response(recent.get(0));
    }

    private DppEtlTaskDebugDO ownedRecord(Long id, Long userId, String debugId) {
        DppEtlTaskDO task = authorizedTask(id);
        DppEtlTaskDebugDO record = records.selectById(debugId);
        if (record == null || !id.equals(record.getTaskId()) || !userId.equals(record.getCreatorId())
                || !task.getProjectId().equals(record.getProjectId()) || !task.getProjectCode().equals(record.getProjectCode())
                || (record.getDefinitionCode() != null && record.getDefinitionCode().equals(task.getCode()))) {
            throw new ServiceException("dpp.python.denied", "无权操作该 Python 脚本");
        }
        return record;
    }

    public PythonDebugRespVO status(Long id, Long userId, String debugId) {
        DppEtlTaskDebugDO record = ownedRecord(id, userId, debugId);
        if ("PENDING".equals(record.getCleanupState())) {
            refresh(record, false);
            record = records.selectById(debugId);
        }
        return response(record);
    }

    public PythonDebugRespVO stop(Long id, Long userId, String debugId) {
        DppEtlTaskDebugDO record = ownedRecord(id, userId, debugId);
        if (canRequestStop(record.getStatus())) {
            refresh(record, true);
            record = records.selectById(debugId);
        }
        return response(record);
    }

    private boolean canRequestStop(String status) {
        return StringUtils.equalsAny(status, "WAITING", "RUNNING", "UNKNOWN", "STOP_FAILED");
    }

    public PythonDebugLogRespVO logPage(Long id, Long userId, String debugId, int offset, int limit) {
        DppEtlTaskDebugDO record = ownedRecord(id, userId, debugId);
        if (offset < 0 || offset > 1000000 || limit < 1 || limit > 500) {
            throw invalid();
        }
        if ("DELETED".equals(record.getCleanupState())) {
            return new PythonDebugLogRespVO(offset, false, "", Collections.emptyMap(), "EXPIRED");
        }
        if (record.getProcessInstanceId() == null) {
            return new PythonDebugLogRespVO(offset, false, "", Collections.emptyMap(), "NO_NODE");
        }
        DsPythonDebugNodeDTO node = scheduler.getDebugNode(record.getProjectCode(),
                record.getProcessInstanceId(), record.getNodeCode());
        if (node == null) {
            return new PythonDebugLogRespVO(offset, false, "", Collections.emptyMap(), "NO_NODE");
        }
        Map<String, String> outputs = PythonDebugLog.outputs(node.getOutputs());
        try {
            String message = nodeInstances.getLogByNodeInstanceId(node.getId(), offset, limit).getMessage();
            // DS 可能在一批 stdout 中间分页。仅记住上一页验证过的连续位置，不缓存日志正文。
            String cursor = "dpp:python:stdout:" + record.getId() + ":" + node.getId() + ":";
            boolean continuation = offset > 0 && "1".equals(redis.get(cursor + offset));
            PythonDebugLog page = PythonDebugLog.parse(message, offset, continuation);
            if (page.isContinuation() && page.getLines() > 0) {
                redis.set(cursor + (offset + page.getLines()), "1", 3600);
            }
            return new PythonDebugLogRespVO(offset + page.getLines(), page.getLines() >= limit,
                    page.getMessage(), outputs, "OK");
        } catch (RuntimeException e) {
            // 日志文件可能尚未生成或已过期，不影响查看历史节点输出。
            return new PythonDebugLogRespVO(offset, false, "", outputs, "UNAVAILABLE");
        }
    }

    private PythonDebugRespVO response(DppEtlTaskDebugDO record) {
        return new PythonDebugRespVO(record.getId(), record.getStatus(), record.getSourceHash());
    }

    private void save(DppEtlTaskDebugDO record) {
        record.setUpdateTime(new Date());
        if (records.updateById(record) != 1) {
            throw unavailable();
        }
    }

    // 浏览器离开后继续核对已授权项目的试运行。与用户任务的周期调度无关。
    @Scheduled(fixedDelay = 30000)
    public void reconcile() {
        if (environments.getDebugWorkerGroups().isEmpty()) {
            return;
        }
        List<DppEtlTaskDebugDO> pending = records.selectPage(new Page<DppEtlTaskDebugDO>(1, 20, false),
                Wrappers.lambdaQuery(DppEtlTaskDebugDO.class)
                        .in(DppEtlTaskDebugDO::getProjectId, environments.getDebugWorkerGroups().keySet())
                        .eq(DppEtlTaskDebugDO::getCleanupState, "PENDING")
                        .orderByAsc(DppEtlTaskDebugDO::getUpdateTime)).getRecords();
        pending.forEach(item -> refresh(item, false));
    }

    private void refresh(DppEtlTaskDebugDO item, boolean requestStop) {
        String key = "dpp:python:debug:" + item.getId();
        String token = UUID.randomUUID().toString();
        if (!redis.setIfAbsent(key, token, 60)) {
            if (requestStop) {
                throw new ServiceException("dpp.python.debugRetry", "调试状态正在更新，请稍后重试");
            }
            return;
        }
        try {
            DppEtlTaskDebugDO record = records.selectById(item.getId());
            if (record == null || !"PENDING".equals(record.getCleanupState())) {
                return;
            }
            String status = record.getStatus();
            if ("CREATING".equals(status) || "SUBMITTING".equals(status)) {
                if (System.currentTimeMillis() - record.getUpdateTime().getTime() < SUBMIT_TIMEOUT_MILLIS) {
                    return;
                }
                if ("CREATING".equals(status)) {
                    finish(record, "REJECTED");
                    return;
                }
                record.setStatus("UNKNOWN");
            }
            if (StringUtils.equalsAny(status, "REJECTED", "STOP", "SUCCESS", "FAILURE")) {
                finish(record, status);
                return;
            }
            if (requestStop && canRequestStop(record.getStatus())) {
                // 未生成实例也要先落库，后续仅对身份核验通过的流程发停止命令。
                record.setStatus("STOP_REQUESTED");
                save(record);
            }
            ProcessInstance instance = record.getProcessInstanceId() == null
                    ? scheduler.getPythonInstance(record.getProjectCode(), record.getDefinitionCode(), record.getTriggerCode())
                    : scheduler.getProcessInstanceById(record.getProjectCode(), record.getProcessInstanceId());
            if (instance == null || instance.getId() == null || instance.getId() <= 0
                    || !record.getProjectCode().equals(instance.getProjectCode())
                    || !record.getDefinitionCode().equals(instance.getProcessDefinitionCode())
                    || record.getDefinitionVersion() != instance.getProcessDefinitionVersion()
                    || (record.getProcessInstanceId() != null && !record.getProcessInstanceId().equals(instance.getId()))) {
                save(record);
                return;
            }
            record.setProcessInstanceId(instance.getId());
            WorkflowExecutionStatus state = instance.getState();
            if (state == WorkflowExecutionStatus.SUCCESS || state == WorkflowExecutionStatus.FAILURE
                    || state == WorkflowExecutionStatus.STOP) {
                finish(record, state.name());
                return;
            }
            if (state == WorkflowExecutionStatus.READY_STOP) {
                record.setStatus("STOPPING");
            } else if ("STOP_REQUESTED".equals(record.getStatus())) {
                if (state != null && state.canStop()) {
                    sendStop(record);
                }
            } else if (!StringUtils.equalsAny(record.getStatus(), "STOPPING", "STOP_FAILED")) {
                record.setStatus(state == null ? "UNKNOWN" : "RUNNING");
            }
            save(record);
        } catch (RuntimeException e) {
            log.warn("Python 调试 {} 查询异常 {}", item.getId(), e.getClass().getSimpleName());
            if (requestStop) {
                throw unavailable();
            }
        } finally {
            redis.deleteIfValue(key, token);
        }
    }

    private void sendStop(DppEtlTaskDebugDO record) {
        record.setStatus("STOP_FAILED");
        save(record);
        DSExecuteDTO command = DSExecuteDTO.builder().processInstanceId(record.getProcessInstanceId())
                .executeType(ExecuteType.STOP).build();
        try {
            DsStatusRespDTO result = executor.execute(command, record.getProjectCode());
            record.setStatus(result != null && Boolean.TRUE.equals(result.getSuccess()) ? "STOPPING" : "STOP_FAILED");
        } catch (RuntimeException e) {
            // 请求超时后继续核对终态，只有用户明确重试才再次发送。
            log.warn("Python 调试 {} 停止响应待确认", record.getId());
        }
    }

    private void finish(DppEtlTaskDebugDO record, String status) {
        record.setStatus(status);
        record.setActiveKey(record.getId());
        if (record.getDefinitionCode() == null) {
            record.setCleanupState("NONE");
            save(record);
            return;
        }
        save(record);
        // 删除定义会级联删除实例。先下线，只有明确配置保留期的新记录才进入回收队列。
        try {
            DsStatusRespDTO offline = scheduler.releaseTask("OFFLINE", record.getProjectCode(), record.getDefinitionCode());
            if (offline != null && Boolean.TRUE.equals(offline.getSuccess())) {
                record.setCleanupState("OFFLINE");
                save(record);
            }
        } catch (RuntimeException e) {
            log.warn("Python 调试 {} 临时定义待下线", record.getId());
        }
    }

    private static ServiceException unavailable() {
        return new ServiceException("dpp.python.debugUnavailable", "调试环境未授权或暂不可用，请检查项目配置");
    }

    private static ServiceException invalid() {
        return new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
    }
}
