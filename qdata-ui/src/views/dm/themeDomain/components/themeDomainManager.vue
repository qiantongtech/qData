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
  <div class="theme-domain-manager">
    <qt-wrap :columns="tableStore.columns" :table-ref="tableRef">
      <template #search>
        <qt-search-bar
          :items="searchItems"
          :params="queryParams"
          :table-ref="searchTableRef"
          @reset="handleSearchReset"
        />
      </template>

      <template #actions-data>
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd()"
          v-hasPermi="['dm:themeDomain:add']"
        >
          新增
        </el-button>
        <el-button
          class="toggle-expand-all"
          type="primary"
          plain
          @click="toggleExpandAll"
        >
          <qt-svg-icon v-if="defaultExpandAll" icon-class="toggle" />
          <qt-svg-icon v-else icon-class="expand" />
          <span>{{ defaultExpandAll ? "折叠" : "展开" }}</span>
        </el-button>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #entityCount="{ row }">{{ row.entityCount ?? 0 }}个</template>
        <template #themeInfo="{ row }">
          <div class="theme-domain-info">
            <span
              class="theme-domain-info__name"
              :title="formatThemeDomainTitle(row)"
              @click="handleDetail(row)"
            >
              {{ formatThemeDomainTitle(row) }}
            </span>
            <span
              v-if="row.code"
              class="theme-domain-info__code"
              :title="row.code"
            >
              {{ row.code }}
            </span>
          </div>
        </template>
        <template #validFlag="{ row }">
          <el-switch
            v-model="row.validFlag"
            active-color="#13ce66"
            inactive-color="#ff4949"
            @change="handleStatusChange(row)"
            :disabled="!proxy.$auth.hasPermi('dm:themeDomain:edit')"
          />
        </template>
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            icon="View"
            @click="handleDetail(row)"
            v-hasPermi="['dm:themeDomain:query']"
          >
            详情
          </el-button>
          <el-button
            link
            type="primary"
            icon="Edit"
            :disabled="row.validFlag === true"
            @click="handleUpdate(row)"
            v-hasPermi="['dm:themeDomain:edit']"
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
                :disabled="!canAddChild(row)"
                :title="getAddChildDisabledReason(row)"
                @click="handleAdd(row)"
                v-hasPermi="['dm:themeDomain:add']"
              >
                <qt-svg-icon icon-class="add-theme-domain" />
                新增子主题域
              </el-button>
              <el-button
                link
                type="primary"
                @click="handleAddEntity(row)"
                v-hasPermi="['dm:entity:add']"
              >
                <qt-svg-icon icon-class="add-business-entity" />
                新增业务实体
              </el-button>
              <el-button
                link
                type="danger"
                icon="Delete"
                :disabled="row.validFlag === true || deletingId !== null"
                @click="handleDelete(row)"
                v-hasPermi="['dm:themeDomain:remove']"
              >
                删除
              </el-button>
            </div>
          </el-popover>
        </template>
      </qt-table>
    </qt-wrap>
    <theme-domain-form-dialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :data-section-id="currentDataSectionId"
      :data-section-name="props.dataSectionName"
      :parent-options="dialogParentOptions"
      :manager-options="managerOptions"
      :initial-data="dialogInitialData"
      :submitting="submitting"
      @submit="handleSubmit"
    />
    <business-entity-dialog
      v-model="entityDialogVisible"
      mode="create"
      :theme-domain="entityThemeDomain"
      :data-board-name="props.dataSectionName"
      :data-section-id="currentDataSectionId"
      :theme-domain-options="[entityThemeDomain]"
      :entity-options="entityOptions"
      :unavailable-flow-event-ids="relationConstraints.unavailableFlowEventIds"
      :unavailable-before-entity-ids="
        relationConstraints.unavailableBeforeEntityIds
      "
      :close-on-confirm="false"
      :submitting="entitySubmitting"
      :fixed-theme-domain="true"
      @confirm="handleEntityConfirm"
    />
  </div>
</template>

