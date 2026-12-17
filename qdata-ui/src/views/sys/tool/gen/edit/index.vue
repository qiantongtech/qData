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
  <div class="data-body">
    <el-card class="app-container">
      <el-tabs v-model="activeName">
        <el-tab-pane :label="td('sys.tool.genEdit.basicInfo')" name="basic">
          <basic-info-form ref="basicInfo" v-model:info="info" />
        </el-tab-pane>
        <el-tab-pane :label="td('sys.tool.genEdit.fieldInfo')" name="columnInfo">
          <qt-wrap
            :columns="tableColumns"
            :table-ref="dragTable"
            :config="{ fullContent: false, actions: { show: false } }"
          >
            <qt-table
              :columns="tableColumns"
              stripe
              ref="dragTable"
              height="650px"
              :data="columns"
              row-key="columnId"
              :max-height="tableHeight"
              :refresh="() => (columns)"
            >
              <template #column3="scope">
                <el-input v-model="scope.row.columnComment"></el-input>
              </template>
              <template #column5="scope">
                <el-select v-model="scope.row.javaType">
                  <el-option label="Long" value="Long" />
                  <el-option label="String" value="String" />
                  <el-option label="Integer" value="Integer" />
                  <el-option label="Double" value="Double" />
                  <el-option label="BigDecimal" value="BigDecimal" />
                  <el-option label="Date" value="Date" />
                  <el-option label="Boolean" value="Boolean" />
                </el-select>
              </template>
              <template #column6="scope">
                <el-input v-model="scope.row.javaField"></el-input>
              </template>
              <template #column7="scope">
                <el-checkbox true-value="1" false-value="0" v-model="scope.row.isEdit"></el-checkbox>
              </template>
              <template #column8="scope">
                <el-checkbox true-value="1" false-value="0" v-model="scope.row.isList"></el-checkbox>
              </template>
              <template #column9="scope">
                <el-checkbox true-value="1" false-value="0" v-model="scope.row.isQuery"></el-checkbox>
              </template>
              <template #column10="scope">
                <el-select v-model="scope.row.queryType">
                  <el-option label="=" value="EQ" />
                  <el-option label="!=" value="NE" />
                  <el-option label=">" value="GT" />
                  <el-option label=">=" value="GTE" />
                  <el-option label="<" value="LT" />
                  <el-option label="<=" value="LTE" />
                  <el-option label="LIKE" value="LIKE" />
                  <el-option label="BETWEEN" value="BETWEEN" />
                </el-select>
              </template>
              <template #column11="scope">
                <el-checkbox true-value="1" false-value="0" v-model="scope.row.isRequired"></el-checkbox>
              </template>
              <template #column12="scope">
                <el-select v-model="scope.row.htmlType">
                  <el-option :label="td('sys.tool.genEdit.textbox')" value="input" />
                  <el-option :label="td('sys.tool.genEdit.textarea')" value="textarea" />
                  <el-option :label="td('sys.tool.genEdit.dropdown')" value="select" />
                  <el-option :label="td('sys.tool.genEdit.radio')" value="radio" />
                  <el-option :label="td('sys.tool.genEdit.checkbox')" value="checkbox" />
                  <el-option :label="td('sys.tool.genEdit.datePicker')" value="datetime" />
                  <el-option :label="td('sys.tool.genEdit.imageUpload')" value="imageUpload" />
                  <el-option :label="td('sys.tool.genEdit.fileUpload')" value="fileUpload" />
                  <el-option :label="td('sys.tool.genEdit.richText')" value="editor" />
                </el-select>
              </template>
              <template #column13="scope">
                <el-select
                  v-model="scope.row.dictType"
                  clearable
                  filterable
                  :placeholder="td('sys.tool.genEdit.selectPlaceholder')"
                >
                  <el-option
                    v-for="dict in dictOptions"
                    :key="dict.dictType"
                    :label="dict.dictName"
                    :value="dict.dictType"
                  >
                    <span style="float: left">{{ dict.dictName }}</span>
                    <span style="float: right; color: #8492a6; font-size: 13px">{{ dict.dictType }}</span>
                  </el-option>
                </el-select>
              </template>
            </qt-table>
          </qt-wrap>
        </el-tab-pane>
        <el-tab-pane :label="td('sys.tool.genEdit.genInfo')" name="genInfo">
          <gen-info-form ref="genInfo" v-model:info="info" :tables="tables" />
        </el-tab-pane>
      </el-tabs>
      <el-form label-width="100px">
        <div style="text-align: center;margin-left:-100px;margin-top:10px;">
          <el-button @click="close()">{{ td('common.button.back') }}</el-button>
          <el-button type="primary" @click="submitForm()">{{ td('sys.tool.genEdit.submit') }}</el-button>
        </div>
      </el-form>
    </el-card>
  </div>

