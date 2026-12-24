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
  <div class="endpoint-detail basicInfo">
    <div v-if="!groups.length" class="emptyBg">
      <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
      <p>该任务未配置该端数据源</p>
    </div>

    <template v-else>
      <section
        v-for="(group, index) in visibleGroups"
        :key="group.title"
        :class="index > 0 ? 'mt15' : ''"
      >
        <div class="h2-titles row-full mb15">{{ group.title }}</div>

        <QtDescriptionsInfo
          v-if="group.items"
          :data="{}"
          :items="displayItems(group.items)"
          :column="2"
          :border="true"
        />

        <!-- 同步表清单: 离线端沿用清单只读态, 行内「详情」按需查字段结构 -->
        <OfflineTableList
          v-if="group.table === 'source'"
          class="mt15"
          readonly
          show-detail-action
          :tables="task.sourceTables || []"
          :sync-scope="sourceConfig.syncScope || 'all'"
          :selected-tables="sourceConfig.selectedTables || []"
          :table-overrides="sourceConfig.tableOverrides || {}"
          :table-filters="sourceConfig.tableFilters || {}"
          :show-split-field="!isWarehouseSource"
          @detail="openTableDetail"
        />

        <!-- 实时端表清单与新增页同列口径: 主键/唯一键与快照分片字段 -->
        <el-table
          v-else-if="group.table === 'realtimeSource'"
          class="mt15"
          :data="realtimeTables"
          row-key="tableName"
          height="250"
        >
          <el-table-column label="表名称" prop="tableName" min-width="160" />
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
            v-if="sourceConfig.readMode === 'initial'"
            label="快照分片字段"
            min-width="120"
          >
            <template #default="{ row }">
              {{ sourceConfig.tableOverrides?.[row.tableName] || "自动识别" }}
            </template>
          </el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无数据</p>
            </div>
          </template>
        </el-table>

        <!-- 实时端表名映射: 与新增页同一套前缀后缀与匹配键口径 -->
        <el-table
          v-else-if="group.table === 'tableMapping'"
          class="mt15"
          :data="mappingRows"
          border
          height="250"
        >
          <el-table-column label="来源表" prop="sourceTable" min-width="160" />
          <el-table-column label="目标表" min-width="220">
            <template #default="{ row }">
              <span class="qt-mono">{{ row.targetTable }}</span>
            </template>
          </el-table-column>
          <el-table-column label="更新匹配键" min-width="140">
            <template #default="{ row }">
              {{ row.matchKey || "待确认" }}
            </template>
          </el-table-column>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无表名映射</p>
            </div>
          </template>
        </el-table>

        <!-- 扩展参数: 复用新增页同一个表格组件, 只读态自带显隐列与说明 -->
        <AdvancedConfigTable
          v-if="group.advanced"
          readonly
          :tip="group.tip"
          :model-value="advancedRows"
        />
      </section>

      <TableDetailDialog
        v-model="detailVisible"
        :row="detailRow"
        :datasource-id="sourceConfig.datasourceId"
        :db-name="detailScope.dbName || sourceConfig.database"
        :schema-name="detailScope.schemaName || ''"
      />
    </template>
  </div>
</template>

<script setup name="SyncTaskEndpointDetail">
import { computed, ref } from "vue";

import OfflineTableList from "../../components/offlineTableList.vue";
import TableDetailDialog from "../../components/tableDetailDialog.vue";
import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import { buildDetailGroups } from "../detailGroups.js";
import { getConnector } from "../../connectors/index.js";
import {
  WAREHOUSE_TYPES,
  getWarehouseAdvancedRows,
} from "../../model.js";

/**
 * 整库同步端点只读配置详情: 分组标题与描述项由 detail/detailGroups.js 按同步方式声明,
 * 视觉沿用 QtDescriptionsInfo 描述块, 与任务详情页其它页签同一套样式
 * @props direction source | sink
 * @props endpoint 端点业务结构 { connectorId, config, fields }
 * @props task 任务业务结构
 */
const props = defineProps({
  direction: { type: String, required: true },
  endpoint: { type: Object, default: () => ({ config: {}, fields: [] }) },
  task: { type: Object, default: () => ({}) },
});

const groups = computed(() => buildDetailGroups(props.task, props.direction));

const sourceConfig = computed(() => props.task.source?.config || {});

const isWarehouseSource = computed(() =>
  Object.hasOwn(WAREHOUSE_TYPES, props.task.source?.connectorId || "")
);

// 展示描述按这份上下文取数, 平台数据源类型缺失时退回连接器声明的第一种
const ctx = computed(() => ({
  endpoint: props.endpoint,
  config: props.endpoint.config || {},
  fields: props.endpoint.fields || [],
  datasourceType:
    props.endpoint.config?.datasourceType ||
    getConnector(props.endpoint.connectorId)?.datasourceTypes?.[0] ||
    "",
  task: props.task,
}));

// 分组显隐: DDL 变更这类只在当前来源/目标组合下成立的分组整块收起
const visibleGroups = computed(() =>
  groups.value.filter((group) => !group.show || group.show(ctx.value))
);

