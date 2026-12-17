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
  <el-dialog
    v-model="visibleDialog"
    draggable
    class="dialog"
    title="运行实例"
    style="width: 1500px"
    destroy-on-close
  >
    <el-table
      stripe
      height="450px"
      v-loading="loading"
      :data="dppEtlTaskList"
      row-key="dataId"
      lazy
      :load="load"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column
        label="作业实例名称"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="left"
        prop="name"
        width="400"
      >
        <template #default="scope">
          {{ scope.row.name || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        label="任务名称"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="left"
        prop="taskName"
        width="300"
      >
        <template #default="scope">
          {{ scope.row.taskName || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        label="执行类型"
        width="100"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="left"
        prop="commandType"
      >
        <template #default="scope">
          <qt-dict-tag
            v-if="scope.row.dataType == '1' || scope.row.dataType == '5'"
            :options="dpp_etl_task_instance_command_type"
            :value="scope.row.commandType"
          />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column
        label="调度时间"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="center"
        prop="scheduleTime"
        width="160"
      >
        <template #default="scope">
          {{ scope.row.scheduleTime || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        label="开始时间"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="center"
        prop="startTime"
        width="160"
      >
        <template #default="scope">
          {{ scope.row.startTime || "-" }}
        </template>
      </el-table-column>
      <el-table-column
        label="结束时间"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="center"
        prop="endTime"
        width="160"
      >
        <template #default="scope">
          {{ scope.row.endTime || "-" }}
        </template>
      </el-table-column>

      <el-table-column
        label="运行时长"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="left"
        prop="duration"
        width="80"
      >
        <template #default="scope">
          {{ scope.row.duration || "-" }}
        </template>
      </el-table-column>

      <el-table-column
        label="运行次数"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="center"
        prop="runTimes"
        width="80"
      >
        <template #default="scope">
          {{ scope.row.runTimes || "-" }}
        </template>
      </el-table-column>

      <el-table-column
        label="执行状态"
        width="80"
        :show-overflow-tooltip="{ effect: 'light' }"
        align="center"
        fixed="right"
        prop="status"
      >
        <template #default="scope">
          <StatusTag size="small" :status="getStatusKey(scope.row)" />
        </template>
      </el-table-column>

      <el-table-column
        label="操作"
        header-align="center"
        class-name="small-padding fixed-width"
        fixed="right"
        width="180"
      >
        <template #default="scope">
          <!-- <el-button
            v-if="scope.row.dataType == '1'"
            :disabled="
              scope.row.status !== '7' &&
              scope.row.status !== '3' &&
              scope.row.status !== '6' &&
              scope.row.status !== '5'
            "
            link
            type="primary"
            @click="handleExecute(scope.row.id, 'REPEAT_RUNNING')"
          >
            <img
              src="@/assets/common/icons/svg/reload.svg"
              alt=""
              style="margin-right: 6px"
            />
            重跑
          </el-button> -->
          <el-button
            link
            type="primary"
            icon="View"
            @click="openJobLog(scope.row)"
          >
            查看日志
          </el-button>

          <el-button
            icon="Download"
            link
            type="warning"
            :loading="downloadLoading[scope.row.id]"
            @click="downloadLog(scope.row)"
            @mousedown="(e) => e.preventDefault()"
          >
            下载日志
          </el-button>
        </template>
      </el-table-column>
      <template #empty>
        <div class="emptyBg">
          <img
            src="@/assets/common/images/empty-state/empty-nodata.png"
            alt=""
          />
          <p>暂无记录</p>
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
  </el-dialog>
  <TaskLogDialog ref="taskLogDialogRef" />
</template>

<script setup>
import { listDppEtlTreeList, subNodeList } from "@/api/dpp/instance/job";
import TaskLogDialog from "@/views/dpp/components/logs/taskLog.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { syncRunStatus } from "@/utils/dpp/model.js";
const userStore = useUserStore();
import useUserStore from "@/store/system/user";
import { ref } from "vue";

const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance_command_type } = proxy.useDict(
  "dpp_etl_task_instance_command_type"
);
const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "作业实例" },
  taskType: { type: Number, default: 1 },
  data: { type: Object, default: () => ({}) },
});

watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      getList();
    } else {
      dppEtlTaskList.value = [];
    }
  }
);
const emit = defineEmits(["update:visible", "confirm"]);
// 计算属性处理 v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});
//加载子节点
function load(tree, treeNode, resolve) {
  const params = {
    taskInstanceId: tree.taskInstanceId,
    nodeInstanceId: tree.nodeInstanceId,
  };
  subNodeList(params).then((response) => {
    const rootTaskInstanceId = tree._rootTaskInstanceId || tree.id;
    resolve(
      (response.data || []).map((item) => ({
        ...item,
        _rootTaskInstanceId: rootTaskInstanceId,
      }))
    );
  });
}

const dppEtlTaskList = ref([]);

const loading = ref(false);
const total = ref(0);
const downloadLoading = reactive({});
const taskLogDialogRef = ref(null);

const queryState = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    status: null,
    time: [],
  },
  rules: {},
});

const { queryParams } = toRefs(queryState);

function getRootTaskInstanceId(row) {
  return row._rootTaskInstanceId || row.taskInstanceId || row.id;
}

// 实例树接口返回的是后端状态码, 需换算成 StatusTag 识别的字典值, 与开发/集成实例列表同一口径
function getStatusKey(row) {
  return syncRunStatus(row) || "idle";
}

function openJobLog(row) {
  taskLogDialogRef.value?.open(getRootTaskInstanceId(row), { mode: "job" });
}

/** 下载按钮操作 */
async function downloadLog(row) {
  downloadLoading[row.id] = true;
  try {
    proxy.download(
      "/dpp/etlTaskInstance/downloadJobLog",
      {
        taskInstanceId: getRootTaskInstanceId(row),
      },
      `${row.name}.log`
    );
  } finally {
    setTimeout(() => {
      downloadLoading[row.id] = false;
    }, 1000);
  }
}

/** 查询作业作业列表 */
function getList() {
  loading.value = true;
  queryParams.value.projectCode = userStore.projectCode;
  queryParams.value.projectId = userStore.projectId;
  queryParams.value.jobName = props.data.name;
  listDppEtlTreeList(queryParams.value).then((response) => {
    dppEtlTaskList.value = (response.data.rows || []).map((item) => ({
      ...item,
      _rootTaskInstanceId: item.id,
      children: (item.children || []).map((child) => ({
        ...child,
        _rootTaskInstanceId: item.id,
      })),
    }));
    total.value = response.data.total;
    loading.value = false;
  });
}
</script>
<style lang="less" scoped>
.custom-dialog {
  height: 1000px !important;
  max-height: 1000px !important;
}
</style>
