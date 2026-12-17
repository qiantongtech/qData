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
    <qt-guide-tip tip-id="dp/dpDataElem.list" />
    <el-container>
      <qt-tree
        :deptOptions="deptOptions"
        :leftWidth="leftWidth"
        :placeholder="'请输入标准数据元类目'"
        @node-click="handleNodeClick"
        ref="DeptTreeRef"
      />
      <el-main class="main-content">
        <qt-wrap :columns="tableStore.columns" :tableRef="tableRef">
          <template #search>
            <qt-search-bar
              v-bind="searchStore"
              :params="tableStore.params"
              @query="handleQueryClick"
              @reset="handleResetQueryClick"
            />
          </template>
          <template #actions-data>
            <el-button
              type="primary"
              plain
              @click="handleAdd"
              v-hasPermi="['dp:dataElem:add']"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i>新增
            </el-button>
            <el-button
              type="info"
              plain
              icon="Upload"
              @click="handleImport"
              v-hasPermi="['dp:dataElem:export']"
              @mousedown="(e) => e.preventDefault()"
            >
              导入
            </el-button>
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #status="{ row }">
              <el-switch
                v-model="row.status"
                active-value="1"
                inactive-value="0"
                @change="(e) => handleStatusChange(row)"
              />
            </template>
            <template #action="{ row }">
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(row)"
                v-hasPermi="['dp:dataElem:edit']"
                >详情</el-button
              >
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(row)"
                v-hasPermi="['dp:dataElem:edit']"
                >修改</el-button
              >
              <el-button
                link
                type="danger"
                icon="Delete"
                @click="handleDelete(row)"
                :disabled="row.status == 1"
                v-hasPermi="['dp:dataElem:remove']"
                >删除</el-button
              >
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <Add
      ref="dataElementFormRef"
      defaultType="2"
      :appendTo="$refs['app-container']"
      @submitSuccess="handleSubmitSuccess"
      @cancel="handleCancel"
    />
    <!-- 补充完整的导入对话框 -->
    <el-dialog
      :title="upload.title"
      v-model="upload.open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-upload
        ref="uploadRef"
        :limit="1"
        accept=".xlsx, .xls"
        :headers="upload.headers"
        :action="upload.url + '?updateSupport=' + upload.updateSupport"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :auto-upload="false"
        drag
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <div class="el-upload__tip">
              <el-checkbox
                v-model="upload.updateSupport"
              />是否更新已经存在的数据元数据
            </div>
            <span>仅允许导入xls、xlsx格式文件。</span>
            <el-link
              type="primary"
              :underline="false"
              style="font-size: 12px; vertical-align: baseline"
              @click="importTemplate"
              >下载模板</el-link
            >
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="upload.open = false">取 消</el-button>
          <el-button type="primary" @click="submitFileForm">确 定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DpDataElem">
import { getToken } from "@/utils/auth.js";
import { reactive, ref, getCurrentInstance, toValue } from "vue";
import Add from "./components/add.vue";
import {
  listDpDataElem,
  getDpDataElem,
  delDpDataElem,
  updateStatusDpDataElem,
} from "@/api/dp/dataElem/dataElem";
import { deptUserTree } from "@/api/system/system/user.js";
import { listAttDataElemCat } from "@/api/att/cat/dataElemCat/dataElemCat";
import { listDpDocument } from "@/api/dp/document/document.js";

