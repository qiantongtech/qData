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
  <div>
    <el-form
      ref="sourceFormRef"
      :model="form2"
      :rules="paramRules"
      v-loading="loading"
    >
      <div class="header-container" style="margin-top: -10px;">
        <div class="header-left">
          <div class="blue-bar"></div>
          {{ td('ds.apiEdit.parameter.dataSourceConfig') }}
        </div>
      </div>
      <el-row :gutter="20">
        <el-col :span="8">
          <el-form-item :label="td('ds.apiEdit.parameter.configMethod')" prop="apiServiceType">
            <el-select
              v-model="form2.apiServiceType"
              :placeholder="td('ds.apiEdit.parameter.configMethodPlaceholder')"
              @change="configTypeSelectChanged"
              class="select-width"
            >
              <el-option
                v-for="dict in ds_api_bas_info_api_service_type"
                :key="dict.id"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8" v-if="form2.apiServiceType != '3'">
          <el-form-item :label="td('ds.apiEdit.parameter.dataSource')" prop="sourceId">
            <DatasourceList
              v-model="form2.sourceId"
              :data="sourceOptions"
              :placeholder="td('ds.apiEdit.parameter.dataSourcePlaceholder')"
              @change="sourceSelectChanged"
              class="select-width"
              flag="dsApi"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8" v-if="form2.apiServiceType == '3'">
          <el-form-item :label="td('ds.apiEdit.parameter.forwardType')" prop="transmitType">
            <el-select v-model="form2.transmitType" :placeholder="td('ds.apiEdit.parameter.forwardTypePlaceholder')" @change="handleTransmitTypeChange">
              <el-option
                v-for="dict in ds_api_transmit_type"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8" v-if="form2.apiServiceType == '3'">
          <el-form-item :label="td('ds.apiEdit.parameter.assetList')" prop="categoryAssetList">
            <el-select v-model="form2.categoryAssetList" :placeholder="td('ds.apiEdit.parameter.forwardTypePlaceholder')" @change="getDaAssetApply">
              <el-option
                v-for="dict in apiList"
                :key="dict.id"
                :label="dict.name"
                :value="dict.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8" v-if="form2.apiServiceType === '1'" :gutter="20">
          <el-form-item :label="td('ds.apiEdit.parameter.databaseTable')" prop="table">
            <el-select
              v-model="form2.table"
              value-key="tableName"
              :placeholder="td('ds.apiEdit.parameter.databaseTablePlaceholder')"
              @change="tableSelectChanged"
              filterable
              :filter-method="filterTable"
              class="select-width"
            >
              <el-option
                v-for="item in form2.filteredTableOptions"
                :key="item.tableName"
                :label="item.tableComment ? item.tableComment : item.tableName"
                :value="item"
              >
                <el-tooltip effect="light" :disabled="isShowTooltip"
                  :content="item.tableName + (item.tableComment ? `(${item.tableComment})` : '')"
                >
                  <div class="option-item" @mouseover="spanMouseenter($event)">
                    {{
                      item.tableName + (item.tableComment ? `(${item.tableComment})` : '')
                    }}
                  </div>
                </el-tooltip>
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <!-- SQL editor -->
      <el-row v-if="form2.apiServiceType === '2'" class="sql-editor-container">
        <el-col :span="24">
          <qt-sql-editor
            ref="sqleditor"
            :value="form2.sqlText"
            @changeTextarea="changeTextarea($event)"
            class="sql-editor"
          />
        </el-col>
        <el-form-item v-if="form2.apiServiceType === '2'" class="sql-parse-btn-container">
          <el-button
            size="small"
            type="primary"
            @click="sqlParseFunction"
            class="sql-parse-btn"
          >{{ td('ds.apiEdit.parameter.sqlParse') }}</el-button>
        </el-form-item>
      </el-row>
      <!--      <div class="clearfix header-text">-->
      <!--          <div class="header-left">-->
      <!--              <div class="blue-bar"></div>-->
      <!--              Parameter configuration-->
      <!--          </div>-->
      <!--      </div>-->
      <div class="header-container">
        <div class="header-left">
          <div class="blue-bar"></div>
          {{td('ds.apiEdit.parameter.paramConfig')}}
        </div>
      </div>
      <div v-if="form2.apiServiceType == '3'">
        <!--Input parameter field (type == 1) -->
        <el-form
          :model="form2.reqParams"
          :rules="paramRules"
          ref="inputForm"
          label-width="0"
        >
          <el-row :gutter="24" class="mb8" style="margin-left: 0px;!important;margin-right: 0px;!important;">
            <div class="header-text">
              {{td('ds.apiEdit.parameter.requestParams')}}
              <el-link
                type="primary"
                icon="CirclePlus"
                @click="openDialog('four')"
                class="add-link"
              >
                {{td('ds.apiEdit.parameter.addParam')}}
              </el-link>
            </div>
            <qt-wrap
              :columns="tableColumns"
              :table-ref="sharedTableRef1"
              :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns"
                ref="sharedTableRef1"
                :data="form2.reqParams"
                row-key="id"
                stripe
                default-expand-all
                height="200px"
                :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }"
                class="table-style"
                :refresh="() => (form2.reqParams)"
              >
                <template #name="{ row, $index }">
                  <el-form-item :prop="`form2.reqParams[${findPosi(form2.reqParams, row.id)}].name`"
                    :rules="paramRules.name"
                  >
                    <!-- <el-input v-model="row.name" placeholder="Please enter the parameter name" /> -->
                    {{ row.name }}
                  </el-form-item>
                </template>
                <template #requestFlag="{ row, $index }">
                  <el-form-item :prop="`form2.reqParams[${findPosi(form2.reqParams, row.id)}].requestFlag`"
                    :rules="paramRules.requestFlag"
                  >
                    <el-checkbox
                      v-model="row.requestFlag"
                      :true-value="'1'"
                      :false-value="'0'"
                      disabled
                    />
                  </el-form-item>
                </template>
                <template #defaultValue="{ row, $index }">
                  <el-form-item :prop="`form2.reqParams[${findPosi(form2.reqParams, row.id)}].defaultValue`"
                    :rules="paramRules.defaultValue"
                  >
                    <el-input v-model="row.defaultValue" :placeholder="td('ds.apiEdit.parameter.defaultValue')" />
                  </el-form-item>
                </template>
                <template #actions="scope">
                  <el-button
                    v-if="scope.row.parentId == null"
                    type="danger"
                    link
                    @click="deleteRow(scope.$index, scope.row)"
                  >{{ td('common.button.delete') }}</el-button>
                </template>
              </qt-table>
            </qt-wrap>
          </el-row>

        </el-form>
        <!-- Output parameter field (type == 2) -->
        <el-form
          :model="form2.resParams"
          :rules="paramRules"
          ref="outputForm"
          label-width="0"
        >
          <el-row :gutter="24" class="mb8" style="margin-left: 0px;!important;margin-right: 0px;!important;">
            <div class="header-text">
              {{ td('ds.apiEdit.parameter.returnParams') }}
              <!-- <el-link type="primary" class="add-link" icon="el-icon-circle-plus-outline" @click="handleAdd(2)">
                New parameters
              </el-link> -->
            </div>
            <!-- Replace form2.resParams with form2.resParams -->
            <qt-wrap
              :columns="tableColumns2"
              :table-ref="sharedTableRef2"
              :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns2"
                ref="sharedTableRef2"
                :data="form2.resParams"
                row-key="id"
                border
                default-expand-all
                height="200px"
                :tree-props="{ children: 'daAssetApiParamList', hasChildren: 'hasChildren' }"
                class="table-style"
                :refresh="() => (form2.resParams)"
              >
                <template #remark="{ row, $index }">
                  <el-form-item :prop="`form2.resParams[${findPosi(form2.resParams, row.id)}].remark`"
                    :rules="paramRules.fieldDefault"
                  >
                    <el-input v-model="row.remark" :placeholder="td('common.form.descriptionPlaceholder')" />
                  </el-form-item>
                </template>
                <template #exampleValue="{ row, $index }">
                  <el-form-item :prop="`form2.resParams[${findPosi(form2.resParams, row.id)}].exampleValue`"
                    :rules="paramRules.fieldDefault"
                  >
                    <el-input v-model="row.exampleValue" :placeholder="td('ds.apiEdit.parameter.exampleValuePlaceholder')" />
                  </el-form-item>
                </template>
              </qt-table>
            </qt-wrap>
          </el-row>
        </el-form>
      </div>
      <el-form
        v-if="form2.apiServiceType != '3'"
        ref="parameterFormRef"
        :model="form2"
        label-width="100px"
        :label="td('ds.apiEdit.parameter.fieldList')"
      >
        <div class="header-text">
          {{ td('ds.apiEdit.parameter.requestParams') }}
          <el-link
            v-if="form2.apiServiceType !== '2'"
            type="primary"
            icon="CirclePlus"
            @click="openDialog('first')"
            class="add-link"
          >
            {{ td('ds.apiEdit.parameter.addParam') }}
          </el-link>
        </div>
        <qt-wrap
          :columns="tableColumns3"
          :table-ref="sharedTableRef3"
          :config="{ fullContent: false, actions: { show: false } }"
        >
          <qt-table
            :columns="tableColumns3"
            ref="sharedTableRef3"
            :data="form2.reqParams"
            max-height="250"
            stripe
            class="table-style"
            :refresh="() => (form2.reqParams)"
          >
            <template #nullable="scope">
              <el-checkbox v-model="scope.row.nullable" true-value="1" false-value="0" />
            </template>
            <template #paramComment="scope">
              <el-input v-model="scope.row.paramComment" :placeholder="td('common.form.descriptionPlaceholder')" />
            </template>
            <template #paramType="scope">
              <el-select v-model="scope.row.paramType" :placeholder="td('ds.apiEdit.parameter.paramTypePlaceholder')">
                <el-option
                  v-for="dict in ds_api_param_type"
                  :key="dict.id"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </template>
            <template #whereType="scope">
              <el-select
                v-model="scope.row.whereType"
                :placeholder="td('ds.apiEdit.parameter.operatorPlaceholder')"
              >
                <el-option
                  v-for="dict in da_api_param_operator"
                  :key="dict.id"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </template>
            <template #exampleValue="scope">
              <el-input v-model="scope.row.exampleValue" :placeholder="td('ds.apiEdit.parameter.exampleValuePlaceholder')" />
            </template>
            <template #defaultValue="scope">
              <el-input v-model="scope.row.defaultValue" :placeholder="td('ds.apiEdit.parameter.defaultValuePlaceholder')" />
            </template>
            <template #actions="scope">
              <el-button
                type="primary" link
                size="small"
                icon="Delete"
                @click="handleDelete(scope.$index)"
              >
                {{ td('common.button.delete') }}
              </el-button>
            </template>
          </qt-table>
        </qt-wrap>
        <div class="header-text">
          {{ td('ds.apiEdit.parameter.returnFields') }}
          <el-link
            v-if="form2.apiServiceType !== '2'"
            type="primary"
            icon="CirclePlus"
            @click="openDialog('second')"
            class="add-link"
          >
            {{ td('ds.apiEdit.parameter.addParam') }}
          </el-link>
        </div>
        <qt-wrap
          :columns="tableColumns4"
          :table-ref="sharedTableRef4"
          :config="{ fullContent: false, actions: { show: false } }"
        >
          <qt-table
            :columns="tableColumns4"
            ref="sharedTableRef4"
            max-height="250"
            :data="form2.resParams"
            stripe
            class="table-style"
            :refresh="() => (form2.resParams)"
          >
            <template #fieldComment="scope">
              <el-input v-model="scope.row.fieldComment" :placeholder="td('common.form.descriptionPlaceholder')" />
            </template>
            <template #dataType="scope">
              <el-select v-model="scope.row.dataType" clearable :placeholder="td('ds.apiEdit.parameter.dataTypePlaceholder')">
                <el-option
                  v-for="dict in ds_api_param_type"
                  :key="dict.id"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </template>
            <template #dataType2="scope">
              <el-input v-if="scope.row.dataType == '4'" v-model="scope.row.dateFormat" :placeholder="td('ds.apiEdit.parameter.timeFormatPlaceholder')" />
              <span v-else>-</span>
            </template>
            <template #exampleValue="scope">
              <el-input v-model="scope.row.exampleValue" :placeholder="td('ds.apiEdit.parameter.exampleValuePlaceholder')" />
            </template>
            <template #actions="scope">
              <el-button
                type="primary" link
                size="small"
                icon="Delete"
                @click="handleDelete(scope.$index, true)"
              >
                {{ td('common.button.delete') }}
              </el-button>
            </template>
          </qt-table>
        </qt-wrap>

        <qt-wrap
          :columns="tableColumns5"
          :table-ref="dragTable"
          :config="{ fullContent: false, actions: { show: false } }"
        >
          <qt-table
            :columns="tableColumns5"
            v-if="form2.apiServiceType === '1' && false"
            row-key="id"
            max-height="250"
            ref="dragTable"
            :data="form2.sortParams"
            stripe
            border
            class="table-style"
            :refresh="() => (form2.sortParams)"
          >
            <template #actions="scope">
              <el-button
                type="primary" link
                size="small"
                icon="Delete"
                @click="handlesortDelete(scope.$index, true)"
              >
                {{ td('common.button.delete') }}
              </el-button>
            </template>
            <template #column4="scope">
              <el-icon><DCaret /></el-icon>
            </template>
          </qt-table>
        </qt-wrap>
      </el-form>
    </el-form>
    <TableDialogapi
      v-if="fourVisible"
      :visible="fourVisible"
      :dialog-title="td('ds.apiEdit.parameter.requestParams')"
      :tableData="inputList"
      @confirm="handleFirstConfirm"
      @close="fourVisible = false"
      :list="form2.reqParams"
      :apiServiceType="form2.apiServiceType"
      :inputList="inputList"
    />
    <tableDialog
      v-if="firstDialogVisible"
      :visible="firstDialogVisible"
      :dialog-title="td('ds.apiEdit.parameter.requestParams')"
      :tableData="form2.fieldParams"
      @confirm="handleFirstConfirm"
      @close="firstDialogVisible = false"
      :list="form2.reqParams"
      :apiServiceType="form2.apiServiceType"
      :inputList="inputList"
    />
    <tableDialog
      v-if="secondDialogVisible"
      :visible="secondDialogVisible"
      :dialog-title="td('ds.apiEdit.parameter.returnFields')"
      :tableData="form2.fieldParams"
      @confirm="handleSecondConfirm"
      @close="secondDialogVisible = false"
      :list="form2.resParams"
    />
    <tableDialog
      :visible="sortDialogVisible"
      :dialog-title="td('ds.apiEdit.parameter.returnParams')"
      :tableData="form2.fieldParams"
      @confirm="handlesortConfirm"
      @close="sortDialogVisible = false"
      :list="form2.sortParams"
    />
  </div>
