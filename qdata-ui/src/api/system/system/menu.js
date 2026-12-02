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

import request from '@/utils/request.js';

const buildHeaders = (options = {}) => ({
    hideErrorMessage: options.hideErrorMessage === true
});

// Query menu list
export function listMenu(query) {
    return request({
        url: '/system/menu/list',
        method: 'get',
        params: query
    });
}

// Query menu details
export function getMenu(menuId) {
    return request({
        url: '/system/menu/' + menuId,
        method: 'get'
    });
}

// Query menu drop-down tree structure
export function treeselect() {
    return request({
        url: '/system/menu/treeselect',
        method: 'get'
    });
}

// Query menu drop-down tree structure based on role ID
export function roleMenuTreeselect(roleId) {
    return request({
        url: '/system/menu/roleMenuTreeselect/' + roleId,
        method: 'get'
    });
}

// Query menu drop-down tree structure (limited to data research and development module)
export function treeselectDpp(options = {}) {
    return request({
        url: '/system/menu/treeselectDpp',
        method: 'get',
        headers: buildHeaders(options)
    });
}

// Query the menu drop-down tree structure based on the role ID (only in the data research and development module)
export function roleMenuTreeselectDpp(roleId, options = {}) {
    return request({
        url: '/system/menu/roleMenuTreeselectDpp/' + roleId,
        method: 'get',
        headers: buildHeaders(options)
    });
}

// Query menu drop-down tree structure (excluding data research and development module)
export function treeselectNoDpp() {
    return request({
        url: '/system/menu/treeselectNoDpp',
        method: 'get'
    });
}

// Query the menu drop-down tree structure based on the role ID (excluding the data research and development module)
export function roleMenuTreeselectNoDpp(roleId) {
    return request({
        url: '/system/menu/roleMenuTreeselectNoDpp/' + roleId,
        method: 'get'
    });
}

// New menu
export function addMenu(data) {
    return request({
        url: '/system/menu',
        method: 'post',
        data: data
    });
}

// Modify menu
export function updateMenu(data) {
    return request({
        url: '/system/menu',
        method: 'put',
        data: data
    });
}

// delete menu
export function delMenu(menuId) {
    return request({
        url: '/system/menu/' + menuId,
        method: 'delete'
    });
}
