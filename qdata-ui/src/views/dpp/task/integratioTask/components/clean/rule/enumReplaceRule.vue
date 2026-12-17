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
  <!-- 替换非法枚举值 -->
  <el-form ref="formRef" :model="form" label-width="130px" :disabled="false">
    <el-row>
      <el-col :span="8">
        <el-form-item
          label="关联代码表"
          prop="useCodeTable"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择关联代码表',
                    trigger: 'change',
                  },
                ]
              : []
          "
        >
          <el-radio-group
            v-if="!falg"
            v-model="form.useCodeTable"
            @change="handleUseCodeTableChange"
          >
            <el-radio :value="'1'">是</el-radio>
            <el-radio :value="'0'">否</el-radio>
          </el-radio-group>
          <div v-else class="form-readonly">
            {{ form.useCodeTable === "1" ? "是" : "否" }}
          </div>
        </el-form-item>
      </el-col>

      <el-col :span="8">
        <el-form-item
          label="忽略空值"
          prop="ignoreNullValue"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择忽略空值',
                    trigger: 'change',
                  },
                ]
              : []
          "
        >
          <el-radio-group v-if="!falg" v-model="form.ignoreNullValue">
            <el-radio :value="'1'">是</el-radio>
            <el-radio :value="'0'">否</el-radio>
          </el-radio-group>
          <div v-else class="form-readonly">
            {{ form.ignoreNullValue === "1" ? "是" : "否" }}
          </div>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row>
      <el-col :span="8">
        <el-form-item
          label="是否区分大小写"
          prop="ignoreCase"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择是否区分大小写',
                    trigger: 'change',
                  },
                ]
              : []
          "
        >
          <el-radio-group v-if="!falg" v-model="form.ignoreCase">
            <el-radio :value="'1'">是</el-radio>
            <el-radio :value="'0'">否</el-radio>
          </el-radio-group>
          <div v-else class="form-readonly">
            {{ form.ignoreCase === "1" ? "是" : "否" }}
          </div>
        </el-form-item>
      </el-col>

      <el-col :span="8">
        <el-form-item
          label="未匹配代码值"
          prop="unmatchedStrategy"
          :rules="
            !falg
              ? [
                  {
                    required: true,
                    message: '请选择未匹配代码值',
                    trigger: 'change',
                  },
                ]
              : []
          "
        >
          <el-radio-group
            v-if="!falg"
            v-model="form.unmatchedStrategy"
            @change="handleUnmatchedStrategyChange"
          >
            <el-radio :value="'ignore'">忽略</el-radio>
            <el-radio :value="'toNull'">为空</el-radio>
            <el-radio :value="'toDefault'">默认值</el-radio>
          </el-radio-group>
          <div v-else class="form-readonly">
            {{
              form.unmatchedStrategy === "ignore"
                ? "忽略"
                : form.unmatchedStrategy === "toNull"
                ? "为空"
                : "默认值"
            }}
          </div>
        </el-form-item>
      </el-col>
    </el-row>

    <el-row v-if="form.unmatchedStrategy === 'toDefault'">
      <el-col :span="8">
        <el-form-item
          label="默认值"
          prop="defaultValue"
          :rules="
            !falg
              ? [
                  { required: true, message: '请输入默认值', trigger: 'blur' },
                  { pattern: /^(?!\s*$).+/, message: '默认值不能为空格', trigger: 'blur' }
                ]
              : []
          "
        >
          <template v-if="!falg">
            <el-input
              class="rule-half"
              v-model="form.defaultValue"
              placeholder="请输入默认值"
            />
          </template>
          <div v-else class="form-readonly">
            {{ form.defaultValue || "-" }}
          </div>
        </el-form-item>
      </el-col>
    </el-row>

    <!-- 👇 当选择了“关联代码表”为“是”时展示 -->
    <el-row v-if="form.useCodeTable == '1'">
      <el-col :span="8">
        <el-form-item
          label="选择代码表"
          prop="codeTableId"
          :rules="
            !falg
              ? [{ required: true, message: '选择代码表', trigger: 'change' }]
              : []
          "
        >
          <template v-if="!falg">
            <el-select
              v-model="form.codeTableId"
              placeholder="请选择代码表"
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
      <div class="justify-between mb15">
        <el-row :gutter="15" class="btn-style">
          <template v-if="!falg && form.useCodeTable == 0">
            <el-col :span="1.5">
              <el-button
                type="primary"
                icon="Plus"
                @click="opencodeDialog(undefined)"
                >新增</el-button
              >
            </el-col>
          </template>
        </el-row>
      </div>
      <el-table stripe height="200px" :data="form.codeList" v-loading="loading">
        <el-table-column label="代码值" align="center" prop="codeValue">
          <template #default="scope">
            <template v-if="!falg && form.useCodeTable == 0">
              <el-input
                v-model="scope.row.codeValue"
                class="w100p"
                placeholder="请输入代码值"
              />
            </template>
            <template v-else>
              {{ scope.row.codeValue || "-" }}
            </template>
          </template>
        </el-table-column>

        <el-table-column label="代码名称" align="center" prop="codeName">
          <template #default="scope">
            <template v-if="!falg && form.useCodeTable == 0">
              <el-input
                v-model="scope.row.codeName"
                class="w100p"
                placeholder="请输入代码名称"
              />
            </template>
            <template v-else>
              {{ scope.row.codeName || "-" }}
            </template>
          </template>
        </el-table-column>
        <el-table-column
          v-if="!falg && form.useCodeTable == 0"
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
              @click="handleDelete(scope.row, scope.$index + 1)"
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
    </div>
  </el-form>
