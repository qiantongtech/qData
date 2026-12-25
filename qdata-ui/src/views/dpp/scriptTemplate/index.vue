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
    <qt-guide-tip tip-id="dpp/tasker/scriptTemplate.list" />
    <el-container v-if="project.projectCode" :key="project.projectCode">
      <DeptTree
        :api="categoryApi"
        :extraParams="project"
        :editable="true"
        :leftWidth="280"
        title="任务类目"
        placeholder="请输入任务类目名称"
        wrapHeightClass=".main-content"
        @node-click="selectCategory"
      />
      <el-main class="main-content">
        <qt-wrap :columns="columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar :items="items" :params="params" @query="query" @reset="reset" />
          </template>
          <template #actions-data>
            <el-dropdown trigger="click" @command="type => createDialog.open(type, params.catCode)" class="mr10">
              <el-button type="primary" plain icon="Plus">新增<el-icon class="ml5"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="(label, key) in types" :key="key" :command="key">
                    <img :src="getScriptTypeIcon(key)" width="16" class="mr5" alt="" />
                    新增 {{ label }} 模板
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="success" plain icon="CircleCheck"
              :disabled="busy || !selected.some(row => !row.validFlag)" @click="handleBatchEnable">批量启用</el-button>
            <el-button type="warning" plain icon="CircleClose"
              :disabled="busy || !selected.some(row => row.validFlag)" @click="handleBatchDisable">批量禁用</el-button>
            <el-button type="danger" plain icon="Delete"
              :disabled="busy || !selected.length" @click="handleBatchDelete">批量删除</el-button>
          </template>
          <qt-table ref="tableRef" :config="config" :params="params" :columns="columns" :func="loadList">
            <template #type="{ row }">
              {{ types[row.type] }}
            </template>
            <template #category="{ row }">{{ categories.get(String(row.catId))?.name || row.catCode || '-' }}</template>
            <template #validFlag="{ row }">
              <el-switch :model-value="row.validFlag" :disabled="busy"
                @change="value => apply(value ? '启用' : '禁用', [row])" />
            </template>
            <template #handle="{ row }">
              <el-button link type="primary" icon="View" @click="go('detail', row.id)">详情</el-button>
              <el-button link type="primary" icon="Edit" :disabled="row.validFlag" @click="go('edit', row.id)">修改</el-button>
              <el-button link type="danger" icon="Delete" :disabled="busy || row.validFlag" @click="apply('删除', [row])">删除</el-button>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <TemplateCreateDialog ref="createDialog" :project-code="project.projectCode"
      :categories="categoryList" @created="id => go('edit', id)" />
  </div>
</template>

