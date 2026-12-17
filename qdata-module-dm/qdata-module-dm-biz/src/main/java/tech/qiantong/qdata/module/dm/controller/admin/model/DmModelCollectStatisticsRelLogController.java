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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelLogPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelLogRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelLogSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.model.DmModelCollectStatisticsRelLogConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelCollectStatisticsRelLogDO;
import tech.qiantong.qdata.module.dm.service.model.IDmModelCollectStatisticsRelLogService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 逻辑模型-汇总逻辑统计粒度关系-日志Controller
 *
 * @author FXB
 * @date 2026-10-12
 */
@Tag(name = "逻辑模型-汇总逻辑统计粒度关系-日志")
@RestController
@RequestMapping("/dm/modelCollectStatisticsRelLog")
@Validated
public class DmModelCollectStatisticsRelLogController extends BaseController {
    @Resource
    private IDmModelCollectStatisticsRelLogService dmModelCollectStatisticsRelLogService;

    @Operation(summary = "查询逻辑模型-汇总逻辑统计粒度关系-日志列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmModelCollectStatisticsRelLogRespVO>> list(DmModelCollectStatisticsRelLogPageReqVO dmModelCollectStatisticsRelLog) {
        PageResult<DmModelCollectStatisticsRelLogDO> page = dmModelCollectStatisticsRelLogService.getDmModelCollectStatisticsRelLogPage(dmModelCollectStatisticsRelLog);
        return CommonResult.success(BeanUtils.toBean(page, DmModelCollectStatisticsRelLogRespVO.class));
    }

    @Operation(summary = "导出逻辑模型-汇总逻辑统计粒度关系-日志列表")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系-日志", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmModelCollectStatisticsRelLogPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmModelCollectStatisticsRelLogDO> list = (List<DmModelCollectStatisticsRelLogDO>) dmModelCollectStatisticsRelLogService.getDmModelCollectStatisticsRelLogPage(exportReqVO).getRows();
        ExcelUtil<DmModelCollectStatisticsRelLogRespVO> util = new ExcelUtil<>(DmModelCollectStatisticsRelLogRespVO.class);
        util.exportExcel(response, DmModelCollectStatisticsRelLogConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入逻辑模型-汇总逻辑统计粒度关系-日志列表")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系-日志", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmModelCollectStatisticsRelLogRespVO> util = new ExcelUtil<>(DmModelCollectStatisticsRelLogRespVO.class);
        List<DmModelCollectStatisticsRelLogRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmModelCollectStatisticsRelLogService.importDmModelCollectStatisticsRelLog(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取逻辑模型-汇总逻辑统计粒度关系-日志详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<DmModelCollectStatisticsRelLogRespVO> getInfo(@PathVariable("id") Long id) {
        DmModelCollectStatisticsRelLogDO dmModelCollectStatisticsRelLogDO = dmModelCollectStatisticsRelLogService.getDmModelCollectStatisticsRelLogById(id);
        return CommonResult.success(BeanUtils.toBean(dmModelCollectStatisticsRelLogDO, DmModelCollectStatisticsRelLogRespVO.class));
    }

    @Operation(summary = "新增逻辑模型-汇总逻辑统计粒度关系-日志")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系-日志", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmModelCollectStatisticsRelLogSaveReqVO dmModelCollectStatisticsRelLog) {
        dmModelCollectStatisticsRelLog.setCreatorId(getUserId());
        dmModelCollectStatisticsRelLog.setCreateBy(getNickName());
        dmModelCollectStatisticsRelLog.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelCollectStatisticsRelLogService.createDmModelCollectStatisticsRelLog(dmModelCollectStatisticsRelLog));
    }

    @Operation(summary = "修改逻辑模型-汇总逻辑统计粒度关系-日志")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系-日志", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmModelCollectStatisticsRelLogSaveReqVO dmModelCollectStatisticsRelLog) {
        dmModelCollectStatisticsRelLog.setUpdatorId(getUserId());
        dmModelCollectStatisticsRelLog.setUpdateBy(getNickName());
        dmModelCollectStatisticsRelLog.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelCollectStatisticsRelLogService.updateDmModelCollectStatisticsRelLog(dmModelCollectStatisticsRelLog));
    }

    @Operation(summary = "删除逻辑模型-汇总逻辑统计粒度关系-日志")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系-日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmModelCollectStatisticsRelLogService.removeDmModelCollectStatisticsRelLog(Arrays.asList(ids)));
    }

}
