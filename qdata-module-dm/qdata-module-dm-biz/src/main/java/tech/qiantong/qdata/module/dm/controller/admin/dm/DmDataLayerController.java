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

package tech.qiantong.qdata.module.dm.controller.admin.dm;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;

import cn.hutool.core.date.DateUtil;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerSaveReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmDataLayerTreeRespVO;
import tech.qiantong.qdata.module.dm.convert.dm.DmDataLayerConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmDataLayerDO;
import tech.qiantong.qdata.module.dm.service.dm.IDmDataLayerService;

/**
 * Data Warehouse Layer Controller
 *
 * @author FXB
 * @date 2026-03-24
 */
@Tag(name = "数仓分层管理")
@RestController
@RequestMapping("/dm/dataLayer")
@Validated
public class DmDataLayerController extends BaseController {
    @Resource
    private IDmDataLayerService dmDataLayerService;

    @Operation(summary = "查询数仓分层管理列表")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmDataLayerRespVO>> list(DmDataLayerPageReqVO dmDataLayer) {
        PageResult<DmDataLayerDO> page = dmDataLayerService.getDmDataLayerPage(dmDataLayer);
        return CommonResult.success(BeanUtils.toBean(page, DmDataLayerRespVO.class));
    }

    @Operation(summary = "查询数仓分层管理树")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:list')")
    @GetMapping("/tree")
    public CommonResult<List<DmDataLayerTreeRespVO>> tree() {
        return CommonResult.success(dmDataLayerService.tree());
    }

    @Operation(summary = "导出数仓分层管理列表")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:export')")
    @Log(title = "log.op.title.dm.data.layer", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmDataLayerPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmDataLayerDO> list = (List<DmDataLayerDO>) dmDataLayerService.getDmDataLayerPage(exportReqVO).getRows();
        ExcelUtil<DmDataLayerRespVO> util = new ExcelUtil<>(DmDataLayerRespVO.class);
        util.exportExcel(response, DmDataLayerConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入数仓分层管理列表")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:import')")
    @Log(title = "log.op.title.dm.data.layer", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmDataLayerRespVO> util = new ExcelUtil<>(DmDataLayerRespVO.class);
        List<DmDataLayerRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmDataLayerService.importDmDataLayer(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数仓分层管理详细信息")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmDataLayerRespVO> getInfo(@PathVariable("id") Long id) {
        DmDataLayerDO dmDataLayerDO = dmDataLayerService.getDmDataLayerById(id);
        return CommonResult.success(BeanUtils.toBean(dmDataLayerDO, DmDataLayerRespVO.class));
    }

    @Operation(summary = "新增数仓分层管理")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:add')")
    @Log(title = "log.op.title.dm.data.layer", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmDataLayerSaveReqVO dmDataLayer) {
        dmDataLayer.setCreatorId(getUserId());
        dmDataLayer.setCreateBy(getNickName());
        dmDataLayer.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmDataLayerService.createDmDataLayer(dmDataLayer));
    }

    @Operation(summary = "修改数仓分层管理")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:edit')")
    @Log(title = "log.op.title.dm.data.layer", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmDataLayerSaveReqVO dmDataLayer) {
        dmDataLayer.setUpdatorId(getUserId());
        dmDataLayer.setUpdateBy(getNickName());
        dmDataLayer.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmDataLayerService.updateDmDataLayer(dmDataLayer));
    }

    @Operation(summary = "删除数仓分层管理")
    @PreAuthorize("@ss.hasPermi('dm:dataLayer:remove')")
    @Log(title = "log.op.title.dm.data.layer", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmDataLayerService.removeDmDataLayer(Arrays.asList(ids)));
    }

}
