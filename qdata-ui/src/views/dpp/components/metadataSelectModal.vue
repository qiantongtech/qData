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

  <div class="app-container" ref="app-container">
    <el-dialog
      v-model="visible"
      class="qt-table-picker-dialog metadata-select-dialog max-dialogs-status0"
      width="80%"
      top="10vh"
      append-to-body
      draggable
      :append-to="$refs['app-container']"
    >
      <template #header>
        <span role="heading" aria-level="2" class="el-dialog__title">
          {{ currentConfig.title }}
        </span>
      </template>
      <div class="field-wrap" v-if="visible">
        <div class="qt-tp-search-bar">
          <el-input
            v-model="tableQueryParams.keyWord"
            :placeholder="currentConfig.searchPlaceholder"
            class="content-search-input"
            clearable
            :prefix-icon="Search"
            @input="handleInput"
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          />
        </div>
        <div class="module-body infotop technical-info">
          <!-- Left: source phylogenetic tree -->
          <div class="column-box">
            <div class="qt-tp-pane-title">{{ currentConfig.leftTreeTitle }}</div>
            <div class="box-content">
              <SourceSystemTree
                ref="sourceSystemTreeRef"
                :initial-left-width="280"
                :taskType="assetTypeConfig.taskType"
                :placeholder="currentConfig.leftTreeSearchPlaceholder"
                @node-click="handleNodeClick"
                class="source-system-tree"
              />
            </div>
          </div>

          <!-- Middle: table list -->
          <div class="column-box">
            <div class="qt-tp-pane-title">{{ currentConfig.rightTableTitle }}</div>
            <div class="box-content">
              <qt-table
                ref="tableRef"
                :columns="tableColumns"
                :func="tableApiFunc"
                :params="tableQueryParams"
                :config="tableConfig"
                :events="currentConfig.events"
              >
                <template #dssetFlag="{ row }">
                  <el-tag :type="row.dssetFlag ? 'success' : 'info'">
                    {{ row.dssetFlag ? "已注册" : "未注册" }}
                  </el-tag>
                </template>
              </qt-table>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="handleCancel">取消</el-button>
          <el-button
            type="primary"
            :disabled="selectedTableList.length === 0"
            @click="handleConfirm"
            >确定</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import {
  ref,
  reactive,
  watch,
  getCurrentInstance,
  nextTick,
  onBeforeUnmount,
  computed,
} from "vue";
import SourceSystemTree from "@/views/mc/task/structured/components/sourceSystemTree.vue";
import { listTable } from "@/api/mc/unreleased/table";
import { listFile } from "@/api/mc/file";
import { Search } from "@element-plus/icons-vue";
import { debounce } from "lodash-es";
import { getAssetTypeConfig } from "@/views/da/asset/addAsset/assetTypeConfig";

const { proxy } = getCurrentInstance();

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false,
  },
  hideFileIds: {
    type: String,
    default: "",
  },
  hideTableIds: {
    type: String,
    default: "",
  },
  assetType: {
    type: String,
    default: "1",
  },
});

const emit = defineEmits(["update:modelValue", "confirm"]);

// --- 配置计算属性 ---
const currentConfig = computed(() => {
  return getAssetTypeConfig(props.assetType).metadata || {};
});

const assetTypeConfig = computed(() => {
  return getAssetTypeConfig(props.assetType);
});

const tableColumns = computed(() => {
  return currentConfig.value.tableColumns || [];
});

const tableApiFunc = computed(() => {
  return assetTypeConfig.value.taskType === 2 ? listFile : listTable;
});

// ---State definition ---
const visible = ref(false);
const sourceSystemTreeRef = ref(null);
const tableRef = ref(null);

const selectedTableList = ref([]);

const tableConfig = {
  table: {
    stripe: true,
    "row-key": "id",
    height: "100%",
    onSelectionChange: (selection) => handleSelectionChange(selection),
  },
  pagination: {
    layout: "total, prev, pager, next",
  },
};

const tableQueryParams = reactive({
  sourceSystemId: undefined,
  datasourceId: undefined,
  taskId: undefined,
  dbId: undefined,
  dbIdList: undefined,
  tableName: "",
  tableComment: "",
  keyWord: "",
  assetType: undefined,
  hideFileIds: props.hideFileIds,
  hideTableIds: props.hideTableIds,
});

