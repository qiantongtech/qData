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
    <div class="h2-titles row-full">来源数据源配置</div>
    <el-form-item label="数据来源类型">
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
      label="来源数据源"
      prop="datasourceId"
      :rules="rules.datasourceId"
    >
      <datasource-select
        v-model="config.datasourceId"
        :options="datasource.options"
        :loading="datasource.loading"
        @change="handleDatasourceChange"
      />
    </qt-form-item>

    <el-form-item
      v-if="cdcProfile?.pdConnection"
      label="PD 地址"
      prop="pd_addresses"
      :rules="rules.pd_addresses"
    >
      <el-input
        v-bind="bind('pd_addresses')"
        placeholder="例如 pd1:2379,pd2:2379"
      />
    </el-form-item>
    <div class="h2-titles row-full">数据对象配置</div>
    <el-form-item label="数据库" prop="database" :rules="rules.database">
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
    </el-form-item>
    <table-selector
      :model-value="config.tables"
      :datasource-id="config.datasourceId"
      :db-name="databaseScope?.dbName"
      :schema-name="databaseScope?.schemaName"
      label="来源表"
      prop-path="tables"
      placeholder="请选择来源表"
      @update:model-value="handleTablesChange"
    />
    <qt-form-item
      label="字段选择"
      prop="field_mode"
      :rules="rules.field_mode"
      :tip="FIELD_MODE_TIPS[config.field_mode]"
    >
      <el-radio-group v-bind="bind('field_mode')">
        <el-radio
          v-for="item in FIELD_MODE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <div v-if="config.field_mode === 'custom'">
      <qt-form-item
        label="指定字段"
        prop="selected_fields"
        :rules="rules.selected_fields"
      >
        <div class="datasource-line datasource-line--tight">
          <qt-select
            v-bind="bind('selected_fields')"
            multiple
            filterable
            :loading="columnsLoading"
            placeholder="请选择需要同步的字段"
          >
            <el-option
              v-for="item in columns"
              :key="item.name"
              :label="item.name"
              :value="item.name"
            />
          </qt-select>
          <el-button
            type="primary"
            class="qt-btn-theme"
            :disabled="!selectedTable || !config.selected_fields.length"
            @click="handlePreview"
          >
            数据预览
          </el-button>
        </div>
      </qt-form-item>
    </div>

    <div class="h2-titles row-full">数据读取配置</div>
    <qt-form-item
      label="读取方式"
      prop="read_mode"
      :rules="rules.read_mode"
      :tip="readModeTip"
    >
      <el-radio-group v-bind="bind('read_mode')" @change="handleReadModeChange">
        <el-radio
          v-for="item in readModeOptions"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      v-if="showIncrementalStart"
      label="增量起点"
      prop="scan_start"
      :rules="rules.scan_start"
      :tip="scanStartTip"
    >
      <el-radio-group
        :model-value="config.scan_start"
        @update:model-value="handleScanStartChange"
      >
        <el-radio
          v-for="item in scanStartOptions"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <el-form-item
      v-if="showStartTime"
      label="开始时间"
      prop="scan_start_time"
      :rules="rules.scan_start_time"
    >
      <el-date-picker
        v-bind="bind('scan_start_time')"
        type="datetime"
        value-format="YYYY-MM-DD HH:mm:ss"
        placeholder="请选择开始时间"
        class="form-item-fill"
      />
    </el-form-item>
    <qt-form-item label="读取限速">
      <div class="unit-input">
        <el-input-number
          v-bind="bind('read_limit')"
          :min="0"
          controls-position="right"
          placeholder="请输入读取限速"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行 / 秒</span>
      </div>
    </qt-form-item>
    <qt-form-item
      v-if="isMysqlCdc"
      label="采集标识"
      prop="server_id"
      :rules="rules.server_id"
      required
      :tip="serverIdTip"
    >
      <el-input
        v-bind="bind('server_id')"
        placeholder="例如 5400 或 5400-5500"
        maxlength="50"
      />
    </qt-form-item>

    <template v-if="showSnapshotGroup">
      <div class="h2-titles row-full">读取性能</div>
      <qt-form-item label="分片字段" :tip="snapshotSplitColumnTip">
        <el-select
          v-bind="bind('snapshot_split_column')"
          filterable
          clearable
          :loading="columnsLoading"
          placeholder="请选择分片字段"
        >
          <el-option
            v-for="item in columns"
            :key="item.name"
            :label="item.name"
            :value="item.name"
          />
        </el-select>
      </qt-form-item>
      <qt-form-item label="分片大小">
        <div class="unit-input">
          <el-input-number
            v-bind="bind('snapshot_split_size')"
            :min="1"
            controls-position="right"
            placeholder="请输入分片大小"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行</span>
        </div>
      </qt-form-item>
      <qt-form-item label="读取批次大小">
        <div class="unit-input">
          <el-input-number
            v-bind="bind('snapshot_fetch_size')"
            :min="1"
            controls-position="right"
            placeholder="请输入读取批次大小"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行 / 批</span>
        </div>
      </qt-form-item>
    </template>

    <template v-if="showCaptureGroup">
      <div class="h2-titles row-full">捕获变更</div>
      <div class="row-full">
        <qt-form-item
            label="变更事件"
            prop="capture_events"
            :rules="rules.capture_events"
            :tip="insertOnlyCapture ? '输出选择了「追加写入」，变更事件需仅勾选「监听新增」。' : captureEventsTip"
            :wrap-tip="insertOnlyCapture"
        >
          <el-checkbox-group v-bind="bind('capture_events')">
            <el-checkbox
              v-for="item in CAPTURE_EVENT_OPTIONS"
              :key="item.value"
              :value="item.value"
            >
              {{ item.label }}
            </el-checkbox>
          </el-checkbox-group>
        </qt-form-item>
      </div>
    </template>
    <template v-if="showDdlGroup">
      <div class="h2-titles row-full">DDL变更</div>
      <qt-form-item label="同步表结构变更" :tip="ddlSyncTip">
        <el-radio-group v-bind="bind('ddl_sync_enabled')">
          <el-radio :value="true">启用</el-radio>
          <el-radio :value="false">禁用</el-radio>
        </el-radio-group>
      </qt-form-item>
      <qt-form-item label="同步范围" :tip="ddlScopeTip">
        <el-checkbox-group
          v-bind="bind('ddl_sync_scope')"
          :disabled="!config.ddl_sync_enabled"
        >
          <el-checkbox
            v-for="item in DDL_SCOPE_OPTIONS"
            :key="item.value"
            :value="item.value"
          >
            {{ item.label }}
          </el-checkbox>
        </el-checkbox-group>
      </qt-form-item>
    </template>

    <div class="row-full">
      <advanced-config-table
        collapsible
        ref="advancedTableRef"
        :model-value="config.advancedConfig"
        @update:model-value="update({ advancedConfig: $event })"
      />
    </div>

    <SqlPreviewDialog
      v-model="previewVisible"
      :datasource-id="config.datasourceId"
      :sql-text="previewSql"
      :columns="previewColumns"
    />
  </el-form>
