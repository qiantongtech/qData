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
  <div class="ai-report-card">
    <div class="ai-report-header">
      <div class="ai-report-title">
        <el-icon><Cpu /></el-icon>
        <span>{{ data?.header || td('ai.chat.insight') }}</span>
      </div>
    </div>
    <div class="ai-report-summary" v-if="data?.summary || data?.code == 500">
      <el-icon v-if="data?.isLoading && data?.code !== 500" class="is-loading"><Loading/></el-icon>
      <span
        :style="data?.isLoading && data?.code !== 500 ? 'margin-left: var(--qt-space-2)' : ''"
      >{{ data.summary }}</span>
    </div>
    <el-tabs
      v-if="data?.code !== 500 && data?.tabs?.length > 0"
      v-model="activeTab"
      class="ai-report-tabs"
    >
      <el-tab-pane
        v-for="tab in data?.tabs || []"
        :key="tab.key"
        :name="tab.key"
        :label="tab.label"
        lazy
      >
        <div
          class="ai-report-tab-content"
          v-loading="data?.isLoading"
          :element-loading-text="td('common.message.loading')"
        >
          <div v-if="!data?.isLoading" class="ai-report-tab-body">
            <div
              v-if="tab.chart && activeTab == tab.key"
              class="ai-report-chart-container"
            >
              <div class="ai-report-chart-header">
                <div class="ai-report-chart-actions">
                  <el-button
                    link
                    type="primary"
                    :icon="Download"
                    @click="handleDownloadChart"
                  >
                    {{ td('ai.chat.downloadChart') }}
                  </el-button>
                </div>
              </div>
              <div class="ai-report-chart" ref="chartEl" />
            </div>
            <div v-else-if="tab.table" class="ai-report-table-wrap">
              <template v-if="tab.table.rows && tab.table.rows.length > 0">
                <div class="ai-report-table-header">
                  <el-button
                    v-if="data?.conversationId && data?.messageId"
                    link
                    type="primary"
                    :icon="Download"
                    @click="handleExport"
                  >
                    {{ td('common.button.export') }}
                  </el-button>
                </div>
                <qt-wrap
                  :columns="tableColumns(tab)"
                  :table-ref="sharedTableRef1"
                  :config="{ fullContent: false, actions: { show: false } }"
                >
                  <qt-table
                    :columns="tableColumns(tab)"
                    ref="sharedTableRef1"
                    :data="getCurrentPageData(tab.table)"
                    :refresh="() => (getCurrentPageData(tab.table))"
                    v-model:page="currentPage"
                    v-model:limit="pageSize"
                    :total="tab.table.rows.length"
                    @update:limit="qtPaginationSizeChanged1 = true"
                    @pagination="({ page, limit }) => { if (qtPaginationSizeChanged1) { qtPaginationSizeChanged1 = false; handleSizeChange(limit); } else { handlePageChange(page); } }"
                    :hide-empty-pagination="false"
                    :config="{ pagination: { pageSizes: [10, 20, 50], layout: 'total, sizes, prev, pager, next', size: 'small', background: true, hidden: !((tab.table.rows?.length > pageSize)), autoScroll: false } }"
                  >

                  </qt-table>
                </qt-wrap>

              </template>
              <el-empty v-else :description="td('common.noData')" :image-size="60" />
            </div>
            <div
              v-else-if="tab.code && activeTab == tab.key"
              class="ai-report-code"
            >
              <div class="ai-report-code-header">
                <div class="ai-report-code-actions">
                  <el-button link type="primary" @click="handleCopySql">{{ td('common.button.copy') }}</el-button>
                </div>
              </div>
              <div class="ai-report-sql-container">
                <SqlEditor
                  :modelValue="tab.code"
                  readonly
                  :key="`sql-${activeTab}`"
                />
              </div>
            </div>
            <div v-else class="ai-report-empty">
              <el-empty :description="td('common.noData')" :image-size="60" />
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { Cpu, Loading, Download } from "@element-plus/icons-vue";
import { ElLoading } from "element-plus";
import * as echarts from "echarts";
import { writeClipboardText } from "@/directive/common/copyText.js";

