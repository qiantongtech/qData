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
      >{{ td('common.button.add') }}</el-button>
      <el-button
        type="danger"
        plain
        icon="Delete"
        :disabled="!selection.rows.length"
        v-hasPermi="[`${permBase}:remove`]"
        @click="handleDeleteSelected"
      >
        {{ td('common.button.delete') }}
      </el-button>
      <el-button
        type="primary"
        plain
        @click="toggleExpandAll"
        class="toggle-expand-all"
      >
        <qt-svg-icon v-if="defaultExpandAll" icon-class="toggle" />
        <qt-svg-icon v-else icon-class="expand" />
        <span>{{ defaultExpandAll ? td('common.button.fold') : td('common.button.expand') }}</span>
      </el-button>
    </template>
    <qt-table v-bind="tableStore" :key="tableKey" ref="tableRef">
      <template #validFlag="{ row }">
        <el-switch style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949;"
          v-model="row.validFlag"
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
        >{{ td('common.button.update') }}</el-button>
        <el-button
          link
          type="primary"
          icon="Plus"
          @click="handleAdd(row)"
          v-hasPermi="[`${permBase}:add`]"
        >{{ td('common.button.add') }}</el-button>
        <el-button
          link
          type="danger"
          icon="Delete"
          @click="handleDelete(row)"
          v-hasPermi="[`${permBase}:remove`]"
          :disabled="row.validFlag"
        >{{ td('common.button.delete') }}</el-button>
      </template>
    </qt-table>
  </qt-wrap>

  <CatEditDialog
    ref="catEditDialogRef"
    @cancel="onDialogCancel"
    @submit="onDialogSubmit"
  />
</template>

<script setup>
import { useI18n } from 'vue-i18n'

const props = defineProps({
  listFunc: { type: Function, required: true },
  getFunc: { type: Function, required: true },
  delFunc: { type: Function, required: true },
  addFunc: { type: Function, required: true },
  updateFunc: { type: Function, required: true },
  batchDelCheckFunc: { type: Function, required: false, default: undefined },
  nameLabel: { type: String, default: "Category Name" },
  titleBase: { type: String, default: "Category" },
  permBase: { type: String, required: true },
  checkProjectParams: { type: Boolean, default: false },
  compactTime: { type: Boolean, default: false },
  hideRemark: { type: Boolean, default: false },
});

import {
  ref,
  reactive,
  toRefs,
  getCurrentInstance,
  watch,
  computed,
} from "vue";

import CatEditDialog from "./catEditDialog.vue";
import useUserStore from "@/store/system/user";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const userStore = useUserStore();

const effectiveNameLabel = computed(() => props.nameLabel || td('att.common.categoryName'));
const effectiveTitleBase = computed(() => props.titleBase || td('att.common.category'));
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
      label: `${effectiveNameLabel.value}`,
      prop: "name",
      width: 220,
      align: "left",
    },
    {
      label: computed(()=>td('common.texts.description')),
      prop: "description",
      align: "left",
      width: 240,
      showOverflowTooltip: { effect: "light" },
    },
    { label: computed(()=>td('common.texts.status')), prop: "validFlag", slot: "validFlag", align: "center" },
    {
      label: computed(()=>td('common.texts.sortOrder')),
      prop: "sortOrder",
      sortable: true,
      sortableKey: "sortOrder",
    },
    {
      label: computed(()=>td('common.texts.remark')),
      prop: "remark",
      width: 200,
      showOverflowTooltip: { effect: "light" },
    },
    { label: computed(()=>td('common.texts.createdBy')), prop: "createBy" },
    {
      label: computed(()=>td('common.texts.createdTime')),
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
    },
    { label: computed(()=>td('common.texts.operation')), width: 240, slot: "action", align: "center" },
  ],
  func: props.listFunc,
  params: {},
  events: {
    formatData: (data) => proxy.handleTree(data, "id", "parentId"),
  },
});

// Compact time columns / hide remark column as needed
if (props.hideRemark) {
  tableStore.columns = tableStore.columns.filter((c) => c.prop !== "remark");
}
if (props.compactTime) {
  tableStore.columns.forEach((c) => {
    if (c.prop === "name") c.width = 280;
    if (c.prop === "description") c.width = 360;
    if (c.prop === "validFlag") c.width = 100;
    if (c.prop === "sortOrder") c.width = 90;
    if (c.prop === "createTime") c.width = 120;
    if (c.prop === "action") c.width = 220;
  });
}

