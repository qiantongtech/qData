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
  <div :class="['metric-atomic-page', { 'app-container': !modelId }]">
    <qt-guide-tip v-if="!modelId" tip-id="dm/metricAtomic.list" />
    <el-container>
      <div class="atomic-tree" v-loading="treeLoading" v-if="!modelId">
        <qt-tree
          :show-count="true"
          ref="deptTreeRef"
          :deptOptions="deptOptions"
          :editable="false"
          :useBuiltinCatEditDialog="false"
          :leftWidth="280"
          title="原子指标类目"
          node-key="id"
          placeholder="请输入业务板块/主题域/逻辑表名"
          @node-click="handleNodeClick"
        />
      </div>
      <el-main :class="{ 'main-content': !modelId, 'padding-none': !!modelId }">
        <qt-wrap
          :columns="tableStore.columns"
          :tableRef="tableRef"
          :config="
            modelId
              ? { fullContent: false, actions: { table: { search: false } } }
              : {}
          "
        >
          <template #search v-if="!modelId">
            <qt-search-bar
              :items="searchStore.items"
              :params="tableStore.params"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>
          <template #actions-data>
            <el-button
              v-hasPermi="['dm:metric:atomic:add']"
              type="primary"
              plain
              icon="Plus"
              :disabled="actionLoading"
              @click="handleAdd"
              >新增</el-button
            >
            <el-button
              v-hasPermi="['dm:metric:atomic:remove']"
              type="danger"
              plain
              icon="Delete"
              :disabled="!selectedIds.length || deleting"
              :loading="deleting"
              @click="handleDelete()"
              >批量删除</el-button
            >
          </template>
          <qt-table ref="tableRef" v-bind="tableStore">
            <template #atomicMetricIcon>
              <qt-svg-icon icon-class="atomic-metric" class="info-icon" />
            </template>
            <template #belongInfo="{ row }">
              <div class="flex-column flex-column-gap">
                <div class="flex-center overflow-hidden">
                  <img
                    :src="getDataSectionIconUrl(row.dataSectionIcon)"
                    alt=""
                    width="16"
                    class="mr5"
                  />
                  <span
                    class="text-ellipsis flex-1"
                    :title="
                      (row.dataSectionName || '-') +
                      ' / ' +
                      (row.themeDomainName || '-')
                    "
                    >{{ row.dataSectionName || "-" }} /
                    {{ row.themeDomainName || "-" }}</span
                  >
                </div>
                <span class="text-ellipsis"
                  >{{
                    row.modelComment ||
                    row.tableNameNotation ||
                    row.modelName ||
                    "-"
                  }}<template
                    v-if="
                      row.modelComment &&
                      (row.tableNameNotation || row.modelName)
                    "
                    >（{{ row.tableNameNotation || row.modelName }}）</template
                  ></span
                >
              </div>
            </template>
            <template #validFlag="{ row }">
              <el-switch
                v-model="row.validFlag"
                :active-value="true"
                :inactive-value="false"
                :loading="statusLoadingIds.has(String(row.id))"
                :disabled="statusLoadingIds.has(String(row.id))"
                v-hasPermi="['dm:metric:atomic:edit']"
                @change="(value) => handleStatusChange(row, value)"
              />
            </template>
            <template #derivedCount="{ row }"
              ><span>{{ row.metricDerivedCount ?? "-" }}</span></template
            >
            <template #expressionColumn="{ row }">
              <span
                class="ellipsis-2"
                :title="`${row.exoression || '-'} / ${row.timeColumn || '-'}`"
              >
                {{ row.exoression || "-" }} / {{ row.timeColumn || "-" }}
              </span>
            </template>
            <template #action="{ row }">
              <el-button
                v-hasPermi="['dm:metric:atomic:query']"
                type="primary"
                link
                icon="View"
                @click="handleDetail(row)"
                >详情</el-button
              >
              <el-button
                v-hasPermi="['dm:metric:atomic:edit']"
                type="primary"
                link
                icon="Edit"
                :disabled="row.validFlag === true || actionLoading"
                @click="handleUpdate(row)"
                >修改</el-button
              >
              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="handle-popover"
              >
                <template #reference>
                  <el-button type="primary" link icon="ArrowDown"
                    >更多</el-button
                  >
                </template>
                <div class="metric-atomic-action-list">
                  <el-button
                    v-hasPermi="['dm:metric:atomic:add']"
                    type="primary"
                    link
                    icon="DocumentCopy"
                    :disabled="actionLoading || submitting"
                    @click="handleClone(row)"
                    >克隆</el-button
                  >
                  <el-button
                    v-hasPermi="['dm:metric:atomic:remove']"
                    type="danger"
                    link
                    icon="Delete"
                    :disabled="row.validFlag === true || deleting"
                    @click="handleDelete(row)"
                    >删除</el-button
                  >
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <metric-atomic-form-dialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :initialData="initialData"
      :submitting="submitting"
      :dataTypes="column_type"
      :timelinessOptions="dm_model_data_timeliness"
      :aggregateOptions="dm_metric_atomic_aggregate_fun"
      @submit="handleSubmit"
    />
  </div>
