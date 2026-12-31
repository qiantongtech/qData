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
    label-width="140px"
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
        :model-value="sourceDatabaseModel"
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
        :placeholder="
          databaseLoading ? '正在加载数据库/模式' : '请选择数据库/模式'
        "
        class="form-item-fill"
      >
        <template v-if="sourceDatabaseModel" #prefix>
          <qt-svg-icon
            icon-class="zbzc"
            class="prefix-icon db-sync-database-icon"
          />
        </template>
      </el-tree-select>
    </el-form-item>

    <div class="h2-titles row-full">数据读取配置</div>
    <!-- 实时 CDC 读取配置: MySQL / SQL Server / PostgreSQL / Oracle / DB2 / openGauss 均支持 -->
    <template v-if="showRealtimeReadConfig">
      <qt-form-item
        label="读取方式"
        prop="readMode"
        :rules="rules.readMode"
        class="row-full"
      >
        <el-radio-group
          v-bind="bind('readMode')"
          @change="handleReadModeChange"
        >
          <el-radio
            v-for="item in readModeOptions"
            :key="item.value"
            :value="item.value"
          >
            {{ item.label }}
          </el-radio>
        </el-radio-group>
      </qt-form-item>
      <template v-if="showIncrementalStart">
        <qt-form-item
          label="增量起点"
          prop="startPoint"
          :rules="rules.startPoint"
          class="row-full"
        >
          <el-radio-group
            :model-value="config.startPoint"
            @update:model-value="handleStartPointChange"
          >
            <el-radio
              v-for="item in startPointOptions"
              :key="item.value"
              :value="item.value"
            >
              {{ item.label }}
            </el-radio>
          </el-radio-group>
        </qt-form-item>
        <el-form-item
          v-if="showStartTime"
          label="指定时间"
          prop="startTime"
          :rules="rules.startTime"
        >
          <el-date-picker
            v-bind="bind('startTime')"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            placeholder="请选择时间"
            class="form-item-fill"
          />
        </el-form-item>
      </template>
      <qt-form-item
        v-if="showRealtimeServerId"
        label="采集标识"
        prop="serverId"
        :rules="rules.serverId"
        :tip="serverIdTip"
      >
        <el-input
          v-bind="bind('serverId')"
          placeholder="例如 5400 或 5400-5500"
          maxlength="50"
        />
      </qt-form-item>
      <!-- 首次全量+增量: 快照阶段读取参数, 不单独配置分片字段 -->
      <div class="h2-titles row-full">读取性能</div>
      <template v-if="showSnapshotReadConfig">
        <qt-form-item
          label="快照并行读取"
          tip="开启后按分片并行读取各表, 提升首次全量读取效率; 关闭后按单片读取。"
        >
          <el-radio-group v-bind="bind('enableConcurrentRead')">
            <el-radio :value="true">{{ $t('dpp.mysqlSync.on') }}</el-radio>
            <el-radio :value="false">{{ $t('dpp.mysqlSync.off') }}</el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item
          label="快照分片大小"
          prop="splitSize"
          :rules="rules.splitSize"
          tip="每个分片预计读取的表行数, 数值越小生成的分片数越多, 建议保持默认值。"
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
          label="快照读取批次"
          prop="fetchSize"
          :rules="rules.fetchSize"
          tip="每次从源端获取的数据行数, 增大可提高读取吞吐, 同时增加内存占用。"
        >
          <div class="unit-input">
            <el-input-number
              v-bind="bind('fetchSize')"
              :min="1"
              controls-position="right"
              class="unit-input__control"
            />
            <span class="unit-input__unit">行/批</span>
          </div>
        </qt-form-item>
      </template>
      <qt-form-item
        label="增量读取并行度"
        prop="incrementalParallelism"
        :rules="rules.incrementalParallelism"
        tip="增量阶段读取变更数据的并行度, 建议与来源库可承载的连接数匹配。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('incrementalParallelism')"
            :min="1"
            controls-position="right"
            class="unit-input__control"
          />
          <span class="unit-input__unit">个</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="读取限速"
        tip="限制每秒读取的行数, 留空表示不限速。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('readRate')"
            :min="0"
            controls-position="right"
            placeholder="不限速"
            class="unit-input__control"
          />
          <span class="unit-input__unit">行/秒</span>
        </div>
      </qt-form-item>
    </template>
    <qt-form-item
      v-if="!showRealtimeReadConfig"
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
      v-if="!showRealtimeReadConfig"
      label="并发读取"
      tip="开启后按分片字段并行读取各表，提升全量同步效率。"
    >
      <el-radio-group v-bind="bind('parallelRead')">
        <el-radio :value="true">启用</el-radio>
        <el-radio :value="false">禁用</el-radio>
      </el-radio-group>
    </qt-form-item>

    <div class="h2-titles row-full">同步表配置</div>
    <qt-form-item
      label="同步范围"
      prop="syncScope"
      :rules="rules.syncScope"
      :tip="syncScopeTip"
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
    <qt-form-item
      v-if="showAutoDiscover"
      label="自动发现表"
      tip="开启后每次运行按当前库/模式重新匹配表，运行期间新建的表会自动加入。"
    >
      <el-radio-group v-bind="bind('autoDiscover')">
        <el-radio :value="true">启用</el-radio>
        <el-radio :value="false">禁用</el-radio>
      </el-radio-group>
    </qt-form-item>
    <div class="row-full">
      <QtGuideTipPanel
        type="hint"
        :title="showRealtimeReadConfig ? $t('dpp.mysqlSync.keyTip') : '默认自动识别主键或唯一索引作为分片字段，未识别到可用字段时，该表将按单片读取，可按表切换为手动指定。'"
        allow-wrap
      />
    </div>
    <offline-table-list
      class="row-full"
      :tables="displayTables"
      :loading="tablesLoading"
      :sync-scope="config.syncScope"
      :selected-tables="config.selectedTables"
      :table-overrides="config.tableOverrides"
      :table-filters="config.tableFilters || {}"
      :realtime="showRealtimeReadConfig"
      :show-split-field="!showRealtimeReadConfig || showSnapshotReadConfig"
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
          :disabled="!sourceDatabaseModel"
          icon="Refresh"
          plain
          @click="refreshWarehouseTables"
        >
          刷新全部表清单
        </el-button>
      </template>
    </offline-table-list>

    <template v-if="showRealtimeReadConfig">
      <div class="h2-titles row-full">{{ $t('dpp.mysqlSync.capture') }}</div>
      <qt-form-item :label="$t('dpp.mysqlSync.events')" class="row-full" required>
        <el-checkbox-group v-bind="bind('captureEvents')">
          <el-checkbox
            v-for="item in CAPTURE_EVENT_OPTIONS"
            :key="item.value"
            :value="item.value"
          >
            {{ $t('dpp.mysqlSync.' + item.value) }}
          </el-checkbox>
        </el-checkbox-group>
      </qt-form-item>
    </template>
    <template v-if="ddlEvents.length">
      <div class="h2-titles row-full">{{ $t('dpp.mysqlSync.ddl') }}</div>
      <qt-form-item :label="$t('dpp.mysqlSync.syncDDL')" :tip="$t('dpp.mysqlSync.ddlTip')">
        <el-radio-group v-bind="bind('syncDDL')">
          <el-radio :value="true">{{ $t('dpp.mysqlSync.on') }}</el-radio>
          <el-radio :value="false">{{ $t('dpp.mysqlSync.off') }}</el-radio>
        </el-radio-group>
      </qt-form-item>
      <qt-form-item v-if="config.syncDDL" :label="$t('dpp.mysqlSync.scope')" required>
        <el-checkbox-group v-bind="bind('ddlEvents')">
          <el-checkbox v-for="item in ddlEvents" :key="item.value" :value="item.value">
            {{ $t('dpp.mysqlSync.' + item.label) }}
          </el-checkbox>
        </el-checkbox-group>
      </qt-form-item>
    </template>
    <div v-if="showRealtimeReadConfig" class="row-full">
      <advanced-config-table
        ref="advancedTableRef"
        collapsible
        :readonly="readonly"
        v-bind="bind('advancedConfig')"
      />
    </div>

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

    <el-dialog
      v-model="splitVisible"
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
      <el-form label-width="100px" @submit.prevent>
        <qt-form-item
          label="分片字段"
          :tip="showRealtimeReadConfig ? $t('dpp.mysqlSync.keyTip') : '默认自动识别主键或唯一索引，未识别到时按单片读取。'"
          class="split-mode-item"
        >
          <el-radio-group v-model="splitMode">
            <el-radio value="auto">自动识别</el-radio>
            <el-radio value="manual"> 手动指定 </el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item
          v-if="splitMode === 'manual'"
          label="选择字段"
          :tip="showRealtimeReadConfig ? $t('dpp.mysqlSync.splitTip') : '可选择数值、字符串或 DATE 类型字段，无需为主键；不支持的字段已置灰。'"
          class="split-mode-item"
        >
          <el-select
            v-model="splitField"
            filterable
            :loading="splitFieldsLoading"
            :disabled="splitFieldsLoading || splitFieldsError"
            no-data-text="暂无支持分片的字段"
            placeholder="请选择分片字段"
            class="form-item-fill"
          >
            <el-option
              v-for="item in splitFields"
              :key="item.name"
              :label="`${item.name}（${item.type || '未知类型'}）`"
              :value="item.name"
              :disabled="!item.supported"
              :title="showRealtimeReadConfig && !item.supported ? $t('dpp.mysqlSync.splitTip') : item.unsupportedReason"
            />
            <template
              v-if="
                !splitFields.some((field) => field.supported) &&
                !splitFieldsLoading
              "
              #footer
            >
              <span>暂无支持分片的字段</span>
            </template>
          </el-select>
          <div v-if="splitFieldsError" role="alert">
            字段加载失败，<el-button
              link
              type="primary"
              @click="loadSplitFields"
            >
              重试
            </el-button>
          </div>
          <div v-else-if="splitFieldInvalid" role="alert">
            分片字段已失效或类型不支持，请重新选择。
          </div>
        </qt-form-item>
      </el-form>
      <template #footer>
        <el-button @click="splitVisible = false">取消</el-button>
        <el-button type="primary" @click="applySplitConfig">确定</el-button>
      </template>
    </el-dialog>
  </el-form>
