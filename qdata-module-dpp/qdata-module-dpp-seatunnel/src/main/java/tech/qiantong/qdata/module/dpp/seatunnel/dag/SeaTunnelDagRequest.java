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

package tech.qiantong.qdata.module.dpp.seatunnel.dag;

import lombok.Data;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;
import tech.qiantong.qdata.module.dpp.seatunnel.model.DataSourceOption;
import tech.qiantong.qdata.module.dpp.seatunnel.model.SelectTableFields;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SeaTunnel 数据处理图的配置请求。
 *
 * <p>节点描述连接器参数，连线描述数据集引用；运行模式由调用入口确定。
 */
@Data
public class SeaTunnelDagRequest {
    /** 请求协议版本，支持的取值为 1。 */
    private Integer schemaVersion = 1;

    /** 可选运行模式 BATCH／STREAMING，填写时必须与调用入口一致。 */
    private String executionMode;

    /** 官方环境参数；job.mode 由编译器写入，不能在此重复指定。 */
    private Map<String, Object> env = new LinkedHashMap<>();

    /** 输入、转换和输出节点；声明顺序不决定执行顺序。 */
    private List<Node> nodes = new ArrayList<>();

    /** 节点之间的数据流向；编译器据此建立输入引用和拓扑顺序。 */
    private List<Edge> edges = new ArrayList<>();

    /** 平台占位符取值；SeaTunnel 运行期表名等占位符由替换器保留。 */
    private Map<String, String> placeholderValues = new LinkedHashMap<>();

    /** 一个 Source、Transform 或 Sink 插件实例。 */
    @Data
    public static class Node {
        /** 图内唯一标识，允许 1～128 位字母、数字、下划线或连字符。 */
        private String id;

        /** 展示名称，不参与数据集命名或引用匹配。 */
        private String name;

        /** 节点方向：SOURCE、TRANSFORM、SINK，忽略大小写。 */
        private String type;

        /** SeaTunnel 官方插件名，由插件目录按节点方向解析。 */
        private String connectorType;

        /**
         * Source／Transform 的输出数据集别名，图内必须唯一。
         * 未填写时取 Table + id，并将连字符替换为下划线；Sink 不声明输出。
         */
        private String outputName;

        /** 平台数据源标识，由连接参数解析回调读取保存的连接信息。 */
        private Long datasourceId;

        /** 显式连接参数，可补充或覆盖平台保存的同名连接参数。 */
        private Map<String, Object> datasourceConfig = new LinkedHashMap<>();

        /** 官方插件参数，保留 JSON 值类型；上下游引用由连线生成。 */
        private Map<String, Object> config = new LinkedHashMap<>();

        /** 库表选择，由连接器端点策略转换为官方参数。 */
        private DataSourceOption dataSourceOption;

        /** 读取字段选择，适用范围由连接器端点策略校验。 */
        private SelectTableFields selectTableFields;

        /** 端点处理场景；Source 采用 SPLIT_TABLE 时生成 SHARDING 解析配置。 */
        private SceneMode sceneMode = SceneMode.SINGLE_TABLE;
    }

    /** 从上游输出数据集到下游插件输入的连接。 */
    @Data
    public static class Edge {
        /** 图内唯一连线标识，用于定位校验问题及环路。 */
        private String id;

        /** 上游 Source／Transform 的节点标识。 */
        private String sourceNodeId;

        /** 下游 Transform／Sink 的节点标识。 */
        private String targetNodeId;

        /**
         * 同一目标节点的输入顺序，取非负整数，数值越小越靠前。
         * 一旦指定，该节点的所有输入都须指定且互不重复；省略时按上游节点标识排序。
         */
        private Integer inputOrder;
    }
}
