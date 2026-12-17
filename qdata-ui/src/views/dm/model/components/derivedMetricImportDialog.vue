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
  <el-dialog
    v-model="state.visible"
    title="从派生指标引用"
    width="1300px"
    draggable
    destroy-on-close
    @close="closeDialog"
  >
    <div class="derived-metric-import-container">
      <qt-wrap
        :columns="tableStore.columns"
        :table-ref="tableRef"
        :height="400"
        :config="{
          fullContent: false,
          searchShadow: false,
          searchPadding: false,
          actions: { table: { show: false } },
        }"
      >
        <template #search>
          <qt-search-bar
            v-bind="searchStore"
            :params="tableStore.params"
            @query="handleQueryClick"
            @reset="handleResetQueryClick"
          />
        </template>
        <qt-table v-bind="tableStore" ref="tableRef">
          <template #number="{ row }">{{ row.id }}</template>
          <template #derivedMetricIcon>
            <img :src="derivedMetricIcon" alt="派生指标" class="info-icon" />
          </template>
          <template #belongInfo="{ row }">
            <div class="flex-column flex-column-gap">
              <div class="flex-center overflow-hidden">
                <span
                  class="text-ellipsis flex-1"
                  :title="`${row.dataSectionName} / ${row.themeDomainName}`"
                >
                  {{ row.dataSectionName }} / {{ row.themeDomainName }}
                </span>
              </div>
              <div class="flex-center overflow-hidden">
                <span
                  class="text-ellipsis flex-1"
                  :title="`${row.summaryTableName}（${row.summaryTableComment}）`"
                >
                  {{ row.summaryTableName }}（{{ row.summaryTableComment }}）
                </span>
              </div>
            </div>
          </template>
          <template #atomicCondition="{ row }">
            <div class="flex-column flex-column-gap">
              <span
                class="text-ellipsis"
                :title="`${row.atomicName} / ${row.atomicEngName}`"
              >
                {{ row.atomicName }} / {{ row.atomicEngName }}
              </span>
              <qt-tag-group :items="row.conditions" type="single" size="small" />
            </div>
          </template>
          <template #periodGrain="{ row }">
            <div class="flex-column flex-column-gap">
              <span>{{ row.statisticsPeriod }}</span>
              <qt-tag-group
                :items="row.grains"
                type="none"
                :max-count="2"
                size="small"
              />
            </div>
          </template>
        </qt-table>
      </qt-wrap>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog">取消</el-button>
        <el-button type="primary" @click="handleConfirm">确认</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup name="DerivedMetricImportDialog">
