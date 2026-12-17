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
    <qt-guide-tip tip-id="att/attAuditRule.list" />

    <el-container>
      <qt-tree
        :deptOptions="processedData"
        :leftWidth="leftWidth"
        :placeholder="td('att.common.ruleCategoryPlaceholder')"
        @node-click="handleNodeClick"
        ref="DeptTreeRef"
        :default-expand="true"
      />

      <el-main>
        <qt-wrap
          :table-ref="listTableRef"
          :columns="columns"
          v-model:show-search="showSearch"
        >
          <template #search>
            <qt-search-bar class="rule-search" :params="queryParams" @query="handleQuery" @reset="resetQuery">
              <template #fields>
                <el-form-item prop="name" :label="td('att.common.ruleName')" :label-position="labelPosition">
                  <el-input
                    v-model.trim="queryParams.name"
                    :placeholder="td('att.common.ruleNamePlaceholder')"
                    clearable
                    @keyup.enter="handleQuery"
                  />
                </el-form-item>
                <el-form-item :label="td('att.auditRule.table.qualityDim')" :label-position="labelPosition">
                  <el-select
                    :model-value="queryParams.qualityDim"
                    :placeholder="td('att.common.qualityDimPlaceholder')"
                    clearable
                    @change="handleDimensionChange"
                  >
                    <el-option v-for="item in dimensions" :key="item.id" :label="item.name" :value="item.id" />
                  </el-select>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>
            <span class="rule-hint">{{ td('att.auditRule.listHint') }}</span>
          </template>
          <qt-table
            :columns="columns"
            ref="listTableRef"
            stripe
            :data="attAuditRuleList"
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

            <template #empty>
              <div class="empty-bg">
                <span class="empty-bg-image" aria-hidden="true"></span>
                <p>{{td('common.noData')}}</p>
              </div>
            </template>

            <template #dictQualityDim="{ row }">
              <qt-dict-tag :options="att_rule_audit_q_dimension" :value="row.qualityDim" />
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>
    <!-- Add or modify audit rule dialog box -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header="{ close, titleId, titleClass }">
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="attAuditRuleRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        @submit.prevent
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('att.common.ruleName')" prop="name">
              <el-input v-model="form.name" :placeholder="td('common.form.namePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('att.common.code')" prop="code" :label-position="labelPosition">
              <el-input v-model="form.code" :placeholder="td('att.auditRule.form.codePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('att.auditRule.table.qualityDim')" prop="qualityDim" :label-position="labelPosition">
              <el-select v-model="form.qualityDim" :placeholder="td('att.common.qualityDimPlaceholder')">
                <el-option
                  v-for="dict in att_rule_audit_q_dimension"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                ></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('att.common.useCase')" prop="useCase" :label-position="labelPosition">
              <el-input
                type="textarea"
                v-model="form.useCase"
                :placeholder="td('att.common.useCasePlaceholder')"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('att.common.example')" prop="example" :label-position="labelPosition">
              <el-input
                type="textarea"
                v-model="form.example"
                :placeholder="td('att.common.examplePlaceholder')"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item :label="td('common.texts.description')" prop="description" :label-position="labelPosition">
              <el-input
                type="textarea"
                v-model="form.description"
                :placeholder="td('att.auditRule.form.descriptionPlaceholder')"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="default" @click="cancel">{{ td('common.button.cancel') }}</el-button>
          <el-button
            type="primary"
            size="default"
            :loading="submitLoading"
            @click="submitForm"
          >{{ td('common.button.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AuditRule">
import {
  listAttAuditRule,
  getAttAuditRule,
  delAttAuditRule,
  addAttAuditRule,
  updateAttAuditRule,
} from "@/api/att/rule/auditRule";
import { getToken } from "@/utils/auth.js";

import { computed } from "vue";

import QtTree from "@/components/QtTree";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { att_rule_audit_type, att_rule_level, att_rule_audit_q_dimension } =
  proxy.useDict(
    "att_rule_audit_type",
    "att_rule_level",
    "att_rule_audit_q_dimension"
  );
const leftWidth = ref(220); // Initial left width
const isResizing = ref(false); // Determine whether dragging is in progress
let startX = 0; // Initial position when mouse is pressed // Initial left width
let Materialization = ref(false);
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
};
const processedData = computed(() => {
  return [
    {
      name: td('att.auditRule.treeRootName'),
      id: "",
      children: Array.isArray(att_rule_audit_q_dimension.value)
        ? att_rule_audit_q_dimension.value.map((item) => ({
            name: item.label,
            id: item.value,
            validFlag: true,
          }))
        : [],
    },
  ];
});
const attAuditRuleList = ref([]);
const dimensions = computed(() => processedData.value[0].children);

function handleDimensionChange(id) {
  DeptTreeRef.value?.setCurrentKey(id || null);
  handleNodeClick({ id: id || "" });
}

function handleNodeClick(data) {
  queryParams.value.qualityDim = data.id;
  queryParams.value.pageNum = 1;
  handleQuery();
}
// Show hidden information
const columns = computed(() => reactive([
  {
    label: unref(td)('common.texts.number'),
    align: "left",
    prop: "code",
    width: 80,
    formatter: formatTableCell,
    minWidth: 80,
  },
  {
    label: unref(td)('att.auditRule.table.name'),
    align: "left",
    prop: "name",
    showOverflowTooltip: { effect: 'light' },
    width: 170,
    formatter: formatTableCell,
    minWidth: 170,
  },
  {
    label: unref(td)('att.auditRule.table.qualityDim'),
    align: "left",
    columnKey: "qualityDim",
    showOverflowTooltip: { effect: 'light' },
    width: 120,
    slot: "dictQualityDim",
    minWidth: 120,
  },
  {
    showOverflowTooltip: { effect: 'light' },
    label: unref(td)('common.texts.description'),
    align: "left",
    prop: "description",
    formatter: formatTableCell,
    minWidth: 190,
  },
  {
    label: unref(td)('att.auditRule.table.useCase'),
    align: "left",
    prop: "useCase",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 190,
  },
  {
    label: unref(td)('att.auditRule.table.example'),
    align: "left",
    prop: "example",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 190,
  }
]));

const open = ref(false);
const openDetail = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const total = ref(0);
const title = ref("");
const defaultSort = ref({ prop: "createTime", order: "desc" });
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
  url: import.meta.env.VITE_APP_BASE_API + "/att/auditRule/importData",
});

