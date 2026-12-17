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
              ref="queryRef"
              :config="{ form: { class: 'btn-style' } }"
            >
              <template #fields>
                <el-form-item :label="td('att.common.modelCatName')" prop="name">
                    <el-input
                      class="el-form-input-width"
                      v-model="queryParams.name"
                      :placeholder="td('att.common.modelCatNamePlaceholder')"
                      clearable
                      @keyup.enter="handleQuery"
                    />
                </el-form-item>
                <el-form-item :label="td('att.common.parentCat')" prop="code">
                    <el-tree-select
                      filterable
                      class="el-form-input-width"
                      v-model="queryParams.code"
                      :data="attModelCatOptions"
                      :props="{ value: 'code', label: 'name', children: 'children' }"
                      value-key="id"
                      :placeholder="td('att.common.parentCatPlaceholder')"
                      check-strictly
                    />
                </el-form-item>
              </template>
              <template #actions>
                <el-form-item>
                    <el-button
                      plain
                      type="primary"
                      @click="handleQuery"
                      @mousedown="(e) => e.preventDefault()"
                      v-hasPermi="['att:modelCat:query']"
                    >
                        <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ td('common.button.query') }}
                    </el-button>
                    <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                        <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ td('common.button.reset') }}
                    </el-button>
                </el-form-item>
              </template>
            </qt-search-bar>
          </template>
          <template #actions-data>
            <el-button
              type="primary"
              plain
              icon="Plus"
              @click="handleAdd"
              v-hasPermi="['att:modelCat:add']"
            >{{ td('common.button.add') }}</el-button>
            <el-button
              type="primary"
              plain
              @click="toggleExpandAll"
              class="toggle-expand-all"
            >
                <qt-svg-icon v-if="isExpandAll" icon-class="toggle" />
                <qt-svg-icon v-else icon-class="expand" />
                <span>{{ isExpandAll ? td('common.button.fold') : td('common.button.expand') }}</span>
            </el-button>
          </template>
          <qt-table
            :columns="tableColumns"
            ref="listTableRef"
            height="60vh"
            v-if="refreshTable"
            :data="attModelCatList"
            row-key="id"
            :default-expand-all="isExpandAll"
            :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
            :refresh="getList"
            :loading="loading"
            v-model:page="queryParams.pageNum"
            v-model:limit="queryParams.pageSize"
            :total="total"
            @pagination="getList"
          >
            <template #validFlag="scope">
                <!--              <qt-dict-tag :options="sys_valid" :value="scope.row.validFlag"/>-->

                <el-switch style="--el-switch-on-color: #13ce66; --el-switch-off-color: #ff4949;"
                  v-model="scope.row.validFlag"
                  @change="handleStatusChange(scope.row)"
                >
                </el-switch>
            </template>
            <template #actions="scope">
                <el-button
                  link
                  type="primary"
                  icon="Edit"
                  @click="handleUpdate(scope.row)"
                  v-hasPermi="['att:modelCat:edit']"
                >{{ td('common.button.update') }}</el-button>
                <el-button
                  link
                  type="primary"
                  icon="Plus"
                  @click="handleAdd(scope.row)"
                  v-hasPermi="['att:modelCat:add']"
                >{{ td('common.button.add') }}</el-button>
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleDelete(scope.row)"
                  v-hasPermi="['att:modelCat:remove']"
                  :disabled="scope.row.validFlag"
                >{{ td('common.button.delete') }}</el-button>
            </template>
            <template #empty>
              <div class="empty-bg">
                <span class="empty-bg-image" aria-hidden="true"></span>
                <p>{{ td('common.noData') }}</p>
              </div>
            </template>
          </qt-table>
        </qt-wrap>

        <!-- Add or edit logic model category management dialog -->
        <el-dialog
          :title="title"
          v-model="open"
          width="800px"
          :append-to="$refs['app-container']"
          draggable
          destroy-on-close
        >
            <el-form
              ref="attModelCatRef"
              :model="form"
              :rules="rules"
              label-width="80px"
              :label-position="labelPosition"
            >
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.categoryName')" prop="name" :label-position="labelPosition">
                            <el-input v-model="form.name" :placeholder="td('att.common.modelCatNamePlaceholder')" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.parentCat')" prop="parentId" :label-position="labelPosition">
                            <el-tree-select
                              filterable
                              :disabled="form.id"
                              v-model="form.parentId"
                              :data="attModelCatOptions"
                              :props="{ value: 'id', label: 'name', children: 'children' }"
                              value-key="id"
                              :placeholder="td('att.common.parentCatPlaceholder')"
                              check-strictly
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="24">
                        <el-form-item :label="td('common.texts.description')" :label-position="labelPosition">
                            <el-input
                              type="textarea"
                              v-model="form.description"
                              :placeholder="td('common.form.descriptionPlaceholder')"
                              :min-height="192"
                            />
                        </el-form-item>
                    </el-col>
                </el-row>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item :label="td('att.common.sortOrder')" prop="sortOrder" :label-position="labelPosition">
                            <el-input-number
                              style="width: 100%"
                              v-model="form.sortOrder"
                              controls-position="right"
                              :min="0"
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
                        <el-form-item :label="td('common.texts.remark')" :label-position="labelPosition">
                            <el-input
                              type="textarea"
                              :placeholder="td('common.form.remarkPlaceholder')"
                              v-model="form.remark"
                              :min-height="192"
                            />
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

