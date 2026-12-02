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

// Quality Rules Asynchronous Registration Center
// Purpose:
// - Uniformly maintain the mapping of "rule type key → subcomponent path"
// - Load subcomponents on demand through import.meta.glob and defineAsyncComponent to reduce the size of the first screen
// Extension steps:
// 1) Add subcomponent files in the components/rule directory
// 2) Add the mapping between key and componentPath in ruleRegistry
// 3) The rule type key needs to be consistent with the form.ruleType used by the backend/page
import { defineAsyncComponent } from "vue"
const modules = import.meta.glob("./**/*.vue")

export const ruleRegistry = {
  DECIMAL_PRECISION_VALIDATION: { label: '数值精度校验', componentPath: "./decimalScaleRule.vue" },
  CHARACTER_VALIDATION: { label: '字符串类型校验', componentPath: "./characterValidationRule.vue" },
  LENGTH_VALIDATION: { label: '字段长度范围校验', componentPath: "./lengthRangeRule.vue" },
  NUMERIC_RANGE_VALIDATION: { label: '数值字段范围校验', componentPath: "./numberRangeRule.vue" },
  ENUM_VALIDATION: { label: '枚举值校验', componentPath: "./enumRule.vue" },
  GROUP_FIELD_COMPLETENESS: { label: '字段组完整性校验', componentPath: "./combinerFieldUniqueRule.vue" },
  TIME_ORDER_VALIDATION: { label: '时间字段先后顺序校验', componentPath: "./timeOrderRule.vue" },
}

// Obtain rule meta-information: used to display basic descriptions such as label
export function getRuleConfig(key) {
  return ruleRegistry[key] || null
}

// Get the rule asynchronous component:
// - If the path does not appear in modules (the file does not exist or the path does not match), return null
// - Use defineAsyncComponent wrapper to achieve lazy loading
export function getRuleComponent(key) {
  const cfg = getRuleConfig(key)
  const path = cfg?.componentPath
  if (!path || !modules[path]) return null
  return defineAsyncComponent(() => modules[path]())
}