</template>

<script setup>
/**
 * @file jdbcSourceForm.vue
 * @description JDBC 族输入端 CDC 表单，提供校验、字段结构与有效配置读取。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, ref, watch } from "vue";

import SqlPreviewDialog from "@/components/QtSqlPreviewDialog/index.vue";
import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import TableSelector from "./tableSelector.vue";
import {
  getDatasourceCategory,
  getDatasourceCategoryIcon,
  getDatasourceDbname,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  getSourceCategoryLabel,
  parseDatasourceConfig,
} from "./datasource.js";
import { useDatasourceOptions } from "./useDatasourceOptions.js";
import {
  useDatabaseScopeOptions,
  renderDatabaseNode,
} from "./useDatabaseScopeOptions.js";
import { columnsList } from "@/api/da/dataSource/dataSource.js";
import { useModelForm } from "./useModelForm.js";
import { normalizeMysqlServerId } from "./cdcAdapter.js";
import {
  CAPTURE_EVENT_OPTIONS,
  canConfigureDdlSync,
  DDL_SCOPE_OPTIONS,
  FIELD_MODE_OPTIONS,
  FIELD_MODE_TIPS,
  READ_MODE_OPTIONS,
  SCAN_START_OPTIONS,
} from "../../model.js";

/**
 * JDBC 族通用输入配置, 由具体数据源表单传入承接的平台数据源类型
 * @props modelValue 本端配置, 由父层持有
 * @props readonly 是否只读
 * @props datasourceTypes 本表单可选的平台数据源连接类型
 * @props upstreamFields 上游字段, 输入端不使用
 */
