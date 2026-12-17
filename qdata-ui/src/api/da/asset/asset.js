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

// Query data asset list
export function listDaAsset(query) {
    return request({
        url: '/da/asset/list',
        method: 'get',
        params: query
    });
}

// Query data asset list
export function listDppAsset(query) {
    return request({
        url: '/da/asset/dpp/list',
        method: 'get',
        params: query
    });
}

// Query data asset list
export function dppNoPageList(query) {
    return request({
        url: '/da/asset/dpp/noPage/list',
        method: 'get',
        params: query
    });
}
export function pageListByIds(query) {
    return request({
        url: '/da/asset/listAssetTag',
        method: 'get',
        params: query
    });
}

// Query data asset details
export function getDaAsset(id) {
    return request({
        url: '/da/asset/' + id,
        method: 'get'
    });
}

// 批量新增数据资产
export function batchAddDaAsset(data, params) {
    return request({
        url: '/da/asset/batch',
        params,
        method: 'post',
        data: data
    });
}

// Add new data assets
export function addDaAsset(data) {
    return request({
        url: '/da/asset',
        method: 'post',
        data: data
    });
}

// Add new data assets
export function bindResources(data) {
    return request({
        url: '/da/asset/bindResources',
        method: 'post',
        data: data
    });
}
// Modify data assets
export function updateDaAsset(data) {
    return request({
        url: '/da/asset',
        method: 'put',
        data: data
    });
}

// Delete data assets
export function delDaAsset(id) {
    return request({
        url: '/da/asset/' + id,
        method: 'delete'
    });
}

// Update data interface
export function startDaDiscoveryTask(data) {
    return request({
        url: `/da/asset/startDaDiscoveryTask`,
        method: 'put',
        data: data
    });
}

// file list
export function getFileList(query) {
    return request({
        url: '/da/dataSource/fileList',
        method: 'get',
        params: query
    });
}

// file list
export function uploadFile(query) {
    return request({
        url: '/da/dataSource/file',
        method: 'post',
        params: query
    });
}

// Data lineage
export function dataLineage(id) {
    return request({
        url: '/da/asset/dataLineage/' + id,
        method: 'get',
    });
}

// Get tree structure
export function getTreeData(query) {
    return request({
        url: '/da/asset/getTreeData',
        method: 'get',
        params: query
    });
}

// Batch publishing
export function batchPublish(data) {
    return request({
        url: '/da/asset/batchPublish',
        method: 'post',
        data: data
    });
}

