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
        '选择需要同步的数据表，按需调整读取字段、读取批次、任务并行度、每组数据分片数、扫描内存与过滤条件。',
      ]"
      class="mb15 row-full"
    />
    <div class="h2-titles row-full">
      {{ isSource ? "来源数据源配置" : "目标数据源配置" }}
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
      :rules="requireSelection('请选择 StarRocks 数据源')"
    >
      <datasource-select
        :key="config.datasourceId ?? ''"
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
      :model-value="selectedTables"
      :label="isSource ? '来源表' : '目标表'"
      :placeholder="isSource ? '请选择来源表' : '请选择目标表'"
      :prop-path="isSource ? 'tables' : 'target_table'"
      :datasource-id="config.datasourceId"
      :db-name="config.database"
      :tip="
        isSource
          ? ''
          : '请选择已有目标表。选择已有表后系统识别表模型与键字段，无需重复填写。'
      "
      @update:model-value="changeTable"
    />
    <slot
      name="after-table"
      :config="config"
      :bind="bind"
      :update="update"
      :fields="loadedFields"
      :is-auto-create="isAutoCreate"
    />
    <slot
      :config="config"
      :bind="bind"
      :update="update"
      :fields="loadedFields"
      :is-auto-create="isAutoCreate"
    />

    <div v-if="isSource" class="h2-titles row-full">
      扩展参数
      <span class="form-item-description">
        仅提供 StarRocks {{ isSource ? "Source" : "Sink" }} 支持的附加参数，留空时使用连接器默认值。
      </span>
    </div>
    <advanced-config-table
      :collapsible="!isSource"
      ref="advancedTableRef"
      :model-value="advancedRows"
      :readonly="readonly"
      @update:model-value="
        update({ advancedConfig: $event, starrocksAdvancedInitialized: true })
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
/**
 * @file endpointForm.vue
 * @description StarRocks 两端共用的库表选择、元数据、读取字段和扩展参数表单。
 * @author Codex
 * @created 2026-11-13
 * @prop {string} side 端点方向。
 * @prop {Object} modelValue 当前业务配置。
 * @prop {boolean} readonly 是否只读。
 * @prop {Object[]} upstreamFields 自动建表使用的上游字段。
 * @emits update:modelValue 更新业务配置。
 * @emits schemaChange 更新字段映射使用的元数据。
 */
import { computed, ref, watch } from "vue";

import { ElMessage } from "element-plus";

import { columnsList } from "@/api/da/dataSource/dataSource.js";
import { getTablesByDataSourceId } from "@/api/dpp/task/index.js";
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
import adapter, {
  buildAdvancedRows,
  DEFAULTS,
  getAdvancedOptions,
  normalizeStarrocksConfig,
} from "./adapter.js";
import meta from "./meta.js";

const props = defineProps({
  side: { type: String, required: true },
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
});
const emit = defineEmits(["update:modelValue", "schemaChange"]);

const formRef = ref(null);
const advancedTableRef = ref(null);
const databases = ref([]);
const databaseTree = computed(() =>
  databases.value.map((value) => ({ value, label: value }))
);
const loadingDatabases = ref(false);
const metadataError = ref("");
// 表字段元数据: 来源端「读取字段」候选集, 同时供字段映射使用
const loadedFields = ref([]);
const checkingTable = ref(false);
const metadataLoading = ref(false);
const datasources = useDatasourceOptions(meta.datasourceTypes);

