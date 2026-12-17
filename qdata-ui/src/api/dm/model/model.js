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

// 查询逻辑模型列表
export function listDmModel(query) {
    return request({
        url: '/dm/model/list',
        method: 'get',
        params: query
    });
}

// 解析 SQL
export function parseSql(data) {
    return request({
        url: '/common/sqlParse',
        method: 'post',
        data: data
    });
}

// 按统计时效和完整粒度集合匹配唯一DWS汇总表。
export function matchDwsModel(dataTimeliness, statisticsEntityIds) {
    return request({
        url: '/dm/model/matchDws',
        method: 'get',
        params: { dataTimeliness, statisticsEntityIds: statisticsEntityIds.join(',') },
    });
}

// 新增逻辑模型
export function addDmModel(data) {
    return request({
        url: '/dm/model',
        method: 'post',
        data: data
    });
}

// 在同一事务中新增逻辑模型及字段
export function addDmModelWithColumns(data) {
    return request({
        url: '/dm/model/saveWithColumns',
        method: 'post',
        data: data
    });
}

// 修改逻辑模型
export function updateDmModel(data) {
    return request({
        url: '/dm/model',
        method: 'put',
        data: data
    });
}

// 新增汇总逻辑模型(DWS)
export function saveDws(data) {
    return request({
        url: '/dm/model/saveDws',
        method: 'post',
        data: data
    });
}

// 预览自动生成字段及默认关联维度
export function generateDefaultColumns(data) {
    return request({
        url: '/dm/model/generateDefaultColumns',
        method: 'post',
        data: data
    });
}

// 校验同业务对象同数据时效下是否已创建模型，id 仅在修改时传
export function hasCreatedModel(tableType, entityId, dataTimeliness, id) {
    const url = id != null
        ? `/dm/model/hasCreatedModel/${tableType}/${entityId}/${dataTimeliness}/${id}`
        : `/dm/model/hasCreatedModel/${tableType}/${entityId}/${dataTimeliness}`;
    return request({ url, method: 'post' });
}

// 获取逻辑模型详细信息
export function getDmModel(id) {
    return request({
        url: '/dm/model/' + id,
        method: 'get'
    });
}

// 删除逻辑模型
export function delDmModel(ids) {
    return request({ url: `/dm/model/${ids}`, method: 'delete' });
}

// 校验批量删除范围：已启用模型不可删除
export function checkDmModelBatchDelete(ids) {
    return request({ url: `/dm/model/batchDeleteCheck/${ids}`, method: 'get' });
}

// 修改逻辑模型状态
export function updateDmModelStatus(id, status) {
    return request({ url: `/dm/model/updateStatus/${id}/${status}`, method: 'post' });
}

// 获取汇总层左侧类目树
export function getDwsCatTree(query) {
    return request({
        url: '/dm/model/getDwsCatTree',
        method: 'get',
        params: query
    });
}

// 获取维度层左侧类目树
export function getDimCatTree(query) {
    return request({
        url: '/dm/model/getDimCatTree',
        method: 'get',
        params: query
    });
}

// 获取事实层左侧类目树
export function getDwdCatTree(query) {
    return request({
        url: '/dm/model/getDwdCatTree',
        method: 'get',
        params: query
    });
}

// 获取模型目录树（按数据板块 / 数仓分层 / 按来源系统，含已发布模型数量）
export function getModelTree(query) {
    return request({
        url: '/dm/model/getTree',
        method: 'get',
        params: query
    });
}

const tableTypes = { dimension: 'DIM', fact: 'DWD' };

export function listLogicalModels(kind, query = {}) {
    const params = { ...query, tableType: tableTypes[kind] };
    if (params.name && !params.modelName) {
        params.modelName = params.name;
        delete params.name;
    }
    if (params.ownerName && !params.contact) {
        params.contact = params.ownerName;
        delete params.ownerName;
    }
    if (typeof params.status === 'boolean') {
        params.status = params.status ? '1' : '0';
    }
    return listDmModel(params).then((response) => ({
        ...response,
        data: {
            ...(response.data || {}),
            rows: (response.data?.rows || []).map(normalizeModel),
        },
    }));
}

export function getLogicalModel(id) {
    return getDmModel(id).then((response) => ({
        ...response,
        data: normalizeModel(response.data),
    }));
}

export function saveLogicalModel(data) {
    const payload = { ...data };
    delete payload.kind;
    return payload.id ? updateDmModel(payload) : addDmModel(payload);
}

export const delModel = delDmModel;

function normalizeModel(row = {}) {
    return {
        ...row,
        name: row.name || row.modelComment || row.modelName,
        description: row.description || row.remark || row.modelComment,
        tableName: row.tableNameNotation || row.modelName,
        chineseName: row.modelComment || row.name,
        ownerName: row.ownerName || row.contact,
        ownerPhone: row.ownerPhone || row.contactNumber,
        status: row.status === undefined
            ? row.validFlag !== false
            : row.status === '1' || row.status === 1 || row.status === true,
        fieldCount: row.columnCount ?? row.fieldCount ?? 0,
        type: row.tableType === 'DIM'
            ? String(row.objType || '')
            : String(row.businessType || ''),
        relation: row.entityName || row.entityId,
        dataType: row.dataTimeliness,
        subjectGroup: row.dataSectionName || row.dataSectionId,
        subjectDomain: row.themeDomainName || row.themeDomainCode,
    };
}
