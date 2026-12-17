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

import request from "@/utils/request";
import { getDppEtlTaskInstance, listDppEtlTaskInstance } from "./job.js";
import { getSeaTunnelLiveLog } from "./seatunnelLiveLog.js";
export const LOG_DOWNLOAD_URL = "/dpp/etlTaskInstance/downloadLog";

// 查询整库同步运行实例分页列表: processType 区分离线(2)与实时(1)
const listRealtimeSynchronizeInstance = (query) =>
  request({
    url: "/dpp/allDbSyncTaskInstance/list",
    method: "get",
    params: query,
  });

export const listSynchronizeInstance = (query) =>
  String(query.processType) === "2"
    ? listDppEtlTaskInstance({ ...query, taskType: "5" })
    : listRealtimeSynchronizeInstance(query);

// 查询整库同步运行实例详情
const getRealtimeSynchronizeInstance = (id) =>
  request({ url: "/dpp/allDbSyncTaskInstance/" + id, method: "get" });

export const getSynchronizeInstance = (id, processType) =>
  processType === "1"
    ? getRealtimeSynchronizeInstance(id)
    : getDppEtlTaskInstance(id);

// 查询实例整库运行指标
const getRealtimeSynchronizeInstanceMetrics = (id) =>
  request({ url: "/dpp/allDbSyncTaskInstance/metrics/" + id, method: "get" });

export const getSynchronizeInstanceMetrics = (id, processType) =>
  processType === "1"
    ? getRealtimeSynchronizeInstanceMetrics(id)
    : getDppEtlTaskInstance(id);

// 查询实例分表指标: 两端明细 + 任务表映射
export const getSynchronizeInstanceTables = (id) =>
  request({ url: "/dpp/allDbSyncTaskInstance/tables/" + id, method: "get" });

// 任务页和历史实例页统一按 qData 任务实例 ID 查询日志。
// 运行中直接读取 SeaTunnel 作业日志, 其余状态与 getLogByTaskInstanceId 一致
export const getSynchronizeInstanceLog = (id) => getSeaTunnelLiveLog(id);

// 重新运行: 按当前任务配置新建离线实例
export const retrySynchronizeInstance = (data) =>
  request({ url: "/dpp/allDbSyncTaskInstance/retry", method: "post", data });

// 终止运行: 停止本次离线同步, 已提交数据保留
export const stopSynchronizeInstance = (data) =>
  request({ url: "/dpp/allDbSyncTaskInstance/stop", method: "put", data });

// 暂停任务: 保存当前同步进度后停止采集
export const pauseSynchronizeInstance = (data) =>
  request({ url: "/dpp/allDbSyncTaskInstance/pause", method: "put", data });

// 恢复任务: 从已有保存点继续采集
export const resumeSynchronizeInstance = (data) =>
  request({ url: "/dpp/allDbSyncTaskInstance/resume", method: "put", data });

// 强制停止: 立即停止采集, 不创建保存点
export const forceStopSynchronizeInstance = (data) =>
  request({ url: "/dpp/allDbSyncTaskInstance/forceStop", method: "put", data });