const isSource = props.side === "source";
const config = computed(() => {
  const merged = {
    ...DEFAULTS[props.side],
    ...normalizeStarrocksConfig(props.modelValue, props.side),
  };
  // 旧配置可能只有 data_save_mode: 单选已按它回显, 这里补齐 write_mode,
  // 否则必填校验读的是 write_mode, 会出现"看着已选中却提示请选择写入方式"
  if (!isSource && !merged.write_mode) {
    const mode = getWarehouseWriteMode(merged);
    if (WAREHOUSE_WRITE_MODES.some(({ value }) => value === mode)) {
      merged.write_mode = mode;
    }
  }
  return merged;
});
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
const isAutoCreate = computed(
  () => !isSource && config.value.target_table_mode === "new"
);
const selectedTables = computed(() => {
  if (isSource) return config.value.tables;
  return config.value.target_table ? [config.value.target_table] : [];
});
const tableName = computed(() => selectedTables.value[0] || "");
const advancedOptions = getAdvancedOptions(props.side);
const advancedOptionsByName = Object.fromEntries(
  advancedOptions.map((option) => [option.name, option])
);
const advancedRows = computed(() =>
  buildAdvancedRows(
    props.side,
    config.value.advancedConfig,
    config.value.starrocksAdvancedInitialized
  )
);

/**
 * 构造必选校验规则。
 * @param {string} message 校验提示。
 * @returns {Object[]} Element Plus 校验规则。
 */
function requireSelection(message) {
  return [{ required: true, message, trigger: "change" }];
}

/**
 * 将表单改动同步到向导。
 * @param {Object} patch 修改的配置项。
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
    datasourceType: meta.connectorType,
  });
}

/**
 * 更新数据库并重置依赖该库的配置。
 * @param {string} database 数据库名。
 * @param {Object} [patch] 同时更新的数据源属性。
 */
function changeDatabase(database, patch = {}) {
  const tableConfig = isSource
    ? {
        tables: [],
        read_columns: [],
        scan_filter: tableName.value ? "" : config.value.scan_filter,
      }
    : {
        target_table: "",
        target_table_name: "",
        create_table_key_columns: [],
        create_table_buckets: DEFAULTS.sink.create_table_buckets,
        create_table_replicas: DEFAULTS.sink.create_table_replicas,
      };
  update({ ...patch, ...tableConfig, database });
}

/**
 * 更新来源表或已有目标表。
 * @param {string[]} tables 当前选表。
 */
function changeTable(tables) {
  if (isSource) {
    const scanFilter =
      tableName.value && tableName.value !== tables[0]
        ? ""
        : config.value.scan_filter;
    update({ tables, scan_filter: scanFilter, read_columns: [] });
    return;
  }
  update({ target_table: tables[0] || "" });
}

/**
 * 更新扩展参数名称，清空上一参数的值。
 * @param {Object} row 扩展参数行。
 * @param {Function} commit 提交参数行的回调。
 */
function changeAdvancedName(row, commit) {
  row.value = "";
  row.description = advancedOptionsByName[row.name]?.description || "";
  commit();
}

let databaseRequest = 0;
let metadataRequest = 0;
// 当前字段加载的 Promise: 校验时先等它结束, 由下一步按钮的 loading 承接
let metadataPromise = null;

/**
 * 加载选中连接的数据库列表。
 * @returns {Promise<void>}
 */
async function loadDatabases() {
  const request = ++databaseRequest;
  const { datasourceId } = config.value;
  databases.value = [];
  loadingDatabases.value = Boolean(datasourceId);
  if (!datasourceId) return;

  try {
    const response = await getRealtimeMcTaskScopeList(datasourceId);
    if (request !== databaseRequest) return;
    databases.value = [
      ...new Set(
        (response.data || []).map(({ dbName }) => dbName).filter(Boolean)
      ),
    ];
  } catch {
    // 加载失败时保持列表为空, 不弹出额外提示
  } finally {
    if (request === databaseRequest) loadingDatabases.value = false;
  }
}

/**
 * 按「读取字段」筛选要参与映射的来源字段, 未选择时读取全部字段。
 * @param {Object[]} fields 表字段元数据。
 * @returns {Object[]} 参与映射的字段。
 */
function filterReadFields(fields) {
  const columns = Array.isArray(config.value.read_columns)
    ? config.value.read_columns.filter(Boolean)
    : [];
  if (!isSource || !columns.length) return fields;
  const selected = new Set(columns);
  return fields.filter((field) => selected.has(field.name));
}

/**
 * 加载真实库表字段，自动建表时将来源字段作为映射候选。
 * @returns {Promise<void>}
 */