</template>

<script setup name="parameter">
import Sortable from "sortablejs";

import QtSqlEditor from "@/components/QtSqlEditor";
import DatasourceList from "@/components/QtDatasource/List.vue";
import tableDialog from "./tableDialog.vue";
import TableDialogapi from "./tableDialogApi.vue";
import {
  getDaAsset,
} from "@/api/da/asset/asset";
import {
  tableList,
  columnsList,
  getDaAssetRespList
} from "@/api/da/dataSource/dataSource.js";
import { sqlParse } from "@/api/ds/api/api.js";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const {
  ds_api_bas_info_api_service_type,
  ds_api_param_type,
  da_api_param_operator,
  ds_api_transmit_type
} = proxy.useDict(
  "ds_api_bas_info_api_service_type",
  "ds_api_param_type",
  "da_api_param_operator",
  "ds_api_transmit_type"
);

const props = defineProps({
  rules: {
    type: Object,
    required: true,
  },
  configTypeOptions: {
    type: Array,
    required: true,
  },
  sourceOptions: {
    type: Array,
    required: true,
  },

  paramTypeOptions: {
    type: Array,
    required: true,
  },
  whereTypeOptions: {
    type: Array,
    required: true,
  },
  activeReult: {
    type: Number,
    default: 0,
  },
});

