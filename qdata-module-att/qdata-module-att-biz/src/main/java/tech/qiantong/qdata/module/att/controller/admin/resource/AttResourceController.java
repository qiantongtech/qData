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

package tech.qiantong.qdata.module.att.controller.admin.resource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceAvailableRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceClassRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceDetailRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourcePageReqVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceVersionRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceSaveReqVO;
import tech.qiantong.qdata.module.att.convert.resource.AttResourceConvert;
import tech.qiantong.qdata.module.att.dal.dataobject.resource.AttResourceDO;
import tech.qiantong.qdata.module.att.service.resource.IAttResourceService;
import tech.qiantong.qdata.module.att.service.resource.impl.AttResourceCatalog;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourcePersonRespVO;
import tech.qiantong.qdata.module.att.controller.admin.resource.vo.AttResourceTaskRespVO;

import tech.qiantong.qdata.module.att.service.resource.IAttResourceFileService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import java.util.Arrays;

@Tag(name = "资源")
@RestController
@RequestMapping("/att/resource")
@Validated
public class AttResourceController extends BaseController {

    @Resource
    private IAttResourceService resourceService;

    @Resource
    private IAttResourceFileService files;

    @Resource
    private AttResourceCatalog catalog;

    @Operation(summary = "查询资源分页")
    @PreAuthorize("@ss.hasPermi('att:resource:list')")
    @GetMapping({"/page", "/list"})
    public CommonResult<PageResult<AttResourceRespVO>> list(@Valid AttResourcePageReqVO reqVO) {
        PageResult<AttResourceDO> page = resourceService.getAttResourcePage(reqVO);
        List<AttResourceRespVO> rows = AttResourceConvert.INSTANCE.convertToRespVOList(page.getRows());
        catalog.enrich(rows);
        return CommonResult.success(new PageResult<>(rows, page.getTotal()));
    }

    @Operation(summary = "查询资源详情")
    @PreAuthorize("@ss.hasPermi('att:resource:query')")
    @GetMapping("/{id}")
    public CommonResult<AttResourceDetailRespVO> getInfo(@PathVariable("id") Long id) {
        return CommonResult.success(files.detail(id));
    }

    @Operation(summary = "新增资源")
    @PreAuthorize("@ss.hasPermi('att:resource:add')")
    @Log(title = "资源", businessType = BusinessType.INSERT)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CommonResult<Long> add(@Valid @RequestPart("resource") AttResourceSaveReqVO reqVO,
                                  @RequestPart(value = "file", required = false) MultipartFile file,
                                  @RequestParam(value = "changeNote", required = false) @Size(max = 512) String changeNote) {
        return CommonResult.success(files.create(reqVO, file, changeNote));
    }

