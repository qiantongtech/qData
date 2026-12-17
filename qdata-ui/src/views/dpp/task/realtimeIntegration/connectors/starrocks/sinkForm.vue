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
    <el-form-item label="数据源类型">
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
      tip="新表不存在时由平台生成并执行建表 SQL，之后交给同步引擎持续写入"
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
        :model-value="
          legacyAggregateModel ? undefined : config.target_table_model
        "
        placeholder="请选择表模型"
        @update:model-value="changeTableModel"
      >
        <el-option
          v-for="item in STARROCKS_TABLE_MODEL_OPTIONS"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </qt-form-item>
    <qt-form-item
      v-if="autoCreate && !legacyAggregateModel"
      :label="keyFieldLabel"
      prop="key_field"
      :tip="keyFieldTip"
      required
    >
      <el-select
        v-bind="bind('key_field')"
        filterable
        :disabled="!upstreamFields.length"
        :placeholder="
          upstreamFields.length
            ? `请选择${keyFieldLabel}`
            : '待来源字段加载完成'
        "
      >
        <el-option
          v-for="item in keyFieldOptions"
          :key="item.name"
          :label="item.label"
          :value="item.name"
        />
      </el-select>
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
    <el-alert
      v-if="legacyAggregateModel"
      title="此任务原先选择了聚合模型，请重新选择自动建表的表模型。"
      type="warning"
      :closable="false"
      show-icon
      class="row-full"
    />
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
          controls-position="right"
          :placeholder="item.placeholder || `请输入${item.label}`"
          class="unit-input__control"
        />
        <span class="unit-input__unit">{{ item.unit }}</span>
      </div>
    </qt-form-item>
    <div v-if="autoCreate" class="row-full ddl-template-section">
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
            :value="ddlCode"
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
          placeholder="请选择要添加的参数"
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

<script setup name="StarRocksSinkForm">
/**
 * @file sinkForm.vue
 * @description StarRocks 实时任务输出配置。
 */

import { writeClipboardText } from "@/directive/common/copyText.js";
import { computed, onMounted, ref, watch } from "vue";
import { ElMessage } from "element-plus";

import { useWarehouseSinkState } from "../shared/useModelForm.js";
import { renderDatabaseNode } from "../shared/useDatabaseScopeOptions.js";
import {
  STARROCKS_TABLE_MODEL_OPTIONS,
  WAREHOUSE_WRITE_MODES,
} from "../../model.js";
import {
  buildStarRocksCreateTemplate,
  isStarRocksCreateKeyField,
  recommendStarRocksCreateKey,
} from "@/utils/dpp/task/starrocksCreateTemplate.js";
import { toStarRocksCreateOptions } from "./ddl.js";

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
  getData,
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
  tableModeTip,
  changeTableMode,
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
} = useWarehouseSinkState(props, emit, "StarRocks");

const tableModelTip =
  "实时 UPDATE / DELETE 传播要求 Primary Key 模型；明细、更新模型仅适用于新增流。";
const bucketTip =
  "影响新表的数据分布；默认预设 8，实际按数据量和节点规模确定。";
const replicaTip = "默认 1。副本数量不能超过目标集群可用的 BE 节点数。";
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
      "PRIMARY KEY": "主键模型（Primary Key）",
      "UNIQUE KEY": "更新模型（Unique Key）",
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
  config.value.target_table_model === "duplicate"
    ? "排序键字段"
    : config.value.target_table_model === "unique"
    ? "唯一键字段"
    : "主键字段"
);
const keyFieldTip = computed(() =>
  config.value.target_table_model === "duplicate"
    ? "默认根据来源字段推荐排序键（如 order_date），可手动调整；仅影响数据组织，不用于去重。"
    : "默认优先读取来源主键；应保证键列非空、完整映射到目标，并在建表时置于前列。"
);

const createOptions = computed(() => toStarRocksCreateOptions(config.value));
const legacyAggregateModel = computed(
  () =>
    autoCreate.value && createOptions.value.create_table_model === "AGGREGATE"
);
const keyFieldOptions = computed(() =>
  props.upstreamFields
    .filter((field) =>
      isStarRocksCreateKeyField(field, createOptions.value.create_table_model)
    )
    .map((field) => ({
      name: field.name,
      label: field.comment ? `${field.name} / ${field.comment}` : field.name,
    }))
);

function changeTableModel(model) {
  update({
    target_table_model: model,
    key_field: recommendStarRocksCreateKey(
      model.toUpperCase(),
      props.upstreamFields
    ),
  });
}

const ddlEditorRef = ref(null);
const ddlCode = computed(() =>
  legacyAggregateModel.value
    ? "-- 请选择支持的表模型后生成建表模板"
    : buildStarRocksCreateTemplate(
        createOptions.value,
        props.mappedFields ?? props.upstreamFields,
        { preview: true }
      )
);

