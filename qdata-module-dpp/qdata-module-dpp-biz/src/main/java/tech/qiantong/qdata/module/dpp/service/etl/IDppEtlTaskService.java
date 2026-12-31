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

package tech.qiantong.qdata.module.dpp.service.etl;

import java.util.List;
import java.util.Map;
import java.util.Collection;

import com.baomidou.mybatisplus.extension.service.IService;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageParam;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlCompileCheckReqDTO;
import tech.qiantong.qdata.module.dpp.api.etl.dto.DppEtlTaskRespDTO;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;

/**
 * Data Integration Task Service Interface
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface IDppEtlTaskService extends IService<DppEtlTaskDO> {

    /** 校验当前用户对指定项目和离线脚本菜单的访问权限。 */
    void checkOfflineScriptAccess(Long projectId);

    PageResult<PythonVersionRespVO> getPythonVersionPage(Long id, PageParam page);

    PythonVersionRespVO getPythonVersion(Long id, int versionNo);

    /**
     * Get data integration task pagination list
     *
     * @param pageReqVO Pagination request
     * @return Data integration task pagination list
     */
    PageResult<DppEtlTaskDO> getDppEtlTaskPage(DppEtlTaskPageReqVO pageReqVO);


    /**
     * Create data integration task
     *
     * @param createReqVO Data integration task info
     * @return Data integration task ID
     */
    Long createDppEtlTask(DppEtlTaskSaveReqVO createReqVO);

    /**
     * Update data integration task
     *
     * @param updateReqVO Data integration task info
     */
    int updateDppEtlTask(DppEtlTaskSaveReqVO updateReqVO);

    /**
     * 重命名数据开发任务
     */
    void renameDppEtlTask(Long id, String name);

    /**
     * Delete data integration task
     *
     * @param idList Data integration task ID list
     */
    int removeDppEtlTask(Collection<Long> idList);

    /**
     * Get data integration task detail
     *
     * @param id Data integration task ID
     * @return Data integration task
     */
    DppEtlTaskRespVO getDppEtlTaskById(Long id);

    /**
     * Get all data integration task list
     *
     * @return Data integration task list
     */
    List<DppEtlTaskDO> getDppEtlTaskList();

    /**
     * Get all data integration task Map
     *
     * @return Data integration task Map
     */
    Map<Long, DppEtlTaskDO> getDppEtlTaskMap();


    /**
     * Import data integration task data
     *
     * @param importExcelList Data integration task data list
     * @param isUpdateSupport Whether to support update. If already exists, update the data
     * @param operName Operator
     * @return Result
     */
    String importDppEtlTask(List<DppEtlTaskRespVO> importExcelList, boolean isUpdateSupport, String operName);

    PageResult<DppEtlTaskRespVO> getDppEtlTaskPageList(DppEtlTaskPageReqVO dppEtlTask);

    /** 当前项目可选的上线任务。 */
    List<DppEtlTaskRespVO> getReleasedTaskList(DppEtlTaskPageReqVO dppEtlTask);

    /**
     * 获取数据集成任务统计
     *
     * @param projectId 项目 ID
     * @param projectCode 项目编码
     * @return 数据集成任务统计
     */
    DppEtlTaskStatisticsRespVO getStatistics(Long projectId, String projectCode, String taskType, String processType);

    DppEtlTaskSaveReqVO createProcessDefinition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    Long getNodeUniqueKey(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);


    DppEtlTaskSaveReqVO updateProcessDefinition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    Map<String, Object> releaseTaskCrontab(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    DppEtlTaskUpdateQueryRespVO getuUpdateQueryInfo(Long id);

    /**
     * Get task ID by task code
     *
     * @param taskCode
     * @return
     */
    Long getTaskIdByTaskCode(String taskCode);

    /**
     * Get task info by task code
     *
     * @param taskCode
     * @return
     */
    DppEtlTaskRespDTO getTaskByTaskCode(String taskCode);

    List<DppEtlTaskTreeRespVO> getDppEtlTaskListTree(DppEtlTaskPageReqVO dppEtlTask);

    default AjaxResult startDppEtlTask(Long id, Long executorId, String executorName) {
        return startDppEtlTask(id, executorId, executorName, null);
    }

    AjaxResult startDppEtlTask(Long id, Long executorId, String executorName, DppEtlTaskStartReqVO request);


    Map<String, Object> updateReleaseJobTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    Map<String, Object> updateReleaseSchedule(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    DppEtlNewNodeSaveReqVO createEtlTaskFront(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    DppEtlTaskSaveReqVO createEtlTaskFrontPostposition(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);


    DppEtlTaskSaveReqVO copyCreateEtl(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    /**
     * ds event handle
     * @param params
     */
    void dsEventHandle(String params);

    /** 在统一指标轮询末尾补查已提交但尚未收到首条回调的整库实时任务。 */
    void recoverRealtimeStart();

    DppEtlTaskSaveReqVO localUpdateEtlTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    /**
     * 检查同一 TDengine 数据源和 Topic 下是否已有相同消费组的有效实时任务。
     */
    boolean existsTdengineConsumerGroup(Long datasourceId, String topic, String groupId, Long excludeTaskId);

    /**
     * 脚本编译测试
     *
     * @param dppEtlCompileCheckReqDTO
     */
    DppEtlCompileCheckRespVO compileCheck(DppEtlCompileCheckReqDTO dppEtlCompileCheckReqDTO);

    /**
     * 创建数据集成同步任务
     *
     * @param dppEtlNewNodeSaveReqVO
     * @return
     */
    DppEtlTaskSaveReqVO createDBSyncTask(DppEtlNewNodeSaveReqVO dppEtlNewNodeSaveReqVO);

    /**
     * 修改或暂存数据集成同步任务
     *
     * @param request 同步任务配置
     * @param localSave 为 true 时仅暂存，不保存调度定义
     */
    DppEtlTaskSaveReqVO updateDBSyncTask(DppEtlNewNodeSaveReqVO request, boolean localSave);

    /**
     * 数据集成同步任务列表
     * @param dppEtlTask
     * @return
     */
    PageResult<DppEtlTaskRespVO> getDBSyncTaskPage(DppEtlTaskPageReqVO dppEtlTask);

    /**
     *
     * @param id
     * @return
     */
    DppEtlDbSyncTaskRespVO getDbSyncTask(Long id);

    /**
     * 校验批量删除
     * @param list
     * @return
     */
    Map<String, Object> checkBatchDelete(List<Long> list);
}
