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
  <div class="query-result-panel">
    <div class="panel-header">
      <div class="panel-tabs">
        <div
          v-for="item in results"
          :key="item.key"
          class="panel-tab"
          :class="{ active: activeKey === item.key }"
          :title="item.sqlSummary"
          @click="emit('update:activeKey', item.key)"
        >
          <el-icon v-if="item.status === 'running'" class="is-loading status-icon"><Loading /></el-icon>
          <el-icon v-else-if="item.status === 'error'" class="status-icon is-error"><CircleCloseFilled /></el-icon>
          <el-icon v-else class="status-icon is-success"><CircleCheckFilled /></el-icon>
          <span>结果{{ item.index }}</span>
          <span v-if="item.status === 'success'" class="tab-count">{{ item.total }}</span>
          <button class="tab-close" type="button" title="关闭" @click.stop="emit('closeResult', item.key)">×</button>
        </div>
        <div
          class="panel-tab"
          :class="{ active: activeKey === LOG_KEY }"
          @click="emit('update:activeKey', LOG_KEY)"
        >
          <img :src="consoleIcon" alt="" />
          <span>运行日志</span>
          <span v-if="logs.length" class="tab-count">{{ logs.length }}</span>
        </div>
      </div>
      <button class="panel-collapse" type="button" :title="collapsed ? '展开' : '收起'" @click="emit('toggleCollapse')">
        <el-icon><ArrowUp v-if="collapsed" /><ArrowDown v-else /></el-icon>
      </button>
    </div>

    <div v-show="!collapsed" class="panel-body">
      <!-- 运行日志 -->
      <div v-if="activeKey === LOG_KEY" class="log-view">
        <div class="result-bar">
          <el-button plain icon="Delete" :disabled="!logs.length" @click="emit('clearLogs')">清空日志</el-button>
        </div>
        <el-table :data="logs" border stripe height="100%" class="result-table">
          <el-table-column label="序号" type="index" width="60" align="center" />
          <el-table-column label="执行时间" prop="executedAt" width="170" align="center" />
          <el-table-column label="数据源" prop="datasourceName" width="160" show-overflow-tooltip />
          <el-table-column label="SQL 摘要" prop="sqlSummary" min-width="260" show-overflow-tooltip />
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small">
                {{ row.status === "success" ? "成功" : "失败" }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="耗时" width="100" align="center">
            <template #default="{ row }">{{ formatElapsed(row.elapsed) }}</template>
          </el-table-column>
          <el-table-column label="返回行数" width="100" align="center">
            <template #default="{ row }">{{ row.status === "success" ? row.total : "-" }}</template>
          </el-table-column>
          <el-table-column label="日志信息" prop="message" min-width="200" show-overflow-tooltip />
          <template #empty>
            <div class="emptyBg console-empty-state">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无日志</p>
            </div>
          </template>
        </el-table>
      </div>

      <!-- 查询结果 -->
      <template v-else-if="current">
        <div v-if="current.status === 'error'" class="error-view">
          <div class="error-title">
            <el-icon><CircleCloseFilled /></el-icon>
            执行失败
          </div>
          <pre class="error-sql">{{ current.sql }}</pre>
          <div class="error-msg">{{ current.errorMsg || "查询失败" }}</div>
        </div>

        <div v-else class="result-view">
          <div class="result-bar">
            <el-button
              type="warning"
              plain
              icon="Download"
              :disabled="!(current.total > 0)"
              @click="handleExport"
            >导出</el-button>
            <el-button plain icon="DocumentCopy" :disabled="!visibleRows.length" @click="copyRows">复制结果</el-button>
            <el-popover placement="bottom-start" trigger="click" :width="220">
              <template #reference>
                <el-button plain icon="Operation" :disabled="!current.columns.length">列设置</el-button>
              </template>
              <div class="column-setting">
                <el-checkbox
                  :model-value="current.hiddenColumns.length === 0"
                  :indeterminate="current.hiddenColumns.length > 0 && current.hiddenColumns.length < current.columns.length"
                  @change="toggleAllColumns"
                >全部</el-checkbox>
                <el-checkbox-group v-model="shownColumns" class="column-setting-list">
                  <el-checkbox v-for="col in current.columns" :key="col" :value="col" :label="col" />
                </el-checkbox-group>
              </div>
            </el-popover>
            <el-button plain icon="Refresh" :loading="current.status === 'running'" @click="emit('refresh', current)">刷新</el-button>
            <div class="spacer"></div>
            <el-input
              v-model="current.keyword"
              clearable
              prefix-icon="Search"
              placeholder="在当前页结果中搜索"
              class="result-search"
            />
            <el-radio-group v-model="current.view">
              <el-radio-button value="table">表格视图</el-radio-button>
              <el-radio-button value="detail">记录详情</el-radio-button>
              <el-radio-button value="fields">字段信息</el-radio-button>
            </el-radio-group>
          </div>

          <!-- 表格视图 -->
          <div v-show="current.view === 'table'" class="table-view">
            <el-table
              :data="visibleRows"
              border
              stripe
              height="100%"
              highlight-current-row
              class="result-table"
              v-loading="current.status === 'running'"
              @row-click="handleRowClick"
              @row-dblclick="openDetail"
            >
              <el-table-column v-if="visibleRows.length" label="序号" width="70" align="center" fixed>
                <template #default="{ row }">{{ rowNumber(row) }}</template>
              </el-table-column>
              <el-table-column
                v-for="col in displayColumns"
                :key="col"
                :prop="col"
                :label="col"
                min-width="160"
                :show-overflow-tooltip="{ effect: 'light' }"
              >
                <template #default="{ row }">{{ formatCell(row[col], col) }}</template>
              </el-table-column>
              <template #empty>
                <div class="emptyBg console-empty-state">
                  <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                  <p>{{ current.keyword ? "当前页没有匹配的记录" : "暂无记录" }}</p>
                </div>
              </template>
            </el-table>
          </div>

          <!-- 记录详情 -->
          <div v-show="current.view === 'detail'" class="detail-view">
            <template v-if="currentRow">
              <div class="detail-head">
                <span class="detail-position">
                  第 {{ rowNumber(currentRow) }} 条 / 共 {{ current.total }} 条
                </span>
                <div>
                  <el-button :disabled="!canPrev" @click="moveRecord(-1)">上一条</el-button>
                  <el-button :disabled="!canNext" @click="moveRecord(1)">下一条</el-button>
                  <el-button icon="DocumentCopy" @click="copyRecord">复制记录(JSON)</el-button>
                </div>
              </div>
              <el-descriptions :column="2" border class="detail-desc">
                <el-descriptions-item v-for="col in displayColumns" :key="col" :label="col">
                  <span class="detail-value">{{ formatCell(currentRow[col], col) }}</span>
                </el-descriptions-item>
              </el-descriptions>
            </template>
            <div v-else class="emptyBg console-empty-state">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无记录</p>
            </div>
          </div>

          <!-- 字段信息 -->
          <div v-show="current.view === 'fields'" class="table-view">
            <el-table
              :data="current.fields || []"
              border
              stripe
              height="100%"
              class="result-table"
              v-loading="current.fieldsLoading"
            >
              <el-table-column label="序号" type="index" width="60" align="center" />
              <el-table-column label="字段名" prop="columnName" min-width="160" show-overflow-tooltip />
              <el-table-column label="类型" min-width="140" show-overflow-tooltip>
                <template #default="{ row }">{{ formatColumnType(row) }}</template>
              </el-table-column>
              <el-table-column label="是否可为空" width="110" align="center">
                <template #default="{ row }">{{ formatFlag(row.nullableFlag) }}</template>
              </el-table-column>
              <el-table-column label="是否主键" width="100" align="center">
                <template #default="{ row }">{{ formatFlag(row.pkFlag) }}</template>
              </el-table-column>
              <el-table-column label="注释" prop="columnComment" min-width="180" show-overflow-tooltip>
                <template #default="{ row }">{{ row.columnComment || "-" }}</template>
              </el-table-column>
              <template #empty>
                <div class="emptyBg console-empty-state">
                  <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                  <p>{{ current.fieldsError || "暂无字段信息" }}</p>
                </div>
              </template>
            </el-table>
          </div>

          <div v-show="current.total > 0 && current.view !== 'fields'" class="result-foot">
            <pagination
              :total="current.total"
              v-model:page="current.pageNum"
              v-model:limit="current.pageSize"
              :page-sizes="[20, 50, 100, 200]"
              :auto-scroll="false"
              @pagination="emit('pageChange', current)"
            />
          </div>
        </div>
      </template>

      <div v-else class="emptyBg console-empty-state panel-empty">
        <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
        <p>编写 SQL 后点击「运行」或按 Ctrl+Enter 查看结果</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, watch, getCurrentInstance } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  ArrowDown,
  ArrowUp,
  CircleCheckFilled,
  CircleCloseFilled,
  Loading,
} from "@element-plus/icons-vue";
import useClipboard from "vue-clipboard3";
import { encrypt } from "@/utils/aesEncrypt";
import { sqlParse } from "@/api/da/dataSource/dataSource";
import { formatTDengineCellValue, isTDengineType } from "@/utils/tdengineFormat";
import consoleIcon from "@/assets/modules/dpp/icons/developTask/toolbar-console.svg";

