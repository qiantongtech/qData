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
<!--  业务字段字段 列表-->
<template>
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <el-button
        type="primary"
        icon="Plus"
        @click="handleAdd"
        :disabled="modelStatus == 3"
        >新增</el-button
      >
    </template>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #codeFlag="{ row }">
        <qt-dict-tag
          v-if="String(row.codeFlag) === '1'"
          :options="mdm_model_column_code_gen_type"
          :value="row.codeGenType"
        />
        <qt-dict-tag v-else type="info">禁用</qt-dict-tag>
      </template>
      <template #description="{ row }">
        {{ row.description || "系统内置，不可修改/删除" }}
      </template>
      <template #action="{ row }">
        <el-button link type="primary" icon="view" @click="handleDetail(row)">
          详情
        </el-button>
        <el-button
          link
          type="primary"
          icon="Edit"
          @click="handleUpdate(row)"
          :disabled="modelStatus == 3"
        >
          修改
        </el-button>
        <el-button
          link
          type="danger"
          icon="Delete"
          @click="handleDelete(row)"
          :disabled="modelStatus == 3"
        >
          删除
        </el-button>
      </template>
    </qt-table>
  </qt-wrap>

  <!-- 修改字段对话框 -->
  <ColumnAdd
    :visible="open"
    @update:dialogFormVisible="open = $event"
    @confirm="handleConfirm"
    :row="selectedRow"
    :data="{ id: props.modelId }"
    :submit-loading="submitLoading"
    :auto-close="true"
    :info="isInfo"
  />
</template>

<script setup name="PresetFields">
import { ref, reactive, watch, getCurrentInstance } from "vue";
import {
  listByModelIdAndPresetFlag,
  updateColumn,
  addColumn,
  delColumn,
} from "@/api/mdm/model/column.js";
import ColumnAdd from "../components/columnAdd.vue";

const { proxy } = getCurrentInstance();
const { sys_is_or_not, mdm_model_column_code_gen_type } = proxy.useDict(
  "sys_is_or_not",
  "mdm_model_column_code_gen_type"
);

const props = defineProps({
  row: { type: Object, default: () => ({}) },
  modelId: { type: [String, Number], default: null },
  modelCode: { type: String, default: "" },
  modelStatus: { type: [String, Number], default: null },
});

const tableRef = ref(null);

const open = ref(false);
const selectedRow = ref({});
const submitLoading = ref(false);
const isInfo = ref(false);

const tableStore = reactive({
  config: {
    notPagination: true,
    table: {
      stripe: true,
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "中文名",
      prop: "cnName",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "英文名",
      prop: "engName",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "类型",
      prop: "columnType",
      align: "center",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "长度",
      prop: "columnLength",
      align: "center",
      width: 80,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "必填",
      prop: "nullableFlag",
      align: "center",
      width: 80,
      dict: "sys_is_or_not",
    },
    {
      label: "是否主键",
      prop: "pkFlag",
      align: "center",
      width: 80,
      dict: "sys_is_or_not",
    },
    {
      label: "标准数据元",
      prop: "dataElemName",
      align: "center",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "编码规则",
      prop: "codeGenType",
      align: "left",
      slot: "codeFlag",
    },
    {
      label: "操作",
      width: 220,
      align: "center",
      slot: "action",
    },
  ],
  func: listByModelIdAndPresetFlag,
  params: {
    modelId: null,
    presetFlag: "0",
  },
});

function getList() {
  tableRef.value?.getList();
}

function handleAdd() {
  selectedRow.value = {};
  isInfo.value = false;
  open.value = true;
}

function handleUpdate(row) {
  selectedRow.value = { ...row, index: 0 };
  isInfo.value = false;
  open.value = true;
}

function handleDetail(row) {
  selectedRow.value = { ...row, index: 0 };
  isInfo.value = true;
  open.value = true;
}

async function handleConfirm(formData) {
  submitLoading.value = true;
  try {
    let res;
    // 判断是新增还是更新
    if (formData.id) {
      res = await updateColumn(formData);
    } else {
      res = await addColumn({
        ...formData,
        modelId: props.modelId,
        modelCode: props.modelCode,
        presetFlag: "0",
      });
    }
    if (res.code == 200) {
      open.value = false;
      getList();
    }
  } catch (error) {
  } finally {
    submitLoading.value = false;
  }
}

function handleDelete(row) {
  proxy.$modal
    .confirm(`是否确认删除编号为${row.id}的字段？`)
    .then(() => {
      return delColumn(row.id);
    })
    .then((res) => {
      if (res.code == 200) {
        getList();
        proxy.$modal.msgSuccess("删除成功");
      }
    })
    .catch(() => {});
}

defineExpose({
  getList,
});

watch(
  () => props.modelId,
  (newVal) => {
    tableStore.params.modelId = newVal;
  },
  { immediate: true }
);
</script>

<style scoped lang="less">
.preset-columns-container {
  padding: 10px 0;
}
</style>
