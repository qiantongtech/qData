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
      <el-col :span="12" class="card-box">
        <el-card>
          <template #header><Cpu style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">CPU</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <qt-wrap
              :columns="tableColumns" :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns"
                :data="monitorTableRows1"
                :refresh="getList"
              >

              </qt-table>
            </qt-wrap>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12" class="card-box">
        <el-card>
          <template #header><Tickets style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.server.memory') }}</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <qt-wrap
              :columns="tableColumns2" :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns2"
                :data="monitorTableRows2"
                :refresh="getList"
              >
                <template #memory="{ row }"><span :class="row.memoryClass">{{ row.memory }}</span></template>
                <template #jvm="{ row }"><span :class="row.jvmClass">{{ row.jvm }}</span></template>
              </qt-table>
            </qt-wrap>
          </div>
        </el-card>
      </el-col>

      <el-col :span="24" class="card-box">
        <el-card>
          <template #header><Monitor style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.server.serverInfo') }}</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <qt-wrap
              :columns="tableColumns3" :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns3"
                :data="monitorTableRows3"
                :refresh="getList"
                :show-header="false"
              >

              </qt-table>
            </qt-wrap>
          </div>
        </el-card>
      </el-col>

      <el-col :span="24" class="card-box">
        <el-card>
          <template #header><CoffeeCup style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.server.jvmInfo') }}</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <qt-wrap
              :columns="tableColumns4" :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns4"
                :data="monitorTableRows4"
                :refresh="getList"
                :show-header="false"
                :span-method="({ row, columnIndex }) => [row.spans[columnIndex] ? 1 : 0, row.spans[columnIndex]]"
              >

              </qt-table>
            </qt-wrap>
          </div>
        </el-card>
      </el-col>

      <el-col :span="24" class="card-box bottom">
        <el-card>
          <template #header><MessageBox style="width: 1em; height: 1em; vertical-align: middle;" /> <span style="vertical-align: middle;">{{ td('sys.monitor.server.diskStatus') }}</span></template>
          <div class="el-table el-table--enable-row-hover el-table--medium">
            <qt-wrap
              :columns="tableColumns5" :config="{ fullContent: false, actions: { show: false } }"
            >
              <qt-table
                :columns="tableColumns5"
                :data="server.sysFiles || []"
                :refresh="getList"
              >
                <template #usage="{ row }"><div  :class="{'text-danger': row.usage > 80}">{{ row.usage }}%</div></template>
              </qt-table>
            </qt-wrap>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { getServer } from '@/api/system/monitor/server.js'
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const server = ref([]);
const { proxy } = getCurrentInstance();

function getList() {
  proxy.$modal.loading(td('sys.monitor.server.loadingMsg'));
  getServer().then(response => {
    server.value = response.data;
    proxy.$modal.closeLoading();
  });
}

getList();

const monitorTableRows1 = computed(() => [
  { label: (td('sys.monitor.server.cores')), value: (server.value.cpu) ? ((server.value.cpu.cpuNum)) : '' },
  { label: (td('sys.monitor.server.userUsage')), value: (server.value.cpu) ? ((server.value.cpu.used) + '%') : '' },
  { label: (td('sys.monitor.server.systemUsage')), value: (server.value.cpu) ? ((server.value.cpu.sys) + '%') : '' },
  { label: (td('sys.monitor.server.idleRate')), value: (server.value.cpu) ? ((server.value.cpu.free) + '%') : '' }
]);

const monitorTableRows2 = computed(() => [
  { label: (td('sys.monitor.server.totalMemory')), memory: (server.value.mem) ? ((server.value.mem.total) + 'G') : '', jvm: (server.value.jvm) ? ((server.value.jvm.total) + 'M') : '' },
  { label: (td('sys.monitor.server.usedMemory')), memory: (server.value.mem) ? ((server.value.mem.used) + 'G') : '', jvm: (server.value.jvm) ? ((server.value.jvm.used) + 'M') : '' },
  { label: (td('sys.monitor.server.freeMemory')), memory: (server.value.mem) ? ((server.value.mem.free) + 'G') : '', jvm: (server.value.jvm) ? ((server.value.jvm.free) + 'M') : '' },
  { label: (td('sys.monitor.server.usageRate')), memory: (server.value.mem) ? ((server.value.mem.usage) + '%') : '', memoryClass: (server.value.mem) ? ({'text-danger': server.value.mem.usage > 80}) : {}, jvm: (server.value.jvm) ? ((server.value.jvm.usage) + '%') : '', jvmClass: (server.value.jvm) ? ({'text-danger': server.value.jvm.usage > 80}) : {} }
]);

