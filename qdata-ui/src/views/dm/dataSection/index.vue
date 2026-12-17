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
  <div class="app-container" ref="appContainer">
    <qt-guide-tip tip-id="dm/dataSection.list" />
    <div>
      <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
        <template #search>
          <div v-hasPermi="['dm:dataSection:list']">
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              :table-ref="tableRef"
            />
          </div>
        </template>

        <template #actions-data>
          <el-button
            type="primary"
            plain
            icon="Plus"
            v-hasPermi="['dm:dataSection:add']"
            @click="handleAdd"
          >
            新增
          </el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="!selectedIds.length"
            v-hasPermi="['dm:dataSection:remove']"
            @click="handleDelete()"
          >
            批量删除
          </el-button>
        </template>

        <qt-table v-bind="tableStore" ref="tableRef">
          <template #sectionInfo="{ row }">
            <div class="qt-table-info">
              <div class="qt-table-info__main">
                <img :src="getIcon(row.icon)" alt="" class="info-icon" />
                <el-link
                  type="primary"
                  :underline="false"
                  class="info-title text-ellipsis section-info-title"
                  :title="formatSectionTitle(row)"
                  @click="handleDetail(row)"
                  >{{ formatSectionTitle(row) }}</el-link
                >
              </div>
              <div
                v-if="row.description"
                class="info-desc text-ellipsis"
                :title="row.description"
              >
                {{ row.description }}
              </div>
            </div>
          </template>
          <template #planningCounts="{ row }">
            <div class="planning-counts">
              <qt-dict-tag
                type="primary"
                class="planning-tag"
                @click="goThemeDomain(row)"
                >主题域{{ row.themeDomainCount ?? 0 }}</qt-dict-tag
              >
              <qt-dict-tag
                type="primary"
                class="planning-tag"
                @click="goBusinessEntity(row, '1')"
              >
                业务对象{{ row.businessObjectCount ?? 0 }}
              </qt-dict-tag>
              <qt-dict-tag
                type="primary"
                class="planning-tag"
                @click="goBusinessEntity(row, '2')"
              >
                业务活动{{ row.businessActivityCount ?? 0 }}
              </qt-dict-tag>
            </div>
          </template>

          <template #architectUserId="{ row }">
            <div class="architect-info">
              <span>{{ getUserName(row.architectUserId) }}</span>
              <small>{{ row.architectUserContactNumber || "-" }}</small>
            </div>
          </template>

          <template #createBy="{ row }">
            <div class="architect-info">
              <span>{{ row.createBy || "-" }}</span>
              <small>{{ getCreatorPhone(row) }}</small>
            </div>
          </template>

          <template #validFlag="{ row }">
            <el-switch
              v-model="row.validFlag"
              :loading="statusLoadingIds.has(String(row.id))"
              :disabled="statusLoadingIds.has(String(row.id))"
              v-hasPermi="['dm:dataSection:edit']"
              @change="(value) => handleStatusChange(row, value)"
            />
          </template>

          <template #handle="{ row }">
            <el-button
              link
              type="primary"
              icon="View"
              v-hasPermi="['dm:dataSection:query']"
              @click="handleDetail(row)"
            >
              详情
            </el-button>
            <el-button
              link
              type="primary"
              icon="Edit"
              :disabled="row.validFlag === true"
              v-hasPermi="['dm:dataSection:edit']"
              @click="handleUpdate(row)"
            >
              修改
            </el-button>
            <el-popover placement="bottom" :width="150" trigger="click">
              <template #reference>
                <el-button link type="primary" icon="ArrowDown">更多</el-button>
              </template>
              <div style="width: 100px" class="butgdlist task-action-list">
                <el-button
                  link
                  type="primary"
                  v-hasPermi="['dm:themeDomain:add']"
                  @click="openThemeDomainDialog(row)"
                >
                  <qt-svg-icon icon-class="add-theme-domain" />
                  新增主题域
                </el-button>
                <el-button
                  link
                  type="primary"
                  v-hasPermi="['dm:entity:add']"
                  @click="openBusinessEntityDialog(row)"
                >
                  <qt-svg-icon icon-class="add-business-entity" />
                  新增业务实体
                </el-button>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  :disabled="row.validFlag === true"
                  v-hasPermi="['dm:dataSection:remove']"
                  @click="handleDelete(row)"
                >
                  删除
                </el-button>
              </div>
            </el-popover>
          </template>
        </qt-table>
      </qt-wrap>
    </div>

    <data-section-form-dialog
      v-model="formVisible"
      :mode="formMode"
      :initial-data="formData"
      :initial-step="formInitialStep"
      :theme-domain-code="formThemeDomainCode"
      :submitting="submitting"
      @submit="handleSubmit"
    />

    <theme-domain-form-dialog
      v-model="themeDomainVisible"
      mode="create"
      :data-section-id="String(themeDomainBoard.id || '')"
      :data-section-name="themeDomainBoard.name || ''"
      :parent-options="themeDomainParentOptions"
      :manager-options="themeDomainManagerOptions"
      :initial-data="{ parentId: '0' }"
      :submitting="themeDomainSubmitting"
      @submit="handleThemeDomainSubmit"
    />
    <business-entity-dialog
      v-model="entityVisible"
      mode="create"
      :data-board-name="entityBoard.name || ''"
      :data-section-id="String(entityBoard.id || '')"
      :theme-domain-options="entityThemeDomains"
      :entity-options="entityOptions"
      :unavailable-flow-event-ids="entityConstraints.unavailableFlowEventIds"
      :unavailable-before-entity-ids="
        entityConstraints.unavailableBeforeEntityIds
      "
      :submitting="entitySubmitting"
      :close-on-confirm="false"
      @confirm="handleEntitySubmit"
    />
  </div>
