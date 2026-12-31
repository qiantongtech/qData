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
  <section class="script-args">
    <div class="tip">{{ t("dpp.python.argsTip") }}</div>
    <div v-for="(row, index) in rows" :key="index" class="argument">
      <div class="line">
        <span>argv[{{ index + 1 }}]</span>
        <el-select
          :model-value="row.source"
          :disabled="readOnly"
          @change="update(index, { source: $event, value: '' })"
        >
          <el-option value="CONSTANT" :label="t('dpp.python.constant')" />
          <el-option value="SCHEDULE" :label="t('dpp.python.schedule')" />
          <el-option value="INPUT" :label="t('dpp.python.inputs')" />
        </el-select>
        <template v-if="!readOnly">
          <el-button
            v-for="action in actions"
            :key="action.icon"
            link
            :icon="action.icon"
            :type="action.delta ? 'primary' : 'danger'"
            :title="t(action.label)"
            :aria-label="t(action.label)"
            :disabled="index + action.delta < 0 || index + action.delta >= rows.length"
            @click="move(index, action.delta)"
          />
        </template>
      </div>
      <el-input
        v-if="row.source === 'CONSTANT'"
        type="textarea"
        :autosize="{ minRows: 1, maxRows: 4 }"
        :model-value="row.value"
        :placeholder="t('dpp.python.argLiteral')"
        :readonly="readOnly"
        @update:model-value="update(index, { value: $event })"
      />
      <el-select
        v-else
        :model-value="row.value"
        :disabled="readOnly"
        :placeholder="t('dpp.python.name')"
        @change="update(index, { value: $event })"
      >
        <el-option v-for="name in options[row.source]" :key="name" :label="name" :value="name" />
      </el-select>
      <div v-if="row.source !== 'CONSTANT' && !options[row.source]?.includes(row.value)" class="invalid">
        {{ t("dpp.python.argReference") }}
      </div>
    </div>
    <el-button v-if="!readOnly" link type="primary" icon="Plus" @click="add">
      {{ t("dpp.python.add") }}
    </el-button>
  </section>
</template>

<script setup>
import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { scriptArgOptions } from "./pythonParams";

const { t } = useI18n();
const props = defineProps({
  rows: { type: Array, required: true },
  schedule: { type: Array, required: true },
  localParams: { type: Array, required: true },
  readOnly: Boolean,
});
const emit = defineEmits(["change"]);
const options = computed(() => scriptArgOptions(props.schedule, props.localParams));
const actions = [
  { icon: "ArrowUp", delta: -1, label: "dpp.python.moveUp" },
  { icon: "ArrowDown", delta: 1, label: "dpp.python.moveDown" },
  { icon: "Delete", delta: 0, label: "dpp.python.remove" },
];

function add() {
  emit("change", [...props.rows, { source: "CONSTANT", value: "" }]);
}

function update(index, changes) {
  const rows = props.rows.slice();
  rows[index] = { ...rows[index], ...changes };
  emit("change", rows);
}

function move(index, delta) {
  const rows = props.rows.slice();
  const [row] = rows.splice(index, 1);
  if (delta) rows.splice(index + delta, 0, row);
  emit("change", rows);
}
</script>

<style scoped lang="scss">
.script-args {
  padding-bottom: 12px;
}
.tip, .invalid {
  font-size: 12px;
  line-height: 18px;
  color: var(--el-text-color-secondary);
  margin-bottom: 6px;
}
.invalid {
  color: var(--el-color-danger);
}
.argument {
  border-top: 1px solid var(--el-border-color-lighter);
  padding: 8px 0;
}
.line {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 6px;
  .el-select {
    flex: 1;
    min-width: 0;
  }
  .el-button {
    margin: 0;
  }
}
</style>
