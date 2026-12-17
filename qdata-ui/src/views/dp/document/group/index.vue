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
    <el-container style="90%">
      <qt-tree
        :deptOptions="deptOptions"
        :leftWidth="leftWidth"
        :placeholder="td('dp.document.selectStandardCategory')"
        @node-click="handleNodeClick"
      />

      <el-main>
        <qt-wrap
          :table-ref="listTableRef"
          :columns="columns"
          v-model:show-search="showSearch"
        >
          <template #search>
            <qt-search-bar
              :params="queryParams"
              ref="queryRef"
              :config="{ form: { class: 'btn-style' } }"
              @query="handleQuery"
              @reset="resetQuery"
            >
              <template #fields>
                <el-form-item :label="td('dp.document.standardCode')" prop="code">
                  <el-input
                    class="el-form-input-width"
                    v-model="queryParams.code"
                    :placeholder="td('dp.document.standardCodePlaceholder')"
                    clearable
                    @keyup.enter="handleQuery"
                  />
                </el-form-item>
                <el-form-item :label="td('dp.document.standardName')" prop="name">
                  <el-input
                    class="el-form-input-width"
                    v-model="queryParams.name"
                    :placeholder="td('dp.document.standardNamePlaceholder')"
                    clearable
                    @keyup.enter="handleQuery"
                  />
                </el-form-item>
                <el-form-item :label="td('dp.document.standardStatus')" prop="status">
                  <el-select
                    class="el-form-input-width"
                    v-model="queryParams.status"
                    :placeholder="td('dp.document.standardStatusPlaceholder')"
                  >
                    <el-option
                      v-for="dict in dp_document_status"
                      :key="dict.value"
                      :label="dict.label"
                      :value="dict.value"
                    ></el-option>
                  </el-select>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>
            <el-button
              type="primary"
              plain
              @click="handleAdd"
              @mousedown="(e) => e.preventDefault()"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i>{{ td('dp.common.add') }}
            </el-button>
          </template>
          <qt-table
            :columns="columns"
            ref="listTableRef"
            stripe
            :data="dpDataElemList"
            @selection-change="handleSelectionChange"
            :default-sort="defaultSort"
            @sort-change="handleSortChange"
            :refresh="getList"
            :loading="loading"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :total="total"
            @pagination="getList"
          >
            <template #name="{ row }">
              <el-link
                type="primary"
                :underline="false"
                @click="handleDetail(row)"
              >{{ row.name || "-" }}</el-link>
            </template>
            <template #actions="scope">
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(scope.row)"
              >{{ td('dp.common.details') }}
              </el-button>
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(scope.row)"
              >{{ td('dp.common.edit') }}
              </el-button>
              <el-popover placement="bottom" :width="150" trigger="click">
                <template #reference>
                  <el-button link type="primary" icon="ArrowDown">{{ td('dp.document.more') }}</el-button>
                </template>
                <div style="width: 100px" class="butgdlist">
                  <el-button
                    link
                    style="padding-left: 14px"
                    type="primary"
                    icon="View"
                    @click="handleFilePreview(scope.row.fileUrl, scope.row.fileName)"
                    :disabled="!scope.row.fileUrl"
                  >{{ td('dp.document.previewBtn') }}</el-button>
                  <el-button
                    link
                    type="primary"
                    icon="Download"
                    :disabled="!scope.row.fileUrl"
                    @click="handleDownload(scope.row)"
                  >{{ td('dp.document.downloadBtn') }}</el-button>

                  <el-button
                    link
                    type="danger"
                    icon="Delete"
                    @click="handleDelete(scope.row)"
                  >{{ td('dp.common.delete') }}
                  </el-button>
                </div>
              </el-popover>
            </template>
            <template #empty>
              <div class="empty-bg">
                <span class="empty-bg-image" aria-hidden="true"></span>
                <p>{{td('common.noData')}}</p>
              </div>
            </template>

            <template #dictStatus="{ row }">
              <qt-dict-tag :options="dp_document_status" :value="row.status" />
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <!-- Standard pop-up window -->
    <StandardModal ref="standardModalRef" @update-success="handleQuery" />
  </div>
