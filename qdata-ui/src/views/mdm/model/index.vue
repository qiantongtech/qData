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
      <DeptTree :api="apiCat" ref="DeptTreeRef" type="model" :placeholder="'请输入实体模型类目名称'" title="实体模型类目"
                @node-click="handleNodeClick" />

      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar v-bind="searchStore" :params="tableStore.params" @query="handleQuery" @reset="resetQuery" />
          </template>

          <template #actions-data>
            <el-button type="primary" plain @click="handleAdd" @mousedown="(e) => e.preventDefault()">
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button type="danger" plain :disabled="multiple" @click="handleDelete"
                       @mousedown="(e) => e.preventDefault()">
              <i class="iconfont-mini icon-shanchu-huise mr5"></i>批量删除
            </el-button>
            <el-button type="primary" plain :disabled="multiple" @click="handleMaterialization"
                       @mousedown="(e) => e.preventDefault()">
              <qt-svg-icon iconClass="send-plane-line" class="mr2" :class="{
                'icon-disabled': single,
                'icon-normal': !single,
              }" />发布
            </el-button>
          </template>

          <qt-table v-bind="tableStore" ref="tableRef">
            <template #stats="{ row }">
              <div>
                <div>字段数：{{ row.fieldCount || 0 }}个</div>
                <div>数据量：{{ row.dataCount || 0 }}条</div>
              </div>
            </template>
            <template #status="{ row }">
              <el-switch v-model="row.validFlag" active-color="#13ce66" inactive-color="#ff4949" :active-value="true"
                         :inactive-value="false" @change="handleStatusChange(row.id, row)"
                         :disabled="row.validFlag == false" />
            </template>
            <template #action="{ row }">
              <el-button :disabled="row.status != 1" link type="primary" @click="handlePublish(row)">
                <qt-svg-icon iconClass="send-plane-line" class="mr6" :class="{
                  'icon-disabled': single,
                  'icon-normal': !single,
                }"></qt-svg-icon>
                发布
              </el-button>

              <el-button link type="primary" icon="view" @click="handleDetail(row)">
                详情
              </el-button>
              <el-popover placement="bottom" :width="100" trigger="click" popper-class="handle-popover">
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown">
                    更多
                  </el-button>
                </template>
                <div class="task-action-list">
                  <el-button link type="primary" icon="Edit" @click="handleUpdate(row)" :disabled="row.status == 3">
                    修改
                  </el-button>
                  <el-button link type="danger" icon="Delete" icon-class="icon-shanchu-huise" @click="handleDelete(row)"
                             :disabled="row.status == 3">
                    删除
                  </el-button>
                </div>
              </el-popover>
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

    <!-- 添加或修改实体模型对话框：校验全部写在子组件内 -->
    <Add
        ref="addRef"
        v-model:visible="open"
        :title="title"
        :init-form="formData"
        :cat-code="tableStore.params.catCode || ''"
        @confirm="handleConfirm"
    />
    <!-- 发布模型对话框 -->
    <MaterializationDialog :title="materializationTitle" :visible="materializationVisible"
                           @update:dialogFormVisible="materializationVisible = $event" :ids="materializationIds" @confirm="handleQuery" />
  </div>
</template>
<script setup name="DpModel">
import DeptTree from "@/components/QtTree/index.vue";
import Add from "./components/add.vue";
import MaterializationDialog from "./detail/publishDialog.vue";
import {
  listModel,
  getModel,
  delModel,
  updateModel,
} from "@/api/mdm/model/model";
import {
  listCat,
  getCat,
  delCat,
  addCat,
  updateCat,
} from "@/api/mdm/model/cat.js";
import { ref, reactive, getCurrentInstance, nextTick } from "vue";
import { useRouter } from "vue-router";
import { batchDelete, singleDeleteTexts } from "@/utils/batchDelete";
const { proxy } = getCurrentInstance();
const { mdm_model_status } = proxy.useDict("mdm_model_status");
const apiCat = {
  list: listCat,
  get: getCat,
  add: addCat,
  update: updateCat,
  del: delCat,
};
const tableRef = ref(null);
const DeptTreeRef = ref(null);
const addRef = ref(null);

const open = ref(false);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const router = useRouter();
const formData = ref({});
const materializationVisible = ref(false);
const materializationTitle = ref("");
const materializationIds = ref([]);

const store = reactive({
  rows: [],
});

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
      label: "实体模型信息",
      width: 450,
      align: "left",
      info: {
        title: (row) => row.name + (row.code ? ` (${row.code})` : ""),
        desc: "description",
        click: (row) => handleDetail(row),
        tags: [
          {
            options: mdm_model_status,
            value: "status",
          },
        ],
      },
    },
    {
      label: "所属类目",
      prop: "catName",
      width: 220,
      tag: true,
      showOverflowTooltip: { effect: "light" },
      align: "left",
    },
    {
      label: "统计信息",
      align: "left",
      width: 180,
      showOverflowTooltip: { effect: "light" },
      slot: "stats",
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      width: 120,
    },
    {
      label: "创建人",
      width: 130,
      align: "left",
      list: [{ prop: "createBy" }, { prop: "createPhone" }],
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortableKey: "create_time",
      width: 180,
      sortable: true,
      date: true,
    },
    {
      label: "操作",
      width: 240,
      align: "center",
      fixed: "right",
      slot: "action",
    },
  ],
  func: listModel,
  events: {
    formatParams(params) {
      if (!params.time?.length) return params;
      const { time, ...other } = params;
      other.params = {
        ...(other.params || {}),
        beginCreateTime: time[0],
        endCreateTime: time[1],
      };
      return other;
    },
  },
  params: {
    name: null,
    code: null,
    catCode: null,
    id: null,
    status: null,
    catId: null,
    datasourceId: null,
    dbName: null,
    schemaName: null,
    tableName: null,
    tableComment: null,
    dataCount: null,
    fieldCount: null,
    validFlag: null,
    description: null,
  },
});

