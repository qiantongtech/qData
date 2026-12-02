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

// Query business domain list
export function listDomain(query) {
    return request({
        url: '/mc/domain/list',
        method: 'get',
        params: query
    });
}

// Query business domain details
export function getDomain(id) {
    return request({
        url: '/mc/domain/' + id,
        method: 'get'
    });
}

// Add new business domain
export function addDomain(data) {
    return request({
        url: '/mc/domain',
        method: 'post',
        data: data
    });
}

// Modify business domain
export function updateDomain(data) {
    return request({
        url: '/mc/domain',
        method: 'put',
        data: data
    });
}

// Delete business domain
export function delDomain(id) {
    return request({
        url: '/mc/domain/' + id,
        method: 'delete'
    });
}

// Modify business domain status
export function updateDomainStatus(id, validFlag) {
    return request({
        url: '/mc/domain',
        method: 'put',
        data: { id, validFlag }
    });
}

// Get the deleteable columns of the business domain
export function batchDeleteCheck(id) {
    return request({
        url: '/mc/domain/batchDeleteCheck/' + id,
        method: 'get'
    });
}
