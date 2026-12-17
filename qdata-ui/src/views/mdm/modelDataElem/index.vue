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
    <el-container>
      <el-main class="main-content">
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
              type="danger"
              plain
              :disabled="multiple"
              @click="handleRemoveDataElem"
              v-hasPermi="['mdm:model:column:remove']"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-shanchu-huise mr5"></i>解除引用
            </el-button>
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(row)"
              >
                详情
              </el-button>
              <el-button
                link
                type="danger"
                @click="handleRemoveDataElem(row)"
                v-hasPermi="['mdm:model:column:remove']"
              >
                <i class="iconfont-mini icon-shanchu-huise mr5"></i> 解除引用
              </el-button>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

    <!-- 详情对话框 -->
    <el-dialog
      :title="title"
      v-model="openDetail"
      :append-to="$refs['app-container']"
      draggable
    >
      <el-form :model="form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="编号" prop="id">
              <div class="form-readonly">
                {{ form.id }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标准数据元名称" prop="dataElemName">
              <div class="form-readonly">
                {{ form.dataElemName ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="标准数据元编码" prop="dataElemCode">
              <div class="form-readonly">
                {{ form.dataElemEngName ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="引用实体模型" prop="modelCode">
              <div class="form-readonly">
                {{ form.modelCode ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="模型表名" prop="engName">
              <div class="form-readonly">
                {{ form.engName ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="引用字段" prop="cnName">
              <div class="form-readonly">
                {{ form.cnName ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="创建人" prop="createBy">
              <div class="form-readonly">
                {{ form.createBy ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="创建时间" prop="createTime">
              <div class="form-readonly">
                {{ parseTime(form.createTime, "{y}-{m}-{d} {h}:{i}") ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="更新人" prop="updateBy">
              <div class="form-readonly">
                {{ form.updateBy ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="更新时间" prop="updateTime">
              <div class="form-readonly">
                {{ parseTime(form.updateTime, "{y}-{m}-{d} {h}:{i}") ?? "-" }}
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="openDetail = false">关闭 </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<script setup name="ModelDataElem">
import {
  listColumnAndDataElem,
  removeDataElem,
  getColumnAndDataElemById,
} from "@/api/mdm/model/column";
import { ref, reactive, getCurrentInstance } from "vue";
import { batchDelete } from "@/utils/batchDelete";
const { proxy } = getCurrentInstance();
const tableRef = ref(null);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const openDetail = ref(false);
const title = ref("");
const form = reactive({});

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "update_time", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
  },
  columns: [
    {
      type: "selection",
      minWidth: 48,
    },
    { label: "编号", prop: "id", minWidth: 70, sortable: true },
    {
      label: "标准数据元名称",
      prop: "dataElemName",
      minWidth: 140,
      align: "left",
    },
    {
      label: "标准数据元编码",
      prop: "dataElemEngName",
      minWidth: 150,
      align: "left",
      className: "identifier-column",
    },
    {
      label: "引用实体模型",
      prop: "modelName",
      minWidth: 140,
      align: "left",
    },
    {
      label: "模型表名",
      prop: "engName",
      minWidth: 210,
      align: "left",
      className: "identifier-column",
    },
    {
      label: "引用字段",
      prop: "cnName",
      minWidth: 112,
      align: "left",
    },
    {
      label: "最近引用时间",
      prop: "updateTime",
      minWidth: 156,
      align: "left",
      sortable: true,
      sortableKey: "update_time",
      date: true,
    },
    {
      label: "操作",
      minWidth: 148,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listColumnAndDataElem,
  events: {
    formatParams(params) {
      if (!params.time?.length) return params;
      const { time, ...other } = params;
      other.params = {
        ...(other.params || {}),
        beginCreateTime: time[0],
        endCreateTime: time[1],
      };

      return other;
    },
  },
  params: {
    dataElemName: null,
    dataElemCode: null,
    modelCode: null,
    engName: null,
    cnName: null,
  },
});

const searchStore = reactive({
  items: [
    {
      label: "标准数据元名称",
      prop: "dataElemName",
      component: { is: "input" },
    },
    {
      label: "模型表名",
      prop: "dataElemCode",
      component: { is: "input" },
    },
  ],
});

function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

function resetQuery() {
  tableStore.params.dataElemName = null;
  tableStore.params.dataElemCode = null;
  tableStore.params.modelCode = null;
  tableStore.params.engName = null;
  tableStore.params.cnName = null;
  handleQuery();
}

function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length == 0 ? true : false;
  multiple.value = !selection.length;
}

function handleDetail(row) {
  const _id = row.id;
  getColumnAndDataElemById(_id).then((response) => {
    Object.assign(form, response.data);
    openDetail.value = true;
    title.value = "标准引用详情";
  });
}

// 解除字段与元数据关系: 确认文案与结果提示统一走 @/utils/batchDelete
function handleRemoveDataElem(row) {
  const isSingle = !!row?.id;
  return batchDelete({
    rows: isSingle ? [{ id: row.id }] : ids.value.map((id) => ({ id })),
    remove: (list) => removeDataElem(list),
    onSuccess: () => handleQuery(),
    texts: {
      success: (count) => `已成功解除 ${count} 条关系。`,
      // 单条解除时改用系统统一提示文案
      ...(isSingle
        ? {
            title: "系统提示",
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            confirm: () => "是否确认解除该条字段的引用关系？",
          }
        : {}),
    },
  });
}
</script>

<style scoped>
.app-container :deep(.identifier-column .cell.el-tooltip) {
  white-space: nowrap;
  -webkit-line-clamp: 1;
}
</style>
