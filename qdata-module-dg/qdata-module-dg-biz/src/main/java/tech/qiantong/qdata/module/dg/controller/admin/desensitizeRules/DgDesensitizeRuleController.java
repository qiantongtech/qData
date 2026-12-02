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

package tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules;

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
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRulePageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRuleRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.desensitizeRules.vo.DgDesensitizeRuleSaveReqVO;
import tech.qiantong.qdata.module.dg.convert.desensitizeRules.DgDesensitizeRuleConvert;
import tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeRules.DgDesensitizeRuleDO;
import tech.qiantong.qdata.module.dg.service.desensitizeRules.IDgDesensitizeRuleService;

/**
 * Desensitize Rule Controller
 *
 * @author qdata
 * @date 2026-04-10
 */
@Tag(name = "Desensitize Rules")
@RestController
@RequestMapping("/dg/desensitizeRules")
@Validated
public class DgDesensitizeRuleController extends BaseController {
    @Resource
    private IDgDesensitizeRuleService dgDesensitizeRuleService;

    @Operation(summary = "Query desensitize rule list")
    @PreAuthorize("@ss.hasPermi('dg:desensitizerules:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DgDesensitizeRuleRespVO>> list(DgDesensitizeRulePageReqVO dgDesensitizeRule) {
        PageResult<DgDesensitizeRuleDO> page = dgDesensitizeRuleService.getDgDesensitizeRulePage(dgDesensitizeRule);
        return CommonResult.success(BeanUtils.toBean(page, DgDesensitizeRuleRespVO.class));
    }

    @Operation(summary = "Export desensitize rule list")
    @PreAuthorize("@ss.hasPermi('dg:desensitizerules:export')")
    @Log(title = "log.op.title.dg.desensitize.rule", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DgDesensitizeRulePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DgDesensitizeRuleDO> list = (List<DgDesensitizeRuleDO>) dgDesensitizeRuleService.getDgDesensitizeRulePage(exportReqVO).getRows();
        ExcelUtil<DgDesensitizeRuleRespVO> util = new ExcelUtil<>(DgDesensitizeRuleRespVO.class);
        util.exportExcel(response, DgDesensitizeRuleConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "Import desensitize rule list")
    @PreAuthorize("@ss.hasPermi('dg:desensitizerules:import')")
    @Log(title = "log.op.title.dg.desensitize.rule", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DgDesensitizeRuleRespVO> util = new ExcelUtil<>(DgDesensitizeRuleRespVO.class);
        List<DgDesensitizeRuleRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dgDesensitizeRuleService.importDgDesensitizeRule(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "Get desensitize rule detail")
    @PreAuthorize("@ss.hasPermi('dg:desensitizerules:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DgDesensitizeRuleRespVO> getInfo(@PathVariable("id") Long id) {
        DgDesensitizeRuleDO dgDesensitizeRuleDO = dgDesensitizeRuleService.getDgDesensitizeRuleById(id);
        return CommonResult.success(BeanUtils.toBean(dgDesensitizeRuleDO, DgDesensitizeRuleRespVO.class));
    }

    @Operation(summary = "Add desensitize rule")
    @PreAuthorize("@ss.hasPermi('dg:desensitizerules:add')")
    @Log(title = "log.op.title.dg.desensitize.rule", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DgDesensitizeRuleSaveReqVO dgDesensitizeRule) {
        dgDesensitizeRule.setCreatorId(getUserId());
        dgDesensitizeRule.setCreateBy(getNickName());
        dgDesensitizeRule.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dgDesensitizeRuleService.createDgDesensitizeRule(dgDesensitizeRule));
    }

    @Operation(summary = "Update desensitize rule")
    @PreAuthorize("@ss.hasPermi('dg:desensitizerules:edit')")
    @Log(title = "log.op.title.dg.desensitize.rule", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DgDesensitizeRuleSaveReqVO dgDesensitizeRule) {
        dgDesensitizeRule.setUpdatorId(getUserId());
        dgDesensitizeRule.setUpdateBy(getNickName());
        dgDesensitizeRule.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dgDesensitizeRuleService.updateDgDesensitizeRule(dgDesensitizeRule));
    }

    @Operation(summary = "Delete desensitize rule")
    @PreAuthorize("@ss.hasPermi('dg:desensitizerules:remove')")
    @Log(title = "log.op.title.dg.desensitize.rule", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dgDesensitizeRuleService.removeDgDesensitizeRule(Arrays.asList(ids)));
    }

}
