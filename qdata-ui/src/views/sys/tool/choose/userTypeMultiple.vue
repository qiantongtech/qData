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
    :title="td('sys.tool.chooseUser.title')"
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
            <el-form-item label="ID" prop="id" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.id"
                :placeholder="td('sys.tool.chooseUser.idPlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.tool.chooseUser.typeName')" prop="name" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.name"
                :placeholder="td('sys.tool.chooseUser.typeNamePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.tool.chooseUser.isActive')" prop="validFlag" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.validFlag"
                :placeholder="td('sys.tool.chooseUser.isActivePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.tool.chooseUser.deleteFlag')" prop="delFlag" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.delFlag"
                :placeholder="td('sys.tool.chooseUser.deleteFlagPlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('common.texts.createdBy')" prop="createBy" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.createBy"
                :placeholder="td('sys.tool.chooseUser.createByPlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.tool.chooseUser.createById')" prop="creatorId" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.creatorId"
                :placeholder="td('sys.tool.chooseUser.createByIdPlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('common.texts.createdTime')" style="width: 308px" :label-position="labelPosition">
              <el-date-picker
                style="width:240px"
                v-model="daterangeCreateTime"
                value-format="YYYY-MM-DD"
                type="daterange"
                range-separator="-"
                :start-placeholder="td('common.form.startDatePlaceholder')"
                :end-placeholder="td('common.form.endDatePlaceholder')"
              ></el-date-picker>
            </el-form-item>
            <el-form-item :label="td('common.texts.updatedBy')" prop="updateBy" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.updateBy"
                :placeholder="td('sys.tool.chooseUser.updateByPlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.tool.chooseUser.updateById')" prop="updaterId" :label-position="labelPosition">
              <el-input
                style="width:240px"
                v-model="queryParams.updaterId"
                :placeholder="td('sys.tool.chooseUser.updateByIdPlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('common.texts.updatedTime')" style="width: 308px" :label-position="labelPosition">
              <el-date-picker
                style="width:240px"
                v-model="daterangeUpdateTime"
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
        row-key="id"
        @selection-change="handleSelectionChange"
        @row-click="handleRowClick"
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
        <el-button size="default" @click="cancel">{{ td('common.button.cancel') }}</el-button>
        <el-button type="primary" size="default" @click="confirm">
          {{ td('common.button.confirm') }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="UserTypeMultiple">
import { listUserType } from "@/api/example/user/userType";

import { ref } from "vue"

import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
const daterangeCreateTime = ref([]);
const daterangeUpdateTime = ref([]);
const { proxy } = getCurrentInstance();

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
    id: null,
    name: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null
  }
});
const { queryParams, form } = toRefs(data);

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
        let index = selection.findIndex((ece) => ece.id == item.id);
        if (index == -1) {
          multiple.value = multiple.value.filter(
              (ece) => item.id != ece.id
          );
        }
      });
    }
    if (multiple.value.length > 0) {
      selection.forEach((item) => {
        let index = multiple.value.findIndex(
            (ece) => ece.id == item.id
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
        let index = selection.findIndex((ece) => ece.id == item.id);
        if (index == -1) {
          multiple.value = multiple.value.filter(
              (ece) => item.id != ece.id
          );
        }
      });
    }
  }
  oldSelection.value = selection;
}

/** Single machine event */
function handleRowClick(row) {
  // Check if current row is already in multiple
  const index = multiple.value.findIndex(item => item.id === row.id);

  // If the row is already selected, remove it
  if (index > -1) {
    multiple.value = multiple.value.filter(item => item.id !== row.id);
  } else {
    // If row is not selected, add to multiple
    multiple.value.push(row);
  }

  // Synchronously update the selected status of the table
  multipletableRef.value.elTableRef.toggleRowSelection(row, index === -1);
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
      let data = dataList.value.filter((item) => item.id == row.id);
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
function open(initialVal) {
  let val = initialVal;
  if (!Array.isArray(val)) {
    val = [val];  // Convert non-iterable values to array
  }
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
    proxy.$modal.msgWarning(td('sys.tool.chooseUser.noDataSelected'));
    return;
  }
  emit("confirm", [...multiple.value]);
  rest();
  visible.value = false;
}

/** Query dictionary type list */
function getList() {
  loading.value = true;
  listUserType(proxy.addDateRange(queryParams.value, dateRange.value)).then(
      async (response) => {
        dataList.value = response.data.rows;
        total.value = response.data.total;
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
  daterangeCreateTime.value = null;
  daterangeUpdateTime.value = null;
  handleQuery();
}

defineExpose({ open });

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    type: "selection",
    width: 55,
    align: "center",
    minWidth: 55,
  },
  {
    label: "ID",
    align: "center",
    prop: "id",
  },
  {
    label: unref(td)('sys.tool.chooseUser.typeName'),
    align: "center",
    prop: "name",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('sys.tool.chooseUser.isActive'),
    align: "center",
    prop: "validFlag",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('sys.tool.chooseUser.deleteFlag'),
    align: "center",
    prop: "delFlag",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.createdBy'),
    align: "center",
    prop: "createBy",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('sys.tool.chooseUser.createById'),
    align: "center",
    prop: "creatorId",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.updatedBy'),
    align: "center",
    prop: "updateBy",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('sys.tool.chooseUser.updateById'),
    align: "center",
    prop: "updaterId",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.updatedTime'),
    align: "center",
    prop: "updateTime",
    width: 180,
    date: "{y}-{m}-{d}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    formatter: formatTableCell,
  }
]));
</script>