</template>

<script setup name="OfflineInputForm">
/**
 * @file offlineInputForm.vue
 * @description 离线整库关系型数据库输入配置。
 */

import { useOfflineInputState } from "../useEditor.js";
import {
  databaseTreePopperClass,
  renderDatabaseNode,
} from "../connectors/shared/useDatabaseScopeOptions.js";
import OfflineTableList from "./offlineTableList.vue";
import RealtimeTablePicker from "./realtimeTablePicker.vue";
import TableDetailDialog from "./tableDetailDialog.vue";
import DatasourceSelect from "../../components/datasourceSelect.vue";
import AdvancedConfigTable from "../../components/advancedConfigTable.vue";
import { CAPTURE_EVENT_OPTIONS } from "../../realtimeIntegration/model.js";
import { SYNC_SCOPE_OPTIONS } from "../model.js";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  connectorId: { type: String, default: "" },
  targetConnectorId: { type: String, default: "" },
  parallelism: { type: [Number, String], default: null },
  sourceTables: { type: Array, default: () => [] },
  readonly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue", "update:sourceTables"]);

const {
  config,
  advancedTableRef,
  ddlEvents,
  dataCategoryLabel,
  dataTypeTagColor,
  dataCategoryIcon,
  dataTypeLabel,
  currentDatasourceType,
  rules,
  showRealtimeServerId,
  serverIdTip,
  showRealtimeReadConfig,
  readModeOptions,
  startPointOptions,
  showIncrementalStart,
  showSnapshotReadConfig,
  showStartTime,
  handleReadModeChange,
  handleStartPointChange,
  datasource,
  handleDatasourceChange,
  handleDatabaseChange,
  sourceDatabaseModel,
  databaseTree,
  databaseLoading,
  bind,
  syncScopeTip,
  handleSyncScopeChange,
  showAutoDiscover,
  showAllTableRefresh,
  tablesLoading,
  refreshWarehouseTables,
  displayTables,
  openTablePicker,
  handleRemoveTable,
  openTableDetail,
  openSplitConfig,
  handleFilterInput,
  handleBatchFilterChange,
  handleBatchSplitReset,
  loadTableColumns,
  pickerVisible,
  applyTablePicker,
  detailVisible,
  detailTable,
  detailScope,
  splitVisible,
  applySplitConfig,
  splitTableInfo,
  splitTableItems,
  splitMode,
  splitFields,
  splitFieldsLoading,
  splitFieldsError,
  splitFieldInvalid,
  loadSplitFields,
  splitField,
  formRef,
  validate,
  getData,
} = useOfflineInputState(props, emit);

defineExpose({ validate, getData });
</script>

<style scoped lang="scss">
.split-tag {
  cursor: pointer;
}

/* QtFormItem 的 tip 绝对定位在行下方；弹窗渲染在 column-form 内，
   全局规则只预留 10px !important，提示行(约16px)会贴挤下一项，
   此处同权重靠后注入并加 !important 覆盖，留出提示行高度 */
.split-mode-item.el-form-item {
  margin-bottom: 10px !important;
}
</style>