</template>

<script setup name="DmMetricAtomic">
import {
  onActivated,
  computed,
  getCurrentInstance,
  nextTick,
  onMounted,
  reactive,
  ref,
} from "vue";
import { useRoute, useRouter } from "vue-router";
import QtTree from "@/components/QtTree/index.vue";
import QtWrap from "@/components/QtWrap/index.vue";
import QtSearchBar from "@/components/QtSearchBar/index.vue";
import QtTable from "@/components/QtTable/index.vue";
import QtGuideTip from "@/components/QtGuideTip/index.vue";
import MetricAtomicFormDialog from "./components/metricAtomicFormDialog.vue";
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import { listDmModel } from "@/api/dm/model/model";
import {
  listDmMetricAtomic,
  getDmMetricAtomic,
  addDmMetricAtomic,
  updateDmMetricAtomic,
  delDmMetricAtomic,
  getDmMetricAtomicCatTree,
} from "@/api/dm/metricAtomic/metricAtomic";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";

const props = defineProps({
  modelId: { type: [String, Number], default: "" },
  modelDetail: { type: Object, default: () => ({}) },
});

const { proxy } = getCurrentInstance();
const route = useRoute();
const router = useRouter();
const {
  column_type,
  dm_model_data_timeliness,
  dm_metric_atomic_aggregate_fun,
} = proxy.useDict(
  "column_type",
  "dm_model_data_timeliness",
  "dm_metric_atomic_aggregate_fun"
);

const ALL_ATOMIC_CAT_ID = "all";
const tableRef = ref(null);
const deptTreeRef = ref(null);
const deptOptions = ref([]);
const treeLoading = ref(false);
const treeScope = ref({});
const sourceOptions = ref([]);
const selectedIds = ref([]);
const selectedRows = ref([]);
const dialogVisible = ref(false);
const dialogMode = ref("create");
const initialData = ref({});
const submitting = ref(false);
const deleting = ref(false);
const actionLoading = ref(false);
const statusLoadingIds = ref(new Set());
let listQueue = Promise.resolve();

/** 查询原子指标列表 */
function loadList(params) {
  const snapshot = { ...params };
  // 按查询顺序执行请求，避免旧响应覆盖当前列表。
  const pending = listQueue
    .catch(() => {})
    .then(() => listDmMetricAtomic(snapshot));
  listQueue = pending;
  return pending;
}

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      rowKey: "id",
      stripe: true,
      defaultSort: { prop: "createTime", order: "descending" },
      onSelectionChange: handleSelectionChange,
    },
    pagination: { notAutoScroll: true },
  },
  columns: [
    { type: "selection", width: 46 },
    { label: "编号", prop: "id", width: 80 },
    {
      label: "原子指标信息",
      prop: "name",
      align: "left",
      minWidth: 230,
      info: {
        iconSlot: "atomicMetricIcon",
        title: (row) => `${row.name || "-"}（${row.engName || "-"}）`,
        desc: "description",
        click: handleDetail,
      },
    },
    { label: "归属信息", align: "left", minWidth: 280, slot: "belongInfo" },
    {
      label: "字段类型/度量信息",
      align: "left",
      minWidth: 150,
      list: [{ prop: "dataType" }, { prop: "unitName" }],
    },
    {
      label: "数据时效",
      prop: "dataTimeliness",
      width: 130,
      dict: "dm_model_data_timeliness",
    },
    {
      label: "指标表达式/计算字段",
      align: "left",
      minWidth: 260,
      slot: "expressionColumn",
    },
    {
      label: "关联派生指标数",
      prop: "metricDerivedCount",
      width: 130,
      slot: "derivedCount",
      tip: { content: "表示当前原子指标已被多少个派生指标引用。" },
    },
    { label: "状态", prop: "validFlag", width: 85, slot: "validFlag" },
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
      sortableKey: "t.create_time",
    },
    {
      label: "操作",
      width: 280,
      fixed: "right",
      align: "center",
      slot: "action",
    },
  ],
  func: loadList,
  params: {
    keywords: "",
    modelId: props.modelId || "",
    validFlag: "",
    orderByColumn: "t.create_time",
    isAsc: "desc",
  },
  events: {
    formatParams: buildListParams,
    onDataLoaded: () => {
      selectedIds.value = [];
    },
  },
});
const searchStore = reactive({
  items: computed(() => [
    {
      label: "原子指标名",
      prop: "keywords",
      component: { is: "input", placeholder: "请输入原子指标中文/英文名" },
    },
    {
      label: "来源逻辑表",
      prop: "modelId",
      component: {
        is: "select",
        options: sourceOptions.value,
        disabled: !!treeScope.value.modelId,
      },
    },
    {
      label: "状态",
      prop: "validFlag",
      component: {
        is: "select",
        options: [
          { label: "启用", value: true },
          { label: "禁用", value: false },
        ],
      },
    },
  ]),
});