const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "column_type",
  "sys_disable",
  "dp_data_elem_code_type",
  "dp_document_type"
);
const deptOptions = ref(undefined);
const leftWidth = ref(280); // 初始左侧宽度
const tableRef = ref(null);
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
  url: import.meta.env.VITE_APP_BASE_API + "/dp/dataElem/importData",
});
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: function (rows) {
        console.log("选中行：", rows);
        store.rows = rows;
      },
      honRowDblclick: handleDetail,
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true, align: "left" },
    {
      label: "中文名称",
      prop: "name",
      align: "left",
      width: 240,
      showOverflowTooltip: { effect: "light" },
      link: {
        external: handleDetail,
      },
    },
    {
      label: "英文名称",
      prop: "engName",
      align: "left",
      width: 240,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "描述",
      prop: "description",
      align: "left",
      width: 240,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "标准数据元类目",
      prop: "catName",
      align: "left",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "类型",
      prop: "type",
      width: 100,
      dict: "dp_data_elem_code_type",
      tip: {
        content: `
            数据元：表示一个具体的数值字段，如“水位”、“年龄”<br/>
            代码表：表示一组枚举值，如“性别”（男/女）、“预警等级”（初级/中级/高级）
        `,
        custom: true,
      },
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      minWidth: 90,
      tip: {
        content: "启用后可被其他模块引用",
      },
    },
    {
      label: "创建人",
      prop: "createBy",

      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 160,
    },
    { label: "操作", width: 250, fixed: "right", slot: "action" },
  ],
  func: listDpDataElem,
  params: {
    catCode: null,
    type: "2",
  },
});
const searchStore = reactive({
  items: [
    {
      label: "中文名称",
      prop: "name",
      align: "left",
      component: { is: "input" },
    },
    { label: "英文名称", prop: "engName", component: { is: "input" } },
  ],
  config: {
    form: { labelWidth: "75px" },
  },
});
let secondLevelDocs = ref([]);
const btnloading = ref(false); // 🔹 loading 状态

const ids = ref([]);
const router = useRouter();
const loading = ref(false);

const managerOptions = ref([]);
const dataElementFormRef = ref(null);

// Function to fetch manager options
function getManagerOptions() {
  deptUserTree().then((response) => {
    managerOptions.value = response.data;
  });
}

/** 取消按钮 */
function handleCancel() {}

function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  handleQuery();
}
/** 搜索按钮操作 */
function handleQuery() {
  tableStore.params.pageNum = 1;
  handleQueryClick();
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
/** 新增按钮操作 */
function handleAdd() {
  dataElementFormRef.value?.open("新增代码表", {});
}

function handleUpdate(row) {
  getDpDataElem(row.id).then((response) => {
    let initialData = { ...response.data };
    if (initialData.personCharge != null || initialData.personCharge == "0") {
      initialData.personCharge = Number(initialData.personCharge);
    }
    if (initialData.documentId == -1 || initialData.documentId === "") {
      initialData.documentId = null;
    }
    if (initialData.documentType != null && initialData.documentType !== "") {
      initialData.documentType = String(initialData.documentType);
    }
    if (initialData.documentId != null && initialData.documentId !== "") {
      initialData.documentId = Number(initialData.documentId);
    }
    dataElementFormRef.value?.open("修改代码表", initialData);
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  if (row.type == 1) {
    routeTo("/dm/dataElem/column/detail", row);
  } else {
    routeTo("/dm/dataElem/dict/detail", row);
  }
}

/** 提交成功后的回调 */
function handleSubmitSuccess() {
  handleQueryClick();
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm('是否确认删除代码表编号为"' + _ids + '"的数据项？')
    .then(function () {
      return delDpDataElem(_ids);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}
/** 启用禁用开关 */
function handleStatusChange(row) {
  if (!row.name) return;
  const text = row.status == "1" ? "启用" : "禁用";
  proxy.$modal
    .confirm('确认要"' + text + '","' + row.name + '"代码表吗？')
    .then(function () {
      updateStatusDpDataElem(row.id, row.status).then((response) => {
        proxy.$modal.msgSuccess("操作成功");
        handleQueryClick();
      });
    })
    .catch(function () {
      row.status = row.status === "1" ? "0" : "1";
    });
}
/** ---------------- 导入相关操作 -----------------**/
/** 导入按钮操作 */
function handleImport() {
  upload.title = "代码表导入";
  upload.open = true;
}

/** 下载模板操作 */
function importTemplate() {
  proxy.download(
    "dp/dataElem/importTemplate",
    {},
    `dpDataElem_template_${new Date().getTime()}.xlsx`
  );
}

/** 提交上传文件 */
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

/**文件上传中处理 */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
};

/** 文件上传成功处理 */
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert(
    "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
      response.msg +
      "</div>",
    "导入结果",
    { dangerouslyUseHTMLString: true }
  );
  handleQueryClick();
};
/** ---------------------------------**/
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
getManagerOptions(); // Fetch manager options
function handleQueryClick() {
  tableRef.value && tableRef.value.getList();
}
let DeptTreeRef = ref(null);
function handleResetQueryClick() {
  proxy.resetForm("queryRef");
  tableRef.value.resetQuery();
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
}
</script>
