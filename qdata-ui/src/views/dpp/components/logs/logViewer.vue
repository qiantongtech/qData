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
  <div class="log-viewer">
    <div
      class="log-viewer__toolbar"
      :class="{ 'log-viewer__toolbar--actions-left': actionsLeft }"
    >
      <el-input
        v-model="keyword"
        class="log-viewer__search"
        placeholder="搜索日志内容"
        clearable
        :disabled="!hasLogs"
        @keyup.enter="focusFirstMatch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <div class="log-viewer__actions qt-actions-sm">
        <el-button
          type="warning"
          :disabled="!hasLogs"
          @click="emit('download')"
        >
          <el-icon class="log-viewer__button-icon"><Download /></el-icon>
          下载日志
        </el-button>
        <el-button :loading="loading" @click="emit('refresh')">
          <el-icon class="log-viewer__button-icon"><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div
      ref="contentRef"
      class="log-viewer__content"
      v-loading="loading"
      @scroll="handleScroll"
    >
      <div
        v-for="line in visibleLines"
        :key="line.number"
        class="log-viewer__row"
        :class="`log-viewer__row--${line.levelClass}`"
      >
        <span class="log-viewer__number">{{ line.number }}</span>
        <span
          v-for="field in line.fields"
          :key="field.type"
          :class="`log-viewer__${field.type}`"
        >
          <template v-for="(part, i) in field.parts" :key="i">
            <span v-if="i % 2" class="log-viewer__highlight">{{ part }}</span>
            <template v-else>{{ part }}</template>
          </template>
        </span>
      </div>
      <div v-if="!loading && !visibleLines.length" class="log-viewer__empty">
        {{ emptyTip }}
      </div>
    </div>
  </div>
</template>

<script setup name="LogViewer">
/**
 * 日志查看区公共组件
 * 任务日志弹窗与实例详情页签共用: 日志解析 + 下载/刷新/搜索工具栏 + 分级着色日志列表。
 * 接口返回结构化 logList 时优先使用, 纯文本按行拆分并识别级别。
 */
import { computed, nextTick, ref } from "vue";
import { escapeRegExp } from "lodash-es";
import { Search, Download, Refresh } from "@element-plus/icons-vue";

const props = defineProps({
  // 日志接口返回的结构化日志列表
  logList: { type: Array, default: () => [] },
  // 日志接口返回的纯文本日志, logList 为空时按行解析
  log: { type: String, default: "" },
  // 无时间时的占位文案, 作业汇总日志需要展示 "-"
  timePlaceholder: { type: String, default: "" },
  loading: { type: Boolean, default: false },
  // 操作按钮靠左、搜索框靠右; 默认搜索框在左
  actionsLeft: { type: Boolean, default: false },
  // 无数据时的提示文案
  emptyText: { type: String, default: "暂无日志记录" },
});

const emit = defineEmits(["download", "refresh", "scroll"]);

const LEVEL_CLASS = {
  ERROR: "error",
  WARN: "warn",
  INFO: "info",
  DEBUG: "debug",
  SUCCESS: "success",
};

const BOTTOM_DISTANCE_THRESHOLD = 20;

const keyword = ref("");
const contentRef = ref(null);

const hasLogs = computed(() => props.logList.length > 0 || !!props.log);

/**
 * 纯文本日志按行拆分并识别级别
 * @param {String} text 原始日志文本
 * @returns {Array<Object>} [{ content, level }]
 */
function parseLogText(text) {
  if (!text) return [];
  return String(text)
    .split(/\r?\n/)
    .filter((line) => line.trim())
    .map((line) => ({
      content: line,
      level:
        (line.match(/\b(TRACE|DEBUG|INFO|WARN|ERROR)\b/) || [])[1] || "INFO",
    }));
}

// 行号取解析后的原始序号, 搜索过滤后仍能与下载的日志文件对上
const rows = computed(() => {
  const list = props.logList.length ? props.logList : parseLogText(props.log);
  return list.map((log, index) => ({
    number: index + 1,
    time: log.logTime || props.timePlaceholder,
    stage: log.stage,
    level: log.level,
    content: log.detailContent || log.content || "",
  }));
});

/**
 * 按关键词切分文本, 奇数位为命中片段, 供高亮渲染
 * @param {String} value 原文
 * @param {RegExp|null} pattern 带捕获组的关键词正则
 * @returns {Array<String>} 切分后的片段
 */
function splitParts(value, pattern) {
  const text = String(value ?? "");
  return pattern ? text.split(pattern) : [text];
}

const visibleLines = computed(() => {
  const text = keyword.value.trim();
  const pattern = text ? new RegExp(`(${escapeRegExp(text)})`, "gi") : null;
  const lower = text.toLowerCase();

  return rows.value
    .filter(
      (log) =>
        !text ||
        String(log.level || "").toLowerCase().includes(lower) ||
        String(log.time || "").toLowerCase().includes(lower) ||
        String(log.stage || "").toLowerCase().includes(lower) ||
        String(log.content || "").toLowerCase().includes(lower)
    )
    .map((log) => ({
      number: log.number,
      levelClass: LEVEL_CLASS[log.level] || "info",
      // 时间/阶段/级别/正文分别切分, 命中哪一段都能着色
      fields: [
        ["time", log.time ? `【${log.time}】` : ""],
        ["stage", log.stage],
        ["level", log.level],
        ["text", log.content],
      ]
        .filter(([type, value]) => type === "text" || value)
        .map(([type, value]) => ({ type, parts: splitParts(value, pattern) })),
    }));
});

