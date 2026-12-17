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

package tech.qiantong.qdata.api.seatunnel.service.monitor;

import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.seatunnel.api.base.StPageRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.cluster.StOverviewRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.cluster.StWorkersRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StJobInfoRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StPendingJobsRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.monitor.IDsSeatunnelMonitorService;
import tech.qiantong.qdata.api.seatunnel.constants.SeaTunnelApiType;
import tech.qiantong.qdata.api.seatunnel.httpClient.SeaTunnelRequestUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 集群与作业监控接口实现
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Slf4j
@Service
public class SeatunnelMonitorServiceImpl implements IDsSeatunnelMonitorService {

    @Override
    public StOverviewRespDTO overview(Map<String, Object> tags) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_OVERVIEW;
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                null, tags, StOverviewRespDTO.class);
    }

    @Override
    public StWorkersRespDTO workers() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_WORKERS;
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                null, null, StWorkersRespDTO.class);
    }

    @Override
    public List<StJobInfoRespDTO> runningJobs() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_RUNNING_JOBS;
        return SeaTunnelRequestUtils.requestList(apiType.getUrl(), apiType.getMethod(),
                null, null, StJobInfoRespDTO.class);
    }

    @Override
    public StPageRespDTO<StJobInfoRespDTO> runningJobs(Integer page, Integer rows) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_RUNNING_JOBS;
        Map<String, Object> params = new HashMap<>();
        params.put("page", page);
        params.put("rows", rows);
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                null, params, new TypeReference<StPageRespDTO<StJobInfoRespDTO>>() {
                });
    }

    @Override
    public List<JSONObject> runningJobsSummary() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_RUNNING_JOBS_SUMMARY;
        return SeaTunnelRequestUtils.requestList(apiType.getUrl(), apiType.getMethod(),
                null, null, JSONObject.class);
    }

    @Override
    public StPendingJobsRespDTO pendingJobs(Long jobId, Integer limit, Boolean pretty) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_PENDING_JOBS;
        Map<String, Object> params = new HashMap<>();
        if (jobId != null) {
            params.put("jobId", jobId);
        }
        if (limit != null) {
            params.put("limit", limit);
        }
        if (pretty != null) {
            params.put("pretty", pretty);
        }
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                null, params, StPendingJobsRespDTO.class);
    }

    @Override
    public StJobInfoRespDTO jobInfo(String jobId) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_JOB_INFO;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "jobId", jobId);
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, null, StJobInfoRespDTO.class);
    }

    @Override
    public StJobInfoRespDTO runningJob(String jobId) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_RUNNING_JOB;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "jobId", jobId);
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, null, StJobInfoRespDTO.class);
    }

    @Override
    public List<StJobInfoRespDTO> finishedJobs(String state) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_FINISHED_JOBS;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "state", state);
        return SeaTunnelRequestUtils.requestList(url, apiType.getMethod(),
                null, null, StJobInfoRespDTO.class);
    }

    @Override
    public StPageRespDTO<StJobInfoRespDTO> finishedJobs(String state, Integer page, Integer rows) {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_FINISHED_JOBS;
        String url = SeaTunnelRequestUtils.replacePath(apiType.getUrl(), "state", state);
        Map<String, Object> params = new HashMap<>();
        params.put("page", page);
        params.put("rows", rows);
        return SeaTunnelRequestUtils.request(url, apiType.getMethod(),
                null, params, new TypeReference<StPageRespDTO<StJobInfoRespDTO>>() {
                });
    }

    @Override
    public List<JSONObject> systemMonitoring() {
        SeaTunnelApiType apiType = SeaTunnelApiType.GET_SYSTEM_MONITORING;
        return SeaTunnelRequestUtils.requestList(apiType.getUrl(), apiType.getMethod(),
                null, null, JSONObject.class);
    }
}
