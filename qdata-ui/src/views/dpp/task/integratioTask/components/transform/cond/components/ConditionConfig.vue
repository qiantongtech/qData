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
  <div class="condition-config">
    <div
      class="hint-div"
      style="
        width: 100%;
        display: flex;
        align-items: flex-start;
        margin-left: 0;
      "
    >
      <!--      <el-icon color="#2A7BFD" size="16px">-->
      <!--        <InfoFilled />-->
      <!--      </el-icon>-->
      <span>
        条件说明<br />
        根据输入字段配置判断条件，系统会逐条判断上游数据。<br />
        满足条件的数据进入 True 组件，不满足条件的数据进入 False 组件。<br />
        未配置条件时，默认全部进入 True 组件。
      </span>
    </div>
    <el-form-item label="条件关系" label-width="70px">
      <el-radio-group
        v-model="conditionRelation"
        @change="handleConditionRelationChange"
      >
        <el-radio
          v-for="item in (etl_condition_relation || []).filter(Boolean)"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </el-form-item>
    <div class="justify-between mb15 hasMsg">
      <el-row class="btn-style">
        <el-col>
          <el-button type="primary" icon="Plus" @click="handleInParamsAdd"
            >添加条件</el-button
          >
        </el-col>
      </el-row>
    </div>
    <div class="inParams">
      <el-table :data="conditions" row-key="id">
        <el-table-column label="序号" width="60" type="index" />
        <el-table-column label="字段名称">
          <template #default="scope">
            <el-select
              v-model="scope.row.column"
              placeholder="请选择字段"
              filterable
              :class="{ 'is-error': validateError.column.has(scope.$index) }"
              @change="
                onFieldNameChange(scope.row);
                clearFieldError('column', scope.$index);
              "
            >
              <el-option
                v-for="item in sourceFields"
                :key="item.columnName"
                :label="
                  item.columnComment
                    ? `${item.columnComment} (${item.columnName})`
                    : item.columnName
                "
                :value="item.columnName"
                :disabled="isFieldNameSelected(item.columnName, scope.$index)"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="判断条件">
          <template #default="scope">
            <el-select
              v-model="scope.row.condition"
              placeholder="请选择判断条件"
              :class="{ 'is-error': validateError.condition.has(scope.$index) }"
              @change="
                handleOperatorChange(scope.row);
                clearFieldError('condition', scope.$index);
              "
            >
              <el-option
                v-for="op in getOperatorOptions(scope.row.columnType)"
                :key="op.value"
                :label="op.label"
                :value="op.value"
              >
                {{ op.label }}
              </el-option>
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="比较值" width="400">
          <template #default="scope">
            <div v-if="!isNullOperator(scope.row.condition)">
              <div
                v-if="isDateTypeByDictCode(scope.row.columnType)"
                class="date-container"
              >
                <el-date-picker
                  v-if="requiresDateRange(scope.row.condition)"
                  v-model="scope.row.values"
                  type="daterange"
                  start-placeholder="开始时间"
                  end-placeholder="结束时间"
                  value-format="YYYY-MM-DD"
                  class="date-picker-sm"
                  :class="{
                    'is-error': validateError.values.has(scope.$index),
                  }"
                  @change="clearFieldError('values', scope.$index)"
                />
                <el-date-picker
                  v-else-if="requiresSingleDate(scope.row.condition)"
                  :model-value="
                    Array.isArray(scope.row.values) && scope.row.values.length
                      ? scope.row.values[0]
                      : ''
                  "
                  @update:model-value="
                    (val) => {
                      scope.row.values = val ? [val] : [];
                      clearFieldError('values', scope.$index);
                    }
                  "
                  type="date"
                  placeholder="请选择日期"
                  value-format="YYYY-MM-DD"
                  class="date-picker-sm"
                  :class="{
                    'is-error': validateError.values.has(scope.$index),
                  }"
                />
              </div>
              <div v-else class="tag-container">
                <el-tag
                  :key="tag"
                  v-for="tag in Array.isArray(scope.row.values)
                    ? scope.row.values
                    : []"
                  closable
                  :disable-transitions="false"
                  @close="handleClose(tag, scope.row)"
                  type="info"
                >
                  {{ tag }}
                </el-tag>
                <el-input
                  v-if="scope.row.inputVisible"
                  v-model="scope.row.inputValue"
                  ref="saveTagInput"
                  @keyup.enter="handleInputConfirm(scope.row)"
                  @blur="handleInputConfirm(scope.row)"
                >
                </el-input>

                <el-icon
                  v-else
                  class="button-new-tag icon-plus"
                  @click="showInput(scope.row)"
                  ><Plus
                /></el-icon>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="逻辑" width="100">
          <template #default="scope">
            {{ conditionRelation === "1" ? "且" : "或" }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button
              link
              type="danger"
              icon="Delete"
              circle
              @click="removeCondition(scope.$index + 1)"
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
    </div>
    <div class="hasMsg">
      <div>
        <span class="field-config-tip">
          <!--          <el-icon> <InfoFilled /> </el-icon>-->
          条件判断结果为True时，数据流向True组件；结果为False时，数据流向False组件。
        </span>
      </div>
    </div>
  </div>
</template>

<script setup name="ConditionConfig">
import { Plus } from "@element-plus/icons-vue";
import { computed, reactive } from "vue";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  sourceTrue: { type: String, default: "" },
  sourceFields: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "validate"]);

