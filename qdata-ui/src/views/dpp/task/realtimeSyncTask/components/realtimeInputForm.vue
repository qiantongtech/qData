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
        value="数据库 CDC"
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
      tip="同时检查数据库连接和源端 CDC 配置。"
    >
      <datasource-select
        v-model="config.datasourceId"
        :options="datasource.options"
        :loading="datasource.loading"
        @change="handleDatasourceChange"
      />
    </qt-form-item>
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
        :popper-class="databaseTreePopperClass(databaseTree)"
        filterable
        default-expand-all
        :loading="databaseLoading"
        placeholder="请选择数据库/模式"
        class="form-item-fill"
      >
        <template v-if="config.database" #prefix>
          <qt-svg-icon icon-class="zbzc" class="prefix-icon db-sync-database-icon" />
        </template>
      </el-tree-select>
    </el-form-item>
    <div class="row-full">
      <QtGuideTipPanel type="hint" :title="cdcTip" allow-wrap />
    </div>

    <div class="h2-titles row-full">数据读取配置</div>
    <qt-form-item
      label="读取方式"
      prop="readMode"
      :rules="rules.readMode"
      :tip="readModeTip"
      class="row-full"
    >
      <el-radio-group v-bind="bind('readMode')" @change="handleReadModeChange">
        <el-radio
          v-for="item in REALTIME_READ_MODE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <template v-if="config.readMode === 'incremental'">
      <qt-form-item
        label="增量起点"
        prop="startPoint"
        :rules="rules.startPoint"
        :tip="startPointTip"
        class="row-full"
      >
        <el-radio-group v-bind="bind('startPoint')">
          <el-radio
            v-for="item in availablePoints"
            :key="item.value"
            :value="item.value"
          >
            {{ item.label }}
          </el-radio>
        </el-radio-group>
      </qt-form-item>
      <el-form-item
        v-if="config.startPoint === 'timestamp'"
        label="指定时间"
        prop="startTime"
        :rules="rules.startTime"
      >
        <el-date-picker
          v-bind="bind('startTime')"
          type="datetime"
          placeholder="请选择时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          class="form-item-fill"
        />
      </el-form-item>
    </template>
    <qt-form-item
      v-if="isMySQL"
      label="采集标识"
      prop="serverId"
      tip="MySQL Server ID，可填单个编号或连续范围。并行读取时需预留足够编号，不同任务须错开。"
    >
      <el-input v-bind="bind('serverId')" placeholder="如 5400-5407" />
    </qt-form-item>
    <qt-form-item
      label="字段选择"
      class="row-full"
      tip="每张表沿用自身字段结构，可在「表详情」查看字段和数据。"
    >
      <el-radio-group model-value="all">
        <el-radio value="all">全部字段（整表）</el-radio>
        <el-radio value="custom" disabled>指定字段</el-radio>
      </el-radio-group>
    </qt-form-item>

    <div class="h2-titles row-full">同步表配置</div>
    <qt-form-item
      label="同步范围"
      prop="syncScope"
      :rules="rules.syncScope"
      :tip="syncScopeTip"
      class="row-full"
    >
      <el-radio-group
        v-bind="bind('syncScope')"
        @change="handleSyncScopeChange"
      >
        <el-radio
          v-for="item in SYNC_SCOPE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <div class="row-full">
      <div class="flex items-center justify-between gap-2 mb10">
        <div class="flex items-center gap-2">
          <el-button
            v-if="config.syncScope === 'selected'"
            type="primary"
            plain
            @click="openTablePicker"
          >
            <i class="iconfont-mini icon-xinzeng mr5"></i>
            选择表
          </el-button>
          <span class="qt-hint">{{ tableCountText }}</span>
        </div>
        <el-input
          v-model="tableSearch"
          placeholder="搜索表名称或说明"
          clearable
          prefix-icon="Search"
          class="qt-search"
        />
      </div>
      <el-table :data="filteredTables" row-key="tableName" height="250">
        <el-table-column label="表名称" prop="tableName" class-name="db-sync-table-column" min-width="160" />
        <el-table-column label="表描述" prop="tableComment" min-width="140" />
        <el-table-column label="字段数" width="80" align="center">
          <template #default="{ row }">
            {{ row.fields?.length || "-" }}
          </template>
        </el-table-column>
        <el-table-column label="主键" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            {{ keyFieldsText(row, "primaryKey") }}
          </template>
        </el-table-column>
        <el-table-column label="唯一键" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            {{ keyFieldsText(row, "uniqueKey") }}
          </template>
        </el-table-column>
        <el-table-column
          v-if="config.readMode === 'initial'"
          label="快照分片字段"
          min-width="120"
        >
          <template #default="{ row }">
            {{ config.tableOverrides[row.tableName] || "自动识别" }}
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          :width="config.syncScope === 'selected' ? 230 : 190"
        >
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              icon="View"
              @click="openTableDetail(row)"
            >
              详情
            </el-button>
            <el-button
              v-if="config.readMode === 'initial'"
              link
              type="primary"
              icon="Setting"
              @click="openSplitConfig(row)"
            >
              配置
            </el-button>
            <el-button
              v-if="config.syncScope === 'selected'"
              link
              type="danger"
              icon="Delete"
              @click="handleRemoveTable(row.tableName)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无数据</p>
          </div>
        </template>
      </el-table>
    </div>

    <div class="h2-titles row-full">读取性能</div>
    <qt-form-item
      v-if="config.readMode === 'initial'"
      label="快照分片大小"
      prop="splitSize"
      :rules="rules.splitSize"
      tip="每个快照分片的目标行数。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('splitSize')"
          :min="1"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </qt-form-item>
    <qt-form-item
      v-if="config.readMode === 'initial'"
      label="快照读取批次"
      prop="fetchSize"
      :rules="rules.fetchSize"
      tip="每次从数据库获取的快照行数。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('fetchSize')"
          :min="1"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行 / 批</span>
      </div>
    </qt-form-item>
    <qt-form-item
      label="读取限速"
      tip="按每个读取线程限速，快照和日志读取均使用此设置。"
    >
      <div class="unit-input">
        <el-input
          v-bind="bind('readRate')"
          type="number"
          placeholder="不限速"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行 / 秒</span>
      </div>
    </qt-form-item>

    <div class="h2-titles row-full">捕获变更</div>
    <qt-form-item label="变更事件" class="row-full" :tip="captureTip">
      <el-checkbox-group v-bind="bind('captureEvents')">
        <el-checkbox
          v-for="item in DML_EVENT_OPTIONS"
          :key="item.value"
          :value="item.value"
          :disabled="isEventLocked(item.value)"
        >
          {{ item.label }}（{{ item.value }}）
        </el-checkbox>
      </el-checkbox-group>
    </qt-form-item>

    <template v-if="showDDL">
      <div class="h2-titles row-full">DDL 变更</div>
      <qt-form-item label="同步表结构变更" class="row-full" :tip="ddlTip">
        <el-radio-group v-bind="bind('syncDDL')" :disabled="ddlDisabled">
          <el-radio :value="true">启用</el-radio>
          <el-radio :value="false">禁用</el-radio>
        </el-radio-group>
      </qt-form-item>
      <qt-form-item
        v-if="config.syncDDL"
        label="同步范围"
        class="row-full"
        :tip="ddlScopeTip"
      >
        <el-checkbox-group v-bind="bind('ddlEvents')">
          <el-checkbox
            v-for="item in DDL_EVENT_OPTIONS"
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
        v-model="config.advancedConfig"
        :readonly="readonly"
      />
    </div>

    <RealtimeTablePicker
      v-model="pickerVisible"
      :tables="sourceTables"
      :selected-tables="config.selectedTables"
      @confirm="applyTablePicker"
    />

    <el-dialog
      v-model="detailVisible"
      title="表详情"
      width="800px"
      destroy-on-close
      class="dialog"
    >
      <QtGuideTipPanel type="hint" allow-wrap class="mb15">
        <template #title-append>
          <span class="mr20"
            >表名称　<b>{{ detailTable?.tableName }}</b></span
          >
          <span class="mr20"
            >表描述　<b>{{ detailTable?.tableComment || "-" }}</b></span
          >
          <span
            >字段数　<b>{{ detailTable?.fields?.length || "-" }}</b></span
          >
        </template>
      </QtGuideTipPanel>
      <el-tabs v-model="detailTab">
        <el-tab-pane label="字段结构" name="fields">
          <el-table
            v-loading="detailLoading"
            :data="detailTable?.fields || []"
            max-height="400"
          >
            <el-table-column label="字段名" prop="name" min-width="140" />
            <el-table-column label="类型" prop="type" min-width="120" />
            <el-table-column label="主键" width="70" align="center">
              <template #default="{ row }">
                {{ row.primaryKey ? "是" : "-" }}
              </template>
            </el-table-column>
            <el-table-column label="唯一键" width="80" align="center">
              <template #default="{ row }">
                {{ row.uniqueKey ? "是" : row.primaryKey ? "主键唯一" : "-" }}
              </template>
            </el-table-column>
            <el-table-column label="说明" prop="comment" min-width="160" />
            <template #empty>
              <div class="emptyBg">
                <img
                  src="@/assets/common/images/empty-state/empty-nodata.png"
                  alt=""
                />
                <p>暂无字段结构</p>
              </div>
            </template>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="数据预览" name="preview">
          <div class="emptyBg">
            <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
            <p>暂无预览数据</p>
          </div>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="splitVisible"
      title="表配置"
      width="600px"
      destroy-on-close
      class="dialog"
    >
      <QtGuideTipPanel
        :title="`来源表 ${splitTableName}`"
        type="hint"
        class="mb15"
      />
      <el-form label-width="100px" @submit.prevent>
        <qt-form-item
          label="分片字段"
          tip="默认自动识别，仅在首次全量快照时生效。"
        >
          <el-radio-group v-model="splitMode">
            <el-radio value="auto">自动识别</el-radio>
            <el-radio value="manual" :disabled="!splitKeyFields.length">
              手动指定
            </el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item
          v-if="splitMode === 'manual'"
          label="选择字段"
          tip="只列出可独立唯一标识记录的字段。"
        >
          <el-select
            v-model="splitField"
            filterable
            placeholder="请选择分片字段"
            class="form-item-fill"
          >
            <el-option
              v-for="item in splitKeyFields"
              :key="item.name"
              :label="`${item.name}（${item.primaryKey ? '主键' : '唯一键'}）`"
              :value="item.name"
            />
          </el-select>
        </qt-form-item>
      </el-form>
      <template #footer>
        <el-button @click="splitVisible = false">取消</el-button>
        <el-button type="primary" @click="applySplitConfig">确定</el-button>
      </template>
    </el-dialog>
  </el-form>
