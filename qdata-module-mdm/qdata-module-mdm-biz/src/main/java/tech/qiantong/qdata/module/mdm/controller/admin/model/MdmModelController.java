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
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelMethodReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelPageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.model.vo.MdmModelSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.model.MdmModelConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.model.MdmModelDO;
import tech.qiantong.qdata.module.mdm.service.model.IMdmModelService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 实体模型Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Tag(name = "实体模型")
@RestController
@RequestMapping("/mdm/model")
@Validated
public class MdmModelController extends BaseController {
    @Resource
    private IMdmModelService mdmModelService;

    @Operation(summary = "查询实体模型列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmModelRespVO>> list(MdmModelPageReqVO mdmModel) {
        PageResult<MdmModelDO> page = mdmModelService.getMdmModelPage(mdmModel);
        return CommonResult.success(BeanUtils.toBean(page, MdmModelRespVO.class));
    }

    @Operation(summary = "导出实体模型列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:export')")
    @Log(title = "实体模型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdmModelPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MdmModelDO> list = (List<MdmModelDO>) mdmModelService.getMdmModelPage(exportReqVO).getRows();
        ExcelUtil<MdmModelRespVO> util = new ExcelUtil<>(MdmModelRespVO.class);
        util.exportExcel(response, MdmModelConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入实体模型列表")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:import')")
    @Log(title = "实体模型", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<MdmModelRespVO> util = new ExcelUtil<>(MdmModelRespVO.class);
        List<MdmModelRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = mdmModelService.importMdmModel(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取实体模型详细信息")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<MdmModelRespVO> getInfo(@PathVariable("id") Long id) {
        MdmModelDO mdmModelDO = mdmModelService.getMdmModelById(id);
        return CommonResult.success(BeanUtils.toBean(mdmModelDO, MdmModelRespVO.class));
    }

    @Operation(summary = "新增实体模型")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:add')")
    @Log(title = "实体模型", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmModelSaveReqVO mdmModel) {
        mdmModel.setCreatorId(getUserId());
        mdmModel.setCreateBy(getNickName());
        mdmModel.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelService.createMdmModel(mdmModel));
    }

    @Operation(summary = "修改实体模型")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:edit')")
    @Log(title = "实体模型", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmModelSaveReqVO mdmModel) {
        mdmModel.setUpdatorId(getUserId());
        mdmModel.setUpdateBy(getNickName());
        mdmModel.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmModelService.updateMdmModel(mdmModel));
    }

    @Operation(summary = "删除实体模型")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:remove')")
    @Log(title = "实体模型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmModelService.removeMdmModel(Arrays.asList(ids)));
    }


    @Operation(summary = "实体模型-发布")
    @Log(title = "物化模型记录", businessType = BusinessType.INSERT)
    @PostMapping("/createMdmMaterializedTable")
    public CommonResult<Long> createMdmMaterializedTable(@Valid @RequestBody MdmModelMethodReqVO mdmModelMaterialized) {
        mdmModelMaterialized.setCreatorId(getUserId());
        mdmModelMaterialized.setCreateBy(getNickName());
        mdmModelMaterialized.setCreateTime(DateUtil.date());
        return CommonResult.success(mdmModelService.createMdmMaterializedTable(mdmModelMaterialized));
    }


    @Operation(summary = "查询模型数据列表（分页）")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:query')")
    @GetMapping("/data/{modelId}")
    public CommonResult<Map<String, Object>> getModelData(
            @PathVariable Long modelId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String filter,
            @RequestParam(required = false) List<Map> orderBy) {
        return CommonResult.success(mdmModelService.getModelData(modelId, pageNum, pageSize, filter, orderBy));
    }

    @Operation(summary = "生成自动编码预览")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:query')")
    @GetMapping("/data/{modelId}/autoCodes")
    public CommonResult<Map<String, Object>> generateAutoCodes(@PathVariable Long modelId) {
        return CommonResult.success(mdmModelService.generateAutoCodes(modelId));
    }

    @Operation(summary = "新增模型数据")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:add')")
    @Log(title = "模型数据", businessType = BusinessType.INSERT)
    @PostMapping("/data/{modelId}")
    public CommonResult<Integer> addModelData(
            @PathVariable Long modelId,
            @RequestBody Map<String, Object> data) {
        Long operatorId = getUserId();
        String operatorName = getNickName();
        return CommonResult.success(mdmModelService.addModelData(modelId, data, operatorId, operatorName));
    }

    @Operation(summary = "删除模型数据")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:remove')")
    @Log(title = "模型数据", businessType = BusinessType.DELETE)
    @DeleteMapping("/data/{modelId}")
    public CommonResult<Integer> deleteModelData(
            @PathVariable Long modelId,
            @RequestParam String dataId) {
        Long operatorId = getUserId();
        String operatorName = getNickName();
        return CommonResult.success(mdmModelService.deleteModelData(modelId, dataId, operatorId, operatorName));
    }

    @Operation(summary = "修改模型数据")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:edit')")
    @Log(title = "模型数据", businessType = BusinessType.UPDATE)
    @PutMapping("/data/{modelId}")
    public CommonResult<Integer> updateModelData(
            @PathVariable Long modelId,
            @RequestBody Map<String, Object> data) {
        Long operatorId = getUserId();
        String operatorName = getNickName();
        return CommonResult.success(mdmModelService.updateModelData(modelId, data, operatorId, operatorName));
    }

    @Operation(summary = "停用启用模型数据")
    @PreAuthorize("@ss.hasPermi('mdm:model:model:edit')")
    @Log(title = "模型数据", businessType = BusinessType.UPDATE)
    @PutMapping("/data/{modelId}/status")
    public CommonResult<Integer> updateModelDataStatus(
            @PathVariable Long modelId,
            @RequestParam String dataId,
            @RequestParam String status) {
        Long operatorId = getUserId();
        String operatorName = getNickName();
        return CommonResult.success(mdmModelService.updateModelDataStatus(modelId, dataId, status, operatorId, operatorName));
    }

}