<script setup>
import {
  computed,
  getCurrentInstance,
  nextTick,
  onBeforeUnmount,
  onMounted,
  reactive,
  ref,
  watch,
} from "vue";
import {
  getThemeDomain,
  addThemeDomain,
  updateThemeDomain,
  listThemeDomain,
  delThemeDomain,
} from "@/api/dm/themeDomain/themeDomain.js";
import {
  addDmEntity,
  getDmEntityRelationConstraints,
  listDmEntity,
} from "@/api/dm/entity/entity";
import { deptUserTree } from "@/api/system/system/user.js";
import { deepClone } from "@/utils";
import QtWrap from "@/components/QtWrap";
import QtTable from "@/components/QtTable";
import QtSearchBar from "@/components/QtSearchBar";
import ThemeDomainFormDialog from "./themeDomainFormDialog.vue";
import BusinessEntityDialog from "./businessEntityDialog.vue";

const { proxy } = getCurrentInstance();
const props = defineProps({
  dataSectionId: { type: [String, Number], required: true },
  dataSectionName: { type: String, default: "" },
});
const emit = defineEmits(["detail", "resetSection", "statisticsChanged"]);
const currentDataSectionId = computed(() =>
  props.dataSectionId == null ? "" : String(props.dataSectionId)
);
const tableRef = ref(null);
const parentOptions = ref([]);
const dialogParentOptions = ref([]);
const managerOptions = ref([]);
const dialogVisible = ref(false);
const dialogMode = ref("create");
const dialogInitialData = ref({});
const submitting = ref(false);
const entityDialogVisible = ref(false);
const entityThemeDomain = ref({});
const entityOptions = ref([]);
const relationConstraints = ref({
  unavailableFlowEventIds: [],
  unavailableBeforeEntityIds: [],
});
const entitySubmitting = ref(false);
const deletingId = ref(null);
let entityRequestVersion = 0;
const fullDomains = ref([]);
const queryParams = reactive({ keyword: "", parentId: "" });
const treeSelectProps = { value: "id", label: "name", children: "children" };
let boardVersion = 0;
let listRequestVersion = 0;
let dialogRequestVersion = 0;
let closingDialogAfterSave = false;
let lastSuccessfulResult = { data: [] };
// 公共搜索组件统一调用已有查询处理，查询和重置均回到第一页且只请求一次。
const searchTableRef = { getList: handleQuery, resetQuery: handleQuery };

const searchItems = computed(() => [
  {
    label: "主题域信息",
    prop: "keyword",
    component: {
      is: "input",
      placeholder: "请输入名称、编码或英文缩写",
    },
  },
  {
    label: "上级主题域",
    prop: "parentId",
    component: {
      is: "tree-select",
      data: parentOptions.value,
      props: treeSelectProps,
      valueKey: "id",
      checkStrictly: true,
      placeholder: "请选择上级主题域",
    },
  },
]);

const columns = [
  {
    label: "主题域信息",
    prop: "name",
    slot: "themeInfo",
    minWidth: 250,
    align: "left",
    className: "theme-domain-info-column",
  },
  {
    label: "描述",
    prop: "description",
    minWidth: 260,
    align: "left",
    showOverflowTooltip: true,
  },
  {
    label: "业务实体",
    prop: "entityCount",
    slot: "entityCount",
    width: 90,
    sortable: true,
    sortableKey: "entityCount",
  },
  {
    label: "状态",
    prop: "validFlag",
    slot: "validFlag",
    width: 90,
    align: "left",
  },
  {
    label: "负责人",
    width: 120,
    align: "left",
    list: [
      { prop: "ownerUserName", class: "person-charge-ellipsis" },
      { prop: "ownerUserPhoneNumber" },
    ],
  },
  {
    label: "创建人",
    width: 120,
    align: "left",
    list: [
      { prop: "createBy", class: "person-charge-ellipsis" },
      { prop: "createUserContactNumber" },
    ],
  },
  {
    label: "创建时间",
    prop: "createTime",
    date: true,
    width: 160,
    align: "left",
    sortable: true,
    sortableKey: "createTime",
  },
  { label: "操作", slot: "action", fixed: "right", width: 220 },
];

