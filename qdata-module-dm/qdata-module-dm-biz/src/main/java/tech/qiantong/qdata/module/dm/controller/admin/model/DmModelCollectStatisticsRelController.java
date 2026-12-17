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
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelPageReqVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelRespVO;
import tech.qiantong.qdata.module.dm.controller.admin.model.vo.DmModelCollectStatisticsRelSaveReqVO;
import tech.qiantong.qdata.module.dm.convert.model.DmModelCollectStatisticsRelConvert;
import tech.qiantong.qdata.module.dm.dal.dataobject.model.DmModelCollectStatisticsRelDO;
import tech.qiantong.qdata.module.dm.service.model.IDmModelCollectStatisticsRelService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Arrays;
import java.util.List;

/**
 * 逻辑模型-汇总逻辑统计粒度关系Controller
 *
 * @author qdata
 * @date 2026-09-11
 */
@Tag(name = "逻辑模型-汇总逻辑统计粒度关系")
@RestController
@RequestMapping("/dm/model/collectStatisticsRel")
@Validated
public class DmModelCollectStatisticsRelController extends BaseController {
    @Resource
    private IDmModelCollectStatisticsRelService dmModelCollectStatisticsRelService;

    @Operation(summary = "查询逻辑模型-汇总逻辑统计粒度关系列表")
    @GetMapping("/list")
    public CommonResult<PageResult<DmModelCollectStatisticsRelRespVO>> list(DmModelCollectStatisticsRelPageReqVO dmModelCollectStatisticsRel) {
        PageResult<DmModelCollectStatisticsRelDO> page = dmModelCollectStatisticsRelService.getDmModelCollectStatisticsRelPage(dmModelCollectStatisticsRel);
        return CommonResult.success(BeanUtils.toBean(page, DmModelCollectStatisticsRelRespVO.class));
    }

    @Operation(summary = "导出逻辑模型-汇总逻辑统计粒度关系列表")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DmModelCollectStatisticsRelPageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DmModelCollectStatisticsRelDO> list = (List<DmModelCollectStatisticsRelDO>) dmModelCollectStatisticsRelService.getDmModelCollectStatisticsRelPage(exportReqVO).getRows();
        ExcelUtil<DmModelCollectStatisticsRelRespVO> util = new ExcelUtil<>(DmModelCollectStatisticsRelRespVO.class);
        util.exportExcel(response, DmModelCollectStatisticsRelConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入逻辑模型-汇总逻辑统计粒度关系列表")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<DmModelCollectStatisticsRelRespVO> util = new ExcelUtil<>(DmModelCollectStatisticsRelRespVO.class);
        List<DmModelCollectStatisticsRelRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = dmModelCollectStatisticsRelService.importDmModelCollectStatisticsRel(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取逻辑模型-汇总逻辑统计粒度关系详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<DmModelCollectStatisticsRelRespVO> getInfo(@PathVariable("id") Long id) {
        DmModelCollectStatisticsRelDO dmModelCollectStatisticsRelDO = dmModelCollectStatisticsRelService.getDmModelCollectStatisticsRelById(id);
        return CommonResult.success(BeanUtils.toBean(dmModelCollectStatisticsRelDO, DmModelCollectStatisticsRelRespVO.class));
    }

    @Operation(summary = "新增逻辑模型-汇总逻辑统计粒度关系")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody DmModelCollectStatisticsRelSaveReqVO dmModelCollectStatisticsRel) {
        dmModelCollectStatisticsRel.setCreatorId(getUserId());
        dmModelCollectStatisticsRel.setCreateBy(getNickName());
        dmModelCollectStatisticsRel.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelCollectStatisticsRelService.createDmModelCollectStatisticsRel(dmModelCollectStatisticsRel));
    }

    @Operation(summary = "修改逻辑模型-汇总逻辑统计粒度关系")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody DmModelCollectStatisticsRelSaveReqVO dmModelCollectStatisticsRel) {
        dmModelCollectStatisticsRel.setUpdatorId(getUserId());
        dmModelCollectStatisticsRel.setUpdateBy(getNickName());
        dmModelCollectStatisticsRel.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(dmModelCollectStatisticsRelService.updateDmModelCollectStatisticsRel(dmModelCollectStatisticsRel));
    }

    @Operation(summary = "删除逻辑模型-汇总逻辑统计粒度关系")
    @Log(title = "逻辑模型-汇总逻辑统计粒度关系", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dmModelCollectStatisticsRelService.removeDmModelCollectStatisticsRel(Arrays.asList(ids)));
    }

}
