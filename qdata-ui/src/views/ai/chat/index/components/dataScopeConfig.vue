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
  <div class="data-scope-config app-container" ref="app-container">
    <!-- 1. Current data range display (Summary Bar) -->
    <div class="summary-bar">
      <div class="summary-left-col">
        <div class="title-info">
          <img src="@/assets/modules/ai/icons/icon-brand-gpt-new.svg" class="robot-icon" />
          <span class="title">{{ title || td('ai.chat.newChat') }}</span>
        </div>
      </div>
      <div class="summary-middle-col">
        <!-- Dimension table quantity display -->
        <el-tooltip
          v-if="dimensionTableNames?.length"
          effect="light"
          placement="top"
        >
          <template #content>
            <div
              v-for="name in dimensionTableNames"
              :key="name"
              style="margin: var(--qt-space-1) 0"
            >
              {{
                mergedTableCommentMap[name]
                  ? `${name}(${mergedTableCommentMap[name]})`
                  : name
              }}
            </div>
          </template>
          <div class="dim-tag" @click="showConfig = !showConfig">
            {{ td('ai.chat.dimensionTablesCount', { count: dimensionTableNames.length }) }}
          </div>
        </el-tooltip>

        <el-form inline :disabled="disabled" class="summary-form">
          <el-form-item :label="td('ai.chat.dataScope')" required>
            <el-input
              :model-value="
                factTableName
                  ? factTableComment
                    ? `${factTableName}(${factTableComment})`
                    : factTableName
                  : ''
              "
              readonly
              :placeholder="td('ai.chat.configureDataScope')"
              class="scope-input"
              :class="{ active: showConfig }"
              @click="showConfig = !showConfig"
            >
              <template #suffix>
                <el-icon class="arrow-icon">
                  <component :is="showConfig ? ArrowUp : ArrowDown" />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
        </el-form>

        <!-- External button slot (clear/scroll up/down, etc.) -->
        <div class="extra-slot">
          <slot name="extra"></slot>
        </div>
      </div>
    </div>

    <!-- 2. Configuration panel (3-step selection) -->
    <el-collapse-transition>
      <div class="config-panel" v-show="showConfig">
        <el-form
          class="steps-container"
          :disabled="disabled"
          label-width="auto"
        >
          <!-- Step 1: Data source -->
          <el-form-item :label="td('ai.chat.dataSource')" required>
            <DatasourceList
              v-model="internalDatasourceId"
              :disabled="disabled"
              :placeholder="td('ai.chat.selectDataSource')"
              filterable
              @change="onDatasourceChange"
              flag="daQuality"
              class="config-select"
            />
          </el-form-item>

          <!-- Step 2: Fact table -->
          <el-form-item :label="td('ai.chat.factTable')" required>
            <el-select
              v-model="internalFactTableName"
              :disabled="disabled"
              filterable
              remote
              remote-show-suffix
              :remote-method="remoteSearchFactTables"
              :loading="factTableLoading"
              @visible-change="handleFactTableSelectVisible"
              :placeholder="td('ai.chat.selectFactTable')"
              @change="onFactTableChange"
              class="config-select"
            >
              <el-option
                v-for="item in factTableOptions"
                :key="item.tableName"
                :label="
                  item.tableComment
                    ? `${item.tableName}(${item.tableComment})`
                    : item.tableName
                "
                :value="item.tableName"
              />
            </el-select>
          </el-form-item>

          <!-- Step 3: Related dimension table -->
          <el-form-item :label="td('ai.chat.dimensionTable')" required>
            <el-select
              v-model="internalDimensionTableNames"
              :disabled="disabled"
              filterable
              remote
              remote-show-suffix
              multiple
              collapse-tags
              collapse-tags-tooltip
              :remote-method="remoteSearchDimensionTables"
              :loading="dimensionTableLoading"
              @visible-change="handleDimensionTableSelectVisible"
              :placeholder="td('ai.chat.selectDimensionTable')"
              @change="onDimensionTableChange"
              class="config-select"
            >
              <el-option
                v-for="item in dimensionTableOptions"
                :key="item.tableName"
                :label="
                  item.tableComment
                    ? `${item.tableName}(${item.tableComment})`
                    : item.tableName
                "
                :value="item.tableName"
              />
            </el-select>
          </el-form-item>
        </el-form>

        <div class="panel-footer">
          <el-button
            v-if="!disabled"
            type="primary"
            @click="handleConfirm"
            :disabled="
              !internalDatasourceId ||
              !internalFactTableName ||
              !internalDimensionTableNames?.length
            "
          >
            {{ td('ai.chat.confirmScopeAndStart') }}
          </el-button>
          <el-button
            v-if="
              joinConditionMatchFlag === false ||
              joinConditionMatchFlag === 0 ||
              joinConditionMatchFlag === null
            "
            type="primary"
            plain
            @click="openAssociationDialog(conversationId)"
          >
            {{ td('ai.chat.setAssociation') }}
          </el-button>
        </div>
      </div>
    </el-collapse-transition>

    <!-- 3. Set up the association pop-up window -->
    <el-dialog
      v-model="associationVisible"
      :title="td('ai.chat.setAssociationTitle')"
      width="1200px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
      @closed="handleCloseAssociationDialog"
    >
      <qt-wrap
        :table-ref="associationTableRef"
        :config="{ fullContent: false, actions: { show: false } }"
      >
        <qt-table v-bind="associationTableStore" ref="associationTableRef">
          <template #selectedDimensionTable="scope">
            <el-select
              v-model="scope.row.selectedDimensionTable"
              :placeholder="td('ai.chat.selectDimensionTableName')"
              clearable
              @change="onRowDimensionTableChange(scope.row)"
              style="width: 100%"
            >
              <el-option
                v-for="name in internalDimensionTableNames"
                :key="name"
                :label="
                  mergedTableCommentMap[name]
                    ? `${name}(${mergedTableCommentMap[name]})`
                    : name
                "
                :value="name"
              />
            </el-select>
          </template>
          <template #selectedDimensionColumn="scope">
            <el-select
              v-model="scope.row.selectedDimensionColumn"
              :placeholder="td('ai.chat.selectDimensionColumn')"
              clearable
              :disabled="!scope.row.selectedDimensionTable"
              style="width: 100%"
              :class="{
                'is-error':
                  scope.row.selectedDimensionTable &&
                  !scope.row.selectedDimensionColumn,
              }"
            >
              <el-option
                v-for="col in dimensionTableColumnsMap[
                  scope.row.selectedDimensionTable
                ] || []"
                :key="col.columnName"
                :label="
                  col.columnComment
                    ? `${col.columnName}(${col.columnComment})`
                    : col.columnName
                "
                :value="col.columnName"
              />
            </el-select>
          </template>
        </qt-table>
      </qt-wrap>
      <template #footer>
        <div class="dialog-footer">
          <el-button size="default" @click="associationVisible = false">{{ td('common.button.cancel') }}</el-button>
          <el-button
            type="primary"
            size="default"
            @click="handleSaveAssociations"
            :loading="savingAssociations"
          >
            {{ td('common.button.confirm') }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, computed, nextTick } from "vue";