const LOG_KEY = "__logs__";
const EXPORT_PAGE_SIZE = 5000;

const props = defineProps({
  results: { type: Array, default: () => [] },
  logs: { type: Array, default: () => [] },
  activeKey: { type: String, default: "" },
  collapsed: { type: Boolean, default: false },
});
const emit = defineEmits([
  "update:activeKey",
  "pageChange",
  "refresh",
  "closeResult",
  "clearLogs",
  "toggleCollapse",
]);

const { proxy } = getCurrentInstance();
const { toClipboard } = useClipboard();

const current = computed(() => props.results.find((item) => item.key === props.activeKey) || null);

const displayColumns = computed(() => {
  if (!current.value) return [];
  return current.value.columns.filter((col) => !current.value.hiddenColumns.includes(col));
});

const shownColumns = computed({
  get: () => displayColumns.value,
  set: (val) => {
    current.value.hiddenColumns = current.value.columns.filter((col) => !val.includes(col));
  },
});

function toggleAllColumns(checked) {
  current.value.hiddenColumns = checked ? [] : [...current.value.columns];
}

// 仅在当前页内搜索，不重新请求
const visibleRows = computed(() => {
  if (!current.value) return [];
  const keyword = (current.value.keyword || "").trim().toLowerCase();
  if (!keyword) return current.value.rows;
  return current.value.rows.filter((row) =>
    current.value.columns.some((col) => String(row[col] ?? "").toLowerCase().includes(keyword))
  );
});

