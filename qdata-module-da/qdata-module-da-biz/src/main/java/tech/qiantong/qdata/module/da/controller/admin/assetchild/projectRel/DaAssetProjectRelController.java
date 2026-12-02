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

package tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel;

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
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelPageReqVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelRespVO;
import tech.qiantong.qdata.module.da.controller.admin.assetchild.projectRel.vo.DaAssetProjectRelSaveReqVO;
import tech.qiantong.qdata.module.da.convert.assetchild.projectRel.DaAssetProjectRelConvert;
import tech.qiantong.qdata.module.da.dal.dataobject.assetchild.projectRel.DaAssetProjectRelDO;
import tech.qiantong.qdata.module.da.service.assetchild.projectRel.IDaAssetProjectRelService;

/**
 * Data Asset and Project Relationship Controller
 *
 * @author qdata
 * @date 2025-04-18
 */
@Tag(name = "数据资产与项目关联关系")
@RestController
@RequestMapping("/da/assetProjectRel")
@Validated
public class DaAssetProjectRelController extends BaseController {
    @Resource
    private IDaAssetProjectRelService daAssetProjectRelService;

    @Operation(summary = "查询数据资产与项目关联关系列表")
    @PreAuthorize("@ss.hasPermi('da:assetProjectRel:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DaAssetProjectRelRespVO>> list(DaAssetProjectRelPageReqVO daAssetProjectRel) {
        PageResult<DaAssetProjectRelDO> page = daAssetProjectRelService.getDaAssetProjectRelPage(daAssetProjectRel);
        return CommonResult.success(BeanUtils.toBean(page, DaAssetProjectRelRespVO.class));
    }

    @Operation(summary = "导出数据资产与项目关联关系列表")
    @PreAuthorize("@ss.hasPermi('da:assetProjectRel:export')")
    @Log(title = "log.op.title.da.asset.project.rel", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DaAssetProjectRelPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DaAssetProjectRelDO> list = (List<DaAssetProjectRelDO>) daAssetProjectRelService.getDaAssetProjectRelPage(exportReqVO).getRows();
        ExcelUtil<DaAssetProjectRelRespVO> util = new ExcelUtil<>(DaAssetProjectRelRespVO.class);
        util.exportExcel(response, DaAssetProjectRelConvert.INSTANCE.convertToRespVOList(list), "Application Management Data");
    }

    @Operation(summary = "导入数据资产与项目关联关系列表")
    @PreAuthorize("@ss.hasPermi('da:assetProjectRel:import')")
    @Log(title = "log.op.title.da.asset.project.rel", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DaAssetProjectRelRespVO> util = new ExcelUtil<>(DaAssetProjectRelRespVO.class);
        List<DaAssetProjectRelRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = daAssetProjectRelService.importDaAssetProjectRel(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取数据资产与项目关联关系详细信息")
    @PreAuthorize("@ss.hasPermi('da:assetProjectRel:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DaAssetProjectRelRespVO> getInfo(@PathVariable("id") Long id) {
        DaAssetProjectRelDO daAssetProjectRelDO = daAssetProjectRelService.getDaAssetProjectRelById(id);
        return CommonResult.success(BeanUtils.toBean(daAssetProjectRelDO, DaAssetProjectRelRespVO.class));
    }

    @Operation(summary = "新增数据资产与项目关联关系")
    @PreAuthorize("@ss.hasPermi('da:assetProjectRel:add')")
    @Log(title = "log.op.title.da.asset.project.rel", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DaAssetProjectRelSaveReqVO daAssetProjectRel) {
        daAssetProjectRel.setCreatorId(getUserId());
        daAssetProjectRel.setCreateBy(getNickName());
        daAssetProjectRel.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(daAssetProjectRelService.createDaAssetProjectRel(daAssetProjectRel));
    }

    @Operation(summary = "修改数据资产与项目关联关系")
    @PreAuthorize("@ss.hasPermi('da:assetProjectRel:edit')")
    @Log(title = "log.op.title.da.asset.project.rel", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DaAssetProjectRelSaveReqVO daAssetProjectRel) {
        daAssetProjectRel.setUpdatorId(getUserId());
        daAssetProjectRel.setUpdateBy(getNickName());
        daAssetProjectRel.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(daAssetProjectRelService.updateDaAssetProjectRel(daAssetProjectRel));
    }

    @Operation(summary = "删除数据资产与项目关联关系")
    @PreAuthorize("@ss.hasPermi('da:assetProjectRel:remove')")
    @Log(title = "log.op.title.da.asset.project.rel", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(daAssetProjectRelService.removeDaAssetProjectRel(Arrays.asList(ids)));
    }

}