const form2 = defineModel("form2", { type: Object, required: true });
const splitResult = defineModel("splReult", { type: Boolean, default: false });
const sourceFormRef = ref(null);
const parameterFormRef = ref(null);
let loading = ref(false);
const data = reactive({
  lastSqlText: "", // Stores the last SQL text to detect whether changes have occurred
  firstDialogVisible: false,
  secondDialogVisible: false,
  sortDialogVisible: false,
  isShowTooltip: false,
  fourVisible: false,
});

const {
  lastSqlText,
  firstDialogVisible,
  secondDialogVisible,
  sortDialogVisible,
  isShowTooltip, fourVisible

} = toRefs(data);
let apiList = ref([]);
function handleTransmitTypeChange(id, falg) {
  if (!falg) {
    form2.value.reqParams = [];
    form2.value.resParams = [];
    form2.value.headerJson = [];
    form2.value.categoryAssetList = '';

  }

  if (id == '1') {
    getDaAssetRespList({ type: 2, status: 2 }).then((response) => {
      console.log("🚀 ~ getDaAssetRespList ~ response:", response)
      apiList.value = response.data;
    });
  } else {
    getDaAssetRespList({ type: 3, status: 2 }).then((response) => {
      apiList.value = response.data;
    });
  }
}
function getTableInfo(sourceId) {
  tableList(sourceId).then((response) => {
    form2.value.filteredTableOptions = response.data;
  });

}
const hasChildren = (row) => {
  const hasChild =
    Array.isArray(row.daAssetApiParamList) &&
    row.daAssetApiParamList.length > 0;
  if (hasChild) {
    if (!["Object", "Array"].includes(row.columnType)) {
      row.columnType = "Object";
    }
    return true;
  }
  // If there are no child nodes and columnType is Object or Array, reset to string
  if (["Object", "Array"].includes(row.columnType)) {
    row.columnType = "string";
  }

  return false;
};
const paramRules = {
  name: [{ required: true, message: td('ds.apiEdit.parameter.paramNameRequired'), trigger: "blur" }],
  columnType: [
    { required: true, message: td('ds.apiEdit.parameter.paramTypeRequired'), trigger: "change" },
  ],
}; const findPosi = (array, targetId, path = "") => {
  for (let i = 0; i < array.length; i++) {
    const item = array[i];
    if (item.id === targetId) {
      return path + i; // Returns the index of the current node as a path
    }
    if (item.daAssetApiParamList && item.daAssetApiParamList.length > 0) {
      // Find child nodes recursively
      const childPath = `${path}${i}.daAssetApiParamList.`;
      const result = findPosi(item.daAssetApiParamList, targetId, childPath);
      if (result !== null) {
        return result; // If found, return the path
      }
    }
  }
  return null; // Not found returns null
};
//Listen for changes in form2.sourceId and query form information
watch(
  () => form2.value?.sourceId,
  (newValue) => {
    if (newValue) {
      console.log("🚀 ~ newValue:", newValue)
      getTableInfo(newValue);
    }
  }
);

