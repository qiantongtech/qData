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
    <el-container>
      <SourceSystemTree
        ref="sourceSystemTreeRef"
        :initial-left-width="230"
        @node-click="handleNodeClick"
      />
      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQueryClick"
              @reset="handleResetQueryClick"
            />
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #source="{ row }">
              <CollectionSourceCell :row="row" />
            </template>
            <template #handle="{ row }">
              <div class="row-actions">
                <el-button
                  link
                  type="primary"
                  icon="view"
                  @click="handleDetailClick(row)"
                >
                  {{ td("common.button.details") }}
                </el-button>
                <el-button
                  link
                  type="primary"
                  @click="handleDetailClick(row, 'ColumnList')"
                >
                  <qt-svg-icon icon-class="meta-column" class="handle-svg-icon" />
                  {{ td("meta.released.structured.table.columnList") }}
                </el-button>
                <el-button
                  link
                  type="primary"
                  @click="handleCancelFinalVersion(row)"
                >
                  <qt-svg-icon icon-class="meta-cancel" class="handle-svg-icon" />
                  {{ td("meta.unreleased.structured.table.detail.cancelFinal") }}
                </el-button>
                <el-button
                  link
                  type="primary"
                  @click="handleDetailClick(row, 'VersionManagement')"
                >
                  <qt-svg-icon icon-class="meta-version" class="handle-svg-icon" />
                  {{ td("meta.released.structured.table.versionManagement") }}
                </el-button>
              </div>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
  </div>
</template>

<script setup name="ReleasedStructuredTable">
import useDefaultLang from "@/composables/useDefaultLang";

import { reactive, ref, getCurrentInstance, onActivated, onDeactivated } from "vue";
import { updateFinalFlag } from "@/api/mc/tableLog/tableLog.js";

import CollectionSourceCell from "@/views/meta/components/CollectionSourceCell.vue";
import { createTableColumns, formatTableVersion } from "@/views/meta/tableColumns";
import { listTable } from "@/api/mc/unreleased/table";

import { useRouter } from "vue-router";

import { listDb } from "@/api/mc/unreleased/db";
import SourceSystemTree from "@/views/mc/task/structured/components/sourceSystemTree.vue";

const { td } = useDefaultLang();
const BASE_URL = "/dg/meta/comparison";

const router = useRouter();
const sourceSystemTreeRef = ref();
const store = reactive({
  metaDatabases: [],
});

const tableRef = ref(null);
const { proxy } = getCurrentInstance();
let refreshOnReturn = false;
onDeactivated(() => { refreshOnReturn = true; });
onActivated(() => {
  if (refreshOnReturn) tableRef.value?.getList();
});

async function handleCancelFinalVersion(row) {
  const confirmed = await proxy.$modal.confirm(td("meta.unreleased.structured.table.detail.cancelFinalConfirm"))
    .then(() => true, () => false);
  if (!confirmed) return;
  await updateFinalFlag({ tableId: row.id, version: formatTableVersion(row.finalVersion), finalFlag: "0" });
  tableRef.value?.getList();
}
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onRowDblclick: handleDetailClick,
    },
  },
  columns: createTableColumns(td, handleDetailClick, { editable: false }),
  func: listTable,
  params: {
    finalVersion: 0,
    dataType: 1,
  },
});

const searchStore = reactive({
  items: [
    {
      label: td("meta.released.structured.table.tableName"),
      prop: "tableName",
      component: {
        is: "input",
      },
    },
    {
      label: td("meta.released.structured.table.tableComment"),
      prop: "tableComment",
      component: {
        is: "input",
      },
    },

    {
      label: td("meta.released.structured.table.dbName"),
      prop: "dbId",
      component: {
        is: "select",
        options: store.metaDatabases,
      },
    },
  ],
});

// Node click event
function handleNodeClick(data) {
  // Clear previous filters
  tableStore.params.sourceSystemId = undefined;
  tableStore.params.datasourceId = undefined;
  tableStore.params.taskId = undefined;
  tableStore.params.dbId = undefined;

  if (data.type === "SOURCE") {
    tableStore.params.sourceSystemId = data.id;
  } else if (data.type === "DATASOURCE") {
    tableStore.params.datasourceId = data.id;
  } else if (data.type === "DATABASE") {
    tableStore.params.taskId = data.taskId;
    tableStore.params.dbId = data.id;
  }
  tableRef.value?.resetQuery();
}

// Search button action
function handleQueryClick() {
  tableRef.value?.resetQuery();
}

// reset button action
function handleResetQueryClick() {
  if (sourceSystemTreeRef.value?.resetTree) {
    sourceSystemTreeRef.value.resetTree();
  }
  tableStore.params.sourceSystemId = null;
  tableStore.params.datasourceId = null;
  tableStore.params.taskId = null;
  tableStore.params.dbId = null;
  tableRef.value?.resetQuery();
}

// Get a list of library elements
function getMetaDatabases() {
  store.metaDatabases.splice(0, store.metaDatabases.length);
  return listDb({ pageSize: 1000 }).then((res) => {
    res.data.rows.forEach((item) => {
      store.metaDatabases.push({
        value: item.id,
        label: item.dbName,
      });
    });
    return res;
  });
}

// Details
function handleDetailClick(row, tab) {
  router.push({
    path: BASE_URL + "/detail",
    query: {
      id: row.id,
      tab: typeof tab === "string" ? tab : undefined,
      released: "1",
    },
  });
}

getMetaDatabases();
</script>

<style scoped>
.row-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 4px 8px;
}

.row-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}
</style>
