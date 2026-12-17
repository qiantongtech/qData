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
  <section class="response-panel">
    <header v-if="state !== 'RESPONDED'" class="response-header">
      <div class="response-title">
        <span class="response-title-mark"></span>
        <span class="response-title-text">返回响应</span>
      </div>
      <div class="response-header-actions">
        <div v-if="state !== 'IDLE' && response" class="response-summary">
          <span class="response-summary-item">
            <span class="response-summary-label">状态：</span>
            <el-tag :type="stateStatusTagType" effect="light" size="small" class="response-status-tag">
              {{ stateStatusText }}
            </el-tag>
          </span>
          <span class="response-summary-item">
            <span class="response-summary-label">耗时：</span>
            <span>{{ formatDuration(response.durationMs) }}</span>
          </span>
          <span class="response-summary-item">
            <span class="response-summary-label">大小：</span>
            <span>{{ formatSize(response.responseSize) }}</span>
          </span>
        </div>
        <el-tooltip content="收起响应区域" placement="top">
          <el-button class="response-collapse-button" text aria-label="收起响应区域" @click="$emit('collapse')">
            <el-icon><Minus /></el-icon>
          </el-button>
        </el-tooltip>
      </div>
    </header>

    <div v-if="state === 'IDLE'" class="response-placeholder response-empty">
      <img :src="responseEmptyImage" alt="" class="response-empty-image" />
      <strong>暂无响应结果</strong>
      <span>点击“发送”按钮获取返回结果</span>
    </div>

    <div v-else-if="state === 'TIMEOUT' || state === 'REQUEST_ERROR' || state === 'CANCELLED'" class="error-state">
      <img :src="responseEmptyImage" alt="" class="error-state-image" />
      <div class="error-state-copy">
        <h3>{{ stateTitle }}</h3>
        <p class="error-summary">{{ response?.errorSummary || fallbackMessage }}</p>
        <p v-if="response?.errorDetail" class="error-detail">{{ response.errorDetail }}</p>
      </div>
      <el-button class="api-test-send-button" type="primary" @click="$emit('retry')">重新发送</el-button>
    </div>

    <div v-else-if="state === 'RESPONDED'" class="response-result">
      <header class="response-result-header">
        <div class="response-tab-list" role="tablist" aria-label="响应内容">
          <button
            type="button"
            class="response-tab-button"
            :class="{ active: activeTab === 'body' }"
            @click="activeTab = 'body'"
          >
            Body
          </button>
          <button
            type="button"
            class="response-tab-button"
            :class="{ active: activeTab === 'cookies' }"
            @click="activeTab = 'cookies'"
          >
            Cookie<span v-if="cookieRows.length" class="response-tab-count">{{ cookieRows.length }}</span>
          </button>
          <button
            type="button"
            class="response-tab-button"
            :class="{ active: activeTab === 'headers' }"
            @click="activeTab = 'headers'"
          >
            Header<span v-if="headerRows.length" class="response-tab-count">{{ headerRows.length }}</span>
          </button>
          <button
            type="button"
            class="response-tab-button"
            :class="{ active: activeTab === 'actual' }"
            @click="activeTab = 'actual'"
          >
            实际请求
          </button>
        </div>

        <div class="response-result-actions">
          <div class="response-summary">
            <span class="response-summary-item">
              <span class="response-summary-label">状态：</span>
              <el-tag :type="httpStatusTagType" effect="light" size="small" class="response-status-tag">
                {{ response.httpStatus || "-" }}
              </el-tag>
            </span>
            <span class="response-summary-item">
              <span class="response-summary-label">耗时：</span>
              <span>{{ formatDuration(response.durationMs) }}</span>
            </span>
            <span class="response-summary-item">
              <span class="response-summary-label">大小：</span>
              <span>{{ formatSize(response.responseSize) }}</span>
            </span>
          </div>
          <el-tooltip content="收起响应区域" placement="top">
            <el-button class="response-collapse-button" text aria-label="收起响应区域" @click="$emit('collapse')">
              <el-icon><Minus /></el-icon>
            </el-button>
          </el-tooltip>
        </div>
      </header>

      <div class="response-content">
        <div v-if="activeTab === 'body'" class="response-body-pane">
          <div class="body-toolbar">
            <div class="body-toolbar-left">
              <div class="body-view-switch">
                <button type="button" :class="{ active: bodyView === 'pretty' }" @click="bodyView = 'pretty'">Pretty</button>
                <button type="button" :class="{ active: bodyView === 'raw' }" @click="bodyView = 'raw'">Raw</button>
              </div>
              <el-select
                v-model="selectedResponseFormat"
                class="body-option-select body-format-select"
                size="small"
                popper-class="response-format-popper"
              >
                <el-option v-for="option in responseFormatOptions" :key="option" :label="option" :value="option" />
              </el-select>
              <el-select
                v-model="selectedResponseCharset"
                class="body-option-select body-charset-select"
                size="small"
                popper-class="response-charset-popper"
              >
                <el-option v-for="option in responseCharsetOptions" :key="option" :label="option" :value="option" />
              </el-select>
            </div>
            <el-button link icon="copyDocument" type="primary" @click="copyText(displayedBody, $event)">复制</el-button>
          </div>
          <el-alert
            v-if="response.truncated"
            title="响应内容超过 5 MB，当前仅展示前 5 MB"
            type="warning"
            :closable="false"
            show-icon
          />
          <el-empty v-if="response.binary" description="二进制响应不支持在线预览" :image-size="72" />
          <div v-else-if="displayedBody" class="response-code-editor">
            <ResponseCodeEditor
              :model-value="displayedBody"
              :language="responseEditorLanguage"
              line-numbers="on"
              auto-wrap="off"
              read-only
              :config="responseEditorConfig"
            />
          </div>
          <el-empty v-else description="目标接口返回空响应体" :image-size="72" />
        </div>

        <div v-else-if="activeTab === 'headers'" class="response-data-pane">
          <el-table :data="headerRows" border size="small" height="100%">
            <el-table-column prop="key" label="响应头" min-width="180" />
            <el-table-column prop="value" label="值" min-width="360" show-overflow-tooltip />
            <template #empty>
              <div class="response-table-empty">
                <img :src="responseEmptyImage" alt="" />
                <span>暂无数据</span>
              </div>
            </template>
          </el-table>
        </div>

        <div v-else-if="activeTab === 'cookies'" class="response-data-pane">
          <el-table v-if="cookieRows.length" :data="cookieRows" border size="small" height="100%">
            <el-table-column prop="value" label="Set-Cookie" min-width="520" show-overflow-tooltip />
          </el-table>
          <div v-if="!cookieRows.length" class="cookie-empty-state">
            <img :src="responseEmptyImage" alt="" />
            <span>响应未设置 Cookie</span>
          </div>
        </div>

        <div v-else class="response-data-pane actual-request-pane">
          <dl class="actual-request">
            <dt>请求方法</dt><dd>{{ response.actualRequest?.method || "-" }}</dd>
            <dt>请求地址</dt><dd>{{ response.actualRequest?.url || "-" }}</dd>
          </dl>
          <el-table :data="actualHeaderRows" border size="small" max-height="220">
            <el-table-column prop="key" label="请求头" min-width="180" />
            <el-table-column prop="value" label="值（敏感值已脱敏）" min-width="360" show-overflow-tooltip />
            <template #empty>
              <div class="response-table-empty">
                <img :src="responseEmptyImage" alt="" />
                <span>暂无数据</span>
              </div>
            </template>
          </el-table>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { writeClipboardText } from "@/directive/common/copyText.js";
