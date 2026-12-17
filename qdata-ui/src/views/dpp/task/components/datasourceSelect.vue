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
  <div class="w100">
    <div class="datasource-line" style="gap: 0">
      <el-select
        :model-value="modelValue"
        filterable
        :loading="loading"
        :placeholder="placeholder"
        @update:modelValue="handleUpdate"
        @change="handleChange"
      >
        <template #prefix>
          <img
            v-if="selectedIcon"
            :src="selectedIcon"
            class="prefix-icon"
            alt=""
          />
        </template>
        <el-option
          v-for="item in options"
          :key="item.id"
          :label="item.datasourceName"
          :value="item.id"
        >
          <div class="option-content">
            <img
              v-if="getDatasourceIcon(item.datasourceType)"
              :src="getDatasourceIcon(item.datasourceType)"
              class="option-icon"
            />
            <span class="option-text">{{ item.datasourceName }}</span>
          </div>
        </el-option>
      </el-select>
      <el-button
        type="primary"
        class="qt-btn-theme"
        :disabled="!modelValue"
        :loading="testing"
        @click="handleTestConnection"
      >
        测试连接
      </el-button>
    </div>
    <div
      v-if="testResult"
      class="datasource-status"
      :class="testResult.ok ? 'is-ok' : 'is-fail'"
    >
      {{ testResult.ok ? "连接正常" : "连接异常" }}
      <span v-if="testResult.message" class="datasource-status__message">
        {{ testResult.message }}
      </span>
      <el-button
        link
        type="primary"
        class="datasource-status__detail"
        @click="handleViewDetail"
      >
        查看详情
      </el-button>
    </div>

    <!-- 测试连接结果弹窗（与数据连接列表页一致） -->
    <el-dialog
      title="测试连接结果"
      v-model="openTestResultDialog"
      width="1200px"
      class="qt-dialog-flush"
    >
      <DatasourceConfirmStep
        ref="confirmStepRef"
        :form="testForm"
        @loading-change="(val) => (testLoading = val)"
        @diagnosis-change="onDiagnosisChange"
      />
      <template #footer>
        <div class="dialog-footer">
          <div class="footer-right">
            <el-button plain @click="openTestResultDialog = false"
              >关闭</el-button
            >
            <el-button
              type="primary"
              icon="Connection"
              :loading="testLoading"
              @click="retryTestConnection"
            >
              测试连接
            </el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick } from "vue";
import {
  getDaDatasource,
  diagnoseDatasource,
} from "@/api/da/dataSource/dataSource.js";
import DatasourceConfirmStep from "@/views/da/datasource/DatasourceConfirmStep.vue";
import { getDatasourceIcon } from "@/utils/datasource";

const props = defineProps({
  modelValue: { type: [String, Number], default: null },
  options: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  placeholder: { type: String, default: "请选择数据源" },
});

const emit = defineEmits(["update:modelValue", "change"]);

// 当前选中数据源对应的类型图标，回显在输入框左侧（与同步任务弹窗一致）
const selectedIcon = computed(() => {
  const item = props.options.find((opt) => opt.id === props.modelValue);
  return item ? getDatasourceIcon(item.datasourceType) : "";
});

const testing = ref(false);
const testResult = ref(null);
// 缓存最近一次诊断接口的原始响应，查看详情时直接复用，避免重复请求
const lastDiagnosis = ref(null);
const openTestResultDialog = ref(false);
const testLoading = ref(false);
const confirmStepRef = ref(null);

// 测试连接弹窗展示用的数据源概要信息
const testForm = reactive({
  id: null,
  datasourceName: null,
  datasourceType: null,
  ip: null,
  port: null,
  username: null,
});

function handleUpdate(val) {
  emit("update:modelValue", val);
}

function handleChange(val) {
  testResult.value = null;
  lastDiagnosis.value = null;
  emit("change", val);
}

// 与数据连接列表页逻辑保持一致：先获取数据源详情填充概要信息，然后在后台执行诊断
async function handleTestConnection() {
  if (!props.modelValue || testing.value) return;
  testing.value = true;
  testResult.value = null;
  try {
    const res = await getDaDatasource(props.modelValue);
    const detail = res?.data || {};
    testForm.id = detail.id ?? props.modelValue;
    testForm.datasourceName = detail.datasourceName;
    testForm.datasourceType = detail.datasourceType;
    testForm.ip = detail.ip;
    testForm.port = detail.port;

    // 拆解 datasourceConfig，提取用户名用于展示
    if (detail.datasourceConfig) {
      try {
        const config = JSON.parse(detail.datasourceConfig);
        testForm.username =
          config.username ||
          config.accessId ||
          config.access_id ||
          config.accessKeyId ||
          detail.username;
      } catch (e) {
        console.error("解析 datasourceConfig 失败", e);
      }
    }

    // 后台直接调用诊断接口，不打开弹窗
    const diagRes = await diagnoseDatasource({ datasourceId: testForm.id });
    lastDiagnosis.value = diagRes;
    const actualData = diagRes.overallStatus
      ? diagRes
      : diagRes.data && diagRes.data.overallStatus
      ? diagRes.data
      : null;

    if (actualData) {
      const isFail = actualData.overallStatus === "FAIL";
      testResult.value = {
        ok: !isFail,
        message: isFail ? actualData.message || actualData.msg || "" : "",
      };
    } else {
      const success =
        diagRes.code === 200 ||
        diagRes.success === true ||
        diagRes.data === true;
      testResult.value = {
        ok: success,
        message: diagRes.msg || diagRes.message || "",
      };
    }
  } catch (error) {
    const errData =
      error.data || error.response?.data?.data || error.response?.data || error;
    testResult.value = {
      ok: false,
      message:
        errData?.message || errData?.msg || error.message || "测试连接失败",
    };
  } finally {
    testing.value = false;
  }
}

// 诊断结果变化时同步更新输入框下方的状态提示
function onDiagnosisChange(result) {
  if (!result || !result.overallStatus) return;
  testResult.value = {
    ok: result.overallStatus !== "FAIL",
    message: result.overallStatus === "FAIL" ? result.message || "" : "",
  };
}

// 打开测试连接弹窗：优先复用后台测试已获取的诊断结果，无缓存时才重新诊断
function handleViewDetail() {
  openTestResultDialog.value = true;
  nextTick(() => {
    if (lastDiagnosis.value) {
      confirmStepRef.value?.showCachedResult(lastDiagnosis.value);
    } else {
      confirmStepRef.value?.diagnose({ datasourceId: testForm.id });
    }
  });
}

function retryTestConnection() {
  if (!testForm.id) return;
  nextTick(() => {
    confirmStepRef.value?.diagnose({ datasourceId: testForm.id });
  });
}

defineExpose({
  clearTestResult: () => {
    testResult.value = null;
    lastDiagnosis.value = null;
  },
});
</script>