</template>

<script setup name="DpGroup">
import QtTree from "@/components/QtTree";
import {
  listDpDocument,
  getDpDocument,
  delDpDocument,
  addDpDocument,
  updateDpDocument,
  listAttDocumentCat,
} from "@/api/dp/document/document";
import StandardModal from "../components/add";
import { deptUserTree } from "@/api/system/system/user.js";
import handleFilePreview from "@/utils/filePreview.js";
import { getToken } from "@/utils/auth.js";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { column_type, sys_disable, dp_document_status } = proxy.useDict(
  "column_type",
  "sys_disable",
  "dp_document_status"
);
const deptOptions = ref(undefined);
const leftWidth = ref(300); // Initial left width
const isResizing = ref(false); // Determine whether dragging is in progress
let startX = 0; // Initial position when mouse is pressed // Initial left width

const dpDataElemList = ref([]);
const dpDataElemRuleRelList = ref([]);

// Show hidden information
const columns = computed(() => reactive([
  {
    label: unref(td)('common.texts.number'),
    align: "left",
    prop: "id",
    width: 60,
    sortable: true,
    minWidth: 60,
  },
  {
    label: unref(td)('dp.document.standardName'),
    showOverflowTooltip: { effect: 'light' },
    align: "left",
    prop: "name",
    slot: "name",
    width: 120,
    formatter: formatTableCell,
    minWidth: 120,
  },
  {
    label: unref(td)('dp.document.standardCode'),
    showOverflowTooltip: { effect: 'light' },
    align: "left",
    prop: "code",
    width: 120,
    formatter: formatTableCell,
    minWidth: 120,
  },
  {
    width: 240,
    label: unref(td)('common.texts.description'),
    align: "left",
    prop: "description",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 240,
  },
  {
    label: unref(td)('dp.document.standardCategory'),
    showOverflowTooltip: { effect: 'light' },
    align: "left",
    prop: "catName",
    width: 140,
    formatter: formatTableCell,
    minWidth: 140,
  },
  {
    label: unref(td)('common.texts.createdBy'),
    showOverflowTooltip: { effect: 'light' },
    align: "left",
    prop: "createBy",
    width: 100,
    formatter: formatTableCell,
    minWidth: 100,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "left",
    prop: "createTime",
    width: 150,
    sortable: true,
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 150,
  },
  {
    label: unref(td)('dp.document.standardStatus'),
    align: "left",
    columnKey: "status",
    width: 120,
    slot: "dictStatus",
    minWidth: 120,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "left",
    prop: "remark",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 200,
    slot: "actions",
    minWidth: 200,
  }
]));
/** Preview file */
function handlePreview(row) {
  if (!row.fileUrl) {
    proxy.$message.warning(td('dp.document.previewNotAvailable'));
    return;
  }
  // Use window.open to open files, supporting pdf, pictures, etc.
  window.open(row.fileUrl, "_blank");
}
const handleDownload = (row) => {
  const baseUrl = import.meta.env.VITE_APP_BASE_API;
  const fullUrl = `${baseUrl}${row.fileUrl.trim()}`; // Remove possible leading and trailing spaces
  const a = document.createElement("a");
  a.href = fullUrl;
  a.download = row.fileName;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
};
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const checkedDpDataElemRuleRel = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const defaultSort = ref({ prop: "create_time", order: "descending" });
const router = useRouter();

/*** User import parameters */
const upload = reactive({
  // Whether to display the pop-up layer (user import)
  open: false,
  // Popup layer title (user imported)
  title: "",
  // Whether to disable uploading
  isUploading: false,
  // Whether to update existing user data
  updateSupport: 0,
  // Set upload request headers
  headers: { Authorization: "Bearer " + getToken() },
  // Upload address
  url: import.meta.env.VITE_APP_BASE_API + "/dp/dataElem/importData",
});

