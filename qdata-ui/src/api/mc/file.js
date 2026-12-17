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

import request from '@/utils/request.js';

// 查询文件元数据列表
export function listFile(query) {
    return request({
        url: '/mc/file/list',
        method: 'get',
        params: query
    });
}

// 查询文件元数据详情
export function getFile(id) {
    return request({
        url: '/mc/file/' + id,
        method: 'get'
    });
}

// 新增文件元数据
export function addFile(data) {
    return request({
        url: '/mc/file',
        method: 'post',
        data: data
    });
}

// 修改文件元数据
export function updateFile(data) {
    return request({
        url: '/mc/file',
        method: 'put',
        data: data
    });
}

// 删除文件元数据
export function delFile(id) {
    return request({
        url: '/mc/file/' + id,
        method: 'delete'
    });
}

// 启用/停用文件元数据
export function updateFileStatus(data) {
    return request({
        url: '/mc/file/toggle',
        method: 'post',
        data
    });
}

// 文件元数据转草稿
export function draftFile(data) {
    return request({
        url: '/mc/file/draft',
        method: 'post',
        data: data
    });
}