// 原 QtTable 接线保留，先组树再按根节点自动分页。
const tableStore = reactive({
  config: {
    initResquest: false,
    autoPagination: true,
    notPaginationParams: true,
    sort: true,
    table: {
      rowKey: "id",
      defaultExpandAll: false,
      stripe: true,
      indent: 24,
      defaultSort: { prop: "createTime", order: "descending" },
      treeProps: { children: "children", hasChildren: "hasChildren" },
    },
    pagination: { notAutoScroll: true, params: { pageNum: 1, pageSize: 10 } },
  },
  columns,
  func: fetchThemeDomains,
  params: queryParams,
});
const defaultExpandAll = computed({
  get: () => tableStore.config.table.defaultExpandAll,
  set: (value) => {
    tableStore.config.table.defaultExpandAll = value;
  },
});

function formatThemeDomainTitle(row) {
  return `${row.name || "-"}${row.engName ? `（${row.engName}）` : ""}`;
}

function handleDetail(row) {
  emit("detail", row);
}

async function fetchThemeDomains(params) {
  const dataSectionId = currentDataSectionId.value;
  const requestId = ++listRequestVersion;
  // "全部"态不传 dataSectionId，后端返回所有板块的主题域
  const response = await listThemeDomain({
    ...params,
    ...(dataSectionId ? { dataSectionId } : {}),
    keyword: String(params.keyword ?? "").trim(),
    parentId:
      params.parentId && String(params.parentId) !== "0"
        ? params.parentId
        : undefined,
  });
  if (
    requestId !== listRequestVersion ||
    dataSectionId !== currentDataSectionId.value
  ) {
    return deepClone(lastSuccessfulResult);
  }
  lastSuccessfulResult = {
    ...response,
    data: buildSortedThemeDomainTree(response.data || [], params),
  };
  return deepClone(lastSuccessfulResult);
}

function buildSortedThemeDomainTree(rows, params) {
  const tree = proxy.handleTree(rows, "id", "parentId");
  const sortKey = params.orderByColumn;
  if (!["id", "entityCount", "createTime"].includes(sortKey) || !params.isAsc)
    return tree;
  const direction =
    params.isAsc === "ascending" || params.isAsc === "asc" ? 1 : -1;
  return sortThemeDomainNodes(tree, direction, sortKey);
}

function sortThemeDomainNodes(nodes, direction, sortKey) {
  return [...nodes]
    .sort((left, right) => {
      const comparison =
        sortKey === "createTime"
          ? String(left.createTime ?? "").localeCompare(
              String(right.createTime ?? "")
            )
          : Number(left[sortKey] ?? 0) - Number(right[sortKey] ?? 0);
      return comparison * direction;
    })
    .map((node) => ({
      ...node,
      children: Array.isArray(node.children)
        ? sortThemeDomainNodes(node.children, direction, sortKey)
        : node.children,
    }));
}

function getList() {
  tableRef.value?.getList();
}

function handleQuery() {
  queryParams.keyword = String(queryParams.keyword ?? "").trim();
  tableRef.value?.resetQuery();
}

function handleSearchReset() {
  emit("resetSection");
}

async function getDataTree() {
  const dataSectionId = currentDataSectionId.value;
  const response = await listThemeDomain(
    dataSectionId ? { dataSectionId } : {}
  );
  if (dataSectionId !== currentDataSectionId.value) return;
  fullDomains.value = response.data || [];
  emit("statisticsChanged");
  const options = fullDomains.value.map((row) => ({
    ...row,
    id: String(row.id),
    parentId: String(row.parentId ?? "0"),
  }));
  parentOptions.value = [
    {
      id: "0",
      name: "顶级节点",
      children: proxy.handleTree(options, "id", "parentId"),
    },
  ];
}

function getManagerOptions() {
  deptUserTree().then((response) => {
    managerOptions.value = response.data;
  });
}

async function handleAdd(row) {
  if (submitting.value) return;
  const requestId = ++dialogRequestVersion;
  const dataSectionId = currentDataSectionId.value;
  const version = boardVersion;
  await getDataTree();
  if (!isDialogRequestCurrent(requestId, version, dataSectionId)) return;
  dialogParentOptions.value = deepClone(parentOptions.value);
  dialogMode.value = "create";
  dialogInitialData.value = { parentId: row?.id || "" };
  dialogVisible.value = true;
}

