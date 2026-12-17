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
    <div class="app-container staging-index" v-loading="loading">
        <!-- Top area: score + line chart -->
        <el-row gutter="20" class="top-section">
            <!-- Left score -->
            <el-col
              :xs="24"
              :sm="24"
              :md="12"
              class="stats-panel"
            >
                <div class="module-8 border-item">
                    <div class="border-item-head">
                        <span class="head-title">{{ td('da.qualityTaskLog.detail.qualityDimensionStats') }}</span>
                    </div>
                    <div class="border-item-body">
                        <div class="overall-score">
                            <span>{{ td('da.qualityTaskLog.detail.overallQualityScore') }}</span>
                            <span class="score" :class="getScoreClass(overallScore)">
                                {{ overallScore || '-' }}
                            </span>
                        </div>
                        <qt-wrap
                          :columns="columns"
                          :table-ref="sharedTableRef1"
                          :config="{ fullContent: false, actions: { show: false } }"
                        >
                          <qt-table
                            :columns="columns"
                            ref="sharedTableRef1"
                            :data="summaryList"
                            border
                            size="small"
                            height="246"
                            style="margin-top: var(--qt-space-3)"
                            :refresh="() => (summaryList)"
                          >
                            <template #column4="{ row }">
                                <template v-if="row.trendType == '-3'">
                                    -
                                </template>
                                <template v-else-if="row.trendType == '1'">
                                    <el-icon color="green">
                                        <ArrowUp />
                                    </el-icon>
                                </template>
                                <template v-else>
                                    <el-icon color="red">
                                        <ArrowDown />
                                    </el-icon>
                                </template>
                            </template>

                            <template #dictDimensionType="{ row }">
                              <qt-dict-tag :options="att_rule_audit_q_dimension" :value="row.dimensionType" />
                            </template>
                          </qt-table>
                        </qt-wrap>
                    </div>
                </div>
            </el-col>

            <!-- Right line chart -->
            <el-col
              :xs="24"
              :sm="24"
              :md="12"
              class="trend-chart-panel"
            >
                <div class="module-8 border-item">
                    <div class="border-item-head">
                        <span class="head-title">{{ td('da.qualityTaskLog.detail.dataGovernanceTrend') }}</span>
                        <el-select
                          v-model="selectedRange"
                          size="small"
                          :placeholder="td('da.qualityTaskLog.detail.selectTimeRange')"
                          style="width: 120px"
                          @change="onRangeChange"
                        >
                            <el-option
                              v-for="item in rangeOptions"
                              :key="item.value"
                              :label="item.label"
                              :value="item.value"
                            />
                        </el-select>
                    </div>
                    <div class="border-item-body">
                        <div ref="chartRef" class="echart-container"></div>
                    </div>
                </div>
            </el-col>
        </el-row>

        <!-- Rule list -->
        <el-row>
            <div class="module-8 border-item" style="width: 100%">
                <div class="border-item-head">
                    <span class="head-title">{{ td('da.qualityTaskLog.detail.ruleList') }}</span>
                </div>
                <div class="border-item-body" style="height: 320px;">
                    <qt-wrap
                      :columns="tableColumns2"
                      :table-ref="sharedTableRef2"
                      :config="{ fullContent: false, actions: { show: false } }"
                    >
                      <qt-table
                        :columns="tableColumns2"
                        ref="sharedTableRef2"
                        stripe
                        height="300px"
                        :loading="loading"
                        :data="ruleList"
                        lazy
                        :show-overflow-tooltip="{effect: 'light'}"
                        :refresh="() => (ruleList)"
                      >
                        <template #actions="scope">
                            <el-button
                              link
                              type="primary"
                              icon="View"
                              @click="openDialog(scope.row)"
                            >{{ td('da.qualityTaskLog.detail.viewProblemData') }}</el-button>
                        </template>

                        <template #dictDimensionType2="{ row }">
                          <qt-dict-tag :options="att_rule_audit_q_dimension" :value="row.dimensionType" />
                        </template>
                      </qt-table>
                    </qt-wrap>
                </div>
            </div>
        </el-row>

        <!-- Problem data popup -->
        <ProblemDialog ref="problemDialogRef" />
    </div>
