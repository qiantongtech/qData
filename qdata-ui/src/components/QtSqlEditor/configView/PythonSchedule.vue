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
  <qt-form-item label="bizdate" :tip="{ content: t('dpp.python.bizdateTip') }">
    <div class="bizdate">
      <el-select :model-value="mode" @change="setMode">
        <el-option v-for="item in modes" :key="item.value" v-bind="item" />
      </el-select>
      <el-date-picker
        v-if="mode === 'FIXED'"
        class="fixed-date"
        :model-value="bizdate.value"
        type="date"
        value-format="YYYYMMDD"
        :placeholder="t('dpp.python.fixedDate')"
        @update:model-value="setDate($event || '')"
      />
      <el-button v-if="bizdate && !readOnly" link type="primary" @click="emit('insert', 'bizdate')">
        {{ t("dpp.python.insert") }} ${bizdate}
      </el-button>
    </div>
  </qt-form-item>
  <div class="wrap">
    <span>{{ t("dpp.python.custom") }}</span>
    <el-button v-if="!readOnly" link type="primary" icon="Plus" @click="add">
      {{ t("dpp.python.add") }}
    </el-button>
  </div>
  <div v-for="(row, index) in custom" :key="index" class="param">
    <div class="wrap">
      <el-input
        :model-value="row.name"
        :placeholder="t('dpp.python.name')"
        maxlength="64"
        @update:model-value="update(row, { name: $event })"
      />
      <el-select :model-value="row.type" @change="update(row, { type: $event, value: '' })">
        <el-option value="INTEGER" :label="t('dpp.python.integer')" />
        <el-option value="DATE" :label="t('dpp.python.date')" />
        <el-option value="STRING" :label="t('dpp.python.identifier')" />
      </el-select>
      <el-button
        v-if="!readOnly"
        link
        type="danger"
        icon="Delete"
        :aria-label="t('dpp.python.remove')"
        @click="emit('change', rows.filter((item) => item !== row))"
      />
    </div>
    <el-date-picker
      v-if="row.type === 'DATE'"
      :model-value="row.value"
      type="date"
      value-format="YYYYMMDD"
      :placeholder="t('dpp.python.defaultValue')"
      @update:model-value="update(row, { value: $event || '' })"
    />
    <el-input
      v-else
      :model-value="row.value"
      :maxlength="row.type === 'INTEGER' ? 11 : 128"
      :placeholder="t(row.type === 'INTEGER' ? 'dpp.python.defaultValue' : 'dpp.python.identifierTip')"
      @update:model-value="update(row, { value: $event })"
    />
    <div class="wrap">
      <el-checkbox
        :model-value="row.allowOverride"
        @change="update(row, { allowOverride: $event })"
      >{{ t("dpp.python.allowOverride") }}</el-checkbox>
      <el-button
        v-if="!readOnly"
        link
        type="primary"
        :disabled="!validParamName(row.name)"
        @click="emit('insert', row.name)"
      >{{ t("dpp.python.insert") }}</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { validParamName } from "./pythonParams";

const props = defineProps({
  rows: { type: Array, required: true },
  readOnly: Boolean,
});
const emit = defineEmits(["change", "insert"]);
const { t } = useI18n();
const modes = computed(() => [
  { label: t("dpp.python.disabled"), value: "OFF" },
  { label: t("dpp.python.previous"), value: "PREVIOUS_DAY" },
  { label: t("dpp.python.today"), value: "TODAY" },
  { label: t("dpp.python.fixedDate"), value: "FIXED" },
]);
const bizdate = computed(() => props.rows.find((row) => row.type === "BIZDATE"));
const custom = computed(() => props.rows.filter((row) => row.type !== "BIZDATE"));
const mode = computed(() => {
  if (!bizdate.value) return "OFF";
  const value = bizdate.value.value;
  return ["PREVIOUS_DAY", "TODAY"].includes(value) ? value : "FIXED";
});

function setMode(value) {
  if (value === "OFF") emit("change", custom.value);
  else setDate(value === "FIXED" ? "" : value);
}

function setDate(value) {
  emit("change", [{ name: "bizdate", type: "BIZDATE", value, allowOverride: true }, ...custom.value]);
}

function add() {
  emit("change", [...props.rows, { name: "", type: "INTEGER", value: "", allowOverride: true }]);
}

function update(row, changes) {
  emit("change", props.rows.map((item) => item === row ? { ...item, ...changes } : item));
}
</script>

<style scoped lang="scss">
.wrap {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  flex-wrap: wrap;
}
.param {
  border-top: 1px solid var(--el-border-color-lighter);
  padding: 10px 0 0;

  .wrap {
    margin-bottom: 6px;
  }
  .el-input,
  .el-select {
    flex: 1;
    min-width: 90px;
  }
}
.bizdate {
  width: 100%;
  min-width: 0;
}
.bizdate .el-button,
.fixed-date {
  margin-top: 6px;
}
:deep(.el-date-editor.el-input) {
  width: 100%;
}
</style>
