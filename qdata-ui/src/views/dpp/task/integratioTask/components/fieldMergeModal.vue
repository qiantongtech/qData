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
    class="medium-dialog"
    :title="dialogTitle"
      destroy-on-close
  >
    <el-form
      ref="formRef"
      :model="form.ruleConfig.fieldMerge"
      :rules="formRules"
      label-width="150px"
     :label-position="labelPosition">
      <el-row :gutter="20">
        <!-- Select field (single choice) -->
        <el-col :span="12">
          <el-form-item
            :label="td('dpp.integration.selectField', 'Select Field')"
            prop="sourceField"
           :label-position="labelPosition">
            <el-select
              v-model="form.ruleConfig.fieldMerge.sourceField"
              :placeholder="td('dpp.integration.selectFieldPlaceholder', 'Please select field name')"
              filterable
              :disabled="row.columnName"
            >
              <el-option
                v-for="dict in tableFields"
                :key="dict.columnName"
                :label="dict.columnName"
                :value="dict.columnName"
          :disabled="usedFields.includes(dict.columnName)"
              />
            </el-select>
          </el-form-item>
        </el-col>

        <!-- Merge fields (multiple selection) -->
        <el-col :span="12">
          <el-form-item
            :label="td('dpp.integration.mergeFields', 'Merge Fields')"
            prop="sourceFields"
           :label-position="labelPosition">
            <el-select
              v-model="form.ruleConfig.fieldMerge.sourceFields"
              :placeholder="td('dpp.integration.selectFieldPlaceholder', 'Please select field name')"
              filterable
             collapse-tags multiple
            >
              <el-option
                v-for="dict in tableFields"
                :key="dict.columnName"
                :label="dict.columnName"
                :value="dict.columnName"
              />
            </el-select>
          </el-form-item>
        </el-col>

        <!-- delimiter -->
        <el-col :span="12">
          <el-form-item
            :label="td('dpp.integration.separator', 'Separator')"
            prop="separator"
           :label-position="labelPosition">
            <el-input
              v-model="form.ruleConfig.fieldMerge.separator"
              :placeholder="td('dpp.integration.separatorPlaceholder', 'Please enter separator (cannot contain Chinese)')"
            />
          </el-form-item>
        </el-col>

        <!-- Null value handling -->
        <el-col :span="12">
          <el-form-item
            :label="td('dpp.integration.nullHandling', 'Null Handling')"
            prop="handleNull"
           :label-position="labelPosition">
            <el-select
              v-model="form.ruleConfig.fieldMerge.handleNull"
              :placeholder="td('dpp.integration.nullHandlingPlaceholder', 'Please select null handling method')"
              filterable
            >
              <el-option :label="td('dpp.integration.keepAsNull', 'Keep as Null')" value="keep" />
              <el-option :label="td('dpp.integration.replaceWithDefault', 'Replace with Default Value')" value="default" />
              <el-option :label="td('dpp.integration.deleteRecord', 'Delete Record')" value="remove" />
            </el-select>
          </el-form-item>
        </el-col>

        <!-- Default value (only shown when default is selected) -->
        <el-col :span="12" v-if="form.ruleConfig.fieldMerge.handleNull === 'default'">
          <el-form-item
            :label="td('dpp.integration.defaultValueLabel', 'Default Value')"
            prop="defaultValue"
           :label-position="labelPosition">
            <el-input
              v-model="form.ruleConfig.fieldMerge.defaultValue"
              :placeholder="td('dpp.integration.defaultValuePlaceholder', 'Please enter default value')"
            />
          </el-form-item>
        </el-col>

        <!-- Whether to remove spaces -->
        <el-col :span="12">
          <el-form-item
            :label="td('dpp.integration.trimLeadingTrailingSpace', 'Trim Leading/Trailing Spaces')"
            prop="trimSpace"
           :label-position="labelPosition">
            <el-radio-group v-model="form.ruleConfig.fieldMerge.trimSpace">
              <el-radio :label="true">{{ td('dpp.integration.yes', 'Yes') }}</el-radio>
              <el-radio :label="false">{{ td('dpp.integration.no', 'No') }}</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">{{ td('common.button.close') }}</el-button>
        <el-button type="primary" @click="submitForm">{{ td('common.button.save') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"
import { ref, watch, computed } from "vue";

const { td } = useDefaultLang();// props
const props = defineProps({
  visibleDialogs: { type: Boolean, default: true },
  title: { type: String, default: '' },
  row: { type: Object, default: () => ({}) },
  tableFields: { type: Array, default: () => [] },
  fieldFields: { type: Array, default: () => [] },
  id: { type: String, default: "" },
});
const dialogTitle = computed(() => props.title || td("dpp.integration.fieldMergeConfig", "Field Merge Rule Config"));
const usedFields = computed(() => {
  return props.fieldFields
    ?.map(f => f?.columnName)
    .filter(Boolean);
});


// emits
const emit = defineEmits(["update:visibleDialogs", "confirm"]);

// dialog display status responsive binding
const dialogVisible = computed({
  get: () => props.visibleDialogs,
  set: (val) => emit("update:visibleDialogs", val),
});

// form data
const form = ref({
  id: props.id,
  ruleConfig: {
    fieldMerge: {
      sourceField: "",
      sourceFields: [],
      separator: "-",
      handleNull: "skip",
      defaultValue: "",
      trimSpace: true,
    },
  },
});

// form reference
const formRef = ref(null);

// Form validation rules
const formRules = {
  sourceField: [{ required: true, message: td("dpp.integration.selectFieldRequired", "Please select field"), trigger: "change" }],
  sourceFields: [{ required: true, message: td("dpp.integration.selectFieldRequired", "Please select field"), trigger: "change" }],
  separator: [
    { required: true, message: td("dpp.integration.separatorRequired", "Please enter separator"), trigger: "blur" },
    {
      pattern: /^[^\u4e00-\u9fa5]+$/,
      message: td("dpp.integration.separatorNoChinese", "Separator cannot contain Chinese"),
      trigger: "blur",
    },
  ],
  handleNull: [{ required: true, message: td("dpp.integration.nullHandlingRequired", "Please select null handling method"), trigger: "change" }],
  defaultValue: [
    {
      validator: (rule, value, callback) => {
        if (form.value.ruleConfig.fieldMerge.handleNull === "default" && !value) {
          callback(new Error(td("dpp.integration.defaultValueRequired", "Please enter default value")));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
  trimSpace: [{ required: true, message: td("dpp.integration.trimSpaceRequired", "Please select whether to trim spaces"), trigger: "change" }],
};

// Monitor the pop-up window display and initialize the data when it pops up
watch(
  () => props.visibleDialogs,
  (val) => {
    if (val && props.row) {
      const list = props.row.cleanRuleList;
      if (Array.isArray(list) && list.length > 0) {
        const lastRule = list[list.length - 1];
        if (lastRule?.ruleConfig) {
          try {
            const parsed = JSON.parse(lastRule.ruleConfig);
            form.value = {
              id: props.row.elementId?.[0] || "",
              ruleConfig: parsed,
            };
          } catch (err) {
            console.error("Failed to parse ruleConfig JSON:", err);
          }
        }
      } else {
        form.value = {
          id: props.row.elementId?.[0] || "",
          ruleConfig: {
            fieldMerge: {
              sourceField: "",
              sourceFields: [],
              separator: "-",
              handleNull: "skip",
              defaultValue: "",
              trimSpace: true,
            },
          },
        };
      }
    }
  }
);

// Reset the form and clear validation status
function reset() {
  form.value = {
    id: props.id,
    ruleConfig: {
      fieldMerge: {
        sourceField: "",
        sourceFields: [],
        separator: "-",
        handleNull: "skip",
        defaultValue: "",
        trimSpace: true,
      },
    },
  };
  if (formRef.value) formRef.value.clearValidate();
}

// Close the pop-up event and reset the form
function closeDialog() {
  dialogVisible.value = false; // Trigger update:visibleDialogs to notify the parent component to close the pop-up window
  reset();
}

// Submit form
function submitForm() {
  formRef.value.validate((valid) => {
    if (!valid) return;
    if (form.value.ruleConfig.fieldMerge.handleNull !== "default") {
      form.value.ruleConfig.fieldMerge.defaultValue = "";
    }
    const saveData = [
      {
        id: form.value.id || null,
        dataElemId: props.id,
        ruleType: 2,
        ruleId: form.value.id,
        ruleConfig: JSON.stringify(form.value.ruleConfig),
      },
    ];
    reset();
    emit("confirm", saveData);
    console.log("🚀 ~ formRef.value.validate ~ saveData:", saveData);
  });
}
</script>

<style scoped lang="scss">
.medium-dialog {
  .el-form-item {
    margin-bottom: 16px;
  }
}
</style>
