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

package tech.qiantong.qdata.module.mdm.controller.admin.push;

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
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushColumnMappingSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.push.MdmPushColumnMappingConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushColumnMappingDO;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushColumnMappingService;

/**
 * 主数据推送字段映射明细Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Tag(name = "主数据推送字段映射明细")
@RestController
@RequestMapping("/mdm/pushColumnMapping")
@Validated
public class MdmPushColumnMappingController extends BaseController {
    @Resource
    private IMdmPushColumnMappingService mdmPushColumnMappingService;

    @Operation(summary = "查询主数据推送字段映射明细列表")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmPushColumnMappingRespVO>> list(MdmPushColumnMappingPageReqVO mdmPushColumnMapping) {
        PageResult<MdmPushColumnMappingDO> page = mdmPushColumnMappingService.getMdmPushColumnMappingPage(mdmPushColumnMapping);
        return CommonResult.success(BeanUtils.toBean(page, MdmPushColumnMappingRespVO.class));
    }

    @Operation(summary = "导出主数据推送字段映射明细列表")
    @Log(title = "主数据推送字段映射明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdmPushColumnMappingPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MdmPushColumnMappingDO> list = (List<MdmPushColumnMappingDO>) mdmPushColumnMappingService.getMdmPushColumnMappingPage(exportReqVO)
                .getRows();
        ExcelUtil<MdmPushColumnMappingRespVO> util = new ExcelUtil<>(MdmPushColumnMappingRespVO.class);
        util.exportExcel(response, MdmPushColumnMappingConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入主数据推送字段映射明细列表")
    @Log(title = "主数据推送字段映射明细", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<MdmPushColumnMappingRespVO> util = new ExcelUtil<>(MdmPushColumnMappingRespVO.class);
        List<MdmPushColumnMappingRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = mdmPushColumnMappingService.importMdmPushColumnMapping(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取主数据推送字段映射明细详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<MdmPushColumnMappingRespVO> getInfo(@PathVariable("id") Long id) {
        MdmPushColumnMappingDO mdmPushColumnMappingDO = mdmPushColumnMappingService.getMdmPushColumnMappingById(id);
        return CommonResult.success(BeanUtils.toBean(mdmPushColumnMappingDO, MdmPushColumnMappingRespVO.class));
    }

    @Operation(summary = "新增主数据推送字段映射明细")
    @PreAuthorize("@ss.hasPermi('mdm:push:add')")
    @Log(title = "主数据推送字段映射明细", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmPushColumnMappingSaveReqVO mdmPushColumnMapping) {
        mdmPushColumnMapping.setCreatorId(getUserId());
        mdmPushColumnMapping.setCreateBy(getNickName());
        mdmPushColumnMapping.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushColumnMappingService.createMdmPushColumnMapping(mdmPushColumnMapping));
    }

    @Operation(summary = "修改主数据推送字段映射明细")
    @PreAuthorize("@ss.hasPermi('mdm:push:edit')")
    @Log(title = "主数据推送字段映射明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmPushColumnMappingSaveReqVO mdmPushColumnMapping) {
        mdmPushColumnMapping.setUpdatorId(getUserId());
        mdmPushColumnMapping.setUpdateBy(getNickName());
        mdmPushColumnMapping.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushColumnMappingService.updateMdmPushColumnMapping(mdmPushColumnMapping));
    }

    @Operation(summary = "删除主数据推送字段映射明细")
    @Log(title = "主数据推送字段映射明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmPushColumnMappingService.removeMdmPushColumnMapping(Arrays.asList(ids)));
    }

}
