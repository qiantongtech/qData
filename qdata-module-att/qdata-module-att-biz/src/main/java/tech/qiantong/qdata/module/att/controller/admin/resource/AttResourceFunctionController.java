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

package tech.qiantong.qdata.module.att.controller.admin.resource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceFunctionSaveReqVO;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceFunctionConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceFunctionDO;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceFunctionService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;

@Tag(name = "UDF 函数")
@RestController
@RequestMapping("/att/resourceFunction")
@Validated
public class AttResourceFunctionController extends BaseController {

    @Resource
    private IAttResourceFunctionService resourceService;

    @Operation(summary = "查询UDF 函数分页")
    @PreAuthorize("@ss.hasPermi('att:resourceFunction:list')")
    @GetMapping({"/page", "/list"})
    public CommonResult<PageResult<AttResourceFunctionRespVO>> list(@Valid AttResourceFunctionPageReqVO reqVO) {
        PageResult<AttResourceFunctionDO> page = resourceService.getAttResourceFunctionPage(reqVO);
        return CommonResult.success(new PageResult<>(
                AttResourceFunctionConvert.INSTANCE.convertToRespVOList(page.getRows()), page.getTotal()));
    }

    @Operation(summary = "查询UDF 函数详情")
    @PreAuthorize("@ss.hasPermi('att:resourceFunction:query')")
    @GetMapping("/{id}")
    public CommonResult<AttResourceFunctionRespVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(AttResourceFunctionConvert.INSTANCE.convertToRespVO(resourceService.getAttResourceFunctionById(id)));
    }

    @Operation(summary = "新增UDF 函数")
    @PreAuthorize("@ss.hasPermi('att:resourceFunction:add')")
    @Log(title = "UDF 函数", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody AttResourceFunctionSaveReqVO reqVO) {
        return CommonResult.success(resourceService.createAttResourceFunction(reqVO));
    }

    @Operation(summary = "修改UDF 函数")
    @PreAuthorize("@ss.hasPermi('att:resourceFunction:edit')")
    @Log(title = "UDF 函数", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttResourceFunctionSaveReqVO reqVO) {
        return CommonResult.toAjax(resourceService.updateAttResourceFunction(reqVO));
    }

    @Operation(summary = "删除UDF 函数")
    @PreAuthorize("@ss.hasPermi('att:resourceFunction:remove')")
    @Log(title = "UDF 函数", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable("ids") Long[] ids) {
        return CommonResult.toAjax(resourceService.removeAttResourceFunction(Arrays.asList(ids)));
    }
}
