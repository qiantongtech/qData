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
    <el-form-item label="数据库/模式" prop="database" :rules="rules.database">
      <el-tree-select
        :model-value="config.database"
        @update:model-value="handleDatabaseChange"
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
          <qt-svg-icon
            icon-class="zbzc"
            class="prefix-icon db-sync-database-icon"
          />
        </template>
      </el-tree-select>
    </el-form-item>

    <div class="h2-titles row-full">数据读取配置</div>
    <qt-form-item
      label="读取批次大小"
      prop="fetchSize"
      :rules="rules.fetchSize"
      tip="每次从数据库获取的行数。读取较宽表时，可适当调小，减少内存占用。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('fetchSize')"
          :min="1"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </qt-form-item>
    <qt-form-item
      label="扫描内存上限"
      tip="单个 BE 扫描请求允许使用的最大内存，不是写入缓存大小。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('scanMemLimit')"
          :min="1"
          :max="WAREHOUSE_INT_MAX"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">MB</span>
      </div>
    </qt-form-item>
    <qt-form-item
      label="分片大小"
      tip="每个读取任务分片包含的 Tablet 数量，留空时使用连接器默认值。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('tabletSize')"
          :min="1"
          :max="WAREHOUSE_INT_MAX"
          controls-position="right"
          placeholder="请输入分片大小"
          class="unit-input__control"
        />
        <span class="unit-input__unit">行</span>
      </div>
    </qt-form-item>

    <div class="h2-titles row-full">同步表配置</div>
    <qt-form-item
      label="同步范围"
      prop="syncScope"
      :rules="rules.syncScope"
      :tip="scopeTip"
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
    <offline-table-list
      class="row-full"
      :tables="displayTables"
      :loading="tablesLoading"
      :sync-scope="config.syncScope"
      :selected-tables="config.selectedTables"
      :table-overrides="config.tableOverrides"
      :table-filters="config.tableFilters"
      :show-split-field="false"
      fit-content
      @pick="openTablePicker"
      @remove="handleRemoveTable"
      @detail="openTableDetail"
      @configure="openSplitConfig"
      @filter-change="handleFilterInput"
      @batch-filter-change="handleBatchFilterChange"
      @batch-split-reset="handleBatchSplitReset"
      :column-loader="loadTableColumns"
      :connector-id="connectorId"
    >
      <template v-if="showAllTableRefresh" #table-actions>
        <el-button
          :loading="tablesLoading"
          :disabled="!config.database"
          icon="Refresh"
          plain
          @click="refreshWarehouseTables"
        >
          刷新表清单
        </el-button>
      </template>
    </offline-table-list>

    <el-dialog
      v-model="tabletConfigVisible"
      title="表配置"
      destroy-on-close
      class="dialog"
    >
      <QtDescriptionsInfo
        :title="''"
        :column="2"
        :data="splitTableInfo"
        :items="splitTableItems"
        :border="true"
        class="mb15"
      />
      <el-form label-width="100px" @submit.prevent class="column-form">
        <qt-form-item
          label="读取批次大小"
          tip="该表每次从数据源批量获取的行数，留空时继承全局配置。"
          class="split-mode-item row-full"
        >
          <div class="unit-input">
            <el-input-number
              v-model="tableBatchSize"
              :min="1"
              :max="WAREHOUSE_INT_MAX"
              controls-position="right"
              placeholder="继承全局"
              class="unit-input__control"
            />
            <span class="unit-input__unit">行</span>
          </div>
        </qt-form-item>
        <qt-form-item
          label="分片大小"
          tip="每个 SeaTunnel Split 组装的 Tablet 数量，留空时继承全局配置。"
          class="split-mode-item row-full"
        >
          <div class="unit-input">
            <el-input-number
              v-model="tableTabletSize"
              :min="1"
              :max="WAREHOUSE_INT_MAX"
              controls-position="right"
              placeholder="继承全局"
              class="unit-input__control"
            />
            <span class="unit-input__unit">行</span>
          </div>
        </qt-form-item>
        <qt-form-item
          label="分片字段"
          tip="默认自动识别主键或唯一索引，未识别到时按单片读取。"
          class="split-mode-item row-full"
        >
          <el-radio-group v-model="tableSplitMode">
            <el-radio value="auto">自动识别</el-radio>
            <el-radio value="manual">手动指定</el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item
          v-if="tableSplitMode === 'manual'"
          label="选择字段"
          tip="默认列出该表的主键字段，也可直接输入字段名。"
          class="split-mode-item row-full"
        >
          <el-select
            v-model="tableSplitField"
            filterable
            allow-create
            default-first-option
            placeholder="请选择分片字段"
            class="form-item-fill row-full"
          >
            <el-option
              v-for="field in splitKeyFields"
              :key="field.name"
              :label="field.name"
              :value="field.name"
            />
          </el-select>
        </qt-form-item>
      </el-form>
      <template #footer>
        <el-button @click="tabletConfigVisible = false">取消</el-button>
        <el-button type="primary" @click="applyTabletConfig">确定</el-button>
      </template>
    </el-dialog>

    <RealtimeTablePicker
      v-model="pickerVisible"
      :tables="sourceTables"
      :selected-tables="config.selectedTables"
      @confirm="applyTablePicker"
    />

    <TableDetailDialog
      v-model="detailVisible"
      :row="detailTable"
      :datasource-id="config.datasourceId"
      :db-name="detailScope.dbName || config.database"
      :schema-name="detailScope.schemaName || ''"
    />
  </el-form>
