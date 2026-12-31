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

package tech.qiantong.qdata.module.dpp.controller.admin.etl;

import com.alibaba.fastjson2.JSONObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppShellConfig;
import tech.qiantong.qdata.module.dpp.service.etl.impl.DppShellTaskService;
import tech.qiantong.qdata.module.dpp.service.etl.impl.DppShellDebugService;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dpp/etlTask/shell/{id}")
public class DppShellTaskController extends BaseController {

    @Resource
    private DppShellTaskService tasks;

    @Resource
    private DppShellDebugService debug;

    @PostMapping("/debug")
    public CommonResult<String> debug(@PathVariable Long id, @Valid @RequestBody DppShellConfig config) {
        return CommonResult.success(debug.start(id, getUserId(), config));
    }

    @GetMapping("/debug/{token}")
    public CommonResult<JSONObject> debugStatus(@PathVariable Long id, @PathVariable String token) {
        return CommonResult.success(debug.status(id, getUserId(), token));
    }

    @PostMapping("/check")
    public CommonResult<Boolean> check(@PathVariable Long id, @RequestBody Map<String, String> request) {
        tasks.checkSyntax(id, request.get("script"));
        return CommonResult.success(true);
    }

    @GetMapping("/environment")
    public CommonResult<Map<String, Object>> environment(@PathVariable Long id) {
        return CommonResult.success(tasks.environment(id));
    }

    @PutMapping("/definition")
    public CommonResult<DppEtlTaskSaveReqVO> saveDefinition(@PathVariable Long id,
                                                          @Valid @RequestBody DppShellConfig config) {
        return CommonResult.success(tasks.saveDefinition(id, config));
    }

    @PostMapping("/run")
    public CommonResult<Boolean> run(@PathVariable Long id, @RequestBody(required = false) Map<String, String> overrides) {
        tasks.run(id, overrides, getUserId(), getUsername());
        return CommonResult.success(true);
    }

    @GetMapping("/instances")
    public CommonResult<PageResult<DppEtlTaskInstanceDO>> instances(@PathVariable Long id,
                                                                   @RequestParam(defaultValue = "1") int page) {
        return CommonResult.success(tasks.instances(id, page));
    }

    @GetMapping("/instances/{instanceId}/log")
    public CommonResult<String> instanceLog(@PathVariable Long id, @PathVariable Long instanceId) {
        return CommonResult.success(tasks.instanceLog(id, instanceId));
    }

    @GetMapping("/versions")
    public CommonResult<List<Map<String, Object>>> versions(@PathVariable Long id) {
        return CommonResult.success(tasks.versions(id));
    }

    @GetMapping("/versions/{version}")
    public CommonResult<DppShellConfig> version(@PathVariable Long id, @PathVariable Long version) {
        return CommonResult.success(tasks.version(id, version));
    }

    @PostMapping("/versions/{version}/restore")
    public CommonResult<DppShellConfig> restore(@PathVariable Long id, @PathVariable Long version) {
        DppShellConfig config = tasks.version(id, version);
        tasks.saveDraft(id, config);
        return CommonResult.success(config);
    }
}