async function handleUpdate(row) {
  if (submitting.value) return;
  const requestId = ++dialogRequestVersion;
  const dataSectionId = currentDataSectionId.value;
  const version = boardVersion;
  const response = await getThemeDomain(row.id);
  if (!isDialogRequestCurrent(requestId, version, dataSectionId)) return;
  await getDataTree();
  if (!isDialogRequestCurrent(requestId, version, dataSectionId)) return;
  const excluded = new Set([String(row.id)]);
  const collect = (nodes) => {
    for (const node of nodes) {
      if (
        excluded.has(String(node.parentId)) &&
        !excluded.has(String(node.id))
      ) {
        excluded.add(String(node.id));
        collect(nodes);
      }
    }
  };
  collect(fullDomains.value);
  const options = fullDomains.value
    .filter((node) => !excluded.has(String(node.id)))
    .map((node) => ({
      ...node,
      id: String(node.id),
      parentId: String(node.parentId ?? "0"),
    }));
  dialogParentOptions.value = [
    {
      id: "0",
      name: "顶级节点",
      children: proxy.handleTree(options, "id", "parentId"),
    },
  ];
  dialogMode.value = "edit";
  dialogInitialData.value = response.data;
  dialogVisible.value = true;
}

async function handleSubmit(payload) {
  if (submitting.value) return;
  const version = boardVersion;
  const dialogVersion = dialogRequestVersion;
  const dataSectionId = currentDataSectionId.value;
  const editing = dialogMode.value === "edit";
  submitting.value = true;
  try {
    if (editing) await updateThemeDomain(payload);
    else await addThemeDomain(payload);
    if (
      !isDialogRequestCurrent(dialogVersion, version, dataSectionId) ||
      !dialogVisible.value
    )
      return;
    proxy.$modal.msgSuccess(editing ? "修改成功" : "新增成功");
    closingDialogAfterSave = true;
    dialogVisible.value = false;
    closingDialogAfterSave = false;
    getList();
    await getDataTree();
  } finally {
    if (isDialogRequestCurrent(dialogVersion, version, dataSectionId))
      submitting.value = false;
  }
}

function isDialogRequestCurrent(requestId, version, dataSectionId) {
  return (
    requestId === dialogRequestVersion &&
    version === boardVersion &&
    dataSectionId === currentDataSectionId.value
  );
}

function handleStatusChange(row) {
  const text = row.validFlag === true ? "启用" : "禁用";
  proxy.$modal
    .confirm(`确认要"${text}","${row.name}"主题域吗？`)
    .then(() => {
      updateThemeDomain({
        id: row.id,
        parentId: row.parentId,
        validFlag: row.validFlag,
      })
        .then(() => {
          proxy.$modal.msgSuccess(text + "成功");
          getList();
        })
        .catch(() => {
          row.validFlag = !row.validFlag;
        });
    })
    .catch(() => {
      row.validFlag = !row.validFlag;
    });
}

function toggleExpandAll() {
  defaultExpandAll.value = !defaultExpandAll.value;
  tableRef.value.reload();
}

async function handleDelete(row) {
  if (deletingId.value !== null) return;
  deletingId.value = String(row.id);
  const version = boardVersion;
  const dataSectionId = currentDataSectionId.value;
  try {
    const response = await listThemeDomain(
      dataSectionId ? { dataSectionId } : {}
    );
    if (
      version !== boardVersion ||
      dataSectionId !== currentDataSectionId.value
    )
      return;

    const domains = response.data || [];
    const current = domains.find((item) => String(item.id) === String(row.id));
    if (!current) {
      proxy.$modal.msgWarning("主题域不存在或已删除");
      getList();
      return;
    }

    const reasons = [];
    if (
      current.validFlag === true ||
      current.validFlag === 1 ||
      current.validFlag === "1"
    ) {
      reasons.push("主题域已启用");
    }
    if (domains.some((item) => String(item.parentId) === String(row.id))) {
      reasons.push("存在子主题域");
    }
    if (Number(current.entityCount || 0) > 0) {
      reasons.push("存在业务实体引用");
    }
    if (Number(current.adsTableCount || 0) > 0) {
      reasons.push("存在ADS应用表引用");
    }
    const canDelete = reasons.length === 0;
    await proxy.$modal.confirm(
      `可删除${canDelete ? 1 : 0}个，不可删除${
        canDelete ? 0 : 1
      }个，是否删除可删部分？`
    );
    if (
      version !== boardVersion ||
      dataSectionId !== currentDataSectionId.value
    )
      return;
    if (!canDelete) {
      proxy.$modal.msgWarning(`${reasons.join("、")}，不能删除`);
      return;
    }
    await delThemeDomain(row.id);
    proxy.$modal.msgSuccess("删除成功");
    getList();
    await getDataTree();
  } catch {
    // 取消确认或请求失败时不执行删除；请求错误由拦截器提示。
  } finally {
    deletingId.value = null;
  }
}

