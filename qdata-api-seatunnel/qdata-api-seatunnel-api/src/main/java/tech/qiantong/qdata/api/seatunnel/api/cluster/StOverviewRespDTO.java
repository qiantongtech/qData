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

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <P>
 * 用途:Zeta 集群概览响应
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StOverviewRespDTO {

    /**
     * 项目版本
     */
    private String projectVersion;

    /**
     * Git 提交缩写
     */
    private String gitCommitAbbrev;

    /**
     * 总槽位数
     */
    private String totalSlot;

    /**
     * 未分配槽位数
     */
    private String unassignedSlot;

    /**
     * worker 数量
     */
    private String workers;

    /**
     * 运行中作业数
     */
    private String runningJobs;

    /**
     * 等待中作业数
     */
    private String pendingJobs;

    /**
     * 已完成作业数
     */
    private String finishedJobs;

    /**
     * 失败作业数
     */
    private String failedJobs;

    /**
     * 已取消作业数
     */
    private String cancelledJobs;
}
