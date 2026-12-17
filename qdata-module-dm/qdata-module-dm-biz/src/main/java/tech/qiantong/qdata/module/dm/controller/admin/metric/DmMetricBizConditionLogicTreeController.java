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
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogicTreePageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogicTreeRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.metric.vo.DmMetricBizConditionLogicTreeSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.metric.DmMetricBizConditionLogicTreeConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogicTreeDO;
import tech.qiantong.qdata.module.dm.service.metric.IDmMetricBizConditionLogicTreeService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 指标-业务限定-计算逻辑-组合计算Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "指标-业务限定-计算逻辑-组合计算")
@RestController
@RequestMapping("/dm/metric/bizCondition/logicTree")
@Validated
public class DmMetricBizConditionLogicTreeController extends BaseController {
    @Resource
    private IDmMetricBizConditionLogicTreeService dmMetricBizConditionLogicTreeService;

    @Operation(summary = "查询指标-业务限定-计算逻辑-组合计算列表")
//    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:logicTree:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmMetricBizConditionLogicTreeRespVO>> list(DmMetricBizConditionLogicTreePageReqVO dmMetricBizConditionLogicTree) {
        PageResult<DmMetricBizConditionLogicTreeDO> page = dmMetricBizConditionLogicTreeService.getDmMetricBizConditionLogicTreePage(dmMetricBizConditionLogicTree);
        return CommonResult.success(BeanUtils.toBean(page, DmMetricBizConditionLogicTreeRespVO.class));
    }

    @Operation(summary = "导出指标-业务限定-计算逻辑-组合计算列表")
//    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:logicTree:export')")
    @Log(title = "指标-业务限定-计算逻辑-组合计算", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmMetricBizConditionLogicTreePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmMetricBizConditionLogicTreeDO> list = (List<DmMetricBizConditionLogicTreeDO>) dmMetricBizConditionLogicTreeService.getDmMetricBizConditionLogicTreePage(exportReqVO).getRows();
        ExcelUtil<DmMetricBizConditionLogicTreeRespVO> util = new ExcelUtil<>(DmMetricBizConditionLogicTreeRespVO.class);
        util.exportExcel(response, DmMetricBizConditionLogicTreeConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入指标-业务限定-计算逻辑-组合计算列表")
//    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:logicTree:import')")
    @Log(title = "指标-业务限定-计算逻辑-组合计算", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmMetricBizConditionLogicTreeRespVO> util = new ExcelUtil<>(DmMetricBizConditionLogicTreeRespVO.class);
        List<DmMetricBizConditionLogicTreeRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmMetricBizConditionLogicTreeService.importDmMetricBizConditionLogicTree(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取指标-业务限定-计算逻辑-组合计算详细信息")
//    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:logicTree:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmMetricBizConditionLogicTreeRespVO> getInfo(@PathVariable("id") Long id) {
        DmMetricBizConditionLogicTreeDO dmMetricBizConditionLogicTreeDO = dmMetricBizConditionLogicTreeService.getDmMetricBizConditionLogicTreeById(id);
        return CommonResult.success(BeanUtils.toBean(dmMetricBizConditionLogicTreeDO, DmMetricBizConditionLogicTreeRespVO.class));
    }

    @Operation(summary = "新增指标-业务限定-计算逻辑-组合计算")
//    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:logicTree:add')")
    @Log(title = "指标-业务限定-计算逻辑-组合计算", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmMetricBizConditionLogicTreeSaveReqVO dmMetricBizConditionLogicTree) {
        dmMetricBizConditionLogicTree.setCreatorId(getUserId());
        dmMetricBizConditionLogicTree.setCreateBy(getNickName());
        dmMetricBizConditionLogicTree.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricBizConditionLogicTreeService.createDmMetricBizConditionLogicTree(dmMetricBizConditionLogicTree));
    }

    @Operation(summary = "修改指标-业务限定-计算逻辑-组合计算")
//    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:logicTree:edit')")
    @Log(title = "指标-业务限定-计算逻辑-组合计算", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmMetricBizConditionLogicTreeSaveReqVO dmMetricBizConditionLogicTree) {
        dmMetricBizConditionLogicTree.setUpdatorId(getUserId());
        dmMetricBizConditionLogicTree.setUpdateBy(getNickName());
        dmMetricBizConditionLogicTree.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmMetricBizConditionLogicTreeService.updateDmMetricBizConditionLogicTree(dmMetricBizConditionLogicTree));
    }

    @Operation(summary = "删除指标-业务限定-计算逻辑-组合计算")
//    @PreAuthorize("@ss.hasPermi('dm:metric:bizCondition:logicTree:remove')")
    @Log(title = "指标-业务限定-计算逻辑-组合计算", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmMetricBizConditionLogicTreeService.removeDmMetricBizConditionLogicTree(Arrays.asList(ids)));
    }

}
