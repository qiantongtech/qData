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
import { encrypt, isDecrypted } from '@/utils/aesEncrypt';

// Query data source list
export function listDaDatasource(query) {
    return request({
        url: '/da/dataSource/list',
        method: 'get',
        params: query
    });
}

export function daList(query) {
    return request({
        url: '/da/list',
        method: 'get',
        params: query
    });
}
// Query data source list
export function sqlParse(data) {
    const submitData = { ...(data || {}) };
    if (typeof submitData.sql === 'string' && submitData.sql.trim() && !isDecrypted(submitData.sql)) {
        submitData.sql = encrypt(submitData.sql);
    }
    return request({
        url: '/da/dataSource/sqlParse',
        method: 'post',
        data: submitData
    });
}

// Kafka is excluded from data integration and is the data source list of the current project
export function listDaDatasourceNoKafkaByProjectCode(query) {
    return request({
        url: '/da/dataSource/dppNoKafka/list',
        method: 'get',
        params: query
    });
}

// Query the data source list of the R&D module
export function listDaDatasourceByProjectCode(query) {
    return request({
        url: '/da/dataSource/dpp/list',
        method: 'get',
        params: query
    });
}

// Query the data source list of the R&D module
export function noDppAdd(query) {
    return request({
        url: '/da/dataSource/noDppAdd/list',
        method: 'get',
        params: query
    });
}

// Query data source list
export function getDaDatasourceList(query) {
    return request({
        url: '/da/dataSource/getDataSourceByAsset',
        method: 'get',
        params: query
    });
}

// Query data source details
export function getDaDatasource(id) {
    return request({
        url: '/da/dataSource/' + id,
        method: 'get'
    });
}

// Query data source details
export function clientsTest(id, options = {}) {
    return request({
        url: '/da/dataSource/clientsTest/' + id,
        method: 'get',
        headers: {
            hideErrorMessage: options.hideErrorMessage === true
        }
    });
}

// 数据源连通性诊断
export function diagnoseDatasource(data) {
    return request({
        url: '/da/dataSource/diagnose',
        method: 'post',
        data: data
    });
}

// Add new data source
export function addDaDatasource(data) {
    return request({
        url: '/da/dataSource',
        method: 'post',
        data: data
    });
}

// Test datasource connection before creation
export function testDatasourceConnection(data) {
    return request({
        url: '/da/dataSource/testConnection',
        method: 'post',
        data: data
    });
}

// Modify data source
export function updateDaDatasource(data) {
    return request({
        url: '/da/dataSource',
        method: 'put',
        data: data
    });
}

// Delete data source
export function delDaDatasource(id) {
    return request({
        url: '/da/dataSource/' + id,
        method: 'delete'
    });
}

// Delete data source
export function removeDppOrDa(id, type) {
    return request({
        url: '/da/dataSource/' + id + '/' + type,
        method: 'delete'
    });
}

// Modify status
export function editDatasourceStatus(id, status, options = {}) {
    return request({
        url: `/da/dataSource/editDatasourceStatus/${id}/${status}`,
        method: 'get',
        headers: {
            hideErrorMessage: options.hideErrorMessage === true
        }
    });
}

export function tableList(id) {
    return request({
        url: `/da/dataSource/tableList/${id}`,
        method: 'get',
    });
}

// table fields
export function columnsList(data, options = {}) {
    return request({
        url: `/da/dataSource/columnsList`,
        method: 'post',
        data,
        ...(options.quiet ? { headers: { hideErrorMessage: true, repeatSubmit: false } } : {})
    });
}

// Get table information based on id
export function getTablesByDataSourceId(query) {
    return request({
        url: '/da/asset/getTablesByDataSourceId',
        method: 'get',
        params: query
    });
}

// Get table information based on id
export function getColumnByAssetId(query) {
    return request({
        url: '/da/assetColumn/getColumnByAssetId',
        method: 'get',
        params: query
    });
}

// Query the data source list of the R&D module
export function executeSqlQuery(query) {
    return request({
        url: '/da/dataSource/executeSqlQuery',
        method: 'get',
        params: query
    });
}
// Data asset asset application list
export function getDaAssetRespList(query) {
    return request({
        url: '/da/asset/getDaAssetRespList',
        method: 'get',
        params: query
    });
}
