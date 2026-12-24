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
  <div class="app-container stagingIndex" v-loading="store.loading">
    <div class="version-info">
      <div class="border-item" v-for="item in store.data" :key="item.key">
        <div class="border-item-head">
          <span class="head-title">{{
            item.key == "base" ? label("baseVersion") : label("targetVersion")
          }}</span>
          <div class="version">
            <el-select
              :model-value="item.selectedVersion"
              :placeholder="label('selectVersion')"
              class="version-select"
              @change="handleVersionChange(item.key, $event)"
            >
              <el-option
                v-for="version in versionOptions"
                :key="version.value"
                :label="version.label"
                :value="version.value"
              />
            </el-select>
          </div>
        </div>
        <div class="border-item-body">
          <div class="infotop">
            <el-row :gutter="2" class="mb2">
              <el-col :span="12">
                <div class="infotop-row border-top">
                  <div class="infotop-row-lable">{{ label("versionTime") }}</div>
                  <div class="infotop-row-value">{{ item.createTime }}</div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="infotop-row border-top">
                  <div class="infotop-row-lable">{{ label("operatorName") }}</div>
                  <div class="infotop-row-value">
                    {{ item.createBy || "-" }}
                  </div>
                </div>
              </el-col>
            </el-row>
            <el-row :gutter="2" class="mb2">
              <el-col :span="12">
                <div class="infotop-row border-top">
                  <div class="infotop-row-lable">{{ td("meta.released.structured.table.tableName") }}</div>
                  <div class="infotop-row-value">
                    {{ item.tableName }}
                  </div>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="infotop-row border-top">
                  <div class="infotop-row-lable">{{ label("fieldCount") }}</div>
                  <div class="infotop-row-value">
                    {{ item.columnLogList.length }}
                  </div>
                </div>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="24">
                <div class="infotop-row border-top">
                  <div class="infotop-row-lable">{{ label("tableComment") }}</div>
                  <!-- 表注释：单行省略 + 悬浮弹窗 -->
                  <div class="infotop-row-value">
                    <el-tooltip
                      :content="item.tableComment"
                      placement="top"
                      effect="light"
                      :disabled="!item.tableComment"
                      popper-class="tooltip-desc"
                    >
                      <span class="desc-text">{{
                        item.tableComment || "-"
                      }}</span>
                    </el-tooltip>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
        </div>
      </div>
    </div>
    <div class="version-body">
      <div class="border-item">
        <div class="border-item-head">
          <div class="head-left">
            <span class="head-title">{{ label("allFields") }}</span>
            <span class="legend-text legend-colors">
              <span class="legend-danger">{{ label("red") }}</span>{{ label("deletedField") }}<span class="legend-success">{{ label("green") }}</span>{{ label("addedField") }}<span class="legend-warning">{{ label("yellow") }}</span>{{ label("modifiedField") }}
            </span>
          </div>
          <div class="table-search-bar">
            <el-input
              v-model="searchKeyword"
              :placeholder="label('filterFields')"
              clearable
              class="search-input"
              @input="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
        </div>
        <div class="border-item-body">
          <div class="version-compare">
            <!-- 左边：基准版本 -->
            <div class="table-wrap">
              <qt-table
                ref="currentTableRef"
                v-if="!store.loading"
                v-bind="currentTable"
                :key="store.tableKey"
              >
                <template #columnName="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('columnName', row),
                    }"
                  >
                    {{ row.columnName }}
                  </span>
                </template>
                <template #columnComment="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged(
                        'columnComment',
                        row
                      ),
                    }"
                  >
                    {{ row.columnComment }}
                  </span>
                </template>
                <template #columnType="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('columnType', row),
                    }"
                  >
                    {{ row.columnType }}
                  </span>
                </template>
                <template #nullableFlag="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('nullableFlag', row),
                    }"
                  >
                    {{ flagText(row.nullableFlag) }}
                  </span>
                </template>
                <template #defaultValue="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('defaultValue', row),
                    }"
                  >
                    {{ row.defaultValue }}
                  </span>
                </template>
              </qt-table>
            </div>

            <div class="compare-divider"></div>

            <!-- 右边：对比版本（只显示删除红色） -->
            <div class="table-wrap">
              <qt-table
                ref="compareTableRef"
                v-if="!store.loading"
                v-bind="compareTable"
                :key="'compare-' + store.tableKey"
              >
                <template #columnName="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('columnName', row),
                    }"
                  >
                    {{ row.columnName }}
                  </span>
                </template>
                <template #columnComment="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged(
                        'columnComment',
                        row
                      ),
                    }"
                  >
                    {{ row.columnComment }}
                  </span>
                </template>
                <template #columnType="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('columnType', row),
                    }"
                  >
                    {{ row.columnType }}
                  </span>
                </template>
                <template #nullableFlag="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('nullableFlag', row),
                    }"
                  >
                    {{ flagText(row.nullableFlag) }}
                  </span>
                </template>
                <template #defaultValue="{ row }">
                  <span
                    :class="{
                      'cell-changed-custom': isCellChanged('defaultValue', row),
                    }"
                  >
                    {{ row.defaultValue }}
                  </span>
                </template>
              </qt-table>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="McMetadataTableComparePage">
