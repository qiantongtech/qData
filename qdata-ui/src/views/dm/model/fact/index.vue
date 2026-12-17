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
  <div ref="app-container" :class="{ 'app-container': !layerId }">
    <qt-guide-tip v-if="!layerId" :tip-id="`dm/model/${modelKind}.list`" />
    <el-container>
      <qt-tree
        :show-count="true"
        v-if="!layerId"
        ref="treeRef"
        :key="treeResetKey"
        type="model"
        :deptOptions="tree"
        :placeholder="'请输入业务板块/主题域'"
        @node-click="handleNodeClick"
      />
      <el-main :class="{ 'main-content': !layerId, 'padding-none': layerId }">
        <qt-wrap
          :columns="tableStore.columns"
          :tableRef="tableRef"
          :config="
            layerId
              ? { fullContent: false, actions: { table: { search: false } } }
              : {}
          "
        >
          <template v-if="!layerId" #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQuery"
              @reset="resetQuery"
            />
          </template>
          <template #actions-data>
            <el-button
              type="primary"
              plain
              icon="Plus"
              @click="handleAdd"
              v-hasPermi="['dm:dwd:model:add']"
            >
              新增
            </el-button>
            <el-button
              type="danger"
              plain
              :disabled="!canBatchDelete"
              @click="handleBatchDelete"
              v-hasPermi="['dm:dwd:model:remove']"
            >
              <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
            </el-button>
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #belongInfo="{ row }">
              <div class="flex-column flex-column-gap">
                <div class="flex-center text-ellipsis">
                  <img
                    :src="getIcon(row.dataSectionIcon)"
                    alt=""
                    class="spark-icon"
                  />
                  <span
                    class="mr5 text-ellipsis"
                    :title="row.subjectGroup || '-'"
                  >
                    {{ row.subjectGroup || "-" }}
                  </span>
                </div>
                <div class="flex-center text-ellipsis">
                  <span class="text-ellipsis" :title="row.subjectDomain || '-'">
                    {{ row.subjectDomain || "-" }}
                  </span>
                </div>
              </div>
            </template>
            <template #type="{ row }">
              <qt-dict-tag :options="typeOptions" :value="row.type" />
            </template>
            <template #timelinessAndRelation="{ row }">
              <div class="flex-column flex-column-gap">
                <div class="flex-center text-ellipsis">
                  <qt-dict-tag
                    class="timeliness-tag"
                    size="small"
                    :options="dm_model_data_timeliness"
                    :value="row.dataTimeliness"
                  />
                </div>
                <div class="flex-center text-ellipsis">
                  <qt-tag-clamp
                    :maxLines="1"
                    :tags="[row.relation || '-']"
                  />
                </div>
              </div>
            </template>
            <template #fieldCount="{ row }">
              <span>{{ row.fieldCount }}个</span>
            </template>
            <template #status="{ row }">
              <el-tooltip
                :content="
                  row.status === true || String(row.status) === '1'
                    ? '已启用'
                    : '已停用'
                "
                placement="top"
              >
                <el-switch
                  v-model="row.status"
                  active-color="#13ce66"
                  inactive-color="#ff4949"
                  :loading="statusLoadingIds.has(row.id)"
                  :before-change="() => handleStatusChange(row)"
                />
              </el-tooltip>
            </template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(row)"
                v-hasPermi="['dm:dwd:model:list']"
              >
                详情
              </el-button>
              <el-button
                link
                type="primary"
                icon="Edit"
                :disabled="row.status"
                @click="handleUpdate(row)"
                v-hasPermi="['dm:dwd:model:edit']"
              >
                修改
              </el-button>
              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="handle-popover table-action-popover"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown">
                    更多
                  </el-button>
                </template>
                <div class="task-action-list">
                  <el-button
                    link
                    type="primary"
                    icon="Menu"
                    @click="handleDetail(row)"
                    v-hasPermi="['dm:dwd:model:edit']"
                  >
                    属性字段
                  </el-button>
                  <el-button
                    class="btn-icon-offset"
                    link
                    type="danger"
                    icon="Delete"
                    icon-class="icon-shanchu-huise"
                    :disabled="row.status == 1"
                    @click="handleDelete(row)"
                    v-hasPermi="['dm:dwd:model:remove']"
                  >
                    删除
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import defaultSectionIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import {
  onActivated,
  computed,
  getCurrentInstance,
  onMounted,
  reactive,
  ref,
  watch,
} from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import QtTree from "@/components/QtTree/index.vue";
import QtTagClamp from "@/components/QtTagClamp/index.vue";
import { deptUserTree } from "@/api/system/system/user";
import { getTableTypeIconPath } from "@/utils/dm/utils";
import {
  listLogicalModels,
  delModel,
  getDwdCatTree,
  updateDmModelStatus,
  checkDmModelBatchDelete,
} from "@/api/dm/model/model";
import { batchDelete } from "@/utils/batchDelete";

