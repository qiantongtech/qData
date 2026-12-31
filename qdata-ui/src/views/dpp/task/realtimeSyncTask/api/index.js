/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

/**
 * @file api/index.js
 * @description 整库实时同步接口封装（模块独立，不改公共 src/api）。
 *              路径与参数口径对齐《整库实时同步前端接口联调指南》：
 *              任务 type=5&processType=1，草稿 draftJson.type=2，
 *              预检与正式保存共用第 3 节业务表单。
 */
import request from "@/utils/request";

// ── 数据源与元数据 ──

/** 当前项目可用数据源列表 GET /da/dataSource/getDaDatasourceList */
export const getRealtimeDatasourceList = (params) =>
  request({
    url: "/da/dataSource/getDaDatasourceList",
    method: "get",
    params,
  });

/** 数据源下的库/模式范围 GET /mc/task/getRealtimeMcTaskScopeList/{id} */
export const getRealtimeScopeList = (id) =>
  request({
    url: `/mc/task/getRealtimeMcTaskScopeList/${id}`,
    method: "get",
  });

/** 数据源下的表清单 GET /da/dataSource/tableList/{id} */
export const getRealtimeTableList = (id, params = {}) =>
  request({
    url: `/da/dataSource/tableList/${id}`,
    method: "get",
    params: { includeView: false, limit: -1, ...params },
  });

/** 单表字段结构 POST /da/dataSource/columnsList */
export const getRealtimeColumns = (data) =>
  request({
    url: "/da/dataSource/columnsList",
    method: "post",
    data,
  });

// ── 组合能力与预检 ──

/** 查询连接器组合能力 GET /dpp/realtimeSyncTask/capabilities */
export const getRealtimeCapabilities = (params) =>
  request({
    url: "/dpp/realtimeSyncTask/capabilities",
    method: "get",
    params,
  });

/** 预检选表与字段映射 POST /dpp/realtimeSyncTask/preview */
export const previewRealtimeSyncTask = (data) =>
  request({
    url: "/dpp/realtimeSyncTask/preview",
    method: "post",
    data,
  });

// ── 任务保存、列表与详情 ──

/** 预建草稿 POST /dpp/etlTask/createEtlTaskFront */
export const createRealtimeDraft = (data) =>
  request({
    url: "/dpp/etlTask/createEtlTaskFront",
    method: "post",
    data,
  });

/** 新增任务（正式保存） POST /dpp/realtimeSyncTask */
export const createRealtimeSyncTask = (data) =>
  request({
    url: "/dpp/realtimeSyncTask",
    method: "post",
    data,
  });

/** 编辑或暂存任务 PUT /dpp/realtimeSyncTask，localSave=true 为暂存 */
export const updateRealtimeSyncTask = (data, localSave = false) =>
  request({
    url: "/dpp/realtimeSyncTask",
    method: "put",
    ...(localSave ? { params: { localSave: true } } : {}),
    data,
  });

/** 任务分页列表 GET /dpp/etlTask/listDBSyncTask（调用方传 type=5&processType=1） */
export const listRealtimeDbSyncTask = (query) => {
  // 排序回传值需转成列表 SQL 的 asc/desc, 与离线/实时同步列表口径一致
  const { isAsc, ...rest } = query || {};
  return request({
    url: "/dpp/etlTask/listDBSyncTask",
    method: "get",
    params: {
      ...rest,
      isAsc: { descending: "desc", ascending: "asc" }[isAsc] || isAsc || "desc",
    },
  });
};

/** 顶部统计 GET /dpp/etlTask/statistics（taskType=5&processType=1） */
export const getRealtimeTaskStatistics = (params) =>
  request({
    url: "/dpp/etlTask/statistics",
    method: "get",
    params,
  });

/** 任务详情 GET /dpp/etlTask/dbSyncTask/{id} */
export const getRealtimeSyncTaskDetail = (id) =>
  request({
    url: `/dpp/etlTask/dbSyncTask/${id}`,
    method: "get",
  });

/** 上线/下线 POST /dpp/etlTask/updateReleaseJobTask */
export const releaseRealtimeSyncTask = (data) =>
  request({
    url: "/dpp/etlTask/updateReleaseJobTask",
    method: "post",
    data,
  });

/** 启动整任务 PUT /dpp/etlTask/startDppEtlTask/{id}（传已上线任务 ID） */
export const startRealtimeSyncTask = (id) =>
  request({
    url: `/dpp/etlTask/startDppEtlTask/${id}`,
    method: "put",
  });

/** 删除前校验 GET /dpp/etlTask/batchDeleteCheck/{ids} */
export const checkRealtimeDelete = (ids) =>
  request({
    url: `/dpp/etlTask/batchDeleteCheck/${ids}`,
    method: "get",
  });

/** 删除任务 DELETE /dpp/etlTask/{ids} */
export const deleteRealtimeSyncTask = (ids) =>
  request({
    url: `/dpp/etlTask/${ids}`,
    method: "delete",
  });

// ── 实例、运行控制与日志 ──

/** 整库实时实例分页 GET /dpp/allDbSyncTaskInstance/list */
export const listRealtimeInstance = (params) =>
  request({
    url: "/dpp/allDbSyncTaskInstance/list",
    method: "get",
    params,
  });

/** 实例详情 GET /dpp/allDbSyncTaskInstance/{id} */
export const getRealtimeInstance = (id) =>
  request({
    url: `/dpp/allDbSyncTaskInstance/${id}`,
    method: "get",
  });

/** 实例指标 GET /dpp/allDbSyncTaskInstance/metrics/{id} */
export const getRealtimeInstanceMetrics = (id) =>
  request({
    url: `/dpp/allDbSyncTaskInstance/metrics/${id}`,
    method: "get",
  });

/** 实例分表指标 GET /dpp/allDbSyncTaskInstance/tables/{id} */
export const getRealtimeInstanceTables = (id) =>
  request({
    url: `/dpp/allDbSyncTaskInstance/tables/${id}`,
    method: "get",
  });

/** 实例统计 GET /dpp/etlTaskInstance/statistics（taskType=5&processType=1） */
export const getRealtimeInstanceStatistics = (params) =>
  request({
    url: "/dpp/etlTaskInstance/statistics",
    method: "get",
    params,
  });

/** 暂停实例 POST /dpp/etlTaskInstance/pauseDBSyncTask/{id} */
export const pauseRealtimeInstance = (id) =>
  request({
    url: `/dpp/etlTaskInstance/pauseDBSyncTask/${id}`,
    method: "post",
  });

/** 恢复实例 POST /dpp/etlTaskInstance/resumeDBSyncTask/{id} */
export const resumeRealtimeInstance = (id) =>
  request({
    url: `/dpp/etlTaskInstance/resumeDBSyncTask/${id}`,
    method: "post",
  });

/** 停止实例 POST /dpp/etlTaskInstance/stopDBSyncTask/{id} */
export const stopRealtimeInstance = (id) =>
  request({
    url: `/dpp/etlTaskInstance/stopDBSyncTask/${id}`,
    method: "post",
  });

/** 运行日志 POST /dpp/etlTaskInstance/getLog/{id} */
export const getRealtimeInstanceLog = (id) =>
  request({
    url: `/dpp/etlTaskInstance/getLog/${id}`,
    method: "post",
  });
