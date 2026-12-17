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
  <!-- 带！号的  -->
  <el-form-item v-bind="$attrs" :class="{ 'has-tip': hasTip }">
    <template #default="scope">
      <div class="default-wrap">
        <slot name="default" v-bind="scope || {}" />
        <div class="tip-content" v-if="hasTip">
          <slot name="tip">
            <span :title="tipText" v-html="tipText || '&nbsp;'"></span>
          </slot>
        </div>
      </div>
    </template>
  </el-form-item>
</template>

<script setup name="QtFromItem">
import { computed, useSlots } from "vue";

const props = defineProps({
  tip: {
    type: [String, Object],
    default: undefined,
  },
});

const slots = useSlots();

// 字符串 tip 与 #tip 插槽二选一, 传插槽时可在提示位放按钮等组件
const hasTip = computed(() => props.tip !== undefined || !!slots.tip);
const tipText = computed(() =>
  typeof props.tip === "string" ? props.tip : ""
);
</script>

<style lang="scss" scoped>
// 双列网格的行间距由 .column-form 的 row-gap 统一控制, 不能再叠加外边距
:global(.column-form .el-form-item.has-tip) {
  margin-bottom: 0 !important;
}

// 双列网格内提示回到文档流: 绝对定位会压到下一行/相邻说明文字上,
// 改为正常占位让网格行高自动撑开, 行间距随之生效, 消除重叠
:global(.column-form .el-form-item.has-tip .tip-content) {
  position: static;
}

.default-wrap {
  width: 100%;
  position: relative;

  .tip-content {
    position: absolute;
    top: 100%;
    left: 0;
    width: 100%;
    padding-top: var(--qt-space-1);
    display: flex;
    align-items: flex-start;
    gap: var(--qt-space-1);
    color: #888;
    font-size: 12px;
    font-weight: var(--qt-font-weight-regular) !important;
    line-height: 1;
    letter-spacing: 0.2px;
    -webkit-font-smoothing: antialiased;
    -moz-osx-font-smoothing: grayscale;

    span {
      flex: 1;
      font-weight: var(--qt-font-weight-regular) !important;
      color: inherit;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    // 提示行「文字 + 按钮」混排: 文字不拉伸占满、行高与提示文字同口径,
    // 按钮紧随文字并与 12px 提示文字同基线 (对齐口径同 datasourceSelect 状态行)
    :deep(.form-item-description) {
      flex: initial;
      line-height: 1;
    }

    :deep(.el-button) {
      font-size: inherit;
      height: auto;
      padding: 0;
      line-height: 1;
    }
  }
}

.label-wrap {
  display: flex;
  align-items: center;
  gap: 2px;
  .el-icon {
    color: #888;
  }
}

::v-deep(.el-form-item__error) {
  padding-top: 2px;
  top: 100%;
}

.el-form-item.has-tip {
  ::v-deep(.el-form-item__error) {
    position: absolute;
    top: 100%;
    bottom: auto;
    padding-top: 2px;
    line-height: 1;
    margin: 0;
    display: flex;
    align-items: flex-start;
    gap: var(--qt-space-1);
  }
}

.el-form-item.has-tip.is-error {
  .tip-content {
    display: none;
  }
}

:global(.column-form .el-form-item.has-tip.is-error .tip-content) {
  display: flex;
  visibility: hidden;
}
:global(.column-form .el-form-item.has-tip.is-error .el-form-item__error) {
  top: auto;
  bottom: 0;
  right: 0;
  padding-top: 4px;
  line-height: 1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
