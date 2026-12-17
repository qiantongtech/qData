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

// Query the list of published logical models
export function releaseList(query) {
    return request({
        url: '/dm/model/releaseList',
        method: 'get',
        params: query
    });
}

// Query logical model list
export function listDpModel(query) {
    return request({
        url: '/dm/model/list',
        method: 'get',
        params: query
    });
}

// Query logical model details
export function getDpModel(ID) {
    return request({
        url: '/dm/model/' + ID,
        method: 'get'
    });
}

// Add new logical model
export function addDpModel(data) {
    return request({
        url: '/dm/model',
        method: 'post',
        data: data
    });
}
// Add new logical model
export function dpModelColumn(data) {
    return request({
        url: '/dm/modelColumn/addList',
        method: 'post',
        data: data
    });
}
// Add new logical model
export function updateDpModel(data) {
    return request({
        url: '/dm/model',
        method: 'put',
        data: data
    });
}
// Modify logical model
// export function updateDpModel(data) {
//   return request({
//     url: '/dp/dpModelColumn/editList',
//     method: 'put',
//     data: data
//   })
// }

// Delete logical model
export function delDpModel(ID) {
    return request({
        url: '/dm/model/' + ID,
        method: 'delete'
    });
}

// Delete logical model fields
export function delDpModelColumn(ID) {
    return request({
        url: '/dm/model/columnAll/' + ID,
        method: 'delete'
    });
}
// Query the logical model category management list
export function listAttModelCat(query) {
    return request({
        url: '/att/modelCat/list',
        method: 'get',
        params: query
    });
}
// query tree
export function getTreeData(query) {
    return request({
        url: '/dm/model/getTree',
        method: 'get',
        params: query
    });
}
// Get table information
export function getDpModelColumnList(query) {
    return request({
        url: '/dm/modelColumn/getDpModelColumnList',
        method: 'get',
        params: query
    });
}
// Modify logical model
export function updateDpModelColumn(data) {
    return request({
        url: '/dm/modelColumn/editList',
        method: 'put',
        data: data
    });
}
// publish
export function createMaterializedTable(data) {
    return request({
        url: '/dm/modelMaterialized/createMaterializedTable',
        method: 'post',
        data: data
    });
}
// Data connection name
export function getDaDatasourceList(query) {
    return request({
        url: '/da/dataSource/getDaDatasourceList',
        method: 'get',
        params: query
    });
}
// Modify status
export function updateStatusDpDataModel(id, status) {
    return request({
        url: `/dm/model/updateStatus/${id}/${status}`,
        method: 'post'
    });
}
//table
export function tableList(ID, limit) {
    const idVal = typeof ID === 'object' ? ID.datasourceId : ID
    const params = typeof ID === 'object' ? { tableName: ID.tableName, limit } : { limit }
    return request({
        url: '/da/dataSource/tableList/' + idVal,
        method: 'get',
        params
    });
}
// table fields
export function columnsList(data) {
    return request({
        url: `/da/dataSource/columnsList`,
        method: 'post',
        data: data
    });
}

// Query logical model attribute information list
export function listDpModelColumn(query) {
    return request({
        url: '/dm/modelColumn/list',
        method: 'get',
        params: query
    })
}

// Query logical model attribute information details
export function getDpModelColumn(id) {
    return request({
        url: '/dm/modelColumn/' + id,
        method: 'get'
    })
}

// Added logical model attribute information
export function addDpModelColumn(data) {
    return request({
        url: '/dm/modelColumn',
        method: 'post',
        data: data
    })
}

// Modify logical model attribute information
export function updateDpModelColumns(data) {
    return request({
        url: '/dm/modelColumn',
        method: 'put',
        data: data
    })
}

// Delete logical model attribute information
export function delDpModelColumns(id) {
    return request({
        url: '/dm/modelColumn/' + id,
        method: 'delete'
    })
}
// Query the release model record list
export function listDpModelMaterialized(query) {
    return request({
        url: '/dm/modelMaterialized/list',
        method: 'get',
        params: query
    })
}

// Query release model record details
export function getDpModelMaterialized(id) {
    return request({
        url: '/dm/modelMaterialized/' + id,
        method: 'get'
    })
}

// Added release model record
export function addDpModelMaterialized(data) {
    return request({
        url: '/dm/modelMaterialized',
        method: 'post',
        data: data
    })
}

// Modify release model records
export function updateDpModelMaterialized(data) {
    return request({
        url: '/dm/modelMaterialized',
        method: 'put',
        data: data
    })
}

// Delete release model record
export function delDpModelMaterialized(id) {
    return request({
        url: '/dm/modelMaterialized/' + id,
        method: 'delete'
    })
}
// Delete model verification in batches
export function batchDeleteCheck(id) {
    return request({
        url: '/dm/model/batchDeleteCheck/' + id,
        method: 'get'
    });
}

// Unbind the association between a logical model and a data standard
export function unbindDocument(id) {
    return request({
        url: '/dm/model/unbindDocument/' + id,
        method: 'post'
    });
}