</template>

<script setup name="DataSection">
import { getCurrentInstance, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { deptUserTree } from "@/api/system/system/user.js";
import {
  addDataSection,
  checkDataSectionBatchDelete,
  delDataSection,
  getDataSection,
  listDataSection,
  updateDataSection,
  updateDataSectionStatus,
} from "@/api/dm/dataSection/dataSection.js";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";
import QtWrap from "@/components/QtWrap/index.vue";
import QtSearchBar from "@/components/QtSearchBar/index.vue";
import QtTable from "@/components/QtTable/index.vue";
import DataSectionFormDialog from "./components/dataSectionFormDialog.vue";
import ThemeDomainFormDialog from "@/views/dm/themeDomain/components/themeDomainFormDialog.vue";
import BusinessEntityDialog from "@/views/dm/themeDomain/components/businessEntityDialog.vue";
import {
  addDmEntity,
  getDmEntityRelationConstraints,
  listDmEntity,
} from "@/api/dm/entity/entity.js";
import {
  addThemeDomain,
  listThemeDomain,
} from "@/api/dm/themeDomain/themeDomain.js";

const { proxy } = getCurrentInstance();
const router = useRouter();
const defaultSectionIcon = new URL(
  "../../../assets/modules/dm/icons/model/data-section-default-icon-small.svg",
  import.meta.url
).href;
const tableRef = ref(null);
const selectedIds = ref([]);
const managerOptions = ref([]);
const userNameMap = ref({});
const formVisible = ref(false);
const formMode = ref("create");
const formInitialStep = ref(0);
const formData = ref({});
const formThemeDomainCode = ref("");
const submitting = ref(false);
const statusLoadingIds = ref(new Set());
const themeDomainVisible = ref(false);
const themeDomainBoard = ref({});
const themeDomainParentOptions = ref([]);
const themeDomainManagerOptions = ref([]);
const themeDomainSubmitting = ref(false);
const entityVisible = ref(false);
const entityBoard = ref({});
const entityThemeDomains = ref([]);
const entityOptions = ref([]);
const entityConstraints = ref({
  unavailableFlowEventIds: [],
  unavailableBeforeEntityIds: [],
});
const entitySubmitting = ref(false);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      rowKey: "id",
      stripe: true,
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange(selection) {
        selectedIds.value = selection.map((item) => item.id);
      },
    },
  },
  columns: [
    { type: "selection", width: 55 },
    {
      prop: "id",
      label: "编号",
      width: 80,
      align: "left",
      sortable: true,
      sortableKey: "id",
    },
    {
      label: "数据板块信息",
      minWidth: 390,
      align: "left",
      slot: "sectionInfo",
    },
    {
      label: "板块规划",
      slot: "planningCounts",
      minWidth: 340,
      align: "left",
    },

    {
      label: "状态",
      prop: "validFlag",
      slot: "validFlag",
      width: 145,
      align: "center",
    },
    {
      label: "板块架构师",
      prop: "architectUserId",
      slot: "architectUserId",
      width: 120,
      align: "left",
      showOverflowTooltip: true,
    },
    {
      label: "创建人",
      prop: "createBy",
      slot: "createBy",
      width: 130,
      align: "left",
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 165,
      align: "left",
    },
    {
      label: "操作",
      slot: "handle",
      fixed: "right",
      width: 220,
      align: "center",
    },
  ],
  func: queryDataSection,
  params: {
    keyword: undefined,
    architectUserId: undefined,
    orderByColumn: "create_time",
    isAsc: "desc",
  },
  events: {},
});

