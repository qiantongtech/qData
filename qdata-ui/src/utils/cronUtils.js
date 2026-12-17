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

// cronUtils.js

import cronstrue from "cronstrue";
import "cronstrue/locales/zh_CN";
import "cronstrue/locales/en";
import "cronstrue/locales/ja";

import { i18n } from '@/plugins/vueI18n'

/**
 * Get translation value
 * @param {string} key - translation key
 * @param {string} fallback - default value
 * @returns {string} - the translated string
 */
function getTranslation(key, fallback) {
  if (i18n && i18n.global && i18n.global.t) {
    try {
      return i18n.global.t(key);
    } catch (e) {
      console.warn(`Translation key not found: ${key}`);
      return fallback;
    }
  }
  return fallback;
}

/**
 * Convert Cron expressions into descriptions in the corresponding language
 * @param {string} cron - Cron expression
 * @returns {string} - converted description
 */
export function cronToZh(cron) {
  if (!cron) return "";
  const localeMap = {
    'zh-CN': 'zh_CN',
    'ja-JP': 'ja',
    'en-US': 'en',
  }

  try {
    return (
      cronstrue.toString(cron, { locale: localeMap[i18n.global.locale.value], use24HourTimeFormat: true }) +
      " " + getTranslation('common.crontab.cronUtils.execute', '执行')
    );
  } catch (error) {
    return getTranslation('common.crontab.cronUtils.invalidExpression', '无效的 Cron 表达式');
  }
}

export function formatScheduleTime(expression) {
  const description = cronToZh(expression, "请检查调度时间设置");
  return description.replace(/^在(\d{2}:\d{2}(?::\d{2})?) 执行$/, "每天 $1 执行");
}
