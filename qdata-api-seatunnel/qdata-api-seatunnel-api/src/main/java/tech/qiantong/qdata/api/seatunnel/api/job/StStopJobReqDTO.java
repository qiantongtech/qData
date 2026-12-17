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

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <P>
 * 用途:停止作业请求 DTO
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StStopJobReqDTO {

    /**
     * 作业 id（必填）
     */
    private Long jobId;

    /**
     * 是否保存 savepoint 后停止
     */
    private Boolean isStopWithSavePoint;

    /**
     * 是否强制停止（忽略 isStopWithSavePoint）
     */
    private Boolean force;
}