function getDomainDepth(id) {
  let result = 0;
  const visit = (nodes, depth) => {
    for (const node of nodes || []) {
      if (String(node.id) === String(id)) {
        result = depth;
        return true;
      }
      if (visit(node.children, depth + 1)) return true;
    }
    return false;
  };
  visit(parentOptions.value, 0);
  return result || 5;
}

function canAddChild(row) {
  return getDomainDepth(row.id) < 5 && getDirectChildCount(row.id) < 5;
}

function getDirectChildCount(parentId) {
  return fullDomains.value.filter(
    (item) => String(item.parentId ?? "0") === String(parentId)
  ).length;
}

function getAddChildDisabledReason(row) {
  if (getDomainDepth(row.id) >= 5) return "主题域最多支持5层";
  if (getDirectChildCount(row.id) >= 5) return "子主题域最多支持5个";
  return "";
}

async function handleAddEntity(row) {
  const requestId = ++entityRequestVersion;
  entitySubmitting.value = false;
  entityThemeDomain.value = deepClone(row || {});
  try {
    const [response, constraintsResponse] = await Promise.all([
      listDmEntity({
        pageNum: 1,
        pageSize: 1000,
        dataSectionId: currentDataSectionId.value,
      }),
      getDmEntityRelationConstraints(),
    ]);
    if (requestId !== entityRequestVersion) return;
    const page = response?.data || {};
    entityOptions.value = (page.rows || page.list || []).map(
      normalizeEntityOption
    );
    relationConstraints.value = constraintsResponse?.data || {
      unavailableFlowEventIds: [],
      unavailableBeforeEntityIds: [],
    };
  } catch {
    if (requestId !== entityRequestVersion) return;
    entityOptions.value = [];
    relationConstraints.value = {
      unavailableFlowEventIds: [],
      unavailableBeforeEntityIds: [],
    };
  }
  entityDialogVisible.value = true;
}

function normalizeEntityOption(row) {
  const entityType = String(row.entityType ?? "");
  const businessType = String(row.businessType ?? "");
  return {
    ...row,
    type:
      entityType === "2"
        ? businessType === "2"
          ? "业务流程"
          : "业务事件"
        : String(row.objType) === "2"
        ? "层级对象"
        : "普通对象",
  };
}

function toLong(value) {
  if (value === null || value === undefined || value === "") return null;
  if (typeof value === "number")
    return Number.isSafeInteger(value) ? value : null;
  return /^\d+$/.test(String(value)) ? String(value) : null;
}

function buildEntityPayload(form) {
  const objectTypes = { 普通对象: "1", 层级对象: "2" };
  const businessTypes = { 业务事件: "1", 业务流程: "2" };
  const arrOrEmpty = (value) =>
    Array.isArray(value) && value.length ? value : null;
  return {
    id: form.id,
    version: form.version,
    dataSectionId: toLong(currentDataSectionId.value),
    themeDomainId: toLong(entityThemeDomain.value.id),
    themeDomainCode: entityThemeDomain.value.code,
    name: form.name,
    engName: form.engName,
    entityType: form.entityType === "activity" ? "2" : "1",
    objType:
      form.entityType === "object"
        ? objectTypes[form.objectType] || form.objectType
        : null,
    businessType:
      form.entityType === "activity"
        ? businessTypes[form.objectType] || form.objectType
        : null,
    ownerUserId: toLong(form.ownerUserId),
    ownerUserContactNumber: form.contact,
    parentEntityId: toLong(form.parentEntityId),
    relEntityIds: arrOrEmpty(form.relEntityIds),
    beforeEntityIds: arrOrEmpty(form.beforeEntityIds),
    flowEventIds: arrOrEmpty(form.processEvents),
    description: form.description,
    // 新增时默认下线(validFlag=0)，状态变更走专用 updateEntityStatus 接口
    validFlag: form.validFlag ?? 0,
  };
}

