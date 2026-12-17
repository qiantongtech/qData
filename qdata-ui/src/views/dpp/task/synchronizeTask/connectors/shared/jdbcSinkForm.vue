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
    class="column-form"
    @submit.prevent
  >
    <div class="h2-titles row-full">目标库配置</div>
    <el-form-item label="数据目标类型">
      <QtDictTag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="数据目标库">
      <QtDictTag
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
        v-model="config.datasourceId"
        :options="datasource.options"
        :loading="datasource.loading"
        placeholder="请选择目标数据源"
        @change="handleDatasourceChange"
      />
    </qt-form-item>

    <div class="h2-titles row-full">目标对象配置</div>
    <el-form-item v-if="isJdbc" label="SQL 生成方式">
      <el-radio-group v-bind="bind('sql_mode')"><el-radio value="auto">自动生成</el-radio><el-radio value="custom">自定义 SQL</el-radio></el-radio-group>
    </el-form-item>
    <el-form-item
      v-if="isJdbc && config.sql_mode === 'custom'"
      label="写入 SQL"
      prop="query_sql"
      :rules="required('请输入参数化写入 SQL')"
      class="row-full"
    >
      <el-input
        v-bind="bind('query_sql')"
        type="textarea"
        :rows="4"
        placeholder="INSERT INTO target(id, name) VALUES (?, ?)；占位符按映射后的字段顺序绑定"
      />
    </el-form-item>
    <template v-if="!isJdbc || config.sql_mode !== 'custom'">
      <el-form-item label="数据库/模式" prop="database" :rules="rules.database">
        <el-tree-select
          v-bind="bind('database')"
          :data="databaseTree"
          :props="{
            value: 'value',
            label: 'displayLabel',
            children: 'children',
          }"
          node-key="value"
          value-key="value"
          :render-content="renderDatabaseNode"
          filterable
          default-expand-all
          :loading="databaseLoading"
          placeholder="请选择数据库/模式"
          @change="handleDatabaseChange"
        />
      </el-form-item>
      <el-form-item
        label="目标表配置"
        prop="target_table_mode"
        :rules="rules.target_table_mode"
      >
        <el-radio-group
          v-bind="bind('target_table_mode')"
          @change="handleTargetTableModeChange"
        >
          <el-radio value="existing">使用已有表</el-radio>
          <el-radio value="new">自动创建表</el-radio>
        </el-radio-group>
      </el-form-item>
      <table-selector
        v-if="config.target_table_mode === 'existing'"
        :model-value="targetTableNames"
        :datasource-id="config.datasourceId"
        :db-name="databaseScope?.dbName"
        :schema-name="databaseScope?.schemaName"
        label="目标表"
        prop-path="target_table"
        placeholder="请选择目标表"
        @update:model-value="handleTargetTableChange"
      />
      <el-form-item
        v-if="config.target_table_mode === 'new'"
        label="目标表名"
        prop="target_table_name"
        :rules="required('请输入目标表名')"
      >
        <el-input
          v-bind="bind('target_table_name')"
          placeholder="请输入目标表名，按方言填写 schema.table"
        />
      </el-form-item>
      <el-form-item v-if="isJdbc" label="表结构处理">
        <el-select
          :model-value="effectiveSchemaMode"
          @update:model-value="update({ schema_save_mode: $event })"
        >
          <el-option
            label="表不存在时创建"
            value="CREATE_SCHEMA_WHEN_NOT_EXIST"
          />
          <el-option
            label="表不存在时报错"
            value="ERROR_WHEN_SCHEMA_NOT_EXIST"
          />
          <el-option label="重建表结构" value="RECREATE_SCHEMA" />
          <el-option label="忽略结构处理" value="IGNORE" />
        </el-select>
      </el-form-item>
    </template>

    <div class="h2-titles row-full">目标写入配置</div>
    <template v-if="isJdbc && config.sql_mode !== 'custom'">
      <el-form-item label="已有数据处理">
        <el-select
          :model-value="effectiveDataMode"
          @update:model-value="update({ data_save_mode: $event })"
        >
          <el-option label="追加数据" value="APPEND_DATA" /><el-option
            label="清空后写入"
            value="DROP_DATA"
          />
          <el-option
            label="有数据时报错"
            value="ERROR_WHEN_DATA_EXISTS"
          /><el-option label="自定义处理" value="CUSTOM_PROCESSING" />
        </el-select>
      </el-form-item>
      <el-form-item label="Upsert（更新写入）">
        <el-select
          :model-value="effectiveUpsert"
          @update:model-value="update({ enable_upsert: $event })"
          ><el-option label="关闭，只追加" :value="false" /><el-option
            label="开启，匹配时更新"
            :value="true"
        /></el-select>
      </el-form-item>
      <el-form-item
        v-if="effectiveDataMode === 'CUSTOM_PROCESSING'"
        label="数据处理 SQL"
        prop="custom_sql"
        :rules="required('请输入数据处理 SQL')"
        class="row-full"
      >
        <el-input
          v-bind="bind('custom_sql')"
          type="textarea"
          placeholder="写入前执行的数据处理语句，不是逐行写入 SQL"
        />
      </el-form-item>
    </template>
    <el-form-item
      v-if="!isJdbc"
      label="写入方式"
      prop="write_mode"
      :rules="rules.write_mode"
    >
      <el-radio-group
        :model-value="config.write_mode"
        @update:model-value="changeWriteMode"
      >
        <el-radio value="insert">追加写入</el-radio>
        <el-radio value="overwrite">覆盖写入</el-radio>
        <el-radio value="upsert">更新写入</el-radio>
      </el-radio-group>
    </el-form-item>
    <QtGuideTipPanel
      v-if="!readonly && !isJdbc"
      class="row-full"
      :type="writeModeTip.type"
      :title="writeModeTip.title"
      :content="writeModeTip.content"
    />
    <el-form-item
      v-if="
        isJdbc
          ? config.sql_mode !== 'custom' && effectiveUpsert
          : config.write_mode === 'upsert'
      "
      label="匹配主键"
      prop="update_keys"
      :rules="rules.update_keys"
    >
      <qt-select
        v-bind="bind('update_keys')"
        multiple
        filterable
        placeholder="请选择更新列字段"
      >
        <el-option
          v-for="item in fieldNames"
          :key="item"
          :label="item"
          :value="item"
        />
      </qt-select>
    </el-form-item>
    <el-form-item v-if="isJdbc" label="精确一次">
      <el-select v-bind="bind('is_exactly_once')"><el-option label="关闭" :value="false" /><el-option
          label="开启（需要 XA 支持）"
          :value="true"
      /></el-select>
    </el-form-item>
    <el-form-item
      v-if="isJdbc && config.is_exactly_once"
      label="XA 数据源类名"
      prop="xa_data_source_class_name"
      :rules="required('请输入 XA 数据源类名')"
    >
      <el-input
        v-bind="bind('xa_data_source_class_name')"
        placeholder="数据库驱动提供的 XADataSource 实现类"
      />
    </el-form-item>
    <el-form-item
      label="写入批次大小"
      prop="batch_size"
      :rules="rules.batch_size"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('batch_size')"
          :min="1"
          controls-position="right"
          placeholder="请输入写入批次大小"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </el-form-item>
    <el-form-item
      v-for="item in batchFields"
      :key="item.key"
      :label="item.label"
      :prop="item.key"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind(item.key)"
          :disabled="
            isJdbc &&
            config.is_exactly_once &&
            ['retry_times', 'batch_interval'].includes(item.key)
          "
          :min="item.min"
          controls-position="right"
          :placeholder="item.placeholder || `请输入${item.label}`"
          class="unit-input__control"
        />
        <span class="unit-input__unit">{{ item.unit }}</span>
      </div>
    </el-form-item>

    <div class="h2-titles row-full">
      扩展参数
      <span class="form-item-description">
        不同输出目标支持的参数不同，未列出的可不配置。
      </span>
    </div>
    <div class="row-full">
      <advanced-config-table
        ref="advancedTableRef"
        :model-value="isJdbc ? jdbcAdvancedRows : config.advancedConfig"
        :presets="advancedConfigPresets"
        :readonly="readonly"
        @update:model-value="
          update(
            isJdbc
              ? { advancedConfig: $event, jdbcAdvancedInitialized: true }
              : { advancedConfig: $event }
          )
        "
      />
    </div>
  </el-form>
