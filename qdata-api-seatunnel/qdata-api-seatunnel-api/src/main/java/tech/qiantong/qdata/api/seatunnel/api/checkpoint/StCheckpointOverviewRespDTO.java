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

package tech.qiantong.qdata.api.seatunnel.api.checkpoint;

import lombok.Data;

import java.util.List;

/**
 * <P>
 * 用途:作业 Checkpoint 概览响应 DTO
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
public class StCheckpointOverviewRespDTO {

    /**
     * 作业 id
     */
    private String jobId;

    /**
     * 响应生成时间（毫秒时间戳）
     */
    private Long generatedAt;

    /**
     * 概览最近刷新时间（毫秒时间戳）
     */
    private Long updatedAt;

    /**
     * pipeline 统计列表
     */
    private List<Pipeline> pipelines;

    @Data
    public static class Pipeline {

        /**
         * pipeline id
         */
        private Integer pipelineId;

        /**
         * checkpoint 统计
         */
        private Counts counts;

        /**
         * 最近一次成功 checkpoint
         */
        private CheckpointMeta latestCompleted;

        /**
         * 最近一次失败 checkpoint
         */
        private CheckpointMeta latestFailed;

        /**
         * 最近一次 savepoint
         */
        private CheckpointMeta latestSavepoint;

        /**
         * 进行中的 checkpoint 列表
         */
        private List<InProgress> inProgress;

        /**
         * 环形缓冲历史记录（默认保留 32 条）
         */
        private List<HistoryEntry> history;
    }

    @Data
    public static class Counts {

        /**
         * 触发次数
         */
        private Long triggered;

        /**
         * 成功完成次数
         */
        private Long completed;

        /**
         * 失败次数
         */
        private Long failed;

        /**
         * 当前执行中数量
         */
        private Long inProgress;

        /**
         * 触发恢复次数
         */
        private Long restored;
    }

    @Data
    public static class InProgress {

        /**
         * checkpoint 编号
         */
        private Long checkpointId;

        /**
         * checkpoint 类型
         */
        private String checkpointType;

        /**
         * 触发时间（毫秒）
         */
        private Long triggerTimestamp;

        /**
         * 已完成 ACK 的 subtask 数
         */
        private Integer acknowledged;

        /**
         * 需要 ACK 的 subtask 总数
         */
        private Integer total;
    }

    @Data
    public static class HistoryEntry {

        /**
         * pipeline id
         */
        private Integer pipelineId;

        /**
         * checkpoint 元信息
         */
        private CheckpointMeta checkpoint;
    }

    @Data
    public static class CheckpointMeta {

        /**
         * checkpoint 编号
         */
        private Long checkpointId;

        /**
         * checkpoint 类型
         */
        private String checkpointType;

        /**
         * 状态：COMPLETED / FAILED / CANCELED
         */
        private String status;

        /**
         * 触发时间（毫秒）
         */
        private Long triggerTimestamp;

        /**
         * 完成时间（毫秒，成功时存在）
         */
        private Long completedTimestamp;

        /**
         * 耗时（毫秒）
         */
        private Long durationMillis;

        /**
         * 状态大小（字节）
         */
        private Long stateSize;

        /**
         * 失败/取消原因
         */
        private String failureReason;
    }
}
