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

package tech.qiantong.qdata.api.ds.service.etl;

import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsPythonDebugNodeDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsStartTaskReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessTaskRelation;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskInstance;
import tech.qiantong.qdata.api.ds.api.service.etl.IDsEtlTaskService;
import tech.qiantong.qdata.common.enums.CommandType;
import tech.qiantong.qdata.common.enums.Flag;
import tech.qiantong.qdata.common.enums.WorkflowExecutionStatus;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.httpClient.DsRequestUtils;
import tech.qiantong.qdata.common.httpClient.constants.QianTongDCApiType;
import tech.qiantong.qdata.common.utils.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Pattern;

/**
 * <P>
 * Description: DS data integration task related interface implementation
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-20 09:51
 **/
@Slf4j
@Service
public class DsEtlTaskServiceImpl implements IDsEtlTaskService {
    // Worker 也会整行打印嵌套的 JSON / HOCON 配置，连同包含凭据的配置行一起屏蔽。
    private static final Pattern WORKER_CREDENTIAL_LINE = Pattern.compile(
            "(?im)^[^\\r\\n]*?(?:password|passwd|pwd|secret[._-]?key|access[._-]?key|token|client[._-]?secret)"
                    + "[\\\\\"']*[ \\t]*[:=][^\\r\\n]*");

    @Value("${ds.base_url}")
    private String dsBaseUrl;

