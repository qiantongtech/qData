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

package tech.qiantong.qdata.module.att.controller.admin.schedulerTemp;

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
import tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo.AttSchedulerTempPageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo.AttSchedulerTempRespVO;
import tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo.AttSchedulerTempSaveReqVO;
import tech.qiantong.qdata.module.att.dal.dataobject.schedulerTemp.AttSchedulerTempDO;
import tech.qiantong.qdata.module.att.service.schedulerTemp.IAttSchedulerTempService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;

/**
 * Scheduler Temp Controller
 *
 * @author qdata
 * @date 2026-12-18
 */
@Tag(name = "调度管理")
@RestController
@RequestMapping("/att/schedulerTemp")
@Validated
public class AttSchedulerTempController extends BaseController {
    @Resource
    private IAttSchedulerTempService attSchedulerTempService;

    @Operation(summary = "查询调度管理列表")
    @GetMapping("/list")
    public CommonResult<PageResult<AttSchedulerTempRespVO>> list(AttSchedulerTempPageReqVO attSchedulerTemp) {
        PageResult<AttSchedulerTempDO> page = attSchedulerTempService.getAttSchedulerTempPage(attSchedulerTemp);
        return CommonResult.success(BeanUtils.toBean(page, AttSchedulerTempRespVO.class));
    }

    @Operation(summary = "获取调度管理详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<AttSchedulerTempRespVO> getInfo(@PathVariable("id") Long id) {
        AttSchedulerTempDO attSchedulerTemp = attSchedulerTempService.getById(id);
        return CommonResult.success(BeanUtils.toBean(attSchedulerTemp, AttSchedulerTempRespVO.class));
    }

    @Operation(summary = "新增调度管理")
    @Log(title = "调度管理", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody AttSchedulerTempSaveReqVO attSchedulerTemp) {
        attSchedulerTemp.setCreatorId(getUserId());
        attSchedulerTemp.setCreateBy(getNickName());
        attSchedulerTemp.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(attSchedulerTempService.createAttSchedulerTemp(attSchedulerTemp));
    }

    @Operation(summary = "修改调度管理")
    @Log(title = "调度管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttSchedulerTempSaveReqVO attSchedulerTemp) {
        attSchedulerTemp.setUpdatorId(getUserId());
        attSchedulerTemp.setUpdateBy(getNickName());
        attSchedulerTemp.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(attSchedulerTempService.updateAttSchedulerTemp(attSchedulerTemp));
    }

    @Operation(summary = "启用/禁用调度管理")
    @Log(title = "调度管理", businessType = BusinessType.UPDATE)
    @PutMapping("/status")
    public CommonResult<Boolean> status(@RequestBody AttSchedulerTempSaveReqVO attSchedulerTemp) {
        return CommonResult.toAjax(attSchedulerTempService.updateAttSchedulerTempStatus(attSchedulerTemp.getId(), attSchedulerTemp.getValidFlag()));
    }

    @Operation(summary = "删除调度管理")
    @Log(title = "调度管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Boolean> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(attSchedulerTempService.removeAttSchedulerTemp(Arrays.asList(ids)));
    }
}
