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
  <div :class="['metric-derived-page', { 'app-container': !isEmbedded }]">
    <qt-guide-tip v-if="!isEmbedded" tip-id="dm/metric/derived.list" />
    <el-container :class="{ body: !isEmbedded }">
      <qt-tree
        :show-count="true"
        v-if="!isEmbedded"
        ref="deptTreeRef"
        preset="piniaModel"
        type="model"
        auto-load-from-store=""
        :dept-options="deptOptions"
        placeholder="请输入数据板块/主题域/汇总逻辑表名"
        title="派生指标类目"
        @node-click="handleNodeClick"
      >
        <template v-if="treeError" #search>
          <el-button type="primary" link @click="refreshCatalogAndList"
            >类目加载失败，点击重试</el-button
          >
        </template>
      </qt-tree>
      <el-main
        :class="{ 'main-content': !isEmbedded }"
        :style="isEmbedded ? 'padding: 0;' : ''"
      >
        <qt-wrap
          :columns="tableStore.columns"
          :table-ref="tableRef"
          :config="
            isEmbedded
              ? { fullContent: false, actions: { table: { search: false } } }
              : {}
          "
        >
          <template #search v-if="!isEmbedded">
            <!-- 查询和重置由页面统一处理，关闭搜索组件内部的额外调用。 -->
            <qt-search-bar
              :items="searchStore.items"
              :params="tableStore.params"
              :table-ref="null"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>
          <template #actions-data>
            <qt-guide-tip-panel
              v-if="atomicId"
              type="plain"
              title="展示引用当前原子指标的派生指标，便于追踪指标使用情况及上下游依赖。"
            />
            <qt-guide-tip-panel
              v-if="bizConditionId"
              type="plain"
              title="展示引用当前业务限定的派生指标，便于追踪指标使用情况及上下游依赖。"
            />
            <el-button
              v-if="!isEmbedded"
              v-hasPermi="['dm:metric:derived:add']"
              type="primary"
              plain
              icon="Plus"
              @click="handleAdd"
              >新增</el-button
            >
            <el-button
              v-if="!isEmbedded"
              v-hasPermi="['dm:metric:derived:remove']"
              type="danger"
              plain
              :disabled="!selectedIds.length || selectedHasEnabled"
              @click="handleDelete()"
            >
              <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
            </el-button>
          </template>
          <qt-table ref="tableRef" v-bind="tableStore">
            <template #number="{ row }">{{ row.id }}</template>
            <template #derivedMetricIcon>
              <img :src="derivedMetricIcon" alt="派生指标" class="info-icon" />
            </template>
            <template #belongInfo="{ row }">
              <div class="flex-column flex-column-gap">
                <div class="flex-center overflow-hidden">
                  <img
                    :src="
                      getIcon(
                        row.dataSectionIcon,
                        'data-section-default-icon-small.svg',
                        'model'
                      )
                    "
                    alt=""
                    width="16"
                    class="mr5"
                  />
                  <span
                    class="text-ellipsis flex-1"
                    :title="`${row.dataSectionName} / ${row.themeDomainName}`"
                  >
                    {{ row.dataSectionName }} / {{ row.themeDomainName }}
                  </span>
                </div>
                <div class="flex-center overflow-hidden">
                  <span
                    class="text-ellipsis flex-1"
                    :title="`${row.summaryTableName}（${row.summaryTableComment}）`"
                  >
                    {{ row.summaryTableName }}（{{ row.summaryTableComment }}）
                  </span>
                </div>
              </div>
            </template>
            <template #atomicCondition="{ row }">
              <div class="flex-column flex-column-gap">
                <span
                  class="text-ellipsis"
                  :title="`${row.atomicName} / ${row.atomicEngName}`"
                >
                  {{ row.atomicName }} / {{ row.atomicEngName }}
                </span>
                <qt-tag-group
                  :items="row.conditions"
                  type="single"
                  size="small"
                />
              </div>
            </template>
            <template #periodGrain="{ row }">
              <div class="flex-column flex-column-gap">
                <span>{{ row.statisticsPeriod }}</span>
                <qt-tag-group
                  :items="row.grains"
                  type="single"
                  size="small"
                />
              </div>
            </template>
            <template #validFlag="{ row }">
              <el-switch
                v-hasPermi="['dm:metric:derived:edit']"
                v-model="row.validFlag"
                :active-value="true"
                :inactive-value="false"
                active-color="#13ce66"
                inactive-color="#ff4949"
                @change="handleStatusChange(row)"
              />
            </template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="View"
                @click="handleDetail(row)"
                >详情</el-button
              >
              <el-button
                v-hasPermi="['dm:metric:derived:edit']"
                link
                type="primary"
                icon="Edit"
                :disabled="row.validFlag === true"
                @click="handleEdit(row)"
                >修改</el-button
              >
              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="handle-popover"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown"
                    >更多</el-button
                  >
                </template>
                <div class="metric-derived-action-list">
                  <el-button
                    link
                    type="primary"
                    icon="Pointer"
                    @click="showPlaceholder('打标签', row)"
                    >打标签</el-button
                  >
                  <el-button
                    v-hasPermi="['dm:metric:derived:remove']"
                    link
                    type="danger"
                    icon="Delete"
                    :disabled="row.validFlag === true"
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
    <metric-derived-form-dialog
      v-model="dialogVisible"
      :record="editingRecord"
      :submitting="submitting"
      @update:modelValue="handleDialogVisibilityChange"
      @submit="handleSave"
    />
  </div>