const { proxy } = getCurrentInstance();
const {
  etl_condition_relation,
  etl_condition_string_condition,
  etl_condition_numner_condition,
  etl_condition_date_condition,
  etl_condition_column_type,
} = proxy.useDict(
  "etl_condition_relation",
  "etl_condition_string_condition",
  "etl_condition_numner_condition",
  "etl_condition_date_condition",
  "etl_condition_column_type"
);

const validateError = reactive({
  column: new Set(),
  condition: new Set(),
  values: new Set(),
});

const clearFieldError = (field, index) => {
  validateError[field].delete(index);
};

const clearAllErrors = () => {
  validateError.column.clear();
  validateError.condition.clear();
  validateError.values.clear();
};

const conditions = computed({
  get() {
    return props.modelValue.conditions || [];
  },
  set(val) {
    emit("update:modelValue", {
      ...props.modelValue,
      conditions: val,
    });
  },
});

const conditionRelation = computed({
  get() {
    return props.modelValue.conditionalRelation || "1";
  },
  set(val) {
    emit("update:modelValue", {
      ...props.modelValue,
      conditionalRelation: val,
    });
  },
});

const isNullOperator = (op) => {
  if (!op) return false;
  return op === "3" || op === "4";
};

const initializeInputState = (row) => {
  if (!row.hasOwnProperty("inputVisible")) {
    row.inputVisible = false;
  }
  if (!row.hasOwnProperty("inputValue")) {
    row.inputValue = "";
  }
};

const handleClose = (tag, row) => {
  const index = row.values.indexOf(tag);
  if (index > -1) {
    row.values.splice(index, 1);
  }
};

const showInput = (row) => {
  row.inputVisible = true;
  initializeInputState(row);
};

const handleInputConfirm = (row) => {
  const inputValue = row.inputValue;
  if (inputValue) {
    if (!Array.isArray(row.values)) {
      row.values = [];
    }
    row.values.push(inputValue);
  }
  row.inputVisible = false;
  row.inputValue = "";
};

const handleOperatorChange = (row) => {
  if (!row) return;
  if (isNullOperator(row.condition)) {
    row.values = [];
    row.inputVisible = false;
    row.inputValue = "";
  }
};

const addCondition = () => {
  const lastCondition = conditions.value[conditions.value.length - 1];
  const defaultLogic = conditionRelation.value || "1";
  conditions.value.push({
    column: "",
    columnType: "",
    condition: "",
    values: [],
    logic: lastCondition ? defaultLogic : "",
  });
};

const removeCondition = (index) => {
  const realIndex = Number(index) - 1;
  conditions.value.splice(realIndex, 1);
  clearAllErrors();
};

const handleInParamsAdd = () => {
  addCondition();
};

const onFieldNameChange = (row) => {
  if (!props.sourceFields) {
    return;
  }
  let selectedField = props.sourceFields.find(
    (field) => field.columnName == row.column
  );

  if (selectedField) {
    // 将数据库类型映射为字典类型代码
    row.columnType = mapColumnTypeToDictCode(selectedField.columnType);
    if (!row.condition) {
      row.condition = "";
    }
  }
};

const isDateType = (columnType) => {
  const type = columnType?.toLowerCase() || "";
  return ["date", "datetime", "timestamp", "time"].includes(type);
};

/**
 * 将数据库类型映射为字典类型代码
 * 1: 字符串
 * 2: 数值
 * 3: 日期
 * @param {string} dbType - 数据库字段类型
 * @returns {string} 字典类型代码
 */
