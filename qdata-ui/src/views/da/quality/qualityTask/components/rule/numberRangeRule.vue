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
  <!-- Numeric field range validation -->
  <el-form ref="formRef" :model="form" label-width="130px" :label-position="labelPosition" :disabled="false">
    <el-row :gutter="16">
      <el-col :span="24" :sm="12">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.minValue')" prop="minValue">
          <el-input
            v-if="!falg"
            v-model="form.minValue"
            :placeholder="td('da.qualityTaskRules.ruleCommon.minValuePlaceholder')"
            type="number"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.minValue ?? "-" }}</div>
        </el-form-item>
      </el-col>
      <el-col :span="24" :sm="12">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.maxValue')" prop="maxValue">
          <el-input
            v-if="!falg"
            v-model="form.maxValue"
            :placeholder="td('da.qualityTaskRules.ruleCommon.maxValuePlaceholder')"
            type="number"
            class="rule-half"
          />
          <div v-else class="form-readonly">{{ form.maxValue ?? "-" }}</div>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="24" :sm="12">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.includeBoundary')" prop="includeBoundary">
          <el-radio-group v-if="!falg" v-model="form.includeBoundary">
            <el-radio :value="'1'">{{ td('da.qualityTaskRules.ruleCommon.include') }}</el-radio>
            <el-radio :value="'0'">{{ td('da.qualityTaskRules.ruleCommon.exclude') }}</el-radio>
          </el-radio-group>
          <div v-else class="form-readonly">{{ includeBoundaryText }}</div>
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch } from "vue";

import { getColumnByAssetId } from "@/api/dpp/task/index.js";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();

const props = defineProps({
  form: { type: Object, default: undefined },
  dppQualityTaskObjSaveReqVO: { type: Array, default: undefined },
  falg: Boolean,
});

const emit = defineEmits(["update:form"]);

const formRef = ref(null);

const form = reactive({ ...props.form });
const includeBoundaryText = computed(() =>
  form.includeBoundary === "1"
    ? td('da.qualityTaskRules.ruleCommon.include')
    : form.includeBoundary === "0"
    ? td('da.qualityTaskRules.ruleCommon.exclude')
    : "-"
);
const columnList = ref([]);
// When evaluation object changes, update related fields and field list
async function handleTargetObjectChange(selectedName, falg) {
  const selected = props.auditTargets.find(
    (item) => item.datasourceName == selectedName
  );
  if (selected) {
    form.datasourceId = selected.datasourceId;
    form.assetid = selected.assetid || "";
    form.checkField = "";
    await fetchColumns();
  } else {
    form.datasourceId = null;
    form.assetid = "";
    form.checkField = "";
    columnList.value = [];
  }
}

const loading = ref(false);

async function fetchColumns() {
  if (!form.datasourceId || !form.assetid) {
    columnList.value = [];
    return;
  }
  loading.value = true;
  try {
    const res = await getColumnByAssetId({
      id: form.datasourceId,
      tableName: form.assetid,
    });
    if (res.code == "200") {
      columnList.value = res.data;
    } else {
      columnList.value = [];
    }
  } catch (error) {
    columnList.value = [];
  } finally {
    loading.value = false;
  }
}

const exposedFields = [
  "targetObject",
  "datasourceId",
  "assetid",
  "checkField",
  "minValue",
  "maxValue",
  "includeBoundary",
];

function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (valid) {
        const data = Object.fromEntries(
          exposedFields.map((key) => [key, form[key]])
        );
        resolve({
          valid: true,
          data,
        });
      } else {
        resolve({ valid: false });
      }
    });
  });
}

onMounted(() => {
  if (form.targetObject) {
    fetchColumns();
  }
  console.log("Sub-component mounted hook");
});

defineExpose({ validate });
</script>

<style scoped>
.rule-half {
  width: 100%;
}
.form-readonly {
  min-height: var(--qt-control-height);
  line-height: var(--qt-control-height);
}
</style>
