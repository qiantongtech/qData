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

import request from '@/utils/rpRequest';

// tree on left
export function catApiList(query) {
    return request({
        url: '/rp/attApi/catApi/list',
        method: 'get',
        params: query
    });
}

// list
export function dsApiList(query) {
    return request({
        url: '/rp/dsApi/list',
        method: 'get',
        params: query
    });
}

// List details
export function dsApiView(id) {
    return request({
        url: '/rp/dsApi/' + id,
        method: 'get'
    });
}

// Check my application statistics in Personal Center
export function applyCount() {
    return request({
        url: '/rp/dsApi/applyCount',
        method: 'get'
    });
}

// List of APIs that can be applied for
export function areaDict(data) {
    return request({
        url: '/rp/rpDict/areaDict',
        method: 'post',
        data: data
    });
}

export function applyAdd(data) {
    return request({
        url: '/da/apply',
        method: 'post',
        data: data
    });
}

export function applyEdit(data) {
    return request({
        url: '/da/apply',
        method: 'put',
        data: data
    });
}

// Query API application service details
export function getDsApiApply(id) {
    return request({
        url: '/da/apply/' + id,
        method: 'get'
    });
}

// Delete API application service
export function applyDel(id) {
    return request({
        url: '/da/apply/' + id,
        method: 'delete'
    });
}
