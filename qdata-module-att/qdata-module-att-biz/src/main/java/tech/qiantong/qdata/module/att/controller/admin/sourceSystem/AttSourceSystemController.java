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

package tech.qiantong.qdata.module.att.controller.admin.sourceSystem;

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
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemRespVO;
import tech.qiantong.qdata.module.att.controller.admin.sourceSystem.vo.AttSourceSystemSaveReqVO;
import tech.qiantong.qdata.module.att.convert.sourceSystem.AttSourceSystemConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.sourceSystem.AttSourceSystemDO;
import tech.qiantong.qdata.module.att.service.sourceSystem.IAttSourceSystemService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * Source System Controller
 *
 * @author qdata
 * @date 2026-04-03
 */
@Tag(name = "来源系统")
@RestController
@RequestMapping("/att/sourceSystem")
@Validated
public class AttSourceSystemController extends BaseController {
    @Resource
    private IAttSourceSystemService attSourceSystemService;

    @Operation(summary = "查询来源系统列表")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<AttSourceSystemRespVO>> list(AttSourceSystemPageReqVO attSourceSystem) {
        PageResult<AttSourceSystemDO> page = attSourceSystemService.getAttSourceSystemPage(attSourceSystem);
        return CommonResult.success(BeanUtils.toBean(page, AttSourceSystemRespVO.class));
    }

    @Operation(summary = "查询来源系统列表")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:list')")
    @GetMapping("/listValid")
    public CommonResult<List<AttSourceSystemRespVO>> list() {
        List<AttSourceSystemDO> attSourceSystemList = attSourceSystemService.getAttSourceSystemListByValidFlag(true);
        return CommonResult.success(BeanUtils.toBean(attSourceSystemList, AttSourceSystemRespVO.class));
    }

    @Operation(summary = "导出来源系统列表")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:export')")
    @Log(title = "log.op.title.att.source.system", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AttSourceSystemPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AttSourceSystemDO> list = (List<AttSourceSystemDO>) attSourceSystemService.getAttSourceSystemPage(exportReqVO).getRows();
        ExcelUtil<AttSourceSystemRespVO> util = new ExcelUtil<>(AttSourceSystemRespVO.class);
        util.exportExcel(response, AttSourceSystemConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入来源系统列表")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:import')")
    @Log(title = "log.op.title.att.source.system", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<AttSourceSystemRespVO> util = new ExcelUtil<>(AttSourceSystemRespVO.class);
        List<AttSourceSystemRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = attSourceSystemService.importAttSourceSystem(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取来源系统详细信息")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<AttSourceSystemRespVO> getInfo(@PathVariable("id") Long id) {
        AttSourceSystemDO attSourceSystemDO = attSourceSystemService.getAttSourceSystemById(id);
        return CommonResult.success(BeanUtils.toBean(attSourceSystemDO, AttSourceSystemRespVO.class));
    }

    @Operation(summary = "新增来源系统")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:add')")
    @Log(title = "log.op.title.att.source.system", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody AttSourceSystemSaveReqVO attSourceSystem) {
        attSourceSystem.setCreatorId(getUserId());
        attSourceSystem.setCreateBy(getNickName());
        attSourceSystem.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(attSourceSystemService.createAttSourceSystem(attSourceSystem));
    }

    @Operation(summary = "修改来源系统")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:edit')")
    @Log(title = "log.op.title.att.source.system", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttSourceSystemSaveReqVO attSourceSystem) {
        attSourceSystem.setUpdatorId(getUserId());
        attSourceSystem.setUpdateBy(getNickName());
        attSourceSystem.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(attSourceSystemService.updateAttSourceSystem(attSourceSystem));
    }

    @Operation(summary = "删除来源系统")
    @PreAuthorize("@ss.hasPermi('att:sourcesystem:remove')")
    @Log(title = "log.op.title.att.source.system", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(attSourceSystemService.removeAttSourceSystem(Arrays.asList(ids)));
    }

}
