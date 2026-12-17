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
    <qt-detail-header
      :show="showSearch"
      :data="dpModelDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'validFlag',
        statusOptions: statusOptions,
      }"
      :items="detailItems"
      mode="free"
    >
      <template #belongInfo="{ data }">
        <div class="flex-center text-ellipsis">
          <el-tooltip content="归属信息" placement="top">
            <img
              :src="
                getIcon(
                  data.dataSectionIcon,
                  'data-section-default-icon-small.svg',
                  'model'
                )
              "
              alt=""
              width="16"
              class="mr5"
            />
          </el-tooltip>
          <span class="mr5">{{ data.dataSectionName || "-" }} /
            {{ data.themeDomainName || "-" }}</span>
        </div>
      </template>
      <template #entityName="{ data }">
        <div class="flex-center text-ellipsis">
          <el-tooltip
            :content="getEntityDisplayInfo(data).label"
            placement="top"
          >
            <img
              :src="getEntityDisplayInfo(data).icon"
              alt=""
              width="16"
              class="mr5"
            />
          </el-tooltip>
          <span class="mr5">{{ data.entityName || "-" }} /
            {{ data.entityEngName || "-" }}</span>
        </div>
      </template>
    </qt-detail-header>
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <el-tab-pane label="派生指标" name="1" lazy>
          <dm-metric-derived v-if="dpModelDetail.id" :key="dpModelDetail.id" :biz-condition-id="dpModelDetail.id" />
        </el-tab-pane>
        <el-tab-pane label="版本与变更" name="4" lazy>
          <versionChange v-if="activeName === '4'" :dpModelDetail="dpModelDetail" />
        </el-tab-pane>
        <el-tab-pane label="基本信息" name="0">
          <div class="basicInfo">
            <qt-descriptions
              :column="2"
              :data="dpModelDetail"
              :items="tabDetailItems"
              :border="true"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="BizConditionDetail">
