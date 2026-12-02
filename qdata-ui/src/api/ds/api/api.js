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

// Query API service list
export function checkApi() {
    return request({
        url: '/ds/api/checkApi',
        method: 'get'
    });
}

// Query the API service list.
export function listDsApi(query) {
    return request({
        url: '/ds/api/list',
        method: 'get',
        params: query
    });
}

// Query API service details
export function getDsApi(ID) {
    return request({
        url: '/ds/api/' + ID,
        method: 'get'
    });
}

// Add new API service
export function repeatFlag(data) {
    return request({
        url: '/ds/api/repeatFlag',
        method: 'post',
        data: data
    });
}

// Add new API service
export function addDsApi(data) {
    return request({
        url: '/ds/api',
        method: 'post',
        data: data
    });
}

// sql parsing
export function sqlParse(data) {
    return request({
        url: '/ds/api/sqlParse',
        method: 'post',
        data: data
    });
}

// sql parsing
export function serviceTesting(data) {
    if (data.headerJson !== null && typeof data.headerJson === 'object') {
        data.headerJson = JSON.stringify(data.headerJson)
    }
    return request({
        url: '/ds/api/serviceTesting',
        method: 'post',
        data: data
    });
}

// sql parsing
export function addDataApi(data) {
    return request({
        url: '/ds/api',
        method: 'post',
        data: data
    });
}

export function updateDataApi(data) {
    return request({
        url: '/ds/api',
        method: 'put',
        data: data
    });
}

// Modify API service
export function updateDsApi(data) {
    return request({
        url: '/ds/api',
        method: 'put',
        data: data
    });
}

// Delete API service
export function delDsApi(ID) {
    return request({
        url: '/ds/api/' + ID,
        method: 'delete'
    });
}

// Delete API service
export function listDataTable(ID) {
    return request({
        url: '/ds/api/listDataTable' + ID,
        method: 'get'
    });
}

// Enable API service
export function releaseDataApi(ID) {
    return request({
        url: '/ds/api/release/' + ID,
        method: 'get'
    });
}

// Disable API service
export function cancelDataApi(ID) {
    return request({
        url: '/ds/api/cancel/' + ID,
        method: 'get'
    });
}
export function queryServiceForwarding(data) {
    return request({
        url: '/ds/api/queryServiceForwarding',
        method: 'post',
        data: data
    });
}

export function selectByName(data) {
    return request({
        url: '/ds/api/selectList?name='+data,
        method: 'get',
    });
}