</template>

<script setup name="RealtimeInputForm">
/**
 * @file realtimeInputForm.vue
 * @description 实时整库同步输入配置：来源数据源、CDC 读取、同步表选择、捕获变更与 DDL。
 */
import { computed, ref, watch } from "vue";
import { ElMessage } from "element-plus";

import { getTablesByDataSourceId } from "@/api/dpp/task/index.js";
import { columnsList } from "@/api/da/dataSource/dataSource.js";
import { getRealtimeMcTaskScopeList } from "@/api/mc/task/task.js";

import RealtimeTablePicker from "./realtimeTablePicker.vue";
import AdvancedConfigTable from "../../components/advancedConfigTable.vue";
import DatasourceSelect from "../../components/datasourceSelect.vue";
import {
  getDatasourceDbname,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  getDatasourceCategoryIcon,
  parseDatasourceConfig,
} from "../connectors/shared/datasource.js";
import { useDatasourceOptions } from "../connectors/shared/useDatasourceOptions.js";
import { useModelForm } from "../connectors/shared/useModelForm.js";
import { databaseTreePopperClass, renderDatabaseNode } from "../connectors/shared/useDatabaseScopeOptions.js";
import {
  DEFAULT_REALTIME_SOURCE_CONFIG,
  REALTIME_READ_MODE_OPTIONS,
  INCREMENT_POINT_OPTIONS,
  DML_EVENT_OPTIONS,
  DDL_EVENT_OPTIONS,
  SYNC_SCOPE_OPTIONS,
  DDL_ALLOWED_SOURCES,
  isDDLAllowed,
} from "../model.js";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  connectorId: { type: String, default: "" },
  sinkType: { type: String, default: "" },
  sourceTables: { type: Array, default: () => [] },
  readonly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue", "update:sourceTables"]);

