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
    :title="title"
    v-model="visibleDialog"
    width="800px"
    draggable
    destroy-on-close
    @close="reset"
  >
    <template #header="{ close, titleId, titleClass }">
      <span role="heading" aria-level="2" class="el-dialog__title">
        {{ title }}
      </span>
    </template>
    <el-form
      ref="maintenanceFormRef"
      :model="form"
      :rules="rules"
      label-width="150px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col v-for="field in dynamicFields" :key="field.engName" :span="24">
          <el-form-item
            :label="field.cnName || field.engName"
            :prop="field.engName"
          >
            <!-- 自动编码字段：只读，显示"自动生成" -->
            <el-input
              v-if="isAutoCodeGen(field)"
              v-model="form[field.engName]"
              disabled
              placeholder="自动生成"
              :maxlength="field.columnLength + '个字符'"
            />
            <!-- 文本域：描述、备注等长文本 -->
            <el-input
              v-else-if="isLongTextField(field) && !isSelectField(field)"
              v-model="form[field.engName]"
              type="textarea"
              :placeholder="'请输入' + (field.cnName || field.engName)"
              :disabled="isFieldDisabled(field)"
              :maxlength="field.columnLength + '个字符'"
              show-word-limit
            />
            <!-- 下拉选择 -->
            <el-select
              v-else-if="isSelectField(field)"
              v-model="form[field.engName]"
              :placeholder="'请选择' + (field.cnName || field.engName)"
              :disabled="isFieldDisabled(field)"
            >
              <el-option
                v-for="dict in getFieldOptions(field)"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
            <!-- 数字输入 -->
            <el-input-number
              v-else-if="isNumberField(field)"
              v-model="form[field.engName]"
              :placeholder="'请输入' + (field.cnName || field.engName)"
              :disabled="isFieldDisabled(field)"
              style="width: 100%"
            />
            <!-- 日期选择 -->
            <el-date-picker
              v-else-if="isDateField(field)"
              v-model="form[field.engName]"
              type="date"
              placeholder="请选择日期"
              :disabled="isFieldDisabled(field)"
              style="width: 100%"
            />
            <!-- 默认文本输入 -->
            <el-input
              v-else
              v-model="form[field.engName]"
              :placeholder="'请输入' + (field.cnName || field.engName)"
              :disabled="isFieldDisabled(field)"
              :maxlength="field.columnLength + '个字符'"
            />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">取 消</el-button>
        <el-button type="primary" :loading="loading" @click="confirmDialog">确 定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { defineProps, defineEmits, ref, computed, getCurrentInstance, watch } from "vue";
import { listDpDataElemCode } from "@/api/dp/dataElem/dataElem";
import { getAutoCodes, addModelData, updateModelData } from "@/api/mdm/model/model";

const { proxy } = getCurrentInstance();

const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: "表单标题" },
  modelInfo: { type: Object, default: () => ({}) },
  dataList: { type: Object, default: () => ({}) },
  fieldConfig: { type: Array, default: () => [] }, // 新增：字段配置
});

const emit = defineEmits(["update:visible", "confirm"]);

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

// 动态表单数据
const form = ref({});
const loading = ref(false);
// 数据元下拉选项缓存 { dataElemId: [{ value, label }] }
const dataElemOptions = ref({});

// 动态字段列表（排除预制字段，但保留备注字段）
const dynamicFields = computed(() => {
  return (props.fieldConfig || [])
    .filter(field => field.validFlag === true) // 只显示有效字段
    .filter(field => field.presetFlag !== '1' || (field.cnName && field.cnName.includes('备注'))) // 排除预制字段，但保留备注
    .sort((a, b) => (a.sortOrder || 0) - (b.sortOrder || 0)); // 按排序号排序
});


// 动态生成校验规则
const rules = computed(() => {
  const ruleMap = {};
  dynamicFields.value.forEach(field => {
    // 如果字段必填或为主键，添加校验规则
    if (field.nullableFlag === '1' || field.pkFlag === '1') {
      ruleMap[field.engName] = [
        {
          required: true,
          message: `${field.cnName || field.engName}不能为空`,
          trigger: field.columnType?.includes('date') ? 'change' : 'blur'
        }
      ];
    }
  });
  return ruleMap;
});

const maintenanceFormRef = ref(null);

/** 批量获取数据元下拉选项 */
function fetchAllDataElemOptions() {
  const fields = dynamicFields.value;
  // 收集所有唯一的 dataElemId
  const elemIds = [...new Set(fields.filter(f => f.dataElemId).map(f => f.dataElemId))];
  if (elemIds.length === 0) {
    dataElemOptions.value = {};
    return;
  }
  // 并发请求所有数据元的下拉选项
  const requests = elemIds.map(id =>
    listDpDataElemCode({ pageSize: -1, dataElemId: id }).then(res => ({
      id,
      options: (res.data?.rows || []).map(item => ({
        value: String(item.codeValue),
        label: item.codeName,
      })),
    }))
  );
  Promise.all(requests).then(results => {
    const map = {};
    results.forEach(r => { map[r.id] = r.options; });
    dataElemOptions.value = map;
  });
}

