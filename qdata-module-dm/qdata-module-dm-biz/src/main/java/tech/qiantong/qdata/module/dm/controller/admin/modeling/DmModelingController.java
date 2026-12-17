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

package tech.qiantong.qdata.module.dm.controller.admin.modeling;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingDistributionRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.modeling.vo.DmModelingSummaryRespVO;
import tech.qiantong.qdata.module.dm.service.modeling.IDmModelingService;

import javax.annotation.Resource;

/**
 * 建模概览统计接口，提供卡片、模型分层及物理表分布统计。
 */
@Tag(name = "建模概览")
@RestController
@RequestMapping("/dm/modeling")
public class DmModelingController {
    @Resource
    private IDmModelingService dmModelingService;

    /**
     * 获取六类建模统计卡片及周环比。
     *
     * @return 六类卡片及比较时间
     */
    @Operation(summary = "获取六类建模统计卡片及周环比")
    @GetMapping("/summary")
    public CommonResult<DmModelingSummaryRespVO> summary() {
        return CommonResult.success(dmModelingService.getSummary());
    }

    /**
     * 获取模型分层数量及占比。
     *
     * @return 模型分层总数及分层分布
     */
    @Operation(summary = "获取模型分层数量及占比")
    @GetMapping("/layerDistribution")
    public CommonResult<DmModelingDistributionRespVO> layerDistribution() {
        return CommonResult.success(dmModelingService.getLayerDistribution());
    }

    /**
     * 获取成功发布到物理表的数量及占比。
     *
     * @return 去重后的物理表总数及分布
     */
    @Operation(summary = "获取成功发布到物理表的数量及占比")
    @GetMapping("/physicalTableDistribution")
    public CommonResult<DmModelingDistributionRespVO> physicalTableDistribution() {
        return CommonResult.success(dmModelingService.getPhysicalTableDistribution());
    }
}
