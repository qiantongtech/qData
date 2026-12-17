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
    <guide-tip-panel
      v-if="isSource && !readonly"
      type="primary"
      title="数据读取配置说明"
      :content="[
        '选择需要同步的数据表，按需调整读取批次、Tablet 切分大小和过滤条件。',
      ]"
      class="mb15 row-full"
    />
    <div class="h2-titles row-full">
      {{ isSource ? "来源数据源配置" : "目标源配置" }}
    </div>
    <el-form-item :label="isSource ? '数据来源类型' : '数据目标类型'">
      <qt-dict-tag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item :label="isSource ? '数据来源库' : '数据目标库'">
      <qt-dict-tag
        :value="dataTypeLabel"
        :type="dataTypeTagColor"
        :datasource-type="currentDatasourceType"
      />
    </el-form-item>
    <qt-form-item
      :label="isSource ? '来源数据源' : '目标数据源'"
      prop="datasourceId"
      :rules="requireSelection('请选择 Doris 数据源')"
    >
      <datasource-select
        :model-value="config.datasourceId"
        :options="datasources.options"
        :loading="datasources.loading"
        :placeholder="isSource ? '请选择数据源' : '请选择目标数据源'"
        @change="changeDatasource"
      />
    </qt-form-item>

    <div class="h2-titles row-full">
      {{ isSource ? "数据对象配置" : "目标对象配置" }}
    </div>
    <el-form-item
      :label="isSource ? '数据库' : '目标数据库'"
      prop="database"
      :rules="requireSelection('请选择数据库')"
    >
      <el-tree-select
        :popper-class="isSource ? '' : 'offline-scope-popper is-flat'"
        :render-content="isSource ? undefined : renderDatabaseNode"
        :model-value="config.database"
        :data="databaseTree"
        node-key="value"
        :disabled="!config.datasourceId"
        :loading="loadingDatabases"
        filterable
        default-expand-all
        placeholder="请选择数据库"
        @update:model-value="changeDatabase"
      >
        <template v-if="!isSource && config.database" #prefix>
          <qt-svg-icon icon-class="zbzc" class="prefix-icon database-scope-icon" />
        </template>
      </el-tree-select>
    </el-form-item>
    <slot name="before-table" :config="config" :update="update" />
    <table-selector
      v-if="!isAutoCreate"
      :key="JSON.stringify([config.datasourceId, config.database])"
      :model-value="
        isSource
          ? config.tables
          : config.target_table
          ? [config.target_table]
          : []
      "
      :label="isSource ? '来源表' : '目标表'"
      :placeholder="isSource ? '请选择来源表' : '请选择目标表'"
      :prop-path="isSource ? 'tables' : 'target_table'"
      :datasource-id="config.datasourceId"
      :db-name="config.database"
      :disabled="!config.database"
      :tip="
        isSource
          ? ''
          : '请选择已有目标表。系统自动识别表模型，并据此判断是否支持更新写入，无需手动配置。'
      "
      @update:model-value="changeTable"
    />
    <slot
      name="after-table"
      :config="config"
      :bind="bind"
      :is-auto-create="isAutoCreate"
    />
    <slot
      :config="config"
      :bind="bind"
      :update="update"
      :is-auto-create="isAutoCreate"
    />

    <div v-if="isSource" class="h2-titles row-full">
      扩展参数
      <span class="form-item-description">参数值默认留空，留空时使用插件默认值。</span>
    </div>
    <advanced-config-table
      :collapsible="!isSource"
      ref="advancedTableRef"
      :model-value="advancedRows"
      :readonly="readonly"
      @update:model-value="
        update({ advancedConfig: $event, dorisAdvancedInitialized: true })
      "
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
            v-for="option in advancedOptions"
            :key="option.name"
            :label="option.name"
            :value="option.name"
            :disabled="
              option.name !== row.name &&
              advancedRows.some((item) => item.name === option.name)
            "
          />
        </el-select>
      </template>
      <template #value="{ row, commit }">
        <span v-if="readonly">{{ row.value }}</span>
        <el-select
          v-else-if="advancedOptionsByName[row.name]?.boolean"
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

<script setup>
// Doris 两端共用的连接选择、库表联动、元数据加载和高级参数表。

import { computed, ref, watch } from "vue";

import { ElMessage } from "element-plus";

import { columnsList } from "@/api/da/dataSource/dataSource.js";
import { getRealtimeMcTaskScopeList } from "@/api/mc/task/task.js";
import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import { renderDatabaseNode } from "../shared/useDatabaseScopeOptions.js";
import TableSelector from "../shared/tableSelector.vue";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceDbname,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
} from "../shared/datasource.js";
import { useDatasourceOptions } from "../shared/useDatasourceOptions.js";
import {
  getWarehouseWriteMode,
  WAREHOUSE_WRITE_MODES,
} from "../shared/warehouseWriteMode.js";
import meta from "./meta.js";
import {
  buildAdvancedRows,
  DORIS_DEFAULTS,
  getAdvancedOptions,
  normalizeDorisConfig,
} from "./adapter.js";

