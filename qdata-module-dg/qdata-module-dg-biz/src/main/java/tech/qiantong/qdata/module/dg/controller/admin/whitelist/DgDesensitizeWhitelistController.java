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

package tech.qiantong.qdata.module.dg.controller.admin.whitelist;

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
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeWhitelistPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeWhitelistRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeWhitelistSaveReqVO;
import tech.qiantong.qdata.module.dg.convert.whitelist.DgDesensitizeWhitelistConvert;
import tech.qiantong.qdata.module.dg.dal.dataobject.whitelist.DgDesensitizeWhitelistDO;
import tech.qiantong.qdata.module.dg.service.whitelist.IDgDesensitizeWhitelistService;

/**
 * Desensitization Whitelist Controller
 *
 * @author qdata
 * @date 2026-04-09
 */
@Tag(name = "Desensitize Whitelist")
@RestController
@RequestMapping("/dg/desensitizeWhitelist")
@Validated
public class DgDesensitizeWhitelistController extends BaseController {
    @Resource
    private IDgDesensitizeWhitelistService dgDesensitizeWhitelistService;

    @Operation(summary = "Query desensitize whitelist list")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DgDesensitizeWhitelistRespVO>> list(DgDesensitizeWhitelistPageReqVO dgDesensitizeWhitelist) {
        PageResult<DgDesensitizeWhitelistDO> page = dgDesensitizeWhitelistService.getDgDesensitizeWhitelistPage(dgDesensitizeWhitelist);
        return CommonResult.success(BeanUtils.toBean(page, DgDesensitizeWhitelistRespVO.class));
    }

    @Operation(summary = "Export desensitize whitelist list")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:export')")
    @Log(title = "log.op.title.dg.desensitize.whitelist", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DgDesensitizeWhitelistPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DgDesensitizeWhitelistDO> list = (List<DgDesensitizeWhitelistDO>) dgDesensitizeWhitelistService.getDgDesensitizeWhitelistPage(exportReqVO).getRows();
        ExcelUtil<DgDesensitizeWhitelistRespVO> util = new ExcelUtil<>(DgDesensitizeWhitelistRespVO.class);
        util.exportExcel(response, DgDesensitizeWhitelistConvert.INSTANCE.convertToRespVOList(list), "Desensitize Whitelist");
    }

    @Operation(summary = "Import desensitize whitelist")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:import')")
    @Log(title = "log.op.title.dg.desensitize.whitelist", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DgDesensitizeWhitelistRespVO> util = new ExcelUtil<>(DgDesensitizeWhitelistRespVO.class);
        List<DgDesensitizeWhitelistRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dgDesensitizeWhitelistService.importDgDesensitizeWhitelist(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "Get desensitize whitelist detail")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DgDesensitizeWhitelistRespVO> getInfo(@PathVariable("id") Long id) {
        DgDesensitizeWhitelistDO dgDesensitizeWhitelistDO = dgDesensitizeWhitelistService.getDgDesensitizeWhitelistById(id);
        return CommonResult.success(BeanUtils.toBean(dgDesensitizeWhitelistDO, DgDesensitizeWhitelistRespVO.class));
    }

    @Operation(summary = "Create desensitize whitelist")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:add')")
    @Log(title = "log.op.title.dg.desensitize.whitelist", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DgDesensitizeWhitelistSaveReqVO dgDesensitizeWhitelist) {
        dgDesensitizeWhitelist.setCreatorId(getUserId());
        dgDesensitizeWhitelist.setCreateBy(getNickName());
        dgDesensitizeWhitelist.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dgDesensitizeWhitelistService.createDgDesensitizeWhitelist(dgDesensitizeWhitelist));
    }

    @Operation(summary = "Update desensitize whitelist")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:edit')")
    @Log(title = "log.op.title.dg.desensitize.whitelist", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DgDesensitizeWhitelistSaveReqVO dgDesensitizeWhitelist) {
        dgDesensitizeWhitelist.setUpdatorId(getUserId());
        dgDesensitizeWhitelist.setUpdateBy(getNickName());
        dgDesensitizeWhitelist.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dgDesensitizeWhitelistService.updateDgDesensitizeWhitelist(dgDesensitizeWhitelist));
    }

    @Operation(summary = "Delete desensitize whitelist")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:remove')")
    @Log(title = "log.op.title.dg.desensitize.whitelist", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dgDesensitizeWhitelistService.removeDgDesensitizeWhitelist(Arrays.asList(ids)));
    }

}
