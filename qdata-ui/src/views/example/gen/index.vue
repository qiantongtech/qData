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
      :table-ref="sharedTableRef1"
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
            <el-form-item label="ID" prop="id">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.id"
                placeholder="请输入ID"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="部门名称" prop="name" :label-position="labelPosition">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.name"
                placeholder="请输入部门名称"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="负责人" prop="leader" :label-position="labelPosition">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.leader"
                placeholder="请输入负责人"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="联系电话" prop="phone" :label-position="labelPosition">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.phone"
                placeholder="请输入联系电话"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="邮箱" prop="email" :label-position="labelPosition">
              <el-input
                class="el-form-input-width"
                v-model="queryParams.email"
                placeholder="请输入邮箱"
                clearable
                @keyup.enter="handleQuery"
              />
            </el-form-item>
            <el-form-item label="部门状态" prop="status" :label-position="labelPosition">
              <el-select
                v-model="queryParams.status"
                placeholder="请选择部门状态"
                clearable
                class="el-form-input-width"
              >
                <el-option
                  v-for="dict in sys_notice_status"
                  :key="dict.value"
                  :label="dict.label"
                  :value="dict.value"
                />
              </el-select>
            </el-form-item>
          </template>
          <template #actions>
            <el-form-item>
              <el-button
                plain
                type="primary"
                @click="handleQuery"
                @mousedown="(e) => e.preventDefault()"
              >
                <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ t('common.button.query') }}
              </el-button>
              <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
                <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ t('common.button.reset') }}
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
          v-hasPermi="['gen:dept:add']"
        >{{ t('common.button.add') }}</el-button>
        <el-button
          type="info"
          plain
          icon="Sort"
          @click="toggleExpandAll"
        >{{ t('common.button.un_fold') }}</el-button>
      </template>
      <qt-table
        :columns="tableColumns"
        ref="sharedTableRef1"
        height="60vh"
        v-if="refreshTable"
        :loading="loading"
        :data="deptList"
        row-key="id"
        :default-expand-all="isExpandAll"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :refresh="getList"
      >
        <template #actions="scope">
          <el-button
            link
            type="primary"
            icon="Edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['gen:dept:edit']"
          >{{ t('common.button.update') }}</el-button>
          <el-button
            link
            type="primary"
            icon="Plus"
            @click="handleAdd(scope.row)"
            v-hasPermi="['gen:dept:add']"
          >{{ t('common.button.add') }}</el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['gen:dept:remove']"
          >{{ t('common.button.delete') }}</el-button>
        </template>

        <template #dictStatus="{ row }">
          <qt-dict-tag :options="sys_notice_status" :value="row.status" />
        </template>
      </qt-table>
    </qt-wrap>

    <!-- Add or modify the sample department dialog box -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
    >
      <el-form
        ref="deptRef"
        :model="form"
        :rules="rules"
        label-width="80px"
        :label-position="labelPosition"
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="父部门id" prop="parentId" :label-position="labelPosition">
              <el-tree-select
                v-model="form.parentId"
                :data="deptOptions"
                :props="{ value: 'id', label: 'name', children: 'children' }"
                value-key="id"
                placeholder="请选择父部门id"
                check-strictly
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入部门名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人" prop="leader">
              <el-input v-model="form.leader" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio
                  v-for="dict in sys_notice_status"
                  :key="dict.value"
                  :value="parseInt(dict.value)"
                >{{ dict.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="是否有效" prop="validFlag" :label-position="labelPosition">
              <el-input v-model="form.validFlag" placeholder="请输入是否有效" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="删除标志" prop="delFlag" :label-position="labelPosition">
              <el-input v-model="form.delFlag" placeholder="请输入删除标志" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item :label="t('common.texts.remark')" prop="remark" :label-position="labelPosition">
              <el-input
                v-model="form.remark"
                type="textarea"
                placeholder="请输入内容"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" :loading="submitLoading" @click="submitForm">{{ t('common.button.confirm') }}</el-button>
          <el-button @click="cancel">{{ t('common.button.cancel') }}</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Dept">
import { useI18n } from 'vue-i18n'

import {
  listDept,
  getDept,
  delDept,
  addDept,
  updateDept,
} from "@/api/example/gen/dept";

const { t } = useI18n();
const { proxy } = getCurrentInstance();
const submitLoading = ref(false);
const { sys_notice_status } = proxy.useDict("sys_notice_status");

const deptList = ref([]);
const deptOptions = ref([]);
const open = ref(false);
const loading = ref(true);
const showSearch = ref(true);
const title = ref("");
const isExpandAll = ref(true);
const refreshTable = ref(true);
const daterangeCreateTime = ref([]);
const daterangeUpdateTime = ref([]);

const data = reactive({
  form: {},
  queryParams: {
    id: null,
    name: null,
    leader: null,
    phone: null,
    email: null,
    status: null,
  },
  rules: {
    parentId: [
      { required: true, message: "父部门id不能为空", trigger: "blur" },
    ],
    status: [
      { required: true, message: "部门状态不能为空", trigger: "change" },
    ],
    createTime: [
      { required: true, message: "创建时间不能为空", trigger: "blur" },
    ],
    updateTime: [
      { required: true, message: "更新时间不能为空", trigger: "blur" },
    ],
  },
});

const { queryParams, form, rules } = toRefs(data);

/** Query sample department list */
function getList() {
  loading.value = true;
  queryParams.value.params = {};
  if (daterangeCreateTime.value?.length === 2) {
    queryParams.value.params["beginCreateTime"] = daterangeCreateTime.value[0];
    queryParams.value.params["endCreateTime"] = daterangeCreateTime.value[1];
  }
  if (daterangeUpdateTime.value?.length === 2) {
    queryParams.value.params["beginUpdateTime"] = daterangeUpdateTime.value[0];
    queryParams.value.params["endUpdateTime"] = daterangeUpdateTime.value[1];
  }
  listDept(queryParams.value).then((response) => {
    deptList.value = proxy.handleTree(response.data, "id", "parentId");
    loading.value = false;
  });
}

/** Query example department drop-down tree structure */
function getTreeselect() {
  listDept().then((response) => {
    deptOptions.value = [];
    const data = { id: 0, name: "顶级节点", children: [] };
    data.children = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value.push(data);
  });
}

// Cancel button
function cancel() {
  open.value = false;
  reset();
}

// form reset
function reset() {
  form.value = {
    id: null,
    parentId: null,
    name: null,
    leader: null,
    phone: null,
    email: null,
    status: null,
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
  proxy.resetForm("deptRef");
}

/** Search button action */
function handleQuery() {
  getList();
}

/** reset button action */
function resetQuery() {
  daterangeCreateTime.value = [];
  daterangeUpdateTime.value = [];
  proxy.resetForm("queryRef");
  handleQuery();
}

/** Add button operation */
function handleAdd(row) {
  reset();
  getTreeselect();
  if (row != null && row.id) {
    form.value.parentId = row.id;
  } else {
    form.value.parentId = 0;
  }
  open.value = true;
  title.value = "新增示例部门";
}

/** Expand/collapse operations */
function toggleExpandAll() {
  refreshTable.value = false;
  isExpandAll.value = !isExpandAll.value;
  nextTick(() => {
    refreshTable.value = true;
  });
}

/** Modify button actions */
// async function handleUpdate(row) {
//   reset();
//   await getTreeselect();
//   if (row != null) {
//     form.value.parentId = row.parentId;
//   }
//   getDept(row.id).then(response => {
//     form.value = response.data;
//     open.value = true;
//     title.value = "Modify the sample department";
//   });
// }

async function handleUpdate(row) {
  reset();
  // await getTreeselect();
  const response = await listDept();
  deptOptions.value = [];
  // Filter computed properties of nodes
  const filteredDepts = response.data.filter((d) => {
    // Filter condition: Remove the target department ID or items whose ancestors contain the target department ID.
    return (
      d.id !== row.id &&
      !d.parentId.toString().split(",").includes(row.id.toString())
    );
  });
  const data = { id: 0, name: "顶级节点", children: [] };
  data.children = proxy.handleTree(filteredDepts, "id", "parentId");
  deptOptions.value.push(data);
  if (row != null) {
    form.value.parentId = row.parentId;
  }
  getDept(row.id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改示例部门";
  });
}

/** submit button */
function submitForm() {
  if (submitLoading.value) return;
  submitLoading.value = true;
  proxy.$refs["deptRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateDept(form.value).then((response) => {
          proxy.$modal.msgSuccess(t('common.message.editSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
          submitLoading.value = false;
        });
      } else {
        addDept(form.value).then((response) => {
          proxy.$modal.msgSuccess(t('common.message.addSuccess'));
          open.value = false;
          getList();
          submitLoading.value = false;
        }).catch(() => {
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
  proxy.$modal
    .confirm('是否确认删除示例部门编号为"' + row.id + '"的数据项？')
    .then(function () {
      return delDept(row.id);
    })
    .then(() => {
      getList();
      proxy.$modal.msgSuccess(t('common.message.deleteSuccess'));
    })
    .catch(() => {});
}

getList();

// Table instances and pagination state for the shared list components.
const sharedTableRef1 = ref(null);

// 表格列配置；交互列通过具名插槽渲染。
/** 普通文本列沿用空值占位。 */
function formatTableCell(row, column) {
  return row[column.property] || "-";
}

const tableColumns = computed(() => reactive([
  {
    label: "部门名称",
    prop: "name",
  },
  {
    label: "负责人",
    align: "center",
    prop: "leader",
    formatter: formatTableCell,
  },
  {
    label: "联系电话",
    align: "center",
    prop: "phone",
    formatter: formatTableCell,
  },
  {
    label: "邮箱",
    align: "center",
    prop: "email",
    formatter: formatTableCell,
  },
  {
    label: "部门状态",
    align: "center",
    columnKey: "status",
    slot: "dictStatus",
  },
  {
    label: unref(t)('common.texts.operation'),
    align: "center",
    className: "small-padding fixed-width",
    slot: "actions",
  }
]));
</script>
