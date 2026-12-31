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
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.att.api.resource.AttResolvedResource;
import tech.qiantong.qdata.module.att.api.resource.AttResourceSelection;
import tech.qiantong.qdata.module.att.api.resource.IAttResourceApi;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskExecuteEngineEnum;
import tech.qiantong.qdata.module.dpp.api.enums.DppTaskTypeEnum;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.utils.ds.component.other.ScriptJarReferences;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Component
class DppTaskResources {

    private static final String DRAFT_STATUS = "-1";

    @Resource
    private IAttResourceApi resourceApi;

    Map<String, List<AttResolvedResource>> resolve(DppEtlNewNodeSaveReqVO request, DppEtlTaskDO stored) {
        if (!DppTaskTypeEnum.DATA_DEVELOPMENT.getValue().equals(request.getType()) || StringUtils.isBlank(request.getTaskDefinitionList())) {
            return Collections.emptyMap();
        }
        Map<String, List<AttResolvedResource>> result = new LinkedHashMap<>();
        for (Object item : JSON.parseArray(request.getTaskDefinitionList())) {
            JSONObject node = (JSONObject) item;
            String component = node.getString("componentType");
            if (TaskComponentTypeEnum.SHELL_DEV.getCode().equals(component)) {
                continue;
            }
            boolean sparkJar = TaskComponentTypeEnum.SPARK_JAR_DEV.getCode().equals(component);
            boolean flinkJar = TaskComponentTypeEnum.FLINK_JAR_DEV.getCode().equals(component);
            boolean sparkSql = TaskComponentTypeEnum.SPARK_SQL_DEV.getCode().equals(component);
            boolean flinkSql = TaskComponentTypeEnum.FLINK_DEV.getCode().equals(component);
            JSONObject params = node.getJSONObject("taskParams");
            if (params == null) {
                params = new JSONObject();
            }
            String sql = params.getString(params.containsKey("rawScript") ? "rawScript" : "sql");
            Set<Long> scriptJars = ScriptJarReferences.versionIds(sql);
            if (!scriptJars.isEmpty() && !sparkSql && !flinkSql) {
                throw new ServiceException("att.resource.jarScriptEngine", "JAR references in scripts require Spark SQL or Flink SQL.");
            }
            if (!sparkJar && !flinkJar && !sparkSql && !flinkSql) {
                continue;
            }
            List<AttResourceSelection> selections = sparkJar || flinkJar
                    ? jarSelections(params, sparkJar) : functionSelections(params);
            for (Long versionId : scriptJars) {
                selections.add(new AttResourceSelection(AttResourceSelection.DEPEND_JAR, versionId, null));
            }
            if (selections.isEmpty()) {
                continue;
            }
            if (stored != null && (!Objects.equals(stored.getProjectId(), request.getProjectId())
                    || !Objects.equals(stored.getProjectCode(), String.valueOf(request.getProjectCode())))) {
                throw new ServiceException("att.resource.projectImmutable", "The task project cannot be changed when saving.");
            }
            String code = node.getString("code");
            if (StringUtils.isBlank(code) || result.containsKey(code)) {
                throw new ServiceException("att.resource.invalidNodeCode", "The resource task node code is missing or duplicated.");
            }
            DppTaskExecuteEngineEnum engine = sparkJar || sparkSql
                    ? DppTaskExecuteEngineEnum.SPARK : DppTaskExecuteEngineEnum.FLINK;
            result.put(code, resourceApi.resolveForSave(request.getProjectId(),
                    Objects.toString(request.getProjectCode(), null), engine.getValue(), selections));
        }
        return result;
    }

    private List<AttResourceSelection> jarSelections(JSONObject params, boolean spark) {
        Long mainId = params.getLong("mainJarVersionId");
        if (mainId == null || mainId <= 0) {
            throw new ServiceException("att.resource.mainJarRequired", "Select a main JAR version.");
        }
        List<AttResourceSelection> selections = new ArrayList<>();
        selections.add(new AttResourceSelection(AttResourceSelection.MAIN_JAR, mainId, null));
        JSONArray dependencies = params.getJSONArray("dependencyVersionIds");
        if (dependencies != null && !dependencies.isEmpty()) {
            if (!spark) {
                throw new ServiceException("att.resource.flinkJarDepend", "Package Flink JAR dependencies into the main JAR.");
            }
            for (int i = 0; i < dependencies.size(); i++) {
                Long dependency = dependencies.getLong(i);
                if (!mainId.equals(dependency)) {
                    selections.add(new AttResourceSelection(AttResourceSelection.DEPEND_JAR, dependency, null));
                }
            }
        }
        return selections;
    }

    private List<AttResourceSelection> functionSelections(JSONObject params) {
        List<AttResourceSelection> selections = new ArrayList<>();
        JSONArray functions = params.getJSONArray("functions");
        if (functions != null) {
            for (int i = 0; i < functions.size(); i++) {
                JSONObject function = functions.getJSONObject(i);
                if (function == null || function.getLong("functionId") == null || function.getLong("versionId") == null) {
                    throw new ServiceException("att.resource.functionVersionRequired", "Select a function and a specific version.");
                }
                selections.add(new AttResourceSelection(AttResourceSelection.FUNCTION, function.getLong("versionId"), function.getLong("functionId")));
            }
        }
        return selections;
    }

    void save(Long taskId, DppEtlNewNodeSaveReqVO request, Map<String, List<AttResolvedResource>> byNode) {
        if (DppTaskTypeEnum.DATA_DEVELOPMENT.getValue().equals(request.getType())) {
            resourceApi.replaceTaskRefs(taskId, request.getProjectId(), byNode.values().stream()
                    .flatMap(List::stream).collect(Collectors.toList()));
        }
    }

    void validate(DppEtlTaskDO task) {
        if (DRAFT_STATUS.equals(task.getStatus())) {
            throw new ServiceException("att.resource.saveDraftFirst", "Save the data development task draft first.");
        }
        resourceApi.validateTaskRefs(task.getId(), task.getProjectId(), task.getProjectCode());
    }

    void delete(Long taskId) {
        resourceApi.deleteTaskRefs(taskId);
    }
}
