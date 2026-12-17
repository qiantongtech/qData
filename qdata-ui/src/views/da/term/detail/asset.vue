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
      <GuideTipPanel
        type="plain"
        title="展示当前资产所包含的字段明细，包括字段名称、注释、数据类型及长度等元数据信息。"
      />
    </template>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #action="{ row }">
        <el-button
          link
          type="danger"
          icon="Delete"
          style="padding-left: 14px"
          @click="handleDelete(row)"
          >删除</el-button
        >
      </template>
    </qt-table>
  </qt-wrap>

  <!-- 添加或修改标签管理对话框 -->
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
      ref="AttTagRef"
      :model="form"
      :rules="rules"
      label-width="80px"
      @submit.prevent
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="编码" prop="code">
            <el-input
              v-model="form.code"
              placeholder="请输入编码"
              maxlength="50个字符"
              @blur="trimAssetTextField('code')"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="名称" prop="name">
            <el-input
              v-model="form.name"
              placeholder="请输入名称"
              maxlength="50个字符"
              @blur="trimAssetTextField('name')"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="描述" prop="description">
            <el-input
              v-model="form.description"
              placeholder="请输入描述"
              maxlength="256个字符"
              type="textarea"
              show-word-limit
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类目编码" prop="catCode">
            <el-input
              v-model="form.catCode"
              placeholder="请输入类目编码"
              maxlength="50个字符"
              @blur="trimAssetTextField('catCode')"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="术语数量" prop="aeestCount">
            <el-input v-model="form.aeestCount" placeholder="请输入术语数量" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-input
              v-model="form.status"
              placeholder="请输入状态"
              maxlength="50个字符"
              @blur="trimAssetTextField('status')"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="扩展信息别名" prop="allas">
            <el-input
              v-model="form.allas"
              placeholder="请输入扩展信息别名"
              maxlength="50个字符"
              @blur="trimAssetTextField('allas')"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="近义词" prop="nearSynonyms">
            <el-input
              v-model="form.nearSynonyms"
              placeholder="请输入近义词"
              maxlength="256字符"
            />
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="同义词" prop="synonyms">
            <el-input
              v-model="form.synonyms"
              placeholder="请输入同义词"
              maxlength="256字符"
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

  <!-- 标签管理详情对话框 -->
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
    <el-form ref="AttTagRef" :model="form" label-width="80px">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="编码" prop="code">
            <div>
              {{ form.code }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="名称" prop="name">
            <div>
              {{ form.name }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="描述" prop="description">
            <div>
              {{ form.description }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类目编码" prop="catCode">
            <div>
              {{ form.catCode }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="术语数量" prop="aeestCount">
            <div>
              {{ form.aeestCount }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <div>
              {{ form.status }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="扩展信息别名" prop="allas">
            <div>
              {{ form.allas }}
            </div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="近义词" prop="nearSynonyms">
            <div>
              {{ form.nearSynonyms }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="同义词" prop="synonyms">
            <div>
              {{ form.synonyms }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="cancel">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="asset">
import {
  listAttTag,
  getAttTag,
  delAttTag,
  addAttTag,
  updateAttTag,
} from "@/api/da/term/tag.js";
import { pageListByIds } from "@/api/da/asset/assetColumn.js";
import { delByTagIdAndAesstId } from "@/api/da/term/tagAssetRel.js";
const { proxy } = getCurrentInstance();
const { da_assets_status, da_asset_source, da_asset_type } = proxy.useDict(
  "da_assets_status",
  "da_asset_source",
  "da_asset_type"
);
const AttTagList = ref([]);

const open = ref(false);
const openDetail = ref(false);
const ids = ref([]);
const single = ref(true);
const multiple = ref(true);
const title = ref("");

const defaultSort = ref({ prop: "create_time", order: "desc" });
const props = defineProps({
  termId: { type: [String, Number], required: true },
});
const data = reactive({
  AttTagDetail: {},
  form: {},
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    code: null,
    name: null,
    description: null,
    catCode: null,
    aeestCount: null,
    status: null,
    allas: null,
    nearSynonyms: null,
    synonyms: null,
    createTime: null,
  },
  rules: {
    code: [{ max: 50, message: "编码不能超过50个字符", trigger: "blur" }],
    name: [{ max: 50, message: "名称不能超过50个字符", trigger: "blur" }],
    description: [
      { max: 500, message: "描述不能超过500个字符", trigger: "blur" },
    ],
    catCode: [
      { max: 50, message: "类目编码不能超过50个字符", trigger: "blur" },
    ],
    aeestCount: [
      { validator: validateAssetCount, trigger: ["blur", "change"] },
    ],
    status: [{ max: 50, message: "状态不能超过50个字符", trigger: "blur" }],
    allas: [
      { max: 50, message: "扩展信息别名不能超过50个字符", trigger: "blur" },
    ],
    nearSynonyms: [
      { max: 255, message: "近义词不能超过255个字符", trigger: "blur" },
    ],
    synonyms: [
      { max: 255, message: "同义词不能超过255个字符", trigger: "blur" },
    ],
    remark: [{ max: 500, message: "备注不能超过500个字符", trigger: "blur" }],
  },
});

const { queryParams, form, AttTagDetail, rules } = toRefs(data);

function trimAssetTextField(prop) {
  const value = form.value[prop];
  if (typeof value === "string") {
    form.value[prop] = value.trim();
  }
}

function validateAssetCount(rule, value, callback) {
  if (value === null || value === undefined || value === "") {
    callback();
    return;
  }

  const text = String(value).trim();
  if (!/^-?\d+$/.test(text)) {
    callback(new Error("请输入数字"));
    return;
  }
  if (Number(text) < 0) {
    callback(new Error("术语数量不能为负数"));
    return;
  }
  callback();
}

const tableRef = ref(null);
const tableStore = reactive({
  config: {
    sort: true,
    table: {
      stripe: true,
      rowKey: "id",
      defaultSort: { prop: "create_time", order: "descending" },
    },
  },
  columns: [
    { label: "编号", prop: "id", width: 60, sortable: true },
    {
      label: "字段名称",
      prop: "columnName",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "字段注释",
      prop: "columnComment",
      align: "left",
      showOverflowTooltip: { effect: "light" },
      width: 230,
    },
    {
      label: "数据类型",
      prop: "columnType",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },

    // { label: "术语类型", prop: "type", dict: "da_asset_type" },
    {
      label: "长度",
      prop: "columnLength",
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建人",
      prop: "createBy",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "创建时间",
      prop: "createTime",
      sortable: true,
      sortableKey: "create_time",
      date: true,
      width: 160,
    },

    { label: "操作", width: 120, fixed: "right", slot: "action" },
  ],
  func: (params) => pageListByIds({ ...params, termId: props.termId }),
  params: queryParams.value,
});
function handleQueryClick() {
  tableRef.value && tableRef.value.getList();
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
    code: null,
    name: null,
    description: null,
    catCode: null,
    aeestCount: null,
    status: "1",
    allas: null,
    nearSynonyms: null,
    synonyms: null,
    validFlag: true,
    delFlag: null,
    createBy: null,
    creatorId: null,
    createTime: null,
    updateBy: null,
    updaterId: null,
    updateTime: null,
    remark: null,
  };
  proxy.resetForm("AttTagRef");
}

/** 搜索按钮操作 */
function handleQuery() {
  queryParams.value.pageNum = 1;
  handleQueryClick();
}

/** 重置按钮操作 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

// 多选框选中数据
function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.id);
  single.value = selection.length != 1;
  multiple.value = !selection.length;
}

/** 排序触发事件 */
function handleSortChange(column, prop, order) {
  queryParams.value.orderByColumn = column.prop;
  queryParams.value.isAsc = column.order;
  handleQueryClick();
}

/** 新增按钮操作 */
function handleAdd() {
  reset();
  open.value = true;
  title.value = "添加标签管理";
}

/** 修改按钮操作 */
function handleUpdate(row) {
  reset();
  const _id = row.id || ids.value;
  getAttTag(_id).then((response) => {
    form.value = response.data;
    open.value = true;
    title.value = "修改标签管理";
  });
}

/** 详情按钮操作 */
function handleDetail(row) {
  reset();
  const _id = row.id || ids.value;
  getAttTag(_id).then((response) => {
    form.value = response.data;
    openDetail.value = true;
    title.value = "标签管理详情";
  });
}

/** 提交按钮 */
function submitForm() {
  ["code", "name", "catCode", "status", "allas"].forEach(
    trimAssetTextField
  );
  proxy.$refs["AttTagRef"].validate((valid) => {
    if (valid) {
      if (form.value.id != null) {
        updateAttTag(form.value)
          .then((response) => {
            proxy.$modal.msgSuccess("修改成功");
            open.value = false;
            handleQueryClick();
          })
          .catch((error) => {});
      } else {
        addAttTag(form.value)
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
  let map = {
    termId: props.termId,
    columnId: row.id,
  };
  proxy.$modal
    .confirm('是否确认删除为"' + _ids + '"的数据项？')
    .then(function () {
      return delByTagIdAndAesstId(map);
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

function handleDeleteAll() {
  if (!ids.value.length) return;
  proxy.$modal
    .confirm("是否确认批量删除选中的数据项？")
    .then(function () {
      return Promise.all(
        ids.value.map((id) =>
          delByTagIdAndAesstId({ termId: props.termId, columnId: id })
        )
      );
    })
    .then(() => {
      handleQueryClick();
      proxy.$modal.msgSuccess("删除成功");
    })
    .catch(() => {});
}

/** 导出按钮操作 */
function handleExport() {
  proxy.download(
    "att/AttTag/export",
    {
      ...queryParams.value,
    },
    `AttTag_${new Date().getTime()}.xlsx`
  );
}

</script>
