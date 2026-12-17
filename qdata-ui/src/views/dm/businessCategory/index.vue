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
          @reset="handleReset"
        />
      </template>

      <template #actions-data>
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd()"
          v-hasPermi="['dm:businesscategory:add']"
          @mousedown="(e) => e.preventDefault()"
        >
          新增
        </el-button>
        <el-button
          class="toggle-expand-all"
          type="primary"
          plain
          @click="toggleExpandAll"
        >
          <qt-svg-icon
            v-if="tableStore.config.table.defaultExpandAll"
            icon-class="toggle"
          />
          <qt-svg-icon v-else icon-class="expand" />
          <span>{{
            tableStore.config.table.defaultExpandAll ? "折叠" : "展开"
          }}</span>
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #dataDomainName="{ row }">
          <qt-tag-clamp
            :tags="(row.domainList || []).map((item) => item.dataDomainName)"
            :max-lines="2"
          />
        </template>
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
            icon="Edit"
            @click="handleUpdate(row)"
            :disabled="row.validFlag === true"
            v-hasPermi="['dm:businesscategory:edit']"
          >
            修改
          </el-button>
          <el-button
            link
            type="primary"
            icon="Plus"
            @click="handleAdd(row)"
            v-hasPermi="['dm:businesscategory:add']"
          >
            新增
          </el-button>
          <el-popover placement="bottom" :width="150" trigger="click">
            <template #reference>
              <el-button link type="primary" icon="ArrowDown">更多</el-button>
            </template>
            <div style="width: 100px" class="butgdlist">
              <el-button
                link
                type="primary"
                icon="View"
                @click="handleDetail(row)"
                v-hasPermi="['dm:businesscategory:remove']"
                style="padding-left: 14px"
              >
                详情
              </el-button>
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="handleDelete(row)"
                v-hasPermi="['dm:businesscategory:remove']"
                :disabled="row.validFlag === true"
              >
                删除
              </el-button>
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>

    <business-layer-edit-dialog
      ref="businessLayerEditDialogRef"
      @submit="onDialogSubmit"
    />
  </div>
</template>

<script setup name="BusinessCategory">
import {
  listBusinessCategory,
  getBusinessCategory,
  delBusinessCategory,
  addBusinessCategory,
  updateBusinessCategory,
} from "@/api/dm/businessCategory/businessCategory";
import { listDataDomain } from "@/api/dm/dataDomain/dataDomain.js";
import BusinessLayerEditDialog from "./components/businessLayerEditDialog.vue";
import { computed, ref, reactive, getCurrentInstance } from "vue";
import { useRouter } from "vue-router";
import { deptUserTree } from "@/api/system/system/user";
import QtTagClamp from "@/components/QtTagClamp";

const { proxy } = getCurrentInstance();
const router = useRouter();

const tableRef = ref(null);
const businessLayerEditDialogRef = ref();
const businessLayerOptions = ref([]);
const managerOptions = ref([]);