    @Operation(summary = "上传资源新版本")
    @PreAuthorize("@ss.hasPermi('att:resource:edit')")
    @Log(title = "资源版本", businessType = BusinessType.INSERT)
    @PostMapping(value = "/{id}/version", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CommonResult<AttResourceVersionRespVO> uploadVersion(@PathVariable("id") Long id,
            @RequestPart("file") MultipartFile file,
            @RequestParam(value = "changeNote", required = false) @Size(max = 512) String changeNote) {
        return CommonResult.success(files.uploadVersion(id, file, changeNote));
    }

    @Operation(summary = "下载资源版本")
    @PreAuthorize("@ss.hasPermi('att:resource:download')")
    @GetMapping("/version/{id}/download")
    public void download(@PathVariable("id") Long id, HttpServletResponse response) {
        files.download(id, response);
    }

    @Operation(summary = "查看 JAR 实现类")
    @PreAuthorize("@ss.hasPermi('att:resource:query')")
    @GetMapping("/version/{id}/classes")
    public CommonResult<List<AttResourceClassRespVO>> classes(@PathVariable("id") Long id) {
        return CommonResult.success(files.listClasses(id));
    }

    @Operation(summary = "查询项目可用资源")
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/available")
    public CommonResult<AttResourceAvailableRespVO> available(@RequestParam("projectId") Long projectId,
            @RequestParam(value = "engineType", required = false) String engineType,
            @RequestParam(value = "usageType", required = false) String usageType) {
        return CommonResult.success(files.available(projectId, engineType, usageType));
    }

    @Operation(summary = "修改资源")
    @PreAuthorize("@ss.hasPermi('att:resource:edit')")
    @Log(title = "资源", businessType = BusinessType.UPDATE)
    @PutMapping
    public CommonResult<Integer> edit(@Valid @RequestBody AttResourceSaveReqVO reqVO) {
        return CommonResult.toAjax(files.save(reqVO, null));
    }

    @Operation(summary = "保存资源及替换文件")
    @PreAuthorize("@ss.hasPermi('att:resource:edit')")
    @Log(title = "资源", businessType = BusinessType.UPDATE)
    @PostMapping(value = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CommonResult<Integer> save(@Valid @RequestPart("resource") AttResourceSaveReqVO reqVO,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        return CommonResult.toAjax(files.save(reqVO, file));
    }

    @Operation(summary = "检查可启用或禁用的资源")
    @PreAuthorize("@ss.hasPermi('att:resource:edit')")
    @PostMapping("/status-check/{enabled}")
    public CommonResult<Map<String, Object>> checkStatus(@PathVariable boolean enabled,
            @RequestBody @Size(min = 1, max = 100) List<@javax.validation.constraints.NotNull @javax.validation.constraints.Positive Long> ids) {
        return CommonResult.success(resourceService.checkStatus(ids, enabled));
    }

    @Operation(summary = "启用或禁用资源")
    @PreAuthorize("@ss.hasPermi('att:resource:edit')")
    @Log(title = "资源状态", businessType = BusinessType.UPDATE)
    @PutMapping("/status/{enabled}")
    public CommonResult<Integer> status(@PathVariable boolean enabled,
            @RequestBody @Size(min = 1, max = 100) List<@javax.validation.constraints.NotNull @javax.validation.constraints.Positive Long> ids) {
        return CommonResult.success(resourceService.setStatus(ids, enabled));
    }

    @Operation(summary = "查询可选责任人")
    @PreAuthorize("@ss.hasAnyPermi('att:resource:add,att:resource:edit')")
    @GetMapping("/owners")
    public CommonResult<List<AttResourcePersonRespVO>> owners(@RequestParam(required = false) Long projectId,
            @RequestParam(required = false) @Size(max = 128) String search) {
        return CommonResult.success(catalog.owners(projectId, search));
    }

    @Operation(summary = "查看引用任务详情")
    @PreAuthorize("@ss.hasPermi('att:resource:query')")
    @GetMapping("/{id}/tasks/{taskId}")
    public CommonResult<AttResourceTaskRespVO> task(@PathVariable Long id, @PathVariable Long taskId) {
        resourceService.getAttResourceById(id);
        return CommonResult.success(catalog.task(id, taskId));
    }

    @Operation(summary = "检查可删除的资源")
    @PreAuthorize("@ss.hasPermi('att:resource:remove')")
    @PostMapping("/delete-check")
    public CommonResult<List<Long>> checkDelete(
            @RequestBody @Size(min = 1, max = 100) List<@javax.validation.constraints.NotNull @javax.validation.constraints.Positive Long> ids) {
        return CommonResult.success(files.checkDelete(ids));
    }

    @Operation(summary = "删除资源")
    @PreAuthorize("@ss.hasPermi('att:resource:remove')")
    @Log(title = "资源", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable("ids") Long[] ids) {
        return CommonResult.success(files.deleteResources(Arrays.asList(ids)));
    }
    @Operation(summary = "删除资源版本")
    @PreAuthorize("@ss.hasPermi('att:resource:remove')")
    @Log(title = "资源版本", businessType = BusinessType.DELETE)
    @DeleteMapping("/version/{id}")
    public CommonResult<Integer> removeVersion(@PathVariable("id") Long id) {
        return CommonResult.toAjax(files.deleteVersion(id));
    }
}