const { config, update, bind } = useModelForm(
  props,
  emit,
  DEFAULT_REALTIME_SOURCE_CONFIG
);

const formRef = ref(null);
// 按 draftJson 的 originType 精确筛选: config.datasourceType 是什么就传什么
const datasource = useDatasourceOptions(() =>
  config.value.datasourceType ? [config.value.datasourceType] : []
);

const currentDatasourceType = computed(
  () => config.value.datasourceType || props.connectorId
);
const dataTypeLabel = computed(() =>
  getDatasourceTypeLabel(currentDatasourceType.value)
);
const dataTypeTagColor = computed(() =>
  getDatasourceTypeTagColor(currentDatasourceType.value)
);
// 「数据库 CDC」标签与「数据库类型」标签同款图标展示, 图标取关系型分类的主题高亮版
const dataCategoryIcon = computed(() =>
  getDatasourceCategoryIcon(currentDatasourceType.value)
);
const isMySQL = computed(
  () => currentDatasourceType.value?.toLowerCase() === "mysql"
);

const CDC_TIPS = {
  MySql:
    "需开启 ROW 格式 Binlog，行镜像使用 FULL。CDC 账号需具备快照读取及复制权限。",
  Oracle:
    "使用 LogMiner 读取归档日志。请在数据连接中配置日志挖掘账号，并开启归档及补充日志。",
  PostgreSQL:
    "使用逻辑解码读取 WAL。连接需启用逻辑复制，每个任务使用独立复制槽。",
  SQL_Server: "数据库和纳入同步的表均需启用 CDC，捕获任务需要持续运行。",
  DB2: "请在数据源端配置复制服务，并为需要同步的表启用变更捕获。",
  openGauss: "需配置逻辑复制和本任务的复制槽，并保留所需日志。",
};
const cdcTip = computed(
  () =>
    CDC_TIPS[currentDatasourceType.value] ||
    "需开启 ROW 格式 Binlog，行镜像使用 FULL。CDC 账号需具备快照读取及复制权限。"
);

