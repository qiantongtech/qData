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
<!-- 监控默认 -->
<template>
  <div class="runtime-monitor">
    <div class="section">
      <div class="h2-titles mb15">监控概览</div>
      <QtDescriptionsInfo
        :column="3"
        :data="monitorData"
        :items="overviewItems"
        :border="true"
      >
        <template #recentResult="{ data }">
          <qt-dict-tag type="success">成功</qt-dict-tag>
        </template>
      </QtDescriptionsInfo>
    </div>

    <div class="section">
      <div class="section-header">
        <div class="h2-titles mb15">性能监控信息</div>
        <div class="btns mb15">
          <el-button
            v-for="item in rangeOptions"
            :key="item.value"
            type="primary"
            :plain="item.value !== timeRange"
            size="small"
            @click="onRangeChange(item)"
          >
            {{ item.label }}
          </el-button>
        </div>
      </div>
      <div class="chart-grid">
        <div class="chart-card chart-card-blue">
          <div class="chart-card-top">
            <div class="chart-info">
              <div class="chart-header">读取速度</div>
              <div class="chart-value">
                {{ chartStats.readSpeed.value }}
                <span class="chart-unit">MB/s</span>
              </div>
            </div>
            <div class="chart-right">
              <div class="chart-percentage">
                <span class="percentage-text">
                  <el-icon v-if="chartStats.readSpeed.percentage >= 0"
                    ><Top
                  /></el-icon>
                  <el-icon v-else><Bottom /></el-icon>
                  {{ Math.abs(chartStats.readSpeed.percentage) }}%
                </span>
              </div>
              <div class="chart-status">
                <qt-dict-tag
                  v-if="chartStats.readSpeed.status === 'success'"
                  type="success"
                  >正常</qt-dict-tag
                >
                <qt-dict-tag v-else type="danger">异常</qt-dict-tag>
              </div>
            </div>
          </div>
          <div ref="readSpeedChartRef" class="chart-container"></div>
        </div>
        <div class="chart-card chart-card-green">
          <div class="chart-card-top">
            <div class="chart-info">
              <div class="chart-header">写入速度</div>
              <div class="chart-value chart-value-green">
                {{ chartStats.writeSpeed.value }}
                <span class="chart-unit">MB/s</span>
              </div>
            </div>
            <div class="chart-right">
              <div class="chart-percentage">
                <span class="percentage-text">
                  <el-icon v-if="chartStats.writeSpeed.percentage >= 0"
                    ><Top
                  /></el-icon>
                  <el-icon v-else><Bottom /></el-icon>
                  {{ Math.abs(chartStats.writeSpeed.percentage) }}%
                </span>
              </div>
              <div class="chart-status">
                <qt-dict-tag
                  v-if="chartStats.writeSpeed.status == 'success'"
                  type="success"
                  >正常</qt-dict-tag
                >
                <qt-dict-tag v-else type="danger">异常</qt-dict-tag>
              </div>
            </div>
          </div>
          <div ref="writeSpeedChartRef" class="chart-container"></div>
        </div>
        <div class="chart-card chart-card-purple">
          <div class="chart-card-top">
            <div class="chart-info">
              <div class="chart-header">响应时间</div>
              <div class="chart-value chart-value-purple">
                {{ chartStats.responseTime.value }}
                <span class="chart-unit">ms</span>
              </div>
            </div>
            <div class="chart-right">
              <div class="chart-percentage">
                <span class="percentage-text">
                  <el-icon v-if="chartStats.responseTime.percentage >= 0"
                    ><Top
                  /></el-icon>
                  <el-icon v-else><Bottom /></el-icon>
                  {{ Math.abs(chartStats.responseTime.percentage) }}%
                </span>
              </div>
              <div class="chart-status">
                <qt-dict-tag
                  v-if="chartStats.responseTime.status === 'success'"
                  type="success"
                  >正常</qt-dict-tag
                >
                <qt-dict-tag v-else type="danger">异常</qt-dict-tag>
              </div>
            </div>
          </div>
          <div ref="responseTimeChartRef" class="chart-container"></div>
        </div>
      </div>
    </div>

    <div class="section">
      <div class="h2-titles mb15">容量监控信息</div>
      <QtDescriptionsInfo
        :column="3"
        :data="monitorData"
        :items="capacityItems"
        :border="true"
      >
        <template #capacityStatus="{ data }">
          <qt-dict-tag type="primary">正常</qt-dict-tag>
        </template>
      </QtDescriptionsInfo>
    </div>
  </div>
