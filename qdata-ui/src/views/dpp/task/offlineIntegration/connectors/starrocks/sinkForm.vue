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
  <starrocks-endpoint-form
    ref="formRef"
    :model-value="modelValue"
    :readonly="readonly"
    :upstream-fields="upstreamFields"
    side="sink"
    @update:model-value="emit('update:modelValue', $event)"
    @schema-change="handleSchemaChange"
  >
    <template #before-table="{ config, update }">
      <qt-form-item
        label="目标表配置"
        prop="target_table_mode"
        :rules="requireSelection('请选择目标表配置')"
        tip="自动创建表由平台在同步启动前执行建表 SQL；若表已存在则不修改表结构。"
      >
        <el-radio-group
          :model-value="config.target_table_mode"
          @update:model-value="changeTableMode($event, update)"
        >
          <el-radio value="existing">使用已有表</el-radio>
          <el-radio value="new">自动创建表</el-radio>
        </el-radio-group>
      </qt-form-item>
    </template>

    <template #after-table="{ config, update, isAutoCreate }">
      <qt-form-item
        v-if="isAutoCreate"
        label="目标表名称"
        prop="target_table_name"
        :rules="tableNameRules"
        tip="仅输入表名；不能包含数据库前缀或特殊字符。"
      >
        <el-input
          :model-value="config.target_table_name"
          clearable
          placeholder="请输入新建表名称，例如 dwd_order_info"
          @update:model-value="update({ target_table_name: $event })"
        />
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate"
        label="表模型"
        prop="create_table_model"
        :rules="requireSelection('请选择表模型')"
        tip="主键模型适合按键更新；明细模型保留每条记录；更新模型按唯一键覆盖旧值。"
      >
        <el-select
          :model-value="config.create_table_model"
          placeholder="请选择表模型"
          @update:model-value="changeTableModel($event, update)"
        >
          <el-option
            v-for="item in TABLE_MODELS"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate && config.create_table_model"
        :label="keyFieldLabel(config.create_table_model)"
        prop="create_table_key_columns"
        :rules="requireSelection('请选择键字段')"
        :tip="keyFieldTip(config.create_table_model)"
      >
        <el-select
          :model-value="currentKey(config.create_table_key_columns)"
          filterable
          :placeholder="`请选择${keyFieldLabel(config.create_table_model)}`"
          @update:model-value="
            update({ create_table_key_columns: $event ? [$event] : [] })
          "
        >
          <el-option
            v-for="field in keyFieldOptions(config.create_table_model)"
            :key="field.name"
            :label="field.label"
            :value="field.name"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate"
        label="分桶数量"
        prop="create_table_buckets"
        :rules="requireNumber('分桶数量')"
        tip="控制新表的数据分布粒度；建议按数据规模及集群容量设置。"
      >
        <div class="unit-input">
          <el-input-number
            :model-value="config.create_table_buckets"
            :min="1"
            :max="1024"
            :step="1"
            controls-position="right"
            placeholder="请输入分桶数量"
            class="unit-input__control"
            @update:model-value="update({ create_table_buckets: $event })"
          />
          <span class="unit-input__unit">个</span>
        </div>
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate"
        label="副本数量"
        prop="create_table_replicas"
        :rules="requireNumber('副本数量')"
        tip="默认 1。副本数量不能超过目标集群可用的 BE 节点数。"
      >
        <div class="unit-input">
          <el-input-number
            :model-value="config.create_table_replicas"
            :min="1"
            :max="10"
            :step="1"
            controls-position="right"
            placeholder="请输入副本数量"
            class="unit-input__control"
            @update:model-value="update({ create_table_replicas: $event })"
          />
          <span class="unit-input__unit">个</span>
        </div>
      </qt-form-item>
      <div v-if="isAutoCreate" class="row-full ddl-template-section">
        <div class="h2-titles mb15">
          建表模板
          <span class="form-item-description">
            字段映射完成后，模板按参与写入的目标字段生成。
          </span>
        </div>
        <div class="editor-section">
          <div class="editor-toolbar">
            <el-button type="primary" link @click="ddlEditorRef?.format()">
              <img
                src="@/assets/common/icons/sql/format.svg"
                alt=""
                class="btn-icon"
              />格式化
            </el-button>
          </div>
          <div class="editor-content">
            <SqlEditor
              ref="ddlEditorRef"
              :value="ddlPreview"
              :read-only="true"
              theme="default"
              placeholder="建表 SQL 模板"
              class="sql-editor-container"
            />
            <el-button
              class="copy-btn"
              link
              aria-label="复制 SQL"
              @click="handleCopyDdl"
            >
              <img
                src="@/assets/common/icons/sql/copy.svg"
                alt=""
                class="copy-icon"
              />
            </el-button>
          </div>
        </div>
      </div>
    </template>

    <template #default="{ config, update, isAutoCreate }">
      <div class="h2-titles row-full">目标写入配置</div>
      <qt-form-item
        label="写入方式"
        prop="write_mode"
        :rules="requireSelection('请选择写入方式')"
        :tip="writeModeTip(config)"
      >
        <el-radio-group
          :model-value="getWarehouseWriteMode(config)"
          @update:model-value="changeWriteMode($event, update)"
        >
          <el-radio
            v-for="option in WAREHOUSE_WRITE_MODES"
            :key="option.value"
            :value="option.value"
            >{{ option.label }}</el-radio
          >
        </el-radio-group>
      </qt-form-item>
      <qt-form-item
        label="写入批次大小"
        prop="batch_max_rows"
        :rules="requireNumber('写入批次大小')"
        tip="达到指定行数或缓存容量阈值时触发批量导入。当前预设 3000 行，连接器默认 1024 行。"
      >
        <div class="unit-input">
          <el-input-number
            :model-value="config.batch_max_rows"
            :min="1"
            :max="INT_MAX"
            :step="1"
            controls-position="right"
            placeholder="请输入写入批次大小"
            class="unit-input__control"
            @update:model-value="update({ batch_max_rows: $event })"
          />
          <span class="unit-input__unit">行</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="写入重试次数"
        prop="max_retries"
        :rules="requireNumber('写入重试次数')"
        tip="导入失败后的重试次数。当前预设 3 次，可按实际网络与负载调整。"
      >
        <div class="unit-input">
          <el-input-number
            :model-value="config.max_retries"
            :min="0"
            :max="100"
            :step="1"
            controls-position="right"
            placeholder="请输入写入重试次数"
            class="unit-input__control"
            @update:model-value="update({ max_retries: $event })"
          />
          <span class="unit-input__unit">次</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="写入缓存上限"
        prop="write_buffer_mib"
        :rules="requireNumber('写入缓存上限')"
        tip="单次导入的缓存字节数阈值。达到行数或容量任一阈值即可触发写入；连接器默认 5 MB。"
      >
        <div class="unit-input">
          <el-input-number
            :model-value="config.write_buffer_mib"
            :min="1"
            :max="2047"
            :step="1"
            controls-position="right"
            placeholder="请输入写入缓存上限"
            class="unit-input__control"
            @update:model-value="update({ write_buffer_mib: $event })"
          />
          <span class="unit-input__unit">MB</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="写入请求超时"
        prop="http_timeout_sec"
        :rules="requireNumber('写入请求超时')"
        tip="单次 Stream Load HTTP 请求允许等待的时间。连接器默认 180 秒。"
      >
        <div class="unit-input">
          <el-input-number
            :model-value="config.http_timeout_sec"
            :min="1"
            :max="3600"
            :step="1"
            controls-position="right"
            placeholder="请输入写入请求超时"
            class="unit-input__control"
            @update:model-value="update({ http_timeout_sec: $event })"
          />
          <span class="unit-input__unit">秒</span>
        </div>
      </qt-form-item>
    </template>
  </starrocks-endpoint-form>
