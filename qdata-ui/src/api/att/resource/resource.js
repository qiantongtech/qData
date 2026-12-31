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

import request, { download2 } from '@/utils/request';

const resourceUrl = '/att/resource';
const functionUrl = '/att/resourceFunction';

export function listAttResource(params) {
    return request({ url: resourceUrl + '/page', method: 'get', params });
}

export function getAttResource(id) {
    return request({ url: resourceUrl + '/' + id, method: 'get' });
}

function saveResource(url, resource, file) {
    const data = new FormData();
    data.append('resource', new Blob([JSON.stringify(resource)], { type: 'application/json' }));
    if (file) data.append('file', file);
    return request({
        url, method: 'post', headers: { 'Content-Type': 'multipart/form-data', repeatSubmit: false },
        data, timeout: 0,
    });
}

export function addAttResource(resource, file) {
    return saveResource(resourceUrl, resource, file);
}

export function updateAttResource(resource, file) {
    return saveResource(resourceUrl + '/save', resource, file);
}

export function listAttResourceOwners(params) {
    return request({ url: resourceUrl + '/owners', method: 'get', params });
}

export function checkAttResourceStatus(ids, enabled) {
    return request({ url: resourceUrl + '/status-check/' + enabled, method: 'post', data: ids, headers: { repeatSubmit: false } });
}

export function checkAttResourceDelete(ids) {
    return request({ url: resourceUrl + '/delete-check', method: 'post', data: ids, headers: { repeatSubmit: false } });
}

export function setAttResourceStatus(ids, enabled) {
    return request({ url: resourceUrl + '/status/' + enabled, method: 'put', data: ids });
}

export function getAttResourceTask(resourceId, taskId) {
    return request({ url: resourceUrl + '/' + resourceId + '/tasks/' + taskId, method: 'get' });
}

export function downloadAttResource(versionId, filename) {
    return download2(resourceUrl + '/version/' + versionId + '/download', {}, filename, { timeout: 0 });
}

export function delAttResource(id) {
    return request({ url: resourceUrl + '/' + id, method: 'delete' });
}

export function listAttResourceFunction(params) {
    return request({ url: functionUrl + '/page', method: 'get', params });
}

export function getAttResourceFunction(id) {
    return request({ url: functionUrl + '/' + id, method: 'get' });
}

export function addAttResourceFunction(data) {
    return request({ url: functionUrl, method: 'post', data });
}

export function updateAttResourceFunction(data) {
    return request({ url: functionUrl, method: 'put', data });
}

export function delAttResourceFunction(id) {
    return request({ url: functionUrl + '/' + id, method: 'delete' });
}

// The compute-engine module owns this endpoint. Older servers can omit it.
export function listAvailableComputeEngines(projectId, engineType) {
    return request({
        url: '/dpp/computeEngine/available',
        method: 'get',
        params: { projectId, engineType },
        headers: { hideErrorMessage: true },
    });
}
