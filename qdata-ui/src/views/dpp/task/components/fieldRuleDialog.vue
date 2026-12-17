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
    v-model="dialogVisible"
    draggable
    width="1200px"
    :title="dialogTitle"
    destroy-on-close
  >
    <div class="content form-content">
      <el-form
        ref="formRef"
        :model="form"
        label-width="130px"
        class="column-form"
        @submit.prevent
      >
        <div class="h2-title row-full">基础信息</div>
        <qt-form-item
          label="规则名称"
          prop="ruleName"
          :rules="
            viewMode
              ? []
              : [
                  {
                    required: true,
                    message: '请输入规则名称',
                    trigger: 'blur',
                  },
                ]
          "
          class="row-full"
        >
          <el-input
            v-if="!viewMode"
            v-model="form.ruleName"
            maxlength="64"
            placeholder="请输入规则名称"
          />
          <div v-else class="form-readonly">{{ form.ruleName || "-" }}</div>
        </qt-form-item>
        <qt-form-item
          label="规则类型"
          prop="ruleCode"
          :rules="
            viewMode
              ? []
              : [
                  {
                    required: true,
                    message: '请选择规则类型',
                    trigger: 'change',
                  },
                ]
          "
          class="row-full"
        >
          <el-select
            v-if="!viewMode"
            v-model="form.ruleCode"
            filterable
            placeholder="请选择规则类型"
            @change="handleTypeChange"
          >
            <el-option
              v-for="item in FIELD_RULE_TYPES"
              :key="item.code"
              :label="item.label"
              :value="item.code"
            />
          </el-select>
          <div v-else class="form-readonly">{{ ruleTypeText }}</div>
        </qt-form-item>
        <el-form-item label="规则描述" prop="ruleDesc" class="row-full">
          <el-input
            v-if="!viewMode"
            type="textarea"
            maxlength="256个字符"
            show-word-limit
            v-model="form.ruleDesc"
            placeholder="请输入规则描述"
          />
          <div v-else class="form-readonly textarea">
            {{ form.ruleDesc || "-" }}
          </div>
        </el-form-item>
        <el-form-item label="Where 条件" prop="whereClause" class="row-full">
          <el-input
            v-if="!viewMode"
            type="textarea"
            maxlength="256个字符"
            show-word-limit
            v-model="form.whereClause"
            placeholder="请输入 Where 条件"
          />
          <div v-else class="form-readonly textarea">
            {{ form.whereClause || "-" }}
          </div>
        </el-form-item>
        <div class="h2-title row-full">规则配置</div>
        <qt-form-item
          label="清洗字段"
          prop="columns"
          :rules="
            viewMode
              ? []
              : [
                  {
                    required: true,
                    message: '请选择清洗字段',
                    trigger: 'blur',
                  },
                ]
          "
          class="row-full"
        >
          <el-select
            v-if="!viewMode"
            v-model="form.columns"
            filterable
            clearable
            placeholder="请选择清洗字段"
          >
            <el-option
              v-for="dict in cleanFieldOptions"
              :key="dict.id"
              :label="dict.label"
              :value="dict.id"
              :disabled="shouldDisableField(dict)"
            />
          </el-select>
          <div v-else class="form-readonly">{{ fieldName(form.columns) }}</div>
        </qt-form-item>
        <div class="row-full rule-editor">
          <component
            v-if="currentRuleComponent"
            :key="form.ruleCode"
            :is="currentRuleComponent"
            ref="ruleComponentRef"
            :form="form.ruleConfig"
            :inputFields="processedFields"
            :falg="viewMode"
            :columnList="columnList"
          />
        </div>
      </el-form>
    </div>
    <template #footer>
      <el-button @click="closeDialog">关闭</el-button>
      <el-button v-if="!viewMode" type="primary" @click="handleSave"
        >确定</el-button
      >
    </template>
  </el-dialog>
</template>

<script setup name="FieldRuleDialog">
import { computed, reactive, ref } from "vue";
import { ElMessage } from "element-plus";

import { getRuleComponent } from "@/views/dpp/task/integratioTask/components/clean/rule/registry.js";

import { FIELD_RULE_TYPES, getFieldRuleType } from "./fieldRuleTypes.js";

/**
 * 字段处理规则编辑弹窗: 类型下拉 + 规则名称/规则描述/Where 条件 + 复用清洗模块的参数编辑器
 * @props sourceFields 来源字段, 每项 { id, name, type }
 * @emits confirm 提交规则, 参数为规则对象与待覆盖的行下标
 */
const props = defineProps({
  sourceFields: { type: Array, default: () => [] },
});

const emit = defineEmits(["confirm"]);

const dialogVisible = ref(false);
const dialogTitle = ref("");
// 详情查看模式: 基础信息走 .form-readonly 文本展示、规则参数编辑器以 falg 只读渲染, 与清洗模块 ruleBase 详情样式一致
const viewMode = ref(false);
const formRef = ref(null);
const ruleComponentRef = ref(null);
const index = ref(null);
const columnList = ref([]);

const form = reactive({
  ruleCode: "",
  ruleName: "",
  ruleDesc: "",
  whereClause: "",
  columns: "",
  ruleConfig: {},
});