const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  datasourceTypes: { type: Array, default: () => [] },
  cdcProfile: { type: Object, default: null },
  sinkConnectorId: { type: String, default: "" },
  insertOnlyCapture: Boolean,
  upstreamFields: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "schemaChange"]);

const selectSourceSchema = computed(
  () => props.cdcProfile?.scopedMetadata && props.cdcProfile.withSchema
);

// 说明文案按所选取值给出, 与需求逐字一致
const READ_MODE_TIPS = {
  FULL_INCREMENT: "首次全量+增量将先读取历史数据，再持续采集增量变更",
  INCREMENT_ONLY: "仅增量不读取历史数据",
};
const SCAN_START_TIPS = {
  LATEST: "仅采集任务启动后的数据变更，不读取历史变更记录。",
  EARLIEST: "从当前保留的最早日志位置开始，采集历史及后续变更。",
  TIMESTAMP: "从指定时间开始采集数据变更，需确保对应日志仍然可用。",
};

const serverIdTip =
  "必填，支持单个数字（5400）或数字区间（5400-5500），每个数字为 1 至 4294967295 的整数，起始值不能大于结束值。区间中使用英文短横线，不含空格。并行读取时请预留足够的 ID，避免与同一 MySQL 集群的其他任务或复制客户端重复。";
const snapshotSplitColumnTip =
  "默认自动识别合适的分片字段，也可手动指定，仅在首次全量读取时生效。";
const captureEventsTip =
  "默认采集全部变更事件，可按需筛选；过滤部分事件可能导致目标数据与来源不一致";
const ddlSyncDisabledTip =
  "该能力依赖执行引擎与连接器组合，建议验证通过后再启用。";
const ddlSyncEnabledTip =
  "开启后自动同步源端表结构变更，不支持自定义字段映射及处理规则。";
const ddlScopeTip = "可按需过滤特定变更类型";

// 扩展参数默认按原型带出这四行, 用户可移除或改值
const DEFAULT_ADVANCED_CONFIG = [
  {
    name: "snapshot.fetch.size",
    value: "2000",
    description: "每批次从源端获取的数据量大小",
  },
  {
    name: "snapshot.split.size",
    value: "8096",
    description: "快照读取时的分片大小",
  },
  {
    name: "partition.lower-bound",
    value: "",
    description: "分区下界(仅分片读取时生效)",
  },
  {
    name: "partition.upper-bound",
    value: "",
    description: "分区上界(仅分片读取时生效)",
  },
];

// 控件展示与校验都按这份默认值取数, 配置对象里仍可保持缺省
const DEFAULT_CONFIG = {
  datasourceId: null,
  database: "",
  database_scope: null,
  ...(selectSourceSchema.value && { sourceSchema: "" }),
  ...(props.cdcProfile?.pdConnection && { pd_addresses: "" }),
  tables: [],
  field_mode: "all",
  selected_fields: [],
  read_mode: "FULL_INCREMENT",
  scan_start: "LATEST",
  scan_start_time: "",
  read_limit: 50000,
  server_id: "",
  snapshot_split_column: "",
  snapshot_split_size: 8096,
  snapshot_fetch_size: 1024,
  capture_events: ["INSERT", "UPDATE", "DELETE"],
  ddl_sync_enabled: false,
  ddl_sync_scope: [],
  advancedConfig: props.cdcProfile
    ? Object.keys(props.cdcProfile.advancedTypes || {}).map((name) => ({
        name,
        value: "",
        description: "",
      }))
    : DEFAULT_ADVANCED_CONFIG,
};

