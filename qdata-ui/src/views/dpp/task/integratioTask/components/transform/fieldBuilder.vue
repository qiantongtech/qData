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
    v-model="visibleDialog"
    :draggable="true"
    class="medium-dialog"
    :title="form.taskParams.typeName"
    showCancelButton
    :show-close="false"
    destroy-on-close
  >
    <template #header>
      <div class="justify">
        <span class="el-dialog__title">{{ currentNode?.data?.name }}</span>
        <el-tooltip
          effect="light"
          content="用于通过拼接多个字段值生成新字段，支持设置前缀、后缀和连接符，常用于构造唯一标识或业务编码"
          placement="top"
        >
          <el-icon class="tip-icon">
            <InfoFilled />
          </el-icon>
        </el-tooltip>
      </div>
    </template>
    <el-form
      ref="dpModelRefs"
      :model="form"
      label-width="140px"
      @submit.prevent
      v-loading="loading"
      :disabled="info"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="节点名称"
            prop="name"
            :rules="[
              { required: true, message: '请输入节点名称', trigger: 'change' },
              { pattern: /^(?!\s+$)/, message: '节点名称不能为空格', trigger: 'change' }
            ]"
          >

            <el-input
              v-if="!info"
              v-model="form.name"
              placeholder="请输入节点名称"
              maxlength="50个字符"
            />
            <div v-else class="form-readonly">{{ form.name }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类型" prop="taskParams.typeName">
            <el-select
              v-if="!info"
              v-model="form.taskParams.typeName"
              placeholder="请输入类型"
              filterable
              disabled
            >
              <el-option
                v-for="dict in typeList"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
            <div v-else class="form-readonly">
              {{ form.taskParams.typeName }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item
            label="操作类型"
            prop="taskParams.fieldDerivationType"
            :rules="[
              { required: true, message: '请输入操作类型', trigger: 'change' },
            ]"
          >
            <el-select
              v-model="form.taskParams.fieldDerivationType"
              placeholder="请选择操作类型"
            >
              <el-option
                v-for="item in deriveFieldTypes"
                :key="item.value"
                :label="item.label"
                :value="item.value"
                :disabled="item.value !== 'FIELD_DERIVE_CONCAT'"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col
          :span="12"
          v-if="form.taskParams.fieldDerivationType == 'FIELD_DERIVE_CONCAT'"
        >
          <el-form-item
            label="新增字段名称"
            prop="taskParams.fieldDerivationName"
            :rules="[
              {
                required: true,
                message: '请输入新增字段名称',
                trigger: 'change',
              },
              {
                pattern: /^(?!\s+$)/,
                message: '新增字段名称不能为空格',
                trigger: 'change'
              }
            ]"
          >
            <template #label>
              <div class="justify-center">
                <span>新增字段名称</span>
                <el-tooltip
                  effect="light"
                  content="生成结果将写入该字段，作为新列追加到数据中"
                  placement="top"
                >
                  <el-icon class="tip-icon">
                    <InfoFilled />
                  </el-icon>
                </el-tooltip>
              </div>
            </template>
            <el-input
              v-model="form.taskParams.fieldDerivationName"
              placeholder="请输入新增字段名称"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="前缀" prop="taskParams.fieldDerivationPrefix">
            <el-input
              v-model="form.taskParams.fieldDerivationPrefix"
              placeholder="请输入后缀"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="后缀" prop="taskParams.fieldDerivationSuffix">
            <el-input
              v-model="form.taskParams.fieldDerivationSuffix"
              placeholder="请输入后缀"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="连接符" prop="taskParams.delimiter">
            <el-input
              v-model="form.taskParams.delimiter"
              placeholder="请输入连接符"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述" prop="description">
            <el-input
              v-if="!info"
              v-model="form.description"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="请输入描述"
            />
            <div v-else class="form-readonly textarea">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <div
        class="mb10"
        v-if="tableFields.length > 0"
        style="display: flex; align-items: flex-start; margin-left: 38px"
      >
        <span style="font-weight: var(--qt-font-weight-medium); white-space: nowrap; margin-right: 10px"
          >生成规则</span
        >
        <div
          v-html="expressionPreviewHtml"
          style="flex: 1; white-space: pre-wrap"
        ></div>
      </div>
       <div class="h2-title mb15">字段值</div>
      <div class="justify-between mb15" v-if="!info">
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5">
            <el-button type="primary" plain @click="handleAddField">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
          </el-col>
        </el-row>
      </div>
      <el-table
        stripe
        height="310px"
        :data="tableFields"
        v-loading="loadingList"
        ref="dragTable"
        row-key="columnName"
      >
        <el-table-column label="序号" width="80" align="left">
          <template #default="{ $index }">
            <div
              class="allowDrag"
              style="
                cursor: move;
                display: flex;
                justify-content: center;
                align-items: center;
              "
            >
              <el-icon>
                <Operation />
              </el-icon>
              <span style="margin-left: var(--qt-space-1)">{{ $index + 1 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="字段名称" align="left" prop="columnName">
          <template #default="scope">
            <el-select
              v-model="scope.row.columnName"
              placeholder="请选择字段"
              style="flex: 1"
            >
              <el-option
                v-for="item in inputFields"
                :key="item.value"
                :label="item.label"
                :value="item.columnName"
                :disabled="isOptionDisabled(item.columnName, scope.row)"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="150"
          v-if="!info"
        >
          <template #default="scope">
            <el-button
              link
              type="danger"
              icon="Delete"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无记录</p>
          </div>
        </template>
      </el-table>
    </el-form>

    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData" v-if="!info" :loading="loading"
          >保存</el-button
        >
        <!--  <el-button type="warning" @click="handleFetchFields"  v-if="!info">获取字段</el-button> -->
      </div>
    </template>
  </el-dialog>

  <FieldConflictDialog
    v-model="showConflictDialog"
    :existingFields="tableFields"
    :newFields="inputFields"
    @resolve="onResolveFields"
  />
  <CreateEditModal
    :visibleDialogs="opens"
    @update:visibleDialogs="opens = $event"
    @confirm="submitForm"
    :row="row"
    :tableFields="tableFields"
    :inputFields="inputFields"
  />
</template>

<script setup>
import CreateEditModal from "../fieldMergeModal.vue";
import FieldConflictDialog from "../fieldDetection.vue";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watchEffect,
  getCurrentInstance,
} from "vue";

import { getNodeUniqueKey } from "@/api/dpp/task/index.js";
import useUserStore from "@/store/system/user.js";
import { createNodeSelect, getParentNode } from "@/utils/dpp/opBase.js";
import draggable from "vuedraggable";
import Sortable from "sortablejs";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
const { proxy } = getCurrentInstance();
const userStore = useUserStore();
const expressionPreviewHtml = computed(() => {
  const prefix = form.value?.taskParams?.fieldDerivationPrefix || "";
  const suffix = form.value?.taskParams?.fieldDerivationSuffix || "";
  const delimiter = form.value?.taskParams?.delimiter || "";
  const fields = tableFields.value.map((f) => f.columnName).filter(Boolean);

  if (fields.length === 0) return "";
  const parts = [];
  // Add prefix (constant)
  if (prefix) {
    parts.push(`<span class="const">"${prefix}"</span>`);
    parts.push(`<span class="op"> + </span>`);
  }
  // Field splicing
  fields.forEach((field, idx) => {
    if (idx > 0 && delimiter) {
      parts.push(`<span class="const">"${delimiter}"</span>`);
      parts.push(`<span class="op"> + </span>`);
    }
    parts.push(`<span class="var">\${${field}}</span>`);
    if (idx < fields.length - 1) {
      parts.push(`<span class="op"> + </span>`);
    }
  });
  // Add suffix (constant)
  if (suffix) {
    parts.push(`<span class="op"> + </span>`);
    parts.push(`<span class="const">"${suffix}"</span>`);
  }

  return parts.join("");
});

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  graph: { type: Object, default: () => ({}) },
});
const deriveFieldTypes = [
  { value: "FIELD_DERIVE_CONCAT", label: "拼接" },
  { value: "FIELD_DERIVE_SUBSTRING", label: "截取" },
  { value: "FIELD_DERIVE_REPLACE", label: "替换" },
  { value: "FIELD_DERIVE_EXPRESSION", label: "表达式" },
  { value: "FIELD_DERIVE_HASH", label: "哈希" },
  { value: "FIELD_DERIVE_REGEX", label: "正则提取" },
  { value: "FIELD_DERIVE_CONSTANT", label: "常量赋值" },
];
let dragTable = ref(null);
let sortableInstance = null;
function setSort() {
  nextTick(() => {
    const tbody = dragTable.value?.$el.querySelector(
      ".el-table__body-wrapper tbody"
    );
    if (!tbody) {
      console.warn("tbody 找不到，拖拽初始化失败");
      return;
    }

    if (sortableInstance) {
      sortableInstance.destroy();
    }

    sortableInstance = Sortable.create(tbody, {
      handle: ".allowDrag",
      animation: 150,
      onEnd: (evt) => {
        const movedItem = tableFields.value.splice(evt.oldIndex, 1)[0];
        tableFields.value.splice(evt.newIndex, 0, movedItem);
        console.log(
          "拖拽后顺序:",
          tableFields.value.map((f) => f.columnName)
        );
      },
    });
  });
}