</template>

<script setup>
/**
 * @file sinkForm.vue
 * @description StarRocks 离线输出配置。
 * @author Codex
 * @created 2026-11-13
 * @prop {Object} modelValue 当前端点配置。
 * @prop {boolean} readonly 是否只读。
 * @prop {Object[]} upstreamFields 自动建表使用的来源字段。
 * @emits update:modelValue 更新业务配置。
 * @emits schemaChange 更新字段映射元数据。
 */
import { writeClipboardText } from "@/directive/common/copyText.js";
import { computed, nextTick, ref, watch } from "vue";

import { ElMessage } from "element-plus";

import SqlEditor from "@/components/QtSqlEditor/index.vue";

import {
  getWarehouseWriteMode,
  WAREHOUSE_WRITE_MODES,
} from "../shared/warehouseWriteMode.js";
import { DEFAULTS, INT_MAX } from "./adapter.js";
import {
  buildStarRocksCreateTemplate,
  isStarRocksCreateKeyField,
  recommendStarRocksCreateKey,
  STARROCKS_CREATE_MODELS as TABLE_MODELS,
} from "@/utils/dpp/task/starrocksCreateTemplate.js";
import StarrocksEndpointForm from "./endpointForm.vue";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
  mappedFields: Array,
  upstreamTableName: { type: String, default: "" },
});
const emit = defineEmits(["update:modelValue", "schemaChange"]);
const formRef = ref(null);
const ddlEditorRef = ref(null);
// 目标表字段元数据: 已有表据此识别主键, 决定是否允许更新写入
const sinkFields = ref([]);

