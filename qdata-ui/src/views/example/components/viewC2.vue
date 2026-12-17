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
                <el-form-item label="监测点：" prop="startDate">
                    <el-select v-model="params.jcd" placeholder="全部监测点" style="width: 120px">
                        <el-option
                          v-for="(item, index) in jcdOptions"
                          :key="index"
                          :label="item"
                          :value="item"
                        >
                        </el-option>
                    </el-select>
                </el-form-item>
                <el-form-item label="开始时间：" prop="startDate">
                    <el-date-picker
                      v-model="params.startDate"
                      type="date"
                      value-format="YYYY-MM-DD"
                      placeholder="开始时间"
                      :clearable="false"
                      style="width: 140px"
                    >
                    </el-date-picker>
                </el-form-item>
                <el-form-item label="结束时间：" prop="endDate">
                    <el-date-picker
                      v-model="params.endDate"
                      type="date"
                      value-format="YYYY-MM-DD"
                      placeholder="结束时间"
                      :clearable="false"
                      style="width: 140px"
                    >
                    </el-date-picker>
                </el-form-item>
              </template>
              <template #actions>
                <el-form-item>
                    <el-button @click="handleExampleQuery" type="primary" :icon="Search"> {{ t('common.button.query') }} </el-button>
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
              title="测压管过程线"
              :xData="dpChartAXData"
              :yData="dpChartAYData"
            />
        </dp-shrink>
    </dp-main>
</template>

<script setup name="DetailPopResViewC2">
import { useI18n } from 'vue-i18n'
import { Search } from '@element-plus/icons-vue';
    import moment from 'moment';

const { t } = useI18n();
const params = ref({
        jcd: '',
        startDate: moment().subtract(7, 'days').format('YYYY-MM-DD'),
        endDate: moment().format('YYYY-MM-DD')
    });

    const jcdOptions = ref(['WY01', 'WY02', 'WY03', 'WY04']);

    const tableColumn = ref([
        {
            prop: 'MPCD',
            label: '测点编号'
        },
        {
            prop: 'MSTM',
            label: '时间'
        },
        {
            prop: 'TM',
            label: '温度',
            unit: '(℃)'
        },
        {
            prop: 'OFAX',
            label: '坝轴距'
        },
        {
            prop: 'DVCD',
            label: '仪器编号'
        },
        {
            prop: 'PZTBWL',
            label: '测压管水位'
        }
    ]);

    function getTableData() {
        return new Promise((resolve) => {
            setTimeout(() => {
                const data = [];
                for (let i = 0; i < 23; i++) {
                    data.push({
                        tm1: i,
                        tm: '2024-10-21 08:00:00',
                        rz: 863.2,
                        inq: 0,
                        otq: undefined,
                        w: 100 + i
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
                    type: 'line'
                },
                {
                    name: `2024`,
                    data: [220, 182, 191, 234, 290],
                    barWidth: 10,
                    type: 'line'
                }
            ];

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

function handleExampleQuery() {
  sharedTableRef1.value?.resetQuery();
}
</script>