const mapColumnTypeToDictCode = (dbType) => {
  if (!dbType) return "1"; // 默认字符串类型

  const type = dbType?.toLowerCase() || "";

  // 数值类型
  const isNumericType = [
    "int",
    "integer",
    "number",
    "numeric",
    "decimal",
    "double",
    "float",
    "bigint",
    "long",
    "short",
    "tinyint",
    "smallint",
    "real",
  ].includes(type);

  if (isNumericType) {
    return "2";
  }

  // 日期类型
  if (isDateType(dbType)) {
    return "3";
  }

  // 默认字符串类型
  return "1";
};

/**
 * 根据字典类型代码判断是否为日期类型
 * @param {string} columnType - 字典类型代码
 * @returns {boolean} 是否为日期类型
 */
const isDateTypeByDictCode = (columnType) => {
  return columnType === "3";
};

const requiresSingleDate = (op) => {
  if (!op) return false;
  return (
    op === "1" ||
    op === "2" ||
    op === "7" ||
    op === "8" ||
    op === "5" ||
    op === "6"
  );
};

const requiresDateRange = (op) => {
  if (!op) return false;
  return op === "9";
};

const getOperatorOptions = (columnType) => {
  if (!columnType) {
    return [];
  }

  let options;
  // 根据字典类型代码判断字段类型
  // 1: 字符串, 2: 数值, 3: 日期
  if (columnType === "2") {
    options = etl_condition_numner_condition;
  } else if (columnType === "3") {
    options = etl_condition_date_condition;
  } else {
    // 默认字符串类型
    options = etl_condition_string_condition;
  }

  const result = options?.value !== undefined ? options.value : options;
  return Array.isArray(result) ? result.filter(Boolean) : [];
};

const getLogicOptions = () => {
  if (conditionRelation.value === "1") {
    return [{ label: "且", value: "1" }];
  } else {
    return [{ label: "或", value: "2" }];
  }
};

const isFieldNameSelected = (fieldName, currentIndex) => {
  return conditions.value.some(
    (condition, index) =>
      index !== currentIndex && condition.fieldName == fieldName
  );
};

const handleConditionRelationChange = (newRelation) => {
  if (conditions.value) {
    conditions.value.forEach((row, index) => {
      if (index > 0 && row.logic) {
        row.logic = newRelation;
      }
    });
  }
};

const validate = () => {
  clearAllErrors();

  if (!conditions.value || conditions.value.length == 0) {
    proxy.$message.warning("请至少添加一条条件");
    return false;
  }

  let hasError = false;
  const errorMessages = [];

  for (let i = 0; i < conditions.value.length; i++) {
    const condition = conditions.value[i];
    const rowNum = i + 1;

    if (!condition.column) {
      validateError.column.add(i);
      errorMessages.push(`第${rowNum}行：请选择条件字段`);
      hasError = true;
    }
    if (!condition.condition) {
      validateError.condition.add(i);
      errorMessages.push(`第${rowNum}行：请选择判断条件`);
      hasError = true;
    }
    if (condition.condition !== "3" && condition.condition !== "4") {
      if (!condition.values || condition.values.length === 0) {
        validateError.values.add(i);
        errorMessages.push(`第${rowNum}行：请输入比较值`);
        hasError = true;
      } else if (isDateTypeByDictCode(condition.columnType)) {
        if (requiresDateRange(condition.condition)) {
          if (
            !Array.isArray(condition.values) ||
            condition.values.length != 2
          ) {
            validateError.values.add(i);
            errorMessages.push(`第${rowNum}行：请输入比较值`);
            hasError = true;
          }
        } else if (requiresSingleDate(condition.condition)) {
          if (
            !Array.isArray(condition.values) ||
            condition.values.length !== 1 ||
            !condition.values[0]
          ) {
            validateError.values.add(i);
            errorMessages.push(`第${rowNum}行：请输入比较值`);
            hasError = true;
          }
        }
      }
    }
    if (i > 0 && !condition.logic) {
      errorMessages.push(`第${rowNum}行：校验失败，条件的逻辑不能为空`);
      hasError = true;
    }
  }

  if (hasError) {
    proxy.$message.warning(errorMessages.join("\n"));
    return false;
  }

  return true;
};

defineExpose({
  validate,
});
</script>

<style scoped lang="scss">
.tag-container {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--qt-space-2);
}

.input-new-tag {
  width: 100px;
  margin-left: var(--qt-space-2);
  vertical-align: bottom;
}

.button-new-tag {
  cursor: pointer;
  font-size: 12px;
}

.date-container {
  width: 100%;
}

.date-picker-sm {
  width: 100%;
}

:deep(.is-error .el-select__wrapper),
:deep(.is-error.el-input__wrapper),
:deep(.is-error.el-date-editor .el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--el-color-danger) inset !important;
}
</style>
