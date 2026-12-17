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
  <div class="app-container">
    <el-row :gutter="15">
      <el-col :span="24" class="card-box">
        <el-card>
          <template #header><Monitor style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.cache.basicInfo') }}</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <qt-wrap
              :columns="tableColumns" :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns"
                :data="monitorTableRows1"
                :refresh="getList"
                :show-header="false"
              >

              </qt-table>
            </qt-wrap>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12" class="card-box bottom">
        <el-card>
          <template #header><PieChart style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.cache.commandStats') }}</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <div ref="commandstats" style="height: 420px" />
          </div>
        </el-card>
      </el-col>

      <el-col :span="12" class="card-box bottom">
        <el-card>
          <template #header><Odometer style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.cache.memoryInfo') }}</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <div ref="usedmemory" style="height: 420px" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="Cache">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';

import { getCache } from '@/api/system/monitor/cache.js';

import * as echarts from 'echarts';

import useDefaultLang from "@/composables/useDefaultLang";

const { td, locale } = useDefaultLang();

const cache = ref([]);
const commandstats = ref(null);
const usedmemory = ref(null);
const { proxy } = getCurrentInstance();

let commandstatsIntance = null;
let usedmemoryInstance = null;

function getList() {
  proxy.$modal.loading(td('sys.monitor.cache.loadingMsg'));
  getCache().then(response => {
    proxy.$modal.closeLoading();
    cache.value = response.data;

    initCharts(response.data);

    window.addEventListener("resize", () => {
      commandstatsIntance?.resize();
      usedmemoryInstance?.resize();
    });
  })
}

function initCharts(data) {
  // Destroy old instance
  if (commandstatsIntance) {
    commandstatsIntance.dispose();
    commandstatsIntance = null;
  }
  if (usedmemoryInstance) {
    usedmemoryInstance.dispose();
    usedmemoryInstance = null;
  }

  commandstatsIntance = echarts.init(commandstats.value, "macarons");
  commandstatsIntance.setOption({
    tooltip: {
      trigger: "item",
      formatter: "{a} <br/>{b} : {c} ({d}%)"
    },
    series: [
      {
        name: td('sys.monitor.cache.echarts.command'),
        type: "pie",
        roseType: "radius",
        radius: [15, 95],
        center: ["50%", "38%"],
        data: data.commandStats,
        animationEasing: "cubicInOut",
        animationDuration: 1000
      }
    ]
  });

  usedmemoryInstance = echarts.init(usedmemory.value, "macarons");
  usedmemoryInstance.setOption({
    tooltip: {
      formatter: "{b} <br/>{a} : " + cache.value.info.used_memory_human
    },
    series: [
      {
        name: td('sys.monitor.cache.echarts.peak'),
        type: "gauge",
        min: 0,
        max: 1000,
        detail: {
          formatter: cache.value.info.used_memory_human
        },
        data: [
          {
            value: parseFloat(cache.value.info.used_memory_human),
            name: td('sys.monitor.cache.echarts.memoryConsumption')
          }
        ]
      }
    ]
  });
}

// Monitor language changes and re-render charts
watch(locale, () => {
  if (cache.value && cache.value.info) {
    initCharts(cache.value);
  }
});

getList();

const monitorTableRows1 = computed(() => [
  { label: (td('sys.monitor.cache.redisVersion')), value: (cache.value.info) ? ((cache.value.info.redis_version)) : '', secondLabel: (td('sys.monitor.cache.runMode')), secondValue: (cache.value.info) ? ((cache.value.info.redis_mode == "standalone" ? td('sys.monitor.cache.standalone') : td('sys.monitor.cache.cluster'))) : '', thirdLabel: (td('sys.monitor.cache.port')), thirdValue: (cache.value.info) ? ((cache.value.info.tcp_port)) : '', fourthLabel: (td('sys.monitor.cache.clientCount')), fourthValue: (cache.value.info) ? ((cache.value.info.connected_clients)) : '' },
  { label: (td('sys.monitor.cache.runDays')), value: (cache.value.info) ? ((cache.value.info.uptime_in_days)) : '', secondLabel: (td('sys.monitor.cache.usedMemory')), secondValue: (cache.value.info) ? ((cache.value.info.used_memory_human)) : '', thirdLabel: (td('sys.monitor.cache.usedCpu')), thirdValue: (cache.value.info) ? ((parseFloat(cache.value.info.used_cpu_user_children).toFixed(2))) : '', fourthLabel: (td('sys.monitor.cache.memoryConfig')), fourthValue: (cache.value.info) ? ((cache.value.info.maxmemory_human)) : '' },
  { label: (td('sys.monitor.cache.aofEnabled')), value: (cache.value.info) ? ((cache.value.info.aof_enabled == "0" ? td('sys.monitor.cache.no') : td('sys.monitor.cache.yes'))) : '', secondLabel: (td('sys.monitor.cache.rdbSuccess')), secondValue: (cache.value.info) ? ((cache.value.info.rdb_last_bgsave_status)) : '', thirdLabel: (td('sys.monitor.cache.keyCount')), thirdValue: (cache.value.dbSize) ? ((cache.value.dbSize)) : '', fourthLabel: (td('sys.monitor.cache.network')), fourthValue: (cache.value.info) ? ((cache.value.info.instantaneous_input_kbps) + 'kps/' + (cache.value.info.instantaneous_output_kbps) + 'kps') : '' }
]);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    prop: "label",
  },
  {
    prop: "value",
  },
  {
    prop: "secondLabel",
  },
  {
    prop: "secondValue",
  },
  {
    prop: "thirdLabel",
  },
  {
    prop: "thirdValue",
  },
  {
    prop: "fourthLabel",
  },
  {
    prop: "fourthValue",
  }
]));
</script>

<style lang="scss" scoped>
.bottom {
  margin-bottom: 0;
}
</style>