// 来源端已选的变更事件: 含更新或删除时目标表必须是主键模型
const upstreamEvents = computed(() => {
  const events = props.warehouseContext?.captureEvents;
  return Array.isArray(events) ? events : [];
});
const needChange = computed(() =>
  upstreamEvents.value.some((event) => event === "UPDATE" || event === "DELETE")
);
const primaryKeyReady = computed(() =>
  autoCreate.value
    ? config.value.target_table_model === "primary"
    : targetModel.value === "PRIMARY KEY"
);
const incompatible = computed(
  () =>
    needChange.value &&
    (autoCreate.value || Boolean(targetModel.value)) &&
    !primaryKeyReady.value
);
const compatibilityText =
  "来源配置包含更新或删除事件，但当前目标表不是 Primary Key 模型。请选择主键表，或返回来源配置调整事件范围。";

// 写入配置只保留原型中的四项: 批次大小/缓存大小/重试次数/写入请求超时
const numericFields = [
  {
    key: "batch_size",
    label: "写入批次大小",
    unit: "行",
    min: 1,
    step: 1,
    precision: 0,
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
    required: true,
    tip: "按行数或字节数阈值触发批量导入；原生默认 5 MB。",
  },
  {
    key: "retry_times",
    label: "写入重试次数",
    unit: "次",
    min: 0,
    max: 100,
    step: 1,
    precision: 0,
    tip: "失败后尝试重新提交。当前预设 3 次；重试与恢复可能导致数据重放。",
  },
  {
    key: "http_socket_timeout",
    label: "写入请求超时",
    unit: "秒",
    min: 1,
    max: 3600,
    step: 1,
    precision: 0,
    required: true,
    tip: "单次 Stream Load HTTP 请求超时，原生默认 180 秒。",
  },
];

// 旧草稿迁移: 批次字节数迁到写入缓存大小(MiB), 扩展参数里的导入超时迁到普通表单项
const LEGACY_TIMEOUT_NAME = "http_socket_timeout_ms";

function migrateLegacyConfig() {
  if (props.readonly) return;
  const modelValue = props.modelValue || {};
  const patch = {};
  if (
    modelValue.buffer_size == null &&
    Number(modelValue.batch_max_bytes) > 0
  ) {
    patch.buffer_size = Math.min(
      2047,
      Math.max(1, Math.round(Number(modelValue.batch_max_bytes) / 1048576))
    );
  }
  const rows = Array.isArray(modelValue.advancedConfig)
    ? modelValue.advancedConfig
    : [];
  const timeoutRow = rows.find(({ name }) => name === LEGACY_TIMEOUT_NAME);
  if (
    timeoutRow &&
    modelValue.http_socket_timeout == null &&
    Number(timeoutRow.value) > 0
  ) {
    patch.http_socket_timeout = Math.round(Number(timeoutRow.value) / 1000);
  }
  if (timeoutRow) {
    patch.advancedConfig = rows.filter(
      ({ name }) => name !== LEGACY_TIMEOUT_NAME
    );
    patch.warehouseAdvancedInitialized = true;
  }
  if (Object.keys(patch).length) update(patch);
}

/**
 * 复制建表预览 SQL 到剪贴板。
 */
async function handleCopyDdl(event) {
  try {
    await writeClipboardText(ddlCode.value, event.currentTarget.parentElement);
    ElMessage.success("复制成功");
  } catch {
    ElMessage.error("复制失败");
  }
}

/**
 * 校验当前输出配置
 * @returns {Promise<boolean>} 校验是否通过
 */
async function validate() {
  if (legacyAggregateModel.value) {
    ElMessage.warning("请重新选择 StarRocks 自动建表的表模型");
    return false;
  }
  if (incompatible.value) {
    ElMessage.warning(compatibilityText);
    return false;
  }
  return validateForm();
}

// 表模型或来源字段变化后, 键字段回落到推荐值, 避免残留不适用的字段
watch(
  () => [
    autoCreate.value,
    config.value.target_table_model,
    props.upstreamFields,
    config.value.key_field,
  ],
  () => {
    if (
      props.readonly ||
      !autoCreate.value ||
      legacyAggregateModel.value ||
      !props.upstreamFields.length
    )
      return;
    const names = keyFieldOptions.value.map(({ name }) => name);
    if (config.value.key_field && names.includes(config.value.key_field))
      return;
    const recommended = recommendStarRocksCreateKey(
      createOptions.value.create_table_model,
      props.upstreamFields
    );
    if (recommended === config.value.key_field) return;
    update({ key_field: recommended });
  },
  { immediate: true }
);

onMounted(migrateLegacyConfig);

defineExpose({ validate, getData });
</script>


