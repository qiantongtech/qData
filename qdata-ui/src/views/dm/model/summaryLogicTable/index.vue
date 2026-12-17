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
  <div :class="{ 'app-container': !layerId }" ref="app-container">
    <qt-guide-tip v-if="!layerId" tip-id="dm/summaryLogicTable.list" />
    <el-container>
      <qt-tree :show-count="true"
        v-if="!layerId"
        ref="DeptTreeRef"
        type="model"
        :deptOptions="deptOptions"
        :placeholder="'请输入业务板块/主题域'"
        @node-click="handleNodeClick"
      />
      <el-main :class="{ 'main-content': !layerId }" :style="layerId ? 'padding: 0;' : ''">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef" :config="layerId ? { fullContent: false, actions: { table: { search: false } } } : {}">
          <template #search v-if="!layerId">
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
              v-hasPermi="['dm:dws:model:add']"
            >
              新增
            </el-button>
            <!-- <el-button
              type="primary"
              :disabled="single"
              plain
              @click="handleMaterialization"
              v-hasPermi="['dm:dws:model:edit']"
            >
              <qt-svg-icon
                iconClass="wh"
                style="font-size: 14px; margin-right: 6px"
                :class="{
                  'icon-disabled': single,
                  'icon-normal': !single,
                }"
              />发布
            </el-button> -->
            <el-button
              type="danger"
              plain
              :disabled="multiple"
              @click="handleDeleteBatch"
              v-hasPermi="['dm:dws:model:remove']"
            >
              <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
            </el-button>
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #status="{ row }">
              <el-switch
                v-model="row.status"
                active-color="#13ce66"
                inactive-color="#ff4949"
                active-value="1"
                inactive-value="0"
                @change="(e) => handleStatusChange(row.id, row, e)"
              />
            </template>
            <template #belongInfo="{ row }">
              <div class="flex-column flex-column-gap">
                <div class="flex-center overflow-hidden">
                  <img :src="getIcon(row.dataSectionIcon, 'data-section-default-icon-small.svg')" alt="" width="16" class="mr5">
                  <span class="text-ellipsis flex-1" :title="row.dataSectionName || '-'">{{ row.dataSectionName || '-' }}</span>
                </div>
                <div class="flex-center overflow-hidden">
                  <span class="text-ellipsis flex-1" :title="row.themeDomainName || '-'">{{ row.themeDomainName }}</span>
                </div>
              </div>
            </template>
            <template #timelinessAndGranularity="{ row }">
              <div class="flex-column flex-column-gap">
                <div class="flex-center text-ellipsis">
                  <qt-dict-tag class="timeliness-tag" size="small" :options="dm_model_data_timeliness" :value="row.dataTimeliness" />
                </div>
                <div class="flex-center text-ellipsis">
                  <qt-tag-clamp :maxLines="1" :tags="row.statisticsStr ? (Array.isArray(row.statisticsStr) ? row.statisticsStr.map(i => i.name) : (typeof row.statisticsStr === 'string' && row.statisticsStr.startsWith('[') ? JSON.parse(row.statisticsStr).map(i => i.name) : row.statisticsStr.split(','))) : ['-']" />
                </div>
              </div>
            </template>
            <template #columnCount="{ row }">
              <span>{{ row.columnCount }}个</span>
            </template>
            <template #createTime="{ row }">
              <span>{{
                parseTime(row.createTime, "{y}-{m}-{d} {h}:{i}")
              }}</span>
            </template>
            
          
            <template #action="{ row }">
                <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(row)"
                v-hasPermi="['dm:dws:model:edit']"
                >详情</el-button
              >
              
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(row)"
                :disabled="row.status == 1"
                v-hasPermi="['dm:dws:model:edit']"
                >修改</el-button
              >
            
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
                    v-hasPermi="['dm:dws:model:edit']"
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
                    v-hasPermi="['dm:dws:model:remove']"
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
    <my-form-dialog
      ref="myFormDialogRef"
      :deptList="deptList"
      :column_type="column_type"
      :userList="userList"
      :deptOptions="deptOptions"
      @success="submitForm"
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
import QtTagClamp from "@/components/QtTagClamp/index.vue";
import { deptUserTree } from "@/api/system/system/user.js";
import { deptTreeSelectNoPermi } from "@/api/system/system/user.js";
import QtTree from "@/components/QtTree";
import MyFormDialog from "./add/index.vue";
import MaterializationDialog from "@/views/dm/materializedModel/publishDialog.vue";
import { useProjectStore } from "@/store/project/project";
import {
  listDpModel,
  getDpModel,
  delDpModel,
  addDpModel,
  updateDpModelColumn,
  updateDpModel,
  listAttModelCat,
  getTreeData,
  dpModelColumn,
  updateStatusDpDataModel,
} from "@/api/dp/model/model";
import { listDmModel, addDmModel, updateDmModel, getDwsCatTree, delDmModel, checkDmModelBatchDelete } from "@/api/dm/model/model.js";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";
import { getToken } from "@/utils/auth.js";
import { onActivated, ref, reactive, toRefs, getCurrentInstance, watch } from "vue";
import { useRouter } from "vue-router";

