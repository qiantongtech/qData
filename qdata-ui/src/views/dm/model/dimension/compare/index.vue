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
    :detailItems="detailItems"
    :fetchApi="getLogicalModel"
    :versionListApi="listDmModelLog"
    :compareApi="compareDmModelLog"
    sessionKey="compare_dpModelDetail"
    :compareValueGetter="compareValueGetter"
  >
    <!-- 中文名称 -->
    <template #cnName="{ data, changeClass }">
      <span :class="changeClass">
        {{ data.chineseName || data.modelComment || data.modelName || "-" }}
      </span>
    </template>
    
    <!-- 英文名称 -->
    <template #englishName="{ data, changeClass }">
      <span :class="changeClass">
        {{ data.tableNameNotation || data.englishName || "-" }}
      </span>
    </template>
    
    <!-- 归属信息 -->
    <template #belongInfo="{ data, changeClass }">
      <div :class="changeClass" class="flex-center text-ellipsis">
        <img
          :src="getIcon(data.dataSectionIcon)"
          alt=""
          width="16"
          class="mr5 ml5"
        />
        <span class="mr5">{{ data.subjectGroup || data.dataSectionName || "-" }}</span>
        <span class="mr5 separator"> / </span>
        <span>{{ data.subjectDomain || data.themeDomainName || "-" }}</span>
      </div>
    </template>

    <!-- 业务对象 -->
    <template #businessObject="{ data, changeClass }">
      <span :class="changeClass">
        {{ data.entityName || "-" }}
      </span>
    </template>

    <!-- 数据时效 -->
    <template #dataTimeliness="{ data, changeClass }">
      <span :class="changeClass">
        <qt-dict-tag
          v-if="data.dataTimeliness"
          :options="dm_model_data_timeliness"
          :value="data.dataTimeliness"
        />
        <span v-else>-</span>
      </span>
    </template>

    <!-- 维度类型 -->
    <template #dimensionType="{ data, changeClass }">
      <span :class="changeClass">
        <qt-dict-tag
          v-if="data.objType"
          :options="dm_entity_obj_type"
          :value="data.objType"
        />
        <span v-else>-</span>
      </span>
    </template>

    <!-- 字段数 -->
    <template #columnCount="{ data, changeClass }">
      <span :class="changeClass">
        {{ (data.fieldCount != null ? data.fieldCount : (data.columnCount != null ? data.columnCount : "-")) }}个
      </span>
    </template>

    <!-- 负责人 -->
    <template #ownerDisplay="{ data, changeClass }">
      <span :class="changeClass">
        {{ formatPerson(data.ownerName || data.contact, data.ownerPhone || data.contactNumber) }}
      </span>
    </template>
    
    <!-- 描述 -->
    <template #description="{ data, changeClass }">
      <span :class="changeClass">
        {{ data.description || data.remark || "-" }}
      </span>
    </template>
  </base-version-compare>
</template>

<script setup name="DmDimensionTableVersionCompare">
import { computed, getCurrentInstance } from "vue";
import BaseVersionCompare from "@/views/dm/model/components/version/components/baseVersionCompare/index.vue";
import { getLogicalModel } from "@/api/dm/model/model";
import { listDmModelLog, compareDmModelLog } from "@/api/dm/model/modelLog";
import defaultSectionIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";

const { proxy } = getCurrentInstance();
const { dm_model_data_timeliness, dm_entity_obj_type } = proxy.useDict("dm_model_data_timeliness", "dm_entity_obj_type");

const getIcon = (icon) => {
  if (!icon || icon === "default") return defaultSectionIcon;
  if (/^(https?:)?\/\//.test(icon)) return icon;
  return `${import.meta.env.VITE_APP_BASE_API}${
    icon.startsWith("/") ? "" : "/"
  }${icon}`;
};

const detailItems = computed(() => [
  {
    label: "中文名称",
    key: "cnName",
    slot: "cnName",
    span: 12,
  },
  {
    label: "英文名称",
    key: "englishName",
    slot: "englishName",
    span: 12,
  },
  { 
    label: "归属信息", 
    key: "belongInfo", 
    slot: "belongInfo", 
    span: 12,
    className: "mt2 mb2",
  },
  { 
    label: "业务对象", 
    key: "businessObject", 
    slot: "businessObject", 
    span: 12,
    className: "mt2 mb2",
  },
  { 
    label: "数据时效", 
    key: "dataTimeliness", 
    slot: "dataTimeliness", 
    span: 12 
  },
  { 
    label: "维度类型", 
    key: "dimensionType", 
    slot: "dimensionType", 
    span: 12 
  },
  { 
    label: "字段数", 
    key: "columnCount", 
    slot: "columnCount", 
    span: 12,
    className: "mt2 mb2",
  },
  { 
    label: "负责人", 
    key: "ownerDisplay", 
    slot: "ownerDisplay", 
    span: 12,
    className: "mt2 mb2",
  },
  {
    label: "描述",
    key: "description",
    slot: "description",
    span: 24,
    className: "row-full",
  },
]);

function formatPerson(name, phone) {
  const displayName = name || '-';
  return phone ? `${displayName}/${phone}` : displayName;
}

const compareValueGetter = (prop, data) => {
  if (prop === "cnName") {
    return data.chineseName || data.modelComment || data.modelName || "";
  } else if (prop === "englishName") {
    return data.tableNameNotation || data.englishName || "";
  } else if (prop === "belongInfo") {
    return `${data.subjectGroup || data.dataSectionName || ""}-${data.subjectDomain || data.themeDomainName || ""}`;
  } else if (prop === "businessObject") {
    return data.entityName || "";
  } else if (prop === "dataTimeliness") {
    return data.dataTimeliness || "";
  } else if (prop === "dimensionType") {
    return data.objType || "";
  } else if (prop === "columnCount") {
    return (data.fieldCount != null ? data.fieldCount : (data.columnCount != null ? data.columnCount : ""));
  } else if (prop === "ownerDisplay") {
    return formatPerson(data.ownerName || data.contact, data.ownerPhone || data.contactNumber);
  } else if (prop === "description") {
    return data.description || data.remark || "";
  }
  return data[prop];
};
</script>

<style lang="scss" scoped>
.separator {
  color: var(--qt-text-secondary);
}
</style>