watch(
  () => form2.value?.table,
  (newValue, oldValue) => {
    if (
      newValue?.id &&
      oldValue?.id &&
      newValue.id !== oldValue.id
    ) {
      form2.value.reqParams = [];
      form2.value.resParams = [];
    }
  },
  { flush: 'post', deep: false }
);

function sqlParseFunction() {
  if (!form2.value.sourceId) {
    proxy.$modal.msgWarning(td('ds.apiEdit.parameter.dataSourceRequired'));
    return;
  }
  if (!form2.value.sqlText) {
    proxy.$modal.msgWarning(td('ds.apiEdit.parameter.sqlRequired'));
    return;
  }
  const data = {};
  data.sourceId = form2.value.sourceId;
  data.sqlText = form2.value.sqlText;
  sqlParse(data).then((response) => {
    if (response.code === 200) {
      const { data } = response;
      form2.value.reqParams = data.reqParams;
      form2.value.resParams = data.resParams;
      form2.value.lastSqlText = form2.value.sqlText;
      splitResult.value = true;
      proxy.$modal.msgSuccess(td('ds.apiEdit.parameter.parseSuccess'));
    } else {
      proxy.$modal.msgWarning(response.msg || td('ds.apiEdit.parameter.parseFailed'));
    }
  });
}

