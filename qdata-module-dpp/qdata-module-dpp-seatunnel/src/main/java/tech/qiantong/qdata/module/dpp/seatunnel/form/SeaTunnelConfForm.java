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

package tech.qiantong.qdata.module.dpp.seatunnel.form;

import lombok.Data;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.SceneMode;
import tech.qiantong.qdata.module.dpp.seatunnel.model.DataSourceOption;
import tech.qiantong.qdata.module.dpp.seatunnel.model.SelectTableFields;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 离线数据集成、实时数据集成和整库同步共用的标准表单。
 *
 * <p>表单不包含 DAG：输入、按列表顺序排列的转换步骤和输出由 {@link SeaTunnelFormAdapter}
 * 自动串联，内部节点标识和表引用由代码生成。
 */
@Data
public class SeaTunnelConfForm {

    /**
     * 执行模式：BATCH 或 STREAMING。离线、实时可省略；整库同步必须填写。
     * 该字段只用于生成官方 env["job.mode"]，不会作为连接器参数输出。
     */
    private String executionMode;

    /**
     * 环境参数，使用 SeaTunnel 官方 env 配置键（如 parallelism、checkpoint.interval）。
     * 不能填写 job.mode，运行模式只通过 executionMode 指定。
     */
    private Map<String, Object> env = new LinkedHashMap<>();

    /**
     * 处理场景；未指定时离线、实时为单表，整库同步为多表。SPLIT_TABLE 生成官方 dag-parsing.mode=SHARDING。
     */
    private SceneMode sceneMode;

    /**
     * 输入端。
     */
    private Endpoint source;

    /**
     * 输出端。
     */
    private Endpoint sink;

    /**
     * 转换步骤，按列表顺序执行。
     */
    private List<TransformStep> transforms = new ArrayList<>();

    /**
     * 平台占位符 ${name} / ${name:default} 的替换值；SeaTunnel 运行期表占位符（如 ${table_name}）原样保留。
     */
    private Map<String, String> placeholderValues = new LinkedHashMap<>();

    /**
     * 输入或输出端。
     */
    @Data
    public static class Endpoint {

        /**
         * SeaTunnel 3.0.0 官方插件名，如 Jdbc、MySQL-CDC、Kafka、S3File（忽略大小写），必填。
         */
        private String connectorType;

        /**
         * qData 已保存数据源标识；由业务层解析为连接参数，生成模块本身不查询。
         */
        private Long datasourceId;

        /**
         * 连接参数，使用官方参数键；与 config 中的同名参数冲突时以连接参数为准。
         */
        private Map<String, Object> datasourceConfig = new LinkedHashMap<>();

        /**
         * 插件参数，使用官方参数键；值保留 JSON 原始类型（布尔、数字、数组、对象）。
         */
        private Map<String, Object> config = new LinkedHashMap<>();

        /**
         * 选中的数据库和表，由对应插件策略转换为官方库表参数。
         */
        private DataSourceOption dataSourceOption;

        /**
         * 读取字段选择，仅 Jdbc 输入端用于生成查询。
         */
        private SelectTableFields selectTableFields;

    }

    /**
     * 单个转换步骤。
     */
    @Data
    public static class TransformStep {

        /**
         * SeaTunnel 3.0.0 官方转换插件名，如 Sql、FieldMapper、Replace（忽略大小写）。
         */
        private String connectorType;

        /**
         * 转换参数，使用官方参数键。
         */
        private Map<String, Object> config = new LinkedHashMap<>();
    }
}
