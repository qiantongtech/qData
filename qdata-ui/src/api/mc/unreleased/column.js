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

// Query field metadata list
export function listColumn(query) {
    return request({
        url: '/mc/column/list',
        method: 'get',
        params: query
    });
}

// Query field metadata details
export function getColumn(id) {
    return request({
        url: '/mc/column/' + id,
        method: 'get'
    });
}

// Add new field metadata
export function addColumn(data) {
    return request({
        url: '/mc/column',
        method: 'post',
        data: data
    });
}

// Modify field metadata
export function updateColumn(data) {
    return request({
        url: '/mc/column',
        method: 'put',
        data: data
    });
}

// Remove field metadata
export function delColumn(id) {
    return request({
        url: '/mc/column/' + id,
        method: 'delete'
    });
}

// Modify field metadata status
export function updateColumnStatus(data) {
    return request({
        url: '/mc/column/toggle',
        method: 'post',
        data
    });
}

// Staging field metadata
export function draftColumn(data) {
    return request({
        url: '/mc/column/draft',
        method: 'post',
        data: data
    });
}

// Get the deleteable columns of library metadata
export function batchDeleteCheck(id) {
    return request({
        url: '/mc/column/batchDeleteCheck/' + id,
        method: 'get'
    });
}
