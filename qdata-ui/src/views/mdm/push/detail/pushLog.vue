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
<!--推送日志 -->
<template>
  <div class="push-log">
    <!-- <div class="action-row mb10">
      <el-button type="primary" plain @click="handleSinglePush">
        <i class="iconfont-mini icon-xinzeng mr5"></i>单条补推
      </el-button>
    </div> -->

    <qt-table v-bind="tableStore" ref="tableRef">
      <template #action="{ row }">
        <el-button link type="primary" @click="handleViewDetail(row)">
          查看详情
        </el-button>
        <el-button
          link
          type="danger"
          v-if="row.pushResult === '2'"
          :loading="retryLoading[row.id]"
          @click="handleRetry(row)"
        >
          重试
        </el-button>
      </template>
    </qt-table>

    <!-- 单条补推对话框 -->
    <SinglePushDialog
      v-model:visible="singlePushVisible"
      :pushInfo="pushInfo"
      @confirm="confirmSinglePush"
    />
  </div>
</template>

<script setup>
import { ref, reactive, watch } from "vue";
import { listInstance } from "@/api/mdm/push/instance";
import { getPush } from "@/api/mdm/push/push";
import SinglePushDialog from "../components/singlePushDialog.vue";

const props = defineProps({
  pushId: { type: [Number, String], default: null },
});

const { proxy } = getCurrentInstance();

const dicts = proxy.useDict(
  "dmd_push_result",
  "dmd_push_trigger_type",
  "dmd_push_scope",
  "dmd_push_mode"
);

const tableRef = ref(null);
const singlePushVisible = ref(false);
const pushInfo = ref({});
const retryLoading = reactive({});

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
      label: "触发类型",
      prop: "triggerType",
      dict: "dmd_push_trigger_type",
      width: 120,
    },
    {
      label: "推送范围",
      prop: "pushScope",
      dict: "dmd_push_scope",
      width: 120,
    },
    { label: "推送模式", prop: "pushMode", dict: "dmd_push_mode", width: 120 },
    { label: "推送时间", prop: "pushTime", width: 180, date: true },
    { label: "推送总数", prop: "totalCount" },
    { label: "成功数", prop: "successCount" },
    { label: "失败数", prop: "failCount" },
    {
      label: "推送结果",
      prop: "pushResult",
      dict: "dmd_push_result",
      width: 120,
    },
    {
      label: "失败原因",
      prop: "failCause",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
  ],
  func: listInstance,
  params: {
    pushId: props.pushId,
  },
});

function handleSinglePush() {
  singlePushVisible.value = true;
}

function confirmSinglePush(formData) {
  proxy.$modal.msgSuccess("单条补推任务已提交");
  tableRef.value?.getList();
}

function handleViewDetail(row) {
  proxy.$modal.msg("查看推送详情");
}

function handleRetry(row) {
  retryLoading[row.id] = true;
  proxy.$modal
    .confirm(`是否确认重试推送主数据编码为"${row.dataCode}"的数据？`)
    .then(() => {
      proxy.$modal.msgSuccess("重试任务已提交");
      tableRef.value?.getList();
    })
    .catch(() => {})
    .finally(() => {
      retryLoading[row.id] = false;
    });
}

watch(
  () => props.pushId,
  async (newPushId) => {
    tableStore.params.pushId = newPushId;
    if (newPushId) {
      try {
        const res = await getPush(newPushId);
        pushInfo.value = res.data || {};
      } catch (error) {
        console.error("获取推送信息失败", error);
      }
    }
    tableRef.value?.getList();
  },
  { immediate: true }
);
</script>

<style scoped lang="less">
.action-row {
  min-height: 52px;
  padding: 10px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>
