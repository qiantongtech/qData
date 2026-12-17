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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogRespVO;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionLogService;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;

@Tag(name = "指标版本记录")
@RestController
@RequestMapping("/dm/metric/bizCondition/log")
@Validated
public class DmMetricBizConditionLogController {
    @Resource
    private IDmMetricBizConditionLogService service;

    @Operation(summary = "查询版本与变更记录")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:query')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmMetricBizConditionLogRespVO>> list(DmMetricBizConditionLogPageReqVO reqVO) {
        return CommonResult.success(service.getDmMetricBizConditionLogPage(reqVO));
    }

    @Operation(summary = "查询可比对版本")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:query')")
    @GetMapping("/versions")
    public CommonResult<List<DmMetricBizConditionLogRespVO>> versions(@RequestParam("bizConditionId") @NotNull Long bizConditionId) {
        return CommonResult.success(service.getVersions(bizConditionId));
    }

    @Operation(summary = "查询指定历史版本详情")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:query')")
    @GetMapping("/{id}")
    public CommonResult<DmMetricBizConditionLogRespVO> detail(@PathVariable("id") Long id,
            @RequestParam("bizConditionId") @NotNull Long bizConditionId) {
        return CommonResult.success(service.getDmMetricBizConditionLogById(id, bizConditionId));
    }
}