</template>

<script setup>
import * as echarts from 'echarts';
import { useRoute } from 'vue-router';

import { ref, onMounted, onBeforeUnmount, watch } from 'vue';

import moment from 'moment';
const { proxy } = getCurrentInstance();
import { ArrowUp, ArrowDown } from '@element-plus/icons-vue';

import ProblemDialog from '../components/problemData.vue';
import useDefaultLang from "@/composables/useDefaultLang";
const { td, locale } = useDefaultLang();
import {
    statisticsEvaluateOne,
    statisticsEvaluateTow,
    statisticsEvaluateTable
} from "@/api/da/quality/qualityTaskLog";

const { att_rule_audit_q_dimension, } = proxy.useDict(

    'att_rule_audit_q_dimension'
);
const getScoreClass = (score) => {
    if (score == null || score === '-') return 'score-null';
    if (score >= 85) return 'score-high';
    if (score >= 60) return 'score-medium';
    return 'score-low';
};
const route = useRoute();
const chartRef = ref(null);
let chartInstance = null;
let problemDialogRef = ref();
function getEvaluateName(row) {
    if (!row.rule) return '-';
    try {
        return JSON.parse(row.rule)?.evaluateName || '-';
    } catch {
        return '-';
    }
}
const openDialog = (row) => {
    problemDialogRef.value?.open(row);
};

const selectedRange = ref('7');
const rangeOptions = [
    { label: td('da.qualityTaskLog.detail.last7Days'), value: '7' },
    { label: td('da.qualityTaskLog.detail.last15Days'), value: '15' },
    { label: td('da.qualityTaskLog.detail.last30Days'), value: '30' }
];

const ruleList = ref([]);
const overallScore = ref();
const summaryList = ref([]);
const loading = ref(false);

const columns = computed(() => reactive([
  {
    columnKey: "dimensionType",
    label: unref(td)('da.qualityTaskLog.detail.qualityDimension'),
    align: "center",
    slot: "dictDimensionType",
  },
  {
    prop: "succesTotal",
    label: unref(td)('da.qualityTaskLog.detail.ruleCount'),
    align: "center",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('da.qualityTaskLog.detail.problemRatio'),
    align: "center",
    columnKey: "proportion",
    formatter: (row) => (row.proportion != null ? row.proportion + '%' : '-'),
  },
  {
    label: unref(td)('da.qualityTaskLog.detail.trend'),
    align: "center",
    slot: "column4",
  }
]));
function getLabelsByColumnName(row, columnName) {
    if (!row.rule || !columnName) return '-';
    let evaColumns = [];
    try {
        const ruleObj = typeof row.rule === 'string' ? JSON.parse(row.rule) : row.rule;
        evaColumns = Array.isArray(ruleObj.evaColumns)
            ? ruleObj.evaColumns
            : Object.values(ruleObj.evaColumns || {});
    } catch (err) {
        console.warn('Rule field parse failed', err);
        return '-';
    }

    if (!Array.isArray(evaColumns)) return '-';

    const names = columnName.split(',').map(n => n.trim());
    const labels = names.map(name => {
        const match = evaColumns.find(col => col.name === name);
        return match?.label || name;
    });

    return labels.join(' , ');
}

