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
  <div>
    <qt-wrap :columns="qtColumns" :table-ref="tableRef" :config="wrapConfig">
      <template #actions-data>
        <template v-if="!readonly">
          <!-- 批量勾选: 跨分页保留, 「全选」作用于当前筛选/搜索结果(自动适配行不可勾选) -->
          <el-checkbox
            class="batch-check-all"
            :model-value="checkState.all"
            :indeterminate="checkState.some"
            :disabled="!selectableFilteredRows.length"
            @change="toggleAllFiltered"
          >
            {{ filterActive ? "全选筛选结果" : "全选" }}
          </el-checkbox>
          <el-button
            type="primary"
            plain
            :icon="Setting"
            :disabled="!autoCreate || !selectedNames.length"
            @click="openBatchDialog"
          >
            批量设置表模型
          </el-button>
          <el-button
            type="primary"
            plain
            :icon="RefreshLeft"
            :disabled="!selectedNames.length"
            @click="resetSelected"
          >
            批量自动匹配
          </el-button>
          <el-button
            v-if="autoCreate"
            type="primary"
            plain
            icon="Tickets"
            :disabled="!noKeyPendingRows.length"
            :title="noKeyPendingRows.length ? '' : '没有未发现来源主键的待处理表'"
            @click="applyDuplicateToNoKeyRows"
          >
            无主键表设为明细模型
          </el-button>
          <el-button
            v-if="selectedNames.length"
            link
            type="primary"
            @click="clearSelection"
          >
            取消勾选（{{ selectedNames.length }}）
          </el-button>
          <span class="qt-hint">{{ tableCountText }}</span>
        </template>
        <span class="qt-hint" v-else>
          共 {{ rows.length }} 张表　当前写入方式：{{ writeModeLabel || "-" }}
        </span>
        <div v-if="!readonly" class="flex items-center gap-2 top-right-btn">
          <el-select
            v-model="filterStatus"
            class="status-filter"
            @change="filterIsAuto = false"
          >
            <el-option
              v-for="item in STATUS_FILTER_OPTIONS"
              :key="item.value"
              :label="`${item.label}（${statusCounts[item.value]}）`"
              :value="item.value"
            />
          </el-select>
          <el-input
            v-model="tableSearch"
            placeholder="搜索来源表、目标表"
            clearable
            :prefix-icon="Search"
            class="qt-search"
          />
        </div>
      </template>

      <div v-loading="loading">
        <qt-table v-bind="tableStore" ref="tableRef">
          <template #sourceTable="{ row }">
            <span>{{ row.sourceTable }}</span>
            <span
              v-if="row.targetTable"
              class="target-name"
              :title="`目标表：${row.targetTable}`"
            >
              → <span class="qt-mono">{{ row.targetTable }}</span>
            </span>
            <div v-if="row.comment" class="qt-hint">{{ row.comment }}</div>
          </template>
          <template #model="{ row }">
            <span v-if="schemaMode === 'existing' && !row.showExistingMetadata">-</span>
            <el-select
              v-else-if="canEditModel(row)"
              :model-value="modelDraftValue(row)"
              :class="{ 'qt-cell-error': showCellError(row, 'model') }"
              placeholder="请选择表模型"
              @change="(value) => setModelDraft(row, value)"
              @visible-change="
                (visible) => handleModelVisibleChange(row, visible)
              "
            >
              <el-option
                v-for="item in inlineModelOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              >
                <span>{{ item.label }}</span>
                <span class="model-option-key">{{ item.keyType }}</span>
              </el-option>
            </el-select>
            <!-- <span v-else-if="isPendingRow(row)">-</span> -->
            <el-tag
              v-else
              :type="row.model && row.model !== 'duplicate' ? 'primary' : 'info'"
              :title="knownExistTitle(row)"
            >
              {{ modelLabel(row.model) }}
            </el-tag>
          </template>
          <template #keys="{ row }">
            <span v-if="schemaMode === 'existing' && !row.showExistingMetadata">-</span>
            <qt-select
              v-else-if="canEditModel(row) && !(row.model === 'duplicate' && row.knownExist)"
              :model-value="keysDraftValue(row)"
              :class="{ 'qt-cell-error': showCellError(row, 'keys') }"
              multiple
              filterable
              :loading="Boolean(fieldLoading[row.sourceTable])"
              :placeholder="
                row.model === 'duplicate'
                  ? '排序键可选，不选时按建表规则'
                  : `请选择${keyFieldLabelOf(row.model)}`
              "
              :aria-label="row.model === 'duplicate' ? '可选排序键' : undefined"
              @visible-change="(visible) => handleKeysVisibleChange(row, visible)"
              @change="(value) => setKeysDraft(row, value)"
              @remove-tag="row.model === 'duplicate' && handleKeysVisibleChange(row, false)"
            >
              <el-option
                v-for="field in availableKeyFields(row)"
                :key="field.name"
                :label="field.name"
                :value="field.name"
                :disabled="
                  Boolean(field.issue) &&
                  !keysDraftValue(row).includes(field.name)
                "
              >
                {{ field.name
                }}<span v-if="field.issue">（{{ field.issue }}）</span>
              </el-option>
              <template #empty>
                <p class="el-select-dropdown__empty">
                  {{
                    fieldLoading[row.sourceTable]
                      ? "正在加载来源字段"
                      : fieldLoadFailed[row.sourceTable]
                      ? "无法获取来源字段，请重新打开下拉重试"
                      : "无匹配的来源字段"
                  }}
                </p>
              </template>
            </qt-select>
            <span v-else-if="isPendingRow(row)">-</span>
            <collapse-tag-list
              v-else-if="row.keyFields?.length"
              :tags="row.keyFields"
              :closable="false"
              :title="knownExistTitle(row)"
              size="small"
              show-tooltip
            />
            <span v-else :title="knownExistTitle(row)">-</span>
          </template>
          <template #status="{ row }">
            <el-tag size="small" :type="statusTagType(row.status)">
              {{ row.status }}
            </el-tag>
            <!-- 状态说明只显示短语, 完整原因放在悬浮提示里, 避免列宽不足时被截断 -->
            <el-tooltip
              v-if="statusHintOf(row)"
              :content="statusHintOf(row).full"
              :disabled="statusHintOf(row).full === statusHintOf(row).short"
              placement="top"
            >
              <div class="qt-hint status-reason">{{ statusHintOf(row).short }}</div>
            </el-tooltip>
          </template>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>{{ rows.length ? "没有符合条件的表" : "请先在输入配置中选择同步表" }}</p>
            </div>
          </template>
          <template #pagination-tip>
            <span>
              目标表名依据全局命名规则生成、不可逐表修改。人工指定键字段仍须通过执行前校验。
            </span>
          </template>
        </qt-table>
      </div>
    </qt-wrap>
    <el-dialog
      v-model="batchVisible"
      title="批量设置表模型"
      width="800px"
      destroy-on-close
    >
      <el-form label-width="90px" @submit.prevent>
        <qt-form-item label="目标表模型" class="batch-model-item">
          <el-select v-model="batchModel" class="form-item-fill">
            <el-option
              v-for="item in batchModelOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
          <template #tip>
            <span class="batch-model-tip">
              {{
                batchModel === "duplicate"
                  ? "明细模型不需要键字段，排序键默认按数仓建表规则生成。"
                  : isStarRocks
                  ? "批量设置主键或更新模型时，可沿用来源主键。没有来源主键的表请手动选择键字段。"
                  : "批量改为唯一键模型时，只自动使用来源主键作为键字段。缺少可靠唯一标识的表不会强行生成伪主键。"
              }}
            </span>
          </template>
        </qt-form-item>
        <qt-form-item v-if="batchModel === 'duplicate'" label="模型影响">
          <QtGuideTipPanel
            class="duplicate-tip"
            type="hint"
            allow-wrap
            title="明细模型不按主键去重"
            :content="duplicateImpactHtml"
          />
          <QtGuideTipPanel
            v-if="writeModeNotice"
            class="duplicate-tip"
            :type="writeModeNotice.type"
            allow-wrap
            :title="writeModeNotice.title"
            :content="writeModeNotice.description"
          />
        </qt-form-item>
        <qt-form-item
          v-if="batchModel !== 'auto'"
          :label="batchModel === 'duplicate' ? '排序键' : '键字段'"
        >
          <el-radio-group v-model="batchKeySource">
            <el-radio v-if="batchModel === 'duplicate'" value="none">
              不指定（保留已有排序键，未设置的按建表规则）
            </el-radio>
            <el-radio v-else value="source">沿用来源主键</el-radio>
            <el-radio value="names">按字段名指定</el-radio>
          </el-radio-group>
        </qt-form-item>
        <qt-form-item
          v-if="batchModel !== 'auto' && batchKeySource === 'names'"
          label="字段名"
          class="batch-model-item"
        >
          <el-select
            v-model="batchKeyNames"
            class="form-item-fill"
            multiple
            filterable
            allow-create
            default-first-option
            :reserve-keyword="false"
            placeholder="输入或选择字段名，按选择顺序作为键字段"
          >
            <el-option
              v-for="name in batchFieldNameOptions"
              :key="name"
              :label="name"
              :value="name"
            />
          </el-select>
          <template #tip>
            <span class="batch-model-tip">
              字段名匹配不区分大小写。表中缺少任一字段、或字段类型不能作为键时，该表不会被修改，并在结果中列出原因。
            </span>
          </template>
        </qt-form-item>
      </el-form>
      <template #footer>
        <span v-if="batchProgress" class="qt-hint batch-progress">{{ batchProgress }}</span>
        <el-button :disabled="batchApplying" @click="batchVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="batchApplying"
          :disabled="batchKeySource === 'names' && batchModel !== 'auto' && !batchKeyNames.length"
          @click="applyBatch"
        >
          应用到所选表
        </el-button>
      </template>
    </el-dialog>
    <el-dialog
      v-model="duplicateVisible"
      title="无主键表设为明细模型"
      width="720px"
      destroy-on-close
    >
      <QtGuideTipPanel
        class="duplicate-tip"
        type="hint"
        allow-wrap
        title="明细模型不按主键去重"
        :content="duplicateImpactHtml"
      />
      <QtGuideTipPanel
        v-if="writeModeNotice"
        class="duplicate-tip"
        :type="writeModeNotice.type"
        allow-wrap
        :title="writeModeNotice.title"
        :content="writeModeNotice.description"
      />
      <p class="duplicate-targets">
        将 <b>{{ duplicateTargets.length }}</b> 张未发现来源主键的待处理表设为明细模型。
        <el-popover placement="bottom-start" :width="360" trigger="click">
          <template #reference>
            <el-button link type="primary">查看表名</el-button>
          </template>
          <div class="duplicate-name-list">
            <div v-for="row in duplicateTargets" :key="row.sourceTable" class="qt-mono">
              {{ row.sourceTable }}
            </div>
          </div>
        </el-popover>
      </p>
      <p class="qt-hint">{{ uniqueKeySuggestion }}</p>
      <template #footer>
        <el-button @click="duplicateVisible = false">取消</el-button>
        <el-button @click="selectDuplicateTargets">只勾选这些表</el-button>
        <el-button type="primary" @click="confirmDuplicateForNoKeyRows">
          确认设为明细模型
        </el-button>
      </template>
    </el-dialog>
    <el-dialog
      v-model="resultVisible"
      title="批量设置结果"
      width="800px"
      destroy-on-close
    >
      <p class="batch-result-summary">
        已应用 <b>{{ batchResult.applied }}</b> 张表<template v-if="batchResult.items.length">，
        以下 <b>{{ batchResult.items.length }}</b> 张表需要关注：</template>
      </p>
      <el-table :data="batchResult.items" max-height="400" size="small">
        <el-table-column label="来源表" prop="sourceTable" min-width="200" show-overflow-tooltip />
        <el-table-column label="结果" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="row.applied ? 'warning' : 'danger'">
              {{ row.applied ? "需补全" : "未应用" }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="原因" prop="reason" min-width="280" show-overflow-tooltip />
      </el-table>
      <template #footer>
        <el-button @click="resultVisible = false">关闭</el-button>
        <el-button type="primary" @click="selectResultTables">勾选这些表</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="OfflineTargetTableList">
/**
 * @file offlineTargetTableList.vue
 * @description 离线整库同步「目标表清单」（Doris/StarRocks）：QtWrap/QtTable 标准表格，
 *              批量设置表模型、恢复自动识别、状态筛选与关键字搜索、前端分页；
 *              行内切换目标表模型、键字段系统下拉多选；
 *              目标表名由全局命名规则生成、不可逐表修改；已有目标表沿用目标结构并锁定编辑。
 * @props rows 目标表行（含有效模型/键字段/状态/覆盖标记）；writeModeLabel 全局写入方式文案；
 *              schemaMode 建表策略值（existing 时待处理行提示改回自动创建）；readonly 只读态；
 *              autoCreate 目标表结构为「不存在时自动创建」时可逐表修改模型/键字段；
 *              loading 目标元数据查询中, 遮罩表格避免模型/状态刷新过程可见;
 *              待处理/已指定行可勾选批量处理, 待处理行可直接补全表模型与键字段;
 *              自动适配行只读、不可勾选; 仅使用已有表时两列只读展示目标端值与「-」占位;
 *              loadFields(tableName) 异步取来源表字段列表（键字段下拉选项）
 * @emits save(tableName, override|null) 保存或清除某张表的覆盖项
 *        saveBatch(entries) 批量保存: { 来源表名: 覆盖项 }, 一次写回避免同帧互相覆盖
 *        reset(names) 恢复自动识别: 清除指定表的覆盖项
 */
import { computed, reactive, ref, watch } from "vue";
import { RefreshLeft, Search, Setting } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import { STARROCKS_TABLE_MODEL_OPTIONS } from "@/views/dpp/task/realtimeIntegration/model.js";
import { getStarRocksCreateKeyIssue } from "@/utils/dpp/task/starrocksCreateTemplate.js";
import {
  WAREHOUSE_WRITE_MODE_OPTIONS,
  getDorisDuplicateKeyIssue,
  normalizeSinkField,
} from "@/views/dpp/task/realtimeSyncTask/model.js";

const props = defineProps({
  rows: { type: Array, default: () => [] },
  connectorId: { type: String, default: "doris" },
  writeModeLabel: { type: String, default: "" },
  // 全局写入方式值(append/overwrite...), 用于说明明细模型在当前写入方式下的影响
  writeMode: { type: String, default: "" },
  schemaMode: { type: String, default: "" },
  readonly: { type: Boolean, default: false },
  autoCreate: { type: Boolean, default: true },
  // 目标元数据(存在性/主键)查询中: 遮罩表格, 避免模型与状态在刷新过程中反复变化
  loading: { type: Boolean, default: false },
  loadFields: { type: Function, default: null },
  // 步骤校验未通过: 行内缺失的必填单元格显示错误态, 校验通过后自动恢复
  validationFailed: { type: Boolean, default: false },
});

const emit = defineEmits(["save", "saveBatch", "reset"]);

// 表模型展示文案: 与系统实时整库口径一致(唯一键模型/明细模型)
const MODEL_TEXT = { duplicate: "明细模型", unique: "唯一键模型", aggregate: "聚合模型" };

const PAGE_SIZES = [10, 20, 50, 100];

function modelLabel(mode) {
  if (isStarRocks.value)
    return (
      modelOptions.value.find(({ value }) => value === mode)?.label ||
      MODEL_TEXT[mode] ||
      mode ||
      "-"
    );
  return MODEL_TEXT[mode] || mode || "-";
}

// 键字段标签: 对齐系统实时整库 Doris sinkForm 的动态口径; 未指定模型时用通用文案
function keyFieldLabelOf(model) {
  if (!model) return "键字段";
  if (model === "primary") return "主键字段";
  return "唯一键字段";
}

const tableSearch = ref("");
const filterStatus = ref("all");

// 状态筛选: 全部表/自动适配/已指定/待处理, 文案对齐原型
const STATUS_FILTER_OPTIONS = [
  { label: "全部表", value: "all" },
  { label: "自动适配", value: "auto" },
  { label: "已指定", value: "manual" },
  { label: "待处理", value: "pending" },
];

// 行内模型下拉选项: 仅保留唯一键/明细两种模型, 不再提供「待识别」回退项
const DORIS_MODEL_OPTIONS = [
  { label: "唯一键模型 (UNIQUE KEY)", value: "unique" },
  { label: "明细模型 (DUPLICATE KEY)", value: "duplicate" },
];

// 批量弹窗模型下拉选项: 含恢复自动识别, 文案对齐原型
const isStarRocks = computed(() => props.connectorId === "starrocks");
const modelOptions = computed(() =>
  isStarRocks.value ? STARROCKS_TABLE_MODEL_OPTIONS : DORIS_MODEL_OPTIONS
);
// 行内下拉: 选中后只显示中文短名, 避免列宽不足被截断; 下拉项右侧灰字展示英文键类型
const DORIS_KEY_TYPES = { unique: "UNIQUE KEY", duplicate: "DUPLICATE KEY" };
const inlineModelOptions = computed(() =>
  modelOptions.value.map(({ label, value }) => {
    const match = /^(.*?)\s*[（(](.*)[）)]\s*$/.exec(label);
    return {
      value,
      label: match ? match[1] : label,
      keyType: DORIS_KEY_TYPES[value] && !isStarRocks.value
        ? DORIS_KEY_TYPES[value]
        : match?.[2] || "",
    };
  })
);
const batchModelOptions = computed(() => [
  { label: "恢复自动识别", value: "auto" },
  ...modelOptions.value,
]);

// 筛选与搜索后的展示行, 交给 QtTable 前端分页
const filteredRows = computed(() => {
  const keyword = tableSearch.value.trim().toLowerCase();
  return props.rows.filter((row) => {
    if (
      filterStatus.value !== "all" &&
      row.status !== statusTextOf(filterStatus.value)
    ) {
      return false;
    }
    if (!keyword) return true;
    return `${row.sourceTable} ${row.targetTable}`
      .toLowerCase()
      .includes(keyword);
  });
});

// 各状态表数, 供顶部进度条与状态筛选下拉展示
const statusCounts = computed(() => {
  const counts = { all: props.rows.length, auto: 0, manual: 0, pending: 0 };
  for (const row of props.rows) {
    if (row.status === "自动适配") counts.auto += 1;
    else if (row.status === "已指定") counts.manual += 1;
    else if (row.status === "待处理") counts.pending += 1;
  }
  return counts;
});
// 工具栏计数文案: 与输入配置表清单一致, 用一行 qt-hint 汇总
const tableCountText = computed(() => {
  const { all, pending } = statusCounts.value;
  const parts = [`共 ${all} 张表`];
  if (pending) parts.push(`待处理 ${pending} 张`);
  parts.push(`已选 ${selectedNames.value.length} 张`);
  return parts.join("　");
});
const filterActive = computed(
  () => filterStatus.value !== "all" || Boolean(tableSearch.value.trim())
);

// 首次拿到表清单且存在待处理表时默认只看待处理; 用户手动切换筛选后不再自动改动
// 自动筛到待处理后, 待处理清零(元数据补齐或全部处理完)时回到全部表, 避免停在空列表
let filterAutoApplied = false;
const filterIsAuto = ref(false);
// 目标元数据查询中的状态是临时值, 等 loading 结束后再判断
watch(
  [() => statusCounts.value.pending, () => props.loading],
  ([pending, loading]) => {
    if (loading || props.readonly || !props.rows.length) return;
    if (!filterAutoApplied) {
      filterAutoApplied = true;
      if (pending > 0 && filterStatus.value === "all") {
        filterStatus.value = "pending";
        filterIsAuto.value = true;
      }
      return;
    }
    if (filterIsAuto.value && pending === 0 && filterStatus.value === "pending") {
      filterStatus.value = "all";
      filterIsAuto.value = false;
    }
  },
  { immediate: true }
);

// 状态说明短语: 按原因前缀归类, 保证在状态列内一行放得下; 未归类的原样展示并截断
const STATUS_HINT_RULES = [
  ["未发现来源主键", "无来源主键"],
  ["来源表为聚合模型", "来源为聚合模型"],
  ["唯一键模型缺少键字段", "缺少键字段"],
  ["主键模型缺少键字段", "缺少键字段"],
  ["主键字段", "主键字段不可用"],
  ["仅使用已有表，目标表不存在", "目标表不存在"],
  ["人工指定键字段尚未验证唯一性", "键字段待校验"],
  ["已有目标表未发现主键", "目标表无主键"],
  ["无法识别目标表模型", "无法识别目标模型"],
  ["等待比对目标库表", "等待比对目标表"],
];

/**
 * 状态列说明: 自动适配的已有表提示沿用方式, 待处理表给出原因
 * @returns {{short: string, full: string}|null}
 */
function statusHintOf(row) {
  if (row.status === "自动适配" && row.knownExist) {
    const text = row.showExistingMetadata ? "沿用目标表结构" : "直接复用已有表建表";
    return { short: text, full: text };
  }
  if (row.status !== "待处理") return null;
  if (props.schemaMode === "existing" && !row.showExistingMetadata) {
    return {
      short: "目标表不存在",
      full: "目标表不存在。建议修改【目标表处理】为：目标表不存在时自动创建",
    };
  }
  const full = row.showExistingMetadata ? row.reason || "" : pendingReasonOf(row);
  const rule = STATUS_HINT_RULES.find(([prefix]) => full.startsWith(prefix));
  return { short: rule ? rule[1] : full, full };
}

// 待处理原因: 优先取行校验问题, 其次取识别说明
function pendingReasonOf(row) {
  return row.issues?.[0] || row.reason || "请补全表模型和键字段";
}

function statusTextOf(value) {
  return (
    { auto: "自动适配", manual: "已指定", pending: "待处理" }[value] || "all"
  );
}

// ── QtWrap/QtTable 标准接入 ──
const tableRef = ref(null);
const selectedNames = ref([]);

/**
 * 构建列定义: 只读时去掉多选列
 * @returns {Array<Object>} QtTable 列配置
 */
function buildColumns() {
  const cols = [];
  if (!props.readonly)
    cols.push({
      type: "selection",
      width: 45,
      minWidth: 45,
      align: "center",
      reserveSelection: true,
      // 仅待处理/已指定的行可勾选批量处理; 自动适配的行无需再看批量设置
      selectable: (row) => row.status !== "自动适配",
    });
  cols.push(
    {
      // 来源表与目标表合并为一列, 始终展示「来源表 → 目标表」, 同名时也明确目标表名
      label: "来源表 → 目标表",
      prop: "sourceTable",
      slot: "sourceTable",
      className: props.readonly ? undefined : "db-sync-table-column",
      minWidth: 240,
      align: "left",
    },
    {
      label: "目标表模型",
      slot: "model",
      width: 180,
      minWidth: 160,
      align: "left",
      // 自动建表时需要逐表确认模型, 表头展示必填标识; 只读态不展示
      required: props.autoCreate && !props.readonly,
    },
    {
      label: "键字段（可多选）",
      prop: "keyFields",
      slot: "keys",
      minWidth: 200,
      align: "left",
    },
    {
      label: "状态",
      prop: "status",
      slot: "status",
      width: 180,
      minWidth: 180,
      align: "center",
      // 状态列含标签与提示文案, 关闭默认的单元格溢出提示, 避免悬浮出现拼接文本
      showOverflowTooltip: false,
    }
  );
  return cols;
}

// 显隐列靠改写列对象的 hide 生效, 必须用 reactive 数组承载
const qtColumns = reactive([]);

watch(
  [() => props.readonly, () => props.autoCreate],
  () => qtColumns.splice(0, qtColumns.length, ...buildColumns()),
  { immediate: true }
);

// 工具栏右侧二选一: 编辑态放筛选与搜索, 只读态放刷新/显隐列图标
const wrapConfig = computed(() => ({
  fullContent: false,
  actions: {
    table: {
      search: false,
      refresh: props.readonly,
      columns: props.readonly,
    },
  },
}));

const tableStore = reactive({
  config: {
    autoPagination: true,
    table: {
      size: "small",
      height: 280,
      rowKey: "sourceTable",
      onSelectionChange: handleSelectionChange,
    },
    pagination: {
      pageSizes: PAGE_SIZES,
      notAutoScroll: true,
    },
  },
  func: () => Promise.resolve({ data: filteredRows.value }),
  columns: qtColumns,
});

function handleSelectionChange(selection) {
  selectedNames.value = selection.map((row) => row.sourceTable);
}

// 本筛选视图内人工逐行编辑过的表: 状态变化后仍留在当前列表, 便于继续补全键字段
const editedNames = new Set();

// 搜索/筛选变化后按新条件重新取数
watch([tableSearch, filterStatus], () => {
  editedNames.clear();
  tableRef.value?.getList();
});

// 行快照: 模型/键字段等行内编辑只原位更新对应行, 不整表重新取数, 避免列表闪烁
const rowSnapshots = new Map();
// 初始化即记录当前行集合, 避免首次行内编辑被误判为表集合变化而整表刷新
let renderedTableNames = props.rows.map((row) => row.sourceTable).join(",");

function rowSnapshotKey(row) {
  return [
    row.targetTable,
    row.status,
    row.model,
    (row.keyFields || []).join(","),
    row.comment,
    row.knownExist ? 1 : 0,
    row.exists === undefined ? "" : row.exists ? 1 : 0,
    row.fieldCount ?? "",
    (row.issues || []).join("；"),
    row.reason,
  ].join("|");
}

function seedRowSnapshots() {
  rowSnapshots.clear();
  for (const row of props.rows) {
    rowSnapshots.set(row.sourceTable, { signature: rowSnapshotKey(row) });
  }
}

seedRowSnapshots();

// 表集合变化时才整体重新取数, 同时同步快照
function refreshTableRows() {
  renderedTableNames = props.rows.map((row) => row.sourceTable).join(",");
  seedRowSnapshots();
  tableRef.value?.getList();
}

// 仅同步表集合变化时整体重新取数; 行内编辑(模型/键字段/状态)一律原位更新, 不触发表格加载
watch(
  () => props.rows,
  (rows) => {
    const names = rows.map((row) => row.sourceTable).join(",");
    if (names !== renderedTableNames) {
      refreshTableRows();
      return;
    }
    // 收集变化行后一次性批量更新: 逐行 updateRow 每次都线性查找, 上万张表时会卡死页面
    const changed = [];
    for (const row of rows) {
      const signature = rowSnapshotKey(row);
      if (rowSnapshots.get(row.sourceTable)?.signature === signature) continue;
      rowSnapshots.set(row.sourceTable, { signature });
      changed.push(row);
    }
    // 按状态筛选时, 元数据补齐或批量处理导致状态不再符合筛选的行要移出列表;
    // 逐行编辑过的行保留在原位, 避免刚改完模型就从眼前消失
    const statusText = statusTextOf(filterStatus.value);
    const stale =
      filterStatus.value !== "all" &&
      changed.some(
        (row) => row.status !== statusText && !editedNames.has(row.sourceTable)
      );
    if (stale) {
      refreshTableRows();
      return;
    }
    tableRef.value?.updateRows?.(changed);
  }
);

// ── 批量操作 ──
const batchVisible = ref(false);
const batchModel = ref("auto");

// 键字段来源: source 沿用来源主键 / names 按字段名指定 / none 明细模型不指定排序键
const batchKeySource = ref("source");
const batchKeyNames = ref([]);
const batchApplying = ref(false);
const batchProgress = ref("");
// 读取来源字段的并发数: 逐表接口, 控制并发避免一次打满后端
const FIELD_LOAD_CONCURRENCY = 6;

// 打开弹窗时重置为「恢复自动识别」, 避免沿用上次选择
function openBatchDialog() {
  batchModel.value = "auto";
  batchKeySource.value = "source";
  batchKeyNames.value = [];
  batchProgress.value = "";
  batchVisible.value = true;
}

// 切换模型时重置为该模型的默认键字段来源, 已填写的字段名保留
watch(batchModel, (model) => {
  if (batchKeySource.value === "names") return;
  batchKeySource.value = model === "duplicate" ? "none" : "source";
});

// 字段名候选: 所选表中已加载字段的并集, 未加载的表仍可直接输入字段名
const batchFieldNameOptions = computed(() => {
  if (!batchVisible.value) return [];
  const names = new Set();
  for (const name of selectedNames.value) {
    for (const field of fieldsBySourceTable.value.get(name) || []) {
      const fieldName = normalizeSinkField(field).name;
      if (fieldName) names.add(fieldName);
    }
  }
  return [...names].sort((a, b) => a.localeCompare(b));
});

/**
 * 字段能否作为指定模型的键: 口径与行内键字段下拉一致
 * @returns {string} 不可用原因, 可用时为空串
 */
function keyIssueOf(field, model) {
  if (isStarRocks.value)
    return getStarRocksCreateKeyIssue(field, model.toUpperCase(), { allowNullableSourcePrimaryKey: true }) || "";
  return model === "duplicate" ? getDorisDuplicateKeyIssue(field) : "";
}

/**
 * 并发读取多张表的来源字段, 已缓存的表直接复用
 * @returns {Promise<Map<string, Array|null>>} 表名 → 字段列表, 读取失败为 null
 */
async function loadFieldsFor(rows) {
  const result = new Map();
  const queue = [];
  for (const row of rows) {
    const cached = fieldsBySourceTable.value.get(row.sourceTable);
    if (Array.isArray(cached) && cached.length) result.set(row.sourceTable, cached);
    else queue.push(row.sourceTable);
  }
  if (!queue.length || typeof props.loadFields !== "function") return result;
  let done = 0;
  batchProgress.value = `正在读取来源字段 0 / ${queue.length}`;
  const worker = async () => {
    while (queue.length) {
      const name = queue.shift();
      try {
        const fields = await props.loadFields(name);
        result.set(name, Array.isArray(fields) && fields.length ? fields : null);
      } catch {
        result.set(name, null);
      }
      done += 1;
      batchProgress.value = `正在读取来源字段 ${done} / ${done + queue.length}`;
    }
  };
  await Promise.all(Array.from({ length: Math.min(FIELD_LOAD_CONCURRENCY, queue.length) }, worker));
  batchProgress.value = "";
  return result;
}

/**
 * 按字段名为一张表匹配键字段
 * @returns {{keys?: string[], reason?: string}} 成功返回实际字段名, 失败返回原因
 */
function matchKeysByName(fields, names, model) {
  if (!fields) return { reason: "无法获取来源字段，请稍后重试" };
  const items = fields.map(normalizeSinkField).filter(({ name }) => name);
  const keys = [];
  const missing = [];
  for (const name of names) {
    const field = items.find((item) => item.name.toLowerCase() === name.toLowerCase());
    if (!field) {
      missing.push(name);
      continue;
    }
    const issue = keyIssueOf(field, model);
    if (issue) return { reason: `字段 ${field.name}：${issue}` };
    if (!keys.includes(field.name)) keys.push(field.name);
  }
  if (missing.length) return { reason: `缺少字段 ${missing.join("、")}` };
  return { keys };
}

// ── 批量结果 ──
const resultVisible = ref(false);
const batchResult = reactive({ applied: 0, items: [] });

// 有需关注的表时弹出结果清单, 否则只提示成功数
function showBatchResult(applied, items) {
  if (!items.length) {
    ElMessage.success(`已应用到 ${applied} 张表`);
    return;
  }
  batchResult.applied = applied;
  batchResult.items = items;
  resultVisible.value = true;
}

// 勾选结果中的表, 便于继续逐表或批量处理
function selectResultTables() {
  selectTables(batchResult.items.map((item) => item.sourceTable));
  resultVisible.value = false;
}

// 用指定表替换当前勾选(自动适配行不可勾选)
function selectTables(list) {
  const names = new Set(list);
  clearSelection();
  const table = tableRef.value?.elTableRef;
  if (table) {
    for (const row of props.rows) {
      if (names.has(row.sourceTable) && row.status !== "自动适配")
        table.toggleRowSelection(row, true, false);
    }
  }
  selectedNames.value = props.rows
    .filter((row) => names.has(row.sourceTable) && row.status !== "自动适配")
    .map((row) => row.sourceTable);
}

// 无来源主键且尚未指定模型的待处理表: 明细模型无需键字段, 可一键清掉
const noKeyPendingRows = computed(() =>
  props.rows.filter(
    (row) =>
      row.status === "待处理" &&
      row.sourceKeyKnown &&
      !row.hasSourceKey &&
      // 来源为聚合模型等其他原因的待处理表需人工判断, 不纳入一键处理
      (row.issues || []).some((issue) => issue.startsWith("未发现来源主键")) &&
      !row.model &&
      !row.knownExist &&
      canEditModel(row)
  )
);

// ── 明细模型说明: 一键设置与批量弹窗共用 ──
const DUPLICATE_IMPACTS = [
  { label: "不去重", text: "同一条数据多次写入会保留多行。" },
  { label: "不更新", text: "来源数据修改、删除后，目标表不会同步。" },
  { label: "适用于", text: "日志、流水等只追加的数据，或每次清空后全量写入的任务。" },
];
const WRITE_MODE_TEXT = Object.fromEntries(
  WAREHOUSE_WRITE_MODE_OPTIONS.map(({ label, value }) => [value, label])
);

// GuideTipPanel 内容按行展示; 文案均为本地常量, 可安全用于 v-html
const duplicateImpactHtml = DUPLICATE_IMPACTS.map(({ label, text }) => `${label}：${text}`).join("<br/>");

// 当前写入方式对明细模型的影响: 追加写入时重复行会随每次运行累积
const writeModeNotice = computed(() => {
  const label = WRITE_MODE_TEXT[props.writeMode] || props.writeModeLabel;
  if (props.writeMode === "append")
    return {
      type: "warning",
      title: `当前写入方式为「${label}」，每次运行都会累积重复行`,
      description: `建议改为「${WRITE_MODE_TEXT.overwrite}」，或为有唯一字段的表指定唯一键。`,
    };
  if (props.writeMode === "overwrite")
    return {
      type: "primary",
      title: `当前写入方式为「${label}」，重复运行不会累积重复行`,
      description: "",
    };
  return null;
});

const uniqueKeySuggestion = computed(
  () =>
    `有业务唯一字段（如 ID、编码）的表，建议「只勾选这些表」后改用${
      isStarRocks.value ? "主键模型" : "唯一键模型"
    }，并按字段名指定键字段。`
);

const duplicateVisible = ref(false);
const duplicateTargets = ref([]);
function applyDuplicateToNoKeyRows() {
  if (!noKeyPendingRows.value.length) return;
  duplicateTargets.value = [...noKeyPendingRows.value];
  duplicateVisible.value = true;
}

function confirmDuplicateForNoKeyRows() {
  const targets = duplicateTargets.value;
  const entries = {};
  for (const row of targets) {
    entries[row.sourceTable] = buildOverride(row, { model: "duplicate", keyFields: [] });
  }
  emit("saveBatch", entries);
  duplicateVisible.value = false;
  ElMessage.success(`已将 ${targets.length} 张表设为明细模型`);
}

function selectDuplicateTargets() {
  selectTables(duplicateTargets.value.map((row) => row.sourceTable));
  duplicateVisible.value = false;
}

// reserveSelection 会保留已选行且不再受 selectable 约束, 批量写回后必须同时清掉表格勾选
function clearSelection() {
  selectedNames.value = [];
  tableRef.value?.elTableRef?.clearSelection();
}

// 切换目标表处理策略后行状态与可选范围整体变化, 由父组件通过 @change 调用重置勾选
defineExpose({ resetSelection: clearSelection });

// 可批量处理的筛选结果: 与 selection 列的 selectable 口径一致(自动适配行不可勾选)
const selectableFilteredRows = computed(() =>
  props.readonly ? [] : filteredRows.value.filter((row) => row.status !== "自动适配")
);

// 「全选」复选框状态: 针对当前筛选/搜索结果
const checkState = computed(() => {
  const list = selectableFilteredRows.value;
  if (!list.length || !selectedNames.value.length) return { all: false, some: false };
  const selected = new Set(selectedNames.value);
  let hit = 0;
  for (const { sourceTable } of list) if (selected.has(sourceTable)) hit++;
  return { all: hit === list.length, some: hit > 0 && hit < list.length };
});

/**
 * 全选/取消当前筛选结果, 不影响筛选结果外已勾选的表;
 * 依赖 reserveSelection + rowKey, 不在当前页的行同样记入表格选择
 * @param {boolean} value 是否勾选
 */
function toggleAllFiltered(value) {
  const table = tableRef.value?.elTableRef;
  if (!table) return;
  const names = new Set(selectableFilteredRows.value.map((row) => row.sourceTable));
  if (value) {
    const selected = new Set(selectedNames.value);
    for (const row of selectableFilteredRows.value) {
      if (!selected.has(row.sourceTable)) table.toggleRowSelection(row, true, false);
    }
    selectedNames.value = Array.from(new Set([...selectedNames.value, ...names]));
    return;
  }
  // 表格内部按对象引用取消勾选, 需用表格自己持有的已选行对象
  for (const row of table.getSelectionRows()) {
    if (names.has(row.sourceTable)) table.toggleRowSelection(row, false, false);
  }
  selectedNames.value = selectedNames.value.filter((name) => !names.has(name));
}

function resetSelected() {
  emit("reset", [...selectedNames.value]);
  clearSelection();
  ElMessage.success("已批量自动匹配");
}

async function applyBatch() {
  const selected = new Set(selectedNames.value);
  const targets = props.rows.filter((row) => selected.has(row.sourceTable));
  const model = batchModel.value;
  if (model === "auto") {
    emit("reset", targets.map((row) => row.sourceTable));
    ElMessage.success("已恢复自动识别");
    clearSelection();
    batchVisible.value = false;
    return;
  }
  // 受控表单同帧多次 emit 会基于旧 props 互相覆盖, 批量必须合并为一次写回
  const entries = {};
  const items = [];
  if (batchKeySource.value === "names") {
    batchApplying.value = true;
    let fieldMap;
    try {
      fieldMap = await loadFieldsFor(targets);
    } finally {
      batchApplying.value = false;
    }
    for (const row of targets) {
      const { keys, reason } = matchKeysByName(fieldMap.get(row.sourceTable), batchKeyNames.value, model);
      if (reason) items.push({ sourceTable: row.sourceTable, applied: false, reason });
      else entries[row.sourceTable] = buildOverride(row, { model, keyFields: keys });
    }
  } else {
    for (const row of targets) {
      // 「不指定」沿用原批量口径: 已是明细模型的表保留现有排序键, 其余表清空并按建表规则生成
      const keyFields = keysForModel(row, model);
      entries[row.sourceTable] = buildOverride(row, { model, keyFields });
      // 主键/唯一键模型沿用来源主键时, 无来源主键的表模型已改但仍缺键字段
      if (model !== "duplicate" && !(row.declaredKeys || []).length)
        items.push({
          sourceTable: row.sourceTable,
          applied: true,
          reason: "未发现来源主键，请逐表指定键字段或改用「按字段名指定」",
        });
    }
  }
  const applied = Object.keys(entries).length;
  if (applied) emit("saveBatch", entries);
  clearSelection();
  batchVisible.value = false;
  showBatchResult(applied, items);
}

/**
 * 以当前行有效值为基础构造完整覆盖项, 供行内编辑与批量应用写回;
 * 模型只保留已显式指定过的值, 不再把自动识别结果烘焙进覆盖项
 */
function buildOverride(row, patch = {}) {
  const base = {
    targetName: String(row.override?.targetName || ""),
    keyFields: Array.isArray(row.override?.keyFields)
      ? [...row.override.keyFields]
      : [...(row.keyFields || [])],
  };
  // 写入方式无逐表入口, 只有历史数据显式覆盖过才保留, 否则跟随全局配置
  if (row.override?.writeMode) base.writeMode = row.override.writeMode;
  if (row.override?.model) base.model = row.override.model;
  return { ...base, ...patch };
}

// 仅使用已有表/只读态下, 待处理行不展示可编辑控件, 模型与键字段列统一展示「-」
function isPendingRow(row) {
  return row.status === "待处理";
}

// 只读态一律只读; 待处理行允许人工补全模型与键字段;
// 自动建表策略下目标表不存在的行可编辑; 其余(自动适配/已存在目标表)只读展示目标端值, 无值时展示「-」
function canEditModel(row) {
  if (props.readonly || props.schemaMode === "existing" || (row.showExistingMetadata && row.knownExist)) return false;
  return row.status === "待处理" || (props.autoCreate && !row.knownExist);
}

// 步骤校验失败后, 仅标记仍需人工补全的行; 已存在目标表沿用目标端结构, 不参与必填校验
// 模型为空时键字段同样无法确定, 两列一起标记
function showCellError(row, field) {
  if (!props.validationFailed || !props.autoCreate || !canEditModel(row)) return false;
  if (field === "model") return !row.model;
  if (row.model === "duplicate") return false;
  return !row.model ||
    Boolean(row.primaryKeyIssue) ||
    !(row.keyFields || []).length;
}

function knownExistTitle(row) {
  return row.knownExist ? "已存在目标表，按目标端主键匹配模型与键字段" : "";
}

function statusTagType(status) {
  return (
    { 自动适配: "success", 已指定: "primary", 待处理: "warning" }[status] ||
    "info"
  );
}

// ── 行内编辑: 模型下拉与键字段系统下拉 ──
function keysForModel(row, model) {
  if (model === "duplicate") return row.model === model ? [...(row.keyFields || [])] : [];
  if (!isStarRocks.value)
    return [...(row.model === "duplicate" ? row.declaredKeys || [] : row.keyFields || [])];
  if (model === row.model) return [...(row.keyFields || [])];
  // 延迟到来源主键和字段类型均已识别后再自动带出。
  if (model === "primary" && !row.knownExist) return undefined;
  return [...(row.declaredKeys || [])];
}

// 下拉改动先存草稿, 等下拉收起(失焦)后再写回: 避免还在多选时表格立即刷新、下拉被重建
const modelDrafts = ref({});
const keyDrafts = ref({});

function modelDraftValue(row) {
  return row.sourceTable in modelDrafts.value
    ? modelDrafts.value[row.sourceTable]
    : row.model || "";
}

function setModelDraft(row, value) {
  modelDrafts.value = { ...modelDrafts.value, [row.sourceTable]: value };
}

function handleModelVisibleChange(row, visible) {
  if (visible) return;
  const draft = modelDrafts.value[row.sourceTable];
  if (draft === undefined) return;
  const next = { ...modelDrafts.value };
  delete next[row.sourceTable];
  modelDrafts.value = next;
  if (draft === (row.model || "")) return;
  editedNames.add(row.sourceTable);
  emit(
    "save",
    row.sourceTable,
    buildOverride(row, {
      model: draft,
      keyFields: keysForModel(row, draft),
    })
  );
  if (draft === "primary" && !row.knownExist) ensureFieldOptions(row);
}

function keysDraftValue(row) {
  return row.sourceTable in keyDrafts.value
    ? keyDrafts.value[row.sourceTable]
    : row.keyFields || [];
}

function setKeysDraft(row, value) {
  keyDrafts.value = {
    ...keyDrafts.value,
    [row.sourceTable]: [...(value || [])],
  };
}

function handleKeysVisibleChange(row, visible) {
  if (visible) {
    ensureFieldOptions(row);
    return;
  }
  const draft = keyDrafts.value[row.sourceTable];
  if (!draft) return;
  const next = { ...keyDrafts.value };
  delete next[row.sourceTable];
  keyDrafts.value = next;
  const current = row.keyFields || [];
  if (
    draft.length === current.length &&
    draft.every((key, index) => key === current[index])
  ) {
    return;
  }
  editedNames.add(row.sourceTable);
  emit("save", row.sourceTable, buildOverride(row, { keyFields: draft }));
}

// 字段数据直接取最新清单，避免表格行未刷新时继续使用旧字段。
const fieldsBySourceTable = computed(() =>
  new Map(props.rows.map(({ sourceTable, fields }) => [sourceTable, fields]))
);
const fieldLoading = ref({});
const fieldLoadFailed = ref({});

function availableKeyFields(row) {
  const fields = (fieldsBySourceTable.value.get(row.sourceTable) || [])
    .map(normalizeSinkField)
    .filter(({ name }) => name);
  if (!row.model || (!isStarRocks.value && row.model !== "duplicate")) return fields;
  return fields.map((field) => ({
    ...field,
    issue: isStarRocks.value
      ? getStarRocksCreateKeyIssue(field, row.model.toUpperCase(), { allowNullableSourcePrimaryKey: true })
      : getDorisDuplicateKeyIssue(field),
  }));
}

async function ensureFieldOptions(row) {
  const name = row.sourceTable;
  if (fieldLoading.value[name] || typeof props.loadFields !== "function")
    return;
  fieldLoadFailed.value[name] = false;
  fieldLoading.value[name] = true;
  try {
    await props.loadFields(name);
  } catch {
    fieldLoadFailed.value[name] = true;
  } finally {
    fieldLoading.value[name] = false;
  }
}

// 同步表变化后已选定行可能失效, 清空避免批量操作误落到不存在的表
watch(
  () => props.rows.map((row) => row.sourceTable).join(","),
  () => clearSelection()
);
</script>

<style lang="scss" scoped>
// 状态筛选下拉: 覆盖 .el-select 默认的 100% 宽度, 与搜索框同行靠右
.status-filter.el-select {
  width: 170px;
  flex: none;
}

.target-name {
  margin-left: 6px;
  color: var(--el-text-color-secondary);
}

.model-option-key {
  float: right;
  margin-left: var(--qt-space-3);
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

// 状态说明: 单行省略, 完整原因见悬浮提示
.status-reason {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.duplicate-targets {
  margin: var(--qt-space-3) 0 var(--qt-space-1);
  line-height: 22px;

  b {
    color: var(--el-color-primary);
  }
}

.duplicate-name-list {
  max-height: 240px;
  overflow-y: auto;
  line-height: 22px;
}

.duplicate-tip {
  margin-bottom: var(--qt-space-2);
}

.batch-progress {
  margin-right: var(--qt-space-3);
}

.batch-result-summary {
  margin: 0 0 var(--qt-space-3);

  b {
    color: var(--el-color-primary);
  }
}

.batch-check-all {
  margin: 0 var(--qt-space-1) 0 0;
}

// 批量弹窗: tip 绝对定位在控件下方, 留出多行提示空间并允许换行
.batch-model-item {
  margin-bottom: 44px;
}

.batch-model-tip {
  white-space: normal;
  line-height: 18px;
}
</style>
