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
    <!-- <QtGuideTipPanel
      v-if="!readonly"
      type="primary"
      class="mb15 row-full"
      title="数据读取配置说明"
      :content="readGuide"
    /> -->

    <div class="h2-titles row-full">来源数据源配置</div>
    <el-form-item label="数据来源类型">
      <QtDictTag
        :value="dataCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="数据来源库">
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
    <qt-form-item
      label="数据读取"
      prop="read_mode"
      :rules="rules.read_mode"
      :tip="readModeTip"
    >
      <el-radio-group v-bind="bind('read_mode')" @change="handleReadModeChange">
        <el-radio value="table">选择数据表</el-radio>
        <el-radio value="sql">自定义 SQL</el-radio>
      </el-radio-group>
    </qt-form-item>

    <div class="h2-titles row-full">数据对象配置</div>
    <template v-if="config.read_mode === 'table'">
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
    </template>
    <div v-else class="row-full sql-query-section">
      <el-form-item
        label="SQL 查询语句"
        prop="query_sql"
        :rules="rules.query_sql"
      >
        <div class="editor-section mb10">
          <div class="editor-toolbar">
            <el-button
              type="primary"
              link
              :disabled="readonly"
              @click="sqlEditorRef?.format()"
            >
              <img
                src="@/assets/common/icons/sql/format.svg"
                alt=""
                class="btn-icon"
              />格式化
            </el-button>
            <param-insert-menu
              :disabled="readonly"
              @insert="(expression) => sqlEditorRef?.insertText(expression)"
            />
          </div>
          <div class="editor-content">
            <SqlEditor
              ref="sqlEditorRef"
              :key="String(readonly)"
              :value="config.query_sql"
              :read-only="readonly"
              theme="default"
              placeholder="请输入 SELECT 查询语句"
              class="sql-editor-container"
              @changeTextarea="handleSqlChange"
            />
            <el-button
              class="copy-btn"
              link
              aria-label="复制 SQL"
              @click="handleCopySql"
            >
              <img
                src="@/assets/common/icons/sql/copy.svg"
                alt=""
                class="copy-icon"
              />
            </el-button>
          </div>
        </div>
        <!-- 解析字段与预览共用同一份参数推算结果 -->
        <div class="editor-section sql-preview-section mb10">
          <sql-param-preview ref="sqlPreviewRef" :sql="config.query_sql || ''" />
        </div>
      </el-form-item>
      <ToolbarWithTip class="sql-parse-toolbar">
        <el-button
          type="primary"
          :loading="columnsLoading"
          :disabled="
            readonly || !config.datasourceId || !config.query_sql?.trim()
          "
          @click="loadColumns"
          >解析 SQL</el-button>
      </ToolbarWithTip>
    </div>

    <div
      v-if="config.read_mode === 'sql'"
      class="row-full sql-result-section"
      v-loading="columnsLoading"
    >
      <div class="h2-titles mb15">
        SQL 解析结果
        <span class="form-item-description">{{
          columnsLoading
            ? "正在解析"
            : columns.length
            ? `解析成功，共 ${columns.length} 个字段`
            : "请填写 SQL 并解析字段"
        }}</span>
      </div>
      <el-table :data="columns" height="250">
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无解析结果</p>
          </div>
        </template>
        <el-table-column
          label="序号"
          width="90"
          align="center"
          sortable
          :sort-method="(a, b) => columns.indexOf(a) - columns.indexOf(b)"
        >
          <template #default="{ row }">{{ columns.indexOf(row) + 1 }}</template>
        </el-table-column>
        <el-table-column
          prop="name"
          label="字段名称"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column label="字段注释" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">{{ row.comment || "-" }}</template>
        </el-table-column>
        <el-table-column
          prop="type"
          label="字段类型"
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column label="是否主键" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.primaryKey" type="danger">主键</el-tag>
            <el-tag v-else type="info" effect="plain">否</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="h2-titles row-full">数据读取配置</div>
    <qt-form-item
      label="读取批次大小"
      prop="fetch_size"
      :rules="rules.fetch_size"
      :tip="fetchSizeTip"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('fetch_size')"
          :min="0"
          controls-position="right"
          placeholder="请输入读取批次大小"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </qt-form-item>
    <template v-if="config.read_mode === 'table'">
      <qt-form-item
        label="分片方式"
        prop="split_mode"
        :rules="rules.split_mode"
        :tip="splitModeTip"
      >
        <el-radio-group v-bind="bind('split_mode')">
          <el-radio value="auto">自动分片</el-radio>
          <el-radio value="manual">手动分片</el-radio>
        </el-radio-group>
      </qt-form-item>
      <template v-if="config.split_mode === 'manual'">
        <qt-form-item label="分片字段" :tip="splitFieldTip">
          <el-select
            v-bind="bind('split_field')"
            filterable
            clearable
            placeholder="请选择分片字段"
          >
            <el-option
              v-for="item in fieldOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </qt-form-item>
        <qt-form-item label="分片大小" :tip="splitSizeTip">
          <div class="unit-input">
            <el-input-number
              v-bind="bind('split_size')"
              :min="1"
              controls-position="right"
              placeholder="请输入分片大小，默认8096"
              class="unit-input__control"
            />
            <span class="unit-input__unit">行</span>
          </div>
        </qt-form-item>
      </template>
    </template>
    <template v-else>
      <qt-form-item
        label="分区配置"
        prop="partition_mode"
        :rules="rules.partition_mode"
        :tip="partitionModeTip"
      >
        <el-radio-group v-bind="bind('partition_mode')">
          <el-radio value="on">开启分区</el-radio>
          <el-radio value="off">关闭分区</el-radio>
        </el-radio-group>
      </qt-form-item>
      <template v-if="config.partition_mode === 'on'">
        <qt-form-item label="分区字段" :tip="partitionFieldTip">
          <el-select
            v-bind="bind('partition_field')"
            filterable
            clearable
            placeholder="请选择分区字段"
          >
            <el-option
              v-for="item in fieldOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </qt-form-item>
        <qt-form-item
          label="分区数量"
          prop="partition_num"
          :rules="rules.partition_num"
          :tip="partitionNumTip"
        >
          <div class="unit-input">
            <el-input-number
              v-bind="bind('partition_num')"
              :min="1"
              controls-position="right"
              placeholder="请输入分区数量，默认10"
              class="unit-input__control"
            />
          </div>
        </qt-form-item>
      </template>
    </template>
    <div class="row-full">
      <qt-form-item label="数据过滤">
        <el-input
          v-bind="bind('where_condition')"
          type="textarea"
          :rows="3"
          maxlength="1000个字符"
          show-word-limit
          :placeholder="wherePlaceholder"
        />
        <template #tip>
          <div class="filter-tip-row">
            <span class="form-item-description">
              仅输入筛选条件，无需填写 WHERE 或末尾分号；可引用内置参数，如
              ${system.biz.date}、$[yyyy-MM-dd-1]。
            </span>
            <div class="filter-tip-actions">
              <el-button
                v-if="!readonly"
                type="primary"
                link
                icon="EditPen"
                :disabled="config.read_mode === 'sql' || !selectedTable"
                :title="config.read_mode === 'sql' || !selectedTable ? '请先选择来源表' : ''"
                @click="filterDialogVisible = true"
              >
                条件编辑器
              </el-button>
              <el-button
                type="primary"
                link
                icon="Operation"
                @click="paramPresetsVisible = true"
              >
                参数设置
              </el-button>
            </div>
          </div>
        </template>
      </qt-form-item>
    </div>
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
  <el-dialog
    v-model="paramPresetsVisible"
    title="参数设置"
    width="900px"
    destroy-on-close
  >
    <param-presets />
    <template #footer>
      <el-button @click="paramPresetsVisible = false">取消</el-button>
    </template>
  </el-dialog>
  <!-- 条件编辑器: 与整库同步同一编辑器, 确定后写回 where_condition -->
  <filter-condition-dialog
    v-model:visible="filterDialogVisible"
    :model-value="config.where_condition || ''"
    :table-name="selectedTable"
    :fields="columns"
    :connector-id="filterConnectorId"
    @confirm="(value) => update({ where_condition: value })"
  />
