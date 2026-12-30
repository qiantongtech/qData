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

import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.api.ds.api.etl.DsNodeGenCodeRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsStartTaskReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveRespDTO;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlNodeService;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.enums.WorkflowExecutionStatus;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppShellConfig;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.module.dpp.utils.ds.DppShellProperties;

import javax.annotation.Resource;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class DppShellDebugService {

    private static final String PREFIX = "dpp:shell:debug:";
    private static final String PENDING = PREFIX + "pending";

    @Resource
    private DppShellProperties properties;

    @Resource
    private DppShellTaskService tasks;
    @Resource
    private IDsEtlTaskService scheduler;
    @Resource
    private IDsEtlNodeService nodes;
    @Resource
    private StringRedisTemplate redis;

    @Transactional
    public String start(Long id, Long userId, DppShellConfig config) {
        DppEtlTaskDO task = tasks.requireTask(id, false);
        DppShellProperties.Debug settings = properties.getDebug();
        long debugProject = settings.getProjectCode() > 0 ? settings.getProjectCode() : Long.parseLong(task.getProjectCode());
        String debugWorker = properties.getDebugWorkerGroup();
        if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(
                PREFIX + "rate:" + id, "1", 30, TimeUnit.SECONDS))) {
            throw new ServiceException("dpp.shell.debugAlreadySubmitted", "A debug request has already been submitted. Try again shortly.");
        }
        String token = UUID.randomUUID().toString();
        DsNodeGenCodeRespDTO generated = nodes.genCode(debugProject);
        if (generated == null || generated.getData() == null || generated.getData().isEmpty()) {
            throw new ServiceException("dpp.shell.debugNodeFailed", "Could not generate the Shell debug node.");
        }
        config.setFailRetryTimes(0);
        config.setTimeout(Math.min(config.getTimeout(), 10));
        DppEtlNewNodeSaveReqVO definition = DppShellTaskService.definition(task, config,
                generated.getData().get(0).toString(), debugWorker, settings.getEnvironmentCode());
        definition.setName("qdata_shell_debug_" + token.replace("-", ""));
        DsTaskSaveRespDTO saved = scheduler.createTask(TaskConverter.buildDsShellDebugSaveReq(definition), debugProject);
        if (saved == null || !Boolean.TRUE.equals(saved.getSuccess()) || saved.getData() == null) {
            throw new ServiceException("dpp.shell.debugTaskFailed", "Could not create the Shell debug task.");
        }
        String code = String.valueOf(saved.getData().getCode());
        String project = String.valueOf(debugProject);
        JSONObject record = JSONObject.of("id", id, "userId", userId, "project", project, "code", code);
        redis.opsForValue().set(PREFIX + token, record.toJSONString(), 7, TimeUnit.DAYS);
        redis.opsForZSet().add(PENDING, token, System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(15));
        try {
            DppShellTaskService.ensureAccepted(scheduler.releaseTask("ONLINE", project, code));
            DsStartTaskReqDTO start = TaskConverter.createDsStartTaskReqDTO(code);
            start.setWorkerGroup(debugWorker);
            DsStatusRespDTO response = scheduler.startTask(start, project);
            if (response == null) {
                record.put("submissionUnknown", true);
                redis.opsForValue().set(PREFIX + token, record.toJSONString(), 7, TimeUnit.DAYS);
            } else {
                DppShellTaskService.ensureAccepted(response);
            }
        } catch (RuntimeException failure) {
            // A transport failure may occur after DS accepts start. The sweeper
            // verifies the instance state using the recorded definition code.
            log.warn("Shell debug submission could not be confirmed for definition {}", code, failure);
            record.put("submissionUnknown", true);
            redis.opsForValue().set(PREFIX + token, record.toJSONString(), 7, TimeUnit.DAYS);
        }
        return token;
    }

    public JSONObject status(Long id, Long userId, String token) {
        tasks.requireTask(id, false);
        JSONObject record = record(token);
        if (record == null || !id.equals(record.getLong("id")) || !userId.equals(record.getLong("userId"))) {
            throw new ServiceException("dpp.shell.debugRecordMissing", "The Shell debug record does not exist.");
        }
        JSONObject result = record.getJSONObject("result");
        return result == null ? read(record) : result;
    }

    @Scheduled(fixedDelayString = "${qdata.shell.debug.cleanup-delay-ms:60000}")
    public void cleanup() {
        long now = System.currentTimeMillis();
        Set<String> due = redis.opsForZSet().rangeByScore(PENDING, 0, now, 0, 25);
        if (due == null) {
            return;
        }
        for (String token : due) {
            if (!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent(
                    PREFIX + "cleanup:" + token, "1", 60, TimeUnit.SECONDS))) {
                continue;
            }
            redis.opsForZSet().add(PENDING, token, now + TimeUnit.MINUTES.toMillis(2));
            try {
                JSONObject record = record(token);
                if (record == null) {
                    redis.opsForZSet().remove(PENDING, token);
                    continue;
                }
                JSONObject result = record.getJSONObject("result");
                if (result == null) {
                    result = read(record);
                    if (!result.getBooleanValue("finished") && result.getLong("instanceId") != null) {
                        continue;
                    }
                    if (result.getLong("instanceId") == null) {
                        result.put("state", "DEBUG_INSTANCE_MISSING");
                        result.put("finished", true);
                    }
                    record.put("result", result);
                    redis.opsForValue().set(PREFIX + token, record.toJSONString(), 1, TimeUnit.DAYS);
                }
                String project = record.getString("project");
                String code = record.getString("code");
                scheduler.releaseTask("OFFLINE", project, code);
                DppShellTaskService.ensureAccepted(scheduler.deleteTask(project, code));
                redis.opsForZSet().remove(PENDING, token);
            } catch (RuntimeException failure) {
                log.warn("Could not clean up Shell debug definition", failure);
            }
        }
    }

    private JSONObject read(JSONObject record) {
        String project = record.getString("project");
        ProcessInstance instance = scheduler.getLatestProcessInstance(project, record.getString("code"));
        if (instance == null) {
            return JSONObject.of("state", record.getBooleanValue("submissionUnknown") ? "DEBUG_SUBMISSION_PENDING" : "DEBUG_WAITING",
                    "finished", false);
        }
        WorkflowExecutionStatus state = instance.getState();
        boolean finished = state != null && (state.isSuccess() || state.isFailure() || state.isStop());
        String logText;
        boolean logUnavailable = false;
        try {
            logText = scheduler.getShellWorkerLog(project, instance.getId());
        } catch (ServiceException failure) {
            logText = "";
            logUnavailable = true;
        }
        JSONObject result = JSONObject.of("instanceId", instance.getId(), "state", state == null ? "" : state.name(),
                "startTime", instance.getStartTime(), "endTime", instance.getEndTime(), "finished", finished);
        result.put("log", logText);
        result.put("logUnavailable", logUnavailable);
        return result;
    }

    private JSONObject record(String token) {
        if (token == null || !token.matches("[a-f0-9-]{36}")) {
            return null;
        }
        return JSONObject.parseObject(redis.opsForValue().get(PREFIX + token));
    }
}