const data = reactive({
  form: { status: "0" },
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    code: null,
    name: null,
    catCode: null,
    type: 4,
  },
  rules: {
    code: [{ required: true, message: td('dp.document.standardCodeRequired'), trigger: "blur" }],
    name: [
      { required: true, message: td('dp.document.standardNameRequired'), trigger: "blur" },
      {
        pattern: /^[a-zA-Z_]+$/,
        message: td('dp.document.standardNamePattern'),
        trigger: "blur",
      },
    ],
    catCode: [{ required: true, message: td('dp.document.standardCategoryRequired'), trigger: "blur" }],
    status: [{ required: true, message: td('dp.document.standardStatusRequired'), trigger: "change" }],
    type: [{ required: true, message: td('dp.document.typeRequired'), trigger: "change" }],
    columnType: [
      { required: true, message: td('dp.document.columnTypeRequired'), trigger: "change" },
    ],
  },
});

const { queryParams, form, rules } = toRefs(data);
const managerOptions = ref([]);
/** Query the group standard list */
function getList() {
  loading.value = true;
  listDpDocument(queryParams.value).then((response) => {
    dpDataElemList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
  deptUserTree().then((response) => {
    managerOptions.value = response.data;
  });
}
function handleChange(value) {
  const selectedManager = managerOptions.value.find(
    (item) => item.userId === form.value.personCharge
  );
  form.value.contactNumber = selectedManager.phonenumber; // Store the complete object into form
}
// Cancel button
function cancel() {
  open.value = false;
  reset();
}
function handleNodeClick(data) {
  queryParams.value.catCode = data.code;
  handleQuery();
}
const startResize = (event) => {
  isResizing.value = true;
  startX = event.clientX;
  document.addEventListener("mousemove", updateResize);
  document.addEventListener("mouseup", stopResize);
};
const stopResize = () => {
  isResizing.value = false;
  document.removeEventListener("mousemove", updateResize);
  document.removeEventListener("mouseup", stopResize);
};
const updateResize = (event) => {
  if (isResizing.value) {
    const delta = event.clientX - startX; // Calculate mouse movement distance
    leftWidth.value += delta; // Modify left width
    startX = event.clientX; // Update starting position
    // Use requestAnimationFrame to reduce page redraw frequency
    requestAnimationFrame(() => {});
  }
}; /** Query department drop-down tree structure */
// form reset
function reset() {
  form.value = {
    ID: null,
    code: null,
    name: null,
    catCode: null,
    type: null,
    status: "0",
    issuingAgency: null,
    version: null,
    releaseDate: null,
    implementationDate: null,
    abolitionDate: null,
    standardUrl: null,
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
  proxy.resetForm("dpDocumentRef");
}

/** Search button action */
function handleQuery() {
  queryParams.value.pageNum = 1;
  getList();
}
const DeptTreeRef = ref(null);
/** reset button action */
function resetQuery() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  queryParams.value.catCode = "";
  queryParams.value.pageNum = 1;
  queryParams.value.orderByColumn = defaultSort.value.prop;
  queryParams.value.isAsc = defaultSort.value.order;
  reset();
  proxy.resetForm("queryRef");
  handleQuery();
}

// Multiple selection box selected data
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** Sorting trigger events */
function handleSortChange(column, prop, order) {
  queryParams.value.orderByColumn =
    column.prop == "createTime" ? "create_time" : column.prop;
  queryParams.value.isAsc = column.order;
  getList();
}
function getDeptTree() {
  listAttDocumentCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: td('dp.document.treeRootName'),
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
}
const standardModalRef = ref(null);
/** Add button operation */
function handleAdd() {
  standardModalRef.value.openModal(
    {},
    deptOptions.value,
    queryParams.value.type
  );
}

/** Modify button actions */
function handleUpdate(row) {
  standardModalRef.value.openModal(
    row,
    deptOptions.value,
    queryParams.value.type
  );
}

/** Detail button operation */
function handleDetail(row) {
  routeTo("/dm/document/group/detail", row);
}

/** submit button */
function submitForm() {
  proxy.$refs["dpDataElemRef"].validate((valid) => {
    form.value.type = 1;
    if (valid) {
      if (form.value.id != null) {
        updateDpDocument(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess(td('common.message.editSuccess'));
            open.value = false;
            getList();
          })
          .catch((error) => {});
      } else {
        addDpDocument(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess(td('common.message.addSuccess'));
            open.value = false;
            getList();
          })
          .catch((error) => {});
      }
    }
  });
}