const ddlPreview = computed(() =>
  buildStarRocksCreateTemplate(
    props.modelValue,
    props.mappedFields ?? props.upstreamFields,
    { preview: true }
  )
);

/**
 * 复制建表模板到剪贴板。
 */
async function handleCopyDdl(event) {
  try {
    await writeClipboardText(ddlPreview.value, event.currentTarget.parentElement);
    ElMessage.success("复制成功");
  } catch {
    ElMessage.error("复制失败");
  }
}

const tableNameRules = [
  { required: true, message: "请输入目标表名称", trigger: "blur" },
  {
    pattern: /^[A-Za-z_][A-Za-z0-9_]*$/,
    message: "目标表名称仅允许字母、数字、下划线，不能以数字开头",
    trigger: "blur",
  },
];

/**
 * 构造必选校验规则。
 * @param {string} message 校验提示。
 * @returns {Object[]} Element Plus 校验规则。
 */
function requireSelection(message) {
  return [{ required: true, message, trigger: "change" }];
}

/**
 * 构造数值输入必选校验规则, 避免 required 属性回退为默认英文提示。
 * @param {string} label 字段名称。
 * @returns {Object[]} Element Plus 校验规则。
 */
function requireNumber(label) {
  return [
    {
      required: true,
      message: `请输入${label}`,
      trigger: ["blur", "change"],
    },
  ];
}

/**
 * 读取当前键字段: 单值存储, 兼容多值旧草稿。
 * @param {string[]} columns 已选键字段。
 * @returns {string} 键字段名。
 */
function currentKey(columns) {
  return Array.isArray(columns) ? columns[0] || "" : "";
}

/**
 * 键字段标签随表模型变化。
 * @param {string} model 表模型。
 * @returns {string} 标签文案。
 */
function keyFieldLabel(model) {
  if (model === "DUPLICATE") return "排序键字段";
  if (model === "UNIQUE") return "唯一键字段";
  return "主键字段";
}

/**
 * 键字段说明随表模型变化。
 * @param {string} model 表模型。
 * @returns {string} 说明文案。
 */
function keyFieldTip(model) {
  if (model === "DUPLICATE") {
    return "默认根据来源表的时间、查询字段推荐排序键，可按需修改；不用于去重。";
  }
  if (model === "UNIQUE") {
    return "默认从来源主键带出，需使用非空键字段；相同唯一键的数据会替换旧值。";
  }
  return "默认从来源主键带出，必须非空且映射到目标表；主键决定更新匹配规则。";
}

/**
 * 键字段候选按模型筛选类型和空值约束。
 * @param {string} model 表模型。
 * @returns {Object[]} 可选键字段。
 */
function keyFieldOptions(model) {
  return props.upstreamFields
    .filter((field) => isStarRocksCreateKeyField(field, model))
    .map((field) => ({
      name: field.name,
      label: field.comment ? `${field.name} / ${field.comment}` : field.name,
    }));
}

/**
 * 记录目标表字段并向上同步字段结构。
 * @param {Object[]} fields 目标表字段元数据。
 */
function handleSchemaChange(fields) {
  sinkFields.value = fields || [];
  emit("schemaChange", fields);
}

/**
 * 切换表模型并按新模型重置推荐键字段。
 * @param {string} model 表模型。
 * @param {Function} update 公共表单的配置更新方法。
 */
function changeTableModel(model, update) {
  const key = recommendStarRocksCreateKey(model, props.upstreamFields);
  update({
    create_table_model: model,
    create_table_key_columns: key ? [key] : [],
  });
}

/**
 * 切换目标表模式并清除上一模式的键与建表参数。
 * @param {string} mode 新的目标表模式。
 * @param {Function} update 公共表单的配置更新方法。
 */
function changeTableMode(mode, update) {
  update({
    target_table_mode: mode,
    target_table: "",
    target_table_name: tableNameForMode(mode),
    create_table_key_columns: [],
    create_table_buckets: DEFAULTS.sink.create_table_buckets,
    create_table_replicas: DEFAULTS.sink.create_table_replicas,
  });
}

const upstreamTargetName = computed(() => {
  const name = props.upstreamTableName.split(".").at(-1)?.trim() || "";
  return /^[A-Za-z_][A-Za-z0-9_]*$/.test(name) ? name : "";
});
let autoFilledName = "";

function tableNameForMode(mode) {
  const current = props.modelValue.target_table_name || "";
  if (
    mode !== "new" ||
    !upstreamTargetName.value ||
    (current && current !== autoFilledName)
  ) {
    return current;
  }
  autoFilledName = upstreamTargetName.value;
  return autoFilledName;
}

