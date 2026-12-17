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

package tech.qiantong.qdata.module.da.controller.admin.assetMartCat;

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
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartCat.vo.AttAssetMartCatSaveReqVO;
import tech.qiantong.qdata.module.da.convert.assetMartCat.AttAssetMartCatConvert;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartCat.AttAssetMartCatDO;
import tech.qiantong.qdata.module.da.service.assetMartCat.IAttAssetMartCatService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 数据集市类目Controller
 *
 * @author qdata
 * @date 2026-05-15
 */
@Tag(name = "数据集市类目")
@RestController
@RequestMapping("/da/AssetMartCat")
@Validated
public class AttAssetMartCatController extends BaseController {
    @Resource
    private IAttAssetMartCatService attAssetMartCatService;

    @Operation(summary = "查询数据集市类目列表")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<AttAssetMartCatRespVO>> list(AttAssetMartCatPageReqVO attAssetMartCat) {
        PageResult<AttAssetMartCatDO> page = attAssetMartCatService.getAttAssetMartCatPage(attAssetMartCat);
        return CommonResult.success(BeanUtils.toBean(page, AttAssetMartCatRespVO.class));
    }

    @Operation(summary = "查询数据集市类目列表不分页")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:list')")
    @GetMapping("/listAll")
    public CommonResult<List<AttAssetMartCatRespVO>> listAll(AttAssetMartCatPageReqVO attAssetMartCat) {
        List<AttAssetMartCatDO> list = attAssetMartCatService.getAttAssetMartCatList(attAssetMartCat);
        return CommonResult.success(BeanUtils.toBean(list, AttAssetMartCatRespVO.class));
    }

    @Operation(summary = "导出数据集市类目列表")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:export')")
    @Log(title = "数据集市类目", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AttAssetMartCatPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AttAssetMartCatDO> list = (List<AttAssetMartCatDO>) attAssetMartCatService.getAttAssetMartCatPage(exportReqVO).getRows();
        ExcelUtil<AttAssetMartCatRespVO> util = new ExcelUtil<>(AttAssetMartCatRespVO.class);
        util.exportExcel(response, AttAssetMartCatConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入数据集市类目列表")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:import')")
    @Log(title = "数据集市类目", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<AttAssetMartCatRespVO> util = new ExcelUtil<>(AttAssetMartCatRespVO.class);
        List<AttAssetMartCatRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = attAssetMartCatService.importAttAssetMartCat(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据集市类目详细信息")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<AttAssetMartCatRespVO> getInfo(@PathVariable("id") Long id) {
        AttAssetMartCatDO attAssetMartCatDO = attAssetMartCatService.getAttAssetMartCatById(id);
        return CommonResult.success(BeanUtils.toBean(attAssetMartCatDO, AttAssetMartCatRespVO.class));
    }

    @Operation(summary = "新增数据集市类目")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:add')")
    @Log(title = "数据集市类目", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody AttAssetMartCatSaveReqVO attAssetMartCat) {
        attAssetMartCat.setCreatorId(getUserId());
        attAssetMartCat.setCreateBy(getNickName());
        attAssetMartCat.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(attAssetMartCatService.createAttAssetMartCat(attAssetMartCat));
    }

    @Operation(summary = "修改数据集市类目")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:edit')")
    @Log(title = "数据集市类目", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttAssetMartCatSaveReqVO attAssetMartCat) {
        attAssetMartCat.setUpdatorId(getUserId());
        attAssetMartCat.setUpdateBy(getNickName());
        attAssetMartCat.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(attAssetMartCatService.updateAttAssetMartCat(attAssetMartCat));
    }

    @Operation(summary = "删除数据集市类目")
    @PreAuthorize("@ss.hasPermi('da:assetmartcat:remove')")
    @Log(title = "数据集市类目", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public CommonResult<Integer> remove(@PathVariable Long id) {
        return CommonResult.toAjax(attAssetMartCatService.removeAttAssetMartCat(id));
    }

}
