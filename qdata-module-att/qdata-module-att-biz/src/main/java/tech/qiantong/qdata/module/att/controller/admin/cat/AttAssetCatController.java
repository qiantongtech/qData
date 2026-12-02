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

package tech.qiantong.qdata.module.att.controller.admin.cat;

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
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttAssetCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttAssetCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttAssetCatSaveReqVO;
import tech.qiantong.qdata.module.att.convert.cat.AttAssetCatConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttAssetCatDO;
import tech.qiantong.qdata.module.att.service.cat.IAttAssetCatService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * Data Asset Category Management Controller
 *
 * @author qdata
 * @date 2025-01-20
 */
@Tag(name = "数据资产类目管理")
@RestController
@RequestMapping("/att/assetCat")
@Validated
public class AttAssetCatController extends BaseController {
    @Resource
    private IAttAssetCatService attAssetCatService;

    @Operation(summary = "查询数据资产类目管理列表")
    @GetMapping("/list")
    public CommonResult<List<AttAssetCatRespVO>> list(AttAssetCatPageReqVO attAssetCat) {
        List<AttAssetCatDO> attAssetCatList = attAssetCatService.getAttAssetCatList(attAssetCat);
        return CommonResult.success(BeanUtils.toBean(attAssetCatList, AttAssetCatRespVO.class));
    }

    @Operation(summary = "导出数据资产类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:assetCat:export')")
    @Log(title = "log.op.title.att.asset.cat", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AttAssetCatPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AttAssetCatDO> list = (List<AttAssetCatDO>) attAssetCatService.getAttAssetCatPage(exportReqVO).getRows();
        ExcelUtil<AttAssetCatRespVO> util = new ExcelUtil<>(AttAssetCatRespVO.class);
        util.exportExcel(response, AttAssetCatConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入数据资产类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:assetCat:import')")
    @Log(title = "log.op.title.att.asset.cat", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<AttAssetCatRespVO> util = new ExcelUtil<>(AttAssetCatRespVO.class);
        List<AttAssetCatRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = attAssetCatService.importAttAssetCat(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据资产类目管理详细信息")
    @PreAuthorize("@ss.hasPermi('att:assetCat:query')")
    @GetMapping(value = "/{ID}")
    public CommonResult<AttAssetCatRespVO> getInfo(@PathVariable("ID") Long ID) {
        AttAssetCatDO attAssetCatDO = attAssetCatService.getAttAssetCatById(ID);
        return CommonResult.success(BeanUtils.toBean(attAssetCatDO, AttAssetCatRespVO.class));
    }

    @Operation(summary = "新增数据资产类目管理")
    @PreAuthorize("@ss.hasPermi('att:assetCat:add')")
    @Log(title = "log.op.title.att.asset.cat", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody AttAssetCatSaveReqVO attAssetCat) {
        attAssetCat.setCreatorId(getUserId());
        attAssetCat.setCreateBy(getNickName());
        attAssetCat.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(attAssetCatService.createAttAssetCat(attAssetCat));
    }

    @Operation(summary = "修改数据资产类目管理")
    @PreAuthorize("@ss.hasPermi('att:assetCat:edit')")
    @Log(title = "log.op.title.att.asset.cat", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttAssetCatSaveReqVO attAssetCat) {
        attAssetCat.setUpdatorId(getUserId());
        attAssetCat.setUpdateBy(getNickName());
        attAssetCat.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(attAssetCatService.updateAttAssetCat(attAssetCat));
    }

    @Operation(summary = "删除数据资产类目管理")
    @PreAuthorize("@ss.hasPermi('att:assetCat:remove')")
    @Log(title = "log.op.title.att.asset.cat", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(attAssetCatService.removeAttAssetCat(Arrays.asList(ids)));
    }


}