let sortableInstance = null;
function setSort() {
  const el = dragTable.value?.elTableRef?.$el?.querySelector(
    ".el-table__body-wrapper tbody"
  );
  if (!el) return;

  sortableInstance?.destroy();
  sortableInstance = Sortable.create(el, {
    handle: ".allow-drag",
    onEnd: (evt) => {
      const sortParams = form2.value.sortParams;
      const targetRow = sortParams.splice(evt.oldIndex, 1)[0];
      sortParams.splice(evt.newIndex, 0, targetRow);
      sortParams.forEach((row, index) => {
        row.sort = index + 1;
      });
    },
  });
}

onBeforeUnmount(() => {
  sortableInstance?.destroy();
});

function validateFormParameter(formName, callback) {
  const formRef = formName === "form2"
    ? parameterFormRef.value || sourceFormRef.value
    : proxy.$refs[formName];
  formRef.validate((valid) => {
    if (valid) {
      if (form2.value.resParams.length <= 0 && form2.value.apiServiceType != 3) {
        proxy.$message.warning(td('ds.apiEdit.parameter.returnFieldsRequired'));
      } else if (
        form2.value.apiServiceType !== 1 &&
        form2.value.lastSqlText &&
        form2.value.lastSqlText !== form2.value.sqlText
      ) {
        proxy.$message.info(td('ds.apiEdit.parameter.sqlChangeReParse'));
      } else {
        callback(form2.value);
      }
    } else {
      proxy.$message.warning(td('ds.apiEdit.parameter.validationFailed'));
      return false;
    }
  });
}
defineExpose({
  validateFormParameter,
  getTableInfo,
});
function closeDialog() {
  firstDialogVisible.value = false;
  secondDialogVisible.value = false;
  sortDialogVisible.value = false;
  fourVisible.value = false;
}
function handleFirstConfirm(val) {
  if (form2.value.apiServiceType != '3') {
    let params = [];
    val.forEach((item) => {
      const exists = form2.value.reqParams.some(param => param.columnName === item.engName);
      if (!exists) {
        params.push({
          paramName: item.engName,
          paramComment: item.cnName || undefined,
          nullable: "0",
          ...item,
        });
      }
    });

    if (params.length > 0) {
      form2.value.reqParams = [...form2.value.reqParams, ...params];
    }
  } else {
    val.forEach((item) => {
      const exists = form2.value.reqParams.some(param => param.columnName === item.columnName);

      if (!exists) {
        form2.value.reqParams.push(item);
      }
    });
  }

  closeDialog();
}
function handleSecondConfirm(val) {
  form2.value.resParams = [];
  form2.value.resParams = val.map((row) => {
    return {
      fieldName: row.engName,
      fieldComment: row.cnName || undefined,
      dataType: row.dataType || undefined,
      ...row,
    };
  });
  closeDialog();
}