const currentRow = computed(() => {
  if (!current.value) return null;
  return visibleRows.value[current.value.selectedIndex] || visibleRows.value[0] || null;
});
const canPrev = computed(
  () => current.value && (current.value.selectedIndex > 0 || (!current.value.keyword && current.value.pageNum > 1))
);
const canNext = computed(() => {
  if (!current.value) return false;
  if (current.value.selectedIndex < visibleRows.value.length - 1) return true;
  return !current.value.keyword && current.value.pageNum * current.value.pageSize < current.value.total;
});

watch(
  () => current.value?.keyword,
  () => {
    if (current.value) current.value.selectedIndex = 0;
  }
);

// 切到字段信息时按需解析一次
watch(
  () => [current.value?.key, current.value?.view],
  () => {
    const item = current.value;
    if (!item || item.view !== "fields" || item.fields || item.fieldsLoading) return;
    loadFields(item);
  }
);

async function loadFields(item) {
  item.fieldsLoading = true;
  item.fieldsError = "";
  try {
    const res = await sqlParse({ sourceId: item.datasourceId, sql: item.sql });
    item.fields = res.data || [];
  } catch {
    item.fields = [];
    item.fieldsError = "字段信息解析失败";
  } finally {
    item.fieldsLoading = false;
  }
}

function rowNumber(row) {
  const item = current.value;
  return (item.pageNum - 1) * item.pageSize + item.rows.indexOf(row) + 1;
}

function handleRowClick(row) {
  current.value.selectedIndex = visibleRows.value.indexOf(row);
}

function openDetail(row) {
  handleRowClick(row);
  current.value.view = "detail";
}

