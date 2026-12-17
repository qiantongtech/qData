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

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.api.ds.api.etl.*;
import tech.qiantong.qdata.api.ds.api.etl.ds.*;
import tech.qiantong.qdata.common.database.DbDialect;
import tech.qiantong.qdata.common.database.DialectFactory;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.constants.DbType;
import tech.qiantong.qdata.common.database.core.DbColumn;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.da.api.datasource.dto.DaDatasourceRespDTO;
import tech.qiantong.qdata.module.da.api.service.asset.IDaDatasourceApiService;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlNodeLogDO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentFactory;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;
import tech.qiantong.qdata.neo4j.node.TableNode;
import tech.qiantong.qdata.neo4j.node.ColumnNode;
import tech.qiantong.qdata.neo4j.node.TaskNode;
import tech.qiantong.qdata.neo4j.rel.TableToTaskRel;
import tech.qiantong.qdata.neo4j.rel.TaskToTableRel;
import tech.qiantong.qdata.neo4j.service.LineageDataService;
import tech.qiantong.qdata.neo4j.service.LineageDataService.ColumnMapping;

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

    public static DsTaskSaveReqDTO buildDsTaskSaveReq(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {//name
        //Create return entity
        DsTaskSaveReqDTO dsTaskSaveReqDTO = new DsTaskSaveReqDTO();
        //1. Wrap basic parameters
        dsTaskSaveReqDTO.setName(dppEtlNewNodeSaveReqVO.getName());
        if (StringUtils.isNotEmpty(dppEtlNewNodeSaveReqVO.getCode())) {
            dsTaskSaveReqDTO.setProcessDefinitionCode(Long.parseLong(dppEtlNewNodeSaveReqVO.getCode()));
        }
        dsTaskSaveReqDTO.setDescription(dppEtlNewNodeSaveReqVO.getDescription());
        dsTaskSaveReqDTO.setExecutionType(dppEtlNewNodeSaveReqVO.getExecutionType());


        //2. Wrap node definitions
        String taskDefinition = buildTaskDefinition(dppEtlNewNodeSaveReqVO.getTaskDefinitionList());

        String taskRelation = buildTaskRelationJson(dppEtlNewNodeSaveReqVO.getTaskRelationJson());

        String location = buildTaskNodeLocations(dppEtlNewNodeSaveReqVO.getLocations());


        dsTaskSaveReqDTO.setTaskDefinitionJson(taskDefinition);
        dsTaskSaveReqDTO.setTaskRelationJson(taskRelation);
        dsTaskSaveReqDTO.setLocations(location);


        return dsTaskSaveReqDTO;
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

    /**
     * Build task definition 数据开发用到的
     *
     * @param taskDefinitionJson Task definition JSON string
     * @return Built task definition JSON string
     */
    public static String buildTaskDefinition(String taskDefinitionJson) {
        List<Map<String, Object>> list = JSONUtils.convertTaskDefinitionJson(taskDefinitionJson);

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
            Map<String, Object> params = (Map<String, Object>) MapUtils.getObject(task, "taskParams");

            // Add the task's taskParams to taskMap
            taskMap.put("taskParams", ComponentFactory.getComponentItem(componentType).parse(params));

            // Add the populated task to the result list
            result.add(taskMap);
        }

        // Return the processed JSON string
        return JSON.toJSONString(result);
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
            taskNodeRelSaveReqVO.setPostNodeId(getIdByCode(dppEtlNodeBatch, String.valueOf(data.getCode()), taskRelation.getPreTaskVersion())); // Post-node ID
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
            taskNodeRelSaveReqVO.setPostNodeId(getDppEtlNodeLogDOIdByCode(dppEtlNodeBatch, String.valueOf(data.getCode()), taskRelation.getPreTaskVersion())); // Post-node ID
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
     * Build ETL location coordinate data
     *
     * @param locations
     * @param code
     * @return
     */
    public static String buildEtlTaskLocationsJson(List<Map<String, Object>> locations, String code) {
        List<Map<String, Object>> locationList = new ArrayList<>();

        Map<String, Object> location = locations.get(0);
        Map<String, Object> locationMap = new HashMap<>();
        // Populate required fields
        locationMap.put("taskCode", Long.parseLong(code)); // Default taskCode is 0
        locationMap.put("x", location.getOrDefault("x", 0)); // Default x is 0
        locationMap.put("y", location.getOrDefault("y", 0)); // Default y is 0
        locationList.add(locationMap);
        return JSON.toJSONString(locationList);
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


    /**
     * 构建数据集成节点定义json数据
     *
     * @param id        数据集成节点id
     * @param name      etl节点美年广场
     * @param code      数据集成节点编码
     * @param version   数据集成节点版本
     * @param parameters  数据集成节点参数
     * @return
     */
    public static String buildEtlDBSyncTaskDefinitionJson(String componentType, Long id, String name, String code, Integer version, JSONObject parameters) {
        List<Map<String, Object>> result = new ArrayList<>();
        // 处理每个 task 的默认值和必要字段
        Map<String, Object> taskMap = new HashMap<>();

        // 设置基本信息字段
        taskMap.put("id", id); // 默认 id 为 0
        taskMap.put("taskType", "SEATUNNEL");
        taskMap.put("taskExecuteType", "BATCH");
        taskMap.put("name", name); // 默认空字符串
        taskMap.put("code", code); // 默认 code 为 0L
        taskMap.put("version", version); // 默认版本号为1
        taskMap.put("description", ""); // 默认描述为空
        taskMap.put("workerGroup", DEFAULT_WORKER_GROUP); // 默认 workerGroup 为 "default"
        taskMap.put("environmentCode", DEFAULT_ENVIRONMENT_CODE); // 默认环境编码
        taskMap.put("flag", DEFAULT_FLAG); // 默认 flag 为 "YES"
        taskMap.put("isCache", DEFAULT_IS_CACHE); // 默认 isCache 为 "NO"
        taskMap.put("taskPriority", DEFAULT_TASK_PRIORITY); // 默认任务优先级为 "MEDIUM"
        taskMap.put("failRetryTimes", MapUtils.getObject(parameters, "failRetryTimes", DEFAULT_TASK_FAIL_RETRY_TIMES));
        taskMap.put("delayTime", MapUtils.getObject(parameters, "delayTime", DEFAULT_TASK_DELAY_TIME));
        taskMap.put("memoryMax", MapUtils.getObject(parameters, "memoryMax", DEFAULT_TASK_FAIL_RETRY_INTERVAL));
        taskMap.put("cpuQuota", MapUtils.getObject(parameters, "cpuQuota", DEFAULT_TASK_FAIL_RETRY_INTERVAL));


        // 将任务的taskParams加入到taskMap中
        taskMap.put("taskParams", ComponentFactory.getComponentItem(componentType).parse(parameters.getJSONObject("taskParams")));

        // 将填充好的任务加入到结果列表
        result.add(taskMap);
        // 返回处理后的JSON字符串
        return JSON.toJSONString(result);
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

    /**
     * 生成数据血缘数据
     *
     * @param dataLineageTaskList 输入输出节点信息
     * @param relations           节点关系
     */
    public static void genDataLineage(DppEtlTaskSaveReqVO taskSaveReqVO, LineageDataService lineageDataService, Long taskId, String taskCode, String taskName, List<Map<String, Object>> dataLineageTaskList, List<ProcessTaskRelation> relations) {
        //输入表列表
        List<TableNode> readerTableNodeList = new ArrayList<>();
        //输出表列表
        List<TableNode> writerTableNodeList = new ArrayList<>();

        //任务类型;1：离线任务 2：实时任务 3：数据开发任务 4：作业任务 5：整库同步
        String type = taskSaveReqVO.getType();
        // 历史任务的执行引擎
        String taskType = null;
        if (StringUtils.isNotEmpty(taskSaveReqVO.getDraftJson())) {
            JSONObject draftJsonObj = JSONObject.parse(taskSaveReqVO.getDraftJson());
            if (draftJsonObj.containsKey("taskType")) {
                taskType = draftJsonObj.getString("taskType");
            }
        }
        //任务
        TaskNode taskNode = TaskNode.builder()
                .name(taskName)
                .taskId(taskId)
                .taskCode(taskCode)
                .type(type)
                .taskType(taskType)
                .build();

        Map<TableNode, String> tableNodeMap = new HashMap<>();

        for (Map<String, Object> dataLineageTask : dataLineageTaskList) {
            String componentType = (String) dataLineageTask.get("componentType");
            if (!StringUtils.equals(componentType, TaskComponentTypeEnum.DB_READER.getCode())
                    && !StringUtils.equals(componentType, TaskComponentTypeEnum.DB_WRITER.getCode())) {
                continue;
            }
            JSONObject parameter = JSONObject.parse(JSONObject.toJSONString(dataLineageTask.get("parameter")));
            String dbType = parameter.getString("dbType");
            Long datasourceId = parameter.getLong("datasourceId");
            String tableName = parameter.getJSONObject("connection").getString("table");
            String dbName = parameter.getString("dbName");
            String sid = parameter.getString("sid");

            //拼接完整表名
            DbQueryProperty dbProperty = parameter.containsKey("readerProperty") ? parameter.getObject("readerProperty", DbQueryProperty.class) : parameter.getObject("writerProperty", DbQueryProperty.class);
            DbDialect dbDialect = DialectFactory.getDialect(DbType.getDbType(dbProperty.getDbType()));
            tableName = dbDialect.getTableName(dbProperty, tableName);

            //通过数据源id查询数据源信息
            DaDatasourceRespDTO daDatasourceRespDTO = daDatasourceApiService.getDatasourceById(datasourceId);
            TableNode tableNode = TableNode.builder()
                    .name(parameter.getJSONObject("connection").getString("table"))
                    .tableName(tableName)
                    .datasourceHostPort(dbProperty.trainToHostPort())
                    .datasourceName(daDatasourceRespDTO != null ? daDatasourceRespDTO.getDatasourceName() : null)
                    .datasourceType(dbType)
                    .dbName(dbName)
                    .sid(sid)
                    .build();
            tableNodeMap.put(tableNode, String.valueOf(dataLineageTask.get("nodeCode")));
            //            if(StringUtils.equals("TEST.USER1",tableNode.getTableName())){
            //                System.out.println(111);
            //            }
            if (StringUtils.equals(componentType, TaskComponentTypeEnum.DB_READER.getCode())) {
                readerTableNodeList.add(tableNode);
            } else {
                writerTableNodeList.add(tableNode);
            }
        }

        //任务与输出表关系数据列表
        List<TaskToTableRel> taskToTableRels = new ArrayList<>();

        //遍历所有的输入
        for (TableNode readerTableNode : readerTableNodeList) {
            //tableToTask 关系
            readerTableNode.setTableToTaskRels(Arrays.asList(TableToTaskRel.builder()
                    .taskId(taskId)
                    .type(type)
                    .taskCode(taskCode)
                    .datasourceHostPort(readerTableNode.getDatasourceHostPort())
                    .tableName(readerTableNode.getTableName())
                    .task(taskNode)
                    .build()));

            if (!tableNodeMap.containsKey(readerTableNode)) {
                continue;
            }
            //输入节点的编码
            String nodeCode = tableNodeMap.get(readerTableNode);
            //递归找输出节点(一个输入可以存在多个输出)
            List<TableNode> outWriterTableNodeList = new ArrayList<>();
            getWriterTableNode(nodeCode, tableNodeMap, writerTableNodeList, relations, outWriterTableNodeList);
            //判断输出节点是否不为空
            if (outWriterTableNodeList.size() > 0) {
                for (TableNode writerTableNode : outWriterTableNodeList) {
                    //判断任务与输出表关系是否存在
                    Long count = taskToTableRels.stream()
                            .filter(taskToTableRel -> taskToTableRel.getTableName()
                                    .equals(writerTableNode.getTableName()) && taskToTableRel.getDatasourceHostPort()
                                    .equals(writerTableNode.getDatasourceHostPort()))
                            .count();
                    if (count == 0) {
                        //创建 taskToTable 关系
                        taskToTableRels.add(TaskToTableRel.builder()
                                .taskId(taskId)
                                .type(type)
                                .taskCode(taskCode)
                                .datasourceHostPort(writerTableNode.getDatasourceHostPort())
                                .tableName(writerTableNode.getTableName())
                                .table(writerTableNode)
                                .build());
                    }
                }
            }
        }

        if (taskToTableRels.size() > 0) {
            //设置任务节点与输出节点的绑定关系
            taskNode.setTaskToTableRels(taskToTableRels);
        }


        lineageDataService.save(readerTableNodeList, writerTableNodeList, taskNode);

        // 数据集成任务的字段必须以真实源表、目标表元数据为准，再保存字段映射。
//        if (StringUtils.equals("1", type)) {
//                    saveColumnLineage(taskId, type, dataLineageTaskList, readerTableNodeList, writerTableNodeList,
//                    relations, tableNodeMap, lineageDataService);
//        }
    }

    /**
     * 保存数据集成任务的字段级血缘
     * <p>
     * 基于真实表字段生成字段映射，组件参数只负责描述字段如何变化。
     * 当前先覆盖直接映射、字段选择改名、字段计算、字段合并和字段拆分。
     *
     * @param taskId            任务编号
     * @param type              任务类型
     * @param taskList          任务中的组件配置列表
     * @param readers           输入表节点列表
     * @param writers           输出表节点列表
     * @param relations         组件之间的连接关系列表
     * @param tableNodeMap      表节点与组件编码的对应关系
     * @param lineageDataService 血缘数据服务
     */
    private static void saveColumnLineage(Long taskId, String type, List<Map<String, Object>> taskList,
                                          List<TableNode> readers, List<TableNode> writers,
                                          List<ProcessTaskRelation> relations,
                                          Map<TableNode, String> tableNodeMap,
                                          LineageDataService lineageDataService) {
        List<ColumnMapping> mappings = new ArrayList<>();
        if (readers == null || writers == null || readers.isEmpty() || writers.isEmpty()) {
            lineageDataService.saveColumnMappings(taskId, type, mappings);
            return;
        }

        List<ColumnNode> columnNodes = new ArrayList<>();
        Set<String> mappingKeys = new LinkedHashSet<>();
        enrichJoinSourceTables(taskList, tableNodeMap);
        for (TableNode source : readers) {
            String sourceNodeCode = tableNodeMap == null ? null : tableNodeMap.get(source);
            List<TableNode> targets = new ArrayList<>();
            if (StringUtils.isNotBlank(sourceNodeCode) && relations != null) {
                getWriterTableNode(sourceNodeCode, tableNodeMap, writers, relations, targets);
            }
            for (TableNode target : targets) {
                Long sourceDatasourceId = findDatasourceId(source, taskList, TaskComponentTypeEnum.DB_READER.getCode());
                Long targetDatasourceId = findDatasourceId(target, taskList, TaskComponentTypeEnum.DB_WRITER.getCode());
                columnNodes.addAll(loadColumnNodes(source, sourceDatasourceId));
                columnNodes.addAll(loadColumnNodes(target, targetDatasourceId));
                Set<String> sourceColumns = loadColumnNames(source, sourceDatasourceId);
                Set<String> targetColumns = loadColumnNames(target, targetDatasourceId);
                Map<String, Object> writerTask = findWriterTask(target, taskList);
                if (writerTask != null) {
                    JSONObject parameter = JSONObject.parse(JSONObject.toJSONString(writerTask.get("parameter")));
                    List<String> sourceFieldNames = toStringList(parameter == null ? null : parameter.get("column"));
                    List<String> targetFieldNames = toStringList(parameter == null ? null : parameter.get("target_column"));
                    int fieldCount = Math.min(sourceFieldNames.size(), targetFieldNames.size());
                    for (int index = 0; index < fieldCount; index++) {
                        String outputColumn = sourceFieldNames.get(index);
                        String targetColumn = targetFieldNames.get(index);
                        if (!targetColumns.contains(targetColumn)) {
                            continue;
                        }
                        List<ColumnMapping> conversionMappings = new ArrayList<>();
                        Set<String> conversionTargetColumns = new LinkedHashSet<>(sourceFieldNames);
                        boolean hasJoinComponent = false;
                        for (Map<String, Object> task : taskList) {
                            ComponentItem componentItem = ComponentFactory.getComponentItem(String.valueOf(task.get("componentType")));
                            if (componentItem != null) {
                                hasJoinComponent = hasJoinComponent
                                        || StringUtils.equals(TaskComponentTypeEnum.JOIN.getCode(), String.valueOf(task.get("componentType")));
                                componentItem.analyze(task, source, sourceColumns, target,
                                        conversionTargetColumns, conversionMappings);
                            }
                        }
                        boolean mappedByConversion = false;
                        for (ColumnMapping conversionMapping : conversionMappings) {
                            if (StringUtils.equals(outputColumn, conversionMapping.getTargetColumnName())) {
                                addUniqueMapping(mappings, mappingKeys,
                                        columnMapping(source, conversionMapping.getSourceColumnName(), target, targetColumn));
                                mappedByConversion = true;
                            }
                        }
                        // JOIN 已按 fieldsA/fieldsB 的来源完成映射，禁止同名字段兜底，避免另一输入表的 ID 被误连。
                        if (!mappedByConversion && !hasJoinComponent && sourceColumns.contains(outputColumn)) {
                            addUniqueMapping(mappings, mappingKeys,
                                    columnMapping(source, outputColumn, target, targetColumn));
                        }
                    }
                }
            }
        }
        mappings = distinctMappings(mappings);
        lineageDataService.saveColumns(columnNodes);
        lineageDataService.saveColumnMappings(taskId, type, mappings);
    }

    /**
     * 补充 JOIN 组件的输入表信息
     * <p>
     * 将 JOIN 输入节点编码转换为真实表名，供字段血缘按 {@code outputFields.source}
     * 精确定位输入表，避免同名字段被错误关联到另一侧输入表。
     *
     * @param taskList     任务中的组件配置列表
     * @param tableNodeMap 表节点与组件编码的对应关系
     */
    private static void enrichJoinSourceTables(List<Map<String, Object>> taskList,
                                               Map<TableNode, String> tableNodeMap) {
        if (taskList == null || tableNodeMap == null) {
            return;
        }
        Map<String, String> tableNamesByNodeCode = new HashMap<>();
        Map<String, String> componentNamesByNodeCode = new HashMap<>();
        for (Map.Entry<TableNode, String> entry : tableNodeMap.entrySet()) {
            if (entry.getKey() != null && StringUtils.isNotBlank(entry.getValue())) {
                tableNamesByNodeCode.put(entry.getValue(), entry.getKey().getName());
            }
        }
        for (Map<String, Object> task : taskList) {
            String nodeCode = String.valueOf(task.get("nodeCode"));
            String nodeName = String.valueOf(task.get("nodeName"));
            if (StringUtils.isNotBlank(nodeCode) && StringUtils.isNotBlank(nodeName)) {
                componentNamesByNodeCode.put(nodeCode, nodeName);
            }
        }
        for (Map<String, Object> task : taskList) {
            if (!StringUtils.equals(TaskComponentTypeEnum.JOIN.getCode(), String.valueOf(task.get("componentType")))) {
                continue;
            }
            Object parameterValue = task.get("parameter");
            if (!(parameterValue instanceof Map)) {
                continue;
            }
            Map<String, Object> parameter = (Map<String, Object>) parameterValue;
            String sourceA = String.valueOf(parameter.get("sourceA"));
            String sourceB = String.valueOf(parameter.get("sourceB"));
            parameter.put("sourceTableNameA", tableNamesByNodeCode.get(sourceA));
            parameter.put("sourceTableNameB", tableNamesByNodeCode.get(sourceB));
            parameter.put("sourceComponentNameA", componentNamesByNodeCode.get(sourceA));
            parameter.put("sourceComponentNameB", componentNamesByNodeCode.get(sourceB));
        }
    }

    /**
     * 添加不重复的字段映射
     * <p>
     * 按源表、源字段、目标表和目标字段生成组合键，避免关系递归产生重复记录。
     *
     * @param mappings   字段映射结果列表
     * @param mappingKeys 已添加的字段映射组合键
     * @param mapping    待添加的字段映射
     */
    private static void addUniqueMapping(List<ColumnMapping> mappings, Set<String> mappingKeys,
                                         ColumnMapping mapping) {
        if (mapping == null) {
            return;
        }
        String key = String.join("|", String.valueOf(mapping.getSourceHost()),
                String.valueOf(mapping.getSourceTableName()), String.valueOf(mapping.getSourceColumnName()),
                String.valueOf(mapping.getTargetHost()), String.valueOf(mapping.getTargetTableName()),
                String.valueOf(mapping.getTargetColumnName()));
        if (mappingKeys.add(key)) {
            mappings.add(mapping);
        }
    }

    /**
     * 对字段映射列表去重
     *
     * @param mappings 待去重的字段映射列表
     * @return 保持原有顺序的字段映射列表
     */
    private static List<ColumnMapping> distinctMappings(List<ColumnMapping> mappings) {
        List<ColumnMapping> distinctMappings = new ArrayList<>();
        Set<String> mappingKeys = new LinkedHashSet<>();
        for (ColumnMapping mapping : mappings) {
            addUniqueMapping(distinctMappings, mappingKeys, mapping);
        }
        return distinctMappings;
    }

    /**
     * 查找输出表对应的表输出组件
     * <p>
     * 字段映射只允许从当前输出表对应的组件配置中产生，避免读取其他输出表的字段配置。
     *
     * @param writer   当前输出表节点
     * @param taskList 任务中的组件配置列表
     * @return 匹配的表输出组件，未找到时返回 {@code null}
     */
    private static Map<String, Object> findWriterTask(TableNode writer, List<Map<String, Object>> taskList) {
        if (writer == null || taskList == null) {
            return null;
        }
        for (Map<String, Object> task : taskList) {
            if (!StringUtils.equals(TaskComponentTypeEnum.DB_WRITER.getCode(), String.valueOf(task.get("componentType")))) {
                continue;
            }
            JSONObject parameter = JSONObject.parse(JSONObject.toJSONString(task.get("parameter")));
            if (parameter == null || parameter.getJSONObject("connection") == null) {
                continue;
            }
            if (StringUtils.equals(writer.getName(), parameter.getJSONObject("connection").getString("table"))) {
                return task;
            }
        }
        return null;
    }

    /**
     * 将配置值转换为字符串列表
     *
     * @param value 配置中的集合值
     * @return 过滤空值后的字符串列表；非集合值返回空列表
     */
    private static List<String> toStringList(Object value) {
        if (!(value instanceof Collection)) {
            return new ArrayList<>();
        }
        List<String> values = new ArrayList<>();
        for (Object item : (Collection<?>) value) {
            if (item != null && StringUtils.isNotBlank(String.valueOf(item))) {
                values.add(StringUtils.strip(String.valueOf(item), "`"));
            }
        }
        return values;
    }

    /**
     * 查询表的字段名称集合
     *
     * @param table        表节点
     * @param datasourceId 数据源编号
     * @return 保持元数据顺序的字段名称集合
     */
    private static Set<String> loadColumnNames(TableNode table, Long datasourceId) {
        Set<String> names = new LinkedHashSet<>();
        if (table == null || datasourceId == null) {
            return names;
        }
        List<DbColumn> columns = daDatasourceApiService.getDbTableColumns(datasourceId, table.getName());
        if (columns != null) {
            for (DbColumn column : columns) {
                names.add(column.getColName());
            }
        }
        return names;
    }

    /**
     * 构造表的字段节点
     * <p>
     * 从数据源元数据构造完整的字段节点，避免血缘任务保存时丢失字段属性。
     *
     * @param table        表节点
     * @param datasourceId 数据源编号
     * @return 表对应的字段节点列表
     */
    private static List<ColumnNode> loadColumnNodes(TableNode table, Long datasourceId) {
        List<ColumnNode> nodes = new ArrayList<>();
        if (table == null || datasourceId == null) {
            return nodes;
        }
        List<DbColumn> columns = daDatasourceApiService.getDbTableColumns(datasourceId, table.getName());
        if (columns == null) {
            return nodes;
        }
        for (DbColumn column : columns) {
            nodes.add(ColumnNode.builder()
                    .columnName(column.getColName())
                    .tableName(table.getTableName())
                    .datasourceHostPort(table.getDatasourceHostPort())
                    .dataType(column.getDataType())
                    .columnComment(column.getColComment())
                    .dataLength(column.getDataLength())
                    .dataPrecision(column.getDataPrecision())
                    .dataScale(column.getDataScale())
                    .colKey(column.getColKey())
                    .nullable(column.getNullable())
                    .colPosition(column.getColPosition())
                    .dataDefault(column.getDataDefault())
                    .build());
        }
        return nodes;
    }

    /**
     * 查找表组件使用的数据源编号
     *
     * @param table         表节点
     * @param taskList      任务中的组件配置列表
     * @param componentType 待读取的组件类型
     * @return 数据源编号，未找到匹配组件时返回 {@code null}
     */
    private static Long findDatasourceId(TableNode table, List<Map<String, Object>> taskList, String componentType) {
        if (table == null || taskList == null) {
            return null;
        }
        for (Map<String, Object> task : taskList) {
            if (!StringUtils.equals(componentType, String.valueOf(task.get("componentType")))) {
                continue;
            }
            JSONObject parameter = JSONObject.parse(JSONObject.toJSONString(task.get("parameter")));
            if (parameter == null || !StringUtils.equals(table.getName(), parameter.getJSONObject("connection").getString("table"))) {
                continue;
            }
            return parameter.getLong("datasourceId");
        }
        return null;
    }

    /**
     * 解析字段选择组件的映射
     *
     * @param parameter     组件参数
     * @param source        源表节点
     * @param sourceColumns 源表真实字段集合
     * @param target        目标表节点
     * @param targetColumns 目标表真实字段集合
     * @param mappings      字段映射结果列表
     */
    private static void addSelectMappings(JSONObject parameter, TableNode source, Set<String> sourceColumns,
                                          TableNode target, Set<String> targetColumns, List<ColumnMapping> mappings) {
        if (parameter == null || parameter.getJSONArray("tableFields") == null) {
            return;
        }
        for (Object item : parameter.getJSONArray("tableFields")) {
            JSONObject field = JSONObject.parse(JSONObject.toJSONString(item));
            addMappingIfValid(source, sourceColumns, field.getString("inputField"), target, targetColumns, field.getString("outputField"), mappings);
        }
    }

    /**
     * 解析字段计算组件的映射
     * <p>
     * 将计算表达式引用的输入字段映射到计算结果字段。
     *
     * @param parameter     组件参数
     * @param source        源表节点
     * @param sourceColumns 源表真实字段集合
     * @param target        目标表节点
     * @param targetColumns 目标表真实字段集合
     * @param mappings      字段映射结果列表
     */
    private static void addCalculatorMappings(JSONObject parameter, TableNode source, Set<String> sourceColumns,
                                              TableNode target, Set<String> targetColumns, List<ColumnMapping> mappings) {
        if (parameter == null || parameter.getJSONArray("tableFields") == null) {
            return;
        }
        for (Object item : parameter.getJSONArray("tableFields")) {
            JSONObject field = JSONObject.parse(JSONObject.toJSONString(item));
            String output = field.getString("columnName");
            for (String input : Arrays.asList(field.getString("fieldA"), field.getString("fieldB"), field.getString("fieldC"))) {
                addMappingIfValid(source, sourceColumns, input, target, targetColumns, output, mappings);
            }
        }
    }

    /**
     * 解析字段合并组件的映射
     * <p>
     * 将合并规则中的多个源字段分别映射到合并后的目标字段。
     *
     * @param parameter     组件参数
     * @param source        源表节点
     * @param sourceColumns 源表真实字段集合
     * @param target        目标表节点
     * @param targetColumns 目标表真实字段集合
     * @param mappings      字段映射结果列表
     */
    private static void addMergingMappings(JSONObject parameter, TableNode source, Set<String> sourceColumns,
                                           TableNode target, Set<String> targetColumns, List<ColumnMapping> mappings) {
        if (parameter == null || parameter.getJSONArray("cleanRuleList") == null) {
            return;
        }
        for (Object item : parameter.getJSONArray("cleanRuleList")) {
            JSONObject rule = JSONObject.parse(JSONObject.toJSONString(item));
            JSONObject merge = rule.getJSONObject("fieldMerge");
            if (merge == null) {
                continue;
            }
            String output = rule.getString("columns");
            for (String input : merge.getList("sourceFields", String.class)) {
                addMappingIfValid(source, sourceColumns, input, target, targetColumns, output, mappings);
            }
        }
    }

    /**
     * 解析字段拆分组件的映射
     * <p>
     * 将被拆分的源字段映射到配置生成的每个目标字段。
     *
     * @param parameter     组件参数
     * @param source        源表节点
     * @param sourceColumns 源表真实字段集合
     * @param target        目标表节点
     * @param targetColumns 目标表真实字段集合
     * @param mappings      字段映射结果列表
     */
    private static void addSplitMappings(JSONObject parameter, TableNode source, Set<String> sourceColumns,
                                         TableNode target, Set<String> targetColumns, List<ColumnMapping> mappings) {
        if (parameter == null) {
            return;
        }
        String input = parameter.getString("splitField");
        for (String output : parameter.getList("columnNames", String.class)) {
            addMappingIfValid(source, sourceColumns, input, target, targetColumns, output, mappings);
        }
    }

    /**
     * 添加经过真实字段校验的映射
     * <p>
     * 仅当源字段和目标字段均存在于对应表元数据中时添加映射。
     *
     * @param source        源表节点
     * @param sourceColumns 源表真实字段集合
     * @param sourceColumn  源字段名称
     * @param target        目标表节点
     * @param targetColumns 目标表真实字段集合
     * @param targetColumn  目标字段名称
     * @param mappings      字段映射结果列表
     */
    private static void addMappingIfValid(TableNode source, Set<String> sourceColumns, String sourceColumn,
                                          TableNode target, Set<String> targetColumns, String targetColumn,
                                          List<ColumnMapping> mappings) {
        if (StringUtils.isBlank(sourceColumn) || StringUtils.isBlank(targetColumn)
                || !sourceColumns.contains(sourceColumn) || !targetColumns.contains(targetColumn)) {
            return;
        }
        mappings.add(columnMapping(source, sourceColumn, target, targetColumn));
    }

    /**
     * 构造字段映射对象
     *
     * @param source       源表节点
     * @param sourceColumn 源字段名称
     * @param target       目标表节点
     * @param targetColumn 目标字段名称
     * @return 包含源表和目标表定位信息的字段映射对象
     */
    private static ColumnMapping columnMapping(TableNode source, String sourceColumn, TableNode target, String targetColumn) {
        ColumnMapping mapping = new ColumnMapping();
        mapping.setSourceTableName(source.getTableName());
        mapping.setSourceHost(source.getDatasourceHostPort());
        mapping.setSourceColumnName(sourceColumn);
        mapping.setTargetTableName(target.getTableName());
        mapping.setTargetHost(target.getDatasourceHostPort());
        mapping.setTargetColumnName(targetColumn);
        return mapping;
    }

    public static void getWriterTableNode(String nodeCode, Map<TableNode, String> tableNodeMap, List<TableNode> writerTableNodeList, List<ProcessTaskRelation> relations, List<TableNode> outWriterTableNodeList) {
        for (ProcessTaskRelation relation : relations) {
            //获取父级节点编码
            String preTaskCode = relation.getPreTaskCode();
            //判断父节点编码是否为传入的nodeCode
            if (StringUtils.equals(nodeCode, preTaskCode)) {
                //获取当前节点编码
                String postTaskCode = relation.getPostTaskCode();
                List<TableNode> nodeList = writerTableNodeList.stream()
                        .filter(writerTableNode -> StringUtils.equals(tableNodeMap.get(writerTableNode), postTaskCode))
                        .collect(Collectors.toList());
                if (nodeList.size() == 1) {
                    outWriterTableNodeList.addAll(nodeList);
                }
                getWriterTableNode(relation.getPostTaskCode(), tableNodeMap, writerTableNodeList, relations, outWriterTableNodeList);
            }
        }
    }
}
