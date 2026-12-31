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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskInstancePageReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskInstanceRespVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlTaskInstanceService;

import javax.annotation.Resource;
import javax.validation.Valid;

@Tag(name = "整库实时同步实例")
@RestController
@RequestMapping("/dpp/allDbSyncTaskInstance")
@PreAuthorize("@ss.hasAnyPermi('dpp:realTimeDbSync:instance,dppSynchronizeTask:instance:query')")
@Validated
public class DppRealtimeSyncInstanceController extends BaseController {

    @Resource
    private IDppEtlTaskInstanceService instanceService;

    // PageParam 的全局默认值为 120，超过其 @Max(100)，此入口使用实例页的默认值。
    @ModelAttribute("query")
    public DppEtlTaskInstancePageReqVO instanceQuery() {
        DppEtlTaskInstancePageReqVO query = new DppEtlTaskInstancePageReqVO();
        query.setPageSize(10);
        return query;
    }

    @Operation(summary = "整库实时实例分页")
    @GetMapping("/list")
    public CommonResult<PageResult<DppEtlTaskInstanceRespVO>> list(@Valid @ModelAttribute("query") DppEtlTaskInstancePageReqVO query) {
        query.setTaskType("5");
        query.setProcessType("1");
        PageResult<DppEtlTaskInstanceDO> instances = instanceService.getDppEtlTaskInstancePage(query);
        return CommonResult.success(BeanUtils.toBean(instances, DppEtlTaskInstanceRespVO.class));
    }

    @Operation(summary = "实例状态、整体指标和表映射")
    @GetMapping({"/{id}", "/metrics/{id}", "/tables/{id}"})
    public CommonResult<DppEtlTaskInstanceRespVO> getInfo(@PathVariable Long id) {
        return CommonResult.success(instanceService.getRealtimeInstance(id));
    }
}
