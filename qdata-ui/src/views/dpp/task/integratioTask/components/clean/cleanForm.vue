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
    <el-form
      ref="dpModelRefs"
      :model="form"
      label-width="110px"
      @submit.prevent
      v-loading="loading"
      :disabled="info"
    >
      <template v-if="!info">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item
              label="节点名称"
              prop="name"
              :rules="[
                {
                  required: true,
                  message: '请输入节点名称',
                  trigger: 'change',
                },
              ]"
            >
               <el-input v-model="form.name" placeholder="请输入节点名称" maxlength="50个字符" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="typeName">
              <el-select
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
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                placeholder="请输入描述"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="where条件" prop="taskParams.where" :rules="whereRules">
              <el-input
                v-model="form.taskParams.where"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                placeholder="请输入where条件"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </template>
      <template v-else>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="节点名称:" prop="id">
              <div class="form-readonly">
                {{ form.name }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="typeName">
              <div class="form-readonly">
                {{ form.taskParams.typeName }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="描述" prop="description">
              <div class="form-readonly textarea">
                {{ form.description ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="where条件" prop="where">
              <div class="form-readonly textarea">
                {{ form.where ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </template>
      <div class="h2-title mb15">规则设置</div>

      <div class="justify-between mb15" style="margin-top: 10px" v-if="!info">
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5">
            <el-button
              type="primary"
              icon="Plus"
              @click="openRuleSelector(undefined)"
              >新增规则</el-button
            >
          </el-col>
        </el-row>
      </div>
      <el-table
        stripe
        height="350px"
        :data="tableFields"
        v-loading="loadingList"
        ref="dragTable"
        row-key="name"
      >
        <el-table-column label="序号" width="80" align="left">
          <template #header>
            <div class="justify-center">
              <span>序号</span>
              <el-tooltip
                effect="light"
                content="清洗规则按照下面配置的列表顺序，依次执行"
                placement="top"
              >
                <el-icon class="tip-icon">
                  <InfoFilled />
                </el-icon>
              </el-tooltip>
            </div>
          </template>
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
        <el-table-column
          label="清洗名称"
          align="left"
          prop="name"
          :show-overflow-tooltip="{ effect: 'light' }"
          width="300"
        >
          <template #default="scope">
            {{ scope.row.name || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          label="清洗字段"
          align="left"
          prop="columns"
          :show-overflow-tooltip="{ effect: 'light' }"
          width="300"
        >
          <template #default="scope">
            {{
              scope.row.columns && scope.row.columns.length
                ? scope.row.columns.join(", ")
                : "-"
            }}
          </template>
        </el-table-column>
        <el-table-column
          label="清洗规则"
          align="left"
          prop="ruleName"
          :show-overflow-tooltip="{ effect: 'light' }"
          width="300"
        >
          <template #default="scope">
            {{ scope.row.ruleName || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          label="规则描述"
          align="left"
          prop="ruleDescription"
          :show-overflow-tooltip="{ effect: 'light' }"
        >
          <template #default="scope">
            {{ scope.row.ruleDescription || "-" }}
          </template>
        </el-table-column>
        <el-table-column
          label="维度"
          align="left"
          prop="parentName"
          :show-overflow-tooltip="{ effect: 'light' }"
          width="150"
        >
          <template #default="scope">
            {{ scope.row.parentName || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="状态" align="left" prop="status">
          <template #default="scope">
            {{ scope.row.status == "1" ? "上线" : "下线" }}
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          align="center"
          class-name="small-padding fixed-width"
          fixed="right"
          width="180"
          v-if="!info"
        >
          <template #default="scope">
            <!-- <el-button link type="primary" icon="view"
              @click="openRuleDialog(scope.row, scope.$index + 1, true)">查看</el-button> -->
            <el-button
              link
              type="primary"
              icon="Edit"
              @click="openRuleDialog(scope.row, scope.$index + 1)"
              >修改</el-button
            >
            <el-button
              link
              type="danger"
              icon="Delete"
              @click="handleRuleDelete(scope.$index + 1)"
              >删除</el-button
            >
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
        <el-button type="primary" @click="saveData" v-if="!info"
          >保存</el-button
        >
        <el-tooltip
          content="会自动获取资产关联的数据元中的清洗规则"
          placement="top"
          v-if="!info"
        >
          <el-button type="warning" @click="renameRuleToRule">
            <el-icon style="margin-right: var(--qt-space-1)">
              <Refresh />
            </el-icon>
            获取清洗规则
          </el-button>
        </el-tooltip>
      </div>
    </template>
  </el-dialog>
  <RuleSelectorDialog
    ref="ruleSelectorDialog"
    @confirm="RuleSelectorconfirm"
    :inputFields="inputFields"
    :engine="taskType"
  />
</template>
<script setup>
import { defineProps, defineEmits, ref, computed, watch } from "vue";

import { getNodeUniqueKey } from "@/api/dpp/task/index.js";
const { proxy } = getCurrentInstance();
import Sortable from "sortablejs";
import useUserStore from "@/store/system/user.js";
import {
  createNodeSelect,
  getParentNode,
  renameRuleToRuleConfig,
} from "@/utils/dpp/opBase.js";
import RuleSelectorDialog from "./rule/ruleBase.vue";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
const userStore = useUserStore();
const {
  att_rule_clean_type,
  da_discovery_task_status,
  dpp_etl_task_execution_type,
} = proxy.useDict(
  "att_rule_clean_type",
  "da_discovery_task_status",
  "dpp_etl_task_execution_type"
);
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  graph: { type: Object, default: () => ({}) },
  taskType: { type: String, default: "SPARK" },
});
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
          tableFields.value.map((f) => f.name)
        );
      },
    });
  });
}
let ruleSelectorDialog = ref();
const openRuleSelector = (row) => {
  ruleSelectorDialog.value.openDialog(row);
};
const openRuleDialog = (row, index, falg) => {
  ruleSelectorDialog.value.openDialog(row, index, falg);
};
const renameRuleToRule = () => {
  const result = renameRuleToRuleConfig(inputFields.value);
  let coverCount = 0;
  let addCount = 0;

  const norm = (v) =>
    String(v ?? "")
      .trim()
      .toUpperCase();
  const sameCols = (a, b) => {
    if (!Array.isArray(a) || !Array.isArray(b) || a.length !== b.length)
      return false;
    return (
      [...a].map(norm).sort().join("|") === [...b].map(norm).sort().join("|")
    );
  };

  result.forEach((newItem) => {
    // Find whether there is old data with the same ruleName and the same columns
    const existingIndex = tableFields.value.findIndex(
      (oldItem) =>
        norm(oldItem.ruleName) === norm(newItem.ruleName) &&
        sameCols(oldItem.columns, newItem.columns)
    );

    if (existingIndex > -1) {
      // Cover
      tableFields.value[existingIndex] = newItem;
      coverCount++;
    } else {
      // Append
      tableFields.value.push(newItem);
      addCount++;
    }
  });

  proxy.$message.success(`覆盖 ${coverCount} 条，追加 ${addCount} 条`);
};

function RuleSelectorconfirm(obj, mode) {
  console.log("🚀 ~ RuleSelectorconfirm ~ obj:", obj);
  const index = Number(mode) - 1;
  const list = tableFields.value;
  const isDuplicate = list.some((item, i) => {
    if (index >= 0) {
      return i !== index && item.name == obj.name;
    } else {
      return item.name === obj.name;
    }
  });

  if (isDuplicate) {
    proxy.$message.warning("清洗名称不能重复！");
    return;
  }

  if (!isNaN(index) && index >= 0 && index < list.length) {
    list.splice(index, 1, obj);
  } else {
    list.push(obj);
  }

  tableFields.value = list;
  ruleSelectorDialog.value.closeDialog();
  setSort();
}
function handleRuleDelete(index) {
  tableFields.value.splice(Number(index) - 1, 1);
  setSort();
}
// input field
let inputFields = ref([]);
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
// variable definition
let loading = ref(false);
let loadingList = ref(false);
let opens = ref(false);
let row = ref();
let TablesByDataSource = ref([]);
let ColumnByAssettab = ref([]);
let dpModelRefs = ref();
let form = ref({});

function handleRule(data) {
  row.value = {};
  row.value = data;
  opens.value = true;
}
const submitForm = (value) => {
  if (row.value?.index) {
    tableFields.value[row.value.index - 1] = {
      ...tableFields.value[row.value.index - 1],
      cleanRuleList: value,
      elementId: value.map((item) => item.ruleId),
    };

    opens.value = false;
  }
};

const off = () => {
  proxy.resetForm("dpModelRefs");
  // Clear table field data
  ColumnByAssettab.value = [];
  TablesByDataSource.value = [];
  tableFields.value = [];
};
// save data
const saveData = async () => {
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    // 校验规则设置不为空
    if (tableFields.value.length <= 0){
      return proxy.$message.warning("当前转换组件未配置任何清洗规则，请添加清洗规则后保存。");
    }
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    // If there is no code, call the interface to get the unique code
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode || "133545087166112",
        projectId: userStore.projectId,
      });
      loading.value = false; // end loading state
      form.value.code = response.data; // Set unique code
    }
    const taskParams = form.value?.taskParams;
    taskParams.tableFields = tableFields.value;
    taskParams.outputFields = inputFields.value;
    emit("confirm", form.value);
  } catch (error) {
    console.error("保存数据失败:", error);
    loading.value = false;
  }
};
const closeDialog = () => {
  off();
  // Close dialog
  emit("update", false);
};

