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
  <!-- 预计执行 SQL: 参数按当前时间翻译, 只读; 由调用方放在 .editor-section 或编辑区下方 -->
  <div class="editor-toolbar preview-bar">
    <span class="preview-title">预计执行 SQL</span>
    <span class="qt-hint preview-tip" :title="tip">{{ tip }}</span>
    <span v-if="resolved.unresolved.length" class="preview-warn" :title="resolved.unresolved.join('、')">
      未识别参数：{{ resolved.unresolved.join("、") }}
    </span>
  </div>
  <div class="editor-content preview-content" :style="{ flexBasis: `${height}px` }">
    <SqlEditor :value="resolved.text" read-only theme="default" class="sql-editor-container" />
    <el-button class="copy-btn" link @click="handleCopy">
      <img src="@/assets/common/icons/sql/copy.svg" alt="" class="copy-icon" />
    </el-button>
  </div>
</template>

<script setup name="SqlParamPreview">
/**
 * @file SqlParamPreview.vue
 * @description 预计执行 SQL 预览: 把 SQL 中的内置参数与任务参数替换为按当前时间推算的示例值,
 *              无法识别的参数原样保留并提示。仅展示, 不改动任何配置。
 * @props sql 原始 SQL（含参数引用）
 * @props tip 标题旁说明
 * @props taskParams 任务全局参数; 不传时取页面注入的 syncTaskGlobalParams
 * @props height 预览区高度(px)
 */
import { writeClipboardText } from "@/directive/common/copyText.js";
import { computed, inject } from "vue";
import { ElMessage } from "element-plus";
import SqlEditor from "@/components/QtSqlEditor/index.vue";
import { resolveParamText } from "@/views/dpp/task/offlineIntegration/connectors/shared/paramExample.js";

const props = defineProps({
  sql: { type: String, default: "" },
  tip: { type: String, default: "参数按当前时间推算，实际以调度时间为准" },
  taskParams: { type: Array, default: null },
  height: { type: Number, default: 120 },
});

const injectedParams = inject("syncTaskGlobalParams", null);
// 推算基准固定为组件创建时刻, 避免预览随时间跳动
const base = new Date();

const resolved = computed(() =>
  resolveParamText(props.sql, { taskParams: (props.taskParams ?? injectedParams?.value) || [], base })
);

defineExpose({ resolved });

/**
 * 复制预览 SQL, 交互与编辑区复制一致
 */
async function handleCopy(event) {
  if (!resolved.value.text) {
    ElMessage.warning("内容为空");
    return;
  }
  try {
    await writeClipboardText(resolved.value.text, event.currentTarget.parentElement);
    ElMessage.success("复制成功");
  } catch {
    ElMessage.error("复制失败");
  }
}
</script>

<style scoped lang="scss">
// 复用编辑器工具栏样式, 上边线与编辑区分隔
.preview-bar {
  gap: var(--qt-space-3);
  border-top: 1px solid var(--el-border-color);

  .preview-title {
    flex-shrink: 0;
    color: var(--el-text-color-primary);
  }

  .preview-tip,
  .preview-warn {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .preview-warn {
    flex-shrink: 0;
    max-width: 40%;
    font-size: 12px;
    color: var(--el-color-warning);
  }
}

.preview-content {
  flex-grow: 0;
  flex-shrink: 0;
}
</style>
