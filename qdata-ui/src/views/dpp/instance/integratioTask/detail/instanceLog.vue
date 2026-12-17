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
  <div class="container console">
    <div class="log-toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索日志内容"
        class="search-input"
        @keyup.enter="handleSearch"
        clearable
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>
    <div class="log-content" ref="logContentRef" v-loading="loading">
      <div
        v-for="(log, index) in filteredLogs"
        :key="index"
        class="log-row"
        :class="getLogLevelClass(log.level)"
        :ref="
          (el) => {
            if (el) logRowRefs[index] = el;
          }
        "
      >
        <span class="log-line-number">{{ index + 1 }}</span>
        <span class="log-time-text" v-if="log.logTime"
          >【{{ log.logTime }}】</span
        >
        <span class="log-level-text">{{ log.level }}</span>
        <span class="log-content-text" v-html="log.highlightedContent"></span>
      </div>
      <div v-if="!loading && filteredLogs.length === 0" class="log-empty">
        暂无数据
      </div>
    </div>
  </div>
</template>
<script setup name="">
import { ref, computed, nextTick } from "vue";
import { Search } from "@element-plus/icons-vue";
const logContentRef = ref(null);
const logRowRefs = ref([]);
const searchKeyword = ref("");
const loading = ref(false);

const rawLogList = ref([]);
const currCode = ref({
  log: "",
});

const updateLog = (newLog) => {
  rawLogList.value = newLog || [];
};

const logs = computed(() => rawLogList.value);

const filteredLogs = computed(() => {
  if (!searchKeyword.value) {
    return logs.value.map((log) => ({
      ...log,
      highlightedContent: log.detailContent || log.content,
    }));
  }

  const keyword = searchKeyword.value;
  const lowerKeyword = keyword.toLowerCase();
  const highlightClass = "highlight";

  const regex = new RegExp(`(${keyword})`, "gi");

  return logs.value
    .filter((log) => {
      const textToSearch = log.detailContent || log.content || "";
      const levelText = log.level || "";
      return (
        levelText.toLowerCase().includes(lowerKeyword) ||
        textToSearch.toLowerCase().includes(lowerKeyword)
      );
    })
    .map((log) => {
      let content = log.detailContent || log.content || "";
      if (content.toLowerCase().includes(lowerKeyword)) {
        content = content.replace(
          regex,
          `<span class="${highlightClass}">$1</span>`
        );
      }
      return {
        ...log,
        highlightedContent: content,
      };
    });
});

const getLogLevelClass = (level) => {
  const levels = {
    ERROR: "error",
    WARN: "warn",
    INFO: "info",
    DEBUG: "debug",
  };
  return levels[level] || "info";
};

const handleSearch = () => {
  logRowRefs.value = [];
  nextTick(() => {
    if (logContentRef.value) {
      const firstHighlighted = logRowRefs.value.find(
        (el) => el && el.querySelector(".highlight")
      );
      if (firstHighlighted) {
        firstHighlighted.scrollIntoView({ behavior: "smooth", block: "start" });
      }
    }
  });
};
defineExpose({ updateLog });
</script>
<style lang="scss" scoped>
.console {
  display: flex;
  flex-direction: column;

  .container-content {
    flex: 1;
    overflow: hidden;

    .console-view {
      width: 100%;
      height: 100%;
      display: flex;

      .codeEdit {
        flex: 1;
        position: relative;

        .read-json-editor {
          width: 100%;
          height: 100%;

          :deep(.monaco-scrollable-element > .scrollbar > .slider) {
            background: var(--el-color-primary) !important;
          }
        }
      }
    }
  }

  .log-toolbar {
    display: flex;
    justify-content: flex-end;
    align-items: center;
    margin-bottom: var(--qt-space-3);
  }

  .search-input {
    width: 400px;
  }

  .log-content {
    flex: 1;
    overflow-y: auto;
    border: 1px solid #ebeef5;
    border-radius: var(--qt-radius-medium);
    padding: var(--qt-space-1) 0;
    font-family: "Consolas", "Monaco", "Courier New", monospace;
    font-size: 13px;
    background-color: #f9f9f9;
  }

  .log-row {
    display: flex;
    align-items: flex-start;
    padding: 2px var(--qt-space-3);
    line-height: 1.6;
    margin-top: 2px;
  }

  .log-line-number {
    width: 30px;
    text-align: right;
    color: var(--qt-text-secondary);
    margin-right: var(--qt-space-2);
    flex-shrink: 0;
  }

  .log-time-text {
    color: var(--qt-text-secondary);
    margin-right: var(--qt-space-2);
    flex-shrink: 0;
  }

  .log-level-text {
    text-align: left;
    color: var(--qt-text-regular);
    margin-right: var(--qt-space-2);
    flex-shrink: 0;
  }

  .log-content-text {
    color: #303133;
    flex: 1;
    word-break: break-all;
    white-space: pre-wrap;
  }

  .log-empty {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 200px;
    color: #c0c4cc;
  }

  .log-row.error .log-level-text,
  .log-row.error .log-content-text {
    color: var(--el-color-danger);
  }

  .log-row.warn .log-level-text,
  .log-row.warn .log-content-text {
    color: var(--el-color-warning);
  }

  .log-row.info .log-level-text,
  .log-row.info .log-content-text {
    color: var(--el-color-info);
  }

  .log-row.debug .log-level-text,
  .log-row.debug .log-content-text {
    color: var(--el-color-info);
  }

  .highlight {
    color: var(--el-color-danger); /* Highlight text in red */
    font-weight: var(--qt-font-weight-bold);
  }
}
</style>