function handleAddField() {
  if (!Array.isArray(inputFields.value) || inputFields.value.length === 0) {
    proxy.$message.warning("输入字段为空，无法添加字段");
    return;
  }
  // Added field name
  const usedNames = tableFields.value.map((item) => item.columnName);

  // Unused fields found
  const nextField = inputFields.value.find(
    (item) => !usedNames.includes(item.columnName)
  );

  if (!nextField) {
    proxy.$message.warning("新增失败，已无可添加的字段");
    return;
  }

  tableFields.value.push({
    columnName: nextField.columnName,
    order: "asc",
    caseSensitive: false,
    locale: true,
    collatorStrength: 0,
    presorted: false,
  });
  setSort();
}
const showConflictDialog = ref(false);

const handleFetchFields = () => {
  const tableNames = tableFields.value.map((f) => f.columnName).sort();
  const inputNames = inputFields.value.map((f) => f.columnName).sort();

  if (
    tableNames.length === inputNames.length &&
    tableNames.every((name, idx) => name === inputNames[idx])
  ) {
    return proxy.$message.warning("新增失败，当前已是最新字段");
  }
  showConflictDialog.value = true;
};
function onResolveFields(payload) {
  if (!payload || !payload.action) return;

  switch (payload.action) {
    case "addNewOnly": {
      console.log("父组件：只增加新字段");

      // Calculate existing field names
      const existingNames = tableFields.value.map((f) => f.columnName);
      // Find fields in the new field that are not among the existing fields
      const newUniqueFields = inputFields.value.filter(
        (f) => !existingNames.includes(f.columnName)
      );
      // Add to tableFields
      tableFields.value = tableFields.value.concat(deepCopy(newUniqueFields));
      break;
    }

    case "addAll": {
      console.log(
        "🚀 ~ onResolveFields ~  tableFields.value =:",
        tableFields.value
      );

      console.log("父组件：增加所有字段");
      tableFields.value = [];
      // Clear it here first and then add all the fields to avoid duplication.
      tableFields.value = deepCopy(inputFields.value);

      break;
    }

    case "clearAndAddAll": {
      console.log("父组件：清空并增加所有字段");

      // Restore original backup fields
      tableFields.value = deepCopy(inputFields.value);

      break;
    }

    case "cancel": {
      console.log("父组件：取消操作");
      break;
    }
  }
}