const searchStore = reactive({
  items: [
    {
      label: effectiveNameLabel.value,
      prop: "name",
      align: "left",
      component: { is: "input" },
    },
    {
      label: td('att.common.parentCat'),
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

if (props.checkProjectParams) {
  watch(
    () => userStore.projectCode,
    (val) => {
      if (val) {
        tableStore.params.projectCode = val;
        tableStore.params.projectId = userStore.projectId;
        handleQueryClick();
      }
    },
    { immediate: true }
  );
}

function handleStatusChange(row) {
  const text = row.validFlag === true ? td('att.common.enable') : td('att.common.disable');
  const impactText = row.validFlag === false
    ? '停用父类目将同步影响子类目，且不能继续新增任务到该类目。'
    : '';
  proxy.$modal
    .confirm(
      impactText + td('att.common.confirmStatusChangeGeneric', '', { status: text, name: row.name, type: effectiveTitleBase.value })
    )
    .then(function () {
      props
        .updateFunc({
          id: row.id,
          parentId: row.parentId,
          validFlag: row.validFlag,
        })
        .then(() => {
          proxy.$modal.msgSuccess(td('att.common.statusSuccess', '', { status: text }));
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
  const root = { id: 0, name: td('common.texts.topNode'), children: [] };
  root.children = proxy.handleTree(source, "id", "parentId");
  treeOptions.value.push(root);
}

function handleAdd(row) {
  props.listFunc().then((response) => {
    buildTreeOptions(response.data);
    const parentId = row && row.id ? row.id : 0;
    catEditDialogRef.value.open({
      title: td('att.common.add') + effectiveTitleBase.value,
      nameLabel: effectiveNameLabel.value,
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
      d.ID !== row.id &&
      !d.parentId.toString().split(",").includes(row.id.toString())
    );
  });
  buildTreeOptions(filtered);
  props.getFunc(row.id).then((res) => {
    catEditDialogRef.value.open({
      title: td('att.common.edit') + effectiveTitleBase.value,
      nameLabel: effectiveNameLabel.value,
      treeOptions: treeOptions.value,
      form: res.data,
      rules: rules.value,
    });
  });
}

function onDialogSubmit(payload) {
  if (props.checkProjectParams) {
    payload.projectId = userStore.projectId;
    payload.projectCode = userStore.projectCode;
  }
  if (payload.id != null) {
    props
      .updateFunc(payload)
      .then(() => {
        proxy.$modal.msgSuccess(td('common.message.editSuccess'));
        handleQueryClick();
        catEditDialogRef.value.close();
      })
      .catch(() => {
        catEditDialogRef.value.stopLoading();
      });
  } else {
    props
      .addFunc(payload)
      .then(() => {
        proxy.$modal.msgSuccess(td('common.message.addSuccess'));
        handleQueryClick();
        catEditDialogRef.value.close();
      })
      .catch(() => {
        catEditDialogRef.value.stopLoading();
      });
  }
}

function onDialogCancel() {}

function handleDelete(row) {
  const id = row.id;
  const childCount = Array.isArray(row.children) ? row.children.length : 0;
  const confirmText = childCount > 0
    ? `该类目包含${childCount}个子类目，不能直接删除。`
    : td('att.common.confirmDeleteCat', '', { titleBase: effectiveTitleBase.value, id });
  proxy.$modal
    .confirm(confirmText)
    .then(function () {
      if (childCount > 0) return Promise.reject('hasChildren');
      return props.delFunc(id);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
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
          td('att.common.deleteConfirmCount', '', { canDeleteCount, cannotDeleteCount }),
          td('common.message.systemPrompt'),
          {
            confirmButtonText: td('common.button.confirm'),
            cancelButtonText: td('common.button.cancel'),
            type: "warning",
          }
        ).then(() => {
          if (canDeleteCount === 0) {
            ElMessage.success(td('common.message.msgOpSuccess'));
            return;
          } else {
            return props.delFunc(canDeleteIds).then(() => {
              ElMessage.success(td('common.message.deleteSuccess'));
              tableRef.value.getList();
            });
          }
        });
      })
      .finally(() => {});
  } else {
    ElMessageBox.confirm(
      td('att.common.deleteConfirmCount', '', { canDeleteCount: selection.rows.length, cannotDeleteCount: 0 }),
      td('common.message.systemPrompt'),
      { confirmButtonText: td('common.button.confirm'), cancelButtonText: td('common.button.cancel'), type: "warning" }
    )
      .then(() => props.delFunc(ids))
      .then(() => {
        ElMessage.success(td('common.message.deleteSuccess'));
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
        message: td('att.common.nameRequired', { name: effectiveNameLabel.value }),
        trigger: "blur",
      },
    ],
    parentId: [
      { required: true, message: td('att.common.parentCatRequired'), trigger: "blur" },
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

