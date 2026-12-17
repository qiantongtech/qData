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
  <div class="app-container" ref="app-container">
    <qt-wrap
      :columns="tableColumns"
      :table-ref="listTableRef"
      v-model:show-search="showSearch"
      :config="{ actions: { table: { columns: false } } }"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          ref="queryRef"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        >
          <template #fields>
            <el-form-item :label="td('sys.tool.genIndex.tableName')" prop="tableName">
              <el-input
                v-model="queryParams.tableName"
                :placeholder="td('sys.tool.genIndex.tableNamePlaceholder')"
                clearable
                class="el-form-input-width"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.tool.genIndex.tableDesc')" prop="tableComment">
              <el-input
                v-model="queryParams.tableComment"
                :placeholder="td('sys.tool.genIndex.tableDescPlaceholder')"
                clearable
                class="el-form-input-width"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('common.texts.createdTime')">
              <el-date-picker
                class="el-form-input-width"
                v-model="dateRange"
                value-format="YYYY-MM-DD"
                type="daterange"
                range-separator="-"
                :start-placeholder="td('common.form.startDatePlaceholder')"
                :end-placeholder="td('common.form.endDatePlaceholder')"
              ></el-date-picker>
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
          type="primary"
          plain
          icon="Download"
          :disabled="multiple"
          @click="handleGenTable"
          v-hasPermi="['tool:gen:code']"
        >{{ td('sys.tool.genIndex.generate') }}</el-button>
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="openCreateTable"
          v-hasRole="['admin']"
        >{{ td('sys.tool.genIndex.create') }}</el-button>
        <el-button
          type="info"
          plain
          icon="Upload"
          @click="openImportTable"
          v-hasPermi="['tool:gen:import']"
        >{{ td('common.button.import') }}</el-button>
        <el-button
          type="primary"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleEditTable"
          v-hasPermi="['tool:gen:edit']"
        >{{ td('common.button.update') }}</el-button>
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['tool:gen:remove']"
        >{{ td('common.button.delete') }}</el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="listTableRef"
        stripe
        height="60vh"
        :data="tableList"
        @selection-change="handleSelectionChange"
        :refresh="getList"
        :loading="loading"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #column8="scope">
                  <el-tooltip :content="td('sys.tool.genIndex.preview')" placement="top">
                    <el-button
                      link
                      type="primary"
                      icon="View"
                      @click="handlePreview(scope.row)"
                      v-hasPermi="['tool:gen:preview']"
                    ></el-button>
                  </el-tooltip>
                  <el-tooltip :content="td('sys.tool.genIndex.edit')" placement="top">
                    <el-button
                      link
                      type="primary"
                      icon="Edit"
                      @click="handleEditTable(scope.row)"
                      v-hasPermi="['tool:gen:edit']"
                    ></el-button>
                  </el-tooltip>
                  <el-tooltip :content="td('common.button.delete')" placement="top">
                    <el-button
                      link
                      type="danger"
                      icon="Delete"
                      @click="handleDelete(scope.row)"
                      v-hasPermi="['tool:gen:remove']"
                    ></el-button>
                  </el-tooltip>
        <!--          <el-tooltip content="Sync" placement="top">-->
        <!--            <el-button link type="primary" icon="Refresh" @click="handleSynchDb(scope.row)" v-hasPermi="['tool:gen:edit']"></el-button>-->
        <!--          </el-tooltip>-->
                    <el-tooltip :content="td('sys.tool.genIndex.genCode')" placement="top">
                      <el-button
                        link
                        type="primary"
                        icon="Download"
                        @click="handleGenTable(scope.row)"
                        v-hasPermi="['tool:gen:code']"
                      ></el-button>
                    </el-tooltip>
                  </template>
      </qt-table>
    </qt-wrap>
    <!-- Preview interface -->
    <el-dialog
      :title="preview.title"
      v-model="preview.open"
      width="80%"
      top="5vh"
      :append-to="$refs['app-container']"
      class="scrollbar"
      draggable
      destroy-on-close
    >
      <el-tabs v-model="preview.activeName">
        <el-tab-pane
          v-for="(value, key) in preview.data"
          :label="key.substring(key.lastIndexOf('/')+1,key.indexOf('.vm'))"
          :name="key.substring(key.lastIndexOf('/')+1,key.indexOf('.vm'))"
          :key="value"
        >
          <!-- <div class="justify-between mb15">
              <div class="justify-end top-right-btn">
                  <el-link :underline="false" icon="DocumentCopy" v-copyText="value" v-copyText:callback="copyTextSuccess" style="float:right">&nbsp;{{ td('common.button.copy') }}</el-link>
              </div>
          </div> -->
          <div class="precont">
            <el-link
              :underline="false"
              icon="DocumentCopy"
              v-copyText="value"
              v-copyText:callback="copyTextSuccess"
              style="float:right"
            >&nbsp;{{ td('common.button.copy') }}</el-link>
            <pre >{{ value }}</pre>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-dialog>
    <import-table ref="importRef" @ok="handleQuery" />
    <create-table ref="createRef" @ok="handleQuery" />
  </div>
