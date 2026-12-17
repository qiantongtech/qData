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
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.dm.controller.admin.category.vo.DmCategoryTreeRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.*;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelDwsMatchRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelRespVO;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricDerivedService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.Arrays;
import java.util.List;

/**
 * 指标-派生指标Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "指标-派生指标")
@RestController
@RequestMapping("/dm/metric/derived")
@Validated
public class DmMetricDerivedController extends BaseController {
    @Resource
    private IDmMetricDerivedService dmMetricDerivedService;

    @Resource
    private IDmCategoryCountService categoryCountService;

    @Operation(summary = "查询指标-派生指标列表")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmMetricDerivedRespVO>> list(DmMetricDerivedPageReqVO dmMetricDerived) {
        return CommonResult.success(dmMetricDerivedService.getDmMetricDerivedPage(dmMetricDerived));
    }

    @Operation(summary = "获取派生指标类目树（数据板块/主题域/DWS汇总逻辑表）")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:list')")
    @GetMapping("/getCatTree")
    public CommonResult<?> getCatTree(
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<TreeData> nodes = dmMetricDerivedService.getCatTree();
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(nodes, categoryCountService.countDerivedTotal()) : nodes);
    }

    @Operation(summary = "导出指标-派生指标列表")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:export')")
    @Log(title = "指标-派生指标", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmMetricDerivedPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmMetricDerivedRespVO> list = dmMetricDerivedService.getDmMetricDerivedPage(exportReqVO).getRows();
        ExcelUtil<DmMetricDerivedRespVO> util = new ExcelUtil<>(DmMetricDerivedRespVO.class);
        util.exportExcel(response, list, "应用管理数据");
    }

    @Operation(summary = "导入指标-派生指标列表")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:import')")
    @Log(title = "指标-派生指标", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmMetricDerivedRespVO> util = new ExcelUtil<>(DmMetricDerivedRespVO.class);
        List<DmMetricDerivedRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmMetricDerivedService.importDmMetricDerived(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "查询派生指标上游依赖逻辑表集合")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:query')")
    @GetMapping("/{id}/upstreamDependencies")
    public CommonResult<List<DmModelRespVO>> upstreamDependencies(@PathVariable("id") Long id) {
        return CommonResult.success(dmMetricDerivedService.getUpstreamDependencies(id));
    }

    @Operation(summary = "获取指标-派生指标详细信息")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmMetricDerivedRespVO> getInfo(@PathVariable("id") Long id) {
        DmMetricDerivedPageReqVO query = new DmMetricDerivedPageReqVO();
        query.setId(id);
        query.setPageSize(1);
        List<DmMetricDerivedRespVO> rows = dmMetricDerivedService.getDmMetricDerivedPage(query).getRows();
        return CommonResult.success(rows.isEmpty() ? null : rows.get(0));
    }

    @Operation(summary = "新增指标-派生指标")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:add')")
    @Log(title = "指标-派生指标", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Validated(DmMetricDerivedSaveReqVO.Create.class) @RequestBody DmMetricDerivedSaveReqVO dmMetricDerived) {
        dmMetricDerived.setCreatorId(getUserId());
        dmMetricDerived.setCreateBy(getNickName());
        dmMetricDerived.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricDerivedService.createDmMetricDerived(dmMetricDerived));
    }

    @Operation(summary = "修改指标-派生指标")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:edit')")
    @Log(title = "指标-派生指标", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Validated(DmMetricDerivedSaveReqVO.Update.class) @RequestBody DmMetricDerivedSaveReqVO dmMetricDerived) {
        dmMetricDerived.setUpdatorId(getUserId());
        dmMetricDerived.setUpdateBy(getNickName());
        dmMetricDerived.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricDerivedService.updateDmMetricDerived(dmMetricDerived));
    }

    @Operation(summary = "启用或禁用指标-派生指标")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:edit')")
    @Log(title = "指标-派生指标状态", businessType = BusinessType.UPDATE)
    @PostMapping("/updateStatus/{id}/{validFlag}")
    public CommonResult<Boolean> updateStatus(@PathVariable Long id, @PathVariable Boolean validFlag) {
        return CommonResult.toAjax(dmMetricDerivedService.updateStatus(id, validFlag));
    }

    @Operation(summary = "删除指标-派生指标")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:remove')")
    @Log(title = "指标-派生指标", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmMetricDerivedService.removeDmMetricDerived(Arrays.asList(ids)));
    }


    @Operation(summary = "校验派生指标英文名是否可用")
    @GetMapping("/checkEngName")
    public CommonResult<Boolean> checkEngName(@RequestParam @NotBlank
                                              @Size(max = 50) @Pattern(regexp = "[A-Za-z0-9_]+") String engName,
                                              @RequestParam(required = false) Long id) {
        return CommonResult.success(dmMetricDerivedService.isEngNameAvailable(engName, id));
    }

    @Operation(summary = "查询派生指标列表筛选的DWS汇总表选项")
    @PreAuthorize("@ss.hasPermi('dm:metric:derived:list')")
    @GetMapping("/summaryTableOptions")
    public CommonResult<List<DmModelDwsMatchRespVO>> summaryTableOptions() {
        return CommonResult.success(dmMetricDerivedService.getSummaryTableOptions());
    }

    @Operation(summary = "按统计粒度和统计时效查询原子指标和业务限定选项")
    @PreAuthorize("@ss.hasAnyPermi('dm:metric:derived:add,dm:metric:derived:edit')")
    @GetMapping("/optionsByGrains")
    public CommonResult<DmMetricDerivedOptionsRespVO> optionsByGrains(@Valid DmMetricDerivedOptionsReqVO reqVO) {
        return CommonResult.success(dmMetricDerivedService.getOptionsByGrains(reqVO.getStatisticsEntityIds(), reqVO.getDataTimeliness()));
    }

}