</template>

<script setup name="GenEdit">
import { getGenTable, updateGenTable } from "@/api/system/tool/gen.js";
import { optionselect as getDictOptionselect } from "@/api/system/system/dict/type.js";
import basicInfoForm from "../basicInfoForm.vue";
import genInfoForm from "../genInfoForm.vue";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const route = useRoute();
const { proxy } = getCurrentInstance();

const activeName = ref("columnInfo");
const tableHeight = ref(document.documentElement.scrollHeight - 245 + "px");
const tables = ref([]);
const columns = ref([]);
const dictOptions = ref([]);
const info = ref({});

/** submit button */
function submitForm() {
  const basicForm = proxy.$refs.basicInfo.$refs.basicInfoForm;
  const genForm = proxy.$refs.genInfo.$refs.genInfoForm;
  Promise.all([basicForm, genForm].map(getFormPromise)).then(res => {
    const validateResult = res.every(item => !!item);
    if (validateResult) {
      const genTable = Object.assign({}, info.value);
      genTable.columns = columns.value;
      genTable.params = {
        treeCode: info.value.treeCode,
        treeName: info.value.treeName,
        treeParentCode: info.value.treeParentCode,
        parentMenuId: info.value.parentMenuId
      };
      updateGenTable(genTable).then(res => {
        proxy.$modal.msgSuccess(res.msg);
        if (res.code === 200) {
          close();
        }
      });
    } else {
      proxy.$modal.msgError(td('sys.tool.genEdit.formValidationFailed'));
    }
  });
}

function getFormPromise(form) {
  return new Promise(resolve => {
    form.validate(res => {
      resolve(res);
    });
  });
}

function close() {
  const obj = { path: "/tool/gen", query: { t: Date.now(), pageNum: route.query.pageNum } };
  proxy.$tab.closeOpenPage(obj);
}

(() => {
  const tableId = route.params && route.params.tableId;
  if (tableId) {
    // Get table details
    getGenTable(tableId).then(res => {
      columns.value = res.data.rows;
      info.value = res.data.info;
      tables.value = res.data.tables;
    });
    /** Query dictionary drop-down list */
    getDictOptionselect().then(response => {
      dictOptions.value = response.data;
    });
  }
})();

// Table instances and pagination state for the shared list components.
const dragTable = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    label: unref(td)('sys.tool.genEdit.index'),
    type: "index",
    width: 80,
    minWidth: 80,
  },
  {
    label: unref(td)('sys.tool.genEdit.fieldColumnName'),
    prop: "columnName",
    width: 150,
    showOverflowTooltip: true,
    minWidth: 150,
  },
  {
    label: unref(td)('sys.tool.genEdit.fieldDesc'),
    minWidth: 150,
    align: "center",
    slot: "column3",
  },
  {
    label: unref(td)('sys.tool.genEdit.physicalType'),
    prop: "columnType",
    width: 150,
    showOverflowTooltip: true,
    align: "center",
    minWidth: 150,
  },
  {
    label: unref(td)('sys.tool.genEdit.javaType'),
    width: 150,
    align: "center",
    slot: "column5",
    minWidth: 150,
  },
  {
    label: unref(td)('sys.tool.genEdit.javaProperty'),
    width: 150,
    align: "center",
    slot: "column6",
    minWidth: 150,
  },
  {
    label: unref(td)('sys.tool.genEdit.addEdit'),
    width: 120,
    align: "center",
    slot: "column7",
    minWidth: 120,
  },
  {
    label: unref(td)('sys.tool.genEdit.list'),
    width: 120,
    align: "center",
    slot: "column8",
    minWidth: 120,
  },
  {
    label: unref(td)('sys.tool.genEdit.query'),
    width: 120,
    align: "center",
    slot: "column9",
    minWidth: 120,
  },
  {
    label: unref(td)('sys.tool.genEdit.queryMethod'),
    width: 150,
    align: "center",
    slot: "column10",
    minWidth: 150,
  },
  {
    label: unref(td)('sys.tool.genEdit.required'),
    width: 60,
    align: "center",
    slot: "column11",
    minWidth: 60,
  },
  {
    label: unref(td)('sys.tool.genEdit.displayType'),
    minWidth: 150,
    align: "center",
    slot: "column12",
  },
  {
    label: unref(td)('sys.tool.genEdit.dictType'),
    width: 150,
    align: "center",
    slot: "column13",
    minWidth: 150,
  }
]));
</script>

<style scoped>
/*.pagecont{*/
/*  background: #ffffff;*/
/*  padding: 15px;*/
/*}*/
.data-body{
  min-height: calc(100vh - 115px);
}
.app-container {
  background-color: var(--qt-surface-background) !important;
  min-height: auto;
}
</style>
