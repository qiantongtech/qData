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

package tech.qiantong.qdata.module.dm.controller.admin.dm;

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
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.common.utils.poi.ExcelUtil;
import tech.qiantong.qdata.module.dm.controller.admin.category.vo.DmCategoryTreeRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dataSection.vo.DmDataSectionRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.dm.vo.DmThemeDomainSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.dm.DmThemeDomainConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.category.DmCategoryCountDO;
import tech.qiantong.qdata.module.dm.dal.dataobject.dm.DmThemeDomainDO;
import tech.qiantong.qdata.module.dm.service.category.IDmCategoryCountService;
import tech.qiantong.qdata.module.dm.service.dm.IDmThemeDomainService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 主题域管理Controller
 *
 * @author FXB
 * @date 2026-03-24
 */
@Tag(name = "主题域管理")
@RestController
@RequestMapping("/dm/themeDomain")
@Validated
public class DmThemeDomainController extends BaseController {
    @Resource
    private IDmCategoryCountService categoryCountService;

    @Resource
    private IDmThemeDomainService dmThemeDomainService;

    @Operation(summary = "查询可用数据板块")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:list')")
    @GetMapping("/dataSectionList")
    public CommonResult<?> dataSectionList(@Parameter(description = "是否同时返回列表总数，默认仅返回类目节点")
            @RequestParam(name = "withTotal", defaultValue = "false") boolean withTotal) {
        List<DmDataSectionRespVO> sections = BeanUtils.toBean(
                dmThemeDomainService.getAvailableDataSections(), DmDataSectionRespVO.class);
        List<DmCategoryCountDO> counts = categoryCountService.countThemeDomains();
        for (DmDataSectionRespVO section : sections) {
            section.setThemeDomainCount(counts.stream()
                    .filter(count -> section.getId().equals(count.getDataSectionId()))
                    .mapToLong(DmCategoryCountDO::getCount).sum());
        }
        return CommonResult.success(withTotal
                ? new DmCategoryTreeRespVO<>(sections, categoryCountService.countThemeDomainRootTotal()) : sections);
    }

    @Operation(summary = "查询主题域管理列表")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:list')")
    @GetMapping("/list")
    public CommonResult<List<DmThemeDomainRespVO>> list(DmThemeDomainPageReqVO dmThemeDomain) {
        List<DmThemeDomainDO> dmThemeDomainList = dmThemeDomainService.getDmThemeDomainList(dmThemeDomain);
        return CommonResult.success(BeanUtils.toBean(dmThemeDomainList, DmThemeDomainRespVO.class));
    }

    @Operation(summary = "导出主题域管理列表")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:export')")
    @Log(title = "主题域管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmThemeDomainPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmThemeDomainDO> list = (List<DmThemeDomainDO>) dmThemeDomainService.getDmThemeDomainPage(exportReqVO).getRows();
        ExcelUtil<DmThemeDomainRespVO> util = new ExcelUtil<>(DmThemeDomainRespVO.class);
        util.exportExcel(response, DmThemeDomainConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入主题域管理列表")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:import')")
    @Log(title = "主题域管理", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmThemeDomainRespVO> util = new ExcelUtil<>(DmThemeDomainRespVO.class);
        List<DmThemeDomainRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmThemeDomainService.importDmThemeDomain(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取主题域管理详细信息")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DmThemeDomainRespVO> getInfo(@PathVariable("id") Long id) {
        DmThemeDomainDO dmThemeDomainDO = dmThemeDomainService.getDmThemeDomainById(id);
        return CommonResult.success(BeanUtils.toBean(dmThemeDomainDO, DmThemeDomainRespVO.class));
    }

    @Operation(summary = "新增主题域管理")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:add')")
    @Log(title = "主题域管理", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmThemeDomainSaveReqVO dmThemeDomain) {
        dmThemeDomain.setCreatorId(getUserId());
        dmThemeDomain.setCreateBy(getNickName());
        dmThemeDomain.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmThemeDomainService.createDmThemeDomain(dmThemeDomain));
    }

    @Operation(summary = "修改主题域管理")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:edit')")
    @Log(title = "主题域管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmThemeDomainSaveReqVO dmThemeDomain) {
        dmThemeDomain.setUpdatorId(getUserId());
        dmThemeDomain.setUpdateBy(getNickName());
        dmThemeDomain.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmThemeDomainService.updateDmThemeDomain(dmThemeDomain));
    }

    @Operation(summary = "删除主题域管理")
    @PreAuthorize("@ss.hasPermi('dm:themeDomain:remove')")
    @Log(title = "主题域管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmThemeDomainService.removeDmThemeDomain(Arrays.asList(ids)));
    }

}
