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

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.Arrays;

import java.util.List;
import java.util.Map;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.annotation.Log;
import tech.qiantong.qdata.common.core.controller.BaseController;
import tech.qiantong.qdata.common.core.domain.CommonResult;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.BusinessType;
import tech.qiantong.qdata.common.database.utils.AesEncryptUtil;
import tech.qiantong.qdata.common.utils.object.BeanUtils;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlCompileCheckReqDTO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;
import tech.qiantong.qdata.module.dpp.service.etl.IDppEtlTaskService;
import tech.qiantong.qdata.module.dpp.service.etl.impl.PythonDebugService;
import tech.qiantong.qdata.module.dpp.utils.TaskConverter;

/**
 * Data Integration Task Controller
 *
 * @author qdata
 * @date 2025-02-13
 */
@Tag(name = "数据集成任务")
@RestController
@RequestMapping("/dpp/etlTask")
@Validated
public class DppEtlTaskController extends BaseController {
    @Resource
    private IDppEtlTaskService dppEtlTaskService;

    @Resource
    private PythonDebugService pythonDebugService;

    @Operation(summary = "分页查询 Python 离线脚本版本")
    @GetMapping("/{id}/python/versions")
    public CommonResult<PageResult<PythonVersionRespVO>> pythonVersions(
            @PathVariable("id") Long id,
            @RequestParam(value = "pageNum", defaultValue = "1") @Min(1) Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") @Min(1) @Max(100) Integer pageSize) {
        PageParam page = new PageParam();
        page.setPageNum(pageNum);
        page.setPageSize(pageSize);
        return CommonResult.success(dppEtlTaskService.getPythonVersionPage(id, page));
    }

    @Operation(summary = "查看 Python 离线脚本版本")
    @GetMapping("/{id}/python/versions/{versionNo}")
    public CommonResult<PythonVersionRespVO> pythonVersion(@PathVariable("id") Long id,
                                                           @PathVariable("versionNo") @Min(1) int versionNo) {
        return CommonResult.success(dppEtlTaskService.getPythonVersion(id, versionNo));
    }

    @Operation(summary = "试运行当前 Python 离线脚本")
    @PostMapping("/{id}/debug")
    public CommonResult<PythonDebugRespVO> debug(@PathVariable("id") Long id,
                                                @Valid @RequestBody PythonDebugReqVO request) {
        return CommonResult.success(pythonDebugService.start(id, getUserId(), request));
    }

    @Operation(summary = "查询本人最近一次 Python 试运行")
    @GetMapping("/{id}/debug/latest")
    public CommonResult<PythonDebugRespVO> latestDebug(@PathVariable("id") Long id) {
        return CommonResult.success(pythonDebugService.latest(id, getUserId()));
    }

    @Operation(summary = "停止本次 Python 试运行")
    @PostMapping("/{id}/debug/{debugId}/stop")
    public CommonResult<PythonDebugRespVO> stopDebug(@PathVariable("id") Long id,
                                                    @PathVariable("debugId") String debugId) {
        return CommonResult.success(pythonDebugService.stop(id, getUserId(), debugId));
    }

    @Operation(summary = "查询本次 Python 调试日志与节点输出")
    @GetMapping("/{id}/debug/{debugId}/log")
    public CommonResult<PythonDebugLogRespVO> debugLog(@PathVariable("id") Long id,
                                                      @PathVariable("debugId") String debugId,
                                                      @RequestParam(defaultValue = "0") int offset,
                                                      @RequestParam(defaultValue = "500") int limit) {
        return CommonResult.success(pythonDebugService.logPage(id, getUserId(), debugId, offset, limit));
    }

    @Operation(summary = "查询本人的 Python 试运行状态")
    @GetMapping("/{id}/debug/{debugId}")
    public CommonResult<PythonDebugRespVO> debugStatus(@PathVariable("id") Long id,
                                                      @PathVariable("debugId") String debugId) {
        return CommonResult.success(pythonDebugService.status(id, getUserId(), debugId));
    }