const props = defineProps({
  layerId: {
    type: [String, Number],
    default: null
  }
});

const { proxy } = getCurrentInstance();
const projectStore = useProjectStore();

const getIcon = (icon, defaultName = "summary-logic-table.svg") => {
  if (icon) {
    return import.meta.env.VITE_APP_BASE_API + icon;
  }
  return new URL(`../../../../assets/modules/dm/icons/model/${defaultName}`, import.meta.url).href;
};
const {
  dp_model_status,
  dp_model_create_type,
  dp_model_table_type,
  dp_model_table_case,
  table_type,
  dm_model_data_timeliness,
} = proxy.useDict(
  "dp_model_status",
  "dp_model_create_type",
  "dp_model_table_type",
  "dp_model_table_case",
  "table_type",
  "dm_model_data_timeliness"
);

const deptList = ref([]);
const userList = ref([]);
const deptOptions = ref(undefined);
const tableRef = ref(null);
const DeptTreeRef = ref(null);

let Materialization = ref(false);

/** 刷新类目数量 */
async function refreshCategoryTree() {
  try {
    const response = await getDwsCatTree({ withTotal: true });
    deptOptions.value = [{ name: "汇总逻辑表类目", value: "", id: 0, count: response.data.total, children: response.data.nodes || [] }];
  } catch { /* 保留当前树，统一拦截器显示错误。 */ }
}

/** 查询部门下拉树结构 */
function getDeptTree() {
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

const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const myFormDialogRef = ref(null);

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
    .confirm('确认要"' + text + '","' + row.modelComment + '"汇总逻辑表吗？')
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
      onRowDblclick: handleDetail,
    },
  },
  columns: [
    {
      type: "selection",
      width: 55,
    },
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "汇总逻辑表信息",
      width: 450,
      align: "left",
      info: {
         icon: (row) => getIcon(row.modelIcon),
        title: (row) =>
          row.modelComment +
          (row.tableNameNotation ? ` (${row.tableNameNotation})` : ""),
        desc: "description",
        click: (row) => handleDetail(row),
      },
    },
    {
      label: "归属信息",
      align: "left",
      width: 200,
      showOverflowTooltip: { effect: "light" },
      slot: "belongInfo",
    },
    {
      label: "统计时效/统计粒度",
      align: "left",
      width: 200,
      slot: "timelinessAndGranularity",
    },
    { label: "字段数",  width: 80, align: "center", slot: "columnCount", sortable: true },
    {
      label: "状态",
      prop: "status",
      slot: "status",
    },
    {
      label: "责任人",
      width: 170,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "contactNumber" },
      ],
    },
     {
      label: "创建时间",
      prop: "createTime",
      width: 150,
      sortable: true,
      date: true,
      sortableKey: "create_time",
    },
    {
      label: "操作",
      width: 240,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listDmModel,
  params: {
    modelName: null,
    modelComment: null,
    catCode: null,
    id: null,
    status: null,
    dataLayerId: props.layerId,
    dataSectionId: null,
    tableType: "DWS",
    tableCase: null,
    businessCategoryCode: null,
    themeDomainId: null,
    themeDomainCode: null,
  },
});

