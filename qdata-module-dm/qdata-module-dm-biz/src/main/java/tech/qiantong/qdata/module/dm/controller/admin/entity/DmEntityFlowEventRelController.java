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

package tech.qiantong.qdata.module.dm.controller.admin.entity;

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
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityFlowEventRelSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.entity.DmEntityFlowEventRelConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityFlowEventRelDO;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityFlowEventRelService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 实体-流程事件关联关系Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "实体-流程事件关联关系")
@RestController
@RequestMapping("/dm/entity/flowEventRel")
@Validated
public class DmEntityFlowEventRelController extends BaseController {
    @Resource
    private IDmEntityFlowEventRelService dmEntityFlowEventRelService;

    @Operation(summary = "查询实体-流程事件关联关系列表")
//    @PreAuthorize("@ss.hasPermi('dm:entity:flowEventRel:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmEntityFlowEventRelRespVO>> list(DmEntityFlowEventRelPageReqVO dmEntityFlowEventRel) {
        PageResult<DmEntityFlowEventRelDO> page = dmEntityFlowEventRelService.getDmEntityFlowEventRelPage(dmEntityFlowEventRel);
        return CommonResult.success(BeanUtils.toBean(page, DmEntityFlowEventRelRespVO.class));
    }

    @Operation(summary = "导出实体-流程事件关联关系列表")
//    @PreAuthorize("@ss.hasPermi('dm:entity:flowEventRel:export')")
    @Log(title = "实体-流程事件关联关系", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmEntityFlowEventRelPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmEntityFlowEventRelDO> list = (List<DmEntityFlowEventRelDO>) dmEntityFlowEventRelService.getDmEntityFlowEventRelPage(exportReqVO).getRows();
        ExcelUtil<DmEntityFlowEventRelRespVO> util = new ExcelUtil<>(DmEntityFlowEventRelRespVO.class);
        util.exportExcel(response, DmEntityFlowEventRelConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入实体-流程事件关联关系列表")
//    @PreAuthorize("@ss.hasPermi('dm:entity:flowEventRel:import')")
    @Log(title = "实体-流程事件关联关系", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmEntityFlowEventRelRespVO> util = new ExcelUtil<>(DmEntityFlowEventRelRespVO.class);
        List<DmEntityFlowEventRelRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmEntityFlowEventRelService.importDmEntityFlowEventRel(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取实体-流程事件关联关系详细信息")
//    @PreAuthorize("@ss.hasPermi('dm:entity:flowEventRel:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmEntityFlowEventRelRespVO> getInfo(@PathVariable("id") Long id) {
        DmEntityFlowEventRelDO dmEntityFlowEventRelDO = dmEntityFlowEventRelService.getDmEntityFlowEventRelById(id);
        return CommonResult.success(BeanUtils.toBean(dmEntityFlowEventRelDO, DmEntityFlowEventRelRespVO.class));
    }

    @Operation(summary = "新增实体-流程事件关联关系")
//    @PreAuthorize("@ss.hasPermi('dm:entity:flowEventRel:add')")
    @Log(title = "实体-流程事件关联关系", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmEntityFlowEventRelSaveReqVO dmEntityFlowEventRel) {
        dmEntityFlowEventRel.setCreatorId(getUserId());
        dmEntityFlowEventRel.setCreateBy(getNickName());
        dmEntityFlowEventRel.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmEntityFlowEventRelService.createDmEntityFlowEventRel(dmEntityFlowEventRel));
    }

    @Operation(summary = "修改实体-流程事件关联关系")
//    @PreAuthorize("@ss.hasPermi('dm:entity:flowEventRel:edit')")
    @Log(title = "实体-流程事件关联关系", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmEntityFlowEventRelSaveReqVO dmEntityFlowEventRel) {
        dmEntityFlowEventRel.setUpdatorId(getUserId());
        dmEntityFlowEventRel.setUpdateBy(getNickName());
        dmEntityFlowEventRel.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmEntityFlowEventRelService.updateDmEntityFlowEventRel(dmEntityFlowEventRel));
    }

    @Operation(summary = "删除实体-流程事件关联关系")
//    @PreAuthorize("@ss.hasPermi('dm:entity:flowEventRel:remove')")
    @Log(title = "实体-流程事件关联关系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmEntityFlowEventRelService.removeDmEntityFlowEventRel(Arrays.asList(ids)));
    }

}