</template>

<script setup>
/**
 * @file jdbcSinkForm.vue
 * @description JDBC 输出端表单，管理写入模式及有效配置。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, ref, watch } from "vue";

import { columnsList } from "@/api/da/dataSource/dataSource.js";

import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import { sinkAdvanced } from "./jdbcOptions.js";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import TableSelector from "./tableSelector.vue";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceDbname,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  parseDatasourceConfig,
} from "./datasource.js";
import { useDatasourceOptions } from "./useDatasourceOptions.js";
import { useDatabaseScopeOptions, renderDatabaseNode } from "./useDatabaseScopeOptions.js";
import { useModelForm, useJdbcAdvancedRows } from "./useModelForm.js";

/**
 * JDBC 族通用输出配置, 目标表字段结构决定输出端字段
 * @props modelValue 本端配置, 由父层持有
 * @props readonly 是否只读
 * @props datasourceTypes 本表单可选的平台数据源连接类型
 * @props upstreamFields 输入端字段, 新建表时作为目标表结构
 * @props upstreamTableName 输入端选的表名, 自动建表时作为目标表名默认值
 */
const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  datasourceTypes: { type: Array, default: () => [] },
  upstreamFields: { type: Array, default: () => [] },
  upstreamTableName: { type: String, default: "" },
});

