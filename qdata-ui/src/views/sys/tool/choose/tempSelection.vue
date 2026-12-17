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
  <el-dialog
    :title="td('sys.tool.chooseSelection.title')"
    v-model="visible"
    width="1200px"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
    @close="cancel"
  >
    <qt-wrap
      :columns="tableColumns"
      :table-ref="multipletableRef"
      v-model:show-search="showSearch"
      :config="{ fullContent: false, search: true, actions: { table: { columns: false } } }"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          v-show="showSearch"
          ref="queryRef"
          :config="{ form: { labelPosition: labelPosition, class: 'btn-style' } }"
        >
          <template #fields>
            <el-form-item :label="td('sys.tool.chooseSelection.dictName')" prop="dictName" :label-position="labelPosition">
              <el-input
                v-model="queryParams.dictName"
                :placeholder="td('sys.tool.chooseSelection.dictNamePlaceholder')"
                clearable
                class="el-form-input-width"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.tool.chooseSelection.dictType')" prop="dictType" :label-position="labelPosition">
              <el-input
                v-model="queryParams.dictType"
                :placeholder="td('sys.tool.chooseSelection.dictTypePlaceholder')"
                clearable
                class="el-form-input-width"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('common.texts.status')" prop="status" :label-position="labelPosition">
              <el-select
                v-model="queryParams.status"
                :placeholder="td('sys.tool.chooseSelection.dictStatus')"
                clearable
                class="el-form-input-width"
              >
                <el-option
                  v-for="dict in sys_normal_disable"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item :label="td('common.texts.createdTime')" :label-position="labelPosition">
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
          <template #actions>
            <el-form-item :label-position="labelPosition">
              <el-button
                plain
                type="primary"
                @click="handleQuery"
                @mousedown="(e) => e.preventDefault()"
              >
                <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
              </el-button>
              <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
              </el-button>
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="multipletableRef"
        stripe
        height="300px"
        :loading="loading"
        :data="dataList"
        reserve-selection
        row-key="dictId"
        @selection-change="handleSelectionChange"
        :refresh="getList"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #column4="scope">
          <router-link
            v-if="$router.hasRoute('Data')"
            :to="{ name: 'Data', params: { dictId: scope.row.dictId } }"
            class="link-type"
          >
            <span>{{ scope.row.dictType }}</span>
          </router-link>
          <span v-else>{{ scope.row.dictType }}</span>
        </template>

        <template #dictStatus="{ row }">
          <qt-dict-tag :options="sys_normal_disable" :value="row.status" />
        </template>
      </qt-table>
    </qt-wrap>

    <template #footer>
      <div class="dialog-footer">
        <el-button size="default" @click="cancel">{{ td('common.button.cancel') }}</el-button>
        <el-button type="primary" size="default" @click="confirm">
          {{ td('common.button.confirm') }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="Dict">
import { listType, getType, delType } from "@/api/system/system/dict/type.js";

import { ref } from "vue"

import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();

const { proxy } = getCurrentInstance();
const { sys_normal_disable } = proxy.useDict("sys_normal_disable");

const dataList = ref([]);
const loading = ref(true);
const showSearch = ref(true);
const total = ref(0);
const dateRange = ref([]);
const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dictName: undefined,
    dictType: undefined,
    status: undefined,
  },
  rules: {
    dictName: [
      { required: true, message: td('sys.tool.chooseSelection.dictNameRequired'), trigger: "blur" },
    ],
    dictType: [
      { required: true, message: td('sys.tool.chooseSelection.dictTypeRequired'), trigger: "blur" },
    ],
  },
});
const { queryParams, form, rules } = toRefs(data);

// -------------------------------------------
const visible = ref(false);
// Define multiple selection data
const multiple = ref([]);
// Define the last checked data == used for comparison and deletion
const oldSelection = ref([]);
// Whether to switch between pages
const isAuto = ref(false);
// Current interface table
const multipletableRef = ref();