<script setup name="ModelCat">
import { useI18n } from 'vue-i18n'

import useDefaultLang from "@/composables/useDefaultLang";
import {
    listAttModelCat,
    getAttModelCat,
    delAttModelCat,
    addAttModelCat,
    updateAttModelCat
} from '@/api/att/cat/modelCat/modelCat.js';

const listTableRef = ref(null);

const { t } = useI18n();
const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { sys_valid } = proxy.useDict('sys_valid');

const attModelCatList = ref([]);
const attModelCatOptions = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const title = ref('');
const isExpandAll = ref(false);
const refreshTable = ref(true);
const total = ref(0);

const data = reactive({
    form: {},
    queryParams: {
        name: null
    },
    rules: {
        code: [{ required: true, message: td('att.common.codeRequired'), trigger: 'blur' }],
        name: [{ required: true, message: td('att.modelCat.validations.nameRequired'), trigger: 'blur' }],
        parentId: [{ required: true, message: td('att.modelCat.validations.parentIdRequired'), trigger: 'blur' }]
    }
});

const { queryParams, form, rules } = toRefs(data);

/** Query logic model category list */
function getList() {
    loading.value = true;
    listAttModelCat(queryParams.value).then((response) => {
        attModelCatList.value = proxy.handleTree(response.data, 'id', 'parentId');
        // total.value = response.data.total;
        loading.value = false;
    });
}

function getDataTree() {
    listAttModelCat().then((response) => {
        attModelCatOptions.value = [];
        const data = { id: 0, name: td('common.texts.topNode'), children: [] };
        data.children = proxy.handleTree(response.data, 'id', 'parentId');
        attModelCatOptions.value.push(data);
    });
}

/** Query logic model category dropdown tree structure 1 */

// Cancel button
function cancel() {
    open.value = false;
    reset();
}