function handlesortConfirm(val) {
  form2.value.sortParams = [];
  form2.value.sortParams = val.map((row) => {
    return {
      fieldName: row.columnName,
      fieldComment: row.columnComment || undefined,
      dataType: row.dataType || undefined,
      ...row,
    };
  });
  closeDialog();
}

function configTypeSelectChanged() {
  if (form2.value.apiServiceType != "1") {
    form2.value.reqParams = [];
    form2.value.resParams = [];
    form2.value.headerJson = [];
    form2.value.table = {};
    form2.value.transmitType = ''
    form2.value.apiId = ''
    form2.value.categoryAssetList = ''
  }
}

function sourceSelectChanged(e) {
  form2.value.reqParams = [];
  form2.value.resParams = [];
  form2.value.table = {};

  let source = props.sourceOptions.filter((i) => i.id == e)[0];
  let config = JSON.parse(source.datasourceConfig)
  form2.value.dbType = source.datasourceType;
  form2.value.dbName = config.dbname;
  form2.value.sid = config.sid;
}
function getDaAssetApply(id) {
  loading.value = true;
  getDaAsset(id)
    .then((response) => {
      if (form2.value.transmitType == 2) {
        form2.value.fieldParams = [];
        form2.value.resParams = [];
        form2.value.headerJson = [];
        form2.value.apiId = response?.data.daAssetGis.id || null;
      } else {
        form2.value.fieldParams = response.data.daAssetApiParamList;
        form2.value.resParams = form2.value.fieldParams.filter((item) => Number(item.type) == 2);
        form2.value.headerJson = form2.value.fieldParams.filter((item) => Number(item.type) == 3);
        form2.value.apiId = response.data.daAssetApi.id;
      }
      console.log("🚀 ~ .then ~  form2.value.apiId:", form2.value.apiId)

    })
    .finally(() => {
      loading.value = false;
    });
}

const inputList = computed(() =>
  (form2.value?.fieldParams || []).filter((item) => Number(item.type) == 1)
);

function tableSelectChanged(item) {
  loading.value = true;
  let type = props.sourceOptions.filter(i => i.id == form2.value.sourceId)[0]?.datasourceType
  const data = {
    id: form2.value.sourceId,
    tableName: item.tableName,
    type
  };
  form2.value.tableId = item.id;
  form2.value.tableName = item.tableName;
  columnsList(data)
    .then((response) => {
      form2.value.fieldParams = response.data;
    })
    .finally(() => {
      loading.value = false;
    });
  form2.value.reqParams = [];
  form2.value.resParams = [];

  // listDataColumn(data).then(response => {
  //     if (response.success) {
  //         this.form2.fieldParams = response.data;
  //         this.form2.reqParams = [];
  //         this.form2.resParams = [];
  //         this.form2.sortParams = []
  //         this.form2.sortBy = []
  //         // this.setSort()
  //     } else {
  //         this.$notify({
  //             title: t('common.message.prompt'),
  //             dangerouslyUseHTMLString: true, // Enable HTML string parsing
  //             message: response.msg,
  //             type: "error",
  //             duration: 2000
  //         });
  //     }
  // });
}

