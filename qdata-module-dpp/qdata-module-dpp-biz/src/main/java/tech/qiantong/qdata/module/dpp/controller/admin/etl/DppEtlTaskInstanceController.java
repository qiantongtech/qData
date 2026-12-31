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

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;


import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlNodeInstanceService;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlTaskInstanceService;

/**
 * Data Integration Task Instance Controller
 *
 * @author qdata
 * @date 2025-02-13
 */
@Tag(name = "数据集成任务实例")
@RestController
@RequestMapping("/dpp/etlTaskInstance")
@Validated
public class DppEtlTaskInstanceController extends BaseController {
    @Resource
    private IDppEtlTaskInstanceService dppEtlTaskInstanceService;

    @Resource
    private IDppEtlNodeInstanceService dppEtlNodeInstanceService;

    /** 按任务实例编号暂停对应的 SeaTunnel 作业。 */
    @Operation(summary = "暂停实时整库同步任务实例")
    @Log(title = "log.op.title.dpp.syncInstance", businessType = BusinessType.UPDATE, isSaveRequestData = false, isSaveResponseData = false)
    @PostMapping("/pauseDBSyncTask/{id}")
    public CommonResult<Void> pauseDBSyncTask(@PathVariable("id") Long id) {
        if (!Boolean.TRUE.equals(dppEtlTaskInstanceService.pauseDBSyncTask(id))) {
            return CommonResult.error(500, "暂停任务失败");
        }
        return CommonResult.success(null);
    }

    /** 按任务实例编号恢复原 SeaTunnel 作业及其状态。 */
    @Operation(summary = "恢复实时整库同步任务实例")
    @Log(title = "log.op.title.dpp.syncInstance", businessType = BusinessType.UPDATE, isSaveRequestData = false, isSaveResponseData = false)
    @PostMapping("/resumeDBSyncTask/{id}")
    public CommonResult<Void> resumeDBSyncTask(@PathVariable("id") Long id) {
        if (!Boolean.TRUE.equals(dppEtlTaskInstanceService.resumeDBSyncTask(id))) {
            return CommonResult.error(500, "恢复任务失败");
        }
        return CommonResult.success(null);
    }

    @Operation(summary = "停止任务实例")
    @Log(title = "log.op.title.dpp.syncInstance", businessType = BusinessType.UPDATE, isSaveRequestData = false, isSaveResponseData = false)
    @PostMapping("/stopDBSyncTask/{id}")
    public CommonResult<Void> stopDBSyncTask(@PathVariable("id") Long id) {
        if (!Boolean.TRUE.equals(dppEtlTaskInstanceService.stopDBSyncTask(id))) {
            return CommonResult.error(500, "停止任务失败");
        }
        return CommonResult.success(null);
    }


    @Operation(summary = "查询数据集成任务实例列表")
//    @PreAuthorize("@ss.hasPermi('dpp:etlTaskInstance:list')")
    @GetMapping("/list")
    public CommonResult<PageResult<DppEtlTaskInstanceRespVO>> list(DppEtlTaskInstancePageReqVO dppEtlTaskInstance,
                                                                   @RequestParam(required = false) Integer pageSize) {
        if ("5".equals(dppEtlTaskInstance.getTaskType()) && "1".equals(dppEtlTaskInstance.getProcessType()) && pageSize == null) {
            dppEtlTaskInstance.setPageSize(10);
        }
        if (StringUtils.isBlank(dppEtlTaskInstance.getTaskType())) {
            dppEtlTaskInstance.setTaskType("1");//Default offline data integration
        }
        PageResult<DppEtlTaskInstanceDO> page = dppEtlTaskInstanceService.getDppEtlTaskInstancePage(dppEtlTaskInstance);
        return CommonResult.success(BeanUtils.toBean(page, DppEtlTaskInstanceRespVO.class));
    }



