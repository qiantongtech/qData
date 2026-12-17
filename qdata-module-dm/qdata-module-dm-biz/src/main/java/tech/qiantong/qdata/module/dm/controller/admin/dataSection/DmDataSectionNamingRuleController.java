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
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRulePageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionNamingRuleSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.dataSection.DmDataSectionNamingRuleConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.dataSection.DmDataSectionNamingRuleDO;
import tech.qiantong.qdata.module.dm.service.dataSection.IDmDataSectionNamingRuleService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 数据板块-命名规则Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "数据板块-命名规则")
@RestController
@RequestMapping("/dm/dataSection/namingRule")
@Validated
public class DmDataSectionNamingRuleController extends BaseController {
    @Resource
    private IDmDataSectionNamingRuleService dmDataSectionNamingRuleService;

    @Operation(summary = "查询数据板块-命名规则列表")
//    @PreAuthorize("@ss.hasPermi('dm:dataSection:namingrule:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmDataSectionNamingRuleRespVO>> list(DmDataSectionNamingRulePageReqVO dmDataSectionNamingRule) {
        PageResult<DmDataSectionNamingRuleDO> page = dmDataSectionNamingRuleService.getDmDataSectionNamingRulePage(dmDataSectionNamingRule);
        return CommonResult.success(BeanUtils.toBean(page, DmDataSectionNamingRuleRespVO.class));
    }

    @Operation(summary = "导出数据板块-命名规则列表")
//    @PreAuthorize("@ss.hasPermi('dm:dataSection:namingrule:export')")
    @Log(title = "数据板块-命名规则", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmDataSectionNamingRulePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmDataSectionNamingRuleDO> list = (List<DmDataSectionNamingRuleDO>) dmDataSectionNamingRuleService.getDmDataSectionNamingRulePage(exportReqVO).getRows();
        ExcelUtil<DmDataSectionNamingRuleRespVO> util = new ExcelUtil<>(DmDataSectionNamingRuleRespVO.class);
        util.exportExcel(response, DmDataSectionNamingRuleConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入数据板块-命名规则列表")
//    @PreAuthorize("@ss.hasPermi('dm:dataSection:namingrule:import')")
    @Log(title = "数据板块-命名规则", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmDataSectionNamingRuleRespVO> util = new ExcelUtil<>(DmDataSectionNamingRuleRespVO.class);
        List<DmDataSectionNamingRuleRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmDataSectionNamingRuleService.importDmDataSectionNamingRule(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据板块-命名规则详细信息")
//    @PreAuthorize("@ss.hasPermi('dm:dataSection:namingrule:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmDataSectionNamingRuleRespVO> getInfo(@PathVariable("id") Long id) {
        DmDataSectionNamingRuleDO dmDataSectionNamingRuleDO = dmDataSectionNamingRuleService.getDmDataSectionNamingRuleById(id);
        return CommonResult.success(BeanUtils.toBean(dmDataSectionNamingRuleDO, DmDataSectionNamingRuleRespVO.class));
    }

    @Operation(summary = "新增数据板块-命名规则")
//    @PreAuthorize("@ss.hasPermi('dm:dataSection:namingrule:add')")
    @Log(title = "数据板块-命名规则", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmDataSectionNamingRuleSaveReqVO dmDataSectionNamingRule) {
        dmDataSectionNamingRule.setCreatorId(getUserId());
        dmDataSectionNamingRule.setCreateBy(getNickName());
        dmDataSectionNamingRule.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmDataSectionNamingRuleService.createDmDataSectionNamingRule(dmDataSectionNamingRule));
    }

    @Operation(summary = "修改数据板块-命名规则")
//    @PreAuthorize("@ss.hasPermi('dm:dataSection:namingrule:edit')")
    @Log(title = "数据板块-命名规则", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmDataSectionNamingRuleSaveReqVO dmDataSectionNamingRule) {
        dmDataSectionNamingRule.setUpdatorId(getUserId());
        dmDataSectionNamingRule.setUpdateBy(getNickName());
        dmDataSectionNamingRule.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmDataSectionNamingRuleService.updateDmDataSectionNamingRule(dmDataSectionNamingRule));
    }

    @Operation(summary = "删除数据板块-命名规则")
//    @PreAuthorize("@ss.hasPermi('dm:dataSection:namingrule:remove')")
    @Log(title = "数据板块-命名规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmDataSectionNamingRuleService.removeDmDataSectionNamingRule(Arrays.asList(ids)));
    }

}