</template>

<script setup name="RuntimeMonitor">
import { ref, onMounted, onUnmounted, computed, watch } from "vue";
import { Top, Bottom } from "@element-plus/icons-vue";
import * as echarts from "echarts";

defineProps({
  ids: {
    type: Object,
    default: () => ({}),
  },
});

const timeRange = ref("7");
const rangeOptions = [
  { label: "近7日", value: "7" },
  { label: "近15日", value: "15" },
  { label: "近30日", value: "30" },
];

const onRangeChange = (item) => {
  timeRange.value = item.value;
  updateCharts();
};
const readSpeedChartRef = ref(null);
const writeSpeedChartRef = ref(null);
const responseTimeChartRef = ref(null);

let readSpeedChart = null;
let writeSpeedChart = null;
let responseTimeChart = null;

const timeData = ref([]);

// 根据时间范围生成模拟数据
function generateDataByRange(days) {
  const data = [];
  const labels = [];
  const now = new Date();

  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now);
    date.setDate(date.getDate() - i);
    labels.push(
      `${(date.getMonth() + 1).toString().padStart(2, "0")}.${date
        .getDate()
        .toString()
        .padStart(2, "0")}`
    );

    // 生成随机数据
    data.push(Math.round(Math.random() * 10 + 5));
  }

  return { data, labels };
}

// 初始化时间数据
const { labels: initialLabels } = generateDataByRange(7);
timeData.value = initialLabels;

const chartStats = ref({
  readSpeed: { value: 12.4, percentage: "-8.3", status: "success" },
  writeSpeed: { value: 8.2, percentage: "+5.2", status: "success" },
  responseTime: { value: 45, percentage: "+12.5", status: "success" },
});

const monitorData = ref({
  recentResult: "成功",
  todayOutput: "12,045 条",
  todayInput: "8,430 条",
  currentAlert: "2条",
  avgTime: "1.2s",
  totalTransfer: "20,475 条",
  allocatedSpace: "500 GB",
  usedSpace: "380 GB",
  remainingSpace: "120 GB",
  usageRate: "76%",
  alertThreshold: "80%",
  capacityStatus: "正常",
});

// 更新图表统计数据
function updateChartStats(days) {
  const baseRead = 10 + days * 0.2;
  const baseWrite = 7 + days * 0.1;
  const baseResponse = 40 + days * 0.5;

  // 随机决定是否展示异常状态
  const isReadError = Math.random() > 0.7;
  const isWriteError = Math.random() > 0.8;
  const isResponseError = Math.random() > 0.75;

  chartStats.value.readSpeed = {
    value: (baseRead + Math.random() * 5).toFixed(1),
    percentage: (Math.random() * 20 - 10).toFixed(1),
    status: isReadError ? "error" : "success",
  };
  chartStats.value.writeSpeed = {
    value: (baseWrite + Math.random() * 3).toFixed(1),
    percentage: (Math.random() * 15 - 5).toFixed(1),
    status: isWriteError ? "error" : "success",
  };
  chartStats.value.responseTime = {
    value: Math.round(baseResponse + Math.random() * 20),
    percentage: (Math.random() * 25).toFixed(1),
    status: isResponseError ? "error" : "success",
  };
}

const overviewItems = computed(() => [
  { label: "最近交互结果", slot: "recentResult" },
  { label: "今日数据输出量", key: "todayOutput" },
  { label: "今日数据输入量", key: "todayInput" },
  { label: "当前告警数", key: "currentAlert" },
  { label: "平均交互耗时", key: "avgTime" },
  { label: "传输总条数", key: "totalTransfer" },
]);

