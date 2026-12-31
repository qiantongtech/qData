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

import request from '@/utils/request'
import { encrypt, isDecrypted } from '@/utils/aesEncrypt'

// 加密流程定义中的 SQL 提交副本，兼容复用数据开发保存接口的其他页面
function encryptTaskDefinitionSql(data) {
    const submitData = { ...(data || {}) }
    if (typeof submitData.taskDefinitionList === 'string') {
        try {
            const taskDefinitionList = JSON.parse(submitData.taskDefinitionList)
            submitData.taskDefinitionList = JSON.stringify(taskDefinitionList.map((taskDefinition) => {
                const taskParams = taskDefinition?.taskParams
                const sql = taskParams?.sql
                if (typeof sql !== 'string' || !sql.trim() || isDecrypted(sql)) {
                    return taskDefinition
                }
                return {
                    ...taskDefinition,
                    taskParams: {
                        ...taskParams,
                        sql: encrypt(sql)
                    }
                }
            }))
        } catch {
            // 保持原参数，由后端继续执行既有的 JSON 参数校验
        }
    }
    if (typeof submitData.draftJson === 'string') {
        try {
            const draftJson = JSON.parse(submitData.draftJson)
            const content = draftJson?.sqlData?.content
            if (typeof content === 'string' && content.trim() && !isDecrypted(content)) {
                submitData.draftJson = JSON.stringify({
                    ...draftJson,
                    sqlData: {
                        ...draftJson.sqlData,
                        content: encrypt(content)
                    }
                })
            }
        } catch {
            // 保持原参数，由后端继续执行既有的 JSON 参数校验
        }
    }
    return submitData
}

// Query the data integration task list
export function listDppEtlTask(query) {
    return request({
        url: '/dpp/etlTask/getDppEtlTaskPage',
        method: 'get',
        params: query
    })
}

// Add new data integration task
export function addDppEtlTask(data) {
    return request({
        url: '/dpp/etlTask',
        method: 'post',
        data: data
    })
}

// Modify data integration tasks
export function updateDppEtlTask(data) {
    return request({
        url: '/dpp/etlTask',
        method: 'put',
        data: data
    })
}

// 校验批量删除数据集成任务, 返回可删/不可删数量、不可删原因与可删 ID
export function batchDeleteCheck(ids) {
    return request({
        url: '/dpp/etlTask/batchDeleteCheck/' + ids,
        method: 'get'
    })
}

// Delete data integration tasks
export function delDppEtlTask(id) {
    if (!id || (Array.isArray(id) && !id.length)) {
        return Promise.reject(new Error('删除任务ID不能为空'))
    }
    return request({
        url: '/dpp/etlTask/' + id,
        method: 'delete'
    })
}
// table list
// export function getTablesByDataSourceId(query) {
//   return request({
//     url: '/da/daAsset/getTablesByDataSourceId',
//     method: 'get',
//     params: query
//   })
// }
export function getTablesByDataSourceId(ID, limit) {
    console.log("🚀 ~ tableList ~ ID:", ID)
    const idVal = typeof ID === 'object' ? ID.datasourceId : ID
    // dbName/schemaName 可选：按库/模式过滤表列表（实时整库同步的「数据库/模式」下拉）
    // includeColumnCount 可选：为 true 时同时返回各表字段数量 columnCount
    const params = typeof ID === 'object'
        ? { tableName: ID.tableName, includeView: ID.includeView, includeColumnCount: ID.includeColumnCount, dbName: ID.dbName, schemaName: ID.schemaName, limit }
        : { limit }
    return request({
        url: '/da/dataSource/tableList/' + idVal,
        method: 'get',
        params
    });
}

// 按表名列表批量查询主键（GET + JSON body）
// data 与请求的 tableNameList 顺序一一对应，无主键的表返回空数组
export function listQueryPrimaryKeys(data) {
    return request({
        url: '/da/dataSource/listQueryPrimaryKeys',
        method: 'post',
        data: data,
        headers: { repeatSubmit: false }
    });
}

// 表数据预览（按库/模式/表名查询数据行）
export function executeQueryPreview(params) {
    return request({
        url: '/da/dataSource/executeQuery',
        method: 'get',
        params
    });
}

// TDengine Topic 列表（仅用于数据集成实时任务的 TDengine 输入组件）
export function getTdengineTopics(ID, topicName, limit = 20) {
    const idVal = typeof ID === 'object' ? ID.datasourceId : ID
    const keyword = typeof ID === 'object' ? ID.topicName : topicName
    return request({
        url: '/da/dataSource/tdengineTopics/' + idVal,
        method: 'get',
        params: { topicName: keyword, limit }
    });
}

