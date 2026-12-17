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
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <QtGuideTipPanel
        type="plain"
        :title="
          props.queryType === 'document'
            ? '展示当前国家标准关联的逻辑模型及相关字段，便于追踪标准在数据建模中的应用情况。'
            : '展示当前数据元或代码表关联的逻辑模型及相关字段，便于查看标准在数据建模中的应用情况。'
        "
      />
    </template>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #sourceInfo="{ row }">
        <div class="flex-column flex-column-gap">
          <div class="text-ellipsis">
            {{ row.sourceSystemName || "-" }}
          </div>
          <div class="text-ellipsis flex-center">
            <QtTagGroup
              v-if="row.dbType"
              size="small"
              :datasource-type="row.dbType"
              :label="row.datasourceName"
            />
            <span v-else>{{ row.datasourceName || "-" }}</span>
          </div>
        </div>
      </template>
      <template #status="{ row }">
        <qt-dict-tag :options="dp_model_status" :value="row.status" />
      </template>
      <template #action="{ row }">
        <el-button
          v-if="showUnbind"
          link
          type="danger"
          :disabled="row.status == 1"
          @click="handleDelete(row)"
          v-hasPermi="['dp:model:remove']"
          ><template #icon><QtSvgIcon icon-class="unbind" /></template
          >解绑</el-button
        >
        <el-button
          link
          type="primary"
          icon="view"
          @click="handleDetail(row)"
          v-hasPermi="['dp:model:edit']"
          >详情</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>
  <my-form-dialog
    ref="myFormDialogRef"
    v-model:visible="open"
    :title="title"
    @submit="handleFormSubmit"
    :deptList="deptList"
    :column_type="column_type"
    :userList="userList"
    @confirm="submitForm"
    :dataList="dataList"
    :catCode="queryParams.catCode"
    :deptOptions="deptOptions"
    :documentId="form.documentId"
    type="3"
  />
  <MaterializationDialog
    :title="title"
    :visible="Materialization"
    @update:dialogFormVisible="Materialization = $event"
    :ids="ids"
    @confirm="handleQueryClick"
    :documentId="form.documentId"
  />
</template>

<script setup name="DpModel">
import { deptUserTree } from "@/api/system/system/user.js";
import { deptTreeSelectNoPermi } from "@/api/system/system/user.js";
import MyFormDialog from "@/views/dp/model/components/add.vue";
import MaterializationDialog from "@/views/dp/model/detail/materialization.vue";
import {
  listDpModel,
  addDpModel,
  updateDpModelColumn,
  updateDpModel,
  listAttModelCat,
  dpModelColumn,
  unbindDocument,
} from "@/api/dp/model/model";
import { getTableTypeIconPath, getAssetIconPath } from "@/utils/dm/utils";
import { getActiveMenuPath } from "@/utils/menuContext";
import { ref, reactive, getCurrentInstance, computed, watch } from "vue";
import { useRoute } from "vue-router";

const route = useRoute();

// 两种查询模式：按标准文档 / 按数据元 / 按代码表
const props = defineProps({
  queryType: { type: String, default: "document" }, // 'document' | 'dataElem' | 'codeTable'
  queryValue: { type: [String, Number], default: null },
  showUnbind: { type: Boolean, default: true },
});

// 实际用于查询的 ID：优先用 props，其次兜底 route.query.id（兼容旧调用）
const resolvedId = computed(() => {
  if (props.queryValue != null && props.queryValue !== "")
    return props.queryValue;
  return route.query.id;
});

const { proxy } = getCurrentInstance();
const { dp_model_status, column_type } = proxy.useDict(
  "dp_model_status",
  "column_type"
);
const deptList = ref([]);
const userList = ref([]);
const deptOptions = ref(undefined);
let Materialization = ref(false);

/** Query department drop-down tree structure */
function getDeptTree() {
  listAttModelCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "逻辑模型类目",
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
  // 部门
  deptTreeSelectNoPermi().then((response) => {
    deptList.value = response.data;
  });
  deptUserTree().then((res) => {
    userList.value = res.data;
  });
}

const open = ref(false);
const ids = ref([]);
const title = ref("");
const router = useRouter();
const myFormDialogRef = ref(null);

const data = reactive({
  form: { status: "1" },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    modelName: null,
    modelComment: null,
    catCode: null,
    documentId: null,
    dataElemId: null,
    codeTableId: null,
  },
});

