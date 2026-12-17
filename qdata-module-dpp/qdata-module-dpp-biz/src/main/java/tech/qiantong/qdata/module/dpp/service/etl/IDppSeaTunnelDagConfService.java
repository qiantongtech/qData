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

package tech.qiantong.qdata.module.dpp.service.etl;

import tech.qiantong.qdata.module.dpp.seatunnel.dag.DagCompileResult;
import tech.qiantong.qdata.module.dpp.seatunnel.dag.SeaTunnelDagRequest;
import tech.qiantong.qdata.module.dpp.seatunnel.enums.ExecutionMode;

import java.util.Map;

/** SeaTunnel DAG 配置编译、静态校验与插件能力查询服务。 */
public interface IDppSeaTunnelDagConfService {
    /**
     * 解析节点引用的平台数据源并编译配置。
     *
     * @param request 数据处理图及节点参数
     * @param mode 调用入口确定的执行模式
     * @return 静态编译结果；存在 ERROR 时不返回 conf
     */
    DagCompileResult compile(SeaTunnelDagRequest request, ExecutionMode mode);

    /** 执行与配置生成相同的静态检查，结果中的 conf 为 null。 */
    DagCompileResult validate(SeaTunnelDagRequest request, ExecutionMode mode);

    /** 查询指定运行模式下的插件目录及数据流连接条件。 */
    Map<String, Object> supportedTypes(ExecutionMode mode);
}
