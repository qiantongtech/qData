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

package tech.qiantong.qdata.module.dm.controller.admin.model;

import cn.hutool.core.date.DateUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelMaterializedDO;
import tech.qiantong.qdata.module.dm.service.model.IDmModelMaterializedService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;

/**
 * 物化模型记录Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "物化模型记录")
@RestController
@RequestMapping("/dm/modelMaterialized")
@Validated
public class DmModelMaterializedController extends BaseController {
    @Resource
    private IDmModelMaterializedService dmModelMaterializedService;

    @Operation(summary = "查询物化模型记录列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmModelMaterializedRespVO>> list(DmModelMaterializedPageReqVO dmModelMaterialized) {
        PageResult<DmModelMaterializedDO> page = dmModelMaterializedService.getDmModelMaterializedPage(dmModelMaterialized);
        return CommonResult.success(BeanUtils.toBean(page, DmModelMaterializedRespVO.class));
    }

    @Operation(summary = "获取物化模型记录详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<DmModelMaterializedRespVO> getInfo(@PathVariable("id") Long id) {
        DmModelMaterializedDO dmModelMaterializedDO = dmModelMaterializedService.getDmModelMaterializedById(id);
        return CommonResult.success(BeanUtils.toBean(dmModelMaterializedDO, DmModelMaterializedRespVO.class));
    }

    @Operation(summary = "新增物化模型记录")
    @Log(title = "物化模型记录", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmModelMaterializedSaveReqVO dmModelMaterialized) {
        dmModelMaterialized.setCreatorId(getUserId());
        dmModelMaterialized.setCreateBy(getNickName());
        dmModelMaterialized.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelMaterializedService.createDmModelMaterialized(dmModelMaterialized));
    }

    @Operation(summary = "新增物化模型记录")
    @Log(title = "物化模型记录", businessType = BusinessType.INSERT)
    @PostMapping("/createMaterializedTable")
    public CommonResult<Long> createMaterializedTable(@Valid @RequestBody DmMaterializedMethodReqVO dmModelMaterialized) {
        dmModelMaterialized.setCreatorId(getUserId());
        dmModelMaterialized.setCreateBy(getNickName());
        dmModelMaterialized.setCreateTime(DateUtil.date());
        return CommonResult.success(dmModelMaterializedService.createMaterializedTable(dmModelMaterialized));
    }

    @Operation(summary = "批量发布模型并返回逐项结果")
    @Log(title = "批量发布模型", businessType = BusinessType.INSERT)
    @PostMapping("/batchPublish")
    public CommonResult<DmBatchPublishRespVO> batchPublish(@Valid @RequestBody DmMaterializedMethodReqVO request) {
        request.setCreatorId(getUserId());
        request.setCreateBy(getNickName());
        request.setCreateTime(DateUtil.date());
        return CommonResult.success(dmModelMaterializedService.batchPublish(request));
    }

    @Operation(summary = "修改物化模型记录")
    @Log(title = "物化模型记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmModelMaterializedSaveReqVO dmModelMaterialized) {
        dmModelMaterialized.setUpdatorId(getUserId());
        dmModelMaterialized.setUpdateBy(getNickName());
        dmModelMaterialized.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelMaterializedService.updateDmModelMaterialized(dmModelMaterialized));
    }

    @Operation(summary = "删除物化模型记录")
    @Log(title = "物化模型记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmModelMaterializedService.removeDmModelMaterialized(Arrays.asList(ids)));
    }
}
