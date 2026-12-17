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
  <el-dialog
    :title="title"
    v-model="visible"
    class="medium-dialog max-dialogs-status0"
    draggable
    width="90%"
  >
    <div class="flex-row">
      <!-- tree on left -->
      <div class="left-col">
        <QtTree
          preset="simple"
          :deptOptions="deptOptions"
          leftWidth="260"
          placeholder="请输入标准数据元类目"
          @node-click="handleNodeClick"
          ref="DeptTreeRef"
          style="height: 650px"
        />
      </div>

      <!-- divider -->
      <div class="divider"></div>

      <!-- Right table + pagination -->
      <div class="content-col" v-loading="loading">
        <!-- table -->
        <el-table
          :data="dpDataElemList"
          stripe
          @row-click="handleRowClick"
          :highlight-current-row="true"
          ref="tableRef"
          border
          height="62vh"
        >
          <el-table-column
            v-if="getColumnVisibility(0)"
            label="编号"
            align="left"
            prop="id"
            width="80"
          />
          <el-table-column
            v-if="getColumnVisibility(1)"
            label="中文名称"
            :show-overflow-tooltip="{ effect: 'light' }"
            width="80"
            align="left"
            prop="name"
          >
            <template #default="scope">{{ scope.row.name || "-" }}</template>
          </el-table-column>
          <el-table-column
            v-if="getColumnVisibility(2)"
            label="英文名称"
            :show-overflow-tooltip="{ effect: 'light' }"
            width="80"
            align="left"
            prop="engName"
          >
            <template #default="scope">{{ scope.row.engName || "-" }}</template>
          </el-table-column>
          <el-table-column
            v-if="getColumnVisibility(3)"
            label="类型"
            align="left"
            prop="type"
          >
            <template #default="scope">{{ typeFormat(scope.row) }}</template>
          </el-table-column>
          <el-table-column
            v-if="getColumnVisibility(6)"
            width="140"
            label="元描述"
            align="left"
            prop="description"
            :show-overflow-tooltip="{ effect: 'light' }"
          >
            <template #default="scope">{{
              scope.row.description || "-"
            }}</template>
          </el-table-column>
          <el-table-column
            label="操作"
            align="center"
            class-name="small-padding fixed-width"
            fixed="right"
            width="240"
          >
            <template #default="scope">
              <el-button
                link
                type="primary"
                icon="view"
                @click="showDialog(scope.row)"
                v-hasPermi="['dp:dataElem:edit']"
                >查看
              </el-button>
            </template>
          </el-table-column>
          <!--          <template #empty>-->
          <!--            <div class="emptyBg">-->
          <!--              <img-->
          <!--                src="../../../../../../../../assets/common/images/empty-state/empty-nodata.png"-->
          <!--                alt=""-->
          <!--              />-->
          <!--              <p>无数据</p>-->
          <!--            </div>-->
          <!--          </template>-->
          <template #empty>
            <div class="emptyBg">
              <img
                src="@/assets/common/images/empty-state/empty-nodata.png"
                alt=""
              />
              <p>暂无记录</p>
            </div>
          </template>
        </el-table>
        <!-- 分页 -->
        <div
          class="pagination-wrapper"
          style="margin-top: 10px; text-align: right"
        >
          <pagination
            :total="total"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            @pagination="getList"
          />
        </div>
      </div>
    </div>

    <!-- bottom button -->
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel">取 消</el-button>
        <el-button
          type="primary"
          @click="handleConfirm"
          :disabled="!selectedRow"
          :loading="loading"
        >
          保 存
        </el-button>
      </div>
    </template>
    <CodeValueInput ref="dialogRef" @confirm="handleConfirm" />
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from "vue";
const emit = defineEmits(["confirm"]);
import { listDpDataElem } from "@/api/dp/dataElem/dataElem.js";
import { listDpDataElemCode } from "@/api/dp/dataElem/dataElem.js";
import { deptUserTree } from "@/api/system/system/user.js";
import { listAttDataElemCat } from "@/api/att/cat/dataElemCat/dataElemCat.js";
const { proxy } = getCurrentInstance();
const { dp_data_elem_code_type } = proxy.useDict("dp_data_elem_code_type");
import CodeValueInput from "./dataElemDetail.vue";
const deptOptions = ref(undefined);
const leftWidth = ref(240); // Initial left width
const isResizing = ref(false); // Determine whether dragging is in progress
let startX = 0; // Initial position when mouse is pressed // Initial left width
/** type dictionary translation */
function typeFormat(row) {
  return proxy.selectDictLabel(dp_data_elem_code_type.value, row.type);
}

