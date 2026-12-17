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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogCompareRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogCompareVersionReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelLogRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelLogDO;
import tech.qiantong.qdata.module.dm.service.model.IDmModelLogService;

import javax.annotation.Resource;
import java.util.Arrays;

/**
 * 逻辑模型-日志Controller
 *
 * @author FXB
 * @date 2026-10-12
 */
@Tag(name = "逻辑模型-日志")
@RestController
@RequestMapping("/dm/modelLog")
@Validated
public class DmModelLogController extends BaseController {
    @Resource
    private IDmModelLogService dmModelLogService;

    @Operation(summary = "查询逻辑模型-日志列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmModelLogRespVO>> list(DmModelLogPageReqVO dmModelLog) {
        PageResult<DmModelLogDO> page = dmModelLogService.getDmModelLogPage(dmModelLog);
        return CommonResult.success(BeanUtils.toBean(page, DmModelLogRespVO.class));
    }

    @Operation(summary = "获取逻辑模型-日志详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<DmModelLogRespVO> getInfo(@PathVariable("id") Long id) {
        DmModelLogDO dmModelLogDO = dmModelLogService.getDmModelLogById(id);
        return CommonResult.success(BeanUtils.toBean(dmModelLogDO, DmModelLogRespVO.class));
    }


    @Operation(summary = "删除逻辑模型-日志")
    @Log(title = "逻辑模型-日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmModelLogService.removeDmModelLog(Arrays.asList(ids)));
    }

    @Operation(summary = "日志比对")
    @GetMapping("/compareLog")
    public CommonResult<DmModelLogCompareRespVO> compareLog(DmModelLogCompareVersionReqVO dmModelLogCompareVersionReqVO) {
        return CommonResult.success(dmModelLogService.compareLog(dmModelLogCompareVersionReqVO));
    }


}
