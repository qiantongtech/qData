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

package tech.qiantong.qdata.api.ds.api.service.etl;

import tech.qiantong.qdata.api.ds.api.base.DsStatusRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsPythonDebugNodeDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsStartTaskReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveReqDTO;
import tech.qiantong.qdata.api.ds.api.etl.DsTaskSaveRespDTO;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessDefinition;
import tech.qiantong.qdata.api.ds.api.etl.ds.ProcessInstance;
import tech.qiantong.qdata.api.ds.api.etl.ds.TaskInstance;

import java.util.Map;

/**
 * <P>
 * Description: DS data integration task related interfaces
 * </p>
 *
 * @author: FXB
 * @create: 2025-02-18 16:47
 **/
public interface IDsEtlTaskService {
    /**
     * Create task
     *
     * @param dsTaskSaveReqDTO
     * @param projectCode      project code
     * @return
     */
    DsTaskSaveRespDTO createTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, Long projectCode);

    /**
     * Update task
     *
     * @param dsTaskSaveReqDTO
     * @param projectCode      project code
     * @param taskCode         task code
     * @return
     */
    DsTaskSaveRespDTO updateTask(DsTaskSaveReqDTO dsTaskSaveReqDTO, String projectCode, String taskCode);

    /** 读取调度端当前流程定义版本，并确认它仍引用刚保存的整库节点版本。 */
    int getDatabaseSyncVersion(String projectCode, String taskCode, String nodeCode, int nodeVersion);

    /** 读取作业定义，供缺失编排快照的同版本实例使用。 */
    ProcessDefinition getJobDefinition(String projectCode, String taskCode);

    /** 按流程实例读取本次执行的编排和父流程参数。 */
    ProcessInstance getJobProcess(String projectCode, String taskCode, Long processId);

    /** 按父流程的节点实例 ID 查询本次执行对应的子流程实例。 */
    Long getSubProcessInstanceId(String projectCode, Long taskInstanceId);

    /**
     * Release or offline task
     *
     * @param releaseState releaseState status ONLINE: online OFFLINE: offline
     * @param projectCode  project code
     * @param code         task code
     * @return Note: After online, the scheduler also needs to be put online; when offline, the interface will handle the scheduler going offline simultaneously
     */
    DsStatusRespDTO releaseTask(String releaseState, String projectCode, String code);


    /**
     * Delete task
     *
     * @param projectCode project code
     * @param code        task code
     * @return Note: Only offline tasks can be deleted
     */
    DsStatusRespDTO deleteTask(String projectCode, String code);

    /**
     * Start task
     *
     * @param dsStartTaskReqDTO
     * @param projectCode      project code
     * @return
     */
    DsStatusRespDTO startTask(DsStartTaskReqDTO dsStartTaskReqDTO, String projectCode);

    /**
     * 通过流程实例 ID 查询 DS 流程实例详情
     *
     * @param projectCode       项目编码
     * @param processInstanceId DS 流程实例 ID
     * @return DS 流程实例详情
     */
    ProcessInstance getProcessInstanceById(String projectCode, Long processInstanceId);

    /** 按流程定义和本次启动参数补查实例。未接入调度器时无法确认。 */
    default ProcessInstance findSyncProcess(String projectCode, String taskCode, String requestId) {
        return null;
    }

    /** 整库同步只有一个 SeaTunnel 节点。未接入调度器的实现无法确认节点归属。 */
    default TaskInstance getSeaTunnelTaskInstance(String projectCode, Long processInstanceId) {
        return null;
    }

    ProcessInstance getLatestProcessInstance(String projectCode, String processCode);

    String getShellWorkerLog(String projectCode, Long processInstanceId);

    /** DS 返回触发编码，0 表示明确拒绝，null 表示结果待确认。 */
    Long startPythonTask(DsStartTaskReqDTO request, String projectCode, String debugWorkerGroup);

    /** 仅接受单次启动对应的唯一实例。仅独占调试定义允许触发编码为空。 */
    ProcessInstance getPythonInstance(String projectCode, String definitionCode, Long triggerCode);

    DsPythonDebugNodeDTO getDebugNode(String projectCode, Long instanceId, String nodeCode);

    /** 实时读取指定 DS 流程下 SeaTunnel 节点的 Worker 日志。 */
    String getSeaTunnelWorkerLog(String projectCode, Long processInstanceId);

    /** 只返回本次 Python 节点声明且实际产生的输出。 */
    Map<String, String> getPythonOutputs(String projectCode, Long processInstanceId);

    /**
     *
     * @param code
     * @param projectCode
     * @return
     */
    DsTaskSaveRespDTO batchCopy(String code, String projectCode);

    /** 返回 DS 确认的存储全路径，文件不存在、为目录或元数据不匹配时返回 null。 */
    String getResourceFullName(String tenant, String relativePath);
}
