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
            <el-form-item :label="td('att.common.documentCatName')" prop="name">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.name"
                :placeholder="td('att.common.namePlaceholder')"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item :label="td('att.common.parentCat')" prop="code">
              <el-tree-select
                filterable
                class="el-form-input-width"
                v-model="queryParams.code"
                :data="AttTagCatOptions"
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
                v-hasPermi="['att:documentCat:query']"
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
          v-hasPermi="['att:documentCat:add']"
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
        v-if="refreshTable"
        height="60vh"
        :data="AttTagCatList"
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
            v-hasPermi="['att:documentCat:edit']"
          >{{ td('common.button.update') }}</el-button>
          <el-button
            link
            type="primary"
            icon="Plus"
            @click="handleAdd(scope.row)"
            v-hasPermi="['att:documentCat:add']"
          >{{ td('common.button.add') }}</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            :disabled="scope.row.validFlag == true"
            @click="handleDelete(scope.row)"
            v-hasPermi="['att:documentCat:remove']"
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
    <!-- Add or edit document category management dialog -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        ref="AttTagCatRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="td('att.common.categoryName')" prop="name" :label-position="labelPosition">
              <el-input v-model="form.name" :placeholder="td('att.common.namePlaceholder')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="td('att.common.parentCat')" prop="parentId" :label-position="labelPosition">
              <el-tree-select
                filterable
                :disabled="form.id"
                v-model="form.parentId"
                :data="AttTagCatOptions"
                :props="{ value: 'id', label: 'name', children: 'children' }"
                value-key="id"
                :placeholder="td('att.common.parentCatPlaceholder')"
                check-strictly
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20"> </el-row>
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
            <el-form-item :label="td('common.texts.description')" :label-position="labelPosition">
              <el-input
                type="textarea"
                :placeholder="td('common.form.descriptionPlaceholder')"
                v-model="form.description"
                :min-height="192"
              />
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

<script setup name="DocumentCat">
import { useI18n } from 'vue-i18n'

import useDefaultLang from "@/composables/useDefaultLang";
import { listAttDocumentCat, getAttDocumentCat, delAttDocumentCat, addAttDocumentCat, updateAttDocumentCat } from "@/api/att/cat/documentCat/documentCat";

const listTableRef = ref(null);

const { t } = useI18n();
const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const AttTagCatList = ref([]);
const AttTagCatOptions = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const title = ref("");
const isExpandAll = ref(true);
const refreshTable = ref(true);
const total = ref(0);

const data = reactive({
  form: {},
  queryParams: {
    name: null,
    parentId: null,
    sortOrder: null,
    description: null,
    code: null,
    createTime: null,
  },
  rules: {
    name: [{ required: true, message: td('att.documentCat.validations.nameRequired'), trigger: 'blur' }],
    parentId: [{ required: true, message: td('att.documentCat.validations.parentIdRequired'), trigger: 'blur' }],
    code: [{ required: true, message: td('att.common.codeRequired'), trigger: 'blur' }]
  }
});

const { queryParams, form, rules } = toRefs(data);

/** Query document category management list */
function getList() {
  loading.value = true;
  listAttDocumentCat(queryParams.value).then((response) => {
    AttTagCatList.value = proxy.handleTree(response.data, 'id', 'parentId');
    // total.value = response.data.total;
    loading.value = false;
  });
}
function getDataTree() {
  listAttDocumentCat().then((response) => {
    AttTagCatOptions.value = [];
    const data = { id: 0, name: td('common.texts.topNode'), children: [] };
    data.children = proxy.handleTree(response.data, 'id', 'parentId');
    AttTagCatOptions.value.push(data);
  });
}
/** Query document category dropdown tree structure 1 */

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
  proxy.resetForm('AttTagCatRef');
}

/** Search button operation */
function handleQuery() {
  getList();
}
/** Toggle enable status value */
function handleStatusChange(row) {
  const text = row.validFlag === true ? td('att.common.enable') : td('att.common.disable');
  proxy.$modal
    .confirm(td('att.common.confirmStatusChangeGeneric', '', { status: text, type: td('att.common.documentCatName'), name: row.name }))
    .then(function () {
      updateAttDocumentCat({ id: row.id, validFlag: row.validFlag }).then((response) => {
        proxy.$modal.msgSuccess(td('att.common.statusSuccess', '', { status: text }));
        getList();
      }).catch((err) => {
        row.validFlag = !row.validFlag;
      });
    })
    .catch(function () {
      row.validFlag = !row.validFlag;
    });
}

/** Reset button operation */
function resetQuery() {
  proxy.resetForm('queryRef');
  handleQuery();
}

/** Add button operation */
function handleAdd(row) {
  reset();
  // getTreeselect();
  listAttDocumentCat().then((response) => {
    AttTagCatOptions.value = [];
    const data = { id: 0, name: td('common.texts.topNode'), children: [] };
    data.children = proxy.handleTree(response.data, 'id', 'parentId');
    AttTagCatOptions.value.push(data);
  });
  if (row != null && row.id) {
    form.value.parentId = row.id;
  } else {
    form.value.parentId = 0;
  }
  open.value = true;
  title.value = td('att.documentCat.title.add');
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
  const response = await listAttDocumentCat();
  AttTagCatOptions.value = [];
  // Filter node computed property
  const filteredDepts = response.data.filter((d) => {
    // Filter condition: remove items whose ID matches or whose ancestors contain the target ID
    return d.ID !== row.id && !d.parentId.toString().split(',').includes(row.id.toString());
  });
  const data = { id: 0, name: td('common.texts.topNode'), children: [] };
  data.children = proxy.handleTree(filteredDepts, 'id', 'parentId');
  AttTagCatOptions.value.push(data);
  if (row != null) {
    form.value.parentId = row.parentId;
  }
  getAttDocumentCat(row.id).then((response) => {
    //# Filter out the CreateTime #
    delete response.data.createTime;
    delete response.data.updateTime;
    form.value = response.data;
    open.value = true;
    title.value = td('att.documentCat.title.edit');
  });
}

/** Submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs['AttTagCatRef'].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateAttDocumentCat(form.value).then((response) => {
          proxy.$modal.msgSuccess(td('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(error => {
          submitLoading.value = false;
        });
      } else {
        addAttDocumentCat(form.value).then((response) => {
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

/** Remove button operation */
function handleDelete(row) {
  proxy.$modal.confirm(td('att.documentCat.messages.confirmDelete', '', { ids: row.id }))
    .then(function () {
      return delAttDocumentCat(row.id);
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
    label: unref(td)('att.documentCat.table.name'),
    align: "left",
    prop: "name",
    width: 400,
    showOverflowTooltip: { effect: 'light' },
    formatter: formatTableCell,
    minWidth: 400,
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
    width: 50,
    minWidth: 50,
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
