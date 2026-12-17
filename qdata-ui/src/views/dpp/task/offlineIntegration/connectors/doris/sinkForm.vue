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
  <doris-endpoint-form
    ref="innerRef"
    :model-value="modelValue"
    :readonly="readonly"
    :upstream-fields="upstreamFields"
    side="sink"
    @update:model-value="emit('update:modelValue', $event)"
    @schemaChange="emit('schemaChange', $event)"
  >
    <template #before-table="{ config, update }">
      <qt-form-item
        label="目标表配置"
        prop="target_table_mode"
        :rules="requireSelection('请选择目标表配置')"
        tip="自动将表映射到字段及表字段，不修改已有表结构。"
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

    <template #after-table="{ config, bind, isAutoCreate }">
      <qt-form-item
        v-if="isAutoCreate"
        label="目标表名称"
        prop="target_table_name"
        :rules="tableNameRules"
        tip="仅输入表名；不能包含数据库前缀或特殊字符。"
      >
        <el-input
          v-bind="bind('target_table_name')"
          clearable
          placeholder="请输入新建表名称，例如 dwd_order_info"
        />
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate"
        label="表模型"
        prop="create_table_model"
        :rules="requireSelection('请选择表模型')"
        tip="若目标表不存在，系统将自动创建目标表（表结构以字段映射结果为准）。"
      >
        <el-select
          :model-value="config.create_table_model"
          placeholder="请选择表模型"
          @update:model-value="changeTableModel($event, config)"
        >
          <el-option label="唯一键模型（Unique Key）" value="UNIQUE" />
          <el-option label="明细模型（Duplicate Key）" value="DUPLICATE" />
        </el-select>
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate && config.create_table_model"
        :label="isUniqueModel ? '唯一键字段' : '排序键字段'"
        prop="create_table_key_columns"
        :tip="keyFieldTip"
        :rules="keyFieldRules"
      >
        <qt-select
          :model-value="config.create_table_key_columns || []"
          multiple
          collapse-tags
          collapse-tags-tooltip
          filterable
          clearable
          :placeholder="isUniqueModel ? '请选择唯一键字段' : '请选择排序键字段'"
          @update:model-value="changeKeyColumns($event, config)"
        >
          <el-option
            v-for="field in keyFieldOptions"
            :key="field.name"
            :label="field.name"
            :value="field.name"
          />
        </qt-select>
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate"
        label="分桶数量"
        prop="create_table_buckets"
        tip="控制新表的数据分布粒度；建议按数据规模及集群容量设置。"
        required
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('create_table_buckets')"
            :min="1"
            :max="1024"
            :step="1"
            controls-position="right"
            placeholder="请输入分桶数量"
            class="unit-input__control"
          />
          <span class="unit-input__unit">个</span>
        </div>
      </qt-form-item>
      <qt-form-item
        v-if="isAutoCreate"
        label="副本数量"
        prop="create_table_replicas"
        tip="默认 1，副本数量不能超过集群可用的副本放置能力。"
        required
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('create_table_replicas')"
            :min="1"
            :max="10"
            :step="1"
            controls-position="right"
            placeholder="请输入副本数量"
            class="unit-input__control"
          />
          <span class="unit-input__unit">个</span>
        </div>
      </qt-form-item>
    </template>

    <template #default="{ config, bind, update, isAutoCreate }">
      <div class="h2-titles row-full">目标写入配置</div>
      <qt-form-item
        label="写入方式"
        prop="write_mode"
        :tip="writeModeTip(config)"
        required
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
        label="两阶段提交"
        tip="开启后须配合作业 Checkpoint 配置及验证恢复语义；缓存大小不能再触发提交。"
      >
        <el-radio-group v-bind="bind('enable_2pc')">
          <el-radio :value="false">禁用</el-radio>
          <el-radio :value="true">启用</el-radio>
        </el-radio-group>
      </qt-form-item>
      <qt-form-item
        label="写入批次大小"
        prop="batch_size"
        required
        tip="每次批量导入的行数阈值。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('batch_size')"
            :min="1"
            :max="DORIS_INT_MAX"
            :step="1"
            controls-position="right"
            placeholder="请输入写入批次大小"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="写入重试次数"
        prop="retry_times"
        required
        tip="写入失败后的最大重试次数。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('retry_times')"
            :min="0"
            :max="DORIS_INT_MAX"
            :step="1"
            controls-position="right"
            placeholder="请输入写入重试次数"
            class="unit-input__control"
          />
          <span class="unit-input__unit">次</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="写入缓存大小"
        prop="buffer_size"
        tip="缓存写入数据使用的缓冲区容量，默认 0.25 MB，提交时自动换算为字节。"
        required
      >
        <div class="unit-input">
          <el-input-number
            :model-value="
              config.buffer_size == null
                ? undefined
                : Number(config.buffer_size) / KIB_PER_MIB
            "
            :min="1 / KIB_PER_MIB"
            :max="DORIS_BUFFER_MAX_MB"
            :step="0.01"
            controls-position="right"
            placeholder="请输入写入缓存大小"
            class="unit-input__control"
            @update:model-value="
              update({
                buffer_size: $event == null ? $event : $event * KIB_PER_MIB,
              })
            "
          />
          <span class="unit-input__unit">MB</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="缓存数量"
        prop="buffer_count"
        tip="写入缓存的缓冲区数量，增大可能增加内存占用。"
        required
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('buffer_count')"
            :min="1"
            :max="DORIS_INT_MAX"
            :step="1"
            controls-position="right"
            placeholder="请输入缓存数量"
            class="unit-input__control"
          />
          <span class="unit-input__unit">个</span>
        </div>
      </qt-form-item>
      <div v-if="isAutoCreate" class="row-full ddl-template-section">
        <div class="h2-titles mb15">
          建表模板
          <span class="form-item-description">
            SeaTunnel 根据字段映射补齐列定义，仅在目标表不存在时建表。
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
  </doris-endpoint-form>