const emit = defineEmits(["update:modelValue", "schemaChange"]);
const isJdbc = computed(
  () => !props.datasourceTypes.some((type) => type.toLowerCase() === "doris")
);

const DEFAULT_CONFIG = {
  datasourceId: null,
  database: "",
  target_table_mode: "existing",
  target_table: "",
  target_table_name: "",
  write_mode: "insert",
  update_keys: [],
  batch_size: 3000,
  batch_interval: 1000,
  retry_times: 3,
  advancedConfig: [],
  sql_mode: "auto",
  query_sql: "",
  custom_sql: "",
  is_exactly_once: false,
  xa_data_source_class_name: "",
};

const JDBC_ADVANCED_PRESETS = [
  {
    name: "field_ide",
    value: "LOWERCASE",
    description: "输出字段大小写策略，取值需符合 JDBC 插件定义",
  },
];

const LEGACY_ADVANCED_PRESETS = [
  {
    name: "stream_load_buffer_size",
    value: "10485760",
    description:
      "Stream Load 写入缓冲区大小，单位 Byte，建议 10485760（10*1024*1024）",
  },
  {
    name: "sink.label_prefix",
    value: "qdata_sink_",
    description: "写入任务的 Label 前缀，用于标识和去重",
  },
  {
    name: "sink.max_retries",
    value: "3",
    description: "写入失败时的最大重试次数",
  },
  {
    name: "rewriteBatchedStatements",
    value: "true",
    description: "是否启用批量重写，提升写入性能（MySQL 适用）",
  },
];

const advancedConfigPresets = computed(() =>
  props.datasourceTypes.some((type) =>
    ["MySql", "Oracle", "Oracle11"].includes(type)
  )
    ? JDBC_ADVANCED_PRESETS
    : LEGACY_ADVANCED_PRESETS
);

// 三种写入方式的说明, 覆盖写入的备份提醒按原型要求红色加粗
const WRITE_MODE_TIPS = {
  insert: {
    type: "primary",
    title: "追加写入说明",
    content:
      "将数据直接追加写入目标表，保留目标表中已有的数据，不会覆盖或更新历史记录。适用于日志采集、历史数据归档等场景。",
  },
  overwrite: {
    type: "warning",
    title: "覆盖写入说明",
    content:
      '写入前清空目标表中的已有数据，再将本次读取的数据写入目标表。适用于全量数据同步、数据迁移等场景。<br/><strong class="text-danger">覆盖前请确认目标表已备份。</strong>',
  },
  upsert: {
    type: "primary",
    title: "增量同步说明",
    content:
      "根据主键配置（如主键、唯一键）识别目标表中的记录，已存在的数据执行更新，不存在的数据执行新增。适用于增量同步、业务数据持续更新等场景。",
  },
};

