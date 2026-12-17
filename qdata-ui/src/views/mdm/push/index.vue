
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
  <div class="app-container" ref="app-container">
    <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
      <template #search>
        <qt-search-bar
          v-bind="searchStore"
          :params="tableStore.params"
          @query="handleQuery"
          @reset="resetQuery"
        />
      </template>

      <template #actions-data>
        <el-button
          type="primary"
          plain
          @click="handleAdd"
          v-hasPermi="['mdm:push:add']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-xinzeng mr5"></i>新增
        </el-button>
        <el-button
          type="danger"
          plain
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['mdm:push:remove']"
          @mousedown="(e) => e.preventDefault()"
        >
          <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #validFlag="{ row }">
          <el-switch
            v-model="row.validFlag"
            active-color="#13ce66"
            inactive-color="#ff4949"
            @change="handleStatusChange(row)"
          />
        </template>
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            icon="view"
            @click="handleDetail(row)"
            v-hasPermi="['mdm:push:edit']"
          >
            详情
          </el-button>
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(row)"
            v-hasPermi="['mdm:push:edit']"
            :disabled="row.lastPushResult == 1 || row.validFlag == true"
          >
            配置
          </el-button>
          <el-popover
            placement="bottom"
            :width="100"
            trigger="click"
            popper-class="handle-popover"
          >
            <template #reference>
              <el-button link type="primary" icon="ArrowDown"> 更多 </el-button>
            </template>
            <div class="task-action-list">
              <el-button
                link
                type="primary"
                :loading="pushLoading[row.id]"
                @click="handleRetry(row)"
                v-hasPermi="['mdm:push:edit']"
                :disabled="row.lastPushResult == 1 || row.pushMode == 1"
              >
                <qt-svg-icon
                  iconClass="mdm-retry"
                  class="mr5"
                  :class="{
                    'icon-disabled': single,
                    'icon-normal': !single,
                  }"
                ></qt-svg-icon>
                重试
              </el-button>
              <el-button
                link
                type="primary"
                :loading="pushLoading[row.id]"
                @click="handlePush(row)"
                v-hasPermi="['mdm:push:edit']"
                :disabled="row.lastPushResult == 1 || row.pushMode == 1"
              >
                <qt-svg-icon
                  iconClass="mdm-push-full-manual"
                  class="mr5"
                  :class="{ 'icon-disabled': single, 'icon-normal': !single }"
                ></qt-svg-icon
                >推送
              </el-button>
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="handleDelete(row)"
                v-hasPermi="['mdm:push:remove']"
                :disabled="row.lastPushResult == 1 || row.validFlag == true"
              >
                删除
              </el-button>
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 添加或配置主数据推送对话框 -->
    <PushAdd
      v-model:visible="open"
      :title="title"
      :row="currentRow"
      @confirm="handleConfirm"
    />
  </div>
</template>

<script setup name="Push">
import { ref, reactive, toValue } from "vue";
import { useRouter } from "vue-router";
import {
  listPush,
  getPush,
  delPush,
  restPush,
  pushById,
  updatePush,
} from "@/api/mdm/push/push";
import PushAdd from "./components/add.vue";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";

const { proxy } = getCurrentInstance();
const router = useRouter();

const dicts = proxy.useDict(
  "dmd_push_scope",
  "dmd_push_mode",
  "dmd_push_http_method",
  "dmd_push_retry_out_type",
  "dmd_push_result",
  "dp_model_status"
);

const { dmd_push_result, dmd_push_scope, dmd_push_mode } = toValue(dicts);