import { Coin, ArrowDown, ArrowUp, Setting } from "@element-plus/icons-vue";

import DatasourceList from "@/components/QtDatasource/List.vue";
import {
  getTablesByDataSourceId,
  getColumnByAssetId,
} from "@/api/dpp/task/index.js";
import { ChatConversationApi } from "@/api/ai/chat/conversation/index.js";

import { ElMessage, ElMessageBox } from "element-plus";

import useDefaultLang from "@/composables/useDefaultLang.js";

const { td } = useDefaultLang();
const props = defineProps({
  title: {
    type: String,
    default: '',
  },
  datasourceId: {
    type: [String, Number],
    default: "",
  },
  factTableName: {
    type: String,
    default: "",
  },
  factTableComment: {
    type: String,
    default: "",
  },
  dimensionTableNames: {
    type: Array,
    default: () => [],
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  initialShowConfig: {
    type: Boolean,
    default: false,
  },
  joinConditionMatchFlag: {
    type: [Boolean, Number, Object],
    default: true, // true or 1: no matching required, false or 0: matching required
  },
  conversationId: {
    type: [String, Number],
    default: null,
  },
  tableCommentMap: {
    type: Object,
    default: () => ({}),
  },
});

const emit = defineEmits([
  "update:datasourceId",
  "update:factTableName",
  "update:factTableComment",
  "update:dimensionTableNames",
  "confirm",
  "confirmAssociations",
  "open-association-dialog",
]);

const handleOpenAssociationConfirm = (conversationId) => {
  // If it is an event object, ignore it and use the incoming conversationId first, then the conversationId in props
  const id =
    conversationId && typeof conversationId !== "object"
      ? conversationId
      : props.conversationId || currentConversationId.value;

  if (!id) {
    console.warn("No valid conversation ID was provided; unable to open the confirmation dialog");
    return;
  }
  ElMessageBox.confirm(
    td('ai.chat.cannotIdentifyAssociation'),
    td('common.message.prompt'),
    {
      confirmButtonText: td('common.button.confirm'),
      cancelButtonText: td('common.button.cancel'),
      type: "warning",
    }
  )
    .then(() => {
      // Directly trigger pop-up window display logic
      openAssociationDialog(id);
    })
    .catch(() => {
      // User cancels without performing any action
    });
};
// props.initialShowConfig
const showConfig = ref(false);

// watch(
//   () => props.initialShowConfig,
//   (val) => {
//     showConfig.value = val;
//   }
// );

watch(showConfig, (val) => {
  if (val) {
    internalDatasourceId.value = props.datasourceId;
    internalFactTableName.value = props.factTableName;
    internalFactTableComment.value = props.factTableComment;
    internalDimensionTableNames.value = [...props.dimensionTableNames];
  }
});

watch(
  () => props.conversationId,
  () => {
    showConfig.value = false;
  }
);

const internalDatasourceId = ref(props.datasourceId);
const internalFactTableName = ref(props.factTableName);
const internalFactTableComment = ref(props.factTableComment);
const internalDimensionTableNames = ref([...props.dimensionTableNames]);

const factTableOptions = ref([]);
const factTableLoading = ref(false);
const dimensionTableOptions = ref([]);
const dimensionTableLoading = ref(false);
const localTableCommentMap = ref({});

const mergedTableCommentMap = computed(() => ({
  ...props.tableCommentMap,
  ...localTableCommentMap.value,
}));

// Synchronize external props to internal state
watch(
  () => props.datasourceId,
  (val) => (internalDatasourceId.value = val),
  { immediate: true }
);
watch(
  () => props.factTableName,
  (val) => {
    internalFactTableName.value = val;
    // If there is a value and it is not in options, manually add one for rendering.
    if (val && !factTableOptions.value.some((o) => o.tableName === val)) {
      factTableOptions.value.push({
        tableName: val,
        tableComment: props.factTableComment,
      });
    }
  },
  { immediate: true }
);
watch(
  () => props.factTableComment,
  (val) => (internalFactTableComment.value = val),
  { immediate: true }
);
watch(
  () => props.dimensionTableNames,
  (val) => {
    internalDimensionTableNames.value = [...(val || [])];
    // If there is a value and it is not in options, manually add one for rendering.
    (val || []).forEach((name) => {
      if (!dimensionTableOptions.value.some((o) => o.tableName === name)) {
        dimensionTableOptions.value.push({
          tableName: name,
          tableComment: mergedTableCommentMap.value[name] || "",
        });
      }
    });
  },
  { deep: true, immediate: true }
);

watch(
  () => props.tableCommentMap,
  () => {
    // Force rendering completion of dimension table and fact table options to be triggered when external annotation mapping changes
    if (
      internalFactTableName.value &&
      !factTableOptions.value.some(
        (o) => o.tableName === internalFactTableName.value
      )
    ) {
      factTableOptions.value.push({
        tableName: internalFactTableName.value,
        tableComment:
          internalFactTableComment.value ||
          mergedTableCommentMap.value[internalFactTableName.value] ||
          "",
      });
    }

    (internalDimensionTableNames.value || []).forEach((name) => {
      if (!dimensionTableOptions.value.some((o) => o.tableName === name)) {
        dimensionTableOptions.value.push({
          tableName: name,
          tableComment: mergedTableCommentMap.value[name] || "",
        });
      }
    });
  },
  { deep: true, immediate: true }
);

const onDatasourceChange = async (id) => {
  internalDatasourceId.value = id;
  internalFactTableName.value = "";
  internalFactTableComment.value = "";
  internalDimensionTableNames.value = [];
  factTableOptions.value = [];
  dimensionTableOptions.value = [];
  localTableCommentMap.value = {};
};

const mergeTableCommentMap = (list) => {
  const next = { ...localTableCommentMap.value };
  for (const item of list || []) {
    if (item?.tableName) {
      next[item.tableName] = item.tableComment || next[item.tableName] || "";
    }
  }
  localTableCommentMap.value = next;
};

const remoteSearchFactTables = async (query) => {
  if (factTableLoading.value) return;
  factTableLoading.value = true;
  if (!internalDatasourceId.value) {
    factTableOptions.value = [];
    factTableLoading.value = false;
    return;
  }
  try {
    const res = await getTablesByDataSourceId({
      datasourceId: internalDatasourceId.value,
      tableName: query,
    });
    const newOptions = res?.data || [];
    // Make sure the currently selected value is always in the options
    if (
      internalFactTableName.value &&
      !newOptions.some((o) => o.tableName === internalFactTableName.value)
    ) {
      newOptions.unshift({
        tableName: internalFactTableName.value,
        tableComment: internalFactTableComment.value,
      });
    }
    factTableOptions.value = newOptions;
    mergeTableCommentMap(factTableOptions.value);
  } finally {
    factTableLoading.value = false;
  }
};

const handleFactTableSelectVisible = (visible) => {
  if (visible) {
    // If there is already data and it is not forced to be refreshed, you can consider not adjusting it.
    // But in order to ensure that the data is up to date, it is usually adjusted once. Here, a loading judgment is added to prevent duplication.
    if (!factTableLoading.value) {
      remoteSearchFactTables("");
    }
  }
};

const onFactTableChange = (val) => {
  const selectedTable =
    factTableOptions.value.find((item) => item.tableName == val) || null;
  internalFactTableComment.value =
    selectedTable?.tableComment || mergedTableCommentMap.value[val] || "";
};

const remoteSearchDimensionTables = async (query) => {
  if (dimensionTableLoading.value) return;
  dimensionTableLoading.value = true;
  if (!internalDatasourceId.value) {
    dimensionTableOptions.value = [];
    dimensionTableLoading.value = false;
    return;
  }
  try {
    const res = await getTablesByDataSourceId({
      datasourceId: internalDatasourceId.value,
      tableName: query,
    });
    const newOptions = res?.data || [];
    // Make sure the currently selected value is always in the options
    internalDimensionTableNames.value.forEach((name) => {
      if (!newOptions.some((o) => o.tableName === name)) {
        newOptions.unshift({
          tableName: name,
          tableComment: mergedTableCommentMap.value[name] || "",
        });
      }
    });
    dimensionTableOptions.value = newOptions;
    mergeTableCommentMap(dimensionTableOptions.value);
  } finally {
    dimensionTableLoading.value = false;
  }
};

const handleDimensionTableSelectVisible = (visible) => {
  if (visible) {
    if (!dimensionTableLoading.value) {
      remoteSearchDimensionTables("");
    }
  }
};

const onDimensionTableChange = (names) => {
  internalDimensionTableNames.value = names;
};

const handleConfirm = () => {
  showConfig.value = false;

  emit("update:datasourceId", internalDatasourceId.value);
  emit("update:factTableName", internalFactTableName.value);
  emit("update:factTableComment", internalFactTableComment.value);
  emit("update:dimensionTableNames", internalDimensionTableNames.value);

  emit("confirm", {
    datasourceId: internalDatasourceId.value,
    factTableName: internalFactTableName.value,
    factTableComment: internalFactTableComment.value,
    dimensionTableNames: internalDimensionTableNames.value,
    tableCommentMap: mergedTableCommentMap.value,
  });
};

// ---Set the related logic of the association pop-up window ---
const associationVisible = ref(false);
const savingAssociations = ref(false);
const factTableColumns = ref([]);
const dimensionTableColumnsMap = ref({});
const currentConversationId = ref(null);

const associationTableRef = ref(null);
const associationTableStore = ref({
  config: {
    sort: false,
    notPagination: true,
    table: {
      stripe: true,
    },
  },
  columns: [
    { type: "index", label: td('common.texts.number'), width: 60, align: "center" },
    {
      label: td('ai.chat.fieldName'),
      prop: "columnName",
      minWidth: 150,
      showOverflowTooltip: true,
    },
    {
      label: td('ai.chat.chineseName'),
      prop: "columnComment",
      minWidth: 150,
      showOverflowTooltip: true,
    },
    { label: td('ai.chat.dataType'), prop: "columnType", width: 150, align: "center" },
    {
      label: td('ai.chat.dimensionTableShort'),
      minWidth: 200,
      slot: "selectedDimensionTable",
    },
    {
      label: td('ai.chat.dimensionColumn'),
      minWidth: 200,
      slot: "selectedDimensionColumn",
    },
  ],
  func: async () => {
    // 1. Get fact table fields
    const factRes = await getColumnByAssetId({
      id: internalDatasourceId.value,
      tableName: internalFactTableName.value,
    });
    factTableColumns.value = (factRes?.data || []).map((col) => ({
      ...col,
      selectedDimensionTable: "",
      selectedDimensionColumn: "",
    }));

    // 2. Get all dimension table fields
    const dimensionPromises = internalDimensionTableNames.value.map(
      (tableName) =>
        getColumnByAssetId({
          id: internalDatasourceId.value,
          tableName: tableName,
        }).then((res) => ({ tableName, columns: res?.data || [] }))
    );

    const dimensionResults = await Promise.all(dimensionPromises);
    const nextMap = {};
    for (const res of dimensionResults) {
      nextMap[res.tableName] = res.columns;
    }
    dimensionTableColumnsMap.value = nextMap;

    return { data: factTableColumns.value };
  },
  params: {},
});

const openAssociationDialog = async (conversationId) => {
  // If it is an event object, ignore it and use the incoming conversationId first, then the conversationId in props, and finally the currentConversationId
  const id =
    conversationId && typeof conversationId !== "object"
      ? conversationId
      : props.conversationId || currentConversationId.value;

  if (!id) {
    ElMessage.warning(td('ai.chat.cannotConfirmSession'));
    return;
  }
  currentConversationId.value = id;
  associationVisible.value = true;
};

const handleCloseAssociationDialog = () => {
  factTableColumns.value = [];
  dimensionTableColumnsMap.value = {};
  currentConversationId.value = null;
};
const onRowDimensionTableChange = (row) => {
  // When switching dimension tables, reset field selections for the current row
  row.selectedDimensionColumn = "";
};
const handleSaveAssociations = async () => {
  if (!currentConversationId.value) return;

  // Verification logic: If you select a dimension table, you must select a field
  const invalidRow = factTableColumns.value.find(
    (row) => row.selectedDimensionTable && !row.selectedDimensionColumn
  );
  if (invalidRow) {
    ElMessage.warning(
      td('ai.chat.selectDimensionColumnForField', { name: invalidRow.columnName })
    );
    return;
  }

  // Combine data: Only combine and send data with dimension tables and fields selected
  const associations = factTableColumns.value
    .filter((row) => row.selectedDimensionTable && row.selectedDimensionColumn)
    .map((row) => ({
      dimensionTable: row.selectedDimensionTable,
      factColumnName: row.columnName,
      dimensionColumnName: row.selectedDimensionColumn,
    }));

  if (associations.length === 0) {
    ElMessage.warning(td('ai.chat.setAtLeastOneAssociation'));
    return;
  }

  savingAssociations.value = true;
  try {
    await ChatConversationApi.setAssociations({
      id: currentConversationId.value,
      associations: JSON.stringify(associations),
    });
    ElMessage.success(td('ai.chat.setAssociationSuccess'));
    associationVisible.value = false;
    // Trigger confirmation and restart Q&A (or handled by parent component)
    emit("confirmAssociations");
  } catch (error) {
    console.error("Failed to configure association:", error);
  } finally {
    savingAssociations.value = false;
  }
};

defineExpose({
  openAssociationDialog,
  handleOpenAssociationConfirm,
  showConfig,
});

onMounted(() => {
  // if (internalDatasourceId.value) {
  //   remoteSearchFactTables("");
  //   remoteSearchDimensionTables("");
  // }
});
</script>

<style lang="scss" scoped>
.data-scope-config.app-container {
  background: #e5e6e7 !important;
  width: 100%;
  margin: 0 !important;
  padding: 0 !important;
  min-height: auto !important;
  border-bottom: 1px solid #f0f1f2;
}

.summary-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 var(--qt-space-5);
  padding-right: 0px;
  min-height: 69px;
  background: var(--qt-surface-background);
  box-sizing: border-box;
  flex-wrap: wrap;

  .summary-left-col {
    display: flex;
    align-items: center;
    flex-shrink: 0;
    margin-right: var(--qt-space-5);
    padding: 10px 0;
    .title-info {
      display: flex;
      align-items: center;
      gap: var(--qt-space-3);

      .robot-icon {
        width: 32px;
        height: 32px;
        flex-shrink: 0;
      }

      .title {
        font-family: Microsoft YaHei, Microsoft YaHei;
        font-weight: var(--qt-font-weight-bold);
        font-size: 18px;
        color: var(--qt-text-primary);
        line-height: 38px;
      }
    }
  }

  .summary-middle-col {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: var(--qt-space-3);
    flex: 1;
    min-width: 0;
    margin-right: var(--qt-space-3);
    flex-wrap: wrap;
    padding: 10px 0;

    .dim-tag {
      width: 93px;
      height: 32px;
      background: #f0f5ff;
      border-radius: 16px;
      font-family: Microsoft YaHei, Microsoft YaHei;
      font-weight: var(--qt-font-weight-regular);
      font-size: var(--qt-font-size-base);
      color: #3367fc;
      line-height: 36px;
      text-align: left;
      font-style: normal;
      text-transform: none;
      cursor: pointer;
      display: inline-flex;
      align-items: center;
      justify-content: center;
      box-sizing: border-box;
      flex-shrink: 0;
    }

    .summary-form {
      margin: 0;
      :deep(.el-form-item) {
        margin-bottom: 0;
        margin-right: 0;
        display: flex;
        align-items: center;
      }
      :deep(.el-form-item__label) {
        font-weight: var(--qt-font-weight-medium);
        color: var(--qt-text-primary);
        padding-right: var(--qt-space-2);
        height: var(--qt-control-height);
        line-height: var(--qt-control-height);
      }
      :deep(.el-form-item__content) {
        height: var(--qt-control-height);
        line-height: var(--qt-control-height);
        display: flex;
        align-items: center;
      }
    }

    .scope-input {
      width: 240px;
      :deep(.el-input__wrapper) {
        cursor: pointer;
        padding-right: var(--qt-space-2);
        height: var(--qt-control-height);
        box-sizing: border-box;
      }
      :deep(.el-input__inner) {
        cursor: pointer;
        font-size: 13px;
        color: var(--qt-text-primary);
      }
    }
  }

  .summary-right-col {
    display: flex;
    align-items: center;
    gap: var(--qt-space-3);
    height: 100%;
    flex-shrink: 0;

    .scope-selector {
      width: 240px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: var(--qt-control-height);
      padding: 0 var(--qt-space-3);
      background: var(--qt-surface-background);
      border: 1px solid var(--qt-border-color);
      border-radius: var(--qt-radius-medium);
      cursor: pointer;
      transition: all var(--qt-motion-duration);
      margin-right: var(--qt-space-1);

      &:hover:not(.disabled) {
        border-color: #409eff;
      }

      &.active {
        border-color: #409eff;
        box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
      }

      &.disabled {
        cursor: pointer;
        background-color: #fcfcfd;
        color: #c0c4cc;
      }

      .selected-text {
        font-size: 13px;
        color: var(--qt-text-primary);
        flex: 1;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;

        &.placeholder {
          color: #c0c4cc;
        }
      }

      .arrow-icon {
        font-size: var(--qt-font-size-base);
        color: #c0c4cc;
        margin-left: var(--qt-space-2);
        flex-shrink: 0;
      }
    }

    .extra-slot {
      display: flex;
      align-items: center;
      flex-shrink: 0;
    }
  }
}

