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

// 查询数据资产集市列表
export function listAssetMart(query) {
    return request({
        url: '/da/assetMart/list',
        method: 'get',
        params: query
    })
}

// 查询数据资产集市详细
export function getAssetMart(id, applyId) {
    return request({
        url: '/da/assetMart/' + id + '/' + applyId,
        method: 'get'
    })
}

// 新增数据资产集市
export function addAssetMart(data) {
    return request({
        url: '/da/assetMart',
        method: 'post',
        data: data
    })
}

// 修改数据资产集市
export function updateAssetMart(data) {
    return request({
        url: '/da/assetMart',
        method: 'put',
        data: data
    })
}

// 删除数据资产集市
export function delAssetMart(id) {
    return request({
        url: '/da/assetMart/' + id,
        method: 'delete'
    })
}

// 按状态统计数据资产
export function countByStatus(query) {
    return request({
        url: '/da/assetMart/countByStatus',
        method: 'get',
        params: query
    })
}

// 文件下载
export function assetFileDownload(data) {
    return request({
        url: '/da/assetMart/assetFileDownload',
        method: 'post',
        data: data,
        responseType: 'blob'
    })
}
