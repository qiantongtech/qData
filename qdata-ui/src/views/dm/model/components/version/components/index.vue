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
  <base-version-compare
    :key="activeKey"
    :detailItems="detailItems"
    :fetchApi="getDpModel"
    :versionListApi="listDmModelLog"
    :compareApi="compareDmModelLog"
    sessionKey="compare_dpModelDetail"
    :compareValueGetter="compareValueGetter"
  >
    <template #tableNameNotation="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.tableNameNotation || data.englishName || data.modelName || '-'">
        {{ data.tableNameNotation || data.englishName || data.modelName || "-" }}
      </span>
    </template>
    <template #belongInfo="{ data, changeClass }">
      <div :class="changeClass">
        <div class="flex-center text-ellipsis">
          <img
            :src="
              getIcon(
                data.dataSectionIcon || data.themeDomainIcon,
                'data-section-default-icon-small.svg'
              )
            "
            alt=""
            width="16"
            class="mr5 ml5"
          />
          <span class="mr5 text-ellipsis" :title="data.subjectGroup || data.dataSectionName || '-'">{{ data.subjectGroup || data.dataSectionName || "-" }}</span>
          <span class="mr5 separator"> / </span>
          <span class="text-ellipsis" :title="data.subjectDomain || data.themeDomainName || '-'">{{ data.subjectDomain || data.themeDomainName || "-" }}</span>
        </div>
      </div>
    </template>
    <template #dataTimeliness="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle">
        <qt-dict-tag
          v-if="data.dataTimeliness"
          :options="dm_model_data_timeliness"
          :value="data.dataTimeliness"
        />
        <span v-else>-</span>
      </span>
    </template>
    <template #businessOrDimension="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle flex-center">
        <qt-dict-tag
          v-if="data.businessType"
          :options="dm_entity_business_type"
          :value="data.businessType"
        />
        <span class="ml5 text-ellipsis" :title="data.entityName || '-'">{{ data.entityName || "-" }}</span>
      </span>
    </template>
    <template #dimensionType="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle">
        <qt-dict-tag
          v-if="data.objType"
          :options="dm_entity_obj_type"
          :value="data.objType"
        />
        <span v-else>-</span>
      </span>
    </template>
    <template #statisticsStr="{ data, changeClass }">
      <div :class="changeClass">
        <div class="flex-center text-ellipsis">
          <qt-tag-clamp
            v-if="data.statisticsStr"
            :maxLines="1"
            :tags="
              Array.isArray(data.statisticsStr)
                ? data.statisticsStr.map((i) => i.name)
                : typeof data.statisticsStr === 'string' &&
                  data.statisticsStr.startsWith('[')
                ? JSON.parse(data.statisticsStr).map((i) => i.name)
                : data.statisticsStr.split(',')
            "
          />
          <span v-else>-</span>
        </div>
      </div>
    </template>
    <template #columnCount="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="(data.columnCount ?? '-') + (data.columnCount != null ? '个' : '')">
        {{ data.columnCount ?? "-" }}{{ data.columnCount != null ? "个" : "" }}
      </span>
    </template>
    <template #metricCount="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="(data.metricCount ?? '-') + (data.metricCount != null ? '个' : '')">
        {{ data.metricCount ?? "-" }}{{ data.metricCount != null ? "个" : "" }}
      </span>
    </template>
    <template #description="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.description || '-'">
        {{ data.description || "-" }}
      </span>
    </template>
    <!-- Source Table Specific Slots -->
    <template #cnName="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.cnName || data.modelComment || data.modelName || '-'">
        {{ data.cnName || data.modelComment || data.modelName || "-" }}
      </span>
    </template>
    <template #sourceSystemName="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.sourceSystemName || '-'">
        {{ data.sourceSystemName || "-" }}
      </span>
    </template>
    <template #datasourceName="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" style="display: inline-flex; align-items: center;">
        <qt-tag-group
          v-if="data.dbType"
          :datasource-type="data.dbType"
          :label="data.datasourceName"
        />
        <span v-else class="text-ellipsis" :title="data.datasourceName || '-'">{{ data.datasourceName || "-" }}</span>
      </span>
    </template>
    <template #sourceLocation="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" style="display: inline-flex; align-items: center;">
        <qt-tag-group
          v-if="data.dbType"
          :datasource-type="data.dbType"
          :label="data.datasourceName"
        />
        <span v-else class="text-ellipsis" :title="data.datasourceName || '-'">{{ data.datasourceName || "-" }}</span>
      </span>
    </template>
    <template #ownerDisplay="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.ownerDisplay || formatPerson(data.contactName || data.ownerName || data.contact, data.contactNumber || data.ownerPhone)">
        {{ data.ownerDisplay || formatPerson(data.contactName || data.ownerName || data.contact, data.contactNumber || data.ownerPhone) }}
      </span>
    </template>
    <template #englishName="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.tableNameNotation || data.englishName || data.modelName || '-'">
        {{ data.tableNameNotation || data.englishName || data.modelName || "-" }}
      </span>
    </template>
    <template #creatorDisplay="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.creatorDisplay || formatPerson(data.creatorName || data.createBy, data.creatorPhone)">
        {{ data.creatorDisplay || formatPerson(data.creatorName || data.createBy, data.creatorPhone) }}
      </span>
    </template>
    <template #createTime="{ data, changeClass }">
      <span :class="changeClass" class="text-ellipsis inline-block max-w-full align-middle" :title="data.createTime || '-'">
        {{ data.createTime || "-" }}
      </span>
    </template>
  </base-version-compare>
</template>

<script setup name="DmSummaryLogicTableVersionCompare">
import { computed, getCurrentInstance, ref, onActivated, onMounted } from "vue";
import { useRoute } from "vue-router";