async function fetchMetadata() {
  const request = ++metadataRequest;
  const { datasourceId, database } = config.value;
  const table = tableName.value;
  loadedFields.value = [];
  metadataError.value = "";
  if (isAutoCreate.value) {
    emit(
      "schemaChange",
      props.upstreamFields.map((field) => ({ ...field }))
    );
    return;
  }
  if (!datasourceId || !database || !table) return;

  metadataLoading.value = true;
  try {
    const response = await columnsList({
      id: datasourceId,
      dbname: database,
      tableName: table,
    });
    if (request !== metadataRequest) return;

    const fields = (response.data || [])
      .filter(({ engName }) => engName)
      .map((column) => ({
        id: column.engName,
        name: column.engName,
        type: column.columnType,
        precision:
          column.columnLength == null ? null : Number(column.columnLength),
        scale: column.columnScale == null ? null : Number(column.columnScale),
        nullable: String(column.nullableFlag) !== "1",
        primaryKey: String(column.pkFlag) === "1",
        comment: column.cnName,
      }));
    if (!fields.length) throw new Error("未获取到 StarRocks 表字段");

    loadedFields.value = fields;
    emit("schemaChange", filterReadFields(fields));
  } catch (error) {
    if (request === metadataRequest)
      metadataError.value = error.message || "StarRocks 表字段加载失败";
  } finally {
    if (request === metadataRequest) metadataLoading.value = false;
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
// 读取字段变化后按新列集合重发字段结构, 字段映射随之更新
watch(
  () => config.value.read_columns,
  () => {
    if (isSource && loadedFields.value.length) {
      emit("schemaChange", filterReadFields(loadedFields.value));
    }
  }
);
watch(
  () => props.upstreamFields,
  () => {
    if (isAutoCreate.value) loadMetadata();
  }
);

/**
 * 读取表单配置，记录扩展参数初始化状态。
 * @returns {Object} 用于业务快照和适配的配置。
 */
function getData() {
  return {
    ...config.value,
    advancedConfig: advancedRows.value,
    starrocksAdvancedInitialized: true,
  };
}

/**
 * 校验当前端点，使用现有表列表接口检查自动建表的同名目标。
 * @param {Function} [validateConfig] 端点业务校验，接收当前表单配置和目标表字段。
 * @returns {Promise<boolean>} 当前步骤是否通过校验。
 */
async function validate(validateConfig) {
  if (checkingTable.value) return false;
  // 字段仍在加载时等本次请求结束, 由下一步按钮的 loading 承接
  while (metadataPromise) await metadataPromise;
  if (!(await formRef.value?.validate().catch(() => false))) return false;
  if (!advancedTableRef.value?.validate()) return false;

  try {
    if (!isAutoCreate.value && !loadedFields.value.length)
      throw new Error(metadataError.value || "未获取到 StarRocks 表字段");
    const data = getData();
    validateConfig?.(data, loadedFields.value);
    const endpoint = adapter[props.side](data);
    if (!isAutoCreate.value) return true;

    checkingTable.value = true;
    const [targetTable] = endpoint.dataSourceOption.tables;
    const {
      datasourceId,
      database,
      target_table_name: targetTableName,
    } = config.value;
    const response = await getTablesByDataSourceId(
      { datasourceId, dbName: database, tableName: targetTable },
      -1
    );
    if (
      datasourceId !== config.value.datasourceId ||
      database !== config.value.database ||
      targetTableName !== config.value.target_table_name ||
      !isAutoCreate.value
    )
      return false;
    if (!Array.isArray(response.data))
      throw new Error("未能校验 StarRocks 目标表是否存在，请重试");
    if (
      response.data.some(
        (table) => table.tableName?.toLowerCase() === targetTable.toLowerCase()
      )
    ) {
      throw new Error("目标表已存在，请更换新表名或选择使用已有表");
    }
    return true;
  } catch (error) {
    ElMessage.warning(error.message || "StarRocks 配置校验失败");
    return false;
  } finally {
    checkingTable.value = false;
  }
}

defineExpose({ validate, getData });
</script>