const isOptionDisabled = (optionValue, currentRow) => {
  return tableFields.value.some(
    (row) => row !== currentRow && row.columnName === optionValue
  );
};

const emit = defineEmits(["update", "confirm"]);

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

let tableFields = ref([]);
let originalTableFieldsBackup = ref([]);
let inputFields = ref([]);
let loading = ref(false);
let loadingList = ref(false);
let opens = ref(false);
let row = ref();
let dpModelRefs = ref();
let form = ref({});

function handleRule(data) {
  row.value = { ...data };
  opens.value = true;
}

function handleDelete(row) {
  // 1. Delete the corresponding item from tableFields
  const idxTable = tableFields.value.findIndex(
    (item) => item.columnName === row.columnName
  );
  if (idxTable !== -1) {
    tableFields.value.splice(idxTable, 1);
  }
  const originalField = originalTableFieldsBackup.value.find(
    (item) => item.columnName === row.columnName
  );
  if (originalField) {
    const idxField = inputFields.value.findIndex(
      (item) => item.columnName === row.columnName
    );
    if (idxField !== -1) {
      inputFields.value[idxField] = JSON.parse(JSON.stringify(originalField));
    } else {
      inputFields.value.push(JSON.parse(JSON.stringify(originalField)));
    }
  }
  setSort();
}