</template>

<script setup name="StarRocksOfflineInputForm">
/**
 * @file offlineInputForm.vue
 * @description StarRocks 离线整库同步输入配置。
 */

import { computed } from "vue";

import { useOfflineInputState } from "../../useEditor.js";
import {
  databaseTreePopperClass,
  renderDatabaseNode,
} from "../shared/useDatabaseScopeOptions.js";
import OfflineTableList from "../../components/offlineTableList.vue";
import RealtimeTablePicker from "../../components/realtimeTablePicker.vue";
import TableDetailDialog from "../../components/tableDetailDialog.vue";
import DatasourceSelect from "../../../components/datasourceSelect.vue";
import { WAREHOUSE_INT_MAX, SYNC_SCOPE_OPTIONS } from "../../model.js";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  connectorId: { type: String, default: "starrocks" },
  targetConnectorId: { type: String, default: "" },
  parallelism: { type: [Number, String], default: null },
  sourceTables: { type: Array, default: () => [] },
  readonly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue", "update:sourceTables"]);

const {
  config,
  dataCategoryLabel,
  dataTypeTagColor,
  dataCategoryIcon,
  dataTypeLabel,
  currentDatasourceType,
  rules,
  datasource,
  handleDatasourceChange,
  handleDatabaseChange,
  databaseTree,
  databaseLoading,
  bind,
  handleSyncScopeChange,
  displayTables,
  tablesLoading,
  openTablePicker,
  handleRemoveTable,
  openTableDetail,
  openSplitConfig,
  handleFilterInput,
  handleBatchFilterChange,
  handleBatchSplitReset,
  loadTableColumns,
  showAllTableRefresh,
  refreshWarehouseTables,
  tabletConfigVisible,
  applyTabletConfig,
  splitTableInfo,
  splitTableItems,
  splitTableName,
  tableBatchSize,
  tableTabletSize,
  tableFilter,
  tableSplitMode,
  tableSplitField,
  splitKeyFields,
  pickerVisible,
  applyTablePicker,
  detailVisible,
  detailTable,
  detailScope,
  formRef,
  validate,
  getData,
  loadSourceSchemas,
} = useOfflineInputState(props, emit);

defineExpose({ validate, getData, loadSourceSchemas });

// 同步范围说明: 全部表沿用原型文案, 指定表沿用分片字段口径
const scopeTip = computed(() =>
  config.value.syncScope === "all"
    ? "默认自动识别当前数据库中的全部来源表作为分片单元；未识别到可用字段时，表级分片字段可手动指定。"
    : "默认自动识别主键或唯一索引作为分片字段，未识别到可用字段时，该表按单分片读取，可按表切换为手动指定。"
);
</script>