</template>

<script setup name="DorisSinkForm">
// Doris 离线输出表单，配置建表和写入。

import { writeClipboardText } from "@/directive/common/copyText.js";
import { computed, nextTick, ref, watch } from "vue";

import { ElMessage } from "element-plus";

import SqlEditor from "@/components/QtSqlEditor/index.vue";

import DorisEndpointForm from "./endpointForm.vue";
import {
  getWarehouseWriteMode,
  getWarehouseWriteModeTip,
  validateWarehouseWriteMode,
  WAREHOUSE_WRITE_MODES,
} from "../shared/warehouseWriteMode.js";
import adapter, {
  buildAdvancedConfig,
  DORIS_BUFFER_MAX_MB,
  DORIS_DEFAULTS,
  DORIS_INT_MAX,
  KIB_PER_MIB,
} from "./adapter.js";
import { buildDorisCreateTemplate } from "@/utils/dpp/task/dorisCreateTemplate.js";

/**
 * @prop {Object} modelValue 当前端点的业务配置。
 * @prop {boolean} readonly 是否禁用编辑。
 * @prop {Array} upstreamFields 自动建表使用的来源字段。
 * @prop {string} upstreamTableName 来源端选中的表名, 自动建表时作为目标表名默认值。
 */
const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
  mappedFields: Array,
  upstreamTableName: { type: String, default: "" },
});

/**
 * @emits update:modelValue 业务配置更新。
 * @emits schemaChange 字段映射使用的字段结构更新。
 */
const emit = defineEmits(["update:modelValue", "schemaChange"]);

const innerRef = ref(null);
const ddlEditorRef = ref(null);
const NO_TARGET_KEY =
  "Doris 目标表未识别到键字段，无法使用更新写入，请选择唯一键模型（Unique Key）表";
const DORIS_WRITE_MODE_TIPS = {
  insert:
    "保留目标表已有数据继续写入。但目标表为 Unique Key 模型，相同 Key 的记录仍会被更新。",
  overwrite:
    "写入前清理目标表原有数据，然后导入本次数据；默认清空整个目标表，请谨慎使用。",
};

/**
 * 生成当前写入方式的页面提示。
 * @param {Object} config 公共表单插槽下发的当前配置。
 * @returns {string|undefined} 提示内容。
 */
function writeModeTip(config) {
  const mode = getWarehouseWriteMode(config);
  return DORIS_WRITE_MODE_TIPS[mode] ?? getWarehouseWriteModeTip(config);
}