// Monitor hideTableIds changes
watch(
  () => [props.hideFileIds, props.hideTableIds, props.assetType],
  ([hideFileIds, hideTableIds, assetType]) => {
    const config = getAssetTypeConfig(assetType);
    if (config.taskType === 2) {
      tableQueryParams.hideFileIds = hideFileIds;
      tableQueryParams.hideTableIds = undefined;
    } else {
      tableQueryParams.hideTableIds = hideTableIds;
      tableQueryParams.hideFileIds = undefined;
    }
  },
  { immediate: true }
);

// 监听资产类型变化，更新查询参数
watch(
  () => props.assetType,
  () => {
    if (currentConfig.value.queryParams) {
      Object.assign(tableQueryParams, currentConfig.value.queryParams);
    }
  },
  { immediate: true }
);

// --- Listener ---
watch(
  () => props.modelValue,
  (val) => {
    visible.value = val;
    if (val) {
      initDialog();
    }
  }
);

watch(visible, (val) => {
  emit("update:modelValue", val);
  if (!val) {
    resetState();
  }
});

// ---Method definition ---

/**
 * Initialize pop-up window state
 */
const initDialog = () => {
  resetState();
  nextTick(() => {
    tableRef.value?.elTableRef?.clearSelection();
    tableRef.value?.resetQuery();
  });
};

/**
 * reset state
 */
const resetState = () => {
  selectedTableList.value = [];
  tableQueryParams.sourceSystemId = undefined;
  tableQueryParams.datasourceId = undefined;
  tableQueryParams.taskId = undefined;
  tableQueryParams.dbId = undefined;
  tableQueryParams.dbIdList = undefined;
  tableQueryParams.tableName = "";
  tableQueryParams.keyWord = "";
  tableQueryParams.assetType = undefined;
  // 根据资产类型设置正确的隐藏参数
  const config = getAssetTypeConfig(props.assetType);
  if (config.taskType === 2) {
    tableQueryParams.hideFileIds = props.hideFileIds;
    tableQueryParams.hideTableIds = undefined;
  } else {
    tableQueryParams.hideTableIds = props.hideTableIds;
    tableQueryParams.hideFileIds = undefined;
  }
  // 恢复配置中的查询参数
  if (currentConfig.value.queryParams) {
    Object.assign(tableQueryParams, currentConfig.value.queryParams);
  }
};

/**
 * Display method of external call
 */
const show = () => {
  visible.value = true;
  initDialog();
};

/**
 * Input processing (anti-shake search)
 */
const handleInput = debounce(() => {
  tableRef.value?.resetQuery();
}, 500);

/**
 * Search Processing (Search Now)
 */
const handleSearch = () => {
  handleInput.cancel();
  tableRef.value?.resetQuery();
};

// Clear the anti-shake timer before component uninstallation
onBeforeUnmount(() => {
  handleInput.cancel();
});

/**
 * Tree node click processing
 */
const handleNodeClick = (data) => {
  tableQueryParams.sourceSystemId = undefined;
  tableQueryParams.datasourceId = undefined;
  tableQueryParams.taskId = undefined;
  tableQueryParams.dbId = undefined;
  tableQueryParams.dbIdList = undefined;
  selectedTableList.value = [];
  tableRef.value?.elTableRef?.clearSelection();

  if (data.type === "SOURCE") {
    tableQueryParams.sourceSystemId = data.id;
  } else if (data.type === "DATASOURCE") {
    tableQueryParams.datasourceId = data.id;
  } else if (data.type === "DATABASE") {
    if (data.dbIdList && data.dbIdList.length > 0) {
      tableQueryParams.dbIdList = data.dbIdList;
    } else {
      tableQueryParams.taskId = data.taskId;
      tableQueryParams.dbId = data.id;
    }
  } else if (data.type === "SCHEMA") {
    tableQueryParams.dbId = data.id;
  }

  tableRef.value?.resetQuery();
};

/**
 * Table check changes (multiple selections)
 */
const handleSelectionChange = (selection) => {
  selectedTableList.value = selection;
};

/**
 * Cancel processing
 */
const handleCancel = () => {
  visible.value = false;
};

/**
 * Confirm processing
 */
