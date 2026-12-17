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
    <qt-wrap
      :columns="tableColumns"
      :table-ref="listTableRef"
      v-model:show-search="showSearch"
      :config="{ actions: { table: { columns: false } } }"
    >
      <template #search>
        <qt-search-bar
          :params="queryParams"
          ref="queryForm"
          :config="{ form: { class: 'btn-style' } }"
          @query="handleQuery"
          @reset="resetQuery"
        >
          <template #fields>
            <el-form-item :label="td('common.texts.name')" prop="name" :label-position="labelPosition">
              <el-input
                v-model="queryParams.name"
                :placeholder="td('common.form.namePlaceholder')"
                clearable
                class="el-form-input-width"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.cert.issuer')" prop="issuer" :label-position="labelPosition">
              <el-input
                v-model="queryParams.issuer"
                :placeholder="td('sys.cert.issuerPlaceholder')"
                clearable
                class="el-form-input-width"
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('sys.cert.owner')" prop="possessor" :label-position="labelPosition">
              <el-input
                v-model="queryParams.possessor"
                :placeholder="td('sys.cert.ownerPlaceholder')"
                class="el-form-input-width"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
          </template>
        </qt-search-bar>
      </template>
      <template #actions-data>
        <el-button
          type="primary"
          plain
          icon="plus"
          size="small"
          @click="handleAdd"
          v-hasPermi="['ca:cert:add']"
        >{{ td('common.button.add') }}</el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="listTableRef"
        stripe
        height="60vh"
        :data="certList"
        @selection-change="handleSelectionChange"
        :refresh="getList"
        :loading="loading"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #validTime="scope">
          {{ scope.row.validTime }} {{ td('sys.cert.year') }}
        </template>
        <template #actions="scope">
          <el-button
            link
            type="primary"
            icon="download"
            @click="downloadFiles(scope.row)"
            v-hasPermi="['ca:cert:edit']"
          >{{ td('common.button.download') }}</el-button>
          <el-button
            link
            type="danger"
            style="color: red"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['ca:cert:remove']"
          >{{ td('common.button.delete') }}</el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- Add or modify the certificate dialogue -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        ref="form"
        :model="form"
        :rules="rules"
        label-width="80px"
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('common.texts.name')" prop="name">
              <el-input v-model="form.name" :placeholder="td('common.form.namePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.cert.issueSubject')" prop="issuer" :label-position="labelPosition">
              <el-select
                v-model="form.subjectId"
                :placeholder="td('sys.cert.selectIssueSubject')"
                @change="subjectChange"
                :style="'width:100%'"
              >
                <el-option
                  v-for="item in subjectList"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                >
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.cert.issuer')" prop="issuer">
              <el-input v-model="form.issuer" disabled :placeholder="td('sys.cert.issuerPlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.cert.owner')" prop="possessor">
              <el-input v-model="form.possessor" :placeholder="td('sys.cert.ownerPlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.cert.validPeriod')" prop="validTime" :label-position="labelPosition">
              <el-input
                v-model="form.validTime"
                type="number"
                :max="30"
                :min="1"
                :placeholder="td('sys.cert.validPeriodPlaceholder')"
              >
                <template #append>
                  <el-button>{{ td('sys.cert.year') }}</el-button>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
              <el-input v-model="form.remark" type="textarea" :placeholder="td('sys.cert.inputContent')" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">{{ td('common.button.cancel') }}</el-button>
          <el-button type="primary" :loading="submitLoading" @click="submitForm">{{ td('common.button.confirm') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { listCert, getCert, delCert, addCert, updateCert } from "@/api/system/ca/cert.js";
import useDefaultLang from "@/composables/useDefaultLang";
import {listSubject} from "@/api/system/ca/subject.js";

import JSZip from "jszip";

const { td } = useDefaultLang();
export default {
  name: "Cert",
  setup() {
    return { t };
  },
  data() {
    return {
      // Mask
      loading: true,
      // Selected array
      ids: [],
      // Not Disable by Single
      single: true,
      // Not Disable
      multiple: true,
      // Show search conditions
      showSearch: true,
      // Total number of articles
      total: 0,
      // Body List
      subjectList: [],
      // Certificate Form Data
      certList: [],
      // Popup Layer Title
      title: "",
      // Whether to show the eject layer
      open: false,
      // Submit buttons to avoid repeat clicks
      submitLoading: false,
      // Query parameters
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        subjectId: null,
        subjectName: null,
        certificate: null,
        privateKey: null,
        issuer: null,
        possessor: null,
        validTime: null,
        validFlag: null,
        creatorId: null,
      },
      // Form parameters
      form: {},
      // Form validation
      rules: {
        name: [
          { required: true, message: td('common.texts.name'), trigger: "blur" }
        ],
        subjectId: [
          { required: true, message: this.td('sys.cert.subjectIdRequired'), trigger: "change" }
        ],
        subjectName: [
          { required: true, message: this.td('sys.cert.subjectNameRequired'), trigger: "change" }
        ],
        issuer: [
          { required: true, message: this.td('sys.cert.issuerRequired'), trigger: "blur" }
        ],
        possessor: [
          { required: true, message: this.td('sys.cert.ownerRequired'), trigger: "blur" }
        ],
        validTime: [
          { required: true, message: this.td('sys.cert.validPeriodRequired'), trigger: "blur" },
        ],
      }
    };
  },
  created() {
    this.getList();
    this.getSubjectList();
  },
  methods: {
    /** Query Certificate List */
    getList() {
      this.loading = true;
      listCert(this.queryParams).then(response => {
        this.certList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** Query Theme List */
    getSubjectList() {
      listSubject({
        pageNum: 1,
        pageSize: 999999
      }).then(response => {
        this.subjectList = response.rows;
      });
    },
    subjectChange(e) {
      this.subjectList.forEach(item => {
        if (item.id === e) {
          this.form.subjectName = item.name;
          this.form.issuer = item.name;
        }
      });
    },
    // Cancel button
    cancel() {
      this.open = false;
      this.reset();
    },
    // Form Reset
    reset() {
      this.form = {
        id: null,
        name: null,
        subjectId: null,
        subjectName: null,
        certificate: null,
        privateKey: null,
        issuer: null,
        possessor: null,
        validTime: null,
        validFlag: null,
        delFlag: null,
        createBy: null,
        creatorId: null,
        createTime: null,
        updateBy: null,
        updateTime: null,
        remark: null
      };
      this.resetForm("form");
    },
    /** Search button operation */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** Reset button operations */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // Multiple box selected data
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id)
      this.single = selection.length!==1
      this.multiple = !selection.length
    },
    /** Add button operation */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = this.td('sys.cert.addTitle');
    },
    /** Modify button operation */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getCert(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = this.td('sys.cert.editTitle');
      });
    },
    /** Submit button */
    submitForm() {
      if (this.submitLoading) return;
      this.submitLoading = true;
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateCert(this.form).then(response => {
              this.$modal.msgSuccess(td('common.message.editSuccess'));
              this.open = false;
              this.getList();
              this.submitLoading = false;
            }).catch(() => {
              this.submitLoading = false;
            });
          } else {
            addCert(this.form).then(response => {
              this.$modal.msgSuccess(td('common.message.addSuccess'));
              this.open = false;
              this.getList();
              this.submitLoading = false;
            }).catch(() => {
              this.submitLoading = false;
            });
          }
        } else {
          this.submitLoading = false;
        }
      });
    },
    /** Remove button operation */
    handleDelete(row) {
      const ids = row.id || this.ids;
      this.$modal.confirm(this.td('sys.cert.confirmDelete', { id: ids })).then(function() {
        return delCert(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess(td('common.message.deleteSuccess'));
      }).catch(() => {});
    },
    async downloadFiles(row) {
      const zip = new JSZip();

      const files = [row.privateKey, row.certificate];

      for (let fileUrl of files) {
        const response = await fetch(fileUrl);
        const blob = await response.blob();

        // Automatically get filenames
        const fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
        zip.file(fileName, blob);
      }

      zip.generateAsync({ type: 'blob' }).then(content => {
        saveAs(content, row.name + "_数字证书" + '.zip');
      });
    },
    /** Export button operation */
    handleExport() {
      this.download('ca/cert/export', {
        ...this.queryParams
      }, `cert_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>

<script setup>
import { ref } from "vue";

const listTableRef = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: "ID",
    align: "center",
    prop: "id",
  },
  {
    label: unref(td)('common.texts.name'),
    align: "center",
    prop: "name",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.cert.subjectName'),
    align: "center",
    prop: "subjectName",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.cert.issuer'),
    align: "center",
    prop: "issuer",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.cert.owner'),
    align: "center",
    prop: "possessor",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.cert.validPeriod'),
    align: "center",
    columnKey: "validTime",
    slot: "validTime",
  },
  {
    label: unref(td)('sys.cert.effectTime'),
    align: "center",
    prop: "createTime",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('common.texts.remark'),
    align: "center",
    prop: "remark",
    showOverflowTooltip: true,
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    fixed: "right",
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));
</script>
