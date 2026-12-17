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

import cn.hutool.core.date.DateUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.domain.TreeData;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.dm.controller.admin.category.vo.DmCategoryTreeRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.entity.vo.*;
import tech.qiantong.qdata.module.dm.dal.dataobject.entity.DmEntityDO;
import tech.qiantong.qdata.module.dm.service.entity.IDmEntityService;
import tech.qiantong.qdata.neo4j.dto.ConceptModelGraphDTO;
import tech.qiantong.qdata.neo4j.service.ConceptModelGraphService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 实体Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "实体")
@RestController
@RequestMapping("/dm/entity")
@Validated
public class DmEntityController extends BaseController {
    @Resource
    private IDmEntityService dmEntityService;

    @Resource
    private ConceptModelGraphService conceptModelGraphService;

    @Operation(summary = "查询实体列表")
    @PreAuthorize("@ss.hasPermi('dm:entity:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DmEntityRespVO>> list(DmEntityPageReqVO dmEntity) {
        if ("relationTree".equalsIgnoreCase(dmEntity.getView())) {
            return CommonResult.success(dmEntityService.getDmEntityRelationTree(dmEntity));
        }
        PageResult<DmEntityDO> page = dmEntityService.getDmEntityPage(dmEntity);
        return CommonResult.success(BeanUtils.toBean(page, DmEntityRespVO.class));
    }

    @Operation(summary = "获取业务实体关系选择约束")
    @GetMapping("/relationConstraints")
    public CommonResult<DmEntityRelationConstraintRespVO> getRelationConstraints(
            @RequestParam(required = false) Long entityId) {
        return CommonResult.success(dmEntityService.getRelationConstraints(entityId));
    }

    @Operation(summary = "导出实体列表")
    @PreAuthorize("@ss.hasPermi('dm:entity:export')")
    @Log(title = "实体", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmEntityPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmEntityDO> list = (List<DmEntityDO>) dmEntityService.getDmEntityPage(exportReqVO).getRows();
        ExcelUtil<DmEntityRespVO> util = new ExcelUtil<>(DmEntityRespVO.class);
        util.exportExcel(response, BeanUtils.toBean(list, DmEntityRespVO.class), "应用管理数据");
    }

    @Operation(summary = "导入实体列表")
    @PreAuthorize("@ss.hasPermi('dm:entity:import')")
    @Log(title = "实体", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmEntityRespVO> util = new ExcelUtil<>(DmEntityRespVO.class);
        List<DmEntityRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmEntityService.importDmEntity(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取实体详细信息")
    @PreAuthorize("@ss.hasPermi('dm:entity:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmEntityRespVO> getInfo(@PathVariable("id") Long id) {
        // 返回主表继承实体及三张 REL 表关联配置，用于编辑弹窗回填
        return CommonResult.success(dmEntityService.getDmEntityDetail(id));
    }

    @Operation(summary = "新增实体")
    @PreAuthorize("@ss.hasPermi('dm:entity:add')")
    @Log(title = "实体", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmEntitySaveReqVO dmEntity) {
        dmEntity.setCreatorId(getUserId());
        dmEntity.setCreateBy(getNickName());
        dmEntity.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmEntityService.createDmEntity(dmEntity));
    }

    @Operation(summary = "修改实体")
    @PreAuthorize("@ss.hasPermi('dm:entity:edit')")
    @Log(title = "实体", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmEntitySaveReqVO dmEntity) {
        dmEntity.setUpdatorId(getUserId());
        dmEntity.setUpdateBy(getNickName());
        dmEntity.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmEntityService.updateDmEntity(dmEntity));
    }

    @Operation(summary = "删除实体")
    @PreAuthorize("@ss.hasPermi('dm:entity:remove')")
    @Log(title = "实体", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmEntityService.removeDmEntity(Arrays.asList(ids)));
    }

    /**
     * 更改实体状态（上线/下线）
     * <p>接口风格参考 /dm/model/updateStatus/{id}/{status}，status 传 "1"/"0"</p>
     */
    @Operation(summary = "更改实体状态")
    @PreAuthorize("@ss.hasPermi('dm:entity:edit')")
    @Log(title = "更改实体状态", businessType = BusinessType.UPDATE)
    @PostMapping("/updateStatus/{id}/{status}")
    public CommonResult<Boolean> updateStatus(@PathVariable Long id, @PathVariable String status) {
        return CommonResult.toAjax(dmEntityService.updateEntityStatus(id, status));
    }

    /**
     * 概念模型图谱入口：空请求加载首屏，筛选条件确定节点集合，拖动时回传上一批 cursor。
     * 节点分页和集合内关系查询交由专用 Neo4j 服务处理，响应沿用概念模型 JSON 结构。
     */
    @Operation(summary = "查询概念模型实体关系图")
    @PreAuthorize("@ss.hasPermi('dm:entity:list')")
    @PostMapping("/conceptModel/graph")
    public CommonResult<ConceptModelGraphDTO> conceptModelGraph(
            @RequestBody(required = false) DmEntityConceptModelGraphReqVO req) {
        return CommonResult.success(conceptModelGraphService.query(req));
    }


    @Operation(summary = "查询业务实体目录树")
    @PreAuthorize("@ss.hasPermi('dm:entity:list')")
    @GetMapping("/getCatTree")
    public CommonResult<?> getCatTree(
            @Parameter(description = "是否同时返回未删除实体总数，默认仅返回类目节点")
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<TreeData> nodes = dmEntityService.getCatTree();
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(nodes, dmEntityService.count()) : nodes);
    }


    @Operation(summary = "查询是否已建模的列表")
    @GetMapping("/hasCreatedModelList")
    public CommonResult<List<DmEntityRespVO>> hasCreatedModelList(DmEntityPageReqVO dmEntity) {
        return CommonResult.success(dmEntityService.hasCreatedModelList(dmEntity));
    }
}