const tableRef = ref(null);
const open = ref(false);
const title = ref("");
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const currentRow = ref({});
const pushLoading = reactive({});
const store = reactive({
  rows: [],
});

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: function (rows) {
        store.rows = rows;
        ids.value = rows.map((item) => item.id);
        single.value = rows.length === 0;
        multiple.value = rows.length === 0;
      },
      onRowDblclick: handleDetail,
    },
  },
  columns: [
    {
      type: "selection",
      width: 55,
    },
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "实体模型信息",
      align: "left",
      width: 410,
      info: {
        title: (row) =>
          row.modelName + (row.modelCode ? ` (${row.modelCode})` : ""),
        desc: "description",
        click: (row) => handleDetail(row),
        tags: [
          {
            value: "pushScope",
            options: dmd_push_scope,
          },
          {
            value: "pushMode",
            options: dmd_push_mode,
          },
        ],
      },
    },
    {
      label: "下游系统",
      width: 150,
      prop: "name",
      align: "left",
    },

    {
      label: "下游接收地址",
      prop: "receiverUrl",
      width: 250,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },

    {
      label: "推送状态",
      width: 180,
      prop: "lastPushResult",
      dict: "dmd_push_result",
    },
    {
      label: "推送结果（总/成功/失败）",
      align: "left",
      width: 180,
      list: [
        {
          prop: (row) =>
            `${row.lastPushTotalCount || 0} / ${
              (row.lastPushTotalCount || 0) - (row.lastPushFailCount || 0)
            } / ${row.lastPushFailCount || 0}`,
        },
      ],
    },
    {
      label: "状态",
      prop: "validFlag",
      slot: "validFlag",
      width: 120,
    },
    {
      label: "最后推送时间",
      prop: "lastPushTime",
      width: 150,
      align: "left",
      date: true,
    },
    {
      label: "操作",
      width: 240,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listPush,
  params: {
    name: null,
    modelCode: null,
    pushScope: null,
    pushMode: null,
    httpMethod: null,
    lastPushResult: null,
  },
});

const searchStore = reactive({
  items: [
    { label: "下游系统", prop: "name", component: { is: "input" } },
    {
      label: "推送状态",
      prop: "lastPushResult",
      type: "select",
      component: { is: "select", options: dicts.dmd_push_result },
    },
  ],
});

function handleQuery() {
  tableRef.value?.getList();
}

function resetQuery() {
  tableStore.params.name = null;
  tableStore.params.modelCode = null;
  tableStore.params.pushScope = null;
  tableStore.params.pushMode = null;
  tableStore.params.httpMethod = null;
  tableStore.params.lastPushResult = null;
  handleQuery();
}

function handleAdd() {
  currentRow.value = {};
  open.value = true;
  title.value = "新增主数据推送";
}

function handleUpdate(row) {
  const _id = row.id || ids.value;
  getPush(_id).then((response) => {
    currentRow.value = response.data;
    open.value = true;
    title.value = "配置主数据推送";
  });
}

function handleDetail(row) {
  router.push({
    path: "/dg/mdm/push/detail",
    query: {
      id: row.id,
    },
  });
}

function handleConfirm() {
  handleQuery();
}

// 批量删除: 前端只校验状态, 已启用(validFlag=true)的不可删; 确认文案与结果提示统一走 @/utils/batchDelete
function handleDelete(row) {
  const isSingle = !!row?.id;
  return batchDelete({
    rows: isSingle ? [row] : store.rows,
    blocked: (item) => item.validFlag === true || item.validFlag === 1,
    remove: (list) => delPush(list),
    onSuccess: () => handleQuery(),
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("主数据推送", row.id) : undefined,
  });
}

function handleRetry(row) {
  pushLoading[row.id] = true;
  proxy.$modal
    .confirm(`是否确认重试推送编号为"${row.id}"的数据？`)
    .then(function () {
      return restPush(row.id);
    })
    .then(() => {
      handleQuery();
      proxy.$modal.msgSuccess("重试推送成功");
    })
    .catch(() => {})
    .finally(() => {
      pushLoading[row.id] = false;
    });
}

function handlePush(row) {
  pushLoading[row.id] = true;
  proxy.$modal
    .confirm(`是否确认推送编号为"${row.id}"的数据？`)
    .then(function () {
      return pushById(row.id);
    })
    .then(() => {
      handleQuery();
      proxy.$modal.msgSuccess("推送成功");
    })
    .catch(() => {})
    .finally(() => {
      pushLoading[row.id] = false;
    });
}

function handleStatusChange(row) {
  const text = row.validFlag === true ? "启用" : "禁用";
  proxy.$modal
    .confirm('确认要"' + text + '","' + row.name + '"' + "主数据推送" + "吗？")
    .then(function () {
      updatePush({
        id: row.id,
        validFlag: row.validFlag,
      })
        .then(() => {
          handleQuery();
        })
        .catch(() => {
          row.validFlag = !row.validFlag;
        });
    })
    .catch(function () {
      row.validFlag = !row.validFlag;
    });
}
</script>

<style scoped>
.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 auto;
}

.task-action-list :deep(.el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0;
}
</style>
