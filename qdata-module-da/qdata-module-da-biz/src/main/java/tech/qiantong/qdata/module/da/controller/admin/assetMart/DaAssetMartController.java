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

package tech.qiantong.qdata.module.da.controller.admin.assetMart;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson2.JSONObject;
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
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetDownLoadFile;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetMart.vo.DaAssetMartSaveReqVO;
import tech.qiantong.qdata.module.da.convert.assetMart.DaAssetMartConvert;
import tech.qiantong.qdata.module.da.dal.dataobject.assetMart.DaAssetMartDO;
import tech.qiantong.qdata.module.da.service.assetMart.IDaAssetMartService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 数据资产集市Controller
 *
 * @author qdata
 * @date 2026-05-18
 */
@Tag(name = "数据资产集市")
@RestController
@RequestMapping("/da/assetMart")
@Validated
public class DaAssetMartController extends BaseController {
    @Resource
    private IDaAssetMartService daAssetMartService;

    @Operation(summary = "查询数据资产集市列表")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DaAssetMartRespVO>> list(DaAssetMartPageReqVO daAssetMart) {
        //daAssetMart.getStatus()不为空时，带上申请人ID
        daAssetMart.setApplyPersonId(getUserId() );
        PageResult<DaAssetMartDO> page = daAssetMartService.getDaAssetMartPage(daAssetMart);
        return CommonResult.success(BeanUtils.toBean(page, DaAssetMartRespVO.class));
    }

    @Operation(summary = "导出数据资产集市列表")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:export')")
    @Log(title = "数据资产集市", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DaAssetMartPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DaAssetMartDO> list = (List<DaAssetMartDO>) daAssetMartService.getDaAssetMartPage(exportReqVO).getRows();
        ExcelUtil<DaAssetMartRespVO> util = new ExcelUtil<>(DaAssetMartRespVO.class);
        util.exportExcel(response, DaAssetMartConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入数据资产集市列表")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:import')")
    @Log(title = "数据资产集市", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DaAssetMartRespVO> util = new ExcelUtil<>(DaAssetMartRespVO.class);
        List<DaAssetMartRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = daAssetMartService.importDaAssetMart(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据资产集市详细信息")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:query')")
    @GetMapping(value = "/{id}/{applyId}")
    public CommonResult<DaAssetMartRespVO> getInfo(@PathVariable("id") Long id,@PathVariable(value = "applyId", required = false) Long applyId) {
        DaAssetMartDO daAssetMartDO = daAssetMartService.getDaAssetMartById(id, getUserId(), applyId);
        return CommonResult.success(BeanUtils.toBean(daAssetMartDO, DaAssetMartRespVO.class));
    }

    @Operation(summary = "新增数据资产集市")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:add')")
    @Log(title = "数据资产集市", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DaAssetMartSaveReqVO daAssetMart) {
        daAssetMart.setCreatorId(getUserId());
        daAssetMart.setCreateBy(getNickName());
        daAssetMart.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(daAssetMartService.createDaAssetMart(daAssetMart));
    }

    @Operation(summary = "修改数据资产集市")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:edit')")
    @Log(title = "数据资产集市", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DaAssetMartSaveReqVO daAssetMart) {
        daAssetMart.setUpdatorId(getUserId());
        daAssetMart.setUpdateBy(getNickName());
        daAssetMart.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(daAssetMartService.updateDaAssetMart(daAssetMart));
    }

    @Operation(summary = "删除数据资产集市")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:remove')")
    @Log(title = "数据资产集市", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public CommonResult<Integer> remove(@PathVariable Long id) {
        return CommonResult.toAjax(daAssetMartService.removeDaAssetMart(id));
    }

/*    @Operation(summary = "删除数据资产集市")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:remove')")
    @Log(title = "数据资产集市", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(daAssetMartService.removeDaAssetMart(Arrays.asList(ids)));
    }*/




    @Operation(summary = "资产文件下载")
    @PostMapping("/assetFileDownload")
    public void assetFileDownload(@RequestBody DaAssetDownLoadFile file, HttpServletResponse response) {
        daAssetMartService.assetFileDownload(file,getUserId(), response);
    }

    @Operation(summary = "统计数量")
    @PreAuthorize("@ss.hasPermi('da:assetMart:assetmart:list')")
    @GetMapping("/countByStatus")
    public AjaxResult countByStatus(DaAssetMartPageReqVO daAssetMart) {
        JSONObject  count = daAssetMartService.countByStatus(getUserId(),daAssetMart);
        return success(count);
    }





}
