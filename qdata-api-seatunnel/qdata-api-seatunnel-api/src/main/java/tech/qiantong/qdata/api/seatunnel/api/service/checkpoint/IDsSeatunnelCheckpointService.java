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

package tech.qiantong.qdata.api.seatunnel.api.service.checkpoint;

import tech.qiantong.qdata.api.seatunnel.api.checkpoint.StCheckpointHistoryRespDTO;
import tech.qiantong.qdata.api.seatunnel.api.checkpoint.StCheckpointOverviewRespDTO;

import java.util.List;

/**
 * <P>
 * 用途:SeaTunnel 作业 Checkpoint 接口
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
public interface IDsSeatunnelCheckpointService {

    /**
     * 获取作业 Checkpoint 概览
     *
     * @param jobId 作业 id
     * @return 所有 pipeline 的 Checkpoint 概览
     */
    StCheckpointOverviewRespDTO checkpointOverview(String jobId);

    /**
     * 获取作业 Checkpoint 历史
     *
     * @param jobId     作业 id
     * @param pipelineId pipeline 过滤（可选）
     * @param limit     返回数量上限（可选，默认 20）
     * @param status    状态过滤（可选）：COMPLETED / FAILED / CANCELED
     * @return Checkpoint 历史记录
     */
    List<StCheckpointHistoryRespDTO> checkpointHistory(String jobId, Integer pipelineId, Integer limit, String status);
}