const props = defineProps({
  layerId: { type: [String, Number], default: null },
});
const { proxy } = getCurrentInstance();
const router = useRouter();
const tree = ref(undefined);
const treeResetKey = ref(0);
const treeRef = ref(null);
const tableRef = ref(null);
const ids = ref([]);
const selectedRows = ref([]);
const ownerOptions = ref([]);
const statusLoadingIds = ref(new Set());
const canBatchDelete = computed(() => selectedRows.value.length > 0);
const modelKind = "fact";

const basePath = "/dm/model/fact";
const { dm_entity_business_type, dm_model_data_timeliness } = proxy.useDict(
  "dm_entity_business_type",
  "dm_model_data_timeliness"
);
const typeOptions = computed(() => dm_entity_business_type.value);

const getIcon = (icon) => {
  if (icon && icon !== "default") {
    if (/^(https?:)?\/\//.test(icon)) return icon;
    return `${import.meta.env.VITE_APP_BASE_API}${
      icon.startsWith("/") ? "" : "/"
    }${icon}`;
  }
  return defaultSectionIcon;
};

const columns = [
  { type: "selection", width: 55 },
  { label: "编号", prop: "id", width: 60, sortable: true },
  {
    label: "事实逻辑表信息",
    width: 450,
    align: "left",
    info: {
      icon: (row) => getTableTypeIconPath("DWD", row.modelIcon),
      title: (row) =>
        row.name + (row.tableNameNotation ? ` (${row.tableNameNotation})` : ""),
      desc: "description",
      click: (row) => handleDetail(row),
    },
  },
  { label: "业务类型", width: 100, slot: "type", align: "left" },

  {
    label: "归属信息",
    width: 170,
    align: "left",
    showOverflowTooltip: { effect: "light" },
    slot: "belongInfo",
  },
  {
    label: "统计时效/关联业务对象",
    width: 200,
    slot: "timelinessAndRelation",
    align: "left",
  },
  {
    label: "字段数",
    prop: "fieldCount",
    width: 80,
    align: "center",
    slot: "fieldCount",
    sortable: true,
  },
  {
    label: "状态",
    prop: "status",
    width: 90,
    slot: "status",
    tip: {
      content:
        "启用后可被维度表、汇总表等模型引用；停用前需确认当前的事实表未被其他模型依赖。",
    },
  },
  {
    label: "责任人",
    width: 125,
    align: "left",
    list: [{ prop: "ownerName" }, { prop: "ownerPhone" }],
  },
  {
    label: "操作",
    width: 240,
    fixed: "right",
    slot: "action",
    align: "center",
    className: "logical-operation-column",
  },
];

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: (rows) => {
        selectedRows.value = rows;
        ids.value = rows.map((row) => row.id);
      },
      onRowDblclick: handleDetail,
    },
  },
  columns,
  func: (params) => listLogicalModels(modelKind, params),
  params: {
    name: "",
    ownerName: "",
    businessType: "",
    dataTimeliness: "",
    status: "",
    dataSectionId: null,
    themeDomainId: null,
    themeDomainCode: null,
    dataLayerId: props.layerId,
  },
});

const searchStore = reactive({
  items: [
    { label: "表名称", prop: "name", component: { is: "input" } },
    {
      label: "责任人",
      prop: "ownerName",
      type: "select",
      component: { is: "select", options: ownerOptions, clearable: true },
    },
    {
      label: "业务类型",
      prop: "businessType",
      type: "select",
      component: { is: "select", options: dm_entity_business_type },
    },
    {
      label: "数据时效",
      prop: "dataTimeliness",
      type: "select",
      component: { is: "select", options: dm_model_data_timeliness },
    },
    {
      label: "状态",
      prop: "status",
      type: "select",
      component: {
        is: "select",
        options: [
          { label: "启用", value: true },
          { label: "停用", value: false },
        ],
      },
    },
  ],
});

async function loadCatTree() {
  if (props.layerId) return;
  try {
    const response = await getDwdCatTree({ withTotal: true });
    tree.value = [
      {
        name: "事实逻辑表类目",
        value: "",
        id: 0,
        count: response.data.total,
        children: response.data.nodes || [],
      },
    ];
  } catch {
    /* 保留当前树，统一拦截器显示错误。 */
  }
}