const SOURCE_POINTS = {
  MySql: ["latest", "earliest", "timestamp"],
  Oracle: ["latest", "timestamp"],
  PostgreSQL: ["latest", "earliest"],
  SQL_Server: ["latest", "earliest", "timestamp"],
  DB2: ["latest", "earliest"],
  openGauss: ["latest", "earliest"],
};
const availablePoints = computed(() => {
  const allowed = SOURCE_POINTS[currentDatasourceType.value] || ["latest"];
  return INCREMENT_POINT_OPTIONS.filter((p) => allowed.includes(p.value));
});

const POINT_HELP = {
  latest: "从任务启动时的日志末尾开始，只读取此后的变更。",
  earliest:
    "从连接器可访问的最早日志位置开始读取；可回溯范围取决于源端保留的日志。",
  timestamp: "从指定时间对应的可用日志位置开始；该时刻须在源端日志保留范围内。",
};
const readModeTip = computed(() =>
  config.value.readMode === "initial"
    ? "先读取已有数据，再从对应日志位置持续采集变更。"
    : "跳过历史快照，从所选日志位置开始。"
);
const startPointTip = computed(() => POINT_HELP[config.value.startPoint] || "");
const syncScopeTip = computed(() =>
  config.value.syncScope === "all"
    ? "全新启动时匹配当前库或模式下的已有表。本次运行期间新建的表不会自动加入。"
    : "仅同步勾选的表。"
);