// 扩展参数: 数仓端按连接器默认参数补齐, 与输出表单的只读口径一致
const advancedRows = computed(() => {
  const config = props.endpoint.config || {};
  if (Object.hasOwn(WAREHOUSE_TYPES, props.endpoint.connectorId)) {
    return getWarehouseAdvancedRows(
      props.endpoint.connectorId,
      props.direction,
      config
    );
  }
  return config.advancedConfig || [];
});

// 实时端同步表: 全部表取快照清单, 指定表只取勾选行
const realtimeTables = computed(() => {
  const all = props.task.sourceTables || [];
  if (sourceConfig.value.syncScope === "all") return all;
  const selected = sourceConfig.value.selectedTables || [];
  return all.filter((table) => selected.includes(table.tableName));
});

// 实时端表名映射: 前缀后缀与匹配键口径对齐输出表单
const mappingRows = computed(() => {
  const config = props.task.sink?.config || {};
  const rule = config.namingRule;
  const usePrefix = ["prefix", "both"].includes(rule);
  const useSuffix = ["suffix", "both"].includes(rule);
  const TARGET_PATHS = {
    PostgreSQL: "public",
    SQL_Server: "dbo",
    Oracle: "ODS",
    DM8: "ODS",
  };
  const path =
    TARGET_PATHS[
      config.datasourceType ||
        getConnector(props.task.sink?.connectorId)?.datasourceTypes?.[0] ||
        ""
    ] || "";
  return realtimeTables.value.map((table) => {
    const name = `${usePrefix ? config.prefix || "" : ""}${table.tableName}${
      useSuffix ? config.suffix || "" : ""
    }`;
    const key =
      table.fields?.find((field) => field.primaryKey) ||
      table.fields?.find((field) => field.uniqueKey);
    return {
      sourceTable: table.tableName,
      targetTable: [config.targetDatabase, path, name]
        .filter(Boolean)
        .join("."),
      matchKey: key?.name || "",
    };
  });
});

const DESCRIPTION_COLUMNS = 2;

/**
 * el-descriptions 会把超出当前行剩余列数的描述项压缩到行尾:
 * 整行项(span=2)紧跟在半行项之后时会被压成半行。
 * 这里把整行项前的半行项拉满整行, 保证整行项从行首开始;
 * 分组末尾落单的半行项由 el-descriptions 自动补齐整行, 不再补空白占位格。
 * @param {Array<Object>} items 已取值的描述项
 * @returns {Array<Object>} 调整 span 后的描述项
 */
function evenRows(items) {
  let used = 0;
  let prev = null;
  items.forEach((item) => {
    const span = item.span || 1;
    if (span > 1 && used !== 0) {
      // 把上一个半行项拉满整行, 避免行尾留下空白占位格
      prev.span = DESCRIPTION_COLUMNS;
      used = 0;
    }
    prev = item;
    used = (used + Math.min(span, DESCRIPTION_COLUMNS)) % DESCRIPTION_COLUMNS;
  });
  return items;
}

/**
 * 描述项取值: 先按 show 收回当前配置下不成立的项,
 * 数组按顿号拼接, 标签项保持数组交给 QtDescriptionsInfo 渲染
 * @param {Array<Object>} items 展示描述里的描述项
 * @returns {Array<Object>} QtDescriptionsInfo 的 items
 */
function displayItems(items) {
  const list = items
    .filter((item) => !item.show || item.show(ctx.value))
    .map((item) => {
      const value = item.get ? item.get(ctx.value) : item.value;
      return {
        label: item.label,
        value:
          item.type === "tags"
            ? value
            : Array.isArray(value)
            ? value.join("、")
            : value,
        type: item.type,
        span:
          typeof item.span === "function" ? item.span(ctx.value) : item.span,
        dictOptions: resolveDictOptions(item.dictOptions),
      };
    });
  return evenRows(list);
}

/**
 * 字典项解析: 支持按上下文动态取的字典项, 如数据源类型标签
 * @param {Array|Function} dictOptions 字典项或字典项取值函数
 * @returns {Array|undefined} QtDescriptionsInfo 的 dictOptions
 */
function resolveDictOptions(dictOptions) {
  if (typeof dictOptions === "function") return dictOptions(ctx.value);
  return dictOptions;
}

/**
 * 表的主键/唯一键字段文案
 * @param {Object} row 同步表行
 * @param {String} flag primaryKey | uniqueKey
 * @returns {String} 字段名, 顿号分隔
 */
function keyFieldsText(row, flag) {
  const names = [
    ...(row.fields || [])
      .filter((field) => field[flag])
      .map((field) => field.name),
    ...(row.primaryKeys || []).filter(Boolean),
  ];
  return [...new Set(names)].join("、") || "-";
}

// 表详情弹窗: 仅在点开时按需请求字段结构与源表样例
const detailVisible = ref(false);
const detailRow = ref(null);
const detailScope = computed(
  () =>
    sourceConfig.value.database_scope || {
      dbName: sourceConfig.value.database,
      schemaName: "",
    }
);

/**
 * 打开指定表的详情弹窗
 * @param {Object} row 同步表清单行
 */
function openTableDetail(row) {
  detailRow.value = row;
  detailVisible.value = true;
}
</script>
