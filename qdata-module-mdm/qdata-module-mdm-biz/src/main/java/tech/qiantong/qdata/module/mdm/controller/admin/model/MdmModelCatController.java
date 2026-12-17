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

package tech.qiantong.qdata.module.mdm.controller.admin.model;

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
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelCatPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelCatRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelCatSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.model.MdmModelCatConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelCatDO;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelCatService;

/**
 * 实体模型类目管理Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Tag(name = "实体模型类目管理")
@RestController
@RequestMapping("/mdm/modelCat")
@Validated
public class MdmModelCatController extends BaseController {
    @Resource
    private IMdmModelCatService mdmModelCatService;

    @Operation(summary = "查询实体模型类目管理列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmModelCatRespVO>> list(MdmModelCatPageReqVO mdmModelCat) {
        PageResult<MdmModelCatDO> page = mdmModelCatService.getMdmModelCatPage(mdmModelCat);
        return CommonResult.success(BeanUtils.toBean(page, MdmModelCatRespVO.class));
    }

    @Operation(summary = "查询实体模型类目管理列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:list')")
    @GetMapping("/listAll")
    public CommonResult<List<MdmModelCatRespVO>> listAll(MdmModelCatPageReqVO mdmModelCat) {
        List<MdmModelCatDO> list = mdmModelCatService.getMdmModelCatList(mdmModelCat);
        return CommonResult.success(BeanUtils.toBean(list, MdmModelCatRespVO.class));
    }



    @Operation(summary = "导出实体模型类目管理列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:export')")
    @Log(title = "实体模型类目管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdmModelCatPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MdmModelCatDO> list = (List<MdmModelCatDO>) mdmModelCatService.getMdmModelCatPage(exportReqVO).getRows();
        ExcelUtil<MdmModelCatRespVO> util = new ExcelUtil<>(MdmModelCatRespVO.class);
        util.exportExcel(response, MdmModelCatConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入实体模型类目管理列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:import')")
    @Log(title = "实体模型类目管理", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<MdmModelCatRespVO> util = new ExcelUtil<>(MdmModelCatRespVO.class);
        List<MdmModelCatRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = mdmModelCatService.importMdmModelCat(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取实体模型类目管理详细信息")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<MdmModelCatRespVO> getInfo(@PathVariable("id") Long id) {
        MdmModelCatDO mdmModelCatDO = mdmModelCatService.getMdmModelCatById(id);
        return CommonResult.success(BeanUtils.toBean(mdmModelCatDO, MdmModelCatRespVO.class));
    }

    @Operation(summary = "新增实体模型类目管理")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:add')")
    @Log(title = "实体模型类目管理", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmModelCatSaveReqVO mdmModelCat) {
        mdmModelCat.setCreatorId(getUserId());
        mdmModelCat.setCreateBy(getNickName());
        mdmModelCat.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelCatService.createMdmModelCat(mdmModelCat));
    }

    @Operation(summary = "修改实体模型类目管理")
//    @PreAuthorize("@ss.hasPermi('mdm:model:cat:edit')")
    @Log(title = "实体模型类目管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmModelCatSaveReqVO mdmModelCat) {
        mdmModelCat.setUpdatorId(getUserId());
        mdmModelCat.setUpdateBy(getNickName());
        mdmModelCat.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelCatService.updateMdmModelCat(mdmModelCat));
    }

  /*  @Operation(summary = "删除实体模型类目管理")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:remove')")
    @Log(title = "实体模型类目管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmModelCatService.removeMdmModelCat(Arrays.asList(ids)));
    }*/

    @Operation(summary = "删除实体模型类目管理")
    @PreAuthorize("@ss.hasPermi('mdm:model:cat:remove')")
    @Log(title = "实体模型类目管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public CommonResult<Integer> remove(@PathVariable Long id) {
        return CommonResult.toAjax(mdmModelCatService.removeMdmModelCat(id));
    }


}
