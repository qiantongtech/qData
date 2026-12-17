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
  <el-form ref="formRef" :model="form" label-width="130px" class="column-form" :disabled="false">
    <el-form-item
      label="模式"
      prop="mode"
      class="row-full"
      :rules="
        !isReadonly
          ? [
              {
                required: true,
                message: '请选择模式',
                trigger: 'change',
              },
            ]
          : []
      "
    >
      <el-radio-group v-if="!isReadonly" v-model="form.mode">
        <el-radio label="1">白名单</el-radio>
        <el-radio label="2">黑名单</el-radio>
      </el-radio-group>
      <div v-else class="form-readonly">{{ modeText }}</div>
    </el-form-item>
    <!-- 清洗值输入框及按钮 -->
    <el-form-item
      label="清洗值"
      prop="allowed"
      class="row-full"
      :rules="
        !isReadonly
          ? [
              {
                required: true,
                message: '请至少输入一个清洗值',
                trigger: 'change',
              },
              {
                pattern: /^(?!\s*$).+/,
                message: '请至少输入一个清洗值不能为空格',
                trigger: 'change',
              },
            ]
          : []
      "
    >
      <template v-if="!isReadonly">
        <div
          v-for="(item, index) in form.allowed"
          :key="index"
          class="allowed-item"
        >
          <el-input
            v-model="form.allowed[index]"
            placeholder="请输入清洗值"
            class="allowed-input"
          />
          <el-button
            size="small"
            type="danger"
            icon="Delete"
            @click="removeAllowed(index)"
            :disabled="form.allowed.length <= 1"
            class="delete-button"
          />
          <el-button
            size="small"
            type="primary"
            @click="addNewAllowed"
            v-if="index === form.allowed.length - 1"
            class="add-button"
          >
            +
          </el-button>
        </div>
      </template>
      <div v-else class="form-readonly">
        {{ (form.allowed || []).join(", ") || "-" }}
      </div>
    </el-form-item>
    <el-form-item
      label="默认值"
      prop="defaultValue"
      class="row-full"
      :rules="
        !isReadonly
          ? [
              {
                required: true,
                message: '请选择默认值',
                trigger: 'change',
              },
              {
                pattern: /^(?!\s*$).+/,
                message: '默认值不能为空格',
                trigger: 'change',
              },
            ]
          : []
      "
    >
      <el-input
        v-if="!isReadonly"
        v-model="form.defaultValue"
        placeholder="请输入默认值"
      />
      <div v-else class="form-readonly">{{ form.defaultValue || "-" }}</div>
    </el-form-item>
    <el-form-item label="是否忽略null值" prop="ignoreNullValue" class="row-full">
      <el-radio-group v-if="!isReadonly" v-model="form.ignoreNullValue">
        <el-radio label="1">忽略</el-radio>
        <el-radio label="2">不忽略</el-radio>
      </el-radio-group>
      <div v-else class="form-readonly">{{ ignoreText(form.ignoreNullValue) }}</div>
    </el-form-item>
    <el-form-item label="是否忽略空格" prop="caseSensitive" class="row-full">
      <el-radio-group v-if="!isReadonly" v-model="form.caseSensitive">
        <el-radio label="1">忽略</el-radio>
        <el-radio label="2">不忽略</el-radio>
      </el-radio-group>
      <div v-else class="form-readonly">{{ ignoreText(form.caseSensitive) }}</div>
    </el-form-item>
    <el-form-item label="是否忽略大小写" prop="ignoreCase" class="row-full">
      <el-radio-group v-if="!isReadonly" v-model="form.ignoreCase">
        <el-radio label="1">忽略</el-radio>
        <el-radio label="2">不忽略</el-radio>
      </el-radio-group>
      <div v-else class="form-readonly">{{ ignoreText(form.ignoreCase) }}</div>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { reactive, ref } from "vue";
const { proxy } = getCurrentInstance();
const props = defineProps({
  form: Object,
  inputFields: Array,
  falg: Boolean,
  flag: Boolean,
});

const emit = defineEmits(["update:form"]);

const formRef = ref(null);
const isReadonly = computed(() => props.falg === true || props.flag === true);

const form = reactive({
  ...props.form,
  allowed: props.form.allowed || [""], // 默认值为数组，至少包含一个空字符串
});

// 只读展示: 单选框值转文本
const modeText = computed(() =>
  form.mode === "2" ? "黑名单" : form.mode === "1" ? "白名单" : "-"
);

function ignoreText(value) {
  return value === "2" ? "不忽略" : value === "1" ? "忽略" : "-";
}

function addNewAllowed() {
  form.allowed.push("");
}

function removeAllowed(index) {
  if (form.allowed.length <= 1) {
    // 保持至少一个输入框，但清空其值
    form.allowed[0] = "";
  } else {
    form.allowed.splice(index, 1);
  }
}

const exposedFields = [
  "mode",
  "allowed",
  "defaultValue",
  "ignoreNullValue",
  "caseSensitive",
  "ignoreCase",
];

function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      // 额外验证清洗值是否为空
      const isAllowedValid =
        form.allowed &&
        form.allowed.length > 0 &&
        form.allowed.every((item) => item && item.trim() !== "");

      // 验证是否有重复项
      const trimmedValues = form.allowed.map((item) => item.trim());
      const isAllowedUnique =
        new Set(trimmedValues).size === trimmedValues.length;

      if (valid && isAllowedValid && isAllowedUnique) {
        const data = Object.fromEntries(
          exposedFields.map((key) => [key, form[key]])
        );
        resolve({
          valid: true,
          data,
        });
      } else {
        // 如果是清洗值验证失败，添加自定义错误消息
        if (!isAllowedValid) {
          proxy.$message.warning("清洗值每一项都不能为空，请完善必填项");
        } else if (!isAllowedUnique) {
          proxy.$message.warning("清洗值不能重复，请检查后提交");
        }
        resolve({ valid: false });
      }
    });
  });
}

// 确保始终至少有一个空的清洗值
if (!form.allowed || form.allowed.length === 0) {
  form.allowed = [""];
}

defineExpose({ validate });
</script>

<style scoped>
:deep(.el-form-item.el-form-item--default .el-form-item__content) {
  display: block !important;
}

.allowed-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  margin-bottom: 15px;
}

.allowed-item:last-child {
  margin-bottom: 0;
}

.allowed-input {
  flex: 1;
  min-width: 0;
}

.delete-button,
.add-button {
  margin-left: 0;
}

.allowed-sub-item {
  flex: 1;
  margin-bottom: 0;
}
.rule-half {
  width: 100%;
}
.form-readonly {
  min-height: var(--qt-control-height);
  line-height: var(--qt-control-height);
}
</style>
