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

package tech.qiantong.qdata.module.dpp.utils.ds.component.dbSync;

import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.DagCompileResult;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.DagIssue;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.SeaTunnelDagJson;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ConfFeature;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelConfForm;
import tech.qiantong.qdata.module.dpp.seatunnel.form.SeaTunnelFormJson;
import tech.qiantong.qdata.module.dpp.service.etl.IDppSeaTunnelConfService;
import tech.qiantong.qdata.module.dpp.service.etl.IDppSeaTunnelDagConfService;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <P>
 * 用途:整库同步组件
 * </p>
 *
 * @author: FXB
 * @create: 2026-11-04 11:40
 **/
public class AllDBSyncComponent implements ComponentItem {
    @Override
    public Map<String, Object> parse(Map<String, Object> params) {
        // 单输出使用标准表单，多输出使用 DAG 编译入口。
        JSONObject createFormParams = new JSONObject();
        createFormParams.put("executionMode", params.get("executionMode"));
        createFormParams.put("env", params.get("env"));
        Object sink = params.get("sink");
        Object nodes = params.get("nodes");
        Object edges = params.get("edges");
        if (sink != null) {
            createFormParams.put("source", params.get("source"));
            createFormParams.put("transforms", params.get("transforms"));
            createFormParams.put("sink", params.get("sink"));
            SeaTunnelConfForm form = SeaTunnelFormJson.parse(JSONObject.toJSONString(createFormParams));
            IDppSeaTunnelConfService service = SpringUtil.getBean(IDppSeaTunnelConfService.class);
            try {
                Object identities = params.get("syncDatasourceIdentity");
                params.put("rawScript", identities instanceof JSONObject
                        ? service.generate(ConfFeature.DATABASE_SYNC, form, (JSONObject) identities)
                        : service.generate(ConfFeature.DATABASE_SYNC, form));
            } catch (RuntimeException e) {
                if ("STREAMING".equalsIgnoreCase(form.getExecutionMode())) {
                    // 插件校验异常可能包含已经解析的连接配置，不向页面返回原始异常。
                    throw new ServiceException("dpp.sync.generate", "整库实时配置生成失败，请检查连接器、驱动和同步参数");
                }
                throw e;
            }
        } else if (nodes != null && nodes instanceof JSONArray && edges != null && edges instanceof JSONArray) {
            createFormParams.put("schemaVersion", 1);
            createFormParams.put("nodes", nodes);
            createFormParams.put("edges", edges);
            ExecutionMode mode = ExecutionMode.parse(params.get("executionMode"), "executionMode");
            if (mode == null) {
                throw new IllegalArgumentException("整库同步必须指定 executionMode");
            }
            IDppSeaTunnelDagConfService service = SpringUtil.getBean(IDppSeaTunnelDagConfService.class);
            DagCompileResult result = service.compile(SeaTunnelDagJson.parse(createFormParams.toJSONString()), mode);
            if (!result.isValid()) {
                throw new IllegalArgumentException("整库同步 DAG 编译失败：" + result.getIssues()
                        .stream()
                        .map(DagIssue::getMessage)
                        .collect(Collectors.joining("；")));
            }
            params.put("rawScript", result.getConf());
        } else {
            throw new IllegalArgumentException("整库同步必须提供 sink 对象或 nodes 数组");
        }
        params.put("resourceList", Collections.emptyList());
        params.put("startupScript", "seatunnel.sh");
        params.put("useCustom", true);
        params.put("deployMode", "cluster");
        return params;
    }

    /**
     * 复制节点参数，避免向调用方的原始连接器配置写入 DAG 元数据。
     */
    private JSONObject createNode(JSONObject config, String id, String type) {
        JSONObject node = new JSONObject(config);
        node.put("id", id);
        node.put("type", type);
        return node;
    }

    /**
     * 根据上下游标识生成唯一连线，执行顺序由连线保证。
     */
    private JSONObject createEdge(String sourceNodeId, String targetNodeId) {
        JSONObject edge = new JSONObject();
        edge.put("id", sourceNodeId + "_to_" + targetNodeId);
        edge.put("sourceNodeId", sourceNodeId);
        edge.put("targetNodeId", targetNodeId);
        return edge;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.ALL_DB_SYNC.getCode();
    }
}