</template>

<script setup>
/**
 * @file jdbcSourceForm.vue
 * @description JDBC 输入端表单，提供校验和有效配置读取。
 * @author lhy
 * @created 2026-11-04
 */
import { writeClipboardText } from "@/directive/common/copyText.js";
import SqlEditor from "@/components/QtSqlEditor/index.vue";
import ToolbarWithTip from "@/components/QtToolbarWithTip/index.vue";
import { computed, ref, watch } from "vue";
import { ElMessage } from "element-plus";

import { columnsList, sqlParse } from "@/api/da/dataSource/dataSource.js";

import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import { sourceAdvanced } from "./jdbcOptions.js";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import ParamPresets from "./paramPresets.vue";
import FilterConditionDialog from "../../../components/sqlCondition/FilterConditionDialog.vue";
import ParamInsertMenu from "../../../components/sqlCondition/ParamInsertMenu.vue";
import SqlParamPreview from "../../../components/sqlCondition/SqlParamPreview.vue";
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
  upstreamFields: { type: Array, default: () => [] },
  savedFields: { type: Array, default: () => [] },
});

const emit = defineEmits(["update:modelValue", "schemaChange"]);
const isJdbc = computed(
  () => !props.datasourceTypes.some((type) => type.toLowerCase() === "doris")
);

