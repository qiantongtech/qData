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
  <div
    :class="['biz-condition-page', { 'app-container': !modelId }]"
    ref="app-container"
  >
    <qt-guide-tip v-if="!modelId" tip-id="dm/metric/bizCondition.list" />
    <el-container>
      <qt-tree
        v-if="!modelId"
        :show-count="true"
        preset="piniaModel"
        ref="DeptTreeRef"
        type="model"
        autoLoadFromStore=""
        :deptOptions="deptOptions"
        :placeholder="'请输入业务板块/主题域/逻辑表名'"
        @node-click="handleNodeClick"
      />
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
              v-hasPermi="['dm:metric:bizCondition:add']"
            >
              新增
            </el-button>

            <el-button
              type="danger"
              plain
              :disabled="multiple"
              @click="handleDeleteBatch"
              v-hasPermi="['dm:metric:bizCondition:remove']"
            >
              <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
            </el-button>
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #validFlag="{ row }">
              <el-switch
                v-model="row.validFlag"
                active-color="#13ce66"
                inactive-color="#ff4949"
                :active-value="true"
                :inactive-value="false"
                @change="handleStatusChange(row)"
              />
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
                    :title="
                      (row.dataSectionName || '-') +
                      ' / ' +
                      (row.themeDomainName || '-')
                    "
                    >{{ row.dataSectionName || "-" }} /
                    {{ row.themeDomainName || "-" }}</span
                  >
                </div>
                <div class="flex-center overflow-hidden">
                  <span
                    class="text-ellipsis flex-1"
                    :title="
                      (row.tableNameNotation || '-') +
                      ' / ' +
                      (row.modelComment || '-')
                    "
                    >{{ row.tableNameNotation || "-" }} /
                    {{ row.modelComment || "-" }}</span
                  >
                </div>
              </div>
            </template>
            <template #configurationType="{ row }">
              <qt-dict-tag
                :options="dm_metric_configuration_type"
                :value="row.configurationType"
              />
            </template>
            <template #dataTimeliness="{ row }">
              <qt-dict-tag
                :options="dm_model_data_timeliness"
                :value="row.dataTimeliness"
              />
            </template>
            <template #definition="{ row }">
              <span
                class="text-ellipsis"
                :title="row.computationalLogic || '-'"
                >{{ row.computationalLogic || "-" }}</span
              >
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
                v-hasPermi="['dm:metric:bizCondition:query']"
                >详情</el-button
              >
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(row)"
                :disabled="row.validFlag"
                v-hasPermi="['dm:metric:bizCondition:edit']"
                >修改</el-button
              >
              <el-popover
                placement="bottom"
                :width="150"
                trigger="click"
                popper-class="handle-popover"
              >
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown">
                    更多
                  </el-button>
                </template>
                <div style="width: 100px" class="task-action-list">
                  <el-button
                    link
                    type="primary"
                    icon="DocumentCopy"
                    @click="handleClone(row)"
                    v-hasPermi="['dm:metric:bizCondition:add']"
                  >
                    克隆
                  </el-button>
                  <el-button
                    link
                    type="danger"
                    icon="Delete"
                    icon-class="icon-shanchu-huise"
                    :disabled="row.validFlag"
                    @click="handleDelete(row)"
                    v-hasPermi="['dm:metric:bizCondition:remove']"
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
import MaterializationDialog from "@/views/dm/materializedModel/publishDialog.vue";
import {
  listBizCondition,
  getBizCondition,
  delBizCondition,
  addBizCondition,
  updateBizCondition,
  updateBizConditionStatus,
  getBizConditionTree,
  batchDeleteCheck,
} from "@/api/dm/metric/bizCondition";
import { BATCH_DELETE_TEXTS, batchDelete, singleDeleteTexts } from "@/utils/batchDelete";
import { treeDataLayer } from "@/api/dm/dataLayer/dataLayer.js";
import { getToken } from "@/utils/auth.js";
import { formatHierarchyDisplayName, formatModelName } from "@/utils/dm/utils";
import {
  onActivated,
  onMounted,
  onUnmounted,
  ref,
  reactive,
  getCurrentInstance,
  toRefs,
} from "vue";
import { useRouter, useRoute } from "vue-router";

const props = defineProps({
  modelId: { type: [String, Number], default: "" },
  modelDetail: { type: Object, default: () => ({}) },
});

