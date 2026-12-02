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
  <div class="collect-instance" v-loading="store.loading">
    <qt-wrap
      :columns="tableStroe.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="tableStroe">
        <template #table-count="{ row }">
          {{ row.totalCount }}（{{ td("common.texts.success") }}
          {{ row.successCount }}，{{ td("mc.task.structured.fail") }}
          {{ row.failCount }}）
        </template>

        <template #change-count="{ row }">
          {{ td("mc.task.structured.add") }} {{ row.addCount }}，{{
            td("mc.task.structured.delete")
          }}
          {{ row.delCount }}，{{ td("mc.task.structured.change") }}
          {{ row.updateCount }}
        </template>

        <template #date-range="{ row }">
          {{ row.startTime }} ~ {{ row.endTime }}
        </template>

        <template #handle="{ row }">
          <el-button
            link
            type="primary"
            icon="View"
            @click="handleViewClick(row)"
            v-hasPermi="['mc:instance:structured:log:view']"
          >
            {{ td("mc.task.structured.viewLog") }}
          </el-button>
          <el-button
            link
            type="warning"
            icon="Download"
            @click="handleDownloadClick(row)"
            v-hasPermi="['mc:instance:structured:log:download']"
          >
            {{ td("mc.task.structured.downloadLog") }}
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <LogDialog v-model="dialog.open" v-bind="dialog" />
  </div>
</template>

<script setup name="CollectInstance">
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();
import { listTaskInstance } from "@/api/mc/task/taskInstance";
import { getTaskInstanceLog } from "@/api/mc/task/taskInstanceLog";
import LogDialog from "@/components/LogDialog/index.vue";
import { getCurrentInstance, reactive } from "vue";

const { proxy } = getCurrentInstance();

const props = defineProps({
  detail: {
    type: Object,
    required: true,
  },
});

const store = reactive({
  loading: false,
});

const tableStroe = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      border: true,
      rowKey: "dictId",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    {
      label: td("common.texts.number"),
      prop: "id",
      width: 60,
    },
    {
      label: td("mc.task.structured.collectionScope"),
      prop: "collectionScope",
      dict: "mc_collect_scope",
      width: 120,
    },
    {
      label: td("mc.task.structured.collectTableCount"),
      slot: "table-count",
      minWidth: 240,
      showOverflowTooltip: {
        effect: "light",
      },
    },
    {
      label: td("mc.task.structured.changeCount"),
      slot: "change-count",
      minWidth: 240,
      showOverflowTooltip: {
        effect: "light",
      },
    },
    {
      label: td("mc.task.structured.runStatus"),
      prop: "status",
      dict: "mc_task_instance_status",
      width: 90,
    },
    {
      label: td("mc.task.structured.failCause"),
      prop: "failCause",
      minWidth: 240,
      showOverflowTooltip: {
        effect: "light",
      },
    },
    {
      label: td("mc.task.structured.collectDuration"),
      prop: "duration",
      width: 120,
    },
    {
      label: td("mc.task.structured.collectTimeRange"),
      slot: "date-range",
      width: 340,
      showOverflowTooltip: {
        effect: "light",
      },
    },
    {
      label: td("common.texts.operation"),
      slot: "handle",
      width: 220,
      fixed: "right",
    },
  ],
  func: listTaskInstance,
  params: {
    taskId: props.detail.id,
  },
});

const dialog = reactive({
  open: false,
  content: "",
});

function handleViewClick(row) {
  store.loading = true;
  getTaskInstanceLog(row.id).then((res) => {
    dialog.content = res.data?.logContent || td("common.noLog");
    store.loading = false;
    dialog.open = true;
  });
}

// Download log
function handleDownloadClick(row) {
  store.loading = true;
  getTaskInstanceLog(row.id).then((res) => {
    const content = res.data?.logContent || td("common.noLog");
    const taskName = props.detail.name || "task";
    const instanceId = String(row.id).replace(/[^\w\-]/g, "_");
    const fileName = td("mc.instance.structured.logFileName", {
      name: taskName,
      id: instanceId,
    });
    proxy.downloadContent(content, fileName);
    store.loading = false;
  });
}
</script>
