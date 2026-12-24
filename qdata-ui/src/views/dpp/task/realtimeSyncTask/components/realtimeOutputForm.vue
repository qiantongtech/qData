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
    <div class="h2-titles row-full">目标数据源配置</div>
    <el-form-item label="数据目标类型">
      <QtDictTag
        :value="targetCategoryLabel"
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
        :options="datasource.options"
        :loading="datasource.loading"
        placeholder="请选择目标数据源"
        @change="handleDatasourceChange"
      />
    </qt-form-item>
    <el-form-item
      label="目标数据库"
      prop="targetDatabase"
      :rules="rules.targetDatabase"
    >
      <el-select
        v-bind="bind('targetDatabase')"
        filterable
        allow-create
        default-first-option
        placeholder="请选择目标数据库"
        popper-class="db-sync-database-options"
        class="form-item-fill"
      >
        <template v-if="config.targetDatabase" #prefix>
          <qt-svg-icon icon-class="zbzc" class="prefix-icon db-sync-database-icon" />
        </template>
        <el-option
          v-for="item in databaseOptions"
          :key="item"
          :label="item"
          :value="item"
        />
      </el-select>
    </el-form-item>

    <div class="h2-titles row-full">目标表命名</div>
    <qt-form-item label="表名规则" prop="namingRule" :rules="rules.namingRule">
      <el-radio-group v-bind="bind('namingRule')">
        <el-radio
          v-for="item in TABLE_NAMING_RULE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <el-form-item
      v-if="showPrefix"
      label="表名前缀"
      prop="prefix"
      :rules="rules.prefix"
    >
      <el-input v-bind="bind('prefix')" maxlength="32" placeholder="如 ods_" />
    </el-form-item>
    <el-form-item
      v-if="showSuffix"
      label="表名后缀"
      prop="suffix"
      :rules="rules.suffix"
    >
      <el-input v-bind="bind('suffix')" maxlength="32" placeholder="如 _rt" />
    </el-form-item>
    <div class="row-full">
      <div class="qt-hint mb10">表名映射 · {{ activeTables.length }} 张</div>
      <el-table :data="mappingRows" border height="250">
        <el-table-column label="来源表" prop="sourceTable" class-name="db-sync-table-column" min-width="160" />
        <el-table-column label="目标表" class-name="db-sync-table-column" min-width="220">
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
    </div>

    <div class="h2-titles row-full">目标写入配置</div>
    <qt-form-item
      label="目标表配置"
      prop="tableMode"
      :rules="rules.tableMode"
      :tip="tableModeTip"
      class="row-full"
    >
      <el-radio-group v-bind="bind('tableMode')">
        <el-radio
          v-for="item in TARGET_TABLE_MODE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <el-form-item label="写入前处理">
      <span class="text-muted">保留已有数据</span>
    </el-form-item>
    <qt-form-item label="写入方式" class="row-full">
      <el-radio-group v-bind="bind('writeMode')">
        <el-radio
          v-for="item in REALTIME_WRITE_MODE_OPTIONS"
          :key="item.value"
          :value="item.value"
          :disabled="item.disabled"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <div class="row-full">
      <QtGuideTipPanel type="hint" :title="writeStrategy" allow-wrap />
    </div>

    <div class="h2-titles row-full">写入性能</div>
    <qt-form-item
      label="写入批次大小"
      prop="batchSize"
      :rules="rules.batchSize"
      tip="达到阈值时触发批量写入。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('batchSize')"
          :min="1"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </qt-form-item>
    <qt-form-item
      v-if="!isWarehouse"
      label="批次刷新间隔"
      prop="flushInterval"
      :rules="rules.flushInterval"
      tip="0 表示关闭。超过间隔后，下一条记录到达时触发刷新。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('flushInterval')"
          :min="0"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">毫秒</span>
      </div>
    </qt-form-item>
    <qt-form-item
      v-if="!isStarRocks"
      label="批次失败重试"
      prop="retryTimes"
      :rules="rules.retryTimes"
      tip="单次写入批次失败后的重试次数。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('retryTimes')"
          :min="0"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">次</span>
      </div>
    </qt-form-item>

    <div class="row-full">
      <advanced-config-table
        collapsible
        v-model="config.advancedConfig"
        :readonly="readonly"
      />
    </div>
  </el-form>
</template>

<script setup name="RealtimeOutputForm">
/**
 * @file realtimeOutputForm.vue
 * @description 实时整库同步输出配置：目标数据源、表名映射、写入策略与性能。
 */
import { computed, ref } from "vue";