// 快照参数只在首次全量+增量时成立, 回到仅增量一律按默认值收回
const SNAPSHOT_RESET = {
  snapshot_split_column: "",
  snapshot_split_size: DEFAULT_CONFIG.snapshot_split_size,
  snapshot_fetch_size: DEFAULT_CONFIG.snapshot_fetch_size,
};

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
// 校验规则按配置字段名给, 与 el-form-item 的 prop 同名
const rules = {
  datasourceId: required("请选择来源数据源"),
  database: required("请选择数据库", "blur"),
  pd_addresses: [
    {
      required: true,
      whitespace: true,
      message: "请输入 TiDB PD 地址",
      trigger: "blur",
    },
  ],
  field_mode: required("请选择字段选择方式"),
  selected_fields: required("请选择指定字段"),
  read_mode: required("请选择读取方式"),
  scan_start: required("请选择增量起点"),
  scan_start_time: required("请选择开始时间"),
  server_id: [{
    required: true,
    validator: (_rule, value, callback) => {
      try {
        normalizeMysqlServerId(value);
        callback();
      } catch (error) {
        callback(new Error(error.message));
      }
    },
    trigger: ["blur", "change"],
  }],
  capture_events: required("请至少选择一个变更事件"),
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
// 传函数而非数组引用: 详情异步回显 draftType 后要按新的类型范围重新请求下拉
const datasource = useDatasourceOptions(() => props.datasourceTypes);
const formRef = ref(null);
const advancedTableRef = ref(null);
const columns = ref([]);
const columnsLoading = ref(false);
const previewVisible = ref(false);
const previewSql = ref("");

// 换数据源/换库/换表都会重发字段请求, 用序号拦掉过期结果
let columnsRequestId = 0;

/**
 * 等字段加载结束: 校验时由「下一步」按钮的 loading 承接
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

const dataTypeLabel = computed(() =>
  getDatasourceTypeLabel(currentDatasourceType.value)
);

const dataCategoryLabel = computed(() =>
  getSourceCategoryLabel(currentDatasourceType.value)
);

const dataCategoryIcon = computed(() =>
  getDatasourceCategoryIcon(currentDatasourceType.value)
);

// 标签配色按平台数据源类型定义走, 与 Datasource 的类型标签同一口径
const dataTypeTagColor = computed(() =>
  getDatasourceTypeTagColor(currentDatasourceType.value)
);

// 已选表名, 一个任务只同步一张表
const selectedTable = computed(() => config.value.tables[0] || "");

// 读取方式与增量起点的说明随所选值变化
const readModeTip = computed(() => READ_MODE_TIPS[config.value.read_mode]);

const scanStartTip = computed(() => SCAN_START_TIPS[config.value.scan_start]);

// 表结构变更的说明随开关状态切换
const ddlSyncTip = computed(() =>
  config.value.ddl_sync_enabled ? ddlSyncEnabledTip : ddlSyncDisabledTip
);
const showIncrementalStart = computed(
  () => config.value.read_mode === "INCREMENT_ONLY"
);
const showStartTime = computed(
  () => showIncrementalStart.value && config.value.scan_start === "TIMESTAMP"
);

// 关系型 CDC 才有全量快照阶段, 数仓类来源只能走增量
const isRelationalCdc = computed(
  () => getDatasourceCategory(currentDatasourceType.value) === "relational"
);

const showCaptureGroup = computed(() => Boolean(props.cdcProfile));
const isMysqlCdc = computed(
  () => props.cdcProfile?.connectorType === "MySQL-CDC"
);

// 读取方式与增量起点按来源类型的能力矩阵收敛
const readModeOptions = computed(() =>
  isRelationalCdc.value
    ? READ_MODE_OPTIONS
    : READ_MODE_OPTIONS.filter((item) => item.value !== "FULL_INCREMENT")
);

const scanStartOptions = computed(() => {
  if (props.cdcProfile) {
    return SCAN_START_OPTIONS.filter((item) =>
      props.cdcProfile.startModes.includes(item.value.toLowerCase())
    );
  }
  return SCAN_START_OPTIONS;
});

// 读取性能只属于关系型 CDC 的全量快照阶段
const showSnapshotGroup = computed(
  () =>
    isRelationalCdc.value &&
    !props.cdcProfile?.pdConnection &&
    config.value.read_mode === "FULL_INCREMENT"
);

// 指定字段只同步勾选的列, 结构变更无从同步, 因此不展示 DDL 块
const showDdlGroup = computed(
  () => canConfigureDdlSync(config.value, props.cdcProfile, props.sinkConnectorId)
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
    (o) => o.value === config.value.database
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

// 本端最终字段结构: 指定字段模式只保留勾选的列
const activeColumns = computed(() => {
  if (config.value.field_mode !== "custom") return columns.value;
  const picked = new Set(config.value.selected_fields);
  return columns.value.filter((item) => picked.has(item.name));
});

const fieldSchema = computed(() =>
  activeColumns.value.map((item) => ({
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

// 预览列以本端字段结构为准, 字段还没取到时交给预览弹窗按返回行推断
const previewColumns = computed(() =>
  activeColumns.value.map((item) => item.name)
);

/**
 * 按已选库表拉取字段结构
 */
async function loadColumns() {
  const currentId = ++columnsRequestId;
  const { datasourceId } = config.value;
  const tableName = selectedTable.value;

  if (!datasourceId || !tableName) {
    columnsLoading.value = false;
    columns.value = [];
    emit("schemaChange", []);
    return;
  }

  columnsLoading.value = true;
  try {
    // 字段接口按库/模式实时查: 必须带 dbname 与 sid(模式名), 否则后端按连接默认库取元数据
    const res = await columnsList({
      id: datasourceId,
      tableName,
      dbname: databaseScope.value?.dbName || config.value.database || undefined,
      sid:
        config.value.sourceSchema ||
        databaseScope.value?.schemaName ||
        undefined,
    });
    if (currentId !== columnsRequestId) return;
    columns.value = mergeColumns(res.data || []);
    emit("schemaChange", fieldSchema.value);
  } catch {
    if (currentId !== columnsRequestId) return;
    columns.value = [];
    emit("schemaChange", []);
  } finally {
    if (currentId === columnsRequestId) columnsLoading.value = false;
  }
}

/**
 * 接口字段行归一为统一字段结构
 * @param {Array<Object>} rows 接口返回的字段行
 * @returns {Array<Object>} 去重后的字段
 */
function mergeColumns(rows) {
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

// 库表变化要重取字段结构, 编辑回填时也按同口径取一次;
// 库/模式上下文补齐后要按正确的 dbname/sid 再取一次;
// 按字段分别建源, 避免勾选字段等无关更新因新数组引用误触发重拉
watch(
  [
    () => config.value.datasourceId,
    () => config.value.tables,
    () =>
      `${databaseScope.value?.dbName || ""}|${
        databaseScope.value?.schemaName || ""
      }`,
    () => config.value.sourceSchema,
  ],
  loadColumns,
  { immediate: true }
);

// 字段选择方式与勾选结果只改变本端对外声明的字段结构
watch(
  () => [config.value.field_mode, config.value.selected_fields, columns.value],
  () => emit("schemaChange", fieldSchema.value)
);

// 换来源类型后原选中值可能落在该类型不支持的档位, 按能力矩阵收回
// 选中值落在该类型不支持的档位时收回, 默认值也按同一口径兜正
watch(
  [readModeOptions, scanStartOptions],
  ([modes, starts]) => {
    const patch = {};
    if (!modes.some((item) => item.value === config.value.read_mode))
      Object.assign(patch, { read_mode: "INCREMENT_ONLY" }, SNAPSHOT_RESET);
    if (!starts.some((item) => item.value === config.value.scan_start))
      patch.scan_start = starts[0].value;
    if (Object.keys(patch).length) update(patch);
  },
  { immediate: true }
);

/**
 * 换数据源: 库、表、字段结构与勾选结果都不再成立
 * @param {Number|String|null} value 数据源 ID
 */
function handleDatasourceChange(value) {
  const target = datasource.find(value);
  const connection = parseDatasourceConfig(target);
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType:
      target?.datasourceType ||
      config.value.datasourceType ||
      props.datasourceTypes[0] ||
      "",
    datasourceConfig: connection,
    database: getDatasourceDbname(target),
    // 换数据源后库/模式上下文失效, 置空由选项加载兜底回填
    database_scope: null,
    tables: [],
    selected_fields: [],
    snapshot_split_column: "",
    ...(selectSourceSchema.value && {
      sourceSchema:
        connection.schemaName ||
        connection.schema ||
        connection.sid ||
        props.cdcProfile.defaultSchema ||
        "",
    }),
    ...(props.cdcProfile?.pdConnection && {
      pd_addresses: connection["pd-addresses"] || connection.pdAddresses || "",
    }),
  });
  // 选完来源数据源立刻请求该数据源下的库/模式列表
  loadDatabaseOptions(value);
}