import { ChatMessageApi } from "@/api/ai/chat/message";
import useDefaultLang from "@/composables/useDefaultLang";

import { saveAs } from "file-saver";

import SqlEditor from "@/components/QtSqlEditor/index2.vue";

const { td } = useDefaultLang();
const props = defineProps({
  data: {
    type: Object,
    required: true,
  },
});

const { proxy } = getCurrentInstance();
const message = proxy?.$modal;

const activeTab = ref(
  props.data?.tabs?.find((t) => t.key === "viz")?.key ||
    props.data?.tabs?.find((t) => t.key === "sql")?.key ||
    props.data?.tabs?.[0]?.key ||
    ""
);

// Pagination related
const currentPage = ref(1);
const pageSize = ref(10);

const getCurrentPageData = (table) => {
  const rows = table.rows || [];
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return rows.slice(start, end);
};

const handlePageChange = (val) => {
  currentPage.value = val;
};

const handleSizeChange = (val) => {
  pageSize.value = val;
  currentPage.value = 1;
};

// Monitor data changes
watch(
  () => props.data,
  (newData) => {
    if (newData?.tabs?.length > 0) {
      const exists = newData.tabs.some((t) => t.key == activeTab.value);
      if (!exists || !activeTab.value) {
        // Prefer Visualization or Text2SQL tags
        const priorityTab =
          newData.tabs.find((t) => t.key === "viz") ||
          newData.tabs.find((t) => t.key === "sql");
        activeTab.value = priorityTab ? priorityTab.key : newData.tabs[0].key;
      }
    }
    // Only try rendering in non-loading state
    if (!newData?.isLoading) {
      nextTick(() => {
        renderChart();
      });
    }
  },
  { deep: true, immediate: true }
);

// Monitor tab switching, reset pagination and render charts
watch(activeTab, (newTab, oldTab) => {
  if (newTab !== oldTab) {
    currentPage.value = 1;
    nextTick(() => {
      renderChart();
    });
  }
});

const chartEl = ref(null);
let chart;

