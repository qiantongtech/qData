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
  <div class="app-container derived-version-compare" v-loading="loading">
    <el-empty
      v-if="!loading && !options.length"
      :description="optionsFailed ? '版本加载失败，请重试' : '暂无版本记录'"
    >
      <el-button v-if="optionsFailed" type="primary" plain @click="loadVersions"
        >重新加载</el-button
      >
    </el-empty>
    <template v-else>
      <qt-guide-tip-panel
        v-if="pairFailed"
        title="版本详情加载失败，请重试"
        type="warning"
        class="mb15"
      >
        <el-button link type="primary" @click="loadPair">重新加载</el-button>
      </qt-guide-tip-panel>
      <div class="version-info">
        <section
          v-for="(side, index) in sides"
          :key="side.key"
          class="border-item"
        >
          <div class="border-item-head">
            <div class="head-left">
              <span class="head-title">{{
                index === 0 ? "基准版本" : "对比版本"
              }}</span>
              <span v-if="index === 0" class="legend-text legend-colors">
                <span class="legend-danger">红色</span>代表删除，<span
                  class="legend-success"
                  >绿色</span
                >代表新增，<span class="legend-warning">黄色</span>代表修改
              </span>
            </div>
            <el-select
              :model-value="side.selected"
              class="version-select"
              placeholder="请选择版本"
              :aria-label="index === 0 ? '基准版本' : '对比版本'"
              :disabled="loading || !options.length"
              @update:model-value="handleVersionChange(index, $event)"
            >
              <el-option
                v-for="(option, optIndex) in options"
                :key="option.id"
                :value="String(option.id)"
                :label="
                  formatMetricVersion(option.version) +
                  (optIndex === 0 ? ' (最新)' : '')
                "
              />
            </el-select>
          </div>
          <qt-detail-header
            v-if="ready"
            :data="side.snapshot"
            :items="detailItems"
            mode="free"
          >
            <template #versionField="{ item, data }">
              <div
                class="field-value"
                :class="{
                  'field-changed': changedFields.has(item.key),
                  'field-wide': item.wide,
                }"
              >
                <qt-dict-tag
                  v-if="
                    item.dict && data[item.key] != null && data[item.key] !== ''
                  "
                  :options="dictionaries[item.dict]"
                  :value="String(data[item.key])"
                />
                <template v-else-if="item.key === 'belongInfo'">
                  <img
                    :src="getIcon(data.dataSectionIcon)"
                    alt=""
                    width="16"
                    height="16"
                  />
                  <span :title="derivedFieldText(item, data)">{{
                    derivedFieldText(item, data)
                  }}</span>
                </template>
                <template v-else-if="item.key === 'tags'">
                  <el-tag
                    v-for="(tag, tagIndex) in collectionLabels(data.tags)"
                    :key="tagIndex"
                    size="small"
                    >{{ tag }}</el-tag
                  >
                  <span v-if="!collectionLabels(data.tags).length">-</span>
                </template>
                <span v-else :title="derivedFieldText(item, data)">{{
                  derivedFieldText(item, data)
                }}</span>
              </div>
            </template>
          </qt-detail-header>
          <el-empty v-else-if="!loading" description="暂无版本详情" />
        </section>
      </div>
    </template>
  </div>
</template>

<script setup name="DmMetricDerivedVersionCompare">
import {
  computed,
  getCurrentInstance,
  onBeforeUnmount,
  reactive,
  ref,
  watch,
} from "vue";
import { ElMessage } from "element-plus";
import { useRoute } from "vue-router";
import QtDetailHeader from "@/components/QtDetailHeader/index.vue";
import {
  metricVersionOptions,
  metricVersionDetail,
} from "@/api/dm/metric/version";
import defaultSectionIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";
import { formatVersion } from "@/utils/anivia";

// 指标版本从 1 开始，展示从 V1.0.0 开始，与已有指标比对页一致。
function formatMetricVersion(value) {
  const version = Number(value);
  return Number.isInteger(version) && version > 0
    ? formatVersion(version - 1)
    : "-";
}