<script setup name="ScriptTemplates">
import { computed, getCurrentInstance, onActivated, onDeactivated, reactive, ref, watch } from "vue";
import { useRouter } from "vue-router";
import { ArrowDown } from "@element-plus/icons-vue";
import useUserStore from "@/store/system/user";
import TemplateCreateDialog from "./TemplateCreateDialog.vue";
import DeptTree from "@/components/QtTree/index.vue";
import { listAttTaskCat, getAttTaskCat, addAttTaskCat, updateAttTaskCat, delAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import { getScriptTypeIcon } from "@/views/dpp/task/developTask/taskIcon";
import { listTemplates, changeTemplateStatus, deleteTemplates, types } from "@/api/dpp/scriptTemplate";
import { batchDelete } from "@/utils/batchDelete";
import { batchEnable, batchDisable } from "@/utils/batchEnable";

const { proxy } = getCurrentInstance();
const router = useRouter();
const user = useUserStore();
const project = computed(() => ({ projectId: user.projectId, projectCode: user.projectCode }));
const tableRef = ref();
const selected = ref([]);
const busy = ref(false);
const params = reactive({ name: null, type: null, validFlag: null, catCode: null });
const categories = ref(new Map());
const createDialog = ref();
const categoryList = computed(() => [...categories.value.values()]);
const categoryApi = {
  async list(p) {
    const response = await listAttTaskCat(p);
    if (p.projectCode === user.projectCode) {
      categories.value = new Map(response.data.map(item => [String(item.id), item]));

    }
    return response;
  },
  get: getAttTaskCat,
  add: addAttTaskCat,
  update: updateAttTaskCat,
  del: delAttTaskCat,
};

const items = [
  { label: "模板名称", prop: "name", component: { is: "input", placeholder: "请输入模板名称" } },
  { label: "模板类型", prop: "type", component: { is: "select",
    options: Object.entries(types).map(([value, label]) => ({ value, label })) } },
  { label: "模板状态", prop: "validFlag", component: { is: "select", options: [
    { label: "启用", value: true }, { label: "禁用", value: false },
  ] } },
];
const config = { table: { stripe: true, rowKey: "id", onSelectionChange: rows => selected.value = rows } };
const columns = reactive([
  { type: "selection", width: 55 },
  { label: "编号", prop: "id", width: 80 },
  { label: "模板信息", prop: "name", align: "left", minWidth: 260,
    info: { icon: row => getScriptTypeIcon(row.type), title: "name", desc: "description", click: row => go("detail", row.id) } },
  { label: "模板类型", prop: "type", slot: "type", align: "left", width: 135 },
  { label: "任务类目", prop: "catId", slot: "category", align: "left", minWidth: 125 },
  { label: "模板状态", prop: "validFlag", slot: "validFlag", width: 100 },
  { label: "负责人", width: 130, align: "left", list: [{ prop: "ownerName" }, { prop: "contactNumber" }] },
  { label: "创建人", width: 130, align: "left", list: [{ prop: "createBy" }, { prop: "createPhone" }] },
  { label: "创建时间", prop: "createTime", sortable: "custom", sortableKey: "create_time", align: "left", headerAlign: "left", date: true, width: 150 },
  { label: "操作", slot: "handle", fixed: "right", width: 220 },
]);

function loadList(p) {
  return listTemplates({ ...p, orderByColumn: p.isAsc ? p.orderByColumn : undefined, projectCode: user.projectCode });
}

function query() {
  tableRef.value?.resetQuery();
}

function reset() {
  Object.assign(params, { name: null, type: null, validFlag: null });
  query();
}

function selectCategory(node) {
  params.catCode = node.code;
  query();
}

function go(page, id) {
  router.push({ path: "/dpp/scriptTemplate/" + page, query: { id, projectCode: user.projectCode } });
}

function handleBatchDelete() {
  return batchDelete({
    rows: selected.value,
    blocked: row => row.validFlag,
    remove: ids => deleteTemplates(ids, user.projectCode),
    loading: busy,
    onSuccess: () => {
      tableRef.value?.elTableRef?.clearSelection();
      query();
    },
  });
}

function handleBatchEnable() {
  return batchEnable({
    rows: selected.value,
    isEnabled: row => row.validFlag,
    update: row => changeTemplateStatus([row.id], user.projectCode, true),
    entityName: "脚本模板",
    showResultCounts: true,
    unit: "个",
    loading: busy,
    onDone: () => query(),
  });
}

function handleBatchDisable() {
  return batchDisable({
    rows: selected.value,
    isEnabled: row => row.validFlag,
    update: row => changeTemplateStatus([row.id], user.projectCode, false),
    entityName: "脚本模板",
    showResultCounts: true,
    unit: "个",
    loading: busy,
    onDone: () => query(),
  });
}

async function apply(action, rows) {
  if (action === "删除" && rows.some(row => row.validFlag)) {
    proxy.$modal.msgWarning("启用中的模板不可删除，请先禁用");
    return;
  }
  const ids = rows.map(row => row.id);
  const projectCode = user.projectCode;
  const label = ids.length === 1 ? "「" + rows[0].name + "」" : "选中的 " + ids.length + " 个模板";
  const tip = action === "删除" ? "已通过模板创建的开发任务不受影响。" : "";
  if (!await proxy.$modal.confirm("确定" + action + label + "吗？" + tip).then(() => true, () => false)) return;
  if (projectCode !== user.projectCode) return;
  busy.value = true;
  try {
    if (action === "删除") await deleteTemplates(ids, projectCode);
    else await changeTemplateStatus(ids, projectCode, action === "启用");
    proxy.$modal.msgSuccess(action + "成功");
    tableRef.value?.elTableRef?.clearSelection();
    query();
  } finally {
    busy.value = false;
  }
}

watch(project, () => {
  selected.value = [];
  categories.value = new Map();
  Object.assign(params, { name: null, type: null, validFlag: null, catCode: null });
});

let returning = false;
onDeactivated(() => { returning = true; });
onActivated(() => {
  if (returning) tableRef.value?.getList();
});
</script>