    @Operation(summary = "校验 TDengine Topic 消费组是否已被有效实时任务使用")
    @GetMapping("/checkTdengineConsumerGroup")
    public CommonResult<Boolean> checkTdengineConsumerGroup(
            @RequestParam Long datasourceId,
            @RequestParam String topic,
            @RequestParam String groupId,
            @RequestParam(required = false) Long taskId) {
        if (!groupId.matches("^[A-Za-z0-9._-]{1,128}$")) {
            throw new IllegalArgumentException("消费组 ID 格式不正确");
        }
        return CommonResult.success(
                dppEtlTaskService.existsTdengineConsumerGroup(datasourceId, topic, groupId, taskId));
    }

    @Operation(summary = "查询数据集成任务列表")
    //    @PreAuthorize("@ss.hasPermi('dpp:etlTask:list')")
    @GetMapping("/getDppEtlTaskPage")
    public CommonResult<PageResult<DppEtlTaskRespVO>> getDppEtlTaskPageList(DppEtlTaskPageReqVO dppEtlTask) {
        if (StringUtils.isBlank(dppEtlTask.getType())) {
            dppEtlTask.setType("1");//Default offline data integration
        }
        return CommonResult.success(dppEtlTaskService.getDppEtlTaskPageList(dppEtlTask));
    }

    @Operation(summary = "获取数据集成任务统计")
    @GetMapping("/statistics")
    public CommonResult<DppEtlTaskStatisticsRespVO> statistics(
            @Parameter(description = "项目 ID", required = true) @RequestParam Long projectId,
            @Parameter(description = "项目编码", required = true) @RequestParam String projectCode,
            @Parameter(description = "业务任务类型：1 数据集成，3 数据开发") @RequestParam(defaultValue = "1") String taskType,
            @Parameter(description = "处理类型： BATCH：离线 STREAM:实时", required = true) @RequestParam String processType) {
        return CommonResult.success(dppEtlTaskService.getStatistics(projectId, projectCode, taskType, processType));
    }