const emit = defineEmits(["open", "confim", "cancel"]);

/** Multi-select box selection event */
function handleSelectionChange(selection) {
  // console.log(selection, "===handleSelectionChange");
  if (selection.length > 0) {
    // If the selected value is not a null value and one less value is selected
    if (oldSelection.value.length > selection.length) {
      oldSelection.value.forEach((item) => {
        let index = selection.findIndex((ece) => ece.dictId == item.dictId);
        if (index == -1) {
          multiple.value = multiple.value.filter(
            (ece) => item.dictId != ece.dictId
          );
        }
      });
    }
    if (multiple.value.length > 0) {
      selection.forEach((item) => {
        let index = multiple.value.findIndex(
          (ece) => ece.dictId == item.dictId
        );
        if (index == -1) {
          multiple.value.push(item);
        }
      });
    } else {
      multiple.value.push(...selection);
    }
  } else {
    // If it is not caused by paging
    if (!isAuto.value) {
      // If a value is selected, cancel to no value selected
      oldSelection.value.forEach((item) => {
        let index = selection.findIndex((ece) => ece.dictId == item.dictId);
        if (index == -1) {
          multiple.value = multiple.value.filter(
            (ece) => item.dictId != ece.dictId
          );
        }
      });
    }
  }
  oldSelection.value = selection;
}
/**
 * Select the checkbox of the table
 * @param {Array} rows Array of selected objects
 * @param {Boolean} ignoreSelectable Whether to ignore optional
 */
function setSelectionRow(rows, ignoreSelectable) {
  // Select data
  if (rows.length > 0) {
    rows.forEach((row) => {
      let data = dataList.value.filter((item) => item.dictId == row.dictId);
      if (data.length > 0) {
        multipletableRef.value.elTableRef.toggleRowSelection(data[0], undefined, ignoreSelectable);
      }
    });
  }
}
function rest(){
  queryParams.value.pageNum = 1;
  proxy.resetForm("queryRef");
  oldSelection.value = []
}
/**
 * Open selection box
 * @param {Array} val array of selected objects
 */
function open(val) {
  visible.value = true;
  multiple.value = [...val];
  getList();
}
/**
 * Cancel button
 * @description When canceling the button, reset all states
 */
function cancel() {
  rest();
  visible.value = false;
}
/**
 * OK button
 * @description When confirming the button, emit the confirm event so that the parent component receives the selected data
 */
function confirm() {
  if (multiple.value.length == 0) {
    proxy.$modal.msgWarning(td('sys.tool.chooseSelection.noDataSelected'));
    return;
  }
  emit("confirm", [...multiple.value]);
  rest();
  visible.value = false;
}
/** Query dictionary type list */
function getList() {
  loading.value = true;
  listType(proxy.addDateRange(queryParams.value, dateRange.value)).then(
    async (response) => {
      dataList.value = response.rows;
      total.value = response.total;
      loading.value = false;
      // Initialization and paging switching selection logic
      isAuto.value = true;
      await nextTick();
      setSelectionRow(multiple.value);
      isAuto.value = false;
    }
  );
}
/** Search button action */
function handleQuery() {
  getList();
}

/** reset button action */
function resetQuery() {
  proxy.resetForm("queryRef");
  queryParams.value.pageNum = 1;
  handleQuery();
}
defineExpose({ open });

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: unref(td)('sys.tool.chooseSelection.dictNo'),
    align: "center",
    prop: "dictId",
    width: 85,
    minWidth: 85,
  },
  {
    label: unref(td)('sys.tool.chooseSelection.dictName'),
    align: "center",
    prop: "dictName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.tool.chooseSelection.dictType'),
    align: "center",
    showOverflowTooltip: true,
    slot: "column4",
  },
  {
    label: unref(td)('common.texts.status'),
    align: "center",
    columnKey: "status",
    slot: "dictStatus",
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    date: "{y}-{m}-{d} {h}:{i}:{s}",
  }
]));
</script>
