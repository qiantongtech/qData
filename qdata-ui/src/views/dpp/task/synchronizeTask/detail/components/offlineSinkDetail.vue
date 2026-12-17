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
  <div class="offline-sink-detail">
    <div class="h2-titles row-full mb15">目标数据源配置</div>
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
          :value="config.targetDatabase"
          :type="tagColor"
          :datasource-type="datasourceType"
        />
      </template>
    </QtDescriptionsInfo>

    <div class="h2-titles row-full mb15 mt20">目标表配置</div>
    <QtDescriptionsInfo :data="{}" :items="tableItems" :column="2" :border="true">
      <!-- 目标表处理与表名规则按标签展示, 配色在条目定义里指定 -->
      <template #sinkTagSlot="{ item }">
        <qt-dict-tag :type="item.tagType || 'primary'" :value="item.value" />
      </template>
    </QtDescriptionsInfo>

    <div v-if="!isWarehouse" class="h2-titles row-full mb15 mt20">
      目标已有数据处理
    </div>
    <QtDescriptionsInfo
      v-if="!isWarehouse"
      :data="{}"
      :items="existingDataItems"
      :column="2"
      :border="true"
    />

    <div class="h2-titles row-full mb15 mt20">数据写入配置</div>
    <QtDescriptionsInfo :data="{}" :items="writeItems" :column="2" :border="true">
      <!-- 写入行为按标签展示, 配色在条目定义里指定 -->
      <template #sinkTagSlot="{ item }">
        <qt-dict-tag :type="item.tagType || 'primary'" :value="item.value" />
      </template>
    </QtDescriptionsInfo>
    <!-- <config-table
      v-if="starRocksModelRows.length"
      class="mt20"
      title="逐表建表配置"
      tip="展示任务保存的手动配置，已有目标表沿用实际结构。"
      :columns="modelColumns"
      :rows="starRocksModelRows"
    /> -->
    <div v-if="isWarehouse" class="h2-titles row-full mb15 mt20">扩展参数</div>
    <advanced-config-table
      v-if="isWarehouse"
      :model-value="advancedRows"
      readonly
    />
  </div>
</template>

<script setup name="OfflineSinkDetail">
import { computed } from "vue";

import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import { STARROCKS_TABLE_MODEL_OPTIONS } from "../../../realtimeIntegration/model.js";
import ConfigTable from "./configTable.vue";
import { getConnector } from "../../connectors/index.js";
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
} from "../../connectors/shared/datasource.js";
import {
  getWarehouseAdvancedRows,
  getWarehouseTableNames,
  WAREHOUSE_TYPES,
  OFFLINE_TABLE_NAMING_RULE_OPTIONS,
  withUnit,
} from "../../model.js";

/**
 * 离线整库同步输出端只读详情: 按原型重组为目标数据源/目标表/已有数据处理/写入配置四个块
 * @props endpoint 输出端点业务结构 { connectorId, config, fields }
 * @props task 任务业务结构
 */
const props = defineProps({
  endpoint: { type: Object, required: true },
  task: { type: Object, required: true },
});

const config = computed(() => props.endpoint.config || {});
const modelColumns = [
  { label: "来源表", prop: "sourceTable" },
  { label: "表模型", prop: "model" },
  { label: "键字段", prop: "keys" },
];
const starRocksModelRows = computed(() => {
  if (
    props.endpoint.connectorId !== "starrocks" ||
    config.value.tableStructure !== "auto"
  )
    return [];
  const overrides = config.value.sinkTableOverrides || {};
  return getWarehouseTableNames(
    props.task.source?.config || {},
    props.task.sourceTables
  ).flatMap((sourceTable) => {
    if (!Object.hasOwn(overrides, sourceTable)) return [];
    const { model, keyFields = [] } = overrides[sourceTable] || {};
    if (!model && !keyFields.length) return [];
    return [
      {
        sourceTable,
        model:
          STARROCKS_TABLE_MODEL_OPTIONS.find(({ value }) => value === model)
            ?.label || "自动识别",
        keys: keyFields.join("、"),
      },
    ];
  });
});
const isWarehouse = computed(() =>
  Object.hasOwn(WAREHOUSE_TYPES, props.endpoint.connectorId)
);
const advancedRows = computed(() =>
  getWarehouseAdvancedRows(props.endpoint.connectorId, "sink", config.value)
);