    @Operation(summary = "查询作业实例详情")
    @PreAuthorize("@ss.hasAnyPermi('dpp:jobInstance:list,dpp:job:instance:list')")
    @GetMapping("/jobDetail/{taskInstanceId}")
    public CommonResult<DppEtlJobInstanceDetailRespVO> jobDetail(@PathVariable Long taskInstanceId) {
        return CommonResult.success(dppEtlTaskInstanceService.getJobInstanceDetail(taskInstanceId));
    }

    @Operation(summary = "获取数据集成任务实例详细信息")
//    @PreAuthorize("@ss.hasPermi('dpp:etlTaskInstance:query')")
    @GetMapping(value = "/{id}")
    public CommonResult<DppEtlTaskInstanceRespVO> getInfo(@PathVariable("id") Long id) {
        DppEtlTaskInstanceDO dppEtlTaskInstanceDO = dppEtlTaskInstanceService.getDppEtlTaskInstanceById(id);
        return CommonResult.success(BeanUtils.toBean(dppEtlTaskInstanceDO, DppEtlTaskInstanceRespVO.class));
    }





    @Operation(summary = "获取数据集成任务实例列表")
    @GetMapping("/treeList")
    public CommonResult<PageResult<DppEtlTaskInstanceTreeListRespVO>> treeList(DppEtlTaskInstanceTreeListReqVO dppEtlTaskInstance) {
        return CommonResult.success(dppEtlTaskInstanceService.treeList(dppEtlTaskInstance));
    }

    @Operation(summary = "获取子任务列表")
    @GetMapping("/subNodeList")
    public CommonResult<List<DppEtlTaskInstanceTreeListRespVO>> subNodelist(@RequestParam Long taskInstanceId, @RequestParam Long nodeInstanceId) {
        return CommonResult.success(dppEtlTaskInstanceService.subNodelist(taskInstanceId, nodeInstanceId));
    }

    @Operation(summary = "获取正在运行的实例")
    @GetMapping("/getRunTaskInstance")
    public CommonResult<DppEtlRunTaskInstanceRespVO> getRunTaskInstance(@RequestParam Long taskId,
            @RequestParam(required = false) String startTime, @RequestParam(required = false) Long triggerCode,
            @RequestParam(required = false) Long afterInstanceId) {
        // 旧编辑器只能给出提交前的实例 ID，无法确认本次运行。
        if (afterInstanceId != null && triggerCode == null) {
            return CommonResult.success(null);
        }
        DppEtlTaskInstanceDO instance = dppEtlTaskInstanceService.getRunTaskInstance(taskId, startTime, triggerCode);
        if (instance == null) {
            return CommonResult.success(null);
        }
        return CommonResult.success(new DppEtlRunTaskInstanceRespVO(instance.getId(), instance.getStatus()));
    }

    @Operation(summary = "查询 Python 运行实例的节点输出")
    @GetMapping("/pythonOutputs/{id}")
    public CommonResult<Map<String, String>> getPythonOutputs(@PathVariable("id") Long id) {
        return CommonResult.success(dppEtlTaskInstanceService.getPythonOutputs(id));
    }

    @Operation(summary = "通过实例id获取格式化日志详情")
    @GetMapping("/getLogByTaskInstanceId")
    public CommonResult<DppEtlTaskInstanceLogDetailRespVO> getLogByTaskInstanceId(@RequestParam Long taskInstanceId) {
        return CommonResult.success(dppEtlTaskInstanceService.getLogDetailByTaskInstanceId(taskInstanceId));
    }

    @Operation(summary = "通过作业实例id获取平铺汇总日志")
    @PreAuthorize("@ss.hasAnyPermi('dpp:jobInstance:list,dpp:job:instance:list')")
    @GetMapping("/getJobLogByTaskInstanceId")
    public CommonResult<DppEtlTaskInstanceLogDetailRespVO> getJobLogByTaskInstanceId(
            @RequestParam Long taskInstanceId, @RequestParam(required = false) Long jobInstanceId,
            @RequestParam(required = false) Long nodeInstanceId) {
        if (jobInstanceId != null || nodeInstanceId != null) {
            return CommonResult.success(dppEtlTaskInstanceService.getJobNodeLog(jobInstanceId, nodeInstanceId, taskInstanceId));
        }
        return CommonResult.success(dppEtlTaskInstanceService.getJobLogDetailByTaskInstanceId(taskInstanceId));
    }


