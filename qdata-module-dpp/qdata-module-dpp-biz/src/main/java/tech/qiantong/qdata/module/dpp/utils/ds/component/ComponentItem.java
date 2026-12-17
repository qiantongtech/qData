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

package tech.qiantong.qdata.module.dpp.utils.ds.component;

import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.utils.spring.SpringUtils;
import tech.qiantong.qdata.module.dpp.utils.model.ComponentVerifyErrorData;
import tech.qiantong.qdata.module.dpp.utils.model.DsResource;
import tech.qiantong.qdata.neo4j.node.TableNode;
import tech.qiantong.qdata.neo4j.service.LineageDataService.ColumnMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

/**
 * <P>
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2025-03-12 16:29
 **/
public interface ComponentItem {

    long DEFAULT_ENVIRONMENT_CODE = 133155949418208L; // Default environment code
    String DEFAULT_WORKER_GROUP = "default"; // Default worker group
    String DEFAULT_FLAG = "YES"; // Default flag, indicates the node is enabled
    String DEFAULT_IS_CACHE = "NO"; // Default cache disabled
    String DEFAULT_TASK_PRIORITY = "MEDIUM"; // Default task priority
    String DEFAULT_PROGRAM_TYPE = "JAVA"; // Default program type, JAVA
    String DEFAULT_DEPLOY_MODE = "local"; // Default deploy mode
    int DEFAULT_DRIVER_CORES = 1; // Default driver cores
    String DEFAULT_DRIVER_MEMORY = "512M"; // Default driver memory
    int DEFAULT_NUM_EXECUTORS = 1; // Default number of executors
    String DEFAULT_EXECUTOR_MEMORY = "1G"; // Default executor memory
    int DEFAULT_EXECUTOR_CORES = 1; // Default executor cores
    String DEFAULT_SQL_EXECUTION_TYPE = "SCRIPT"; // Default SQL execution type
    String DEFAULT_CONDITION_TYPE = "NONE"; // Default condition type is "NONE"

    default Map<String, Object> parse(Map<String, Object> params) {
        return null;
    }

    default Map<String, Object> parse2(String nodeCode, Integer nodeVersion, TaskComponentTypeEnum componentType, Map<String, Object> taskParams, String resourceUrl, List<DsResource> resourceList) {
        return null;
    }

    /**
     * 根据当前组件参数补充字段级血缘映射。组件没有字段映射规则时保持空实现。
     */
    default void analyze(Map<String, Object> task, TableNode source, Set<String> sourceColumns,
                         TableNode target, Set<String> targetColumns, List<ColumnMapping> mappings) {
    }

    // 按候选键顺序读取组件参数中的第一个非空字段值。
    default String valueOf(Map<?, ?> values, String... keys) {
        for (String key : keys) {
            Object value = values.get(key);
            if (value != null && !String.valueOf(value).trim().isEmpty()) {
                return String.valueOf(value).trim();
            }
        }
        return null;
    }

    /** 将字段列表按同名关系映射到目标表。 */
    default void addSameNameMappings(Object value, TableNode source, Set<String> sourceColumns,
                                     TableNode target, Set<String> targetColumns, List<ColumnMapping> mappings) {
        if (!(value instanceof Collection)) {
            return;
        }
        for (Object item : (Collection<?>) value) {
            String column = item instanceof Map
                    ? valueOf((Map<?, ?>) item, "name", "columnName", "field", "source")
                    : String.valueOf(item);
            addMapping(source, sourceColumns, column, target, targetColumns, column, mappings);
        }
    }

    // 校验源字段和目标字段均存在后，再创建并添加字段映射。
    default void addMapping(TableNode source, Set<String> sourceColumns, String sourceColumn,
                             TableNode target, Set<String> targetColumns, String targetColumn,
                             List<ColumnMapping> mappings) {
        if (sourceColumn == null || targetColumn == null || sourceColumns == null || targetColumns == null
                || !sourceColumns.contains(sourceColumn) || !targetColumns.contains(targetColumn)) {
            return;
        }
        ColumnMapping mapping = new ColumnMapping();
        mapping.setSourceTableName(source.getTableName());
        mapping.setSourceHost(source.getDatasourceHostPort());
        mapping.setSourceColumnName(sourceColumn);
        mapping.setTargetTableName(target.getTableName());
        mapping.setTargetHost(target.getDatasourceHostPort());
        mapping.setTargetColumnName(targetColumn);
        if (!mappings.contains(mapping)) {
            mappings.add(mapping);
        }
    }

    default Map<String, Object> mapNode(String nodeCode, Integer nodeVersion, TaskComponentTypeEnum componentType) {
        Map<String, Object> nodeMap = new HashMap<>(16);
        nodeMap.put("nodeCode", nodeCode);
        nodeMap.put("nodeVersion", nodeVersion);
        nodeMap.put("componentType", componentType.getCode());
        return nodeMap;
    }

    default ComponentVerifyErrorData verify(ComponentVerifyErrorData componentVerifyErrorData, Map<String, Object> params) {
        //可通过 SpringUtils.getBean(Xx.class); 获取bean
        return componentVerifyErrorData;
    }

    String code();
}
