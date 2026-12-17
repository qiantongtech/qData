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

package tech.qiantong.qdata.api.seatunnel.api.service.job;

import tech.qiantong.qdata.api.seatunnel.api.job.StStopJobReqDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StStopJobRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StSubmitJobReqDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StSubmitJobRespDTO;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 作业生命周期接口（提交 / 上传提交 / 批量提交 / 停止 / 批量停止）
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
public interface IDsSeatunnelJobService {

    /**
     * 提交作业
     *
     * @param request 作业请求
     * @return jobId + jobName
     */
    StSubmitJobRespDTO submitJob(StSubmitJobReqDTO request);

    /**
     * 通过上传配置文件提交作业
     *
     * @param configFile 配置文件（支持 .json / .conf / .config / .sql）
     * @param params     可选参数（jobId、jobName、isStartWithSavePoint、restoreMode、restoreSourceJobId）
     * @return jobId + jobName
     */
    StSubmitJobRespDTO submitJobByUpload(File configFile, Map<String, Object> params);

    /**
     * 批量提交作业
     *
     * @param requestList 作业请求列表
     * @return 每个作业的 jobId + jobName
     */
    List<StSubmitJobRespDTO> submitJobs(List<StSubmitJobReqDTO> requestList);

    /**
     * 停止作业
     *
     * @param request 停止请求
     * @return jobId
     */
    StStopJobRespDTO stopJob(StStopJobReqDTO request);

    /**
     * 保存 savepoint 后停止作业，用于后续恢复。
     *
     * @param jobId 原作业编号，必填
     * @return 停止的作业编号
     */
    StStopJobRespDTO pauseJob(Long jobId);

    /**
     * 使用原作业编号及相同配置，从最近一次 savepoint 恢复作业。
     *
     * @param jobId 原作业编号，必填
     * @param jobConfig 原作业配置，必须包含 env、source 和 sink
     * @return 提交后的作业信息
     */
    StSubmitJobRespDTO resumeJob(Long jobId, StSubmitJobReqDTO jobConfig);

    /**
     * 批量停止作业
     *
     * @param requestList 停止请求列表
     * @return 每个作业的 jobId
     */
    List<StStopJobRespDTO> stopJobs(List<StStopJobReqDTO> requestList);
}