// TDengine Topic 输出字段
export function getTdengineTopicColumns(datasourceId, topicName) {
    return request({
        url: `/da/dataSource/tdengineTopicColumns/${datasourceId}`,
        method: 'get',
        params: { topicName }
    });
}

// 校验同一 TDengine Topic 下是否存在相同消费组的有效实时任务
export function checkTdengineConsumerGroup(params) {
    return request({
        url: '/dpp/etlTask/checkTdengineConsumerGroup',
        method: 'get',
        params
    });
}
// table fields
export function getColumnByAssetId(data) {
    return request({
        url: `/da/dataSource/columnsAsAssetColumnList`,
        method: 'post',
        data: data,
        // 该 POST 仅用于查询字段，弹窗可能并发查询多张表，不应按重复提交拦截
        headers: { repeatSubmit: false }
    });
}
// table fields
// export function getColumnByAssetId(query) {
//   return request({
//     url: '/da/daAssetColumn/getColumnByAssetId',
//     method: 'get',
//     params: query
//   })
// }
// code acquisition
export function getNodeUniqueKey(query) {
    return request({
        url: '/dpp/etlTask/getNodeUniqueKey',
        method: 'get',
        params: query
    })
}
// code acquisition
export function getCleaningRuleTree(query) {
    return request({
        url: '/att/cleanRule/getCleaningRuleTree',
        method: 'get',
        params: query
    })
}
// code acquisition
export function createTaskTempTable(data) {
    return request({
        url: '/da/dataSource/createTaskTempTable',
        method: 'post',
        data: data
    })
}
// Add interface dag
export function createProcessDefinition(data) {
    return request({
        url: '/dpp/etlTask/createProcessDefinitionEx',
        method: 'post',
        data: encryptTaskDefinitionSql(data)
    })
}
export function createFileImportTask(data) {
    return request({
        url: '/dpp/etlTask/createFileImportTask',
        method: 'post',
        data
    })
}

export function updateFileImportTask(data, query) {
    return request({
        url: '/dpp/etlTask/updateFileImportTask',
        method: 'post',
        data,
        params: query
    })
}

// New interface data integration dag
export function createEtlTaskFrontPostposition(data) {
    return request({
        url: '/dpp/etlTask/createEtlTaskFrontPostposition',
        method: 'post',
        data: data
    })
}
// Online and offline scheduling
export function updateReleaseSchedule(data) {
    return request({
        url: '/dpp/etlTask/updateReleaseSchedule',
        method: 'post',
        data: data
    })
}
// Online and offline tasks
export function updateReleaseJobTask(data) {
    return request({
        url: '/dpp/etlTask/updateReleaseJobTask',
        method: 'post',
        data: data
    })
}

// Details
export function etlTask(id) {
    return request({
        url: '/dpp/etlTask/updateQuery/' + id,
        method: 'get',

    })
}

// Modify
export function updateProcessDefinition(data) {
    return request({
        url: '/dpp/etlTask/updateProcessDefinition',
        method: 'post',
        data: encryptTaskDefinitionSql(data)
    })
}
// 数据集成修改
export function renameDppEtlTask(data) {
    return request({
        url: '/dpp/etlTask/rename',
        method: 'post',
        data: data
    })
}

export function updateProcessDefinitions(data, query) {
    return request({
        // url: '/dpp/etlTask/updateProcessDefinition',
        url: '/dpp/etlTask/updateEtlTask',
        method: 'post',
        data: data,
        params: query
    })
}
// Modify schedule
export function releaseTaskCrontab(data) {
    return request({
        url: '/dpp/etlTask/releaseTaskCrontab',
        method: 'post',
        data: data
    })
}

// Query job task tree
export function getDppEtlTaskListTree(query) {
    return request({
        url: '/dpp/etlTask/getDppEtlTaskListTree',
        method: 'get',
        params: query
    })
}

// Parse exel
export function getExcelColumn(data) {
    return request({
        url: '/common/getExcelColumn ',
        method: 'post',
        data: data
    })
}
//

// Table code acquisition
export function createTaskTempTableByExcel(data) {
    return request({
        url: '/da/dataSource/createTaskTempTableByExcel',
        method: 'post',
        data: data
    })
}

export function createTaskTempTableByExcel2(data) {
    return request({
        url: 'da/dataSource/createTaskTempTable/2',
        method: 'post',
        data: data
    })
}

