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
  <el-dropdown trigger="click" :disabled="disabled" @command="(expression) => emit('insert', expression)">
    <el-button type="primary" link :disabled="disabled">
      <img src="@/assets/common/icons/sql/insert.svg" alt="" class="btn-icon" />插入参数
      <el-icon class="el-icon--right"><ArrowDown /></el-icon>
    </el-button>
    <template #dropdown>
      <el-dropdown-menu>
        <template v-for="group in paramGroups" :key="group.label">
          <el-dropdown-item disabled :divided="group.divided" class="menu-group-title">
            {{ group.label }}
          </el-dropdown-item>
          <el-dropdown-item
            v-for="param in group.rows"
            :key="param.expression"
            :command="param.expression"
            :title="param.hint"
          >
            {{ param.name }}
          </el-dropdown-item>
        </template>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup name="ParamInsertMenu">
/**
 * @file ParamInsertMenu.vue
 * @description SQL 编辑工具栏的「插入参数」菜单: 任务参数在前, 常用内置参数在后;
 *              悬停显示引用表达式与按当前时间推算的示例值。
 * @props taskParams 任务全局参数; 不传时取页面注入的 syncTaskGlobalParams, 都没有则只展示常用参数
 * @props disabled 是否禁用
 * @emits insert(expression) 选中参数的引用表达式
 */
import { computed, inject } from "vue";
import { evaluateParamExample } from "@/views/dpp/task/offlineIntegration/connectors/shared/paramExample.js";

const props = defineProps({
  taskParams: { type: Array, default: null },
  disabled: { type: Boolean, default: false },
});

const emit = defineEmits(["insert"]);

// 取自「参数设置」常用参数页签, 表达式为 DolphinScheduler 内置参数
const COMMON_PARAMS = [
  { name: "业务日期（前一天）", expression: "${system.biz.date}" },
  { name: "调度日期", expression: "${system.biz.curdate}" },
  { name: "调度时间", expression: "${system.datetime}" },
  { name: "前一天（带横线）", expression: "$[yyyy-MM-dd-1]" },
  { name: "当天（带横线）", expression: "$[yyyy-MM-dd]" },
].map((item) => ({
  ...item,
  // 示例值按打开时的当前时间推算, 与「参数设置」口径一致
  hint: `${item.expression} · 例 ${evaluateParamExample(item.expression) ?? "-"}`,
}));

const injectedParams = inject("syncTaskGlobalParams", null);

// 启用的任务参数, 运行时作为 localParams 下发, 条件里按 ${参数名} 引用
const taskParamRows = computed(() =>
  ((props.taskParams ?? injectedParams?.value) || [])
    .filter((item) => item.enabled !== false && String(item.name || "").trim())
    .map((item) => {
      const name = String(item.name).trim();
      return {
        name: item.remark || name,
        expression: `\${${name}}`,
        hint: `\${${name}} · 值 ${item.value ?? ""}`,
      };
    })
);

const paramGroups = computed(() => {
  const groups = [];
  if (taskParamRows.value.length) groups.push({ label: "任务参数", rows: taskParamRows.value });
  groups.push({ label: "常用参数", rows: COMMON_PARAMS, divided: groups.length > 0 });
  return groups;
});
</script>

<style scoped lang="scss">
.menu-group-title {
  font-size: 12px;
  color: var(--el-text-color-secondary) !important;
  cursor: default;
}
</style>
