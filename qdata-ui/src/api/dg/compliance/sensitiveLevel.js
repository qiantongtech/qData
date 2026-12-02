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

// Query sensitivity level list
export function listDgSensitiveLevel(query) {
    return request({
        url: '/dg/sensitiveLevel/list',
        method: 'get',
        params: query
    });
}

// Query sensitivity level details
export function getDgSensitiveLevel(id) {
    return request({
        url: '/dg/sensitiveLevel/' + id,
        method: 'get'
    });
}

// Add sensitivity level
export function addDgSensitiveLevel(data) {
    return request({
        url: '/dg/sensitiveLevel',
        method: 'post',
        data: data
    });
}

// Modify status online/offline
export function updateStatus(id, status) {
    return request({
        url: `/dg/sensitiveLevel/updateStatus/${id}/${status}`,
        method: 'post'
    });
}

// Modify sensitivity level
export function updateDgSensitiveLevel(data) {
    return request({
        url: '/dg/sensitiveLevel',
        method: 'put',
        data: data
    });
}

// Delete sensitivity level
export function delDgSensitiveLevel(id) {
    return request({
        url: '/dg/sensitiveLevel/' + id,
        method: 'delete'
    });
}
