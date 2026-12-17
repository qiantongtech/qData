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
    class="naming-rule-form-dialog"
    :model-value="modelValue"
    title="修改命名规则"
    width="980px"
    draggable
    destroy-on-close
    :close-on-click-modal="!submitting"
    :close-on-press-escape="!submitting"
    :show-close="!submitting"
    @closed="resetDialog"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <naming-rule-table
      v-model="form.namingRules"
      :eng-name="engName"
      :theme-domain-code="themeDomainCode"
    />

    <template #footer>
      <div class="dialog-footer">
        <el-button :disabled="submitting" @click="closeDialog">取 消</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          :disabled="submitting"
          @click="submitForm"
        >
          确 定
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="NamingRuleFormDialog">
import { reactive, watch } from "vue";
import NamingRuleTable from "./namingRuleTable.vue";

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  initialData: {
    type: Object,
    default: () => ({}),
  },
  engName: {
    type: String,
    default: "",
  },
  themeDomainCode: {
    type: String,
    default: "",
  },
  submitting: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["update:modelValue", "submit"]);
const form = reactive({
  namingRules: [],
});

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return;
    form.namingRules = cloneRules(props.initialData?.namingRules);
  }
);

function cloneRules(value) {
  if (!Array.isArray(value)) return [];
  return value.map((item) => ({ ...item }));
}

function submitForm() {
  if (props.submitting) return;
  emit("submit", {
    namingRules: form.namingRules.map((item) => ({
      id: item.id,
      dataSectionId: item.dataSectionId,
      type: Number(item.type),
      tableNamePrefix: item.tableNamePrefix,
      dayPrefix: item.dayPrefix || "",
      hourPrefix: item.hourPrefix || "",
      minutesPrefix: item.minutesPrefix || "",
      themeDomainFlag: String(item.themeDomainFlag),
      description: item.description,
      remark: item.remark,
    })),
  });
}

function closeDialog() {
  if (!props.submitting) emit("update:modelValue", false);
}

function resetDialog() {
  form.namingRules = [];
}
</script>

<style lang="scss">
.naming-rule-form-dialog {
  .el-dialog__body {
    padding: 14px 14px 0;
  }

  .dialog-footer {
    text-align: right;
  }
}
</style>