</template>

<script setup>
import { reactive, ref, watch, onMounted } from "vue";
import { listDpDataElem } from "@/api/dp/dataElem/dataElem";
import { listDpDataElemCode } from "@/api/dp/dataElem/dataElem";
import { ElMessage } from "element-plus";

const props = defineProps({
  form: Object,
  dppQualityTaskObjSaveReqVO: Array,
  falg: Boolean,
});
let loadingList = ref(false);
const emit = defineEmits(["update:form"]);
let loading = ref(false);
const formRef = ref(null);

const form = reactive({
  useCodeTable: "1",
  ignoreNullValue: "1",
  ignoreCase: "1",
  unmatchedStrategy: "toNull",
  ...props.form,
});
if (!form.useCodeTable) form.useCodeTable = "1";
if (!form.ignoreNullValue) form.ignoreNullValue = "1";
if (!form.ignoreCase) form.ignoreCase = "1";
if (!form.unmatchedStrategy) form.unmatchedStrategy = "toNull";
let dpDataElemCodeList = ref([]);
let dpDataElemList = ref([]);
function handleCodeTableChange(id) {
  form.codeList = [];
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
  // 新增一行空数据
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
  form.codeList = []; // Ensure codeList is cleared regardless of mode
}

function handleUnmatchedStrategyChange(val) {
  if (val !== "toDefault") {
    form.defaultValue = "";
  }
}

onMounted(() => {
  if (form.useCodeTable === "1") {
    loadCodeTableList();
    if (form.codeTableId) {
      loadCodeItemsByTableId(form.codeTableId);
    }
  }
});
function validate() {
  return new Promise((resolve) => {
    formRef.value.validate((valid) => {
      let tableValid = true;
      const errorMsgs = [];

      if (form.useCodeTable === "0") {
        if (!form.codeList || form.codeList.length === 0) {
          errorMsgs.push("请至少添加一条代码项");
          tableValid = false;
        } else {
          const emptyValueRows = [];
          const emptyNameRows = [];
          const valueMap = new Map();

          form.codeList.forEach((item, index) => {
            const rowNum = index + 1;
            const val = item.codeValue?.trim();
            const name = item.codeName?.trim();

            if (!val) {
              emptyValueRows.push(rowNum);
            } else {
              if (!valueMap.has(val)) {
                valueMap.set(val, []);
              }
              valueMap.get(val).push(rowNum);
            }

            if (!name) {
              emptyNameRows.push(rowNum);
            }
          });

          if (emptyValueRows.length > 0) {
            errorMsgs.push(`第 ${emptyValueRows.join(", ")} 行代码值不能为空`);
          }
          if (emptyNameRows.length > 0) {
            errorMsgs.push(`第 ${emptyNameRows.join(", ")} 行代码名称不能为空`);
          }

          const duplicateDetails = [];
          valueMap.forEach((rows, val) => {
            if (rows.length > 1) {
              duplicateDetails.push(`"${val}" (第 ${rows.join(", ")} 行)`);
            }
          });

          if (duplicateDetails.length > 0) {
            errorMsgs.push(`代码值重复: ${duplicateDetails.join("；")}`);
          }

          if (errorMsgs.length > 0) {
            tableValid = false;
          }
        }
      }

      if (!valid || !tableValid) {
        if (errorMsgs.length > 0) {
          ElMessage.warning(errorMsgs.join("；"));
        }
        resolve({ valid: false });
        return;
      }

      const result = {
        useCodeTable: form.useCodeTable,
        ignoreNullValue: form.ignoreNullValue,
        ignoreCase: form.ignoreCase,
        unmatchedStrategy: form.unmatchedStrategy,
        defaultValue:
          form.unmatchedStrategy === "toDefault" ? form.defaultValue : "",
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
</script>
<style scoped>
.w100p {
  width: 100%;
}
</style>
