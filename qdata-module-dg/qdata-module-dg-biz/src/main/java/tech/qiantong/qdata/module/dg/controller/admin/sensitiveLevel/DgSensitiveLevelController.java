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

package tech.qiantong.qdata.module.dg.controller.admin.sensitiveLevel;

import cn.hutool.core.date.DateUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.MessageUtils;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dg.controller.admin.sensitiveLevel.vo.DgSensitiveLevelPageReqVO;
import tech.qiantong.qdata.module.dg.controller.admin.sensitiveLevel.vo.DgSensitiveLevelRespVO;
import tech.qiantong.qdata.module.dg.controller.admin.sensitiveLevel.vo.DgSensitiveLevelSaveReqVO;
import tech.qiantong.qdata.module.dg.dal.dataobject.sensitiveLevel.DgSensitiveLevelDO;
import tech.qiantong.qdata.module.dg.service.sensitiveLevel.IDgSensitiveLevelService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;

/**
 * Sensitive Level Controller
 *
 * @author Chaos
 * @date 2025-01-21
 */
@Tag(name = "敏感等级")
@RestController
@RequestMapping("/dg/sensitiveLevel")
@Validated
public class DgSensitiveLevelController extends BaseController {
    @Resource
    private IDgSensitiveLevelService service;

    @Operation(summary = "查询敏感等级列表")
    @PreAuthorize("@ss.hasPermi('dg:sensitiveLevel:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DgSensitiveLevelRespVO>> list(DgSensitiveLevelPageReqVO dgSensitiveLevel) {
        PageResult<DgSensitiveLevelDO> page = service.getDgSensitiveLevelPage(dgSensitiveLevel);
        return CommonResult.success(BeanUtils.toBean(page, DgSensitiveLevelRespVO.class));
    }

    @Operation(summary = "获取敏感等级详细信息")
    @PreAuthorize("@ss.hasPermi('dg:sensitiveLevel:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DgSensitiveLevelRespVO> getInfo(@PathVariable("id") Long id) {
        DgSensitiveLevelDO dgSensitiveLevelDO = service.getDgSensitiveLevelById(id);
        return CommonResult.success(BeanUtils.toBean(dgSensitiveLevelDO, DgSensitiveLevelRespVO.class));
    }

    @Operation(summary = "新增敏感等级")
    @PreAuthorize("@ss.hasPermi('dg:sensitiveLevel:add')")
    @Log(title = "log.op.title.dg.sensitive.level", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DgSensitiveLevelSaveReqVO dgSensitiveLevel) {
        dgSensitiveLevel.setCreatorId(getUserId());
        dgSensitiveLevel.setCreateBy(getNickName());
        dgSensitiveLevel.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(service.createDgSensitiveLevel(dgSensitiveLevel));
    }

    @Operation(summary = "修改敏感等级")
    @PreAuthorize("@ss.hasPermi('dg:sensitiveLevel:edit')")
    @Log(title = "log.op.title.dg.sensitive.level", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DgSensitiveLevelSaveReqVO dgSensitiveLevel) {
        dgSensitiveLevel.setUpdatorId(getUserId());
        dgSensitiveLevel.setUpdateBy(getNickName());
        dgSensitiveLevel.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(service.updateDgSensitiveLevel(dgSensitiveLevel));
    }

    @Operation(summary = "修改敏感等级状态")
    @PreAuthorize("@ss.hasPermi('dg:sensitiveLevel:edit')")
    @Log(title = "log.op.title.dg.sensitive.level", businessType = BusinessType.UPDATE)
    @PostMapping("/updateStatus/{id}/{status}")
    public AjaxResult updateStatus(@PathVariable Long id, @PathVariable Long status) {
        if (!service.updateStatus(id, status)) {
            return AjaxResult.error(MessageUtils.messageWithFallback(
                    "dg.error.sensitive.level.in.use", "The sensitivity level is in use and cannot be disabled"));
        }
        return AjaxResult.success(MessageUtils.messageWithFallback(
                "common.update.success", "Update successful"));
    }

    @Operation(summary = "删除敏感等级")
    @PreAuthorize("@ss.hasPermi('dg:sensitiveLevel:remove')")
    @Log(title = "log.op.title.dg.sensitive.level", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(service.removeDgSensitiveLevel(Arrays.asList(ids)));
    }

}
