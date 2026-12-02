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

package tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat;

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
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.dataCategoryCat.vo.DgDataCategoryCatSaveReqVO;
import tech.qiantong.qdata.module.dg.convert.dataCategoryCat.DgDataCategoryCatConvert;
import tech.qiantong.qdata.module.dg.dal.dataobject.dataCategoryCat.DgDataCategoryCatDO;
import tech.qiantong.qdata.module.dg.service.dataCategoryCat.IDgDataCategoryCatService;

/**
 * Data Category - Category Controller
 *
 * @author FXB
 * @date 2026-04-07
 */
@Tag(name = "Data Category - Category")
@RestController
@RequestMapping("/dg/dataCategoryCat")
@Validated
public class DgDataCategoryCatController extends BaseController {
    @Resource
    private IDgDataCategoryCatService dgDataCategoryCatService;

    @Operation(summary = "Query data category - category list")
    @GetMapping("/list")
    public CommonResult<List<DgDataCategoryCatRespVO>> list() {
        List<DgDataCategoryCatDO> dgDataCategoryCatDOList = dgDataCategoryCatService.getDgDataCategoryCatList();
        return CommonResult.success(BeanUtils.toBean(dgDataCategoryCatDOList, DgDataCategoryCatRespVO.class));
    }

    @Operation(summary = "Get data category - category details")
    @GetMapping(value = "/{id}")
    public CommonResult<DgDataCategoryCatRespVO> getInfo(@PathVariable("id") Long id) {
        DgDataCategoryCatDO dgDataCategoryCatDO = dgDataCategoryCatService.getDgDataCategoryCatById(id);
        return CommonResult.success(BeanUtils.toBean(dgDataCategoryCatDO, DgDataCategoryCatRespVO.class));
    }

    @Operation(summary = "Add data category - category")
//    @PreAuthorize("@ss.hasPermi('dg:dataCategoryCat:add')")
    @Log(title = "log.op.title.dg.data.category.cat", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DgDataCategoryCatSaveReqVO dgDataCategoryCat) {
        dgDataCategoryCat.setCreatorId(getUserId());
        dgDataCategoryCat.setCreateBy(getNickName());
        dgDataCategoryCat.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dgDataCategoryCatService.createDgDataCategoryCat(dgDataCategoryCat));
    }

    @Operation(summary = "Update data category - category")
//    @PreAuthorize("@ss.hasPermi('dg:dataCategoryCat:edit')")
    @Log(title = "log.op.title.dg.data.category.cat", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DgDataCategoryCatSaveReqVO dgDataCategoryCat) {
        dgDataCategoryCat.setUpdatorId(getUserId());
        dgDataCategoryCat.setUpdateBy(getNickName());
        dgDataCategoryCat.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dgDataCategoryCatService.updateDgDataCategoryCat(dgDataCategoryCat));
    }

    @Operation(summary = "Delete data category - category")
//    @PreAuthorize("@ss.hasPermi('dg:dataCategoryCat:remove')")
    @Log(title = "log.op.title.dg.data.category.cat", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dgDataCategoryCatService.removeDgDataCategoryCat(Arrays.asList(ids)));
    }

}
