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
import { parseStrEmpty } from '@/utils/anivia.js';

// Query user list
export function listUser(query) {
    return request({
        url: '/system/user/list',
        method: 'get',
        params: query
    });
}

// Query user details
export function getUser(userId) {
    return request({
        url: '/system/user/' + parseStrEmpty(userId),
        method: 'get'
    });
}

// Add new user
export function addUser(data) {
    return request({
        url: '/system/user',
        method: 'post',
        data: data
    });
}

// Modify user
export function updateUser(data) {
    return request({
        url: '/system/user',
        method: 'put',
        data: data
    });
}

// Delete user
export function delUser(userId) {
    return request({
        url: '/system/user/' + userId,
        method: 'delete'
    });
}

// User password reset
export function resetUserPwd(userId, password) {
    const data = {
        userId,
        password
    };
    return request({
        url: '/system/user/resetPwd',
        method: 'put',
        data: data
    });
}

// User status modification
export function changeUserStatus(userId, status) {
    const data = {
        userId,
        status
    };
    return request({
        url: '/system/user/changeStatus',
        method: 'put',
        data: data
    });
}

// Query user personal information
export function getUserProfile() {
    return request({
        url: '/system/user/profile',
        method: 'get'
    });
}

// Modify user personal information
export function updateUserProfile(data) {
    return request({
        url: '/system/user/profile',
        method: 'put',
        data: data
    });
}

// Update user apiToken
export function updateApiToken() {
    return request({
        url: '/system/user/profile/updateApiToken',
        method: 'put'
    });
}

// User password reset
export function updateUserPwd(oldPassword, newPassword) {
    const data = {
        oldPassword,
        newPassword
    };
    return request({
        url: '/system/user/profile/updatePwd',
        method: 'put',
        params: data
    });
}

// User avatar upload
export function uploadAvatar(data) {
    return request({
        url: '/system/user/profile/avatar',
        method: 'post',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        data: data
    });
}
// User avatar upload
export function avatarSystemContent(data) {
    return request({
        url: '/system/user/profile/avatarSystemContent',
        method: 'post',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        data: data
    });
}

// Query authorization roles
export function getAuthRole(userId) {
    return request({
        url: '/system/user/authRole/' + userId,
        method: 'get'
    });
}

// Save authorization role
export function updateAuthRole(data) {
    return request({
        url: '/system/user/authRole',
        method: 'put',
        params: data
    });
}

// Query department drop-down tree structure
export function deptTreeSelect() {
    return request({
        url: '/system/user/deptTree',
        method: 'get'
    });
}

export function deptTreeSelectNoPermi() {
    return request({
        url: '/system/user/noPermi/deptTree',
        method: 'get'
    });
}

//Department user drop-down tree structure
export function deptUserTree() {
    return request({
        url: '/system/user/userDeptTree',
        method: 'get'
    });
}
