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
import tech.qiantong.qdata.module.dpp.seatunnel.catalog.PluginCatalog;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAG 配置的静态编译结果。
 *
 * <p>ERROR 阻止配置生成，WARNING 保留需要在引擎准备阶段确认的条件。
 * 静态编译通过不代表数据源连接、数据读写或作业运行已经验证。
 */
@Data
public class DagCompileResult {
    /** 是否完成静态编译且不存在 ERROR；WARNING 不改变该值。 */
    private boolean valid;

    /** 调用入口确定的运行模式。 */
    private String executionMode;

    /** 用于参数校验和配置生成的 SeaTunnel 版本。 */
    private String seatunnelVersion = PluginCatalog.SEATUNNEL_VERSION;

    /** 校验范围，STATIC 表示配置、图结构及可确定的输入类型检查。 */
    private String validationScope = "STATIC";

    /** 编译成功的 HOCON 文本；存在 ERROR 或调用校验接口时为 null。 */
    private String conf;

    /** 稳定的节点拓扑序；图结构校验失败时不填充。 */
    private List<String> topologicalOrder = new ArrayList<>();

    /** Source／Transform 节点标识与输出数据集别名的映射。 */
    private Map<String, String> nodeOutputMapping = new LinkedHashMap<>();

    /** 为兼容已有调用方保留的自动生成转换映射，当前编译器返回空映射。 */
    private Map<String, String> generatedTransforms = new LinkedHashMap<>();

    /** 错误和警告，包含请求字段位置及相关节点、连线。 */
    private List<DagIssue> issues = new ArrayList<>();
}
