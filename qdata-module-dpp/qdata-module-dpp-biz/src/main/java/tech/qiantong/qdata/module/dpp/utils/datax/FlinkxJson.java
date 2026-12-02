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

package tech.qiantong.qdata.module.dpp.utils.datax;

import com.alibaba.fastjson.JSON;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Component;
import tech.qiantong.qdata.common.database.constants.DbQueryProperty;
import tech.qiantong.qdata.common.database.utils.MD5Util;
import tech.qiantong.qdata.common.utils.StringUtils;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNodeRespVO;

import java.util.*;

@Component
public class FlinkxJson {

    public static String buildJobJsonMasterdata(Map<String, Object> taskParams) {

        // Create outermost jobJson Map
        Map<String, Object> jobJson = new HashMap<>();

        // Set job-related setting config
        Map<String, Object> setting = new HashMap<>();

        // Speed config, default values assigned directly
        Map<String, Object> speed = new HashMap<>();
        speed.put("channel", 1);  // Default value
        speed.put("bytes", 0);    // Default value
        setting.put("speed", speed);

        // ErrorLimit config, default values assigned directly
        Map<String, Object> errorLimit = new HashMap<>();
        errorLimit.put("record", 999999999);  // Default value
        setting.put("errorLimit", errorLimit);

        // Restore config, default values assigned directly
        Map<String, Object> restore = new HashMap<>();
        restore.put("maxRowNumForCheckpoint", 0);   // Default value
        restore.put("isRestore", false);            // Default value
        restore.put("restoreColumnName", "");       // Default value
        restore.put("restoreColumnIndex", 0);       // Default value
        setting.put("restore", restore);

        // Log config, default values assigned directly
        Map<String, Object> log = new HashMap<>();
        log.put("isLogger", false);  // Default value
        log.put("level", "debug");   // Default value
        log.put("path", "");         // Default value
        log.put("pattern", "");      // Default value
        setting.put("log", log);

        jobJson.put("setting", setting);


        //Extract datasource connection
        // Output readerDatasource
        Map<String, Object> readerDatasource = (Map<String, Object>) MapUtils.getObject(taskParams, "readerDatasource");
        //Input writerDatasource
        Map<String, Object> writerDatasource = (Map<String, Object>) MapUtils.getObject(taskParams, "writerDatasource");

        DbQueryProperty readerProperty = MD5Util.buildJobDatasource(readerDatasource);
        DbQueryProperty writerProperty = MD5Util.buildJobDatasource(writerDatasource);


        String writeMode = "";
        String where = MapUtils.getString(taskParams, "where", "");
        String preSql = MapUtils.getString(taskParams, "preSql", "");
        String postSql = MapUtils.getString(taskParams, "postSql", "");
        String table_name = MapUtils.getString(taskParams, "table_name", "");
        String target_table_name = MapUtils.getString(taskParams, "target_table_name", "");
        Object columns = MapUtils.getObject(taskParams, "columns");
        Object target_columns = MapUtils.getObject(taskParams, "target_columns");
        Object writeKeySet = MapUtils.getObject(taskParams, "selectedColumns");//Primary key
        //Node type: 1=input node, 2=output node
        String type = MapUtils.getString(taskParams, "type", "");
        String writeModeType = MapUtils.getString(taskParams, "writeModeType", "");
        if (StringUtils.equals("1", type)) {
            writeMode = readerProperty.trainToJdbcWriteMode(null, writeModeType,writerProperty.getDbType());
        }
        if (StringUtils.equals("2", type)) {
            writeMode = readerProperty.trainToJdbcWriteMode(writeKeySet, writeModeType,writerProperty.getDbType());
            //When write mode is full, prepend delete SQL
            if (StringUtils.equals("1", writeModeType)) {
                preSql = readerProperty.trainToJdbcTruncateTable(writerProperty.getDbNameTableName(target_table_name));
            }
        }

        // Create job-related content config
        List<Map<String, Object>> content = new ArrayList<>();
        Map<String, Object> contentItem = new HashMap<>();

        // Reader config
        Map<String, Object> reader = new HashMap<>();
        reader.put("name", readerProperty.trainToJdbcReaderName());
        Map<String, Object> readerParameter = new HashMap<>();
        readerParameter.put("username", readerProperty.getUsername());
        readerParameter.put("password", readerProperty.getPassword());
        readerParameter.put("where", where);
        readerParameter.put("column", columns);
        readerParameter.put("splitPk", MapUtils.getString(taskParams, "readerSplitPk", ""));
        List<Map<String, Object>> readerConnection = new ArrayList<>();
        Map<String, Object> readerConnectionItem = new HashMap<>();
        readerConnectionItem.put("table", Arrays.asList(readerProperty.getDbNameTableName(table_name)));
        readerConnectionItem.put("jdbcUrl", Arrays.asList(readerProperty.trainToJdbcUrl()));
        readerConnection.add(readerConnectionItem);
        readerParameter.put("connection", readerConnection);
        reader.put("parameter", readerParameter);

        // Writer config
        Map<String, Object> writer = new HashMap<>();
        writer.put("name", writerProperty.trainToJdbcWriterName());
        Map<String, Object> writerParameter = new HashMap<>();
        writerParameter.put("username", writerProperty.getUsername());
        writerParameter.put("password", writerProperty.getPassword());
        writerParameter.put("batchSize", taskParams.getOrDefault("batchSize", 1024)); // Default 1024
        //
        writerParameter.put("writeMode", writeMode);
        writerParameter.put("column", target_columns);
        if (StringUtils.isNotBlank(preSql)) {
            writerParameter.put("preSql", preSql.split(","));
        }
        if (StringUtils.isNotBlank(postSql)) {
            writerParameter.put("postSql", postSql.split(","));
        }
        List<Map<String, Object>> writerConnection = new ArrayList<>();
        Map<String, Object> writerConnectionItem = new HashMap<>();
        writerConnectionItem.put("table", Arrays.asList(writerProperty.getDbNameTableName(target_table_name)));
        writerConnectionItem.put("jdbcUrl", writerProperty.trainToJdbcUrl());
        writerConnection.add(writerConnectionItem);
        writerParameter.put("connection", writerConnection);
        writer.put("parameter", writerParameter);

        // Add reader and writer to content
        contentItem.put("reader", reader);
        contentItem.put("writer", writer);
        content.add(contentItem);

        jobJson.put("content", content);
        Map<String, Object> objectObjectHashMap = new HashMap<>();
        objectObjectHashMap.put("job", jobJson);
        // Convert to JSON string and return
        return JSON.toJSONString(objectObjectHashMap);
    }