// Reset form
function reset() {
    form.value = {
        id: null,
        name: null,
        parentId: null,
        sortOrder: 0,
        description: null,
        code: null,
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
    proxy.resetForm('attModelCatRef');
}

/** Search button operation */
function handleQuery() {
    getList();
}

/** Reset button operation */
function resetQuery() {
    proxy.resetForm('queryRef');
    handleQuery();
}
/** Toggle enable status value */
function handleStatusChange(row) {
    const text = row.validFlag === true ? td('att.common.enable') : td('att.common.disable');
    proxy.$modal
        .confirm(td('att.common.confirmStatusChangeGeneric', '', { status: text, name: row.name, type: td('att.common.modelCatName') }))
        .then(function () {
            updateAttModelCat({ id: row.id, validFlag: row.validFlag }).then((response) => {
                proxy.$modal.msgSuccess(td('att.common.statusSuccess', '', { status: text }));
                getList();
            }).catch(()=>{
                row.validFlag = !row.validFlag;
            });
        })
        .catch(function () {
            row.validFlag = !row.validFlag;
        });
}

/** Add button operation */
function handleAdd(row) {
    reset();
    // getTreeselect();
    listAttModelCat().then((response) => {
        attModelCatOptions.value = [];
        const data = { id: 0, name: td('common.texts.topNode'), children: [] };
        data.children = proxy.handleTree(response.data, 'id', 'parentId');
        console.log(data, 'children');
        attModelCatOptions.value.push(data);
    });
    if (row != null && row.id) {
        form.value.parentId = row.id;
    } else {
        form.value.parentId = 0;
    }
    open.value = true;
    title.value = td('att.modelCat.title.add');
}

/** Expand/collapse operation */
function toggleExpandAll() {
    refreshTable.value = false;
    isExpandAll.value = !isExpandAll.value;
    nextTick(() => {
        refreshTable.value = true;
    });
}

/** Edit button operation */
async function handleUpdate(row) {
    reset();
    // await getTreeselect();
    const response = await listAttModelCat();
    attModelCatOptions.value = [];
    // Filter node computed property
    const filteredDepts = response.data.filter((d) => {
        // Filter condition: remove items whose ID matches or whose ancestors contain the target ID
        return d.ID !== row.id && !d.parentId.toString().split(',').includes(row.id.toString());
    });
    console.log(filteredDepts, 'filtered');
    const data = { id: 0, name: td('common.texts.topNode'), children: [] };
    data.children = proxy.handleTree(filteredDepts, 'id', 'parentId');
    attModelCatOptions.value.push(data);
    if (row != null) {
        form.value.parentId = row.parentId;
    }
    getAttModelCat(row.id).then((response) => {
        // Filter out createTime
        delete response.data.createTime;
        delete response.data.updateTime;
        form.value = response.data;

        open.value = true;
        title.value = td('att.modelCat.title.edit');
    });
}

/** Submit button */
function submitForm() {
    if (submitLoading.value) return;
    submitLoading.value = true;
    proxy.$refs['attModelCatRef'].validate((valid) => {
        if (valid) {
            if (form.value.id != null) {
                updateAttModelCat(form.value).then((response) => {
                    proxy.$modal.msgSuccess(td('common.message.editSuccess'));
                    open.value = false;
                    getList();
                    submitLoading.value = false;
                }).catch(error => {
                    submitLoading.value = false;
                });
            } else {
                addAttModelCat(form.value).then((response) => {
                    proxy.$modal.msgSuccess(td('common.message.addSuccess'));
                    open.value = false;
                    getList();
                    submitLoading.value = false;
                }).catch(error => {
                    submitLoading.value = false;
                });
            }
        } else {
            submitLoading.value = false;
        }
    });
}

/** Delete button operation */
function handleDelete(row) {
    proxy.$modal
        .confirm(td('att.modelCat.messages.confirmDelete', '', { name: row.name }))
        .then(function () {
            return delAttModelCat(row.id);
        })
        .then(() => {
            getList();
            proxy.$modal.msgSuccess(td('common.message.deleteSuccess'));
        })
        .catch(() => { });
}

getList();
getDataTree();

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: unref(td)('att.common.modelCatName'),
    align: "left",
    prop: "name",
    width: 200,
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 200,
  },
  {
    label: unref(td)('common.texts.description'),
    align: "left",
    prop: "description",
    showOverflowTooltip: { effect: 'light' },
    width: 300,
    formatter: formatTableCell,
    minWidth: 300,
  },
  {
    label: unref(td)('common.texts.sortOrder'),
    align: "left",
    prop: "sortOrder",
    showOverflowTooltip: { effect: 'light' },
    width: 80,
    minWidth: 80,
  },
  {
    label: unref(td)('common.texts.createdBy'),
    align: "center",
    prop: "createBy",
    formatter: formatTableCell,
  },
  {
    label: unref(td)('common.texts.createdTime'),
    align: "center",
    prop: "createTime",
    width: 180,
    date: "{y}-{m}-{d} {h}:{i}",
    minWidth: 180,
  },
  {
    label: unref(td)('common.texts.status'),
    align: "center",
    columnKey: "validFlag",
    slot: "validFlag",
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
    width: 240,
    slot: "actions",
    minWidth: 240,
  }
]));
</script>
