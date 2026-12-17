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
<!-- 读写日志 -->
<template>
  <div class="read-write-log-container" ref="app-container">
    <qt-wrap
      :columns="tableStore.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #sourceModule="{ row }">
          <!-- <el-tag :type="getSourceModuleType(row.sourceModule)">{{
            row.sourceModule
          }}</el-tag> -->
          <qt-dict-tag type="primary">{{ row.sourceModule }}</qt-dict-tag>
        </template>
        <template #outputCount="{ row }">
          <span class="count-text">{{
            row.outputCount?.toLocaleString() || 0
          }}</span>
        </template>
        <template #inputCount="{ row }">
          <span class="count-text">{{
            row.inputCount?.toLocaleString() || 0
          }}</span>
        </template>
        <template #status="{ row }">
          <qt-dict-tag
            :type="
              row.status === 'success'
                ? 'success'
                : row.status === 'fail'
                ? 'danger'
                : 'warning'
            "
          >
            {{
              row.status === "success"
                ? "成功"
                : row.status === "fail"
                ? "失败"
                : "进行中"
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
            type="danger"
            size="small"
            @click="handleDelete(row)"
            icon="Delete"
            disabled
            >删除</el-button
          >
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 详情对话框 -->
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
        <el-form-item label="来源模块" prop="sourceModule">
          <div class="form-readonly">
            {{ form.sourceModule ?? "-" }}
          </div>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <div class="form-readonly">
            <el-tag
              :type="
                form.status === 'success'
                  ? 'success'
                  : form.status === 'fail'
                  ? 'danger'
                  : 'warning'
              "
              size="small"
            >
              {{
                form.status === "success"
                  ? "成功"
                  : form.status === "fail"
                  ? "失败"
                  : "进行中"
              }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="数据输出量（条）" prop="outputCount">
          <div class="form-readonly">
            {{ form.outputCount?.toLocaleString() ?? 0 }}
          </div>
        </el-form-item>
        <el-form-item label="数据输入量（条）" prop="inputCount">
          <div class="form-readonly">
            {{ form.inputCount?.toLocaleString() ?? 0 }}
          </div>
        </el-form-item>
        <el-form-item label="创建时间" prop="createTime">
          <div class="form-readonly">
            {{ form.createTime ?? "-" }}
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

<script setup name="ReadWriteLog">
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

// 任务监控 mock 数据
const mockData = reactive([
  {
    id: 1,
    taskName: "用户行为数据同步",
    description:
      "从用户行为分析平台同步近24小时的浏览、点击、购买等行为数据到数据仓库。",
    sourceModule: "数据集成",
    outputCount: 156892,
    inputCount: 145230,
    status: "success",
    createTime: "2026-06-10 08:30",
  },
  {
    id: 2,
    taskName: "订单数据清洗作业",
    description: "清洗和标准化电商平台订单数据，处理缺失值、异常值，统一格式。",
    sourceModule: "数据开发",
    outputCount: 89456,
    inputCount: 90123,
    status: "success",
    createTime: "2026-06-10 07:15",
  },
  {
    id: 3,
    taskName: "会员信息增量同步",
    description: "同步CRM系统中新增和更新的会员信息到会员画像库。",
    sourceModule: "数据同步",
    outputCount: 3567,
    inputCount: 3521,
    status: "success",
    createTime: "2026-06-10 06:00",
  },
  {
    id: 4,
    taskName: "商品库存实时更新",
    description: "实时同步WMS系统的库存变动到业务系统，保持数据一致性。",
    sourceModule: "作业管理",
    outputCount: 0,
    inputCount: 0,
    status: "fail",
    createTime: "2026-06-10 05:45",
  },
  {
    id: 5,
    taskName: "财务报表数据聚合",
    description: "从多个财务系统抽取数据，聚合生成日报、周报所需的汇总指标。",
    sourceModule: "数据服务",
    outputCount: 2345,
    inputCount: 45678,
    status: "success",
    createTime: "2026-06-10 04:30",
  },
  {
    id: 6,
    taskName: "物流轨迹数据采集",
    description: "采集物流公司API返回的订单轨迹数据，用于物流追踪分析。",
    sourceModule: "数据集成",
    outputCount: 78234,
    inputCount: 77890,
    status: "running",
    createTime: "2026-06-10 03:00",
  },
]);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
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
      label: "来源模块",
      prop: "sourceModule",
      slot: "sourceModule",
      width: 120,
      align: "center",
    },
    {
      label: "数据输出量（条）",
      prop: "outputCount",
      width: 150,
      sortable: true,
      align: "left",
    },
    {
      label: "数据输入量（条）",
      prop: "inputCount",
      width: 150,
      sortable: true,
      align: "left",
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      width: 100,
      align: "center",
    },
    {
      label: "创建时间",
      prop: "createTime",
      width: 180,
      sortable: true,
    },
    {
      label: "操作",
      slot: "action",
      width: 150,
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
  title.value = "任务详情";
}

function getSourceModuleType(sourceModule) {
  const typeMap = {
    数据集成: "primary",
    数据开发: "success",
    数据同步: "warning",
    作业管理: "info",
    数据服务: "info",
  };
  return typeMap[sourceModule] || "info";
}

function handleDelete(row) {
  proxy.$modal
    .confirm('是否确认删除编号为"' + row.id + '"的读写日志记录？')
    .then(function () {
      const index = mockData.findIndex((item) => item.id === row.id);
      if (index !== -1) {
        mockData.splice(index, 1);
      }
      tableRef.value.getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}
</script>

<style scoped>
</style>