const searchStore = reactive({
  items: [
    {
      label: "模块名称",
      prop: "keyword",
      component: {
        is: "input",
        placeholder: "请输入名称或英文名",
        clearable: true,
      },
    },
    {
      label: "板块架构师",
      prop: "architectUserId",
      component: {
        is: "tree-select",
        data: managerOptions,
        props: { value: "userId", label: "nickName", children: "children" },
        valueKey: "userId",
        placeholder: "请选择板块架构师",
        checkStrictly: true,
        filterable: true,
        clearable: true,
      },
    },
  ],
});

onMounted(loadUsers);

async function queryDataSection(params) {
  const requestParams = {
    ...params,
    isAsc:
      params.isAsc === "ascending"
        ? "asc"
        : params.isAsc === "descending"
        ? "desc"
        : params.isAsc,
  };
  const response = await listDataSection(requestParams);
  if (Array.isArray(response.data?.rows)) {
    response.data.rows = response.data.rows.map((row) => ({
      ...row,
      validFlag: isEnabled(row.validFlag),
    }));
  }
  return response;
}

async function loadUsers() {
  const response = await deptUserTree();
  managerOptions.value = response.data || [];
  userNameMap.value = buildUserNameMap(managerOptions.value);
}

function buildUserNameMap(nodes, result = {}) {
  nodes.forEach((node) => {
    if (node.userId !== null && node.userId !== undefined) {
      result[String(node.userId)] = node.nickName || String(node.userId);
    }
    if (Array.isArray(node.children)) {
      buildUserNameMap(node.children, result);
    }
  });
  return result;
}

function getUserName(id) {
  if (id === null || id === undefined || id === "") return "-";
  return userNameMap.value[String(id)] || String(id);
}

function getCreatorPhone(row = {}) {
  if (row.createPhone || row.creatorPhone)
    return row.createPhone || row.creatorPhone;
  const user = findUser(row.creatorId);
  return user?.phonenumber || user?.phoneNumber || "-";
}

function findUser(userId) {
  if (userId === null || userId === undefined || userId === "") return null;
  return findUserInTree(managerOptions.value, userId);
}

function findUserInTree(nodes, userId) {
  for (const node of nodes || []) {
    if (String(node.userId) === String(userId)) return node;
    const child = findUserInTree(node.children, userId);
    if (child) return child;
  }
  return null;
}

function formatSectionTitle(row = {}) {
  const name = row.name || "-";
  const engName = row.engName ? `（${row.engName}）` : "";
  return `${name}${engName}`;
}

function getIcon(icon) {
  if (icon) {
    return import.meta.env.VITE_APP_BASE_API + icon;
  }
  return defaultSectionIcon;
}

function isEnabled(value) {
  return value === true || value === 1 || value === "1";
}

function handleAdd() {
  formMode.value = "create";
  formInitialStep.value = 0;
  formData.value = {};
  formThemeDomainCode.value = "";
  formVisible.value = true;
}