async function handleEntityConfirm(form) {
  if (
    entitySubmitting.value ||
    !entityDialogVisible.value ||
    !currentDataSectionId.value ||
    !entityThemeDomain.value.id
  )
    return;
  const requestId = entityRequestVersion;
  const version = boardVersion;
  const dataSectionId = currentDataSectionId.value;
  entitySubmitting.value = true;
  try {
    await addDmEntity(buildEntityPayload(form));
    if (
      requestId !== entityRequestVersion ||
      version !== boardVersion ||
      dataSectionId !== currentDataSectionId.value
    )
      return;
    proxy.$modal.msgSuccess("新增成功");
    entitySubmitting.value = false;
    entityDialogVisible.value = false;
    getList();
  } catch {
    // 请求拦截器已统一展示错误，保留弹窗内容即可。
  } finally {
    if (
      requestId === entityRequestVersion &&
      version === boardVersion &&
      dataSectionId === currentDataSectionId.value
    ) {
      entitySubmitting.value = false;
    }
  }
}

watch(
  currentDataSectionId,
  async () => {
    const version = ++boardVersion;
    listRequestVersion += 1;
    dialogRequestVersion += 1;
    queryParams.keyword = "";
    queryParams.parentId = "";
    parentOptions.value = [];
    fullDomains.value = [];
    dialogVisible.value = false;
    entityDialogVisible.value = false;
    entityRequestVersion += 1;
    entitySubmitting.value = false;
    submitting.value = false;
    lastSuccessfulResult = { data: [] };
    defaultExpandAll.value = false;
    await getDataTree();
    await nextTick();
    if (version === boardVersion) tableRef.value?.resetQuery();
  },
  { immediate: true }
);
watch(
  dialogVisible,
  (visible) => {
    if (visible || closingDialogAfterSave) return;
    dialogRequestVersion += 1;
    submitting.value = false;
  },
  { flush: "sync" }
);
watch(
  entityDialogVisible,
  (visible) => {
    if (visible) return;
    entityRequestVersion += 1;
    entitySubmitting.value = false;
  },
  { flush: "sync" }
);
onMounted(getManagerOptions);
onBeforeUnmount(() => {
  boardVersion += 1;
  listRequestVersion += 1;
  dialogRequestVersion += 1;
  entityRequestVersion += 1;
});
</script>
<style scoped lang="scss">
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

:deep(.el-table .cell) {
  white-space: nowrap !important;
  word-break: keep-all !important;
}

:deep(.el-table .cell.el-tooltip) {
  display: -webkit-box !important;
  overflow: hidden;
  text-overflow: ellipsis;
  word-break: break-all !important;
  white-space: normal !important;
  -webkit-line-clamp: 2 !important;
  -webkit-box-orient: vertical !important;
}

.extend-btn {
  .svg-icon {
    font-size: 12px;
    margin-right: 6px;
  }
}

// 树形前缀保留自身宽度，信息区只占剩余空间，避免整块内容被单元格省略。
:deep(.el-table__body .theme-domain-info-column > .cell) {
  display: flex;
  align-items: flex-start;
}

:deep(.theme-domain-info-column .el-table__indent),
:deep(.theme-domain-info-column .el-table__expand-icon),
:deep(.theme-domain-info-column .el-table__placeholder) {
  flex-shrink: 0;
}

.theme-domain-info {
  display: flex;
  flex: 1;
  min-width: 0;
  flex-direction: column;
  gap: var(--qt-space-1);
}

.theme-domain-info__name,
.theme-domain-info__code {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.theme-domain-info__name {
  color: var(--el-color-primary);
  cursor: pointer;
}
.theme-domain-info__name:hover {
  text-decoration: underline;
}

.theme-domain-info__code {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

:deep(.el-table__expand-icon) {
  top: 4px;
  vertical-align: top;
}

:deep(.svg-icon) {
  margin-right: 6px;
}
</style>