const upsertValidationError = computed(() => {
  const config = props.modelValue;
  if (config.target_table_mode === "new") return "";
  if (!config.target_table) return "请先选择 Doris 目标表";
  if (innerRef.value?.metadataError)
    return "无法校验 Doris 目标表，请重新获取字段";
  const fields = innerRef.value?.tableFields;
  if (!fields) return "请等待 Doris 表元数据加载完成";
  return fields.some((field) => field.primaryKey) ? "" : NO_TARGET_KEY;
});

const templateFields = computed(
  () => props.mappedFields ?? props.upstreamFields
);
const createTableModel = computed(
  () =>
    props.modelValue.create_table_model ||
    DORIS_DEFAULTS.sink.create_table_model
);
const ddlPreview = computed(() => {
  const config = {
    ...props.modelValue,
    create_table_model: createTableModel.value,
  };
  return buildDorisCreateTemplate(config, templateFields.value, {
    preview: true,
  });
});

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

const TIME_KEY_TYPE =
  /^(DATE|DATEV2|DATETIME|DATETIMEV2|TIMESTAMP|TIMESTAMPTZ)$/i;
const KEY_TYPE =
  /^(BIGINT|INT|INTEGER|INT2|INT4|INT8|SMALLINT|TINYINT|LARGEINT|DECIMAL|DECIMALV2|DECIMALV3|NUMERIC|CHAR|VARCHAR|BPCHAR|NCHAR|NVARCHAR|VARCHAR2)$/i;
const selectionsByModel = new Map();

const isUniqueModel = computed(() => createTableModel.value === "UNIQUE");
const keyFieldRules = computed(() => [
  {
    required: true,
    type: "array",
    min: 1,
    message: isUniqueModel.value ? "请选择唯一键字段" : "请选择排序键字段",
    trigger: "submit",
  },
]);
const keyFieldOptions = computed(() => {
  const fields = props.upstreamFields.filter((field) => field.name);
  if (isUniqueModel.value) {
    return [
      ...fields.filter((field) => field.primaryKey),
      ...fields.filter((field) => !field.primaryKey),
    ];
  }
  return [
    ...fields.filter(isTimeKey),
    ...fields.filter((field) => KEY_TYPE.test(keyFieldType(field))),
  ];
});
const keyFieldTip = computed(() =>
  isUniqueModel.value
    ? "默认回显已识别的来源主键。手选时，请选择值非空且组合唯一的字段，并参与目标字段映射。"
    : "默认根据来源字段自动推荐，可修改。用于数据排序及查询加速，不参与去重；建议选择常用筛选字段。"
);