    /**
     * Finds a node of the specified component type in the node list.
     * The initial local DataX implementation supports only database input and output, so lookup uses component type only.
     */
    public static DppEtlNodeRespVO findLocalDataXNode(List<DppEtlNodeRespVO> nodeList, String componentType) {
        List<DppEtlNodeRespVO> matchedNodes = findLocalDataXNode(nodeList, Collections.singletonList(componentType));
        return CollectionUtils.isEmpty(matchedNodes) ? null : matchedNodes.get(0);
    }

    /**
     * 从节点列表里找到任一指定组件类型的节点。
     *
     * @param nodeList       待查询的节点列表
     * @param componentTypes 允许匹配的组件类型列表
     * @return 按节点顺序返回所有匹配节点；没有匹配节点时返回空列表
     */
    public static List<DppEtlNodeRespVO> findLocalDataXNode(List<DppEtlNodeRespVO> nodeList,
                                                            Collection<String> componentTypes) {
        List<DppEtlNodeRespVO> matchedNodes = new ArrayList<>();
        if (CollectionUtils.isEmpty(nodeList) || CollectionUtils.isEmpty(componentTypes)) {
            return matchedNodes;
        }
        for (DppEtlNodeRespVO node : nodeList) {
            // Skip null nodes to prevent invalid data from causing a null pointer exception.
            if (node == null) {
                continue;
            }
            if (componentTypes.stream()
                    .anyMatch(componentType -> StringUtils.equals(componentType, node.getComponentType()))) {
                matchedNodes.add(node);
            }
        }
        return matchedNodes;
    }
}