/*
const readGuide = [
  "请根据实际业务场景选择合适的数据读取方式，合理设置数据读取范围、并行策略及相关参数，确保数据同步的准确性与执行效率。",
  ...[
    [
      "选择数据表",
      "直接选择需要同步的数据表及字段，系统支持自动分片读取，可根据实际数据量调整分片字段和分片大小，提高大数据量场景下的读取效率。",
    ],
    [
      "自定义 SQL",
      "支持通过 SQL 语句灵活定义数据读取逻辑，适用于多表关联、复杂查询等场景。编写完成后需解析查询字段，并可根据实际需求配置并行分区。",
    ],
    [
      "增量同步",
      "支持通过时间字段或设置增量读取条件，结合动态参数控制每次同步的数据范围，实现按指定时间区间或上次同步位点读取数据，避免重复读取历史数据。",
    ],
    [
      "读取优化",
      "系统提供默认读取参数，通常无需额外调整。当数据量较大或读取性能不满足要求时，可适当调整读取批次大小、分片大小及分区数量，优化数据读取效率。",
    ],
    [
      "数据过滤",
      "支持通过 WHERE 条件或 SQL 语句筛选需要同步的数据，并可引用任务配置中的动态参数，实现按日期、时间或其他业务条件灵活控制数据读取范围。",
    ],
  ].map(
    ([title, text], index) =>
      `<b><span class="blue-text">${index + 1}. </span>${title}：</b>${text}`
  ),
].join("<br/>");
*/
const wherePlaceholder = "示例：dt >= '$[yyyy-MM-dd-1]' AND order_status = 1";
const fetchSizeTip =
  "每次抓取的数据行数。JDBC 的 0 表示沿用驱动默认行为，增大可能提高吞吐并增加内存占用。";
const TABLE_READ_TIP =
  "直接选择数据库中的表进行读取，支持配置过滤条件，并可自动分片实现并行读取。";
const SQL_READ_TIP =
  "按自定义 SQL 的查询结果读取数据，可配置分区字段实现并行读取。";
const splitModeTip =
  "系统根据数据量自动拆分读取任务，提高同步效率。分片字段和分片大小均有默认值，也可手动调整。";
const splitFieldTip =
  "系统默认识别主键或唯一索引作为分片字段，也可手动指定，若没有可用字段，将使用单路读取。";
const splitSizeTip =
  "每个分片预计读取的表行数，数值越小，生成的分片数越多，建议保持默认值。";
const partitionModeTip =
  "系统根据数据量自动拆分读取任务，提高同步效率。分区字段和分区数量均有默认值，也可手动调整。";
