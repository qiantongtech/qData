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
import request from '@/utils/request';

// 获取六类建模统计卡片及周环比
export function getModelingSummary() {
  return request({
    url: '/dm/modeling/summary',
    method: 'get'
  });
}

// 获取成功发布到物理表的数量及占比
export function getPhysicalTableDistribution() {
  return request({
    url: '/dm/modeling/physicalTableDistribution',
    method: 'get'
  });
}

// 获取模型分层数量及占比
export function getLayerDistribution() {
  return request({
    url: '/dm/modeling/layerDistribution',
    method: 'get'
  });
}

// 获取最新最近动态
export function getRecentActivity(params) {
  return request({
    url: '/dm/recentActivity/latest',
    method: 'get',
    params
  });
}