async function handleUpdate(row) {
  const [response, themeDomainCode] = await Promise.all([
    getDataSection(row.id),
    loadFirstThemeDomainCode(row.id),
  ]);
  formMode.value = "edit";
  formInitialStep.value = 0;
  formData.value = response.data || {};
  formThemeDomainCode.value = themeDomainCode;
  formVisible.value = true;
}

function handleDetail(row) {
  router.push({
    path: "/dm/dataSection/detail",
    query: { id: row.id },
  });
}

async function handleSubmit(payload) {
  if (submitting.value) return;
  submitting.value = true;
  try {
    if (payload.id !== null && payload.id !== undefined) {
      await updateDataSection(payload);
      proxy.$modal.msgSuccess("修改成功");
    } else {
      await addDataSection(payload);
      proxy.$modal.msgSuccess("新增成功");
    }
    formVisible.value = false;
    tableRef.value?.getList();
  } finally {
    submitting.value = false;
  }
}

async function handleStatusChange(row, value) {
  const id = String(row.id);
  const text = value === true ? "启用" : "禁用";

  try {
    await proxy.$modal.confirm(`确认要"${text}","${row.name}"数据板块吗？`);
  } catch {
    row.validFlag = !value;
    return;
  }

  if (
    value === false &&
    [
      row.themeDomainCount,
      row.businessObjectCount,
      row.businessActivityCount,
    ].some((count) => Number(count || 0) > 0)
  ) {
    row.validFlag = true;
    proxy.$modal.msgWarning(
      "数据板块存在主题域、业务对象或业务活动引用，不能禁用"
    );
    return;
  }

  setStatusLoading(id, true);
  try {
    await updateDataSectionStatus({ id: row.id, validFlag: value });
    proxy.$modal.msgSuccess(`${text}成功`);
    tableRef.value?.getList();
  } catch {
    row.validFlag = !value;
  } finally {
    setStatusLoading(id, false);
  }
}

function setStatusLoading(id, loading) {
  const next = new Set(statusLoadingIds.value);
  if (loading) next.add(id);
  else next.delete(id);
  statusLoadingIds.value = next;
}

// 批量删除: 可删范围由后端 batchDeleteCheck 判定, 文案与提示统一走 @/utils/batchDelete
function handleDelete(row) {
  const isSingle = !!row?.id;
  return batchDelete({
    rows: isSingle ? [row] : selectedIds.value.map((id) => ({ id })),
    checkApi: (ids) => checkDataSectionBatchDelete(ids),
    remove: (ids) => delDataSection(ids.join(",")),
    onSuccess: () => {
      selectedIds.value = [];
      tableRef.value?.getList();
    },
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("数据板块", row.id) : undefined,
  });
}

function goThemeDomain(row = {}) {
  if (!row?.id) return;
  router.push({
    path: "/dm/business/themeDomain",
    query: {
      dataSectionId: row.id,
      dataSectionName: row.name || "",
    },
  });
}

function goBusinessEntity(row = {}, entityType) {
  console.log("Navigating to business entity", row, entityType);
  if (!row?.id) return;
  router.push({
    path: "/dm/dataSection/detail",
    query: {
      id: row.id,
      tab: "entity",
      entityType: entityType,
    },
  });
}

async function loadFirstThemeDomainCode(dataSectionId) {
  try {
    const response = await listThemeDomain({
      dataSectionId,
      parentId: "0",
    });
    const firstDomain = response?.data?.[0];
    // 命名预览跟随当前板块下第一条主题域缩写。
    return String(firstDomain?.engName || firstDomain?.code || "").trim();
  } catch {
    return "";
  }
}

async function openThemeDomainDialog(row = {}) {
  if (!row?.id) return;
  themeDomainBoard.value = row;
  try {
    const [parentResponse, managerResponse] = await Promise.all([
      listThemeDomain({ dataSectionId: row.id }),
      deptUserTree(),
    ]);
    const options = (parentResponse?.data || []).map((domain) => ({
      ...domain,
      id: String(domain.id),
      parentId: String(domain.parentId ?? "0"),
    }));
    themeDomainParentOptions.value = [
      {
        id: "0",
        name: "顶级节点",
        children: proxy.handleTree(options, "id", "parentId"),
      },
    ];
    themeDomainManagerOptions.value = managerResponse?.data || [];
  } catch {
    themeDomainParentOptions.value = [];
    themeDomainManagerOptions.value = [];
  }
  themeDomainVisible.value = true;
}

