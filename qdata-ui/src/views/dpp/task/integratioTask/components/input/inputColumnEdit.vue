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
  <el-dialog v-model="visibleDialog" draggable class="dialog" :title="title" destroy-on-close>
    <el-form ref="daDiscoveryTaskRef" :model="form" label-width="120px" @submit.prevent>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="基准类型" prop="type" :rules="[
            { required: true, message: '请选择基准类型', trigger: 'change' },
          ]">
            <el-select v-model="form.type" placeholder="请选择基准类型">
              <el-option v-for="benchmark in benchmarkTypes" :key="benchmark.value" :label="benchmark.label"
                         :value="benchmark.value" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="字段名称" prop="incrementColumn" :rules="[
            { required: true, message: '请输入字段名称', trigger: 'blur' },
            { pattern: /^(?!\s+$)/, message: '字段名称不能为空格', trigger: 'blur' }
          ]">
            <el-select v-model="form.incrementColumn" placeholder="请输入字段名称">
              <el-option v-for="item in ColumnByAssettab" :key="item.columnName" :label="item.columnName"
                :value="item.columnName" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="24" v-if="form.type !== '2'">
          <el-form-item label="运算符" prop="operator" :rules="[
            { required: true, message: '请选择运算符', trigger: 'change' },
          ]">
            <el-select v-model="form.operator" placeholder="请选择运算符">
              <el-option v-for="operator in operators" :key="operator.value" :label="operator.label"
                :value="operator.value" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="基准值" prop="data" :rules="dataRules">
            <template v-if="form.type === '1'">
              <el-date-picker clearable
                              v-model="form.data"
                              :type="pickerType"
                              :format="dateIncrementConfig_dateFormat2"
                              :value-format="dateIncrementConfig_dateFormat2"
                              placeholder="请选择固定时间">
              </el-date-picker>
            </template>
            <template v-else-if="form.type === '3'">
              <sql-editor placeholder="请输入sql" ref="editorRef" :value="form.data" class="sql-editor" :height="'300px'"
                @changeTextarea="changeTextarea($event)" />
            </template>
            <template v-else>
              <el-input v-model="form.data" placeholder="自动获取当前时间，无需填写" disabled />
            </template>
          </el-form-item>
        </el-col>

        <el-col :span="24" v-if="form.type === '2'">
          <el-form-item label="游标时间" prop="cursorTime" :rules="[{ required: true, message: '请选择游标时间', trigger: 'change' }]">
            <el-date-picker clearable
                            style="width: 100%"
                            v-model="form.cursorTime"
                            :type="pickerType"
                            :format="dateIncrementConfig_dateFormat2"
                            :value-format="dateIncrementConfig_dateFormat2"
                            placeholder="请选择游标时间">
            </el-date-picker>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData">保存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { defineProps, defineEmits, ref, computed, watch, getCurrentInstance } from "vue";
import SqlEditor from "@/components/QtSqlEditor/index1.vue";

const { proxy } = getCurrentInstance();
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  data: { type: Object, default: () => ({}) },
  ColumnByAssettab: { type: Array, default: () => [] },
  dateIncrementConfig_dateFormat: { type: String, default: 'YYYY-MM-DD' },
});

// day.js is not compatible with the date format of java and needs to be processed
const dateIncrementConfig_dateFormat2 = computed(() => {
  return props.dateIncrementConfig_dateFormat
      .replace(/yyyy/g, 'YYYY')
      .replace(/dd/g, 'DD')
});
const pickerType = computed(() => {
  const format = props.dateIncrementConfig_dateFormat;
  return format.includes('HH') ? 'datetime' : 'date';
});

const emit = defineEmits(["update:visible", "confirm"]);

const form = ref({
  incrementColumn: "",
  operator: "",
  type: "",
  data: "",
});

let daDiscoveryTaskRef = ref();
let editorRef = ref("");

// operator
const operators = ref([
  { label: ">", value: ">" },
  { label: ">=", value: ">=" },
  { label: "<", value: "<" },
  { label: "<=", value: "<=" },
]);

// Base type
const benchmarkTypes = ref([
  { label: "固定值", value: "1" },
  { label: "时间范围", value: "2" },
  { label: "SQL表达式", value: "3" },
]);

// Dynamic base value rules
const dataRules = computed(() => {
  if (form.value.type === "1" || form.value.type === "3") {
    return [{ required: true, message: "请输入基准值", trigger: "change" }];
  }
  return [];
});

// Initialize the form when listening to the visible pop-up window.
watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      form.value = JSON.parse(JSON.stringify(props.data || {}));
    } else {
      proxy.resetForm("daDiscoveryTaskRef");
    }
  }
);

// Field name selected by default
watch(
  () => props.ColumnByAssettab,
  (newVal) => {
    if (newVal?.length > 0 && !form.value.incrementColumn) {
      form.value.incrementColumn = newVal[0].columnName;
    }
  },
  { immediate: true, deep: true }
);

// Monitoring type changes reset data
watch(() => form.value.type, (newType) => {
  form.value.data = "";
});

// SQL editor change callback
function changeTextarea(val) {
  form.value.data = val;
}

// Show/hide dialog
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

// Close pop-up window
const closeDialog = () => {
  emit("update:visible", false);
};

// save logic
const saveData = () => {
  daDiscoveryTaskRef.value.validate((valid) => {
    if (valid) {
      emit("confirm", form.value);
      emit("update:visible", false);
    } else {
      console.log("表单校验未通过");
    }
  });
};
</script>
