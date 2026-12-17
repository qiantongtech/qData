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
  <el-dialog
    :model-value="visible"
    title="全局参数配置"
    class="medium-dialog"
    draggable
    @update:model-value="emit('update:visible', $event)"
    @open="handleOpen"
  >
    <QtGuideTipPanel :title="GLOBAL_PARAMS_GUIDE" type="hint" class="mb15" />

    <qt-wrap
      :columns="tableStore.columns"
      :tableRef="tableRef"
      :config="{
        fullContent: false,
        searchShadow: false,
        searchPadding: false,
        actions: { table: { show: false } },
      }"
    >
      <template #actions-data>
        <el-row :gutter="15" class="btn-style">
          <el-col :span="1.5">
            <el-button type="primary" plain @click="openEditor()">
              <i class="iconfont-mini icon-xincheng mr5"></i>新增参数
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="primary" plain @click="handleResetDefault">
              <i class="iconfont-mini icon-zhongzhi mr5"></i>一键还原默认
            </el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              plain
              :disabled="!selection.length"
              @click="handleBatchDelete"
            >
              <i class="iconfont-mini icon-shanchu mr5"></i>批量删除
            </el-button>
          </el-col>
        </el-row>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #type="{ row }">
          <qt-dict-tag :options="PARAM_TYPE_OPTIONS" :value="row.type" />
        </template>
        <template #value="{ row }">
          {{ PARAM_TYPE_PREFIX[row.type] }}{{ row.value || "-" }}
        </template>
        <template #enabled="{ row }">
          <el-switch v-model="row.enabled" />
        </template>
        <template #action="{ row }">
          <el-button link type="primary" icon="Edit" @click="openEditor(row)"
            >修改</el-button
          >
          <el-button link type="danger" icon="Delete" @click="handleDelete(row)"
            >删除</el-button
          >
        </template>
      </qt-table>
    </qt-wrap>

    <template #footer>
      <el-button @click="emit('update:visible', false)">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>

  <el-dialog
    v-model="editorVisible"
    :title="editor.index === null ? '新增参数' : '修改参数'"
    width="600px"
    destroy-on-close
  >
    <el-form
      ref="editorFormRef"
      :model="editor.form"
      :rules="rules"
      label-width="110px"
      @submit.prevent
    >
      <el-form-item label="参数类型" prop="type">
        <el-radio-group
          v-model="editor.form.type"
          @change="handleEditorTypeChange"
        >
          <el-radio
            v-for="item in PARAM_TYPE_OPTIONS"
            :key="item.value"
            :label="item.value"
          >
            {{ item.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="参数名称" prop="name">
        <el-input
          v-model="editor.form.name"
          placeholder="请输入参数名称"
          maxlength="50"
        />
      </el-form-item>

      <el-form-item
        v-if="editor.form.type === 'fixed'"
        label="参数值"
        prop="value"
      >
        <el-input
          v-model="editor.form.value"
          placeholder="请输入固定参数值"
          maxlength="50"
        />
      </el-form-item>

      <el-form-item
        v-if="editor.form.type === 'time'"
        label="时间算法"
        prop="value"
      >
        <el-select
          v-model="editor.form.value"
          placeholder="请选择时间算法"
          class="w100"
        >
          <el-option
            v-for="item in TIME_ALGORITHM_OPTIONS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>

      <template v-if="editor.form.type === 'id'">
        <el-form-item label="初始值" prop="value">
          <el-input
            v-model="editor.form.value"
            placeholder="请输入ID增量参数初始值"
          />
        </el-form-item>
        <el-form-item label="重置方式" prop="resetMethod">
          <el-select
            v-model="editor.form.resetMethod"
            placeholder="请选择重置方式"
            class="w100"
          >
            <el-option
              v-for="item in ID_RESET_OPTIONS"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </template>

      <el-form-item label="OI字段" prop="targetField">
        <el-input
          v-model="editor.form.targetField"
          placeholder="请输入参数要替换的字段名"
          maxlength="50"
        />
      </el-form-item>
      <el-form-item label="参数描述" prop="remark">
        <el-input
          v-model="editor.form.remark"
          type="textarea"
          :rows="3"
          maxlength="256字符"
          show-word-limit
          placeholder="请输入参数描述"
        />
      </el-form-item>
      <QtGuideTipPanel
        v-if="editor.form.type === 'id'"
        title="请在编辑「输入配置」中选择对应的游标字段，任务成功后，系统会记录该字段本次同步的最大值ID，下次执行时该字段将用于增量查询。"
        type="hint"
        class="mb15"
        allow-wrap
      />
      <el-form-item label="参数状态" prop="enabled">
        <el-switch v-model="editor.form.enabled" active-text="启用" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="editorVisible = false">取消</el-button>
      <el-button type="primary" @click="handleEditorConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup name="OfflineSyncGlobalParams">
import { computed, getCurrentInstance, reactive, ref, nextTick } from "vue";
import {
  GLOBAL_PARAMS_GUIDE,
  PARAM_TYPE_OPTIONS,
  PARAM_TYPE_PREFIX,
} from "../model.js";

const { proxy } = getCurrentInstance();

const TIME_ALGORITHM_OPTIONS = [
  { label: "今天", value: "$[yyyyMMdd]" },
  { label: "上一天", value: "$[yyyyMMdd-1]" },
  { label: "上一小时", value: "$[hh24miss-1/24]" },
  { label: "上一分钟", value: "$[hh24miss-1/24/60]" },
  { label: "上一月", value: "$[add_months(yyyyMM,-1)]" },
  { label: "上一年", value: "$[add_months(yyyyMM,-12)]" },
];

const ID_RESET_OPTIONS = [
  {
    label: "任务成功后自动更新为本次同步的最大 ID",
    value: "ON_SUCCESS_MAX_ID",
  },
];

// 一键还原默认写死这三条, 口径与需求示例一致
const DEFAULT_PARAMS = [
  {
    name: "biz_date",
    type: "time",
    value: "$[yyyyMMdd-1]",
    resetMethod: "",
    targetField: "",
    remark: "业务日期(前一天)",
    preview: "2026-08-22",
    enabled: true,
  },
  {
    name: "open_id_cursor",
    type: "id",
    value: "0",
    resetMethod: "ON_SUCCESS_MAX_ID",
    targetField: "id",
    remark: "自增ID增量字段",
    preview: "123456",
    enabled: true,
  },
  {
    name: "status",
    type: "fixed",
    value: "ACTIVE",
    resetMethod: "",
    targetField: "",
    remark: "业务状态",
    preview: "ACTIVE",
    enabled: true,
  },
];

const props = defineProps({
  visible: { type: Boolean, default: false },
  list: { type: Array, default: () => [] },
});
const emit = defineEmits(["update:visible", "update:list"]);

const REQUIRED_TRIGGER = ["blur", "change"];

// 同一 prop=value 在三种参数类型下口径不同, 提示语跟随当前类型
const VALUE_REQUIRED_MESSAGE = {
  fixed: "请输入参数值",
  time: "请选择时间算法",
  id: "请输入ID增量参数初始值",
};

const rows = ref([]);
const selection = ref([]);
const tableRef = ref(null);

const tableStore = reactive({
  config: {
    autoPagination: true,
    table: {
      rowKey: "__key",
      onSelectionChange: (sel) => {
        selection.value = sel;
      },
    },
  },
  func: () => Promise.resolve({ data: rows.value }),
  columns: [
    { type: "selection", width: 45 },
    { label: "编号", type: "index", width: 80, align: "left", sortable: true },
    {
      label: "参数名称",
      prop: "name",
      width: 130,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "参数类型", width: 120, slot: "type" },
    {
      label: "参数值/表达式",
      slot: "value",
      width: 180,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "OI字段", prop: "targetField", width: 110, align: "left" },
    { label: "当前值", prop: "preview", width: 120, align: "left" },
    {
      label: "描述",
      prop: "remark",
      width: 140,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "状态", slot: "enabled", width: 100, align: "left" },
    {
      label: "操作",
      slot: "action",
      width: 150,
      align: "left",
      fixed: "right",
    },
  ],
});

const editorVisible = ref(false);
const editorFormRef = ref(null);
const editor = reactive({ index: null, form: createEditorForm() });

const rules = computed(() => ({
  type: [
    { required: true, message: "请选择参数类型", trigger: REQUIRED_TRIGGER },
  ],
  name: [
    { required: true, message: "请输入参数名称", trigger: REQUIRED_TRIGGER },
  ],
  value: [
    {
      required: true,
      message: VALUE_REQUIRED_MESSAGE[editor.form.type],
      trigger: REQUIRED_TRIGGER,
    },
  ],
}));

/**
 * 生成空的编辑表单
 * @returns {Object} 表单数据
 */
function createEditorForm() {
  return {
    name: "",
    type: "fixed",
    value: "",
    resetMethod: "",
    targetField: "",
    remark: "",
    preview: "",
    enabled: true,
  };
}

/**
 * 弹窗打开时以父级数据为准, 未配置过则直接给出默认参数
 */
function handleOpen() {
  rows.value = (props.list.length ? props.list : DEFAULT_PARAMS).map(
    (item, index) => ({
      ...item,
      __key: `${item.name}_${index}`,
    })
  );
  selection.value = [];
  nextTick(() => {
    tableRef.value?.getList();
  });
}

/**
 * 切换参数类型时清空取值, 避免三种口径互相残留
 * @param {String} type 参数类型
 */
function handleEditorTypeChange(type) {
  editor.form.value = "";
  editor.form.resetMethod = type === "id" ? ID_RESET_OPTIONS[0].value : "";
}

/**
 * 打开新增/修改表单
 * @param {Object} [row] 被修改的参数行
 */
function openEditor(row) {
  editor.index = row ? rows.value.indexOf(row) : null;
  editor.form = row ? { ...row } : createEditorForm();
  editorVisible.value = true;
}

/**
 * 时间类参数按表达式口径给出一个示意值, 其他类型直接展示取值
 * @param {Object} form 编辑表单
 * @returns {String} 当前值示意
 */
function buildPreview(form) {
  if (form.type !== "time") return form.value;
  const now = new Date();
  const pad = (num) => String(num).padStart(2, "0");
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(
    now.getDate()
  )}`;
}

/**
 * 提交新增/修改, 写回当前页数据
 */
async function handleEditorConfirm() {
  const passed = await editorFormRef.value?.validate().then(
    () => true,
    () => false
  );
  if (!passed) return;
  const payload = { ...editor.form };
  payload.preview = buildPreview(payload);
  if (editor.index === null) {
    rows.value.push({ ...payload, __key: `${payload.name}_${Date.now()}` });
  } else {
    rows.value.splice(editor.index, 1, {
      ...rows.value[editor.index],
      ...payload,
    });
  }
  tableRef.value?.getList();
  editorVisible.value = false;
}

/**
 * 删除单行
 * @param {Object} row 当前行数据
 */
function handleDelete(row) {
  const index = rows.value.findIndex((item) => item.__key === row.__key);
  if (index > -1) {
    rows.value.splice(index, 1);
    tableRef.value?.getList();
  }
}

/**
 * 批量删除勾选行
 */
function handleBatchDelete() {
  rows.value = rows.value.filter((item) => !selection.value.includes(item));
  selection.value = [];
  tableRef.value?.getList();
}

/**
 * 还原为默认三条参数
 */
function handleResetDefault() {
  proxy.$modal
    .confirm("确认要还原为默认全局参数吗？\n当前配置将被覆盖。")
    .then(() => {
      rows.value = DEFAULT_PARAMS.map((item, index) => ({
        ...item,
        __key: `${item.name}_${index}`,
      }));
      selection.value = [];
      tableRef.value?.getList();
    })
    .catch(() => {});
}

/**
 * 确认: 把弹窗数据回写给父级并关闭
 */
function handleConfirm() {
  emit(
    "update:list",
    rows.value.map((row) => ({
      name: row.name,
      type: row.type,
      value: row.value,
      resetMethod: row.resetMethod,
      targetField: row.targetField,
      remark: row.remark,
      preview: row.preview,
      enabled: row.enabled,
    }))
  );
  emit("update:visible", false);
}
</script>