const tableStore = reactive({
  config: {
    stripe: true,
    sort: true,
    notPagination: true,
    table: {
      height: "60vh",
      rowKey: "id",
      defaultExpandAll: false,
      treeProps: { children: "children", hasChildren: "hasChildren" },
      defaultSort: { prop: "createTime", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 55, sortable: true },
    {
      label: "业务名称",
      prop: "name",
      align: "left",
      width: 250,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      width: 250,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "英文缩写",
      prop: "engName",
      align: "left",
      width: 200,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "关联数据域",
      slot: "dataDomainName",
      align: "left",
      width: 180,
      showOverflowTooltip: { effect: "light" },
    },
    { label: "负责人", prop: "owner", width: 100 },
    { label: "负责人电话", prop: "ownerPhone", width: 120 },
    { label: "状态", prop: "validFlag", width: 100, slot: "validFlag" },
    {
      label: "创建时间",
      prop: "createTime",
      width: 150,
      sortable: true,
      sortableKey: "create_time",
      date: true,
    },
    { label: "操作", width: 250, fixed: "right", slot: "action" },
  ],
  func: listBusinessCategory,
  params: {
    orderByColumn: "create_time",
    isAsc: "descending",
  },
  events: {
    formatData: (data) => {
      const rows = (data || []).map((row) => {
        return {
          ...(row || {}),
          engName: row?.engName ?? row?.shortName,
          owner: row?.owner ?? row?.ownerName,
          domainId: row?.domainId ?? row?.dataDomainId,
        };
      });
      return proxy.handleTree(rows, "id", "parentId");
    },
  },
});

const searchStore = reactive({
  items: [
    {
      label: "业务名称",
      prop: "name",
      component: { is: "input", placeholder: "请输入业务名称" },
    },
    {
      label: "关联数据域",
      prop: "parentId",
      component: {
        is: "tree-select",
        data: businessLayerOptions,
        props: { value: "id", label: "name", children: "children" },
        valueKey: "id",
        placeholder: "请选择关联数据域",
        checkStrictly: true,
        clearable: true,
        filterable: true,
      },
    },
    {
      label: "负责人",
      prop: "ownerId",
      component: {
        is: "tree-select",
        data: managerOptions,
        props: { value: "userId", label: "nickName", children: "children" },
        valueKey: "userId",
        placeholder: "请选择负责人",
        clearable: true,
        filterable: true,
        checkStrictly: true,
      },
    },
  ],
});

function getManagerOptions() {
  deptUserTree().then((response) => {
    managerOptions.value = response.data || [];
  });
}

/** 获取树结构数据 */
function getTreeData() {
  listBusinessCategory().then((response) => {
    const rows = response?.data || [];
    businessLayerOptions.value = [];
    const treeData = { id: 0, name: "顶级节点", children: [] };
    treeData.children = proxy.handleTree(rows, "id", "parentId");
    businessLayerOptions.value.push(treeData);
  });
}

function handleQuery() {
  tableStore.params.pageNum = 1;
  tableRef.value?.getList();
}
function handleReset() {
  tableStore.params.pageNum = 1;
  tableRef.value?.getList();
}
function handleDetail(row) {
  router.push({ path: "/dm/businessCategory/detail", query: { id: row.id } });
}
function handleStatusChange(row) {
  const text = row.validFlag ? "启用" : "禁用";
  proxy.$modal
    .confirm(`确认要"${text}","${row.name}"业务分类吗？`)
    .then(() =>
      updateBusinessCategory({
        id: row.id,
        parentId: row.parentId,
        validFlag: row.validFlag,
      })
    )
    .then(() => {
      proxy.$modal.msgSuccess(`${text}成功`);
      tableRef.value?.getList();
    })
    .catch(() => {
      row.validFlag = !row.validFlag;
    });
}
function handleAdd(row) {
  businessLayerEditDialogRef.value.open({
    title: "新增业务分类",
    managerOptions: managerOptions.value,
    form: { parentId: row?.id || 0, validFlag: false, sortOrder: 0 },
  });
}

function handleUpdate(row) {
  getBusinessCategory(row.id).then((res) => {
    const mappedForm = {
      ...res.data,
      domainId: res.data?.domainId ?? res.data?.dataDomainId,
      engName: res.data?.engName ?? res.data?.shortName,
    };
    businessLayerEditDialogRef.value.open({
      title: "修改业务分类",
      managerOptions: managerOptions.value,
      form: mappedForm,
    });
  });
}
function onDialogSubmit(payload) {
  const apiCall =
    payload.id != null
      ? updateBusinessCategory(payload)
      : addBusinessCategory(payload);
  apiCall
    .then(() => {
      proxy.$modal.msgSuccess(payload.id ? "修改成功" : "新增成功");
      businessLayerEditDialogRef.value.close();
      businessLayerEditDialogRef.value.refreshTreeData(); // 刷新弹窗内部树缓存
      tableRef.value?.getList();
      getTreeData();
    })
    .catch(() => {
      businessLayerEditDialogRef.value.stopLoading();
    })
    .finally(() => {
      businessLayerEditDialogRef.value.stopLoading();
    });
}
function handleDelete(row) {
  proxy.$modal
    .confirm(`是否确认删除业务名称为"${row.name}"的数据项？`)
    .then(() => delBusinessCategory(row.id))
    .then(() => {
      tableRef.value?.getList();
      getTreeData();
      businessLayerEditDialogRef.value.refreshTreeData(); // 刷新弹窗内部树缓存
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}
function toggleExpandAll() {
  tableStore.config.table.defaultExpandAll =
    !tableStore.config.table.defaultExpandAll;
  tableRef.value?.reload();
}

getTreeData();
getManagerOptions();
</script>