const loadChartWithData = (data = []) => {
    let { title = [], value = [] } = data;
    if (!chartInstance && chartRef.value) {
        chartInstance = echarts.init(chartRef.value);
    }

    const range = Number(selectedRange.value);
    const dateList = Array.from({ length: range }, (_, i) =>
        moment().subtract(range - i - 1, 'days').format('MM-DD')
    );

    const maxValue = Math.max(...value, 0);
    const minYMax = 30;
    const yMax = Math.max(minYMax, Math.ceil(maxValue / 5) * 5);

    const option = {
        legend: {
            data: [td('common.qualityTrends')],
            left: 'center',
        },
        tooltip: { trigger: 'axis' },
        xAxis: {
            type: 'category',
            data: title,
            axisTick: { show: false },
            axisLine: {
                lineStyle: { color: 'rgba(0,0,0,0.15)' }
            },
            axisLabel: {
                margin: 14,
                fontSize: 12,
                color: 'rgba(0,0,0,0.65)',
                fontFamily: 'PingFangSC, PingFang SC',
            }
        },
        yAxis: {
            type: 'value',
            min: 0,
            max: yMax,
            interval: 5,
            nameTextStyle: {
                color: 'rgba(0,0,0,0.85)',
                fontSize: 14,
                padding: [0, 0, 10, -18],
                fontFamily: 'PingFangSC, PingFang SC',
            },
            axisLine: {
                lineStyle: { color: 'rgba(0,0,0,0.15)' }
            },
            axisLabel: {
                fontSize: 12,
                color: 'rgba(0,0,0,0.65)',
                fontFamily: 'PingFangSC, PingFang SC',
            }
        },
        grid: { left: '3%', right: '4%', bottom: '0%', containLabel: true },
        series: [{
            name: td('common.qualityTrends'),
            type: 'line',
            data: value,
            symbolSize: 8,
            itemStyle: {
                color: '#427afd',
                borderColor: '#427afd',
                borderWidth: 1
            },
            lineStyle: {
                color: '#5285fd',
                width: 2
            },
            areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: 'rgba(204, 220, 254, 1)' },
                    { offset: 1, color: 'rgba(204, 220, 254, 0)' }
                ])
            }
        }]
    };

    chartInstance.setOption(option);
};

// Score and quality dimension summary
// Score and quality dimension summary
const loadScoreAndSummary = async (id) => {
    try {
        const res = await statisticsEvaluateOne(id);
        const result = res?.data || [];

        // Build dimension mapping for quick lookup
        const resultMap = result.reduce((map, item) => {
            map[item.dimensionType] = item;
            return map;
        }, {});

        summaryList.value = att_rule_audit_q_dimension.value.map(dim => {
            return resultMap[dim.value] || {
                dimensionType: dim.value,
                succesTotal: 0,
                proportion: 0,
                trendType: '-1',
            };
        });
    } catch (err) {
        console.warn('Score/dimension summary failed', err);
    }
};
// Rule list
const loadRuleTable = async (id) => {
    try {
        const res = await statisticsEvaluateTable(id);
        if (res.data && Array.isArray(res.data)) {
            ruleList.value = res.data.map(item => {
                return {
                    ...item,
                    columnLabel: getLabelsByColumnName(item, item.columnName)
                };
            });
        } else {
            ruleList.value = [];
        }
    } catch (err) {
        console.warn('Rule list failed', err);
    }
};

// Line chart data
const loadTrendChart = async (id) => {
    try {
        const range = Number(selectedRange.value);
        const today = moment().format('YYYY-MM-DD');
        const oldDate = moment().subtract(Number(selectedRange.value), 'days').format('YYYY-MM-DD');
        const type = selectedRange.value === '7' ? 0 : selectedRange.value === '15' ? 1 : 2;
        const res = await statisticsEvaluateTow({ id, deDate: today, oldDate, type });
        console.log("🚀 ~ loadTrendChart ~ res:", res)

        loadChartWithData(res?.data || []);
    } catch (err) {
        console.warn('Line chart data failed', err);
    }
};

// Watch language changes, re-render charts
watch(locale, () => {
    if (chartInstance) {
        chartInstance.dispose();
        chartInstance = null;
    }
    const id = route.query.id || 'default';
    loadTrendChart(id);
});

