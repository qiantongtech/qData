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
  <el-form
    ref="formRef"
    :model="config"
    :disabled="readonly"
    label-width="120px"
    @submit.prevent
    class="column-form"
  >
    <div class="h2-titles row-full">目标端配置</div>
    <el-form-item label="数据目标类型">
      <qt-dict-tag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="数据目标库">
      <qt-dict-tag
        :value="dataTypeLabel"
        :type="dataTypeTagColor"
        :datasource-type="currentDatasourceType"
      />
    </el-form-item>
    <qt-form-item
      label="目标数据源"
      prop="datasourceId"
      :rules="rules.datasourceId"
    >
      <datasource-select
        :key="config.datasourceId ?? ''"
        :model-value="config.datasourceId"
        :options="datasource.options"
        :loading="datasource.loading"
        placeholder="请选择目标数据源"
        @change="changeDatasource"
      />
    </qt-form-item>

    <div class="h2-titles row-full">目标对象配置</div>
    <qt-form-item label="目标数据库" prop="database" :rules="rules.database">
      <el-tree-select
        :model-value="config.database"
        :data="databaseTree"
        :loading="databaseLoading"
        :disabled="!config.datasourceId"
        :props="{
          value: 'value',
          label: 'displayLabel',
          children: 'children',
        }"
        node-key="value"
        value-key="value"
        :render-content="renderDatabaseNode"
        :popper-class="databasePopperClass"
        filterable
        default-expand-all
        placeholder="请选择目标数据库"
        @update:model-value="changeDatabase"
      >
        <template v-if="config.database" #prefix>
          <qt-svg-icon icon-class="zbzc" class="prefix-icon database-scope-icon" />
        </template>
      </el-tree-select>
    </qt-form-item>
    <qt-form-item
      label="目标表配置"
      prop="target_table_mode"
      :tip="tableModeTip"
      required
    >
      <el-radio-group
        :model-value="config.target_table_mode"
        @update:model-value="changeTableMode"
      >
        <el-radio value="existing">使用已有表</el-radio>
        <el-radio value="new">自动创建表</el-radio>
      </el-radio-group>
    </qt-form-item>
    <table-selector
      v-if="!autoCreate"
      :key="JSON.stringify([config.datasourceId, config.database])"
      :model-value="targetTableNames"
      :datasource-id="config.datasourceId"
      :db-name="databaseName"
      :disabled="!databaseName"
      :tip="targetTableTip"
      label="目标表"
      prop-path="target_table"
      placeholder="请选择目标表"
      @update:model-value="changeTable"
    />
    <qt-form-item
      v-else
      label="目标表名称"
      prop="target_table_name"
      :rules="tableNameRules"
      tip="新表不存在时由平台生成并执行建表 SQL，之后交给同步引擎持续写入。"
    >
      <el-input
        v-bind="bind('target_table_name')"
        maxlength="64"
        clearable
        placeholder="请输入新建表名称，例如 dwd_order_info"
      />
    </qt-form-item>
    <qt-form-item
      v-if="autoCreate"
      label="表模型"
      prop="target_table_model"
      :tip="tableModelTip"
      required
    >
      <el-select
        :model-value="config.target_table_model"
        placeholder="请选择表模型"
        @update:model-value="changeTableModel"
      >
        <el-option
          v-for="item in DORIS_TABLE_MODEL_OPTIONS"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </qt-form-item>
    <qt-form-item
      v-if="autoCreate"
      :label="keyFieldLabel"
      prop="key_fields"
      :tip="keyFieldTip"
      :rules="keyFieldRules"
    >
      <qt-select
        :model-value="keyFields"
        multiple
        collapse-tags
        collapse-tags-tooltip
        filterable
        clearable
        :disabled="!upstreamFields.length"
        :placeholder="
          upstreamFields.length
            ? `请选择${keyFieldLabel}`
            : '待来源字段加载完成'
        "
        @update:model-value="updateKeys"
      >
        <el-option
          v-for="item in keyFieldOptions"
          :key="item.name"
          :label="item.name"
          :value="item.name"
        />
      </qt-select>
    </qt-form-item>
    <qt-form-item
      v-if="autoCreate"
      label="分桶数量"
      prop="bucket_num"
      :tip="bucketTip"
      required
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('bucket_num')"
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
      v-if="autoCreate"
      label="副本数量"
      prop="replica_num"
      :tip="replicaTip"
      required
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('replica_num')"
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
    <div v-if="autoCreate" class="row-full ddl-template-section">
      <div class="h2-titles mb15">
        建表模板
        <span class="form-item-description">
          键字段默认自动推荐；用户修改后，预览 SQL 会同步更新。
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
    <div class="h2-titles row-full">目标写入配置</div>
    <qt-form-item
      label="写入方式"
      prop="write_mode"
      :tip="writeModeTip"
      wrap-tip
      :rules="rules.write_mode"
    >
      <el-radio-group
        :model-value="writeMode"
        @update:model-value="changeWriteMode"
      >
        <el-radio
          v-for="option in WAREHOUSE_WRITE_MODES"
          :key="option.value"
          :value="option.value"
          :disabled="option.value === 'overwrite'"
          >{{ option.label }}</el-radio
        >
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      v-for="item in numericFields"
      :key="item.key"
      :label="item.label"
      :prop="item.key"
      :required="item.required"
      :tip="item.tip"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind(item.key)"
          :min="item.min"
          :max="item.max"
          :step="item.step"
          :precision="item.precision"
          :disabled="item.disabled"
          controls-position="right"
          :placeholder="item.placeholder || `请输入${item.label}`"
          class="unit-input__control"
        />
        <span class="unit-input__unit">{{ item.unit }}</span>
      </div>
    </qt-form-item>

    <advanced-config-table
      collapsible
      ref="advancedTableRef"
      :model-value="advancedRows"
      :readonly="readonly"
      @update:model-value="updateAdvancedRows"
      class="row-full"
    >
      <template #name="{ row, commit }">
        <span v-if="readonly">{{ row.name }}</span>
        <el-select
          v-else
          v-model="row.name"
          filterable
          placeholder="请选择参数"
          @change="changeAdvancedName(row, commit)"
        >
          <el-option
            v-for="item in advancedOptions"
            :key="item.name"
            :label="item.name"
            :value="item.name"
            :disabled="
              item.name !== row.name &&
              advancedRows.some(({ name }) => name === item.name)
            "
          />
        </el-select>
      </template>
      <template #value="{ row, commit }">
        <span v-if="readonly">{{ row.value }}</span>
        <el-select
          v-else-if="
            advancedOptions.some(
              (item) => item.name === row.name && item.boolean
            )
          "
          v-model="row.value"
          clearable
          placeholder="请选择参数值"
          @change="commit"
        >
          <el-option label="true" :value="true" />
          <el-option label="false" :value="false" />
        </el-select>
        <el-input
          v-else
          v-model="row.value"
          placeholder="请输入参数值"
          @change="commit"
        />
      </template>
    </advanced-config-table>
  </el-form>
