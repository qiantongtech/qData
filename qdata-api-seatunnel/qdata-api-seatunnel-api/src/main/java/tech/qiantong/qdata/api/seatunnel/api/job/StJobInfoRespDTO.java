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

package tech.qiantong.qdata.api.seatunnel.api.job;

import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

import java.util.List;

/**
 * <P>
 * 用途:作业详情响应 DTO。jobDag/metrics/diagnostics 结构复杂且随版本变化，使用 JSONObject 承载。
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
public class StJobInfoRespDTO {

    /**
     * 作业 id
     */
    private String jobId;

    /**
     * 作业名称
     */
    private String jobName;

    /**
     * 作业状态
     */
    private String jobStatus;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 完成时间
     */
    private String finishTime;

    /**
     * 错误信息（作业失败时返回）
     */
    private String errorMsg;

    /**
     * env 配置
     */
    private JSONObject envOptions;

    /**
     * 插件 jar 地址列表
     */
    private List<String> pluginJarsUrls;

    /**
     * 是否从 savepoint 启动
     */
    private Boolean isStartWithSavePoint;

    /**
     * 作业 DAG（含 vertexInfoMap、pipelineEdges 等）
     */
    private JSONObject jobDag;

    /**
     * 作业指标（SourceReceivedCount、SinkWriteCount 等）
     */
    private JSONObject metrics;

    /**
     * 诊断信息（stateTimestamps、pipelines 等，仅 /job-info 返回）
     */
    private JSONObject diagnostics;
}
