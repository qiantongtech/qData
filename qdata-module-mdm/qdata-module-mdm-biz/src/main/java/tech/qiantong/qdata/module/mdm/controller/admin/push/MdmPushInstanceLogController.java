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

package tech.qiantong.qdata.module.mdm.controller.admin.push;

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
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.common.exception.enums.GlobalErrorCodeConstants;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceLogPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceLogRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceLogSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.push.MdmPushInstanceLogConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushInstanceLogDO;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushInstanceLogService;

/**
 * 主数据推送-实例-日志Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Tag(name = "主数据推送-实例-日志")
@RestController
@RequestMapping("/mdm/pushInstanceLog")
@Validated
public class MdmPushInstanceLogController extends BaseController {
    @Resource
    private IMdmPushInstanceLogService mdmPushInstanceLogService;

    @Operation(summary = "查询主数据推送-实例-日志列表")
    @PreAuthorize("@ss.hasPermi('mdm:push:log:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmPushInstanceLogRespVO>> list(MdmPushInstanceLogPageReqVO mdmPushInstanceLog) {
        PageResult<MdmPushInstanceLogDO> page = mdmPushInstanceLogService.getMdmPushInstanceLogPage(mdmPushInstanceLog);
        return CommonResult.success(BeanUtils.toBean(page, MdmPushInstanceLogRespVO.class));
    }

    @Operation(summary = "导出主数据推送-实例-日志列表")
    @PreAuthorize("@ss.hasPermi('mdm:push:log:export')")
    @Log(title = "主数据推送-实例-日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdmPushInstanceLogPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MdmPushInstanceLogDO> list = (List<MdmPushInstanceLogDO>) mdmPushInstanceLogService.getMdmPushInstanceLogPage(exportReqVO)
                .getRows();
        ExcelUtil<MdmPushInstanceLogRespVO> util = new ExcelUtil<>(MdmPushInstanceLogRespVO.class);
        util.exportExcel(response, MdmPushInstanceLogConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入主数据推送-实例-日志列表")
    @PreAuthorize("@ss.hasPermi('mdm:push:log:import')")
    @Log(title = "主数据推送-实例-日志", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<MdmPushInstanceLogRespVO> util = new ExcelUtil<>(MdmPushInstanceLogRespVO.class);
        List<MdmPushInstanceLogRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = mdmPushInstanceLogService.importMdmPushInstanceLog(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取主数据推送-实例-日志详细信息")
    @PreAuthorize("@ss.hasPermi('mdm:push:log:query')")
    @GetMapping(value = "/{pushInstanceId}")
    public CommonResult<MdmPushInstanceLogRespVO> getInfo(@PathVariable("pushInstanceId") Long pushInstanceId) {
        MdmPushInstanceLogDO mdmPushInstanceLogDO = mdmPushInstanceLogService.getMdmPushInstanceLogById(pushInstanceId);
        return CommonResult.success(BeanUtils.toBean(mdmPushInstanceLogDO, MdmPushInstanceLogRespVO.class));
    }

    @Operation(summary = "新增主数据推送-实例-日志")
    @PreAuthorize("@ss.hasPermi('mdm:push:log:add')")
    @Log(title = "主数据推送-实例-日志", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmPushInstanceLogSaveReqVO mdmPushInstanceLog) {
        mdmPushInstanceLog.setCreatorId(getUserId());
        mdmPushInstanceLog.setCreateBy(getNickName());
        mdmPushInstanceLog.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushInstanceLogService.createMdmPushInstanceLog(mdmPushInstanceLog));
    }

    @Operation(summary = "修改主数据推送-实例-日志")
    @PreAuthorize("@ss.hasPermi('mdm:push:log:edit')")
    @Log(title = "主数据推送-实例-日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmPushInstanceLogSaveReqVO mdmPushInstanceLog) {
        mdmPushInstanceLog.setUpdatorId(getUserId());
        mdmPushInstanceLog.setUpdateBy(getNickName());
        mdmPushInstanceLog.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushInstanceLogService.updateMdmPushInstanceLog(mdmPushInstanceLog));
    }

    @Operation(summary = "删除主数据推送-实例-日志")
    @PreAuthorize("@ss.hasPermi('mdm:push:log:remove')")
    @Log(title = "主数据推送-实例-日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{pushInstanceIds}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmPushInstanceLogService.removeMdmPushInstanceLog(Arrays.asList(ids)));
    }

}
