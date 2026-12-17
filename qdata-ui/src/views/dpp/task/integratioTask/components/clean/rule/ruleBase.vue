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
  <!-- Cleaning rules basic page   -->
  <el-dialog
    v-model="dialogVisible"
    draggable
    width="1200px"
    :title="dialogTitle"
    destroy-on-close
    :append-to="$refs['app-container']"
  >
    <div class="content" v-if="dialogStatus == 0">
      <SideMenu
        :dialogStatus="dialogStatus"
        @card-click="handleCardClick"
        ref="SideMenus"
        :type="type"
        :engine="engine"
      />
    </div>
    <div
      class="content form-content"
      v-show="dialogStatus == 1 || dialogStatus == 2"
      :disabled="dialogStatus == 2"
    >
      <el-form ref="formRef" :model="form" label-width="130px">
        <div class="h2-title mb15">基础信息</div>
        <el-row>
          <el-col :span="8">
            <el-form-item
              label="清洗名称"
              prop="name"
              :rules="
                !falg
                  ? [
                      {
                        required: true,
                        message: '请输入清洗名称',
                        trigger: 'blur',
                      },
                      { pattern: /^(?!\s*$).+/, message: '清洗名称不能为空格', trigger: 'blur' }
                    ]
                  : []
              "
            >
              <el-input
                v-if="!falg"
                v-model="form.name"
                placeholder="请输入清洗名称"
              
              />
              <div v-else class="form-readonly">{{ form.name || "-" }}</div>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="清洗规则编号" prop="ruleCode">
              <el-input
                v-if="!falg"
                v-model="form.ruleCode"
                placeholder="请输入清洗规则编号"
                disabled
              />
              <div v-else class="form-readonly">{{ form.ruleCode || "-" }}</div>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="清洗规则名称" prop="ruleName">
              <el-input
                v-if="!falg"
                v-model="form.ruleName"
                placeholder="请输入清洗规则名称"
                disabled
              />
              <div v-else class="form-readonly">{{ form.ruleName || "-" }}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status" :disabled="falg">
                <el-radio :value="'1'">上线</el-radio>
                <el-radio :value="'0'">下线</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="规则描述" prop="ruleDesc">
              <el-input
                v-if="!falg"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                v-model="form.ruleDesc"
                placeholder="请输入规则描述"
              />
              <div v-else class="form-readonly textarea">
                {{ form.ruleDesc ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="Where 条件" prop="whereClause">
              <el-input
                v-if="!falg"
                type="textarea"
                maxlength="256个字符"
                show-word-limit
                v-model="form.whereClause"
                placeholder="请输入 Where 条件"
              />
              <div v-else class="form-readonly textarea">
                {{ form?.whereClause ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <!-- Rule configuration -->
        <div class="h2-title mb15">规则配置</div>
        <el-row v-if="type != 3">
          <el-col :span="24">
            <el-form-item
              label="清洗字段"
              prop="columns"
              :rules="
                !falg
                  ? [
                      {
                        required: true,
                        message: '请选择清洗字段',
                        trigger: 'blur',
                      },
                    ]
                  : []
              "
            >
              <template v-if="!falg">
                <qt-select
                  v-if="isMultipleSelect"
                  v-model="form.columns"
                  placeholder="请选择清洗字段"
                  multiple
                  clearable
                >
                  <el-option
                    v-for="dict in cleanFieldOptions"
                    :key="dict.columnName"
                    :label="dict.label"
                    :value="dict.columnName"
                  />
                </qt-select>
                <el-select
                  v-else
                  v-model="form.columns"
                  placeholder="请选择清洗字段"
                  clearable
                >
                  <el-option
                    v-for="dict in cleanFieldOptions"
                    :key="dict.columnName"
                    :label="dict.label"
                    :value="dict.columnName"
                    :disabled="shouldDisableField(dict)"
                  />
                </el-select>
              </template>
              <div v-else class="form-readonly">{{ columnsDisplayText }}</div>
            </el-form-item>
          </el-col>
        </el-row>
        <component
          :is="currentRuleComponent"
          ref="ruleComponentRef"
          :form="form.ruleConfig"
          :inputFields="processedFields"
          :falg="falg"
          :columnList="columnList"
        />
      </el-form>
    </div>
    <template #footer>
      <template v-if="dialogStatus == 1"
        ><el-button type="primary" @click="handleSave" v-if="!falg"
          >确定</el-button
        >
        <el-button @click="handleBack" v-if="!mode">返回</el-button>
        <!-- <el-button type="warning" @click="handleSpotCheck">预览</el-button> -->
      </template>
      <el-button @click="closeDialog" >关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import SideMenu from "./ruleSelectorMenu.vue";
import { getRuleConfig, getRuleComponent } from "./registry.js";

import moment from "moment";
let falg = ref(false);
const { proxy } = getCurrentInstance();
const { quality_warning_status } = proxy.useDict("quality_warning_status");
const emit = defineEmits(["confirm"]);
// The parent component passes in the evaluation object list
const props = defineProps({
  inputFields: {
    type: Array,
    default: () => [],
  },
  type: {
    type: String,
    default: "",
  },
  engine: {
    type: String,
    default: "SPARK",
  },
});

const { inputFields } = toRefs(props);
const processedFields = computed(() => {
  return inputFields.value.map((item) => ({
    ...item,
    label: item.columnComment
      ? `${item.columnName} / ${item.columnComment}`
      : item.columnName,
  }));
});
const textFieldRuleCodes = ["021", "022"];
const isTextField = (dict) => {
  const type = dict.columnType?.toUpperCase() || "";
  return (
    type.includes("CHAR") ||
    type.includes("TEXT") ||
    type.includes("VARCHAR") ||
    type.includes("STRING")
  );
};
const cleanFieldOptions = computed(() => {
  if (textFieldRuleCodes.includes(form.ruleCode)) {
    return processedFields.value.filter(isTextField);
  }
  return processedFields.value;
});
const columnsDisplayText = computed(() => {
  if (isMultipleSelect.value) {
    const values = Array.isArray(form.columns) ? form.columns : [];
    const labels = values.map((v) => {
      const f = processedFields.value.find((d) => d.columnName === v);
      return f ? f.label : v;
    });
    return labels.length ? labels.join(", ") : "-";
  } else {
    const v = form.columns;
    if (!v) return "-";
    const f = processedFields.value.find((d) => d.columnName === v);
    return f ? f.label : v;
  }
});

const dialogVisible = ref(false);
const dialogStatus = ref(1);
const dialogTitle = ref("");
const formRef = ref();

let form = reactive({
  name: "",
  ruleName: "", //Cleaning rule name:
  ruleCode: "", //Cleaning rule number:
  status: "1",
  // warningLevel: "2",
  whereClause: "",
  columns: "",
  tableName: "",
  ruleDesc: "",
  type: "",
  ruleConfig: {
    //Numerical boundary adjustment
    max: "100",
    min: "0",
    handleType: "1",
    // Remove spaces from string
    handleType: "1", //"1-Remove leading and trailing spaces, 2-Remove all spaces"
    // Regular expression replacement
    pattern: "", //expression
    replacement: "", //replacement
    ruleValue: [],
    deduplicationStrategy: "1",
    dataRangeValue: moment().format("YYYY-MM-DD"),
    // Data added value
    stringValue: "", //Add value
    // Very long field truncation
    maxLength: "100",
    direction: "1",
    // date format
    targetFormat: "yyyy-MM-dd",
    inputFormats: [
      "yyyyMMdd",
      "yyyy-MM-dd",
      "yyyy/MM/dd",
      "yyyy.MM.dd",
      "yyyy-MM-dd HH:mm:ss",
      "timestamp",
    ],
  },
});
const isMultipleSelect = computed(() => {
  return form.ruleCode == "019" || form.ruleCode == "029";
});
// A new calculated property is used to determine whether a field should be disabled
const shouldDisableField = computed(() => {
  return (dict) => {
    // For rule 025 (deduplication by combined fields), only fields with pkFlag 1 are allowed
    // if (form.ruleCode == "025") {
    //   return dict.pkFlag != 1;
    // }

    // For rule 039 (Purge expired records), only date type fields are allowed
    if (
      form.ruleCode == "039" ||
      form.ruleCode == "007" ||
      form.ruleCode == "017" ||
      form.ruleCode == "038"
    ) {
      const isDateType =
        dict.columnType?.toUpperCase().includes("DATE") ||
        dict.columnType?.toUpperCase().startsWith("TIMESTAMP") ||
        dict.columnType?.toUpperCase() === "TIME" ||
        dict.columnType?.toUpperCase() === "YEAR";
      return !isDateType;
    }

    // 对于规则 014 (数值空值填充)，只允许数值类型字段
    if (form.ruleCode == "014") {
      const type = dict.columnType?.toUpperCase() || "";
      const isNumberType =
        type.includes("INT") ||
        type.includes("FLOAT") ||
        type.includes("DOUBLE") ||
        type.includes("DECIMAL") ||
        type.includes("NUMERIC") ||
        type.includes("REAL") ||
        type.includes("BIT");
      return !isNumberType;
    }

    // 对于规则 015 (字符串空值填充)，只允许字符串类型字段
    if (form.ruleCode == "015" || form.ruleCode == "034") {
      const type = dict.columnType?.toUpperCase() || "";
      const isStringType =
        type.includes("CHAR") ||
        type.includes("TEXT") ||
        type.includes("VARCHAR") ||
        type.includes("STRING");
      return !isStringType;
    }

    // For rule 007 date format
    // if (form.ruleCode == "007") {
    //   const isStringType =
    //     dict.columnType?.toUpperCase().includes("CHAR") ||
    //     dict.columnType?.toUpperCase().includes("TEXT") ||
    //     dict.columnType?.toUpperCase().includes("VARCHAR") ||
    //     dict.columnType?.toUpperCase().includes("STRING");
    //   return !isStringType;
    // }

    return false;
  };
});
let title = ref();

// Computed property: current rule configuration
const currentRuleConfig = computed(() => {
  return getRuleConfig(form.ruleCode);
});

// Computed property: current rule component
const currentRuleComponent = computed(() => {
  return getRuleComponent(form.ruleCode) || getRuleComponent("EMPTY");
});

let loading = ref(false);
let columnList = ref([]);

let ruleComponentRef = ref();
async function handleSave() {
  await nextTick();
  try {
    await formRef?.value?.validate();
  } catch (err) {
    proxy.$message.warning("请完善必填项");
    return;
  }
  let res = { valid: true, data: {} };
  res = await ruleComponentRef.value?.validate();
  if (!res.valid) return;
  if (!isMultipleSelect.value) {
    form.columns = [form.columns];
  }
  if (form.ruleCode == "035") {
  }
  const formCopy = JSON.parse(
    JSON.stringify({
      ...form,
      ruleConfig: JSON.stringify({
        columns: form.columns,
        ...res.data,
        parentName: form.parentName,
      }),
    })
  );

  emit("confirm", formCopy, mode.value);
}
let sampleCheckMsg = ref();

function handleCardClick(data) {
  resetForm();
  form.ruleName = data?.name;
  form.ruleCode = data?.code;
  form.ruleType = data?.strategyKey;
  form.type = data?.type;
  form.parentName = data?.parentName;
  form.dimensionType = data?.qualityDim;
  dialogTitle.value = `新增清洗规则${data?.name ? "-" + data.name : ""}`;
  dialogStatus.value = 1;
}
let mode = ref();
async function openDialog(record, index, fg) {
  falg.value = fg;
  mode.value = index;
  resetForm();
  dialogTitle.value = `${mode.value ? "修改" : "新增"}清洗规则${
    record?.ruleName ? `-${record.ruleName}` : ""
  }`;
  if (falg?.value) {
    dialogTitle.value = `清洗规则${
      record?.ruleName ? `-${record.ruleName}` : ""
    }`;
  }
  dialogStatus.value = mode.value ? 1 : 0;
  dialogVisible.value = true;

  if (index) {
    dialogStatus.value = 1;
    const { ruleType, ruleConfig, columns, ...rest } = record;
    Object.assign(form, rest);
    form.ruleType = ruleType;

    try {
      form.ruleConfig =
        typeof ruleConfig == "string" ? JSON.parse(ruleConfig) : ruleConfig;
    } catch (e) {
      form.ruleConfig = {};
    }
    if (isMultipleSelect.value) {
      form.columns = Array.isArray(columns) ? columns : [];
    } else {
      form.columns =
        Array.isArray(columns) && columns.length > 0 ? columns[0] : "";
    }
  } else {
    resetForm();
  }
}

const initialForm = () => ({
  id: "",
  name: "",
  type: "",
  ruleName: "", //Cleaning rule name:
  ruleCode: "", //Cleaning rule number:
  status: "1",
  whereClause: "",
  columns: isMultipleSelect.value ? [] : "",
  tableName: "",
  ruleDesc: "",
  ruleConfig: {
    //Numerical boundary adjustment
    max: "100",
    min: "0",
    handleType: "1",
    // 去除字符串空格
    handleType: "1", //"1-去除前后空格，2-去除所有空格"
    // Regular expression replacement
    pattern: "", //expression
    replacement: "", //replacement

    ruleValue: [],
    deduplicationStrategy: "1",
    // Enumeration value mapping normalization
    stringValue: [],
    dataRange: "1", // 0: fixed time range, 1: specific date
    dataRangeType: "1", // 0: days ago
    dataRangeValue: moment().format("YYYY-MM-DD"),
    handleType: "1", // 0: Expiration processing method, 1: Delete records
    handleColumns: "", // // Mark field only exists if the expiration processing method is selected
    handleValue: "", // The tag value is only available if the expiration processing method is selected.
    // Very long field truncation
    maxLength: "0",
    direction: "1",
    // date format
    targetFormat: "",
    inputFormats: [
      "yyyyMMdd",
      "yyyy-MM-dd",
      "yyyy/MM/dd",
      "yyyy.MM.dd",
      "yyyy-MM-dd HH:mm:ss",
      "timestamp",
    ],
    // Field value replacement
    mode: "1", // 1-whitelist, 2-blacklist
    allowed: [], //cleaning value
    defaultValue: "", //默认值
    ignoreCase: "1", // 1-Case sensitive, 2-Case insensitive
    caseSensitive: "1", // 1-Remove spaces, 2-Do not remove spaces
    ignoreNullValue: "1", // 1-ignore null, 2-do not ignore null
    // Date null filling
    fillType: "3", //1=当前日期, 2=昨天, 3=固定值
    defaultValue: "", // Used when fixed value fillType=3
    format: "", // date format
    // 关键词脱敏
    keywords: [""],
    maskString: "",
  },
});

function resetForm() {
  Object.assign(form, initialForm());
  columnList.value = [];
  title.value = "";
  sampleCheckMsg.value = "";
}

function closeDialog() {
  dialogVisible.value = false;
  resetForm();
}

function handleBack() {
  dialogStatus.value = 0;
  dialogTitle.value = `新增清洗规则`;
  resetForm();
}
defineExpose({ openDialog, closeDialog });
</script>

<style lang="scss" scoped>
.form-content {
  max-height: 650px;
  overflow-y: auto;
  padding-right: var(--qt-space-5);
}
.blue-text {
  color: var(--el-color-primary);
}
</style>
