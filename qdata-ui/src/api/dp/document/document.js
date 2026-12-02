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

// Query standard information registration list
export function listDpDocument(query) {
    return request({
        url: '/dp/document/list',
        method: 'get',
        params: query
    })
}

// Query standard information registration details
export function getDpDocument(ID) {
    return request({
        url: '/dp/document/' + ID,
        method: 'get'
    })
}

// Add new standard information registration
export function addDpDocument(data) {
    return request({
        url: '/dp/document',
        method: 'post',
        data: data
    })
}

// Modify standard information registration
export function updateDpDocument(data) {
    return request({
        url: '/dp/document',
        method: 'put',
        data: data
    })
}

// Delete standard information registration
export function delDpDocument(ID) {
    return request({
        url: '/dp/document/' + ID,
        method: 'delete'
    })
}

export function listAttDocumentCat(query) {
    return request({
        url: 'att/documentCat/getAttDocumentCatList',
        method: 'get',
        params: query
    })
}
