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

import { DatasourceConfig, DatasourceTypes, config } from "./config";
import {
  createDatasourceTypeFilter,
  getTypeConfig,
  isDatasourceTypeAllowed,
} from "./typeFilter";

export const DEFAULT_DATASOURCE_TYPE_SELECTOR_FLAG = "datasource";

function getRules(flag) {
  return config?.[flag || DEFAULT_DATASOURCE_TYPE_SELECTOR_FLAG] || {};
}

function sortDisabledLast(a, b) {
  if (a.disabled == b.disabled) return 0;
  return a.disabled ? 1 : -1;
}

export function getDatasourceTypeSelectorTypes(options = {}) {
  const { flag = DEFAULT_DATASOURCE_TYPE_SELECTOR_FLAG, datasourceType } =
    options || {};
  const rules = getRules(flag);
  const filter = createDatasourceTypeFilter(datasourceType, getTypeConfig);
  const seenKeys = new Set();

  return Object.values(DatasourceTypes)
    .filter((type) => {
      if (!type?.key || seenKeys.has(type.key)) return false;
      seenKeys.add(type.key);
      if (!isDatasourceTypeAllowed(type, filter, getTypeConfig)) return false;
      return rules[type.key] !== 3;
    })
    .map((type) => ({
      ...type,
      disabled: rules[type.key] === 2,
    }))
    .sort(sortDisabledLast);
}

export function getDatasourceTypeSelectorCategories(
  types = getDatasourceTypeSelectorTypes()
) {
  const categoryKeys = new Set(types.map((type) => type.category));

  return DatasourceConfig.filter((category) => {
    return categoryKeys.has(category.key);
  }).map(({ key, label, icon }) => ({ key, label, icon }));
}