import { reactive, computed, ref, onMounted } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import { Search } from "@element-plus/icons-vue";
import {
  getMcTableLogByVersion,
  listByTableId,
} from "@/api/mc/tableLog/tableLog.js";

import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const label = (key) => td("meta.unreleased.structured.table.detail." + key);
const flagText = (value) => value == null ? "-" : label(String(value) === "1" ? "flagYes" : "flagNo");
const route = useRoute();

const versionOptions = ref([]);

const fetchVersionList = async () => {
  const tableId = route.query.tableId;
  if (!tableId) return;

  try {
    const res = await listByTableId(tableId);
    if (res.code === 200 && res.data) {
      versionOptions.value = res.data.map((item) => ({
        label: item.version,
        value: String(item.id),
      }));
    }
  } catch (error) {
    console.error("获取版本列表失败", error);
  }
};

const store = reactive({
  loading: true,
  data: [],
  tableKey: 0,
});

const currentTableRef = ref(null);
const compareTableRef = ref(null);
const searchKeyword = ref("");

const initData = async () => {
  await fetchVersionList();
  const latest = versionOptions.value[0]?.value;
  if (!latest) {
    store.loading = false;
    return;
  }
  const selected = versionOptions.value.find((v) => v.value === route.query.id);
  await loadComparison(selected?.value || latest, latest);
};

async function handleVersionChange(key, value) {
  const [base, target] = store.data;
  const baseId = key === "base" ? value : base.selectedVersion;
  const targetId = key === "target" ? value : target.selectedVersion;
  const baseIndex = versionOptions.value.findIndex((v) => v.value === baseId);
  const targetIndex = versionOptions.value.findIndex((v) => v.value === targetId);

  // Versions are listed newest first.
  if (baseIndex < targetIndex) {
    ElMessage.warning(label("versionOrderWarning"));
    return;
  }
  await loadComparison(baseId, targetId);
}

async function loadComparison(baseId, targetId) {
  store.loading = true;
  try {
    const { data } = await getMcTableLogByVersion({
      tableId: route.query.tableId,
      id: targetId,
      compareId: baseId,
    });
    store.data = [
      { ...data.compare, key: "base", selectedVersion: baseId },
      { ...data.current, key: "target", selectedVersion: targetId },
    ];
    store.tableKey++;
  } finally {
    store.loading = false;
  }
}

const isCellChanged = (prop, row) => {
  const currentData = store.data.find((item) => item.key === "base");
  const compareData = store.data.find((item) => item.key === "target");

  if (!currentData || !compareData) {
    return false;
  }

  const currentCol = currentData.columnLogList.find(
    (col) => col.columnName === row.columnName
  );
  const compareCol = compareData.columnLogList.find(
    (col) => col.columnName === row.columnName
  );

  if (!currentCol || !compareCol) {
    return false;
  }

  const currentVal = currentCol[prop];
  const compareVal = compareCol[prop];

  return currentVal !== compareVal;
};

