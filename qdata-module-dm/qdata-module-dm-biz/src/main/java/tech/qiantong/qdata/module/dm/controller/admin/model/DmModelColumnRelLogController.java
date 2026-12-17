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
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRelLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRelLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelColumnRelLogSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.model.DmModelColumnRelLogConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelColumnRelLogDO;
import tech.qiantong.qdata.module.dm.service.model.IDmModelColumnRelLogService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 逻辑模型-逻辑模型属性信息关联关系-日志Controller
 *
 * @author qdata
 * @date 2026-10-12
 */
@Tag(name = "逻辑模型-逻辑模型属性信息关联关系-日志")
@RestController
@RequestMapping("/dm/modelColumnRelLog")
@Validated
public class DmModelColumnRelLogController extends BaseController {
    @Resource
    private IDmModelColumnRelLogService dmModelColumnRelLogService;

    @Operation(summary = "查询逻辑模型-逻辑模型属性信息关联关系-日志列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmModelColumnRelLogRespVO>> list(DmModelColumnRelLogPageReqVO dmModelColumnRelLog) {
        PageResult<DmModelColumnRelLogDO> page = dmModelColumnRelLogService.getDmModelColumnRelLogPage(dmModelColumnRelLog);
        return CommonResult.success(BeanUtils.toBean(page, DmModelColumnRelLogRespVO.class));
    }

    @Operation(summary = "导出逻辑模型-逻辑模型属性信息关联关系-日志列表")
    @Log(title = "逻辑模型-逻辑模型属性信息关联关系-日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmModelColumnRelLogPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmModelColumnRelLogDO> list = (List<DmModelColumnRelLogDO>) dmModelColumnRelLogService.getDmModelColumnRelLogPage(exportReqVO)
                .getRows();
        ExcelUtil<DmModelColumnRelLogRespVO> util = new ExcelUtil<>(DmModelColumnRelLogRespVO.class);
        util.exportExcel(response, DmModelColumnRelLogConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入逻辑模型-逻辑模型属性信息关联关系-日志列表")
    @Log(title = "逻辑模型-逻辑模型属性信息关联关系-日志", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmModelColumnRelLogRespVO> util = new ExcelUtil<>(DmModelColumnRelLogRespVO.class);
        List<DmModelColumnRelLogRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmModelColumnRelLogService.importDmModelColumnRelLog(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取逻辑模型-逻辑模型属性信息关联关系-日志详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<DmModelColumnRelLogRespVO> getInfo(@PathVariable("id") Long id) {
        DmModelColumnRelLogDO dmModelColumnRelLogDO = dmModelColumnRelLogService.getDmModelColumnRelLogById(id);
        return CommonResult.success(BeanUtils.toBean(dmModelColumnRelLogDO, DmModelColumnRelLogRespVO.class));
    }

    @Operation(summary = "新增逻辑模型-逻辑模型属性信息关联关系-日志")
    @Log(title = "逻辑模型-逻辑模型属性信息关联关系-日志", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmModelColumnRelLogSaveReqVO dmModelColumnRelLog) {
        dmModelColumnRelLog.setCreatorId(getUserId());
        dmModelColumnRelLog.setCreateBy(getNickName());
        dmModelColumnRelLog.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelColumnRelLogService.createDmModelColumnRelLog(dmModelColumnRelLog));
    }

    @Operation(summary = "修改逻辑模型-逻辑模型属性信息关联关系-日志")
    @Log(title = "逻辑模型-逻辑模型属性信息关联关系-日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmModelColumnRelLogSaveReqVO dmModelColumnRelLog) {
        dmModelColumnRelLog.setUpdatorId(getUserId());
        dmModelColumnRelLog.setUpdateBy(getNickName());
        dmModelColumnRelLog.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelColumnRelLogService.updateDmModelColumnRelLog(dmModelColumnRelLog));
    }

    @Operation(summary = "删除逻辑模型-逻辑模型属性信息关联关系-日志")
    @Log(title = "逻辑模型-逻辑模型属性信息关联关系-日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmModelColumnRelLogService.removeDmModelColumnRelLog(Arrays.asList(ids)));
    }

}