const searchStore = reactive({
  items: [
    { label: "实体模型名称", prop: "name", component: { is: "input" } },
    { label: "实体模型编码", prop: "code", component: { is: "input" } },
    {
      label: "状态",
      prop: "status",
      type: "select",
      component: { is: "select", options: mdm_model_status },
    },
    {
      label: "创建时间",
      prop: "time",
      style: { width: "320px" },
      component: {
        is: "date-picker",
        type: "daterange",
        startPlaceholder: "开始日期",
        endPlaceholder: "结束日期",
      },
    },
  ],
});

function handleNodeClick(data) {
  if (data.type === "0") {
    return;
  }
  tableStore.params.catCode = data.code || null;
  tableStore.params.catId = data.id || null;
  handleQuery();
}

/** 搜索按钮操作 */
function handleQuery() {
  tableRef.value && tableRef.value.getList();
}

/** 重置按钮操作 */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = null;
  tableStore.params.catId = null;
  tableStore.params.id = null;
  tableStore.params.name = null;
  tableStore.params.code = null;
  tableStore.params.status = null;
  handleQuery();
}
// 多选框选中数据
function handleSelectionChange(selection) {
  store.rows = selection;
  single.value = selection.length == 0 ? true : false;
  multiple.value = !selection.length;
}

/** 新增按钮操作 */
function handleAdd() {
  formData.value = {};
  open.value = true;
  title.value = "新增实体模型";
  nextTick(() => {
    addRef.value?.init();
  });
}
/** 修改按钮操作 */
function handleUpdate(row) {
  formData.value = { id: row.id };
  open.value = true;
  title.value = "修改实体模型";
  nextTick(() => {
    addRef.value?.init(row.id);
  });
}
/** 子组件校验通过后提交回调 */
function handleConfirm(res) {
  if (res.code == 200) {
    open.value = false;
    handleQuery();
  }
}

/** 详情按钮操作 */
function handleDetail(row) {
  const _id = row.id;
  router.push({
    path: "/dg/mdm/model/detail",
    query: {
      id: _id,
    },
  });
}

/** 发布按钮操作 */
function handlePublish(row) {
  materializationVisible.value = true;
  materializationTitle.value = "发布模型";
  materializationIds.value = [row.id];
}

/** 停用按钮操作 */
function handleDeactivate(row) {
  proxy.$modal
      .confirm('是否确认停用编号为"' + row.id + '"的模型？')
      .then(function () {
        return updateModel({ id: row.id, status: 2 });
      })
      .then(() => {
        handleQuery();
        proxy.$modal.msgSuccess("停用成功");
      })
      .catch(() => { });
}

/** 重新启用按钮操作 */
function handleReactivate(row) {
  proxy.$modal
      .confirm('是否确认重新启用编号为"' + row.id + '"的模型？')
      .then(function () {
        return updateModel({ id: row.id, status: 3 });
      })
      .then(() => {
        handleQuery();
        proxy.$modal.msgSuccess("启用成功");
      })
      .catch(() => { });
}

/** 批量发布 */
function handleMaterialization() {
  const canPublishIds = [];
  let message = "";
  store.rows.forEach((item) => {
    if (item.status != 3) {
      canPublishIds.push(item.id);
    }
  });

  if (canPublishIds.length == 0) {
    proxy.$modal.msgWarning("所选模型已全部发布，无需再次发布");
    return;
  }

  if (canPublishIds.length == store.rows.length) {
    message = "是否确认发布选中的模型？";
  } else {
    message = `可发布${canPublishIds.length}个，不可发布${store.rows.length - canPublishIds.length
    }个（已发布的不可再次发布），是否发布可发布部分？`;
  }

  proxy.$modal
      .confirm(message)
      .then(() => {
        materializationIds.value = canPublishIds;
        materializationVisible.value = true;
        materializationTitle.value = "发布模型";
      })
      .catch(() => { });
}

function handleStatusChange(id, row, e) {
  const text = e === "3" ? "启用" : "禁用";
  let dataForm = {
    id: id,
    validFlag: row.validFlag,
  };
  proxy.$modal
      .confirm('确认要"' + text + '","' + row.name + '"模型吗？')
      .then(function () {
        updateModel(dataForm).then((response) => {
          proxy.$modal.msgSuccess("操作成功");
          tableRef.value.getList();
        });
      })
      .catch(function () {
        row.status = row.status === "3" ? "2" : "3";
      });
}
function getStatus(status) {
  if (status == "1") {
    return "1";
  } else {
    return "2";
  }
}

/** 删除按钮操作: 前端校验"已发布(status=3)的模型不可删", 文案与提示统一走 @/utils/batchDelete */
function handleDelete(row) {
  const isSingle = !!row?.id;
  return batchDelete({
    rows: isSingle ? [row] : store.rows,
    blocked: (item) => item.status == 3,
    remove: (ids) => delModel(ids),
    onSuccess: () => handleQuery(),
    // 单条删除时改用系统统一提示文案
    texts: isSingle ? singleDeleteTexts("实体模型", row.id) : undefined,
  });
}
</script>
<style scoped>
.task-action-list {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin: 0 auto;
}

.task-action-list :deep(.el-button) {
  width: 100%;
  justify-content: center;
  margin-left: 0;
}
</style>
