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
  <section v-for="direct in ['IN', 'OUT']" :key="direct" class="node-params">
    <div class="line">
      <span>{{ t(direct === "IN" ? "dpp.python.inputs" : "dpp.python.outputs") }}</span>
      <el-button v-if="!readOnly" type="primary" link icon="Plus" @click="add(direct)">
        {{ t("dpp.python.add") }}
      </el-button>
    </div>
    <div v-for="(row, index) in rows.filter((item) => item.direct === direct)" :key="index" class="param">
      <div class="line">
        <el-input
          :model-value="row.prop"
          :placeholder="t('dpp.python.name')"
          maxlength="64"
          @update:model-value="update(row, { prop: $event })"
        />
        <el-select :model-value="row.type" @change="update(row, { type: $event })">
          <el-option value="INTEGER" :label="t('dpp.python.integer')" />
          <el-option value="VARCHAR" :label="t('dpp.python.identifier')" />
          <el-option value="DATE" :label="t('dpp.python.date')" />
        </el-select>
      </div>
      <div v-if="direct === 'IN'" class="line">
        <el-select :model-value="row.source || 'CONSTANT'" @change="update(row, { source: $event, value: '' })">
          <el-option value="CONSTANT" :label="t('dpp.python.constant')" />
          <el-option value="SCHEDULE" :label="t('dpp.python.schedule')" />
          <el-option v-if="row.source === 'UPSTREAM'" disabled value="UPSTREAM" :label="t('dpp.python.upstream')" />
        </el-select>
        <el-select
          v-if="row.source === 'SCHEDULE'"
          :model-value="row.value"
          :placeholder="t('dpp.python.name')"
          @change="update(row, { value: $event })"
        >
          <el-option
            v-for="param in schedule"
            :key="param.name"
            :label="param.name"
            :value="param.name"
            :disabled="!matchesSchedule(row, param)"
          />
        </el-select>
        <el-input
          v-else
          :model-value="row.value"
          :readonly="row.source === 'UPSTREAM'"
          :placeholder="row.type === 'DATE' ? 'yyyyMMdd' : t('dpp.python.value')"
          @update:model-value="update(row, { value: $event })"
        />
      </div>
      <div v-if="row.source === 'UPSTREAM'" class="tip">{{ t("dpp.python.upstreamTip") }}</div>
      <div v-if="!readOnly" class="line">
        <el-button link type="primary" :disabled="!validParamName(row.prop)" @click="emit('insert', row)">
          {{ t(direct === "IN" ? "dpp.python.insert" : "dpp.python.insertOutput") }}
        </el-button>
        <el-button link type="danger" @click="emit('change', rows.filter((item) => item !== row))">
          {{ t("dpp.python.remove") }}
        </el-button>
      </div>
    </div>
    <div v-if="direct === 'OUT'" class="tip">{{ t("dpp.python.outputTip") }}</div>
  </section>
</template>

<script setup>
import { useI18n } from "vue-i18n";
import { matchesSchedule, validParamName } from "./pythonParams";

const { t } = useI18n();
const props = defineProps({
  rows: { type: Array, required: true },
  schedule: { type: Array, required: true },
  readOnly: Boolean,
});
const emit = defineEmits(["change", "insert"]);

function add(direct) {
  const row = { prop: "", direct, type: "INTEGER", value: "" };
  if (direct === "IN") row.source = "CONSTANT";
  emit("change", [...props.rows, row]);
}

function update(row, changes) {
  emit("change", props.rows.map((item) => item === row ? { ...item, ...changes } : item));
}
</script>

<style scoped lang="scss">
.node-params {
  margin-bottom: 14px;
}
.line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 6px;

  .el-input,
  .el-select {
    flex: 1;
    min-width: 0;
  }
}
.param {
  border-top: 1px solid var(--el-border-color-lighter);
  padding-top: 8px;
}
.tip {
  font-size: 12px;
  line-height: 18px;
  color: var(--el-text-color-secondary);
  margin-bottom: 6px;
}
</style>