function openDialog(type) {
  if (type === "first") firstDialogVisible.value = true;

  if (type === "second") secondDialogVisible.value = true;
  if (type === "3") {
    sortDialogVisible.value = true;
  }
  if (type === "four") {
    fourVisible.value = true;
  }

}

function handleDelete(index, falg) {
  if (falg) {
    form2.value.resParams.splice(index, 1);
  } else {
    form2.value.reqParams.splice(index, 1);
  }
  proxy.$message({
    type: "success",
    message: td('ds.apiEdit.parameter.deleteSuccess'),
  });
}

function handlesortDelete(index) {
  form2.value.sortParams.splice(index, 1);
  proxy.$message({
    type: "success",
    message: td('ds.apiEdit.parameter.deleteSuccess'),
  });
}

function spanMouseenter(e) {
  const target = e.currentTarget || e.target;
  isShowTooltip.value = target.clientWidth >= target.scrollWidth;
}

function filterTable(query) { }

function changeTextarea(val) {
  form2.value.sqlText = val;
}
function deleteRow(index, row) {
  const rowIndex = form2.value.reqParams.findIndex(item => item.id == row.id);
  if (rowIndex !== -1) {
    deleteChildren(row);
    form2.value.reqParams.splice(rowIndex, 1);
  }
}
function deleteRows(index, row) {
  const rowIndex = form2.value.resParams.findIndex(item => item.id == row.id);
  if (rowIndex !== -1) {
    deleteChildren(row);
    form2.value.resParams.splice(rowIndex, 1);
  }
}
function deleteChildren(row) {
  if (row.daAssetApiParamList && Array.isArray(row.daAssetApiParamList)) {
    row.daAssetApiParamList.forEach(child => {
      deleteChildren(child);
    });
  }
  row.daAssetApiParamList = [];
}
if (props?.form2?.transmitType && props?.form2?.apiServiceType == '3') {
  handleTransmitTypeChange(form2.value?.transmitType, true);
}

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const sharedTableRef2 = ref(null);
const sharedTableRef3 = ref(null);
const sharedTableRef4 = ref(null);
const dragTable = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    label: unref(td)('ds.apiEdit.parameter.serialNumber'),
    width: 100,
    align: "center",
    fixed: "left",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 100,
  },
  {
    label: unref(td)('ds.apiEdit.parameter.paramName'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "name",
    slot: "name",
  },
  {
    label: unref(td)('common.texts.description'),
    fixed: "left",
    align: "center",
    prop: "reqParams",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.apiEdit.parameter.nullable'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "requestFlag",
    slot: "requestFlag",
  },
  {
    label: unref(td)('ds.apiEdit.parameter.paramType'),
    fixed: "left",
    align: "center",
    prop: "columnType",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.apiEdit.parameter.exampleValue'),
    fixed: "left",
    align: "center",
    prop: "exampleValue",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.apiEdit.parameter.defaultValue'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "defaultValue",
    slot: "defaultValue",
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    slot: "actions",
  }
]));

const tableColumns2 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 100,
    align: "center",
    fixed: "left",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 100,
  },
  {
    label: unref(td)('ds.apiEdit.parameter.paramName'),
    fixed: "left",
    align: "center",
    prop: "name",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('common.texts.description'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "remark",
    slot: "remark",
  },
  {
    label: unref(td)('ds.apiEdit.parameter.dataType'),
    fixed: "left",
    align: "center",
    prop: "columnType",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.apiEdit.parameter.exampleValue'),
    fixed: "left",
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "exampleValue",
    slot: "exampleValue",
  }
]));

