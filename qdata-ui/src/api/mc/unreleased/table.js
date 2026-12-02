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

// Query table metadata list
export function listTable(query) {
    return request({
        url: '/mc/table/list',
        method: 'get',
        params: query
    });
}

// Query table metadata details
export function getTable(id) {
    return request({
        url: '/mc/table/' + id,
        method: 'get'
    });
}

// Add table metadata
export function addTable(data) {
    return request({
        url: '/mc/table',
        method: 'post',
        data: data
    });
}

// Modify table metadata
export function updateTable(data) {
    return request({
        url: '/mc/table',
        method: 'put',
        data: data
    });
}

// Delete table metadata
export function delTable(id) {
    return request({
        url: '/mc/table/' + id,
        method: 'delete'
    });
}

// Modify table metadata status
export function updateTableStatus(data) {
    return request({
        url: '/mc/table/toggle',
        method: 'post',
        data
    });
}

// Staging table metadata
export function draftTable(data) {
    return request({
        url: '/mc/table/draft',
        method: 'post',
        data: data
    });
}

// Get the deleteable columns of table metadata
export function batchDeleteCheck(id) {
    return request({
        url: '/mc/table/batchDeleteCheck/' + id,
        method: 'get'
    });
}

