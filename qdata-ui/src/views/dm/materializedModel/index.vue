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
      <qt-tree
        :show-count="true"
        ref="DeptTreeRef"
        :deptOptions="deptOptions"
        :placeholder="'请输入数据板块/主题域/数据连接名称'"
        @node-click="handleNodeClick"
      >
        <template #icon="{ node, data }">
          <span class="source-tree-icon">
            <template v-if="isSourceSystemStyleNode(node)">
              <img
                v-if="data.otherData?.dbType"
                class="source-tree-icon__image"
                :src="getDatasourceIcon(data.otherData.dbType)"
                alt=""
              />
              <img
                v-else-if="!node.isLeaf || data.type === '1'"
                class="source-tree-icon__image"
                :src="node.expanded ? folderOpenIcon : folderCloseIcon"
                alt=""
              />
              <qt-svg-icon
                v-else
                icon-class="zbzc"
                class="source-tree-icon__image source-tree-icon--database"
              />
            </template>
            <!-- 其他分支使用系统默认图标 -->
            <img
              v-else
              class="source-tree-icon__image"
              :src="
                !node.isLeaf || node.level === 1
                  ? node.expanded
                    ? folderOpenIcon
                    : folderCloseIcon
                  : fileIcon
              "
              alt=""
            />
          </span>
        </template>
        <template #label="{ node, countSuffix }">
          <span class="treelabel">{{ node.label }}</span>
          <span v-if="countSuffix" class="treelabel-count">{{
            countSuffix
          }}</span>
        </template>
      </qt-tree>

      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQuery"
              @reset="resetQuery"
            >
              <template #tableType>
                <el-select
                  v-model="tableStore.params.tableType"
                  placeholder="请选择表类型"
                  clearable
                  filterable
                  class="search-content"
                  @change="handleQuery"
                >
                  <template #prefix>
                    <img
                      v-if="tableStore.params.tableType"
                      :src="getTableTypeIconPath(tableStore.params.tableType)"
                      style="width: 14px; height: 14px; margin-top: 2px"
                    />
                  </template>
                  <el-option
                    v-for="item in tableTypeDict"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value"
                  >
                    <div class="flex-center">
                      <img
                        :src="item.iconPath"
                        class="mr5"
                        style="width: 14px; height: 14px"
                      />
                      <span>{{ item.label }}</span>
                    </div>
                  </el-option>
                </el-select>
              </template>
            </qt-search-bar>
          </template>

          <template #actions-data>
            <el-button
              type="primary"
              plain
              icon="Promotion"
              :disabled="multiple"
              @click="handleMaterialization"
              v-hasPermi="['dm:model:query']"
            >
              批量发布
            </el-button>
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #belongInfo="{ row }">
              <div
                v-if="row.tableType === 'ODS'"
                class="flex-column flex-column-gap"
              >
                <div class="text-ellipsis">
                  {{ row.sourceSystemName || "-" }}
                </div>
              </div>
              <div v-else class="flex-column flex-column-gap">
                <div class="flex-center overflow-hidden">
                  <img
                    :src="getIcon(row.dataSectionIcon)"
                    alt=""
                    width="16"
                    class="mr5"
                  />
                  <span
                    class="text-ellipsis flex-1"
                    :title="`${row.dataSectionName || '-'} / ${
                      row.themeDomainName || '-'
                    }`"
                    >{{ row.dataSectionName || "-" }} /
                    {{ row.themeDomainName || "-" }}</span
                  >
                </div>
              </div>
              <div class="text-ellipsis flex-center">
                <!-- <span>{{ row.dataLayerName || "-" }} / </span> -->
                <qt-dict-tag
                  :options="tableTypeDict"
                  :value="row.tableType"
                  size="small"
                  inline
                />
              </div>
            </template>
            <template #connInfo="{ row }">
              <div class="flex-column flex-column-gap">
                <div class="text-ellipsis">
                  {{ row.targetDatasourceName || "-" }}
                </div>
                <div class="text-ellipsis flex-center">
                  <qt-tag-group
                    v-if="row.targetDbType"
                    size="small"
                    :datasource-type="row.targetDbType"
                    :label="row.targetDbType"
                  />
                  <span v-else>-</span>
                </div>
              </div>
            </template>
            <template #releaseInfo="{ row }">
              <div
                class="flex-column flex-column-gap fz14"
                style="align-items: flex-start"
              >
                <div class="flex-center">
                  <qt-dict-tag
                    :options="RELEASE_STATUS_OPTIONS"
                    :value="row.releaseStatus"
                    size="small"
                  />
                </div>
                <div class="flex-center">
                  <span class="ml5">{{
                    row.latestReleaseTime
                      ? formatTimeAgoDetailed(row.latestReleaseTime)
                      : "-"
                  }}</span>
                </div>
              </div>
            </template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(row)"
                v-hasPermi="['dm:model:query']"
                >详情</el-button
              >
              <el-button
                link
                type="primary"
                @click="handleRelease(row)"
                v-hasPermi="['dm:model:list']"
              >
                <qt-svg-icon
                  :iconClass="
                    row.releaseStatus == 1 ? 'send-plane-line' : 'zhongxinfabu'
                  "
                  style="margin-right: var(--qt-space-1)"
                />
                {{ row.releaseStatus == 1 ? "发布模型" : "重新发布" }}
              </el-button>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <my-form-dialog
      v-model:visible="open"
      :title="title"
      @submit="handleFormSubmit"
      :deptList="deptList"
      :column_type="column_type"
      :userList="userList"
      @confirm="submitForm"
      :dataList="dataList"
      :catCode="tableStore.params.catCode"
      :deptOptions="deptOptions"
      :type="selectedType"
    />
    <materialization-dialog
      :title="title"
      :visible="Materialization"
      @update:dialogFormVisible="Materialization = $event"
      :ids="ids"
      @confirm="handleQuery"
    />
  </div>
</template>
<script setup name="DpModel">
import { deptUserTree } from "@/api/system/system/user.js";
import { deptTreeSelectNoPermi } from "@/api/system/system/user.js";
import QtTree from "@/components/QtTree";
import QtTagGroup from "@/components/QtTagGroup/index.vue";
import MyFormDialog from "@/views/dp/model/components/add.vue";
import MaterializationDialog from "@/views/dm/materializedModel/publishDialog.vue";
import {
  releaseList,
  getDpModel,
  delDpModelColumn,
  addDpModel,
  updateDpModelColumn,
  updateDpModel,
  dpModelColumn,
  updateStatusDpDataModel,
} from "@/api/dp/model/model";
import { getModelTree } from "@/api/dm/model/model";
import { treeDataLayer } from "@/api/dm/dataLayer/dataLayer.js";
import { getToken } from "@/utils/auth.js";
import { getDatasourceIcon } from "@/utils/datasource";
import folderOpenIcon from "@/assets/common/icons/tree/folder-open.svg";
import folderCloseIcon from "@/assets/common/icons/tree/folder-close.svg";
import fileIcon from "@/assets/common/icons/tree/file.svg";
import { timeAgo } from "@/utils/time";
import {
  formatHierarchyDisplayName,
  formatModelName,
  formatTableTypeDictWithIcon,
  getTableTypeIconPath,
} from "@/utils/dm/utils";
import { onActivated, ref, reactive, getCurrentInstance, computed } from "vue";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";
const { proxy } = getCurrentInstance();
const {
  dp_model_status,
  dp_model_create_type,
  dp_model_table_type,
  dp_model_table_case,
  table_type,
  dm_table_type,
} = proxy.useDict(
  "dp_model_status",
  "dp_model_create_type",
  "dp_model_table_type",
  "dp_model_table_case",
  "table_type",
  "dm_table_type"
);

const tableTypeDict = computed(() =>
  formatTableTypeDictWithIcon(dm_table_type.value || []).map((item) => ({
    ...item,
  }))
);

/** 发布状态选项 */
const RELEASE_STATUS_OPTIONS = [
  { label: "未发布", value: "1", elTagType: "info" },
  { label: "发布成功", value: "3", elTagType: "success" },
  { label: "发布失败", value: "4", elTagType: "danger" },
];

const deptList = ref([]);
const userList = ref([]);
const dataLayerList = ref([]);
const deptOptions = ref(undefined);
const tableRef = ref(null);
const DeptTreeRef = ref(null);

/** 判断节点是否使用“来源系统”风格图标：按来源系统分支，或数仓分层下的贴源层（ODS）分支 */
const isSourceSystemStyleNode = (node) => {
  const path = [];
  let curr = node;
  while (curr && curr.level > 0) {
    path.unshift(curr);
    curr = curr.parent;
  }
  const rootType = path[0]?.data?.type;
  if (rootType === "SOURCE_SYSTEM") return true;
  return rootType === "DATA_LAYER" && path[1]?.data?.type === "ODS";
};

/** 获取图标路径 */
const getIcon = (icon, defaultName = "data-section-default-icon-small.svg") => {
  if (icon) {
    return import.meta.env.VITE_APP_BASE_API + icon;
  }
  return new URL(
    `../../../assets/modules/dm/icons/model/${defaultName}`,
    import.meta.url
  ).href;
};

/** 格式化详细的相对时间 */
function formatTimeAgoDetailed(timeStr) {
  if (!timeStr) return "-";
  const date = new Date(timeStr);
  const now = new Date();
  const diff = now - date;

  if (diff < 0) return "-";

  const seconds = Math.floor(diff / 1000);
  const minutes = Math.floor(seconds / 60);
  const hours = Math.floor(minutes / 60);
  const days = Math.floor(hours / 24);

  const remMinutes = minutes % 60;
  const remSeconds = seconds % 60;

  if (days > 0) {
    return `${days} 天前 ${remMinutes}m${remSeconds}s`;
  }
  if (hours > 0) {
    return `${hours} 小时前 ${remMinutes}m${remSeconds}s`;
  }
  if (minutes > 0) {
    return `${minutes} 分钟前 ${remSeconds}s`;
  }
  return `${seconds}s 前`;
}

let Materialization = ref(false);

/** 查询数仓分层树结构 */
function getDataLayerTree() {
  treeDataLayer().then((res) => {
    const tree = res.data || res.rows || [];
    const processTree = (list) => {
      return list.map((item) => {
        const newItem = { ...item };
        newItem.id = Number(item.id);
        const abbreviation = item.engName || item.shortName;
        newItem.displayName = abbreviation
          ? `${item.name} / ${abbreviation}`
          : item.name;
        if (item.children && item.children.length) {
          newItem.children = processTree(item.children);
        }
        return newItem;
      });
    };
    dataLayerList.value = processTree(tree);
  });
}

async function refreshCategoryTree() {
  const res = await getModelTree({ validFlag: true });
  deptOptions.value = res.data || [];
}

/** 查询部门下拉树结构 */
function getDeptTree() {
  getDataLayerTree();
  void refreshCategoryTree();
  // 部门
  deptTreeSelectNoPermi().then((response) => {
    deptList.value = response.data;
  });
  deptUserTree().then((res) => {
    userList.value = res.data;
    console.log("userList", userList.value);
  });
}

const open = ref(false);
const openDetail = ref(false);
const dropdownVisible = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const selectedType = ref("");

/*** 用户导入参数 */
const upload = reactive({
  // 是否显示弹出层（用户导入）
  open: false,
  // 弹出层标题（用户导入）
  title: "",
  // 是否禁用上传
  isUploading: false,
  // 是否更新已经存在的用户数据
  updateSupport: 0,
  // 设置上传的请求头部
  headers: { Authorization: "Bearer " + getToken() },
  // 上传的地址
  url: import.meta.env.VITE_APP_BASE_API + "/dp/model/importData",
});

/** 启用禁用开关 */
function handleStatusChange(id, row, e) {
  const text = e === "1" ? "启用" : "禁用";
  proxy.$modal
    .confirm('确认要"' + text + '","' + row.modelComment + '"逻辑模型吗？')
    .then(function () {
      updateStatusDpDataModel(id, row.status).then((response) => {
        proxy.$modal.msgSuccess("操作成功");
      });
    })
    .catch(function () {
      row.status = row.status === "1" ? "0" : "1";
    });
}

const data = reactive({
  form: { status: "1" },
  rules: {
    modelName: [
      { required: true, message: "模型编码不能为空", trigger: "blur" },
    ],
    modelComment: [
      { required: true, message: "模型名称不能为空", trigger: "blur" },
    ],
    catCode: [{ required: true, message: "类目编码不能为空", trigger: "blur" }],
    status: [{ required: true, message: "状态不能为空", trigger: "change" }],
    createType: [
      { required: true, message: "创建方式不能为空", trigger: "change" },
    ],
  },
});

const { form, rules } = toRefs(data);

const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: handleSelectionChange,
      honRowDblclick: handleDetail,
    },
  },
  columns: [
    {
      type: "selection",
      width: 55,
    },
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "模型信息",
      width: 390,
      align: "left",
      info: {
        icon: (row) => getTableTypeIconPath(row.tableType, row.modelIcon),
        title: (row) =>
          row.modelComment +
          (row.tableNameNotation ? ` (${row.tableNameNotation})` : ""),
        desc: "description",
        click: (row) => handleDetail(row),
      },
    },
    {
      label: "归属信息",
      width: 260,
      align: "left",
      slot: "belongInfo",
    },
    {
      label: "数据连接信息",
      width: 200,
      align: "left",
      slot: "connInfo",
    },
    {
      label: "发布信息",
      width: 200,
      align: "left",
      slot: "releaseInfo",
    },

    {
      label: "发布人",
      width: 150,
      align: "left",
      list: [{ prop: "publisherName" }, { prop: "publisherPhone" }],
    },
    {
      label: "发布时间",
      prop: "latestReleaseTime",
      width: 160,
      align: "left",
      date: true,
      sortable: "custom",
    },
    {
      label: "操作",
      width: 175,
      headerAlign: "center",
      align: "left",
      fixed: "right",
      slot: "action",
    },
  ],
  func: releaseList,
  params: {
    modelName: null,
    modelComment: null,
    catCode: null,
    id: null,
    status: null,
    dataLayerId: null,
    tableType: null,
    tableCase: null,
    sourceSystemId: null,
    dataSectionId: null,
    themeDomainId: null,
    themeDomainCode: null,
    treeTableType: null,
    datasourceId: null,
    dbName: null,
    schemaName: null,
  },
});

const searchStore = reactive({
  items: [
    { label: "模型名称", prop: "modelComment", component: { is: "input" } },
    {
      label: "表类型",
      prop: "tableType",
      type: "select",
      component: { is: "select", options: dm_table_type },
    },
    {
      label: "状态",
      prop: "releaseStatus",
      type: "select",
      component: {
        is: "select",
        options: RELEASE_STATUS_OPTIONS,
      },
    },
  ],
});

function handleNodeClick(data, node) {
  if (data.type === "0") {
    return;
  }
  // 重置所有相关的树过滤参数
  tableStore.params.businessCategoryCode = null;
  tableStore.params.dataDomainId = null;
  tableStore.params.themeDomainCode = null;
  tableStore.params.dataLayerId = null;
  tableStore.params.catCode = null;
  tableStore.params.id = null;
  tableStore.params.sourceSystemId = null;
  tableStore.params.dataSectionId = null;
  tableStore.params.themeDomainId = null;
  tableStore.params.treeTableType = null;
  tableStore.params.datasourceId = null;
  tableStore.params.dbName = null;
  tableStore.params.schemaName = null;

  // 获取节点路径以识别分支和层级
  const path = [];
  let curr = node;
  while (curr && curr.level > 0) {
    path.unshift(curr);
    curr = curr.parent;
  }

  const rootNode = path[0];
  const rootType = rootNode?.data?.type;

  // 1. 数据板块分支 (Root type: DATA_SECTION)
  if (rootType === "DATA_SECTION") {
    // 寻找板块节点 (type: "1") 和 主题域节点 (type: "2")
    const sectionNode = path.find((n) => n.data?.type === "1");
    const themeNode = [...path].reverse().find((n) => n.data?.type === "2");

    if (sectionNode)
      tableStore.params.dataSectionId =
        sectionNode.data.otherData?.dataSectionId;
    if (themeNode)
      tableStore.params.themeDomainCode =
        themeNode.data.otherData?.themeDomainCode;
  }
  // 2. 数仓分层分支 (Root type: DATA_LAYER)
  else if (rootType === "DATA_LAYER") {
    // tableStore.params.dataLayerId = rootNode.data.id;

    // 寻找分层类型节点 (ODS, DWD, DWS, ADS, DIM, COMMON)
    const layerNode = path[1];
    let treeTableType = null;
    if (layerNode) {
      // 如果是 COMMON 层下的子层，取子层名作为 tableType
      if (layerNode.data?.type === "COMMON" && path[2]) {
        treeTableType = path[2].data?.type;
      } else {
        treeTableType = layerNode.data?.type;
      }
      tableStore.params.treeTableType = treeTableType;
    }

    if (treeTableType === "ODS") {
      // ODS层下的节点与来源系统类似
      const systemNode = path.find((n) => n.data?.type === "1");
      const datasourceNode = path.find((n) => n.data?.type === "2");
      const dbNode = path.find((n) => n.data?.type === "3");
      const schemaNode = path.find((n) => n.data?.type === "4");

      if (systemNode)
        tableStore.params.sourceSystemId =
          systemNode.data.otherData?.sourceSystemId;
      if (datasourceNode)
        tableStore.params.datasourceId =
          datasourceNode.data.otherData?.datasourceId;
      if (dbNode)
        tableStore.params.dbName =
          dbNode.data.otherData?.dbName || dbNode.data.name;
      if (schemaNode)
        tableStore.params.schemaName =
          schemaNode.data.otherData?.schemaName || schemaNode.data.name;
    } else {
      // 其他分层 (DWD, DWS, ADS, DIM) 寻找板块节点 (type: "1") 和 主题域节点 (type: "2")
      const sectionNode = path.find((n) => n.data?.type === "1");
      const themeNode = [...path].reverse().find((n) => n.data?.type === "2");

      if (sectionNode)
        tableStore.params.dataSectionId =
          sectionNode.data.otherData?.dataSectionId;
      if (themeNode)
        tableStore.params.themeDomainCode =
          themeNode.data.otherData?.themeDomainCode;
    }
  }
  // 3. 来源系统分支 (Root type: SOURCE_SYSTEM)
  else if (rootType === "SOURCE_SYSTEM") {
    tableStore.params.treeTableType = "ODS";
    // Level 2: 系统 (type: "1")
    const systemNode = path.find((n) => n.data?.type === "1");
    // Level 3: 连接 (type: "2")
    const datasourceNode = path.find((n) => n.data?.type === "2");
    // Level 4: 库 (type: "3")
    const dbNode = path.find((n) => n.data?.type === "3");
    // Level 5: 模式 (type: "4")
    const schemaNode = path.find((n) => n.data?.type === "4");

    if (systemNode)
      tableStore.params.sourceSystemId =
        systemNode.data.otherData?.sourceSystemId;
    if (datasourceNode)
      tableStore.params.datasourceId =
        datasourceNode.data.otherData?.datasourceId;
    if (dbNode)
      tableStore.params.dbName =
        dbNode.data.otherData?.dbName || dbNode.data.name;
    if (schemaNode)
      tableStore.params.schemaName =
        schemaNode.data.otherData?.schemaName || schemaNode.data.name;
  }
  // 4. 其他原有逻辑兼容 (如 type="5" 的顶级节点)
  else if (data.type === "5") {
    tableStore.params.dataLayerId = data.id;
  }

  handleQuery();
}

// 取消按钮
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    ID: null,
    modelName: null,
    modelComment: null,
    catCode: null,
    status: null,
    createType: null,
    datasourceId: null,
    contact: null,
    contactNumber: null,
    description: null,
    validFlag: null,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  proxy.resetForm("dpModelRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  void refreshCategoryTree();
  tableRef.value && tableRef.value.getList();
}

/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = null;
  tableStore.params.id = null;
  tableStore.params.dataLayerId = null;
  tableStore.params.sourceSystemId = null;
  tableStore.params.dataSectionId = null;
  tableStore.params.themeDomainId = null;
  tableStore.params.treeTableType = null;
  tableStore.params.datasourceId = null;
  tableStore.params.dbName = null;
  tableStore.params.schemaName = null;
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  console.log("selection", selection);
  ids.value = selection.map((item) => item.id);
  console.log("selection.length ", selection.length);
  single.value = selection.length == 0 ? true : false;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd(type) {
  selectedType.value = typeof type === "string" ? type : "1";
  dataList.value = {};
  reset();
  open.value = true;
  title.value = "新增逻辑模型";
}
let dataList = ref({});
/** 修改按钮操作 */
function handleUpdate(row) {
  console.log("row", row);
  reset();
  const _ID = row.id || ids.value;
  getDpModel(_ID).then((response) => {
    dataList.value = response.data;
    selectedType.value = String(dataList.value.type || "");
    open.value = true;
    title.value = "修改逻辑模型";
  });
}

/** 发布模型按钮操作 */
function handleMaterialization() {
  Materialization.value = true;
  title.value = "批量发布模型";
}

/** 发布/重新发布按钮操作 */
function handleRelease(row) {
  ids.value = [row.id];
  Materialization.value = true;
  title.value = row.releaseStatus == 1 ? "发布模型" : "重新发布模型";
}

/** 详情按钮操作 */
function handleDetail(row) {
  routeTo("/dm/model/materializedModel/detail", row);
}

/** 提交按钮 */
function submitForm(obj) {
  console.log("obj", obj);
  if (obj.form.id != null) {
    updateDpModel(obj.form)
      .then((response) => {
        updateDpModelColumn(obj.tableData).then((response) => {
          proxy.$modal.msgSuccess("修改成功");
          open.value = false;
          handleQuery();
        });
      })
      .catch((error) => {});
  } else {
    addDpModel(obj.form)
      .then((response) => {
        const id = response.data;
        const updatedTableData = obj.tableData.map((item) => ({
          ...item,
          modelId: id,
        }));
        dpModelColumn(updatedTableData)
          .then((dpModelColumnResponse) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            handleQuery();
          })
          .catch((dpModelColumnError) => {});
      })
      .catch((error) => {
        console.error("新增失败:", error);
      });
  }
}

/** 删除按钮操作 */
// 批量删除: 确认文案与结果提示统一走 @/utils/batchDelete
function handleDelete(row) {
  const isSingle = !!row?.id;
  return batchDelete({
    rows: isSingle ? [{ id: row.id }] : ids.value.map((id) => ({ id })),
    remove: (list) => delDpModelColumn(list),
    onSuccess: () => handleQuery(),
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("物化模型", row.id) : undefined,
  });
}

function routeTo(link, row) {
  if (link !== "" && link.indexOf("http") !== -1) {
    window.location.href = link;
    return;
  }
  if (link !== "") {
    if (link === router.currentRoute.value.path) {
      window.location.reload();
    } else {
      router.push({
        path: link,
        query: {
          id: row.id,
        },
      });
    }
  }
}

/** 解析已发布数据源列表 */
function parseReleaseDatabaseList(json) {
  try {
    const list = JSON.parse(json);
    return Array.isArray(list) ? list : [];
  } catch (e) {
    return [];
  }
}

getDeptTree();
onActivated(() => {
  void refreshCategoryTree();
});
</script>

<style scoped lang="less">
.search-content {
  width: 210px;
}

.source-tree-icon {
  width: 18px;
  height: 18px;
  flex: 0 0 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 6px;
}

.source-tree-icon__image {
  width: 18px;
  height: 18px;
  font-size: 18px;
  display: block;
  object-fit: contain;
}

.source-tree-icon--database {
  color: var(--qt-primary);
  vertical-align: 0;
}

.flex-center {
  display: flex;
  align-items: center;
}

.flex-column {
  display: flex;
  flex-direction: column;
}

.flex-column-gap {
  gap: var(--qt-space-1);
}

.fz14 {
  font-size: var(--qt-font-size-base);
}

.create-dropdown {
  margin-right: var(--qt-space-3);
  vertical-align: middle;

  .arrow-icon {
    transition: transform var(--qt-motion-duration);

    &.is-reverse {
      transform: rotate(180deg);
    }
  }

  .divider {
    width: 1px;
    height: 12px;
    background: currentColor;
    opacity: 0.3;
    margin: 0 var(--qt-space-1) 0 var(--qt-space-3);
  }

  .el-button:hover,
  .el-button:focus,
  .el-button:active {
    .divider {
      opacity: 0.6;
    }
  }
}

.datasource-container {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
  width: 100%;
  gap: var(--qt-space-1);
  overflow: hidden;
  max-height: 56px;
}

.datasource-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-color: #e8f0ff;
  background-color: #f0f7ff;
  color: #409eff;
  padding: 0 var(--qt-space-2);
  height: 24px;
  line-height: 1;

  :deep(.el-tag__content) {
    display: inline-flex;
    align-items: center;
    justify-content: center;
  }

  .datasource-icon {
    width: 14px;
    height: 14px;
    margin-right: var(--qt-space-1);
    display: block;
    object-fit: contain;
  }
}
</style>

<style lang="less">
.create-table-dropdown-popper {
  min-width: 120px !important;

  .el-dropdown-menu {
    padding: var(--qt-space-1) 0 !important;
  }

  .el-dropdown-menu__item {
    padding: 6px var(--qt-space-3) !important;
    font-size: var(--qt-font-size-base) !important;
    line-height: 22px !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;

    .svg-icon {
      margin-right: var(--qt-space-2) !important;
      font-size: 16px !important;
    }

    span {
      white-space: nowrap;
    }
  }
}
</style>
