﻿﻿<!--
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
    <el-container>
      <qt-tree
        ref="DeptTreeRef"
        :deptOptions="deptOptions"
        :leftWidth="leftWidth"
        :placeholder="'请输入业务术语类目'"
        @node-click="handleNodeClick"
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
              icon="Plus"
              @click="handleAdd"
              v-hasPermi="['da:term:add']"
            >
              新增
            </el-button>
            <!--            <el-button
              type="danger"
              plain
              icon="Delete"
              :disabled="!store.rows.length"
              @click="handleDelete"
              v-hasPermi="['da:term:remove']"
            >
              删除
            </el-button>-->
          </template>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #category="{ row }">
              <el-tag type="primary" effect="light">{{ row.catName || "-" }}</el-tag>
            </template>
            <template #status="{ row }">
              <el-switch
                :model-value="row.status"
                :loading="statusLoading[row.id]"
                active-color="#13ce66"
                inactive-color="#ff4949"
                active-value="1"
                inactive-value="0"
                @change="handleStatusChange(row, $event)"
              />
            </template>
            <template #handle="{ row }">
              <el-button
                link
                type="primary"
                icon="view"
                @click="handleDetail(row)"
                v-hasPermi="['da:term:query']"
                >详情</el-button
              >
              <el-button
                link
                type="primary"
                icon="Edit"
                @click="handleUpdate(row)"
                :disabled="row.status == 1"
                :loading="editLoading[row.id]"
                v-hasPermi="['da:term:edit']"
                >修改</el-button
              >
              <el-button
                link
                type="danger"
                icon="Delete"
                :disabled="row.status == 1"
                @click="handleDelete(row)"
                v-hasPermi="['da:term:remove']"
                >删除</el-button
              >
            </template>
          </qt-table>
        </qt-wrap>
      </el-main>
    </el-container>

    <!-- 添加或修改术语管理对话框 -->
    <el-dialog
      :title="title"
      v-model="open"
      width="800px"
      :append-to="$refs['app-container']"
      draggable
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ title }}
        </span>
      </template>
      <el-form
        ref="AttTagRef"
        :model="form"
        :rules="rules"
        label-width="110px"
        @submit.prevent
      >
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="业务术语类目" prop="catCode">
              <el-tree-select
                filterable
                v-model="form.catCode"
                :data="deptOptions"
                :props="{ value: 'code', label: 'name', children: 'children' }"
                value-key="ID"
                placeholder="请选择业务术语类目"
                check-strictly
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="术语名称" prop="name">
              <el-input
                v-model="form.name"
                placeholder="请输入术语名称"
                maxlength="50个字符"
                @blur="trimFormTextField('name')"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              label="近义词"
              prop="nearSynonyms"
              tip="如果有多个请用英文逗号分隔"
            >
              <el-input
                v-model="form.nearSynonyms"
                placeholder="请输入近义词"
                maxlength="50个字符"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item
              label="同义词"
              prop="synonyms"
              tip="如果有多个请用英文逗号分隔"
            >
              <el-input
                v-model="form.synonyms"
                placeholder="请输入同义词"
                maxlength="50个字符"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <qt-form-item
              label="状态"
              prop="status"
              :tip="{
                content:
                  '启用状态表示该术语可用于打标数据术语；禁用后无法再被使用，但已有术语仍保留。',
              }"
            >
              <el-radio-group v-model="form.status">
                <el-radio
                  v-for="dict in dp_model_status"
                  :key="dict.value"
                  :label="dict.value"
                  >{{ dict.label }}</el-radio
                >
              </el-radio-group>
            </qt-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="描述" prop="description">
              <el-input
                v-model="form.description"
                type="textarea"
                placeholder="请输入描述"
                maxlength="500个字符"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancel">取 消</el-button>
          <el-button
            type="primary"
            @click="submitForm"
            :loading="submitLoading"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="AttTag">
import {
  listAttTag,
  getAttTag,
  delAttTag,
  addAttTag,
  updateAttTag,
} from "@/api/da/term/tag.js";
import QtTree from "@/components/QtTree/index.vue";
import { listAttTagCat } from "@/api/da/term/tagCat.js";
import { getCurrentInstance, ref, reactive, toRefs } from "vue";
import { useRouter } from "vue-router";

const { proxy } = getCurrentInstance();
const { dp_model_status } = proxy.useDict("dp_model_status");
const router = useRouter();

