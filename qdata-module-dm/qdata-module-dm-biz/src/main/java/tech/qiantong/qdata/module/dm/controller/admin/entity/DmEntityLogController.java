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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.DmEntityLogRespVO;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityLogDO;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityLogService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 业务实体-日志Controller
 *
 * @author liuhaoyu
 * @date 2026-10-12
 */
@Tag(name = "业务实体-日志")
@RestController
@RequestMapping("/dm/entityLog")
@Validated
public class DmEntityLogController extends BaseController {
    @Resource
    private IDmEntityLogService dmEntityLogService;

    @Operation(summary = "查询业务实体-日志列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmEntityLogRespVO>> list(DmEntityLogPageReqVO dmEntityLog) {
        PageResult<DmEntityLogDO> page = dmEntityLogService.getDmEntityLogPage(dmEntityLog);
        return CommonResult.success(BeanUtils.toBean(page, DmEntityLogRespVO.class));
    }

    @Operation(summary = "导出业务实体-日志列表")
    @Log(title = "业务实体-日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmEntityLogPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmEntityLogDO> list = (List<DmEntityLogDO>) dmEntityLogService.getDmEntityLogPage(exportReqVO).getRows();
        ExcelUtil<DmEntityLogRespVO> util = new ExcelUtil<>(DmEntityLogRespVO.class);
        util.exportExcel(response, BeanUtils.toBean(list, DmEntityLogRespVO.class), "应用管理数据");
    }

    @Operation(summary = "根据实体ID查询全部版本日志")
    @GetMapping(value = "/{id}")
    public CommonResult<List<DmEntityLogRespVO>> getInfo(@PathVariable("id") Long entityId) {
        List<DmEntityLogDO> logs = dmEntityLogService.getDmEntityLogsByEntityId(entityId);
        return CommonResult.success(BeanUtils.toBean(logs, DmEntityLogRespVO.class));
    }

}
