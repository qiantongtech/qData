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

/**
 * 离线同步 / 实时同步 / 整库同步实例日志。
 * 运行中由后端直接从 SeaTunnel 拉取作业日志；其余状态与 getLogByTaskInstanceId 返回一致。
 * 返回结构与 getLogByTaskInstanceId 相同: { data: { status, log, logList, ... } }
 */
export const getSeaTunnelLiveLog = (taskInstanceId) =>
  request({
    url: "/dpp/etlTaskInstance/getLog/" + taskInstanceId,
    method: "post"
  });