export function getDaDatasourceList(query) {
    return request({
        url: '/da/dataSource/getDaDatasourceList',
        method: 'get',
        params: query
    })
}
// jiexi csv
export function getCsvColumn(data) {
    return request({
        url: '/common/getCsvColumn',
        method: 'post',
        data: data
    })
}

// 解析 JSONL 字段并上传至 HDFS
export function getJsonlColumn(data) {
  return request({
    url: '/common/getJsonlColumn',
    method: 'post',
    data: data
  })
}

// 试运行只提交当前脚本快照，使用 requestId 防止重复启动。
export function debugPythonTask(id, snapshot, requestId, overrides) {
    return request({
        url: `/dpp/etlTask/${id}/debug`,
        method: 'post',
        data: { ...snapshot, source: encrypt(snapshot.source), requestId, overrides },
        headers: { repeatSubmit: false }
    })
}

export function getPythonDebugStatus(id, debugId) {
    return request({ url: `/dpp/etlTask/${id}/debug/${debugId}`, method: 'get' })
}

export function getPythonVersions(id, params) {
    return request({ url: `/dpp/etlTask/${id}/python/versions`, method: 'get', params })
}

export function getPythonVersion(id, versionNo) {
    return request({ url: `/dpp/etlTask/${id}/python/versions/${versionNo}`, method: 'get' })
}

export function getLatestPythonDebug(id) {
    return request({ url: `/dpp/etlTask/${id}/debug/latest`, method: 'get' })
}

export function getPythonDebugLog(id, debugId, offset) {
    return request({
        url: `/dpp/etlTask/${id}/debug/${debugId}/log`,
        method: 'get',
        params: { offset, limit: 500 }
    })
}

export function stopPythonDebug(id, debugId) {
    return request({ url: `/dpp/etlTask/${id}/debug/${debugId}/stop`, method: 'post' })
}

// Data R&D Execute once
export function startDppEtlTask(id, runParams) {
    return request({
        url: '/dpp/etlTask/startDppEtlTask/' + id,
        method: 'put',
        // 临时参数不进入通用防重缓存，弹窗和服务端启动锁负责防重。
        ...(runParams ? { data: runParams, headers: { repeatSubmit: false } } : {})
    })
}

// Add new task
export function createEtlTaskFront(data) {
    return request({
        url: '/dpp/etlTask/createEtlTaskFront',
        method: 'post',
        data: data
    })
}

// Use templates
export function dppEtlSqlTemp(query) {
    return request({
        url: '/dpp/etlSqlTemp/list',
        method: 'get',
        params: query
    })
}

// Get instance id
export function getRunTaskInstance(query) {
    return request({
        url: '/dpp/etlTaskInstance/getRunTaskInstance',
        method: 'get',
        params: query
    })
}

// Get console log
export function getLogByTaskInstanceId(query) {
    return request({
        url: '/dpp/etlTaskInstance/getLogByTaskInstanceId',
        method: 'get',
        params: query
    })
}

// api input component - automatic parsing from resulting JSON
export function getResponseColumnReqVO(data) {
    return request({
        url: '/common/getResponseColumnReqVO',
        method: 'post',
        data: data
    })
}
// Log gets node details
export function getTaskInfo(query) {
    return request({
        url: '/dpp/etlTaskInstance/getTaskInfo/' + query,
        method: 'get',
    })
}
// Clone task
export function copyCreateEtl(data) {
    return request({
        url: '/dpp/etlTask/copyCreateEtl',
        method: 'post',
        data: data
    })
}
// execute command
export function execute(taskInstanceId, executeType) {
    return request({
        url: `/dpp/etlExecutors/execute/${taskInstanceId}/${executeType}`,
        method: 'post'
    })
}

// 终止/强制停止整库同步任务实例: 立即终止运行, 不保存同步进度
export function stopDBSyncTask(taskInstanceId) {
    return request({
        url: '/dpp/etlTaskInstance/stopDBSyncTask/' + taskInstanceId,
        method: 'post'
    })
}

// Java代码编译检查
export function compileCheck(data) {
    return request({
        url: '/dpp/etlTask/compile/check',
        method: 'post',
        data: data
    })
}

// Get data integration task statistics
export function getEtlTaskStatistics(query) {
    return request({
        url: '/dpp/etlTask/statistics',
        method: 'get',
        params: query
    })
}

// Get data integration task instance statistics
export function getEtlTaskInstanceStatistics(query) {
    return request({
        url: '/dpp/etlTaskInstance/statistics',
        method: 'get',
        params: query
    })
}

// Get data integration task instance list
export function getEtlTaskInstanceList(query) {
    return request({
        url: '/dpp/etlTaskInstance/list',
        method: 'get',
        params: query
    })
}