</template>

<script setup name="Gen">
import { listTable, previewTable, delTable, genCode, synchDb } from "@/api/system/tool/gen.js";
import router from "@/router/index.js";
import importTable from "./importTable.vue";
import createTable from "./createTable.vue";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const route = useRoute();
const { proxy } = getCurrentInstance();

const tableList = ref([]);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const tableNames = ref([]);
const dateRange = ref([]);
const uniqueId = ref("");

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    tableName: undefined,
    tableComment: undefined
  },
  preview: {
    open: false,
    title: td('sys.tool.genIndex.codePreview'),
    data: {},
    activeName: "do.java"
  }
});

const { queryParams, preview } = toRefs(data);

onActivated(() => {
  const time = route.query.t;
  if (time != null && time != uniqueId.value) {
    uniqueId.value = time;
    queryParams.value.pageNum = Number(route.query.pageNum);
    dateRange.value = [];
    proxy.resetForm("queryForm");
    getList();
  }
})

/** Query table collection */
function getList() {
  loading.value = true;
  listTable(proxy.addDateRange(queryParams.value, dateRange.value)).then(response => {
    tableList.value = response.rows;
    total.value = response.total;
    loading.value = false;
  });
}

/** Search button action */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}

/** Generate code operations */
function handleGenTable(row) {
  const tbNames = row.tableName || tableNames.value;
  if (tbNames == "") {
    proxy.$modal.msgError(td('sys.tool.genIndex.selectDataToGenerate'));
    return;
  }
  if (row.genType === "1") {
    genCode(row.tableName).then(response => {
      proxy.$modal.msgSuccess(td('sys.tool.genIndex.genSuccessToCustomPath', { path: row.genPath }));
    });
  } else {
    proxy.$download.zip("/tool/gen/batchGenCode?tables=" + tbNames, "anivia.zip");
  }
}

/** Synchronous database operations */
function handleSynchDb(row) {
  const tableName = row.tableName;
  proxy.$modal.confirm(td('sys.tool.genIndex.confirmSyncTable', { name: tableName })).then(function () {
    return synchDb(tableName);
  }).then(() => {
    proxy.$modal.msgSuccess(td('sys.tool.genIndex.syncSuccess'));
  }).catch(() => {});
}

/** Open the import table pop-up window */
function openImportTable() {
  proxy.$refs["importRef"].show();
}

/** Open the create table pop-up window */
function openCreateTable() {
  proxy.$refs["createRef"].show();
}

/** reset button action */
function resetQuery() {
  dateRange.value = [];
  proxy.resetForm("queryRef");
  handleQuery();
}

/** preview button */
function handlePreview(row) {
  previewTable(row.tableId).then(response => {
    preview.value.data = response.data;
    preview.value.open = true;
    preview.value.activeName = "do.java";
  });
}

/** Copied code successfully */
function copyTextSuccess() {
  proxy.$modal.msgSuccess(td('common.message.copySuccess'));
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.tableId);
  tableNames.value = selection.map(item => item.tableName);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Modify button actions */
function handleEditTable(row) {
  const tableId = row.tableId || ids.value[0];
  router.push({
    name: "GenEdit",
    params: { tableId },
    query: { pageNum: queryParams.value.pageNum },
  });
}

/** Delete button action */
function handleDelete(row) {
  const tableIds = row.tableId || ids.value;
  proxy.$modal.confirm(td('sys.tool.genIndex.confirmDelete', { ids: tableIds })).then(function () {
    return delTable(tableIds);
  }).then(() => {
    getList();
    proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
  }).catch(() => {});
}

getList();

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    align: "center",
    width: 55,
    minWidth: 55,
  },
  {
    label: unref(td)('sys.tool.genIndex.index'),
    type: "index",
    width: 80,
    align: "center",
    index: (index) => ((unref(queryParams).pageNum - 1) * unref(queryParams).pageSize + index + 1),
    minWidth: 80,
  },
  {
    label: unref(td)('sys.tool.genIndex.tableName'),
    align: "center",
    prop: "tableName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.tool.genIndex.tableDesc'),
    align: "center",
    prop: "tableComment",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.tool.genIndex.entity'),
    align: "center",
    prop: "className",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 160,
    minWidth: 160,
  },
  {
    label: unref(td)('common.texts.updatedTime'),
    align: "center",
    prop: "updateTime",
    width: 160,
    minWidth: 160,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 240,
    slot: "column8",
    minWidth: 240,
  }
]));
</script>

<style scoped>
.precont{
  padding: 0px 15px;
  height: 444px;
  overflow-y: auto;
}
</style>
