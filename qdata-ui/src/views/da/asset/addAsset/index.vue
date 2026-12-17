﻿<!--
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
  <div class="app-container" ref="app-container">
    <div class="pagecont-top-wrap flex-items-center gap20">
      <el-form :inline="true" label-width="75px" @submit.prevent>
        <el-form-item label="资产类型" style="margin-bottom: 0">
          <el-select
            v-model="baseState.assetType"
            placeholder="请选择资产类型"
            style="width: 300px"
            @change="handleAssetTypeChange"
          >
            <el-option
              v-for="dict in da_asset_type.filter((item) => item.value != '2')"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
      </el-form>
    </div>
    <div class="pagecont-top">
      <div class="infotop">
        <div class="main">
          <div class="flex-between-center mb15">
            <div class="flex-items-center title-wrap">
              <div class="h2-titles">资产信息完善</div>
              <div class="asset-hint" style="margin-left: 10px">
                {{ currentConfig.hint }}
              </div>
            </div>
            <div class="flex-items-center">
              <el-button type="primary" @click="handleOpenMetadataSelect()"
                >选择元数据</el-button
              >
              <el-button
                @click="handleOpenBatchSetting"
                :disabled="!selectedRows.length"
                >批量设置</el-button
              >
            </div>
          </div>

          <el-form :model="tableForm" ref="tableFormRef">
            <qt-table
              ref="tableRef"
              :columns="tableColumns"
              :func="listLocalData"
              :config="tableConfig"
            >
              <template #name="{ row, $index }">
                <el-form-item
                  :prop="'rows.' + $index + '.name'"
                  :rules="[
                    {
                      required: true,
                      message: '请输入资产中文名称',
                      trigger: 'blur',
                    },
                    {
                      whitespace: true,
                      message: '请输入资产中文名称',
                      trigger: 'blur',
                    },
                    {
                      max: 50,
                      message: '资产中文名称不能超过50个字符',
                      trigger: ['blur', 'change'],
                    },
                    {
                      pattern: /^[\u4e00-\u9fa5a-zA-Z0-9_()（）+]+$/,
                      message: '资产中文名称不能包含特殊字符',
                      trigger: ['blur', 'change'],
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-input
                    v-model="row.name"
                    maxlength="50个字符"
                    placeholder="请输入资产中文名称"
                    @input="row.isCustomized = true"
                  />
                </el-form-item>
              </template>
              <template #tableName="{ row, $index }">
                <el-form-item
                  :prop="'rows.' + $index + '.tableName'"
                  :rules="[
                    {
                      required: true,
                      message: '请输入资产英文名称',
                      trigger: 'blur',
                    },
                    {
                      pattern: /^[a-zA-Z0-9_]+$/,
                      message: '仅允许字母、数字或下划线',
                      trigger: ['blur', 'change'],
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-input
                    :model-value="getTableNameSuffix(row)"
                    @update:model-value="setTableNameSuffix(row, $event)"
                    maxlength="100个字符"
                    placeholder="请输入资产英文名称"
                  >
                    <template #prepend v-if="getRowPrefix(row)">
                      {{ getRowPrefixFormatted(row) }}
                    </template>
                  </el-input>
                </el-form-item>
              </template>
              <template #description="{ row, $index }">
                <el-form-item
                  :prop="'rows.' + $index + '.description'"
                  :rules="[
                    {
                      max: 500,
                      message: '描述不能超过500个字符',
                      trigger: ['blur', 'change'],
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-input
                    v-model="row.description"
                    maxlength="256个字符"
                    placeholder="请输入描述"
                  />
                </el-form-item>
              </template>
              <template #tableType="{ row, $index }">
                <el-form-item
                  :prop="'rows.' + $index + '.tableType'"
                  :rules="[
                    {
                      required: true,
                      message: '请选择表类型',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-select
                    v-model="row.tableType"
                    placeholder="表类型"
                    @change="handleTableTypeChange(row)"
                  >
                    <template #prefix>
                      <img
                        v-if="row.tableType"
                        :src="getTableTypeIconPath(row.tableType)"
                        style="width: 14px; height: 14px; margin-top: 2px"
                      />
                    </template>
                    <el-option
                      v-for="item in tableTypeDict"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    >
                      <div class="flex-center">
                        <img
                          :src="item.iconPath"
                          class="mr5"
                          style="width: 14px; height: 14px"
                        />
                        <span>{{ item.label }}</span>
                      </div>
                    </el-option>
                  </el-select>
                </el-form-item>
              </template>
              <template #dataLayerId="{ row, $index }">
                <el-form-item
                  :prop="'rows.' + $index + '.dataLayerId'"
                  :rules="[
                    {
                      required: true,
                      message: '请选择数仓分层',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-tree-select
                    v-model="row.dataLayerId"
                    :data="options.dataLayerList"
                    :props="{
                      value: 'id',
                      label: 'displayName',
                      children: 'children',
                    }"
                    node-key="id"
                    value-key="id"
                    placeholder="数仓分层"
                    check-strictly
                    filterable
                    clearable
                    default-expand-all
                    @change="(val) => handleDataLayerChange(val, row)"
                  />
                </el-form-item>
              </template>
              <template #dataTimeliness="{ row, $index }">
                <el-form-item
                  v-if="row.tableType !== 'ODS' && row.tableType !== 'ADS'"
                  :prop="'rows.' + $index + '.dataTimeliness'"
                  :rules="[
                    {
                      required: true,
                      message: '请选择数据时效',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-select
                    v-model="row.dataTimeliness"
                    placeholder="数据时效"
                    @change="(val) => handleTimelinessChange(val, row)"
                  >
                    <el-option
                      v-for="item in dm_model_data_timeliness"
                      :key="item.value"
                      :label="item.label"
                      :value="String(item.value)"
                    />
                  </el-select>
                </el-form-item>
                <span v-else>-</span>
              </template>
              <template #entityId="{ row, $index }">
                <el-form-item
                  v-if="row.tableType === 'DIM' || row.tableType === 'DWD'"
                  :prop="'rows.' + $index + '.entityId'"
                  :rules="[
                    {
                      required: true,
                      message:
                        row.tableType === 'DIM'
                          ? '请选择业务对象'
                          : '请选择业务活动',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <BusinessEntitySelector
                    v-model="row.entityId"
                    :mode="row.tableType === 'DIM' ? 'object' : 'activity'"
                    :allow-created="row.tableType === 'DWD'"
                    :check-created="true"
                    :data="rowUiContext[row.tableId]?.entityOptions || []"
                    :loading="options.loading.entities"
                    :placeholder="
                      row.tableType === 'DIM'
                        ? '请选择业务对象'
                        : '请选择业务活动'
                    "
                    @change="(val, item) => handleEntityChange(val, item, row)"
                  />
                </el-form-item>
                <span v-else>-</span>
              </template>
              <template #dataSectionId="{ row, $index }">
                <el-form-item
                  v-if="row.tableType !== 'ODS' && row.tableType !== 'ADS'"
                  :prop="'rows.' + $index + '.dataSectionId'"
                  :rules="[
                    {
                      required: true,
                      message: '请选择业务板块',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <DataSectionSelect
                    v-model="row.dataSectionId"
                    :options="options.businessSections"
                    :loading="options.loading.businessSections"
                    @change="(val) => handleDataSectionChange(val, row)"
                    style="width: 100%"
                  />
                </el-form-item>
                <span v-else>-</span>
              </template>
              <template #themeDomainId="{ row, $index }">
                <el-form-item
                  v-if="row.tableType !== 'ODS' && row.tableType !== 'ADS'"
                  :prop="'rows.' + $index + '.themeDomainId'"
                  :rules="[
                    {
                      required: true,
                      message: '请选择主题域',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-tree-select
                    v-model="row.themeDomainId"
                    :data="rowUiContext[row.tableId]?.themes || []"
                    :props="{
                      value: 'id',
                      label: 'displayName',
                      children: 'children',
                    }"
                    node-key="id"
                    value-key="id"
                    placeholder="主题域"
                    check-strictly
                    filterable
                    clearable
                    default-expand-all
                    @change="(val) => handleThemeDomainChange(val, row)"
                  />
                </el-form-item>
                <span v-else>-</span>
              </template>
              <template #statisticsGranularity="{ row, $index }">
                <el-form-item
                  v-if="row.tableType === 'DWS'"
                  :prop="'rows.' + $index + '.statisticsGranularity'"
                  :rules="[
                    {
                      required: true,
                      type: 'array',
                      message: '请选择统计粒度',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-select
                    v-model="row.statisticsGranularity"
                    multiple
                    collapse-tags
                    collapse-tags-tooltip
                    placeholder="请选择统计粒度"
                    @change="(val) => handleGranularityChange(val, row)"
                  >
                    <el-option
                      v-for="item in rowUiContext[row.tableId]
                        ?.granularityOptions || []"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </el-form-item>
                <span v-else>-</span>
              </template>
              <template #tableCase="{ row, $index }">
                <el-form-item
                  :prop="'rows.' + $index + '.tableCase'"
                  :rules="[
                    {
                      required: true,
                      message: '请选择表命名规范',
                      trigger: 'change',
                    },
                  ]"
                  label-width="0"
                  style="margin-bottom: 0"
                >
                  <el-select
                    v-model="row.tableCase"
                    placeholder="表命名规范"
                    @change="(val) => handleTableCaseChange(val, row)"
                  >
                    <el-option
                      v-for="item in table_name_case"
                      :key="item.value"
                      :label="item.label"
                      :value="Number(item.value)"
                    />
                  </el-select>
                </el-form-item>
              </template>
              <template #action="{ row }">
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  @click="handleDeleteRow(row)"
                ></el-button>
              </template>
            </qt-table>
          </el-form>
        </div>
        <div class="button-style">
          <el-button @click="goBack" class="action-btn">返回列表</el-button>
          <el-button
            type="primary"
            :disabled="!baseState.rows.length"
            :loading="uiState.publishLoading"
            @click="confirmPublish"
            class="action-btn"
            >注册并退出</el-button
          >
        </div>
      </div>
    </div>
    <MetadataSelectModal
      ref="metadataSelectRef"
      :hideTableIds="hideTableIds"
      :hideFileIds="hideTableIds"
      :assetType="baseState.assetType"
      @confirm="handleMetadataConfirm"
    />
    <el-dialog
      title="批量设置"
      v-model="uiState.batchVisible"
      width="600px"
      append-to-body
      draggable
      :append-to="$refs['app-container']"
    >
      <el-form :model="batchForm" label-width="110px">
        <div class="hint-div ml0 mb10">
          <el-icon color="var(--qt-primary)" size="16px">
            <InfoFilled />
          </el-icon>
          <span>
            仅应用您在此处选择的属性，留空的项将保持原资产的配置不变。
          </span>
        </div>
        <template v-for="item in currentConfig.batchFormItems" :key="item.key">
          <qt-form-item
            v-if="!item.condition || item.condition(batchForm)"
            :label="item.label"
          >
            <template v-if="item.type === 'select'">
              <el-select
                v-if="item.key === 'tableType'"
                v-model="batchForm.tableType"
                placeholder="-- 不修改 --"
                class="full-width"
                @change="handleBatchTableTypeChange"
                clearable
              >
                <template #prefix>
                  <img
                    v-if="batchForm.tableType && batchForm.tableType !== -1"
                    :src="getTableTypeIconPath(batchForm.tableType)"
                    style="width: 14px; height: 14px; margin-top: 2px"
                  />
                </template>
                <el-option label="-- 不修改 --" :value="-1" />
                <el-option
                  v-for="opt in tableTypeDict"
                  :key="opt.value"
                  :label="opt.label"
                  :value="opt.value"
                >
                  <div class="flex-center">
                    <img
                      :src="opt.iconPath"
                      class="mr5"
                      style="width: 14px; height: 14px"
                    />
                    <span>{{ opt.label }}</span>
                  </div>
                </el-option>
              </el-select>
              <el-select
                v-else-if="item.key === 'tableCase'"
                v-model="batchForm.tableCase"
                placeholder="-- 不修改 --"
                class="full-width"
                clearable
              >
                <el-option label="-- 不修改 --" :value="-1" />
                <el-option
                  v-for="dict in table_name_case"
                  :key="dict.value"
                  :label="dict.label"
                  :value="Number(dict.value)"
                />
              </el-select>
              <el-select
                v-else-if="item.key === 'dataTimeliness'"
                v-model="batchForm.dataTimeliness"
                placeholder="-- 不修改 --"
                class="full-width"
                clearable
              >
                <el-option label="-- 不修改 --" :value="-1" />
                <el-option
                  v-for="dict in dm_model_data_timeliness"
                  :key="dict.value"
                  :label="dict.label"
                  :value="String(dict.value)"
                />
              </el-select>
              <el-select
                v-else-if="item.key === 'statisticsGranularity'"
                v-model="batchForm.statisticsGranularity"
                multiple
                collapse-tags
                collapse-tags-tooltip
                placeholder="-- 不修改 --"
                class="full-width"
                clearable
              >
                <el-option
                  v-for="item in batchGranularityOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
              <BusinessEntitySelector
                v-else-if="item.key === 'entityId'"
                v-model="batchForm.entityId"
                :mode="batchForm.tableType === 'DIM' ? 'object' : 'activity'"
                :allow-created="batchForm.tableType === 'DWD'"
                :check-created="true"
                :data="batchEntities"
                :loading="options.loading.entities"
                placeholder="-- 不修改 --"
                class="full-width"
                clearable
                @change="handleBatchEntityChange"
              />
            </template>
            <template v-else-if="item.type === 'treeSelect'">
              <el-tree-select
                v-if="item.key === 'dataLayerId'"
                v-model="batchForm.dataLayerId"
                :data="[
                  { id: -1, displayName: '-- 不修改 --' },
                  ...options.dataLayerList,
                ]"
                :props="{
                  value: 'id',
                  label: 'displayName',
                  children: 'children',
                }"
                node-key="id"
                value-key="id"
                placeholder="-- 不修改 --"
                check-strictly
                filterable
                clearable
                default-expand-all
                class="full-width"
                @change="handleBatchDataLayerChange"
              />
              <DataSectionSelect
                v-else-if="item.key === 'dataSectionId'"
                v-model="batchForm.dataSectionId"
                :options="[
                  { id: -1, displayName: '-- 不修改 --' },
                  ...options.businessSections,
                ]"
                :loading="options.loading.businessSections"
                placeholder="-- 不修改 --"
                @change="handleBatchDataSectionChange"
                class="full-width"
              />
              <el-tree-select
                v-else-if="item.key === 'themeDomainId'"
                v-model="batchForm.themeDomainId"
                :data="[
                  { id: -1, displayName: '-- 不修改 --' },
                  ...batchThemeList,
                ]"
                :props="{
                  value: 'id',
                  label: 'displayName',
                  children: 'children',
                }"
                node-key="id"
                value-key="id"
                placeholder="-- 不修改 --"
                check-strictly
                filterable
                clearable
                default-expand-all
                class="full-width"
                @change="handleBatchThemeDomainChange"
              />
            </template>
          </qt-form-item>
        </template>

        <qt-form-item
          v-if="baseState.assetType === '1'"
          label="表名更新方式"
          :tip="
            batchForm.tableNameUpdateMode === 0
              ? '已自定义名称保持不变，仅更新未自定义的表名称。'
              : '将根据规则重新生成所有表的表名称，并覆盖已手动修改的名称。'
          "
        >
          <el-radio-group v-model="batchForm.tableNameUpdateMode">
            <el-radio :value="0">保留自定义表名</el-radio>
            <el-radio :value="1">按规则重新生成</el-radio>
          </el-radio-group>
        </qt-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="uiState.batchVisible = false">取 消</el-button>
          <el-button type="primary" @click="confirmBatchSetting"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="DaBatchPublish">
import {
  computed,
  getCurrentInstance,
  ref,
  onMounted,
  reactive,
  watch,
  nextTick,
} from "vue";
import { useRouter, useRoute } from "vue-router";
import { WarningFilled, InfoFilled } from "@element-plus/icons-vue";
import MetadataSelectModal from "@/views/dpp/components/metadataSelectModal.vue";
import DataSectionSelect from "@/views/dm/model/components/dataSectionSelect.vue";
import { ElMessage } from "element-plus";
import { treeDataLayer } from "@/api/dm/dataLayer/dataLayer.js";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import {
  listDataSection,
  listNamingRule,
  getDataSection,
} from "@/api/dm/dataSection/dataSection";
import {
  listDmEntity,
  listDmEntityWithModelStatus,
} from "@/api/dm/entity/entity";
import { listDmModel } from "@/api/dm/model/model";
import { batchAddDaAsset } from "@/api/da/asset/asset.js";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { getAssetTypeConfig } from "./assetTypeConfig";
import {
  formatModelName,
  generateAssetTableNames,
  findInTree,
  formatTableTypeDictWithIcon,
  getTableTypeIconPath,
} from "@/utils/dm/utils";

const tableTypeDict = computed(() =>
  formatTableTypeDictWithIcon(dm_table_type.value || [])
);
import BusinessEntitySelector from "@/views/dm/model/components/businessEntitySelector.vue";

const { proxy } = getCurrentInstance();
const router = useRouter();
const route = useRoute();
const { setRefreshNeeded } = usePageRefresh("da_asset");
const {
  dm_table_type,
  table_name_case,
  da_asset_type,
  meta_audit_status,
  mc_task_type,
  dm_model_data_timeliness,
} = proxy.useDict(
  "dm_table_type",
  "table_name_case",
  "da_asset_type",
  "meta_audit_status",
  "mc_task_type",
  "dm_model_data_timeliness"
);

const baseState = reactive({
  rows: [],
  assetType: "1",
});

const uiState = reactive({
  publishLoading: false,
  batchVisible: false,
  activeTableId: null,
});

const tableFormRef = ref(null);
const tableRef = ref(null);
const metadataSelectRef = ref(null);

const options = reactive({
  dataLayerList: [],
  themeDomainList: [],
  businessSections: [],
  themes: [],
  themeGroups: [],
  namingRules: {}, // dataSectionId -> namingRuleList
  loading: {
    layer: false,
    theme: false,
    businessSections: false,
    entities: false,
  },
});

const batchForm = reactive({
  tableNameUpdateMode: 0,
  tableType: -1,
  dataLayerId: -1,
  entityId: -1,
  businessType: null,
  tableCase: -1,
  themeDomainId: -1,
  dataTimeliness: -1,
  dataSectionId: -1,
  statisticsGranularity: [],
  businessCategoryCode: "",
});

const rowUiContext = reactive({});

const batchThemeList = ref([]);
const batchGranularityOptions = ref([]);
const batchEntities = ref([]);
const selectedRows = ref([]);

const tableForm = reactive({
  rows: computed(() => baseState.rows),
});

const hideTableIds = computed(() => {
  return baseState.rows.map((row) => row.tableId).join(",");
});

const currentConfig = computed(() => {
  return getAssetTypeConfig(baseState.assetType);
});

const tableColumns = computed(() => {
  return currentConfig.value.tableColumns;
});

const tableConfig = reactive({
  notPagination: true,
  table: {
    stripe: true,
    height: "calc(100vh - 310px)",
    onSelectionChange: (selection) => handleSelectionChange(selection),
  },
});

const formatTreeData = (list) => {
  return list.map((item) => {
    const newItem = { ...item };
    newItem.id = Number(item.id);
    const abbreviation = item.engName || item.shortName;
    newItem.displayName = abbreviation
      ? `${item.name} / ${abbreviation}`
      : item.name;
    if (item.children && item.children.length) {
      newItem.children = formatTreeData(item.children);
    }
    return newItem;
  });
};

const fetchAllOptions = () => {
  options.loading.layer = true;
  treeDataLayer({ validFlag: true })
    .then((res) => {
      const tree = res.data || res.rows || [];
      const processTree = (list) => {
        return list.map((item) => {
          const newItem = { ...item };
          newItem.id = Number(item.id);
          const abbreviation = item.engName || item.shortName;
          newItem.displayName = abbreviation
            ? `${item.name} / ${abbreviation}`
            : item.name;
          if (!item.parentId || item.parentId === 0 || item.parentId === "0") {
            newItem.disabled = true;
          }
          if (item.children && item.children.length) {
            newItem.children = processTree(item.children);
          }
          return newItem;
        });
      };
      options.dataLayerList = processTree(tree);
    })
    .finally(() => {
      options.loading.layer = false;
    });

  options.loading.theme = true;
  listThemeDomain({ pageNum: 1, pageSize: 1000, validFlag: true })
    .then((res) => {
      const tree = proxy.handleTree(
        res.data?.rows || res.data || res.rows || [],
        "id",
        "parentId"
      );
      options.themeDomainList = formatTreeData(tree);
    })
    .finally(() => {
      options.loading.theme = false;
    });

  options.loading.businessSections = true;
  listDataSection({ pageNum: 1, pageSize: 1000, validFlag: true })
    .then((res) => {
      const list = res.data?.rows || res.data || res.rows || [];
      options.businessSections = formatTreeData(list);
    })
    .finally(() => {
      options.loading.businessSections = false;
    });
};

const fetchNamingRules = async (
  dataSectionId,
  tableType = null,
  businessType = null
) => {
  if (!dataSectionId) return;

  // 定义类型映射 (1:维度, 2:事实-流程, 3:事实-业务, 4:汇总)
  const typeMap = { DIM: 1, DWS: 4 };
  let targetType = null;
  if (tableType) {
    if (tableType === "DWD") {
      if (String(businessType) === "1") {
        targetType = 3;
      } else if (String(businessType) === "2") {
        targetType = 2;
      }
    } else {
      targetType = typeMap[tableType];
    }
  }

  try {
    const res = await listNamingRule({
      dataSectionId: dataSectionId,
      type: targetType || undefined,
    });
    const newRules = res.data?.rows || res.rows || [];

    // 覆盖缓存，而不是合并
    options.namingRules[dataSectionId] = newRules;
  } catch (error) {
    console.error("获取命名规则失败:", error);
  }
};

const fetchGranularityOptions = async (themeDomainId, targetRow = null) => {
  if (!themeDomainId) {
    if (targetRow) {
      if (!rowUiContext[targetRow.tableId])
        rowUiContext[targetRow.tableId] = {};
      rowUiContext[targetRow.tableId].granularityOptions = [];
    } else {
      batchGranularityOptions.value = [];
    }
    return;
  }
  try {
    const res = await listDmEntity({
      pageNum: 1,
      pageSize: 1000,
      themeDomainId: themeDomainId,
      entityType: "1",
      objType: "1",
      validFlag: true,
      orderByColumn: "create_time",
      isAsc: "descending",
    });
    const rows = res.data?.rows || res.data || res.rows || [];
    const opts = rows.map((item) => ({
      ...item,
      label: item.name,
      value: item.id,
    }));

    if (targetRow) {
      if (!rowUiContext[targetRow.tableId])
        rowUiContext[targetRow.tableId] = {};
      rowUiContext[targetRow.tableId].granularityOptions = opts;
    } else {
      batchGranularityOptions.value = opts;
    }
  } catch (error) {
    console.error("获取统计粒度失败:", error);
  }
};

const entityLoadingCount = ref(0);
const fetchEntityOptions = async (
  themeDomainId,
  tableType,
  targetRow = null,
  dataSectionId = null
) => {
  const isDIM = tableType === "DIM";
  if ((!isDIM && !themeDomainId) || !tableType) {
    if (targetRow) {
      if (!rowUiContext[targetRow.tableId])
        rowUiContext[targetRow.tableId] = { themes: [], entityOptions: [] };
      rowUiContext[targetRow.tableId].entityOptions = [];
    } else {
      batchEntities.value = [];
    }
    return;
  }

  entityLoadingCount.value++;
  options.loading.entities = true;
  try {
    const isDIM = tableType === "DIM";
    const themeId = themeDomainId ? Number(themeDomainId) : undefined;
    // 业务板块过滤可选，如果传入了就用，没传就不传给后端，避免由于板块匹配逻辑导致的空结果
    const sectionId =
      dataSectionId && dataSectionId !== -1 ? Number(dataSectionId) : undefined;

    const entityRes = await listDmEntityWithModelStatus({
      pageNum: 1,
      pageSize: 1000,
      dataSectionId: sectionId,
      themeDomainId: themeId,
      entityType: isDIM ? "1" : "2",
      validFlag: true,
    });

    const getRows = (res) => {
      if (!res) return [];
      const data = res.data || res;
      if (Array.isArray(data)) return data;
      if (data && typeof data === "object") {
        return (
          data.rows || data.list || (Array.isArray(data.data) ? data.data : [])
        );
      }
      return [];
    };

    const entityRows = getRows(entityRes);

    const opts = entityRows.map((item) => ({
      ...item,
      value: Number(item.id),
      name: item.name || item.chineseName || "",
      label: item.engName ? `${item.name}（${item.engName}）` : item.name,
      objType: String(item.objType || "1"),
      businessType: String(item.businessType || "1"),
      entityType: String(item.entityType || (isDIM ? "1" : "2")),
      hasCreatedModel: !!item.hasCreatedModel,
      dimensionCreated: !!item.hasCreatedModel,
      factCreated: !!item.hasCreatedModel,
    }));

    if (targetRow) {
      if (!rowUiContext[targetRow.tableId]) {
        rowUiContext[targetRow.tableId] = { themes: [], entityOptions: [] };
      }
      rowUiContext[targetRow.tableId].entityOptions = opts;
    } else {
      batchEntities.value = opts;
    }
  } catch (error) {
    console.error("获取业务实体失败:", error);
  } finally {
    entityLoadingCount.value--;
    if (entityLoadingCount.value <= 0) {
      options.loading.entities = false;
      entityLoadingCount.value = 0;
    }
  }
};

const handleTableNameInput = (row) => {
  row.isCustomized = true;
  const context = {
    namingRules: options.namingRules[row.dataSectionId] || [],
    businessSections: options.businessSections,
    themeList: rowUiContext[row.tableId]?.themes || [],
    entityOptions: rowUiContext[row.tableId]?.entityOptions || [],
    granularityOptions: rowUiContext[row.tableId]?.granularityOptions || [],
    timelinessDict: dm_model_data_timeliness.value || [],
    tableTypeDict: dm_table_type.value || [],
  };
  row.sourceTableName = extractBaseTableName(row, context);
};

const getRowPrefix = (row) => {
  if (row.dataLayerId) {
    const layer = findInTree(options.dataLayerList, row.dataLayerId);
    if (layer && layer.prefixName) {
      return layer.prefixName;
    }
  }
  const context = {
    namingRules: options.namingRules[row.dataSectionId] || [],
  };
  const ruleTypeMap = {
    DIM: 1,
    DWD: String(row.businessType) === "1" ? 3 : 2,
    DWS: 4,
  };
  const ruleType = ruleTypeMap[row.tableType];
  const rule =
    context.namingRules.find((r) => Number(r.type) === ruleType) ||
    context.namingRules[0];

  if (rule?.tableNamePrefix) {
    return rule.tableNamePrefix.endsWith("_")
      ? rule.tableNamePrefix
      : rule.tableNamePrefix + "_";
  }
  const map = {
    ODS: "ods_",
    ADS: "ads_",
    DIM: "dim_",
    DWD: "dwd_",
    DWS: "dws_",
  };
  return map[row.tableType] || "";
};

const getRowPrefixFormatted = (row) => {
  let pref = getRowPrefix(row);
  return String(row.tableCase) === "1"
    ? pref.toUpperCase()
    : pref.toLowerCase();
};

const getTableNameSuffix = (row) => {
  let full = row.tableName || "";
  let pref = getRowPrefix(row);
  if (pref && full.toLowerCase().startsWith(pref.toLowerCase())) {
    return full.substring(pref.length);
  }
  return full;
};

const setTableNameSuffix = (row, val) => {
  row.isCustomized = true;
  let pref = getRowPrefix(row);
  if (String(row.tableCase) === "1") {
    val = val.toUpperCase();
    pref = pref.toUpperCase();
  } else {
    val = val.toLowerCase();
    pref = pref.toLowerCase();
  }
  row.tableName = pref + val;
};

const generateModelNames = (row, force = false, isBatchKeepCustom = false) => {
  // 更新 Code 映射
  const biz = findInTree(options.businessSections, row.dataSectionId);
  row.businessCategoryCode = biz?.code || "";
  const theme = findInTree(
    rowUiContext[row.tableId]?.themes || [],
    row.themeDomainId
  );
  row.themeDomainCode = theme ? theme.code : "";

  // 处理事实维度表是否拼接主题域 (如果 themeDomainFlag 为 0, 则清空 themeDomainCode, 生成表名时不拼接主题域)
  if (
    biz &&
    biz.themeDomainFlag === 0 &&
    (row.tableType === "DIM" ||
      row.tableType === "DWD" ||
      row.tableType === "DWS")
  ) {
    row.themeDomainCode = "";
  } else if (biz && biz.themeDomainFlag === 1 && theme) {
    row.themeDomainCode = theme.code;
  }

  if (!row.tableType) return;

  const context = {
    namingRules: options.namingRules[row.dataSectionId] || [],
    businessSections: options.businessSections,
    themeList: rowUiContext[row.tableId]?.themes || [],
    entityOptions: rowUiContext[row.tableId]?.entityOptions || [],
    granularityOptions: rowUiContext[row.tableId]?.granularityOptions || [],
    timelinessDict: dm_model_data_timeliness.value || [],
    tableTypeDict: dm_table_type.value || [],
  };

  if (!row.sourceTableName && row.tableName) {
    row.sourceTableName = extractBaseTableName(row, context);
  }

  const { tableName, chineseName } = generateAssetTableNames(row, context);

  if (!isBatchKeepCustom || !row.tableName || !row.name) {
    if (force || !row.isCustomized || !row.tableName || !row.name) {
      row.tableName = tableName || row.tableName;
      row.name = chineseName || row.name;
      if (force) {
        row.isCustomized = false;
      }
    }
  }

  const newPref = getRowPrefix(row);
  if (
    row.isCustomized &&
    row.tableName &&
    row._lastPrefix !== undefined &&
    row._lastPrefix !== newPref
  ) {
    let full = row.tableName;
    let isUpper = String(row.tableCase) === "1";
    let formattedOld = isUpper
      ? (row._lastPrefix || "").toUpperCase()
      : (row._lastPrefix || "").toLowerCase();
    let formattedNew = isUpper
      ? (newPref || "").toUpperCase()
      : (newPref || "").toLowerCase();

    if (formattedOld && full.startsWith(formattedOld)) {
      row.tableName = formattedNew + full.substring(formattedOld.length);
    } else if (formattedNew && !full.startsWith(formattedNew)) {
      row.tableName = formattedNew + full;
    }
  }
  row._lastPrefix = newPref;

  // 特殊逻辑处理：ODS/ADS 清除其他字段
  // ODS 保留 dataLayerId，保证与表类型联动的数仓分层不被清空
  if (row.tableType === "ODS") {
    row.dataSectionId = null;
    row.themeDomainId = null;
    row.dataTimeliness = null;
    row.statisticsGranularity = [];
  } else if (row.tableType === "ADS") {
    row.dataSectionId = null;
    row.themeDomainId = null;
    row.entityId = null;
    row.dataTimeliness = null;
    row.statisticsGranularity = [];
  }
};

const handleDataSectionChange = async (val, row) => {
  row.themeDomainId = null;
  row.statisticsGranularity = [];
  row.entityId = null;
  row.businessType = null; // 清除业务类型
  row.dataTimeliness = null; // 清空数据时效
  if (!rowUiContext[row.tableId]) {
    rowUiContext[row.tableId] = {
      themes: [],
      granularityOptions: [],
      entityOptions: [],
    };
  }
  if (val) {
    // 获取业务板块详情
    try {
      const res = await getDataSection(val);
      const bizData = res.data || res;
      if (bizData) {
        row.businessCategoryCode = bizData.code || "";
        // 覆盖 options.businessSections 中的板块信息，保留其他板块
        const bizIndex = options.businessSections.findIndex(
          (b) => b.id === val
        );
        if (bizIndex > -1) {
          options.businessSections[bizIndex] = {
            ...options.businessSections[bizIndex],
            ...bizData,
            displayName: options.businessSections[bizIndex].displayName,
          };
        }
      }
    } catch (error) {
      console.error("获取业务板块详情失败:", error);
    }

    await fetchNamingRules(val, row.tableType || "DWD", row.businessType);
    try {
      const res = await listThemeDomain({
        dataSectionId: val,
        validFlag: true,
      });
      const tree = proxy.handleTree(
        res.data?.rows || res.data || res.rows || [],
        "id",
        "parentId"
      );
      rowUiContext[row.tableId].themes = formatTreeData(tree);
      rowUiContext[row.tableId].entityOptions = [];
    } catch (error) {
      console.error("获取主题域失败:", error);
    }

    if (row.tableType === "DIM") {
      fetchEntityOptions(null, row.tableType, row, val);
    }

    // 参考汇总逻辑表逻辑：获取命名规则后，如果已经选了时效，则重新触发以更新表名后缀
    if (row.dataTimeliness) {
      handleTimelinessChange(row.dataTimeliness, row);
    }
  } else {
    rowUiContext[row.tableId].themes = [];
    rowUiContext[row.tableId].granularityOptions = [];
    rowUiContext[row.tableId].entityOptions = [];
    row.businessCategoryCode = "";
  }
  generateModelNames(row, true);
};

const handleTableTypeChange = async (row) => {
  row.dataLayerId = null;
  row.dataSectionId = null;
  row.themeDomainId = null;
  row.themeDomainCode = "";
  row.statisticsGranularity = [];
  row.entityId = null;
  row.businessType = null;
  row.dataTimeliness = null;

  if (rowUiContext[row.tableId]) {
    rowUiContext[row.tableId].granularityOptions = [];
    rowUiContext[row.tableId].entityOptions = [];
  }
  // 表类型与数仓分层联动
  if (row.tableType) {
    const layer = findLayerByType(row.tableType, options.dataLayerList);
    if (layer) {
      row.dataLayerId = layer.id;
    }
  }
  if (row.dataSectionId) {
    try {
      await fetchNamingRules(
        row.dataSectionId,
        row.tableType,
        row.businessType
      );
      if (row.dataTimeliness) {
        handleTimelinessChange(row.dataTimeliness, row);
      }
    } catch (error) {
      console.error("获取命名规则失败:", error);
    }
  }
  generateModelNames(row, true);
};

const handleDataLayerChange = (val, row) => {
  // 数仓分层与表类型联动
  if (val) {
    const layer = findInTree(options.dataLayerList, val);
    if (layer) {
      const type = findTypeByLayer(layer);
      if (type) {
        if (row.tableType !== type) {
          row.tableType = type;
          row.themeDomainId = null;
          row.themeDomainCode = "";
          row.statisticsGranularity = [];
          row.entityId = null;
          if (rowUiContext[row.tableId]) {
            rowUiContext[row.tableId].granularityOptions = [];
            rowUiContext[row.tableId].entityOptions = [];
          }
          if (type === "DIM" && row.dataSectionId) {
            fetchEntityOptions(null, type, row, row.dataSectionId);
          }
        }
      }
    }
  }
  generateModelNames(row, true);
};

const listLocalData = () => {
  return Promise.resolve({
    data: baseState.rows,
    total: baseState.rows.length,
  });
};

const handleThemeDomainChange = (val, row) => {
  row.themeDomainCode = "";
  row.statisticsGranularity = [];
  row.entityId = null;
  if (val) {
    const theme = findInTree(
      rowUiContext[row.tableId]?.themes || options.themeDomainList,
      val
    );
    row.themeDomainCode = theme ? theme.code : "";
    if (row.tableType === "DWS") {
      fetchGranularityOptions(val, row);
    } else if (row.tableType === "DIM" || row.tableType === "DWD") {
      fetchEntityOptions(val, row.tableType, row, row.dataSectionId);
    }
  } else {
    if (rowUiContext[row.tableId]) {
      rowUiContext[row.tableId].granularityOptions = [];
      rowUiContext[row.tableId].entityOptions = [];
    }
  }
  generateModelNames(row, true);
};

const handleEntityChange = async (val, item, row) => {
  // 记录实体选择状态，后续可能用于控制禁用逻辑
  if (val) {
    row._entitySelected = true;
  }
  if (item) {
    // 设置业务类型，用于后续命名规则匹配
    row.businessType = item.businessType ? String(item.businessType) : null;

    // 如果实体自带了板块和主题，且当前行未设置，则自动回填
    if (item.dataSectionId && !row.dataSectionId) {
      row.dataSectionId = item.dataSectionId;
      await handleDataSectionChange(item.dataSectionId, row);
    } else if (row.dataSectionId) {
      // 触发业务板块 change 事件以获取板块的详情信息（覆盖板块的详情信息）
      await fetchNamingRules(
        row.dataSectionId,
        row.tableType,
        row.businessType
      );
    }

    if (item.themeDomainId && !row.themeDomainId) {
      row.themeDomainId = item.themeDomainId;
      row.themeDomainCode = item.themeDomainCode || "";
    }

    // 如果是 DWD 类型，且业务类型发生变化，重新拉取命名规则
    if (row.tableType === "DWD" && row.dataSectionId) {
      if (row.dataTimeliness) {
        handleTimelinessChange(row.dataTimeliness, row);
      }
    }
  } else {
    row.businessType = null;
  }
  generateModelNames(row, true);
};

const findLayerByType = (type, tree) => {
  for (const node of tree) {
    const name = (node.engName || node.shortName || "").toUpperCase();
    if (name.includes(type.toUpperCase())) return node;
    if (node.children) {
      const result = findLayerByType(type, node.children);
      if (result) return result;
    }
  }
  return null;
};

const findTypeByLayer = (layer) => {
  const name = (layer.engName || layer.shortName || "").toUpperCase();
  const types = ["ODS", "DIM", "DWD", "DWS", "ADS"];
  return types.find((t) => name.includes(t)) || null;
};

const handleGranularityChange = (val, row) => {
  generateModelNames(row, true);
};

const handleTimelinessChange = (val, row) => {
  generateModelNames(row, true);
};

const handleTableCaseChange = (val, row) => {
  generateModelNames(row, true);
};

watch(
  () => baseState.rows.length,
  () => {
    tableRef.value?.resetQuery();
  }
);

const handleAssetTypeChange = () => {
  baseState.rows = [];
  Object.keys(rowUiContext).forEach((key) => {
    delete rowUiContext[key];
  });
  selectedRows.value = [];
};

const handleOpenMetadataSelect = (row = null) => {
  uiState.activeTableId = row?.tableId || null;
  metadataSelectRef.value.show();
};

const handleOpenBatchSetting = () => {
  batchForm.tableNameUpdateMode = 0;
  batchForm.tableType = -1;
  batchForm.dataLayerId = -1;
  batchForm.tableCase = -1;
  batchForm.themeDomainId = -1;
  batchForm.dataTimeliness = -1;
  batchForm.dataSectionId = -1;
  batchForm.entityId = -1;
  batchForm.businessType = null;
  batchForm.businessCategoryCode = "";
  batchForm.statisticsGranularity = [];

  batchThemeList.value = [];
  batchGranularityOptions.value = [];
  batchEntities.value = [];

  uiState.batchVisible = true;
};

const handleSelectionChange = (selection) => {
  selectedRows.value = selection;
};

const handleDeleteRow = (row) => {
  const index = baseState.rows.findIndex((r) => r.tableId === row.tableId);
  if (index > -1) {
    baseState.rows.splice(index, 1);
    selectedRows.value = selectedRows.value.filter(
      (s) => s.tableId !== row.tableId
    );
    delete rowUiContext[row.tableId];
  }
};

const handleBatchTableTypeChange = async (val) => {
  batchForm.dataLayerId = -1;
  batchForm.dataSectionId = -1;
  batchForm.themeDomainId = -1;
  batchForm.statisticsGranularity = [];
  batchForm.entityId = -1;
  batchForm.dataTimeliness = -1;

  if (batchForm.dataSectionId !== -1) {
    await fetchNamingRules(batchForm.dataSectionId, val !== -1 ? val : null);
  }

  // 批量设置联动：表类型与数仓分层
  if (val && val !== -1) {
    const layer = findLayerByType(val, options.dataLayerList);
    if (layer) {
      batchForm.dataLayerId = layer.id;
    }
  }

  batchGranularityOptions.value = [];
  batchEntities.value = [];
};

const handleBatchDataLayerChange = (val) => {
  if (val && val !== -1) {
    const layer = findInTree(options.dataLayerList, val);
    if (layer) {
      const type = findTypeByLayer(layer);
      if (type) {
        batchForm.tableType = type;
        if (type !== "DWS") {
          batchForm.statisticsGranularity = [];
        }
        if (type === "DIM" && batchForm.dataSectionId !== -1) {
          fetchEntityOptions(null, type, null, batchForm.dataSectionId);
        }
      }
    }
  }
};

const handleBatchDataSectionChange = async (val) => {
  batchForm.themeDomainId = -1;
  batchForm.statisticsGranularity = [];
  batchForm.entityId = -1;
  batchForm.dataTimeliness = -1;
  if (val && val !== -1) {
    // 获取业务板块详情
    try {
      const res = await getDataSection(val);
      const bizData = res.data || res;
      if (bizData) {
        batchForm.businessCategoryCode = bizData.code || "";
        // 覆盖 options.businessSections 中的板块信息，保留其他板块
        const bizIndex = options.businessSections.findIndex(
          (b) => b.id === val
        );
        if (bizIndex > -1) {
          options.businessSections[bizIndex] = {
            ...options.businessSections[bizIndex],
            ...bizData,
            displayName: options.businessSections[bizIndex].displayName,
          };
        }
      }
    } catch (error) {
      console.error("获取业务板块详情失败:", error);
    }

    await fetchNamingRules(
      val,
      batchForm.tableType !== -1 ? batchForm.tableType : "",
      batchForm.businessType
    );
    try {
      const res = await listThemeDomain({
        dataSectionId: val,
        validFlag: true,
      });
      const tree = proxy.handleTree(
        res.data?.rows || res.data || res.rows || [],
        "id",
        "parentId"
      );
      batchThemeList.value = formatTreeData(tree);
    } catch (error) {
      console.error("获取主题域失败:", error);
    }

    if (batchForm.tableType === "DIM") {
      fetchEntityOptions(null, batchForm.tableType, null, val);
    }
  } else {
    batchThemeList.value = [];
  }
};

const handleBatchThemeDomainChange = (val) => {
  batchForm.statisticsGranularity = [];
  batchForm.entityId = -1;
  if (val && val !== -1) {
    if (batchForm.tableType === "DWS") {
      fetchGranularityOptions(val);
    } else if (batchForm.tableType === "DIM" || batchForm.tableType === "DWD") {
      fetchEntityOptions(
        val,
        batchForm.tableType,
        null,
        batchForm.dataSectionId !== -1 ? batchForm.dataSectionId : null
      );
    }
  } else {
    batchGranularityOptions.value = [];
    batchEntities.value = [];
  }
};

const handleBatchEntityChange = async (val, item) => {
  if (item) {
    batchForm.businessType = item.businessType
      ? String(item.businessType)
      : null;
    if (batchForm.dataSectionId !== -1) {
      await fetchNamingRules(
        batchForm.dataSectionId,
        batchForm.tableType !== -1 ? batchForm.tableType : null,
        batchForm.businessType
      );
    }
  } else {
    batchForm.businessType = null;
  }
};

const confirmBatchSetting = async () => {
  for (const row of selectedRows.value) {
    if (!rowUiContext[row.tableId]) {
      rowUiContext[row.tableId] = {
        themes: [],
        granularityOptions: [],
        entityOptions: [],
      };
    }

    if (batchForm.tableType !== -1) {
      row.tableType = batchForm.tableType;
      if (row.tableType !== "DWS") {
        row.statisticsGranularity = [];
      }
      if (row.tableType !== "DIM" && row.tableType !== "DWD") {
        row.entityId = null;
        row.businessType = null;
      }
    }
    if (batchForm.dataLayerId !== -1) row.dataLayerId = batchForm.dataLayerId;
    if (batchForm.tableCase !== -1) row.tableCase = batchForm.tableCase;
    if (batchForm.dataTimeliness !== -1)
      row.dataTimeliness = batchForm.dataTimeliness;

    // 1. 处理业务板块更新
    if (batchForm.dataSectionId !== -1) {
      row.dataSectionId = batchForm.dataSectionId;
      row.businessCategoryCode = batchForm.businessCategoryCode;
      // 同步主题域列表
      rowUiContext[row.tableId].themes = JSON.parse(
        JSON.stringify(batchThemeList.value)
      );

      // 如果板块变了但主题没变（batchForm.themeDomainId === -1），需要清空主题及其关联项
      if (batchForm.themeDomainId === -1) {
        row.themeDomainId = null;
        row.themeDomainCode = "";
        row.statisticsGranularity = [];
        row.entityId = null;
        row.businessType = null;
        rowUiContext[row.tableId].granularityOptions = [];
        rowUiContext[row.tableId].entityOptions = [];
      }
    }

    // 2. 处理主题域更新
    if (batchForm.themeDomainId !== -1) {
      row.themeDomainId = batchForm.themeDomainId;
      const theme = findInTree(batchThemeList.value, batchForm.themeDomainId);
      row.themeDomainCode = theme ? theme.code : "";

      // 只要主题域有值，就同步下拉选项 context，确保行内下拉有值
      rowUiContext[row.tableId].granularityOptions = JSON.parse(
        JSON.stringify(batchGranularityOptions.value)
      );
      rowUiContext[row.tableId].entityOptions = JSON.parse(
        JSON.stringify(batchEntities.value)
      );

      // 如果主题变了但具体值没变，清空具体值
      if (batchForm.statisticsGranularity.length === 0) {
        row.statisticsGranularity = [];
      }
      if (batchForm.entityId === -1) {
        row.entityId = null;
        row.businessType = null;
      }
    }

    // 3. 处理具体业务实体和统计粒度的赋值
    if (batchForm.statisticsGranularity.length > 0) {
      row.statisticsGranularity = [...batchForm.statisticsGranularity];
    }
    if (batchForm.entityId !== -1) {
      row.entityId = batchForm.entityId;
      row.businessType = batchForm.businessType;
    }

    generateModelNames(
      row,
      batchForm.tableNameUpdateMode === 1,
      batchForm.tableNameUpdateMode === 0
    );
  }
  uiState.batchVisible = false;
};

async function confirmPublish() {
  if (!baseState.rows.length) {
    proxy.$modal.msgWarning("请先选择元数据");
    return;
  }

  try {
    await tableFormRef.value.validate();
  } catch (error) {
    proxy.$modal.msgWarning("请检查并完善必填信息");
    return;
  }

  uiState.publishLoading = true;
  try {
    const config = getAssetTypeConfig(baseState.assetType);
    const requestData = baseState.rows.map((row) => {
      return config.submitData(row, baseState.assetType);
    });

    await batchAddDaAsset(requestData, { assetMap: true });
    proxy.$modal.msgSuccess("注册成功");
    setRefreshNeeded();
    router.back();
  } catch (error) {
    console.error("注册失败:", error);
  } finally {
    uiState.publishLoading = false;
  }
}

const handleMetadataConfirm = (tables) => {
  if (!tables || !Array.isArray(tables) || tables.length === 0) return;

  const config = getAssetTypeConfig(baseState.assetType);
  const newRows = tables.map((table) => {
    const row = config.rowInit(table);
    if (row.fileName) {
      const nameWithoutExt = row.fileName.replace(/\.[^/.]+$/, "");
      row.name = nameWithoutExt;
    }
    if (row.fileType) {
      row.fileType = row.fileType.toUpperCase();
    }
    return row;
  });

  if (uiState.activeTableId) {
    const index = baseState.rows.findIndex(
      (r) => r.tableId === uiState.activeTableId
    );
    if (index > -1) {
      baseState.rows.splice(index, 1, ...newRows);
      delete rowUiContext[uiState.activeTableId];
      ElMessage.success("元数据已更新");
      uiState.activeTableId = null;
      return;
    }
  }
  baseState.rows.push(...newRows);
};

function goBack() {
  router.back();
}

onMounted(() => {
  if (route.query.type) {
    baseState.assetType = route.query.type;
  }
  fetchAllOptions();
});
</script>

<style lang="scss" scoped >
:deep(.hint-div) {
  margin: 0 auto 10px auto !important;
  width: 100% !important;
  max-width: 100% !important;
  box-sizing: border-box !important;
}

.title-wrap {
  flex-wrap: wrap;
}

.h2-titles {
  white-space: nowrap;
}

.asset-hint {
  display: flex;
  align-items: center;
  font-size: var(--qt-font-size-base);
  line-height: 22px;
  font-family: Microsoft YaHei-Regular;
  color: #888;
  height: 32px;
  margin-left: calc(0px - var(--qt-space-5));
  .desc-icon {
    margin-right: 3px;
    height: 16px;
    width: 16px;
    color: #888;
  }
}

.api-cell {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
}

.custom-card {
  width: 100%;
  padding: 0px var(--qt-space-5);
  background: var(--qt-surface-background);
  box-sizing: border-box;
  margin-bottom: 15px;
  display: flex;
  align-items: center;
  gap: var(--qt-space-5);

  .asset-type-select {
    display: flex;
    align-items: center;
    .label {
      font-weight: var(--qt-font-weight-bold);
      font-size: var(--qt-font-size-base);
      color: var(--qt-text-regular);
    }
  }
}

.pagecont-top {
  position: relative;
  padding-bottom: 80px;
}

.button-style {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: var(--qt-space-5) 35px var(--qt-space-5) 0px;
  background: var(--qt-surface-background);
  text-align: right;
  z-index: 10;
  border-top: 1px solid #f0f2f5;
}

.flex-between-center {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.flex-items-center {
  display: flex;
  align-items: center;
}
.no-mb {
  margin-bottom: 0 !important;
}

.main {
  background-color: var(--qt-surface-background);
  overflow: hidden;

  :deep(.qt-table) {
    height: 100%;
    display: flex;
    flex-direction: column;

    .qt-table--main {
      flex: 1;
      overflow: hidden;
    }
  }
}

.full-width {
  width: 100%;
}

.gap20 {
  gap: var(--qt-space-5);
}

.asset-label {
  font-weight: var(--qt-font-weight-bold);
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-regular);
}

.w250 {
  width: 250px;
}

.w300 {
  width: 300px;
}

.m0 {
  margin: 0;
}

.emptyBg {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: var(--qt-text-secondary);
  font-size: var(--qt-font-size-base);
  img {
    width: 280px;
    margin-bottom: 10px;
  }
}

:deep(.emptyBg) {
  @extend .emptyBg;
}
</style>