</template>

<script setup name="DorisSinkForm">
/**
 * @file sinkForm.vue
 * @description Doris 实时任务输出配置。
 */

import { writeClipboardText } from "@/directive/common/copyText.js";
import { computed, onMounted, ref, watch } from "vue";
import { ElMessage } from "element-plus";

import { useWarehouseSinkState } from "../shared/useModelForm.js";
import { renderDatabaseNode } from "../shared/useDatabaseScopeOptions.js";
import {
  DORIS_TABLE_MODEL_OPTIONS,
  WAREHOUSE_WRITE_MODES,
} from "../../model.js";
import { buildRealtimeDorisCreateTemplate, getDorisCreateKeys } from "./ddl.js";

import SqlEditor from "@/components/QtSqlEditor/index.vue";

import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import TableSelector from "../shared/tableSelector.vue";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
  mappedFields: Array,
  upstreamTableName: { type: String, default: "" },
  warehouseContext: { type: Object, default: () => ({}) },
});
const emit = defineEmits(["update:modelValue", "schemaChange"]);

const {
  formRef,
  advancedTableRef,
  validate: validateForm,
  getData: getFormData,
  update,
  config,
  currentDatasourceType,
  dataTypeLabel,
  dataCategoryLabel,
  dataCategoryIcon,
  dataTypeTagColor,
  rules,
  datasource,
  changeDatasource,
  databaseTree,
  databasePopperClass,
  databaseLoading,
  changeDatabase,
  changeTableMode: resetTableMode,
  autoCreate,
  targetTableNames,
  targetModel,
  metadataLoading,
  metadataError,
  databaseName,
  changeTable,
  writeMode,
  writeModeTip,
  changeWriteMode,
  bind,
  advancedRows,
  updateAdvancedRows,
  changeAdvancedName,
  advancedOptions,
} = useWarehouseSinkState(props, emit, "Doris");

// 旧草稿把写入缓存放在扩展参数里: 迁到普通表单项后清掉旧行, 避免两处同时生效
const LEGACY_BUFFER_NAMES = [
  "sink.buffer-size",
  "stream_load_buffer_size",
  "sink.buffer-count",
];

