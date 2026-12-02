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

// Query library metadata list
export function listDb(query) {
    return request({
        url: '/mc/db/list',
        method: 'get',
        params: query
    });
}

// Query library metadata details
export function getDb(id) {
    return request({
        url: '/mc/db/' + id,
        method: 'get'
    });
}

// Add new library metadata
export function addDb(data) {
    return request({
        url: '/mc/db',
        method: 'post',
        data: data
    });
}

// Modify library metadata
export function updateDb(data) {
    return request({
        url: '/mc/db',
        method: 'put',
        data: data
    });
}

// Delete library metadata
export function delDb(id) {
    return request({
        url: '/mc/unreleased/db/' + id,
        method: 'delete'
    });
}

// Modify library metadata status
export function updateDbStatus(data) {
    return request({
        url: '/mc/unreleased/db/toggle',
        method: 'post',
        data
    });
}

// Get the deleteable columns of library metadata
export function batchDeleteCheck(id) {
    return request({
        url: '/mc/unreleased/db/batchDeleteCheck/' + id,
        method: 'get'
    });
}