.config-panel {
  padding: var(--qt-space-5) var(--qt-space-4) var(--qt-space-5) var(--qt-space-5);
  background: #fcfcfd;
  font-family: Microsoft YaHei, Microsoft YaHei;
  .steps-container {
    display: flex;
    align-items: flex-start;
    gap: 89px;
    margin-bottom: var(--qt-space-4);
    flex-wrap: wrap;

    :deep(.el-form-item) {
      flex: 1;
      min-width: 280px;
      margin-bottom: 10px;
      margin-right: 0;
    }

    :deep(.el-form-item__label) {
      font-size: var(--qt-font-size-base);
      font-weight: 600;
      color: #303133;
    }
  }

  .config-select {
    width: 100% !important;
    :deep(.el-input__wrapper) {
      background: var(--qt-surface-background);
    }
  }

  .panel-footer {
    display: flex;
    justify-content: flex-end;

    .confirm-btn {
      padding: 0 24px;
      height: 36px;
      font-size: var(--qt-font-size-base);
      border-radius: var(--qt-radius-medium);
    }
  }
}

@media screen and (max-width: 1200px) {
  .summary-bar {
    .summary-left-col {
      width: 100%;
    }
    .summary-middle-col {
      width: 100%;
      justify-content: flex-start;
      margin-right: 0;
    }
  }
  .config-panel {
    .steps-container {
      gap: var(--qt-space-5);
      :deep(.el-form-item) {
        flex: 1;
        min-width: calc(33.33% - var(--qt-space-5));
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .config-panel {
    .steps-container {
      :deep(.el-form-item) {
        min-width: 100%;
      }
    }
  }
}

:deep(.el-select .el-select__tags .el-tag) {
  background-color: #f4f4f5;
  border-color: #e9e9eb;
  color: var(--qt-text-secondary);
}

:deep(.table-header-cell) {
  background-color: #fcfcfd !important;
  color: var(--qt-text-primary);
  font-weight: 600;
}

:deep(.el-dialog__body) {
  padding: 10px var(--qt-space-5);
}

:deep(.el-select.is-error .el-input__wrapper) {
  box-shadow: 0 0 0 1px var(--qt-status-danger) inset !important;
}
</style>