/**
 * 把扩展参数里的写入缓存大小/数量迁到普通表单项
 */
function migrateLegacyBufferRows() {
  if (props.readonly) return;
  const rows = props.modelValue?.advancedConfig;
  if (
    !Array.isArray(rows) ||
    !rows.some(({ name }) => LEGACY_BUFFER_NAMES.includes(name))
  )
    return;

  const findRow = (name) => rows.find((row) => row.name === name);
  const sizeRow =
    findRow("sink.buffer-size") || findRow("stream_load_buffer_size");
  const countRow = findRow("sink.buffer-count");
  const patch = {
    advancedConfig: rows.filter(
      ({ name }) => !LEGACY_BUFFER_NAMES.includes(name)
    ),
    warehouseAdvancedInitialized: true,
  };
  if (
    sizeRow &&
    props.modelValue?.buffer_size == null &&
    Number(sizeRow.value) > 0
  ) {
    patch.buffer_size = Number((Number(sizeRow.value) / 1048576).toFixed(2));
  }
  if (
    countRow &&
    props.modelValue?.buffer_count == null &&
    Number(countRow.value) > 0
  ) {
    patch.buffer_count = Number(countRow.value);
  }
  update(patch);
}

const tableModeTip =
  "自动建表仅在首次启动前执行；任务恢复或重启不会重新建表或清空数据。";
const tableModelTip =
  "实时 INSERT / UPDATE / DELETE 建议使用 Unique Key 模型，明细模型仅适合新增写入。";
const bucketTip =
  "影响新表的数据分布；默认预设 8，实际按数据量和节点规模确定。";
const replicaTip = "默认 1，副本数量须满足集群副本放置条件。";
const tableNameRules = [
  ...rules.target_table_name,
  {
    pattern: /^[\p{L}\p{N}_]{1,64}$/u,
    message: "目标表名仅支持 1 至 64 个字母、数字或下划线",
    trigger: "blur",
  },
];

// 目标表模型: 自动建表取用户选择, 已有表取元数据读到的真实模型
const targetModelLabel = computed(
  () =>
    ({
      "UNIQUE KEY": "唯一键模型（Unique Key）",
      "DUPLICATE KEY": "明细模型（Duplicate Key）",
      "AGGREGATE KEY": "聚合模型（Aggregate Key）",
    }[targetModel.value] || targetModel.value)
);
const targetTableTip = computed(() => {
  if (metadataLoading.value) return "正在读取目标表模型和键字段，请稍候。";
  if (metadataError.value) return `${metadataError.value}。点击下一步可重新读取。`;
  if (targetModel.value) return `已读取目标表模型：${targetModelLabel.value}。`;
  return "系统自动读取已有表的模型和键字段，并检查实时变更兼容性。";
});

const keyFieldLabel = computed(() =>
  config.value.target_table_model === "duplicate" ? "排序键字段" : "唯一键字段"
);
const keyFieldTip = computed(() =>
  config.value.target_table_model === "duplicate"
    ? "默认根据来源字段自动推荐，可修改。用于数据排序及查询加速，不参与去重；建议选择常用筛选字段。"
    : "默认识别来源主键，可按需调整。"
);

const TIME_KEY_TYPE =
  /^(DATE|DATEV2|DATETIME|DATETIMEV2|TIMESTAMP|TIMESTAMPTZ)$/i;
const KEY_TYPE =
  /^(BIGINT|INT|INTEGER|INT2|INT4|INT8|SMALLINT|TINYINT|LARGEINT|DECIMAL|DECIMALV2|DECIMALV3|NUMERIC|CHAR|VARCHAR|BPCHAR|NCHAR|NVARCHAR|VARCHAR2)$/i;
const selectionsByModel = new Map();
const keyFields = computed(() => getDorisCreateKeys(config.value) ?? []);
const keyFieldRules = computed(() => [
  {
    required: true,
    trigger: "submit",
    validator: () =>
      keyFields.value.length > 0 || new Error(`请选择${keyFieldLabel.value}`),
  },
]);