/**
 * 换库后清空已选表与字段, 并记录库/模式上下文供表列表按库过滤;
 * 有模式的数据源同步 sourceSchema, 供 CDC 连接参数与限定表名拼接使用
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
    sourceSchema: matched?.schemaName || "",
    tables: [],
    selected_fields: [],
    snapshot_split_column: "",
  });
}

/**
 * 换表后由 watch 按新表重取字段结构
 * @param {Array<String>} tables 已选表
 */
function handleTablesChange(tables) {
  update({ tables, selected_fields: [], snapshot_split_column: "" });
}

/**
 * 切到仅增量: 快照阶段的参数不再成立
 * @param {String} value FULL_INCREMENT | INCREMENT_ONLY
 */
function handleReadModeChange(value) {
  if (value !== "INCREMENT_ONLY") return;
  update({ ...SNAPSHOT_RESET });
}

/**
 * 切换增量起点: 切离指定时间后开始时间不再成立, 置空
 * @param {String} value LATEST | EARLIEST | TIMESTAMP
 */
function handleScanStartChange(value) {
  update(
    value === "TIMESTAMP"
      ? { scan_start: value }
      : { scan_start: value, scan_start_time: "" }
  );
}

/**
 * 打开预览弹窗: 分页取数由弹窗接管, SQL 里不能再写 limit
 */