const captureTip = computed(() => {
  if (config.value.syncDDL)
    return "结构变更同步已开启，所有行变更均随整表传递。";
  if (config.value.readMode === "initial")
    return "快照记录按新增写入，首次全量期间需保留新增。取消修改或删除，目标数据可能与来源不一致。";
  return "默认写入所有变更。取消某类事件后，该类变更不会写入目标。";
});

function isEventLocked(value) {
  if (config.value.syncDDL) return true;
  if (config.value.readMode === "initial" && value === "INSERT") return true;
  return false;
}

const showDDL = computed(() =>
  DDL_ALLOWED_SOURCES.includes(currentDatasourceType.value)
);
const ddlDisabled = computed(() => {
  if (config.value.captureEvents.length !== 3) return true;
  return !isDDLAllowed(currentDatasourceType.value, props.sinkType);
});
const ddlTip = computed(() => {
  if (config.value.captureEvents.length !== 3)
    return "已筛选行事件。恢复全部行事件后可开启结构变更同步。";
  if (!isDDLAllowed(currentDatasourceType.value, props.sinkType))
    return "当前来源和目标组合暂未开放结构变更同步。";
  if (config.value.syncDDL)
    return "所选字段变更会传至目标表，目标账号需有相应的改表权限。";
  return "默认关闭。整表同步时，可将支持的字段变更传至目标表。";
});
const ddlScopeTip = computed(() =>
  config.value.syncDDL && config.value.ddlEvents.length < 4
    ? "被排除的结构变更可能造成来源与目标字段不一致。"
    : ""
);

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
const rules = {
  datasourceId: required("请选择来源数据源"),
  database: required("请选择数据库/模式"),
  readMode: required("请选择读取方式"),
  startPoint: required("请选择增量起点"),
  startTime: required("请选择指定时间"),
  syncScope: required("请选择同步范围"),
  splitSize: required("请输入快照分片大小"),
  fetchSize: required("请输入快照读取批次"),
};

// ── 数据库/模式 ──
// 复用采集任务探查接口：GET /mc/task/getRealtimeMcTaskScopeList/{datasourceId}
// 返回拍平的 [{ dbName, schemaName }]，无模式库（如 MySQL）schemaName 为空
const databaseOptions = ref([]);
// 「库 → 模式」两级树（口径同 sourceTablePicker）：无模式的库本身是叶子，
// 有模式的库为置灰父节点、模式为叶子，供树形下拉展示
const databaseTree = ref([]);
const databaseLoading = ref(false);
let databaseRequestId = 0;
// 最近一次已发起请求的数据源 id：change 直调与 watch 联动去重
let loadedDatasourceId = null;
// 库/模式选项已就绪的数据源 id：就绪前表列表不查询，避免用过期范围多查一次
const databaseOptionsReadyFor = ref(null);
// 下拉选项加载完成的版本号：选项就绪后触发表列表按准确库/模式查询
const databaseScopeVersion = ref(0);

/**
 * 拍平行重建为叶子选项与「库 → 模式」两级树
 * @param {Array<Object>} rows 接口返回的 [{ dbName, schemaName }]
 * @returns {{leaves: Array<Object>, tree: Array<Object>}} 拍平叶子与树节点
 */
