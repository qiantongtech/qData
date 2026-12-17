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
import { listAttApiCat } from '@/api/ds/apiCat/apiCat';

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

const SEARCH_NODE = "API_SERVICE:SEARCH";
const PAGE_SIZE = 20;
const SEARCH_PAGE_SIZE = 100;
let activeSearch;

function apiNode(api) {
  return { ...api, type: "API", apiName: api.name };
}

async function findPublishedApis(keyword) {
  const term = keyword.toLowerCase();
  const matches = [];
  for (let pageNum = 1; ; pageNum += 1) {
    const { data } = await listDsApi({ pageNum, pageSize: SEARCH_PAGE_SIZE, status: "1" });
    for (const api of data.rows) {
      const path = String(api.apiUrl || "");
      const publishedPath = "/services/" + (api.apiVersion || "v1.0.0") + "/" + path.replace(/^\/+/, "");
      if ([api.name, path, publishedPath].some((value) => String(value || "").toLowerCase().includes(term))) {
        matches.push(apiNode(api));
      }
    }
    if (!data.rows.length || pageNum * SEARCH_PAGE_SIZE >= Number(data.total)) return matches;
  }
}

export async function getLineageTree({ keyword, nodeId, pageNum = 1 }) {
  if (!nodeId) {
    activeSearch = keyword ? { keyword, matches: null } : undefined;
    if (keyword) {
      return { code: 200, data: { rows: [
        { id: SEARCH_NODE, name: "搜索结果", keyword },
      ] } };
    }
  }

  if (nodeId === SEARCH_NODE) {
    const search = activeSearch?.keyword === keyword ? activeSearch : { keyword, matches: null };
    search.matches ||= findPublishedApis(keyword).catch((error) => {
      search.matches = null;
      throw error;
    });
    const matches = await search.matches;
    return { code: 200, data: {
      rows: matches.slice((pageNum - 1) * PAGE_SIZE, pageNum * PAGE_SIZE),
      total: matches.length,
    } };
  }

  const categoriesPromise = pageNum === 1
    ? listAttApiCat({ validFlag: true })
    : Promise.resolve({ data: [] });
  const apisPromise = nodeId
    ? listDsApi({ pageNum, pageSize: PAGE_SIZE, status: "1", catIds: [nodeId] })
    : Promise.resolve({ data: { rows: [], total: 0 } });

  const [categories, apis] = await Promise.all([categoriesPromise, apisPromise]);
  const folders = (categories.data || []).filter((category) =>
    String(category.parentId || 0) === String(nodeId || 0)
  );
  return { code: 200, data: {
    rows: [...folders, ...apis.data.rows.map(apiNode)],
    total: apis.data.total,
  } };
}

export async function executeApiTest(data, { cancelToken, timeout } = {}) {
    const controller = new AbortController();
    const cancel = () => controller.abort();
    cancelToken?.subscribe(cancel);
    try {
        return await request({
            url: '/ds/api/test/execute',
            method: 'post',
            data,
            headers: { repeatSubmit: false },
            signal: controller.signal,
            timeout
        });
    } finally {
        cancelToken?.unsubscribe(cancel);
    }
}