/** Delete button action */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm(td('dp.document.confirmDelete', '', { id: _ids }))
    .then(function () {
      return delDpDocument(_ids);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
    })
    .catch(() => {});
}

/** National standard data rules associated information serial number */
function rowDpDataElemRuleRelIndex({ row, rowIndex }) {
  row.index = rowIndex + 1;
}

/** New button operation for related information of national standard data rules */
function handleaddDpDocumentRuleRel() {
  let obj = {};
  obj.ruleType = "";
  obj.ruleId = "";
  obj.ruleConfig = "";
  obj.remark = "";
  dpDataElemRuleRelList.value.push(obj);
}

/** National Standard Data Rules Related Information Delete Button Operation */
function handleDeleteDpDataElemRuleRel() {
  if (checkedDpDataElemRuleRel.value.length == 0) {
    proxy.$modal.msgWarning(td('dp.document.selectToDeleteWarning'));
  } else {
    const dpDataElemRuleRels = dpDataElemRuleRelList.value;
    const checkedDpDataElemRuleRels = checkedDpDataElemRuleRel.value;
    dpDataElemRuleRelList.value = dpDataElemRuleRels.filter(function (item) {
      return checkedDpDataElemRuleRels.indexOf(item.index) == -1;
    });
  }
}

/** Checkbox selected data */
function handleDpDataElemRuleRelSelectionChange(selection) {
  checkedDpDataElemRuleRel.value = selection.map((item) => item.index);
}

/** Export button action */
function handleExport() {
  proxy.download(
    "dp/dpDataElem/export",
    {
      ...queryParams.value,
    },
    `dpDataElem_${new Date().getTime()}.xlsx`
  );
}

/** ---------------- Import related operations ------------------**/
/** Import button actions */
function handleImport() {
  upload.title = td('dp.document.importTitle');
  upload.open = true;
}

/** Download template operation */
function importTemplate() {
  proxy.download(
    "system/user/importTemplate",
    {},
    `dpDataElem_template_${new Date().getTime()}.xlsx`
  );
}

/** Submit upload file */
function submitFileForm() {
  proxy.$refs["uploadRef"].submit();
}

/**File upload is being processed */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
};

/** File upload successfully processed */
const handleFileSuccess = (response, file, fileList) => {
  upload.open = false;
  upload.isUploading = false;
  proxy.$refs["uploadRef"].handleRemove(file);
  proxy.$alert(
    "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
      response.msg +
      "</div>",
    td('dp.document.importResult'),
    { dangerouslyUseHTMLString: true }
  );
  getList();
};

/** Enable disable switch */
function handleStatusChange(id, row, e) {
  const text = e === "1" ? td('dp.document.enableText') : td('dp.document.disableText');
  proxy.$modal
    .confirm(td('dp.document.confirmStatusChange', '', { text, name: row.name }))
    .then(function () {
      updateStatusDpDataElem(id, row.status).then((response) => {
        proxy.$modal.msgSuccess(td('common.message.operationSuccess'));
      });
    })
    .catch(function () {
      row.status = row.status === "1" ? "0" : "1";
    });
}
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
queryParams.value.orderByColumn = defaultSort.value.prop;
queryParams.value.isAsc = defaultSort.value.order;
getDeptTree();
getList();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}
</script>

<style scoped lang="scss">

  :deep(.selectlist .el-tag.el-tag--info) {
    background: #f3f8ff !important;
    border: 0px solid #6ba7ff !important;
    color: var(--qt-primary) !important;
  }

.app-container {
  margin: 13px 15px;
}

.el-main {
  padding: 2px 0px;
  // box-shadow: 1px 1px 3px rgba(0, 0, 0, .2);
}

//Upload attachment style adjustment

  // .el-upload-list{
  //    display: flex;
  // }
  :deep(.el-upload-list__item) {
    width: 100%;
    height: 25px;
  }

</style>