/**
 * @prop {'source' | 'sink'} side 端点方向。
 * @prop {Object} modelValue 当前端点的业务配置。
 * @prop {boolean} readonly 是否禁用编辑。
 * @prop {Array} upstreamFields 自动建表使用的来源字段。
 */
const props = defineProps({
  side: { type: String, required: true },
  modelValue: { type: Object, default: () => ({}) },
  readonly: Boolean,
  upstreamFields: { type: Array, default: () => [] },
});

/**
 * @emits update:modelValue 业务配置更新。
 * @emits schemaChange 字段映射使用的字段结构更新。
 */
const emit = defineEmits(["update:modelValue", "schemaChange"]);

const isSource = props.side === "source";
const config = computed(() => {
  const merged = {
    ...DORIS_DEFAULTS[props.side],
    ...normalizeDorisConfig(props.modelValue, props.side),
  };
  // 旧配置可能只有 doris_write_mode: 单选已按它回显, 这里补齐 write_mode,
  // 否则必填校验读的是 write_mode, 会出现"看着已选中却提示请选择写入方式"
  if (!isSource && !merged.write_mode) {
    const mode = getWarehouseWriteMode(merged);
    if (WAREHOUSE_WRITE_MODES.some(({ value }) => value === mode)) {
      merged.write_mode = mode;
    }
  }
  return merged;
});
const isAutoCreate = computed(
  () => !isSource && config.value.target_table_mode === "new"
);
const tableName = computed(() =>
  isSource
    ? config.value.tables?.[0]
    : isAutoCreate.value
    ? ""
    : config.value.target_table
);
const formRef = ref(null);
const advancedTableRef = ref(null);
const datasources = useDatasourceOptions(meta.datasourceTypes);
const databases = ref([]);
const databaseTree = computed(() =>
  databases.value.map((value) => ({ value, label: value }))
);
// 类型标签与 shared/jdbcSourceForm 同口径: 按当前端实际数据源类型反查名称、图标与配色
const currentDatasourceType = computed(
  () => config.value.datasourceType || meta.datasourceTypes[0]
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
const dataTypeTagColor = computed(() =>
  getDatasourceTypeTagColor(currentDatasourceType.value)
);
const loadingDatabases = ref(false);
const loadingMetadata = ref(false);
const metadataError = ref("");
const tableFields = ref(null);
const advancedOptions = getAdvancedOptions(props.side);
const advancedOptionsByName = Object.fromEntries(
  advancedOptions.map((option) => [option.name, option])
);
const advancedRows = computed(() =>
  buildAdvancedRows(
    props.side,
    config.value.advancedConfig,
    config.value.dorisAdvancedInitialized
  )
);

/**
 * 创建连接或数据库的必选规则。
 * @param {string} message 未选择时的提示。
 * @returns {Array} Element Plus 校验规则。
 */
function requireSelection(message) {
  return [{ required: true, message, trigger: "change" }];
}

/**
 * 更新父组件持有的业务配置。
 * @param {Object} patch 待合并的字段。
 */
function update(patch) {
  if (!props.readonly) emit("update:modelValue", { ...config.value, ...patch });
}

/**
 * 生成表单控件的双向绑定。
 * @param {string} key 持久化配置字段。
 * @returns {Object} 控件的值和更新事件。
 */
function bind(key) {
  return {
    modelValue: config.value[key],
    "onUpdate:modelValue": (value) => update({ [key]: value }),
  };
}

/**
 * 切换连接，带出连接配置的库名并清空旧表配置。
 * @param {number | string | null} id 数据源 ID。
 */
function changeDatasource(id) {
  const datasource = datasources.find(id);
  changeDatabase(getDatasourceDbname(datasource), {
    datasourceId: id,
    datasourceName: datasource?.datasourceName || "",
    datasourceType: "Doris",
  });
}

/**
 * 更新所选库并重置依赖该库的配置。
 * @param {string} database 数据库名。
 * @param {Object} patch 随数据库一起写入的连接字段。
 */
function changeDatabase(database, patch = {}) {
  update({
    ...patch,
    database,
    ...(isSource
      ? {
          tables: [],
          filter_query: "",
          where_condition: "",
          read_mode: "table",
          query_sql: "",
        }
      : {
          target_table: "",
          target_table_name: "",
          target_table_model: "",
          create_table_buckets: DORIS_DEFAULTS.sink.create_table_buckets,
          create_table_replicas: DORIS_DEFAULTS.sink.create_table_replicas,
        }),
  });
}

/**
 * 更新选中的来源表或目标表。
 * @param {string[]} tables 单选表名，清空时为空数组。
 */
function changeTable(tables) {
  if (isSource) {
    if (
      (config.value.filter_query || config.value.where_condition) &&
      tableName.value !== tables[0]
    ) {
      ElMessage.info("来源表已变更，请复核数据过滤");
    }
    update({ tables, read_mode: "table", query_sql: "" });
    return;
  }
  update({ target_table: tables[0] || "", target_table_model: "" });
}

/**
 * 更换高级参数时清空旧值，并同步白名单中的描述。
 * @param {Object} row 扩展参数表提供的可编辑行。
 * @param {Function} commit 提交参数行更新。
 */
function changeAdvancedName(row, commit) {
  row.value = "";
  row.description = advancedOptionsByName[row.name]?.description || "";
  commit();
}

let databaseRequest = 0;

/**
 * 按连接查询数据库列表，忽略切换连接前发出的请求。
 * @param {number | string | null} id 数据源 ID。
 * @returns {Promise<void>}
 */
async function loadDatabases(id) {
  const request = ++databaseRequest;
  databases.value = [];
  loadingDatabases.value = Boolean(id);
  if (!id) return;
  try {
    const res = await getRealtimeMcTaskScopeList(id);
    if (request !== databaseRequest) return;
    databases.value = [
      ...new Set((res.data || []).map((row) => row.dbName).filter(Boolean)),
    ];
  } catch {
    // 加载失败时保持列表为空, 不弹出额外提示
  } finally {
    if (request === databaseRequest) loadingDatabases.value = false;
  }
}

let metadataRequest = 0;
// 当前字段加载的 Promise: 校验时先等它结束, 由下一步按钮的 loading 承接
let metadataPromise = null;

/**
 * 加载库表字段，自动建表时使用上游字段。
 * @returns {Promise<void>}
 */
async function fetchMetadata() {
  const request = ++metadataRequest;
  tableFields.value = null;
  metadataError.value = "";
  loadingMetadata.value = false;
  const { datasourceId, database } = config.value;
  if (isAutoCreate.value) {
    emit(
      "schemaChange",
      props.upstreamFields.map((field) => ({ ...field }))
    );
    return;
  }
  if (!datasourceId || !database || !tableName.value) {
    emit("schemaChange", []);
    return;
  }
  loadingMetadata.value = true;
  try {
    const res = await columnsList({
      id: datasourceId,
      dbname: database,
      tableName: tableName.value,
    });
    if (request !== metadataRequest) return;
    if (!res.data?.length) throw new Error("未获取到 Doris 表字段");
    const fields = res.data
      .map((column) => ({
        id: column.engName,
        name: column.engName,
        type: column.columnType,
        // 长度/小数位与 JDBC、StarRocks 端口径一致, 字段映射靠它判断截断与精度丢失
        length: column.columnLength == null ? null : Number(column.columnLength),
        scale: column.columnScale == null ? null : Number(column.columnScale),
        nullable: String(column.nullableFlag) !== "1",
        primaryKey: String(column.pkFlag) === "1",
        comment: column.cnName,
      }))
      .filter((field) => field.name);
    if (!fields.length) throw new Error("Doris 字段接口返回的字段名为空");
    tableFields.value = fields;
    emit("schemaChange", fields);
  } catch (error) {
    if (request !== metadataRequest) return;
    metadataError.value = error.message || "Doris 表元数据加载失败";
  } finally {
    if (request === metadataRequest) loadingMetadata.value = false;
  }
}

/**
 * 触发字段加载并登记进行中的请求
 * @returns {Promise<void>} 请求结束
 */
async function loadMetadata() {
  const task = fetchMetadata();
  metadataPromise = task;
  try {
    await task;
  } finally {
    if (metadataPromise === task) metadataPromise = null;
  }
}

watch(() => config.value.datasourceId, loadDatabases, { immediate: true });
watch(
  [
    () => config.value.datasourceId,
    () => config.value.database,
    tableName,
    isAutoCreate,
  ],
  (_, previous) => {
    if (previous?.length) emit("schemaChange", []);
    loadMetadata();
  },
  { immediate: true }
);
watch(
  () => props.upstreamFields,
  () => {
    if (isAutoCreate.value) loadMetadata();
  }
);

/**
 * 读取当前配置及高级参数行。
 * @returns {Object} 可暂存或转换的端点配置。
 */
function getData() {
  return {
    ...config.value,
    advancedConfig: advancedRows.value,
    dorisAdvancedInitialized: true,
  };
}

/**
 * 校验公共表单、字段加载状态及当前端的业务配置。
 * @param {Function} validateConfig 端点业务校验，接收当前表单配置。
 * @returns {Promise<boolean>} 校验是否通过。
 */
async function validate(validateConfig) {
  // 字段仍在加载时等本次请求结束, 由下一步按钮的 loading 承接
  while (metadataPromise) await metadataPromise;
  if (
    !(await formRef.value?.validate().catch(() => false)) ||
    !advancedTableRef.value?.validate()
  )
    return false;
  try {
    if (!isAutoCreate.value && !tableFields.value) {
      throw new Error(metadataError.value || "未获取到 Doris 表字段");
    }
    validateConfig(getData());
    return true;
  } catch (error) {
    ElMessage.warning(error.message);
    return false;
  }
}

defineExpose({ validate, getData, tableFields, metadataError });
</script>
