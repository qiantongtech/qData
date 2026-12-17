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

package tech.qiantong.qdata.api.seatunnel.api.service.metric;

import tech.qiantong.qdata.api.seatunnel.api.metric.StRealtimeJobsRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.metric.StRealtimeSeriesRespDTO;

/**
 * <P>
 * 用途:SeaTunnel 节点指标与实时可观测性指标接口
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
public interface IDsSeatunnelMetricService {

    /**
     * 获取节点指标（需先开启 Telemetry）
     *
     * @return 指标文本（Prometheus 格式）
     */
    String metrics();

    /**
     * 获取节点指标（OpenMetrics 格式，需先开启 Telemetry）
     *
     * @return 指标文本
     */
    String openmetrics();

    /**
     * 列出当前运行作业的 realtime 指标开关与窗口信息
     *
     * @return realtime 指标状态
     */
    StRealtimeJobsRespDTO realtimeJobs();

    /**
     * 获取作业 vertex 维度实时时序
     *
     * @param jobId    作业 id
     * @param windowMs 查询窗口（毫秒，可选）
     * @return vertex 时序
     */
    StRealtimeSeriesRespDTO realtimeVertices(String jobId, Long windowMs);

    /**
     * 获取作业 edge/queue 维度实时时序
     *
     * @param jobId    作业 id
     * @param windowMs 查询窗口（毫秒，可选）
     * @return edge 时序
     */
    StRealtimeSeriesRespDTO realtimeEdges(String jobId, Long windowMs);
}
