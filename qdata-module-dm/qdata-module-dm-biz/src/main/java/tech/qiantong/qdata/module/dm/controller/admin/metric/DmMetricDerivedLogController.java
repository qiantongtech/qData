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

package tech.qiantong.qdata.module.dm.controller.admin.metric;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricDerivedLogRespVO;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricDerivedLogService;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.util.List;

/** 派生指标版本查询；历史日志由业务保存流程写入，不对外提供写接口。 */
@Tag(name = "派生指标版本与变更")
@RestController
@RequestMapping("/dm/metric/derived/log")
@Validated
public class DmMetricDerivedLogController {
    @Resource
    private IDmMetricDerivedLogService dmMetricDerivedLogService;

    @Operation(summary = "查询派生指标版本列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmMetricDerivedLogRespVO>> list(@Valid DmMetricDerivedLogPageReqVO query) {
        return CommonResult.success(dmMetricDerivedLogService.getDmMetricDerivedLogPage(query));
    }

    @Operation(summary = "查询派生指标全部版本选项")
    @GetMapping("/versions")
    public CommonResult<List<DmMetricDerivedLogRespVO>> versions(
            @RequestParam("derivedId") @NotNull @Positive Long derivedId) {
        return CommonResult.success(dmMetricDerivedLogService.getVersions(derivedId));
    }

    @Operation(summary = "查询派生指标指定版本详情")
    @GetMapping("/{id}")
    public CommonResult<DmMetricDerivedLogRespVO> getInfo(@PathVariable("id") @Positive Long id,
            @RequestParam("derivedId") @NotNull @Positive Long derivedId) {
        return CommonResult.success(dmMetricDerivedLogService.getDmMetricDerivedLogById(id, derivedId));
    }
}