function keyFieldType(field) {
  return String(field.type ?? "")
    .trim()
    .split(/[\s(]/, 1)[0];
}

function isTimeKey(field) {
  return TIME_KEY_TYPE.test(keyFieldType(field));
}

function recommendKeys(model, fields) {
  if (model === "UNIQUE") {
    return fields
      .filter((field) => field.name && field.primaryKey)
      .map((field) => field.name);
  }
  const first = fields.find((field) => field.name && isTimeKey(field));
  return first ? [first.name] : [];
}

function initialKeyColumns(model, fields) {
  // undefined 等待上游字段加载，空数组表示已经初始化或由用户清空。
  return fields.length ? recommendKeys(model, fields) : undefined;
}

/**
 * 原子合并插槽配置: 以公共表单下发的 config 为基准打补丁后回传。
 * @param {Object} config 公共表单插槽下发的当前配置。
 * @param {Object} patch 待合并的字段。
 */
function updateConfig(config, patch) {
  emit("update:modelValue", { ...config, ...patch });
}

/**
 * 切换表模型，恢复本次编辑中选过的键。
 * @param {string} model 表模型。
 * @param {Object} config 公共表单插槽下发的当前配置。
 */
function changeTableModel(model, config) {
  if (Array.isArray(config.create_table_key_columns)) {
    selectionsByModel.set(
      createTableModel.value,
      config.create_table_key_columns
    );
  }
  updateConfig(config, {
    create_table_model: model,
    create_table_key_columns:
      selectionsByModel.get(model) ??
      initialKeyColumns(model, props.upstreamFields),
  });
}

/**
 * 更新选中的建表 Key 字段。
 * @param {string[]} columns 键字段名列表。
 * @param {Object} config 公共表单插槽下发的当前配置。
 */
function changeKeyColumns(columns, config) {
  updateConfig(config, { create_table_key_columns: columns });
}

// 上游字段刷新时保留仍有效的选择，空数组也属于已保存的选择。
watch(
  [
    () => props.upstreamFields,
    createTableModel,
    () => props.modelValue.target_table_mode,
    () => props.modelValue.create_table_key_columns,
    () => props.readonly,
  ],
  ([fields, model, tableMode, keys, readonly]) => {
    if (readonly || tableMode !== "new" || !fields.length) return;
    if (!Array.isArray(keys)) {
      updateConfig(props.modelValue, {
        create_table_key_columns: recommendKeys(model, fields),
      });
      return;
    }
    const available = new Set(keyFieldOptions.value.map((field) => field.name));
    const removed = keys.filter((name) => !available.has(name));
    if (removed.length) {
      updateConfig(props.modelValue, {
        create_table_key_columns: keys.filter((name) => available.has(name)),
      });
      ElMessage.warning(`已移除不可用的建表键字段：${removed.join("、")}`);
    }
  },
  { immediate: true }
);

/**
 * 切换目标表模式并清除上一模式的表、模型、Key 及建表参数。
 * @param {string} targetTableMode 新的目标表模式。
 * @param {Function} update 公共表单的配置更新方法。
 */
function changeTableMode(targetTableMode, update) {
  const model = DORIS_DEFAULTS.sink.create_table_model;
  selectionsByModel.clear();
  update({
    target_table_mode: targetTableMode,
    target_table: "",
    target_table_name: tableNameForMode(targetTableMode),
    target_table_model: "",
    ...(targetTableMode === "new"
      ? {
          create_table_model: model,
          create_table_key_columns: initialKeyColumns(
            model,
            props.upstreamFields
          ),
        }
      : { create_table_key_columns: [] }),
    create_table_buckets: DORIS_DEFAULTS.sink.create_table_buckets,
    create_table_replicas: DORIS_DEFAULTS.sink.create_table_replicas,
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
 * 创建目标表配置的必选规则。
 * @param {string} message 未选择时的提示。
 * @returns {Array} Element Plus 校验规则。
 */
function requireSelection(message) {
  return [{ required: true, message, trigger: "change" }];
}

// 目标表名称: 必填 + 命名格式, 输入和失焦时即时提示
const tableNameRules = [
  { required: true, message: "请输入目标表名称", trigger: "blur" },
  {
    pattern: /^[A-Za-z_][A-Za-z0-9_]*$/,
    message: "目标表名称仅允许字母、数字、下划线，不能以数字开头",
    trigger: "blur",
  },
];

/**
 * 保存页面选项，并同步已接入模式使用的 Doris 配置。
 * @param {string} mode 写入方式。
 * @param {Function} update 公共表单的配置更新方法。
 */
function changeWriteMode(mode, update) {
  update({
    write_mode: mode,
    doris_write_mode: mode === "overwrite" ? "DROP_DATA" : "APPEND_DATA",
  });
}

/**
 * 校验输出表单及当前模式下的必需配置。
 * @returns {Promise<boolean>} 当前步骤是否通过校验。
 */
async function validate() {
  return (
    innerRef.value?.validate((config) => {
      if (getWarehouseWriteMode(config) === "upsert") {
        const error = upsertValidationError.value;
        if (error) throw new Error(error);
      }
      validateWarehouseWriteMode(config);
      if (config.target_table_mode !== "new") {
        adapter.sink(config);
        return;
      }
      if (!/^[A-Za-z_][A-Za-z0-9_]*$/.test(config.target_table_name || "")) {
        throw new Error("目标表名称仅允许字母、数字、下划线，不能以数字开头");
      }
      buildDorisCreateTemplate(config, props.upstreamFields);
      buildAdvancedConfig("sink", config.advancedConfig);
    }) ?? false
  );
}

/**
 * 读取输出端的有效配置。
 * @returns {Object} 当前端点配置。
 * @throws {Error} 共用表单尚未挂载。
 */
function getData() {
  if (!innerRef.value) throw new Error("Doris 输出表单尚未就绪");
  return innerRef.value.getData();
}

defineExpose({ validate, getData });
</script>