    @RequestMapping(value = "/downloadLog", method = RequestMethod.POST)
    @Operation(summary = "下载日志文件")
    @Log(title = "log.op.title.dpp.instanceLog", businessType = BusinessType.EXPORT, isSaveRequestData = false, isSaveResponseData = false)
    public void downloadLog(HttpServletResponse response, Long taskInstanceId, String name) {
        try {
            String log = dppEtlTaskInstanceService.getLogByTaskInstanceId(taskInstanceId);
            response.setContentType("application/octet-stream");
            response.setHeader("Content-Disposition", "attachment;filename=" + name + ".log");

            // 将日志文本按 UTF-8 写入下载文件。
            try (OutputStream out = response.getOutputStream()) {
                out.write(log.getBytes(StandardCharsets.UTF_8));
            }
        } catch (ServiceException e) {
            // 尚未写入文件时，统一异常处理会返回业务提示，供通用下载组件直接展示。
            throw e;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.setContentType("text/plain;charset=UTF-8");
                response.getWriter().write("日志暂时无法下载，请稍后重试。");
            } catch (IOException ioException) {
                logger.error("写入错误信息失败", ioException);
            }
        }
    }

    @PreAuthorize("@ss.hasAnyPermi('dpp:jobInstance:list,dpp:job:instance:list')")
    @RequestMapping(value = "/downloadJobLog", method = RequestMethod.POST)
    @Operation(summary = "下载作业平铺汇总日志")
    public void downloadJobLog(HttpServletResponse response, Long taskInstanceId, String name,
                               Long jobInstanceId, Long nodeInstanceId) {
        try {
            DppEtlTaskInstanceLogDetailRespVO detail = jobInstanceId != null || nodeInstanceId != null
                    ? dppEtlTaskInstanceService.getJobNodeLog(jobInstanceId, nodeInstanceId, taskInstanceId)
                    : dppEtlTaskInstanceService.getJobLogDetailByTaskInstanceId(taskInstanceId);
            response.setContentType("application/octet-stream");
            String downloadName = StringUtils.isBlank(name) ? detail.getTaskName() : name;
            response.setHeader("Content-Disposition", "attachment;filename=" + downloadName + ".log");
            try (InputStream in = new ByteArrayInputStream(detail.getLog().getBytes("UTF-8"));
                 OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = in.read(buffer)) != -1) {
                    out.write(buffer, 0, length);
                }
            }
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
            try {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("文件下载失败：" + e.getMessage());
            } catch (IOException ioException) {
                logger.error("写入错误信息失败", ioException);
            }
        }
    }

    @Operation(summary = "根据任务实例id获取数据集成任务详细信息")
    @GetMapping(value = "/getTaskInfo/{id}")
    public CommonResult<DppEtlTaskUpdateQueryRespVO> getTaskInfo(@PathVariable("id") Long id) {
        return CommonResult.success(dppEtlTaskInstanceService.getTaskInfo(id));
    }

    @Operation(summary = "获取数据集成任务实例统计")
    @GetMapping("/statistics")
    public CommonResult<DppEtlTaskInstanceStatisticsRespVO> statistics(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String projectCode,
            @RequestParam(required = false) Long taskId,
            @RequestParam(required = false, defaultValue = "1") String taskType,
            @RequestParam(required = false) String processType) {
        return CommonResult.success(dppEtlTaskInstanceService.getStatistics(projectId, projectCode, taskId, taskType, processType));
    }


    @Operation(summary = "通过任务实例 ID 获取日志详情")
    @PostMapping("/getLog/{id}")
    public CommonResult<DppEtlTaskInstanceLogDetailRespVO> getLog(@PathVariable("id") Long taskInstanceId) {
        return CommonResult.success(dppEtlTaskInstanceService.getTaskInstanceLog(taskInstanceId));
    }

}