// 参数编辑器按清洗模块的字段结构取数, 这里把统一字段结构映射过去
const processedFields = computed(() =>
  props.sourceFields.map((item) => ({
    id: item.id,
    columnName: item.name,
    columnType: item.type,
    label: item.name,
  }))
);

// 与 ruleBase 一致: 按规则类型过滤可选字段(如日期格式统一只允许日期类型字段)
const shouldDisableField = computed(() => {
  return (dict) => {
    if (["007", "017", "038", "039"].includes(form.ruleCode)) {
      const type = dict.columnType?.toUpperCase() || "";
      const isDateType =
        type.includes("DATE") ||
        type.startsWith("TIMESTAMP") ||
        type === "TIME" ||
        type === "YEAR";
      return !isDateType;
    }
    if (form.ruleCode === "014") {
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
    if (form.ruleCode === "015" || form.ruleCode === "034") {
      const type = dict.columnType?.toUpperCase() || "";
      const isStringType =
        type.includes("CHAR") ||
        type.includes("TEXT") ||
        type.includes("VARCHAR") ||
        type.includes("STRING");
      return !isStringType;
    }
    return false;
  };
});

const cleanFieldOptions = computed(() => processedFields.value);

// 详情模式展示: 规则类型标签与来源字段名转文本
const ruleTypeText = computed(
  () => getFieldRuleType(form.ruleCode)?.label || form.ruleCode || "-"
);

/**
 * 按来源字段 id 取展示名
 * @param {String} id 来源字段 id
 * @returns {String} 字段名, 未匹配时展示占位符
 */
function fieldName(id) {
  return props.sourceFields.find((item) => item.id === id)?.name || "-";
}

// 当前规则类型, 描述文案作为「类型」字段的 tip 展示
const currentType = computed(() => getFieldRuleType(form.ruleCode));

const currentRuleComponent = computed(
  () => getRuleComponent(form.ruleCode) || getRuleComponent("EMPTY")
);

/**
 * 取一份类型默认参数并并入已保存的配置, 深拷贝避免常量被行内改动污染
 * @param {Object} type 规则类型
 * @param {Object} saved 已保存的参数
 * @returns {Object} 编辑器使用的参数对象
 */
function cloneConfig(type, saved) {
  return {
    ...JSON.parse(JSON.stringify(type?.config || {})),
    ...(saved || {}),
  };
}

function resetForm() {
  Object.assign(form, {
    ruleCode: "",
    ruleName: "",
    ruleDesc: "",
    whereClause: "",
    columns: "",
    ruleConfig: {},
  });
  columnList.value = [];
}

/**
 * 打开弹窗
 * @param {Object|null} rule 待修改的规则, 新增时传 null
 * @param {Number|null} rowIndex 待覆盖的行下标
 * @param {Boolean} view 是否详情查看模式: 只读展示, 不允许编辑与提交
 */
function open(rule = null, rowIndex = null, view = false) {
  viewMode.value = view;
  index.value = rowIndex;
  resetForm();
  if (rule) {
    form.ruleCode = rule.ruleCode || "";
    form.ruleName = rule.name || "";
    form.columns = rule.field || "";
    form.ruleConfig = cloneConfig(getFieldRuleType(rule.ruleCode), rule.config);
  } else {
    // 新增时默认选中第一个类型
    form.ruleCode = FIELD_RULE_TYPES[0]?.code || "";
    form.ruleConfig = cloneConfig(getFieldRuleType(form.ruleCode));
  }
  // 规则描述默认带出所选类型的描述文案
  form.ruleDesc = currentType.value?.description || "";
  dialogTitle.value = `${view ? "详情" : rule ? "修改" : "新增"}规则${
    currentType.value?.label ? "-" + currentType.value.label : ""
  }`;
  dialogVisible.value = true;
}

/**
 * 换规则类型: 参数结构整体换成新类型的默认值, 描述同步带出
 * @param {String} code 规则类型编码
 */
function handleTypeChange(code) {
  form.ruleConfig = cloneConfig(getFieldRuleType(code));
  form.ruleDesc = getFieldRuleType(code)?.description || "";
}

/**
 * 提交: 基础信息与该类型的参数都通过校验才回传
 */
async function handleSave() {
  try {
    await formRef.value.validate();
  } catch {
    ElMessage.warning("请完善必填项");
    return;
  }
  if (!ruleComponentRef.value) {
    ElMessage.warning("规则参数编辑器尚未加载完成");
    return;
  }
  // 参数编辑器各自实现校验, 少数类型用的是会 reject 的 promise 形式
  let result;
  try {
    result = await ruleComponentRef.value.validate();
  } catch {
    return;
  }
  if (!result?.valid) return;

  emit(
    "confirm",
    {
      name: form.ruleName,
      field: form.columns,
      ruleCode: form.ruleCode,
      config: { ...result.data },
    },
    index.value
  );
  closeDialog();
}

function closeDialog() {
  dialogVisible.value = false;
  resetForm();
}

defineExpose({ open, closeDialog });
</script>

<style lang="scss" scoped>
/* 内容不限高，弹窗随内容撑开；超出视口时由 el-overlay 整体滚动 */
</style>