const data = reactive({
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    name: null,
    qualityDim: "",
  },
  rules: {
    name: [{ required: true, message: td('att.common.ruleNameRequired'), trigger: "blur" }],
    qualityDim: [
      { required: true, message: td('att.auditRule.qualityDimRequired'), trigger: "change" },
    ],
    // type: [{ required: true, message: td('att.common.ruleTypeRequired'), trigger: 'change' }],
    code: [{ required: true, message: td('att.common.codeRequired'), trigger: "change" }],
    // level: [{ required: true, message: 'Rule level cannot be empty', trigger: 'change' }]
  },
});

const { queryParams, form, rules } = toRefs(data);

/** Query the list of audit rules */
function getList() {
  loading.value = true;
  listAttAuditRule({ ...queryParams.value, validFlag: 1 }).then((response) => {
    attAuditRuleList.value = response.data.rows;
    total.value = response.data.total;
    loading.value = false;
  });
}

// Cancel button
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// form reset
function reset() {
  form.value = {
    id: null,
    name: null,
    qualityDim: null,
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
    type: "5",
    level: "1",
  };
  proxy.resetForm("attAuditRuleRef");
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
  queryParams.value.qualityDim = "";
  queryParams.value.pageNum = 1;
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
  queryParams.value.orderByColumn = column.prop;
  queryParams.value.isAsc = column.order;
  getList();
}

/** Add button operation */
function handleAdd() {
  reset();
  form.value.qualityDim = queryParams.value.qualityDim;
  form.value.type = "5";
  form.value.level = "1";
  open.value = true;
  title.value = td('att.auditRule.title.add');
}

/** Modify button actions */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  getAttAuditRule(_id).then((response) => {
    //Filter out createTime
    delete response.data.createTime;
    delete response.data.updateTime;
    form.value = response.data;
    open.value = true;
    title.value = td('att.auditRule.title.edit');
  });
}

/** Detail button operation */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getAttAuditRule(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = td('att.auditRule.title.detail');
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["attAuditRuleRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateAttAuditRule(form.value)
          .then((response) => {
            submitLoading.value = false;
            proxy.$modal.msgSuccess(td('common.message.editSuccess'));
            open.value = false;
            getList();
          })
          .catch((error) => {
            submitLoading.value = false;
          });
      } else {
        addAttAuditRule(form.value)
          .then((response) => {
            submitLoading.value = false;
            proxy.$modal.msgSuccess(td('common.message.addSuccess'));
            open.value = false;
            getList();
          })
          .catch((error) => {
            submitLoading.value = false;
          });
      }
    } else {
      submitLoading.value = false;
    }
  });
}

/** Delete button action */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm(td('att.auditRule.deleteConfirm', '', { ids: _ids }))
    .then(function () {
      return delAttAuditRule(_ids);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
    })
    .catch(() => {});
}

/** Export button action */
function handleExport() {
  proxy.download(
    "att/auditRule/export",
    {
      ...queryParams.value,
    },
    `attAuditRule_${new Date().getTime()}.xlsx`
  );
}

/** ---------------- Import related operations ------------------**/
/** Import button actions */
function handleImport() {
  upload.title = td('att.auditRule.importTitle');
  upload.open = true;
}

/** Download template operation */
function importTemplate() {
  proxy.download(
    "system/user/importTemplate",
    {},
    `attAuditRule_template_${new Date().getTime()}.xlsx`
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
    td('att.common.importResult'),
    { dangerouslyUseHTMLString: true }
  );
  getList();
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

getList();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}
</script>

<style scoped lang="scss">
.app-container {
  margin: 8px 10px;
}

.el-main {
  padding: 0;
}

:deep(.qt-wrap--search) {
  padding: 10px 12px 0;
  margin-bottom: 8px;
}

:deep(.qt-wrap--content.full) {
  padding: 8px 12px;
}

:deep(.qt-wrap--actions) {
  margin-bottom: 8px;
}

.rule-hint {
  margin-right: 12px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
  line-height: 1.5;
}

.rule-search {
  .el-input,
  .el-select {
    width: 200px;
  }
  :deep(.el-form-item) {
    margin: 0 14px 10px 0;
  }
  :deep(.search-btns) {
    margin-right: 0;
  }
}
</style>
