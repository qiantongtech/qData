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
        <el-button link type="primary" icon="View" @click="handleDetail(row)"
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

  <!-- 新增或修改数据元代码对话框 -->
  <el-dialog
    :title="title"
    v-model="open"
    width="800px"
    :append-to="$refs['app-container']"
    draggable
  >
    <el-form
      ref="dpDataElemCodeRef"
      :model="form"
      :rules="rules"
      label-width="80px"
    >
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="代码值" prop="codeValue">
            <el-input v-model="form.codeValue" placeholder="请输入代码值" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item
            label="代码名称"
            :show-overflow-tooltip="{ effect: 'light' }"
            prop="codeName"
          >
            <el-input v-model="form.codeName" placeholder="请输入代码名称" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item
            label="备注"
            :show-overflow-tooltip="{ effect: 'light' }"
            prop="remark"
          >
            <el-input
              v-model="form.remark"
              type="textarea"
              maxlength="256"
              show-word-limit
              placeholder="请输入备注"
            />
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
          <el-form-item label="代码值">
            <div class="form-readonly">{{ form.codeValue || "-" }}</div>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="代码名称">
            <div class="form-readonly">{{ form.codeName || "-" }}</div>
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

<script setup name="DataElemCodeDict">
import {
  listDpDataElemCode,
  getDpDataElemCode,
  delDpDataElemCode,
  addDpDataElemCode,
  updateDpDataElemCode,
  validateCodeValue,
} from "@/api/dp/dataElem/dataElem";
import { parseTime } from "@/utils/anivia";
const route = useRoute();
const { proxy } = getCurrentInstance();

const open = ref(false);
const openDetail = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");

const data = reactive({
  dpDataElemCodeDetail: {},
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    dataElemId: null,
    codeValue: null,
    codeName: null,
    createTime: null,
  },
  rules: {
    codeValue: [
      { required: true, message: "代码值不能为空", trigger: "blur" },
      { validator: validatorCodeValue, trigger: "blur" },
    ],
    codeName: [
      { required: true, message: "代码名称不能为空", trigger: "blur" },
    ],
  },
});

let id = route.query.id;

const { queryParams, form, dpDataElemCodeDetail, rules } = toRefs(data);

function validatorCodeValue(rule, value, callback) {
  if (value !== null && value !== undefined) {
    //调用接口判断是否存在重复的值
    var params = {
      id: form.value.id || null,
      dataElemId: id,
      codeValue: value,
    };
    validateCodeValue(params).then((res) => {
      if (res.data == 0) {
        callback(new Error("代码值已存在"));
      } else {
        callback();
      }
    });
  } else {
    callback();
  }
}

const tableRef = ref(null);

function handleQueryClick() {
  if (id == -1) return;
  queryParams.value.dataElemId = id;
  tableRef.value && tableRef.value.getList();
}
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
    { label: "代码值", prop: "codeValue", minWidth: 140 },
    { label: "代码名称", prop: "codeName", minWidth: 180 },
    { label: "创建人", prop: "createBy", minWidth: 120 },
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
  func: listDpDataElemCode,
  params: {
    dataElemId: route.query.id,
  },
});
function handleAdd() {
  reset();
  open.value = true;
  title.value = "新增数据元代码";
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
    codeValue: null,
    codeName: null,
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
  proxy.resetForm("dpDataElemCodeRef");
}
/** 详情按钮操作 */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getDpDataElemCode(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "数据元代码详情";
  });
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  getDpDataElemCode(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改数据元代码";
  });
}

/** 提交按钮 */
function submitForm() {
  proxy.$refs["dpDataElemCodeRef"].validate((valid) => {
    console.log(dpDataElemCodeDetail.value);
    form.value.dataElemId = id;
    if (valid) {
      if (form.value.id != null) {
        updateDpDataElemCode(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            handleQueryClick();
            //事件推送
            proxy.$bus.emit("data_elem_code_change");
          })
          .catch((error) => {});
      } else {
        addDpDataElemCode(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("新增成功");
            open.value = false;
            handleQueryClick();
            //事件推送
            proxy.$bus.emit("data_elem_code_change");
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
    .confirm('是否确认删除数据元代码编号为"' + _ids + '"的数据项？')
    .then(function () {
      return delDpDataElemCode(_ids);
    })
    .then(() => {
      handleQueryClick();
      //事件推送
      proxy.$bus.emit("data_elem_code_change");
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}
</script>
