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

package tech.qiantong.qdata.module.dm.controller.admin.recentActivity;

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
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivityPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivityRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo.DmRecentActivitySaveReqVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.recentActivity.DmRecentActivityDO;
import tech.qiantong.qdata.module.dm.service.recentActivity.IDmRecentActivityService;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.Arrays;
import java.util.List;

@Tag(name = "数据建模-最近动态")
@RestController
@RequestMapping("/dm/recentActivity")
@Validated
public class DmRecentActivityController extends BaseController {
    @Resource
    private IDmRecentActivityService service;

    @Operation(summary = "查询最近动态列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmRecentActivityRespVO>> list(DmRecentActivityPageReqVO reqVO) {
        return CommonResult.success(BeanUtils.toBean(service.getDmRecentActivityPage(reqVO), DmRecentActivityRespVO.class));
    }

    /**
     * 查询DM_RECENT_ACTIVITY最新有效动态，默认返回8条。
     *
     * @param limit 返回条数，默认8条，范围1至100
     * @return 按创建时间和ID倒序的最近动态列表
     */
    @Operation(summary = "查询最新最近动态")
    @GetMapping("/latest")
    public CommonResult<List<DmRecentActivityRespVO>> latest(
            @RequestParam(value = "limit", defaultValue = "8") @Min(1) @Max(100) int limit) {
        return CommonResult.success(BeanUtils.toBean(service.getLatestDmRecentActivity(limit), DmRecentActivityRespVO.class));
    }

    @Operation(summary = "获取最近动态详情")
    @GetMapping("/{id}")
    public CommonResult<DmRecentActivityRespVO> getInfo(@PathVariable Long id) {
        DmRecentActivityDO data = service.getDmRecentActivityById(id);
        DmRecentActivityRespVO response = BeanUtils.toBean(data, DmRecentActivityRespVO.class);
        return CommonResult.success(response);
    }

    @Operation(summary = "新增最近动态")
    @Log(title = "最近动态", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmRecentActivitySaveReqVO reqVO) {
        reqVO.setCreatorId(getUserId());
        reqVO.setCreateBy(getNickName());
        reqVO.setCreateTime(DateUtil.date());
        reqVO.setUpdatorId(getUserId());
        reqVO.setUpdateBy(getNickName());
        reqVO.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(service.createDmRecentActivity(reqVO));
    }

    @Operation(summary = "修改最近动态")
    @Log(title = "最近动态", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmRecentActivitySaveReqVO reqVO) {
        reqVO.setUpdatorId(getUserId());
        reqVO.setUpdateBy(getNickName());
        reqVO.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(service.updateDmRecentActivity(reqVO));
    }

    @Operation(summary = "删除最近动态")
    @Log(title = "最近动态", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(service.removeDmRecentActivity(Arrays.asList(ids)));
    }
}
