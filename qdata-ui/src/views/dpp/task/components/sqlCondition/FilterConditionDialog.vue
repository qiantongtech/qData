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
  <!-- 不挂到 body: 项目弹窗样式挂在 .app-container 下, 挂出去会丢失统一样式 -->
  <el-dialog
    :model-value="visible"
    :title="title"
    class="medium-dialog"
    draggable
    destroy-on-close
    @update:model-value="emit('update:visible', $event)"
    @open="draft = modelValue || ''"
  >
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">{{ title }}</span>
    </template>
    <FilterConditionEditor
      ref="editorRef"
      v-model="draft"
      :table-names="tableName ? [tableName] : []"
      :ready-fields="fields"
      :connector-id="connectorId"
      :task-params="taskParams"
      @open-presets="presetsVisible = true"
    />
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="emit('update:visible', false)">取消</el-button>
        <el-button type="primary" @click="handleConfirm">确定</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog v-model="presetsVisible" title="参数设置" class="medium-dialog" draggable destroy-on-close>
    <template #header>
      <span role="heading" aria-level="2" class="el-dialog__title">参数设置</span>
    </template>
    <ParamPresets insertable @insert="handlePresetInsert" />
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="presetsVisible = false">取消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="FilterConditionDialog">
/**
 * @file FilterConditionDialog.vue
 * @description 单表过滤条件编辑弹窗: 复用整库同步的过滤条件编辑器（推荐条件、插入参数、字段快捷条件、预计执行 SQL）。
 *              只在「确定」时把条件原样回传, 由调用方写回原字段; 不改变保存口径。
 * @props visible 是否显示 (v-model:visible)
 * @props modelValue 当前过滤条件
 * @props tableName 来源表名
 * @props fields 来源表已加载的字段
 * @props connectorId 来源连接器（决定日期字面量写法）
 * @props taskParams 任务全局参数; 不传时取页面注入
 * @emits update:visible；confirm(condition) 确认后的条件文本
 */
import { computed, ref } from "vue";
import FilterConditionEditor from "./FilterConditionEditor.vue";
import ParamPresets from "@/views/dpp/task/offlineIntegration/connectors/shared/paramPresets.vue";

const props = defineProps({
  visible: { type: Boolean, default: false },
  modelValue: { type: String, default: "" },
  tableName: { type: String, default: "" },
  fields: { type: Array, default: () => [] },
  connectorId: { type: String, default: "" },
  taskParams: { type: Array, default: null },
});

const emit = defineEmits(["update:visible", "confirm"]);

const draft = ref("");
const editorRef = ref(null);
const presetsVisible = ref(false);

const title = computed(() => `设置过滤条件${props.tableName ? ` · ${props.tableName}` : ""}`);

/**
 * 「参数设置」里点插入: 写入编辑器光标处并关闭参数弹窗
 * @param {string} expression 引用表达式
 */
function handlePresetInsert(expression) {
  editorRef.value?.insertText(expression);
  presetsVisible.value = false;
}

/**
 * 确认: 有改动才回传, 与原输入框「无变更不写回」一致
 */
function handleConfirm() {
  if (draft.value !== (props.modelValue || "")) emit("confirm", draft.value);
  emit("update:visible", false);
}
</script>
