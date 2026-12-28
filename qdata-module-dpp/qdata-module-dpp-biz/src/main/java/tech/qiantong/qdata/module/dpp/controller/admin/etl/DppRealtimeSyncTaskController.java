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
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlNewNodeSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskSaveReqVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncPlanRespVO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppRealtimeSyncSaveReqVO;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlTaskService;
import tech.qiantong.qdata.module.dpp.service.etl.sync.RealtimeSyncPlanner;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Map;

@Tag(name = "整库实时同步")
@RestController
@RequestMapping("/dpp/realtimeSyncTask")
@Validated
public class DppRealtimeSyncTaskController extends BaseController {

    @Resource
    private RealtimeSyncPlanner planner;
    @Resource
    private IDppEtlTaskService taskService;

    @Operation(summary = "保存整库实时同步任务")
    @PreAuthorize("@ss.hasPermi('dpp:realTimeDbSync:add')")
    @Log(title = "log.op.title.dpp.realtimeSync", businessType = BusinessType.INSERT, isSaveRequestData = false, isSaveResponseData = false)
    @PostMapping
    public CommonResult<DppEtlTaskSaveReqVO> add(@Valid @RequestBody DppRealtimeSyncSaveReqVO request) {
        return CommonResult.success(taskService.createDBSyncTask(planner.toTask(request)));
    }

    @Operation(summary = "修改或暂存整库实时同步任务")
    @PreAuthorize("@ss.hasAnyPermi('dpp:realTimeDbSync:add,dpp:realTimeDbSync:edit')")
    @Log(title = "log.op.title.dpp.realtimeSync", businessType = BusinessType.UPDATE, isSaveRequestData = false, isSaveResponseData = false)
    @PutMapping
    public CommonResult<DppEtlTaskSaveReqVO> edit(@Valid @RequestBody DppRealtimeSyncSaveReqVO request,
                                                @RequestParam(defaultValue = "false") boolean localSave) {
        if (request.getId() == null) {
            throw new ServiceException("dpp.sync.task", "任务不存在或当前状态不允许操作");
        }
        DppEtlNewNodeSaveReqVO task = planner.toTask(request);
        return CommonResult.success(localSave ? taskService.localUpdateEtlTask(task) : taskService.updateDBSyncTask(task));
    }

    @Operation(summary = "查询源端与目标端组合能力")
    @PreAuthorize("@ss.hasAnyPermi('dpp:realTimeDbSync:add,dpp:realTimeDbSync:edit,dpp:realTimeDbSync:detail')")
    @GetMapping("/capabilities")
    public CommonResult<Map<String, Object>> capabilities(@RequestParam Long projectId, @RequestParam Long sourceId,
                                                          @RequestParam Long sinkId) {
        return CommonResult.success(planner.capabilities(projectId, sourceId, sinkId));
    }

    @Operation(summary = "只读预检选表、目标映射及主键")
    @PreAuthorize("@ss.hasAnyPermi('dpp:realTimeDbSync:add,dpp:realTimeDbSync:edit')")
    @PostMapping("/preview")
    public CommonResult<DppRealtimeSyncPlanRespVO> preview(@Valid @RequestBody DppRealtimeSyncSaveReqVO request) {
        return CommonResult.success(planner.preview(request));
    }
}