function keyFieldType(field) {
  return String(field.type ?? "")
    .trim()
    .split(/[\s(]/, 1)[0];
}

function isTimeKey(field) {
  return TIME_KEY_TYPE.test(keyFieldType(field));
}

const keyFieldOptions = computed(() => {
  const fields = props.upstreamFields.filter(({ name }) => name);
  if (config.value.target_table_model === "unique") {
    return [
      ...fields.filter(({ primaryKey }) => primaryKey),
      ...fields.filter(({ primaryKey }) => !primaryKey),
    ];
  }
  return [
    ...fields.filter(isTimeKey),
    ...fields.filter((field) => KEY_TYPE.test(keyFieldType(field))),
  ];
});

function recommendKeys(model, fields) {
  if (model === "unique")
    return fields
      .filter(({ name, primaryKey }) => name && primaryKey)
      .map(({ name }) => name);
  const first = fields.find((field) => field.name && isTimeKey(field));
  return first ? [first.name] : [];
}

function updateKeys(keys) {
  update({ key_fields: keys, key_field: undefined });
}

function changeTableModel(model) {
  selectionsByModel.set(config.value.target_table_model, keyFields.value);
  const keys =
    selectionsByModel.get(model) ??
    (props.upstreamFields.length
      ? recommendKeys(model, props.upstreamFields)
      : undefined);
  update({ target_table_model: model, key_fields: keys, key_field: undefined });
}

function changeTableMode(mode) {
  selectionsByModel.clear();
  resetTableMode(mode);
}

const ddlEditorRef = ref(null);
const ddlPreview = computed(() =>
  buildRealtimeDorisCreateTemplate(
    config.value,
    props.mappedFields ?? props.upstreamFields,
    { preview: true }
  )
);

// 来源端已选的变更事件: 含更新或删除时目标表必须是唯一键模型
const upstreamEvents = computed(() => {
  const events = props.warehouseContext?.captureEvents;
  return Array.isArray(events) ? events : [];
});
const needChange = computed(() =>
  upstreamEvents.value.some((event) => event === "UPDATE" || event === "DELETE")
);
const uniqueModelReady = computed(() =>
  autoCreate.value
    ? config.value.target_table_model === "unique"
    : targetModel.value === "UNIQUE KEY"
);
const incompatible = computed(
  () =>
    needChange.value &&
    (autoCreate.value || Boolean(targetModel.value)) &&
    !uniqueModelReady.value
);
const compatibilityText =
  "来源配置包含更新或删除事件，但当前目标表不是 Unique Key 模型。请选择唯一键表，或返回来源配置调整事件范围。";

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

// 写入配置只保留原型中的四项: 批次大小/缓存大小/重试次数/缓存数量
const numericFields = computed(() => [
  {
    key: "batch_size",
    label: "写入批次大小",
    unit: "行",
    min: 1,
    required: true,
    tip: "每批次最多写入的行数。默认 1024 行，较大的批次可能增加低流量场景下的写入延迟。",
  },
  {
    key: "buffer_size",
    label: "写入缓存大小",
    unit: "MB",
    min: 1,
    max: 2047,
    step: 1,
    precision: 0,
    tip: "单个写入缓存的容量上限，适当增大可能提高命中率，但会增加内存占用。",
  },
  {
    key: "retry_times",
    label: "写入重试次数",
    unit: "次",
    min: 0,
    tip: "失败后尝试重新提交。当前预设 3 次；重试与恢复可能导致数据重放。",
  },
  {
    key: "buffer_count",
    label: "缓存数量",
    unit: "个",
    min: 1,
    max: 128,
    tip: "用于暂存待写入数据的缓存数量，Doris Sink 默认 3 个。",
  },
]);

/**
 * 校验当前输出配置
 * @returns {Promise<boolean>} 校验是否通过
 */
async function validate() {
  if (incompatible.value) {
    ElMessage.warning(compatibilityText);
    return false;
  }
  return validateForm();
}

function getData() {
  const data = getFormData();
  if (autoCreate.value) {
    data.key_fields = keyFields.value;
    delete data.key_field;
  }
  return data;
}

watch(
  () => [
    autoCreate.value,
    config.value.target_table_model,
    props.upstreamFields,
    config.value.key_fields,
    config.value.key_field,
  ],
  ([isAutoCreate, model, fields]) => {
    if (props.readonly || !isAutoCreate || !fields.length) return;
    const keys = getDorisCreateKeys(config.value);
    if (!keys) {
      updateKeys(recommendKeys(model, fields));
      return;
    }
    const available = new Set(keyFieldOptions.value.map(({ name }) => name));
    const removed = keys.filter((name) => !available.has(name));
    if (removed.length) {
      updateKeys(keys.filter((name) => available.has(name)));
      ElMessage.warning(`已移除不可用的建表键字段：${removed.join("、")}`);
    }
  },
  { immediate: true }
);

onMounted(migrateLegacyBufferRows);

defineExpose({ validate, getData });
</script>


