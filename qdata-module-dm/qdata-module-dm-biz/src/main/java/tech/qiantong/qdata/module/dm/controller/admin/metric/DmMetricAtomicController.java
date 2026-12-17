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

import cn.hutool.core.date.DateUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.module.dm.controller.admin.category.vo.DmCategoryTreeRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricAtomicSaveReqVO;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricAtomicService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 指标-原子指标Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "指标-原子指标")
@RestController
@RequestMapping("/dm/metric/atomic")
@Validated
public class DmMetricAtomicController extends BaseController {
    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private IDmMetricAtomicService dmMetricAtomicService;

    @Operation(summary = "查询指标-原子指标列表")
    @PreAuthorize("@ss.hasPermi('dm:metric:atomic:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmMetricAtomicRespVO>> list(DmMetricAtomicPageReqVO dmMetricAtomic) {
        return CommonResult.success(dmMetricAtomicService.getDmMetricAtomicPage(dmMetricAtomic));
    }

    @Operation(summary = "获取指标-原子指标详细信息")
    @PreAuthorize("@ss.hasPermi('dm:metric:atomic:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmMetricAtomicRespVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(dmMetricAtomicService.getDmMetricAtomicById(id));
    }

    @Operation(summary = "新增指标-原子指标")
    @PreAuthorize("@ss.hasPermi('dm:metric:atomic:add')")
    @Log(title = "指标-原子指标", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmMetricAtomicSaveReqVO dmMetricAtomic) {
        dmMetricAtomic.setCreatorId(getUserId());
        dmMetricAtomic.setCreateBy(getNickName());
        dmMetricAtomic.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricAtomicService.createDmMetricAtomic(dmMetricAtomic));
    }

    @Operation(summary = "修改指标-原子指标")
    @PreAuthorize("@ss.hasPermi('dm:metric:atomic:edit')")
    @Log(title = "指标-原子指标", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmMetricAtomicSaveReqVO dmMetricAtomic) {
        dmMetricAtomic.setUpdatorId(getUserId());
        dmMetricAtomic.setUpdateBy(getNickName());
        dmMetricAtomic.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricAtomicService.updateDmMetricAtomic(dmMetricAtomic));
    }

    @Operation(summary = "删除指标-原子指标")
    @PreAuthorize("@ss.hasPermi('dm:metric:atomic:remove')")
    @Log(title = "指标-原子指标", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmMetricAtomicService.removeDmMetricAtomic(Arrays.asList(ids)));
    }
    @Operation(summary = "获取左侧类目树")
    @PreAuthorize("@ss.hasPermi('dm:metric:atomic:list')")
    @GetMapping(value = "/getCatTree")
    public CommonResult<?> getCatTree(@Parameter(description = "是否同时返回列表总数，默认仅返回类目节点")
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<TreeData> nodes = dmMetricAtomicService.getCatTree();
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(nodes, categoryCountService.countAtomicTotal()) : nodes);
    }



}
