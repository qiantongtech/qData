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

import { DatasourceTypes, config } from './config';
import {
    listDaDatasource,
    listDaDatasourceByProjectCode,
} from '@/api/da/dataSource/dataSource';

export function getDatasourceTypes(flag) {
    if (!flag || !config[flag]) return Object.values(DatasourceTypes);
    const rules = config[flag];

    return Object.keys(DatasourceTypes)
        .reduce((acc, key) => {
            if (rules[key] && rules[key] === 3) return acc;
            acc.push({ ...DatasourceTypes[key], disabled: rules[key] === 2 });
            return acc;
        }, [])
        .sort((a, b) => {
            if (a.disabled == b.disabled) return 0;
            return a.disabled ? 1 : -1;
        });
}

// 获取全部数据数据源
export function getDatasourceData(params, listApi) {
    const request = listApi === 'dpp'
        ? listDaDatasourceByProjectCode
        : listDaDatasource;
    return request(params).then((res) => {
        const rows = res.data.rows || [];
        rows.forEach((item) => {
            if (item.datasourceConfigs && typeof item.datasourceConfigs === 'string') {
                try {
                    item.datasourceConfigs = JSON.parse(item.datasourceConfigs);
                } catch {
                    item.datasourceConfigs = {};
                }
            } else if (!item.datasourceConfigs) {
                item.datasourceConfigs = {};
            }
        });
        return rows;
    });
}

// 根据flag获取可用数据源
export function getAvailableDatasource(data, flag) {
    if (!data) return [];
    if (!flag || !config[flag]) return data;
    const rules = config[flag];
    const types = Object.values(DatasourceTypes);
    return data
        .reduce((acc, item) => {
            if (!item.datasourceType) return acc;
            const type = types.find((type) => type.value === item.datasourceType);
            if (!type) return acc;
            if (rules[type.key] && rules[type.key] === 3) return acc;
            acc.push({ ...item, disabled: rules[type.key] === 2 });
            return acc;
        }, [])
        .sort((a, b) => {
            if (a.disabled == b.disabled) return 0;
            return a.disabled ? 1 : -1;
        });
}

export function getDatasourceActive(value) {
    return Object.values(DatasourceTypes).find((item) =>
        item.value?.toUpperCase() === value?.toUpperCase()
    );
}