const partitionFieldTip =
  "选择用于并行分区的字段，建议优先选择数值型、时间型且数据分布较为均匀的字段";
const partitionNumTip =
  "设置并行读取的分区个数，分区数越大并行度越高，建议根据数据量和资源情况合理设置";
// 控件展示与校验都按这份默认值取数, 配置对象里仍可保持缺省
const DEFAULT_CONFIG = {
  datasourceId: null,
  read_mode: "table",
  database: "",
  tables: [],
  query_sql: "",
  fetch_size: 2000,
  split_mode: "auto",
  split_field: "",
  split_size: 8096,
  partition_mode: "off",
  partition_field: "",
  partition_num: 10,
  partition_lower_bound: "",
  partition_upper_bound: "",
  enable_concurrent_read: "",
  object_mode: "single",
  table_pattern: "",
  table_list: "",
  where_condition: "",
  advancedConfig: [],
};

// 自定义 SQL 为空时预填的示例语句, 用户可直接在其上改写
const DEFAULT_QUERY_SQL = `-- 示例：同步前一天新增的启用用户，请按实际表名和字段修改
SELECT
  id,
  username,
  email,
  status,
  created_at AS createdAt
FROM users
WHERE status = 1
  AND created_at >= '$[yyyy-MM-dd-1] 00:00:00'
  AND created_at < '$[yyyy-MM-dd] 00:00:00'`;

const JDBC_ADVANCED_PRESETS = [
  {
    name: "use_select_count",
    value: "true",
    description: "是否使用 COUNT 查询获取总行数（布尔值）",
  },
  {
    name: "enable_concurrent_read",
    value: "true",
    description: "是否启用并发读取（布尔值）",
  },
  {
    name: "partition_num",
    value: "",
    description: "读取分区数（整数），与表单分区数量重复时需保持一致",
  },
  {
    name: "partition_column",
    value: "",
    description: "读取分片或分区字段，与表单重复时需保持一致",
  },
  { name: "split.size", value: "", description: "分片大小（整数）" },
];

const LEGACY_ADVANCED_PRESETS = [
  {
    name: "snapshot.fetch_size",
    value: "2000",
    description: "每次从源端获取的数据量大小",
  },
  {
    name: "snapshot.split_size",
    value: "8096",
    description: "快照读取时的分片大小",
  },
  {
    name: "partition.lowerbound",
    value: "",
    description: "分区下界(仅分片读取时生效)",
  },
  {
    name: "partition.upperbound",
    value: "",
    description: "分区上界(仅分片读取时生效)",
  },
];

const advancedConfigPresets = computed(() =>
  props.datasourceTypes.some((type) =>
    ["MySql", "Oracle", "Oracle11"].includes(type)
  )
    ? JDBC_ADVANCED_PRESETS
    : LEGACY_ADVANCED_PRESETS
);

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
// 校验规则按配置字段名给, 与 el-form-item 的 prop 同名
const rules = {
  datasourceId: required("请选择来源数据源"),
  read_mode: required("请选择数据读取方式"),
  database: required("请选择数据库/模式"),
  query_sql: required("请输入查询 SQL", "blur"),
  fetch_size: required("请输入读取批次大小"),
  split_mode: required("请选择分片方式"),
  partition_mode: required("请选择分区配置"),
  partition_num: required("请输入分区数量"),
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);
// 进入自定义 SQL 模式时 SQL 为空则预填示例; 仅在切换读取方式时补一次, 避免用户清空后又被回填
watch(
  () => config.value.read_mode,
  (readMode) => {
    if (props.readonly || readMode !== "sql") return;
    if (String(config.value.query_sql || "").trim()) return;
    update({ query_sql: DEFAULT_QUERY_SQL });
  },
  { immediate: true }
);

// 传函数而不是数组引用: 详情异步回填类型后要按新类型重新请求连接列表
const datasource = useDatasourceOptions(() => props.datasourceTypes);