const { proxy } = getCurrentInstance();
const {
  dm_entity_type,
  dm_entity_obj_type,
  dm_entity_business_type,
  dm_model_data_timeliness,
  dm_metric_configuration_type,
} = proxy.useDict(
  "dm_entity_type",
  "dm_entity_obj_type",
  "dm_entity_business_type",
  "dm_model_data_timeliness",
  "dm_metric_configuration_type"
);

const statusOptions = ref([
  { label: "启用", value: true },
  { label: "禁用", value: false },
]);

const deptList = ref([]);
const userList = ref([]);
const dataLayerList = ref([]);
const deptOptions = ref(undefined);
const tableRef = ref(null);
const DeptTreeRef = ref(null);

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

/** 刷新类目数量 */
async function refreshCategoryTree() {
  try {
    const response = await getBizConditionTree({ withTotal: true });
    deptOptions.value = [
      {
        name: "业务限定类目",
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

/** 查询部门下拉树结构 */
function getDeptTree() {
  if (props.modelId) return;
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

const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const route = useRoute();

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
function handleStatusChange(row) {
  const text = row.validFlag ? "启用" : "禁用";
  proxy.$modal
    .confirm('确认要"' + text + '","' + row.name + '"业务限定吗？')
    .then(function () {
      updateBizConditionStatus(row.id, row.validFlag).then((response) => {
        proxy.$modal.msgSuccess("操作成功");
      });
    })
    .catch(function () {
      row.validFlag = !row.validFlag;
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
      defaultSort: { prop: "createTime", order: "descending" },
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
      label: "业务限定信息",
      width: 300,
      align: "left",
      info: {
        icon: (row) => getIcon(row.modelIcon),
        title: (row) => row.name + (row.engName ? ` (${row.engName})` : ""),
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
      label: "配置方式",
      align: "left",
      width: 100,
      showOverflowTooltip: { effect: "light" },
      slot: "configurationType",
    },
    {
      label: "数据时效",
      align: "left",
      width: 100,
      showOverflowTooltip: { effect: "light" },
      slot: "dataTimeliness",
    },
    {
      label: "限定定义",
      align: "left",
      width: 230,
      showOverflowTooltip: { effect: "light" },
      slot: "definition",
    },

    {
      label: "状态",
      prop: "validFlag",
      slot: "validFlag",
    },
    {
      label: "创建人",
      width: 120,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "ownerUserContactNumber" },
      ],
    },
    {
      label: "创建时间",
      prop: "createTime",
      width: 150,
      sortable: true,
      date: true,
    },
    {
      label: "操作",
      width: 280,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listBizCondition,
  params: {
    name: null,
    engName: null,
    configurationType: null,
    dataTimeliness: null,
    validFlag: null,
    dataSectionId: null,
    themeDomainCode: null,
    modelId: props.modelId || null,
  },
});

const searchStore = reactive({
  items: [
    {
      label: "业务限定名称",
      prop: "name",
      component: { is: "input", placeholder: "请输入业务限定名称" },
    },
    {
      label: "配置方式",
      prop: "configurationType",
      type: "select",
      component: {
        is: "select",
        options: dm_metric_configuration_type.value,
        placeholder: "请选择配置方式",
      },
    },
    {
      label: "数据时效",
      prop: "dataTimeliness",
      type: "select",
      component: {
        is: "select",
        options: dm_model_data_timeliness.value,
        placeholder: "请选择数据时效",
      },
    },
    {
      label: "状态",
      prop: "validFlag",
      type: "select",
      component: {
        is: "select",
        options: statusOptions.value,
        placeholder: "请选择状态",
      },
    },
  ],
});

function handleNodeClick(data) {
  if (data.type === "0") {
    return;
  }
  tableStore.params.dataSectionId = null;
  tableStore.params.themeDomainCode = null;
  tableStore.params.modelId = null;
  if (data.type == "dataSectionId") {
    tableStore.params.dataSectionId = data.otherData?.dataSectionId;
  } else if (data.type == "themeDomainCode") {
    tableStore.params.dataSectionId = data.otherData?.dataSectionId;
    tableStore.params.themeDomainCode = data.otherData?.themeDomainCode;
  } else if (data.type == "modelId") {
    tableStore.params.modelId = data.otherData?.modelId;
  }
  handleQuery();
}

/** 搜索按钮操作 */
function handleQuery() {
  if (!props.modelId) void refreshCategoryTree();
  tableRef.value && tableRef.value.getList();
}

/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.dataSectionId = null;
  tableStore.params.themeDomainCode = null;
  tableStore.params.modelId = null;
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
  const query = {};
  let targetPath = "/dm/metric/bizCondition/add";
  if (props.modelId) {
    query.modelId = props.modelId;
    query.fromModelId = props.modelId;
    query.fromModelKind = route.path.includes("/fact/") ? "fact" : "dimension";
    query.fromModelTab = "limits";
    targetPath =
      query.fromModelKind === "fact"
        ? "/dm/metric/bizCondition/addFromFact"
        : "/dm/metric/bizCondition/addFromDimension";
  }
  if (props.modelDetail) {
    if (props.modelDetail.dataSectionId)
      query.dataSectionId = props.modelDetail.dataSectionId;
    if (props.modelDetail.themeDomainId || props.modelDetail.subjectDomainId)
      query.themeDomainId =
        props.modelDetail.themeDomainId || props.modelDetail.subjectDomainId;
    if (props.modelDetail.entityId) query.entityId = props.modelDetail.entityId;
    if (props.modelDetail.dataTimeliness)
      query.dataTimeliness = props.modelDetail.dataTimeliness;
  }

  router.push({ path: targetPath, query });
}

/** 修改按钮操作 */
function handleUpdate(row) {
  const _ID = row.id || ids.value;
  const query = { id: _ID };
  let targetPath = "/dm/metric/bizCondition/add";
  if (props.modelId) {
    query.fromModelId = props.modelId;
    query.fromModelKind = route.path.includes("/fact/") ? "fact" : "dimension";
    query.fromModelTab = "limits";
    targetPath =
      query.fromModelKind === "fact"
        ? "/dm/metric/bizCondition/addFromFact"
        : "/dm/metric/bizCondition/addFromDimension";
  }
  router.push({ path: targetPath, query });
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
  routeTo("/dm/metric/bizCondition/detail", row);
}

function getDeleteBlockReasons(checkData) {
  const { referencedCount, enabledCount, missingCount } = checkData || {};
  const reasons = [];
  if (referencedCount) reasons.push(`${referencedCount} 条仍被派生指标或组合限定引用`);
  if (enabledCount) reasons.push(`${enabledCount} 条尚未禁用`);
  if (missingCount) reasons.push(`${missingCount} 条已不存在`);
  return reasons.join("，");
}

const DELETE_OPTIONS = {
  checkApi: (ids) => batchDeleteCheck(ids),
  remove: (ids) => delBizCondition(ids.join(",")),
  onSuccess: () => handleQuery(),
  texts: {
    confirm: (canDeleteCount, cannotDeleteCount, checkData) => {
      const message = BATCH_DELETE_TEXTS.confirm(canDeleteCount, cannotDeleteCount);
      const reasons = getDeleteBlockReasons(checkData);
      return reasons ? `${message}\n${reasons}。` : message;
    },
    nothing: (checkData) => {
      const reasons = getDeleteBlockReasons(checkData);
      return reasons ? `无法删除所选业务限定。${reasons}。` : "所选业务限定暂时无法删除。";
    },
    fail: () => "所选业务限定未删除，请刷新列表后重试。",
  },
};
function handleDeleteBatch() {
  return batchDelete({
    ...DELETE_OPTIONS,
    rows: ids.value.map((id) => ({ id })),
  });
}

/** 删除按钮操作(单行) */
function handleDelete(row) {
  return batchDelete({
    ...DELETE_OPTIONS,
    rows: [row],
    texts: { ...DELETE_OPTIONS.texts, ...singleDeleteTexts("业务限定", row.id) },
  });
}

/** 克隆按钮操作 */
function handleClone(row) {
  proxy.$modal.msgWarning("功能开发中");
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
onActivated(() => {
  if (!props.modelId) void refreshCategoryTree();
  // 激活时刷新表格数据（处理从自身详情/新增修改页返回时的刷新）
  if (tableRef.value) {
    tableRef.value.getList();
  }
});

// 处理跨页签刷新（新开浏览器 tab 页保存后关闭，触发这里的刷新）
function handleVisibilityChange() {
  if (document.visibilityState === "visible" && tableRef.value) {
    tableRef.value.getList();
  }
}

onMounted(() => {
  document.addEventListener("visibilitychange", handleVisibilityChange);
});

onUnmounted(() => {
  document.removeEventListener("visibilitychange", handleVisibilityChange);
});
</script>

<style lang="scss" scoped>
.padding-none {
  padding: 0 !important;
}
.biz-condition-page.app-container {
  margin: 15px;
}
.flex-center {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
}

.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100px;
  margin: 0 auto;
  gap: 0 !important;
}

.task-action-list :deep(.el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0 !important;
  height: auto !important;
}
</style>




