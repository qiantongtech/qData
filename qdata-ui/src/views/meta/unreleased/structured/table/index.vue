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
    <qt-guide-tip tip-id="meta/unreleased/structured/table" />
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
              :config="{ permi: ['mc:unreleased:structured:table:query'] }"
            />
          </template>
          <template #actions-data>
            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="!store.rows.length"
              @click="handleDeleteColumnClick"
              v-hasPermi="['mc:metadata:table:remove']"
            >
              {{ td("mc.task.structured.deleteSelected") }}
            </el-button>
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #source="{ row }">
              <CollectionSourceCell :row="row" />
            </template>
            <template #status="scope">
              <el-switch
                v-if="scope.row.status != undefined"
                v-model="scope.row.status"
                active-value="1"
                inactive-value="0"
                @change="handleStatusChange(scope.row, $event)"
              />
            </template>

            <template #handle="{ row }">
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetailClick(row)"
                v-hasPermi="['mc:metadata:table:detail']"
              >
                {{ td("common.button.details") }}
              </el-button>
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="row.status == 1"
                @click="handleEditClick(row)"
                v-hasPermi="['mc:metadata:table:edit']"
              >
                {{ td("common.button.update") }}
              </el-button>
              <el-popover
                placement="bottom"
                :width="120"
                popper-class="handle-popover"
                trigger="click"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown">
                    {{ td("common.button.more") }}
                  </el-button>
                </template>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  :disabled="row.status == 1"
                  @click="handleDeleteClick(row)"
                  v-hasPermi="['mc:metadata:table:remove']"
                >
                  {{ td("common.button.delete") }}
                </el-button>
                <el-button
                  link
                  type="primary"
                  @click="handleDetailClick(row, 'VersionManagement')"
                >
                  <qt-svg-icon icon-class="meta-version" class="handle-svg-icon" />
                  {{ td("meta.released.structured.table.versionManagement") }}
                </el-button>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
  </div>
</template>

<script setup name="UnreleasedStructuredTable">
import useDefaultLang from "@/composables/useDefaultLang";

import { reactive, ref } from "vue";

import CollectionSourceCell from "@/views/meta/components/CollectionSourceCell.vue";
import { createTableColumns } from "@/views/meta/tableColumns";
import {
  listTable,
  delTable,
  updateTableStatus,
  batchDeleteCheck,
} from "@/api/mc/unreleased/table";

import { useRoute, useRouter } from "vue-router";

import { listDb } from "@/api/mc/unreleased/db";
import SourceSystemTree from "@/views/mc/task/structured/components/sourceSystemTree.vue";

import { ElMessageBox, ElMessage } from "element-plus";

const { td } = useDefaultLang();

const router = useRouter();
const route = useRoute();
const sourceSystemTreeRef = ref();
const store = reactive({
  rows: [],
  metaDatabases: [],
});

const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: function (rows) {
        store.rows = rows;
      },
      onRowDblclick: handleDetailClick,
    },
  },
  columns: createTableColumns(td, handleDetailClick, { editable: true }),
  func: listTable,
  params: {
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

// New
function handleAddClick() {
  router.push({
    path: route.path + "/add",
  });
}

// Modify
function handleEditClick(row) {
  router.push({
    path: route.path + "/edit",
    query: {
      id: row.id,
    },
  });
}

// Delete selected row
function handleDeleteColumnClick() {
  if (!store.rows.length) return;
  const ids = store.rows.map((item) => item.id);
  store.loading = true;
  batchDeleteCheck(ids).then((res) => {
    const { canDeleteCount, cannotDeleteCount, canDeleteIds } = res.data;
    store.loading = false;
    ElMessageBox.confirm(
      td("meta.unreleased.structured.table.list.confirmBatchDelete", "Can delete {canDelete}, cannot delete {cannotDelete}. Delete the deletable items?", { canDelete: canDeleteCount, cannotDelete: cannotDeleteCount }),
      td("common.message.systemPrompt", "System Prompt"),
      {
        confirmButtonText: td("common.button.confirm", "Confirm"),
        cancelButtonText: td("common.button.cancel", "Cancel"),
        type: "warning",
      }
    )
      .then(() => {
        if (!canDeleteIds.length) {
          ElMessage.success(td("common.message.deleteSuccess"));
          return;
        }
        return delTable(canDeleteIds.toString());
      })
      .then((res) => {
        if (!res) return;
        ElMessage.success(td("common.message.deleteSuccess"));
        tableRef.value.getList();
      });
  });
}

// Delete
function handleDeleteClick(row) {
  ElMessageBox.confirm(
      td("meta.unreleased.structured.table.list.confirmDelete", "Are you sure to delete item with ID {id}?", {id: row.id}),
      td("common.message.systemPrompt", "System Prompt"),
    {
      confirmButtonText: td("common.button.confirm", "Confirm"),
      cancelButtonText: td("common.button.cancel", "Cancel"),
      type: "warning",
    }
  )
    .then(() => {
      return delTable(row.id);
    })
    .then(() => {
      ElMessage.success(td("common.message.deleteSuccess"));
      tableRef.value.getList();
    });
}

// Details
function handleDetailClick(row, tab) {
  router.push({
    path: route.path + "/detail",
    query: {
      id: row.id,
      tab: typeof tab === "string" ? tab : undefined,
      table_status: 1,
    },
  });
}

// Switch status
function handleStatusChange(row, status) {
  const action =
    status == 1
      ? td("meta.unreleased.structured.table.list.publish", "Publish")
      : td("meta.unreleased.structured.table.list.unpublish", "Unpublish");
  ElMessageBox.confirm(
      td("meta.unreleased.structured.table.list.confirmStatusChange", "Are you sure to {action} table metadata with ID {id}?", {
        action,
        id: row.id
      }),
    td("common.message.systemPrompt", "System Prompt"),
    {
      confirmButtonText: td("common.button.confirm", "Confirm"),
      cancelButtonText: td("common.button.cancel", "Cancel"),
      type: "warning",
    }
  )
    .then(() => {
      return updateTableStatus({
        id: row.id,
        status,
      });
    })
    .then(() => {
      ElMessage.success(
        td("meta.unreleased.structured.table.list.statusChangeSuccess", "Table metadata with ID {id} {action} successful!", { id: row.id, action })
      );
      row.status = status;
    })
    .catch(() => {
      row.status = status == "1" ? "0" : "1";
    });
}

getMetaDatabases();
</script>
