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

package tech.qiantong.qdata.module.dm.service.modeling;

import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingDistributionRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingSummaryRespVO;

/**
 * 建模概览统计服务，排除已删除记录，包含有效和无效对象。
 */
public interface IDmModelingService {
    /**
     * 查询六类卡片数量及基于当前保留记录计算的周环比。
     *
     * @return 对应概览区域的统计结果
     */
    DmModelingSummaryRespVO getSummary();

    /**
     * 查询维度、事实和汇总逻辑模型的分层数量及占比，包含零数量项。
     *
     * @return 对应概览区域的统计结果
     */
    DmModelingDistributionRespVO getLayerDistribution();

    /**
     * 查询成功发布对应的物理表数量及占比，按物理表去重。
     *
     * @return 对应概览区域的统计结果
     */
    DmModelingDistributionRespVO getPhysicalTableDistribution();
}