const derivedVersionFields = [
  { label: "中文名称", key: "name" },
  { label: "英文名称", key: "engName" },
  {
    label: "归属信息",
    key: "belongInfo",
    keys: [
      "dataSectionId",
      "dataSectionName",
      "themeDomainId",
      "themeDomainName",
    ],
  },
  {
    label: "所属汇总逻辑表",
    key: "summaryTableName",
    keys: ["summaryTableId", "summaryTableName", "summaryTableComment"],
  },
  {
    label: "统计粒度",
    key: "grains",
    ids: "statisticsEntityIds",
    collection: true,
  },
  {
    label: "原子指标",
    key: "atomicName",
    keys: ["atomicId", "atomicName", "atomicEngName"],
  },
  {
    label: "统计周期",
    key: "statisticPeriod",
    dict: "dm_metric_derived_statistic_period",
  },
  {
    label: "业务限定",
    key: "conditions",
    ids: "bizConditionIds",
    collection: true,
  },
  {
    label: "数据时效",
    key: "dataTimeliness",
    dict: "dm_model_data_timeliness",
  },
  { label: "数据类型", key: "dataType" },
  { label: "度量单位", key: "unitName", keys: ["unitId", "unitName"] },
  { label: "标签", key: "tags", collection: true },
  {
    label: "负责人",
    key: "ownerUserName",
    keys: ["ownerUserId", "ownerUserName", "ownerUserContactNumber"],
  },
  {
    label: "创建人",
    key: "createBy",
    keys: ["creatorId", "createBy", "createUserContactNumber"],
  },
  { label: "指标口径", key: "caliber", wide: true },
  { label: "描述", key: "description", wide: true },
];

const scalar = (value) => (value == null ? "" : String(value));
function collectionLabels(values) {
  return (Array.isArray(values) ? values : [])
    .map((value) => {
      if (value == null) return "";
      return typeof value === "object"
        ? scalar(value.label ?? value.name ?? value.id)
        : scalar(value);
    })
    .filter(Boolean);
}

function normalizeCollection(values) {
  return [
    ...new Set(
      (Array.isArray(values) ? values : [])
        .filter((v) => v != null)
        .map((value) => {
          if (typeof value !== "object") return scalar(value);
          return JSON.stringify([
            scalar(value.id ?? value.value),
            scalar(value.label ?? value.name),
          ]);
        })
    ),
  ].sort();
}

function derivedFieldValue(field, snapshot = {}) {
  if (field.collection) {
    return JSON.stringify([
      normalizeCollection(snapshot[field.key]),
      field.ids ? normalizeCollection(snapshot[field.ids]) : [],
    ]);
  }
  return JSON.stringify(
    (field.keys || [field.key]).map((key) => scalar(snapshot[key]))
  );
}

function derivedFieldText(field, snapshot = {}) {
  const join = (values) =>
    values.filter((v) => v != null && v !== "").join(" / ") || "-";
  if (field.collection)
    return collectionLabels(snapshot[field.key]).join("、") || "-";
  if (field.key === "belongInfo")
    return join([snapshot.dataSectionName, snapshot.themeDomainName]);
  if (field.key === "ownerUserName")
    return join([
      snapshot.ownerUserName || snapshot.ownerUserId,
      snapshot.ownerUserContactNumber,
    ]);
  if (field.key === "createBy")
    return join([
      snapshot.createBy || snapshot.creatorId,
      snapshot.createUserContactNumber,
    ]);
  return scalar(snapshot[field.key]) || "-";
}

function versionSnapshot(record) {
  if (!record || typeof record !== "object") return null;
  const snapshot = record.snapshot ?? record;
  return snapshot &&
    typeof snapshot === "object" &&
    !Array.isArray(snapshot) &&
    Object.keys(snapshot).length
    ? snapshot
    : null;
}

const route = useRoute();
const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "dm_model_data_timeliness",
  "dm_metric_derived_statistic_period"
);
const dictionaries = computed(() =>
  Object.fromEntries(
    Object.entries(dicts).map(([key, value]) => [key, value.value || []])
  )
);
const options = ref([]);
const loading = ref(false);
const optionsFailed = ref(false);
const pairFailed = ref(false);
const sides = reactive([
  { key: "baseline", selected: "", snapshot: null },
  { key: "comparison", selected: "", snapshot: null },
]);
let generation = 0;
const ready = computed(() => sides.every((side) => side.snapshot));
const changedFields = computed(
  () =>
    new Set(
      ready.value
        ? derivedVersionFields
            .filter(
              (field) =>
                derivedFieldValue(field, sides[0].snapshot) !==
                derivedFieldValue(field, sides[1].snapshot)
            )
            .map((field) => field.key)
        : []
    )
);
const detailItems = derivedVersionFields.map((field) => ({
  ...field,
  span: field.wide ? 24 : 12,
  slot: "versionField",
}));