const deptOptions = ref(undefined);
const leftWidth = ref(280); // 初始左侧宽度
const store = reactive({
  rows: [],
});
function getDeptTree() {
  listAttTagCat({ validFlag: true }).then((response) => {
    deptOptions.value = proxy.handleTree(response.data, "id", "parentId");
    deptOptions.value = [
      {
        name: "业务术语类目",
        value: "",
        id: 0,
        children: deptOptions.value,
      },
    ];
  });
}
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
      onSelectionChange: function (rows) {
        store.rows = rows;
      },
      onRowDblclick: handleDetail,
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "术语名称",
      prop: "name",
      align: "left",
      width: 180,
      showOverflowTooltip: { effect: "light" },
      link: {
        external: handleDetail,
      },
    },
    {
      label: "分类",
      prop: "catName",
      slot: "category",
      align: "left",
      width: 150,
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
      label: "资产字段数量",
      prop: "aeestCount",
      sortable: true,
      sortableKey: "aeest_count",
      width: 120,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      width: 120,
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
      width: 150,
      sortable: true,
      sortableKey: "create_time",
      date: true,
    },
    {
      label: "操作",
      width: 240,
      fixed: "right",
      slot: "handle",
    },
  ],
  func: listAttTag,
  params: {
    catCode: null,
  },
});

const searchStore = reactive({
  items: [
    {
      label: "术语名称",
      prop: "name",
      align: "left",
      component: { is: "input", placeholder: "请输入术语名称" },
    },
    {
      label: "创建人",
      prop: "createBy",
      component: { is: "input", placeholder: "请输入创建人" },
    },
    {
      label: "状态",
      prop: "status",
      component: {
        is: "select",
        placeholder: "请选择状态",
        options: dp_model_status,
      },
    },
  ],
});

function handleNodeClick(data) {
  tableStore.params.catCode = data.code;
  tableRef.value.getList();
}

function handleQueryClick() {
  tableRef.value.getList();
}
let DeptTreeRef = ref(null);
function handleResetQueryClick() {
  if (DeptTreeRef.value?.resetTree) {
    DeptTreeRef.value.resetTree();
  }
  tableStore.params.catCode = null;
  tableRef.value.resetQuery();
}

/** 启用禁用开关 */
const statusLoading = reactive({});
async function handleStatusChange(row, status) {
  if (statusLoading[row.id]) return;
  const text = status === "1" ? "启用" : "禁用";
  statusLoading[row.id] = true;
  try {
    await proxy.$modal.confirm(`确认要${text}术语“${row.name}”吗？`);
    await updateAttTag({ id: row.id, status });
    row.status = status;
    proxy.$modal.msgSuccess("操作成功");
    tableRef.value.getList();
  } catch {
    // 请求失败时保留原状态，接口错误由请求拦截器提示。
  } finally {
    delete statusLoading[row.id];
  }
}

const open = ref(false);
const title = ref("");
const submitLoading = ref(false);
const editLoading = reactive({});
const data = reactive({
  form: {},
  rules: {
    name: [
      { required: true, message: "请输入术语名称", trigger: "blur" },
      { whitespace: true, message: "术语名称不能为空", trigger: "blur" }
    ],
    catCode: [
      {
        required: true,
        message: "请选择业务术语类目",
        trigger: "change",
      },
    ],
    status: [{ required: true, message: "请选择状态", trigger: "change" }],
  },
});

const { form, rules } = toRefs(data);

function trimFormTextField(prop) {
  const value = form.value[prop];
  if (typeof value === "string") {
    form.value[prop] = value.trim();
  }
}

// 取消按钮
function cancel() {
  open.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    name: null,
    description: null,
    catCode: null,
    aeestCount: null,
    status: "1",
    nearSynonyms: null,
    synonyms: null,
    remark: null,
  };
  proxy.resetForm("AttTagRef");
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "新增术语";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  editLoading[row.id] = true;
  reset();
  const _id = row.id;
  getAttTag(_id)
    .then((response) => {
      form.value = response.data;
      open.value = true;
      title.value = "修改术语";
    })
    .finally(() => {
      editLoading[row.id] = false;
    });
}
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
/** 详情按钮操作 */
function handleDetail(row) {
  routeTo("/da/term/detail", row);
}

/** 提交按钮 */
function submitForm() {
  trimFormTextField("name");
  proxy.$refs["AttTagRef"].validate((valid) => {
    if (valid) {
      submitLoading.value = true;
      if (form.value.id != null) {
        form.value.status = null;
        updateAttTag(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            tableRef.value.getList();
          })
          .catch(() => {})
          .finally(() => {
            submitLoading.value = false;
          });
      } else {
        addAttTag(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            tableRef.value.getList();
          })
          .catch(() => {})
          .finally(() => {
            submitLoading.value = false;
          });
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  let _ids = null;
  if (row?.id) {
    _ids = row.id;
  } else {
    _ids = store.rows.map((item) => item.id).join(",");
  }
  if (!_ids) return;

  proxy.$modal
    .confirm('是否确认删除术语编号为"' + _ids + '"的数据项？')
    .then(function () {
      return Array.isArray(_ids)
        ? Promise.all(_ids.map((id) => delAttTag(id)))
        : delAttTag(_ids);
    })
    .then(() => {
      tableRef.value.getList();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {
      // 用户取消删除操作
    });
}

getDeptTree();
</script>
