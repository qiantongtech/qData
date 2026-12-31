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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.quartz.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.qiantong.qdata.api.ds.api.etl.DsStartTaskReqDTO;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.SecurityUtils;
import tech.qiantong.qdata.module.att.api.project.IAttProjectApi;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskUpdateQueryRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppShellConfig;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeLogDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskLogDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskNodeRelLogDO;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlNodeLogMapper;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskLogMapper;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskMapper;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskNodeRelLogMapper;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlTaskService;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlTaskInstanceService;
import tech.qiantong.qdata.module.dpp.dal.mapper.etl.DppEtlTaskInstanceMapper;
import tech.qiantong.qdata.module.dpp.service.instance.IDppTaskInstanceStatService;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;
import tech.qiantong.qdata.module.dpp.utils.ds.DppShellProperties;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlSchedulerSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlSchedulerPageReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlSchedulerDO;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlSchedulerService;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.DateTimeException;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class DppShellTaskService {

    private static final String SHELL = TaskComponentTypeEnum.SHELL_DEV.getCode();
    private static final String DRAFT_KEY = "shellDraft";

    @Resource
    private DppEtlTaskMapper taskMapper;
    @Resource
    private DppEtlTaskLogMapper taskLogMapper;
    @Resource
    private DppEtlTaskNodeRelLogMapper relationLogMapper;
    @Resource
    private DppEtlNodeLogMapper nodeLogMapper;
    @Resource
    private IDppEtlTaskService tasks;
    @Resource
    private IAttProjectApi projects;
    @Resource
    private IDsEtlTaskService scheduler;
    @Resource
    private IDppTaskInstanceStatService statistics;

    @Resource
    private IDppEtlTaskInstanceService instanceService;
    @Resource
    private DppEtlTaskInstanceMapper instanceMapper;

    @Resource
    private DppShellProperties properties;
    @Resource
    private IDppEtlSchedulerService schedules;

    private static final DateTimeFormatter SCHEDULE_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")
            .withResolverStyle(java.time.format.ResolverStyle.STRICT);

    public void checkSyntax(Long id, String script) {
        requireTask(id, false);
        checkSyntax(script);
    }

    private void checkSyntax(String script) {
        if (StringUtils.isBlank(script) || script.length() > 131072 || script.indexOf(0) >= 0) {
            throw new ServiceException("dpp.shell.scriptInvalid", "The Shell script is empty, too long, or contains a null byte.");
        }
        Path input = null;
        Path errors = null;
        Process process = null;
        try {
            input = Files.createTempFile("qdata-shell-", ".sh");
            errors = Files.createTempFile("qdata-shell-", ".err");
            Files.write(input, script.replace("\r\n", "\n").getBytes(StandardCharsets.UTF_8));
            ProcessBuilder builder = new ProcessBuilder("bash", "--noprofile", "--norc", "-n", input.toString());
            builder.environment().remove("BASH_ENV");
            builder.environment().remove("ENV");
            process = builder.redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(errors.toFile()).start();
            if (!process.waitFor(5, TimeUnit.SECONDS)) {
                throw new ServiceException("dpp.shell.analysisTimeout", "Shell syntax analysis timed out.");
            }
            if (process.exitValue() != 0) {
                String message = new String(Files.readAllBytes(errors), StandardCharsets.UTF_8)
                        .replace(input.toString(), "script");
                throw new ServiceException("dpp.shell.analysisFailed", "Shell syntax analysis failed: {0}", StringUtils.abbreviate(message, 500));
            }
        } catch (IOException e) {
            throw new ServiceException("dpp.shell.bashUnavailable", "Could not run the Bash syntax check.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServiceException("dpp.shell.analysisInterrupted", "Shell syntax analysis was interrupted.");
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
            deleteTemporaryFile(input);
            deleteTemporaryFile(errors);
        }
    }

    private void deleteTemporaryFile(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException ignored) {
                path.toFile().deleteOnExit();
            }
        }
    }

    public Map<String, Object> environment(Long id) {
        requireTask(id, false);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("workerGroup", properties.getWorkerGroup());
        Map<String, String> environments = new LinkedHashMap<>();
        properties.availableEnvironments().forEach((key, value) -> environments.put(key, String.valueOf(value)));
        result.put("environments", environments);
        return result;
    }

    @Transactional
    public void saveDraft(Long id, DppShellConfig config) {
        DppEtlTaskDO task = requireTask(id, true);
        validateConfig(config);
        properties.requireEnvironment(config.getEnvironment());
        JSONObject draft = draft(task);
        draft.put(DRAFT_KEY, config);
        taskMapper.update(null, Wrappers.lambdaUpdate(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getId, id)
                .set(DppEtlTaskDO::getDraftJson, draft.toJSONString()));
    }

    @Transactional
    public DppEtlTaskSaveReqVO saveDefinition(Long id, DppShellConfig config) {
        DppEtlTaskDO task = requireTask(id, true);
        if (Arrays.asList("1", "-3").contains(task.getStatus())) {
            throw new ServiceException("dpp.shell.offlineFirst", "Take the schedule and task offline before saving the Shell script.");
        }
        checkSyntax(config.getRawScript());
        DppEtlTaskUpdateQueryRespVO current = tasks.getuUpdateQueryInfo(id);
        String nodeCode = current.getTaskDefinitionList().isEmpty() ? task.getCode()
                : String.valueOf(current.getTaskDefinitionList().get(0).get("code"));
        DppShellConfig.TaskInfo taskInfo = config.getTask();
        if (taskInfo != null) {
            task.setName(taskInfo.getName().trim());
            task.setCatCode(taskInfo.getCatCode());
            task.setPersonCharge(taskInfo.getPersonCharge());
            task.setContactNumber(taskInfo.getContactNumber());
            task.setDescription(taskInfo.getDescription());
        }
        DppEtlNewNodeSaveReqVO request = definition(task, config, nodeCode, properties.getWorkerGroup(), properties.requireEnvironment(config.getEnvironment()));
        JSONObject draft = draft(task);
        draft.remove(DRAFT_KEY);
        request.setDraftJson(draft.toJSONString());
        request.setCreatorId(SecurityUtils.getUserId());
        request.setCreateBy(SecurityUtils.getUsername());
        request.setCreateTime(new Date());
        request.setUpdatorId(SecurityUtils.getUserId());
        request.setUpdateBy(SecurityUtils.getUsername());
        request.setUpdateTime(new Date());
        request.setId(String.valueOf(id));
        request.setCrontab(StringUtils.defaultIfBlank(config.getCrontab(), current.getCrontab()));
        DppEtlTaskSaveReqVO saved = task.getDsId() == null || task.getDsId() <= 0
                ? tasks.createProcessDefinition(request) : tasks.updateProcessDefinition(request);
        DppEtlSchedulerPageReqVO scheduleQuery = new DppEtlSchedulerPageReqVO();
        scheduleQuery.setTaskId(id);
        scheduleQuery.setTaskCode(saved.getCode());
        DppEtlSchedulerDO storedSchedule = schedules.getDppEtlSchedulerById(scheduleQuery);
        DppEtlSchedulerSaveReqVO schedule = new DppEtlSchedulerSaveReqVO();
        schedule.setId(storedSchedule.getId());
        schedule.setTimezoneId(config.getTimezoneId());
        schedule.setFailureStrategy("END".equals(config.getFailureStrategy()) ? "0" : "1");
        schedule.setStartTime(scheduleDate(config.getScheduleStart(), config.getTimezoneId(), storedSchedule.getStartTime()));
        schedule.setEndTime(scheduleDate(config.getScheduleEnd(), config.getTimezoneId(), storedSchedule.getEndTime()));
        schedules.updateDppEtlScheduler(schedule);
        return saved;
    }

    @Transactional
    public void run(Long id, Map<String, String> overrides, Long userId, String username) {
        DppEtlTaskDO task = requireTask(id, true);
        if (!"1".equals(task.getStatus())) {
            throw new ServiceException("dpp.shell.publishFirst", "Save the Shell task and bring it online first.");
        }
        DppShellConfig config = publishedConfig(tasks.getuUpdateQueryInfo(id));
        DsStartTaskReqDTO request = TaskConverter.createDsStartTaskReqDTO(task.getCode());
        request.setStartParams(startParams(config, overrides));
        request.setFailureStrategy(config.getFailureStrategy());
        request.setWorkerGroup(properties.getWorkerGroup());
        statistics.cacheManualExecutor(task.getCode(), userId, username);
        DsStatusRespDTO result = scheduler.startTask(request, task.getProjectCode());
        ensureAccepted(result);
    }

    public List<Map<String, Object>> versions(Long id) {
        DppEtlTaskDO task = requireTask(id, false);
        List<DppEtlTaskLogDO> history = taskLogMapper.selectList(Wrappers.lambdaQuery(DppEtlTaskLogDO.class)
                .eq(DppEtlTaskLogDO::getCode, task.getCode())
                .eq(DppEtlTaskLogDO::getProjectId, task.getProjectId()));
        List<Map<String, Object>> result = new ArrayList<>();
        for (DppEtlTaskLogDO version : history) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("version", version.getVersion());
            item.put("createdAt", version.getCreateTime());
            item.put("createdBy", version.getCreateBy());
            result.add(item);
        }
        result.sort((left, right) -> Long.compare((Long) right.get("version"), (Long) left.get("version")));
        return result;
    }

    public DppShellConfig version(Long id, Long version) {
        DppEtlTaskDO task = requireTask(id, false);
        List<DppEtlTaskNodeRelLogDO> relations = relationLogMapper.selectList(
                Wrappers.lambdaQuery(DppEtlTaskNodeRelLogDO.class)
                        .eq(DppEtlTaskNodeRelLogDO::getTaskCode, task.getCode())
                        .eq(DppEtlTaskNodeRelLogDO::getTaskVersion, version));
        for (DppEtlTaskNodeRelLogDO relation : relations) {
            DppEtlNodeLogDO node = nodeLogMapper.selectOne(Wrappers.lambdaQuery(DppEtlNodeLogDO.class)
                    .eq(DppEtlNodeLogDO::getCode, relation.getPostNodeCode())
                    .eq(DppEtlNodeLogDO::getVersion, relation.getPostNodeVersion())
                    .eq(DppEtlNodeLogDO::getComponentType, SHELL));
            if (node != null) {
                return JSON.parseObject(node.getParameters(), DppShellConfig.class);
            }
        }
        throw new ServiceException("dpp.shell.versionMissing", "The Shell version does not exist.");
    }

    public PageResult<DppEtlTaskInstanceDO> instances(Long id, int page) {
        DppEtlTaskDO task = requireTask(id, false);
        Page<DppEtlTaskInstanceDO> result = instanceMapper.selectPage(new Page<>(Math.max(1, page), 10),
                Wrappers.lambdaQuery(DppEtlTaskInstanceDO.class)
                        .eq(DppEtlTaskInstanceDO::getTaskCode, task.getCode())
                        .eq(DppEtlTaskInstanceDO::getProjectId, task.getProjectId())
                        .eq(DppEtlTaskInstanceDO::getDelFlag, false)
                        .orderByDesc(DppEtlTaskInstanceDO::getId));
        return new PageResult<>(result.getRecords(), result.getTotal());
    }

    public String instanceLog(Long id, Long instanceId) {
        DppEtlTaskDO task = requireTask(id, false);
        DppEtlTaskInstanceDO instance = instanceMapper.selectById(instanceId);
        if (instance == null || !task.getCode().equals(instance.getTaskCode())
                || !task.getProjectId().equals(instance.getProjectId())) {
            throw new ServiceException("dpp.shell.instanceMissing", "The Shell run instance does not exist.");
        }
        return instanceService.getLogByTaskInstanceId(instanceId);
    }

    static boolean isShellTask(DppEtlTaskDO task) {
        return task != null && "3".equals(task.getType()) && JSON.isValidObject(task.getDraftJson())
                && "6".equals(draft(task).getString("datasourceType"));
    }

    DppEtlTaskDO requireTask(Long id, boolean lock) {
        DppEtlTaskDO task = lock ? taskMapper.selectByIdForUpdate(id) : taskMapper.selectById(id);
        if (!isShellTask(task)
                || !projects.hasCurrentUserProjectAccess(task.getProjectId())) {
            throw new ServiceException("dpp.shell.taskInaccessible", "The Shell task does not exist or you do not have access.");
        }
        return task;
    }

    static DppEtlNewNodeSaveReqVO definition(DppEtlTaskDO task, DppShellConfig config, String nodeCode,
                                           String worker, long environment) {
        validateConfig(config);
        DppEtlNewNodeSaveReqVO request = new DppEtlNewNodeSaveReqVO();
        request.setName(task.getName());
        request.setDescription(task.getDescription());
        request.setPersonCharge(task.getPersonCharge());
        request.setContactNumber(task.getContactNumber());
        request.setCatCode(task.getCatCode());
        request.setProjectId(task.getProjectId());
        request.setProjectCode(Long.valueOf(task.getProjectCode()));
        request.setType("3");
        request.setRunMode(task.getRunMode());
        request.setExecutionType(config.getExecutionType());
        List<JSONObject> workflowParams = schedulerParams(config.getGlobalParams(), true);
        List<JSONObject> nodeParams = schedulerParams(config.getLocalParams(), false);
        // DS propagates a subprocess result only when the parent can see a workflow OUT parameter.
        for (JSONObject parameter : nodeParams) {
            if ("OUT".equals(parameter.getString("direct"))) {
                workflowParams.add(parameter);
            }
        }
        request.setGlobalParams(JSON.toJSONString(workflowParams));
        JSONObject params = JSONObject.from(config);
        params.remove("task");
        params.put("typaCode", "6");
        params.put("environmentCode", String.valueOf(environment));
        params.put("workerGroup", worker);
        params.put("localParams", nodeParams);
        JSONObject node = JSONObject.of("code", nodeCode, "name", task.getName(), "taskType", "SHELL",
                "componentType", SHELL, "workerGroup", worker);
        node.put("environmentCode", environment);
        node.put("timeout", config.getTimeout());
        node.put("failRetryTimes", config.getFailRetryTimes());
        node.put("failRetryInterval", config.getFailRetryInterval());
        node.put("taskParams", params);
        request.setTaskDefinitionList(JSON.toJSONString(Collections.singletonList(node)));
        request.setTaskRelationJson(JSON.toJSONString(Collections.singletonList(
                JSONObject.of("preTaskCode", 0, "postTaskCode", nodeCode,
                        "preTaskVersion", 0, "postTaskVersion", 0, "conditionType", "NONE"))));
        request.setLocations(Collections.singletonList(JSONObject.of("taskCode", nodeCode, "x", 0, "y", 0)));
        return request;
    }

    private static void validateConfig(DppShellConfig config) {
        if (config == null || StringUtils.isBlank(config.getRawScript())) {
            throw new ServiceException("dpp.shell.scriptRequired", "Enter a Shell script.");
        }
        if (!Arrays.asList("SERIAL_WAIT", "SERIAL_DISCARD", "PARALLEL").contains(config.getExecutionType())) {
            throw new ServiceException("dpp.shell.concurrencyInvalid", "The Shell concurrency policy is invalid.");
        }
        if (StringUtils.isNotBlank(config.getCrontab()) && !CronExpression.isValidExpression(config.getCrontab())) {
            throw new ServiceException("dpp.shell.cronInvalid", "The cron expression is invalid.");
        }
        if (!Arrays.asList("CONTINUE", "END").contains(config.getFailureStrategy())) {
            throw new ServiceException("dpp.shell.failureStrategyInvalid", "The Shell failure strategy is invalid.");
        }
        Date start = scheduleDate(config.getScheduleStart(), config.getTimezoneId(), null);
        Date end = scheduleDate(config.getScheduleEnd(), config.getTimezoneId(), null);
        if (start != null && end != null && !end.after(start)) {
            throw new ServiceException("dpp.shell.scheduleOrder", "The schedule end time must be after the start time.");
        }
        Set<String> inputNames = new HashSet<>();
        schedulerParams(config.getGlobalParams(), true).forEach(param -> inputNames.add(param.getString("prop")));
        for (JSONObject param : schedulerParams(config.getLocalParams(), false)) {
            if ("OUT".equals(param.getString("direct")) && inputNames.contains(param.getString("prop"))) {
                throw new ServiceException("dpp.shell.duplicateOutput", "Node outputs cannot share names with custom parameters.");
            }
        }
    }

    private static Date scheduleDate(String text, String timezone, Date fallback) {
        try {
            ZoneId zone = ZoneId.of(timezone);
            return StringUtils.isBlank(text) ? fallback
                    : Date.from(LocalDateTime.parse(text, SCHEDULE_TIME).atZone(zone).toInstant());
        } catch (DateTimeException | NullPointerException e) {
            throw new ServiceException("dpp.shell.scheduleFormat", "Check the schedule time zone and date format.");
        }
    }

    private static List<JSONObject> schedulerParams(List<DppShellConfig.Parameter> params, boolean global) {
        List<JSONObject> result = new ArrayList<>();
        Set<String> names = new HashSet<>();
        if (params == null) {
            return result;
        }
        for (DppShellConfig.Parameter param : params) {
            if (param == null || param.getProp() == null || !param.getProp().matches("[a-zA-Z_][a-zA-Z0-9_]{0,63}")
                    || "bizdate".equalsIgnoreCase(param.getProp()) || !names.add(param.getProp())) {
                throw new ServiceException("dpp.shell.parameterName", "A Shell parameter name is invalid, duplicated, or uses the reserved name bizdate.");
            }
            String direct = global ? "IN" : param.getDirect();
            if (!"IN".equals(direct) && !"OUT".equals(direct)) {
                throw new ServiceException("dpp.shell.parameterDirection", "The node parameter direction must be IN or OUT.");
            }
            String value = StringUtils.defaultString(param.getValue());
            if (!value.matches("[a-zA-Z0-9_.,/@:+ =-]{0,4096}")
                    && !(!global && "IN".equals(direct) && value.matches("\\$\\{[a-zA-Z_][a-zA-Z0-9_]*\\}"))) {
                throw new ServiceException("dpp.shell.parameterValue", "Schedule parameters support letters, numbers, and common path characters. Node inputs can also reference existing parameters.");
            }
            result.add(JSONObject.of("prop", param.getProp(), "direct", direct, "type", "VARCHAR", "value", value));
        }
        return result;
    }

    private static DppShellConfig publishedConfig(DppEtlTaskUpdateQueryRespVO current) {
        if (current.getTaskDefinitionList().isEmpty()) {
            throw new ServiceException("dpp.shell.notPublished", "The Shell task has not been published.");
        }
        return JSON.parseObject(JSON.toJSONString(current.getTaskDefinitionList().get(0).get("taskParams")), DppShellConfig.class);
    }

    private static String startParams(DppShellConfig config, Map<String, String> overrides) {
        if (overrides == null || overrides.isEmpty()) {
            return null;
        }
        Set<String> names = new HashSet<>();
        schedulerParams(config.getGlobalParams(), true).forEach(param -> names.add(param.getString("prop")));
        overrides.forEach((key, value) -> {
            if (!names.contains(key) || value == null || !value.matches("[a-zA-Z0-9_.,/@:+ =-]{0,4096}")) {
                throw new ServiceException("dpp.shell.runParametersInvalid", "A run parameter is undeclared or contains unsupported characters.");
            }
        });
        return JSON.toJSONString(overrides);
    }

    static void ensureAccepted(DsStatusRespDTO response) {
        if (response == null || !Boolean.TRUE.equals(response.getSuccess())) {
            if (response == null) {
                throw new ServiceException("dpp.shell.schedulerTimeout", "The scheduler did not respond in time. Check the run instances first.");
            }
            throw new ServiceException(response.getMsg());
        }
    }

    private static JSONObject draft(DppEtlTaskDO task) {
        return StringUtils.isBlank(task.getDraftJson()) ? new JSONObject() : JSON.parseObject(task.getDraftJson());
    }
}
