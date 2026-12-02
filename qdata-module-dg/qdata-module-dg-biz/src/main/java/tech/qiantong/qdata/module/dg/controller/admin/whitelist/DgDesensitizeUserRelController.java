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
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeUserRelPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeUserRelRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.whitelist.vo.DgDesensitizeUserRelSaveReqVO;
import tech.qiantong.qdata.module.dg.convert.whitelist.DgDesensitizeUserRelConvert;
import tech.qiantong.qdata.module.dg.dal.dataobject.whitelist.DgDesensitizeUserRelDO;
import tech.qiantong.qdata.module.dg.service.whitelist.IDgDesensitizeUserRelService;

/**
 * Desensitize Whitelist User Relationship Controller
 *
 * @author qdata
 * @date 2026-04-09
 */
@Tag(name = "脱敏白名单与用户关联关系")
@RestController
@RequestMapping("/dg/desensitizeUserRel")
@Validated
public class DgDesensitizeUserRelController extends BaseController {
    @Resource
    private IDgDesensitizeUserRelService dgDesensitizeUserRelService;

    @Operation(summary = "查询脱敏白名单与用户关联关系列表")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DgDesensitizeUserRelRespVO>> list(DgDesensitizeUserRelPageReqVO dgDesensitizeUserRel) {
        PageResult<DgDesensitizeUserRelDO> page = dgDesensitizeUserRelService.getDgDesensitizeUserRelPage(dgDesensitizeUserRel);
        return CommonResult.success(BeanUtils.toBean(page, DgDesensitizeUserRelRespVO.class));
    }

    @Operation(summary = "导出脱敏白名单与用户关联关系列表")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:export')")
    @Log(title = "log.op.title.dg.desensitize.user.rel", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DgDesensitizeUserRelPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DgDesensitizeUserRelDO> list = (List<DgDesensitizeUserRelDO>) dgDesensitizeUserRelService.getDgDesensitizeUserRelPage(exportReqVO).getRows();
        ExcelUtil<DgDesensitizeUserRelRespVO> util = new ExcelUtil<>(DgDesensitizeUserRelRespVO.class);
        util.exportExcel(response, DgDesensitizeUserRelConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入脱敏白名单与用户关联关系列表")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:import')")
    @Log(title = "log.op.title.dg.desensitize.user.rel", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DgDesensitizeUserRelRespVO> util = new ExcelUtil<>(DgDesensitizeUserRelRespVO.class);
        List<DgDesensitizeUserRelRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dgDesensitizeUserRelService.importDgDesensitizeUserRel(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取脱敏白名单与用户关联关系详细信息")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DgDesensitizeUserRelRespVO> getInfo(@PathVariable("id") Long id) {
        DgDesensitizeUserRelDO dgDesensitizeUserRelDO = dgDesensitizeUserRelService.getDgDesensitizeUserRelById(id);
        return CommonResult.success(BeanUtils.toBean(dgDesensitizeUserRelDO, DgDesensitizeUserRelRespVO.class));
    }

    @Operation(summary = "新增脱敏白名单与用户关联关系")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:add')")
    @Log(title = "log.op.title.dg.desensitize.user.rel", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DgDesensitizeUserRelSaveReqVO dgDesensitizeUserRel) {
        dgDesensitizeUserRel.setCreatorId(getUserId());
        dgDesensitizeUserRel.setCreateBy(getNickName());
        dgDesensitizeUserRel.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dgDesensitizeUserRelService.createDgDesensitizeUserRel(dgDesensitizeUserRel));
    }

    @Operation(summary = "修改脱敏白名单与用户关联关系")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:edit')")
    @Log(title = "log.op.title.dg.desensitize.user.rel", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DgDesensitizeUserRelSaveReqVO dgDesensitizeUserRel) {
        dgDesensitizeUserRel.setUpdatorId(getUserId());
        dgDesensitizeUserRel.setUpdateBy(getNickName());
        dgDesensitizeUserRel.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dgDesensitizeUserRelService.updateDgDesensitizeUserRel(dgDesensitizeUserRel));
    }

    @Operation(summary = "删除脱敏白名单与用户关联关系")
    @PreAuthorize("@ss.hasPermi('dg:desensitizewhitelist:remove')")
    @Log(title = "log.op.title.dg.desensitize.user.rel", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dgDesensitizeUserRelService.removeDgDesensitizeUserRel(Arrays.asList(ids)));
    }

}
