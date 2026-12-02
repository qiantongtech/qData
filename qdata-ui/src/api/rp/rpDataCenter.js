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

import request from "@/utils/rpRequest";

// Data type
export function catApiList(query) {
  return request({
    url: "/rp/attDoc/catApi/list",
    method: "get",
    params: query,
  });
}
// tree on left
export function rpDictList(query) {
  return request({
    url: `/rp/rpDict/list`,
    method: "get",
    params: query,
  });
}

// list
export function rpDocList(query) {
  return request({
    url: "/rp/rpDoc/list",
    method: "get",
    params: query,
  });
}

// New
export function rpDocAdd(data) {
  return request({
    url: "/rp/rpDoc",
    method: "post",
    data: data,
  });
}
// Delete
export function rpDocDel(id) {
  return request({
    url: "/rp/rpDoc/" + id,
    method: "delete",
  });
}
// dictionary
export function dictDataList(dictType) {
  return request({
    url: `/rp/dictData/type/${dictType}`,
    method: "get",
  });
}
