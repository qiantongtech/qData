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
<!-- 字段映射 -->
<template>
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <el-button type="primary" @click="handleEdit" size="small">
        <i class="iconfont-mini icon-xinzeng mr5"></i>字段映射
      </el-button>
    </template>

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #targetColumn="{ row }">
        {{ formatMappingValue(row.targetColumn) }}
      </template>
      <template #defaultValue="{ row }">
        {{ formatMappingValue(row.defaultValue) }}
      </template>
      <template #action="{ row, $index }">
        <el-button
          v-if="editable"
          link
          type="danger"
          @click="handleDeleteMapping($index)"
          >删除</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>
  <!-- 编辑主数据推送对话框 -->
  <PushAdd
    v-model:visible="open"
    title="字段映射配置"
    :row="props.row"
    :simple-mode="true"
    @confirm="handleConfirm"
    :disabled="row.lastPushResult == 1"
  />
</template>

<script setup>
import { ref, reactive, watch, toValue } from "vue";
import { listByModelId } from "@/api/mdm/model/column";
import { listMapping } from "@/api/mdm/push/mapping";
import { updatePush } from "@/api/mdm/push/push";
import PushAdd from "../components/add.vue";

const props = defineProps({
  row: { type: Object, default: () => ({}) },
  editable: { type: Boolean, default: false },
});

const emit = defineEmits(["refresh"]);

const { proxy } = getCurrentInstance();

const dicts = proxy.useDict(
  "dmd_push_transform_rule",
  "mdm_push_column_mapping_transform_rule"
);

const open = ref(false);
const tableRef = ref(null);
const columnList = ref([]);
const mappingList = ref([]);

function listMappingWrapper(params) {
  const p = {
    ...params,
    pushId: props.row.id,
    modelId: props.row.modelId,
    modelCode: props.row.modelCode,
  };
  return listMapping(p);
}

const tableStore = reactive({
  config: {
    sort: false,
    notPagination: true,
    table: {
      rowKey: "id",
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "是否推送",
      prop: "pushFlag",
      width: 100,
      align: "center",
      formatter: (row) => (row.pushFlag === "1" ? "是" : "否"),
    },
    { label: "模型字段", prop: "sourceColumn", align: "left" },
    { label: "下游字段", prop: "targetColumn", slot: "targetColumn", align: "left" },
    {
      label: "转换规则",
      prop: "transformRule",
      dict: "mdm_push_column_mapping_transform_rule",
    },
    { label: "默认值", prop: "defaultValue", slot: "defaultValue", align: "left" },
  ],
  func: listMappingWrapper,
  params: {},
});

function formatMappingValue(value) {
  return value == null || value === "" ? "-" : value;
}

function handleEdit() {
  open.value = true;
}

function handleConfirm() {
  open.value = false;
  emit("refresh");
  tableRef.value?.getList();
}

async function handleSave() {
  try {
    await updatePush({
      ...props.row,
      columnList: mappingList.value,
    });
    proxy.$modal.msgSuccess("保存成功");
    emit("refresh");
    tableRef.value?.getList();
  } catch (error) {
    console.error("保存失败", error);
  }
}

function handleDeleteMapping(index) {
  proxy.$modal
    .confirm("是否确认删除该映射？")
    .then(() => {
      mappingList.value.splice(index, 1);
      mappingList.value.forEach((item, idx) => {
        item.sortOrder = idx + 1;
      });
    })
    .catch(() => {});
}

watch(
  () => props.row,
  async (newRow) => {
    if (newRow && newRow.modelId) {
      await Promise.all([loadColumnList(newRow.modelId)]);
      tableRef.value?.getList();
    }
  },
  { immediate: true, deep: true }
);

async function loadColumnList(modelId) {
  if (!modelId) {
    columnList.value = [];
    return;
  }
  try {
    const res = await listByModelId(modelId);
    columnList.value = res.data || [];
  } catch (error) {
    console.error("加载字段列表失败", error);
  }
}
</script>