import { getDpModel } from "@/api/dp/model/model";
import { listDmModelLog, compareDmModelLog } from "@/api/dm/model/modelLog";

import QtTagClamp from "@/components/QtTagClamp/index.vue";
import BaseVersionCompare from "./baseVersionCompare/index.vue";

import defaultSectionIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import defaultSummaryIcon from "@/assets/modules/dm/icons/model/summary-logic-table.svg";

const { proxy } = getCurrentInstance();
const route = useRoute();
const { dm_model_data_timeliness, dm_entity_business_type, dm_entity_obj_type } = proxy.useDict("dm_model_data_timeliness", "dm_entity_business_type", "dm_entity_obj_type");

const isSourceTable = computed(() => route.path.includes("/sourceTable"));
const isFactTable = computed(() => route.path.includes("/fact"));

const getIcon = (icon, defaultName = "summary-logic-table.svg") => {
  if (!icon || icon === "default") {
    return defaultName === "data-section-default-icon-small.svg" ? defaultSectionIcon : defaultSummaryIcon;
  }
  if (/^(https?:)?\/\//.test(icon)) return icon;
  return import.meta.env.VITE_APP_BASE_API + (icon.startsWith("/") ? "" : "/") + icon;
};

const activeKey = ref(0);

onMounted(() => {
  activeKey.value++;
});

onActivated(() => {
  activeKey.value++;
});

const detailItems = computed(() => {
  // 依赖 activeKey 使其在 activated 时重新计算
  activeKey.value;
  const sessionDetailItems = sessionStorage.getItem("compare_detailItems");
  if (sessionDetailItems) {
    try {
      return JSON.parse(sessionDetailItems);
    } catch (e) {
      console.error("Failed to parse compare_detailItems from sessionStorage", e);
    }
  }

  if (isSourceTable.value) {
    return [
      { label: "中文名称", key: "cnName", slot: "cnName", span: 12 },
      { label: "英文名称", key: "englishName", slot: "englishName", span: 12 },
      { label: "来源系统", key: "sourceSystemName", slot: "sourceSystemName", span: 12, className: "mt2 mb2" },
      { label: "来源位置", key: "datasourceName", slot: "datasourceName", span: 12, className: "mt2 mb2" },
      { label: "字段数", key: "columnCount", slot: "columnCount", span: 12, className: "mt12" },
      { label: "负责人", key: "ownerDisplay", slot: "ownerDisplay", span: 12, className: "mt12" },
      {
        label: "描述",
        key: "description",
        slot: "description",
        span: 24,
        className: "row-full mt2 mb2",
      },
    ];
  }

  if (isFactTable.value) {
    return [
      { label: "中文名称", key: "cnName", slot: "cnName", span: 12 },
      { label: "英文名称", key: "englishName", slot: "englishName", span: 12 },
      { label: "归属信息", key: "belongInfo", slot: "belongInfo", span: 12,  className: "mt2 mb2" },
      { label: "业务对象", key: "businessOrDimension", slot: "businessOrDimension", span: 12, className: "mt2 mb2" },
      { label: "数据时效", key: "dataTimeliness", slot: "dataTimeliness", span: 12, className: "mt12" },
      { label: "维度类型", key: "dimensionType", slot: "dimensionType", span: 12, className: "mt12" },
      { label: "字段数", key: "columnCount", slot: "columnCount", span: 12,    className: "mt2 mb2"
 },
      { label: "负责人", key: "ownerDisplay", slot: "ownerDisplay", span: 12,    className: "mt2 mb2"
 },
      {
        label: "描述",
        key: "description",
        slot: "description",
        span: 24,
      },
    ];
  }

  return [
    {
      label: "汇总表英文名",
      key: "tableNameNotation",
      slot: "tableNameNotation",
      span: 12,
    },
    { label: "归属信息", key: "belongInfo", slot: "belongInfo", span: 12 },
    {
      label: "统计时效",
      key: "dataTimeliness",
      slot: "dataTimeliness",
      span: 12,
      className: "mt2 mb2"
    },
  
    { label: "统计粒度", key: "statisticsStr", slot: "statisticsStr", span: 12,  className: "mt2 mb2" },
    { label: "字段数", key: "columnCount", slot: "columnCount", span: 12, className: "mt12" },
    { label: "指标数", key: "metricCount", slot: "metricCount", span: 12, className: "mt12" },
    {
      label: "描述",
      key: "description",
      slot: "description",
      span: 24,
        className: "mt2 mb2"
    },
  ];
});

const formatPerson = (name, phone) => {
  const displayName = name || "-";
  return phone ? `${displayName}/${phone}` : displayName;
};

const compareValueGetter = (prop, data) => {
  if (prop === "belongInfo") {
    return `${data.subjectGroup || data.dataSectionName || ""}-${data.subjectDomain || data.themeDomainName || ""}`;
  } else if (prop === "businessOrDimension") {
    return `${data.businessType || ""}-${data.entityName || ""}`;
  } else if (prop === "dimensionType") {
    return data.objType || "";
  } else if (prop === "tableNameNotation" || prop === "englishName") {
    return data.tableNameNotation || data.englishName || data.modelName || "";
  } else if (prop === "cnName") {
    return data.cnName || data.modelComment || data.modelName || "";
  } else if (prop === "ownerDisplay") {
    return data.ownerDisplay || formatPerson(data.contactName || data.ownerName || data.contact, data.contactNumber || data.ownerPhone);
  } else if (prop === "creatorDisplay") {
    return data.creatorDisplay || formatPerson(data.creatorName || data.createBy, data.creatorPhone);
  }
  return data[prop];
};
</script>

<style lang="scss" scoped>
.separator {
  color: var(--qt-text-secondary);
}
</style>