const handleSearch = () => {
  store.tableKey++;
  setTimeout(() => {
    currentTableRef.value?.reload?.();
    compareTableRef.value?.reload?.();
  }, 0);
};

const filterData = (data) => {
  if (!searchKeyword.value) return data;
  const keyword = searchKeyword.value.toLowerCase();
  return data.filter(
    (item) =>
      (item.columnName && item.columnName.toLowerCase().includes(keyword)) ||
      (item.columnComment && item.columnComment.toLowerCase().includes(keyword))
  );
};

const currentTableData = computed(() => {
  return store.data.find((item) => item.key === "base")?.columnLogList || [];
});

const compareTableData = computed(() => {
  return store.data.find((item) => item.key === "target")?.columnLogList || [];
});

const currentTable = reactive({
  config: {
    notPagination: true,
    table: {
      height: "540px",
      rowClassName: ({ row }) => {
        if (row.changeType === "1" || row.changeType === "3") {
          return "row-state-" + row.changeType;
        }
        return "";
      },
    },
  },
  columns: [
    {
      label: label("columnName"),
      prop: "columnName",
      align: "left",
      minWidth: 160,
      slot: "columnName",
    },
    {
      label: label("columnComment"),
      prop: "columnComment",
      align: "left",
      minWidth: 160,
      slot: "columnComment",
    },
    {
      label: label("columnType"),
      prop: "columnType",
      width: 120,
      slot: "columnType",
    },
    {
      label: label("nullableFlag"),
      prop: "nullableFlag",
      width: 100,
      slot: "nullableFlag",
    },
    {
      label: label("defaultValue"),
      prop: "defaultValue",
      width: 100,
      slot: "defaultValue",
    },
  ],
  func: () => {
    return new Promise((resolve) => {
      resolve({
        data: filterData(currentTableData.value),
      });
    });
  },
});

const compareTable = reactive({
  config: {
    notPagination: true,
    table: {
      height: "540px",
      rowClassName: ({ row }) => {
        if (row.changeType === "1") {
          return "row-state-1";
        }
        if (row.changeType === "3") {
          return "row-state-3";
        }
        return "";
      },
    },
  },
  columns: [
    {
      label: label("columnName"),
      prop: "columnName",
      align: "left",
      minWidth: 160,
      slot: "columnName",
    },
    {
      label: label("columnComment"),
      prop: "columnComment",
      align: "left",
      minWidth: 160,
      slot: "columnComment",
    },
    {
      label: label("columnType"),
      prop: "columnType",
      width: 100,
      slot: "columnType",
    },
    {
      label: label("nullableFlag"),
      prop: "nullableFlag",
      width: 100,
      slot: "nullableFlag",
    },
    {
      label: label("defaultValue"),
      prop: "defaultValue",
      width: 100,
      slot: "defaultValue",
    },
  ],
  func: () => {
    return new Promise((resolve) => {
      resolve({
        data: filterData(compareTableData.value),
      });
    });
  },
});

onMounted(() => {
  initData();
});
</script>

<style lang="scss" scoped>
.app-container {
  background-color: transparent;
  display: flex;
  flex-direction: column;
  height: 100%;
}

