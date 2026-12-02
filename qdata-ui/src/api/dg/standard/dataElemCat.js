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

import request from '@/utils/request.js'

// Query the standard data element category management list
export function listElemCat(query) {
    return request({
        url: '/dg/dataElemCat/list',
        method: 'get',
        params: query
    })
}

// Query standard data element category management details
export function getElemCat(id) {
    return request({
        url: '/dg/dataElemCat/' + id,
        method: 'get'
    })
}

// Added standard data element category management
export function addElemCat(data) {
    return request({
        url: '/dg/dataElemCat',
        method: 'post',
        data: data
    })
}

// Modify standard data element category management
export function updateElemCat(data) {
    return request({
        url: '/dg/dataElemCat',
        method: 'put',
        data: data
    })
}

// Delete standard data element category management
export function delElemCat(id) {
    return request({
        url: '/dg/dataElemCat/' + id,
        method: 'delete'
    })
}
// Data element classification Batch deletion verification
export function batchDeleteCheck(ids) {
    return request({
        url: '/dg/dataElemCat/batchDeleteCheck/' + ids,
        method: 'get'
    })
}