const formRef = ref(null);
const advancedTableRef = ref(null);
const sqlEditorRef = ref(null);
const sqlPreviewRef = ref(null);
const paramPresetsVisible = ref(false);
const filterDialogVisible = ref(false);
const columns = ref([]);
const columnsLoading = ref(false);

// 切数据源/切库/切表都会重发字段请求, 用序号拦掉过期结果
let columnsRequestId = 0;

// 新增时未选连接, 按表单声明的平台数据源类型兜底展示
const currentDatasourceType = computed(
  () => config.value.datasourceType || props.datasourceTypes[0]
);

// 条件编辑器按连接器决定日期字面量写法: Oracle / Oracle11 统一为 oracle, 其余取小写类型
const filterConnectorId = computed(() => {
  const type = String(currentDatasourceType.value || "").toLowerCase();
  return type.startsWith("oracle") ? "oracle" : type;
});

const jdbcAdvancedRows = useJdbcAdvancedRows({
  config,
  update,
  options: sourceAdvanced,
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

const readModeTip = computed(() =>
  config.value.read_mode === "sql" ? SQL_READ_TIP : TABLE_READ_TIP
);

// 已选表名, 表读取模式下才有
const selectedTable = computed(() => config.value.tables[0] || "");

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

const fieldOptions = computed(() =>
  columns.value.map((item) => ({ label: item.name, value: item.name }))
);

const fieldSchema = computed(() =>
  columns.value.map((item) => ({
    id: item.name,
    name: item.name,
    type: item.type,
    length: item.length,
    scale: item.scale,
    nullable: item.nullable,
    primaryKey: item.primaryKey,
  }))
);

/**
 * 按读取方式取本端字段结构: 表读取取表字段, SQL 读取解析 SQL
 */
function handleSqlChange(value) {
  if (!props.readonly && value !== config.value.query_sql)
    update({ query_sql: value });
}

async function handleCopySql(event) {
  if (!config.value.query_sql?.trim()) {
    ElMessage.warning("内容为空");
    return;
  }
  try {
    await writeClipboardText(config.value.query_sql, event.currentTarget.parentElement);
    ElMessage.success("复制成功");
  } catch {
    ElMessage.error("复制失败");
  }
}

// 进行中的字段请求: 校验时先等它结束, 不打断用户操作
let columnsPromise = null;

/**
 * 拉取本端字段结构
 * @param {Object} options
 * @param {boolean} options.silent 静默模式, 失败时不弹 ElMessage (watcher 自动触发时用)
 */
async function fetchColumns({ silent = false } = {}) {
  const currentId = ++columnsRequestId;
  const {
    datasourceId,
    read_mode: readMode,
    query_sql: querySql,
  } = config.value;
  const tableName = selectedTable.value;

  if (!datasourceId || (readMode === "sql" ? !querySql : !tableName)) {
    columns.value = [];
    emit("schemaChange", []);
    return;
  }

  columnsLoading.value = true;
  try {
    // 仅字段解析使用预览值，保存任务时仍保留 query_sql 中的调度表达式。
    const preview = sqlPreviewRef.value?.resolved;
    if (readMode === "sql" && (!preview?.text.trim() || preview.unresolved.length)) {
      columns.value = [];
      emit("schemaChange", []);
      if (!silent) {
        ElMessage.warning(
          preview?.unresolved.length
            ? `未识别参数：${preview.unresolved.join("、")}，请修改后重新解析`
            : "请填写有效的 SQL 查询语句"
        );
      }
      return;
    }
    const res =
      readMode === "sql"
        ? await sqlParse({ sourceId: datasourceId, sql: preview.text.replace(/;\s*$/, "") })
        : await loadTableColumns(datasourceId, tableName);
    if (currentId !== columnsRequestId) return;
    columns.value = mergeColumns(res.data || []);
    emit("schemaChange", fieldSchema.value);
  } catch {
    if (currentId !== columnsRequestId) return;
    columns.value = [];
    emit("schemaChange", []);
    if (!silent) {
      // 全局拦截器在 code===500 时已弹过一次后端 msg, 先关掉再弹统一文案
      ElMessage.closeAll();
      ElMessage.error(
        readMode === "sql"
          ? "SQL解析失败，请确认SQL语法正确或表真实存在"
          : "表字段获取失败，请确认表存在且有读取权限"
      );
    }
  } finally {
    if (currentId === columnsRequestId) columnsLoading.value = false;
  }
}

/**
 * 触发字段拉取并登记进行中的请求
 * @param {Object} [options] 同 fetchColumns
 */
async function loadColumns(options) {
  const task = fetchColumns(options);
  columnsPromise = task;
  try {
    await task;
  } finally {
    if (columnsPromise === task) columnsPromise = null;
  }
}

/**
 * 表读取模式实时取表字段: 字段接口须带库名与模式名,
 * 否则后端按数据源默认库取元数据, 跨库/跨模式选表会取不到或取错字段
 * @param {Number|String} datasourceId 数据源 ID
 * @param {String} tableName 表名
 * @returns {Promise<Object>} columnsList 响应
 */
function loadTableColumns(datasourceId, tableName) {
  const scope = databaseScope.value;
  return columnsList({
    id: datasourceId,
    tableName,
    dbname: scope?.dbName || config.value.database || undefined,
    sid: scope?.schemaName || undefined,
  });
}

/**
 * 接口字段行归一为统一字段结构
 * @param {Array<Object>} rows 接口返回的字段行
 * @returns {Array<Object>} 去重后的字段
 */
function mergeColumns(rows) {
  const seen = new Set();
  return rows.reduce((list, row) => {
    // columnsList 返回 engName/cnName, sqlParse 等接口返回 columnName/columnComment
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

watch(
  () => config.value.query_sql,
  () => {
    if (config.value.read_mode !== "sql") return;
    ++columnsRequestId;
    columnsLoading.value = false;
    columns.value = [];
    emit("schemaChange", []);
  }
);

// 换数据源/换读取方式/换表时的字段刷新策略:
// - SQL 模式: 只清空 columns, 不自动解析 (解析 SQL 是昂贵的数据库操作, 必须用户显式点按钮)
// - 表模式: 静默拉字段, 失败不弹错 (watcher 自动触发时用户还在配置, 校验时再统一提醒)
// 库/模式上下文只在表模式下影响字段请求: 编辑回填时 database_scope 晚于首次请求才补齐,
// 补齐后要按正确的 dbname/sid 重取一次; SQL 模式不因它重新解析
// 多源 immediate watch 首次回调的 previous 是 [] 而非 undefined, 不能用它判首跑, 改用显式标记
let sqlFieldsHydrated = false;
watch(
  [
    () => config.value.datasourceId,
    () => config.value.read_mode,
    () => config.value.tables,
    () =>
      config.value.read_mode === "table"
        ? `${databaseScope.value?.dbName || ""}|${
            databaseScope.value?.schemaName || ""
          }`
        : "",
  ],
  () => {
    const firstRun = !sqlFieldsHydrated;
    sqlFieldsHydrated = true;
    if (config.value.read_mode === "sql") {
      // 初次挂载使用业务快照中的解析结果；用户修改 SQL 后仍须重新解析。
      if (firstRun && props.savedFields.length) {
        columns.value = props.savedFields.map((field) => ({ ...field }));
        return;
      }
      // SQL 模式一律只清空, 等用户点「解析 SQL」按钮
      ++columnsRequestId;
      columnsLoading.value = false;
      columns.value = [];
      emit("schemaChange", []);
      return;
    }
    // 表模式静默拉取
    loadColumns({ silent: true });
  },
  { immediate: true }
);

/**
 * 换数据源: 库、表、SQL 与字段结构都不再成立
 * @param {Number|String|null} value 数据源 ID
 */
function handleDatasourceChange(value) {
  const target = datasource.find(value);
  const dbname = getDatasourceDbname(target);
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType: target?.datasourceType || "",
    datasourceConfig: parseDatasourceConfig(target),
    database: dbname,
    // 换数据源后库/模式上下文失效, 置空由选项加载兜底回填
    database_scope: null,
    tables: [],
    query_sql: "",
    // 换数据源后字段结构全变, 旧分片/分区字段不再成立, 一并复位
    split_field: DEFAULT_CONFIG.split_field,
    partition_field: DEFAULT_CONFIG.partition_field,
    partition_lower_bound: DEFAULT_CONFIG.partition_lower_bound,
    partition_upper_bound: DEFAULT_CONFIG.partition_upper_bound,
  });
  // 选完来源数据源立刻请求该数据源下的库/模式列表
  loadDatabaseOptions(value);
}

/**
 * 换读取方式: 清掉另一种方式的对象与分片/分区配置并复位默认值, 字段结构随读取方式重取
 * @param {String} value table 或 sql
 */
function handleReadModeChange(value) {
  update(
    value === "sql"
      ? {
          tables: [],
          split_mode: DEFAULT_CONFIG.split_mode,
          split_field: DEFAULT_CONFIG.split_field,
          split_size: DEFAULT_CONFIG.split_size,
        }
      : {
          query_sql: "",
          partition_mode: DEFAULT_CONFIG.partition_mode,
          partition_field: DEFAULT_CONFIG.partition_field,
          partition_num: DEFAULT_CONFIG.partition_num,
          partition_lower_bound: DEFAULT_CONFIG.partition_lower_bound,
          partition_upper_bound: DEFAULT_CONFIG.partition_upper_bound,
        }
  );
}

/**
 * 换库后清空已选表, 并记录库/模式上下文供表列表按库过滤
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
    tables: [],
  });
}

/**
 * 换表后由 watch 按新表重取字段结构; 换表后字段结构变化, 旧分片字段不再成立, 随表清空
 * @param {Array<String>} tables 已选表
 */
function handleTablesChange(tables) {
  const nextTable = tables[0] || "";
  update(
    nextTable !== selectedTable.value
      ? { tables, split_field: DEFAULT_CONFIG.split_field }
      : { tables }
  );
}

/**
 * 本端校验: 字段仍在加载时先等请求结束, 由下一步的 loading 承接
 * @returns {Promise<Boolean>} 是否通过
 */
async function validate() {
  while (columnsPromise) await columnsPromise;
  if (config.value.read_mode === "sql" && !columns.value.length) {
    ElMessage.warning("请先解析 SQL 查询字段");
    return false;
  }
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
 * 本端有效提交参数: 按读取方式与分片/分区开关裁掉不成立的参数
 * @returns {Object} 提交配置
 */
function getData() {
  const data = { ...config.value };
  if (isJdbc.value) {
    data.object_mode = "single";
    delete data.table_pattern;
    delete data.table_list;
  }
  if (isJdbc.value && data.enable_concurrent_read === false) {
    data.split_mode = "auto";
    data.partition_mode = "off";
  }
  if (data.read_mode === "sql") {
    delete data.tables;
    delete data.split_mode;
    delete data.split_field;
    delete data.split_size;
    if (data.partition_mode === "off") {
      delete data.partition_field;
      delete data.partition_num;
      delete data.partition_lower_bound;
      delete data.partition_upper_bound;
    }
    return data;
  }

  delete data.query_sql;
  delete data.partition_mode;
  delete data.partition_field;
  delete data.partition_num;
  delete data.partition_lower_bound;
  delete data.partition_upper_bound;
  if (data.split_mode === "auto") {
    delete data.split_field;
    delete data.split_size;
  }
  return data;
}

defineExpose({ validate, getData });
</script>

<style scoped lang="scss">
/* 数据过滤提示行: 说明文字居左、「参数设置」入口居右 */
.filter-tip-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--qt-space-2);
  width: 100%;
}

.filter-tip-actions {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  gap: var(--qt-space-4);

  .el-button + .el-button {
    margin-left: 0;
  }
}

// 自定义 SQL 的预计执行 SQL 区: 外框沿用编辑区样式, 高度随内容
.sql-preview-section {
  height: auto;

  :deep(.preview-bar) {
    border-top: none;
  }
}
</style>