/** 合并类目范围和查询条件 */
function buildListParams(params) {
  const result = { ...params, ...treeScope.value };
  for (const key of Object.keys(result)) {
    if (result[key] === "" || result[key] == null) delete result[key];
  }
  return result;
}

/** 更新选中的指标 */
function handleSelectionChange(rows) {
  selectedIds.value = rows.map((item) => item.id);
  selectedRows.value = rows;
}

/** 按板块、主题域或逻辑表筛选指标 */
function handleNodeClick(node) {
  if (node?.id === ALL_ATOMIC_CAT_ID) {
    treeScope.value = {};
    tableStore.params.modelId = "";
    handleQuery();
    return;
  }
  const other = node.otherData || {};
  const type = String(node.type);
  const key = { 1: "dataSectionId", 2: "themeDomainCode", 3: "modelId" }[type];
  if (!key || other[key] == null || other[key] === "") {
    proxy.$modal.msgWarning("当前类目缺少业务筛选信息，请联系后端核实。");
    return;
  }
  treeScope.value = {
    [key]: other[key],
    ...(type === "2" ? { dataSectionId: other.dataSectionId } : {}),
  };
  tableStore.params.modelId = type === "3" ? String(other.modelId) : "";
  handleQuery();
}

/** 查询按钮操作 */
async function handleQuery() {
  selectedIds.value = [];
  await nextTick();
  tableRef.value?.resetQuery();
}

/** 重置查询条件，保留当前类目范围 */
async function resetQuery() {
  const root = deptOptions.value[0] || null;
  treeScope.value = {};
  tableStore.params.keywords = "";
  tableStore.params.validFlag = "";
  tableStore.params.modelId = "";
  await nextTick();
  if (root) deptTreeRef.value?.setCurrentKey(root.id);
  handleQuery();
}

/** 打开新增弹窗 */
function handleAdd() {
  if (actionLoading.value || submitting.value) return;
  initialData.value =
    props.modelDetail && props.modelId
      ? {
          dataSectionId: props.modelDetail.dataSectionId,
          themeDomainId:
            props.modelDetail.themeDomainId ||
            props.modelDetail.subjectDomainId,
          entityId: props.modelDetail.entityId,
          dataTimeliness: props.modelDetail.dataTimeliness,
          modelId: props.modelId,
        }
      : {};
  dialogMode.value = "create";
  dialogVisible.value = true;
}

/** 加载指标定义并打开编辑弹窗 */
async function handleUpdate(row) {
  if (actionLoading.value || submitting.value) return;
  actionLoading.value = true;
  try {
    const response = await getDmMetricAtomic(row.id);
    if (!response.data) {
      proxy.$modal.msgWarning("该原子指标不存在或已被删除。");
      return;
    }
    initialData.value = response.data;
    dialogMode.value = "edit";
    dialogVisible.value = true;
  } catch {
    /* 错误由统一 request 提示。 */
  } finally {
    actionLoading.value = false;
  }
}

/** 查看指标详情 */
function handleDetail(row) {
  router.push({
    name: "DmMetricAtomicDetail",
    query: { id: row.id, listPath: route.path },
  });
}