const monitorTableRows3 = computed(() => [
  { label: (td('sys.monitor.server.serverName')), value: (server.value.sys) ? ((server.value.sys.computerName)) : '', secondLabel: (td('sys.monitor.server.os')), secondValue: (server.value.sys) ? ((server.value.sys.osName)) : '', spans: [1, 1, 1, 1] },
  { label: (td('sys.monitor.server.serverIp')), value: (server.value.sys) ? ((server.value.sys.computerIp)) : '', secondLabel: (td('sys.monitor.server.systemArch')), secondValue: (server.value.sys) ? ((server.value.sys.osArch)) : '', spans: [1, 1, 1, 1] }
]);

const monitorTableRows4 = computed(() => [
  { label: (td('sys.monitor.server.javaName')), value: (server.value.jvm) ? ((server.value.jvm.name)) : '', secondLabel: (td('sys.monitor.server.javaVersion')), secondValue: (server.value.jvm) ? ((server.value.jvm.version)) : '', spans: [1, 1, 1, 1] },
  { label: (td('sys.monitor.server.startTime')), value: (server.value.jvm) ? ((server.value.jvm.startTime)) : '', secondLabel: (td('sys.monitor.server.runTime')), secondValue: (server.value.jvm) ? ((server.value.jvm.runTime)) : '', spans: [1, 1, 1, 1] },
  { label: (td('sys.monitor.server.installPath')), value: (server.value.jvm) ? ((server.value.jvm.home)) : '', spans: [1, 3, 0, 0] },
  { label: (td('sys.monitor.server.projectPath')), value: (server.value.sys) ? ((server.value.sys.userDir)) : '', spans: [1, 3, 0, 0] },
  { label: (td('sys.monitor.server.runParam')), value: (server.value.jvm) ? ((server.value.jvm.inputArgs)) : '', spans: [1, 3, 0, 0] }
]);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    prop: "label",
    label: (unref(td)('sys.monitor.server.property')),
  },
  {
    prop: "value",
    label: (unref(td)('sys.monitor.server.value')),
  }
]));

const tableColumns2 = computed(() => reactive([
  {
    prop: "label",
    label: (unref(td)('sys.monitor.server.property')),
  },
  {
    label: (unref(td)('sys.monitor.server.memory')),
    columnKey: "memory",
    slot: "memory",
  },
  {
    label: 'JVM',
    columnKey: "jvm",
    slot: "jvm",
  }
]));

const tableColumns3 = computed(() => reactive([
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
  }
]));

const tableColumns4 = computed(() => reactive([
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
  }
]));

const tableColumns5 = computed(() => reactive([
  {
    label: (unref(td)('sys.monitor.server.diskPath')),
    prop: "dirName",
  },
  {
    label: (unref(td)('sys.monitor.server.fileSystem')),
    prop: "sysTypeName",
  },
  {
    label: (unref(td)('sys.monitor.server.diskType')),
    prop: "typeName",
  },
  {
    label: (unref(td)('sys.monitor.server.totalSize')),
    prop: "total",
  },
  {
    label: (unref(td)('sys.monitor.server.availableSize')),
    prop: "free",
  },
  {
    label: (unref(td)('sys.monitor.server.usedSize')),
    prop: "used",
  },
  {
    label: (unref(td)('sys.monitor.server.usedPercent')),
    columnKey: "usage",
    slot: "usage",
  }
]));
</script>

<style lang="scss" scoped>
.bottom {
  margin-bottom: 0;
}
</style>