function buildScopeOptions(rows) {
  // 接口返回多少条就展示多少条: 叶子标识用「库.模式」保证唯一,
  // 不能按模式名去重, 否则不同库下的同名模式(如 dbo)只会保留第一个库
  const leaves = (rows || []).reduce((list, item) => {
    const dbName = item.dbName || "";
    const schemaName = item.schemaName || "";
    if (!dbName && !schemaName) return list;
    const value = schemaName ? `${dbName}.${schemaName}` : dbName;
    list.push({
      label: schemaName || dbName,
      displayLabel: schemaName ? `${dbName}/${schemaName}` : dbName,
      value,
      dbName,
      schemaName,
    });
    return list;
  }, []);

  // 按 dbName 保序分组：库为父节点，模式为子节点；无模式的库本身是叶子
  const tree = [];
  const dbIndex = new Map();
  leaves.forEach((leaf) => {
    if (!leaf.dbName) {
      tree.push({ ...leaf });
      return;
    }
    let node = dbIndex.get(leaf.dbName);
    if (!node) {
      node = {
        value: leaf.dbName,
        label: leaf.dbName,
        displayLabel: leaf.dbName,
        dbName: leaf.dbName,
        schemaName: "",
        children: [],
      };
      dbIndex.set(leaf.dbName, node);
      tree.push(node);
    }
    if (leaf.schemaName) node.children.push({ ...leaf });
  });
  // 有模式下挂节点的库置灰，只允许选中叶子；无模式的库保持可选
  tree.forEach((node) => {
    if (node.children?.length) node.disabled = true;
  });

  return { leaves, tree };
}

async function loadDatabaseOptions(datasourceId) {
  const currentId = ++databaseRequestId;
  loadedDatasourceId = datasourceId ?? null;
  databaseOptions.value = [];
  databaseTree.value = [];
  if (!datasourceId) {
    databaseOptionsReadyFor.value = null;
    return;
  }
  databaseLoading.value = true;
  try {
    const res = await getRealtimeMcTaskScopeList(datasourceId);
    if (currentId !== databaseRequestId) return;
    const { leaves, tree } = buildScopeOptions(res?.data || []);
    databaseOptions.value = leaves;
    databaseTree.value = tree;
    // 旧快照只存模式名时按模式名唯一匹配, 匹配不到才回落到第一项
    const legacy = leaves.filter((o) => o.label === config.value.database);
    const selected =
      leaves.find((o) => o.value === config.value.database) ||
      (legacy.length === 1 ? legacy[0] : null);
    if (leaves.length && !selected) update({ database: leaves[0].value });
  } catch {
    // 请求失败时保留下拉为空，由用户重选数据源重试；不打断表单其余逻辑
    if (currentId !== databaseRequestId) return;
    databaseOptions.value = [];
    databaseTree.value = [];
  } finally {
    if (currentId === databaseRequestId) {
      databaseLoading.value = false;
      // 选项流程结束（成功或失败）：标记当前数据源已就绪，
      // 并触发表列表按准确的库/模式范围重查（同批次只触发这一次）
      databaseOptionsReadyFor.value = datasourceId;
      databaseScopeVersion.value++;
    }
  }
}

// 由所选「数据库/模式」反查库/模式，作为来源表查询的筛选条件
function resolveDatabaseScope() {
  const value = config.value.database;
  if (!value) return {};
  const hit = databaseOptions.value.find((o) => o.value === value);
  if (!hit) return { dbName: value };
  return hit.schemaName
    ? { dbName: hit.dbName, schemaName: hit.schemaName }
    : { dbName: hit.dbName || value };
}

// ── 同步表 ──

const tableSearch = ref("");
const tablesLoading = ref(false);
let tableRequestId = 0;

const activeTables = computed(() => {
  const all = props.sourceTables || [];
  if (config.value.syncScope === "all") return all;
  return all.filter((t) => config.value.selectedTables.includes(t.tableName));
});

const filteredTables = computed(() => {
  const keyword = tableSearch.value.toLowerCase();
  // 指定表同步：只展示已勾选的表（默认为空，经「选择表」弹窗添加）；
  // 全部表：默认渲染数据源当前的所有表
  return activeTables.value.filter((t) =>
    `${t.tableName} ${t.tableComment || ""}`.toLowerCase().includes(keyword)
  );
});

const tableCountText = computed(() => {
  const total = (props.sourceTables || []).length;
  if (config.value.syncScope === "all") return `当前匹配 ${total} 张表`;
  return `已选 ${config.value.selectedTables.length} / ${total} 张表`;
});