    @Operation(summary = "删除数据集成任务")
    //    @PreAuthorize("@ss.hasPermi('dpp:etlTask:remove')")
    @Log(title = "数据集成任务", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public CommonResult<Integer> remove(@PathVariable Long[] ids) {
        return CommonResult.toAjax(dppEtlTaskService.removeDppEtlTask(Arrays.asList(ids)));
    }


    @Operation(summary = "校验批量删除")
    @GetMapping("/batchDeleteCheck/{ids}")
    public CommonResult<Map<String, Object>> checkBatchDelete(@PathVariable Long[] ids) {
        return CommonResult.success(dppEtlTaskService.checkBatchDelete(Arrays.asList(ids)));
    }

    /**
     * 2025-06-18 revision, this is the historical version
     *
     * @param dppEtlNewNodeSaveReqVO
     * @return
     */
    @Operation(summary = "新增节点")
    @PostMapping("/createProcessDefinitionEx")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult createProcessDefinition(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        decryptDevelopTaskSql(dppEtlNewNodeSaveReqVO);
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getType())) {
            dppEtlNewNodeSaveReqVO.setType("1");//Default offline data integration
        }
        DppEtlTaskSaveReqVO result = dppEtlTaskService.createProcessDefinition(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    @Operation(summary = "上下线-任务")
    @PostMapping("/updateReleaseJobTask")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult updateReleaseJobTask(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        Map<String, Object> result = dppEtlTaskService.updateReleaseJobTask(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    @Operation(summary = "上下线-调度")
    @PostMapping("/updateReleaseSchedule")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult updateReleaseSchedule(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        Map<String, Object> result = dppEtlTaskService.updateReleaseSchedule(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    @Operation(summary = "修改调度cron表达式")
    @PostMapping("/releaseTaskCrontab")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult releaseTaskCrontab(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        Map<String, Object> result = dppEtlTaskService.releaseTaskCrontab(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    @Operation(summary = "新增数据集成节点-获取唯一健")
    //    @PreAuthorize("@ss.hasPermi('dpp:etlTask:add')")
    @GetMapping("/getNodeUniqueKey")
    public CommonResult<Long> getNodeUniqueKey(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        return CommonResult.success(dppEtlTaskService.getNodeUniqueKey(dppEtlNewNodeSaveReqVO));
    }

    @Operation(summary = "获取数据集成任务详细信息")
    //    @PreAuthorize("@ss.hasPermi('dpp:etlTask:query')")
    @GetMapping(value = "/updateQuery/{id}")
    public CommonResult<DppEtlTaskUpdateQueryRespVO> getuUpdateQueryInfo(@PathVariable("id") Long id) {
        return CommonResult.success(dppEtlTaskService.getuUpdateQueryInfo(id));
    }


    @Operation(summary = "重命名数据开发任务")
    @PostMapping("/rename")
    public CommonResult<Boolean> rename(@RequestBody DppEtlTaskSaveReqVO reqVO) {
        dppEtlTaskService.renameDppEtlTask(reqVO.getId(), reqVO.getName());
        return CommonResult.success(true);
    }

    @Operation(summary = "修改节点")
    @PostMapping("/updateProcessDefinition")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult updateProcessDefinition(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        decryptDevelopTaskSql(dppEtlNewNodeSaveReqVO);
        DppEtlTaskSaveReqVO result = dppEtlTaskService.updateProcessDefinition(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    @Operation(summary = "查询数据集成任务列表")
    //    @PreAuthorize("@ss.hasPermi('dpp:etlTask:list')")
    @GetMapping("/getDppEtlTaskListTree")
    public CommonResult<List<DppEtlTaskTreeRespVO>> getDppEtlTaskListTree(DppEtlTaskPageReqVO dppEtlTask) {
        return CommonResult.success(dppEtlTaskService.getDppEtlTaskListTree(dppEtlTask));
    }



    @Log(title = "触发一次定时任务", businessType = BusinessType.UPDATE, isSaveRequestData = false)
    @PutMapping("/startDppEtlTask/{id}")
    public AjaxResult startDppEtlTask(@PathVariable("id") Long id,
                                     @Valid @RequestBody(required = false) DppEtlTaskStartReqVO request) {
        return dppEtlTaskService.startDppEtlTask(id, getUserId(), getUsername(), request);
    }


    @Operation(summary = "新增数据汇聚任务")
    @PostMapping("/createEtlTaskFront")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult createEtlTaskFront(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getType())) {
            dppEtlNewNodeSaveReqVO.setType("1");//Default offline data integration
        }
        DppEtlNewNodeSaveReqVO result = dppEtlTaskService.createEtlTaskFront(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    @Operation(summary = "新增数据汇聚任务")
    @PostMapping("/createEtlTaskFrontPostposition")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult createEtlTaskFrontPostposition(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, @RequestParam(defaultValue = "false") Boolean localSave) {
        decryptTaskSqlParams(dppEtlNewNodeSaveReqVO);
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getType())) {
            dppEtlNewNodeSaveReqVO.setType("1");//Default offline data integration
        }
        if (localSave) {
            DppEtlTaskSaveReqVO result = dppEtlTaskService.localUpdateEtlTask(dppEtlNewNodeSaveReqVO);
            return CommonResult.success(result);
        }
        DppEtlTaskSaveReqVO result = dppEtlTaskService.createEtlTaskFrontPostposition(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    /**
     * 解密数据开发流程定义和草稿中的 SQL，后续业务逻辑继续使用明文参数。
     */
    private void decryptDevelopTaskSql(DppEtlNewNodeSaveReqVO reqVO) {
        if (reqVO == null) {
            return;
        }
        try {
            // Python 首行缩进和文件末尾换行属于源码，判空时才忽略空白。
            boolean python = TaskConverter.isPythonScript(reqVO.getType(), reqVO.getDraftJson());
            if (StringUtils.isNotBlank(reqVO.getTaskDefinitionList())) {
                JSONArray taskDefinitionList = JSON.parseArray(reqVO.getTaskDefinitionList());
                for (Object item : taskDefinitionList) {
                    JSONObject taskDefinition = (JSONObject) item;
                    JSONObject taskParams = taskDefinition.getJSONObject("taskParams");
                    if (taskParams == null) {
                        continue;
                    }
                    String sql = taskParams.getString("sql");
                    if (StringUtils.isNotBlank(sql)) {
                        String source = AesEncryptUtil.desEncrypt(sql);
                        taskParams.put("sql", python ? source : source.trim());
                    }
                }
                reqVO.setTaskDefinitionList(taskDefinitionList.toJSONString());
            }

            if (StringUtils.isNotBlank(reqVO.getDraftJson())) {
                JSONObject draftJson = JSON.parseObject(reqVO.getDraftJson());
                JSONObject sqlData = draftJson.getJSONObject("sqlData");
                if (sqlData != null) {
                    String content = sqlData.getString("content");
                    if (StringUtils.isNotBlank(content)) {
                        String source = AesEncryptUtil.desEncrypt(content);
                        sqlData.put("content", python ? source : source.trim());
                    }
                }
                reqVO.setDraftJson(draftJson.toJSONString());
            }
        } catch (Exception e) {
            throw new RuntimeException("数据开发 SQL 解密异常，请联系管理员！", e);
        }
    }

    /**
     * 对输入组件 SQL、时间增量 SQL 表达式和所有节点已有的 where 进行解密。
     */
    private void decryptTaskSqlParams(DppEtlNewNodeSaveReqVO reqVO) {
        if (reqVO == null || StringUtils.isBlank(reqVO.getTaskDefinitionList())) {
            return;
        }
        try {
            JSONArray taskDefinitionList = JSON.parseArray(reqVO.getTaskDefinitionList());
            for (Object item : taskDefinitionList) {
                JSONObject taskDefinition = (JSONObject) item;
                JSONObject taskParams = taskDefinition.getJSONObject("taskParams");
                if (taskParams == null) {
                    continue;
                }
                boolean isInput = taskParams.getIntValue("type") == 1;
                if (isInput) {
                    String querySql = taskParams.getString("querySql");
                    if (StringUtils.isNotBlank(querySql)) {
                        taskParams.put("querySql", AesEncryptUtil.desEncrypt(querySql).trim());
                    }
                    JSONObject dateIncrementConfig = taskParams.getJSONObject("dateIncrementConfig");
                    JSONArray incrementColumns = dateIncrementConfig == null
                            ? null : dateIncrementConfig.getJSONArray("column");
                    if (incrementColumns != null) {
                        for (Object columnItem : incrementColumns) {
                            JSONObject column = (JSONObject) columnItem;
                            if (!StringUtils.equals("3", column.getString("type"))) {
                                continue;
                            }
                            String incrementSql = column.getString("data");
                            if (StringUtils.isNotBlank(incrementSql)) {
                                column.put("data", AesEncryptUtil.desEncrypt(incrementSql).trim());
                            }
                        }
                    }
                }
                String where = taskParams.getString("where");
                if (StringUtils.isNotBlank(where)) {
                    taskParams.put("where", AesEncryptUtil.desEncrypt(where).trim());
                }
            }
            reqVO.setTaskDefinitionList(taskDefinitionList.toJSONString());
        } catch (Exception e) {
            throw new RuntimeException("任务 SQL 或 where 条件解密异常，请联系管理员！", e);
        }
    }


    @Operation(summary = "复制数据汇聚任务")
    @PostMapping("/copyCreateEtl")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult copyCreateEtl(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getType())) {
            dppEtlNewNodeSaveReqVO.setType("1");//Default offline data integration
        }
        DppEtlTaskSaveReqVO result = dppEtlTaskService.copyCreateEtl(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }


    @Operation(summary = "调度器事件处理")
    @PostMapping(value = "/dsEventHandle")
    public CommonResult dsEventHandle(@RequestBody String body) {
        if (StringUtils.isBlank(body)) {
            return CommonResult.success("Body is blank");
        }
        // 调度器将事件数组序列化为请求体中的 params 字符串。
        dppEtlTaskService.dsEventHandle(JSON.parseObject(body).getString("params"));
        return CommonResult.success(null);
    }


    /**
     * 脚本编译测试(java)
     *
     * @return
     */
    @Operation(summary = "脚本编译测试(java)")
    @PostMapping(value = "/compile/check")
    public CommonResult<DppEtlCompileCheckRespVO> compileCheck(
            @RequestBody DppEtlCompileCheckReqDTO dppEtlCompileCheckReqDTO) {
        DppEtlCompileCheckRespVO result = dppEtlTaskService.compileCheck(dppEtlCompileCheckReqDTO);
        if (!Boolean.TRUE.equals(result.getSuccess())) {
            CommonResult<DppEtlCompileCheckRespVO> errorResult = CommonResult.error(
                    HttpStatus.INTERNAL_SERVER_ERROR.value(), "Java脚本编译检查不通过");
            errorResult.setData(result);
            return errorResult;
        }
        return CommonResult.success(result);
    }

    @Operation(summary = "新增数据集成同步任务")
    @PostMapping("/createDBSyncTask")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult createDBSyncTask(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO) {
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getType())) {
            dppEtlNewNodeSaveReqVO.setType("1");//默认离线同步
        }
        //判断运行模式为手动执行时，如果没有设置定时任务，则设置默认定时任务
        if (StringUtils.equals("2", dppEtlNewNodeSaveReqVO.getRunMode()) && StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getCrontab())) {
            dppEtlNewNodeSaveReqVO.setCrontab("0 0 0 1 * ?");
        }
        DppEtlTaskSaveReqVO result = dppEtlTaskService.createDBSyncTask(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }

    @Operation(summary = "修改数据集成同步任务")
    @PostMapping("/updateDBSyncTask")
    @ResponseStatus(HttpStatus.CREATED)
    public CommonResult updateDBSyncTask(@Valid @RequestBody DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO, @RequestParam(defaultValue = "false") Boolean localSave) {
        if (StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getType())) {
            dppEtlNewNodeSaveReqVO.setType("1");//默认离线同步
        }
        //判断运行模式为手动执行时，如果没有设置定时任务，则设置默认定时任务
        if (StringUtils.equals("2", dppEtlNewNodeSaveReqVO.getRunMode()) && StringUtils.isBlank(dppEtlNewNodeSaveReqVO.getCrontab())) {
            dppEtlNewNodeSaveReqVO.setCrontab("0 0 0 1 * ?");
        }
        if (localSave) {
            DppEtlTaskSaveReqVO result = dppEtlTaskService.localUpdateEtlTask(dppEtlNewNodeSaveReqVO);
            return CommonResult.success(result);
        }
        DppEtlTaskSaveReqVO result = dppEtlTaskService.updateDBSyncTask(dppEtlNewNodeSaveReqVO);
        return CommonResult.success(result);
    }


    @Operation(summary = "数据集成同步任务列表")
    @GetMapping("/listDBSyncTask")
    public CommonResult<PageResult<DppEtlTaskRespVO>> listDBSyncTask(DppEtlTaskPageReqVO dppEtlTask) {
        return CommonResult.success(dppEtlTaskService.getDBSyncTaskPage(dppEtlTask));
    }

    @Operation(summary = "获取数据集成任务详细信息")
    @GetMapping(value = "/dbSyncTask/{id}")
    public CommonResult<DppEtlDbSyncTaskRespVO> getDbSyncTask(@PathVariable("id") Long id) {
        return CommonResult.success(dppEtlTaskService.getDbSyncTask(id));
    }


    @Operation(summary = "下拉选列表")
    @GetMapping("/selectList")
    public CommonResult<List<DppEtlTaskRespVO>> selectList(DppEtlTaskPageReqVO dppEtlTask) {
        if (StringUtils.isBlank(dppEtlTask.getType())) {
            dppEtlTask.setType("1");//默认离线数据集成
        }
        List<DppEtlTaskDO> list = dppEtlTaskService.list(Wrappers.lambdaQuery(DppEtlTaskDO.class)
                .eq(DppEtlTaskDO::getType, dppEtlTask.getType())
                .eq(DppEtlTaskDO::getStatus, "1")
                .ne(dppEtlTask.getId() != null, DppEtlTaskDO::getId, dppEtlTask.getId())
                .eq(dppEtlTask.getProjectId() != null, DppEtlTaskDO::getProjectId, dppEtlTask.getProjectId())
                .eq(StringUtils.isNotBlank(dppEtlTask.getProjectCode()), DppEtlTaskDO::getProjectCode, dppEtlTask.getProjectCode()));
        return CommonResult.success(BeanUtils.toBean(list, DppEtlTaskRespVO.class));
    }

}