const dpDataElemList = ref([]);
const dpDataElemRuleRelList = ref([]);

// Show hidden information
const columns = ref([
  { key: 1, label: "中文名称", visible: true },
  { key: 2, label: "英文名称", visible: true },
  { key: 3, label: "类型", visible: true },
  { key: 4, label: "标准数据元类目", visible: true },
  { key: 5, label: "当前状态", visible: true },
  { key: 6, label: "元描述", visible: true },
]);
const dialogRef = ref();
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
function showDialog(row) {
  dialogRef.value.openDialog(row);
}
const getColumnVisibility = (key) => {
  const column = columns.value.find((col) => col.key === key);
  // 如果没有找到对应列配置，默认显示
  if (!column) return true;
  // 如果找到对应列配置，根据visible属性来控制显示
  return column.visible;
};

const open = ref(false);
const loading = ref(true);
const ids = ref([]);
const checkedDpDataElemRuleRel = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const data = reactive({
  form: { status: "0" },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    engName: null,
    catCode: null,
    type: 2,
  },
});

const { queryParams, form } = toRefs(data);
const managerOptions = ref([]);
/** Query data element list */
function getList() {
  loading.value = true;
  listDpDataElem(queryParams.value).then((response) => {
    dpDataElemList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
  deptUserTree().then((response) => {
    managerOptions.value = response.data;
  });
}
// tree component pass value
function handleNodeClick(data) {
  // DeptTree 对一级节点 emit 原始 data，对子节点 emit 包装对象 {type,payload,parent,...}
  const raw = data && data.payload ? data.payload : data;
  // 根节点字段是 value（空字符串代表无过滤），子节点字段是 code
  queryParams.value.catCode = raw?.code ?? raw?.value ?? "";
  handleQuery();
}

// form reset
function reset() {
  form.value = {
    id: null,
    code: null,
    name: null,
    engName: null,
    catCode: null,
    type: "1",
    personCharge: null,
    contactNumber: null,
    columnType: null,
    status: "0",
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
  dpDataElemRuleRelList.value = [];
  proxy.resetForm("dpDataElemRef");
}

const DeptTreeRef = ref(null);
/** reset button action */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  queryParams.value.catCode = "";
  queryParams.value.pageNum = 1;
  selectedRow.value = null;
  reset();
  proxy.resetForm("queryRef");
}

function getDeptTree() {
  listAttDataElemCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "标准数据元类目",
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
}

const visible = ref(false);
/**
 * Open pop-up window
 * @param {String} dialogTitle pop-up window title
 */
function openDialog(dialogTitle = "选择数据") {
  title.value = dialogTitle;
  visible.value = true;
  getDeptTree();
  getList();
}
const selectedRow = ref(null);
const tableRef = ref(null);
function handleRowClick(row) {
  selectedRow.value = row;
  if (tableRef.value) {
    tableRef.value.setCurrentRow(row); // Highlight
  }
  console.log("选中行数据:", row);
}
/**
 * Cancel
 */
function handleCancel() {
  visible.value = false;
  if (tableRef.value) {
    tableRef.value.setCurrentRow(null); // Clear selected row highlighting in table
  }
  resetQuery();
}
async function ElemCode(id) {
  if (id === -1) {
    return [];
  }
  loading.value = true;
  try {
    const response = await listDpDataElemCode({
      pageNum: 1,
      pageSize: 999,
      id,
    });
    return response.data.rows || [];
  } catch (error) {
    console.error("请求失败", error);
    return [];
  } finally {
    loading.value = false;
  }
}

/**
 * save
 */
async function handleConfirm() {
  if (!selectedRow.value) {
    proxy.$modal.msgWarning("请选择一条记录");
    return;
  }
  // const list = await ElemCode(selectedRow.value.id);
  emit("confirm", selectedRow.value);
  resetQuery();
  visible.value = false;
}

defineExpose({ openDialog });
</script>
<style scoped lang="scss">
.flex-row {
  display: flex;
  height: 71vh;
}

.left-col {
  width: 250px;
  overflow-y: auto;
}

.divider {
  width: 1px;
  background-color: var(--qt-divider-color);
  margin: 0 var(--qt-space-5);
  height: 700px;
}

.content-col {
  margin-top: 50px;
  flex: 1;
  display: flex;
  flex-direction: column;
  padding-right: var(--qt-space-5);
}

.el-table {
  flex: none;
  /* Do not occupy the parent container */
}

.pagination-wrapper {
  margin-top: 10px;
  text-align: right;
}

.emptyBg {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--qt-space-5);
  color: var(--qt-text-secondary);
}
</style>