// Listen for property changes
function deepCopy(data) {
  if (data === undefined || data === null) {
    return {}; // Or return a default value
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {}; // Or return a default value
  }
}
let nodeOptions = ref([]);

// Listen for property changes
watchEffect(() => {
  if (!props.visible) {
    off();
    return;
  }
  form.value = deepCopy(props.currentNode?.data || {});
  nodeOptions.value = createNodeSelect(props.graph, props.currentNode.id);
  inputFields.value = props.currentNode?.data?.taskParams?.inputFields;
  tableFields.value = props.currentNode?.data?.taskParams?.tableFields;
  setSort();
});

// where条件自定义校验
const validateWhereSql = (rule, value, callback) => {
  if (!value || value.trim() === "") {
    // 允许为空，不拦截
    return callback();
  }
  const sqlStr = value.trim().toLowerCase();

  // 1. 禁止分号（多条SQL阻断）
  if (sqlStr.includes(";")) {
    return callback(new Error("where条件禁止使用分号，不支持多条SQL语句"));
  }

  // 2. 禁止DML/DDL关键字（增删改、建表删表、修改结构）
  const forbidKeywords = [
    "insert", "update", "delete", "drop", "alter", "truncate",
    "create", "rename", "grant", "revoke", "merge", "replace"
  ];
  const regForbid = new RegExp(`(^|\\W)(${forbidKeywords.join("|")})(\\W|$)`);
  if (regForbid.test(sqlStr)) {
    return callback(new Error("where条件仅支持过滤表达式，禁止DDL/DML操作语句"));
  }

  callback();
};
// where表单校验规则
const whereRules = ref([
  { validator: validateWhereSql, trigger: ["blur", "change"] }
]);
</script>


<style scoped lang="less">
.blue-text {
  color: var(--qt-primary);
}
</style>
