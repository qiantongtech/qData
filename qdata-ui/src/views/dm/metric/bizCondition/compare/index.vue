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
  <div class="app-container metric-version-compare" v-loading="loading">
    <el-empty
      v-if="!loading && !options.length"
      :description="failed ? '版本加载失败，请重试' : '暂无版本记录'"
    />
    <template v-else>
      <div class="version-info">
        <div v-for="(side, index) in sides" :key="side.key" class="border-item">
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
            <div class="version">
              <el-select
                :model-value="side.selected"
                class="version-select"
                placeholder="请选择版本"
                :aria-label="index === 0 ? '基准版本' : '对比版本'"
                :disabled="loading || !options.length"
                @update:model-value="handleVersionChange(index, $event)"
              >
                <el-option
                  v-for="option in options"
                  :key="option.id"
                  :value="String(option.id)"
                  :label="formatMetricVersion(option.version)"
                />
              </el-select>
            </div>
          </div>
          <div class="border-item-body">
            <QtDetailHeader
              v-if="ready"
              :data="getSnapshot(side.record)"
              :items="detailItems"
              mode="free"
              type="dialog"
            >
              <template #versionField="{ item, data }">
                <span :class="item.changeClass" class="version-field-wrapper">
                  <qt-dict-tag
                    v-if="item.dict"
                    :options="dictionaries[item.dict]"
                    :value="dictionaryValue(item, data)"
                  />
                  <template v-else-if="item.key === 'belongInfo'">
                    <div class="flex-center text-ellipsis">
                      <img
                        :src="getIcon(data.dataSectionIcon)"
                        alt=""
                        width="16"
                        class="mr5"
                        style="vertical-align: middle; margin-right: 5px"
                      />
                      <span
                        class="version-field-text"
                        :title="metricFieldText(item, data, dictionaries)"
                        >{{ metricFieldText(item, data, dictionaries) }}</span
                      >
                    </div>
                  </template>
                  <span
                    v-else
                    class="version-field-text"
                    :title="metricFieldText(item, data, dictionaries)"
                    >{{ metricFieldText(item, data, dictionaries) }}</span
                  >
                </span>
              </template>
            </QtDetailHeader>
            <el-empty
              v-else-if="!loading"
              description="版本详情加载失败，请重试"
            />
          </div>
        </div>
      </div>
    </template>
  </div>
