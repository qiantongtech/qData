<!--
  This file is part of qData.

  Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.

  Use, reproduction, modification, and distribution of this file are
  subject to the terms of the LICENSE file in the project root directory.

  For both commercial and non-commercial use, you must comply with the
  requirements in LICENSE to retain the qData logo, copyright notices,
  license notices, and attribution information. Any removal, concealment,
  obscuring, replacement, or modification of such marks or notices requires
  a separate commercial license obtained in advance from
  Jiangsu Qiantong Technology Co., Ltd.

  When reproducing, modifying, or distributing this file or derivative
  source code, you must retain this file header notice in its entirety.

  This notice is a summary of the license terms. The LICENSE file governs
  the specific rights and obligations.

  Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
-->

<template>
  <el-dialog
    v-model="visible"
    :title="config.title"
    width="660px"
    :close-on-click-modal="false"
    draggable
    @close="handleClose"
  >
    <div class="confirm-dialog">
      <p class="confirm-dialog__ask">{{ config.ask }}</p>
      <p v-if="config.tip" class="confirm-dialog__tip">{{ config.tip }}</p>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="settle(false)">取消</el-button>
        <el-button type="primary" @click="settle(true)">
          {{ config.confirmText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="ConfirmDialog">
import { ref } from "vue";

const visible = ref(false);
const config = ref({ title: "", ask: "", tip: "", confirmText: "确定" });

// Promise 的 resolve 句柄, 弹窗关闭后由 settle 消费并置空
let resolveConfirm = null;

/**
 * 打开确认弹窗
 * @param {{ title: string, ask: string, tip: string, confirmText: string }} options 弹窗内容
 * @returns {Promise<boolean>} 用户是否点击确认
 */
function open(options) {
  config.value = { confirmText: "确定", tip: "", ...options };
  visible.value = true;
  return new Promise((resolve) => {
    resolveConfirm = resolve;
  });
}

/**
 * 结束本次确认并关闭弹窗
 * @param {boolean} confirmed 是否点击确认
 * @returns {void}
 */
function settle(confirmed) {
  visible.value = false;
  const resolve = resolveConfirm;
  resolveConfirm = null;
  resolve?.(confirmed);
}

// 右上角关闭与 ESC 收起时按取消处理
function handleClose() {
  settle(false);
}

defineExpose({ open });
</script>

<style scoped lang="scss">
.confirm-dialog {
  display: flex;
  flex-direction: column;
  gap: var(--qt-space-2);
  /* 全局把 .el-dialog__body 的 padding 置零, 正文左右靠 .el-dialog 自身内边距与底部按钮对齐 */
  padding: var(--qt-space-2) 0 0;

  &__ask {
    margin: 0;
    font-weight: var(--qt-font-weight-bold);
    color: var(--qt-text-primary);
    white-space: pre-wrap;
  }

  &__tip {
    margin: 0;
    color: var(--qt-text-secondary);
    white-space: pre-wrap;
  }
}
</style>