// 非必填的攒批/重试参数, 结构与单位一致, 统一渲染
const batchFields = [
  {
    key: "batch_interval",
    label: "批次刷新间隔",
    unit: "毫秒",
    min: 0,
    placeholder: "请输入批次满刷新间隔，单位毫秒，0 表示关闭",
  },
  { key: "retry_times", label: "写入重试次数", unit: "次", min: 0 },
];

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
// 校验规则按配置字段名给, 与 el-form-item 的 prop 同名
const rules = {
  datasourceId: required("请选择目标数据源"),
  database: required("请选择数据库/模式"),
  target_table_mode: required("请选择目标表配置方式"),
  write_mode: required("请选择写入方式"),
  update_keys: required("请选择更新列字段"),
  batch_size: required("请输入写入批次大小"),
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
const effectiveDataMode = computed(
  () =>
    config.value.data_save_mode ||
    (config.value.write_mode === "overwrite" ? "DROP_DATA" : "APPEND_DATA")
);
const effectiveUpsert = computed(
  () => config.value.enable_upsert ?? config.value.write_mode === "upsert"
);
const effectiveSchemaMode = computed(
  () =>
    config.value.schema_save_mode ||
    (config.value.target_table_mode === "new"
      ? "CREATE_SCHEMA_WHEN_NOT_EXIST"
      : "ERROR_WHEN_SCHEMA_NOT_EXIST")
);
watch(
  () => config.value.is_exactly_once,
  (enabled) => {
    if (isJdbc.value && enabled) update({ retry_times: 0, batch_interval: 0 });
  }
);
// 传函数而不是数组引用: 连接类型回填后要按新类型重新请求连接列表
const datasource = useDatasourceOptions(() => props.datasourceTypes);

const formRef = ref(null);
const advancedTableRef = ref(null);
const targetColumns = ref([]);
const columnsLoading = ref(false);

let columnsRequestId = 0;

/**
 * 等目标表字段加载结束: 校验时由「下一步」按钮的 loading 承接
 * @returns {Promise<void>}
 */
function waitColumnsSettled() {
  if (!columnsLoading.value) return Promise.resolve();
  return new Promise((resolve) => {
    const stop = watch(columnsLoading, (loading) => {
      if (loading) return;
      stop();
      resolve();
    });
  });
}

// 新增时未选连接, 按表单声明的平台数据源类型兜底展示
const currentDatasourceType = computed(
  () => config.value.datasourceType || props.datasourceTypes[0]
);

const jdbcAdvancedRows = useJdbcAdvancedRows({
  config,
  update,
  options: sinkAdvanced,
  datasourceType: currentDatasourceType,
  isJdbc,
  readonly: () => props.readonly,
});

const dataTypeLabel = computed(() =>
  getDatasourceTypeLabel(currentDatasourceType.value)
);

const dataCategoryLabel = computed(() =>
  getDatasourceCategoryLabel(currentDatasourceType.value)
);

const dataCategoryIcon = computed(() =>
  getDatasourceCategoryIcon(currentDatasourceType.value)
);

// 标签配色按平台数据源类型定义走, 与 Datasource 的类型标签同一口径
const dataTypeTagColor = computed(() =>
  getDatasourceTypeTagColor(currentDatasourceType.value)
);

const writeModeTip = computed(
  () => WRITE_MODE_TIPS[config.value.write_mode] || WRITE_MODE_TIPS.insert
);

const {
  databaseOptions,
  databaseTree,
  databaseLoading,
  loadDatabaseOptions,
  shouldLoadDatasourceOptions,
} = useDatabaseScopeOptions(config, update);

// 当前库/模式上下文：优先取用户选择时记录的 database_scope，
// 兼容旧草稿未存 scope 的情况，按 database 值从叶子选项反查
const databaseScope = computed(() => {
  const scope = config.value.database_scope;
  if (scope && (scope.dbName || scope.schemaName)) return scope;
  const matched = databaseOptions.value.find(
    (o) => o.value === config.value.database
  );
  if (matched)
    return { dbName: matched.dbName, schemaName: matched.schemaName };
  // 选项未就绪或加载失败时按库名兜底, 保证表列表请求始终带库参数
  return config.value.database
    ? { dbName: config.value.database, schemaName: "" }
    : null;
});

// 数据源变化后重新加载「数据库/模式」下拉选项（编辑回填兜底；
// 手选时 handleDatasourceChange 已直调，按 id 去重避免重复请求）
watch(
  () => config.value.datasourceId,
  (id) => {
    if (!shouldLoadDatasourceOptions(id)) return;
    loadDatabaseOptions(id);
  },
  { immediate: true }
);

// TableSelector 按数组取数, 已有表模式下把单表选择包成一项
const targetTableNames = computed(() =>
  config.value.target_table ? [config.value.target_table] : []
);

// 输出端字段: 已有表取目标表结构, 新建表直接沿用上游字段
const sinkFields = computed(() =>
  (isJdbc.value && config.value.sql_mode === "custom") ||
  config.value.target_table_mode === "new"
    ? props.upstreamFields
    : targetColumns.value.map((item) => ({
        id: item.name,
        name: item.name,
        type: item.type,
        length: item.length,
        scale: item.scale,
        nullable: item.nullable,
        primaryKey: item.primaryKey,
      }))
);

const fieldNames = computed(() => sinkFields.value.map((item) => item.name));

/**
 * 拉取目标表字段结构
 * @param {Number|String} datasourceId 数据源 ID
 * @param {String} tableName 目标表名
 */
async function loadColumns(datasourceId, tableName) {
  const currentId = ++columnsRequestId;

  if (!datasourceId || !tableName) {
    targetColumns.value = [];
    emit("schemaChange", sinkFields.value);
    return;
  }

  columnsLoading.value = true;
  try {
    // 字段接口按库/模式实时查: 必须带 dbname 与 sid(模式名), 否则后端按连接默认库取元数据
    const res = await columnsList({
      id: datasourceId,
      tableName,
      dbname: databaseScope.value?.dbName || config.value.database || undefined,
      sid: databaseScope.value?.schemaName || undefined,
    });
    if (currentId !== columnsRequestId) return;
    targetColumns.value = normalizeColumns(res.data || []);
    emit("schemaChange", sinkFields.value);
  } catch {
    if (currentId !== columnsRequestId) return;
    targetColumns.value = [];
    emit("schemaChange", sinkFields.value);
  } finally {
    if (currentId === columnsRequestId) columnsLoading.value = false;
  }
}

/**
 * 接口字段行归一为统一字段结构
 * @param {Array<Object>} rows 接口返回的字段行
 * @returns {Array<Object>} 去重后的字段
 */
function normalizeColumns(rows) {
  const seen = new Set();
  return rows.reduce((list, row) => {
    // columnsList 返回 engName/cnName, 其他字段接口返回 columnName/columnComment
    const name = row.columnName || row.engName;
    if (!name || seen.has(name)) return list;
    seen.add(name);
    list.push({
      name,
      type: row.columnType || "",
      comment: row.cnName || row.columnComment || "",
      length: row.columnLength,
      scale: row.columnScale,
      // 标记位可能是字符串 "1"/"0" 也可能是数字, 统一按字符串比较
      nullable: String(row.nullableFlag) !== "1",
      primaryKey: String(row.pkFlag) === "1",
    });
    return list;
  }, []);
}

// 编辑回填与已有表切换: 按当前数据源 + 目标表取一次字段;
// 库/模式上下文补齐后也要按正确的 dbname/sid 重取一次
watch(
  () => [
    config.value.datasourceId,
    config.value.target_table,
    config.value.target_table_mode,
    config.value.sql_mode,
    `${databaseScope.value?.dbName || ""}|${databaseScope.value?.schemaName || ""}`,
  ],
  ([datasourceId, tableName, mode]) => {
    if (
      mode === "existing" &&
      config.value.sql_mode !== "custom" &&
      datasourceId &&
      tableName
    )
      loadColumns(datasourceId, tableName);
    else {
      columnsRequestId++;
      targetColumns.value = [];
      emit("schemaChange", sinkFields.value);
    }
  },
  { immediate: true }
);

// 新建表时上游字段就是目标结构, 上游变化后同步给父层
watch(
  () => props.upstreamFields,
  () => {
    if (
      config.value.target_table_mode === "new" ||
      config.value.sql_mode === "custom"
    )
      emit("schemaChange", sinkFields.value);
  }
);

/**
 * 切换写入方式: 切离更新写入后匹配主键不再成立, 置空防止残留失效选择
 * @param {String} mode 写入方式
 */
function changeWriteMode(mode) {
  update(
    mode === "upsert"
      ? { write_mode: mode }
      : { write_mode: mode, update_keys: [] }
  );
}

/**
 * 换目标数据源: 库、表、更新列都不再成立
 * @param {Number|String|null} value 数据源 ID
 */
function handleDatasourceChange(value) {
  const target = datasource.find(value);
  const connection = parseDatasourceConfig(target);
  const fenodes =
    connection.fenodes ||
    (connection.ip && connection.port
      ? `${connection.ip}:${connection.port}`
      : "");
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType: target?.datasourceType || "",
    datasourceConfig: {
      ...connection,
      fenodes,
      username: connection.username || connection.user || "",
      password: connection.password || "",
    },
    database: getDatasourceDbname(target),
    // 换数据源后库/模式上下文失效, 置空由选项加载兜底回填
    database_scope: null,
    target_table: "",
    target_table_name: "",
    update_keys: [],
  });
  // 选完目标数据源立刻请求该数据源下的库/模式列表
  loadDatabaseOptions(value);
}

