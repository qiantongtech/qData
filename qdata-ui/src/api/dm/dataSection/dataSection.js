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

export function getLayerNamingRules() {
  return request({
    url: "/dm/dataSection/layerNamingRules",
    method: "get",
  });
}

// 查询数据板块列表
export function listDataSection(query) {
  return request({
    url: "/dm/dataSection/list",
    method: "get",
    params: query,
  });
}

// 查询数据板块详细
export function getDataSection(id) {
  return request({
    url: `/dm/dataSection/${id}`,
    method: "get",
  });
}

// 新增数据板块
export function addDataSection(data) {
  return request({
    url: "/dm/dataSection",
    method: "post",
    data,
  });
}

// 修改数据板块
export function updateDataSection(data) {
  return request({
    url: "/dm/dataSection",
    method: "put",
    data,
  });
}

// 修改数据板块状态
export function updateDataSectionStatus(data) {
  return request({
    url: "/dm/dataSection/status",
    method: "put",
    data,
  });
}

// 删除数据板块
export function delDataSection(ids) {
  return request({
    url: `/dm/dataSection/${ids}`,
    method: "delete",
  });
}

// 批量删除前检查
export function checkDataSectionBatchDelete(ids) {
  return request({
    url: `/dm/dataSection/batchDeleteCheck/${Array.isArray(ids) ? ids.join(",") : ids}`,
    method: "get",
  });
}

// 查询命名规则列表
export function listNamingRule(query) {
  return request({
    url: "/dm/dataSection/namingRule/list",
    method: "get",
    params: query,
  });
}