watch(
  () => props.layerId,
  (newVal) => {
    tableStore.params.dataLayerId = newVal;
    handleQuery();
  }
);

const searchStore = reactive({
  items: [
    { label: "表名称", prop: "modelName", component: { is: "input", placeholder: "请输入表名称" } },
    {
      label: "统计时效",
      prop: "dataTimeliness",
      type: "select",
      component: {
        is: "select",
        options: dm_model_data_timeliness,
        placeholder: "请选择统计时效"
      },
    },
    {
      label: "状态",
      prop: "status",
      type: "select",
      component: { is: "select", options: dp_model_status, placeholder: "请选择状态" },
    },
  ],
});

function handleNodeClick(data) {
  if (data.type === "0") {
    return;
  }
  tableStore.params.businessCategoryCode = null;
  tableStore.params.themeDomainId = null;
  tableStore.params.themeDomainCode = null;
  tableStore.params.dataLayerId = null;
  tableStore.params.catCode = null;
  tableStore.params.dataSectionId = null;
  tableStore.params.id = null;
  if (data.type == "1") {
    tableStore.params.dataSectionId = data.otherData?.dataSectionId;
  } else if (data.type == "2") {
    tableStore.params.dataSectionId = data.otherData?.dataSectionId;
    tableStore.params.themeDomainCode = data.otherData?.themeDomainCode;
  } 
  handleQuery();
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
  tableStore.params.businessCategoryCode = null;
  tableStore.params.themeDomainId = null;
  tableStore.params.themeDomainCode = null;
  tableStore.params.dataSectionId = null;
  tableStore.params.dataLayerId = props.layerId || null;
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
function handleAdd() {
  myFormDialogRef.value.open({
    title: "新增汇总逻辑表",
    data: { catCode: tableStore.params.catCode }
  });
}

/** 修改按钮操作 */
function handleUpdate(row) {
  const _ID = row.id || ids.value;
  getDpModel(_ID).then((response) => {
    myFormDialogRef.value.open({
      title: "修改汇总逻辑表",
      data: response.data
    });
  });
}

/** 发布按钮操作 */
function handleMaterialization() {
  const _ID = ids.value;
  // getDpModel(_ID).then(response => {
  //   form.value = response.data;
  //
  // });
  Materialization.value = true;
  title.value = "发布模型";
}
/** 详情按钮操作 */
function handleDetail(row) {
  routeTo("/dm/model/summaryLogicTable/detail", row);
}

/** 提交按钮 */
function submitForm() {
  handleQuery();
}

/** 删除按钮操作 */
/** 批量删除: 可删范围由后端 batchDeleteCheck 判定, 文案与提示统一走 @/utils/batchDelete */
function handleDeleteBatch() {
  return batchDelete({
    rows: ids.value.map((id) => ({ id })),
    checkApi: (ids) => checkDmModelBatchDelete(ids),
    remove: (ids) => delDmModel(ids.join(",")),
    onSuccess: () => handleQuery(),
  });
}

/** 删除按钮操作(单行) */
function handleDelete(row) {
  return batchDelete({
    rows: [row],
    checkApi: (ids) => checkDmModelBatchDelete(ids),
    remove: (ids) => delDmModel(ids.join(",")),
    texts: singleDeleteTexts("汇总逻辑表", row.id),
    onSuccess: () => handleQuery(),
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

getDeptTree();
onActivated(() => { void refreshCategoryTree(); });
</script>

<style lang="scss" scoped>
.timeliness-tag :deep(.el-tag) {
  font-size: 12px !important;
}

.flex-center {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
}
</style>

