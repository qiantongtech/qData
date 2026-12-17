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
<!-- 告警规则 -->
<template>
  <div class="warning-rule-container" ref="app-container">
    <qt-wrap
      :columns="tableStore.columns"
      :tableRef="tableRef"
      :config="{ fullContent: false, actions: { table: { search: false } } }"
    >
      <template #actions-data>
        <el-button
          type="primary"
          plain
          @click="handleAdd"
          disabled
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
      </template>
      <qt-table v-bind="tableStore" ref="tableRef">
        <template #alarmLevel="{ row }">
          <el-tag
            size="small"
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
          </el-tag>
        </template>
        <template #status="{ row }">
          <el-switch
            v-model="row.status"
            active-value="enabled"
            inactive-value="disabled"
            @change="handleStatusChange(row)"
          />
        </template>
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            size="small"
            @click="handleDetail(row)"
            disabled
            icon="view"
            >详情</el-button
          >
          <el-button
            link
            type="primary"
            size="small"
            @click="handleEdit(row)"
            disabled
            icon="Edit"
            >修改</el-button
          >
          <el-button
            link
            type="danger"
            size="small"
            @click="handleDelete(row)"
            disabled
            icon="Delete"
            >删除</el-button
          >
        </template>
      </qt-table>
    </qt-wrap>

    <el-dialog
      :title="dialogTitle"
      v-model="openDialog"
      :append-to="$refs['app-container']"
      draggable
      width="600px"
    >
      <el-form :model="form" label-width="120px" v-if="openDialog">
        <el-form-item label="规则名称" prop="ruleName">
          <el-input
            v-model="form.ruleName"
            placeholder="请输入规则名称"
            :disabled="isDetail"
          />
        </el-form-item>
        <el-form-item label="描述" prop="description" class="row-full">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
            :disabled="isDetail"
          />
        </el-form-item>
        <el-form-item label="告警指标" prop="alarmIndex">
          <el-select
            v-model="form.alarmIndex"
            placeholder="请选择告警指标"
            :disabled="isDetail"
          >
            <el-option label="容量使用率" value="容量使用率" />
            <el-option label="响应时间" value="响应时间" />
            <el-option label="连接状态" value="连接状态" />
            <el-option label="写入速度" value="写入速度" />
            <el-option label="读取速度" value="读取速度" />
          </el-select>
        </el-form-item>
        <el-form-item label="触发条件" prop="triggerCondition">
          <el-input
            v-model="form.triggerCondition"
            placeholder="请输入触发条件"
            :disabled="isDetail"
          />
        </el-form-item>
        <el-form-item label="告警级别" prop="alarmLevel">
          <el-select
            v-model="form.alarmLevel"
            placeholder="请选择告警级别"
            :disabled="isDetail"
          >
            <el-option label="一般" value="general" />
            <el-option label="严重" value="serious" />
            <el-option label="紧急" value="urgent" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人" prop="responsiblePerson">
          <el-input
            v-model="form.responsiblePerson"
            placeholder="请输入负责人"
            :disabled="isDetail"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="openDialog = false">关闭</el-button>
          <el-button
            type="primary"
            @click="handleSubmit"
            v-if="!isDetail"
            >确定</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="WarningRule">
import { reactive, ref, getCurrentInstance } from "vue";
import { Plus } from "@element-plus/icons-vue";

const props = defineProps({
  ids: {
    type: Object,
    default: () => ({}),
  },
});
const { proxy } = getCurrentInstance();
const tableRef = ref(null);
const openDialog = ref(false);
const dialogTitle = ref("");
const isDetail = ref(false);
const form = reactive({});

