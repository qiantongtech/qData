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
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.common.core.domain.AjaxResult;
import tech.qiantong.qdata.common.core.page.PageResult;
import tech.qiantong.qdata.common.enums.ExecuteType;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.*;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskInstanceDO;

/**
 * Data Integration Task Instance Service Interface
 *
 * @author qdata
 * @date 2025-02-13
 */
public interface IDppEtlTaskInstanceService extends IService<DppEtlTaskInstanceDO> {

    /** 按作业和节点实例校验子任务日志的归属，查看和下载共用。 */
    DppEtlTaskInstanceLogDetailRespVO getJobNodeLog(Long jobInstanceId, Long nodeInstanceId, Long childId);

    /** 按执行版本读取作业实例详情。 */
    DppEtlJobInstanceDetailRespVO getJobInstanceDetail(Long taskInstanceId);

    /**
     * 暂停实时整库同步任务实例并保存 savepoint。
     * @param id 任务实例编号
     * @return 是否成功
     */
    Boolean pauseDBSyncTask(Long id);

    /**
     * 使用实例原配置及 jobId 从 savepoint 恢复。
     * @param id 任务实例编号
     * @return 是否成功
     */
    Boolean resumeDBSyncTask(Long id);

    /**
     * 停止指定的实时整库同步任务实例，不创建恢复点。
     */
    Boolean stopDBSyncTask(Long id);


    /**
     * 同步 SeaTunnel 指标与日志；终态日志落库成功后返回 true，其他情况延迟重试
     * @param params
     * @return
     */
    boolean handleTaskInstanceDeadLetter(Map<String, Object> params);

    /**
     * Get data integration task instance pagination list
     *
     * @param pageReqVO Pagination request
     * @return Data integration task instance pagination list
     */
    PageResult<DppEtlTaskInstanceDO> getDppEtlTaskInstancePage(DppEtlTaskInstancePageReqVO pageReqVO);

    DppEtlTaskInstanceRespVO getDppEtlTaskInstanceById(DppEtlTaskInstancePageReqVO pageReqVO);





    /**
     * Get data integration task instance detail
     *
     * @param id Data integration task instance ID
     * @return Data integration task instance
     */
    DppEtlTaskInstanceDO getDppEtlTaskInstanceById(Long id);

    /** 根据平台库中的任务实例及执行版本判断是否为整库实时。 */
    boolean isStreamingInstance(DppEtlTaskInstanceDO instance);

    /** 整库实时入口仅允许查询本类型实例。 */
    DppEtlTaskInstanceRespVO getRealtimeInstance(Long id);

    /**
     * Get all data integration task instance list
     *
     * @return Data integration task instance list
     */
    List<DppEtlTaskInstanceDO> getDppEtlTaskInstanceList();

    /**
     * Get all data integration task instance Map
     *
     * @return Data integration task instance Map
     */
    Map<Long, DppEtlTaskInstanceDO> getDppEtlTaskInstanceMap();



    /**
     * Create task instance
     *
     * @param processInstance
     */
    Boolean createTaskInstance(ProcessInstance processInstance);

    /**
     * Update task instance
     *
     * @param processInstance
     * @return
     */
    Boolean updateTaskInstance(ProcessInstance processInstance);

    /** 补查同步任务列表中仍在启动的实例，返回本次查询的最新状态。 */
    List<DppEtlTaskInstanceDO> refreshSyncStartingInstances(Collection<Long> instanceIds);

    /**
     * Get data by dsId
     *
     * @param dsId
     * @return
     */
    DppEtlTaskInstanceDO getByDsId(Long dsId);

    /**
     * Get task instance ID by DS process instance ID
     *
     * @param dsId
     * @return
     */
    Long getIdByDsId(Long dsId);

    PageResult<DppEtlTaskInstanceTreeListRespVO> treeList(DppEtlTaskInstanceTreeListReqVO reqVO);

    /**
     * Execute command
     *
     * @param taskInstanceId
     * @param executeType
     * @return
     */
    AjaxResult execute(Long taskInstanceId, ExecuteType executeType);

    /**
     * Get sub-task list
     *
     * @param taskInstanceId
     * @param nodeInstanceId
     * @return
     */
    List<DppEtlTaskInstanceTreeListRespVO> subNodelist(Long taskInstanceId, Long nodeInstanceId);

    /**
     * 获取任务实例的下载日志
     * @param taskInstanceId 任务实例 ID
     * @return 日志文本
     */
    String getLogByTaskInstanceId(Long taskInstanceId);

    /**
     * 通过实例id获取格式化日志详情
     *
     * @param taskInstanceId 任务实例ID
     * @return 格式化日志详情
     */
    DppEtlTaskInstanceLogDetailRespVO getLogDetailByTaskInstanceId(Long taskInstanceId);

    /**
     * 获取作业实例的平铺汇总日志。
     *
     * @param taskInstanceId 根作业或子流程实例 ID
     * @return 格式化日志详情
     */
    DppEtlTaskInstanceLogDetailRespVO getJobLogDetailByTaskInstanceId(Long taskInstanceId);

    /**
     * 离线同步、实时同步、整库同步实例的实时日志。
     * 运行中直接从 SeaTunnel 读取作业日志；未运行时与 {@link #getLogDetailByTaskInstanceId(Long)} 完全一致。
     *
     * @param taskInstanceId 任务实例ID
     * @return 格式化日志详情
     */
    DppEtlTaskInstanceLogDetailRespVO getSeaTunnelLiveLogDetail(Long taskInstanceId);

    /**
     * 查询状态同步后仍在运行的任务实例，无匹配实例时返回 null。
     */
    DppEtlTaskInstanceDO getRunTaskInstance(Long taskId, String startTime, Long triggerCode);

    /**
     * Get data integration task detail info by task instance ID
     * @param id
     * @return
     */
    DppEtlTaskUpdateQueryRespVO getTaskInfo(Long id);

    /**
     * Get the last task instance by task code
     * @param code
     * @return
     */
    DppEtlTaskInstanceDO getLastTaskInstanceByTaskCode(String code);

    /**
     * 获取数据集成任务实例统计 （数据集成是离线任务）
     * @param projectId
     * @param projectCode
     * @param taskId 任务ID
     * @param taskType 任务类型
     * @param processType 脚本处理类型（STREAM 实时，BATCH 离线），数据集成处理类型（1 实时，2 离线）
     * @return 数据集成任务实例统计
     */
    DppEtlTaskInstanceStatisticsRespVO getStatistics(Long projectId, String projectCode, Long taskId, String taskType, String processType);


    /**
     * 根据任务实例查询日志详情
     * @param taskInstanceId 任务实例 ID
     * @return 任务实例日志详情
     */
    DppEtlTaskInstanceLogDetailRespVO getTaskInstanceLog(Long taskInstanceId);

    Map<String, String> getPythonOutputs(Long taskInstanceId);

    /** 核对 Python 节点的流程实例和项目后再读取日志。 */
    void checkPythonNodeAccess(Long taskInstanceId, Long projectId);
}
