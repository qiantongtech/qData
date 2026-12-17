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

package tech.qiantong.qdata.api.seatunnel.api.metric;

import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

import java.util.List;

/**
 * <P>
 * 用途:实时可观测性指标时序响应基类（vertices/edges 共用时间窗信息）
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
public class StRealtimeSeriesRespDTO {

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 采样桶大小（毫秒）
     */
    private Long bucketMs;

    /**
     * 时间窗起点（毫秒）
     */
    private Long fromMs;

    /**
     * 时间窗终点（毫秒）
     */
    private Long toMs;

    /**
     * vertex 维度时序（Source/Transform/Sink）
     */
    private List<JSONObject> vertices;

    /**
     * edge/queue 维度时序（下游等待占比 + 队列填充率）
     */
    private List<JSONObject> edges;
}
