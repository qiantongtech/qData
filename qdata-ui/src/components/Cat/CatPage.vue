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
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    v-loading="loading"
  >
    <template #search>
      <qt-search-bar
        v-bind="searchStore"
        :params="tableStore.params"
        :tableRef="tableRef"
      />
    </template>
    <template #actions-data>
      <el-button
        type="primary"
        plain
        icon="Plus"
        @click="handleAdd()"
        v-hasPermi="[`${permBase}:add`]"
        >新增</el-button
      >
      <el-button
        type="danger"
        plain
        icon="Delete"
        :disabled="!selection.rows.length"
        v-hasPermi="[`${permBase}:remove`]"
        @click="handleDeleteSelected"
      >
        删除
      </el-button>
      <el-button
        class="toggle-expand-all"
        type="primary"
        plain
        @click="toggleExpandAll"
      >
        <svg-icon v-if="defaultExpandAll" icon-class="toggle" />
        <svg-icon v-else icon-class="expand" />
        <span>{{ defaultExpandAll ? "折叠" : "展开" }}</span>
      </el-button>
    </template>
    <qt-table v-bind="tableStore" :key="tableKey" ref="tableRef">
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
          v-hasPermi="[`${permBase}:edit`]"
          >修改</el-button
        >
        <el-button
          link
          type="primary"
          icon="Plus"
          @click="handleAdd(row)"
          v-hasPermi="[`${permBase}:add`]"
          >新增</el-button
        >
        <el-button
          link
          type="danger"
          icon="Delete"
          @click="handleDelete(row)"
          v-hasPermi="[`${permBase}:remove`]"
          :disabled="row.validFlag"
          >删除</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>

  <CatEditDialog
    ref="catEditDialogRef"
    :hide-remark="hideRemark"
    @cancel="onDialogCancel"
    @submit="onDialogSubmit"
  />
</template>

<script setup>
const props = defineProps({
  listFunc: { type: Function, required: true },
  getFunc: { type: Function, required: true },
  delFunc: { type: Function, required: true },
  addFunc: { type: Function, required: true },
  updateFunc: { type: Function, required: true },
  batchDelCheckFunc: { type: Function, required: false },
  nameLabel: { type: String, default: "类目名称" },
  titleBase: { type: String, default: "类目" },
  permBase: { type: String, required: true },
  compactTime: { type: Boolean, default: false },
  hideRemark: { type: Boolean, default: false },
});

import { ref, reactive, toRefs, getCurrentInstance } from "vue";
import SvgIcon from "@/components/QtSvgIcon/index.vue";
import CatEditDialog from "./catEditDialog.vue";

const { proxy } = getCurrentInstance();
const catEditDialogRef = ref();
const appContainerRef = ref();
const isExpandAll = ref(false);
const tableKey = ref(0);
const tableRef = ref(null);
const selection = reactive({ rows: [] });

const treeOptions = ref([]);

const tableStore = reactive({
  config: {
    stripe: true,
    notPagination: true,
    notPaginationParams: true,
    sort: true,
    table: {
      rowKey: "id",
      defaultExpandAll: false,
      defaultSort: { prop: "sortOrder", order: "ascending" },
      treeProps: { children: "children", hasChildren: "hasChildren" },
      onSelectionChange: function (rows) {
        selection.rows = rows;
      },
    },
  },
  columns: [
    {
      type: "selection",
      width: 55,
      selectable: function (row) {
        return true;
      },
    },
    {
      label: `${props.nameLabel}`,
      prop: "name",
      align: "left",
      ...(props.compactTime ? { minWidth: 280 } : { width: 200 }),
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      ...(props.compactTime ? { minWidth: 360 } : { width: 240 }),
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "状态",
      prop: "validFlag",
      slot: "validFlag",
      align: "center",
      ...(props.compactTime ? { width: 100 } : {}),
    },
    {
      label: "排序",
      prop: "sortOrder",
      sortable: true,
      sortableKey: "sortOrder",
      ...(props.compactTime ? { width: 90 } : {}),
    },
    {
      label: "备注",
      prop: "remark",
      width: 200,
      hide: props.hideRemark,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建人",
      prop: "createBy",
      ...(props.compactTime ? { width: 120 } : {}),
    },
    {
      label: "创建时间",
      prop: "createTime",
      ...(props.compactTime
        ? { width: 172, align: "left", className: "cat-page__create-time" }
        : {}),
      sortable: true,
      sortableKey: "create_time",
      date: true,
    },
    {
      label: "操作",
      width: props.compactTime ? 220 : 240,
      slot: "action",
      align: "center",
    },
  ],
  func: props.listFunc,
  params: {},
  events: {
    formatData: (data) => proxy.handleTree(data, "id", "parentId"),
  },
});

const searchStore = reactive({
  items: [
    { label: props.nameLabel, prop: "name", component: { is: "input" } },
    {
      label: "上级类目",
      prop: "code",
      component: {
        is: "tree-select",
        data: treeOptions,
        props: { value: "code", label: "name", children: "children" },
        valueKey: "id",
        checkStrictly: true,
      },
    },
  ],
  config: { permi: [`${props.permBase}:query`] },
});
const defaultExpandAll = computed({
  get() {
    return tableStore.config.table.defaultExpandAll;
  },
  set(val) {
    tableStore.config.table.defaultExpandAll = val;
  },
});
function toggleExpandAll() {
  defaultExpandAll.value = !defaultExpandAll.value;
  tableRef.value.reload();
}
function handleQueryClick() {
  tableRef.value && tableRef.value.getList();
}

