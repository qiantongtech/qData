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

package tech.qiantong.qdata.api.seatunnel.api.service.monitor;

import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.api.seatunnel.api.base.StPageRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.cluster.StOverviewRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.cluster.StWorkersRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StJobInfoRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.job.StPendingJobsRespDTO;

import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:SeaTunnel 集群与作业监控接口
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
public interface IDsSeatunnelMonitorService {

    /**
     * 返回 Zeta 集群概览
     *
     * @param tags 标签过滤（可选，可为 null）
     * @return 集群概览
     */
    StOverviewRespDTO overview(Map<String, Object> tags);

    /**
     * 查询 Worker 资源快照
     *
     * @return worker 资源列表
     */
    StWorkersRespDTO workers();

    /**
     * 查询运行中作业（不分页）
     *
     * @return 运行中作业列表
     */
    List<StJobInfoRespDTO> runningJobs();

    /**
     * 分页查询运行中作业
     *
     * @param page 页码
     * @param rows 每页大小
     * @return 分页结果
     */
    StPageRespDTO<StJobInfoRespDTO> runningJobs(Integer page, Integer rows);

    /**
     * 查询运行中作业概要（轻量，不含 DAG 与指标）
     *
     * @return 运行作业概要列表
     */
    List<JSONObject> runningJobsSummary();

    /**
     * 查看 Pending 队列详细信息
     *
     * @param jobId  作业 id（可选）
     * @param limit  返回数量上限（可选）
     * @param pretty 是否美化输出（可选）
     * @return pending 诊断信息
     */
    StPendingJobsRespDTO pendingJobs(Long jobId, Integer limit, Boolean pretty);

    /**
     * 返回作业详细信息
     *
     * @param jobId 作业 id
     * @return 作业详情
     */
    StJobInfoRespDTO jobInfo(String jobId);

    /**
     * 返回作业详细信息（已弃用接口 /running-job/:jobId）
     *
     * @param jobId 作业 id
     * @return 作业详情
     */
    StJobInfoRespDTO runningJob(String jobId);

    /**
     * 查询已完成作业（不分页）
     *
     * @param state 作业状态：FINISHED / CANCELED / FAILED / SAVEPOINT_DONE / UNKNOWABLE
     * @return 已完成作业列表
     */
    List<StJobInfoRespDTO> finishedJobs(String state);

    /**
     * 分页查询已完成作业
     *
     * @param state 作业状态
     * @param page  页码
     * @param rows  每页大小
     * @return 分页结果
     */
    StPageRespDTO<StJobInfoRespDTO> finishedJobs(String state, Integer page, Integer rows);

    /**
     * 返回系统监控信息
     *
     * @return 各节点监控信息（key-value）
     */
    List<JSONObject> systemMonitoring();
}