</template>
<script setup name="DmMetricBizConditionVersionCompare">
import { computed, getCurrentInstance, reactive, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import QtDetailHeader from "@/components/QtDetailHeader/index.vue";
import { useRoute } from "vue-router";
import {
  metricVersionOptions,
  metricVersionDetail,
} from "@/api/dm/metric/version";
import defaultSectionIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";

const route = useRoute();
const { proxy } = getCurrentInstance();
const dicts = proxy.useDict(
  "dm_model_data_timeliness",
  "dm_metric_configuration_type",
  "dm_metric_computational_logic_way",
  "dm_metric_atomic_aggregate_fun",
  "sys_disable"
);
const dictionaries = computed(() =>
  Object.fromEntries(
    Object.entries(dicts).map(([key, value]) => [key, value.value || []])
  )
);
const options = ref([]);
const loading = ref(false);
const failed = ref(false);
const sides = reactive([
  { key: "baseline", selected: "", record: null },
  { key: "comparison", selected: "", record: null },
]);
let generation = 0;

const getIcon = (icon) => {
  if (!icon || icon === "default") return defaultSectionIcon;
  if (/^(https?:)?\/\//.test(icon)) return icon;
  return `${import.meta.env.VITE_APP_BASE_API}${
    icon.startsWith("/") ? "" : "/"
  }${icon}`;
};

const getSnapshot = (record) => {
  if (!record) return null;
  return record.snapshot && Object.keys(record.snapshot).length > 0
    ? record.snapshot
    : record;
};

// 格式化版本号
function formatMetricVersion(value) {
  const version = Number(value);
  return Number.isInteger(version) && version > 0 ? `V1.0.${version - 1}` : "-";
}

const scalar = (value) => (value == null ? "" : String(value));
function flag(value) {
  if (value === true || value === "true") return "1";
  if (value === false || value === "false") return "0";
  return scalar(value);
}

// 业务限定固定的展示字段
const conditionFields = [
  { label: "中文名称", key: "name", className: "mt2 mb2" },
  { label: "英文名称", key: "engName", className: "mt2 mb2" },
  {
    label: "归属信息",
    key: "belongInfo",
    keys: ["dataSectionIcon", "dataSectionName", "themeDomainName"],
    className: "mt2 mb2",
  },
  {
    label: "来源主表",
    key: "tableNameNotation",
    keys: ["modelId", "tableNameNotation", "modelName"],
    className: "mt2 mb2",
  },
  {
    label: "业务实体",
    key: "entityName",
    keys: ["entityName"],
    className: "mt2 mb2",
  },
  {
    label: "数据时效",
    key: "dataTimeliness",
    dict: "dm_model_data_timeliness",
    className: "mt2 mb2",
  },
  {
    label: "统计周期",
    key: "statisticalPeriod",
    keys: ["dateColumnId", "dateColumn", "dateFormat"],
    className: "mt2 mb2",
  },
  {
    label: "业务限定类型",
    key: "configurationType",
    dict: "dm_metric_configuration_type",
    className: "mt2 mb2",
  },
  {
    label: "计算逻辑方式",
    key: "computationalLogicWay",
    dict: "dm_metric_computational_logic_way",
    className: "mt2 mb2",
  },
  {
    label: "负责人",
    key: "ownerUserName",
    keys: ["ownerUserName", "ownerUserId", "ownerUserContactNumber"],
    className: "mt2 mb2",
  },
  {
    label: "创建人",
    key: "createBy",
    keys: ["createBy", "creatorId", "createUserContactNumber"],
    className: "mt2 mb2",
    wide: true,
  },
  {
    label: "计算逻辑",
    key: "computationalLogic",
    wide: true,
    className: "mt2 mb2",
  },
];

function metricFieldValue(field, snapshot = {}) {
  if (field.key === "validFlag") return flag(snapshot.validFlag);
  return (field.keys || [field.key]).map((key) => scalar(snapshot[key]));
}

function changedMetricFields(left = {}, right = {}) {
  return conditionFields
    .filter(
      (field) =>
        JSON.stringify(metricFieldValue(field, left)) !==
        JSON.stringify(metricFieldValue(field, right))
    )
    .map((field) => field.key);
}

function metricFieldText(field, snapshot = {}, dictionaries = {}) {
  const key = field.key;
  const value = snapshot[key];
  const join = (...values) =>
    values.filter((v) => v != null && v !== "").join(" / ") || "-";
  if (key === "belongInfo")
    return join(snapshot.dataSectionName, snapshot.themeDomainName);
  if (key === "entityName") return snapshot.entityName || "-";
  if (key === "tableNameNotation")
    return (
      snapshot.tableNameNotation ||
      snapshot.modelName ||
      scalar(snapshot.modelId) ||
      "-"
    );
  if (key === "ownerUserName")
    return join(
      snapshot.ownerUserName || snapshot.ownerUserId,
      snapshot.ownerUserContactNumber
    );
  if (key === "createBy")
    return join(
      snapshot.createBy || snapshot.creatorId,
      snapshot.createUserContactNumber
    );
  if (key === "statisticalPeriod")
    return join(snapshot.dateColumn, snapshot.dateFormat);

  if (field.dict) {
    const code = key === "validFlag" ? flag(value) : scalar(value);
    return (
      dictionaries[field.dict]?.find((item) => scalar(item.value) === code)
        ?.label ||
      code ||
      "-"
    );
  }
  return scalar(value) || "-";
}

const ready = computed(() => sides.every((side) => getSnapshot(side.record)));
const differences = computed(() =>
  ready.value
    ? changedMetricFields(
        getSnapshot(sides[0].record),
        getSnapshot(sides[1].record)
      )
    : []
);
const detailItems = computed(() =>
  conditionFields.map((field) => ({
    ...field,
    span: field.wide ? 24 : 12,
    slot: "versionField",
    className: field.className,
    changeClass: differences.value.includes(field.key)
      ? "cell-changed-custom"
      : "",
  }))
);
function dictionaryValue(field, snapshot) {
  const value = snapshot[field.key];
  if (field.key === "validFlag") {
    if (value === true || value === "true") return "1";
    if (value === false || value === "false") return "0";
  }
  return value == null ? "" : String(value);
}
async function loadVersions() {
  const current = ++generation;
  loading.value = true;
  failed.value = false;
  options.value = [];
  sides.forEach((side) => {
    side.record = null;
  });
  const ownerId = route.query.id;
  if (!ownerId) {
    loading.value = false;
    return;
  }
  try {
    const response = await metricVersionOptions("bizCondition", ownerId);
    if (current !== generation) return;
    options.value = [...(response.data || [])].sort(
      (a, b) => Number(b.version) - Number(a.version)
    );
    if (!options.value.length) return;
    const valid = (id) =>
      id != null && options.value.some((row) => String(row.id) === String(id));
    // 基准版本固定取最新版本（排序后 index 0），对齐原子/派生指标的实现模式
    const latestId = String(options.value[0].id);
    sides[0].selected = latestId;
    // 对比版本优先使用 route.query.comparisonId；否则回退到 route.query.baselineId；兜底为次新版本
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
    if (current === generation) failed.value = true;
  } finally {
    if (current === generation) loading.value = false;
  }
}
async function loadPair() {
  const current = ++generation;
  loading.value = true;
  sides.forEach((side) => {
    side.record = null;
  });
  try {
    const responses = await Promise.all(
      sides.map((side) =>
        metricVersionDetail("bizCondition", route.query.id, side.selected)
      )
    );
    if (current !== generation) return;
    responses.forEach((response, index) => {
      sides[index].record = response.data || null;
    });
  } catch {
    if (current === generation) failed.value = true;
  } finally {
    if (current === generation) loading.value = false;
  }
}

// 基准版本号不能小于对比版本号，校验失败则不更新下拉框的值
function validateVersionPair(selectedIds) {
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
  if (!validateVersionPair(selectedIds)) return;
  sides[index].selected = String(value);
  return loadPair();
}
watch(
  () => [route.query.id, route.query.baselineId, route.query.comparisonId],
  loadVersions,
  { immediate: true }
);
</script>
<style scoped lang="scss">
@import "@/views/dm/model/components/version/compare.scss";
</style>