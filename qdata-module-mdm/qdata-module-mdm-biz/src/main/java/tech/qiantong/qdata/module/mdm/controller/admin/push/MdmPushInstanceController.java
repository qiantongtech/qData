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

package tech.qiantong.qdata.module.mdm.controller.admin.push;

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
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstancePageReqVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceRespVO;
import tech.qiantong.qdata.module.mdm.controller.admin.push.vo.MdmPushInstanceSaveReqVO;
import tech.qiantong.qdata.module.mdm.convert.push.MdmPushInstanceConvert;
import tech.qiantong.qdata.module.mdm.dal.dataobject.push.MdmPushInstanceDO;
import tech.qiantong.qdata.module.mdm.service.push.IMdmPushInstanceService;

/**
 * 主数据推送-实例Controller
 *
 * @author FXB
 * @date 2026-05-22
 */
@Tag(name = "主数据推送-实例")
@RestController
@RequestMapping("/mdm/pushInstance")
@Validated
public class MdmPushInstanceController extends BaseController {
    @Resource
    private IMdmPushInstanceService mdmPushInstanceService;

    @Operation(summary = "查询主数据推送-实例列表")
    @GetMapping("/list")
    public CommonResult<PageResult<MdmPushInstanceRespVO>> list(MdmPushInstancePageReqVO mdmPushInstance) {
        PageResult<MdmPushInstanceDO> page = mdmPushInstanceService.getMdmPushInstancePage(mdmPushInstance);
        return CommonResult.success(BeanUtils.toBean(page, MdmPushInstanceRespVO.class));
    }

    @Operation(summary = "导出主数据推送-实例列表")
    @Log(title = "主数据推送-实例", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MdmPushInstancePageReqVO exportReqVO) {
        exportReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<MdmPushInstanceDO> list = (List<MdmPushInstanceDO>) mdmPushInstanceService.getMdmPushInstancePage(exportReqVO)
                .getRows();
        ExcelUtil<MdmPushInstanceRespVO> util = new ExcelUtil<>(MdmPushInstanceRespVO.class);
        util.exportExcel(response, MdmPushInstanceConvert.INSTANCE.convertToRespVOList(list), "应用管理数据");
    }

    @Operation(summary = "导入主数据推送-实例列表")
    @Log(title = "主数据推送-实例", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<MdmPushInstanceRespVO> util = new ExcelUtil<>(MdmPushInstanceRespVO.class);
        List<MdmPushInstanceRespVO> importExcelList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = mdmPushInstanceService.importMdmPushInstance(importExcelList, updateSupport, operName);
        return success(message);
    }

    @Operation(summary = "获取主数据推送-实例详细信息")
    @GetMapping(value = "/{id}")
    public CommonResult<MdmPushInstanceRespVO> getInfo(@PathVariable("id") Long id) {
        MdmPushInstanceDO mdmPushInstanceDO = mdmPushInstanceService.getMdmPushInstanceById(id);
        return CommonResult.success(BeanUtils.toBean(mdmPushInstanceDO, MdmPushInstanceRespVO.class));
    }

    @Operation(summary = "新增主数据推送-实例")
    @Log(title = "主数据推送-实例", businessType = BusinessType.INSERT)
    @PostMapping
    public CommonResult<Long> add(@Valid @RequestBody MdmPushInstanceSaveReqVO mdmPushInstance) {
        mdmPushInstance.setCreatorId(getUserId());
        mdmPushInstance.setCreateBy(getNickName());
        mdmPushInstance.setCreateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushInstanceService.createMdmPushInstance(mdmPushInstance));
    }

    @Operation(summary = "修改主数据推送-实例")
    @Log(title = "主数据推送-实例", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody MdmPushInstanceSaveReqVO mdmPushInstance) {
        mdmPushInstance.setUpdatorId(getUserId());
        mdmPushInstance.setUpdateBy(getNickName());
        mdmPushInstance.setUpdateTime(DateUtil.date());
        return CommonResult.toAjax(mdmPushInstanceService.updateMdmPushInstance(mdmPushInstance));
    }

    @Operation(summary = "删除主数据推送-实例")
    @Log(title = "主数据推送-实例", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(mdmPushInstanceService.removeMdmPushInstance(Arrays.asList(ids)));
    }

}
