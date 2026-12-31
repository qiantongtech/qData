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
    <div class="h2-titles row-full">目标数据配置</div>
    <el-form-item label="数据目标类型">
      <QtDictTag
        :value="targetCategoryLabel"
        :type="dataTypeTagColor"
        :icon="dataCategoryIcon"
      />
    </el-form-item>
    <el-form-item label="数据目标库">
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
      label="数据库/模式"
      prop="targetDatabase"
      :rules="rules.targetDatabase"
    >
      <el-tree-select
        v-if="targetUsesSchema"
        :model-value="targetDatabaseModel"
        @update:model-value="handleTargetDatabaseChange"
        :data="targetDatabaseTree"
        :props="{
          value: 'value',
          label: 'displayLabel',
          children: 'children',
        }"
        node-key="value"
        value-key="value"
        :render-content="renderDatabaseNode"
        :popper-class="databaseTreePopperClass(targetDatabaseTree)"
        filterable
        default-expand-all
        :loading="databaseLoading"
        :placeholder="databaseLoading ? '正在加载数据库/模式' : '请选择数据库/模式'"
        class="form-item-fill"
      >
        <template v-if="targetDatabaseModel" #prefix>
          <qt-svg-icon icon-class="zbzc" class="prefix-icon db-sync-database-icon" />
        </template>
      </el-tree-select>
      <el-select
        v-else
        v-bind="bind('targetDatabase')"
        :loading="databaseLoading"
        filterable
        allow-create
        default-first-option
        placeholder="请选择数据库/模式"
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
      <el-radio-group v-bind="namingRuleBind">
        <el-radio
          v-for="item in OFFLINE_TABLE_NAMING_RULE_OPTIONS"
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
      <el-input v-bind="bind('suffix')" maxlength="32" placeholder="如 _df" />
    </el-form-item>
    <div class="h2-titles row-full">全局写入策略</div>
    <qt-form-item
      label="目标表结构"
      prop="tableStructure"
      :rules="rules.tableStructure"
      :tip="tableStructureTip"
    >
      <template v-if="config.tableStructure === 'recreate'" #tip>
        <div class="text-danger">{{ tableStructureTip }}</div>
      </template>
      <el-radio-group v-bind="bind('tableStructure')">
        <el-radio
          v-for="item in TABLE_STRUCTURE_OPTIONS"
          :key="item.value"
          :value="item.value"
          :disabled="item.value === 'recreate' && !initialRead"
          :title="item.value === 'recreate' && !initialRead ? t('dpp.realtimeWrite.initialOnly') : undefined"
        >
          {{ item.value === "recreate" ? t("dpp.realtimeWrite.recreate") : item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      label="写入方式"
      prop="writeMode"
      :rules="rules.writeMode"
      :tip="writeModeTip"
      wrap-tip
    >
      <template v-if="config.writeMode === 'overwrite'" #tip>
        <div class="text-danger">{{ writeModeTip }}</div>
      </template>
      <el-radio-group v-bind="bind('writeMode')">
        <el-radio
          v-for="item in OFFLINE_WRITE_MODE_OPTIONS"
          :key="item.value"
          :value="item.value"
          :disabled="item.value === 'overwrite' && !initialRead"
          :title="item.value === 'overwrite' && !initialRead ? t('dpp.realtimeWrite.initialOnly') : undefined"
        >
          {{ $t('dpp.realtimeWrite.' + item.value) }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>

    <div class="h2-titles row-full">写入参数</div>
    <qt-form-item
      label="写入批次大小"
      prop="batchSize"
      :rules="rules.batchSize"
      tip="达到阈值时触发批量写入，适当调大可提升吞吐，但会增加内存占用。"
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
      label="批次间隔"
      prop="batchInterval"
      :rules="rules.batchInterval"
      tip="两批写入之间的等待时间，0 表示不等待。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('batchInterval')"
          :min="0"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">毫秒</span>
      </div>
    </qt-form-item>
    <qt-form-item
      label="批次失败重试"
      prop="retryTimes"
      :rules="rules.retryTimes"
      tip="单次写入批次失败后的重试次数，超过后按表级失败处理策略执行。"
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
    <template v-if="showJdbcTargetTables">
      <div class="h2-titles row-full">目标表清单</div>
      <JdbcTargetTableList
        class="row-full"
        :rows="jdbcTargetRows"
        :query-status="jdbcTargetMetadata?.status"
        :can-refresh="Boolean(jdbcTargetScope)"
        :auto-discover="jdbcTargetAutoDiscover"
        @refresh="loadJdbcTargetTables"
      />
    </template>
  </el-form>
</template>

<script setup name="OfflineOutputForm">
/**
 * @file offlineOutputForm.vue
 * @description 整库实时关系型数据库输出配置。
 */

import { computed } from "vue";
import { useI18n } from "vue-i18n";
import { useOfflineOutputState } from "../useEditor.js";
import DatasourceSelect from "../../components/datasourceSelect.vue";
import JdbcTargetTableList from "./jdbcTargetTableList.vue";
import { databaseTreePopperClass, renderDatabaseNode } from "../connectors/shared/useDatabaseScopeOptions.js";
import {
  OFFLINE_TABLE_NAMING_RULE_OPTIONS,
  TABLE_STRUCTURE_OPTIONS,
  OFFLINE_WRITE_MODE_OPTIONS,
} from "../model.js";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  connectorId: { type: String, default: "" },
  sourceConnectorId: { type: String, default: "" },
  sourceTables: { type: Array, default: () => [] },
  selectedTables: { type: Array, default: () => [] },
  syncScope: { type: String, default: "selected" },
  frozenTables: { type: Array, default: null },
  sourceForm: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
});

const { t } = useI18n();
const initialRead = computed(() => props.sourceForm.readMode === "initial");

const emit = defineEmits(["update:modelValue"]);

const {
  config,
  targetCategoryLabel,
  dataTypeTagColor,
  dataCategoryIcon,
  dataTypeLabel,
  currentDatasourceType,
  rules,
  datasource,
  handleDatasourceChange,
  bind,
  update,
  databaseLoading,
  databaseOptions,
  targetUsesSchema,
  targetDatabaseScope,
  targetDatabaseTree,
  showPrefix,
  showSuffix,
  namingRuleBind,
  showJdbcTargetTables,
  jdbcTargetRows,
  jdbcTargetMetadata,
  jdbcTargetScope,
  jdbcTargetAutoDiscover,
  loadJdbcTargetTables,
  tableStructureTip,
  writeModeTip,
  formRef,
  validate,
  getData,
} = useOfflineOutputState(props, emit);

const targetDatabaseModel = computed(() =>
  targetDatabaseScope.value
    ? JSON.stringify([targetDatabaseScope.value.dbName, targetDatabaseScope.value.schemaName])
    : ""
);

/**
 * 递归查找树节点
 */
function findTreeNode(nodes, value) {
  for (const node of nodes || []) {
    if (node.value === value) return node;
    const hit = findTreeNode(node.children, value);
    if (hit) return hit;
  }
  return null;
}

function handleTargetDatabaseChange(value) {
  const leaf = findTreeNode(targetDatabaseTree.value, value);
  if (!leaf?.schemaName) return;
  update({ targetDatabase: leaf.dbName, targetSchema: leaf.schemaName });
}

defineExpose({ validate, getData });
</script>