</template>

<script setup name="DmMetricDerived">
import {
  computed,
  getCurrentInstance,
  nextTick,
  onActivated,
  onBeforeUnmount,
  onMounted,
  reactive,
  ref,
  watch,
} from "vue";
import { useRoute, useRouter } from "vue-router";
import QtTree from "@/components/QtTree/index.vue";
import QtGuideTip from "@/components/QtGuideTip/index.vue";
import QtWrap from "@/components/QtWrap/index.vue";
import QtSearchBar from "@/components/QtSearchBar/index.vue";
import QtTable from "@/components/QtTable/index.vue";
import QtTagGroup from "@/components/QtTagGroup/index.vue";
import derivedMetricIcon from "@/assets/modules/dm/icons/metric/derived-metric.svg";
import {
  addDerived,
  delDerived,
  getDmMetricDerivedCatTree,
  getDerivedSummaryTableOptions,
  listDerived,
  updateDerived,
  updateDerivedStatus,
} from "@/api/dm/metric/derived";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";
import MetricDerivedFormDialog from "./components/metricDerivedFormDialog.vue";

const props = defineProps({
  atomicId: {
    type: [String, Number],
    default: null,
  },
  bizConditionId: {
    type: [String, Number],
    default: null,
  },
  modelId: {
    type: [String, Number],
    default: null,
  },
});

const isEmbedded = computed(() =>
  Boolean(props.atomicId || props.bizConditionId || props.modelId)
);

const { proxy } = getCurrentInstance();
const route = useRoute();
const router = useRouter();
const dialogVisible = ref(false);
const submitting = ref(false);
const editingRecord = ref(null);
const selectedIds = ref([]);
const selectedRows = ref([]);
const selectedHasEnabled = computed(() =>
  selectedRows.value.some((row) => row.validFlag === true)
);
const categoryScope = ref({});
const selectedCatalog = ref({ type: "0" });
const localSummaryOptions = reactive([]);
const tableRef = ref(null);
const deptTreeRef = ref(null);
const deptOptions = ref(undefined);
const treeError = ref(false);
let catalogRequestVersion = 0;
let summaryOptionsRequestVersion = 0;

const getIcon = (
  icon,
  defaultName = "biz-condition.svg",
  folder = "metric"
) => {
  if (icon) {
    return import.meta.env.VITE_APP_BASE_API + icon;
  }
  return new URL(
    `../../../../assets/modules/dm/icons/${folder}/${defaultName}`,
    import.meta.url
  ).href;
};

const tableStore = reactive({
  config: {
    table: {
      stripe: true,
      rowKey: "id",
      onSelectionChange: handleSelectionChange,
    },
    pagination: { notAutoScroll: true },
  },
  columns: [
    { type: "selection", width: 55 },
    { label: "编号", prop: "id", width: 60, slot: "number" },
    {
      label: "派生指标信息",
      prop: "name",
      width: 300,
      align: "left",
      info: {
        iconSlot: "derivedMetricIcon",
        title: (row) => `${row.name} (${row.engName})`,
        desc: "description",
        click: (row) => handleDetail(row),
      },
    },
    {
      label: "归属信息",
      prop: "summaryTableName",
      width: 200,
      align: "left",
      slot: "belongInfo",
    },
    {
      label: "原子指标/业务限定",
      prop: "atomicName",
      minWidth: 200,
      align: "left",
      slot: "atomicCondition",
    },
    {
      label: "统计周期/粒度",
      prop: "statisticsPeriod",
      minWidth: 150,
      align: "left",
      slot: "periodGrain",
    },
    { label: "状态", prop: "validFlag", width: 85, slot: "validFlag" },
    {
      label: "创建人",
      prop: "createBy",
      width: 120,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "createUserContactNumber" },
      ],
    },
    {
      label: "操作",
      prop: "engName",
      width: 280,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listDerived,
  params: {
    keywords: "",
    modelId: props.modelId || "",
    validFlag: "",
    dataSectionId: "",
    themeDomainIds: [],
    atomicId: props.atomicId,
    bizConditionId: props.bizConditionId,
  },
  events: { formatParams: buildListParams, onDataLoaded: clearSelection },
});

