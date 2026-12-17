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
    <div class="h2-titles row-full">目标源配置</div>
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

    <el-form-item label="数据库/模式" prop="database" :rules="rules.database">
      <el-tree-select
        v-bind="bind('database')"
        :data="databaseTree"
        :props="{ value: 'value', label: 'displayLabel', children: 'children' }"
        :popper-class="isFlatDatabaseList ? 'offline-scope-popper is-flat' : 'offline-scope-popper'"
        :render-content="renderDatabaseNode"
        node-key="value"
        value-key="value"
        filterable
        default-expand-all
        :loading="databaseLoading"
        placeholder="请选择数据库/模式"
        @change="handleDatabaseChange"
      >
        <template v-if="config.database" #prefix>
          <qt-svg-icon icon-class="zbzc" class="prefix-icon database-scope-icon" />
        </template>
      </el-tree-select>
    </el-form-item>
    <qt-form-item
      label="目标表配置"
      prop="target_table_mode"
      :rules="rules.target_table_mode"
      :tip="targetTableModeTip"
    >
      <el-radio-group
        v-bind="bind('target_table_mode')"
        @change="handleTargetTableModeChange"
      >
        <el-radio value="existing">使用已有表</el-radio>
        <el-radio value="new">自动创建表</el-radio>
      </el-radio-group>
    </qt-form-item>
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
      :rules="rules.target_table_name"
    >
      <el-input
        v-bind="bind('target_table_name')"
        placeholder="请输入目标表名"
      />
    </el-form-item>

    <div class="h2-titles row-full">目标写入配置</div>

    <qt-form-item
      label="写入方式"
      prop="write_mode"
      :rules="rules.write_mode"
      :tip="writeModeTip"
    >
      <el-radio-group
        :model-value="effectiveWriteMode"
        @update:model-value="handleWriteModeChange"
      >
        <el-radio value="insert">追加写入</el-radio>
        <el-radio value="overwrite">覆盖写入</el-radio>
        <el-radio value="upsert">更新写入</el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      v-if="effectiveWriteMode === 'upsert'"
      label="更新匹配键"
      prop="update_keys"
      :rules="rules.update_keys"
      tip="请选择用于匹配目标记录的字段，支持多字段组合"
    >
      <qt-select
        v-bind="bind('update_keys')"
        multiple
        filterable
        placeholder="请选择更新匹配键"
      >
        <el-option
          v-for="item in fieldNames"
          :key="item"
          :label="item"
          :value="item"
        />
      </qt-select>
    </qt-form-item>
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

    <div class="row-full">
      <advanced-config-table
        collapsible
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
import { validateAlphaNumUnderscore } from "@/utils/validate";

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

// 三种写入方式的说明随选择切换, 直接作为写入方式的行内 tip, 覆盖写入的清空提醒按原型要求红色加粗
const WRITE_MODE_TIPS = {
  insert:
    "将源端数据追加写入目标表，保留已有数据，不覆盖或更新历史记录，适用于日志采集及历史归档场景。",
  overwrite:
    '写入前清空目标表原有数据，再写入本次数据，适用于全量同步及数据重建场景。<strong class="text-danger">请注意，原有数据将被清空。</strong>',
  upsert:
    "根据主键、唯一键等匹配目标表记录，存在则更新，不存在则新增，适用于增量同步及数据持续更新场景。",
};

// 目标表配置的行内引导: 自动建表依赖目标库与驱动能力, 不保证所有数据库都能成功
const TARGET_TABLE_MODE_TIPS = {
  existing:
    "写入目标库中已存在的表，推荐使用。",
  new:
    '按源端字段自动建表，<strong class="text-danger">是否可用取决于数据库及驱动，可能失败。</strong>',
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
  // 新建表名与 dm/dp 模型表名同一口径: 仅字母、数字、下划线
  target_table_name: [
    ...required("请输入目标表名"),
    {
      validator: validateAlphaNumUnderscore("表名只能包含字母、数字和下划线"),
      trigger: ["blur", "change"],
    },
  ],
  write_mode: required("请选择写入方式"),
  update_keys: required("请选择更新匹配键"),
  batch_size: required("请输入写入批次大小"),
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
const effectiveWriteMode = computed(() =>
  config.value.data_save_mode === "DROP_DATA"
    ? "overwrite"
    : config.value.enable_upsert === true
    ? "upsert"
    : config.value.write_mode
);
const effectiveDataMode = computed(() =>
  effectiveWriteMode.value === "overwrite" ? "DROP_DATA" : "APPEND_DATA"
);
const effectiveUpsert = computed(() => effectiveWriteMode.value === "upsert");
const effectiveSchemaMode = computed(() =>
  config.value.target_table_mode === "new"
    ? "CREATE_SCHEMA_WHEN_NOT_EXIST"
    : "ERROR_WHEN_SCHEMA_NOT_EXIST"
);
watch(
  () => config.value.is_exactly_once,
  (enabled) => {
    if (isJdbc.value && enabled) update({ retry_times: 0, batch_interval: 0 });
  }
);
// 传函数而不是数组引用: 详情异步回填类型后要按新类型重新请求连接列表
const datasource = useDatasourceOptions(() => props.datasourceTypes);

const formRef = ref(null);
const advancedTableRef = ref(null);
const targetColumns = ref([]);
const columnsLoading = ref(false);

let columnsRequestId = 0;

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
  () => WRITE_MODE_TIPS[effectiveWriteMode.value] || WRITE_MODE_TIPS.insert
);
const targetTableModeTip = computed(
  () => TARGET_TABLE_MODE_TIPS[config.value.target_table_mode] || ""
);
const {
  databaseOptions,
  databaseTree,
  isFlatDatabaseList,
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

// 进行中的目标表字段请求: 校验时先等它结束, 不打断用户操作
let columnsPromise = null;

/**
 * 拉取目标表字段结构
 * @param {Number|String} datasourceId 数据源 ID
 * @param {String} tableName 目标表名
 */
async function fetchColumns(datasourceId, tableName) {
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
 * 触发目标表字段拉取并登记进行中的请求
 * @param {Number|String} datasourceId 数据源 ID
 * @param {String} tableName 目标表名
 */
async function loadColumns(datasourceId, tableName) {
  const task = fetchColumns(datasourceId, tableName);
  columnsPromise = task;
  try {
    await task;
  } finally {
    if (columnsPromise === task) columnsPromise = null;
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
    if (mode === "existing" && datasourceId && tableName)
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
    if (config.value.target_table_mode === "new")
      emit("schemaChange", sinkFields.value);
  }
);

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
 * 切换写入方式: 同步落库用的模式标记, 并重置 SQL 取数配置
 * @param {String} mode 写入方式
 */
function handleWriteModeChange(mode) {
  update({
    write_mode: mode,
    data_save_mode: mode === "overwrite" ? "DROP_DATA" : "APPEND_DATA",
    enable_upsert: mode === "upsert",
    // 切离更新写入后匹配键不再成立, 置空防止残留失效选择
    update_keys: mode === "upsert" ? config.value.update_keys : [],
    sql_mode: "auto",
    query_sql: "",
    custom_sql: "",
  });
}

/**
 * 切换已有表/新建表: 清掉另一种方式的选择, 自动建表的目标表名由上游表名 watch 带出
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
  while (columnsPromise) await columnsPromise;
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
  const data = { ...config.value, write_mode: effectiveWriteMode.value };
  if (isJdbc.value) {
    data.sql_mode = "auto";
    delete data.query_sql;
    delete data.custom_sql;
  }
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
