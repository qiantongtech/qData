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
  <div class="alarm-record-container" ref="app-container">
    <qt-wrap
      :columns="tableStore.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #alarmLevel="{ row }">
          <qt-dict-tag
            :type="
              row.alarmLevel === 'general'
                ? 'info'
                : row.alarmLevel === 'serious'
                ? 'warning'
                : 'danger'
            "
          >
            {{
              row.alarmLevel === "general"
                ? "一般"
                : row.alarmLevel === "serious"
                ? "严重"
                : "紧急"
            }}
          </qt-dict-tag>
        </template>
        <template #status="{ row }">
          <qt-dict-tag
            :type="
              row.status === 'pending'
                ? 'warning'
                : row.status === 'handled'
                ? 'success'
                : 'info'
            "
          >
            {{
              row.status === "pending"
                ? "未处理"
                : row.status === "handled"
                ? "已处理"
                : "无需处理"
            }}
          </qt-dict-tag>
        </template>
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            size="small"
            @click="handleDetail(row)"
            icon="view"
            disabled
            >详情</el-button
          >
          <el-button
            link
            type="primary"
            size="small"
            @click="handleHandle(row)"
            icon="Tools"
            disabled
            >处理</el-button
          >
          <el-button
            link
            type="primary"
            size="small"
            @click="handleIgnore(row)"
            icon="RefreshLeft"
            disabled
            >忽略</el-button
          >
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      :title="title"
      v-model="openDetail"
      :append-to="$refs['app-container']"
      draggable
    >
      <el-form :model="form" label-width="150px">
        <el-form-item label="编号" prop="id">
          <div class="form-readonly">
            {{ form.id }}
          </div>
        </el-form-item>
        <el-form-item label="任务名称" prop="taskName">
          <div class="form-readonly">
            {{ form.taskName ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item label="描述" prop="description" class="row-full">
          <div class="form-readonly">
            {{ form.description ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item label="触发规则" prop="triggerRule">
          <div class="form-readonly">
            {{ form.triggerRule ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item label="当前值" prop="currentValue">
          <div class="form-readonly">
            {{ form.currentValue ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item label="预警级别" prop="alarmLevel">
          <div class="form-readonly">
            <qt-dict-tag
              :type="
                form.alarmLevel === 'general'
                  ? 'info'
                  : form.alarmLevel === 'serious'
                  ? 'warning'
                  : 'danger'
              "
            >
              {{
                form.alarmLevel === "general"
                  ? "一般"
                  : form.alarmLevel === "serious"
                  ? "严重"
                  : "紧急"
              }}
            </qt-dict-tag>
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <div class="form-readonly">
            <el-tag
              :type="
                form.status === 'pending'
                  ? 'warning'
                  : form.status === 'handled'
                  ? 'success'
                  : 'info'
              "
              size="small"
            >
              {{
                form.status === "pending"
                  ? "未处理"
                  : form.status === "handled"
                  ? "已处理"
                  : "无需处理"
              }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="预警时间" prop="alarmTime">
          <div class="form-readonly">
            {{ form.alarmTime ?? "-" }}
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="openDetail = false">关闭 </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AlarmRecord">
import { reactive, ref, getCurrentInstance } from "vue";

const props = defineProps({
  ids: {
    type: Object,
    default: () => ({}),
  },
});
const { proxy } = getCurrentInstance();
const tableRef = ref(null);
const openDetail = ref(false);
const title = ref("");
const form = reactive({});

const mockData = reactive([
  {
    id: 1,
    taskName: "主数据库空间告警",
    description: "主数据库磁盘空间使用率超过阈值，需要及时清理或扩容",
    triggerRule: "容量使用率: >85%",
    currentValue: "88%",
    alarmLevel: "serious",
    status: "pending",
    alarmTime: "2026-06-10 08:45",
  },
  {
    id: 2,
    taskName: "API响应超时告警",
    description: "数据服务API响应时间超过3秒，影响用户体验",
    triggerRule: "响应时间: >3000ms",
    currentValue: "3850ms",
    alarmLevel: "general",
    status: "handled",
    alarmTime: "2026-06-10 07:20",
  },
  {
    id: 3,
    taskName: "数据源连接断开",
    description: "订单数据源连接意外断开，数据同步已停止",
    triggerRule: "连接状态: 断开",
    currentValue: "断开",
    alarmLevel: "urgent",
    status: "handled",
    alarmTime: "2026-06-10 06:15",
  },
  {
    id: 4,
    taskName: "数据写入性能下降",
    description: "批量数据写入速度低于5MB/s，影响ETL作业效率",
    triggerRule: "写入速度: <5 MB / s",
    currentValue: "3.2 MB / s",
    alarmLevel: "general",
    status: "ignored",
    alarmTime: "2026-06-09 23:30",
  },
  {
    id: 5,
    taskName: "CPU使用率过高",
    description: "数据库服务器CPU使用率持续超过90%，系统负载过大",
    triggerRule: "容量使用率: >90%",
    currentValue: "94%",
    alarmLevel: "urgent",
    status: "pending",
    alarmTime: "2026-06-10 09:10",
  },
  {
    id: 6,
    taskName: "API响应超时告警",
    description: "数据服务API再次出现响应超时情况",
    triggerRule: "响应时间: >3000ms",
    currentValue: "4100ms",
    alarmLevel: "serious",
    status: "pending",
    alarmTime: "2026-06-10 09:25",
  },
]);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "alarmTime", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 80, sortable: true },
    {
      label: "任务名称",
      prop: "taskName",
      width: 200,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      minWidth: 280,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "触发规则",
      prop: "triggerRule",
      width: 180,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "当前值",
      prop: "currentValue",
      width: 120,
      align: "center",
    },
    {
      label: "预警级别",
      prop: "alarmLevel",
      slot: "alarmLevel",
      width: 120,
      align: "center",
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      width: 120,
      align: "center",
    },
    {
      label: "预警时间",
      prop: "alarmTime",
      width: 180,
      sortable: true,
    },
    {
      label: "操作",
      slot: "action",
      width: 220,
      fixed: "right",
      align: "center",
    },
  ],
  func: getMockData,
  params: {},
});

function getMockData(params) {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve({
        data: {
          rows: mockData,
          total: mockData.length,
        },
      });
    }, 300);
  });
}

function handleDetail(row) {
  Object.assign(form, row);
  openDetail.value = true;
  title.value = "预警详情";
}

function handleHandle(row) {
  proxy.$modal
    .confirm('是否确认处理编号为"' + row.id + '"的预警记录？')
    .then(function () {
      const index = mockData.findIndex((item) => item.id === row.id);
      if (index !== -1) {
        mockData[index].status = "handled";
      }
      tableRef.value.getList();
      proxy.$modal.msgSuccess("处理成功");
    })
    .catch(() => {});
}

function handleIgnore(row) {
  proxy.$modal
    .confirm('是否确认忽略编号为"' + row.id + '"的预警记录？')
    .then(function () {
      const index = mockData.findIndex((item) => item.id === row.id);
      if (index !== -1) {
        mockData[index].status = "ignored";
      }
      tableRef.value.getList();
      proxy.$modal.msgSuccess("已忽略");
    })
    .catch(() => {});
}
</script>

<style scoped>
</style>