const buildOption = (chartData) => {
  // Filter invalid xAxis data and ensure label is not null
  const xAxis = (chartData?.xAxis || []).map((x) =>
    x == null || x == undefined ? "" : x
  );
  const type = chartData?.type || "bar";
  const isPie = type == "pie";

  const series = [];

  if (type == "bar") {
    const seriesList = chartData?.series || [];

    // If there is only one set of data, use a style with background slots
    if (seriesList.length == 1) {
      const yData = (seriesList[0].data || []).map((v) =>
        v == null || v == undefined ? 0 : v
      );
      const maxYData = Math.max(...yData, 0);
      const bgData = yData.map(() => (maxYData > 0 ? maxYData * 1.2 : 0));

      series.push({
        name: "bg",
        type: "bar",
        barWidth: 30,
        barGap: "0%",
        data: bgData,
        itemStyle: {
          color: "#EEF6FD ",
        },
        silent: true,
      });

      series.push({
        name: seriesList[0].name || td('ai.chat.quantity'),
        type: "bar",
        barWidth: 30,
        barGap: "-100%",
        z: 10,
        itemStyle: {
          borderRadius: [2, 2, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "#5D8EFE" },
            { offset: 1, color: "#1F61FB" },
          ]),
        },
        data: yData,
      });
    } else {
      // Multiple sets of data are displayed normally
      seriesList.forEach((s) => {
        series.push({
          name: s.name,
          type: "bar",
          barWidth: 20,
          data: s.data,
          itemStyle: {
            borderRadius: [2, 2, 0, 0],
          },
        });
      });
    }
  } else {
    (chartData?.series || []).forEach((s) => {
      const base = {
        name: s.name,
        type: type,
        data: s.data,
      };

      if (type == "line") {
        base.smooth = true;
        base.areaStyle = {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: "rgba(37, 127, 255, 0.3)" },
            { offset: 1, color: "rgba(37, 127, 255, 0)" },
          ]),
        };
      } else if (type == "pie") {
        base.radius = ["40%", "70%"];
        base.avoidLabelOverlap = false;
        base.itemStyle = {
          borderRadius: 10,
          borderColor: "#fff",
          borderWidth: 2,
        };
        base.data = xAxis.map((name, i) => ({
          name: name,
          value: s.data[i],
        }));
      }
      series.push(base);
    });
  }

  const option = {
    tooltip: {
      trigger: isPie ? "item" : "axis",
      axisPointer: { type: "shadow" },
      formatter: (params) => {
        if (isPie)
          return `${params.name}: ${params.value} (${params.percent}%)`;
        const arr = params.filter((item) => item.seriesName !== "bg");
        if (arr.length == 0) return "";
        let res = `${arr[0].name}<br/>`;
        arr.forEach((item) => {
          res += `${item.marker}${item.seriesName}: ${item.value}<br/>`;
        });
        return res;
      },
    },
    legend: { show: false },
    grid: { left: 40, right: 10, top: 10, bottom: isPie ? 20 : 35 },
    series,
    dataZoom: isPie
      ? []
      : [
          {
            type: "inside",
            start: 0,
            end: xAxis.length > 16 ? (15 / xAxis.length) * 100 : 100,
          },
          {
            start: 0,
            end: xAxis.length > 16 ? (15 / xAxis.length) * 100 : 100,
          },
        ],
  };

  if (!isPie) {
    option.xAxis = {
      type: "category",
      data: xAxis,
      axisTick: { show: false },
      axisLine: {
        show: true,
        lineStyle: { color: "#d9d9d9" },
      },
      axisLabel: {
        margin: 14,
        fontSize: 12,
        color: "#595959",
        fontFamily: "PingFang SC",
      },
    };
    option.yAxis = {
      type: "value",
      splitLine: {
        lineStyle: { type: "dashed", color: "#f0f0f0" },
      },
    };
  }

  return option;
};

const getChartDom = () => {
  const el = chartEl.value;
  if (Array.isArray(el)) {
    // Find the chart container under the currently active tab
    return el.find((dom) => {
      // Check if dom is in the currently active tag content
      return dom && dom.offsetParent !== null;
    });
  }
  return el;
};

const renderChart = async () => {
  await nextTick();
  // Wait again to ensure DOM rendering is complete (especially when switching tabs)
  await new Promise((resolve) => setTimeout(resolve, 50));

  const tab = (props.data?.tabs || []).find((t) => t.key == activeTab.value);
  if (!tab?.chart) return;
  const dom = getChartDom();
  if (!dom) return;

  if (chart) {
    if (chart.getDom() !== dom) {
      chart.dispose();
      chart = echarts.init(dom);
    }
  } else {
    chart = echarts.init(dom);
  }

  chart.setOption(buildOption(tab.chart), true);
  // Make sure to resize to fit the new container immediately after rendering
  chart.resize();
};

const handleCopySql = async (event) => {
  const tab = (props.data?.tabs || []).find((t) => t.key == activeTab.value);
  const code = tab?.code;
  if (!code) return;
  try {
    await writeClipboardText(code, event.currentTarget.parentElement);
    message?.msgSuccess?.(td('ai.chat.copySuccess'));
  } catch {
    message?.msgError?.(td('common.message.copyFailed'));
  }
};

/** Download chart */
const handleDownloadChart = () => {
  if (!chart) return;
  const url = chart.getDataURL({
    type: "png",
    pixelRatio: 2,
    backgroundColor: "#fff",
  });
  const link = document.createElement("a");
  link.href = url;
  link.download = td('ai.chat.chartFile', { time: new Date().getTime() }) + '.png';
  link.click();
};

