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

package tech.qiantong.qdata.api.seatunnel.api.cluster;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * <P>
 * 用途:Worker 资源快照响应
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
public class StWorkersRespDTO {

    /**
     * 是否可用（master 资源快照可读时为 true，主选举窗口期为 false）
     */
    private Boolean available;

    /**
     * 快照采集时间（毫秒时间戳）
     */
    private Long collectedAt;

    /**
     * worker 列表
     */
    private List<Worker> workers;

    @Data
    public static class Worker {

        /**
         * 节点地址 host:port
         */
        private String address;

        /**
         * 节点标签
         */
        private Map<String, String> tags;

        /**
         * 总槽位数
         */
        private Integer totalSlots;

        /**
         * 空闲槽位数
         */
        private Integer freeSlots;

        /**
         * 已用槽位数
         */
        private Integer usedSlots;

        /**
         * 是否动态槽位
         */
        private Boolean dynamicSlot;

        /**
         * 总 CPU 核数
         */
        private Integer totalCpuCores;

        /**
         * 可用 CPU 核数
         */
        private Integer availableCpuCores;

        /**
         * 总堆内存（字节）
         */
        private Long totalHeapMemoryBytes;

        /**
         * 可用堆内存（字节）
         */
        private Long availableHeapMemoryBytes;

        /**
         * CPU 使用率（0~1）
         */
        private Double cpuUsage;

        /**
         * 内存使用率（0~1）
         */
        private Double memUsage;

        /**
         * 运行中的作业 id 列表
         */
        private List<Long> runningJobIds;
    }
}
