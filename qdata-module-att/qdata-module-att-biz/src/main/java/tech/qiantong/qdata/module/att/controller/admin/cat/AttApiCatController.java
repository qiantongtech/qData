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
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttApiCatPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttApiCatRespVO;
import tech.qiantong.qdata.module.att.controller.admin.cat.vo.AttApiCatSaveReqVO;
import tech.qiantong.qdata.module.att.convert.cat.AttApiCatConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.cat.AttApiCatDO;
import tech.qiantong.qdata.module.att.service.cat.IAttApiCatService;

/**
 * Data Service Category Management Controller
 *
 * @author qdata
 * @date 2025-03-11
 */
@Tag(name = "数据服务类目管理")
@RestController
@RequestMapping("/att/apiCat")
@Validated
public class AttApiCatController extends BaseController {
    @Resource
    private IAttApiCatService attApiCatService;

    @Operation(summary = "查询数据服务类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:apiCat:list')")
    @GetMapping("/list")
    public CommonResult<List<AttApiCatRespVO>> list(AttApiCatPageReqVO attApiCat) {
        List<AttApiCatDO> attApiCatList = attApiCatService.getAttApiCatList(attApiCat);
        return CommonResult.success(BeanUtils.toBean(attApiCatList, AttApiCatRespVO.class));
    }

    @Operation(summary = "导出数据服务类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:apiCat:export')")
    @Log(title = "log.op.title.att.api.cat", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, AttApiCatPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<AttApiCatDO> list = (List<AttApiCatDO>) attApiCatService.getAttApiCatPage(exportReqVO).getRows();
        ExcelUtil<AttApiCatRespVO> util = new ExcelUtil<>(AttApiCatRespVO.class);
        util.exportExcel(response, AttApiCatConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入数据服务类目管理列表")
    @PreAuthorize("@ss.hasPermi('att:apiCat:import')")
    @Log(title = "log.op.title.att.api.cat", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<AttApiCatRespVO> util = new ExcelUtil<>(AttApiCatRespVO.class);
        List<AttApiCatRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = attApiCatService.importAttApiCat(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据服务类目管理详细信息")
    @PreAuthorize("@ss.hasPermi('att:apiCat:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<AttApiCatRespVO> getInfo(@PathVariable("id") Long id) {
        AttApiCatDO attApiCatDO = attApiCatService.getAttApiCatById(id);
        return CommonResult.success(BeanUtils.toBean(attApiCatDO, AttApiCatRespVO.class));
    }

    @Operation(summary = "新增数据服务类目管理")
    @PreAuthorize("@ss.hasPermi('att:apiCat:add')")
    @Log(title = "log.op.title.att.api.cat", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody AttApiCatSaveReqVO attApiCat) {
        attApiCat.setCreatorId(getUserId());
        attApiCat.setCreateBy(getNickName());
        attApiCat.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(attApiCatService.createAttApiCat(attApiCat));
    }

    @Operation(summary = "修改数据服务类目管理")
    @PreAuthorize("@ss.hasPermi('att:apiCat:edit')")
    @Log(title = "log.op.title.att.api.cat", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttApiCatSaveReqVO attApiCat) {
        attApiCat.setUpdatorId(getUserId());
        attApiCat.setUpdateBy(getNickName());
        attApiCat.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(attApiCatService.updateAttApiCat(attApiCat));
    }

    @Operation(summary = "删除数据服务类目管理")
    @PreAuthorize("@ss.hasPermi('att:apiCat:remove')")
    @Log(title = "log.op.title.att.api.cat", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(attApiCatService.removeAttApiCat(Arrays.asList(ids)));
    }

}
