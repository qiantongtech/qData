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
  <div v-if="fieldType === 'time'" class="sub-section">
    <qt-wrap
      :columns="timeTableColumns"
      :tableRef="timeTableRef"
      :config="tabWrapConfig"
    >
      <template #actions-data>
        <qt-guide-tip-panel
          type="plain"
          title="系统根据统计时效自动生成，用于标识每条汇总数据所属的统计时间。"
        />
      </template>
      <qt-table
        :columns="timeTableColumns"
        :func="timeTableFunc"
        :config="{ notPagination: true }"
        ref="timeTableRef"
        style="width: 100%"
      >
      </qt-table>
    </qt-wrap>
  </div>

  <div v-else-if="fieldType === 'granularity'" class="sub-section">
    <qt-wrap
      :columns="granularityTableColumns"
      :tableRef="granularityTableRef"
      :config="tabWrapConfig"
    >
      <template #actions-data>
        <qt-guide-tip-panel
          type="plain"
          title="根据所选统计粒度自动生成，用于标识汇总对象，并共同决定一条汇总结果的唯一性。"
        />
      </template>
      <qt-table
        :columns="granularityTableColumns"
        :func="granularityTableFunc"
        :config="{ notPagination: true }"
        ref="granularityTableRef"
        style="width: 100%"
      >
        <template #objName="{ row }">
          <div class="obj-name-wrapper" v-if="row.objName">
            <el-tooltip :content="getObjInfo(row).label" placement="top">
              <img
                v-if="getObjInfo(row).icon"
                :src="getObjInfo(row).icon"
                class="obj-icon"
              />
            </el-tooltip>
            <span>{{ row.objName }}</span>
          </div>
          <span v-else>-</span>
        </template>
      </qt-table>
    </qt-wrap>
  </div>

  <div v-else-if="fieldType === 'derived'" class="sub-section">
    <qt-wrap
      :columns="derivedTableColumns"
      :tableRef="derivedTableRef"
      :config="tabWrapConfig"
    >
      <template #actions-data>
        <qt-guide-tip-panel
          type="plain"
          title="系统根据当前统计粒度和统计时效，自动匹配并回填符合条件的派生指标，无需手动选择。"
        />
      </template>
      <qt-table
        :columns="derivedTableColumns"
        :func="derivedTableFunc"
        :config="{ notPagination: true }"
        ref="derivedTableRef"
        style="width: 100%"
      >
      </qt-table>
    </qt-wrap>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from "vue";

// Tab 标签页场景的 qt-wrap 公共配置：关闭搜索按钮，保留显隐列与刷新
const tabWrapConfig = {
  actions: { table: { search: false } },
};
import { getEntityInfoByCat } from "@/views/dm/model/components/businessEntitySelector.vue";

const props = defineProps({
  /**
   * 展示的字段分组类型：derived 派生指标字段 / time 时间字段 / granularity 粒度字段
   */
  fieldType: {
    type: String,
    required: true,
  },
  dpModelDetail: {
    type: Object,
    default: () => ({}),
  },
});

/**
 * 获取对象/指标信息
 * @param {Object} row 行数据
 * @returns {Object} { label, icon }
 */
const getObjInfo = (row) => {
  return getEntityInfoByCat(row.columnCat);
};

// 表格数据总数统计
const timeTotal = ref(0);
const granularityTotal = ref(0);
const derivedTotal = ref(0);

// 表格数据
const timeTableData = ref([]);
const granularityTableData = ref([]);
const derivedTableData = ref([]);

// 表格组件实例引用
const timeTableRef = ref(null);
const granularityTableRef = ref(null);
const derivedTableRef = ref(null);

// 时间字段映射配置，timeGranularity 使用字典 value 以便配合 dm_model_data_timeliness 字典翻译
const timelinessMap = {
  1: {
    engName: "ds",
    cnName: "统计日期",
    columnType: "DATE",
    timeSemantics: "业务时间",
    timeGranularity: "1",
    standard: "日期标准",
    description: "汇总数据所属业务日期",
    columnCat: "3",
  },
  2: {
    engName: "ds",
    cnName: "统计小时",
    columnType: "DATE",
    timeSemantics: "业务时间",
    timeGranularity: "2",
    standard: "时间标准",
    description: "汇总数据所属业务日期",
    columnCat: "3",
  },
  3: {
    engName: "ds",
    cnName: "统计分钟",
    columnType: "DATE",
    timeSemantics: "业务时间",
    timeGranularity: "3",
    standard: "时间标准",
    description: "汇总数据所属业务日期",
    columnCat: "3",
  },
};

/**
 * 初始化组件数据
 * @param {Object} data 逻辑表详情数据
 */
