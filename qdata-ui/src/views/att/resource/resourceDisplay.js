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

import { ElMessage } from 'element-plus';
import moment from 'moment';
import { writeClipboardText } from '@/directive/common/copyText.js';
import { i18n } from '@/plugins/vueI18n';

export const getEngines = t => ({ SPARK: 'Spark', FLINK: 'Flink', NONE: t('att.resource.noEngine') });
export const getTaskTabs = t => ({ offline: t('att.resource.taskOffline'), realtime: t('att.resource.taskRealtime') });
export const getExecutionStates = t => ({ success: t('att.resource.success'), failed: t('att.resource.failure'), running: t('att.resource.running'), notrun: t('att.resource.notRun') });
export const fileTypeGroups = {
  docs: ['XLSX', 'XLS', 'DOCX', 'DOC', 'PPTX', 'PPT', 'PDF', 'TXT', 'LOG', 'MD'],
  dataConfig: ['CSV', 'TSV', 'JSON', 'XML', 'YAML', 'YML', 'PROPERTIES', 'CONF', 'INI'],
  scriptsCode: ['SQL', 'PY', 'SH', 'JAVA', 'SCALA', 'CPP', 'CC', 'CXX', 'H', 'HPP'],
  archivesImages: ['ZIP', 'TAR', 'TAR.GZ', 'TGZ', 'GZ', '7Z', 'RAR', 'PNG', 'JPG', 'JPEG'],
};

export const normalizeFileType = value => String(value || '').trim().replace(/^\.+/, '').toUpperCase();
export const validFileType = value => /^[\w.+#\-\u4e00-\u9fa5]{1,20}$/.test(value);

export function detectFileType(name) {
  if (!name?.includes('.')) return '';
  const compound = name.match(/\.(tar\.(?:gz|bz2|xz))$/i);
  const type = normalizeFileType(compound?.[1] || name.slice(name.lastIndexOf('.') + 1));
  return validFileType(type) ? type : '';
}

export function matchesResourceType(name, type) {
  return type === 'JAR' ? detectFileType(name) === 'JAR' : Boolean(type);
}

export function formatSize(size) {
  if (size == null) return '—';
  if (size < 1024) return size + ' B';
  const unit = Math.min(Math.floor(Math.log(size) / Math.log(1024)), 3);
  return (size / 1024 ** unit).toFixed(1) + ' ' + ['B', 'KB', 'MB', 'GB'][unit];
}

export function formatTime(value, format = 'YYYY-MM-DD HH:mm') {
  if (!value) return '—';
  const date = moment(value);
  return date.isValid() ? date.format(format) : '—';
}

export async function copyPath(path) {
  try {
    await writeClipboardText(path);
    ElMessage.success(i18n.global.t('att.resource.copied'));
  } catch {
    ElMessage.warning(i18n.global.t('att.resource.copyManually') + path);
  }
}

export function formatVersion(version) {
  if (version == null || version === '') return '-';
  return /^\d+$/.test(String(version)) ? `${version}.0.0` : String(version);
}