function getIcon(icon) {
  if (!icon || icon === "default") return defaultSectionIcon;
  if (/^(https?:)?\/\//.test(icon)) return icon;
  return `${import.meta.env.VITE_APP_BASE_API}${
    icon.startsWith("/") ? "" : "/"
  }${icon}`;
}

async function loadVersions() {
  const current = ++generation;
  loading.value = true;
  optionsFailed.value = false;
  pairFailed.value = false;
  options.value = [];
  sides.forEach((side) => {
    side.snapshot = null;
    side.selected = "";
  });
  if (!route.query.id) {
    loading.value = false;
    return;
  }
  try {
    const response = await metricVersionOptions("derived", route.query.id);
    if (current !== generation) return;
    options.value = [...(response.data || [])].sort(
      (a, b) => Number(b.version) - Number(a.version)
    );
    if (!options.value.length) return;
    // 版本列表已按版本号降序排列，index 0 即为最新版本。
    // 基准版本（左侧）固定取最新版本，不再受 route.query.baselineId 影响。
    // 从版本列表页点"版本比对"时，baselineId 实际上是被点击的历史版本，
    // 应该作为对比版本（右侧）来与最新版本做 diff。
    const latestId = String(options.value[0].id);
    sides[0].selected = latestId;
    const valid = (id) =>
      id != null && options.value.some((row) => String(row.id) === String(id));
    // 对比版本优先使用 route.query.comparisonId；否则回退到 route.query.baselineId（版本列表点进来的场景）；
    // 若回退值无效或恰好等于最新版本，兜底为次新版本
    const explicitComparison = valid(route.query.comparisonId)
      ? String(route.query.comparisonId)
      : "";
    const legacyBaselineAsComparison = valid(route.query.baselineId)
      ? String(route.query.baselineId)
      : "";
    let comparison = explicitComparison || legacyBaselineAsComparison;
    if (!comparison || comparison === latestId) {
      comparison = String(options.value[1]?.id ?? options.value[0].id);
    }
    sides[1].selected = comparison;
    await loadPair();
  } catch {
    if (current === generation) optionsFailed.value = true;
  } finally {
    if (current === generation) loading.value = false;
  }
}

function validateVersionPair(selectedIds = sides.map((side) => side.selected)) {
  const baseline = options.value.find(
    (option) => String(option.id) === String(selectedIds[0])
  );
  const comparison = options.value.find(
    (option) => String(option.id) === String(selectedIds[1])
  );
  if (
    baseline &&
    comparison &&
    Number(comparison.version) > Number(baseline.version)
  ) {
    ElMessage.warning("对比版本不得大于基准版本，请重新选择版本");
    return false;
  }
  return true;
}

function handleVersionChange(index, value) {
  const selectedIds = sides.map((side) => side.selected);
  selectedIds[index] = String(value);
  // 先校验再更新下拉值，避免所选版本与当前展示的快照不一致。
  if (!validateVersionPair(selectedIds)) return;
  sides[index].selected = String(value);
  return loadPair();
}

async function loadPair() {
  if (!validateVersionPair()) return;
  const current = ++generation;
  const ownerId = route.query.id;
  loading.value = true;
  pairFailed.value = false;
  sides.forEach((side) => {
    side.snapshot = null;
  });
  try {
    const responses = await Promise.all(
      sides.map((side) =>
        metricVersionDetail("derived", ownerId, side.selected)
      )
    );
    if (current !== generation) return;
    const snapshots = responses.map((response) =>
      versionSnapshot(response.data)
    );
    if (snapshots.some((snapshot) => !snapshot))
      throw new Error("历史快照为空");
    snapshots.forEach((snapshot, index) => {
      sides[index].snapshot = snapshot;
    });
  } catch {
    if (current === generation) pairFailed.value = true;
  } finally {
    if (current === generation) loading.value = false;
  }
}

watch(
  () => [route.query.id, route.query.baselineId, route.query.comparisonId],
  loadVersions,
  { immediate: true }
);
onBeforeUnmount(() => {
  generation++;
});
</script>

<style scoped lang="scss">
@import "@/views/dm/model/components/version/compare.scss";
.derived-version-compare {
  min-height: calc(100vh - 120px);
  height: auto;
  .el-alert {
    margin-bottom: var(--qt-space-3);
  }
  .version-info {
    flex: 1;
    align-items: stretch;
  }
  .border-item {
    padding-bottom: var(--qt-space-5);
    min-width: 0;
  }
  :deep(.pagecont-top) {
    padding: 15px 0 0;
  }
  .field-value {
    display: flex;
    align-items: center;
    gap: 5px;
    max-width: 100%;
    min-width: 0;
    > span {
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    img {
      flex-shrink: 0;
    }
  }
  .field-changed {
    background: var(--el-color-warning-light-9);
    border-radius: var(--qt-radius-small);
  }
  .field-wide {
    white-space: pre-wrap;
    > span {
      white-space: pre-wrap;
      overflow: visible;
      text-overflow: clip;
    }
  }
}
@media (max-width: 992px) {
  .derived-version-compare .border-item {
    min-width: 100%;
  }
}
</style>
