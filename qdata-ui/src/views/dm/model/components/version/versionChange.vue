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
  <div class="version-management">
    <qt-wrap
      :columns="tableStroe.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <template #actions-data>
        <qt-guide-tip-panel v-if="tipText" type="plain" :title="tipText" />
      </template>
      <qt-table v-bind="tableStroe" ref="tableRef">
        <template #version="{ row }">{{ formatVersion(row.version) }}</template>
        <template #operator="{ row }">
          <div>{{ row.createBy }}</div>
          <div class="operator-phone">{{ row.contactNumber }}</div>
        </template>
        <template #handle="{ row }">
          <!-- <el-button link type="primary" icon="view" @click="handleDetailClick(row)">详情</el-button> -->
          <el-button
            link
            type="primary"
            icon="Connection"
            @click="handleCompareClick(row)"
            >版本比对</el-button
          >
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog v-model="dialog.open" title="版本详情" width="600" draggable>
      <el-form label-width="auto">
        <el-form-item label="版本号：">
          <el-input
            :model-value="
              dialog.row.version != null ? formatVersion(dialog.row.version) : ''
            "
            disabled
          />
        </el-form-item>
        <el-form-item label="变更类型：">
          <qt-dict-tag dict="dm_update_type" :value="dialog.row.updateType" />
        </el-form-item>
        <el-form-item label="变更详情：">
          <el-input
            v-model="dialog.row.updateMsg"
            disabled
            type="textarea"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="字段数：">
          <el-input v-model="dialog.row.columnCount" disabled />
        </el-form-item>
        <el-form-item label="操作人：">
          <el-input v-model="dialog.row.createBy" disabled />
        </el-form-item>
        <el-form-item label="手机号：">
          <el-input v-model="dialog.row.contactNumber" disabled />
        </el-form-item>
        <el-form-item label="生成时间：">
          <el-input v-model="dialog.row.createTime" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialog.open = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="VersionChange">
import { computed, reactive, ref, onActivated } from "vue";
import { useRouter, useRoute } from "vue-router";
import { listDmModelLog } from "@/api/dm/model/modelLog";
import { formatVersion } from "@/utils/anivia";

const props = defineProps({
  dpModelDetail: {
    type: Object,
    default: () => ({}),
  },
  detailItems: {
    type: Array,
    default: () => null,
  },
});

const router = useRouter();
const route = useRoute();

// 表格左上方提示文案：按所属模型类型区分。
const tipText = computed(() => {
  if (route.path.includes("/dimension")) {
    return "展示维度逻辑表的历史版本及变更记录，支持查看版本信息和对比不同版本的字段差异。";
  }
  if (route.path.includes("/fact")) {
    return "展示事实逻辑表的历史版本及变更记录，支持查看版本信息和对比不同版本的字段差异。";
  }
  if (route.path.includes("/summaryLogicTable")) {
    return "展示汇总逻辑表的历史版本及变更记录，支持查看版本信息和对比不同版本的字段差异。";
  }
  return "";
});

const tableRef = ref(null);

const tableStroe = reactive({
  config: {
    sort: true,
    table: { defaultSort: { prop: "createTime", order: "descending" } },
  },
  params: {
    orderByColumn: "createTime",
    isAsc: "desc",
  },
  columns: [
    { label: "编号", prop: "id", sortable: true, width: 60 },
    { label: "版本号", prop: "version", width: 100, slot: "version" },
    { label: "变更详情", prop: "updateMsg", minWidth: 200 ,  align: "left",}, 
    {
      label: "变更类型",
      prop: "updateType",
      width: 100,
      dict: "dm_update_type",
    },
    { label: "字段数", prop: "columnCount", sortable: true, width: 100 },
    { label: "操作人", width: 140, slot: "operator" },
    {
      label: "版本生成时间",
      prop: "createTime",
      sortable: true,
      width: 160,
      date: true,
    },
    { label: "操作", width: 180, fixed: "right", slot: "handle" },
  ],
  func: async (params) => {
    const res = await listDmModelLog({
      ...params,
      modelId: route.query.id,
    });
    
    return res;
  },
});

const dialog = reactive({
  open: false,
  row: {},
});

function handleDetailClick(row) {
  dialog.row = row;
  dialog.open = true;
}

function handleCompareClick(row) {
  sessionStorage.setItem(
    "compare_dpModelDetail",
    JSON.stringify(props.dpModelDetail)
  );

  if (props.detailItems) {
    sessionStorage.setItem(
      "compare_detailItems",
      JSON.stringify(props.detailItems)
    );
  } else {
    sessionStorage.removeItem("compare_detailItems");
  }

  if (route.path.includes("/fact")) {
    router.push({
      path: "/dm/model/fact/compare",
      query: {
        ...(route.query.layerId ? { layerId: route.query.layerId } : {}),
        tableId: route.query.id,
        version: row.version,
      },
    });
  } else if (route.path.includes("/dimension")) {
    router.push({
      path: "/dm/model/dimension/compare",
      query: {
        ...(route.query.layerId ? { layerId: route.query.layerId } : {}),
        tableId: route.query.id,
        version: row.version,
      },
    });
  } else {
    router.push({
      path: "/dm/model/summaryLogicTable/compare",
      query: {
        ...(route.query.layerId ? { layerId: route.query.layerId } : {}),
        tableId: route.query.id,
        version: row.version,
      },
    });
  }
}

onActivated(() => {
  tableRef.value?.getList?.();
});
</script>

<style lang="scss" scoped>
.operator-phone {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