function moveRecord(step) {
  const item = current.value;
  const nextIndex = item.selectedIndex + step;
  if (nextIndex >= 0 && nextIndex < visibleRows.value.length) {
    item.selectedIndex = nextIndex;
    return;
  }
  // 跨页翻动：请求相邻页后定位到首/末条
  item.pageNum += step;
  item.selectedIndex = step > 0 ? 0 : item.pageSize - 1;
  emit("pageChange", item);
}

function formatCell(value, column) {
  if (isTDengineType(current.value?.datasourceType)) {
    return formatTDengineCellValue(value, column);
  }
  if (value === null || value === undefined) return "NULL";
  if (typeof value === "object") return JSON.stringify(value);
  return value;
}

function formatColumnType(row) {
  if (!row.columnType) return "-";
  if (row.columnLength && row.columnScale) return `${row.columnType}(${row.columnLength},${row.columnScale})`;
  if (row.columnLength) return `${row.columnType}(${row.columnLength})`;
  return row.columnType;
}

function formatFlag(flag) {
  if (flag === undefined || flag === null || flag === "") return "-";
  return String(flag) === "1" || flag === true ? "是" : "否";
}

function formatElapsed(ms) {
  if (ms === undefined || ms === null) return "-";
  return ms >= 1000 ? `${(ms / 1000).toFixed(2)} s` : `${ms} ms`;
}

async function copy(text, tip) {
  try {
    await toClipboard(text);
    ElMessage.success(tip);
  } catch {
    ElMessage.warning("复制失败，浏览器未允许访问剪贴板");
  }
}

function copyRows() {
  const cols = displayColumns.value;
  const lines = [cols.join("\t")].concat(
    visibleRows.value.map((row) => cols.map((col) => formatCell(row[col], col)).join("\t"))
  );
  copy(lines.join("\n"), `已复制 ${visibleRows.value.length} 条记录，可直接粘贴到 Excel`);
}

function copyRecord() {
  const row = currentRow.value;
  const data = {};
  displayColumns.value.forEach((col) => {
    data[col] = row[col];
  });
  copy(JSON.stringify(data, null, 2), "已复制当前记录");
}

// 沿用原导出逻辑：每 5000 条一个文件
function handleExport() {
  const item = current.value;
  const fileCount = Math.ceil(item.total / EXPORT_PAGE_SIZE);
  ElMessageBox.confirm(
    `是否导出总数为：<span style="color: var(--el-color-primary);">${item.total}</span>，以每${EXPORT_PAGE_SIZE}数据一份文件进行导出，总共导出 ${fileCount} 份？`,
    "提示",
    {
      dangerouslyUseHTMLString: true,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    }
  ).then(() => {
    const baseParams = {
      id: item.datasourceId,
      datasourceType: item.datasourceType,
      sqlText: encrypt(item.sql),
      pageSize: EXPORT_PAGE_SIZE,
      exportType: 0,
    };
    for (let pageNum = 1; pageNum <= fileCount; pageNum++) {
      proxy.download2(
        "/da/dataSource/exportSqlQueryResult/export",
        { ...baseParams, pageNum },
        `${Date.now()}_${pageNum}.xlsx`
      );
    }
  });
}
</script>

<style scoped lang="scss">
/* 颜色、字号、字体统一取框架变量（src/styles/variables.scss） */
.query-result-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
  min-height: 0;
  background: var(--qt-surface-background);
  font-family: var(--qt-font-family);
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-regular);
}

.panel-header {
  flex: 0 0 var(--qt-control-height);
  height: var(--qt-control-height);
  display: flex;
  align-items: center;
  background: #fafafa;
  border-bottom: 1px solid var(--qt-border-color);
}

.panel-tabs {
  flex: 1;
  min-width: 0;
  height: 100%;
  display: flex;
  overflow-x: auto;
  overflow-y: hidden;

  &::-webkit-scrollbar {
    height: 0;
  }
}

