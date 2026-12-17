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
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionSaveReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionValidateReqVO;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 指标-业务限定Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "指标-业务限定")
@RestController
@RequestMapping("/dm/metric/bizCondition")
@Validated
public class DmMetricBizConditionController extends BaseController {
    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private IDmMetricBizConditionService dmMetricBizConditionService;

    @Operation(summary = "校验业务限定计算逻辑")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:add') or @ss.hasPermi('dm:metric:bizCondition:edit')")
    @PostMapping("/validateLogic")
    public CommonResult<Boolean> validateLogic(@Valid @RequestBody DmMetricBizConditionValidateReqVO request) {
        dmMetricBizConditionService.validateComputationalLogic(request.getModelId(), request.getComputationalLogic());
        return CommonResult.success(true);
    }

    @Operation(summary = "查询指标-业务限定列表")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmMetricBizConditionRespVO>> list(DmMetricBizConditionPageReqVO dmMetricBizCondition) {
        return CommonResult.success(dmMetricBizConditionService.getDmMetricBizConditionPage(dmMetricBizCondition));
    }

    @Operation(summary = "校验业务实体和数据时效对应的逻辑表")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:list')")
    @GetMapping("/checkModelByTimeliness")
    public CommonResult<Map<String, Object>> checkModelByTimeliness(
            @RequestParam Long entityId, @RequestParam String dataTimeliness) {
        return CommonResult.success(dmMetricBizConditionService
                .checkModelByEntityAndTimeliness(entityId, dataTimeliness));
    }

    @Operation(summary = "查询业务限定树（业务板块/主题域/来源逻辑表）")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:list')")
    @GetMapping({"/tree", "/getCatTree"})
    public CommonResult<?> tree(@Parameter(description = "是否同时返回列表总数，默认仅返回类目节点")
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<TreeData> nodes = dmMetricBizConditionService.getBizConditionTree();
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(nodes, categoryCountService.countBizConditionTotal()) : nodes);
    }

    @Operation(summary = "导出指标-业务限定列表")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:export')")
    @Log(title = "指标-业务限定", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmMetricBizConditionPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmMetricBizConditionRespVO> list = dmMetricBizConditionService.getDmMetricBizConditionPage(exportReqVO).getRows();
        ExcelUtil<DmMetricBizConditionRespVO> util = new ExcelUtil<>(DmMetricBizConditionRespVO.class);
        util.exportExcel(response, list, "业务限定数据");
    }

    @Operation(summary = "导入指标-业务限定列表")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:import')")
    @Log(title = "指标-业务限定", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmMetricBizConditionRespVO> util = new ExcelUtil<>(DmMetricBizConditionRespVO.class);
        List<DmMetricBizConditionRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmMetricBizConditionService.importDmMetricBizCondition(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取指标-业务限定详细信息")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmMetricBizConditionRespVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(dmMetricBizConditionService.getDmMetricBizConditionById(id));
    }

    @Operation(summary = "新增指标-业务限定")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:add')")
    @Log(title = "指标-业务限定", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmMetricBizConditionSaveReqVO dmMetricBizCondition) {
        dmMetricBizCondition.setCreatorId(getUserId());
        dmMetricBizCondition.setCreateBy(getNickName());
        dmMetricBizCondition.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricBizConditionService.createDmMetricBizCondition(dmMetricBizCondition));
    }

    @Operation(summary = "修改指标-业务限定")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:edit')")
    @Log(title = "指标-业务限定", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmMetricBizConditionSaveReqVO dmMetricBizCondition) {
        dmMetricBizCondition.setUpdatorId(getUserId());
        dmMetricBizCondition.setUpdateBy(getNickName());
        dmMetricBizCondition.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricBizConditionService.updateDmMetricBizCondition(dmMetricBizCondition));
    }

    @Operation(summary = "启用或禁用指标-业务限定")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:edit')")
    @Log(title = "指标-业务限定状态", businessType = BusinessType.UPDATE)
    @PostMapping("/updateStatus/{id}/{validFlag}")
    public CommonResult<Boolean> updateStatus(@PathVariable Long id, @PathVariable Boolean validFlag) {
        return CommonResult.toAjax(dmMetricBizConditionService.updateStatus(id, validFlag));
    }

    @Operation(summary = "删除指标-业务限定")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:remove')")
    @Log(title = "指标-业务限定", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Map<String, Integer>> remove(@PathVariable Long[] ids) {
        int deletedCount = dmMetricBizConditionService.removeDmMetricBizCondition(Arrays.asList(ids));
        return CommonResult.success(Collections.singletonMap("deletedCount", deletedCount));
    }

    @Operation(summary = "校验批量删除业务限定")
    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:remove')")
    @GetMapping("/batchDeleteCheck/{ids}")
    public CommonResult<Map<String, Object>> checkBatchDelete(@PathVariable Long[] ids) {
        return CommonResult.success(dmMetricBizConditionService.checkBatchDelete(Arrays.asList(ids)));
    }

}