function keyFieldsText(row, type) {
  if (!row.fields?.length) return "-";
  return (
    row.fields
      .filter((f) =>
        type === "uniqueKey" ? f.uniqueKey && !f.primaryKey : f.primaryKey
      )
      .map((f) => f.name)
      .join("、") || "-"
  );
}

// 最近一次表列表请求的「数据源|库/模式」键：同一范围内只请求一次
let lastTableScope = "";

async function loadTables(datasourceId, { force = false } = {}) {
  const currentId = ++tableRequestId;
  if (!datasourceId) {
    lastTableScope = "";
    emit("update:sourceTables", []);
    return;
  }
  // 同一数据源 + 库/模式范围内去重，避免选项就绪等联动造成重复请求
  const scopeKey = `${datasourceId}|${config.value.database || ""}`;
  if (!force && scopeKey === lastTableScope) return;
  lastTableScope = scopeKey;
  tablesLoading.value = true;
  try {
    const res = await getTablesByDataSourceId(
      { datasourceId, ...resolveDatabaseScope() },
      -1
    );
    if (currentId !== tableRequestId) return;
    const list = (res.data || []).map((item) => ({
      tableName: item.tableName,
      tableComment: item.tableComment || "",
      fields: [],
    }));
    emit("update:sourceTables", list);
  } catch {
    if (currentId !== tableRequestId) return;
    lastTableScope = "";
    emit("update:sourceTables", []);
  } finally {
    if (currentId === tableRequestId) tablesLoading.value = false;
  }
}

async function loadTableFields(tableName) {
  if (!config.value.datasourceId || !tableName) return;
  try {
    // 字段接口按库/模式实时查: 带 dbname 与 sid(模式名), 否则后端按连接默认库取元数据
    const scope = resolveDatabaseScope();
    const res = await columnsList({
      id: config.value.datasourceId,
      dbname: scope.dbName || undefined,
      sid: scope.schemaName || undefined,
      tableName,
    });
    const fields = (res.data || []).map((row) => ({
      name: row.engName || row.columnName,
      type: row.columnType || "",
      primaryKey: String(row.pkFlag) === "1",
      uniqueKey: String(row.uniqueFlag) === "1",
      comment: row.cnName || row.columnComment || "",
    }));
    const updated = (props.sourceTables || []).map((t) =>
      t.tableName === tableName ? { ...t, fields } : t
    );
    emit("update:sourceTables", updated);
  } catch {
    // 字段加载失败静默处理, 校验时统一提醒
  }
}

function handleDatasourceChange(value) {
  const target = datasource.find(value);
  const dbname = getDatasourceDbname(target);
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType: target?.datasourceType || "",
    datasourceConfig: parseDatasourceConfig(target),
    database: dbname,
    selectedTables: [],
    tableOverrides: {},
  });
  // 选完来源数据源立刻请求该数据源下的库/模式列表
  loadDatabaseOptions(value);
}

function handleReadModeChange(value) {
  if (value === "initial" && !config.value.captureEvents.includes("INSERT")) {
    update({ captureEvents: ["INSERT", ...config.value.captureEvents] });
  }
}

function handleSyncScopeChange(value) {
  if (value === "selected") {
    // 切到「指定表同步」时列表从空开始，由用户通过「选择表」弹窗挑选
    update({ selectedTables: [] });
    return;
  }
  // 「全部表」必须展示数据源当前的所有表：
  // 编辑旧任务时 sourceTables 可能是保存时的快照，这里强制按数据源实时刷新
  // 切到「全部表」时清空「指定表」的勾选, 避免残留选择被保存
  if (value === "all") update({ syncScope: value, selectedTables: [] });
  if (value === "all" && config.value.datasourceId) {
    loadTables(config.value.datasourceId, { force: true });
  }
}