watch(
  () => props.atomicId,
  (newVal) => {
    tableStore.params.atomicId = newVal;
    handleQuery();
  }
);

watch(
  () => props.bizConditionId,
  (newVal) => {
    tableStore.params.bizConditionId = newVal;
    handleQuery();
  }
);

watch(
  () => props.modelId,
  (newVal) => {
    tableStore.params.modelId = newVal || "";
    handleQuery();
  }
);

const searchStore = {
  items: [
    {
      label: "派生指标名",
      prop: "keywords",
      component: { is: "input", placeholder: "请输入派生指标中文/英文名" },
    },
    {
      label: "汇总逻辑表",
      prop: "modelId",
      component: {
        is: "select",
        options: localSummaryOptions,
        placeholder: "请选择汇总逻辑表",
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
        placeholder: "请选择状态",
      },
    },
  ],
};

async function loadCatalog() {
  const version = ++catalogRequestVersion;
  treeError.value = false;
  try {
    const response = await getDmMetricDerivedCatTree({ withTotal: true });
    if (version !== catalogRequestVersion) return;
    const tree = Array.isArray(response.data?.nodes) ? response.data.nodes : [];
    deptOptions.value = [
      {
        id: "all",
        name: "派生指标类目",
        type: "0",
        count: response.data.total,
        children: tree,
      },
    ];
    const selected =
      findCatalogNode(
        deptOptions.value,
        catalogNodeKey(selectedCatalog.value)
      ) || deptOptions.value[0];
    applyCatalogScope(selected);
    await nextTick();
    if (version !== catalogRequestVersion) return;
    deptTreeRef.value?.setCurrentKey(selected.id);
  } catch {
    if (version !== catalogRequestVersion) return;
    if (!deptOptions.value) deptOptions.value = [];
    treeError.value = true;
  }
}

function catalogNodeKey(node) {
  const data = node.otherData || {};
  return `${node.type}:${
    data.modelId ?? data.themeDomainId ?? data.dataSectionId ?? "all"
  }`;
}

function findCatalogNode(nodes, key) {
  for (const node of nodes) {
    if (catalogNodeKey(node) === key) return node;
    const child = findCatalogNode(node.children || [], key);
    if (child) return child;
  }
}

async function refreshCatalogAndList() {
  if (!isEmbedded.value) await loadCatalog();
  handleQuery();
}

async function loadSummaryOptions() {
  const version = ++summaryOptionsRequestVersion;
  try {
    const response = await getDerivedSummaryTableOptions();
    if (version !== summaryOptionsRequestVersion) return;
    const rows = Array.isArray(response.data) ? response.data : [];
    localSummaryOptions.splice(
      0,
      localSummaryOptions.length,
      ...rows.map((row) => ({
        label: `${row.tableNameNotation || ""}（${row.modelComment || ""}）`,
        value: row.id,
      }))
    );
  } catch {
    // 请求层显示接口错误，筛选选项不回退到演示数据。
  }
}

function collectThemeDomainIds(node) {
  const ids = String(node.type) === "2" ? [node.otherData?.themeDomainId] : [];
  return ids
    .concat((node.children || []).flatMap(collectThemeDomainIds))
    .filter((id) => id != null);
}

function applyCatalogScope(node) {
  const data = node.otherData || {};
  const nodeType = String(node.type);
  if (nodeType === "0") categoryScope.value = {};
  else if (nodeType === "1" && data.dataSectionId != null)
    categoryScope.value = { dataSectionId: data.dataSectionId };
  else if (nodeType === "2")
    categoryScope.value = { themeDomainIds: collectThemeDomainIds(node) };
  else if (nodeType === "3" && data.modelId != null)
    categoryScope.value = { modelId: data.modelId };
  else return;
  selectedCatalog.value = node;
}

function handleNodeClick(node) {
  applyCatalogScope(node);
  handleQuery();
}

