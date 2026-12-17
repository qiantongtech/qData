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
    <div class="h2-titles row-full">目标端配置</div>
    <el-form-item label="数据目标类型">
      <QtDictTag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="数据库类型">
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
        :options="datasourceOptions"
        :loading="datasource.loading"
        placeholder="请选择目标数据源"
        @change="handleDatasourceChange"
      />
    </qt-form-item>

    <div class="h2-titles row-full">目标对象配置</div>
    <qt-form-item label="数据库" prop="database" :rules="rules.database">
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
        :popper-class="databasePopperClass"
        filterable
        default-expand-all
        :loading="databaseLoading"
        placeholder="请选择数据库"
        @change="handleDatabaseChange"
      >
        <template v-if="config.database" #prefix>
          <qt-svg-icon icon-class="zbzc" class="prefix-icon database-scope-icon" />
        </template>
      </el-tree-select>
    </qt-form-item>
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
        <el-radio
          v-for="item in TARGET_TABLE_MODE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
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
      :tip="targetTableTip"
      @update:model-value="handleTargetTableChange"
    />
    <qt-form-item
      v-else
      label="表级表名"
      prop="target_table_name"
      :rules="rules.target_table_name"
      :tip="targetTableNameTip"
    >
      <el-input
        v-bind="bind('target_table_name')"
        placeholder="请输入表级表名"
        maxlength="64"
      />
    </qt-form-item>

    <div class="h2-titles row-full">目标写入配置</div>
    <qt-form-item
      label="写入方式"
      prop="write_mode"
      :rules="rules.write_mode"
      :tip="writeModeTip"
      wrap-tip
    >
      <el-radio-group v-bind="bind('write_mode')">
        <el-radio value="insert">追加写入</el-radio>
        <el-radio value="overwrite" disabled>覆盖写入</el-radio>
        <el-radio value="upsert">更新写入</el-radio>
      </el-radio-group>
    </qt-form-item>
    <div v-if="config.write_mode === 'upsert'">
      <qt-form-item
        label="更新匹配键"
        prop="update_keys"
        :rules="rules.update_keys"
        :tip="updateKeysTip"
      >
        <qt-select
          v-bind="bind('update_keys')"
          multiple
          filterable
          :loading="columnsLoading"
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
    </div>
    <qt-form-item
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
    </qt-form-item>
    <qt-form-item
      v-for="item in batchFields"
      :key="item.key"
      :label="item.label"
      :prop="item.key"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind(item.key)"
          :min="item.min"
          controls-position="right"
          :placeholder="item.placeholder || `请输入${item.label}`"
          class="unit-input__control"
        />
        <span class="unit-input__unit">{{ item.unit }}</span>
      </div>
    </qt-form-item>

    <div class="row-full">
      <advanced-config-table
        collapsible
        ref="advancedTableRef"
        :model-value="config.advancedConfig"
        :readonly="readonly"
        @update:model-value="update({ advancedConfig: $event })"
      />
    </div>
  </el-form>
</template>

