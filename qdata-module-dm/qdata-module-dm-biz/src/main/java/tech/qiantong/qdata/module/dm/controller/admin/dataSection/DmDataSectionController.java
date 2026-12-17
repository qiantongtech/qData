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

package tech.qiantong.qdata.module.dm.controller.admin.dataSection;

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
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.*;
import tech.qiantong.qdata.module.dm.convert.dataSection.DmDataSectionConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionDO;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 数据板块Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "数据板块")
@RestController
@RequestMapping("/dm/dataSection")
@Validated
public class DmDataSectionController extends BaseController {
    @Resource
    private IDmDataSectionService dmDataSectionService;

    @Operation(summary = "查询数据板块列表")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmDataSectionRespVO>> list(DmDataSectionPageReqVO dmDataSection) {
        PageResult<DmDataSectionDO> page = dmDataSectionService.getDmDataSectionPage(dmDataSection);
        PageResult<DmDataSectionRespVO> result = BeanUtils.toBean(page, DmDataSectionRespVO.class);
        dmDataSectionService.fillStatistics(result.getRows());
        return CommonResult.success(result);
    }

    @Operation(summary = "查询分层命名规则")
    @PreAuthorize("@ss.hasAnyPermi('dm:dataSection:list,dm:dataSection:add,dm:dataSection:edit,dm:dataSection:query')")
    @GetMapping("/layerNamingRules")
    public CommonResult<List<DmDataSectionNamingRuleRespVO>> layerNamingRules() {
        return CommonResult.success(dmDataSectionService.getLayerNamingRules());
    }

    @Operation(summary = "导出数据板块列表")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:export')")
    @Log(title = "数据板块", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmDataSectionPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmDataSectionDO> list = (List<DmDataSectionDO>) dmDataSectionService.getDmDataSectionPage(exportReqVO).getRows();
        ExcelUtil<DmDataSectionRespVO> util = new ExcelUtil<>(DmDataSectionRespVO.class);
        util.exportExcel(response, DmDataSectionConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入数据板块列表")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:import')")
    @Log(title = "数据板块", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmDataSectionRespVO> util = new ExcelUtil<>(DmDataSectionRespVO.class);
        List<DmDataSectionRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmDataSectionService.importDmDataSection(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据板块详细信息")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmDataSectionRespVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(dmDataSectionService.getDmDataSectionDetailById(id));
    }

    @Operation(summary = "新增数据板块")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:add')")
    @Log(title = "数据板块", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmDataSectionSaveReqVO dmDataSection) {
        dmDataSection.setCreatorId(getUserId());
        dmDataSection.setCreateBy(getNickName());
        dmDataSection.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmDataSectionService.createDmDataSection(dmDataSection));
    }

    @Operation(summary = "修改数据板块")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:edit')")
    @Log(title = "数据板块", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmDataSectionSaveReqVO dmDataSection) {
        dmDataSection.setUpdatorId(getUserId());
        dmDataSection.setUpdateBy(getNickName());
        dmDataSection.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmDataSectionService.updateDmDataSection(dmDataSection));
    }

    @Operation(summary = "修改数据板块状态")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:edit')")
    @Log(title = "数据板块", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public CommonResult<Integer> updateStatus(@Valid @RequestBody DmDataSectionStatusReqVO statusReqVO) {
        statusReqVO.setUpdatorId(getUserId());
        statusReqVO.setUpdateBy(getNickName());
        statusReqVO.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmDataSectionService.updateDmDataSectionStatus(statusReqVO));
    }

    @Operation(summary = "删除数据板块")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:remove')")
    @Log(title = "数据板块", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmDataSectionService.removeDmDataSection(Arrays.asList(ids)));
    }

    @Operation(summary = "校验批量删除数据板块")
    @PreAuthorize("@ss.hasPermi('dm:dataSection:remove')")
    @GetMapping("/batchDeleteCheck/{ids}")
    public CommonResult<Map<String, Object>> checkBatchDelete(@PathVariable Long[] ids) {
        return CommonResult.success(dmDataSectionService.checkBatchDelete(Arrays.asList(ids)));
    }

}