/** Export details */
const handleExport = async () => {
  const { conversationId, messageId } = props.data;
  if (!conversationId || !messageId) return;

  const loading = ElLoading.service({
    lock: true,
    text: td('ai.chat.exporting'),
    background: "rgba(0, 0, 0, 0.7)",
  });

  try {
    const res = await ChatMessageApi.exportDetailData({
      conversationId,
      messageId,
    });
    const blob = new Blob([res], {
      type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    });
    saveAs(blob, td('ai.chat.detailFile', { time: new Date().getTime() }) + '.xlsx');
    message?.msgSuccess?.(td('ai.chat.exportSuccess'));
  } catch (err) {
    console.error("Export failed:", err);
    message?.msgError?.(td('ai.chat.exportFailed'));
  } finally {
    loading.close();
  }
};

onMounted(async () => {
  await renderChart();
  window.addEventListener("resize", renderChart);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", renderChart);
  if (chart) {
    chart.dispose();
    chart = undefined;
  }
});

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const qtPaginationSizeChanged1 = ref(false);

// 表格列配置；交互列通过具名插槽渲染。
function tableColumns(tab) {
  return reactive([
  ...(tab.table.columns || []).flatMap((col) => [
  {
    prop: col.prop,
    label: col.label,
    minWidth: col.minWidth || 100,
    showOverflowTooltip: true,
    align: "center",
  }
  ])
]);
}
</script>

<style scoped lang="scss">
.ai-report-card {
  border: 1px solid #e5e6e7;
  border-radius: var(--qt-radius-small);
  background-color: var(--qt-surface-background);
  padding: var(--qt-space-4);
  margin-top: var(--qt-space-3);
  text-align: left;

  width: 100%;
  min-width: 600px;
  box-sizing: border-box;
}

.is-loading {
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.ai-report-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ai-report-title {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  font-size: 15px;
  font-weight: 600;
  color: var(--qt-text-primary);
}

.ai-report-summary {
  margin-top: var(--qt-space-2);
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-primary);
  line-height: 22px;
}

.ai-report-tabs {
  margin-top: 10px;
}

.ai-report-tab-content {
  min-height: 240px;
  position: relative;
  display: flex;
  flex-direction: column;
}

.ai-report-chart {
  height: 320px;
  width: 100%;
}

.ai-report-code {
  margin: 0;
  padding: 10px 10px var(--qt-space-3) 10px;
  border-radius: var(--qt-radius-small);
  background: #f5f7fa;
  border: 1px solid #e5e6e7;
  color: var(--qt-text-primary);
  font-size: 13px;
  overflow: hidden;
}

.ai-report-table-wrap {
  width: 100%;
  background-color: var(--qt-surface-background);
}

.ai-report-empty {
  display: flex;
  justify-content: center;
  align-items: center;
  flex: 1;
  min-height: 240px;
}

:deep(.el-table) {
  --el-table-header-bg-color: #f8f8f9;
  --el-table-header-text-color: #515a6e;
  --el-table-row-hover-bg-color: #f5f7fa;

  thead th {
    font-weight: 600;
    height: 36px;
    font-size: 13px;
  }

  td {
    height: 40px;
  }
}

.ai-report-chart-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: var(--qt-space-2);
}

.ai-report-table-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: var(--qt-space-2);
}

.ai-report-table-pagination {
  margin-top: var(--qt-space-3);
  display: flex;
  justify-content: flex-end;
}

.ai-report-code-header {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  margin-bottom: var(--qt-space-2);
}

.ai-report-sql-container {
  border: 1px solid #e5e6e7;
  border-radius: var(--qt-radius-small);
  overflow: hidden;

  :deep(.CodeMirror) {
    min-height: 150px;
    max-height: 400px;
  }
}

.ai-report-code-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--qt-text-primary);
}

.ai-report-code-body {
  margin: 0;
  text-align: left;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas,
    "Liberation Mono", "Courier New", monospace;
  line-height: 18px;
  white-space: pre;
  overflow: auto;
}
</style>
