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
  <!-- Enum value validation -->
  <el-form ref="formRef" :model="form" label-width="130px" :label-position="labelPosition" :disabled="falg">
    <el-row :gutter="16">
      <el-col :span="24" :md="8">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.codeTable')" prop="useCodeTable">
          <el-radio-group
            v-model="form.useCodeTable"
            @change="handleUseCodeTableChange"
          >
            <el-radio :value="'1'">{{ td('da.qualityTaskRules.ruleCommon.yes') }}</el-radio>
            <el-radio :value="'0'">{{ td('da.qualityTaskRules.ruleCommon.no') }}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>

      <el-col :span="24" :md="8">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.ignoreNullValue')" prop="ignoreNullValue">
          <el-radio-group v-model="form.ignoreNullValue">
            <el-radio :value="'1'">{{ td('da.qualityTaskRules.ruleCommon.yes') }}</el-radio>
            <el-radio :value="'0'">{{ td('da.qualityTaskRules.ruleCommon.no') }}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>

      <el-col :span="24" :md="8">
        <el-form-item :label="td('da.qualityTaskRules.ruleCommon.caseSensitive')" prop="ignoreCase">
          <el-radio-group v-model="form.ignoreCase">
            <el-radio :value="'1'">{{ td('da.qualityTaskRules.ruleCommon.yes') }}</el-radio>
            <el-radio :value="'0'">{{ td('da.qualityTaskRules.ruleCommon.no') }}</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
    </el-row>

    <!-- Show when “Associate code table” is “Yes” -->
    <el-row v-if="form.useCodeTable == '1'" :gutter="16">
      <el-col :span="24" :md="8">
        <el-form-item
          :label="td('da.qualityTaskRules.ruleCommon.selectCodeTable')"
          prop="codeTableId"
          :rules="
            !falg
              ? [{ required: true, message: td('da.qualityTaskRules.ruleCommon.selectCodeTableRequired'), trigger: 'change' }]
              : []
          "
        >
          <template v-if="!falg">
            <el-select
              v-model="form.codeTableId"
              :placeholder="td('da.qualityTaskRules.ruleCommon.codeTablePlaceholder')"
              filterable
              clearable
              @change="handleCodeTableChange"
              class="rule-half"
            >
              <el-option
                v-for="item in dpDataElemList"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </template>
          <div v-else class="form-readonly">
            {{
              dpDataElemList.find((i) => i.id === form.codeTableId)?.name || "-"
            }}
          </div>
        </el-form-item>
      </el-col>
    </el-row>

    <div v-loading="loadingList">
      <qt-wrap
        :columns="tableColumns"
        :table-ref="sharedTableRef1"
        :config="{ fullContent: false, actions: { table: { columns: false } } }"
      >
        <template #actions-data>
          <template v-if="!falg && form.useCodeTable == 0">
            <el-col :span="1.5">
              <el-button
                type="primary"
                icon="Plus"
                @click="opencodeDialog(undefined)"
              >{{ td('common.button.add') }}</el-button>
            </el-col>
          </template>
        </template>
        <qt-table
          :columns="tableColumns"
          ref="sharedTableRef1"
          stripe
          height="200px"
          :data="form.codeList"
          :refresh="() => (form.codeList)"
        >
          <template #codeValue="scope">
            <template v-if="!falg && form.useCodeTable == 0">
              <el-input
                v-model="scope.row.codeValue"
                style="width: 100%"
                :placeholder="td('da.qualityTaskRules.ruleCommon.codeValuePlaceholder')"
              />
            </template>
            <template v-else>
              {{ scope.row.codeValue || "-" }}
            </template>
          </template>
          <template #codeName="scope">
            <template v-if="!falg && form.useCodeTable == 0">
              <el-input
                v-model="scope.row.codeName"
                style="width: 100%"
                :placeholder="td('da.qualityTaskRules.ruleCommon.codeNamePlaceholder')"
              />
            </template>
            <template v-else>
              {{ scope.row.codeName || "-" }}
            </template>
          </template>
          <template #actions="scope">
            <el-button
              link
              type="danger"
              icon="Delete"
              @click="handleDelete(scope.row, scope.$index + 1)"
            >{{ td('common.button.delete') }}</el-button>
          </template>
        </qt-table>
      </qt-wrap>
    </div>
  </el-form>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"