const handleConfirm = () => {
  if (selectedTableList.value.length > 0) {
    // 表资产注册时再次确认发布状态，防止表格缓存或手工构造选择绕过前端过滤。
    if (
      assetTypeConfig.value.taskType !== 2 &&
      selectedTableList.value.some((table) => String(table.status) !== "1")
    ) {
      proxy.$modal.msgWarning("未发布元数据不可注册为资产");
      return;
    }

    // 仅返回必要的标准字段，避免携带冗余的 API 内部字段
    let results = selectedTableList.value.map((table) => {
      // 根据 taskType 区分处理不同类型的元数据
      if (assetTypeConfig.value.taskType === 2) {
        // 非结构化数据
        return {
          id: table.id,
          fileName: table.fileName,
          fileSource: table.fileSource,
          fileType: table.fileType,
          fileUrl: table.fileUrl,
          fileSize: table.fileSize,
          fileUpdateTime: table.fileUpdateTime,
          datasourceId: table.datasourceId,
          datasourceName: table.datasourceName,
          datasourceType: table.datasourceType,
          sourceSystemId: table.sourceSystemId,
          sourceSystemName: table.sourceSystemName,
        };
      } else {
        // 表资产
        return {
          id: table.id,
          tableName: table.tableName,
          tableComment: table.tableComment,
          datasourceId: table.datasourceId,
        };
      }
    });

    // 使用配置中的 formatData 函数处理数据（如果存在）
    if (currentConfig.value.events && currentConfig.value.events.formatData) {
      results = currentConfig.value.events.formatData(results);
    }

    emit("confirm", results);
    visible.value = false;
  } else {
    proxy.$modal.msgWarning("请至少选择一条元数据");
  }
};

// Expose methods to parent component
defineExpose({
  show,
});
</script>

<style lang="scss" scoped>
/* 覆盖公共样式的弹窗高度（MetadataSelectModal 比标准选表弹窗稍矮） */
.metadata-select-dialog {
  --qt-tp-body-height: 75vh;
}

.field-wrap {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 15px;
  overflow: hidden;
}

.module-head {
  padding: 10px var(--qt-space-5);
  font-size: 16px;
  font-weight: var(--qt-font-weight-bold);
  border-bottom: 1px solid #e6e6e6;
  background-color: var(--qt-surface-background);
}

.module-body {
  margin-bottom: 0;
  flex: 1;
  display: flex;
  overflow: hidden;
}

.technical-info {
  display: flex;
  flex: 1;
  margin-bottom: 0;
  overflow: hidden;
}

.column-box {
  overflow: hidden;
  border: 1px solid #e6e6e6;
  display: flex;
  flex-direction: column;
  &:first-child {
    width: 350px;
    border-right: 0;

    .box-content {
      padding: 0;
    }

    :deep(.left-pane) {
      width: 100% !important;
      height: 68vh !important;
      margin-left: 0 !important;
      background-color: var(--qt-surface-background) !important;

      .left-tree {
        width: 100%;
        height: 100%;
        display: flex;
        flex-direction: column;
        box-shadow: none !important;
        .head-container:first-child {
          padding: 0 10px 0px;
          margin-bottom: 10px;
        }

        .tree-wrapper {
          flex: 1;
          overflow: auto;
          padding: 0 5px;
        }

        .el-tree {
          background-color: transparent;
        }

        .el-input__wrapper {
          box-shadow: 0 0 0 1px var(--qt-border-color) inset !important;
          &.is-focus {
            box-shadow: 0 0 0 1px var(--el-color-primary) inset !important;
          }
        }
      }
    }
    :deep(.resize-bar) {
      display: none;
    }
  }

  &:nth-child(2) {
    flex: 1;
  }
}

.box-content {
  flex: 1;
  min-height: 0;
  padding: 10px;
  display: flex;
  flex-direction: column;
  overflow: hidden;

  /* 表格区域占满剩余高度，表体内部滚动，分页条固定可见 */
  :deep(.qt-table) {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
  }

  :deep(.qt-table--main) {
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }
}

.section-header {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
}

.pagination-container {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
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
    width: 120px;
    margin-bottom: 10px;
  }
}

:deep(.emptyBg) {
  @extend .emptyBg;
}
</style>
<style>
.el-dialog.max-dialogs-status0 .el-dialog__body {
  padding: 0 !important;
  padding-left: 10px !important;
}
</style>
