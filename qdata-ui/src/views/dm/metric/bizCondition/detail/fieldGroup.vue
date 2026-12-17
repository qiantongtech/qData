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
  <div class="field-group-container">
    <div class="sub-section">
      <div class="sub-header flex-center">
        <div class="sub-title">时间字段 ({{ timeTotal }})</div>
        <qt-guide-tip-panel
          type="plain"
          title="系统根据统计时效自动生成，用于标识每条汇总数据所属的统计时间。"
        />
      </div>
      <qt-table :columns="timeTableColumns" :func="timeTableFunc" :config="{ notPagination: true }" ref="timeTableRef" style="width: 100%">
      </qt-table>
    </div>

    <div class="sub-section">
      <div class="sub-header flex-center">
        <div class="sub-title">粒度字段 ({{ granularityTotal }})</div>
        <qt-guide-tip-panel
          type="plain"
          title="根据所选统计粒度自动生成，用于标识汇总对象，并共同决定一条汇总结果的唯一性。"
        />
      </div>
      <qt-table :columns="granularityTableColumns" :func="granularityTableFunc" :config="{ notPagination: true }" ref="granularityTableRef" style="width: 100%">
        <template #isPk="{ row }">
          <qt-dict-tag :options="sys_is_or_not" :value="row.pkFlag" />
        </template>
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
    </div>

    <div class="sub-section">
      <div class="sub-header flex-center">
        <div class="sub-title">派生指标字段 ({{ derivedTotal }})</div>
        <qt-guide-tip-panel
          type="plain"
          title="系统根据当前统计粒度和统计时效，自动匹配并回填符合条件的派生指标，无需手动选择。"
        />
      </div>
      <qt-table :columns="derivedTableColumns" :func="derivedTableFunc" :config="{ notPagination: true }" ref="derivedTableRef" style="width: 100%">
      </qt-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, getCurrentInstance, watch } from "vue";
import { useRoute } from "vue-router";
import { getDmModel } from "@/api/dm/model/model";
import { getEntityInfoByCat } from "@/views/dm/model/components/businessEntitySelector.vue";

const { proxy } = getCurrentInstance();
const { sys_is_or_not } = proxy.useDict("sys_is_or_not");

const route = useRoute();
const modelId = route.query.id;

/**
 * 获取对象/指标信息
 * @param {Object} row 行数据
 * @returns {Object} { label, icon }
 */
const getObjInfo = (row) => {
  return getEntityInfoByCat(row.columnCat);
};

const timeTotal = ref(0);
const granularityTotal = ref(0);
const derivedTotal = ref(0);

const timeTableData = ref([]);
const granularityTableData = ref([]);
const derivedTableData = ref([]);

const timeTableRef = ref(null);
const granularityTableRef = ref(null);
const derivedTableRef = ref(null);

const fetchModelDetail = async () => {
  if (!modelId) return;
  try {
    const res = await getDmModel(modelId);
    if (res.code === 200 && res.data) {
      const data = res.data;
      
      // 分类实体字段 (统计粒度) 和 时间字段
      const statsList = data.statisticsColumnList || [];
      granularityTableData.value = statsList.filter(col => col.columnCat === '1');
      
      // 时间字段根据统计时效回显
      if (data.dataTimeliness === '1') {
        timeTableData.value = [
          {
            engName: 'ds',
            cnName: '统计日期',
            columnType: 'DATE',
            columnCat: '3',
            timeSemantics: '业务时间',
            timeGranularity: '日(T+1)',
            standard: '日期标准',
            description: '汇总数据所属业务日期'
          }
        ];
      } else if (data.dataTimeliness === '2') {
        timeTableData.value = [
          {
            engName: 'hour',
            cnName: '统计小时',
            columnType: 'STRING',
            columnCat: '3',
            timeSemantics: '业务时间',
            timeGranularity: '小时(T+h)',
            standard: '时间标准',
            description: '汇总数据所属业务小时'
          }
        ];
      } else if (data.dataTimeliness === '3') {
        timeTableData.value = [
          {
            engName: 'minute',
            cnName: '统计分钟',
            columnType: 'STRING',
            columnCat: '3',
            timeSemantics: '业务时间',
            timeGranularity: '分钟(T+h)',
            standard: '时间标准',
            description: '汇总数据所属业务分钟'
          }
        ];
      } else {
        timeTableData.value = [];
      }
      
      // 指标字段
      derivedTableData.value = data.metricColumnList || [];
      
      timeTableRef.value?.getList();
      granularityTableRef.value?.getList();
      derivedTableRef.value?.getList();
    }
  } catch (error) {
    console.error("获取模型详情失败:", error);
  }
};

const timeTableColumns = [
  { prop: 'engName', label: '字段英文名', minWidth: '120', showOverflowTooltip: true, align: 'left' },
  { prop: 'cnName', label: '字段中文名', minWidth: '120', showOverflowTooltip: true, align: 'left' },
  { prop: 'description', label: '描述', minWidth: '150', showOverflowTooltip: true, align: 'left' },
  { prop: 'columnType', label: '数据类型', width: '100', align: 'left' },
  { prop: 'columnCat', label: '字段角色', width: '100', dict: 'dws_column_cat',  },
  { prop: 'timeSemantics', label: '时间语义', width: '100',align: 'left'  },
  { prop: 'timeGranularity', label: '时间粒度', width: '100' ,align: 'left'},
  { prop: 'standard', label: '字段标准', minWidth: '120', showOverflowTooltip: true, align: 'left' },
];

const granularityTableColumns = [
  { prop: 'engName', label: '字段英文名', minWidth: '120', showOverflowTooltip: true ,align: 'left'},
  { prop: 'cnName', label: '字段中文名', minWidth: '120', showOverflowTooltip: true ,align: 'left'},
  { prop: 'description', label: '描述', minWidth: '150', showOverflowTooltip: true ,align: 'left'},
  { prop: 'columnType', label: '数据类型', width: '100' ,align: 'left'},
  { prop: 'columnCat', label: '字段角色', width: '100', dict: 'dws_column_cat' },
  { prop: 'objName', label: '对应业务对象', width: '120', showOverflowTooltip: true ,align: 'left', slot: 'objName'},
  { prop: 'pkFlag', label: '是否主键', width: '80', align: 'center', slot: 'isPk' },
  { prop: 'dataElemName', label: '数据标准', minWidth: '120', showOverflowTooltip: true ,align: 'left'},
];

const derivedTableColumns = [
  { prop: 'engName', label: '指标英文名', minWidth: '150', showOverflowTooltip: true },
  { prop: 'cnName', label: '指标中文名', minWidth: '120', showOverflowTooltip: true },
  { prop: 'caliber', label: '指标口径', minWidth: '180', showOverflowTooltip: true },
  { prop: 'atomicName', label: '原子指标', minWidth: '100', showOverflowTooltip: true },
  { prop: 'bizConditionName', label: '业务限定', minWidth: '100', showOverflowTooltip: true },
  { prop: 'statisticPeriod', label: '统计周期', width: '100' },
  { prop: 'columnType', label: '数据类型', width: '120' },
  { prop: 'unitName', label: '度量单位', width: '80', align: 'center' },
  { prop: 'sourceTable', label: '来源逻辑表', minWidth: '150', showOverflowTooltip: true },
  { prop: 'description', label: '描述', minWidth: '150', showOverflowTooltip: true },
];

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

onMounted(() => {
  fetchModelDetail();
});
</script>

<style scoped lang="scss">
.field-group-container {
  padding: 10px;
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