const { queryParams, form } = toRefs(data);

const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      height: 400,
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "逻辑模型信息",
      width: 250,
      align: "left",
      info: {
        icon: (row) => getTableTypeIconPath(row.tableType, row.modelIcon),
        title: "modelName",
        click: (row) => handleDetail(row),
      },
    },
    {
      label: "中文名称",
      prop: "modelComment",
      align: "left",
      width: 200,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "业务板块",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
      info: {
        icon: (row) =>
          getAssetIconPath(
            row.dataSectionIcon,
            "data-section-default-icon-small.svg"
          ),
        title: "dataSectionName",
      },
    },
    {
      label: "主题域",
      prop: "themeDomainName",
      align: "left",
      width: 150,
      showOverflowTooltip: { effect: "light" },
    },
    { label: "状态", prop: "status", width: 120, slot: "status" },
    {
      label: "创建人",
      prop: "createBy",
      width: 120,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      width: 180,
      sortable: true,
      sortableKey: "create_time",
      date: true,
    },
    { label: "操作", width: 240, fixed: "right", slot: "action" },
  ],
  func: listDpModel,
  params: queryParams.value,
});

/** 按查询类型设置对应的过滤参数，互斥清空其他两个 */
function handleQueryClick() {
  const id = resolvedId.value || null;
  queryParams.value.documentId = null;
  queryParams.value.dataElemId = null;
  queryParams.value.codeTableId = null;

  if (props.queryType === "dataElem") {
    queryParams.value.dataElemId = id;
  } else if (props.queryType === "codeTable") {
    queryParams.value.codeTableId = id;
  } else {
    queryParams.value.documentId = id;
  }
  tableRef.value && tableRef.value.getList();
}

let dataList = ref({});

/** 详情按钮操作：仅维度/事实/汇总三种类型跳转，其他类型不处理 */
function handleDetail(row) {
  const pathMap = {
    1: "/dm/model/fact/detail",
    DWD: "/dm/model/fact/detail",
    2: "/dm/model/summaryLogicTable/detail",
    DWS: "/dm/model/summaryLogicTable/detail",
    3: "/dm/model/dimensionModel/detail",
    DIM: "/dm/model/dimensionModel/detail",
  };
  const path = pathMap[row.tableType];
  if (!path) return;
  routeTo(path, row);
}

/** 提交按钮 */
function submitForm(obj) {
  if (obj.form.id != null) {
    updateDpModel({ ...obj.form, documentId: queryParams.value.documentId })
      .then((response) => {
        updateDpModelColumn(obj.tableData)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            handleQueryClick();
          })
          .catch((error) => {
            myFormDialogRef.value?.stopLoading();
          });
      })
      .catch((error) => {
        myFormDialogRef.value?.stopLoading();
      });
  } else {
    addDpModel({ ...obj.form, documentId: queryParams.value.documentId })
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
            handleQueryClick();
          })
          .catch((dpModelColumnError) => {
            myFormDialogRef.value?.stopLoading();
          });
      })
      .catch((error) => {
        console.error("新增失败:", error);
        myFormDialogRef.value?.stopLoading();
      });
  }
}

/** 解绑按钮操作 */
function handleDelete(row) {
  const _IDs = row.id || ids.value;
  proxy.$modal
    .confirm('是否确认解绑逻辑模型编号为"' + _IDs + '"的绑定关系？')
    .then(function () {
      return unbindDocument(_IDs);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("解绑成功");
    })
    .catch(() => {});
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
          menuPath: getActiveMenuPath(route),
        },
      });
    }
  }
}

// 初始化：按 queryType 决定传哪个参数，其余清空
handleQueryClick();
getDeptTree();

// 监听查询条件变化，自动刷新
watch(
  () => [props.queryType, props.queryValue, route.query.id],
  () => {
    handleQueryClick();
  }
);
</script>

<style scoped lang="scss">
.flex-center {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
}
.flex-column {
  display: flex;
  flex-direction: column;
}
.flex-column-gap {
  gap: var(--qt-space-1);
}
::v-deep {
  .selectlist .el-tag.el-tag--info {
    background: #f3f8ff !important;
    border: 0px solid #6ba7ff !important;
    color: var(--qt-primary) !important;
  }
}
</style>