// Submit pop-up rule data
const submitForm = (value) => {
  if (!value || !Array.isArray(value)) return;

  value.forEach((ruleItem) => {
    if (!ruleItem?.ruleConfig) return;

    let parsedConfig;
    try {
      parsedConfig = JSON.parse(ruleItem.ruleConfig);
    } catch (e) {
      console.warn("无法解析 ruleConfig:", ruleItem.ruleConfig);
      return;
    }
    const sourceField = parsedConfig?.fieldMerge?.sourceField;
    if (!sourceField) return;

    const tableIndex = tableFields.value.findIndex(
      (item) => item.columnName == sourceField
    );
    if (tableIndex !== -1) {
      const updatedItem = {
        ...tableFields.value[tableIndex],
        cleanRuleList: [ruleItem],
        elementId: [ruleItem.ruleId],
      };
      tableFields.value[tableIndex] = updatedItem;

      const fieldIndex = inputFields.value.findIndex(
        (item) => item.columnName == sourceField
      );
      if (fieldIndex !== -1) {
        inputFields.value[fieldIndex] = updatedItem;
      } else {
        inputFields.value.push(updatedItem);
      }
    }
  });
  opens.value = false;
};

const off = () => {
  proxy.resetForm("dpModelRefs");
  tableFields.value = [];
  inputFields.value = [];
  originalTableFieldsBackup.value = [];
};

const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    // Determine whether the table is empty
    if (!tableFields.value || tableFields.value.length === 0) {
      proxy.$message.warning("校验未通过，请至少添加一个字段");
      return;
    }
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      loading.value = false;
      form.value.code = response.data;
    }
    const taskParams = form.value?.taskParams || {};
    taskParams.tableFields = tableFields.value;
    console.log(
      "🚀 ~ saveData ~  form.value.taskParams.fieldDerivationName:",
      form.value.taskParams.fieldDerivationName
    );
    // Output field splicing target field
    taskParams.outputFields = [
      ...inputFields.value,
      {
        columnName: form.value.taskParams.fieldDerivationName,
        source: form.value.name,
      },
    ];
    console.log("保存数据 - outputFields:", taskParams.outputFields);
    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

const closeDialog = () => {
  off();
  emit("update", false);
};

function deepCopy(data) {
  if (data === undefined || data === null) {
    return {};
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {};
  }
}

let nodeOptions = ref([]);
watchEffect(() => {
  if (!props.visible) {
    off();
    return;
  }
  form.value = deepCopy(props.currentNode?.data || {});
  nodeOptions.value = createNodeSelect(props.graph, props.currentNode.id);
  // Back up initial table fields to avoid tampering
  originalTableFieldsBackup.value = deepCopy(
    props.currentNode?.data?.taskParams?.inputFields || []
  );
  inputFields.value = props.currentNode?.data?.taskParams?.inputFields;
  tableFields.value = props.currentNode?.data?.taskParams?.tableFields || [];
  setSort();
});
</script>

<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}

::v-deep(.var),
::v-deep(.const),
::v-deep(.op) {
  color: #000;
  font-weight: var(--qt-font-weight-bold);
}
</style>
