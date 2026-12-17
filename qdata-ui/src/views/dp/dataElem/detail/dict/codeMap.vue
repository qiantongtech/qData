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
  <qt-wrap
    :columns="tableStore.columns"
    :tableRef="tableRef"
    :config="{ fullContent: false, actions: { table: { search: false } } }"
  >
    <template #actions-data>
      <el-button
        type="primary"
        plain
        @click="handleAdd"
        @mousedown="(e) => e.preventDefault()"
      >
        <i class="iconfont-mini icon-xinzeng mr5"></i>新增
      </el-button>
    </template>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #action="{ row }">
        <el-button
          link
          type="primary"
          icon="View"
          @click="handleDetail(row, true)"
          >详情</el-button
        >
        <el-button link type="primary" icon="Edit" @click="handleUpdate(row)"
          >修改</el-button
        >
        <el-button link type="danger" icon="Delete" @click="handleDelete(row)"
          >删除</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>

  <!-- 新增或修改数据元代码映射对话框 -->
  <el-dialog
    :title="title"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
  >
    <el-form ref="dpCodeMapRef" :model="form" :rules="rules" label-width="80px">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="原始值" prop="originalValue">
            <el-input v-model="form.originalValue" placeholder="请输入原始值" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="代码名" prop="codeName">
            <el-select
              v-model="form.codeName"
              placeholder="请选择代码名"
              @change="handleCodeNameChange"
            >
              <el-option
                v-for="item in dpDataElemCodeList"
                :key="item.id"
                :label="item.codeName"
                :value="item.codeName"
              />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="代码值" prop="codeValue">
            <el-input v-model="form.codeValue" placeholder="代码值" disabled />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm"
          >确 定</el-button
        >
      </div>
    </template>
  </el-dialog>

  <!-- 详情对话框 -->
  <el-dialog
    :title="title"
    v-model="openDetail"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
  >
    <el-form :model="form" label-width="100px">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="编号">
            <div class="form-readonly">{{ form.id || "-" }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="原始值">
            <div class="form-readonly">{{ form.originalValue || "-" }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="代码名">
            <div class="form-readonly">{{ form.codeName || "-" }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="代码值">
            <div class="form-readonly">{{ form.codeValue || "-" }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="创建人">
            <div class="form-readonly">{{ form.createBy || "-" }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="创建时间">
            <div class="form-readonly">
              {{ parseTime(form.createTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="更新人">
            <div class="form-readonly">{{ form.updateBy || "-" }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="更新时间">
            <div class="form-readonly">
              {{ parseTime(form.updateTime, "{y}-{m}-{d} {h}:{i}") || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="openDetail = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="DataElemCodeMap">
import {
  listDpCodeMap,
  getDpCodeMap,
  delDpCodeMap,
  addDpCodeMap,
  updateDpCodeMap,
  listDpDataElemCode,
} from "@/api/dp/dataElem/dataElem";
import { parseTime } from "@/utils/anivia";
const route = useRoute();
const { proxy } = getCurrentInstance();

const dpDataElemCodeList = ref([]);

const open = ref(false);
const openDetail = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");
const id = ref(route.query.id);

watch(
  () => route.query.id,
  (newId) => {
    if (newId !== id.value) {
      id.value = newId;
      if (newId) {
        getDpDataElemCodeList();
      }
    }
  },
  { immediate: true }
);

const data = reactive({
  dpCodeMapDetail: {},
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dataElemId: null,
    originalValue: null,
    codeName: null,
    codeValue: null,
    createTime: null,
  },
  rules: {
    originalValue: [
      { required: true, message: "原始值不能为空", trigger: "blur" },
    ],
    codeName: [
      { required: true, message: "代码名不能为空", trigger: "change" },
    ],
  },
});

const { queryParams, form, dpCodeMapDetail, rules } = toRefs(data);

/** 查询数据元代码映射列表 */
const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      height: 360,
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, minWidth: 60, sortable: true },
    {
      label: "原始值",
      prop: "originalValue",
      width: 210,
      minWidth: 210,
      showOverflowTooltip: { effect: "light" },
    },

    {
      label: "代码名",
      prop: "codeName",
      width: 220,
      minWidth: 220,
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "代码值",
      prop: "codeValue",
      width: 180,
      minWidth: 180,
      showOverflowTooltip: { effect: "light" },
    },
    { label: "创建人", prop: "createBy", align: "left", minWidth: 120 },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      width: 160,
      minWidth: 160,
      date: true,
    },

    { label: "操作", width: 300, minWidth: 300, fixed: "right", slot: "action" },
  ],
  func: listDpCodeMap,
  params: {
    dataElemId: route.query.id,
  },
});
function handleQueryClick() {
  if (id.value == -1) return;
  route.query.id = id.value;
  tableRef.value && tableRef.value.getList();
}

function getDpDataElemCodeList() {
  listDpDataElemCode({ dataElemId: route.query.id }).then((response) => {
    dpDataElemCodeList.value = response.data.rows;
  });
}

// 取消按钮
function cancel() {
  open.value = false;
  openDetail.value = false;
  reset();
}

// 表单重置
function reset() {
  form.value = {
    id: null,
    dataElemId: null,
    originalValue: null,
    codeName: null,
    codeValue: null,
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
  proxy.resetForm("dpCodeMapRef");
}
/** 新增按钮操作 */
function handleAdd() {
  reset();
  openDetail.value = false;
  getDpDataElemCodeList();
  open.value = true;
  title.value = "新增数据元代码映射";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  openDetail.value = false;
  const _id = row.id || ids.value;
  getDpCodeMap(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改数据元代码映射";
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getDpCodeMap(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "数据元代码映射详情";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["dpCodeMapRef"].validate((valid) => {
    if (valid) {
      form.value.dataElemId = id.value;
      if (form.value.id != null) {
        updateDpCodeMap(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            handleQueryClick();
          })
          .catch((error) => {});
      } else {
        addDpCodeMap(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            handleQueryClick();
          })
          .catch((error) => {});
      }
    }
  });
}

/** 删除按钮操作 */
function handleDelete(row) {
  const _ids = row.id || ids.value;
  proxy.$modal
    .confirm('是否确认删除数据元代码映射编号为"' + _ids + '"的数据项？')
    .then(function () {
      return delDpCodeMap(_ids);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

// 新增代码名选择处理函数
function handleCodeNameChange(value) {
  const selectedCode = dpDataElemCodeList.value.find(
    (item) => item.codeName === value
  );
  if (selectedCode) {
    form.value.codeValue = selectedCode.codeValue;
  }
}
</script>