/** 保存指标并刷新列表 */
async function handleSubmit(payload) {
  if (submitting.value) return;
  submitting.value = true;
  try {
    if (dialogMode.value === "edit") await updateDmMetricAtomic(payload);
    else await addDmMetricAtomic(payload);
    proxy.$modal.msgSuccess(
      dialogMode.value === "edit"
        ? "修改成功"
        : dialogMode.value === "clone"
        ? "克隆成功"
        : "新增成功"
    );
    dialogVisible.value = false;
    tableRef.value?.getList();
    await loadTree();
  } catch {
    /* 保留表单内容，不重复全局错误提示。 */
  } finally {
    submitting.value = false;
  }
}

/** 启用、禁用指标 */
async function handleStatusChange(row, value) {
  const id = String(row.id);
  if (statusLoadingIds.value.has(id)) return;
  const text = value === true ? "启用" : "禁用";
  // 确认弹窗期间也加逐行锁，避免重复确认和重复请求。
  setStatusLoading(id, true);
  try {
    await proxy.$modal.confirm(`确认要"${text}"原子指标"${row.name}"吗？`);
    await updateDmMetricAtomic({ id: row.id, validFlag: value });
    proxy.$modal.msgSuccess(`${text}成功`);
    tableRef.value?.getList();
  } catch {
    row.validFlag = !value;
    // 取消只恢复状态；接口错误由统一 request 提示。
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

/** 克隆按钮操作 */
function handleClone() {
  proxy.$modal.msgWarning("功能开发中");
}

/** 删除单条或选中的指标: 前端只校验状态, 已启用(validFlag=true)的不可删; 确认文案与结果提示统一走 @/utils/batchDelete */
async function handleDelete(row) {
  const isSingle = !!row?.id;
  await batchDelete({
    rows: isSingle ? [row] : selectedRows.value,
    blocked: (item) => item.validFlag === true,
    remove: (ids) => delDmMetricAtomic(ids),
    loading: deleting,
    onSuccess: async () => {
      selectedIds.value = [];
      tableRef.value?.resetQuery();
      await loadTree();
    },
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("原子指标", row.id) : undefined,
  });
}

/** 加载指标类目树 */
async function loadTree(resetSelection = true) {
  treeLoading.value = true;
  try {
    const response = await getDmMetricAtomicCatTree({ withTotal: true });
    deptOptions.value = [
      {
        id: ALL_ATOMIC_CAT_ID,
        name: "原子指标类目",
        count: response.data.total,
        children: Array.isArray(response?.data?.nodes)
          ? response.data.nodes
          : [],
      },
    ];
    await nextTick();
    if (resetSelection) deptTreeRef.value?.setCurrentKey(ALL_ATOMIC_CAT_ID);
  } catch {
    deptOptions.value = [];
  } finally {
    treeLoading.value = false;
  }
}

/** 加载查询栏的来源逻辑表选项 */
async function loadSources() {
  try {
    let pageNum = 1;
    let loaded = 0;
    const options = [];
    const seen = new Set();
    while (true) {
      const response = await listDmModel({
        tableType: "DIM,DWD",
        pageNum,
        pageSize: 1000,
      });
      const rows = response.data?.rows || [];
      for (const item of rows) {
        const value = String(item.id);
        if (!seen.has(value)) {
          seen.add(value);
          options.push({
            value,
            label:
              item.tableNameNotation ||
              item.modelName ||
              item.modelComment ||
              value,
          });
        }
      }
      loaded += rows.length;
      if (loaded >= Number(response.data?.total || 0)) break;
      if (!rows.length) throw new Error("来源分页返回不完整");
      pageNum += 1;
    }
    sourceOptions.value = options;
  } catch {
    sourceOptions.value = [];
  }
}

onMounted(() => {
  if (!props.modelId) {
    loadTree();
    loadSources();
  }
});
onActivated(() => {
  if (!props.modelId) void loadTree(false);
});
function getDataSectionIconUrl(icon) {
  const path = icon
    ? `${import.meta.env.VITE_APP_BASE_API}${icon}`
    : dataSectionDefaultIcon;
  return new URL(path, window.location.origin).href;
}
</script>

<style scoped lang="scss">
.padding-none {
  padding: 0;
}
.metric-atomic-page {
  .atomic-tree {
    flex-shrink: 0;
    display: flex;
  }
  .main-content {
    min-width: 0;
  }
}
</style>

<style lang="scss">
.metric-atomic-action-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100px;
  margin: 0 auto;
}

.metric-atomic-action-list .el-button {
  width: 100%;
  justify-content: center;
  margin-left: 0;
}
</style>