import DatasourceSelect from "../../components/datasourceSelect.vue";
import AdvancedConfigTable from "../../components/advancedConfigTable.vue";
import {
  getDatasourceDbname,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  parseDatasourceConfig,
} from "../connectors/shared/datasource.js";
import { useDatasourceOptions } from "../connectors/shared/useDatasourceOptions.js";
import { useModelForm } from "../connectors/shared/useModelForm.js";
import {
  DEFAULT_REALTIME_SINK_CONFIG,
  TABLE_NAMING_RULE_OPTIONS,
  TARGET_TABLE_MODE_OPTIONS,
  REALTIME_WRITE_MODE_OPTIONS,
  isWarehouseSink,
} from "../model.js";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  connectorId: { type: String, default: "" },
  sourceType: { type: String, default: "" },
  sourceTables: { type: Array, default: () => [] },
  selectedTables: { type: Array, default: () => [] },
  syncScope: { type: String, default: "selected" },
  readonly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue"]);

const { config, update, bind } = useModelForm(
  props,
  emit,
  DEFAULT_REALTIME_SINK_CONFIG
);

const formRef = ref(null);
// 按 draftJson 的 targetType 精确筛选: config.datasourceType 是什么就传什么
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
const dataCategoryIcon = computed(() =>
  getDatasourceCategoryIcon(currentDatasourceType.value)
);

const isWarehouse = computed(() =>
  isWarehouseSink(currentDatasourceType.value)
);
const isStarRocks = computed(() => currentDatasourceType.value === "StarRocks");

const targetCategoryLabel = computed(() =>
  getDatasourceCategoryLabel(currentDatasourceType.value)
);

const databaseOptions = computed(() => {
  const dbname = getDatasourceDbname(
    datasource.find(config.value.datasourceId)
  );
  return dbname
    ? [dbname]
    : config.value.targetDatabase
    ? [config.value.targetDatabase]
    : [];
});

const showPrefix = computed(() =>
  ["prefix", "both"].includes(config.value.namingRule)
);
const showSuffix = computed(() =>
  ["suffix", "both"].includes(config.value.namingRule)
);

const tableModeTip = computed(() =>
  config.value.tableMode === "auto"
    ? "缺表时按来源结构建表，目标账号需具备建表权限。"
    : "启动时检查目标表，缺表时报错。"
);

const writeStrategy = computed(() => {
  if (currentDatasourceType.value === "Doris")
    return "按变更写入 Unique Key 表，启用删除标记。目标表需支持批量删除。";
  if (currentDatasourceType.value === "StarRocks")
    return "按变更写入 Primary Key 表，按主键更新或删除对应记录。";
  return "按写入键更新或插入记录，源端删除事件按键删除目标记录。已有目标表需有对应主键或唯一约束。";
});

const TARGET_PATHS = {
  PostgreSQL: "public",
  SQL_Server: "dbo",
  Oracle: "ODS",
  DM8: "ODS",
};

const activeTables = computed(() => {
  const all = props.sourceTables || [];
  if (props.syncScope === "all") return all;
  return all.filter((t) => props.selectedTables.includes(t.tableName));
});

function targetName(tableName) {
  const prefix = showPrefix.value ? config.value.prefix : "";
  const suffix = showSuffix.value ? config.value.suffix : "";
  return `${prefix}${tableName}${suffix}`;
}

function targetPath() {
  return TARGET_PATHS[currentDatasourceType.value] || "";
}

const mappingRows = computed(() =>
  activeTables.value.map((t) => {
    const pk = t.fields?.find((f) => f.primaryKey);
    const uk = t.fields?.find((f) => f.uniqueKey);
    const matchKey = pk?.name || uk?.name || "";
    const fullPath = [
      config.value.targetDatabase,
      targetPath(),
      targetName(t.tableName),
    ]
      .filter(Boolean)
      .join(".");
    return {
      sourceTable: t.tableName,
      targetTable: fullPath,
      matchKey,
    };
  })
);

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
const validatePrefixSuffix = (rule, value, callback) => {
  if (!value) {
    callback(new Error("请输入表名前缀或后缀"));
    return;
  }
  if (!/^[a-zA-Z0-9_]+$/.test(value)) {
    callback(new Error("表名前后缀可使用字母、数字和下划线"));
    return;
  }
  callback();
};
const rules = {
  datasourceId: required("请选择目标数据源"),
  targetDatabase: required("请选择目标数据库"),
  namingRule: required("请选择表名规则"),
  prefix: [
    { required: true, validator: validatePrefixSuffix, trigger: "blur" },
  ],
  suffix: [
    { required: true, validator: validatePrefixSuffix, trigger: "blur" },
  ],
  tableMode: required("请选择目标表配置"),
  batchSize: required("请输入写入批次大小"),
  flushInterval: required("请输入批次刷新间隔"),
  retryTimes: required("请输入批次失败重试"),
};

function handleDatasourceChange(value) {
  const target = datasource.find(value);
  const dbname = getDatasourceDbname(target);
  update({
    datasourceId: value ?? null,
    datasourceName: target?.datasourceName || "",
    datasourceType: target?.datasourceType || "",
    datasourceConfig: parseDatasourceConfig(target),
    targetDatabase: dbname,
  });
}

async function validate() {
  if (!formRef.value) return false;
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