function buildListParams(params) {
  const requestParams = { ...params, ...categoryScope.value };
  for (const key of Object.keys(requestParams)) {
    if (requestParams[key] === "" || requestParams[key] == null)
      delete requestParams[key];
  }
  return requestParams;
}

function handleQuery() {
  clearSelection();
  tableRef.value?.resetQuery();
}

function resetQuery() {
  categoryScope.value = {};
  selectedCatalog.value = { type: "0" };
  Object.assign(tableStore.params, {
    keywords: "",
    modelId: props.modelId || "",
    validFlag: "",
    dataSectionId: "",
    themeDomainIds: [],
    atomicId: props.atomicId,
    bizConditionId: props.bizConditionId,
  });
  deptTreeRef.value?.resetTree();
  handleQuery();
}

function clearSelection() {
  selectedIds.value = [];
  selectedRows.value = [];
  tableRef.value?.elTableRef?.clearSelection();
}

function handleSelectionChange(selection) {
  selectedRows.value = selection || [];
  selectedIds.value = (selection || []).map((item) => item.id);
}

function showPlaceholder() {
  proxy.$modal.msg(`功能开发中`);
}

function handleDetail(row) {
  router.push({
    path: "/dm/metric/derived/detail",
    query: { id: row.id, listPath: route.fullPath },
  });
}

function handleAdd() {
  editingRecord.value = null;
  dialogVisible.value = true;
}

function handleDialogVisibilityChange(value) {
  dialogVisible.value = value;
  if (!value) editingRecord.value = null;
}

async function handleEdit(row) {
  if (row.validFlag === true) return;
  try {
    const response = await listDerived({ id: row.id, pageNum: 1, pageSize: 1 });
    editingRecord.value = response.data?.rows?.[0] || row;
    if (editingRecord.value.validFlag === true) {
      proxy.$modal.msgWarning("已启用的派生指标不能修改，请先禁用");
      editingRecord.value = null;
      return;
    }
    dialogVisible.value = true;
  } catch {
    // 请求层统一提示错误。
  }
}

async function handleSave(data) {
  if (submitting.value) return;
  const isEdit = Boolean(editingRecord.value?.id);
  submitting.value = true;
  try {
    if (isEdit) {
      await updateDerived({ ...data, id: editingRecord.value.id });
    } else {
      await addDerived(data);
    }
    dialogVisible.value = false;
    editingRecord.value = null;
    await refreshCatalogAndList();
    loadSummaryOptions();
    proxy.$modal.msgSuccess(isEdit ? "修改成功" : "新增成功");
  } catch {
    // 请求层统一提示错误，失败时保留弹窗与表单数据。
  } finally {
    submitting.value = false;
  }
}

async function handleStatusChange(row) {
  const nextValue = row.validFlag;
  try {
    await proxy.$modal.confirm(
      '确认要"' +
        (nextValue ? "启用" : "禁用") +
        '","' +
        row.name +
        '"派生指标吗？'
    );
    await updateDerivedStatus(row.id, nextValue);
    proxy.$modal.msgSuccess("操作成功");
  } catch {
    row.validFlag = !nextValue;
  }
}

// 前端校验: 已启用的派生指标不可删除; 确认文案与结果提示统一走 @/utils/batchDelete
async function handleDelete(row) {
  const isSingle = !!row?.id;
  await batchDelete({
    rows: isSingle ? [row] : selectedRows.value,
    blocked: (item) => item.validFlag === true,
    remove: (ids) => delDerived(ids.join(",")),
    onSuccess: () => {
      clearSelection();
      refreshCatalogAndList();
    },
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("派生指标", row.id) : undefined,
  });
}

onMounted(() => {
  if (!isEmbedded.value) loadCatalog();
  loadSummaryOptions();
});
let activatedOnce = false;
onActivated(() => {
  if (!activatedOnce) {
    activatedOnce = true;
    return;
  }
  void refreshCatalogAndList();
  void loadSummaryOptions();
});
onBeforeUnmount(() => {
  catalogRequestVersion += 1;
  summaryOptionsRequestVersion += 1;
});
</script>

<style scoped lang="scss">
.metric-derived-page {
  min-width: 0;

  .body {
    min-height: 650px;
  }
  // 与业务限定页的多行归属信息排列保持一致。
  .flex-center {
    gap: var(--qt-space-1);
  }
}
.metric-derived-action-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100px;
  margin: 0 auto;
}

.metric-derived-action-list .el-button {
  width: 100%;
  justify-content: center;
  margin-left: 0;
}
</style>