    @Value("${ds.token}")
    private String dsToken;
    @Override
    public DsTaskSaveRespDTO createTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, Long projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.CREATE_PROCESS_DEFINITION;
        return DsRequestUtils.requestForm(DsRequestUtils.replaceProjectCode(apiType.getUrl(), String.valueOf(projectCode)),
                apiType.getMethod(),
                JSONObject.parseObject(JSONObject.toJSONString(dsTaskSaveReqDTO)),
                DsTaskSaveRespDTO.class);
    }

    @Override
    public DsTaskSaveRespDTO updateTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, String projectCode, String taskCode) {
        QianTongDCApiType apiType = QianTongDCApiType.UPDATE_PROCESS_DEFINITION;
        return DsRequestUtils.requestForm(DsRequestUtils.replaceProjectCodeAndCode(apiType.getUrl(), String.valueOf(projectCode), taskCode),
                apiType.getMethod(),
                JSONObject.parseObject(JSONObject.toJSONString(dsTaskSaveReqDTO)),
                DsTaskSaveRespDTO.class);
    }

    @Override
    public ProcessDefinition getJobDefinition(String projectCode, String taskCode) {
        try (HttpResponse response = schedulerGet("/projects/" + projectCode + "/process-definition/" + taskCode).execute()) {
            JSONObject responseBody = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            JSONObject data = responseBody != null && Integer.valueOf(0).equals(responseBody.getInteger("code"))
                    ? responseBody.getJSONObject("data") : null;
            return jobDefinition(data, projectCode, taskCode);
        }
    }

    @Override
    public ProcessInstance getJobProcess(String projectCode, String taskCode, Long processId) {
        if (!StringUtils.isNumeric(projectCode) || !StringUtils.isNumeric(taskCode) || processId == null || processId <= 0) {
            return null;
        }
        String path = DsRequestUtils.replaceProjectCodeAndId(
                QianTongDCApiType.GET_PROCESS_INSTANCE_BY_ID.getUrl(), projectCode, processId);
        try (HttpResponse response = schedulerGet(path).timeout(2000).execute()) {
            JSONObject body = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            JSONObject data = body != null && Integer.valueOf(0).equals(body.getInteger("code"))
                    ? body.getJSONObject("data") : null;
            if (data == null || !processId.equals(data.getLong("id")) || !projectCode.equals(data.getString("projectCode"))
                    || !taskCode.equals(data.getString("processDefinitionCode"))) {
                return null;
            }
            ProcessInstance process = convertToProcessInstance(body);
            String subProcess = parseCode(data.get("isSubProcess"));
            if (subProcess == null) {
                subProcess = data.getString("isSubProcess");
            }
            if ("NO".equals(subProcess) || "0".equals(subProcess)) {
                process.setIsSubProcess(Flag.NO);
            } else if ("YES".equals(subProcess) || "1".equals(subProcess)) {
                process.setIsSubProcess(Flag.YES);
            }
            // DS 通过执行版本从定义日志生成 dagData，不能用后续发布的定义覆盖它。
            ProcessDefinition definition = jobDefinition(data.getJSONObject("dagData"), projectCode, taskCode);
            if (definition != null && definition.getVersion() == process.getProcessDefinitionVersion()) {
                process.setProcessDefinition(definition);
            }
            return process;
        } catch (RuntimeException e) {
            log.warn("作业执行版本不可用，项目编码={}，流程实例ID={}", projectCode, processId);
            return null;
        }
    }

    private ProcessDefinition jobDefinition(JSONObject data, String projectCode, String taskCode) {
        JSONObject definition = data == null ? null : data.getJSONObject("processDefinition");
        if (definition == null || definition.getIntValue("version") <= 0
                || data.getJSONArray("taskDefinitionList") == null || data.getJSONArray("processTaskRelationList") == null
                || !taskCode.equals(definition.getString("code")) || !projectCode.equals(definition.getString("projectCode"))) {
            return null;
        }
        ProcessDefinition result = definition.to(ProcessDefinition.class);
        result.setTaskDefinitionList(data.getList("taskDefinitionList", TaskDefinition.class));
        result.setTaskRelationList(data.getList("processTaskRelationList", ProcessTaskRelation.class));
        for (ProcessTaskRelation relation : result.getTaskRelationList()) {
            if (relation == null || relation.getProcessDefinitionVersion() != result.getVersion()
                    || (relation.getProcessDefinitionCode() != null && !taskCode.equals(relation.getProcessDefinitionCode()))
                    || (relation.getProjectCode() != null && !projectCode.equals(relation.getProjectCode()))) {
                return null;
            }
        }
        return result;
    }

    @Override
    public Long getSubProcessInstanceId(String projectCode, Long taskInstanceId) {
        if (!StringUtils.isNumeric(projectCode) || taskInstanceId == null || taskInstanceId <= 0) {
            return null;
        }
        String path = "/projects/" + projectCode + "/process-instances/query-sub-by-parent?taskId=" + taskInstanceId;
        // 关联补查不能长时间阻塞回调和详情轮询。
        try (HttpResponse response = schedulerGet(path).timeout(2000).execute()) {
            JSONObject result = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            JSONObject data = result != null && Integer.valueOf(0).equals(result.getInteger("code"))
                    ? result.getJSONObject("data") : null;
            return data == null ? null : data.getLong("subProcessInstanceId");
        } catch (RuntimeException e) {
            log.warn("查询调度子流程实例失败，项目编码={}，节点实例ID={}", projectCode, taskInstanceId);
            return null;
        }
    }

    @Override
    public int getDatabaseSyncVersion(String projectCode, String taskCode, String nodeCode, int nodeVersion) {
        String path = "/projects/" + projectCode + "/process-definition/" + taskCode;
        try (HttpResponse response = schedulerGet(path).execute()) {
            JSONObject result = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            JSONObject data = result != null && Integer.valueOf(0).equals(result.getInteger("code"))
                    ? result.getJSONObject("data") : null;
            JSONObject definition = data == null ? null : data.getJSONObject("processDefinition");
            JSONArray relations = data == null ? null : data.getJSONArray("processTaskRelationList");
            if (definition != null && taskCode.equals(definition.getString("code"))
                    && projectCode.equals(definition.getString("projectCode")) && relations != null && relations.size() == 1) {
                int version = definition.getIntValue("version");
                JSONObject relation = relations.getJSONObject(0);
                if (version > 0 && relation != null && version == relation.getIntValue("processDefinitionVersion")
                        && nodeCode.equals(relation.getString("postTaskCode"))
                        && nodeVersion == relation.getIntValue("postTaskVersion")) {
                    return version;
                }
            }
            throw new ServiceException("无法核对调度端整库任务版本，请刷新任务后重试");
        }
    }

    @Override
    public String getResourceFullName(String tenant, String relativePath) {
        // DS 3.2.2 的 query-file-name 将租户资源目录和 fileName 直接拼接。
        try (HttpResponse response = schedulerGet("/resources/query-file-name")
                .form("type", "FILE").form("tenantCode", tenant).form("fileName", "/" + relativePath).execute()) {
            JSONObject result = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            JSONObject file = result != null && Integer.valueOf(0).equals(result.getInteger("code"))
                    ? result.getJSONObject("data") : null;
            if (file == null || !Boolean.FALSE.equals(file.getBoolean("directory"))
                    || !tenant.equals(file.getString("userName"))) {
                return null;
            }
            String fullName = file.getString("fullName");
            return fullName != null && fullName.endsWith("/" + tenant + "/resources/" + relativePath) ? fullName : null;
        } catch (RuntimeException e) {
            log.warn("Failed to query DS resource metadata: {}", e.getClass().getSimpleName());
            return null;
        }
    }

    private HttpRequest schedulerGet(String path) {
        return HttpRequest.get(dsBaseUrl + path).header("token", dsToken).timeout(10000);
    }

    @Override
    public DsStatusRespDTO releaseTask(String releaseState, String projectCode, String code) {
        QianTongDCApiType apiType = QianTongDCApiType.RELEASE_PROCESS_DEFINITION;
        Map<String, Object> params = new HashMap<>();
        params.put("releaseState", releaseState);
        return DsRequestUtils.request(DsRequestUtils.replaceProjectCodeAndCode(apiType.getUrl(), projectCode, code),
                apiType.getMethod(),
                null, params,
                DsStatusRespDTO.class);
    }

    @Override
    public DsStatusRespDTO deleteTask(String projectCode, String code) {
        QianTongDCApiType apiType = QianTongDCApiType.DELETE_PROCESS_DEFINITION;
        return DsRequestUtils.request(DsRequestUtils.replaceProjectCodeAndCode(apiType.getUrl(), projectCode, code),
                apiType.getMethod(),
                null, null,
                DsStatusRespDTO.class);
    }

    @Override
    public DsStatusRespDTO startTask(DsStartTaskReqDTO dsStartTaskReqDTO, String projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.POST_START_PROCESS;
        return DsRequestUtils.requestForm(DsRequestUtils.replaceProjectCode(apiType.getUrl(), projectCode),
                apiType.getMethod(), JSONObject.parseObject(JSONObject.toJSONString(dsStartTaskReqDTO)),
                DsStatusRespDTO.class);
    }

    @Override
    public Long startPythonTask(DsStartTaskReqDTO request, String projectCode, String debugWorkerGroup) {
        // 普通启动的 DsStatusRespDTO.data 为 Boolean，不能用于识别触发编码。
        QianTongDCApiType api = QianTongDCApiType.POST_START_PROCESS;
        JSONObject form = JSONObject.parseObject(JSONObject.toJSONString(request));
        if (debugWorkerGroup != null) {
            form.put("workerGroup", debugWorkerGroup);
            form.put("timeout", 10);
        }
        JSONObject response = DsRequestUtils.requestForm(DsRequestUtils.replaceProjectCode(api.getUrl(), projectCode),
                api.getMethod(), form, JSONObject.class);
        if (response == null || response.getInteger("code") == null) {
            return null;
        }
        if (response.getIntValue("code") != 0) {
            return 0L;
        }
        String data = response.getString("data");
        return data != null && data.matches("[1-9][0-9]*") ? Long.valueOf(data) : null;
    }

    @Override
    public ProcessInstance getPythonInstance(String projectCode, String definitionCode, Long triggerCode) {
        String path = DsRequestUtils.replaceProjectCode(QianTongDCApiType.GET_PROCESS_INSTANCE_LIST.getUrl(), projectCode);
        // 启动响应丢失时只能按本次独占的临时定义查，不能取项目中最近一次运行。
        HttpRequest query = triggerCode == null
                ? schedulerGet(path).form("processDefineCode", definitionCode).form("pageNo", 1).form("pageSize", 2)
                : schedulerGet(path + "/trigger").form("triggerCode", triggerCode);
        try (HttpResponse response = query.execute()) {
            JSONObject result = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            if (result == null || !Integer.valueOf(0).equals(result.getInteger("code")) || result.get("data") == null) {
                return null;
            }
            JSONArray rows = triggerCode == null ? result.getJSONObject("data").getJSONArray("totalList")
                    : result.getJSONArray("data");
            if (rows == null || rows.size() != 1) {
                return null;
            }
            return parseProcessInstance(rows.getJSONObject(0));
        }
    }

    @Override
    public ProcessInstance getProcessInstanceById(String projectCode, Long processInstanceId) {
        QianTongDCApiType apiType = QianTongDCApiType.GET_PROCESS_INSTANCE_BY_ID;
        String path = DsRequestUtils.replaceProjectCodeAndId(apiType.getUrl(), projectCode, processInstanceId);
        try (HttpResponse response = schedulerGet(path).execute()) {
            JSONObject result = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            return result != null && Integer.valueOf(0).equals(result.getInteger("code"))
                    ? convertToProcessInstance(result) : null;
        }
    }

    @Override
    public ProcessInstance findSyncProcess(String projectCode, String taskCode, String requestId) {
        if (StringUtils.isBlank(requestId)) {
            return null;
        }
        // DS 3.2.2 按启动时间倒序返回。只接受本次启动参数，不能按时间或任务名认领其他执行。
        try (HttpResponse response = schedulerGet("/projects/" + projectCode + "/process-instances")
                .form("processDefineCode", taskCode).form("pageNo", 1).form("pageSize", 10).execute()) {
            JSONObject result = response.isOk() ? JSONObject.parseObject(response.body()) : null;
            JSONObject data = result != null && Integer.valueOf(0).equals(result.getInteger("code"))
                    ? result.getJSONObject("data") : null;
            JSONArray rows = data == null ? null : data.getJSONArray("totalList");
            ProcessInstance match = null;
            for (int i = 0; rows != null && i < rows.size(); i++) {
                JSONObject row = rows.getJSONObject(i);
                JSONObject command = row.getJSONObject("commandParam");
                JSONObject params = command == null ? null : command.getJSONObject("StartParams");
                if (params != null && requestId.equals(params.getString("qdataSyncStart"))
                        && projectCode.equals(row.getString("projectCode"))
                        && taskCode.equals(row.getString("processDefinitionCode"))) {
                    if (match != null) {
                        return null;
                    }
                    match = convertToProcessInstance(row);
                }
            }
            return match;
        }
    }

    private ProcessInstance convertToProcessInstance(JSONObject response) {
        return parseProcessInstance(getResponseData(response));
    }

    private ProcessInstance parseProcessInstance(JSONObject data) {
        if (data == null || data.isEmpty()) {
            return null;
        }
        ProcessInstance processInstance = new ProcessInstance();
        processInstance.setId(data.getLong("id"));
        processInstance.setProcessDefinitionCode(data.getString("processDefinitionCode"));
        Integer processDefinitionVersion = data.getInteger("processDefinitionVersion");
        if (processDefinitionVersion != null) {
            processInstance.setProcessDefinitionVersion(processDefinitionVersion);
        }
        processInstance.setProjectCode(data.getString("projectCode"));
        // DS 返回的流程实例中包含本次执行人；这里必须显式转换到 qData DTO，
        // 否则统计服务只能拿到 null，只能依赖手动执行缓存兜底。
        processInstance.setExecutorId(data.getLong("executorId"));
        processInstance.setExecutorName(data.getString("executorName"));
        processInstance.setState(parseWorkflowExecutionStatus(data.get("state")));
        processInstance.setStateHistory(data.getString("stateHistory"));
        processInstance.setScheduleTime(data.getDate("scheduleTime"));
        processInstance.setCommandStartTime(data.getDate("commandStartTime"));
        processInstance.setStartTime(data.getDate("startTime"));
        processInstance.setEndTime(data.getDate("endTime"));
        processInstance.setRunTimes(data.getInteger("runTimes"));
        processInstance.setName(data.getString("name"));
        processInstance.setCommandType(parseCommandType(data.get("commandType")));
        processInstance.setCommandParam(data.getString("commandParam"));
        Integer maxTryTimes = data.getInteger("maxTryTimes");
        if (maxTryTimes != null) {
            processInstance.setMaxTryTimes(maxTryTimes);
        }
        processInstance.setDataSource(data.getString("dataSource"));
        processInstance.setProcessInstanceId(data.getLong("processInstanceId"));
        return processInstance;
    }

    private JSONObject getResponseData(JSONObject response) {
        if (response == null) {
            return null;
        }
        Object data = response.get("data");
        if (data instanceof JSONObject) {
            return (JSONObject) data;
        }
        return response;
    }

    private WorkflowExecutionStatus parseWorkflowExecutionStatus(Object state) {
        String code = parseCode(state);
        if (StringUtils.isNotBlank(code)) {
            try {
                return WorkflowExecutionStatus.of(Integer.parseInt(code));
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        if (state == null) {
            return null;
        }
        String stateText = String.valueOf(state);
        for (WorkflowExecutionStatus workflowExecutionStatus : WorkflowExecutionStatus.values()) {
            if (StringUtils.equalsIgnoreCase(workflowExecutionStatus.name(), stateText)) {
                return workflowExecutionStatus;
            }
        }
        return null;
    }

    private String parseCode(Object codeObj) {
        if (codeObj == null) {
            return null;
        }
        if (codeObj instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) codeObj;
            if (jsonObject.containsKey("code")) {
                return jsonObject.getString("code");
            }
            if (jsonObject.containsKey("value")) {
                return jsonObject.getString("value");
            }
            return null;
        }
        if (codeObj instanceof Number) {
            return String.valueOf(((Number) codeObj).intValue());
        }
        String code = String.valueOf(codeObj);
        return code.matches("\\d+") ? code : null;
    }

    private CommandType parseCommandType(Object commandType) {
        String code = parseCode(commandType);
        if (StringUtils.isNotBlank(code)) {
            try {
                return CommandType.of(Integer.parseInt(code));
            } catch (IllegalArgumentException e) {
                return null;
            }
        }
        if (commandType == null) {
            return null;
        }
        String commandTypeText = String.valueOf(commandType);
        for (CommandType type : CommandType.values()) {
            if (StringUtils.equalsIgnoreCase(type.name(), commandTypeText)) {
                return type;
            }
        }
        return null;
    }

    @Override
    public DsPythonDebugNodeDTO getDebugNode(String projectCode, Long instanceId, String nodeCode) {
        JSONArray tasks = processTasks(projectCode, instanceId);
        if (tasks.isEmpty()) {
            return null;
        }
        JSONObject task = requirePythonNode(tasks, instanceId);
        if (!nodeCode.equals(task.getString("taskCode")) || task.getLongValue("id") <= 0) {
            throw new ServiceException("dpp.python.outputUnavailable", "无法核对 Python 节点实例");
        }
        return new DsPythonDebugNodeDTO(task.getLong("id"), pythonOutputs(task));
    }

    @Override
    public Map<String, String> getPythonOutputs(String projectCode, Long processInstanceId) {
        return pythonOutputs(requirePythonNode(processTasks(projectCode, processInstanceId), processInstanceId));
    }

    private static JSONObject requirePythonNode(JSONArray tasks, Long instanceId) {
        JSONObject task = tasks.size() == 1 ? tasks.getJSONObject(0) : null;
        if (task == null || !"PYTHON".equals(task.getString("taskType"))
                || !instanceId.equals(task.getLong("processInstanceId"))) {
            throw new ServiceException("dpp.python.outputUnavailable", "无法核对 Python 节点实例");
        }
        return task;
    }

    // 声明和实际值均取自同一历史节点实例，不读取当前草稿，也不返回完整变量池。
    static Map<String, String> pythonOutputs(JSONObject task) {
        Map<String, String> result = new LinkedHashMap<>();
        JSONObject params = task.getJSONObject("taskParams");
        JSONArray declarations = params == null ? null : params.getJSONArray("localParams");
        JSONArray pool = task.getJSONArray("varPool");
        if (declarations == null || pool == null) {
            return result;
        }
        Map<String, String> values = new HashMap<>();
        for (int i = 0; i < pool.size(); i++) {
            JSONObject item = pool.getJSONObject(i);
            String value = item.getString("value");
            if ("OUT".equals(item.getString("direct")) && StringUtils.isNotEmpty(value)) {
                values.put(item.getString("prop"), value);
            }
        }
        for (int i = 0; i < declarations.size(); i++) {
            JSONObject item = declarations.getJSONObject(i);
            String name = item.getString("prop");
            if ("OUT".equals(item.getString("direct")) && values.containsKey(name)) {
                result.put(name, values.get(name));
            }
        }
        return result;
    }

    @Override
    public ProcessInstance getLatestProcessInstance(String projectCode, String processCode) {
        String path = DsRequestUtils.replaceProjectCode(QianTongDCApiType.GET_PROCESS_INSTANCE_LIST.getUrl(), projectCode);
        try (HttpResponse response = schedulerGet(path).form("processDefineCode", processCode)
                .form("pageNo", 1).form("pageSize", 1).execute()) {
            JSONObject data = schedulerData(response);
            JSONArray instances = data.getJSONArray("totalList");
            if (instances == null || instances.isEmpty()) {
                return null;
            }
            JSONObject instance = instances.getJSONObject(0);
            if (!processCode.equals(instance.getString("processDefinitionCode"))) {
                throw new ServiceException("dpp.shell.debugInstanceMismatch", "The debug instance does not match the debug workflow.");
            }
            return convertToProcessInstance(JSONObject.of("data", instance));
        }
    }

    @Override
    public String getShellWorkerLog(String projectCode, Long processInstanceId) {
        String path = DsRequestUtils.replaceProjectCodeAndId(
                QianTongDCApiType.GET_PROCESS_INSTANCE_BY_ID.getUrl(), projectCode, processInstanceId);
        try (HttpResponse response = schedulerGet(path + "/tasks").execute()) {
            JSONArray nodes = schedulerData(response).getJSONArray("taskList");
            if (nodes == null) {
                return "";
            }
            for (int index = 0; index < nodes.size(); index++) {
                JSONObject node = nodes.getJSONObject(index);
                if ("SHELL".equals(node.getString("taskType"))) {
                    try (HttpResponse logResponse = schedulerGet("/log/detail")
                            .form("taskInstanceId", node.getLong("id")).form("skipLineNum", 0)
                            .form("limit", 1000).execute()) {
                        return StringUtils.abbreviate(schedulerData(logResponse).getString("message"), 256000);
                    }
                }
            }
            return "";
        }
    }

    private JSONObject schedulerData(HttpResponse response) {
        JSONObject body = response.isOk() ? JSONObject.parseObject(response.body()) : null;
        JSONObject data = body != null && Integer.valueOf(0).equals(body.getInteger("code"))
                ? body.getJSONObject("data") : null;
        if (data == null) {
            throw new ServiceException("dpp.shell.schedulerQueryFailed", "Could not retrieve scheduling data from DolphinScheduler.");
        }
        return data;
    }

    private JSONArray processTasks(String projectCode, Long processInstanceId) {
        String processPath = DsRequestUtils.replaceProjectCodeAndId(
                QianTongDCApiType.GET_PROCESS_INSTANCE_BY_ID.getUrl(), projectCode, processInstanceId);
        JSONArray tasks;
        try (HttpResponse response = schedulerGet(processPath + "/tasks").execute()) {
            if (!response.isOk()) {
                throw new ServiceException("查询 DolphinScheduler 节点实例失败");
            }
            JSONObject result = JSONObject.parseObject(response.body());
            if (result == null || !Integer.valueOf(0).equals(result.getInteger("code"))
                    || result.getJSONObject("data") == null) {
                throw new ServiceException("查询 DolphinScheduler 节点实例失败");
            }
            tasks = result.getJSONObject("data").getJSONArray("taskList");
        }

        if (tasks == null) {
            throw new ServiceException("调度器未返回节点实例列表");
        }
        return tasks;
    }

    @Override
    public TaskInstance getSeaTunnelTaskInstance(String projectCode, Long processInstanceId) {
        JSONArray tasks = processTasks(projectCode, processInstanceId);
        if (tasks.size() != 1) {
            return null;
        }
        JSONObject task = tasks.getJSONObject(0);
        if (!"SEATUNNEL".equalsIgnoreCase(task.getString("taskType"))
                || !processInstanceId.equals(task.getLong("processInstanceId"))) {
            return null;
        }
        return tasks.getObject(0, TaskInstance.class);
    }

    @Override
    public String getSeaTunnelWorkerLog(String projectCode, Long processInstanceId) {
        JSONArray tasks = processTasks(projectCode, processInstanceId);
        StringJoiner logs = new StringJoiner("\n");
        for (int i = 0; i < tasks.size(); i++) {
            JSONObject task = tasks.getJSONObject(i);
            if ("SEATUNNEL".equalsIgnoreCase(task.getString("taskType"))) {
                String content = downloadWorkerLog(projectCode, task.getLong("id"));
                if (StringUtils.isNotBlank(content)) {
                    logs.add(content);
                }
            }
        }
        return logs.length() == 0 ? null : logs.toString();
    }

    private String downloadWorkerLog(String projectCode, Long nodeId) {
        String path = "/log/" + projectCode + "/download-log";
        try (HttpResponse response = schedulerGet(path).form("taskInstanceId", nodeId).execute()) {
            // DS 也可能以 HTTP 200 返回 JSON 错误，只有文件响应才是 Worker 日志。
            if (!response.isOk() || (response.header(Header.CONTENT_DISPOSITION) == null
                    && !StringUtils.startsWithIgnoreCase(response.header(Header.CONTENT_TYPE), "application/octet-stream"))) {
                throw new ServiceException("下载 DolphinScheduler Worker 日志失败");
            }
            String content = new String(response.bodyBytes(), StandardCharsets.UTF_8);
            return content;
        }
    }

    @Override
    public DsTaskSaveRespDTO batchCopy(String code, String projectCode) {
        QianTongDCApiType apiType = QianTongDCApiType.BATCH_COPY_PROCESS_DEFINITION;

        // URL concatenation
        String url = DsRequestUtils.replaceProjectCode(apiType.getUrl(), projectCode);

        // Form parameters
        Map<String, Object> params = new HashMap<>();
        params.put("codes", code);
        params.put("targetProjectCode", projectCode);

        // Invoke
        return DsRequestUtils.requestForm(url, apiType.getMethod(), params, DsTaskSaveRespDTO.class);
    }
}