.panel-tab {
  height: var(--qt-control-height);
  flex: 0 0 auto;
  padding: 0 var(--qt-space-2) 0 var(--qt-space-3);
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--qt-text-secondary);
  background: #f4f6fa;
  border-right: 1px solid var(--qt-border-color);
  border-top: 2px solid transparent;
  font-size: var(--qt-font-size-base);
  box-sizing: border-box;
  cursor: pointer;
  user-select: none;

  &:hover {
    color: var(--el-color-primary);
  }

  &.active {
    color: var(--el-color-primary);
    border-top-color: var(--el-color-primary);
    background: var(--qt-surface-background);
  }

  img {
    width: 14px;
    height: 14px;
  }

  .status-icon {
    font-size: var(--qt-font-size-base);

    &.is-success {
      color: var(--qt-status-success);
    }

    &.is-error {
      color: var(--qt-status-danger);
    }
  }

  .tab-count {
    min-width: 18px;
    padding: 0 5px;
    border-radius: 9px;
    background: var(--el-color-primary-light-9);
    color: var(--el-color-primary);
    font-size: 12px;
    line-height: 18px;
    text-align: center;
    box-sizing: border-box;
  }

  .tab-close {
    width: 18px;
    height: 18px;
    padding: 0;
    border: 0;
    background: transparent;
    color: var(--qt-text-secondary);
    font-size: 16px;
    line-height: 18px;
    cursor: pointer;

    &:hover {
      color: var(--el-color-primary);
    }
  }
}

.panel-collapse {
  flex: 0 0 var(--qt-control-height);
  height: var(--qt-control-height);
  border: 0;
  border-left: 1px solid var(--qt-border-color);
  background: transparent;
  color: var(--qt-text-secondary);
  cursor: pointer;

  &:hover {
    color: var(--el-color-primary);
  }
}

.panel-body {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.result-view,
.log-view {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
}

.result-bar {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  padding: var(--qt-space-3);

  .el-button + .el-button {
    margin-left: 0;
  }

  .spacer {
    flex: 1;
  }

  .result-search {
    width: 220px;
  }
}

.table-view {
  flex: 1;
  min-height: 0;
  padding: 0 var(--qt-space-3);
}

.log-view .result-table {
  flex: 1;
  min-height: 0;
  width: auto;
  margin: 0 var(--qt-space-3) var(--qt-space-3);
}

.detail-view {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 0 var(--qt-space-3) var(--qt-space-3);

  .detail-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: var(--qt-space-3);
  }

  .detail-position {
    color: var(--qt-text-regular);
  }

  .detail-value {
    color: var(--qt-text-primary);
    word-break: break-all;
    white-space: pre-wrap;
  }

  :deep(.el-descriptions__label) {
    width: 180px;
    color: var(--qt-text-regular);
  }
}

/* 分页：全局 .pagination-container 为绝对定位的固定高度布局，这里改为在底栏中正常排布 */
.result-foot {
  flex: 0 0 auto;
  display: flex;
  justify-content: flex-end;
  padding: var(--qt-space-2) var(--qt-space-3);

  :deep(.pagination-container) {
    position: static;
    height: auto;
    margin: 0;
    padding: 0 !important;
    background: transparent;

    .el-pagination {
      position: static;
    }
  }
}

.error-view {
  flex: 1;
  overflow: auto;
  padding: var(--qt-space-3) var(--qt-space-4);

  .error-title {
    display: flex;
    align-items: center;
    gap: 6px;
    color: var(--qt-status-danger);
    font-weight: var(--qt-font-weight-medium);
    margin-bottom: var(--qt-space-3);
  }

  .error-sql {
    margin: 0 0 var(--qt-space-3);
    padding: var(--qt-space-2) var(--qt-space-3);
    background: #fafafa;
    border: 1px solid var(--qt-border-color);
    border-radius: var(--qt-radius-medium);
    color: var(--qt-text-primary);
    font-family: Consolas, Monaco, "Courier New", monospace;
    font-size: 13px;
    white-space: pre-wrap;
    word-break: break-all;
  }

  .error-msg {
    color: var(--qt-text-regular);
    white-space: pre-wrap;
    word-break: break-all;
  }
}

.column-setting {
  .column-setting-list {
    display: flex;
    flex-direction: column;
    max-height: 260px;
    overflow: auto;
  }
}

.console-empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--qt-space-4) 0;

  img {
    width: 200px;
  }

  p {
    margin: var(--qt-space-2) 0 0;
    color: var(--qt-text-secondary);
    font-size: var(--qt-font-size-base);
  }
}

.panel-empty {
  flex: 1;
}
</style>
