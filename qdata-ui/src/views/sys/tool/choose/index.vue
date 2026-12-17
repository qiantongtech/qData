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
    <el-input
      v-model="input1"
      style="max-width: 300px; margin-right: var(--qt-space-5)"
      :placeholder="t('common.form.singleSelect')"
      class="input-with-select"
    >
      <template #append>
        <el-button :icon="Search" @click="radioShow" />
      </template>
    </el-input>

    <el-input
      v-model="input2"
      style="max-width: 300px"
      :placeholder="t('common.form.multiSelect')"
      class="input-with-select"
    >
      <template #append>
        <el-button :icon="Search" @click="checkShow" />
      </template>
    </el-input>

    <!-- Single choice dictionary management -->
    <Current ref="dictRef1" @confirm="radioSubmit" />
    <!-- Multiple selection dictionary management -->
    <Selection ref="dictRef2" @confirm="checkSubmit" />
  </div>
</template>

<script setup name="ToolChoose">
import Current from "./tempCurrent.vue";
import Selection from "./userTypeMultiple.vue";

import { Search } from "@element-plus/icons-vue";
const dictRef1 = ref();
const dictRef2 = ref();
const input1 = ref("");
const input2 = ref("");
const radioVal = ref(null);
const checkVal = ref([]);

// Single choice
function radioShow() {
  dictRef1.value.open(radioVal.value);
}

function radioSubmit(val) {
  radioVal.value = val;
  input1.value = val.dictName;
}

// Multiple choice
function checkShow() {
  dictRef2.value.open(checkVal.value);
}
function checkSubmit(val) {
  checkVal.value = [...val];
  input2.value = val.map((item) => item.id);
}
</script>
