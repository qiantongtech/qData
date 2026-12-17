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
  <!-- Execution records list -->
  <el-dialog
    v-model="visibleDialog"
    draggable
    class="dialog"
    :title="title"
    style="width: 1200px"
    destroy-on-close
  >
    <qt-wrap
      :columns="tableColumns"
      :table-ref="sharedTableRef1"
      :config="{ fullContent: false, actions: { show: false } }"
    >
      <qt-table
        :columns="tableColumns"
        ref="sharedTableRef1"
        stripe
        height="380px"
        :loading="loading"
        :data="jobLogList"
        :default-sort="defaultSort"
        @sort-change="handleSortChange"
        :refresh="getList"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #actions="scope">
          <el-button
            link
            type="primary"
            icon="View"
            @click="logDetailCatList(scope.row)"
            v-hasPermi="['monitor:job:query']"
          >{{ td("da.qualityTask.instanceComponent.view") }}</el-button>
          <!-- <el-button link type="warning" @click="handleExport(scope.row)" @mousedown="(e) => e.preventDefault()">
            <i class="iconfont-mini icon-download-line mr5"></i>Download
          </el-button> -->
          <el-button
            link
            type="primary"
            icon="view"
            @click="
              routeTo('/dg/quality/qualityTaskLog/detail', {
                ...scope.row,
                info: true,
              })
            "
          >{{ td("common.button.details") }}</el-button>
        </template>
        <template #empty>
          <div class="empty-bg">
            <span class="empty-bg-image" aria-hidden="true"></span>
            <p>{{ td("common.noData") }}</p>
          </div>
        </template>

        <template #dictSuccessFlag="{ row }">
          <qt-dict-tag :options="quality_log_success_flag" :value="row.successFlag" />
        </template>
      </qt-table>
    </qt-wrap>

    <!-- <template #footer>
            <div style="text-align: right">
        <el-button @click="closeDialog">Close</el-button>
        <el-button type="primary" @click="saveData">Save</el-button>
        </div>
</template> -->
  </el-dialog>
  <!-- Schedule log details -->
  <el-dialog
    :title="td('da.qualityTask.instanceComponent.viewLogTitle')"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <div v-html="formattedText"></div>
    <!-- <template #footer>
            <div class="dialog-footer">
                <el-button @click="open = false">Close</el-button>
            </div>
        </template> -->
  </el-dialog>
</template>

<script setup>
import { defineProps, defineEmits, ref, computed, watch } from "vue";

import { useRoute, useRouter } from "vue-router";

import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const defaultSort = ref({ columnKey: "start_time", order: "desc" });
const { sys_common_status, sys_job_group } = proxy.useDict("sys_common_status", "sys_job_group");
import {
  listDppQualityLog,
  getDppQualityLog,
  delDppQualityLog,
  addDppQualityLog,
  updateDppQualityLog,
} from "@/api/da/quality/qualityTaskLog";
import { qualityLogLogDetailCat } from "@/api/da/quality/qualityTask";
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "" },
  data: { type: Object, default: () => ({}) },
});
const open = ref(false);
let form = ref();
let queryParams = ref({
  pageNum: 1,
  pageSize: 10,
  nodeId: undefined,
  taskId: undefined,
});
const formattedText = computed(() => {
  return form.value.logContent.replace(/\n/g, "<br>");
});
const router = useRouter();

/** Sort trigger event */
function handleSortChange({ column, prop, order }) {
  queryParams.value.orderByColumn = column?.columnKey || prop;
  queryParams.value.isAsc = column.order;
  getList();
}

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row?.id,
          info: row?.info,
          score: row.score,
        },
      });
    }
  }
}

async function logDetailCatList(row) {
  try {
    if (!row.path) {
      proxy.$message.warning(td("da.qualityTask.instanceComponent.noLogMsg"));
      return;
    }
    form.value = {};
    const response = await qualityLogLogDetailCat({ handleMsg: row.path });
    if (response && response.content) {
      form.value = response.content;
      open.value = true;
    }
  } catch (error) {
    // Keep the existing dialog state when the request fails.
  }
}

const total = ref(0);
const dateRange = ref([]);
let jobLogList = ref([]);
let loading = ref(false);
/** Query schedule log list */
function getList() {
  loading.value = true;
  queryParams.value.qualityId = props.data.id;
  listDppQualityLog({
    ...queryParams.value,
  }).then((response) => {
    jobLogList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
}
const emit = defineEmits(["update:visible", "confirm"]);

watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      getList();
    } else {
      jobLogList.value = [];
    }
  }
);

// Computed property for v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

// Method to close dialog
const closeDialog = () => {
  emit("update:visible", false);
};

// Method to save data
const saveData = () => {
  emit("confirm", localNode.value); // Submit local data to parent
  emit("update:visible", false);
};

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: unref(td)('common.texts.number'),
    align: "center",
    prop: "id",
    width: 80,
    minWidth: 80,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.taskName'),
    align: "center",
    prop: "name",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.qualityScore'),
    align: "center",
    prop: "score",
    width: 80,
    formatter: formatTableCell,
    minWidth: 80,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.executionStatus'),
    align: "center",
    columnKey: "successFlag",
    slot: "dictSuccessFlag",
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.problemData'),
    align: "center",
    prop: "problemData",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.startTime'),
    align: "center",
    prop: "startTime",
    width: 160,
    sortable: "custom",
    columnKey: "start_time",
    sortOrders: ['descending', 'ascending'],
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 160,
  },
  {
    label: unref(td)('da.qualityTaskLog.columnLabels.endTime'),
    align: "center",
    prop: "endTime",
    width: 160,
    sortable: "custom",
    columnKey: "end_time",
    sortOrders: ['descending', 'ascending'],
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 160,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 200,
    slot: "actions",
    minWidth: 200,
  }
]));

// Keep dictionary refs in the page while using configured table columns.
const { quality_log_success_flag } = getCurrentInstance().proxy.useDict("quality_log_success_flag");
</script>
