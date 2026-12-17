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
    <!--    <GuideTip tip-id="mdm/maintenance.list" />-->

    <el-container>
      <DeptTree
        :api="apiCat"
        ref="DeptTreeRef"
        type="model"
        :placeholder="'请输入实体模型类目名称'"
        title="实体模型类目"
        @node-click="handleNodeClick"
      />

      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #actions-data>
            <el-button
              type="primary"
              @click="handleImport"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-daoru mr5"></i>导入
            </el-button>
            <el-button
              type="primary"
              plain
              @click="handleDedupe"
              @mousedown="(e) => e.preventDefault()"
            >
              <qt-svg-icon iconClass="mdm-cc" class="mr6" />查重
            </el-button>
          </template>

          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #stats="{ row }">
              <div>
                <div>字段数：{{ row.fieldCount || 0 }}个</div>
                <div>数据量：{{ row.dataCount || 0 }}条</div>
              </div>
            </template>
            <template #dataSource="{ row }">
              <div>
                <div>{{ row.datasourceName || "-" }}</div>
                <QtTagGroup
                  v-if="row.datasourceType"
                  :items="[
                    {
                      datasourceType: row.datasourceType,
                      label: getDatasourceTypeLabel(row.datasourceType),
                    },
                  ]"
                  size="small"
                />
              </div>
            </template>
            <template #action="{ row }">
              <el-button link type="primary" @click="handleDetail(row)">
                <qt-svg-icon
                  :iconClass="row.status === '3' ? 'jrwh' : 'mdm-ckls'"
                  className="svg-icon-mini"
                  color="--el-color-primary"
                />
                {{ row.status === "3" ? "进入维护" : "查看历史" }}</el-button
              >
              <el-button link type="primary" @click="handleImport">
                <i class="iconfont-mini icon-daoru mr5"></i>导入
              </el-button>
              <el-button link type="primary" @click="handleDedupe">
                <qt-svg-icon iconClass="mdm-cc" class="mr6" />查重
              </el-button>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
  </div>
</template>

<script setup name="mdmMaintenance">
import DeptTree from "@/components/QtTree/index.vue";
import { getDatasourceTypeLabel } from "@/utils/datasource";
import { listModel } from "@/api/mdm/model/model";
import {
  listCat,
  getCat,
  delCat,
  addCat,
  updateCat,
} from "@/api/mdm/model/cat.js";
import { ref, reactive, getCurrentInstance } from "vue";

const { proxy } = getCurrentInstance();
const { mdm_model_status, mdm_model_maintain_status } = proxy.useDict(
  "mdm_model_status",
  "mdm_model_maintain_status"
);

const apiCat = {
  list: listCat,
  get: getCat,
  add: addCat,
  update: updateCat,
  del: delCat,
};

const tableRef = ref(null);
const DeptTreeRef = ref(null);
const router = useRouter();

const ids = ref([]);
const single = ref(true);
const multiple = ref(true);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: handleSelectionChange,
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
      width: 330,
      align: "left",
      info: {
        title: (row) => row.name + (row.code ? ` (${row.code})` : ""),
        desc: "description",
        click: (row) => handleDetail(row),
        tags: [
          {
            options: mdm_model_status,
            value: "status",
          },
          {
            options: mdm_model_maintain_status,
            value: "status",
          },
        ],
      },
    },
    {
      label: "所属类目",
      prop: "catName",
      width: 220,
      align: "left",
      tag: true,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "数据源信息",
      width: 220,
      align: "left",
      showOverflowTooltip: { effect: "light" },
      slot: "dataSource",
    },
    {
      label: "统计信息",
      align: "left",
      width: 200,
      showOverflowTooltip: { effect: "light" },
      slot: "stats",
    },
    // {
    //   label: "模型状态",
    //   prop: "status",
    //   dict: "mdm_model_status",
    //   width: 100,
    //   align: "center",
    // },
    // {
    //   label: "维护入口状态",
    //   prop: "status",
    //   dict: "mdm_model_maintain_status",
    //   width: 120,
    //   align: "center",
    // },
    {
      label: "最近维护时间",
      prop: "lastMaintainTime",
      align: "left",
      width: 180,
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
  func: listModel,
  events: {
    formatParams(params) {
      const { time, ...other } = params;
      // 默认只查询已发布的模型（状态2和3）
      if (!other.status) {
        other.status = "2,3";
      }
      if (time?.length) {
        other.params = {
          ...(other.params || {}),
          beginCreateTime: time[0],
          endCreateTime: time[1],
        };
      }
      return other;
    },
  },
  params: {
    catCode: null,
    name: null,
    code: null,
    status: null,
  },
});

const searchStore = reactive({
  items: [
    { label: "实体模型名称", prop: "name", component: { is: "input" } },
    { label: "实体模型编码", prop: "code", component: { is: "input" } },
    {
      label: "状态",
      prop: "status",
      type: "select",
      component: { is: "select", options: mdm_model_status },
    },
    {
      label: "创建时间",
      prop: "time",
      style: { width: "320px" },
      component: {
        is: "date-picker",
        type: "daterange",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期",
      },
    },
  ],
});

function handleNodeClick(data) {
  if (data.type === "0") {
    return;
  }
  tableStore.params.catCode = data.code || null;
  handleQuery();
}

/** 搜索按钮操作 */
function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = null;
  tableStore.params.name = null;
  tableStore.params.code = null;
  tableStore.params.status = null;
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 详情按钮操作 - 跳转到维护详情页 */
function handleDetail(row) {
  router.push({
    path: "/dg/maintenance/detail",
    query: {
      modelId: row.id,
    },
  });
}

/** 导入按钮操作 */
function handleImport() {
  proxy.$modal.msgWarning("功能正在开发中");
}

/** 查重按钮操作 */
function handleDedupe() {
  proxy.$modal.msgWarning("功能正在开发中");
}
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;
}
</style>