async function handleThemeDomainSubmit(payload) {
  if (themeDomainSubmitting.value) return;
  themeDomainSubmitting.value = true;
  try {
    await addThemeDomain({
      ...payload,
      dataSectionId: themeDomainBoard.value.id,
    });
    proxy.$modal.msgSuccess("新增成功");
    themeDomainVisible.value = false;
    tableRef.value?.getList();
  } finally {
    themeDomainSubmitting.value = false;
  }
}

async function openBusinessEntityDialog(row) {
  if (!row?.id) return;
  entityBoard.value = row;
  try {
    const [domains, entities, constraints] = await Promise.all([
      listThemeDomain({ dataSectionId: row.id }),
      listDmEntity({ pageNum: 1, pageSize: 1000, dataSectionId: row.id }),
      getDmEntityRelationConstraints(),
    ]);
    entityThemeDomains.value = domains?.data || [];
    const page = entities?.data || {};
    entityOptions.value = (page.rows || page.list || []).map((item) => ({
      ...item,
      type:
        String(item.entityType) === "2"
          ? String(item.businessType) === "2"
            ? "业务流程"
            : "业务事件"
          : String(item.objType) === "2"
          ? "层级对象"
          : "普通对象",
    }));
    entityConstraints.value = constraints?.data || {
      unavailableFlowEventIds: [],
      unavailableBeforeEntityIds: [],
    };
  } catch {
    entityThemeDomains.value = [];
    entityOptions.value = [];
    entityConstraints.value = {
      unavailableFlowEventIds: [],
      unavailableBeforeEntityIds: [],
    };
  }
  entityVisible.value = true;
}

async function handleEntitySubmit(form) {
  if (entitySubmitting.value) return;
  entitySubmitting.value = true;
  const toId = (value) => (value == null || value === "" ? null : value);
  const arrayOrNull = (value) =>
    Array.isArray(value) && value.length ? value : null;
  try {
    await addDmEntity({
      dataSectionId: entityBoard.value.id,
      themeDomainId: toId(form.themeDomainId),
      themeDomainCode: form.themeDomainCode,
      name: form.name,
      engName: form.engName,
      entityType: form.entityType === "activity" ? "2" : "1",
      objType:
        form.entityType === "object"
          ? { 普通对象: "1", 层级对象: "2" }[form.objectType] || form.objectType
          : null,
      businessType:
        form.entityType === "activity"
          ? { 业务事件: "1", 业务流程: "2" }[form.objectType] || form.objectType
          : null,
      ownerUserId: toId(form.ownerUserId),
      ownerUserContactNumber: form.contact,
      parentEntityId: toId(form.parentEntityId),
      relEntityIds: arrayOrNull(form.relEntityIds),
      beforeEntityIds: arrayOrNull(form.beforeEntityIds),
      flowEventIds: arrayOrNull(form.processEvents),
      description: form.description,
      validFlag: form.validFlag ?? 0,
    });
    proxy.$modal.msgSuccess("新增成功");
    entityVisible.value = false;
    tableRef.value?.getList();
  } finally {
    entitySubmitting.value = false;
  }
}
</script>

<style scoped lang="scss">
.section-info-title {
  max-width: calc(100% - 22px);

  :deep(.el-link__inner) {
    display: block;
    min-width: 0;
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  margin: 0 auto;
}

.task-action-list :deep(.el-button) {
  width: 100%;
  justify-content: flex-start;
  margin-left: 0;
}

.task-action-list :deep(.svg-icon) {
  margin-right: 6px;
}

.architect-info {
  display: flex;
  min-width: 0;
  flex-direction: column;

  > span,
  > small {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  > small {
    color: var(--el-text-color-secondary);
    font-size: 12px;
  }
}

.planning-counts {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 2px var(--qt-space-2);
}

.planning-counts .planning-tag {
  cursor: pointer;
}
</style>
