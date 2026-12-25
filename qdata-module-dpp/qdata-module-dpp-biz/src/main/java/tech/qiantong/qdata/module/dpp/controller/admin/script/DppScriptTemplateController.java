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
package tech.qiantong.qdata.module.dpp.controller.admin.script;

import java.util.Map;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.module.dpp.controller.admin.script.vo.*;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.module.dpp.service.script.IDppScriptTemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.List;

@Tag(name = "脚本模板")
@RestController
@RequestMapping("/dpp/scriptTemplate")
public class DppScriptTemplateController extends BaseController {

    @Resource
    private IDppScriptTemplateService templateService;

    @Operation(summary = "分页查询脚本模板")
    @GetMapping("/list")
    public CommonResult<PageResult<DppScriptTemplateRespVO>> list(DppScriptTemplatePageReqVO query) {
        return CommonResult.success(templateService.list(query));
    }

    @Operation(summary = "详情脚本模板")
    @GetMapping("/{id}")
    public CommonResult<DppScriptTemplateRespVO> detail(@RequestParam String projectCode, @PathVariable Long id) {
        return CommonResult.success(templateService.detail(projectCode, id));
    }

    @Operation(summary = "新增脚本模板（默认禁用）")
    @PostMapping
    public CommonResult<Long> create(@RequestBody DppScriptTemplateSaveReqVO request) {
        return CommonResult.success(templateService.create(request));
    }

    @Operation(summary = "修改脚本模板")
    @PutMapping
    public CommonResult<Integer> updateTemplate(@RequestBody DppScriptTemplateSaveReqVO request) {
        return CommonResult.toAjax(templateService.updateTemplate(request));
    }

    @Operation(summary = "批量启用脚本模板")
    @PutMapping("/enable")
    public CommonResult<Boolean> enable(@RequestParam String projectCode, @RequestBody List<Long> ids) {
        return CommonResult.toAjax(templateService.enable(projectCode, ids));
    }

    @Operation(summary = "批量禁用脚本模板")
    @PutMapping("/disable")
    public CommonResult<Boolean> disable(@RequestParam String projectCode, @RequestBody List<Long> ids) {
        return CommonResult.toAjax(templateService.disable(projectCode, ids));
    }

    @Operation(summary = "批量删除脚本模板")
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> removeTemplates(@RequestParam String projectCode, @PathVariable List<Long> ids) {
        return CommonResult.toAjax(templateService.removeTemplates(projectCode, ids));
    }

    @Operation(summary = "执行当前脚本一次")
    @PostMapping("/run")
    public CommonResult<String> run(@RequestBody DppScriptTemplateRunReqVO request) {
        return CommonResult.success(templateService.runOnce(request, getUserId()));
    }

    @Operation(summary = "查看本次执行状态")
    @GetMapping("/run/{runId}")
    public CommonResult<Map<String, Object>> runStatus(@RequestParam String projectCode, @PathVariable String runId) {
        return CommonResult.success(templateService.runStatus(projectCode, getUserId(), runId));
    }

    @Operation(summary = "查看本次执行日志")
    @GetMapping("/run/{runId}/log")
    public CommonResult<String> runLog(@RequestParam String projectCode, @PathVariable String runId) {
        return CommonResult.success(templateService.runLog(projectCode, getUserId(), runId));
    }

    @Operation(summary = "停止本次执行")
    @PutMapping("/run/{runId}/stop")
    public CommonResult<Boolean> stopRun(@RequestParam String projectCode, @PathVariable String runId) {
        templateService.stopRun(projectCode, getUserId(), runId);
        return CommonResult.success(true);
    }
}
