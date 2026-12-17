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

package tech.qiantong.qdata.api.seatunnel.service.metric;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.seatunnel.api.metric.StRealtimeJobsRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.metric.StRealtimeSeriesRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.metric.IDsSeatunnelMetricService;
import tech.qiantong.qdata.api.seatunnel.constants.SeaTunnelApiType;
import tech.qiantong.qdata.api.seatunnel.httpClient.SeaTunnelRequestUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 节点指标与实时可观测性指标接口实现
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Slf4j
@Service
public class SeatunnelMetricServiceImpl implements IDsSeatunnelMetricService {

    @Override
    public String metrics() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_METRICS;
        return SeaTunnelRequestUtils.requestString(apiType.getUrl(), apiType.getMethod(), null, null);
    }

    @Override
    public String openmetrics() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_OPENMETRICS;
        return SeaTunnelRequestUtils.requestString(apiType.getUrl(), apiType.getMethod(), null, null);
    }

    @Override
    public StRealtimeJobsRespDTO realtimeJobs() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_REALTIME_JOBS;
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                null, null, StRealtimeJobsRespDTO.class);
    }

    @Override
    public StRealtimeSeriesRespDTO realtimeVertices(String jobId, Long windowMs) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_REALTIME_VERTICES;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "jobId", jobId);
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, buildWindowParams(windowMs), StRealtimeSeriesRespDTO.class);
    }

    @Override
    public StRealtimeSeriesRespDTO realtimeEdges(String jobId, Long windowMs) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_REALTIME_EDGES;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "jobId", jobId);
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, buildWindowParams(windowMs), StRealtimeSeriesRespDTO.class);
    }

    private Map<String, Object> buildWindowParams(Long windowMs) {
        if (windowMs == null) {
            return null;
        }
        Map<String, Object> params = new HashMap<>();
        params.put("windowMs", windowMs);
        return params;
    }
}