const capacityItems = computed(() => [
  { label: "分配存储空间", key: "allocatedSpace" },
  { label: "已用空间", key: "usedSpace" },
  { label: "剩余空间", key: "remainingSpace" },
  { label: "容量使用率", key: "usageRate" },
  { label: "容量预警阈值", key: "alertThreshold" },
  { label: "容量状态", slot: "capacityStatus" },
]);

function initChart(chartRef, chartInstance, data, color) {
  if (!chartRef.value) return;
  const chart = echarts.init(chartRef.value, "macarons");

  const option = {
    grid: {
      top: "8%",
      bottom: "5%",
      left: "1%",
      right: "2%",
      containLabel: true,
    },
    tooltip: { trigger: "axis" },
    xAxis: {
      type: "category",
      data: timeData.value,
      boundaryGap: ["1%", "1%"],
      axisLine: {
        show: true,
        lineStyle: {
          color: "#E0E0E0",
        },
      },
      axisTick: { show: false },
      axisLabel: {
        fontSize: 12,
        color: "rgba(0, 0, 0, 0.45)",
        interval: "auto",
        overflow: "truncate",
      },
    },
    yAxis: {
      type: "value",
      show: true,
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: {
        lineStyle: {
          type: "dashed",
          color: "#F0F0F0",
        },
      },
      axisLabel: {
        show: false,
      },
      splitNumber: 2,
    },
    series: [
      {
        data,
        type: "line",
        smooth: false,
        symbol: "circle",
        symbolSize: 8,
        showSymbol: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: `${color}33` },
            { offset: 1, color: `${color}0A` },
          ]),
        },
        lineStyle: {
          color,
          width: 2,
        },
        itemStyle: {
          color,
          borderColor: "#FFFFFF",
          borderWidth: 2,
        },
      },
    ],
    media: [
      {
        query: {
          maxWidth: 768,
        },
        option: {
          grid: {
            top: "6%",
            bottom: "4%",
            left: "0%",
            right: "1%",
          },
          xAxis: {
            axisLabel: {
              fontSize: 10,
            },
          },
          series: [
            {
              symbolSize: 6,
            },
          ],
        },
      },
    ],
  };

  chart.setOption(option);
  return chart;
}

// 更新图表数据
function updateCharts() {
  const days = parseInt(timeRange.value);
  const { data: readData, labels } = generateDataByRange(days);
  const writeData = readData.map((v) => Math.max(3, v - 3 + Math.random() * 2));
  const responseData = readData.map((v) =>
    Math.round(v * 3 + 30 + Math.random() * 10)
  );

  timeData.value.splice(0, timeData.value.length, ...labels);
  updateChartStats(days);

  if (readSpeedChart) {
    readSpeedChart.setOption({
      xAxis: { data: labels },
      series: [{ data: readData }],
    });
  }

  if (writeSpeedChart) {
    writeSpeedChart.setOption({
      xAxis: { data: labels },
      series: [{ data: writeData }],
    });
  }

  if (responseTimeChart) {
    responseTimeChart.setOption({
      xAxis: { data: labels },
      series: [{ data: responseData }],
    });
  }
}

function initReadSpeedChart() {
  const days = parseInt(timeRange.value);
  const { data } = generateDataByRange(days);
  readSpeedChart = initChart(
    readSpeedChartRef,
    readSpeedChart,
    data,
    "#2666FB"
  );
}

function initWriteSpeedChart() {
  const days = parseInt(timeRange.value);
  const { data } = generateDataByRange(days);
  const writeData = data.map((v) => Math.max(3, v - 3 + Math.random() * 2));
  writeSpeedChart = initChart(
    writeSpeedChartRef,
    writeSpeedChart,
    writeData,
    "#67C23A"
  );
}

function initResponseTimeChart() {
  const days = parseInt(timeRange.value);
  const { data } = generateDataByRange(days);
  const responseData = data.map((v) =>
    Math.round(v * 3 + 30 + Math.random() * 10)
  );
  responseTimeChart = initChart(
    responseTimeChartRef,
    responseTimeChart,
    responseData,
    "#E6A23C"
  );
}

function resize() {
  readSpeedChart && readSpeedChart.resize();
  writeSpeedChart && writeSpeedChart.resize();
  responseTimeChart && responseTimeChart.resize();
}

