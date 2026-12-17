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

package tech.qiantong.qdata.module.mdm.controller.admin.model;

import cn.hutool.core.date.DateUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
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
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMaintainRecordSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.model.MdmModelMaintainRecordConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelMaintainRecordDO;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelMaintainRecordService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 实体模型-维护记录Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Tag(name = "实体模型-维护记录")
@RestController
@RequestMapping("/mdm/modelMaintainRecord")
@Validated
public class MdmModelMaintainRecordController extends BaseController {
    @Resource
    private IMdmModelMaintainRecordService mdmModelMaintainRecordService;

    @Operation(summary = "查询实体模型-维护记录列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:record:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmModelMaintainRecordRespVO>> list(MdmModelMaintainRecordPageReqVO mdmModelMaintainRecord) {
        PageResult<MdmModelMaintainRecordDO> page = mdmModelMaintainRecordService.getMdmModelMaintainRecordPage(mdmModelMaintainRecord);
        return CommonResult.success(BeanUtils.toBean(page, MdmModelMaintainRecordRespVO.class));
    }

    @Operation(summary = "导出实体模型-维护记录列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:record:export')")
    @Log(title = "实体模型-维护记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdmModelMaintainRecordPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MdmModelMaintainRecordDO> list = (List<MdmModelMaintainRecordDO>) mdmModelMaintainRecordService.getMdmModelMaintainRecordPage(exportReqVO)
                .getRows();
        ExcelUtil<MdmModelMaintainRecordRespVO> util = new ExcelUtil<>(MdmModelMaintainRecordRespVO.class);
        util.exportExcel(response, MdmModelMaintainRecordConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入实体模型-维护记录列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:record:import')")
    @Log(title = "实体模型-维护记录", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<MdmModelMaintainRecordRespVO> util = new ExcelUtil<>(MdmModelMaintainRecordRespVO.class);
        List<MdmModelMaintainRecordRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = mdmModelMaintainRecordService.importMdmModelMaintainRecord(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取实体模型-维护记录详细信息")
    @PreAuthorize("@ss.hasPermi('mdm:model:record:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<MdmModelMaintainRecordRespVO> getInfo(@PathVariable("id") Long id) {
        MdmModelMaintainRecordDO mdmModelMaintainRecordDO = mdmModelMaintainRecordService.getMdmModelMaintainRecordById(id);
        return CommonResult.success(BeanUtils.toBean(mdmModelMaintainRecordDO, MdmModelMaintainRecordRespVO.class));
    }

    @Operation(summary = "新增实体模型-维护记录")
    @PreAuthorize("@ss.hasPermi('mdm:model:record:add')")
    @Log(title = "实体模型-维护记录", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmModelMaintainRecordSaveReqVO mdmModelMaintainRecord) {
        mdmModelMaintainRecord.setCreatorId(getUserId());
        mdmModelMaintainRecord.setCreateBy(getNickName());
        mdmModelMaintainRecord.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelMaintainRecordService.createMdmModelMaintainRecord(mdmModelMaintainRecord));
    }

    @Operation(summary = "修改实体模型-维护记录")
    @PreAuthorize("@ss.hasPermi('mdm:model:record:edit')")
    @Log(title = "实体模型-维护记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmModelMaintainRecordSaveReqVO mdmModelMaintainRecord) {
        mdmModelMaintainRecord.setUpdatorId(getUserId());
        mdmModelMaintainRecord.setUpdateBy(getNickName());
        mdmModelMaintainRecord.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelMaintainRecordService.updateMdmModelMaintainRecord(mdmModelMaintainRecord));
    }

    @Operation(summary = "删除实体模型-维护记录")
    @PreAuthorize("@ss.hasPermi('mdm:model:record:remove')")
    @Log(title = "实体模型-维护记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmModelMaintainRecordService.removeMdmModelMaintainRecord(Arrays.asList(ids)));
    }
}
