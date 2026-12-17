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
  <div class="justify-between mb15">
    <el-row :gutter="15" class="btn-style">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          @click="handleAddField"
          :disabled="!canAddField"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>添加字段
        </el-button>
        <span v-if="sourceName" class="ml10">{{ sourceName }}</span>
      </el-col>
    </el-row>
  </div>
  <el-table stripe :data="fields" v-loading="loadingList" row-key="id">
    <el-table-column label="序号" width="80" align="left">
      <template #header>
        <div>
          <span>序号</span>
        </div>
      </template>
      <template #default="{ $index }">
        <div class="allowDrag">
          <span style="margin-left: var(--qt-space-1)">{{ $index + 1 }}</span>
        </div>
      </template>
    </el-table-column>
    <el-table-column label="英文名称" align="left" prop="columnName">
      <template #default="scope">
        <el-select
          v-model="scope.row.columnName"
          placeholder="请选择字段名称"
          filterable
          @change="onFieldSelectChange(scope.row)"
        >
          <el-option
            v-for="field in inputFields"
            :key="field.columnName"
            :label="field.columnName"
            :value="field.columnName"
            :disabled="isFieldInFields(field.columnName, scope.$index)"
          />
        </el-select>
      </template>
    </el-table-column>
    <el-table-column label="中文名称" align="left" prop="columnComment">
      <template #default="scope">
        {{ scope.row.columnComment || "-" }}
      </template>
    </el-table-column>
    <el-table-column label="字段类型" align="left" prop="columnType">
      <template #default="scope">
        {{ scope.row.columnType || "-" }}
      </template>
    </el-table-column>
    <el-table-column label="是否主键" align="left" prop="pkFlag" width="100">
      <template #default="scope">
        <qt-dict-tag :options="sys_is_or_not" :value="scope.row.pkFlag" />
      </template>
    </el-table-column>
    <el-table-column
      label="字段长度"
      align="left"
      prop="columnLength"
      width="100"
     sortable>
      <template #default="scope">
        {{ scope.row.columnLength || "-" }}
      </template>
    </el-table-column>
    <el-table-column
      label="小数精度"
      align="left"
      prop="columnScale"
      width="100"
     sortable>
      <template #default="scope">
        {{ scope.row.columnScale || "-" }}
      </template>
    </el-table-column>
    <el-table-column
      label="操作"
      align="center"
      class-name="small-padding fixed-width"
      fixed="right"
      width="150"
    >
      <template #default="scope">
        <el-button
          link
          type="danger"
          icon="Delete"
          :disabled="scope.row.status == 1"
          @click="removeField(scope.$index + 1)"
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
  <div class="hasMsg" v-if="componentType">
    <div>
      <span class="field-config-tip">
<!--        <el-icon> <InfoFilled /> </el-icon>-->
        条件判断结果为{{ componentType }} 时，流转至该组件。
      </span>
    </div>
  </div>
</template>

<script setup name="FieldConfigPanel">
import { computed } from "vue";
import { InfoFilled } from "@element-plus/icons-vue";

const { proxy } = getCurrentInstance();
const { sys_is_or_not } = proxy.useDict("sys_is_or_not");

const props = defineProps({
  loadingList: { type: Boolean, default: false },
  sourceName: { type: String, default: "" },
  title: { type: String, required: true },
  fields: { type: Array, default: () => [] },
  inputFields: { type: Array, default: () => [] },
  componentType: { type: String, default: "" }, // "True" 或 "False"
});

const emit = defineEmits(["update:fields"]);

const canAddField = computed(() => {
  if (!props.inputFields || props.inputFields.length == 0) {
    return false;
  }
  const existingFieldNames = props.fields.map((field) => field.columnName);
  return props.inputFields.some(
    (field) => !existingFieldNames.includes(field.columnName)
  );
});

const onFieldSelectChange = (row) => {
  if (props.inputFields) {
    const selectedField = props.inputFields.find(
      (field) => field.columnName == row.columnName
    );
    if (selectedField) {
      row.columnName = selectedField.columnName || "";
      row.columnComment = selectedField.columnComment || "";
      row.columnType = selectedField.columnType || "";
      row.pkFlag = selectedField.pkFlag || "0";
      row.columnLength = selectedField.columnLength || "";
      row.columnScale = selectedField.columnScale || "";
    }
  }
};

const isFieldInFields = (fieldName, currentIndex) => {
  return props.fields.some(
    (field, index) => index !== currentIndex && field.columnName == fieldName
  );
};

const handleAddField = () => {
  const newField = {
    columnName: "",
    columnComment: "",
    columnType: "",
    pkFlag: "0",
    columnLength: "",
    columnScale: "",
  };
  emit("update:fields", [...props.fields, newField]);
};

const removeField = (index) => {
  if (props.fields?.length <= 1) {
    proxy.$message.warning(
      "字段需至少保留 1 个，当前最后 1 个字段无法删除，请调整操作"
    );
    return;
  }
  const realIndex = Number(index) - 1;
  const newFields = [...props.fields];
  newFields.splice(realIndex, 1);
  emit("update:fields", newFields);
};

const validateFields = (component) => {
  for (let i = 0; i < props.fields.length; i++) {
    const field = props.fields[i];
    if (!field.columnName) {
      proxy.$message.warning(
        `校验失败，${component}组件第${i + 1}行字段名称不能为空`
      );
      return false;
    }
    if (!field.columnType) {
      proxy.$message.warning(
        `校验失败，${component}组件第${i + 1}行字段类型不能为空`
      );
      return false;
    }
  }

  const fieldNames = props.fields.map((field) => field.columnName.trim());
  const uniqueFieldNames = [...new Set(fieldNames)];
  if (fieldNames.length !== uniqueFieldNames.length) {
    proxy.$message.warning(`校验失败，${component}组件存在重复的字段名称`);
    return false;
  }

  if (props.fields.length == 0) {
    proxy.$message.warning(
      `校验失败，${component}组件字段配置至少需要一条数据`
    );
    return false;
  }
  return true;
};

defineExpose({
  validateFields,
});
</script>

<style scoped lang="scss">
.blue-text {
  color: var(--qt-primary);
}

:deep(.is-error .el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--qt-status-danger) inset !important;
}
</style>
