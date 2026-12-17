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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.module.dm.api.model.enums.DmModelTableType;
import tech.qiantong.qdata.module.dm.controller.admin.category.vo.DmCategoryTreeRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.*;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.model.IDmModelService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 逻辑模型Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "逻辑模型")
@RestController
@RequestMapping("/dm/model")
@Validated
public class DmModelController extends BaseController {
    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private IDmModelService dmModelService;

    /** 根据业务实体关系预览默认字段及可唯一匹配的维度关联；结果由前端确认后随逻辑表一起保存。 */
    @Operation(summary = "预览自动生成字段及默认关联维度（不落库，不包含主键）")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:add,dm:model:edit,dm:dim:model:add,dm:dim:model:edit,dm:dwd:model:add,dm:dwd:model:edit')")
    @PostMapping("/generateDefaultColumns")
    public CommonResult<DmModelGenerateColumnsRespVO> generateDefaultColumns(@Valid @RequestBody DmModelGenerateColumnsReqVO reqVO) {
        return CommonResult.success(dmModelService.generateDefaultColumns(reqVO));
    }

    @Operation(summary = "按统计时效和完整统计粒度匹配唯一DWS汇总表")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:list,dm:dws:model:list,dm:metric:derived:add,dm:metric:derived:edit')")
    @GetMapping("/matchDws")
    public CommonResult<DmModelDwsMatchRespVO> matchDws(@Valid DmModelDwsMatchReqVO reqVO) {
        return CommonResult.success(dmModelService.matchDws(reqVO));
    }

    @Operation(summary = "查询逻辑模型列表")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:list,dm:dim:model:list,dm:dwd:model:list,dm:dws:model:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmModelRespVO>> list(DmModelPageReqVO dmModel) {
        PageResult<DmModelRespVO> page = dmModelService.getDmModelPage(dmModel);
        return CommonResult.success(page);
    }

    @Operation(summary = "查询发布模型列表")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:list,dm:dim:model:list,dm:dwd:model:list,dm:dws:model:list')")
    @GetMapping("/releaseList")
    public CommonResult<PageResult<DmModelReleaseRespVO>> releaseList(DmModelPageReqVO dmModel) {
        return CommonResult.success(dmModelService.getReleaseListPage(dmModel));
    }

