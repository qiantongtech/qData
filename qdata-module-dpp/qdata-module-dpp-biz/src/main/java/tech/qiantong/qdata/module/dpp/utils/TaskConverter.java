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

package tech.qiantong.qdata.module.dpp.utils;

import org.springframework.beans.factory.annotation.Value;
import tech.qiantong.qdata.module.att.api.resource.AttResolvedResource;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskExecuteEngineEnum;
import tech.qiantong.qdata.module.dpp.utils.ds.DppJarEngineProperties;
import tech.qiantong.qdata.module.dpp.utils.ds.DppFlinkConnectionProperties;
import tech.qiantong.qdata.module.dpp.utils.ds.component.other.FlinkComponent;
import tech.qiantong.qdata.module.dpp.utils.ds.component.other.ResourceTaskParameters;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.api.ds.api.etl.*;
import tech.qiantong.qdata.api.ds.api.etl.ds.*;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dpp.utils.ds.DppShellProperties;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.config.PythonEnvironmentConfig;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeLogDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentFactory;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class TaskConverter {
    private static IDaDatasourceApiService daDatasourceApiService;

    @Resource
    private void setDaDatasourceApiService(IDaDatasourceApiService daDatasourceApiService) {
        this.daDatasourceApiService = daDatasourceApiService;
    }

    // Default configuration constants
    private static final long DEFAULT_ENVIRONMENT_CODE = 133155949418208L; // Default environment code
    private static final String DEFAULT_WORKER_GROUP = "default"; // Default worker group
    private static final String DEFAULT_FLAG = "YES"; // Default flag, indicates node is enabled
    private static final String DEFAULT_IS_CACHE = "NO"; // Default cache disabled
    private static final String DEFAULT_TASK_PRIORITY = "MEDIUM"; // Default task priority
    private static final String DEFAULT_CONDITION_TYPE = "NONE"; // Default condition type is "NONE"

    private static final int DEFAULT_TASK_FAIL_RETRY_TIMES = 0; // failRetryTimes: failure retry count
    private static final int DEFAULT_TASK_DELAY_TIME = 0; // delayTime: delayed execution time
    private static final int DEFAULT_TASK_FAIL_RETRY_INTERVAL = 1; // failRetryInterval: failure retry interval
    private static final int DEFAULT_TASK_CPU_QUOTA = 1; // cpuQuota cpu配额
    private static final int DEFAULT_TASK_MEMORY_MAX = 1; // memoryMax 最大内存

    // DPP_ETL_SCHEDULER.CRON_EXPRESSION is NOT NULL without a database default,
    // so a blank crontab must fall back to this inert (offline) monthly schedule
    private static final String DEFAULT_CRONTAB = "0 0 0 1 * ?"; // First day of each month at midnight



    public static final String PROCESS_INSTANCE_LOG_KEY = "log:processInstanceLog:";//Process instance log key

    public static final String PROCESS_INSTANCE_RUN_KEY = "log:processInstanceRun:";//流程实例运行key

    public static final String PROCESS_INSTANCE_KEY = "process:instance:";//流程实例日志key

    public static final String PARENT_PROCESS_INSTANCE_COMMAND_PARAM_KEY = "parent:processInstanceCommandParam:";//

    public static final String ETL_READER_ID_KEY = "etl:reader:id:";

    public static final String ETL_READER_DATE_KEY = "etl:reader:date:";

    public static final String ETL_TRANSITION_ADDSEQUENCE_ID_KEY = "etl:transition:addSequence:id:";

    private static DppJarEngineProperties jarEngines = new DppJarEngineProperties();
    private static DppFlinkConnectionProperties flinkConnection;
    private static String sparkMaster;
    private static String flinkMaster;

    @Resource
    private void setJarEngines(DppJarEngineProperties properties) {
        jarEngines = properties;
    }

    @Resource
    private void setFlinkConnection(DppFlinkConnectionProperties properties) {
        flinkConnection = properties;
    }

    @Value("${ds.spark.master_url:}")
    private void setSparkMaster(String address) {
        sparkMaster = address;
    }

    @Value("${ds.flink.master_url:}")
    private void setFlinkMaster(String address) {
        flinkMaster = address;
    }

    private static DppShellProperties shellProperties = new DppShellProperties();

    @Resource
    private void setShellProperties(DppShellProperties properties) {
        shellProperties = properties;
    }

    private static DsTaskSaveReqDTO buildTaskBase(DppEtlNewNodeSaveReqVO request) {
        DsTaskSaveReqDTO task = new DsTaskSaveReqDTO();
        task.setName(request.getName());
        task.setDescription(request.getDescription());
        task.setExecutionType(request.getExecutionType());
        return task;
    }

    public static DsTaskSaveReqDTO buildDsTaskSaveReq(DppEtlNewNodeSaveReqVO request) {
        return buildDsTaskSaveReq(request, null);
    }

    public static DsTaskSaveReqDTO buildDsTaskSaveReq(DppEtlNewNodeSaveReqVO request,
                                                       PythonEnvironmentConfig.RuntimeSettings settings) {
        return buildDsTaskSaveReq(request, settings, null);
    }

    public static DsTaskSaveReqDTO buildDsTaskSaveReq(DppEtlNewNodeSaveReqVO request,
                                                       PythonEnvironmentConfig.RuntimeSettings settings, String debugId) {
        return buildDsTaskSaveReq(request, Collections.emptyMap(), false, settings, debugId);
    }

    public static DsTaskSaveReqDTO buildDsShellDebugSaveReq(DppEtlNewNodeSaveReqVO request) {
        return buildDsTaskSaveReq(request, Collections.emptyMap(), true, null, null);
    }

    public static DsTaskSaveReqDTO buildDsTaskSaveReq(DppEtlNewNodeSaveReqVO request,
            Map<String, List<AttResolvedResource>> resources, boolean debug,
            PythonEnvironmentConfig.RuntimeSettings settings, String debugId) {
        DsTaskSaveReqDTO task = buildTaskBase(request);
        if (StringUtils.isNotEmpty(request.getCode())) {
            task.setProcessDefinitionCode(Long.parseLong(request.getCode()));
        }
        List<Map<String, Object>> nodes = JSONUtils.convertTaskDefinitionJson(request.getTaskDefinitionList());
        JSONArray schedule = isPythonScript(request.getType(), request.getDraftJson())
                ? PythonScheduleParams.declarations(request.getDraftJson()) : null;
        List<Map<String, Object>> taskDefinition = buildTaskDefinition(nodes, resources, debug, schedule, settings, debugId);
        if (schedule != null) {
            task.setGlobalParams(PythonScheduleParams.globalParams(schedule, nodes.get(0)));
        } else if (taskDefinition.stream().anyMatch(node -> "SHELL".equals(node.get("taskType")))) {
            task.setGlobalParams(StringUtils.defaultIfBlank(request.getGlobalParams(), "[]"));
        }
        task.setTaskDefinitionJson(JSON.toJSONString(taskDefinition));
        task.setTaskRelationJson(buildTaskRelationJson(request.getTaskRelationJson()));
        task.setLocations(buildTaskNodeLocations(request.getLocations()));
        return task;
    }

    public static void applyDBSyncDefaults(DppEtlNewNodeSaveReqVO request) {
        if (StringUtils.isBlank(request.getType())) {
            request.setType("1");
        }
        if ("2".equals(request.getRunMode())) {
            request.setCrontab(resolveCrontab(request.getCrontab()));
        }
    }

    /** 同步向导正式保存时只提交一个节点，整库实时的节点和坐标由服务端预检后生成。 */
    public static DppEtlNodeSaveReqVO getDBSyncNode(DppEtlNewNodeSaveReqVO request) {
        List<DppEtlNodeSaveReqVO> nodes;
        try {
            nodes = JSON.parseArray(request.getTaskDefinitionList(), DppEtlNodeSaveReqVO.class);
        } catch (JSONException | IllegalArgumentException e) {
            throw new ServiceException("dpp.task.node", "任务节点或节点参数无效");
        }
        DppEtlNodeSaveReqVO node = nodes != null && nodes.size() == 1 ? nodes.get(0) : null;
        if (node == null || StringUtils.isBlank(node.getComponentType()) || MapUtils.isEmpty(node.getTaskParams())) {
            throw new ServiceException("dpp.task.node", "任务节点或节点参数无效");
        }
        List<Map<String, Object>> locations = request.getLocations();
        Map<String, Object> location = locations != null && locations.size() == 1 ? locations.get(0) : null;
        if (location == null || !NumberUtils.isParsable(String.valueOf(location.getOrDefault("x", 0)))
                || !NumberUtils.isParsable(String.valueOf(location.getOrDefault("y", 0)))) {
            throw new ServiceException("dpp.task.location", "请提供一个有效的任务节点坐标");
        }
        return node;
    }

    /** 保存本地节点和版本日志时使用与调度端相同的节点编码。 */
    public static DsTaskSaveReqDTO buildDBSyncTaskSaveReq(DppEtlNewNodeSaveReqVO request, DppEtlNodeSaveReqVO node,
                                                          Long id, String name, String code, Integer version) {
        node.setCode(code);
        request.setTaskDefinitionList(JSON.toJSONString(Collections.singletonList(node)));

        // 组件转换会写入执行脚本，与本地保存的业务参数分开。
        JSONObject parameters = JSON.parseArray(request.getTaskDefinitionList()).getJSONObject(0);
        DsTaskSaveReqDTO task = buildTaskBase(request);
        task.setTaskDefinitionJson(buildEtlDBSyncTaskDefinitionJson(
                node.getComponentType(), id, name, code, version, parameters));
        task.setTaskRelationJson(buildEtlTaskRelationJson(null, code));
        Map<String, Object> location = new HashMap<>(request.getLocations().get(0));
        location.put("taskCode", code);
        task.setLocations(buildTaskNodeLocations(Collections.singletonList(location)));
        return task;
    }

    private static String buildTaskNodeLocations(List<Map<String, Object>> locations) {
        // Parse the input JSON string into a List
        List<Map<String, Object>> list = locations;

        List<Map<String, Object>> result = new ArrayList<>();

        // Iterate over each node location info
        for (Map<String, Object> location : list) {
            Map<String, Object> locationMap = new HashMap<>();

            // Populate required fields
            locationMap.put("taskCode", Long.parseLong(String.valueOf(location.getOrDefault("taskCode", 0L)))); // Default taskCode is 0
            locationMap.put("x", location.getOrDefault("x", 0)); // Default x is 0
            locationMap.put("y", location.getOrDefault("y", 0)); // Default y is 0

            // Add the processed location info to the result list
            result.add(locationMap);
        }

        // Return the processed JSON string
        return JSON.toJSONString(result);
    }

    private static String buildTaskRelationJson(String taskRelationJson) {
        // Parse the input JSON string into a List
        List<Map<String, Object>> list = JSONUtils.convertTaskDefinitionJson(taskRelationJson);

        List<Map<String, Object>> result = new ArrayList<>();

        // Iterate over each relation node
        for (Map<String, Object> relation : list) {
            Map<String, Object> relationMap = new HashMap<>();

            // Populate default values and required fields
            relationMap.put("id", relation.getOrDefault("dsId", null)); // Default id is 0
            relationMap.put("preTaskCode", relation.getOrDefault("preTaskCode", 0L)); // Default preTaskCode is 0
            relationMap.put("preTaskVersion", relation.getOrDefault("preTaskVersion", 0)); // Default preTaskVersion is 0
            relationMap.put("postTaskCode", relation.getOrDefault("postTaskCode", 0L)); // Default postTaskCode is 0
            relationMap.put("postTaskVersion", relation.getOrDefault("postTaskVersion", 0)); // Default postTaskVersion is 0
            relationMap.put("conditionType", relation.getOrDefault("conditionType", DEFAULT_CONDITION_TYPE)); // Default condition type is "NONE"

            // Add the processed node relation to the result list
            result.add(relationMap);
        }

        // Return the processed JSON string
        return JSON.toJSONString(result);
    }

    /** 脚本类型取自数据开发草稿，不能根据数据源连接或 SQL 类型推断。 */
    public static boolean isPythonScript(String type, String draftJson) {
        if (!"3".equals(type) || StringUtils.isBlank(draftJson) || !JSON.isValidObject(draftJson)) {
            return false;
        }
        return "7".equals(JSON.parseObject(draftJson).getString("datasourceType"));
    }

    /** DS 更新响应的流程对象可能仍是旧版本，节点关系是保存后重新查询的结果。 */
    public static void alignPythonVersion(ProcessDefinition definition) {
        List<ProcessTaskRelation> relations = definition.getTaskRelationList();
        if (relations == null || relations.size() != 1) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }
        ProcessTaskRelation relation = relations.get(0);
        if (!StringUtils.equals(definition.getCode(), relation.getProcessDefinitionCode())
                || !StringUtils.equals(definition.getProjectCode(), relation.getProjectCode())
                || relation.getProcessDefinitionVersion() < definition.getVersion()) {
            throw new ServiceException("dpp.python.runVersion", "任务版本已变化，请刷新后重新运行");
        }
        int version = relation.getProcessDefinitionVersion();
        definition.setVersion(version);
        definition.getProcessDefinitionLog().setVersion(version);
    }

    /**
     * Build task definition 数据开发用到的
     *
     * @param taskDefinitionJson Task definition JSON string
     * @return Built task definition JSON string
     */
    public static String buildTaskDefinition(String taskDefinitionJson) {
        return JSON.toJSONString(buildTaskDefinition(JSONUtils.convertTaskDefinitionJson(taskDefinitionJson),
                Collections.emptyMap(), false, null, null, null));
    }

    private static List<Map<String, Object>> buildTaskDefinition(List<Map<String, Object>> list,
            Map<String, List<AttResolvedResource>> resources, boolean debug, JSONArray pythonSchedule,
            PythonEnvironmentConfig.RuntimeSettings settings, String debugId) {
        boolean python = pythonSchedule != null;
        if (python && (list == null || list.size() != 1 || list.get(0) == null)) {
            throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
        }

        List<Map<String, Object>> result = new ArrayList<>();

        //Custom parameters
        //        Map<String, Object> definitionJsonMap = JSONUtils.convertTaskDefinitionJsonMap(draftJson);


        // Iterate over each task definition
        for (Map<String, Object> task : list) {
            // Process default values and required fields for each task
            Map<String, Object> taskMap = new HashMap<>();

            // Set basic info fields
            taskMap.put("id", task.getOrDefault("dsId", null)); // Default id is 0
            taskMap.put("name", task.getOrDefault("name", "")); // Default empty string
            taskMap.put("code", task.getOrDefault("code", 0L)); // Default code is 0L
            taskMap.put("version", task.getOrDefault("version", 0)); // Default version is 1
            taskMap.put("description", task.getOrDefault("description", "")); // Default empty description
            taskMap.put("workerGroup", task.getOrDefault("workerGroup", DEFAULT_WORKER_GROUP)); // Default workerGroup is "default"
            taskMap.put("environmentCode", task.getOrDefault("environmentCode", DEFAULT_ENVIRONMENT_CODE)); // Default environment code
            taskMap.put("flag", DEFAULT_FLAG); // Default flag is "YES"
            taskMap.put("isCache", task.getOrDefault("isCache", DEFAULT_IS_CACHE)); // Default isCache is "NO"
            taskMap.put("taskPriority", task.getOrDefault("taskPriority", DEFAULT_TASK_PRIORITY)); // Default task priority is "MEDIUM"
            taskMap.put("taskType", task.get("taskType"));
            taskMap.put("taskExecuteType", "BATCH");

            //2025-06-25 Added new config item defaults
            taskMap.put("failRetryTimes", MapUtils.getObject(task, "failRetryTimes", DEFAULT_TASK_FAIL_RETRY_TIMES));
            taskMap.put("delayTime", MapUtils.getObject(task, "delayTime", DEFAULT_TASK_DELAY_TIME));
            taskMap.put("failRetryInterval", MapUtils.getObject(task, "failRetryInterval", DEFAULT_TASK_FAIL_RETRY_INTERVAL));

            //Wrap component taskParams
            String componentType = String.valueOf(task.get("componentType")); //Component type
            if (python && !(task.get("taskParams") instanceof Map)) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
            Map<String, Object> params = (Map<String, Object>) MapUtils.getObject(task, "taskParams");
            if (!python && "PYTHON".equalsIgnoreCase(MapUtils.getString(task, "taskType"))) {
                throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
            }
            if (python) {
                // 节点存储沿用编辑器的 sql 字段，只有下发给调度器的副本使用 rawScript。
                if (!"PYTHON".equals(task.get("taskType")) || !TaskComponentTypeEnum.SHELL_DEV.getCode().equals(componentType)
                        || !(params.get("sql") instanceof String) || StringUtils.isBlank((String) params.get("sql"))
                        || !DEFAULT_WORKER_GROUP.equals(taskMap.get("workerGroup"))
                        || task.containsKey("environmentCode") || params.containsKey("environmentCode")
                        || params.containsKey("rawScript")
                        || !Collections.emptyList().equals(params.getOrDefault("resourceList", Collections.emptyList()))) {
                    throw new ServiceException("dpp.python.invalid", "Python 离线脚本配置不正确，请重新保存");
                }
                if (debugId != null) {
                    taskMap.put("timeoutFlag", "OPEN");
                    taskMap.put("timeoutNotifyStrategy", "FAILED");
                    taskMap.put("timeout", 10);
                }
                // 仅从服务端校验过的环境取值，DS 在节点层读取这两个字段。
                PythonEnvironmentConfig.Option environment = settings == null ? null : settings.getEnvironment();
                if (environment != null) {
                    taskMap.put("workerGroup", environment.getWorkerGroup());
                    taskMap.put("environmentCode", Long.valueOf(environment.getCode()));
                }
                // Python 复用旧的组件编码，但不能经过 Shell 的 Bash 包装。
                Map<String, Object> pythonParams = new LinkedHashMap<>();
                JSONArray localParams = PythonScheduleParams.localParams(pythonSchedule, params.get("localParams"));
                pythonParams.put("localParams", localParams);
                pythonParams.put("resourceList", settings == null ? Collections.emptyList() : settings.getResourceList());
                pythonParams.put("rawScript", PythonScheduleParams.scriptWithArgs(pythonSchedule, (String) params.get("sql"),
                        localParams, params.get("scriptArgs"), debugId));
                taskMap.put("taskParams", pythonParams);
                result.add(taskMap);
                continue;
            }
            params = params == null ? new HashMap<>() : new HashMap<>(params);
            params.remove(ResourceTaskParameters.RESOLVED);
            List<AttResolvedResource> pinned = resources.get(String.valueOf(task.get("code")));
            if (pinned != null) {
                params.put(ResourceTaskParameters.RESOLVED, pinned);
            }
            boolean shell = TaskComponentTypeEnum.SHELL_DEV.getCode().equals(componentType);
            if (!shell && "SHELL".equalsIgnoreCase(String.valueOf(taskMap.get("taskType")))) {
                throw new ServiceException("dpp.shell.shellNodeRequired", "A Shell task must use a Shell node.");
            }
            if (shell) {
                String worker = debug ? shellProperties.getDebugWorkerGroup() : shellProperties.getWorkerGroup();
                taskMap.put("workerGroup", worker);
                String environment = Objects.toString(params.get("environment"), "default");
                taskMap.put("environmentCode", debug ? shellProperties.getDebug().getEnvironmentCode()
                        : shellProperties.requireEnvironment(environment));
                taskMap.put("taskType", "SHELL");
                // Keep qData settings that DS does not store tied to a distinct DS node version.
                params.put("configRevision", DigestUtils.sha256Hex(JSON.toJSONString(params, JSONWriter.Feature.MapSortField)));
                taskMap.put("timeout", task.getOrDefault("timeout", 10));
                taskMap.put("timeoutFlag", "OPEN");
                taskMap.put("timeoutNotifyStrategy", "FAILED");
            }
            if (TaskComponentTypeEnum.SPARK_JAR_DEV.getCode().equals(componentType)) {
                taskMap.put("taskType", DppTaskExecuteEngineEnum.SPARK.getValue());
                params.put("master", jarEngines.address(DppTaskExecuteEngineEnum.SPARK,
                        params.get("computeEngineCode"), sparkMaster));
            } else if (TaskComponentTypeEnum.FLINK_JAR_DEV.getCode().equals(componentType)) {
                taskMap.put("taskType", DppTaskExecuteEngineEnum.FLINK.getValue());
                params.put("jobManagerAddress", jarEngines.address(DppTaskExecuteEngineEnum.FLINK,
                        params.get("computeEngineCode"), flinkMaster));
            }

            if (TaskComponentTypeEnum.FLINK_DEV.getCode().equals(componentType)) {
                params.put(FlinkComponent.CONNECTION_PROPERTIES, flinkConnection);
            }

            // Add the task's taskParams to taskMap
            taskMap.put("taskParams", ComponentFactory.getComponentItem(componentType).parse(params));

            // Add the populated task to the result list
            result.add(taskMap);
        }

        return result;
    }


    /**
     * Convert DppEtlNewNodeSaveReqVO and ProcessDefinition to DppEtlTaskSaveReqVO
     *
     * @param dppEtlNewNodeSaveReqVO Task data from external request
     * @param data                   Process definition data
     * @return Converted DppEtlTaskSaveReqVO
     */
    public static DppEtlTaskSaveReqVO convertToDppEtlTaskSaveReqVO(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, ProcessDefinition data) {
        // Create DppEtlTaskSaveReqVO object
        DppEtlTaskSaveReqVO createReqVO = new DppEtlTaskSaveReqVO();

        // Populate task data
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());//Task type
        createReqVO.setName(data.getName()); // Task name
        createReqVO.setCode(String.valueOf(data.getCode())); // Task code
        createReqVO.setVersion(data.getVersion()); // Version number
        createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
        createReqVO.setProjectCode(String.valueOf(data.getProjectCode())); // Project code
        createReqVO.setDescription(dppEtlNewNodeSaveReqVO.getDescription()); // Description
        createReqVO.setLocations(data.getLocations()); // Node coordinate info
        createReqVO.setDsId(data.getId()); // DolphinScheduler ID

        String releaseState = dppEtlNewNodeSaveReqVO.getReleaseState();
        // Set status based on releaseState (0: offline, 1: online)
        if (StringUtils.equals("-2", releaseState) || StringUtils.equals("-3", releaseState)) {
            createReqVO.setStatus(releaseState); // Online
        } else if ("offline".equalsIgnoreCase(data.getReleaseState())) {
            createReqVO.setStatus("0"); // Offline
        } else if ("online".equalsIgnoreCase(data.getReleaseState())) {
            createReqVO.setStatus("1"); // Online
        } else {
            createReqVO.setStatus("0"); // Offline
        }
        createReqVO.setRemark(dppEtlNewNodeSaveReqVO.getRemark()); // Default remark (adjustable as needed)

        createReqVO.setExecutionType(data.getExecutionType());//Execution strategy
        // Populate creator and update time info
        createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
        createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
        createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
        createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
        createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
        createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

        createReqVO.setPersonCharge(dppEtlNewNodeSaveReqVO.getPersonCharge());
        createReqVO.setContactNumber(dppEtlNewNodeSaveReqVO.getContactNumber());
        createReqVO.setCatCode(dppEtlNewNodeSaveReqVO.getCatCode());
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());
        createReqVO.setDraftJson(dppEtlNewNodeSaveReqVO.getDraftJson());
        createReqVO.setRunMode(StringUtils.isEmpty(dppEtlNewNodeSaveReqVO.getRunMode()) ? "1" : dppEtlNewNodeSaveReqVO.getRunMode());
        //Temporarily meaningless parameter
        createReqVO.setTimeout(dppEtlNewNodeSaveReqVO.getTimeout());


        // Return the generated DppEtlTaskSaveReqVO
        return createReqVO;
    }

    public static DppEtlTaskLogSaveReqVO fromDppEtlTaskLogSaveReqVO(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, ProcessDefinition processDefinition) {
        // Create DppEtlTaskSaveReqVO object
        DppEtlTaskLogSaveReqVO createReqVO = new DppEtlTaskLogSaveReqVO();
        ProcessDefinitionLog data = processDefinition.getProcessDefinitionLog();
        // Populate task data
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());
        createReqVO.setName(data.getName()); // Task name
        createReqVO.setCode(String.valueOf(data.getCode())); // Task code
        createReqVO.setVersion(data.getVersion()); // Version number
        createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
        createReqVO.setProjectCode(String.valueOf(data.getProjectCode())); // Project code
        createReqVO.setDescription(dppEtlNewNodeSaveReqVO.getDescription()); // Description
        createReqVO.setLocations(data.getLocations()); // Node coordinate info
        createReqVO.setDsId(data.getId()); // DolphinScheduler ID

        // Set status based on releaseState (0: offline, 1: online)
        if ("online".equalsIgnoreCase(data.getReleaseState())) {
            createReqVO.setStatus("1"); // Online
        } else if ("offline".equalsIgnoreCase(data.getReleaseState())) {
            createReqVO.setStatus("0"); // Offline
        } else {
            createReqVO.setStatus("0"); // Offline
        }
        createReqVO.setRemark(""); // Default remark (adjustable as needed)

        createReqVO.setExecutionType(data.getExecutionType());//Execution strategy
        // Populate creator and update time info
        createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
        createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
        createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
        createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
        createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
        createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

        //Temporarily meaningless parameter
        createReqVO.setPersonCharge(dppEtlNewNodeSaveReqVO.getPersonCharge());
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());
        createReqVO.setTimeout(dppEtlNewNodeSaveReqVO.getTimeout());


        // Return the generated DppEtlTaskSaveReqVO
        return createReqVO;
    }

    /**
     * Convert DppEtlNewNodeSaveReqVO and DppEtlTaskSaveReqVO to DppEtlTaskLogSaveReqVO
     *
     * @param dppEtlNewNodeSaveReqVO Task data from external request
     * @param task                   Process definition data
     * @return Converted DppEtlTaskSaveReqVO
     */
    public static DppEtlTaskLogSaveReqVO fromDppEtlTaskLogSaveReqVO(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, DppEtlTaskSaveReqVO task) {
        // Create DppEtlTaskSaveReqVO object
        DppEtlTaskLogSaveReqVO createReqVO = new DppEtlTaskLogSaveReqVO();
        // Populate task data
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());
        createReqVO.setName(task.getName()); // Task name
        createReqVO.setCode(task.getCode()); // Task code
        createReqVO.setVersion(task.getVersion()); // Version number
        createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
        createReqVO.setProjectCode(task.getProjectCode()); // Project code
        createReqVO.setDescription(dppEtlNewNodeSaveReqVO.getDescription()); // Description
        createReqVO.setLocations(task.getLocations()); // Node coordinate info
        createReqVO.setDsId(task.getId()); // DolphinScheduler ID

        // Set status based on releaseState (0: offline, 1: online)
        if ("online".equalsIgnoreCase(task.getStatus())) {
            createReqVO.setStatus("1"); // Online
        } else if ("offline".equalsIgnoreCase(task.getStatus())) {
            createReqVO.setStatus("0"); // Offline
        } else {
            createReqVO.setStatus("0"); // Offline
        }
        createReqVO.setRemark(""); // Default remark (adjustable as needed)

        createReqVO.setExecutionType(task.getExecutionType());//Execution strategy
        // Populate creator and update time info
        createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
        createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
        createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
        createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
        createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
        createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

        //Temporarily meaningless parameter
        createReqVO.setPersonCharge(dppEtlNewNodeSaveReqVO.getPersonCharge());
        createReqVO.setType(dppEtlNewNodeSaveReqVO.getType());
        createReqVO.setTimeout(dppEtlNewNodeSaveReqVO.getTimeout());


        // Return the generated DppEtlTaskSaveReqVO
        return createReqVO;
    }

    public static DppEtlTaskLogSaveReqVO fromDppEtlTaskSaveReqVO(DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO) {
        DppEtlTaskLogSaveReqVO logSaveReqVO = new DppEtlTaskLogSaveReqVO();

        // Direct mapping of basic fields
        logSaveReqVO.setType(dppEtlTaskSaveReqVO.getType());
        logSaveReqVO.setName(dppEtlTaskSaveReqVO.getName());
        logSaveReqVO.setCode(dppEtlTaskSaveReqVO.getCode());
        logSaveReqVO.setVersion(dppEtlTaskSaveReqVO.getVersion());
        logSaveReqVO.setProjectId(dppEtlTaskSaveReqVO.getProjectId());
        logSaveReqVO.setProjectCode(dppEtlTaskSaveReqVO.getProjectCode());
        logSaveReqVO.setPersonCharge(dppEtlTaskSaveReqVO.getPersonCharge());
        logSaveReqVO.setLocations(dppEtlTaskSaveReqVO.getLocations());
        logSaveReqVO.setDescription(dppEtlTaskSaveReqVO.getDescription());
        logSaveReqVO.setTimeout(dppEtlTaskSaveReqVO.getTimeout());
        logSaveReqVO.setExtractionCount(dppEtlTaskSaveReqVO.getExtractionCount());
        logSaveReqVO.setWriteCount(dppEtlTaskSaveReqVO.getWriteCount());
        logSaveReqVO.setDsId(dppEtlTaskSaveReqVO.getDsId());
        logSaveReqVO.setRemark(dppEtlTaskSaveReqVO.getRemark());
        logSaveReqVO.setStatus(dppEtlTaskSaveReqVO.getStatus());


        // Populate creator and update time info
        logSaveReqVO.setCreatorId(dppEtlTaskSaveReqVO.getProjectId()); // Assuming project ID as creator ID (adjust as needed)
        logSaveReqVO.setCreateBy(dppEtlTaskSaveReqVO.getName()); // Assuming task name as creator (adjust as needed)
        logSaveReqVO.setCreateTime(dppEtlTaskSaveReqVO.getCreateTime()); // Set current time as creation time
        logSaveReqVO.setUpdatorId(dppEtlTaskSaveReqVO.getProjectId()); // Assuming project ID as updater ID (adjust as needed)
        logSaveReqVO.setUpdateBy(dppEtlTaskSaveReqVO.getName()); // Assuming task name as updater (adjust as needed)
        logSaveReqVO.setUpdateTime(dppEtlTaskSaveReqVO.getUpdateTime()); // Set current time as update time

        return logSaveReqVO;
    }


    public static List<DppEtlNodeSaveReqVO> convertToDppEtlNodeSaveReqVOList(ProcessDefinition processDefinition, DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        List<DppEtlNodeSaveReqVO> resultList = new ArrayList<>();

        //Extract input parameter info
        List<Map<String, Object>> list = JSONUtils.convertTaskDefinitionJson(dppEtlNewNodeSaveReqVO.getTaskDefinitionList());

        // Iterate over taskDefinitionList in ProcessDefinition
        for (TaskDefinition taskDefinition : processDefinition.getTaskDefinitionList()) {
            //Get the node definition data packaged by the frontend
            Map<String, Object> taskDefinitionMap = list.stream().filter(item -> {
                String code = MapUtils.getString(item, "code", "");
                return StringUtils.equals(taskDefinition.getCode(), code);
            }).findFirst().get();
            DppEtlNodeSaveReqVO createReqVO = new DppEtlNodeSaveReqVO();
            // 1. Task-related info
            createReqVO.setTaskType(dppEtlNewNodeSaveReqVO.getType());//Task type
            createReqVO.setType(taskDefinition.getTaskType()); // Node type
            createReqVO.setComponentType(String.valueOf(taskDefinitionMap.get("componentType")));//Component type
            createReqVO.setName(taskDefinition.getName()); // Task name
            createReqVO.setCode(String.valueOf(taskDefinition.getCode())); // Task code
            createReqVO.setVersion(taskDefinition.getVersion()); // Task version
            createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
            createReqVO.setProjectCode(String.valueOf(taskDefinition.getProjectCode())); // Project code

            createReqVO.setPriority(String.valueOf(taskDefinition.getTaskPriority()));//Task priority
            createReqVO.setFailRetryTimes((long) taskDefinition.getFailRetryTimes());
            createReqVO.setFailRetryInterval((long) taskDefinition.getFailRetryInterval());
            createReqVO.setTimeout((long) taskDefinition.getTimeout());
            createReqVO.setDelayTime((long) taskDefinition.getDelayTime());
            createReqVO.setCpuQuota((long) taskDefinition.getCpuQuota());
            createReqVO.setMemoryMax((long) taskDefinition.getMemoryMax());
            createReqVO.setDescription(taskDefinition.getDescription());
            createReqVO.setDsId(taskDefinition.getId()); // Set the task's dsId as the node's dsId

            createReqVO.setParameters(getTaskParamsAsJson(list, String.valueOf(taskDefinition.getCode()))); // Node parameters

            // Populate creator and update time info
            createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
            createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
            createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
            createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
            createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
            createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

            // Add to result list
            resultList.add(createReqVO);
        }
        return resultList;
    }

    public static String getTaskParamsAsJson(List<Map<String, Object>> list, String code) {
        // Find matching taskParams
        Optional<Map<String, Object>> matchingTaskParams = list.stream()
                .filter(task -> task != null && StringUtils.equals(code, MapUtils.getString(task, "code")))
                .map(task -> (Map<String, Object>) MapUtils.getObject(task, "taskParams"))
                .filter(taskParams -> taskParams != null)
                .findFirst();

        // If a matching taskParams is found, convert to JSON and return
        return matchingTaskParams.map(taskParams -> JSONUtils.toJson(taskParams))  // Call JSONUtils to convert to JSON
                .orElse(null);  // If no match found, return null
    }


    public static List<DppEtlNodeLogSaveReqVO> convertToDppEtlNodeLogSaveReqVOList(ProcessDefinition processDefinition, DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        List<DppEtlNodeLogSaveReqVO> resultList = new ArrayList<>();

        //Extract input parameter info
        List<Map<String, Object>> list = JSONUtils.convertTaskDefinitionJson(dppEtlNewNodeSaveReqVO.getTaskDefinitionList());

        // Iterate over taskDefinitionList in ProcessDefinition
        for (TaskDefinition taskDefinition : processDefinition.getTaskDefinitionList()) {
            //Get the node definition data packaged by the frontend
            Map<String, Object> taskDefinitionMap = list.stream().filter(item -> {
                String code = MapUtils.getString(item, "code", "");
                return StringUtils.equals(taskDefinition.getCode(), code);
            }).findFirst().get();
            DppEtlNodeLogSaveReqVO createReqVO = new DppEtlNodeLogSaveReqVO();

            // 1. Task-related info
            createReqVO.setTaskType(dppEtlNewNodeSaveReqVO.getType());//Task type
            createReqVO.setType(taskDefinition.getTaskType()); // Node type
            createReqVO.setComponentType(String.valueOf(taskDefinitionMap.get("componentType")));//Component type
            createReqVO.setName(taskDefinition.getName()); // Task name
            createReqVO.setCode(String.valueOf(taskDefinition.getCode())); // Task code
            createReqVO.setVersion((long) taskDefinition.getVersion()); // Task version
            createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
            createReqVO.setProjectCode(String.valueOf(taskDefinition.getProjectCode())); // Project code

            createReqVO.setPriority(String.valueOf(taskDefinition.getTaskPriority()));//Task priority
            createReqVO.setFailRetryTimes((long) taskDefinition.getFailRetryTimes());
            createReqVO.setFailRetryInterval((long) taskDefinition.getFailRetryInterval());
            createReqVO.setTimeout((long) taskDefinition.getTimeout());
            createReqVO.setDelayTime((long) taskDefinition.getDelayTime());
            createReqVO.setCpuQuota((long) taskDefinition.getCpuQuota());
            createReqVO.setMemoryMax((long) taskDefinition.getMemoryMax());
            createReqVO.setDescription(taskDefinition.getDescription());
            createReqVO.setDsId(taskDefinition.getId()); // Set the task's dsId as the node's dsId

            createReqVO.setParameters(getTaskParamsAsJson(list, String.valueOf(taskDefinition.getCode()))); // Node parameters

            // Populate creator and update time info
            createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
            createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
            createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
            createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
            createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
            createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

            // Add to result list
            resultList.add(createReqVO);
        }
        return resultList;
    }

    public static long getIdByCode(List<DppEtlNodeDO> dppEtlNodeDOList, String code, long preTaskVersion) {
        return dppEtlNodeDOList.stream()
                .filter(task -> StringUtils.equals(task.getCode(), code) && task.getVersion() == preTaskVersion)  // Match code
                .map(DppEtlNodeDO::getId)  // Get the corresponding id
                .findFirst()  // If a match is found, return the first one
                .orElse(-1L);  // If no match found, return default value -1
    }

    public static List<DppEtlTaskNodeRelSaveReqVO> convertToDppEtlTaskNodeRelSaveReqVOList(ProcessDefinition data, DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, List<DppEtlNodeDO> dppEtlNodeBatch, DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO) {
        List<DppEtlTaskNodeRelSaveReqVO> resultList = new ArrayList<>();

        // Iterate over taskRelationList in data, generate DppEtlTaskNodeRelSaveReqVO
        for (ProcessTaskRelation taskRelation : data.getTaskRelationList()) {
            DppEtlTaskNodeRelSaveReqVO taskNodeRelSaveReqVO = new DppEtlTaskNodeRelSaveReqVO();

            // 1. Populate task-node relation fields
            taskNodeRelSaveReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
            taskNodeRelSaveReqVO.setProjectCode(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode())); // Project code

            // Task-related fields
            taskNodeRelSaveReqVO.setTaskId(dppEtlTaskSaveReqVO.getId()); // Task ID
            taskNodeRelSaveReqVO.setTaskCode(String.valueOf(data.getCode())); // Task code
            taskNodeRelSaveReqVO.setTaskVersion(data.getVersion()); // Task version

            // Pre-node related fields
            taskNodeRelSaveReqVO.setPreNodeId(getIdByCode(dppEtlNodeBatch, String.valueOf(taskRelation.getPreTaskCode()), taskRelation.getPreTaskVersion())); // Pre-node ID
            taskNodeRelSaveReqVO.setPreNodeCode(String.valueOf(taskRelation.getPreTaskCode())); // Pre-node code
            taskNodeRelSaveReqVO.setPreNodeVersion(taskRelation.getPreTaskVersion()); // Pre-node version

            // Post-node related fields
            taskNodeRelSaveReqVO.setPostNodeId(getIdByCode(dppEtlNodeBatch, String.valueOf(taskRelation.getPostTaskCode()), taskRelation.getPostTaskVersion())); // Post-node ID
            taskNodeRelSaveReqVO.setPostNodeCode(String.valueOf(taskRelation.getPostTaskCode())); // Post-node code
            taskNodeRelSaveReqVO.setPostNodeVersion(taskRelation.getPostTaskVersion()); // Post-node version

            // Optional fields
            taskNodeRelSaveReqVO.setRemark(null); // Remark

            // 2. Populate create/modify info
            taskNodeRelSaveReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
            taskNodeRelSaveReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
            taskNodeRelSaveReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
            taskNodeRelSaveReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
            taskNodeRelSaveReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
            taskNodeRelSaveReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

            // Add to result list
            resultList.add(taskNodeRelSaveReqVO);
        }

        return resultList;
    }


    public static List<DppEtlTaskNodeRelLogSaveReqVO> convertToDppEtlTaskNodeRelLogSaveReqVOList(ProcessDefinition data, DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, List<DppEtlNodeLogDO> dppEtlNodeBatch, DppEtlTaskLogSaveReqVO dppEtlTaskSaveReqVO) {
        List<DppEtlTaskNodeRelLogSaveReqVO> resultList = new ArrayList<>();

        // Iterate over taskRelationList in data, generate DppEtlTaskNodeRelSaveReqVO
        for (ProcessTaskRelation taskRelation : data.getTaskRelationList()) {
            DppEtlTaskNodeRelLogSaveReqVO taskNodeRelSaveReqVO = new DppEtlTaskNodeRelLogSaveReqVO();

            // 1. Populate task-node relation fields
            taskNodeRelSaveReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
            taskNodeRelSaveReqVO.setProjectCode(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode())); // Project code

            // Task-related fields
            taskNodeRelSaveReqVO.setTaskId(dppEtlTaskSaveReqVO.getId()); // Task ID
            taskNodeRelSaveReqVO.setTaskCode(String.valueOf(data.getCode())); // Task code
            taskNodeRelSaveReqVO.setTaskVersion(data.getVersion()); // Task version

            // Pre-node related fields
            taskNodeRelSaveReqVO.setPreNodeId(getDppEtlNodeLogDOIdByCode(dppEtlNodeBatch, String.valueOf(taskRelation.getPreTaskCode()), taskRelation.getPreTaskVersion())); // Pre-node ID
            taskNodeRelSaveReqVO.setPreNodeCode(String.valueOf(taskRelation.getPreTaskCode())); // Pre-node code
            taskNodeRelSaveReqVO.setPreNodeVersion(taskRelation.getPreTaskVersion()); // Pre-node version

            // Post-node related fields
            taskNodeRelSaveReqVO.setPostNodeId(getDppEtlNodeLogDOIdByCode(dppEtlNodeBatch,
                    String.valueOf(taskRelation.getPostTaskCode()), taskRelation.getPostTaskVersion())); // Post-node ID
            taskNodeRelSaveReqVO.setPostNodeCode(String.valueOf(taskRelation.getPostTaskCode())); // Post-node code
            taskNodeRelSaveReqVO.setPostNodeVersion(taskRelation.getPostTaskVersion()); // Post-node version

            // Optional fields
            taskNodeRelSaveReqVO.setRemark(null); // Remark

            // 2. Populate create/modify info
            taskNodeRelSaveReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
            taskNodeRelSaveReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
            taskNodeRelSaveReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
            taskNodeRelSaveReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
            taskNodeRelSaveReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
            taskNodeRelSaveReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

            // Add to result list
            resultList.add(taskNodeRelSaveReqVO);
        }

        return resultList;
    }


    public static long getDppEtlNodeLogDOIdByCode(List<DppEtlNodeLogDO> dppEtlNodeDOList, String code, long preTaskVersion) {
        return dppEtlNodeDOList.stream()
                .filter(task -> StringUtils.equals(task.getCode(), code) && task.getVersion() == preTaskVersion)  // Match code
                .map(DppEtlNodeLogDO::getId)  // Get the corresponding id
                .findFirst()  // If a match is found, return the first one
                .orElse(-1L);  // If no match found, return default value -1
    }


    /**
     * Utility method to generate DsSchedulerSaveReqDTO.
     *
     * @param crontab               Cron expression
     * @param processDefinitionCode Task code
     * @return DsSchedulerSaveReqDTO
     */
    public static DsSchedulerSaveReqDTO createSchedulerRequest(String crontab, String processDefinitionCode) {
        // Get current time
        String startTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // Get time 100 years later
        long currentTime = System.currentTimeMillis();
        String endTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(currentTime + 100L * 365 * 24 * 60 * 60 * 1000));

        // Create DsSchedulerSaveReqDTO and set default values
        DsSchedulerSaveReqDTO dto = new DsSchedulerSaveReqDTO();
        dto.setSchedule(String.format("{\"startTime\":\"%s\",\"endTime\":\"%s\",\"crontab\":\"%s\",\"timezoneId\":\"Asia/Shanghai\"}", startTime, endTime, crontab));
        dto.setProcessDefinitionCode(processDefinitionCode);
        dto.setFailureStrategy("CONTINUE");
        dto.setWorkerGroup("default");
        dto.setTenantCode("default");

        return dto;
    }


    /**
     * Convert DsSchedulerRespDTO to DppEtlSchedulerSaveReqVO
     *
     * @param dsSchedulerRespDTO DsSchedulerRespDTO
     * @param dppEtlTaskDO
     * @return DppEtlSchedulerSaveReqVO
     */
    public static DppEtlSchedulerSaveReqVO convertToDppEtlSchedulerSaveReqVO(DsSchedulerRespDTO dsSchedulerRespDTO, DppEtlTaskDO dppEtlTaskDO) {
        // Create DppEtlSchedulerSaveReqVO object
        DppEtlSchedulerSaveReqVO reqVO = new DppEtlSchedulerSaveReqVO();

        // Extract data from dsSchedulerRespDTO and populate reqVO
        Schedule schedule = dsSchedulerRespDTO.getData();

        reqVO.setStartTime(schedule.getStartTime());
        reqVO.setEndTime(schedule.getEndTime());
        reqVO.setTimezoneId(schedule.getTimezoneId());
        reqVO.setCronExpression(schedule.getCrontab());
        reqVO.setFailureStrategy("1");

        // You can fill in default values or handle dsId and remark fields as needed
        reqVO.setDsId(schedule.getId()); // Assume dsId and id are the same
        reqVO.setRemark(null); // Remark can be modified based on actual requirements

        return reqVO;
    }


    /**
     * Utility method to generate DsSchedulerUpdateReqDTO.
     *
     * @param id                    Schedule ID
     * @param crontab               Cron expression
     * @param processDefinitionCode Task code
     * @return DsSchedulerUpdateReqDTO
     */
    public static DsSchedulerUpdateReqDTO createSchedulerUpdateRequest(Long id, String crontab, String processDefinitionCode) {
        // Get current time
        String startTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // Get time 100 years later
        long currentTime = System.currentTimeMillis();
        String endTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(currentTime + 100L * 365 * 24 * 60 * 60 * 1000));

        // Create DsSchedulerUpdateReqDTO and set default values
        DsSchedulerUpdateReqDTO dto = new DsSchedulerUpdateReqDTO();
        dto.setId(id); // Set schedule ID
        dto.setSchedule(String.format("{\"startTime\":\"%s\",\"endTime\":\"%s\",\"crontab\":\"%s\",\"timezoneId\":\"Asia/Shanghai\"}", startTime, endTime, crontab));
        dto.setProcessDefinitionCode(processDefinitionCode);
        dto.setFailureStrategy("CONTINUE");
        dto.setWorkerGroup("default");
        dto.setTenantCode("default");

        return dto;
    }


    /**
     * Convert DsSchedulerSaveReqDTO to DppEtlSchedulerSaveReqVO
     *
     * @param dppEtlNewNodeSaveReqVO
     * @return DppEtlSchedulerSaveReqVO
     */
    public static DppEtlSchedulerSaveReqVO convertToDppEtlSchedulerSaveReqVO(Long taskId, String taskCode, DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        // Create DppEtlSchedulerSaveReqVO object
        DppEtlSchedulerSaveReqVO reqVO = new DppEtlSchedulerSaveReqVO();

        // Populate fields directly from dsSchedulerSaveReqDTO
        reqVO.setTaskId(taskId);
        reqVO.setTaskCode(taskCode);

        // 获取当前时间
        String startTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        // Get the time 100 years from now.
        long currentTime = System.currentTimeMillis();
        Date date = new Date(currentTime + 100L * 365 * 24 * 60 * 60 * 1000);

        reqVO.setStartTime(new Date());
        reqVO.setEndTime(date);
        reqVO.setTimezoneId("Asia/Shanghai"); // Default timezone

        // CRON_EXPRESSION has no database default; blank crontab would fail the insert
        reqVO.setCronExpression(resolveCrontab(dppEtlNewNodeSaveReqVO.getCrontab()));
        reqVO.setFailureStrategy("1");
        reqVO.setStatus("0");


        // Populate dsId, assuming dsId is the same as ID
        reqVO.setDsId((long) -1);

        // Remark can be filled based on requirements

        return reqVO;
    }

    /**
     * Resolve a crontab for scheduler persistence. DPP_ETL_SCHEDULER.CRON_EXPRESSION is
     * NOT NULL with no database default, so callers that build scheduler rows from a
     * request VO must never pass a blank crontab through.
     *
     * @param crontab crontab from the request, may be blank (e.g. draft/Excel-upload creation)
     * @return the given crontab, or the inert monthly default used by seeded tasks
     */
    public static String resolveCrontab(String crontab) {
        return StringUtils.isBlank(crontab) ? DEFAULT_CRONTAB : crontab;
    }

    // Method to parse the time portion from the schedule field
    private static Date parseStartTime(String scheduleJson) {
        // 提取并解析开始时间 (假设你有方法从 JSON 解析出来)
        return new Date(); // Example, actually need to extract the corresponding time
    }

    private static Date parseEndTime(String scheduleJson) {
        // 提取并解析结束时间 (假设你有方法从 JSON 解析出来)
        return new Date(); // Example, actually need to extract the corresponding time
    }

    public static List<String> getPreAndPostNodeCodeList(List<DppEtlTaskNodeRelRespVO> dppEtlTaskNodeRelRespVOList) {
        List<String> result = new ArrayList<>();
        for (DppEtlTaskNodeRelRespVO vo : dppEtlTaskNodeRelRespVOList) {
            result.add(vo.getPreNodeCode());  // Add preNodeCode
            result.add(vo.getPostNodeCode()); // Add postNodeCode
        }
        return result;  // Return List<String>
    }


    public static DsStartTaskReqDTO createDsStartTaskReqDTO(String processDefinitionCode) {
        // Get current date in "yyyy-MM-dd" format
        String currentDate = DateUtil.today();
        // Construct scheduleTime field, fixed format "yyyy-MM-dd 00:00:00"
        String scheduleTime = String.format("{\"complementStartDate\":\"%s 00:00:00\",\"complementEndDate\":\"%s 00:00:00\"}", currentDate, currentDate);

        // Use builder pattern to create DsStartTaskReqDTO object, other fields are hardcoded values
        return DsStartTaskReqDTO.builder()
                .processDefinitionCode(JSONUtils.convertToLong(processDefinitionCode))
                .failureStrategy("CONTINUE")
                .warningType(DEFAULT_CONDITION_TYPE)
                .processInstancePriority(DEFAULT_TASK_PRIORITY)
                .scheduleTime(scheduleTime)
                .build();
    }


    /**
     * Build ETL node relation JSON data
     *
     * @param code
     * @return
     */
    public static String buildEtlTaskRelationJson(Long id, String code) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Object> taskRelation = new HashMap<>();
        taskRelation.put("id", id);
        taskRelation.put("preTaskCode", 0);
        taskRelation.put("preTaskVersion", 0);
        taskRelation.put("postTaskCode", Long.parseLong(code));
        taskRelation.put("postTaskVersion", 0);
        taskRelation.put("conditionType", "NONE");
        result.add(taskRelation);
        return JSON.toJSONString(result);
    }


    /** 将整库节点转换为调度器的 SEATUNNEL 任务定义。 */
    public static String buildEtlDBSyncTaskDefinitionJson(String componentType, Long id, String name, String code,
                                                          Integer version, JSONObject parameters) {
        Map<String, Object> taskMap = new HashMap<>();
        taskMap.put("id", id);
        taskMap.put("taskType", "SEATUNNEL");
        taskMap.put("taskExecuteType", "BATCH");
        taskMap.put("name", name);
        taskMap.put("code", code);
        taskMap.put("version", version);
        taskMap.put("description", "");
        taskMap.put("workerGroup", DEFAULT_WORKER_GROUP);
        taskMap.put("environmentCode", DEFAULT_ENVIRONMENT_CODE);
        taskMap.put("flag", DEFAULT_FLAG);
        taskMap.put("isCache", DEFAULT_IS_CACHE);
        taskMap.put("taskPriority", DEFAULT_TASK_PRIORITY);
        taskMap.put("failRetryTimes", MapUtils.getObject(parameters, "failRetryTimes", DEFAULT_TASK_FAIL_RETRY_TIMES));
        taskMap.put("delayTime", MapUtils.getObject(parameters, "delayTime", DEFAULT_TASK_DELAY_TIME));
        taskMap.put("memoryMax", MapUtils.getObject(parameters, "memoryMax", DEFAULT_TASK_FAIL_RETRY_INTERVAL));
        taskMap.put("cpuQuota", MapUtils.getObject(parameters, "cpuQuota", DEFAULT_TASK_FAIL_RETRY_INTERVAL));
        taskMap.put("taskParams", ComponentFactory.getComponentItem(componentType).parse(parameters.getJSONObject("taskParams")));
        return JSON.toJSONString(Collections.singletonList(taskMap));
    }

    public static List<DppEtlNodeSaveReqVO> convertToDppEtlNodeSaveReqVOList(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, Integer nodeVersion) {
        List<DppEtlNodeSaveReqVO> resultList = new ArrayList<>();
        //Extract input parameter info
        List<DppEtlNodeSaveReqVO> list = JSON.parseArray(dppEtlNewNodeSaveReqVO.getTaskDefinitionList(), DppEtlNodeSaveReqVO.class);

        // Iterate over taskDefinitionList in ProcessDefinition
        for (DppEtlNodeSaveReqVO createReqVO : list) {
            // 1. Task-related info
            createReqVO.setType(createReqVO.getTaskType());//Node type
            createReqVO.setTaskType(dppEtlNewNodeSaveReqVO.getType());//Task type
            createReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
            createReqVO.setProjectCode(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode())); // Project code
            // Populate creator and update time info
            createReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
            createReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
            createReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
            createReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
            createReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
            createReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time
            createReqVO.setParameters(JSON.toJSONString(createReqVO.getTaskParams()));
            // Add to result list
            resultList.add(createReqVO);
        }
        if (nodeVersion != null) {
            list.forEach(i -> i.setVersion(nodeVersion));
        }
        return resultList;
    }

    public static List<DppEtlNodeLogSaveReqVO> convertToDppEtlNodeLogSaveReqVOList(List<DppEtlNodeSaveReqVO> dppEtlNodeSaveReqVOList) {
        List<DppEtlNodeLogSaveReqVO> resultList = new ArrayList<>();
        for (DppEtlNodeSaveReqVO dppEtlNodeSaveReqVO : dppEtlNodeSaveReqVOList) {
            resultList.add(BeanUtils.toBean(dppEtlNodeSaveReqVO, DppEtlNodeLogSaveReqVO.class));
        }
        return resultList;
    }

    public static List<DppEtlTaskNodeRelSaveReqVO> convertToDppEtlTaskNodeRelSaveReqVOList(List<DppEtlNodeDO> dppEtlNodeBatch, DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, DppEtlTaskSaveReqVO dppEtlTaskSaveReqVO) {
        List<DppEtlTaskNodeRelSaveReqVO> resultList = new ArrayList<>();
        List<ProcessTaskRelation> list = JSON.parseArray(dppEtlNewNodeSaveReqVO.getTaskRelationJson(), ProcessTaskRelation.class);
        // Iterate over taskRelationList in data, generate DppEtlTaskNodeRelSaveReqVO
        for (ProcessTaskRelation taskRelation : list) {
            DppEtlTaskNodeRelSaveReqVO taskNodeRelSaveReqVO = new DppEtlTaskNodeRelSaveReqVO();

            // 1. Populate task-node relation fields
            taskNodeRelSaveReqVO.setProjectId(dppEtlNewNodeSaveReqVO.getProjectId()); // Project ID
            taskNodeRelSaveReqVO.setProjectCode(String.valueOf(dppEtlNewNodeSaveReqVO.getProjectCode())); // Project code

            // Task-related fields
            taskNodeRelSaveReqVO.setTaskId(dppEtlTaskSaveReqVO.getId()); // Task ID
            taskNodeRelSaveReqVO.setTaskCode(dppEtlTaskSaveReqVO.getCode()); // Task code
            taskNodeRelSaveReqVO.setTaskVersion(dppEtlTaskSaveReqVO.getVersion()); // Task version

            // Pre-node related fields
            taskNodeRelSaveReqVO.setPreNodeCode(taskRelation.getPreTaskCode()); // Pre-node code
            taskNodeRelSaveReqVO.setPreNodeVersion(taskRelation.getPreTaskVersion()); // Pre-node version
            if (StringUtils.isNotEmpty(taskNodeRelSaveReqVO.getPreNodeCode()) && taskNodeRelSaveReqVO.getPreNodeVersion() == 0) {
                taskNodeRelSaveReqVO.setPreNodeVersion(1);
            }
            taskNodeRelSaveReqVO.setPreNodeId(getIdByCode(dppEtlNodeBatch, taskNodeRelSaveReqVO.getPreNodeCode(), taskNodeRelSaveReqVO.getPreNodeVersion())); // Pre-node ID

            // Post-node related fields
            taskNodeRelSaveReqVO.setPostNodeCode(taskRelation.getPostTaskCode()); // Post-node code
            taskNodeRelSaveReqVO.setPostNodeVersion(taskRelation.getPostTaskVersion()); // Post-node version
            if (StringUtils.isNotEmpty(taskNodeRelSaveReqVO.getPostNodeCode()) && taskNodeRelSaveReqVO.getPostNodeVersion() == 0) {
                taskNodeRelSaveReqVO.setPostNodeVersion(1);
            }
            taskNodeRelSaveReqVO.setPostNodeId(getIdByCode(dppEtlNodeBatch, taskNodeRelSaveReqVO.getPostNodeCode(), taskNodeRelSaveReqVO.getPostNodeVersion())); // Post-node ID

            // Optional fields
            taskNodeRelSaveReqVO.setRemark(null); // Remark

            // 2. Populate create/modify info
            taskNodeRelSaveReqVO.setCreatorId(dppEtlNewNodeSaveReqVO.getCreatorId()); // Assuming project ID as creator ID (adjust as needed)
            taskNodeRelSaveReqVO.setCreateBy(dppEtlNewNodeSaveReqVO.getCreateBy()); // Assuming task name as creator (adjust as needed)
            taskNodeRelSaveReqVO.setCreateTime(dppEtlNewNodeSaveReqVO.getCreateTime()); // Set current time as creation time
            taskNodeRelSaveReqVO.setUpdatorId(dppEtlNewNodeSaveReqVO.getUpdatorId()); // Assuming project ID as updater ID (adjust as needed)
            taskNodeRelSaveReqVO.setUpdateBy(dppEtlNewNodeSaveReqVO.getUpdateBy()); // Assuming task name as updater (adjust as needed)
            taskNodeRelSaveReqVO.setUpdateTime(dppEtlNewNodeSaveReqVO.getUpdateTime()); // Set current time as update time

            // Add to result list
            resultList.add(taskNodeRelSaveReqVO);
        }
        return resultList;
    }

    public static List<DppEtlTaskNodeRelLogSaveReqVO> convertToDppEtlTaskNodeRelLogSaveReqVOList(List<DppEtlTaskNodeRelSaveReqVO> dppEtlTaskNodeRelSaveReqVOS) {
        List<DppEtlTaskNodeRelLogSaveReqVO> resultList = new ArrayList<>();
        for (DppEtlTaskNodeRelSaveReqVO dppEtlNodeSaveReqVO : dppEtlTaskNodeRelSaveReqVOS) {
            resultList.add(BeanUtils.toBean(dppEtlNodeSaveReqVO, DppEtlTaskNodeRelLogSaveReqVO.class));
        }
        return resultList;
    }
}