const emptyTip = computed(() =>
  keyword.value.trim() ? "没有匹配的日志" : props.emptyText
);

/** 搜索回车后定位到第一条高亮日志 */
function focusFirstMatch() {
  nextTick(() => {
    const target = contentRef.value?.querySelector(".log-viewer__highlight");
    target?.scrollIntoView({ behavior: "smooth", block: "start" });
  });
}

/** 定位第一条错误日志, 跳过作业汇总里的“状态：失败”行 */
function locateFirstError() {
  nextTick(() => {
    const rows = contentRef.value?.querySelectorAll(".log-viewer__row--error");
    if (!rows?.length) return;
    const errorRows = Array.from(rows);
    const target =
      errorRows.find((el) => !el.textContent.includes("状态：失败")) ||
      errorRows[0];
    target.scrollIntoView({ behavior: "smooth", block: "center" });
  });
}

/** 滚动到日志底部 */
function scrollToBottom() {
  nextTick(() => {
    nextTick(() => {
      if (contentRef.value) {
        contentRef.value.scrollTop = contentRef.value.scrollHeight;
      }
    });
  });
}

/** 判断滚动条是否接近底部 */
function isNearBottom() {
  const el = contentRef.value;
  if (!el) return true;
  return (
    el.scrollHeight - el.scrollTop - el.clientHeight <=
    BOTTOM_DISTANCE_THRESHOLD
  );
}

/** 清空搜索关键词 */
function resetSearch() {
  keyword.value = "";
}

function handleScroll() {
  emit("scroll");
}

defineExpose({
  focusFirstMatch,
  locateFirstError,
  scrollToBottom,
  isNearBottom,
  resetSearch,
});
</script>

<style lang="scss" scoped>
.log-viewer {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 0;
  gap: var(--qt-space-3);
}

.log-viewer__toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;

  &--actions-left {
    flex-direction: row-reverse;
  }
}

.log-viewer__search {
  width: 300px;
}

.log-viewer__actions {
  display: flex;
  align-items: center;
  gap: var(--qt-space-3);

  :deep(.el-button + .el-button) {
    margin-left: 0;
  }
}

.log-viewer__button-icon {
  margin-right: var(--qt-space-1);
}

.log-viewer__content {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding: var(--qt-space-1) 0;
  border: 1px solid var(--qt-border-color);
  border-radius: var(--qt-radius-medium);
  background-color: #f9f9f9;
  font-family: "Consolas", "Monaco", "Courier New", monospace;
  font-size: 13px;
  scrollbar-width: thin;
  scrollbar-color: var(--qt-border-color) transparent;

  &::-webkit-scrollbar {
    width: 8px;
    height: 8px;
  }

  &::-webkit-scrollbar-thumb {
    background: var(--qt-border-color);
    border-radius: var(--qt-radius-medium);
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }
}

.log-viewer__row {
  display: flex;
  align-items: flex-start;
  margin-top: 2px;
  padding: 2px var(--qt-space-3);
  line-height: 1.6;
}

.log-viewer__number {
  flex-shrink: 0;
  width: 30px;
  margin-right: var(--qt-space-2);
  color: var(--qt-text-secondary);
  text-align: right;
}

.log-viewer__time {
  flex-shrink: 0;
  margin-right: var(--qt-space-2);
  color: var(--qt-text-primary);
}

.log-viewer__stage {
  flex-shrink: 0;
  margin-right: var(--qt-space-2);
  color: var(--qt-text-regular);
}

.log-viewer__level {
  flex-shrink: 0;
  margin-right: var(--qt-space-2);
  color: var(--qt-text-regular);
}

.log-viewer__text {
  flex: 1;
  color: var(--qt-text-primary);
  word-break: break-all;
  white-space: pre-wrap;
}

.log-viewer__empty {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 200px;
  color: var(--qt-text-secondary);
}

.log-viewer__row--error .log-viewer__level,
.log-viewer__row--error .log-viewer__text {
  color: var(--el-color-danger);
}

.log-viewer__row--warn .log-viewer__level,
.log-viewer__row--warn .log-viewer__text {
  color: var(--el-color-warning);
}

.log-viewer__row--success .log-viewer__level,
.log-viewer__row--success .log-viewer__text {
  color: var(--el-color-success);
}

.log-viewer__row--info .log-viewer__level,
.log-viewer__row--debug .log-viewer__level {
  color: var(--qt-primary);
}

.log-viewer__highlight {
  color: var(--el-color-danger);
  font-weight: var(--qt-font-weight-bold);
}
</style>