    @Operation(summary = "获取逻辑模型详细信息")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:query,dm:dim:model:query,dm:dwd:model:query,dm:dws:model:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmModelRespVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(dmModelService.getDmModelById(id));
    }

    @Operation(summary = "新增逻辑模型")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:add,dm:dim:model:add,dm:dwd:model:add,dm:dws:model:add')")
    @Log(title = "逻辑模型", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmModelSaveReqVO dmModel) {
        dmModel.setCreatorId(getUserId());
        dmModel.setCreateBy(getNickName());
        dmModel.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelService.createDmModel(dmModel));
    }

    @Operation(summary = "新增逻辑模型及字段")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:add,dm:dim:model:add,dm:dwd:model:add,dm:dws:model:add')")
    @Log(title = "逻辑模型", businessType = BusinessType.INSERT)
    @PostMapping("/saveWithColumns")
    public CommonResult<Long> saveWithColumns(@Valid @RequestBody DmModelSaveWithColumnsReqVO reqVO) {
        DmModelSaveReqVO model = reqVO.getModel();
        model.setCreatorId(getUserId());
        model.setCreateBy(getNickName());
        model.setCreateTime(DateUtil.date());
        return CommonResult.success(dmModelService.createDmModelWithColumns(reqVO));
    }

    @Operation(summary = "修改逻辑模型")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:edit,dm:dim:model:edit,dm:dwd:model:edit,dm:dws:model:edit')")
    @Log(title = "逻辑模型", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmModelSaveReqVO dmModel) {
        dmModel.setUpdatorId(getUserId());
        dmModel.setUpdateBy(getNickName());
        dmModel.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelService.updateDmModel(dmModel));
    }

    @Operation(summary = "删除逻辑模型")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:remove,dm:dim:model:remove,dm:dwd:model:remove,dm:dws:model:remove')")
    @Log(title = "逻辑模型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmModelService.removeDmModel(Arrays.asList(ids)));
    }

    @Operation(summary = "校验批量删除逻辑模型")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:remove,dm:dim:model:remove,dm:dwd:model:remove,dm:dws:model:remove')")
    @GetMapping("/batchDeleteCheck/{ids}")
    public CommonResult<Map<String, Object>> checkBatchDelete(@PathVariable Long[] ids) {
        return CommonResult.success(dmModelService.checkBatchDelete(Arrays.asList(ids)));
    }


    @Operation(summary = "更改状态")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:edit,dm:dim:model:edit,dm:dwd:model:edit,dm:dws:model:edit')")
    @Log(title = "更改数据元状态", businessType = BusinessType.UPDATE)
    @PostMapping("/updateStatus/{id}/{status}")
    public CommonResult<Boolean> updateStatus(@PathVariable Long id, @PathVariable String status) {
        return CommonResult.toAjax(dmModelService.updateStatus(id, status));
    }

    @Operation(summary = "解除逻辑模型与数据标准的关联")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:edit,dm:dim:model:edit,dm:dwd:model:edit,dm:dws:model:edit')")
    @Log(title = "逻辑模型-解除数据标准关联", businessType = BusinessType.UPDATE)
    @PostMapping("/unbindDocument/{id}")
    public CommonResult<Boolean> unbindDocument(@PathVariable Long id, @RequestParam(required = false) Long documentId) {
        return CommonResult.toAjax(dmModelService.unbindDocument(id, documentId, getUserId(), getNickName(), DateUtil.date()));
    }

    @Operation(summary = "获取模型目录树")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:list,dm:dim:model:list,dm:dwd:model:list,dm:dws:model:list')")
    @GetMapping(value = "/getTree")
    public CommonResult<List<TreeData>> getTree() {
        return CommonResult.success(dmModelService.getTree());
    }

    @Operation(summary = "获取汇总层左侧类目树")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:list,list,dm:dws:model:list')")
    @GetMapping(value = "/getDwsCatTree")
    public CommonResult<?> getDwsCatTree(@Parameter(description = "是否同时返回列表总数，默认仅返回类目节点")
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<TreeData> nodes = dmModelService.getDwsCatTree();
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(nodes, categoryCountService.countModelTotal(DmModelTableType.DWS.getCode())) : nodes);
    }

    @Operation(summary = "获取维度层左侧类目树")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:list,dm:dim:model:list')")
    @GetMapping(value = "/getDimCatTree")
    public CommonResult<?> getDimCatTree(@Parameter(description = "是否同时返回列表总数，默认仅返回类目节点")
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<TreeData> nodes = dmModelService.getDimCatTree();
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(nodes, categoryCountService.countModelTotal(DmModelTableType.DIM.getCode())) : nodes);
    }

    @Operation(summary = "获取事实层左侧类目树")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:list,dm:dwd:model:list')")
    @GetMapping(value = "/getDwdCatTree")
    public CommonResult<?> getDwdCatTree(@Parameter(description = "是否同时返回列表总数，默认仅返回类目节点")
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<TreeData> nodes = dmModelService.getDwdCatTree();
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(nodes, categoryCountService.countModelTotal(DmModelTableType.DWD.getCode())) : nodes);
    }

    @Operation(summary = "新增汇总逻辑模型")
    @PreAuthorize("@ss.hasAnyPermi('dm:model:add,dm:dws:model:add')")
    @Log(title = "新增汇总逻辑模型", businessType = BusinessType.INSERT)
    @PostMapping("/saveDws")
    public CommonResult saveDws(@Valid @RequestBody DmModelDwsSaveReqVO reqVO) {
        reqVO.setCreatorId(getUserId());
        reqVO.setCreateBy(getNickName());
        reqVO.setCreateTime(DateUtil.date());
        reqVO.setTableType(DmModelTableType.DWS.getCode());
        return CommonResult.success(dmModelService.saveDws(reqVO));
    }

    @Operation(summary = "判断实体是否已建模")
    @PostMapping({"/hasCreatedModel/{tableType}/{entityId}/{dataTimeliness}", "/hasCreatedModel/{tableType}/{entityId}/{dataTimeliness}/{id}"})
    public CommonResult<Boolean> hasCreatedModel(@Parameter(description = "表类型；DIM、DWD、DWS") @PathVariable String tableType,
                                                 @Parameter(description = "业务实体ID") @PathVariable Long entityId,
                                                 @Parameter(description = "数据时效；1：天 2：小时 3：分钟") @PathVariable String dataTimeliness,
                                                 @Parameter(description = "当前编辑的逻辑模型ID，可空") @PathVariable(required = false) Long id) {
        return CommonResult.success(dmModelService.hasCreatedModel(tableType, entityId, dataTimeliness, id));
    }
}