function handlePreview() {
  if (!selectedTable.value) return;
  const fields =
    config.value.field_mode === "custom"
      ? config.value.selected_fields.join(", ")
      : "*";
  previewSql.value = `select ${fields} from ${qualifiedTable()}`;
  previewVisible.value = true;
}

/**
 * 预览 SQL 的表名: 有库名时带上库
 * @returns {String} 表名或 库.表
 */
function qualifiedTable() {
  const { sourceSchema, tables } = config.value;
  const dbName = databaseScope.value?.dbName || config.value.database;
  if (selectSourceSchema.value && sourceSchema && !tables[0]?.includes(".")) {
    const scopedTable = `${sourceSchema}.${tables[0]}`;
    return props.cdcProfile.connectorType === "SqlServer-CDC"
      ? `${dbName}.${scopedTable}`
      : scopedTable;
  }
  return dbName && !tables[0]?.includes(".")
    ? `${dbName}.${tables[0]}`
    : tables[0];
}

/**
 * 本端校验: 字段仍在加载时先等请求结束, 由下一步的 loading 承接
 * @returns {Promise<Boolean>} 是否通过
 */
async function validate() {
  await waitColumnsSettled();
  // 扩展参数行内校验: 存在空参数行时标红拦截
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
 * 本端有效提交参数: 按页面显隐裁掉不成立的参数
 * @returns {Object} 提交配置
 */
function getData() {
  const data = { ...config.value };
  if (props.cdcProfile?.withSchema && !selectSourceSchema.value) {
    const connection = parseDatasourceConfig(
      datasource.find(data.datasourceId)
    );
    data.sourceSchema =
      connection.schemaName ||
      connection.schema ||
      (connection.username || connection.user || "").toUpperCase();
  }
  if (data.field_mode !== "custom") delete data.selected_fields;
  // 增量起点只在仅增量时成立
  if (!showIncrementalStart.value) delete data.scan_start;
  if (!showStartTime.value) delete data.scan_start_time;
  if (!showSnapshotGroup.value) {
    delete data.snapshot_split_column;
    delete data.snapshot_split_size;
    delete data.snapshot_fetch_size;
  }
  // 只提交表单展示的变更选项。
  if (!isMysqlCdc.value) delete data.server_id;
  if (!showCaptureGroup.value) delete data.capture_events;
  if (!showDdlGroup.value) {
    delete data.ddl_sync_enabled;
    delete data.ddl_sync_scope;
  } else if (!data.ddl_sync_enabled) {
    delete data.ddl_sync_scope;
  }
  return data;
}

defineExpose({ validate, getData });
</script>

<style lang="scss" scoped>
/* 按钮紧贴选择框, 去掉全局 datasource-line 的默认间距 */
.datasource-line--tight {
  gap: 0;
}
</style>