// 目标表处理展示口径: 与表单选项同值, 文案按原型缩短
const TABLE_STRUCTURE_LABELS = {
  auto: "表不存在自动建表",
  existing: "仅使用已有表",
  recreate: "删除并重建目标表",
};

// 目标表处理标签配色: 自动建表安全, 仅用已有表中性, 重建有风险
const TABLE_STRUCTURE_TAG_TYPES = {
  auto: "success",
  existing: "info",
  recreate: "warning",
};

// 已有数据处理展示口径: 写入方式对已有数据的影响
const SAVE_DATA_LABELS = {
  append: "保留目标数据",
  upsert: "保留目标数据",
  overwrite: "清空目标数据",
};

// 写入行为展示口径: 写入方式的动作描述
const WRITE_BEHAVIOR_LABELS = {
  append: "直接追加写入",
  upsert: "按目标表模型与键字段写入",
  overwrite: "清空后写入",
};

// 写入行为标签配色: 追加安全, 更新为主色, 清空有风险
const WRITE_BEHAVIOR_TAG_TYPES = {
  append: "success",
  upsert: "primary",
  overwrite: "warning",
};

// 端点的数据源类型: 平台数据源类型缺失时退回连接器声明的第一种
const datasourceType = computed(
  () =>
    config.value.datasourceType ||
    getConnector(props.endpoint.connectorId)?.datasourceTypes?.[0] ||
    ""
);

// 目标数据源配置: 四项均按平台数据源口径渲染成带图标的标签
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

const sourceItems = computed(() => [
  { label: "去向类型", slot: "categorySlot" },
  { label: "数据库类型", slot: "databaseTypeSlot" },
  { label: "目标数据源", slot: "datasourceSlot" },
  { label: "目标数据库", slot: "databaseSlot" },
]);

// 表名前缀与后缀是否成立: 与输出表单的显隐口径一致
const showPrefix = computed(() =>
  ["prefix", "both"].includes(config.value.namingRule)
);
const showSuffix = computed(() =>
  ["suffix", "both"].includes(config.value.namingRule)
);

// 目标表配置: 表处理与命名规则, 前后缀仅在规则成立时展示
const tableItems = computed(() => {
  const items = [
    {
      label: "目标表处理",
      value:
        TABLE_STRUCTURE_LABELS[config.value.tableStructure] ||
        config.value.tableStructure,
      tagType:
        TABLE_STRUCTURE_TAG_TYPES[config.value.tableStructure] || "primary",
      slot: "sinkTagSlot",
    },
    {
      label: "表名规则",
      value:
        OFFLINE_TABLE_NAMING_RULE_OPTIONS.find(
          (item) => item.value === config.value.namingRule
        )?.label || config.value.namingRule,
      tagType: "primary",
      slot: "sinkTagSlot",
    },
  ];
  if (showPrefix.value)
    items.push({ label: "表名前缀", value: config.value.prefix });
  if (showSuffix.value)
    items.push({ label: "表名后缀", value: config.value.suffix });
  return items;
});

// 目标已有数据处理: 单条展示写入方式对已有数据的处理
const existingDataItems = computed(() => [
  {
    label: "已有数据处理",
    value: SAVE_DATA_LABELS[config.value.writeMode] || config.value.writeMode,
  },
]);

// 数据写入配置: 写入行为 + 表模型入口链接 + 批次与重试参数
const writeItems = computed(() => [
  {
    label: "写入行为",
    value:
      WRITE_BEHAVIOR_LABELS[config.value.writeMode] || config.value.writeMode,
    tagType: WRITE_BEHAVIOR_TAG_TYPES[config.value.writeMode] || "primary",
    slot: "sinkTagSlot",
  },
  { label: "写入批次大小", value: withUnit(config.value.batchSize, "行") },
  { label: "写入重试次数", value: withUnit(config.value.retryTimes, "次") },
  ...(isWarehouse.value
    ? [
        {
          label: "写入缓存大小",
          value: config.value.bufferMB
            ? withUnit(config.value.bufferMB, "MB")
            : "-",
        },
      ]
    : []),
]);
</script>
