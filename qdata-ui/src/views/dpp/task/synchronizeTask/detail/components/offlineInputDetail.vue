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
  <div class="offline-input-detail">
    <div class="h2-titles row-full mb15">来源数据源配置</div>
    <QtDescriptionsInfo
      :data="{}"
      :items="sourceItems"
      :column="2"
      :border="true"
    >
      <template #categorySlot>
        <qt-dict-tag
          :value="categoryLabel"
          :type="tagColor"
          :icon="categoryIcon"
        />
      </template>
      <template #databaseTypeSlot>
        <qt-dict-tag
          :value="databaseTypeLabel"
          :type="tagColor"
          :datasource-type="datasourceType"
        />
      </template>
      <template #datasourceSlot>
        <qt-dict-tag
          :value="config.datasourceName"
          :type="tagColor"
          :datasource-type="datasourceType"
        />
      </template>
      <template #databaseSlot>
        <qt-dict-tag
          :value="config.database"
          :type="tagColor"
          :datasource-type="datasourceType"
        />
      </template>
      <template #syncScopeSlot="{ item }">
        <qt-dict-tag :type="item.tagType || 'primary'" :value="syncScopeLabel" />
      </template>
    </QtDescriptionsInfo>

    <div class="h2-titles row-full mb15 mt20">同步表清单</div>
    <OfflineTableList
      readonly
      show-detail-action
      :tables="task.sourceTables"
      :sync-scope="syncScope"
      :selected-tables="selectedTables"
      :table-overrides="tableOverrides"
      :table-filters="tableFilters"
      :show-split-field="!isWarehouse"
      @detail="openTableDetail"
    />
    <TableDetailDialog
      v-model="detailVisible"
      :row="detailRow"
      :datasource-id="config.datasourceId"
      :db-name="config.database_scope?.dbName || config.database"
      :schema-name="config.database_scope?.schemaName || ''"
    />

    <div class="h2-titles row-full mb15">数据读取配置</div>
    <QtDescriptionsInfo
      :data="{}"
      :items="readItems"
      :column="2"
      :border="true"
    />
    <div v-if="isWarehouse" class="h2-titles row-full mb15 mt20">扩展参数</div>
    <advanced-config-table
      v-if="isWarehouse"
      :model-value="advancedRows"
      readonly
    />
  </div>
</template>

<script setup name="OfflineInputDetail">
/**
 * 离线整库同步输入端只读详情: 按原型重组为来源数据源配置/同步表清单/数据读取配置三个块。
 * 同步表清单复用新增页的 offlineTableList（只读模式 + 详情操作列）, 页面数据取自已保存的业务快照;
 * 点击行内「详情」打开 TableDetailDialog, 仅在弹窗打开时按需请求字段结构与源表样例。
 * @props endpoint 输入端点业务结构 { connectorId, config, fields }
 * @props task 任务业务结构, 读取 sourceTables 快照
 */
import { computed, ref } from "vue";

import OfflineTableList from "../../components/offlineTableList.vue";
import TableDetailDialog from "../../components/tableDetailDialog.vue";
import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import { getConnector } from "../../connectors/index.js";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
} from "../../connectors/shared/datasource.js";
import {
  getWarehouseAdvancedRows,
  WAREHOUSE_TYPES,
  withUnit,
} from "../../model.js";

const props = defineProps({
  endpoint: { type: Object, required: true },
  task: { type: Object, required: true },
});

const config = computed(() => props.endpoint.config || {});
const isWarehouse = computed(() =>
  Object.hasOwn(WAREHOUSE_TYPES, props.endpoint.connectorId)
);
const advancedRows = computed(() =>
  getWarehouseAdvancedRows(props.endpoint.connectorId, "source", config.value)
);

// 端点的数据源类型: 平台数据源类型缺失时退回连接器声明的第一种
const datasourceType = computed(
  () =>
    config.value.datasourceType ||
    getConnector(props.endpoint.connectorId)?.datasourceTypes?.[0] ||
    ""
);

// 来源数据源配置: 四项均按平台数据源口径渲染成带图标的标签
const categoryLabel = computed(() =>
  getDatasourceCategoryLabel(datasourceType.value)
);
const categoryIcon = computed(() =>
  getDatasourceCategoryIcon(datasourceType.value)
);
const databaseTypeLabel = computed(() =>
  getDatasourceTypeLabel(datasourceType.value)
);
const tagColor = computed(() =>
  getDatasourceTypeTagColor(datasourceType.value)
);

// 已选表数: 指定表同步取勾选数, 全部表取快照表清单数
const selectedTableCount = computed(() => {
  if (config.value.syncScope === "selected") {
    return (config.value.selectedTables || []).length;
  }
  return (props.task.sourceTables || []).length;
});

// 同步范围: all 全部表 / selected 指定表
const syncScopeLabel = computed(() =>
  config.value.syncScope === "all" ? "全部表" : "指定表"
);

const sourceItems = computed(() => [
  { label: "来源类型", slot: "categorySlot" },
  { label: "数据库类型", slot: "databaseTypeSlot" },
  { label: "来源数据源", slot: "datasourceSlot" },
  { label: "来源数据库", slot: "databaseSlot" },
  {
    label: "同步范围",
    slot: "syncScopeSlot",
    tagType: "info",
  },
  { label: "已选表数", value: `${selectedTableCount.value}张` },
]);

// 同步表清单复用 offlineTableList 只读渲染, 相关配置取自来源端
const syncScope = computed(() => config.value.syncScope || "all");
const selectedTables = computed(() => config.value.selectedTables || []);
const tableOverrides = computed(() => config.value.tableOverrides || {});
const tableFilters = computed(() => config.value.tableFilters || {});

// 表详情弹窗: 来源库/模式优先取快照里的 database_scope, 兼容旧快照只看 config.database
const detailVisible = ref(false);
const detailRow = ref(null);

/**
 * 打开指定表的详情弹窗
 * @param {Object} row 同步表清单行（含 tableName 等快照字段）
 */
function openTableDetail(row) {
  detailRow.value = row;
  detailVisible.value = true;
}

// 读取方式: 离线整库无独立字段, 按「并发读取」开关推导
const readModeLabel = computed(() => {
  if (
    config.value.parallelRead === null ||
    config.value.parallelRead === undefined
  ) {
    return "-";
  }
  return config.value.parallelRead ? "分片并发读取" : "整表读取";
});

// 分片读取: 按表覆盖映射推导, 无手动指定即全部自动识别
const splitReadLabel = computed(() => {
  const overrides = config.value.tableOverrides;
  if (overrides === null || overrides === undefined) return "-";
  const manualCount = Object.keys(overrides).length;
  return manualCount ? `自动（${manualCount}张表手动指定）` : "自动";
});

const readItems = computed(() => [
  ...(!isWarehouse.value
    ? [{ label: "读取方式", value: readModeLabel.value }]
    : []),
  { label: "读取批次大小", value: withUnit(config.value.fetchSize, "行") },
  isWarehouse.value
    ? {
        label: "Tablet 分片大小",
        value: config.value.tabletSize ?? "连接器默认值",
      }
    : { label: "分片读取", value: splitReadLabel.value },
  ...(props.endpoint.connectorId === "doris" ||
    props.endpoint.connectorId === "starrocks"
    ? [
        {
          label: "扫描内存上限",
          value:
            config.value.scanMemLimit != null
              ? withUnit(config.value.scanMemLimit, "MB")
              : "连接器默认值",
        },
      ]
    : []),
]);
</script>
