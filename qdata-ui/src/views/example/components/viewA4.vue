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
    <dp-main>
        <template #header>
            <qt-search-bar
              :params="params"
              ref="realForm"
            >
              <template #fields>
                <el-form-item label="年份：" prop="years">
                    <el-dropdown trigger="click" placement="bottom-start" :hide-on-click="false">
                        <el-input style="width: 120px" v-model="params.years" readonly></el-input>
                        <template #dropdown>
                            <el-checkbox-group v-model="params.years" style="width: 120px">
                                <el-dropdown-item
                                    v-for="(item, index) in yearsOptions"
                                    :key="index"
                                >
                                    <el-checkbox :value="item.label" style="width: 100%">
                                        {{ item.label }}
                                    </el-checkbox>
                                </el-dropdown-item>
                            </el-checkbox-group>
                        </template>
                    </el-dropdown>
                </el-form-item>
                <el-form-item label="时段选择：" prop="avgTypeId">
                    <el-select style="width: 80px" v-model="params.avgTypeId" placeholder="请选择">
                        <el-option
                          v-for="item in avgTypeIdOptions"
                          :key="item.value"
                          :label="item.label"
                          :value="item.value"
                        >
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="极值类型" prop="sizeType">
                    <el-radio-group v-model="params.sizeType">
                        <el-radio value="极大值">极大值</el-radio>
                        <el-radio value="极小值">极小值</el-radio>
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="图表类型" prop="chartType">
                    <el-radio-group v-model="params.chartType">
                        <el-radio value="bar">柱状图</el-radio>
                        <el-radio value="line">折线图</el-radio>
                    </el-radio-group>
                </el-form-item>
              </template>
              <template #actions>
                <el-form-item>
                    <el-button type="primary" :icon="Search" @click="getChartData">
                        {{ t('common.button.query') }}
                    </el-button>
                </el-form-item>
              </template>
            </qt-search-bar>
        </template>
        <dp-shrink width="600px" placement="right" @change="handleShrinkChange">
            <template #flex>
                <div class="flex-content">
                    <qt-wrap class="example-table"
                      :table-ref="sharedTableRef1"
                      :config="{ fullContent: false, actions: { show: false } }"
                    >
                      <qt-table
                        ref="sharedTableRef1"
                        :columns="tableColumn.map((column) => ({ ...column, label: column.unit ? column.label + column.unit : column.label }))"
                        :func="(params) => getTableData(params).then((rows) => ({ data: { rows } }))"
                        :config="{ notPagination: true }"
                      >

                      </qt-table>
                    </qt-wrap>
                </div>
            </template>

            <dp-chart-a
              ref="dpChartARef"
              title="极大值折线图"
              :xData="dpChartAXData"
              :yData="dpChartAYData"
            />
        </dp-shrink>
    </dp-main>
</template>

<script setup name="DetailPopResViewA4">
import { useI18n } from 'vue-i18n'
import { Search } from '@element-plus/icons-vue';

const { t } = useI18n();
const params = ref({
        avgTypeId: '1',
        years: ['2024', '2023'],
        sizeType: '极大值',
        chartType: 'line'
    });

    const yearsOptions = [
        {
            label: '2024'
        },
        {
            label: '2023'
        },
        {
            label: '2022'
        },
        {
            label: '2021'
        },
        {
            label: '2020'
        },
        {
            label: '2019'
        }
    ];

    const avgTypeIdOptions = [
        {
            value: '1',
            label: '日'
        },
        {
            value: '4',
            label: '旬'
        },
        {
            value: '5',
            label: '月'
        },
        {
            value: '6',
            label: '年'
        }
    ];

    const tableColumnConfig = {
        极大值: [
            {
                prop: 'htrz',
                label: '最高水位',
                width: '120',
                unit: '(m)'
            },
            {
                prop: 'htrzTm',
                label: '发生时间'
            },
            {
                prop: 'mxW',
                label: '最大蓄水量',
                unit: '(10⁶m³)'
            },
            {
                prop: 'mxWTm',
                label: '发生时间'
            }
        ],

        极小值: [
            {
                prop: 'ltrz',
                label: '最低水位',
                unit: '(m)',
                width: '120'
            },
            {
                prop: 'ltrzTm',
                label: '发生时间'
            },
            {
                prop: 'mnW',
                label: '最小蓄水量',
                unit: '(10⁶m³)'
            },
            {
                prop: 'mnWTm',
                label: '发生时间'
            }
        ]
    };

    // el-table dynamic header
    const tableColumn = ref([]);
    watchEffect(() => {
        tableColumn.value = tableColumnConfig[params.value.sizeType];
    });
    function getTableData() {
        return new Promise((resolve) => {
            setTimeout(() => {
                const data = [];
                for (let i = 0; i < 23; i++) {
                    data.push({
                        htrz: i,
                        ltrz: i
                    });
                }
                resolve(data);
            }, 2000);
        });
    }

    const dpChartARef = ref(null);
    const dpChartAXData = ref([]);
    const dpChartAYData = ref([]);
    function getChartData() {
        setTimeout(() => {
            dpChartAXData.value = ['x0', 'x1', 'x2', 'x3', 'x4'];
            dpChartAYData.value = [
                {
                    name: `2023`,
                    data: [150, 230, 224, 218, 135],
                    barWidth: 10,
                    type: params.value.chartType
                },
                {
                    name: `2024`,
                    data: [220, 182, 191, 234, 290],
                    barWidth: 10,
                    type: params.value.chartType
                }
            ];
            const { chartOptions } = dpChartARef.value.useDpChartA();
            const isLine = params.value.chartType == 'line';
            chartOptions.value.xAxis.boundaryGap = !isLine ? true : false;
            chartOptions.value.yAxis.max = function (value, maxValue) {
                if (value.max === value.min) {
                    return parseFloat((value.max + value.max + 0.1).toFixed(1)); // smaller increments
                }
                let maxN = value.max + (value.max - value.min) * 0.1 + 0.1; // smaller increments
                if (maxValue) {
                    if (maxN < maxValue) {
                        maxN = maxValue + 1; // Smaller correction value
                    }
                }
                return parseFloat(maxN.toFixed(1));
            };
            chartOptions.value.yAxis.min = function (value, minValue) {
                if (value.max === value.min) {
                    let minN1 = value.min - value.min * 0.1; // smaller increments
                    if (minN1 < 0) {
                        return 0;
                    } else {
                        return parseFloat(minN1.toFixed(1));
                    }
                }
                let minN = value.min - (value.max - value.min) * 0.1; // smaller increments
                if (minN < 0) {
                    return 0;
                } else {
                    if (minValue) {
                        if (minN > minValue) {
                            minN = minValue - 1; // Smaller correction value
                        }
                    }
                    return parseFloat(minN.toFixed(1));
                }
            };
            dpChartARef.value.updateEcharts();
        }, 1000);
    }
    getChartData();

    function handleShrinkChange(e) {
        console.log("Collapse area state changed", e);
        setTimeout(() => {
            dpChartARef.value.resize();
        }, 300);
    }

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);
</script>
