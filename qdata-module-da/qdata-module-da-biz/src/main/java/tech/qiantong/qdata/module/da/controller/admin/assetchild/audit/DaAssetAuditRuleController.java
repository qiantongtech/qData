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

package tech.qiantong.qdata.module.da.controller.admin.assetchild.audit;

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
import tech.qiantong.qdata.module.da.controller.admin.assetchild.audit.vo.DaAssetAuditRulePageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.audit.vo.DaAssetAuditRuleRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.audit.vo.DaAssetAuditRuleSaveReqVO;
import tech.qiantong.qdata.module.da.convert.assetchild.audit.DaAssetAuditRuleConvert;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.audit.DaAssetAuditRuleDO;
import tech.qiantong.qdata.module.da.service.assetchild.audit.IDaAssetAuditRuleService;

/**
 * Data Asset Quality Result Record Controller
 *
 * @author qdata
 * @date 2025-05-09
 */
@Tag(name = "数据资产质量结果记录")
@RestController
@RequestMapping("/da/assetAuditRule")
@Validated
public class DaAssetAuditRuleController extends BaseController {
    @Resource
    private IDaAssetAuditRuleService daAssetAuditRuleService;

    @Operation(summary = "查询数据资产质量结果记录列表")
    @PreAuthorize("@ss.hasPermi('da:assetAuditRule:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DaAssetAuditRuleRespVO>> list(DaAssetAuditRulePageReqVO daAssetAuditRule) {
        PageResult<DaAssetAuditRuleDO> page = daAssetAuditRuleService.getDaAssetAuditRulePage(daAssetAuditRule);
        return CommonResult.success(BeanUtils.toBean(page, DaAssetAuditRuleRespVO.class));
    }

    @Operation(summary = "导出数据资产质量结果记录列表")
    @PreAuthorize("@ss.hasPermi('da:assetAuditRule:export')")
    @Log(title = "log.op.title.da.asset.audit.rule", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DaAssetAuditRulePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DaAssetAuditRuleDO> list = (List<DaAssetAuditRuleDO>) daAssetAuditRuleService.getDaAssetAuditRulePage(exportReqVO).getRows();
        ExcelUtil<DaAssetAuditRuleRespVO> util = new ExcelUtil<>(DaAssetAuditRuleRespVO.class);
        util.exportExcel(response, DaAssetAuditRuleConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入数据资产质量结果记录列表")
    @PreAuthorize("@ss.hasPermi('da:assetAuditRule:import')")
    @Log(title = "log.op.title.da.asset.audit.rule", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DaAssetAuditRuleRespVO> util = new ExcelUtil<>(DaAssetAuditRuleRespVO.class);
        List<DaAssetAuditRuleRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = daAssetAuditRuleService.importDaAssetAuditRule(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据资产质量结果记录详细信息")
    @PreAuthorize("@ss.hasPermi('da:assetAuditRule:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DaAssetAuditRuleRespVO> getInfo(@PathVariable("id") Long id) {
        DaAssetAuditRuleDO daAssetAuditRuleDO = daAssetAuditRuleService.getDaAssetAuditRuleById(id);
        return CommonResult.success(BeanUtils.toBean(daAssetAuditRuleDO, DaAssetAuditRuleRespVO.class));
    }

    @Operation(summary = "新增数据资产质量结果记录")
    @PreAuthorize("@ss.hasPermi('da:assetAuditRule:add')")
    @Log(title = "log.op.title.da.asset.audit.rule", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DaAssetAuditRuleSaveReqVO daAssetAuditRule) {
        daAssetAuditRule.setCreatorId(getUserId());
        daAssetAuditRule.setCreateBy(getNickName());
        daAssetAuditRule.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(daAssetAuditRuleService.createDaAssetAuditRule(daAssetAuditRule));
    }

    @Operation(summary = "修改数据资产质量结果记录")
    @PreAuthorize("@ss.hasPermi('da:assetAuditRule:edit')")
    @Log(title = "log.op.title.da.asset.audit.rule", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DaAssetAuditRuleSaveReqVO daAssetAuditRule) {
        daAssetAuditRule.setUpdatorId(getUserId());
        daAssetAuditRule.setUpdateBy(getNickName());
        daAssetAuditRule.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(daAssetAuditRuleService.updateDaAssetAuditRule(daAssetAuditRule));
    }

    @Operation(summary = "删除数据资产质量结果记录")
    @PreAuthorize("@ss.hasPermi('da:assetAuditRule:remove')")
    @Log(title = "log.op.title.da.asset.audit.rule", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(daAssetAuditRuleService.removeDaAssetAuditRule(Arrays.asList(ids)));
    }

}
