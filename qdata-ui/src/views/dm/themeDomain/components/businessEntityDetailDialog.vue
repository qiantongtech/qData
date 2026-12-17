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
    v-model="dialogVisible"
    title="业务实体详情"
    width="800px"
    destroy-on-close
    draggable
  >
    <el-form v-loading="loading" :model="detailData" label-width="110px" class="column-form">
      <div class="h2-title row-full">基础信息</div>
      <el-form-item label="数据板块" class="row-full">
        <div class="form-readonly">
          <img :src="getDataSectionIconUrl(detailData.dataSectionIcon || dataBoardIcon)" alt="" width="16" class="mr5">
          {{ displayValue(detailData.dataSectionName || dataBoardName) }}
        </div>
      </el-form-item>
      <el-form-item label="所属主题域" class="row-full">
        <div class="form-readonly">{{ displayValue(detailData.domain || detailData.themeDomainName) }}</div>
      </el-form-item>
      <el-form-item label="实体名称" class="row-full">
        <div class="form-readonly">{{ displayValue(detailData.name) }}</div>
      </el-form-item>
      <el-form-item label="实体英文名称" class="row-full">
        <div class="form-readonly">{{ displayValue(detailData.engName || detailData.code) }}</div>
      </el-form-item>
      <el-form-item label="实体类型" class="row-full">
        <div class="form-readonly">{{ displayValue(entityTypeText) }}</div>
      </el-form-item>
      <el-form-item label="对象类型" class="row-full">
        <div class="form-readonly">{{ displayValue(typeText) }}</div>
      </el-form-item>
      <el-form-item label="负责人" class="row-full">
        <div class="form-readonly">{{ displayValue(detailData.ownerUserName)}}</div>
      </el-form-item>
      <el-form-item label="联系方式" class="row-full">
        <div class="form-readonly">{{ displayValue(detailData.ownerUserContactNumber || detailData.contact) }}</div>
      </el-form-item>
      <el-form-item label="描述" class="row-full">
        <div class="form-readonly textarea">{{ displayValue(detailData.description) }}</div>
      </el-form-item>
      <el-form-item label="创建人" class="row-full">
        <div class="form-readonly">{{ displayValue(detailData.createBy || detailData.creator) }}</div>
      </el-form-item>
      <el-form-item label="创建时间" class="row-full">
        <div class="form-readonly">{{ formatDateTime(detailData.createTime) }}</div>
      </el-form-item>
      <el-form-item label="修改人" class="row-full">
        <div class="form-readonly">{{ displayValue(detailData.updateBy) }}</div>
      </el-form-item>
      <el-form-item label="修改时间" class="row-full">
        <div class="form-readonly">{{ formatDateTime(detailData.updateTime) }}</div>
      </el-form-item>

      <template v-if="showRelationSection">
              <div class="h2-title row-full">关系配置</div>
        <el-form-item v-if="isNormalObject" label="继承自实体" class="row-full">
          <div class="form-readonly">{{ entityName(detailData.parentEntityId) }}</div>
        </el-form-item>
        <el-form-item label="关联实体" class="row-full">
          <div class="form-readonly multiline">{{ relatedEntityText }}</div>
        </el-form-item>
        <template v-if="isBusinessProcess">
          <el-form-item label="前序业务流程" class="row-full">
            <div class="form-readonly multiline">{{ entityNames(detailData.beforeEntityIds) }}</div>
          </el-form-item>
          <el-form-item label="流程事件" class="row-full">
            <div class="form-readonly multiline">{{ entityNames(detailData.flowEventIds) }}</div>
          </el-form-item>
        </template>
      </template>
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, ref, watch } from "vue";
import { getDmEntity } from "@/api/dm/entity/entity";
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  entity: { type: Object, default: () => ({}) },
  entityId: { type: [Number, String], default: null },
  entityOptions: { type: Array, default: () => [] },
  dataBoardName: { type: String, default: "" },
  dataBoardIcon: { type: String, default: "" },
});

const emit = defineEmits(["update:modelValue"]);

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value),
});

const detailData = ref({});
const loading = ref(false);
// 双向展示只用于只读详情，编辑表单仍使用原有出向 relEntityIds。
const relatedEntityText = computed(() => {
  const names = detailData.value.relatedEntityNames;
  if (names != null) return Object.values(names).join("、") || "-";
  const ids = [...new Set([
    ...toArray(detailData.value.relEntityIds),
    ...toArray(detailData.value.relatedByEntityIds),
  ].map(String))];
  return entityNames(ids);
});

watch(
  () => dialogVisible.value,
  async (visible) => {
    if (visible) {
      if (props.entityId) {
        loading.value = true;
        try {
          const res = await getDmEntity(props.entityId);
          detailData.value = res.data || {};
        } catch (error) {
          console.error("Failed to fetch entity detail:", error);
          detailData.value = { ...props.entity };
        } finally {
          loading.value = false;
        }
      } else {
        detailData.value = { ...props.entity };
      }
    } else {
      detailData.value = {};
    }
  },
  { immediate: true }
);

const isNormalObject = computed(() => String(detailData.value.entityType) === "1" && String(detailData.value.objType) !== "2");
const isHierarchicalObject = computed(() => String(detailData.value.entityType) === "1" && String(detailData.value.objType) === "2");
const isBusinessProcess = computed(() => String(detailData.value.entityType) === "2" && String(detailData.value.businessType) === "2");
const showRelationSection = computed(() => detailData.value.entityType && (!isHierarchicalObject.value
  || Object.keys(detailData.value.relatedEntityNames || {}).length > 0
  || toArray(detailData.value.relatedByEntityIds).length > 0));

// Helper computed properties to display text
const entityTypeText = computed(() => {
  if (detailData.value.entityTypeText) return detailData.value.entityTypeText;
  if (String(detailData.value.entityType) === "2") return "业务活动";
  if (String(detailData.value.entityType) === "1") return "业务对象";
  return "-";
});

const typeText = computed(() => {
  if (detailData.value.type) return detailData.value.type;
  if (String(detailData.value.entityType) === "2") {
    return String(detailData.value.businessType) === "2" ? "业务流程" : "业务事件";
  } else if (String(detailData.value.entityType) === "1") {
    return String(detailData.value.objType) === "2" ? "层级对象" : "普通对象";
  }
  return "-";
});

function displayValue(value) {
  return value === null || value === undefined || value === "" ? "-" : value;
}

function toArray(value) {
  if (value === null || value === undefined || value === "") return [];
  if (Array.isArray(value)) return value;
  return String(value).split(",").map((item) => item.trim()).filter(Boolean);
}

function entityName(id) {
  if (id === null || id === undefined || id === "") return "-";
  return props.entityOptions.find((item) => String(item.id) === String(id))?.name || "-";
}

function entityNames(ids) {
  const names = toArray(ids).map(entityName).filter((name) => name !== "-");
  return names.length ? names.join("、") : "-";
}

function formatDateTime(value) {
  if (!value) return "-";
  if (typeof value === "string") return value.replace("T", " ").slice(0, 19);
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "-";
  const pad = (number) => String(number).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`;
}

function getDataSectionIconUrl(icon) {
  const path = icon ? `${import.meta.env.VITE_APP_BASE_API}${icon}` : dataSectionDefaultIcon;
  return new URL(path, window.location.origin).href;
}
</script>