const mockData = reactive([
  {
    id: 1,
    ruleName: "主数据库空间监控",
    description: "监控主数据库磁盘空间使用情况，防止空间不足导致服务中断",
    alarmIndex: "容量使用率",
    triggerCondition: ">85%",
    alarmLevel: "serious",
    status: "enabled",
    responsiblePerson: "吴同 13323456789",
    personChargeName: "吴同",
    leaderPhone: "13323456789",
    createBy: "吴同",
    createPhoneNumber: "13323456789",
    createPerson: "吴同 13323456789",
    createTime: "2026-05-15 09:30",
  },
  {
    id: 2,
    ruleName: "API响应超时监控",
    description: "监控数据服务API响应时间，及时发现性能问题",
    alarmIndex: "响应时间",
    triggerCondition: ">3000ms",
    alarmLevel: "general",
    status: "enabled",
    responsiblePerson: "吴同 13323456789",
    personChargeName: "吴同",
    leaderPhone: "13323456789",
    createBy: "吴同",
    createPhoneNumber: "13323456789",
    createPerson: "吴同 13323456789",
    createTime: "2026-05-20 14:20",
  },
  {
    id: 3,
    ruleName: "数据源连接状态",
    description: "实时监控各数据源连接状态，断开时立即告警",
    alarmIndex: "连接状态",
    triggerCondition: "连接断开",
    alarmLevel: "urgent",
    status: "enabled",
    responsiblePerson: "吴同 13323456789",
    personChargeName: "吴同",
    leaderPhone: "13323456789",
    createBy: "吴同",
    createPhoneNumber: "13323456789",
    createPerson: "吴同 13323456789",
    createTime: "2026-05-10 10:00",
  },
  {
    id: 4,
    ruleName: "数据写入性能监控",
    description: "监控批量数据写入速度，低于阈值时告警",
    alarmIndex: "写入速度",
    triggerCondition: "<5 MB / s",
    alarmLevel: "general",
    status: "enabled",
    responsiblePerson: "吴同 13323456789",
    personChargeName: "吴同",
    leaderPhone: "13323456789",
    createBy: "吴同",
    createPhoneNumber: "13323456789",
    createPerson: "吴同 13323456789",
    createTime: "2026-05-25 16:45",
  },
  {
    id: 5,
    ruleName: "查询性能监控",
    description: "监控大数据量查询的读取速度，保障查询体验",
    alarmIndex: "读取速度",
    triggerCondition: "<10 MB / s",
    alarmLevel: "serious",
    status: "disabled",
    responsiblePerson: "吴同 13323456789",
    personChargeName: "吴同",
    leaderPhone: "13323456789",
    createBy: "吴同",
    createPhoneNumber: "13323456789",
    createPerson: "吴同 13323456789",
    createTime: "2026-06-01 11:30",
  },
  {
    id: 6,
    ruleName: "CPU使用率监控",
    description: "监控数据库服务器CPU使用率，过高时告警",
    alarmIndex: "容量使用率",
    triggerCondition: ">90%",
    alarmLevel: "urgent",
    status: "enabled",
    responsiblePerson: "吴同 13323456789",
    personChargeName: "吴同",
    leaderPhone: "13323456789",
    createBy: "吴同",
    createPhoneNumber: "13323456789",
    createPerson: "吴同 13323456789",
    createTime: "2026-06-05 08:15",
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
      label: "规则名称",
      prop: "ruleName",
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
      label: "告警指标",
      prop: "alarmIndex",
      width: 150,
      align: "left",
      tag: true,
    },
    {
      label: "触发条件",
      prop: "triggerCondition",
      width: 180,
      align: "left",
    },
    {
      label: "告警级别",
      prop: "alarmLevel",
      slot: "alarmLevel",
      width: 150,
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
      label: "负责人",
      width: 120,
      align: "left",
      list: [
        { prop: "personChargeName", class: "person-charge-ellipsis" },
        { prop: "leaderPhone" },
      ],
    },
    {
      label: "创建人",
      width: 120,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "createPhoneNumber" },
      ],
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

function handleAdd() {
  Object.assign(form, {
    id: null,
    ruleName: "",
    description: "",
    alarmIndex: "",
    triggerCondition: "",
    alarmLevel: "general",
    status: "enabled",
    responsiblePerson: "",
  });
  dialogTitle.value = "新增告警规则";
  isDetail.value = false;
  openDialog.value = true;
}

function handleDetail(row) {
  Object.assign(form, { ...row });
  dialogTitle.value = "告警规则详情";
  isDetail.value = true;
  openDialog.value = true;
}

function handleEdit(row) {
  Object.assign(form, { ...row });
  dialogTitle.value = "修改告警规则";
  isDetail.value = false;
  openDialog.value = true;
}

function handleDelete(row) {
  proxy.$modal
    .confirm('是否确认删除编号为"' + row.id + '"的告警规则？')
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

function handleStatusChange(row) {
  proxy.$modal.msgSuccess(row.status === "enabled" ? "已启用" : "已禁用");
}

function handleSubmit() {
  if (!form.ruleName) {
    proxy.$modal.msgError("请输入规则名称");
    return;
  }
  if (form.id) {
    // 编辑
    const index = mockData.findIndex((item) => item.id === form.id);
    if (index !== -1) {
      Object.assign(mockData[index], form);
    }
    proxy.$modal.msgSuccess("修改成功");
  } else {
    // 新增
    const newId = Math.max(...mockData.map((item) => item.id)) + 1;
    mockData.unshift({
      ...form,
      id: newId,
      personChargeName: form.responsiblePerson
        ? form.responsiblePerson.split(" ")[0]
        : "吴同",
      leaderPhone: form.responsiblePerson
        ? form.responsiblePerson.split(" ")[1]
        : "13323456789",
      createBy: "吴同",
      createPhoneNumber: "13323456789",
      createPerson: "吴同 13323456789",
      createTime: new Date()
        .toLocaleString("zh-CN", {
          year: "numeric",
          month: "2-digit",
          day: "2-digit",
          hour: "2-digit",
          minute: "2-digit",
        })
        .replace(/\//g, "-"),
    });
    proxy.$modal.msgSuccess("新增成功");
  }
  openDialog.value = false;
  tableRef.value.getList();
}
</script>

<style scoped>
.toolbar {
  margin-bottom: var(--qt-space-4);
}
</style>