const initData = (data) => {
  console.log("🚀 ~ initData ~ data:", data);
  if (!data || Object.keys(data).length === 0) return;

  // 详情接口可能未返回 columnList 数据，这里我们通过 props 传入的数据（需要确保 index.vue 中有把数据传过来）
  const allColumns = data.columnList || data.statisticsColumnList || [];
  const metricColumns = data.metricColumnList || [];

  if (allColumns && allColumns.length > 0) {
    // 1. 过滤出粒度字段（字段角色 columnCat 为 '1'）
    granularityTableData.value = allColumns.filter(
      (col) => col.columnCat === "1"
    );

    // 2. 时间字段如果列表里有，就用列表的；如果列表没有，但详情里有 dataTimeliness 统计时效，则回显默认的时间字段
    // 特殊处理：时间粒度字段 timeGranularity 直接使用详情中的 dataTimeliness 字段
    const timeCols = allColumns
      .filter((col) => col.columnCat === "3")
      .map((col) => ({
        ...col,
        timeGranularity: data.dataTimeliness,
      }));

    if (timeCols.length > 0) {
      timeTableData.value = timeCols;
    } else if (data.dataTimeliness && timelinessMap[data.dataTimeliness]) {
      timeTableData.value = [
        {
          ...timelinessMap[data.dataTimeliness],
          timeGranularity: data.dataTimeliness,
        },
      ];
    } else {
      timeTableData.value = [];
    }

    // 使用模型详情中的派生指标扩展字段；基础字段接口不包含指标口径等属性。
    derivedTableData.value =
      metricColumns.length > 0
        ? metricColumns
        : allColumns.filter(
            (col) => col.columnCat === "2" || col.columnCat === "4"
          );
  } else {
    // 如果没有任何列数据，但有统计时效，仍然应该回显时间字段
    if (data.dataTimeliness && timelinessMap[data.dataTimeliness]) {
      timeTableData.value = [
        {
          ...timelinessMap[data.dataTimeliness],
          timeGranularity: data.dataTimeliness,
        },
      ];
    } else {
      timeTableData.value = [];
    }
    granularityTableData.value = [];
    derivedTableData.value = metricColumns;
  }

  // 刷新各个表格数据
  timeTableRef.value?.getList();
  granularityTableRef.value?.getList();
  derivedTableRef.value?.getList();
};

watch(
  () => props.dpModelDetail,
  (newVal) => {
    initData(newVal);
  },
  { immediate: true, deep: true }
);

// 时间字段表格列配置
const timeTableColumns = reactive([
  {
    prop: "engName",
    label: "字段英文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "cnName",
    label: "字段中文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "description",
    label: "描述",
    minWidth: "150",
    showOverflowTooltip: true,
    align: "left",
  },
  { prop: "columnType", label: "数据类型", width: "100", align: "left" },
  {
    prop: "columnCat",
    label: "字段角色",
    width: "100",
    dict: "dws_column_cat",
  },
  {
    prop: "timeGranularity",
    label: "时间粒度",
    width: "100",
    align: "left",
    dict: "dm_model_data_timeliness",
  },
]);
const granularityTableColumns = reactive([
  {
    prop: "engName",
    label: "字段英文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "cnName",
    label: "字段中文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "description",
    label: "描述",
    minWidth: "150",
    showOverflowTooltip: true,
    align: "left",
  },
  { prop: "columnType", label: "数据类型", width: "100", align: "left" },
  {
    prop: "columnCat",
    label: "字段角色",
    width: "100",
    dict: "dws_column_cat",
  },
  {
    prop: "objName",
    label: "对应业务对象",
    width: "120",
    showOverflowTooltip: true,
    align: "left",
    slot: "objName",
  },
  {
    prop: "pkFlag",
    label: "是否主键",
    width: "80",
    align: "center",
    dict: "sys_is_or_not",
  },
]);

const derivedTableColumns = reactive([
  {
    prop: "engName",
    label: "指标英文名",
    minWidth: "150",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "cnName",
    label: "指标中文名",
    minWidth: "120",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "description",
    label: "描述",
    minWidth: "150",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "caliber",
    label: "指标口径",
    minWidth: "180",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "atomicName",
    label: "原子指标",
    minWidth: "100",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "bizConditionName",
    label: "业务限定",
    minWidth: "100",
    showOverflowTooltip: true,
    align: "left",
  },
  {
    prop: "statisticPeriod",
    label: "统计周期",
    width: "100",
    dict: "dm_metric_derived_statistic_period",
  },
  { prop: "columnType", label: "数据类型", width: "120" },
  {
    prop: "unitName",
    label: "度量单位",
    width: "80",
    align: "left",
  },
  {
    prop: "modelName",
    label: "来源逻辑表",
    minWidth: "150",
    showOverflowTooltip: true,
    align: "left",
  },
]);

const timeTableFunc = () => {
  timeTotal.value = timeTableData.value.length;
  return Promise.resolve({ data: timeTableData.value });
};
const granularityTableFunc = () => {
  granularityTotal.value = granularityTableData.value.length;
  return Promise.resolve({ data: granularityTableData.value });
};
const derivedTableFunc = () => {
  derivedTotal.value = derivedTableData.value.length;
  return Promise.resolve({ data: derivedTableData.value });
};
</script>

<style scoped lang="scss">
// 复用页签已有的间距，容器不再叠加顶部及左右内边距，使工具栏和表格与分隔线对齐。
:deep(.qt-wrap--content.full) {
  padding-top: 0;
  padding-left: 0;
  padding-right: 0;
}

.obj-name-wrapper {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);

  .obj-icon {
    width: 16px;
    height: 16px;
    flex-shrink: 0;
    object-fit: contain;
  }
}
</style>