function handleStatusChange(row) {
  const text = row.validFlag === true ? "启用" : "禁用";
  proxy.$modal
    .confirm(
      '确认要"' + text + '","' + row.name + '"' + props.titleBase + "吗？"
    )
    .then(function () {
      props
        .updateFunc({
          id: row.id,
          parentId: row.parentId,
          validFlag: row.validFlag,
        })
        .then(() => {
          proxy.$modal.msgSuccess(text + "成功");
          handleQueryClick();
        })
        .catch(() => {
          row.validFlag = !row.validFlag;
        });
    })
    .catch(function () {
      row.validFlag = !row.validFlag;
    });
}

function buildTreeOptions(source) {
  treeOptions.value = [];
  const root = { id: 0, name: "顶级节点", children: [] };
  root.children = proxy.handleTree(source, "id", "parentId");
  treeOptions.value.push(root);
}

function handleAdd(row) {
  props.listFunc().then((response) => {
    buildTreeOptions(response.data);
    const parentId = row && row.id ? row.id : 0;
    catEditDialogRef.value.open({
      title: `添加${props.titleBase}`,
      nameLabel: props.nameLabel,
      treeOptions: treeOptions.value,
      form: { parentId },
      rules: rules.value,
    });
  });
}

async function handleUpdate(row) {
  const response = await props.listFunc();
  const filtered = response.data.filter((d) => {
    return (
      d.id !== row.id &&
      !(
        d.parentId != null &&
        d.parentId.toString().split(",").includes(row.id.toString())
      )
    );
  });
  buildTreeOptions(filtered);
  props.getFunc(row.id).then((res) => {
    catEditDialogRef.value.open({
      title: `修改${props.titleBase}`,
      nameLabel: props.nameLabel,
      treeOptions: treeOptions.value,
      form: res.data,
      rules: rules.value,
    });
  });
}

function onDialogSubmit(payload) {
  if (payload.id != null) {
    props
      .updateFunc(payload)
      .then(() => {
        proxy.$modal.msgSuccess("修改成功");
        handleQueryClick();
      })
      .catch(() => {});
  } else {
    props
      .addFunc(payload)
      .then(() => {
        proxy.$modal.msgSuccess("新增成功");
        handleQueryClick();
      })
      .catch(() => {});
  }
}

function onDialogCancel() {}

function handleDelete(row) {
  const id = row.id;
  proxy.$modal
    .confirm("是否确认删除" + props.titleBase + '编号为"' + id + '"的数据项？')
    .then(function () {
      return props.delFunc(id);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}
let loading = ref(false);
function handleDeleteSelected() {

  if (!selection.rows.length) return;
  const ids = selection.rows.map((item) => item.id);
  if (props.batchDelCheckFunc) {
    loading.value = true;
    props
      .batchDelCheckFunc(ids)
      .then((res) => {
        loading.value = false;

        const {
          cannotDeleteCount = 0,
          canDeleteIds = [],
          canDeleteCount = 0,
        } = res?.data || {};

        return ElMessageBox.confirm(
          `可删除${canDeleteCount}个，不可删除${cannotDeleteCount}个，是否删除可删部分`,
          "系统提示",
          {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning",
          }
        ).then(() => {
          if (canDeleteCount === 0) {
            ElMessage.success("执行成功");
            return;
          } else {
            return props.delFunc(canDeleteIds).then(() => {
              ElMessage.success("删除成功");
              tableRef.value.getList();
            });
          }
        });
      })
      .finally(() => {});
  } else {
    const invalidIds = [];
// 循环判断
    selection.rows.forEach(item => {
      // 当 validFlag 为 false 时，记录 id
      if (item.validFlag === false) {
        invalidIds.push(item.id);
      }
    });
    if (!invalidIds.length) {
      ElMessage.info("请选择已禁用的类目");
      return;
    }
    ElMessageBox.confirm(
      `可删除${invalidIds.length}个，不可删除${ids.length-invalidIds.length}个，是否删除可删部分`,
      "系统提示",
      { confirmButtonText: "确定", cancelButtonText: "取消", type: "warning" }
    )
      .then(() => props.delFunc(invalidIds))
      .then(() => {
        ElMessage.success("删除成功");
        tableRef.value.getList();
      });
  }
}

const data = reactive({
  form: {},
  rules: {
    name: [
      {
        required: true,
        message: `${props.nameLabel}不能为空`,
        trigger: "blur",
      },
    ],
    parentId: [
      { required: true, message: "上级类目不能为空", trigger: "blur" },
    ],
  },
});
const { form, rules } = toRefs(data);

defineExpose({
  refresh: handleQueryClick,
  tableStore,
});

props.listFunc().then((response) => buildTreeOptions(response.data));
</script>

<style lang="scss" scoped>
:deep(.cat-page__create-time .cell) {
  white-space: nowrap;
  word-break: keep-all;
}
</style>
