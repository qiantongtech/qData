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
            <el-form-item :label="td('sys.subject.subjectName')" prop="name" :label-position="labelPosition">
              <el-input
                v-model="queryParams.name"
                :placeholder="td('sys.subject.subjectNamePlaceholder')"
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
          @click="handleAdd"
          v-hasPermi="['ca:subject:add']"
        >{{ td('common.button.add') }}</el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="listTableRef"
        stripe
        height="60vh"
        :data="subjectList"
        @selection-change="handleSelectionChange"
        :refresh="getList"
        :loading="loading"
        v-model:page="queryParams.pageNum"
        v-model:limit="queryParams.pageSize"
        :total="total"
        @pagination="getList"
      >
        <template #actions="scope">
                  <el-button
                    link
                    type="primary"
                    icon="download"
                    @click="downloadFiles(scope.row)"
                    v-hasPermi="['ca:subject:remove']"
                  >{{ td('common.button.download') }}</el-button>
        <!--          <el-button-->
        <!--            size="mini"-->
        <!--            type="text"-->
        <!--            icon="el-icon-edit"-->
        <!--            @click="handleUpdate(scope.row)"-->
        <!--            v-hasPermi="['ca:subject:edit']"-->
        <!--          >{{ td('common.button.update') }}</el-button>-->
                  <el-button
                    link
                    type="primary"
                    style="color: red"
                    icon="Delete"
                    @click="handleDelete(scope.row)"
                    v-hasPermi="['ca:subject:remove']"
                  >{{ td('common.button.delete') }}</el-button>
                </template>
      </qt-table>
    </qt-wrap>

    <!-- Add or modify the subject management dialogue -->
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
            <el-form-item :label="td('sys.subject.subjectName')" prop="name">
              <el-input v-model="form.name" :placeholder="td('sys.subject.subjectNamePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.subject.commonName')" prop="cn" :label-position="labelPosition">
              <el-input v-model="form.cn" :placeholder="td('sys.subject.commonNamePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.subject.deptName')" prop="ou" :label-position="labelPosition">
              <el-input v-model="form.ou" :placeholder="td('sys.subject.deptNamePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.subject.orgName')" prop="o" :label-position="labelPosition">
              <el-input v-model="form.o" :placeholder="td('sys.subject.orgNamePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.subject.cityName')" prop="l" :label-position="labelPosition">
              <el-input v-model="form.l" :placeholder="td('sys.subject.cityNamePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.subject.province')" prop="st" :label-position="labelPosition">
              <el-input v-model="form.st" :placeholder="td('sys.subject.provincePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('sys.subject.countryName')" prop="c" :label-position="labelPosition">
              <el-input v-model="form.c" :placeholder="td('sys.subject.countryPlaceholder')" />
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
import { listSubject, getSubject, delSubject, addSubject, updateSubject } from "@/api/system/ca/subject.js";
import useDefaultLang from "@/composables/useDefaultLang";

import JSZip from 'jszip';
import {red} from "chalk";

const { td } = useDefaultLang();
export default {
  name: "Subject",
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
      // Master Management Table Data
      subjectList: [],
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
        cn: null,
        ou: null,
        o: null,
        l: null,
        st: null,
        c: null,
        certificate: null,
        privateKey: null,
        validFlag: null,
        creatorId: null,
      },
      // Form parameters
      form: {},
      // Form validation
      rules: {
        name: [
          { required: true, message: this.td('sys.subject.subjectNameRequired'), trigger: "blur" }
        ],
        cn: [
          { required: true, message: this.td('sys.subject.commonNameRequired'), trigger: "blur" }
        ],
        ou: [
          { required: true, message: this.td('sys.subject.orgUnitRequired'), trigger: "blur" }
        ],
        o: [
          { required: true, message: this.td('sys.subject.orgNameRequired'), trigger: "blur" }
        ],
        l: [
          { required: true, message: this.td('sys.subject.cityNameRequired'), trigger: "blur" }
        ],
        st: [
          { required: true, message: this.td('sys.subject.provinceNameRequired'), trigger: "blur" }
        ],
        c: [
          { required: true, message: this.td('sys.subject.countryRequired'), trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    red,
    /** Query Subject Management List */
    getList() {
      this.loading = true;
      listSubject(this.queryParams).then(response => {
        this.subjectList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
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
        saveAs(content, row.name + "_根证书" + '.zip');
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
        cn: null,
        ou: null,
        o: null,
        l: null,
        st: null,
        c: null,
        certificate: null,
        privateKey: null,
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
      this.title = this.td('sys.subject.addTitle');
    },
    /** Modify button operation */
    handleUpdate(row) {
      this.reset();
      const id = row.id || this.ids
      getSubject(id).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = this.td('sys.subject.editTitle');
      });
    },
    /** Submit button */
    submitForm() {
      if (this.submitLoading) return;
      this.submitLoading = true;
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.id != null) {
            updateSubject(this.form).then(response => {
              this.$modal.msgSuccess(td('common.message.editSuccess'));
              this.open = false;
              this.getList();
              this.submitLoading = false;
            }).catch(() => {
              this.submitLoading = false;
            });
          } else {
            addSubject(this.form).then(response => {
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
      this.$modal.confirm(this.td('sys.subject.confirmDelete', { id: ids })).then(function() {
        return delSubject(ids);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess(td('common.message.deleteSuccess'));
      }).catch(() => {});
    },
    /** Export button operation */
    handleExport() {
      this.download('ca/subject/export', {
        ...this.queryParams
      }, `subject_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>

<script setup>
import { ref } from "vue";

const listTableRef = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
const tableColumns = computed(() => reactive([
  {
    label: "ID",
    align: "center",
    prop: "id",
  },
  {
    label: unref(td)('sys.subject.subjectName'),
    align: "center",
    prop: "name",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.subject.commonName'),
    align: "center",
    prop: "cn",
    showOverflowTooltip: true,
  },
  {
    label: unref(td)('sys.subject.dept'),
    align: "center",
    prop: "ou",
  },
  {
    label: unref(td)('sys.subject.orgName'),
    align: "center",
    prop: "o",
  },
  {
    label: unref(td)('sys.subject.cityName'),
    align: "center",
    prop: "l",
  },
  {
    label: unref(td)('sys.subject.provinceName'),
    align: "center",
    prop: "st",
  },
  {
    label: unref(td)('sys.subject.country'),
    align: "center",
    prop: "c",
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
