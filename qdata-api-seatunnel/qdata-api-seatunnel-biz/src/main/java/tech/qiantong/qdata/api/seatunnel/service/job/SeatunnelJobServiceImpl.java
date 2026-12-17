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

package tech.qiantong.qdata.api.seatunnel.service.job;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tech.qiantong.qdata.api.seatunnel.api.job.StStopJobReqDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StStopJobRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StSubmitJobReqDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StSubmitJobReqDTO.StSubmitJobParams;
import tech.qiantong.qdata.api.seatunnel.api.job.StSubmitJobRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.service.job.IDsSeatunnelJobService;
import tech.qiantong.qdata.api.seatunnel.constants.SeaTunnelApiType;
import tech.qiantong.qdata.api.seatunnel.httpClient.SeaTunnelRequestUtils;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 作业生命周期接口实现
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Slf4j
@Service
public class SeatunnelJobServiceImpl implements IDsSeatunnelJobService {

    @Override
    public StSubmitJobRespDTO submitJob(StSubmitJobReqDTO request) {
        SeaTunnelApiType apiType = SeaTunnelApiType.SUBMIT_JOB;
        // 提交选项属于 URL 查询参数，请求体只保留作业配置。
        JSONObject body = (JSONObject) JSON.toJSON(request);
        JSONObject params = body.getJSONObject("params");
        body.remove("params");
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                body, params, StSubmitJobRespDTO.class);
    }

    @Override
    public StSubmitJobRespDTO submitJobByUpload(File configFile, Map<String, Object> params) {
        SeaTunnelApiType apiType = SeaTunnelApiType.SUBMIT_JOB_UPLOAD;
        return SeaTunnelRequestUtils.upload(apiType.getUrl(), configFile, params, StSubmitJobRespDTO.class);
    }

    @Override
    public List<StSubmitJobRespDTO> submitJobs(List<StSubmitJobReqDTO> requestList) {
        SeaTunnelApiType apiType = SeaTunnelApiType.SUBMIT_JOBS;
        return SeaTunnelRequestUtils.requestList(apiType.getUrl(), apiType.getMethod(),
                requestList, null, StSubmitJobRespDTO.class);
    }

    @Override
    public StStopJobRespDTO stopJob(StStopJobReqDTO request) {
        SeaTunnelApiType apiType = SeaTunnelApiType.STOP_JOB;
        return SeaTunnelRequestUtils.request(apiType.getUrl(), apiType.getMethod(),
                request, null, StStopJobRespDTO.class);
    }

    @Override
    public StStopJobRespDTO pauseJob(Long jobId) {
        if (jobId == null) {
            throw new IllegalArgumentException("暂停作业时 jobId 不能为空");
        }
        // 暂停通过保存状态后停止实现，禁止强制停止覆盖 savepoint 设置。
        StStopJobReqDTO request = StStopJobReqDTO.builder()
                .jobId(jobId)
                .isStopWithSavePoint(true)
                .force(false)
                .build();
        return stopJob(request);
    }

    @Override
    public StSubmitJobRespDTO resumeJob(Long jobId, StSubmitJobReqDTO jobConfig) {
        if (jobId == null) {
            throw new IllegalArgumentException("恢复作业时 jobId 不能为空");
        }
        if (jobConfig == null || jobConfig.getEnv() == null
                || jobConfig.getSource() == null || jobConfig.getSource().isEmpty()
                || jobConfig.getSink() == null || jobConfig.getSink().isEmpty()) {
            throw new IllegalArgumentException("恢复作业时必须提供原作业的 env、source 和 sink 配置");
        }
        // 复制配置，避免恢复参数污染调用方持有的原始配置。
        StSubmitJobReqDTO request = JSON.parseObject(JSON.toJSONString(jobConfig), StSubmitJobReqDTO.class);
        StSubmitJobParams params = request.getParams();
        if (params == null) {
            params = new StSubmitJobParams();
            request.setParams(params);
        }
        params.setJobId(String.valueOf(jobId));
        params.setIsStartWithSavePoint(true);
        params.setRestoreMode("SAVEPOINT");
        params.setRestoreSourceJobId(String.valueOf(jobId));
        params.setFormat("json");
        return submitJob(request);
    }

    @Override
    public List<StStopJobRespDTO> stopJobs(List<StStopJobReqDTO> requestList) {
        SeaTunnelApiType apiType = SeaTunnelApiType.STOP_JOBS;
        return SeaTunnelRequestUtils.requestList(apiType.getUrl(), apiType.getMethod(),
                requestList, null, StStopJobRespDTO.class);
    }
}
