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
export const listBizConditionLogic = (params) =>
  request({
    url: '/dm/metric/bizCondition/logicTree/list',
    method: 'get',
    params,
  })
export const addBizConditionLogic = (data) =>
  request({ url: '/dm/metric/bizCondition/logicTree', method: 'post', data })
export const updateBizConditionLogic = (data) =>
  request({ url: '/dm/metric/bizCondition/logicTree', method: 'put', data })
export const delBizConditionLogic = (ids) =>
  request({ url: `/dm/metric/bizCondition/logicTree/${ids}`, method: 'delete' })
export const listBizConditionSegment = (params) =>
  request({
    url: '/dm/metric/bizCondition/segmentLogic/list',
    method: 'get',
    params,
  })
export const addBizConditionSegment = (data) =>
  request({ url: '/dm/metric/bizCondition/segmentLogic', method: 'post', data })
export const updateBizConditionSegment = (data) =>
  request({ url: '/dm/metric/bizCondition/segmentLogic', method: 'put', data })
export const delBizConditionSegment = (ids) =>
  request({
    url: `/dm/metric/bizCondition/segmentLogic/${ids}`,
    method: 'delete',
  })