//
const fetchData = async (id) => {
    loading.value = true;
    await Promise.all([
        loadScoreAndSummary(id),
        loadRuleTable(id),
        loadTrendChart(id)
    ]);
    loading.value = false;
};

const onRangeChange = () => {
    const id = route.query.id || 'default';
    loadTrendChart(id)
};

const handleResize = () => {
    chartInstance?.resize();
};

onMounted(() => {
    const id = route.query.id || 'default';
    overallScore.value = route.query.score
    fetchData(id);
    window.addEventListener('resize', handleResize);
});

onBeforeUnmount(() => {
    window.removeEventListener('resize', handleResize);
});

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
const sharedTableRef2 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns2 = computed(() => reactive([
  {
    label: unref(td)('da.qualityTaskLog.detail.evaluationName'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    formatter: (row) => (getEvaluateName(row)),
  },
  {
    label: unref(td)('da.qualityTaskLog.detail.dbName'),
    align: "center",
    prop: "datasourceName",
    showOverflowTooltip: {effect: 'light'},
    formatter: formatTableCell,
  },
  {
    label: unref(td)('da.qualityTaskLog.detail.fieldInfo'),
    align: "center",
    prop: "columnLabel",
    showOverflowTooltip: {effect: 'light'},
    formatter: formatTableCell,
  },
  {
    label: unref(td)('da.qualityTaskLog.detail.qualityDimension'),
    align: "center",
    columnKey: "dimensionType",
    showOverflowTooltip: {effect: 'light'},
    slot: "dictDimensionType2",
  },
  {
    label: unref(td)('da.qualityTaskLog.detail.inspectionName'),
    align: "center",
    prop: "ruleName",
    showOverflowTooltip: {effect: 'light'},
    formatter: formatTableCell,
  },
  {
    label: unref(td)('da.qualityTaskLog.detail.problemDataRatio'),
    align: "center",
    showOverflowTooltip: {effect: 'light'},
    columnKey: "proportion",
    formatter: (row) => ((row.problemTotal != -1 && row.problemTotal != null)
                                          ? `${row.problemTotal} /${unref(td)('da.qualityTaskLog.detail.problemTotalUnit')} ${row.proportion ?? '-'}%`
                                          : '-'),
  },
  {
    label: unref(td)('common.texts.operation'),
    fixed: "right",
    width: 190,
    align: "center",
    slot: "actions",
    minWidth: 190,
  }
]));
</script>

<style lang="scss" scoped>
.top-section {
    margin-bottom: var(--qt-space-5);
}

.echart-container {
    height: 100%;
    width: 100%;
}

.border-item {
    width: 100%;
    background: var(--qt-surface-background);
    border-radius: var(--qt-radius-small);

    .border-item-head {
        height: 50px;
        padding: 0 var(--qt-space-5);
        display: flex;
        justify-content: space-between;
        align-items: center;
        border-bottom: 1px solid #e8e8e8;

        .head-title {
            font-size: 16px;
            font-weight: var(--qt-font-weight-medium);
            display: flex;
            align-items: center;

            &::before {
                content: "";
                display: inline-block;
                width: 3px;
                height: 20px;
                background: var(--qt-primary);
                margin-right: 10px;
                border-radius: var(--qt-radius-small);
            }
        }
    }

    .border-item-body {
        height: 360px;
        padding: 10px var(--qt-space-5);
        background-color: var(--qt-surface-background);
    }
}

.overall-score {
    display: flex;
    justify-content: center;
    align-items: center;
    font-size: 16px;
    margin-bottom: 10px;

    .score {
        font-size: 24px;
        font-weight: var(--qt-font-weight-bold);
        margin-left: var(--qt-space-2);
    }
}

.score-high {
    color: #16a34a;
    ;
}

.score-medium {
    color: #faad14;
}

.score-low {
    color: #f5222d;
}

.score-null {
    color: #999;
}
</style>
