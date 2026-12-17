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
 * 用途:Pending 队列诊断响应 DTO。pendingJobs 每项含 pipelines/taskGroupDiagnostics 等深层结构，
 * 使用 JSONObject 承载。
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
public class StPendingJobsRespDTO {

    /**
     * 待调度队列概览
     */
    private QueueSummary queueSummary;

    /**
     * 集群资源快照
     */
    private JSONObject clusterSnapshot;

    /**
     * 待调度作业诊断列表
     */
    private List<JSONObject> pendingJobs;

    @Data
    public static class QueueSummary {

        /**
         * 待调度作业数
         */
        private Integer size;

        /**
         * 调度策略（如 WAIT、FAIL_FAST）
         */
        private String scheduleStrategy;

        /**
         * 最早入队时间（毫秒）
         */
        private Long oldestEnqueueTimestamp;

        /**
         * 最晚入队时间（毫秒）
         */
        private Long newestEnqueueTimestamp;

        /**
         * 缺少的 TaskGroup 数
         */
        private Integer lackingTaskGroups;
    }
}
