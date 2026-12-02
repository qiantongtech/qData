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

package tech.qiantong.qdata.module.att.controller.admin.cat;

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
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDataElemCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDataElemCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttDataElemCatSaveReqVO;
import tech.qiantong.qdata.module.att.convert.cat.AttDataElemCatConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttDataElemCatDO;
import tech.qiantong.qdata.module.att.service.cat.IAttDataElemCatService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * Data Element Category Management Controller
 *
 * @author qdata
 * @date 2025-01-20
 */
@Tag(name = "数据元类目管理")
@RestController
@RequestMapping("/att/dataElemCat")
@Validated
public class AttDataElemCatController extends BaseController {
    @Resource
    private IAttDataElemCatService attDataElemCatService;

    @Operation(summary = "查询数据元类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:dataElemCat:list')")
    @GetMapping("/list")
    public CommonResult<List<AttDataElemCatRespVO>> list(AttDataElemCatPageReqVO attDataElemCat) {
        List<AttDataElemCatDO> attDataElemCatList = attDataElemCatService.getAttDataElemCatList(attDataElemCat);
        return CommonResult.success(BeanUtils.toBean(attDataElemCatList, AttDataElemCatRespVO.class));
    }

    @Operation(summary = "导出数据元类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:dataElemCat:export')")
    @Log(title = "log.op.title.att.data.elem.cat", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AttDataElemCatPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AttDataElemCatDO> list = (List<AttDataElemCatDO>) attDataElemCatService.getAttDataElemCatPage(exportReqVO).getRows();
        ExcelUtil<AttDataElemCatRespVO> util = new ExcelUtil<>(AttDataElemCatRespVO.class);
        util.exportExcel(response, AttDataElemCatConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入数据元类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:dataElemCat:import')")
    @Log(title = "log.op.title.att.data.elem.cat", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<AttDataElemCatRespVO> util = new ExcelUtil<>(AttDataElemCatRespVO.class);
        List<AttDataElemCatRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = attDataElemCatService.importAttDataElemCat(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据元类目管理详细信息")
    @PreAuthorize("@ss.hasPermi('att:dataElemCat:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<AttDataElemCatRespVO> getInfo(@PathVariable("id") Long id) {
        AttDataElemCatDO attDataElemCatDO = attDataElemCatService.getAttDataElemCatById(id);
        return CommonResult.success(BeanUtils.toBean(attDataElemCatDO, AttDataElemCatRespVO.class));
    }

    @Operation(summary = "新增数据元类目管理")
    @PreAuthorize("@ss.hasPermi('att:dataElemCat:add')")
    @Log(title = "log.op.title.att.data.elem.cat", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody AttDataElemCatSaveReqVO attDataElemCat) {
        attDataElemCat.setCreatorId(getUserId());
        attDataElemCat.setCreateBy(getNickName());
        attDataElemCat.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(attDataElemCatService.createAttDataElemCat(attDataElemCat));
    }

    @Operation(summary = "修改数据元类目管理")
    @PreAuthorize("@ss.hasPermi('att:dataElemCat:edit')")
    @Log(title = "log.op.title.att.data.elem.cat", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttDataElemCatSaveReqVO attDataElemCat) {
        attDataElemCat.setUpdatorId(getUserId());
        attDataElemCat.setUpdateBy(getNickName());
        attDataElemCat.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(attDataElemCatService.updateAttDataElemCat(attDataElemCat));
    }

    @Operation(summary = "删除数据元类目管理")
    @PreAuthorize("@ss.hasPermi('att:dataElemCat:remove')")
    @Log(title = "log.op.title.att.data.elem.cat", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(attDataElemCatService.removeAttDataElemCat(Arrays.asList(ids)));
    }

}
