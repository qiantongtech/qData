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
    <el-table
      stripe
      height="380px"
      v-loading="loading"
      :data="jobLogList"
      :default-sort="defaultSort"
      @sort-change="handleSortChange"
    >
      <el-table-column
        :label="td('common.texts.number')"
        align="center"
        prop="id"
        width="80"
      />
      <el-table-column
        :label="td('da.qualityTaskLog.columnLabels.taskName')"
        align="center"
        prop="name"
      >
        <template #default="scope">
          {{ scope.row.name || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('da.qualityTaskLog.columnLabels.qualityScore')"
        align="center"
        prop="score"
        width="80"
      >
        <template #default="scope">
          {{ scope.row.score || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('da.qualityTaskLog.columnLabels.executionStatus')"
        align="center"
        prop="successFlag"
      >
        <template #default="scope">
          <dict-tag
            :options="quality_log_success_flag"
            :value="scope.row.successFlag"
          />
        </template>
      </el-table-column>
      <el-table-column
        :label="td('da.qualityTaskLog.columnLabels.problemData')"
        align="center"
        prop="problemData"
      >
        <template #default="scope">
          {{ scope.row.problemData || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        :label="td('da.qualityTaskLog.columnLabels.startTime')"
        align="center"
        prop="startTime"
        width="160"
        sortable="custom"
        column-key="start_time"
        :sort-orders="['descending', 'ascending']"
      >
        <template #default="scope">
          <span>{{
            parseTime(scope.row.startTime, "{y}-{m}-{d} {h}:{i}")
          }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="td('da.qualityTaskLog.columnLabels.endTime')"
        align="center"
        prop="endTime"
        width="160"
        sortable="custom"
        column-key="end_time"
        :sort-orders="['descending', 'ascending']"
      >
        <template #default="scope">
          <span>{{ parseTime(scope.row.endTime, "{y}-{m}-{d} {h}:{i}") }}</span>
        </template>
      </el-table-column>
      <el-table-column
        :label="td('common.texts.operation')"
        align="center"
        class-name="small-padding fixed-width"
        fixed="right"
        width="200"
      >
        <template #default="scope">
          <el-button
            link
            type="primary"
            icon="View"
            @click="logDetailCatList(scope.row)"
            v-hasPermi="['monitor:job:query']"
            >{{ td("da.qualityTask.instanceComponent.view") }}</el-button
          >
          <!-- <el-button link type="warning" @click="handleExport(scope.row)" @mousedown="(e) => e.preventDefault()">
            <i class="iconfont-mini icon-download-line mr5"></i>Download
          </el-button> -->
          <el-button
            link
            type="primary"
            icon="view"
            @click="
              routeTo('/da/quality/qualityTaskLog/detail', {
                ...scope.row,
                info: true,
              })
            "
            >{{ td("common.button.details") }}</el-button
          >
        </template>
      </el-table-column>

      <template #empty>
        <div class="emptyBg">
          <img src="@/assets/images/system/no_data/empty-nodata.png" alt="" />
          <p>{{ td("common.noData") }}</p>
        </div>
      </template>
    </el-table>
    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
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
const { sys_common_status, sys_job_group, quality_log_success_flag } =
  proxy.useDict(
    "sys_common_status",
    "sys_job_group",
    "quality_log_success_flag"
  );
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
  } catch (error) {}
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
</script>
