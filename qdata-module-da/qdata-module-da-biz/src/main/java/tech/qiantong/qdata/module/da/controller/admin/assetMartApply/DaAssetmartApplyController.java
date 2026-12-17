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

package tech.qiantong.qdata.module.da.controller.admin.assetMartApply;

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
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplyRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo.DaAssetmartApplySaveReqVO;
import tech.qiantong.qdata.module.da.convert.assetMartApply.DaAssetmartApplyConvert;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMartApply.DaAssetmartApplyDO;
import tech.qiantong.qdata.module.da.service.assetMartApply.IDaAssetmartApplyService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 数据集市资产-申请Controller
 *
 * @author qdata
 * @date 2026-05-19
 */
@Tag(name = "数据集市资产-申请")
@RestController
@RequestMapping("/da/assetMartApply")
@Validated
public class DaAssetmartApplyController extends BaseController {
    @Resource
    private IDaAssetmartApplyService daAssetmartApplyService;

    @Operation(summary = "查询数据集市资产-申请列表")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DaAssetmartApplyRespVO>> list(DaAssetmartApplyPageReqVO daAssetmartApply) {
        daAssetmartApply.setApplyPersonId(getUserId());
        PageResult<DaAssetmartApplyDO> page = daAssetmartApplyService.getDaAssetmartApplyPage(daAssetmartApply);
        return CommonResult.success(BeanUtils.toBean(page, DaAssetmartApplyRespVO.class));
    }


    @Operation(summary = "查询数据集市资产-申请列表审批")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:list')")
    @GetMapping("/listManager")
    public CommonResult<PageResult<DaAssetmartApplyRespVO>> listManager(DaAssetmartApplyPageReqVO daAssetmartApply) {
        PageResult<DaAssetmartApplyDO> page = daAssetmartApplyService.getDaAssetmartApplyPage(daAssetmartApply);
        return CommonResult.success(BeanUtils.toBean(page, DaAssetmartApplyRespVO.class));
    }


    @Operation(summary = "导出数据集市资产-申请列表")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:export')")
    @Log(title = "数据集市资产-申请", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DaAssetmartApplyPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DaAssetmartApplyDO> list = (List<DaAssetmartApplyDO>) daAssetmartApplyService.getDaAssetmartApplyPage(exportReqVO).getRows();
        ExcelUtil<DaAssetmartApplyRespVO> util = new ExcelUtil<>(DaAssetmartApplyRespVO.class);
        util.exportExcel(response, DaAssetmartApplyConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入数据集市资产-申请列表")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:import')")
    @Log(title = "数据集市资产-申请", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DaAssetmartApplyRespVO> util = new ExcelUtil<>(DaAssetmartApplyRespVO.class);
        List<DaAssetmartApplyRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = daAssetmartApplyService.importDaAssetmartApply(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据集市资产-申请详细信息")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DaAssetmartApplyRespVO> getInfo(@PathVariable("id") Long id) {
        DaAssetmartApplyDO daAssetmartApplyDO = daAssetmartApplyService.getDaAssetmartApplyById(id);
        return CommonResult.success(BeanUtils.toBean(daAssetmartApplyDO, DaAssetmartApplyRespVO.class));
    }

    @Operation(summary = "新增数据集市资产-申请")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:add')")
    @Log(title = "数据集市资产-申请", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DaAssetmartApplySaveReqVO daAssetmartApply) {
        daAssetmartApply.setCreatorId(getUserId());
        daAssetmartApply.setCreateBy(getNickName());
        daAssetmartApply.setCreateTime(DateUtil.date());
        daAssetmartApply.setApplyPersonId(getUserId());
        return CommonResult.toAjax(daAssetmartApplyService.createDaAssetmartApply(daAssetmartApply));
    }

    @Operation(summary = "修改数据集市资产-申请")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:edit')")
    @Log(title = "数据集市资产-申请", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DaAssetmartApplySaveReqVO daAssetmartApply) {
        daAssetmartApply.setUpdatorId(getUserId());
        daAssetmartApply.setUpdateBy(getNickName());
        daAssetmartApply.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(daAssetmartApplyService.updateDaAssetmartApply(daAssetmartApply));
    }

    @Operation(summary = "删除数据集市资产-申请")
    @PreAuthorize("@ss.hasPermi('da:assetmartapply:remove')")
    @Log(title = "数据集市资产-申请", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(daAssetmartApplyService.removeDaAssetmartApply(Arrays.asList(ids)));
    }

}