const tableColumns3 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    align: "center",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    prop: "paramName",
    label: unref(td)('ds.apiEdit.parameter.paramName'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('ds.apiEdit.parameter.nullable'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "nullable",
    slot: "nullable",
  },
  {
    label: unref(td)('common.texts.description'),
    align: "center",
    columnKey: "paramComment",
    slot: "paramComment",
  },
  {
    label: unref(td)('ds.apiEdit.parameter.paramType'),
    align: "center",
    columnKey: "paramType",
    slot: "paramType",
  },
  ...(splitResult.value !== true ? [{
    label: unref(td)('ds.apiEdit.parameter.operator'),
    align: "center",
    columnKey: "whereType",
    slot: "whereType",
  }] : []),
  {
    label: unref(td)('ds.apiEdit.parameter.exampleValue'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "exampleValue",
    slot: "exampleValue",
  },
  {
    label: unref(td)('ds.apiEdit.parameter.defaultValue'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "defaultValue",
    slot: "defaultValue",
  },
  ...(form2.value.apiServiceType !== '2' ? [{
    label: unref(td)('common.texts.operation'),
    align: "center",
    width: 150,
    showOverflowTooltip: { effect: 'light' },
    slot: "actions",
    minWidth: 150,
  }] : [])
]));

const tableColumns4 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    align: "center",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    prop: "fieldName",
    label: unref(td)('ds.apiEdit.parameter.chineseName'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
  },
  {
    label: unref(td)('common.texts.description'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "fieldComment",
    slot: "fieldComment",
  },
  {
    label: unref(td)('ds.apiEdit.parameter.dataType'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "dataType",
    slot: "dataType",
  },
  {
    label: unref(td)('ds.apiEdit.parameter.timeFormat'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "dataType",
    slot: "dataType2",
  },
  {
    label: unref(td)('ds.apiEdit.parameter.exampleValue'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    columnKey: "exampleValue",
    slot: "exampleValue",
  },
  ...(form2.value.apiServiceType !== '2' ? [{
    label: unref(td)('common.texts.operation'),
    align: "center",
    width: 150,
    showOverflowTooltip: { effect: 'light' },
    slot: "actions",
    minWidth: 150,
  }] : [])
]));

const tableColumns5 = computed(() => reactive([
  {
    label: unref(td)('common.display.index'),
    width: 80,
    align: "center",
    type: "index",
    index: (index) => (index + 1),
    minWidth: 80,
  },
  {
    prop: "fieldName",
    label: unref(td)('ds.apiEdit.parameter.chineseName'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
  },
  ...(form2.value.apiServiceType !== '2' ? [{
    label: unref(td)('common.texts.operation'),
    align: "center",
    showOverflowTooltip: { effect: 'light' },
    slot: "actions",
  }] : []),
  {
    label: unref(td)('ds.apiEdit.parameter.drag'),
    width: 75,
    align: "center",
    className: "allow-drag",
    slot: "column4",
    minWidth: 75,
  }
]));
</script>

<style scoped lang="less">
.table-style {
  font-size: var(--qt-font-size-base);
  margin: 0px !important;

    :deep(th.el-table__cell>.cell) {
      padding: 0 5px !important;
      font-style: normal;
      text-transform: none;
    }

    :deep(.el-table__row) {
      .el-table__cell {
        padding: var(--qt-space-1) 0 !important;
      }
    }

    :deep(.el-table__header-wrapper th) {
      padding: var(--qt-space-1) 0;
    }

}

.home {
  display: flex;
  flex-direction: column;
  height: 88vh;

}

.header-container {
  height: 36px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 5px 0;
  margin: 10px 0;
  border-radius: var(--qt-radius-medium);
}

.blue-bar {
  background-color: var(--qt-primary);
  width: 5px;
  height: 20px;
  margin-right: 10px;
  border-radius: var(--qt-radius-small);
}

.header-text {
  margin: var(--qt-space-3) 0
}

.header-left {
  display: flex;
  align-items: center;
  font-size: 16px;
  line-height: 24px;
  font-style: normal;
}

.option-item {
  cursor: pointer;
}

.el-select-dropdown__item {
  max-width: 569px !important;
}

.el-input,
.el-select {
  width: 100%;
}

.select-width {
  width: 98%;
}

.header-text {
  font-size: var(--qt-font-size-base);
  margin-bottom: 3px;
  margin: 10px 0;
}

.add-link {
  margin-left: 10px;
  margin: 10px 0;
}

.sort-section {
  font-size: var(--qt-font-size-base);
  height: 40px;
  margin: 5px 0;
  display: flex;
  justify-content: space-between;
}

.sql-editor {
  height: 300px;
  margin: 10px 10px;
}

.allow-drag {
  cursor: pointer;
  /* Show small hand cursor on mouseover */
}

.sql-editor-container {
  position: relative;
}

.sql-parse-btn-container {
  position: absolute;
  top: -30px;
  right: 10px;
  z-index: 10;
}
</style>