.border-item {
  width: 100%;
  background: #fff;
  border-radius: 2px;
  padding: 0 16px 12px;
  margin-bottom: 8px;

  .border-item-head {
    height: 50px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    border-bottom: 1px solid #e0e3e8;
    margin: 0 -16px;
    padding: 0 16px;

    .head-left {
      display: flex;
      align-items: center;
      gap: 16px;
    }

    .head-title {
      font-size: 16px;
      font-weight: 500;
      color: #333333;
      font-family: "PingFang SC";
      display: flex;
      align-items: center;

      &::before {
        content: "";
        display: inline-block;
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        background: var(--qt-title-marker-color);
        margin-right: var(--qt-title-marker-gap);
        border-radius: var(--qt-title-marker-radius);
      }
    }

    .legend-text {
      font-size: 12px;
      color: #909399;
      margin-top: 5px;

      &.legend-colors {
        color: var(--qt-text-primary, #333);

        .legend-danger {
          color: var(--qt-status-danger);
          margin-right: 4px;
        }

        .legend-success {
          color: var(--qt-status-success);
          margin-right: 4px;
        }

        .legend-warning {
          color: var(--qt-status-warning);
          margin-right: 4px;
        }
      }
    }

    .version {
      display: flex;
    }
  }

  .border-item-body {
    padding: 12px 0 0;
    background-color: #fff;
  }
}

.table-search-bar {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 16px;

  .legend-text {
    font-size: 12px;
    color: #909399;
  }
}

.version-select {
  width: 200px;
}

.search-input {
  width: 240px;
}

::v-deep(.el-table) {
  .row-state-1 td .cell {
    background-color: var(--el-color-success-light-9);
    padding: 4px 8px;
    border-radius: 2px;
    display: inline-block;
  }

  .row-state-3 td .cell {
    background-color: var(--el-color-danger-light-9);
    padding: 4px 8px;
    border-radius: 2px;
    display: inline-block;
  }
}

.cell-changed-custom {
  background-color: var(--el-color-warning-light-9) !important;
  padding: 4px 8px;
  border-radius: 2px;
  display: inline-block;
}

.version-info {
  width: 100%;
  display: flex;
  gap: 15px;
  margin-bottom: 8px;
  flex-wrap: wrap;
  overflow: auto;

  .infotop {
    .infotop-row-value {
      .desc-text {
        display: inline-block;
        max-width: 100%;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        vertical-align: bottom;
      }
    }
  }

  .border-item {
    flex: 1;
    min-width: 480px;
  }
}

.version-body {
  flex: 1;
  overflow: hidden;
}

.version-compare {
  width: 100%;
  display: flex;
  gap: 0px;
  position: relative;
  overflow: hidden;
  flex-wrap: wrap;

  .compare-divider {
    width: 2px;
    background: #f8f9f9;
    flex-shrink: 0;
    z-index: 1;
  }

  .table-wrap {
    flex: 1;
    flex-shrink: 1;
    overflow: hidden;
    min-width: 480px;

    &:first-child {
      padding-right: 16px;
    }

    &:last-child {
      padding-left: 16px;
    }
  }

  ::v-deep(.qt-table) {
    width: 100%;
  }
}

// 响应式媒体查询
@media (max-width: 1200px) {
  .version-info .border-item {
    min-width: 400px;
  }

  .version-compare .table-wrap {
    min-width: 400px;
  }
}

@media (max-width: 992px) {
  .version-info {
    .infotop {
      grid-template-columns: 1fr;
    }

    .infotop-row {
      &.full-width {
        grid-column: 1;
      }
    }

    .border-item {
      min-width: 100%;
    }
  }

  .version-body {
    overflow: auto;
  }

  .version-compare {
    .compare-divider {
      display: none;
    }
    overflow: visible;

    .table-wrap {
      min-width: 100%;
      overflow-x: auto;
      -webkit-overflow-scrolling: touch;

      &:first-child {
        padding-right: 0;
        padding-bottom: 16px;
      }

      &:last-child {
        padding-left: 0;
        padding-top: 16px;
        border-top: 2px solid #e8e8e8;
      }
    }

    ::v-deep(.qt-table) {
      min-width: 800px;
    }
  }
}

@media (max-width: 768px) {
  .version-info .border-item {
    .border-item-head {
      flex-direction: column;
      height: auto;
      padding: 12px 16px;
      gap: 15px;
    }

    .version {
      width: 100%;

      .el-select {
        width: 100% !important;
      }
    }
  }

  .version-body .border-item {
    .border-item-head {
      flex-direction: column;
      height: auto;
      padding: 12px 16px;
      gap: 15px;
    }

    .head-left {
      flex-direction: column;
      align-items: flex-start;
      gap: 8px;
    }
  }

  .table-search-bar {
    width: 100%;

    .el-input {
      width: 100% !important;
    }
  }
}

@media (max-width: 480px) {
  .version-info .infotop {
    .infotop-row {
      flex-direction: column;
      align-items: flex-start;
      gap: 8px;
    }
  }
}
</style>

<style>
.tooltip-desc {
  padding: 10px 10px;
  width: 400px;
  font-size: 14px;
}
</style>