import {
  ref,
  reactive,
  toRefs,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import { useRoute } from "vue-router";
import versionChange from "./versionChange.vue";
import DmMetricDerived from "@/views/dm/metric/derived/index.vue";
import { getBizCondition } from "@/api/dm/metric/bizCondition";
import {
  getEntityIcon,
  getEntityInfoByCat,
} from "@/views/dm/model/components/businessEntitySelector.vue";

const { proxy } = getCurrentInstance();
const {
  dm_model_data_timeliness,
  dm_metric_configuration_type,
  dm_metric_computational_logic_way,
} = proxy.useDict(
  "dm_model_data_timeliness",
  "dm_metric_configuration_type",
  "dm_metric_computational_logic_way"
);

const route = useRoute();

const activeName = ref("1");
const showSearch = ref(true);

const statusOptions = ref([
  { value: true, label: "启用", elTagType: "success" },
  { value: false, label: "禁用", elTagType: "danger" },
]);

const data = reactive({
  dpModelDetail: {},
});

const { dpModelDetail } = toRefs(data);

const getIcon = (
  icon,
  defaultName = "biz-condition.svg",
  folder = "metric"
) => {
  if (icon) {
    return import.meta.env.VITE_APP_BASE_API + icon;
  }
  return new URL(
    `../../../../../assets/modules/dm/icons/${folder}/${defaultName}`,
    import.meta.url
  ).href;
};

/**
 * 获取实体展示信息（图标和标签）
 * @param {Object} row 实体数据
 * @returns {Object} { label, icon }
 */
const getEntityDisplayInfo = (row) => {
  const entityType = String(row.entityType ?? "");
  const businessType = String(row.businessType ?? "");
  const objType = String(row.objType ?? "");

  if (entityType === "2") {
    // 业务活动
    if (businessType === "2") {
      // 业务流程
      return getEntityInfoByCat("6");
    } else {
      // 业务事件
      return getEntityInfoByCat("5");
    }
  } else {
    // 业务对象
    if (objType === "2") {
      // 层级对象
      return {
        label: "层级对象",
        icon: getEntityIcon("layer-object.svg"),
      };
    } else {
      // 普通对象
      return getEntityInfoByCat("1");
    }
  }
};

const detailItems = computed(() => [
  { label: "业务限定英文名", key: "engName" },
  {
    label: "归属信息",
    key: "belongInfo",
    slot: "belongInfo",
  },
  { label: "来源主表", key: "tableNameNotation" },
  {
    label: "描述",
    key: "description",
    span: 24,
  },

  { label: "业务实体", key: "entityName" },

  {
    label: "数据时效",
    key: "dataTimeliness",
    dictOptions: dm_model_data_timeliness.value,
  },
  { label: "创建时间", key: "createTime" },
]);

const scalar = value => value == null ? '' : String(value);

function displayDate(value) {
  if (value == null || value === '') return '-';
  if (!/^\d{12,13}$/.test(String(value))) return String(value);
  const date = new Date(Number(value));
  if (Number.isNaN(date.getTime())) return String(value);
  const pad = number => String(number).padStart(2, '0');
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
}

function normalizedSegments(snapshot) {
  return (snapshot.segmentLogicList || []).map(row => ({
    beginDate: scalar(row.beginDate), endDate: scalar(row.endDate), computationalLogic: scalar(row.computationalLogic),
  }));
}

function normalizedTree(snapshot) {
  const rows = snapshot.logicTreeList || [];
  const segmentIds = new Map((snapshot.segmentLogicList || []).map((row, index) => [scalar(row.id), index]));
  const ids = new Map(rows.map((row, index) => [scalar(row.id), index]));
  return rows.map(row => ({
    parent: !row.parentId || scalar(row.parentId) === '0' ? null : ids.get(scalar(row.parentId)),
    segment: row.segmentLogicId == null ? null : segmentIds.get(scalar(row.segmentLogicId)),
    relation: scalar(row.relation), operator: scalar(row.operator),
    baseId: scalar(row.baseBizConditionId), baseName: scalar(row.baseBizConditionName),
    description: scalar(row.description),
  }));
}

const tabDetailItems = computed(() => [
  {
    label: "业务限定类型",
    key: "configurationType",
    dictOptions: dm_metric_configuration_type.value,
  },
  {
    label: "计算逻辑方式",
    key: "computationalLogicWay",
    dictOptions: dm_metric_computational_logic_way.value,
  },
  { label: "计算逻辑", key: "computationalLogic", span: 2 },
  { label: "时间字段", key: "dateColumn" },
  { label: "时间格式", key: "dateFormat" },
  ...(dpModelDetail.value.logicTreeList?.length ? [{ label: "组合限定逻辑", span: 2,
    formatter: () => {
      const snapshot = dpModelDetail.value;
      return normalizedTree(snapshot).map((row, index) => {
        const parent = row.parent == null ? '' : `（父节点 ${row.parent + 1}）`;
        const segment = row.segment == null ? '' : `（时段 ${row.segment + 1}）`;
        return `${index + 1}. ${row.relation || ''} ${row.operator || ''} ${row.baseName || row.baseId || row.description || '-'}${parent}${segment}`.trim();
      }).join('\n') || '-';
    } }] : []),
  ...(dpModelDetail.value.segmentLogicList?.length ? [{ label: "分时段逻辑", span: 2,
    formatter: () => {
      const snapshot = dpModelDetail.value;
      return normalizedSegments(snapshot).map(row => `${displayDate(row.beginDate)} ～ ${displayDate(row.endDate)}\n${row.computationalLogic || '-'}`).join('\n\n') || '-';
    } }] : []),
  {
    label: "负责人",
    formatter: (v, d) => d.ownerUserName || d.ownerUserId || "-",
  },
  { label: "负责人联系方式", key: "ownerUserContactNumber" },
  { label: "创建人", key: "createBy" },
  { label: "创建人联系方式", key: "createUserContactNumber" },
  { label: "修改人", key: "updateBy" },
  { label: "修改人联系方式", key: "updateUserContactNumber" },
]);

let requestVersion = 0;

watch(
  () => route.query.id,
  (newId) => {
    activeName.value = "1";
    getDetailById(newId);
  },
  { immediate: true }
);

async function getDetailById(id) {
  const version = ++requestVersion;
  dpModelDetail.value = {};
  if (id == null || id === '' || id == -1) return;
  try {
    const response = await getBizCondition(id);
    if (version === requestVersion) dpModelDetail.value = response.data || {};
  } catch {
    // 请求层统一提示错误，切换详情时不保留旧业务限定的数据。
  }
}
</script>

<style scoped lang="scss">
.flex-center {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
}
</style>
