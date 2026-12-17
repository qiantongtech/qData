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

import { defineAsyncComponent } from "vue"
const modules = import.meta.glob("./**/*.vue")

/**
 * Cleaning rule registration list: only maintain meta information and component paths
 * Component resolution is loaded on demand through import.meta.glob + defineAsyncComponent
 */
export const ruleRegistry = {
  "001": { label: "数值边界值调整", componentPath: "./numberBoundaryRule.vue" },
  "002": { label: "字段值替换", componentPath: "./fieldValueReplace.vue" },
  "006": { label: "手机格式统一", componentPath: "./phoneFormatUnified.vue" },
  "007": { label: "日期格式统一", componentPath: "./dateFormatter.vue" },
  "008": { label: "小数位数", componentPath: "./decimalFormatterRule.vue" },
  "009": { label: "去除字段空格", componentPath: "./trimSpaceRule.vue" },
  "010": { label: "字段前缀/后缀统一", componentPath: "./affixEditorRule.vue" },
  "011": { label: "正则表达式替换", componentPath: "./regexReplaceRule.vue" },
  "012": { label: "超长字段截断", componentPath: "./longFieldTruncator.vue" },
  "014": { label: "数值空值填充", componentPath: "./numberNullFill.vue" },
  "015": { label: "字符串空值填充", componentPath: "./stringNullFill.vue" },
  "017": { label: "日期空值填充", componentPath: "./dateNullFill.vue" },
  "019": { label: "组合字段为空删除", componentPath: "./emptyRule.vue" },
  "021": { label: "字段转大写", componentPath: "./emptyRule.vue" },
  "022": { label: "字段转小写", componentPath: "./emptyRule.vue" },
  "024": { label: "枚举值映射标准化", componentPath: "./enumMapRule/index.vue" },
  "025": { label: "按主键去重(保留首条)", componentPath: "./primaryKeyDedup.vue" },
  "029": { label: "按组合字段去重", componentPath: "./combinerFieldUniqueRule.vue" },
  "031": { label: "替换非法枚举值", componentPath: "./enumReplaceRule.vue" },
  "034": { label: "关键词脱敏", componentPath: "./keywordDesensitizationRule.vue" },
  "038": { label: "填补空时间为当前时间", componentPath: "./fillCurrentTimeRule.vue" },
  "039": { label: "清理过期记录", componentPath: "./cleanExpiredDataRule.vue" },
  EMPTY: { label: "占位规则", componentPath: "./emptyRule.vue" },
}

/**
 * Get rule meta information
 * @param {string} key rule code (ruleCode)
 * @returns {object|null}
 */
export function getRuleConfig(key) {
  return ruleRegistry[key] || null
}

/**
 * Get the rule asynchronous component
 * @param {string} key rule code (ruleCode)
 * @returns {import('vue').DefineComponent|null}
 */
export function getRuleComponent(key) {
  const cfg = getRuleConfig(key)
  const path = cfg?.componentPath
  if (!path || !modules[path]) return null
  return defineAsyncComponent(() => modules[path]())
}