window.addEventListener("resize", resize);

// 监听时间范围变化
watch(timeRange, () => {
  updateCharts();
});

onMounted(() => {
  initReadSpeedChart();
  initWriteSpeedChart();
  initResponseTimeChart();
  updateChartStats(parseInt(timeRange.value));
});

onUnmounted(() => {
  window.removeEventListener("resize", resize);
  readSpeedChart && readSpeedChart.dispose();
  writeSpeedChart && writeSpeedChart.dispose();
  responseTimeChart && responseTimeChart.dispose();
});
</script>

<style lang="scss" scoped>
.runtime-monitor {
  .section {
    margin-bottom: 24px;
  }

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-wrap: wrap;
    gap: var(--qt-space-3);
  }

  .btns {
    display: flex;
    button:focus,
    button:focus-visible {
      outline: none;
    }
    flex-wrap: wrap;
  }

  .chart-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: var(--qt-space-4);
  }

  .chart-card {
    padding: 22px 27px var(--qt-space-4) 27px;
    border-radius: var(--qt-radius-medium);
  }

  .chart-card-blue {
    background: linear-gradient(
      180deg,
      var(--qt-primary-light) 0%,
      rgba(255, 255, 255, 0) 100%
    );
    border: 2px solid rgba(38, 102, 251, 0.1);
  }

  .chart-card-green {
    background: linear-gradient(
      180deg,
      rgba(103, 194, 58, 0.04) 0%,
      rgba(255, 255, 255, 0) 100%
    );
    border: 2px solid rgba(103, 194, 58, 0.1);
  }

  .chart-card-purple {
    background: linear-gradient(
      180deg,
      rgba(230, 162, 60, 0.04) 0%,
      rgba(255, 255, 255, 0) 100%
    );
    border: 2px solid rgba(230, 162, 60, 0.1);
  }

  .chart-card-top {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    flex-wrap: wrap;
    gap: var(--qt-space-2);
  }

  .chart-info {
    flex: 1;
    min-width: 0;
  }

  .chart-right {
    display: flex;
    flex-direction: row;
    align-items: center;
    gap: var(--qt-space-3);
  }

  .chart-header {
    font-family: PingFang SC, PingFang SC;
    font-weight: var(--qt-font-weight-medium);
    font-size: var(--qt-font-size-base);
    color: rgba(0, 0, 0, 0.65);
    line-height: 20px;
    text-align: left;
    font-style: normal;
    text-transform: none;
  }

  .chart-value {
    font-family: PingFang SC, PingFang SC;
    font-weight: 600;
    font-size: 16px;
    color: #2666fb;
    line-height: 33px;
    text-align: left;
    font-style: normal;
    text-transform: none;

    &.chart-value-green {
      color: #67c23a;
    }

    &.chart-value-purple {
      color: #e6a23c;
    }
  }

  .chart-unit {
    font-family: PingFang SC, PingFang SC;
    font-weight: 600;
    font-size: var(--qt-font-size-base);
    line-height: 33px;
    text-align: left;
    font-style: normal;
    text-transform: none;
  }

  .chart-percentage {
    display: flex;
    align-items: center;
  }

  .percentage-text {
    font-family: PingFang SC, PingFang SC;
    font-weight: var(--qt-font-weight-bold);
    font-size: var(--qt-font-size-base);
    color: #009c2b;
    line-height: 20px;
    text-align: left;
    font-style: normal;
    text-transform: none;
    display: inline-flex;
    align-items: center;
    gap: 6px;

    .el-icon {
      font-size: 12px;
      font-weight: var(--qt-font-weight-bold);
    }
  }

  .chart-container {
    height: 160px;
    width: 100%;
    min-height: 140px;
  }
}

@media screen and (max-width: 1200px) {
  .runtime-monitor {
    .chart-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }
}

@media screen and (max-width: 768px) {
  .runtime-monitor {
    .chart-grid {
      grid-template-columns: 1fr;
    }

    .chart-card {
      padding: var(--qt-space-4);
    }

    .chart-container {
      height: 140px;
    }
  }
}
</style>
