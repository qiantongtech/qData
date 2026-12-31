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

const url = "/dpp/scriptTemplate";
export const types = {
  1: "RDS SQL",
  2: "Doris SQL",
  3: "Hive SQL",
  4: "Spark SQL",
  5: "Flink SQL",
  6: "Shell",
  7: "Python",
};

export function listTemplates(params) {
  return request({ url: url + "/list", method: "get", params });
}

export function getTemplate(id, projectCode) {
  return request({ url: url + "/" + id, method: "get", params: { projectCode } });
}

export function saveTemplate({ id, projectCode, catId, catCode, name, ownerUserId, contactNumber, type, description, content, parameters }) {
  return request({
    url,
    method: id == null ? "post" : "put",
    data: { id, projectCode, catId, catCode, name, ownerUserId, contactNumber, type, description, content, parameters },
  });
}

export function changeTemplateStatus(ids, projectCode, enable) {
  return request({
    url: url + (enable ? "/enable" : "/disable"),
    method: "put",
    params: { projectCode },
    data: ids,
  });
}

export function deleteTemplates(ids, projectCode) {
  return request({ url: url + "/" + ids.join(","), method: "delete", params: { projectCode } });
}


export function runTemplate(data) {
  return request({ url: url + "/run", method: "post", data, headers: { repeatSubmit: false } });
}

export function getTemplateRun(projectCode, id) {
  return request({ url: url + "/run/" + id, method: "get", params: { projectCode } });
}

export function getTemplateRunLog(projectCode, id) {
  return request({ url: url + "/run/" + id + "/log", method: "get", params: { projectCode } });
}

export function stopTemplateRun(projectCode, id) {
  return request({ url: url + "/run/" + id + "/stop", method: "put", params: { projectCode } });
}
