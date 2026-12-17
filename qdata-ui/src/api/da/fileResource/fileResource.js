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

// 查询文件资源数据源列表
export function getFileResourceStatistics(query) {
  return request({
    url: '/da/fileResource/statistics',
    method: 'get',
    params: query
  })
}

// 查询文件资源树
export function getFileResourceTree(query) {
  return request({
    url: '/da/fileResource/tree',
    method: 'get',
    params: query
  })
}

// 查询文件资源列表
export function listFileResource(query) {
  return request({
    url: '/da/fileResource/list',
    method: 'get',
    params: query
  })
}

// 上传文件资源
export function uploadFileResource(data) {
  return request({
    url: '/da/fileResource/upload',
    method: 'post',
    data: data
  })
}

// 批量上传文件资源
export function batchUploadFileResource(data) {
  return request({
    url: '/da/fileResource/batch-upload',
    method: 'post',
    data: data,
    headers: {
      'Content-Type': 'multipart/form-data',
      repeatSubmit: false
    }
  })
}

// 下载文件资源
export function downloadFileResource(params) {
  return request({
    url: '/da/fileResource/download',
    method: 'get',
    params: params,
    responseType: 'blob'
  })
}

// 预览文件资源
export function previewFileResource(params) {
  return request({
    url: '/da/fileResource/preview',
    method: 'get',
    params: params
  })
}

// 批量下载文件资源
export function batchDownloadFileResource(data) {
  return request({
    url: '/da/fileResource/batch-download',
    method: 'post',
    data: data,
    responseType: 'blob'
  })
}

// 创建文件资源文件夹
export function createFileResourceFolder(data) {
  return request({
    url: '/da/fileResource/folder',
    method: 'post',
    data: data
  })
}

// 重命名文件资源
export function renameFileResource(data) {
  return request({
    url: '/da/fileResource/rename',
    method: 'put',
    data: data
  })
}

// 删除文件资源
export function deleteFileResource(params) {
  return request({
    url: '/da/fileResource/delete',
    method: 'delete',
    data: params
  })
}

// 批量删除文件资源
export function batchDeleteFileResource(data) {
  return request({
    url: '/da/fileResource/batch-delete',
    method: 'delete',
    data: data
  })
}
