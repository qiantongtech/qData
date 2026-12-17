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
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelColumnSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.model.MdmModelColumnConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelColumnDO;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelColumnService;

/**
 * 实体模型-字段Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Tag(name = "实体模型-字段")
@RestController
@RequestMapping("/mdm/modelColumn")
@Validated
public class MdmModelColumnController extends BaseController {
    @Resource
    private IMdmModelColumnService mdmModelColumnService;

    @Operation(summary = "查询实体模型-字段列表")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmModelColumnRespVO>> list(MdmModelColumnPageReqVO mdmModelColumn) {
        PageResult<MdmModelColumnDO> page = mdmModelColumnService.getMdmModelColumnPage(mdmModelColumn);
        return CommonResult.success(BeanUtils.toBean(page, MdmModelColumnRespVO.class));
    }

    @Operation(summary = "根据模型id查询实体模型-字段列表")
    @GetMapping("/listByModelId")
    public CommonResult<List<MdmModelColumnRespVO>> listByModelId(Long modelId) {
        List<MdmModelColumnDO> list = mdmModelColumnService.listByModelId(modelId);
        return CommonResult.success(BeanUtils.toBean(list, MdmModelColumnRespVO.class));
    }

    @Operation(summary = "根据模型id和presetFlag查询实体模型-字段列表")
    @GetMapping("/listByModelIdAndPresetFlag")
    public CommonResult<List<MdmModelColumnRespVO>> listByModelIdAndPresetFlag(Long modelId, String presetFlag) {
        List<MdmModelColumnDO> list = mdmModelColumnService.listByModelIdAndPresetFlag(modelId, presetFlag);
        return CommonResult.success(BeanUtils.toBean(list, MdmModelColumnRespVO.class));
    }
    //查询字段关联的元数据列表
    @Operation(summary = "查询字段关联的元数据列表")
    @GetMapping("/listColumnAndDataElem")
    public CommonResult<PageResult<MdmModelColumnRespVO>> listColumnAndDataElem(MdmModelColumnPageReqVO mdmModelColumn) {
        PageResult<MdmModelColumnDO> list = mdmModelColumnService.listColumnAndDataElem(mdmModelColumn);
        return CommonResult.success(BeanUtils.toBean(list, MdmModelColumnRespVO.class));
    }

    //根据字段id查询字段关联的元数据列表
    @Operation(summary = "根据字段id查询字段关联的元数据详情")
    @PreAuthorize("@ss.hasPermi('mdm:model:column:query')")
    @GetMapping("/getColumnAndDataElemById/{id}")
    public CommonResult<MdmModelColumnRespVO> getColumnAndDataElemById(@PathVariable("id") Long id) {
        MdmModelColumnDO mdmModelColumnDO = mdmModelColumnService.getColumnAndDataElemById(id);
        return CommonResult.success(BeanUtils.toBean(mdmModelColumnDO, MdmModelColumnRespVO.class));
    }


    @Operation(summary = "获取实体模型-字段详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<MdmModelColumnRespVO> getInfo(@PathVariable("id") Long id) {
        MdmModelColumnDO mdmModelColumnDO = mdmModelColumnService.getMdmModelColumnById(id);
        return CommonResult.success(BeanUtils.toBean(mdmModelColumnDO, MdmModelColumnRespVO.class));
    }

    @Operation(summary = "新增实体模型-字段")
    @Log(title = "实体模型-字段", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmModelColumnSaveReqVO mdmModelColumn) {
        mdmModelColumn.setCreatorId(getUserId());
        mdmModelColumn.setCreateBy(getNickName());
        mdmModelColumn.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelColumnService.createMdmModelColumn(mdmModelColumn));
    }

    @Operation(summary = "修改实体模型-字段")
    @Log(title = "实体模型-字段", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmModelColumnSaveReqVO mdmModelColumn) {
        mdmModelColumn.setUpdatorId(getUserId());
        mdmModelColumn.setUpdateBy(getNickName());
        mdmModelColumn.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelColumnService.updateMdmModelColumn(mdmModelColumn));
    }

    @Operation(summary = "删除实体模型-字段")
    @Log(title = "实体模型-字段", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmModelColumnService.removeMdmModelColumn(Arrays.asList(ids)));
    }

    @Operation(summary = "解除字段与元数据关系")
    @PreAuthorize("@ss.hasPermi('mdm:model:column:remove')")
    @Log(title = "实体模型-字段", businessType = BusinessType.DELETE)
    @DeleteMapping("/removeDataElem/{ids}")
    public CommonResult<Integer> removeDataElem(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmModelColumnService.removeDataElem(Arrays.asList(ids)));
    }
}