import { reactive, ref, watch } from "vue";

import { listDpDataElem } from "@/api/dp/dataElem/dataElem";
import { listDpDataElemCode } from "@/api/dp/dataElem/dataElem";

const { td } = useDefaultLang();
const props = defineProps({
  form: { type: Object, default: undefined },
  dppQualityTaskObjSaveReqVO: { type: Array, default: undefined },
  falg: Boolean,
});
let loadingList = ref(false);
const emit = defineEmits(["update:form"]);
let loading = ref(false);
const formRef = ref(null);

const form = reactive({ ...props.form });
let dpDataElemCodeList = ref([]);
let dpDataElemList = ref([]);
function handleCodeTableChange(id) {
  if (!id || id == -1) return;
  loading.value = true;
  form.dataElemId = id;
  loadCodeItemsByTableId(id);
}
function loadCodeItemsByTableId(id) {
  if (!id || id == -1) return;
  loading.value = true;
  listDpDataElemCode({
    pageNum: 1,
    pageSize: 999,
    dataElemId: id,
    ruleType: 2,
  }).then((res) => {
    dpDataElemCodeList.value = res.data.rows;
    form.codeList = res.data.rows;
    loading.value = false;
  });
}
function handleDelete(row, index) {
  form.codeList.splice(Number(index) - 1, 1);
}
function opencodeDialog() {
  // Add a new empty row
  form.codeList.push({
    codeValue: "",
    codeName: "",
  });
}
function loadCodeTableList() {
  listDpDataElem({
    pageNum: 1,
    pageSize: 999,
    type: "2",
  })
    .then((res) => {
      dpDataElemList.value = res.data.rows;
      loading.value = false;
    })
    .catch(() => {
      loading.value = false;
    });
}
function handleUseCodeTableChange(val) {
  if (val == "1") {
    loadCodeTableList();
  } else {
    form.codeTableId = "";
    form.codeList = [];
    dpDataElemList.value = [];
  }
}

onMounted(() => {
  if (form.useCodeTable === "1" && form.codeTableId) {
    handleUseCodeTableChange("1", true);
  }
});
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      if (!valid) {
        resolve({ valid: false });
        return;
      }

      if (form.useCodeTable === "0") {
        if (!form.codeList || form.codeList.length === 0) {
          ElMessage.warning(td('da.qualityTaskRules.ruleCommon.codeTableEmpty'));
          resolve({ valid: false });
          return;
        }

        const values = form.codeList
          .map((item) => item.codeValue?.trim())
          .filter((v) => v !== "");
        const hasEmpty = values.length !== form.codeList.length;
        if (hasEmpty) {
          ElMessage.warning(td('da.qualityTaskRules.ruleCommon.codeValueEmpty'));
          resolve({ valid: false });
          return;
        }

        const duplicates = values.filter(
          (val, idx) => values.indexOf(val) !== idx
        );
        if (duplicates.length > 0) {
          ElMessage.warning(td('da.qualityTaskRules.ruleCommon.codeValueDuplicate'));
          resolve({ valid: false });
          return;
        }
      }

      const result = {
        useCodeTable: form.useCodeTable,
        ignoreNullValue: form.ignoreNullValue,
        ignoreCase: form.ignoreCase,
        codeTableId: form.useCodeTable === "1" ? form.codeTableId : "",
        codeList: form.codeList,
        validValues: form.codeList
          .map((item) => item.codeValue)
          .filter((v) => v !== undefined && v !== null && v !== ""),
      };

      resolve({ valid: true, data: result });
    });
  });
}

defineExpose({ validate });

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableContext = getCurrentInstance();

const tableColumns = computed(() => reactive([
  {
    label: unref(td)('da.qualityTaskRules.ruleCommon.codeValue'),
    align: "center",
    columnKey: "codeValue",
    slot: "codeValue",
  },
  {
    label: unref(td)('da.qualityTaskRules.ruleCommon.codeName'),
    align: "center",
    columnKey: "codeName",
    slot: "codeName",
  },
  ...(!tableContext.props.falg && form.useCodeTable == 0 ? [{
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 150,
    slot: "actions",
    minWidth: 150,
  }] : [])
]));
</script>

<style scoped></style>