import { computed, defineAsyncComponent, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { Minus } from "@element-plus/icons-vue";
import responseEmptyImage from "@/assets/common/images/empty-state/empty-nodata.png";

const ResponseCodeEditor = defineAsyncComponent(() => import("@/components/QtSqlEditor/editorShow/index.vue"));
const responseEditorConfig = {
  fontSize: 12,
  lineHeight: 21,
  folding: true,
  renderLineHighlight: "line",
  padding: { top: 6, bottom: 6 },
};

const props = defineProps({
  state: { type: String, default: "IDLE" },
  response: { type: Object, default: null },
});

defineEmits(["retry", "collapse"]);
const activeTab = ref("body");
const bodyView = ref("pretty");
const selectedResponseFormat = ref("JSON");
const selectedResponseCharset = ref("utf8");
const responseFormatOptions = ["JSON", "XML", "HTML", "Text", "Auto"];
const responseCharsetOptions = ["utf8", "ISO-8859-1", "ISO-8859-16", "GB2312", "GBK", "ascii", "binary", "base64"];

const response = computed(() => props.response || {});
const httpStatusTagType = computed(() => {
  const status = Number(response.value.httpStatus || 0);
  if (status === 0) return "info";
  if (status >= 400) return "danger";
  if (status >= 300) return "warning";
  if (status < 200) return "info";
  return "success";
});
const stateStatusText = computed(() => ({
  TIMEOUT: "请求超时",
  REQUEST_ERROR: "请求错误",
  CANCELLED: "已取消",
}[props.state] || props.state));
const stateStatusTagType = computed(() => props.state === "CANCELLED" ? "info" : "danger");
const stateTitle = computed(() => ({ TIMEOUT: "请求超时", REQUEST_ERROR: "未能连接目标服务", CANCELLED: "请求已取消" }[props.state] || "请求未完成"));
const fallbackMessage = computed(() => ({
  TIMEOUT: "在设定时间内未收到目标服务响应。",
  REQUEST_ERROR: "请求尚未获得 HTTP 响应，请检查网络、域名或证书。",
  CANCELLED: "本次请求已由用户主动取消。",
}[props.state]));

const responseBodyType = computed(() => {
  const contentType = String(response.value.contentType || "").toLowerCase();
  if (contentType.includes("json")) return "JSON";
  if (contentType.includes("xml")) return "XML";
  if (contentType.includes("html")) return "HTML";
  if (contentType.includes("text")) return "Text";
  return "Raw";
});
const responseCharset = computed(() => {
  const match = String(response.value.contentType || "").match(/charset\s*=\s*([^;]+)/i);
  return match?.[1]?.trim().toLowerCase() || "utf8";
});
watch(
  () => props.response,
  () => {
    selectedResponseFormat.value = responseBodyType.value;
    selectedResponseCharset.value = responseCharset.value;
  },
  { immediate: true },
);

const formattedBody = computed(() => {
  const body = response.value.body || "";
  if (!body) return "";
  const shouldFormatJson = selectedResponseFormat.value === "JSON"
    || (selectedResponseFormat.value === "Auto" && responseBodyType.value === "JSON");
  if (!shouldFormatJson) return body;
  try {
    return JSON.stringify(JSON.parse(body), null, 2);
  } catch (_) {
    return body;
  }
});
const displayedBody = computed(() => (bodyView.value === "pretty" ? formattedBody.value : response.value.body || ""));
const responseEditorLanguage = computed(() => {
  const format = selectedResponseFormat.value === "Auto" ? responseBodyType.value : selectedResponseFormat.value;
  if (format === "JSON") return "json";
  if (format === "XML") return "xml";
  if (format === "HTML") return "html";
  return "plaintext";
});
const flattenHeaders = (headers) => Object.entries(headers || {}).map(([key, values]) => ({
  key,
  value: Array.isArray(values) ? values.join("\n") : String(values ?? ""),
}));
const headerRows = computed(() => flattenHeaders(response.value.headers));
const actualHeaderRows = computed(() => flattenHeaders(response.value.actualRequest?.headers));
const cookieRows = computed(() => (response.value.cookies || []).map((value) => ({ value })));

const formatDuration = (durationMs) => {
  const milliseconds = Number(durationMs || 0);
  if (milliseconds < 1000) return `${milliseconds} ms`;
  return `${Number((milliseconds / 1000).toFixed(2))} s`;
};

const formatSize = (size) => {
  const bytes = Number(size || 0);
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / 1024 / 1024).toFixed(2)} MB`;
};

const copyText = async (text, event) => {
  try {
    await writeClipboardText(text || "", event.currentTarget.parentElement);
    ElMessage.success("已复制到剪贴板");
  } catch (_) {
    ElMessage.warning("复制失败，请手工选择内容复制");
  }
};
</script>

<style scoped lang="scss">
.response-panel { height: 100%; display: flex; flex-direction: column; min-height: 0; }
.response-title-text { color: #263347; font-size: var(--qt-font-size-base); font-weight: 650; line-height: 20px; }
.response-title-mark { width: var(--qt-title-marker-width); height: var(--qt-title-marker-height); flex: 0 0 var(--qt-title-marker-width); border-radius: var(--qt-title-marker-radius); background: var(--qt-title-marker-color); }
.response-header { height: 42px; flex: none; display: flex; align-items: center; justify-content: space-between; box-sizing: border-box; padding: 0 18px; border-bottom: 1px solid #e8edf3; background: #f9f9f9; }
.response-title { display: flex; align-items: center; gap: var(--qt-title-marker-gap); }
.response-header-actions, .response-result-actions { min-width: 0; height: 100%; display: flex; align-items: center; gap: var(--qt-space-2); }
.response-collapse-button { width: 28px; height: 28px; flex: none; display: inline-flex; align-items: center; justify-content: center; margin: 0; padding: 0; border-radius: var(--qt-radius-small); color: var(--el-color-primary); font-size: 16px; line-height: 1; }
.response-collapse-button :deep(.el-icon) { display: inline-flex; align-items: center; justify-content: center; }
.response-collapse-button:hover { color: var(--el-color-primary); background: transparent; }
.response-placeholder { flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 9px; color: #8c98a8; }
.response-placeholder strong { color: #465469; font-size: 15px; }
.response-empty { min-height: 0; overflow: hidden; gap: var(--qt-space-2); }
.response-empty-image { width: 180px; height: 110px; flex: none; object-fit: contain; }
.response-empty strong { color: #8090a8; font-size: 16px; line-height: 22px; }
.response-empty span { color: #8090a8; font-size: 13px; line-height: 20px; }
.error-state { min-height: 0; flex: 1; display: flex; flex-direction: column; justify-content: center; align-items: center; box-sizing: border-box; padding: var(--qt-space-5) 24px; text-align: center; }
.error-state-image { width: 180px; height: 110px; flex: none; object-fit: contain; }
.error-state-copy { display: flex; flex-direction: column; align-items: center; max-width: 680px; margin: 2px 0 10px; font-family: "PingFang SC", "Microsoft YaHei", sans-serif; }
.error-state h3 { margin: 0 0 6px; color: var(--qt-primary); font-size: 16px; font-weight: var(--qt-font-weight-regular); line-height: 22px; }
.error-state p { margin: 0; font-weight: var(--qt-font-weight-regular); line-height: 20px; }
.error-summary { color: #7f8ba5; font-size: 12px; }
.error-detail { max-width: 680px; margin-top: 2px !important; color: #a4adbf; font-size: 12px; word-break: break-all; }
.api-test-send-button { height: 28px; margin: 0; padding: 0 10px; border-radius: var(--qt-radius-small); font-size: 12px; }
.response-result { min-height: 0; flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.response-result-header { height: 42px; flex: none; display: flex; align-items: center; justify-content: space-between; box-sizing: border-box; padding: 0 18px; border-bottom: 1px solid #e8edf3; background: #f9f9f9; }
.response-tab-list { height: 100%; display: flex; align-items: stretch; gap: var(--qt-space-1); }
.response-tab-button { position: relative; display: inline-flex; align-items: center; gap: 5px; padding: 0 10px; border: 0; color: var(--qt-text-primary); background: transparent; font: inherit; font-size: var(--qt-font-size-base); cursor: pointer; }
.response-tab-button:hover, .response-tab-button.active { color: var(--qt-text-primary); }
.response-tab-button.active::after { position: absolute; right: 8px; bottom: 0; left: 8px; height: 2px; content: ""; background: var(--el-color-primary); }
.response-tab-count { color: var(--qt-primary); font-size: var(--qt-font-size-base); }
.response-summary { min-width: 0; height: 100%; display: flex; align-items: center; justify-content: flex-end; gap: 7px; color: #7b8798; font-size: var(--qt-font-size-base); line-height: 20px; white-space: nowrap; }
.response-summary-item { height: 20px; display: inline-flex; align-items: center; line-height: 20px; }
.response-summary-item :deep(.el-tag) { height: 20px; display: inline-flex; align-items: center; font-size: var(--qt-font-size-base); line-height: 18px; vertical-align: middle; }
.response-summary-item :deep(.el-tag__content) { display: inline-flex; align-items: center; line-height: 18px; }
.response-summary-item :deep(.response-status-tag) { border: 0; border-radius: var(--qt-radius-small); }
.response-summary-label { color: #7b8798; }
.response-content { min-height: 0; flex: 1; margin: 0 18px; overflow: hidden; }
.response-body-pane { height: 100%; min-height: 0; display: flex; flex-direction: column; }
.body-toolbar { height: 34px; flex: none; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #edf0f4; }
.body-toolbar-left { display: flex; align-items: center; gap: 7px; color: var(--qt-text-primary); font-size: 12px; }
.body-view-switch { display: flex; align-items: center; padding: 2px; border: 1px solid #e2e7ee; border-radius: var(--qt-radius-small); background: #f7f8fa; }
.body-view-switch button { height: 20px; padding: 0 7px; border: 0; border-radius: var(--qt-radius-small); color: var(--qt-text-primary); background: transparent; font: inherit; font-size: 12px; cursor: pointer; }
.body-view-switch button.active { color: var(--qt-text-inverse); background: var(--el-color-primary); box-shadow: none; }
.body-option-select { flex: none; color: var(--qt-text-primary); font-size: 12px; }
.body-format-select { width: 66px; }
.body-charset-select { width: 78px; }
.body-option-select :deep(.el-select__wrapper) { min-height: 24px; padding: 0 7px; border-radius: 12px; box-shadow: none; }
.body-option-select :deep(.el-select__selected-item) { color: var(--qt-text-primary); font-size: 12px; }
.body-format-select :deep(.el-select__wrapper),
.body-charset-select :deep(.el-select__wrapper) { color: #667489; background: transparent; }
.body-format-select :deep(.el-select__selected-item) { color: var(--qt-text-primary); }
.body-format-select :deep(.el-select__caret) { color: #667489; }
.response-code-editor { min-height: 0; flex: 1; overflow: hidden; background: var(--qt-surface-background); }
.response-code-editor :deep(.read-json-editor) { background: var(--qt-surface-background); }
.response-data-pane { height: 100%; min-height: 0; box-sizing: border-box; padding-top: var(--qt-space-2); overflow: auto; }
.response-data-pane :deep(.el-table th.el-table__cell) { color: var(--qt-element-fixed-qt-table-header-text); font-size: var(--qt-font-size-base); }
.response-data-pane :deep(.el-table td.el-table__cell) { color: var(--qt-element-fixed-table-text); font-size: var(--qt-font-size-base); }
.response-table-empty { min-height: 122px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: var(--qt-space-2); color: #8090a8; font-size: 13px; line-height: 20px; }
.response-table-empty img { width: 120px; height: 74px; flex: none; object-fit: contain; }
.cookie-empty-state { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: var(--qt-space-2); color: #8090a8; font-size: 13px; line-height: 20px; }
.cookie-empty-state img { width: 180px; height: 110px; flex: none; object-fit: contain; }
.actual-request-pane { padding-bottom: var(--qt-space-3); }
.actual-request { display: grid; grid-template-columns: 90px minmax(0, 1fr); align-items: baseline; gap: var(--qt-space-2) var(--qt-space-3); margin: var(--qt-space-1) 0 14px; font-size: var(--qt-font-size-base); line-height: 20px; }
.actual-request dt { color: #8290a2; font-size: var(--qt-font-size-base); line-height: 20px; }
.actual-request dd { margin: 0; color: var(--qt-text-primary); font-size: var(--qt-font-size-base); line-height: 20px; word-break: break-all; }
:global(.response-format-popper) { min-width: 92px !important; }
:global(.response-charset-popper) { min-width: 126px !important; }
:global(.response-format-popper .el-select-dropdown__item),
:global(.response-charset-popper .el-select-dropdown__item) { height: 28px; padding: 0 10px; color: var(--qt-text-primary); font-size: 12px; line-height: 28px; }
</style>
