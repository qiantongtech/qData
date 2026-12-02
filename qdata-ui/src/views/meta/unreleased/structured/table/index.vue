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
    <guide-tip tip-id="meta/unreleased/structured/table" />
    <el-container>
      <SourceSystemTree
        ref="sourceSystemTreeRef"
        @node-click="handleNodeClick"
        @data-loaded="handleTreeDataLoaded"
      />
      <el-main class="main-content">
        <qt-wrap :columns="tableStroe.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStroe.params"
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
              {{ td("common.button.delete") }}
            </el-button>
          </template>
          <qt-table v-bind="tableStroe" ref="tableRef">
            <template #domain-name="scope">
              {{ getDomainPath(scope.row.domainId) }}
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
                  <svg-icon icon-class="meta-version" class="handle-svg-icon" />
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
import { reactive, ref, getCurrentInstance, computed } from "vue";
import { listDomain } from "@/api/att/domain/domain.js";
import { getParentLabelPath } from "@/utils/anivia.js";
import {
  listTable,
  delTable,
  updateTableStatus,
  batchDeleteCheck,
} from "@/api/mc/unreleased/table";
import { useRoute, useRouter } from "vue-router";
import { listDb } from "@/api/mc/unreleased/db";
import SourceSystemTree from "@/views/mc/task/structured/components/SourceSystemTree.vue";
import { ElMessageBox, ElMessage } from "element-plus";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();

const router = useRouter();
const route = useRoute();
const sourceSystemTreeRef = ref();
const store = reactive({
  domains: [],
  treeDomains: [],
  rows: [],
  metaDatabases: [],
  metaTables: [],
});

const tableRef = ref(null);
const tableStroe = reactive({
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
  columns: [
    {
      type: "selection",
      width: 55,
      hide: false,
    },
    {
      label: td("common.texts.number"),
      prop: "id",
      sortable: true,
      width: 60,
      hide: false,
    },
    {
      label: td("meta.released.structured.table.dbName"),
      prop: "dbName",
      align: "left",
      showOverflowTooltip: {
        effect: "light",
      },
      minWidth: 230,
      hide: false,
    },
    {
      label: td("meta.released.structured.table.tableName"),
      prop: "tableName",
      align: "left",
      showOverflowTooltip: {
        effect: "light",
      },
      minWidth: 240,
      link: {
        external: handleDetailClick,
      },
      hide: false,
    },
    {
      label: td("meta.released.structured.table.tableComment"),
      prop: "tableComment",
      showOverflowTooltip: {
        effect: "light",
      },
      minWidth: 240,
      align: "left",
      hide: false,
    },
    {
      label: td("common.texts.description"),
      prop: "description",
      align: "left",
      width: 240,
      showOverflowTooltip: {
        effect: "light",
      },
      hide: false,
    },
    {
      label: td("meta.released.structured.table.version"),
      prop: "version",
      width: 90,
      hide: false,
    },
    {
      label: td("meta.released.structured.table.sourceSystem"),
      prop: "sourceSystemName",
      width: 240,
      showOverflowTooltip: {
        effect: "light",
      },
      hide: false,
    },
    {
      label: td("common.texts.status"),
      prop: "status",
      width: 90,
      slot: "status",
      hide: false,
    },
    {
      label: td("common.texts.updatedBy"),
      prop: "updateBy",
      width: 120,
      hide: false,
    },
    {
      label: td("common.texts.updatedTime"),
      prop: "updateTime",
      sortable: true,
      width: 160,
      date: true,
      hide: false,
    },
    {
      label: td("common.texts.createdBy"),
      prop: "createBy",
      width: 120,
      hide: false,
    },
    {
      label: td("common.texts.createdTime"),
      prop: "createTime",
      sortable: true,
      width: 160,
      date: true,
      hide: false,
    },
    {
      label: td("common.texts.operation"),
      width: 260,
      fixed: "right",
      slot: "handle",
      hide: false,
    },
  ],
  func: listTable,
  params: {
    dataType: 1,
  },
  events: {
    formatData: function (data) {
      data.forEach((item) => {
        item.version = proxy.formatVersion(item.version);
      });
      return data;
    },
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

// Get the source system path
const getDomainPath = computed(() => {
  return function (id) {
    let domainName = getParentLabelPath(store.treeDomains, id, {
      idKey: "id",
      labelKey: "name",
      childrenKey: "children",
    });
    const idx = domainName.indexOf("/");
    return idx == -1 ? domainName : domainName.slice(idx + 1);
  };
});

function handleTreeDataLoaded({ treeData, flatData }) {
  store.treeDomains = treeData;
}

// Node click event
function handleNodeClick(data) {
  // Clear previous filters
  tableStroe.params.sourceSystemId = undefined;
  tableStroe.params.datasourceId = undefined;
  tableStroe.params.taskId = undefined;
  tableStroe.params.dbId = undefined;

  if (data.type === "SOURCE") {
    tableStroe.params.sourceSystemId = data.id;
  } else if (data.type === "DATASOURCE") {
    tableStroe.params.datasourceId = data.id;
  } else if (data.type === "DATABASE") {
    tableStroe.params.taskId = data.taskId;
    tableStroe.params.dbId = data.id;
  }
  tableRef.value.getList();
}

// Search button action
function handleQueryClick() {
  tableRef.value?.getList();
}

// reset button action
function handleResetQueryClick() {
  if (sourceSystemTreeRef.value?.resetTree) {
    sourceSystemTreeRef.value.resetTree();
  }
  tableStroe.params.sourceSystemId = null;
  tableStroe.params.datasourceId = null;
  tableStroe.params.taskId = null;
  tableStroe.params.dbId = null;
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