watch(
  [
    upstreamTargetName,
    () => props.modelValue.target_table_mode,
    () => props.readonly,
  ],
  async (_, __, onCleanup) => {
    let stale = false;
    onCleanup(() => {
      stale = true;
    });
    // 先等键字段等配置完成更新，再读取最新表单值。
    await nextTick();
    if (
      stale ||
      props.readonly ||
      props.modelValue.target_table_mode !== "new" ||
      !upstreamTargetName.value
    )
      return;
    const target_table_name = tableNameForMode("new");
    if (target_table_name !== props.modelValue.target_table_name) {
      emit("update:modelValue", { ...props.modelValue, target_table_name });
    }
  },
  { immediate: true }
);

/**
 * 判断当前目标表是否支持更新写入: 仅主键模型。
 * @param {Object} config 当前配置。
 * @param {Object[]} fields 当前目标表字段。
 * @returns {boolean} 是否支持更新写入。
 */
function canUpsert(config, fields = sinkFields.value) {
  if (config.target_table_mode === "new") {
    // 尚未保存表模型时按建表默认值判断, 与页面展示的默认“主键模型”保持一致
    return (
      (config.create_table_model || DEFAULTS.sink.create_table_model) ===
      "PRIMARY"
    );
  }
  return fields.some(({ primaryKey }) => primaryKey);
}

/**
 * 生成写入方式说明, 口径对齐建表模型能力。
 * @param {Object} config 当前配置。
 * @returns {string} 说明文案。
 */
function writeModeTip(config) {
  const mode = getWarehouseWriteMode(config);
  if (mode === "overwrite") {
    return "写入前清空目标表已有数据，再导入本次数据。此操作默认影响整张表。";
  }
  if (mode === "upsert") {
    return "根据主键匹配，存在则更新、不存在则插入。适用于 StarRocks Primary Key 表。";
  }
  if (mode === "insert") {
    return canUpsert(config)
      ? "保留已有数据并继续写入；主键相同的数据仍会覆盖旧行，不能保证只新增。"
      : "保留已有数据并继续写入，适合明细数据积累。";
  }
  return "请重新选择写入方式。";
}

/**
 * 保存页面选项，并同步已接入模式使用的 StarRocks 配置。
 * @param {string} mode 写入方式。
 * @param {Function} update 公共表单的配置更新方法。
 */
function changeWriteMode(mode, update) {
  if (mode === "upsert") {
    // 切到更新写入时清掉旧的数据处理模式标记, 避免提交组装误用残留的 APPEND_DATA/DROP_DATA
    update({ write_mode: mode, data_save_mode: "" });
    return;
  }
  update({
    write_mode: mode,
    data_save_mode: mode === "overwrite" ? "DROP_DATA" : "APPEND_DATA",
  });
}

/**
 * 使用公共表单加载的目标表字段校验更新写入。
 * @returns {Promise<boolean>} 当前步骤是否通过校验。
 */
async function validate() {
  return (
    formRef.value?.validate((config, fields) => {
      if (
        getWarehouseWriteMode(config) !== "upsert" ||
        canUpsert(config, fields)
      )
        return;
      throw new Error(
        config.target_table_mode === "new"
          ? "更新写入仅支持主键模型（Primary Key）"
          : "目标表未识别到主键，无法使用更新写入，请选择主键模型（Primary Key）表"
      );
    }) ?? false
  );
}

// 来源字段加载或表模型切换后, 已选键字段失效则回落到推荐值
watch(
  () => [
    props.upstreamFields,
    props.modelValue.create_table_model,
    props.modelValue.target_table_mode,
  ],
  ([fields, model, tableMode]) => {
    if (props.readonly || tableMode !== "new" || !model || !fields?.length)
      return;
    const keys = props.modelValue.create_table_key_columns || [];
    if (
      keys.length &&
      keys.every((name) =>
        fields.some(
          (field) =>
            field.name === name && isStarRocksCreateKeyField(field, model)
        )
      )
    ) {
      return;
    }
    const recommended = recommendStarRocksCreateKey(model, fields);
    if (keys.length || recommended) {
      emit("update:modelValue", {
        ...props.modelValue,
        create_table_key_columns: recommended ? [recommended] : [],
      });
    }
  },
  { immediate: true }
);

defineExpose({
  validate,
  getData: () => formRef.value.getData(),
});
</script>

<style scoped lang="scss">
/* 覆盖写入确认: 与写入方式同组展示, 单独占行并提示风险 */
.overwrite-ack {
  margin-top: var(--qt-space-2);

  :deep(.el-checkbox__label) {
    color: var(--el-color-warning);
    font-size: 12px;
  }
}
</style>
