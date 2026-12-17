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

import { ElMessage, ElMessageBox, ElNotification, ElLoading } from 'element-plus'

import { i18n } from '@/plugins/vueI18n'
let loadingInstance;

export default {
  // Message prompt
  msg(content) {
    ElMessage.info(content)
  },
  // error message
  msgError(content) {
    ElMessage.error(content)
  },
  // success message
  msgSuccess(content) {
    ElMessage.success(content)
  },
  // warning message
  msgWarning(content) {
    ElMessage.warning(content)
  },
  // Pop up prompt
  alert(content) {
    ElMessageBox.alert(content, i18n.global.t('common.message.systemPrompt'))
  },
  // Error message
  alertError(content) {
    ElMessageBox.alert(content, i18n.global.t('common.message.systemPrompt'), { type: 'error' })
  },
  // Tips for success
  alertSuccess(content) {
    ElMessageBox.alert(content, i18n.global.t('common.message.systemPrompt'), { type: 'success' })
  },
  // Warning
  alertWarning(content) {
    ElMessageBox.alert(content, i18n.global.t('common.message.systemPrompt'), { type: 'warning' })
  },
  // Notification tips
  notify(content) {
    ElNotification.info(content)
  },
  // Error notification
  notifyError(content) {
    ElNotification.error(content);
  },
  // Success notification
  notifySuccess(content) {
    ElNotification.success(content)
  },
  // warning notification
  notifyWarning(content) {
    ElNotification.warning(content)
  },
  // Confirmation form
  confirm(content) {
    return ElMessageBox.confirm(content, i18n.global.t('common.message.systemPrompt'), {
      confirmButtonText: i18n.global.t('common.button.confirm'),
      cancelButtonText: i18n.global.t('common.button.cancel'),
      type: "warning",
    })
  },
  // Submit content
  prompt(content) {
    return ElMessageBox.prompt(content, i18n.global.t('common.message.systemPrompt'), {
      confirmButtonText: i18n.global.t('common.button.confirm'),
      cancelButtonText: i18n.global.t('common.button.cancel'),
      type: "warning",
    })
  },
  // Open mask layer
  loading(content) {
    loadingInstance = ElLoading.service({
      lock: true,
      text: content,
      background: "rgba(0, 0, 0, 0.7)",
    })
  },
  // Turn off mask layer
  closeLoading() {
    loadingInstance.close();
  }
}