/**
 * 换库后清空已选目标表, 并记录库/模式上下文供表列表按库过滤
 * @param {String} value 库名或模式名（叶子节点取值）
 */
function handleDatabaseChange(value) {
  const matched = databaseOptions.value.find((o) => o.value === value);
  update({
    database: value || "",
    database_scope: value
      ? {
          dbName: matched?.dbName || value,
          schemaName: matched?.schemaName || "",
        }
      : null,
    target_table: "",
    update_keys: [],
  });
}

/**
 * 切换已有表/新建表: 清掉另一种方式的选择, 自动建表的目标表名保持为空
 * @param {String} mode 目标表配置方式
 */
function handleTargetTableModeChange() {
  // 切换后目标字段结构会变(已有表字段/上游字段), 匹配键一并置空
  update({ target_table: "", target_table_name: "", update_keys: [] });
}

// 自动建表时目标表名默认沿用输入端选的表名, 仍可手动修改;
// 记录自动带出的值, 上游换表后只覆盖尚未手改过的默认值
const autoFilledTableName = ref("");

watch(
  () => [props.upstreamTableName, config.value.target_table_mode],
  ([tableName, mode]) => {
    if (mode !== "new" || !tableName) return;
    const current = config.value.target_table_name;
    if (current === tableName) return;
    if (!current || current === autoFilledTableName.value) {
      autoFilledTableName.value = tableName;
      update({ target_table_name: tableName });
    }
  }
);

