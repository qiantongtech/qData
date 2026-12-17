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
    <el-form-item label="数据源类型">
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
        :loading="databaseLoading"
        filterable
        default-first-option
        placeholder="请选择目标数据库"
        popper-class="db-sync-database-options"
        class="form-item-fill"
      >
        <template v-if="config.targetDatabase" #prefix>
          <qt-svg-icon
            icon-class="zbzc"
            class="prefix-icon db-sync-database-icon"
          />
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
    <qt-form-item
      label="表名规则"
      prop="namingRule"
      :rules="rules.namingRule"
      :tip="namingRuleTip"
    >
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
    <qt-form-item
      v-if="showPrefix"
      label="表名前缀"
      prop="prefix"
      :rules="rules.prefix"
    >
      <el-input v-bind="bind('prefix')" maxlength="32" placeholder="ods_" />
    </qt-form-item>
    <qt-form-item
      v-if="showSuffix"
      label="表名后缀"
      prop="suffix"
      :rules="rules.suffix"
    >
      <el-input v-bind="bind('suffix')" maxlength="32" placeholder="_ds" />
    </qt-form-item>

    <div class="h2-titles row-full">目标表结构</div>
    <qt-form-item
      label="目标表处理"
      prop="tableStructure"
      class="row-full"
      :rules="rules.tableStructure"
      :tip="tableStructureTip"
    >
      <el-radio-group
        v-bind="bind('tableStructure')"
        @change="handleTableStructureChange"
      >
        <el-radio
          v-for="item in WAREHOUSE_TABLE_STRUCTURE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      v-if="config.tableStructure === 'auto'"
      label="分桶数量"
      prop="bucketCount"
      :rules="rules.bucketCount"
      tip="新建目标表时使用的分桶数，默认 8。可根据目标表的数据量和写入并行度调整。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('bucketCount')"
          :min="1"
          :max="WAREHOUSE_BUCKET_MAX"
          controls-position="right"
          placeholder="8"
          class="unit-input__control"
        />
        <span class="unit-input__unit">个</span>
      </div>
    </qt-form-item>
    <qt-form-item
      v-if="config.tableStructure === 'auto'"
      label="副本数量"
      prop="replicaCount"
      :rules="rules.replicaCount"
      tip="新建目标表时每份数据保留的副本数，默认 1。副本数量不能超过目标集群可用的 BE 节点数。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('replicaCount')"
          :min="1"
          :max="WAREHOUSE_REPLICA_MAX"
          controls-position="right"
          placeholder="3"
          class="unit-input__control"
        />
        <span class="unit-input__unit">个</span>
      </div>
    </qt-form-item>
    <div class="h2-titles row-full">数据写入</div>
    <qt-form-item
      label="已有数据处理"
      prop="writeMode"
      :rules="rules.writeMode"
      :tip="writeModeTip"
      class="row-full"
    >
      <el-radio-group v-bind="bind('writeMode')">
        <el-radio
          v-for="item in WAREHOUSE_WRITE_MODE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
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
          :max="WAREHOUSE_BATCH_MAX"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </qt-form-item>
    <qt-form-item
      label="写入重试次数"
      prop="retryTimes"
      :rules="rules.retryTimes"
      tip="单次写入批次失败后的重试次数，超过后按表级失败处理策略执行。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('retryTimes')"
          :min="0"
          :max="WAREHOUSE_RETRY_MAX"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">次</span>
      </div>
    </qt-form-item>
    <qt-form-item label="写入缓存大小" prop="bufferMB" :rules="rules.bufferMB">
      <div class="unit-input">
        <el-input-number
          v-bind="bind('bufferMB')"
          :min="WAREHOUSE_BUFFER_MIN"
          :max="WAREHOUSE_BUFFER_MAX"
          :step="0.01"
          :precision="2"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">MB</span>
      </div>
    </qt-form-item>

    <div class="h2-titles row-full">目标表清单</div>
    <offline-target-table-list
      ref="targetTableListRef"
      :connector-id="connectorId"
      class="row-full"
      :rows="targetRows"
      :write-mode-label="writeModeLabel"
      :write-mode="config.writeMode"
      :schema-mode="config.tableStructure"
      :target-matching="targetMatching"
      :target-match-issue="existingTargetMatchIssue"
      :readonly="readonly"
      :auto-create="config.tableStructure === 'auto'"
      :loading="metadataLoading"
      :load-fields="loadSinkTableFields"
      :validation-failed="targetValidationFailed"
      @save="handleSinkTableOverrideSave"
      @save-batch="handleSinkTableOverrideBatchSave"
      @reset="handleSinkTableReset"
    />

    <advanced-config-table
      collapsible
      ref="advancedTableRef"
      :model-value="advancedRows"
      :readonly="readonly"
      @update:model-value="
        update({ advancedConfig: $event, warehouseAdvancedInitialized: true })
      "
      class="row-full"
    />
  </el-form>
