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

        <qt-guide-tip tip-id="att/attCleanRule.list" />

        <el-container>
            <qt-tree
              :deptOptions="processedData"
              ref="DeptTreeRef"
              :leftWidth="leftWidth"
              :placeholder="td('att.common.ruleCategoryPlaceholder')"
              @node-click="handleNodeClick"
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
                            :model-value="selectedDimension"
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
                    <span class="rule-hint">{{ td('att.cleanRule.listHint') }}</span>
                  </template>
                  <qt-table
                    :columns="columns"
                    ref="listTableRef"
                    stripe
                    :data="attCleanRuleList"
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
                  </qt-table>
                </qt-wrap>
            </el-main>
        </el-container>

        <!-- Add or modify cleaning rule dialog box -->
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
              ref="attCleanRuleRef"
              :model="form"
              :rules="rules"
              label-width="80px"
              @submit.prevent
              :label-position="labelPosition"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.ruleName')" prop="name" :label-position="labelPosition">
                            <el-input v-model="form.name" :placeholder="td('common.form.namePlaceholder')" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.code')" prop="code" :label-position="labelPosition">
                            <el-input v-model="form.code" :placeholder="td('att.common.codePlaceholder')" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.ruleType')" prop="type" :label-position="labelPosition">
                            <el-tree-select
                              v-model="form.type"
                              :data="processedData"
                              :props="{ value: 'id', label: 'name', children: 'children' }"
                              value-key="id"
                              :placeholder="td('att.common.ruleTypePlaceholder')"
                              check-strictly
                            />

                        </el-form-item>

                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('common.texts.status')" prop="validFlag" :label-position="labelPosition">
                            <el-radio v-model="form.validFlag" :value="true">{{ td('att.common.enable') }}</el-radio>
                            <el-radio v-model="form.validFlag" :value="false">{{ td('att.common.disable') }}</el-radio>
                        </el-form-item>

                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item :label="td('att.common.useCase')" prop="useCase" :label-position="labelPosition">
                            <el-input type="textarea" v-model="form.useCase" :placeholder="td('att.common.useCasePlaceholder')" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="24">
                        <el-form-item :label="td('att.common.example')" prop="example" :label-position="labelPosition">
                            <el-input type="textarea" v-model="form.example" :placeholder="td('att.common.examplePlaceholder')" />
                        </el-form-item>
                    </el-col>

                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item :label="td('common.texts.description')" prop="description" :label-position="labelPosition">
                            <el-input type="textarea" v-model="form.description" :placeholder="td('common.form.descriptionPlaceholder')" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <!--                <el-row :gutter="20">-->
                <!--                    <el-col :span="24">-->
                <!--                        <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">-->
                <!--                            <el-input type="textarea" v-model="form.remark" :placeholder="td('common.form.remarkPlaceholder')" />-->
                <!--                        </el-form-item>-->
                <!--                    </el-col>-->
                <!--                </el-row>-->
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

        <!-- Cleaning Rule Details Dialog Box -->
        <el-dialog
          :title="title"
          v-model="openDetail"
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
              ref="attCleanRuleRef"
              :model="form"
              label-width="80px"
              :label-position="labelPosition"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.ruleName')" prop="name">
                            <div>
                                {{ form.name }}
                            </div>
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.ruleType')" prop="type" :label-position="labelPosition">
                            <qt-dict-tag :options="processedData" :value="form.type" />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.ruleLevel')" prop="level" :label-position="labelPosition">
                            <qt-dict-tag :options="att_rule_level" :value="form.level" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('common.texts.description')" prop="description" :label-position="labelPosition">
                            <div>
                                {{ form.description }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('common.texts.remark')" prop="remark" :label-position="labelPosition">
                            <div>
                                {{ form.remark }}
                            </div>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button size="default" @click="cancel">{{ td('common.button.close') }}</el-button>
                </div>
            </template>
        </el-dialog>

        <!-- User import dialog -->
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
                <div class="el-upload__text">{{ td('common.upload.dragOrClick') }}</div>
                <template #tip>
                    <div class="el-upload__tip text-center">
                        <div class="el-upload__tip">
                            <el-checkbox v-model="upload.updateSupport" />{{ td('common.upload.updateExistingData') }}
                        </div>
                        <span>{{ td('common.upload.fileFormat') }}</span>
                        <el-link
                          type="primary"
                          :underline="false"
                          @click="importTemplate"
                          style="font-size: 12px; vertical-align: baseline"
                        >{{ td('common.upload.downloadTemplate') }}</el-link>
                    </div>
                </template>
            </el-upload>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="upload.open = false">{{ td('common.button.cancel') }}</el-button>
                    <el-button type="primary" @click="submitFileForm">{{ td('common.button.confirm') }}</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<script setup name="CleanRule">
import {
    listAttCleanRule,
    getAttCleanRule,
    delAttCleanRule,
    addAttCleanRule,
    updateAttCleanRule
} from '@/api/att/rule/cleanRule';
import { getToken } from '@/utils/auth.js';
import QtTree from '@/components/QtTree';

import { computed } from 'vue';

import { listAttCleanCat } from "@/api/att/cat/cleanCat/cleanCat.js";
import useDefaultLang from "@/composables/useDefaultLang";

const listTableRef = ref(null);

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { att_rule_level, att_rule_clean_type } = proxy.useDict(
    'att_rule_level',
    'att_rule_clean_type'
);
const leftWidth = ref(220); // Initial left width
const isResizing = ref(false); // Determine whether dragging is in progress
let startX = 0; // Initial position when mouse is pressed // Initial left width
let Materialization = ref(false);
const startResize = (event) => {
    isResizing.value = true;
    startX = event.clientX;
    document.addEventListener('mousemove', updateResize);
    document.addEventListener('mouseup', stopResize);
};
const stopResize = () => {
    isResizing.value = false;
    document.removeEventListener('mousemove', updateResize);
    document.removeEventListener('mouseup', stopResize);
};
const updateResize = (event) => {
    if (isResizing.value) {
        const delta = event.clientX - startX; // Calculate mouse movement distance
        leftWidth.value += delta; // Modify left width
        startX = event.clientX; // Update starting position
        // Use requestAnimationFrame to reduce page redraw frequency
        requestAnimationFrame(() => { });
    }
};
const attCleanRuleList = ref([]);
const processedData = ref([]);
const dataMapCat = new Map();

// Category codes include the parent prefix, even when a nested category is selected.
const dimensions = computed(() => processedData.value[0]?.children || []);
const selectedDimension = computed(() =>
    dimensions.value.find(item => item.code && queryParams.value.catCode.startsWith(item.code))?.id
);

function handleDimensionChange(id) {
    const category = dimensions.value.find(item => item.id === id);
    DeptTreeRef.value?.setCurrentKey(category?.id ?? null);
    handleNodeClick(category || {});
}

function handleNodeClick(data) {
    queryParams.value.catCode = data.code || '';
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
    minWidth: 80,
  },
  {
    label: unref(td)('att.cleanRule.table.name'),
    width: 170,
    align: "left",
    prop: "name",
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 170,
  },
  {
    label: unref(td)('att.cleanRule.table.type'),
    width: 140,
    align: "left",
    prop: "catName",
    formatter: formatTableCell,
    minWidth: 140,
  },
  {
    label: unref(td)('common.texts.description'),
    align: "left",
    prop: "description",
    formatter: formatTableCell,
    minWidth: 190,
  },
  {
    label: unref(td)('att.cleanRule.table.useCase'),
    align: "left",
    prop: "useCase",
    formatter: formatTableCell,
    minWidth: 190,
  },
  {
    label: unref(td)('att.cleanRule.table.example'),
    align: "left",
    prop: "example",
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
const title = ref('');
const defaultSort = ref({ prop: 'createTime', order: 'desc' });
const router = useRouter();

/*** User import parameters */
const upload = reactive({
    // Whether to display the pop-up layer (user import)
    open: false,
    // Popup layer title (user imported)
    title: '',
    // Whether to disable uploading
    isUploading: false,
    // Whether to update existing user data
    updateSupport: 0,
    // Set upload request headers
    headers: { Authorization: 'Bearer ' + getToken() },
    // Upload address
    url: import.meta.env.VITE_APP_BASE_API + '/att/attCleanRule/importData'
});

const data = reactive({
    form: {},
    queryParams: {
        pageNum: 1,
        pageSize: 10,
        name: null,
        validFlag: true,
        catCode: ''
    },
    rules: {
        name: [{ required: true, message: td('att.common.ruleNameRequired'), trigger: 'blur' }],
        type: [{ required: true, message: td('att.common.ruleTypeRequired'), trigger: 'change' }],
        level: [{ required: true, message: td('att.common.ruleLevelRequired'), trigger: 'change' }],
        code: [{ required: true, message: td('att.common.codeRequired'), trigger: 'change' }],
    }
});

const { queryParams, form, rules } = toRefs(data);

/** Query the list of cleaning rules */
function getList() {
    loading.value = true;
    listAttCleanRule(queryParams.value).then((response) => {
        response.data.rows.forEach(obj => {
            obj.catName = obj.catName || dataMapCat.get(String(obj.type));
        });
        attCleanRuleList.value = response.data.rows;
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
        type: null,
        level: 1,
        description: null,
        validFlag: true,
        delFlag: null,
        createBy: null,
        creatorId: null,
        createTime: null,
        updateBy: null,
        updaterId: null,
        updateTime: null,
        remark: null
    };
    proxy.resetForm('attCleanRuleRef');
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
    queryParams.value.catCode = '';
    queryParams.value.pageNum = 1;
    handleQuery();
}

/** Change enabled status value */
function handleStatusChange(row) {
    const status = row.validFlag === true ? td('att.common.enable') : td('att.common.disable');
    proxy.$modal
        .confirm(td('att.common.confirmStatusChangeGeneric', '', { status, name: row.name, type: td('att.common.dataDoc') }))
        .then(function () {
            updateAttCleanRule({ id: row.id, validFlag: row.validFlag }).then((response) => {
                proxy.$modal.msgSuccess(td('att.common.statusSuccess', '', { status }));
                getList();
            });
        })
        .catch(function () {
            row.validFlag = !row.validFlag;
        });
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
    form.value.type = queryParams.value.type;
    open.value = true;
    title.value = td('att.cleanRule.title.add');
}

/** Modify button actions */
function handleUpdate(row) {
    reset();
    const _id = row.id || ids.value;
    getAttCleanRule(_id).then((response) => {
        //Filter out createTime
        delete response.data.createTime;
        delete response.data.updateTime;
        form.value = response.data;
        open.value = true;
        title.value = td('att.cleanRule.title.edit');
    });
}

/** Detail button operation */
function handleDetail(row) {
    reset();
    const _id = row.id || ids.value;
    getAttCleanRule(_id).then((response) => {
        form.value = response.data;
        openDetail.value = true;
        title.value = td('att.cleanRule.title.detail');
    });
}

/** submit button */
function submitForm() {
    if (submitLoading.value) return;
    submitLoading.value = true;
    proxy.$refs['attCleanRuleRef'].validate((valid) => {
        if (valid) {
            if (form.value.id != null) {
                updateAttCleanRule(form.value)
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
                addAttCleanRule(form.value)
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
    console.log(row, 'row');
    console.log(row.id, 'row');
    const _ids = row.id || ids.value;
    const _name = row.name;
    proxy.$modal
        .confirm(td('att.cleanRule.deleteConfirm', '', { ids: _ids }))
        .then(function () {
            return delAttCleanRule(_ids);
        })
        .then(() => {
            getList();
            proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
        })
        .catch(() => { });
}

/** Export button action */
function handleExport() {
    proxy.download(
        'att/attCleanRule/export',
        {
            ...queryParams.value
        },
        `attCleanRule_${new Date().getTime()}.xlsx`
    );
}

/** ---------------- Import related operations ------------------**/
/** Import button actions */
function handleImport() {
    upload.title = td('att.cleanRule.importTitle');
    upload.open = true;
}

/** Download template operation */
function importTemplate() {
    proxy.download(
        'system/user/importTemplate',
        {},
        `attCleanRule_template_${new Date().getTime()}.xlsx`
    );
}

/** Submit upload file */
function submitFileForm() {
    proxy.$refs['uploadRef'].submit();
}

/**File upload is being processed */
const handleFileUploadProgress = (event, file, fileList) => {
    upload.isUploading = true;
};

/** File upload successfully processed */
const handleFileSuccess = (response, file, fileList) => {
    upload.open = false;
    upload.isUploading = false;
    proxy.$refs['uploadRef'].handleRemove(file);
    proxy.$alert(
        "<div style='overflow: auto;overflow-x: hidden;max-height: 70vh;padding: 10px 20px 0;'>" +
        response.msg +
        '</div>',
        td('att.common.importResult'),
        { dangerouslyUseHTMLString: true }
    );
    getList();
};
/** ---------------------------------**/

function routeTo(link, row) {
    if (link !== '' && link.indexOf('http') !== -1) {
        window.location.href = link;
        return;
    }
    if (link !== '') {
        if (link === router.currentRoute.value.path) {
            window.location.reload();
        } else {
            router.push({
                path: link,
                query: {
                    id: row.id
                }
            });
        }
    }
}
function getDeptTree() {
    listAttCleanCat({ validFlag: true }).then((response) => {
        response.data.forEach(obj => {
            dataMapCat.set(obj.id + "", obj.name);
        });
        getList();
        processedData.value = proxy.handleTree(response.data, "id", "parentId");
        processedData.value = [
            {
                name: td('att.cleanRule.cleanRuleCategory'),
                value: "",
                id: 0,
                children: processedData.value,
            },
        ];
    });
};
getDeptTree();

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
