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
        <dp-shrink width="600px" placement="right" @change="handleShrinkChange">
            <template #flex>
                <div class="flex-content">
                    <div class="dp-main--h3">库容数据</div>
                    <qt-wrap class="example-table"
                      :table-ref="sharedTableRef1"
                      :config="{ fullContent: false, actions: { show: false } }"
                    >
                      <qt-table
                        ref="sharedTableRef1"
                        :columns="tableColumn.map((column) => ({ ...column, label: column.unit ? column.label + column.unit : column.label }))"
                        :func="(params) => getTableData(params).then((rows) => ({ data: { rows } }))"
                        :pageSize="14"
                        :config="{ notPagination: true }"
                      >

                      </qt-table>
                    </qt-wrap>
                </div>
            </template>

            <dp-chart-a
              ref="dpChartARef"
              title="库容曲线"
              :xData="dpChartAXData"
              :yData="dpChartAYData"
            />
        </dp-shrink>
    </dp-main>
</template>

<script setup name="DetailPopResViewD">

    const tableColumn = ref([
        {
            prop: 'rz',
            label: '库水位',
            unit: '(m)'
        },
        {
            prop: 'w',
            label: '蓄水量',
            unit: '(10⁶m³)'
        }
    ]);

    function getTableData() {
        return new Promise((resolve) => {
            setTimeout(() => {
                const data = [];
                for (let i = 0; i < 23; i++) {
                    data.push({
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
                    name: `库水位`,
                    data: [220, 182, 191, 234, 290],
                    barWidth: 10,
                    type: 'line',
                    smooth: true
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
</script>