<script setup>
/**
 * @file jdbcSinkForm.vue
 * @description JDBC 族输出端表单，管理目标对象、写入参数及有效配置。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, ref, watch } from "vue";

import { columnsList } from "@/api/da/dataSource/dataSource.js";

import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import TableSelector from "./tableSelector.vue";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceDbname,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  isDatasourceOfType,
  parseDatasourceConfig,
} from "./datasource.js";
import { useDatasourceOptions } from "./useDatasourceOptions.js";
import { useDatabaseScopeOptions, renderDatabaseNode } from "./useDatabaseScopeOptions.js";
import { useModelForm } from "./useModelForm.js";
import { APPEND_CAPTURE_EVENTS_TIP, TARGET_TABLE_MODE_OPTIONS } from "../../model.js";

/**
 * JDBC 族通用输出配置, 目标表字段结构决定输出端字段
 * @props modelValue 本端配置, 由父层持有
 * @props readonly 是否只读
 * @props datasourceTypes 本表单可选的平台数据源类型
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

// 扩展参数默认按原型带出这四行, 用户可移除或改值
const DEFAULT_ADVANCED_CONFIG = [
  {
    name: "stream_load_buffer_size",
    value: "10485760",
    description:
      "Stream Load 写入缓冲区大小，单位 Byte，建议 10485760（10*1024*1024）",
  },
  {
    name: "sink.label_prefix",
    value: "qdata_sink_",
    description: "写入任务的 Label 前缀，用于标识和去重。",
  },
  {
    name: "sink.max_retries",
    value: "3",
    description: "写入失败时的最大重试次数。",
  },
  {
    name: "rewriteBatchedStatements",
    value: "true",
    description: "是否启用批量重写，提升写入性能（MySQL 适用）。",
  },
];

const DEFAULT_CONFIG = {
  datasourceId: null,
  database: "",
  target_table_mode: "existing",
  target_table: "",
  target_table_name: "",
  write_mode: "upsert",
  update_keys: [],
  batch_size: 3000,
  batch_interval: null,
  retry_times: 3,
  advancedConfig: props.datasourceTypes.some((type) =>
    isDatasourceOfType(type, ["Doris"])
  )
    ? DEFAULT_ADVANCED_CONFIG.filter(
        (item) => item.name !== "rewriteBatchedStatements"
      )
    : [],
};

// 目标表与表级表名互斥, 说明文案按原型逐字给出
const targetTableModeTip = "自动建表需数据库支持及建表权限，不修改已有表结构";
const targetTableTip =
  "若目标表不存在，系统会自动创建表（表结构以字段映射结果为准）。";
const targetTableNameTip = "默认与源表名称的一致，可根据需要修改。";
const updateKeysTip =
  "用于唯一识别目标表中的记录，建议选择主键或唯一键，支持多字段组合匹配。";

const WRITE_MODE_TIPS = {
  insert:
      APPEND_CAPTURE_EVENTS_TIP + "主键或唯一键冲突会导致写入失败。",
  overwrite:
      '写入前清空目标表原有数据，再写入本次数据，适用于全量同步及数据重建场景。<strong class="text-danger">请注意，原有数据将被清空。</strong>',
  upsert:
      "根据主键、唯一键等匹配目标表记录，存在则更新，不存在则新增，适用于增量同步及数据持续更新场景。",
};
const writeModeTip = computed(
    () => WRITE_MODE_TIPS[config.value.write_mode] || WRITE_MODE_TIPS.upsert
);

// 非必填的攒批/重试参数, 结构与单位一致, 统一渲染
const batchFields = [
  {
    key: "batch_interval",
    label: "批次刷新间隔",
    unit: "毫秒",
    min: 0,
    placeholder: "请输入批次刷新间隔，单位毫秒，0 表示关闭",
  },
  { key: "retry_times", label: "写入重试次数", unit: "次", min: 0 },
];

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
// 校验规则按配置字段名给, 与 el-form-item 的 prop 同名
const rules = {
  datasourceId: required("请选择目标数据源"),
  database: required("请选择数据库"),
  target_table_mode: required("请选择目标表配置"),
  target_table_name: required("请输入表级表名", "blur"),
  write_mode: required("请选择写入方式"),
  update_keys: required("请选择更新匹配键"),
  batch_size: required("请输入写入批次大小"),
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
// 传函数而非数组引用: 详情异步回显 draftType 后要按新的类型范围重新请求下拉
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
  () =>
    config.value.datasourceType ||
    datasource.find(config.value.datasourceId)?.datasourceType ||
    props.datasourceTypes[0]
);
const datasourceOptions = computed(() =>
  datasource.options.filter((item) =>
    isDatasourceOfType(item.datasourceType, [currentDatasourceType.value])
  )
);
const isJdbcSink = computed(
  () => !isDatasourceOfType(currentDatasourceType.value, ["Doris"])
);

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

const {
  databaseOptions,
  databaseTree,
  databasePopperClass,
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
    (option) => option.value === config.value.database
  );
  if (matched)
    return { dbName: matched.dbName, schemaName: matched.schemaName };
  // 选项未就绪或加载失败时按库名兜底, 保证表列表请求始终带库参数
  return config.value.database
    ? { dbName: config.value.database, schemaName: "" }
    : null;
});

// 数据源变化后重新加载「数据库」下拉选项（编辑回填兜底；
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
        comment: item.comment,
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
async function loadColumns(datasourceId, tableName, dbName, schemaName) {
  const currentId = ++columnsRequestId;

  if (!datasourceId || !tableName) {
    targetColumns.value = [];
    emit("schemaChange", sinkFields.value);
    return;
  }

  columnsLoading.value = true;
  try {
    // 字段接口按库/模式实时查: 必须带 dbname 与 sid(模式名), 否则后端按连接默认库取元数据
    const connectionDatabase = getDatasourceDbname(
      datasource.find(datasourceId)
    );
    const res = await columnsList({
      id: datasourceId,
      tableName,
      dbname: dbName || connectionDatabase || undefined,
      sid: schemaName || undefined,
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
    const name = row.columnName || row.engName;
    if (!name || seen.has(name)) return list;
    seen.add(name);
    list.push({
      name,
      // 字段中文名称: 详情页字段列表展示用, 元数据没给时留空
      comment: row.cnName || row.columnComment || row.comment || "",
      type: row.columnType || "",
      length: row.columnLength,
      scale: row.columnScale,
      // 标记位可能是字符串 "1"/"0" 也可能是数字, 统一按字符串比较
      nullable: String(row.nullableFlag) !== "1",
      primaryKey: String(row.pkFlag) === "1",
    });
    return list;
  }, []);
}

// 编辑回填与已有表切换: 按当前数据源 + 目标表取一次字段
watch(
  [
    () => config.value.datasourceId,
    () => config.value.target_table,
    () => config.value.target_table_mode,
    () => databaseScope.value?.dbName,
    () => databaseScope.value?.schemaName,
    () => databaseLoading.value && !databaseScope.value,
  ],
  ([datasourceId, tableName, mode, dbName, schemaName, waitingForScope]) => {
    if (mode === "existing" && datasourceId && tableName && waitingForScope) {
      columnsRequestId++;
      columnsLoading.value = true;
      return;
    }
    if (mode === "existing" && datasourceId && tableName)
      loadColumns(datasourceId, tableName, dbName, schemaName);
    else {
      columnsRequestId++;
      columnsLoading.value = false;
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
 * 换目标数据源: 库、表、更新匹配键都不再成立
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
    datasourceType: target?.datasourceType || currentDatasourceType.value || "",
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
 * 切换已有表/新建表: 另一种方式的选择不再成立, 一并清空
 * change 与 update:modelValue 同帧触发, 需把新模式一并写回,
 * 否则本次 update 基于尚未更新的 props.modelValue 会把模式覆盖回旧值
 * @param {String} mode 目标表配置
 */
function handleTargetTableModeChange(mode) {
  update({
    target_table_mode: mode,
    target_table: "",
    target_table_name: "",
    update_keys: [],
  });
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
 * 本端有效提交参数: 按目标表配置裁剪不适用的字段
 * @returns {Object} 提交配置
 */
function getData() {
  const data = { ...config.value };
  if (isJdbcSink.value) {
    const scope = databaseScope.value;
    data.targetDatabase =
      scope?.dbName ||
      getDatasourceDbname(datasource.find(data.datasourceId)) ||
      data.database;
    data.targetSchema = scope?.schemaName || "";
  }
  if (data.target_table_mode === "new") delete data.target_table;
  else delete data.target_table_name;
  return data;
}

defineExpose({ validate, getData });
</script>