// 初始化表单数据
const initForm = () => {
  const initialData = {};
  dynamicFields.value.forEach(field => {
    const value = field.defaultValue ?? undefined;
    // 配置中保存的是 SQL 字面量，下拉框使用字典原值。
    initialData[field.engName] = field.dataElemId && value != null
      ? String(value).replace(/^'(.*)'$/s, (_, code) => code.replaceAll("''", "'"))
      : value;
  });
  form.value = initialData;
};

const reset = () => {
  loading.value = false;
  initForm();
  if (proxy && proxy.$refs["maintenanceFormRef"]) {
    proxy.$refs["maintenanceFormRef"].resetFields();
  }
};

const closeDialog = () => {
  loading.value = false;
  emit("update:visible", false);
};

const confirmDialog = () => {
  if (!proxy || !proxy.$refs["maintenanceFormRef"]) return;
  proxy.$refs["maintenanceFormRef"].validate((valid) => {
    if (valid) {
      loading.value = true;
      const formData = { ...form.value };
      const modelId = props.modelInfo?.id;
      const request = formData.MDM_ID != null
        ? updateModelData(modelId, formData)
        : addModelData(modelId, formData);
      request
        .then(() => {
          proxy.$modal.msgSuccess(formData.MDM_ID != null ? "修改成功" : "新增成功");
          loading.value = false;
          emit("update:visible", false);
          emit("confirm");
        })
        .catch(() => {
          loading.value = false;
        });
    }
  });
};

// 判断字段类型
function isAutoCodeGen(field) {
  // 编码规则开启 且 自动生成
  return field.codeFlag === '1' && field.codeGenType === '1';
}

function isLongTextField(field) {
  // 描述、备注等长文本字段，或长度超过500的字段
  const name = (field.cnName || '').toLowerCase();
  if (name.includes('描述') || name.includes('备注') || name.includes('说明')) {
    return true;
  }
  return field.columnLength > 500;
}

const NUMBER_TYPES = ['TINYINT', 'INTEGER', 'BIGINT', 'DECIMAL', 'NUMERIC', 'FLOAT', 'DOUBLE', 'NUMBER'];
const DATE_TYPES = ['DATE', 'TIMESTAMP', 'DATETIME'];

function isNumberField(field) {
  return NUMBER_TYPES.includes(field.columnType?.trim());
}

function isDateField(field) {
  return DATE_TYPES.includes(field.columnType?.trim());
}

function isSelectField(field) {
  // 如果有数据元ID或字典配置，使用下拉框
  return field.dataElemId || field.dictType || field.codeFlag === '1';
}

// 判断字段是否禁用
function isFieldDisabled(field) {
  // 编辑时，编码字段不可修改
  if (field.codeFlag === '1' && props.dataList && props.dataList[field.engName]) {
    return true;
  }
  return false;
}

// 获取字段选项（如果有数据元或字典配置）
function getFieldOptions(field) {
  if (field.dataElemId && dataElemOptions.value[field.dataElemId]) {
    return dataElemOptions.value[field.dataElemId];
  }
  if (field.dictType) {
    // TODO: 根据dictType获取字典选项
    return [];
  }
  return [];
}

// 监听dataList变化，回填数据
watch(
  () => props.dataList,
  (newVal) => {
    if (newVal && Object.keys(newVal).length > 0) {
      const data = { ...newVal };
      // 字典字段值转为字符串，避免数字与字符串不匹配
      dynamicFields.value.forEach(field => {
        if (field.dataElemId && data[field.engName] != null) {
          data[field.engName] = String(data[field.engName]);
        }
      });
      form.value = data;
    } else {
      initForm();
    }
  },
  { immediate: true, deep: true }
);

// 监听fieldConfig变化，重新初始化表单并加载数据元选项
watch(
  () => props.fieldConfig,
  () => {
    if (props.visible) {
      initForm();
      fetchAllDataElemOptions();
    }
  },
  { deep: true }
);

// 监听弹窗打开，加载数据元下拉选项和自动编码
watch(
  () => props.visible,
  (val) => {
    if (val) {
      fetchAllDataElemOptions();
      // 新增模式下，获取自动编码预览
      if (!props.dataList || Object.keys(props.dataList).length === 0) {
        fetchAutoCodes();
      }
    }
  }
);

/** 获取自动编码预览并回填到表单 */
function fetchAutoCodes() {
  const modelId = props.modelInfo?.id;
  if (!modelId) return;
  getAutoCodes(modelId).then(res => {
    const autoCodes = res.data || {};
    // 将自动编码合并到表单中
    Object.keys(autoCodes).forEach(key => {
      form.value[key] = autoCodes[key];
    });
  });
}
</script>

<style scoped lang="less">
.dialog {
  min-height: 300px;
  max-height: 900px;
  overflow: auto;
}
</style>
