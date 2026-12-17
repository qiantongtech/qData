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
  <!-- Import table -->
  <el-dialog
    :title="td('sys.tool.genImport.title')"
    v-model="visible"
    width="800px"
    top="5vh"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <qt-wrap
      :columns="tableColumns"
      :table-ref="table"
      :config="{ fullContent: false, search: true, actions: { table: { columns: false } } }"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          ref="queryRef"
          :config="{ form: { labelPosition: labelPosition } }"
        >
          <template #fields>
            <el-form-item :label="td('sys.tool.genImport.tableName')" prop="tableName" :label-position="labelPosition">
              <el-input
                v-model="queryParams.tableName"
                :placeholder="td('sys.tool.genImport.tableNamePlaceholder')"
                clearable
                class="el-form-input-width"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
          </template>
          <template #actions>
            <el-form-item :label-position="labelPosition">
              <!-- <el-button type="primary" icon="Search" @click="handleQuery">Search</el-button>
              <el-button icon="Refresh" @click="resetQuery">{{ td('common.button.reset') }}</el-button> -->
              <el-button plain type="primary" @click="handleQuery">
                  <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
              </el-button>
              <el-button @click="resetQuery">
                  <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
              </el-button>
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <qt-table
        :columns="tableColumns"
        @row-click="clickRow"
        ref="table"
        :data="dbTableList"
        @selection-change="handleSelectionChange"
        height="380px"
        :refresh="getList"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >

      </qt-table>
    </qt-wrap>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">{{ td('common.button.cancel') }}</el-button>
        <el-button type="primary" @click="handleImportTable">{{ td('common.button.confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";
import { listDbTable, importTable } from "@/api/system/tool/gen.js";

const { td } = useDefaultLang();
const total = ref(0);
const visible = ref(false);
const tables = ref([]);
const dbTableList = ref([]);
const { proxy } = getCurrentInstance();

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  tableName: undefined,
  tableComment: undefined
});

const emit = defineEmits(["ok"]);

/** Query parameter list */
function show() {
  getList();
  visible.value = true;
}

/** Click to select row */
function clickRow(row) {
  proxy.$refs.table.elTableRef.toggleRowSelection(row);
}

/** Multiple selection box selected data */
function handleSelectionChange(selection) {
  tables.value = selection.map(item => item.tableName);
}

/** Query table data */
function getList() {
  listDbTable(queryParams).then(res => {
    dbTableList.value = res.rows;
    total.value = res.total;
  });
}

/** Search button action */
function handleQuery() {
  queryParams.pageNum = 1;
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

/** Import button actions */
function handleImportTable() {
  const tableNames = tables.value.join(",");
  if (tableNames == "") {
    proxy.$modal.msgError(td('sys.tool.genImport.selectTableToImport'));
    return;
  }
  importTable({ tables: tableNames }).then(res => {
    proxy.$modal.msgSuccess(res.msg);
    if (res.code === 200) {
      visible.value = false;
      emit("ok");
    }
  });
}

defineExpose({
  show,
});

// Table instances and pagination state for the shared list components.
const table = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    minWidth: 55,
  },
  {
    prop: "tableName",
    label: unref(td)('sys.tool.genImport.tableName'),
    showOverflowTooltip: true,
  },
  {
    prop: "tableComment",
    label: unref(td)('sys.tool.genImport.tableDesc'),
    showOverflowTooltip: true,
  },
  {
    prop: "createTime",
    label: unref(td)('common.texts.createdTime'),
  },
  {
    prop: "updateTime",
    label: unref(td)('common.texts.updatedTime'),
  }
]));
</script>