// 指定表同步的增删均通过主表格「删除」按钮与「选择表」弹窗完成
function handleRemoveTable(tableName) {
  update({
    selectedTables: (config.value.selectedTables || []).filter(
      (name) => name !== tableName
    ),
  });
}

// 数据源变化后重新加载「数据库/模式」下拉选项（编辑回填等场景兜底；
// 用户手选时 handleDatasourceChange 已直调，这里按 id 去重避免重复请求）
watch(
  () => config.value.datasourceId,
  (id) => {
    if (id === loadedDatasourceId) return;
    loadDatabaseOptions(id);
  },
  { immediate: true }
);

// 数据源或库/模式变化（或选项就绪）后：换数据源/换库清空已选表与分片配置；
// 表列表只在库/模式选项就绪后按准确范围查询一次，避免选项就绪前后各查一次
watch(
  () => [
    config.value.datasourceId,
    config.value.database,
    databaseScopeVersion.value,
  ],
  ([id, db], prev) => {
    if (!id || !db) return;
    const [prevId, prevDb] = prev || [];
    if (prevId !== undefined && (prevId !== id || prevDb !== db)) {
      update({ selectedTables: [], tableOverrides: {} });
      // 范围变了，旧的去重键作废（快速 A→B→A 切换也要能重查）
      lastTableScope = "";
    }
    if (databaseOptionsReadyFor.value !== id) return;
    loadTables(id);
  },
  { immediate: true }
);

// ── 选表弹窗 ──

const pickerVisible = ref(false);

function openTablePicker() {
  if (!config.value.datasourceId) {
    ElMessage.warning("请选择来源数据源");
    return;
  }
  pickerVisible.value = true;
}

function applyTablePicker(names) {
  // 弹窗列出全部表并回显当前勾选，确定后整体替换已选集合
  const next = Array.isArray(names) ? names : [];
  const current = config.value.selectedTables || [];
  const same =
    next.length === current.length &&
    next.every((name) => current.includes(name));
  if (!same) {
    update({ selectedTables: next });
  }
}

// ── 表详情弹窗 ──

const detailVisible = ref(false);
const detailTab = ref("fields");
const detailTable = ref(null);
const detailLoading = ref(false);

async function openTableDetail(row) {
  detailTable.value = row;
  detailTab.value = "fields";
  detailVisible.value = true;
  if (!row.fields?.length) {
    detailLoading.value = true;
    await loadTableFields(row.tableName);
    detailTable.value = (props.sourceTables || []).find(
      (t) => t.tableName === row.tableName
    );
    detailLoading.value = false;
  }
}

// ── 分片配置弹窗 ──

const splitVisible = ref(false);
const splitTableName = ref("");
const splitMode = ref("auto");
const splitField = ref("");

const splitKeyFields = computed(() => {
  const table = (props.sourceTables || []).find(
    (t) => t.tableName === splitTableName.value
  );
  return (table?.fields || []).filter((f) => f.primaryKey || f.uniqueKey);
});

async function openSplitConfig(row) {
  splitTableName.value = row.tableName;
  const override = config.value.tableOverrides[row.tableName];
  splitMode.value = override ? "manual" : "auto";
  splitField.value = override || "";
  splitVisible.value = true;
  if (!row.fields?.length) {
    await loadTableFields(row.tableName);
  }
}

function applySplitConfig() {
  if (splitMode.value === "manual" && !splitField.value) {
    ElMessage.warning("请选择分片字段");
    return;
  }
  const overrides = { ...config.value.tableOverrides };
  if (splitMode.value === "manual") {
    overrides[splitTableName.value] = splitField.value;
  } else {
    delete overrides[splitTableName.value];
  }
  update({ tableOverrides: overrides });
  splitVisible.value = false;
}

async function validate() {
  if (!formRef.value) return false;
  if (!activeTables.value.length) {
    ElMessage.warning("请至少选择一张同步表");
    return false;
  }
  return formRef.value.validate().then(
    () => true,
    () => false
  );
}

function getData() {
  return { ...config.value };
}

defineExpose({ validate, getData });
</script>
