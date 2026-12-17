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
  <div class="app-container">
    <div class="qt-wizard__header">
      <qt-steps :steps="steps" :active-step="activeStep" @change="emit('stepChange', $event)" />
      <slot name="header-action" />
    </div>

    <div v-loading="loading" class="qt-wizard__body">
      <div class="infotop">
        <div class="qt-wizard__main">
          <slot />
        </div>

        <div class="qt-wizard__footer">
          <el-button
            :loading="saving"
            @click="emit('saveDraft')"
          >
            暂存
          </el-button>
          <el-button @click="emit('back')">返回列表</el-button>
          <el-button
            v-if="activeStep !== 0"
            plain
            @click="emit('previous')"
          >
            上一步
          </el-button>
          <el-button
            v-if="hasNextStep"
            type="primary"
            :loading="nextLoading"
            :disabled="nextDisabled"
            @click="emit('next')"
          >
            下一步
          </el-button>
          <el-button
            v-if="!isDraft || !hasNextStep"
            type="primary"
            :loading="saving"
            :disabled="confirmingSubmit || submitDisabled"
            @click="confirmSubmit"
          >
            确认并退出
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="TaskWizard">
/**
 * @file taskWizard.vue
 * @description 任务配置向导公共骨架：步骤条 + 内容区 + 底部操作栏。
 * 通用外观见 src/styles/common/anivia.scss，滚动布局由本组件维护。
 * 三个任务模块（整库同步 / 离线集成 / 实时集成）共用。
 */
import { ref } from "vue";
import { ElMessageBox } from "element-plus";

const props = defineProps({
  steps: { type: Array, required: true },
  activeStep: { type: Number, default: 0 },
  loading: { type: Boolean, default: false },
  saving: { type: Boolean, default: false },
  // 下一步校验进行中: 按钮展示 loading, 同时阻止重复点击
  nextLoading: { type: Boolean, default: false },
  nextDisabled: { type: Boolean, default: false },
  submitDisabled: { type: Boolean, default: false },
  hasNextStep: { type: Boolean, default: true },
  // 任务处于暂存(草稿)状态: 确认并退出只在最后一步展示
  isDraft: { type: Boolean, default: false },
});

const emit = defineEmits(["saveDraft", "back", "previous", "next", "submit", "stepChange"]);
const confirmingSubmit = ref(false);

async function confirmSubmit() {
  if (confirmingSubmit.value || props.submitDisabled) return;

  confirmingSubmit.value = true;
  try {
    await ElMessageBox.confirm("确定提交当前任务配置吗？", "确认提交", {
      confirmButtonText: "提交",
      cancelButtonText: "取消",
      type: "warning",
      autofocus: false,
    });
  } catch {
    return;
  } finally {
    confirmingSubmit.value = false;
  }

  emit("submit");
}
</script>

<style scoped>
.app-container {
  display: grid;
  grid-template-rows: auto minmax(0, 1fr);
  height: calc(100% - 30px);
}

.qt-wizard__body {
  min-height: 0;
  margin-bottom: 0;
  padding-bottom: 0;
}

.qt-wizard__body > .infotop {
  display: grid;
  grid-template-rows: minmax(0, 1fr) auto;
  height: 100%;
}

.qt-wizard__main {
  overflow-y: auto;
}

.qt-wizard__footer {
  position: static;
  padding: var(--qt-space-3) 40px 15px;
  z-index: auto;
}
</style>