import { getCurrentInstance, reactive, ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import QtWrap from "@/components/QtWrap/index.vue";
import QtSearchBar from "@/components/QtSearchBar/index.vue";
import QtTable from "@/components/QtTable/index.vue";
import QtTagGroup from "@/components/QtTagGroup/index.vue";
import derivedMetricIcon from "@/assets/modules/dm/icons/metric/derived-metric.svg";
import {
  listDerived,
  getDerivedSummaryTableOptions,
} from "@/api/dm/metric/derived";
import { listThemeDomain } from "@/api/dm/themeDomain/themeDomain";
import { handleTree } from "@/utils/anivia";

const emit = defineEmits(["success"]);
const { proxy } = getCurrentInstance();

const tableRef = ref(null);

const state = reactive({
  visible: false,
  selectedRows: [],
});

const localSummaryOptions = reactive([]);
const dataDomainList = reactive([]);

const searchStore = reactive({
  items: [
    {
      label: "派生指标名",
      prop: "keywords",
      component: { is: "input", placeholder: "请输入派生指标中文/英文名" },
    },
    {
      label: "主题域",
      prop: "themeDomainId",
      component: {
        is: "tree-select",
        data: dataDomainList,
        props: { value: "id", label: "displayName", children: "children" },
        nodeKey: "id",
        valueKey: "id",
        checkStrictly: true,
        placeholder: "请选择主题域",
      },
    },
    {
      label: "来源逻辑表",
      prop: "modelId",
      component: {
        is: "select",
        options: localSummaryOptions,
        placeholder: "请选择来源逻辑表",
      },
    },
  ],
  config: {
    form: { labelWidth: "90px" },
  },
});

const tableStore = reactive({
  config: {
    table: {
      stripe: true,
      rowKey: "id",
      onSelectionChange: (rows) => {
        state.selectedRows = rows;
      },
      onRowClick: (row, _column, event) => {
        // 排除点击复选框本身，避免 toggle 两次导致状态错乱
        if (event?.target?.closest?.(".el-table__checkbox, .el-checkbox")) {
          return;
        }
        tableRef.value?.elTableRef?.toggleRowSelection(row);
      },
    },
  },
  columns: [
    { type: "selection", width: 50, align: "center", reserveSelection: true },
    { label: "编号", prop: "id", width: 60, slot: "number" },
    {
      label: "派生指标信息",
      prop: "name",
      width: 250,
      align: "left",
      info: {
        iconSlot: "derivedMetricIcon",
        title: (row) => `${row.name} (${row.engName})`,
        desc: "description",
      },
    },
    {
      label: "归属信息",
      prop: "summaryTableName",
      width: 200,
      align: "left",
      slot: "belongInfo",
    },
    {
      label: "原子指标/业务限定",
      prop: "atomicName",
      minWidth: 200,
      align: "left",
      slot: "atomicCondition",
    },
    {
      label: "统计周期/粒度",
      prop: "statisticsPeriod",
      minWidth: 150,
      align: "left",
      slot: "periodGrain",
    },
    {
      label: "创建人",
      prop: "createBy",
      width: 120,
      align: "left",
      list: [
        { prop: "createBy", class: "person-charge-ellipsis" },
        { prop: "createUserContactNumber" },
      ],
    },
  ],
  func: listDerived,
  params: { keywords: "", themeDomainId: null, modelId: "" },
});

async function loadSummaryOptions() {
  try {
    const response = await getDerivedSummaryTableOptions();
    const rows = Array.isArray(response.data) ? response.data : [];
    localSummaryOptions.splice(
      0,
      localSummaryOptions.length,
      ...rows.map((row) => ({
        label: `${row.tableNameNotation || ""}（${row.modelComment || ""}）`,
        value: row.id,
      }))
    );
  } catch {
    // ignore
  }
}

async function loadThemeDomainOptions() {
  try {
    const response = await listThemeDomain({
      pageNum: 1,
      pageSize: 1000,
      orderByColumn: "create_time",
      isAsc: "descending",
      validFlag: true,
    });
    const rows = Array.isArray(response.data?.rows)
      ? response.data.rows
      : Array.isArray(response.data)
      ? response.data
      : Array.isArray(response.rows)
      ? response.rows
      : [];

    const formatTreeData = (list) => {
      return list.map((item) => {
        const abbreviation = item.engName || item.shortName;
        return {
          ...item,
          id: Number(item.id),
          displayName: abbreviation
            ? `${item.name} / ${abbreviation}`
            : item.name,
          ...(item.children?.length
            ? { children: formatTreeData(item.children) }
            : {}),
        };
      });
    };

    const treeData = formatTreeData(handleTree(rows, "id", "parentId"));
    dataDomainList.splice(0, dataDomainList.length, ...treeData);
  } catch {
    // ignore
  }
}

const open = () => {
  state.visible = true;
  state.selectedRows = [];
  setTimeout(() => {
    handleQueryClick();
  }, 0);
};

const closeDialog = () => {
  state.visible = false;
};

const handleQueryClick = () => {
  if (tableRef.value) {
    tableRef.value.getList();
  }
};

const handleResetQueryClick = () => {
  if (tableRef.value) {
    tableRef.value.resetQuery();
  }
};

const handleConfirm = () => {
  if (!state.selectedRows.length) {
    ElMessage.warning("请先勾选需要引用的数据");
    return;
  }

  const result = state.selectedRows.map((row) => ({
    ...row,
    metricId: row.id,
  }));

  emit("success", result);
  closeDialog();
};

onMounted(() => {
  loadSummaryOptions();
  loadThemeDomainOptions();
});

defineExpose({ open });
</script>

<style scoped lang="scss">
.derived-metric-import-container {
  min-width: 0;

  .flex-center {
    gap: var(--qt-space-1);
  }
}
</style>