/**
 * 选择已有目标表
 * @param {Array<String>} tables 已选表, 单选时只有一项
 */
function handleTargetTableChange(tables) {
  update({ target_table: tables[0] || "", update_keys: [] });
}

/**
 * 本端校验: 目标表字段仍在加载时先等请求结束, 由下一步的 loading 承接
 * @returns {Promise<Boolean>} 是否通过
 */
async function validate() {
  await waitColumnsSettled();
  // 扩展参数行内校验: 参数名/值未填完整的行会标红拦截
  if (advancedTableRef.value && !advancedTableRef.value.validate()) {
    return false;
  }
  if (!formRef.value) return false;
  return formRef.value.validate().then(
    () => true,
    () => false
  );
}

/**
 * 本端有效提交参数: 按目标表配置方式与写入方式裁剪不适用的字段
 * @returns {Object} 提交配置
 */
function getData() {
  const data = { ...config.value };
  if (data.target_table_mode === "new") delete data.target_table;
  else delete data.target_table_name;
  if (isJdbc.value) {
    data.data_save_mode = effectiveDataMode.value;
    data.enable_upsert = effectiveUpsert.value;
    data.schema_save_mode = effectiveSchemaMode.value;
    if (data.is_exactly_once) {
      data.retry_times = 0;
      data.batch_interval = 0;
    }
    if (!data.enable_upsert) delete data.update_keys;
  } else if (data.write_mode !== "upsert") delete data.update_keys;
  return data;
}

defineExpose({ validate, getData });
</script>
