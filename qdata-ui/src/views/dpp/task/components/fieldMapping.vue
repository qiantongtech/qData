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
  <div class="field-mapping">
    <QtGuideTipPanel
      v-if="!readonly"
      type="primary"
      class="mb15"
      title="字段映射说明"
      content="用于配置源端与目标端的字段对应关系，支持自动映射、手动调整及字段处理规则配置。开启「同步表结构变更」后，将自动同步源端表结构变化，字段映射与字段处理规则均不可配置；关闭后可正常配置。"
    />

    <div class="h2-titles row-full mb15">
      字段映射
      <span v-if="!readonly" class="form-item-description">
        逐行为目标字段选择来源字段，一个来源字段只能映射一次；目标字段可不映射，未映射的不写入数据；「智能映射」按名称、注释与类型推荐来源字段，确认后只补未映射的行；「校验结果」提示类型不一致、长度截断等风险，仅作提醒。
      </span>
    </div>

    <el-empty
      v-if="!sourceFields.length || !sinkFields.length"
      :image="emptyImg"
      description="暂无配置映射"
    />

    <qt-wrap
      v-else
      :columns="qtColumns"
      :table-ref="tableRef"
      :config="{
        fullContent: false,
        actions: {
          table: { show: false },
        },
      }"
    >
      <template #actions-data>
        <!-- 按钮风格与 FieldRules 对齐: 主操作 primary plain, 删除类 danger plain -->
        <template v-if="!readonly">
          <el-button type="primary" plain icon="Switch" @click="handleSmartMap">
            智能映射
          </el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="!modelValue.length"
            @click="handleClear"
          >
            清空映射
          </el-button>
          <el-button
            type="primary"
            plain
            icon="Refresh"
            @click="emit('refresh')"
          >
            重新加载字段
          </el-button>
          <el-button
            type="primary"
            plain
            icon="CircleCheck"
            @click="emit('validate')"
          >
            校验映射
          </el-button>
        </template>

        <!-- 统计放在表格上方: 表格随页面滚动, 放底部会被推出视口;
             详情页只读态无左侧操作按钮, 统计与筛选靠左, 搜索仍贴右 -->
        <div
          :class="[
            'field-mapping__toolbar',
            readonly ? 'field-mapping__toolbar--left' : '',
          ]"
        >
          <div class="field-mapping__filters">
            <span class="field-mapping__stat field-mapping__stat--mapped">已映射 <b>{{ stats.mapped }}</b></span>
            <span class="field-mapping__stat field-mapping__stat--unmapped">未映射 <b>{{ stats.unmapped }}</b></span>
            <span class="field-mapping__stat field-mapping__stat--warning">需关注 <b>{{ stats.issues }}</b></span>
            <el-radio-group v-model="state.filter" class="field-mapping__filter-group">
              <el-radio-button
                v-for="item in FILTERS"
                :key="item.value"
                :value="item.value"
              >
                {{ item.label }}
              </el-radio-button>
            </el-radio-group>
          </div>
          <el-input
            v-model="state.keyword"
            class="field-mapping__search"
            placeholder="搜索目标/来源字段名称"
            prefix-icon="Search"
            clearable
          />
        </div>
      </template>

      <qt-table v-bind="tableStore" ref="tableRef">
        <template #sinkField="{ row }">
          <div class="field-mapping__name-cell">
            <span class="field-mapping__name" :title="row.name">{{
              row.name
            }}</span>
            <el-icon v-if="row.primaryKey" class="field-mapping__pk" title="主键">
              <Key />
            </el-icon>
            <!-- 主键已有图标; 非空只是提示, 目标列可能自带默认值, 不等于必须映射 -->
            <el-tag
              v-if="!row.primaryKey && row.nullable === false"
              type="info"
              size="small"
              effect="plain"
              >非空</el-tag>
          </div>
          <div
            v-if="row.comment"
            class="field-mapping__comment"
            :title="row.comment"
          >
            {{ row.comment }}
          </div>
        </template>

        <template #sinkType="{ row }">{{ typeLabel(row) || "-" }}</template>

        <template #sourceField="{ row }">
          <span v-if="readonly">{{ sourceOf(row)?.name || "-" }}</span>
          <el-select
            v-else
            class="field-mapping__select"
            :model-value="sourceIdOf(row.id)"
            placeholder="请选择来源字段"
            filterable
            clearable
            @visible-change="(open) => open && rankSourcesFor(row)"
            @update:model-value="(value) => handleSelect(row, value)"
          >
            <el-option
              v-for="option in sourceOptions(row)"
              :key="option.field.id"
              :label="option.field.name"
              :value="option.field.id"
              :disabled="option.usedBy !== null"
            >
              <div class="field-mapping__option">
                <span class="field-mapping__option-name">{{
                  option.field.name
                }}</span>
                <span class="field-mapping__option-extra">{{
                  option.usedBy !== null
                    ? `已映射到 ${option.usedBy}`
                    : typeLabel(option.field)
                }}</span>
              </div>
            </el-option>
          </el-select>
        </template>

        <template #sourceType="{ row }">{{
          sourceOf(row) ? typeLabel(sourceOf(row)) : "-"
        }}</template>

        <template #check="{ row }">
          <el-tooltip
            :disabled="checkOf(row).messages.length < 2"
            effect="light"
            placement="top"
          >
            <template #content>
              <div v-for="text in checkOf(row).messages" :key="text">
                {{ text }}
              </div>
            </template>
            <el-tag :type="checkOf(row).level" size="small" effect="light">{{
              checkOf(row).messages[0]
            }}</el-tag>
          </el-tooltip>
        </template>

        <template #empty>
          <div class="emptyBg">
            <img :src="emptyImg" alt="" />
            <p>没有符合条件的字段</p>
          </div>
        </template>
      </qt-table>
    </qt-wrap>

    <!-- 智能映射预览: 高置信默认勾选, 中/低置信需用户确认后再应用 -->
    <el-dialog
      v-model="smartDialog.visible"
      draggable
      class="dialog"
      title="智能映射预览"
      width="70%"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <QtGuideTipPanel
        type="primary"
        class="mb15"
        allow-wrap
        :title="`共推荐 ${smartDialog.rows.length} 个映射：${smartSummary}`"
        content="高置信默认勾选；中、低置信的推荐（如按字段顺序对齐、存在相近候选）请核对后勾选。只补未映射的目标字段，已有映射不受影响。"
      />
      <el-table :data="smartDialog.rows" row-key="key" max-height="420">
        <el-table-column width="50" align="center">
          <template #header>
            <el-checkbox
              :model-value="smartChecked.length === smartDialog.rows.length"
              :indeterminate="
                smartChecked.length > 0 &&
                smartChecked.length < smartDialog.rows.length
              "
              @change="(value) => smartDialog.rows.forEach((row) => (row.checked = value))"
            />
          </template>
          <template #default="{ row }">
            <el-checkbox v-model="row.checked" />
          </template>
        </el-table-column>
        <el-table-column
          label="来源字段"
          prop="sourceName"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          label="来源类型"
          prop="sourceType"
          min-width="120"
          show-overflow-tooltip
        />
        <el-table-column
          label="目标字段"
          prop="sinkName"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          label="目标类型"
          prop="sinkType"
          min-width="120"
          show-overflow-tooltip
        />
        <el-table-column label="置信度" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="CONFIDENCE[row.confidence].tag"
              size="small"
              effect="light"
              >{{ CONFIDENCE[row.confidence].label }} {{ row.percent }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          label="依据"
          prop="reason"
          min-width="200"
          show-overflow-tooltip
        />
      </el-table>
      <template #footer>
        <div class="text-right">
          <el-button icon="Close" @click="smartDialog.visible = false">取消</el-button>
          <el-button
            type="primary"
            icon="CircleCheck"
            :disabled="!smartChecked.length"
            @click="applySmartMap"
          >
            应用所选（{{ smartChecked.length }}）
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 风格与新增任务弹窗一致: class="dialog" + 警示提示 + 右对齐带图标按钮;
         不 append-to-body, 留在向导 .app-container 内才能吃到全局弹窗样式 -->
    <el-dialog
      v-model="confirmDialog.visible"
      draggable
      class="dialog"
      title="字段映射风险提示"
      width="60%"
      destroy-on-close
      :close-on-click-modal="false"
      @close="finishConfirm(false)"
    >
      <QtGuideTipPanel
        type="warning"
        class="mb15"
        allow-wrap
        :title="`以下字段存在风险：${confirmSummary}`"
        content="不兼容的字段运行时可能写入失败，提醒项可能出现截断、精度丢失等问题；若已通过字段处理规则处理，可以继续，否则建议返回修改映射。"
      />
      <el-table :data="confirmDialog.rows" row-key="key" max-height="360">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column label="级别" width="90" align="center">
          <template #default="{ row }">
            <el-tag
              :type="RISK_LEVELS[row.level].tag"
              size="small"
              effect="light"
              >{{ RISK_LEVELS[row.level].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          label="来源字段"
          prop="sourceName"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          label="来源类型"
          prop="sourceType"
          min-width="130"
          show-overflow-tooltip
        />
        <el-table-column
          label="目标字段"
          prop="sinkName"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          label="目标类型"
          prop="sinkType"
          min-width="130"
          show-overflow-tooltip
        />
        <el-table-column label="原因" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span :class="`field-mapping__risk-text--${row.level}`">{{
              row.reason
            }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="text-right">
          <el-button icon="Back" @click="finishConfirm(false)">返回修改</el-button>
          <el-button
            type="primary"
            icon="CircleCheck"
            @click="finishConfirm(true)"
          >
            仍然继续
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="OfflineSyncFieldMapping">
import { computed, getCurrentInstance, reactive, ref, watch } from "vue";
import { ElMessage } from "element-plus";

import emptyImg from "@/assets/common/images/empty-state/empty-nodata.png";

import { checkConversion } from "./fieldTypeCheck.js";
import { createMatcher, matchFields, MATCH_THRESHOLD } from "./fieldMatcher.js";

/**
 * 字段映射: 以目标字段为行, 每行选一个来源字段; 结果以 mappings 交给父层持有
 * QtWrap + QtTable 本地数据不分页, 表格随向导页面整体滚动, 不出现内层滚动条
 * @props modelValue 映射数组, 每项 { sourceFieldId, sinkFieldId }
 * @props sourceFields 来源字段, 每项 { id, name, type, length, scale, nullable, primaryKey, comment? }
 * @props sinkFields 目标字段, 结构同 sourceFields
 * @props readonly 是否只读
 * @emits update:modelValue 映射变化
 * @emits refresh 请父层重新取两端字段
 * @emits validate 请父层按提交口径校验当前映射
 */
const props = defineProps({
  modelValue: { type: Array, default: () => [] },
  sourceFields: { type: Array, default: () => [] },
  sinkFields: { type: Array, default: () => [] },
  readonly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue", "refresh", "validate"]);

const { proxy } = getCurrentInstance();

const FILTERS = [
  { value: "all", label: "全部" },
  { value: "unmapped", label: "未映射" },
  { value: "issue", label: "需关注" },
];

const tableRef = ref(null);

const state = reactive({
  keyword: "",
  filter: "all",
});

// ------------------------------------------------------------------ 映射查询

const sourceById = computed(
  () => new Map(props.sourceFields.map((field) => [field.id, field]))
);

const sinkById = computed(
  () => new Map(props.sinkFields.map((field) => [field.id, field]))
);

// 目标字段 id -> 来源字段 id; 映射数组本身就是唯一数据源, 组件不另存一份状态
const sourceIdBySink = computed(
  () =>
    new Map(props.modelValue.map((item) => [item.sinkFieldId, item.sourceFieldId]))
);

// 来源字段 id -> 已占用它的目标字段名, 下拉里据此禁用, 保证一个来源只映射一次
const sinkNameBySource = computed(
  () =>
    new Map(
      props.modelValue.map((item) => [
        item.sourceFieldId,
        sinkById.value.get(item.sinkFieldId)?.name ?? "",
      ])
    )
);

function sourceIdOf(sinkId) {
  return sourceIdBySink.value.get(sinkId);
}

function sourceOf(sink) {
  return sourceById.value.get(sourceIdOf(sink.id));
}

// ------------------------------------------------------------------ 类型校验

/**
 * 类型列文本: 字符类型拼长度, 高精度数值类型拼长度与小数位, 其余类型只显示类型名
 * @param {Object} field 字段
 * @returns {String} 展示用类型
 */
function typeLabel(field) {
  const type = String(field.type || "").trim();
  const base = type.toLowerCase();
  // 字段结构文本里已经写了 varchar(50) 这样的长度, 不再拼第二次
  if (!base || base.includes("(")) return type;
  const length = Number(field.length);
  if (!Number.isFinite(length) || length <= 0) return type;
  const scale = Number(field.scale);
  if (/^(decimal|numeric|number)\b/.test(base)) {
    return Number.isFinite(scale) && scale > 0
      ? `${type}(${length},${scale})`
      : `${type}(${length})`;
  }
  return base.includes("char") ? `${type}(${length})` : type;
}

/**
 * 单行校验: 未映射看主键/非空, 已映射走 fieldTypeCheck 的转换规则; 只提示风险, 提交口径的拦截仍由父层 validate 负责
 * @param {Object} sink 目标字段
 * @returns {Object} { level: success|warning|danger|info, messages }
 */
function checkRow(sink) {
  const source = sourceOf(sink);
  if (!source) {
    // 目标字段允许不映射; 主键/非空列未映射只提醒, 目标列有默认值或自增时照样能写入
    if (sink.primaryKey) {
      return { level: "warning", messages: ["主键未映射，非自增时写入会失败"] };
    }
    if (sink.nullable === false) {
      return { level: "warning", messages: ["非空未映射，无默认值时写入会失败"] };
    }
    return { level: "info", messages: ["不写入"] };
  }
  return checkConversion(source, sink);
}

const checks = computed(
  () => new Map(props.sinkFields.map((sink) => [sink.id, checkRow(sink)]))
);

function checkOf(sink) {
  return checks.value.get(sink.id) ?? { level: "info", messages: ["不写入"] };
}

function isIssue(sink) {
  return ["warning", "danger"].includes(checkOf(sink).level);
}

const stats = computed(() => {
  const mapped = props.sinkFields.filter((sink) => sourceOf(sink)).length;
  return {
    mapped,
    unmapped: props.sinkFields.length - mapped,
    issues: props.sinkFields.filter(isIssue).length,
  };
});

// ------------------------------------------------------------------ 风险确认

const RISK_LEVELS = {
  danger: { label: "不兼容", tag: "danger" },
  warning: { label: "提醒", tag: "warning" },
};

// 校验结果为「不兼容」或「提醒」的行(含主键/非空未映射), 不兼容排在前面, 供确认弹窗列表展示
const riskRows = computed(() =>
  props.sinkFields
    .filter(isIssue)
    .map((sink) => {
      const source = sourceOf(sink);
      const { level, messages } = checkOf(sink);
      return {
        key: `${source?.id ?? ""}>${sink.id}:${level}:${messages.join(",")}`,
        level,
        sourceName: source?.name || "-",
        sourceType: source ? typeLabel(source) || "-" : "-",
        sinkName: sink.name,
        sinkType: typeLabel(sink) || "-",
        reason: messages.join("；"),
      };
    })
    .sort((a, b) => (a.level === b.level ? 0 : a.level === "danger" ? -1 : 1))
);

const confirmDialog = reactive({ visible: false, rows: [] });

const confirmSummary = computed(() => {
  const danger = confirmDialog.rows.filter((row) => row.level === "danger").length;
  const warning = confirmDialog.rows.length - danger;
  return [danger && `${danger} 个不兼容`, warning && `${warning} 个需提醒`]
    .filter(Boolean)
    .join("、");
});

// 用户已确认过的风险组合; 组合不变时下一步/提交不再重复弹窗
let confirmedKey = "";
let resolveConfirm = null;

// 「校验映射」按钮的提示只统计不兼容
function getIncompatibleCount() {
  return riskRows.value.filter((row) => row.level === "danger").length;
}

/**
 * 存在不兼容或提醒项时弹窗确认: 不阻断, 用户可在已配置字段处理规则等情况下继续
 * @returns {Promise<Boolean>} 是否继续
 */
function confirmIncompatible() {
  const rows = riskRows.value;
  if (!rows.length) return Promise.resolve(true);
  const key = rows.map((row) => row.key).join("|");
  if (key === confirmedKey) return Promise.resolve(true);
  confirmDialog.rows = rows;
  confirmDialog.visible = true;
  return new Promise((resolve) => {
    resolveConfirm = (proceed) => {
      resolveConfirm = null;
      confirmDialog.visible = false;
      if (proceed) confirmedKey = key;
      // 「返回修改」把筛选切到「需关注」, 直接看到问题行
      else state.filter = "issue";
      resolve(proceed);
    };
  });
}

function finishConfirm(proceed) {
  resolveConfirm?.(proceed);
}

defineExpose({ confirmIncompatible, getIncompatibleCount });

// ------------------------------------------------------------------ 下拉选项

// 两端字段的打分器; 字段变化时重建, 打分结果在打分器内缓存
const matcher = computed(() => createMatcher(props.sourceFields, props.sinkFields));

// 目标字段 id -> 来源字段 id 的推荐顺序; 下拉展开时才为该行算, 避免字段多时首屏为每行全量打分
const optionRanks = reactive(new Map());
watch(matcher, () => optionRanks.clear());

/**
 * 为一行目标字段按匹配分排列来源字段, 分数不足阈值的保持原顺序排在后面
 * @param {Object} sink 目标字段
 */
function rankSourcesFor(sink) {
  if (optionRanks.has(sink.id)) return;
  const scored = props.sourceFields.map((field, index) => {
    const score = matcher.value.score(sink, field)?.score ?? 0;
    return { id: field.id, index, score: score >= MATCH_THRESHOLD ? score : 0 };
  });
  scored.sort((a, b) => b.score - a.score || a.index - b.index);
  optionRanks.set(
    sink.id,
    new Map(scored.map((item, order) => [item.id, order]))
  );
}

/**
 * 来源字段下拉: 展开过的行按匹配分排序, 否则保持原顺序; 已被其他目标占用的项禁用并标出占用者
 * @param {Object} sink 目标字段
 * @returns {Array<Object>} 每项 { field, usedBy }
 */
function sourceOptions(sink) {
  const current = sourceIdOf(sink.id);
  const ranks = optionRanks.get(sink.id);
  const options = props.sourceFields.map((field, index) => ({
    field,
    order: ranks?.get(field.id) ?? index,
    usedBy:
      field.id !== current && sinkNameBySource.value.has(field.id)
        ? sinkNameBySource.value.get(field.id)
        : null,
  }));
  return ranks ? options.sort((a, b) => a.order - b.order) : options;
}

// ------------------------------------------------------------------ 修改映射

/**
 * 目标行选择/清空来源字段: 已有映射原位替换, 新映射追加到末尾, 不打乱其余映射的顺序
 * @param {Object} sink 目标字段
 * @param {String|undefined} sourceId 选中的来源字段 id, 清空时为空
 */
function handleSelect(sink, sourceId) {
  const exists = props.modelValue.some((item) => item.sinkFieldId === sink.id);
  if (!sourceId) {
    emit(
      "update:modelValue",
      props.modelValue.filter((item) => item.sinkFieldId !== sink.id)
    );
    return;
  }
  emit(
    "update:modelValue",
    exists
      ? props.modelValue.map((item) =>
          item.sinkFieldId === sink.id
            ? { sourceFieldId: sourceId, sinkFieldId: sink.id }
            : item
        )
      : [...props.modelValue, { sourceFieldId: sourceId, sinkFieldId: sink.id }]
  );
}

// ------------------------------------------------------------------ 智能映射

const CONFIDENCE = {
  high: { label: "高", tag: "success" },
  medium: { label: "中", tag: "warning" },
  low: { label: "低", tag: "info" },
};

const smartDialog = reactive({ visible: false, rows: [] });

const smartChecked = computed(() => smartDialog.rows.filter((row) => row.checked));

const smartSummary = computed(() =>
  Object.entries(CONFIDENCE)
    .map(([level, { label }]) => {
      const count = smartDialog.rows.filter((row) => row.confidence === level).length;
      return count ? `${label}置信 ${count} 个` : "";
    })
    .filter(Boolean)
    .join("、")
);

/**
 * 智能映射: 只为未映射的目标字段推荐来源字段, 先预览, 用户勾选后再写入; 已有映射一律不动
 */
function handleSmartMap() {
  const matches = matchFields({
    sourceFields: props.sourceFields,
    sinkFields: props.sinkFields,
    mappings: props.modelValue,
    matcher: matcher.value,
  });
  if (!matches.length) {
    ElMessage.warning("没有找到可推荐的来源字段，请手动选择");
    return;
  }
  smartDialog.rows = matches.map(({ sink, source, score, confidence, reasons }) => ({
    key: `${source.id}>${sink.id}`,
    sourceId: source.id,
    sinkId: sink.id,
    sourceName: source.name,
    sourceType: typeLabel(source) || "-",
    sinkName: sink.name,
    sinkType: typeLabel(sink) || "-",
    confidence,
    percent: `${Math.round(score * 100)}%`,
    reason: reasons.join("；") || "-",
    checked: confidence === "high",
  }));
  smartDialog.visible = true;
}

function applySmartMap() {
  // 预览期间映射可能已变, 跳过已被占用的目标/来源, 保证一对一
  const usedSinks = new Set(props.modelValue.map((item) => item.sinkFieldId));
  const usedSources = new Set(props.modelValue.map((item) => item.sourceFieldId));
  const added = smartChecked.value
    .filter((row) => !usedSinks.has(row.sinkId) && !usedSources.has(row.sourceId))
    .map((row) => ({ sourceFieldId: row.sourceId, sinkFieldId: row.sinkId }));
  emit("update:modelValue", [...props.modelValue, ...added]);
  smartDialog.visible = false;
  ElMessage.success(`已映射 ${added.length} 个字段`);
}

function handleClear() {
  proxy.$modal
    .confirm(`确认清空全部 ${props.modelValue.length} 条字段映射吗？`)
    .then(() => emit("update:modelValue", []))
    .catch(() => {});
}

// 字段结构变化后丢弃引用失效字段或重复占用的映射, 避免提交时才报错; 两端字段都到齐后才清理, 编辑回填时字段晚到不会误删
watch(
  [() => props.sourceFields, () => props.sinkFields],
  () => {
    if (props.readonly || !props.sourceFields.length || !props.sinkFields.length) return;
    const seenSource = new Set();
    const seenSink = new Set();
    const valid = props.modelValue.filter((item) => {
      const ok =
        sourceById.value.has(item.sourceFieldId) &&
        sinkById.value.has(item.sinkFieldId) &&
        !seenSource.has(item.sourceFieldId) &&
        !seenSink.has(item.sinkFieldId);
      seenSource.add(item.sourceFieldId);
      seenSink.add(item.sinkFieldId);
      return ok;
    });
    if (valid.length !== props.modelValue.length) emit("update:modelValue", valid);
  },
  { immediate: true }
);

// ------------------------------------------------------------------ 表格

/**
 * 过滤目标字段: 关键字同时匹配目标名与已选来源名, 再按「未映射 / 需关注」筛选
 * @returns {Array<Object>} 展示用目标字段
 */
function visibleRows() {
  const keyword = state.keyword.trim().toLowerCase();
  return props.sinkFields.filter((sink) => {
    if (keyword) {
      const names = [sink.name, sourceOf(sink)?.name].map((name) =>
        String(name ?? "").toLowerCase()
      );
      if (!names.some((name) => name.includes(keyword))) return false;
    }
    if (state.filter === "unmapped") return !sourceOf(sink);
    if (state.filter === "issue") return isIssue(sink);
    return true;
  });
}

// 显隐列靠改写列对象的 hide 生效, 必须用 reactive 数组承载
const qtColumns = reactive([
  { label: "编号", type: "index", width: 60, minWidth: 60, align: "center" },
  // 列顺序按数据流向 来源 → 目标 排列; 行仍以目标字段为准, 来源列是每行的选择项
  { label: "来源字段", slot: "sourceField", minWidth: 240, align: "left" },
  {
    label: "来源类型",
    slot: "sourceType",
    minWidth: 140,
    align: "left",
    showOverflowTooltip: { effect: "light" },
  },
  { label: "目标字段", slot: "sinkField", minWidth: 200, align: "left" },
  {
    label: "目标类型",
    slot: "sinkType",
    minWidth: 140,
    align: "left",
    showOverflowTooltip: { effect: "light" },
  },
  { label: "校验结果", slot: "check", minWidth: 200, align: "left" },
]);

const tableStore = reactive({
  config: {
    notPagination: true,
    // 不设 height: 表格随页面整体滚动, 避免与向导滚动区形成滚动条套滚动条
    table: { size: "small", rowKey: "id" },
  },
  func: () => Promise.resolve({ data: visibleRows() }),
  columns: qtColumns,
});

// 行数据只随筛选结果变化; 已选来源字段由插槽按映射实时读取, 选择时不必重拉表格
watch(
  () => visibleRows().map((sink) => sink.id).join("\u0000"),
  () => tableRef.value?.getList()
);
</script>

<style lang="scss" scoped>
.field-mapping {
  width: 100%;
}

/* 统计与筛选: 编辑态随整组贴右, 紧邻 QtWrap 右侧显隐列图标 */
.field-mapping__toolbar {
  display: flex;
  align-items: center;
  gap: var(--qt-space-3);
  margin-left: auto;
}

/* 详情页只读态没有左侧操作按钮: 统计与筛选靠左, 搜索框仍贴右 */
.field-mapping__toolbar--left {
  flex: 1;
  min-width: 0;
  margin-left: 0;
}

.field-mapping__toolbar--left .field-mapping__search {
  margin-left: auto;
}

.field-mapping__filters {
  display: flex;
  align-items: center;
  gap: var(--qt-space-3);
}

/* 详情页只读态: 筛选组换到最左, 统计跟在筛选后面 */
.field-mapping__toolbar--left .field-mapping__filter-group {
  order: -1;
}

/* 汉字用系统次要文字色与提示词字号, 数字保持原字号与状态色 */
.field-mapping__stat {
  color: var(--qt-text-secondary);
  font-size: 12px;
  white-space: nowrap;
}

.field-mapping__stat b {
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-medium);
}

.field-mapping__stat--mapped b {
  color: var(--qt-status-success);
}

/* 目标字段允许不映射, 未映射数不是错误, 用常规文字色 */
.field-mapping__stat--unmapped b {
  color: var(--el-text-color-regular);
}

.field-mapping__stat--warning b {
  color: var(--el-color-warning);
}

.field-mapping__search {
  width: 220px;
}

.field-mapping__name-cell {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
  min-width: 0;
}

.field-mapping__name {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.field-mapping__pk {
  flex-shrink: 0;
  font-size: var(--qt-font-size-base);
  color: var(--el-color-warning);
}

.field-mapping__comment {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.field-mapping__select {
  width: 100%;
}

/* 下拉项: 左字段名, 右类型或占用提示 */
.field-mapping__option {
  display: flex;
  justify-content: space-between;
  gap: var(--qt-space-3);
}

.field-mapping__option-name {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

/* 确认弹窗里的风险原因: 不兼容红色, 提醒橙色 */
.field-mapping__risk-text--danger {
  color: var(--qt-status-danger);
}

.field-mapping__risk-text--warning {
  color: var(--el-color-warning);
}

.field-mapping__option-extra {
  flex-shrink: 0;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>