</template>

<script setup name="StarRocksOfflineOutputForm">
/**
 * @file offlineOutputForm.vue
 * @description StarRocks 离线整库同步输出配置。
 *              分区对齐原型「离线整库同步 · 目标配置」：目标数据源配置 / 目标表命名 /
 *              目标表结构 / 数据写入 / 写入参数 / 目标表清单 / 扩展参数。
 */

import { computed, ref, watch } from "vue";

import { useOfflineOutputState } from "../../useEditor.js";
import AdvancedConfigTable from "../../../components/advancedConfigTable.vue";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import OfflineTargetTableList from "../../components/offlineTargetTableList.vue";
import {
  WAREHOUSE_BUCKET_MAX,
  WAREHOUSE_REPLICA_MAX,
  WAREHOUSE_BATCH_MAX,
  WAREHOUSE_RETRY_MAX,
  WAREHOUSE_BUFFER_MIN,
  WAREHOUSE_BUFFER_MAX,
  WAREHOUSE_TABLE_STRUCTURE_OPTIONS,
  WAREHOUSE_WRITE_MODE_OPTIONS,
  OFFLINE_TABLE_NAMING_RULE_OPTIONS,
} from "../../model.js";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  connectorId: { type: String, default: "starrocks" },
  sourceConnectorId: { type: String, default: "" },
  sourceTables: { type: Array, default: () => [] },
  selectedTables: { type: Array, default: () => [] },
  syncScope: { type: String, default: "selected" },
  frozenTables: { type: Array, default: null },
  sourceForm: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
});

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
  databaseLoading,
  databaseOptions,
  showPrefix,
  showSuffix,
  namingRuleBind,
  targetRows,
  metadataLoading,
  loadSinkTableFields,
  writeModeLabel,
  handleSinkTableOverrideSave,
  handleSinkTableOverrideBatchSave,
  handleSinkTableReset,
  targetMatching,
  existingTargetMatchIssue,
  advancedRows,
  update,
  formRef,
  advancedTableRef,
  validate,
  getData,
  getWriteRows,
} = useOfflineOutputState(props, emit);

// 目标表清单: 切换「目标表处理」时重置表格勾选
const targetTableListRef = ref(null);

// 步骤校验态: 校验失败后目标表清单内缺失的必填项显示错误态, 通过后恢复
const targetValidationFailed = ref(false);

async function validateOutput() {
  const passed = await validate();
  targetValidationFailed.value = !passed;
  return passed;
}

function handleTableStructureChange() {
  targetTableListRef.value?.resetSelection();
}

// 表名规则示例仅在有选中项时展示, 未选中时 tip 为 undefined 不占提示行
const namingRuleTip = computed(
  () =>
    OFFLINE_TABLE_NAMING_RULE_OPTIONS.find(
      (item) => item.value === config.value.namingRule
    )?.example
);

// 目标表处理说明随选中项切换, 同上走 tip 行展示
const tableStructureTip = computed(
  () =>
    WAREHOUSE_TABLE_STRUCTURE_OPTIONS.find(
      (item) => item.value === config.value.tableStructure
    )?.desc
);

// 已有数据处理说明随选中项切换, 同上走 tip 行展示
const writeModeTip = computed(
  () =>
    WAREHOUSE_WRITE_MODE_OPTIONS.find(
      (item) => item.value === config.value.writeMode
    )?.desc
);

// 历史草稿兼容: 原型已取消「更新写入」与「删除并重建目标表」, 回填时归一到现存选项
watch(
  [() => config.value.writeMode, () => config.value.tableStructure],
  ([writeMode, tableStructure]) => {
    const patch = {};
    if (writeMode === "upsert") patch.writeMode = "append";
    if (tableStructure === "recreate") patch.tableStructure = "auto";
    if (Object.keys(patch).length) update(patch);
  },
  { immediate: true }
);

defineExpose({
  validate: validateOutput,
  getData,
  getWriteRows,
  getTableRows: () => targetRows.value,
  targetMatching,
  existingTargetMatchIssue,
});
</script>