function handleQuery() {
  void loadCatTree();
  tableStore.params.pageNum = 1;
  tableRef.value?.getList();
}
function resetQuery() {
  treeRef.value?.resetTree?.();
  treeResetKey.value += 1;
  Object.assign(tableStore.params, {
    name: "",
    ownerName: "",
    businessType: "",
    dataTimeliness: "",
    status: "",
    dataSectionId: null,
    themeDomainId: null,
    themeDomainCode: null,
    dataLayerId: props.layerId || null,
  });
  handleQuery();
}
function handleNodeClick(data) {
  Object.assign(tableStore.params, {
    dataSectionId: null,
    themeDomainId: null,
    themeDomainCode: null,
    dataLayerId: null,
  });
  if (data.type === "1") {
    tableStore.params.dataSectionId = data.otherData?.dataSectionId;
  } else if (data.type === "2") {
    tableStore.params.dataSectionId = data.otherData?.dataSectionId;
    tableStore.params.themeDomainCode = data.otherData?.themeDomainCode;
  }
  handleQuery();
}
function handleAdd() {
  proxy.$tab.clearRouteCache(`${basePath}/add`);
  router.push({
    path: `${basePath}/add`,
    query: props.layerId ? { layerId: props.layerId } : {},
  });
}
function handleUpdate(row) {
  proxy.$tab.clearRouteCache(`${basePath}/edit`);
  router.push({
    path: `${basePath}/edit`,
    query: { ...(props.layerId ? { layerId: props.layerId } : {}), id: row.id },
  });
}
function handleDetail(row) {
  router.push({
    path: `${basePath}/detail`,
    query: { ...(props.layerId ? { layerId: props.layerId } : {}), id: row.id },
  });
}
async function handleDelete(row) {
  await ElMessageBox.confirm(`确认删除“${row.name}”吗？`, "删除确认", {
    type: "warning",
  });
  await delModel(row.id);
  ElMessage.success("删除成功");
  handleQuery();
}

// 批量删除: 可删范围由后端校验接口判定, 确认文案与结果提示统一走 @/utils/batchDelete
async function handleBatchDelete() {
  await batchDelete({
    rows: selectedRows.value,
    checkApi: (ids) => checkDmModelBatchDelete(ids.join(",")),
    remove: (ids) => delModel(ids.join(",")),
    onSuccess: () => {
      ids.value = [];
      selectedRows.value = [];
      handleQuery();
    },
  });
}

async function handleStatusChange(row) {
  const nextStatus = !row.status;
  try {
    await ElMessageBox.confirm(
      `确认${nextStatus ? "启用" : "禁用"}“${row.name}”吗？`,
      "状态变更确认",
      { type: "warning" }
    );
  } catch {
    return false;
  }
  statusLoadingIds.value = new Set([...statusLoadingIds.value, row.id]);
  try {
    await updateDmModelStatus(row.id, nextStatus ? "1" : "0");
    ElMessage.success(nextStatus ? "已启用" : "已禁用");
    return true;
  } finally {
    const nextLoadingIds = new Set(statusLoadingIds.value);
    nextLoadingIds.delete(row.id);
    statusLoadingIds.value = nextLoadingIds;
  }
}

watch(
  () => props.layerId,
  (newLayerId) => {
    tableStore.params.dataLayerId = newLayerId || null;
    handleQuery();
  }
);

onMounted(async () => {
  const tasks = [
    deptUserTree()
      .then((response) => {
        const flatten = (nodes = []) =>
          nodes.flatMap((node) => [
            ...(node.userId || node.nickName
              ? [
                  {
                    label: node.nickName || node.userName,
                    value: node.userId,
                  },
                ]
              : []),
            ...flatten(node.children),
          ]);
        ownerOptions.value = flatten(response.data || []);
      })
      .catch(() => {
        ownerOptions.value = [];
      }),
  ];
  if (!props.layerId) {
    tasks.push(loadCatTree());
  }
  await Promise.all(tasks);
});
onActivated(() => {
  void loadCatTree();
});
</script>

<style scoped>
.timeliness-tag :deep(.el-tag) {
  font-size: 12px !important;
}

.padding-none {
  padding: 0;
}
. :deep(.qt-table-info__main) {
  min-width: 0;
  width: 100%;
}
:deep(.qt-table-info .info-title) {
  flex: 1 1 0;
  min-width: 0 !important;
  //width: 0 !important;
  max-width: 100%;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
:deep(.qt-table-info .info-title.el-link .el-link__inner) {
  display: block;
  min-width: 0 !important;
  width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.spark-icon {
  width: 16px;
  height: 16px;
  margin-right: 5px;
}
.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  width: 100%;
  box-sizing: border-box;
}
:global(.source-table-action-popover .task-action-list .el-button) {
  width: 100%;
  box-sizing: border-box;
  justify-content: center;
  margin-left: 0;
  padding: var(--qt-space-2) var(--qt-space-3);
  text-align: center;
}
:deep(.logical-operation-column .cell) {
  white-space: nowrap;
}
</style>
