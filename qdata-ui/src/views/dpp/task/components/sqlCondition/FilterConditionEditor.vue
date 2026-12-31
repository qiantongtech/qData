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
  <div class="filter-condition-editor">
    <GuideTipPanel
      type="hint"
      :title="!realtime
        ? '只填写 WHERE 之后的条件，可引用内置参数与本任务全局参数；工具栏的推荐条件、插入参数及右侧字段的「插入」「快捷条件」会写入光标处，单表留空保存即清除。'
        : $t('dpp.mysqlSync.filterTip')"
      allow-wrap
      class="mb15"
    />
    <!-- 布局对齐「业务限定 · 计算逻辑」: 左 SQL 编辑器 + 右字段表 -->
    <div class="editor-section">
      <div class="editor-left">
        <div v-if="!realtime" class="editor-toolbar">
          <el-dropdown
            trigger="click"
            :disabled="!recommendations.length"
            @command="(snippet) => insertText(snippet, true)"
          >
            <el-button
              type="primary"
              link
              :disabled="!recommendations.length"
              :title="recommendations.length ? '' : '未识别到创建/更新时间字段'"
            >
              <el-icon class="toolbar-icon"><MagicStick /></el-icon>推荐条件
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                  v-for="item in recommendations"
                  :key="item.label"
                  :command="item.snippet"
                  :title="item.snippet"
                >
                  {{ item.label }}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <ParamInsertMenu :task-params="taskParams" @insert="(expression) => insertText(expression)" />
          <el-button type="primary" link @click="emit('openPresets')">
            <el-icon class="toolbar-icon"><Operation /></el-icon>更多参数
          </el-button>
        </div>
        <div class="editor-content">
          <SqlEditor
            ref="sqlEditorRef"
            :value="text"
            :placeholder="realtime ? 'id > 0' : placeholder"
            theme="default"
            class="sql-editor-container"
            @changeTextarea="(value) => (text = value)"
          />
          <el-button class="copy-btn" link @click="handleCopy">
            <img src="@/assets/common/icons/sql/copy.svg" alt="" class="copy-icon" />
          </el-button>
        </div>
        <SqlParamPreview v-if="!realtime" :sql="previewSql" :tip="previewTip" :task-params="taskParams" />
      </div>

      <div class="editor-right">
        <div class="field-search">
          <el-input
            v-model="fieldSearch"
            :placeholder="fieldsHint ? `在${fieldsHint}中搜索` : '请输入字段中文/英文名称'"
            prefix-icon="Search"
            clearable
            :disabled="!fields.length"
          />
        </div>
        <div class="field-table">
          <el-table v-loading="fieldsLoading" :data="shownFields" height="100%">
            <el-table-column label="字段名称" min-width="150" show-overflow-tooltip>
              <template #default="{ row }">
                {{ row.name }}
                <qt-dict-tag v-if="row.primaryKey" class="ml5" value="主键" type="success" size="small" />
              </template>
            </el-table-column>
            <el-table-column prop="comment" label="中文名称" min-width="110" show-overflow-tooltip />
            <el-table-column prop="type" label="类型" min-width="100" show-overflow-tooltip />
            <el-table-column label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <!-- 每行只给一个操作: 日期类字段为快捷条件, 其余字段为插入字段名 -->
                <el-dropdown
                  v-if="!realtime && templatesOf(row).length"
                  trigger="click"
                  placement="bottom-end"
                  @command="(snippet) => insertText(snippet, true)"
                >
                  <el-button type="primary" link>
                    <el-icon class="toolbar-icon"><MagicStick /></el-icon>快捷条件
                  </el-button>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item
                        v-for="item in templatesOf(row)"
                        :key="item.label"
                        :command="item.snippet"
                        :divided="item.divided"
                        :title="item.snippet"
                      >
                        {{ item.label }}
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
                <el-button v-else type="primary" link @click="insertText(row.name)">
                  <img src="@/assets/common/icons/sql/insert.svg" alt="" class="btn-icon" />插入
                </el-button>
              </template>
            </el-table-column>
            <template #empty>
              <div class="emptyBg">
                <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                <p v-if="fieldsError">
                  字段加载失败，<el-button link type="primary" @click="loadFields">重试</el-button>
                </p>
                <p v-else>{{ fieldsEmptyText }}</p>
              </div>
            </template>
          </el-table>
        </div>
      </div>
    </div>
    <!-- 调用方追加的表单项（如批量的应用范围） -->
    <div v-if="$slots.default" class="editor-extra">
      <slot />
    </div>
  </div>
</template>

<script setup name="FilterConditionEditor">
/**
 * @file FilterConditionEditor.vue
 * @description 过滤条件编辑器（布局对齐业务限定的计算逻辑编辑区）:
 *              左侧 SqlEditor + 工具栏（推荐条件 / 插入参数 / 更多参数）, 右侧字段表（插入 / 快捷条件）;
 *              点击即插入到光标处; 产出仍是一段 WHERE 条件字符串, 不改变保存口径。
 * @props modelValue 条件文本；tableNames 编辑的表（单表或批量）；
 *        columnLoader(tableName) 读取表字段，或 readyFields 直接传入已加载字段；
 *        connectorId 来源连接器（决定日期字面量写法）；taskParams 任务全局参数（缺省取注入）
 * @emits update:modelValue；openPresets 打开「参数设置」弹窗
 * @expose insertText(snippet) 供「参数设置」弹窗插入参数
 */
import { computed, nextTick, onMounted, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import GuideTipPanel from "@/components/QtGuideTip/GuideTipPanel.vue";
import SqlEditor from "@/components/QtSqlEditor/index.vue";
import { writeClipboardText } from "@/directive/common/copyText.js";
import ParamInsertMenu from "./ParamInsertMenu.vue";
import SqlParamPreview from "./SqlParamPreview.vue";

const props = defineProps({
  modelValue: { type: String, default: "" },
  tableNames: { type: Array, default: () => [] },
  columnLoader: { type: Function, default: null },
  connectorId: { type: String, default: "" },
  // 实时转换直接匹配来源列，不解析调度参数。
  realtime: { type: Boolean, default: false },
  // 已就绪的字段列表（单表页面已加载过字段时直接传入）; 传入后不再调用 columnLoader
  readyFields: { type: Array, default: null },
  // 任务全局参数; 不传时取页面注入的 syncTaskGlobalParams
  taskParams: { type: Array, default: null },
});

const emit = defineEmits(["update:modelValue", "openPresets"]);

// 批量编辑时最多为这么多张表求共同字段, 避免一次发出过多字段查询
const MAX_BATCH_TABLES = 50;
const LOAD_CONCURRENCY = 5;

const placeholder = "示例：dt >= '$[yyyy-MM-dd-1]' AND order_status = 1";

const text = computed({
  get: () => props.modelValue || "",
  set: (value) => emit("update:modelValue", value),
});

// ── 插入: 走 SqlEditor 内的 CodeMirror 光标, 自动补齐前后空格与 AND ──
const sqlEditorRef = ref(null);

/**
 * 在光标处插入片段, 自动补齐前后空格; 作为完整条件插入时, 前面已有条件则自动补 AND
 * @param {string} snippet 插入内容
 * @param {boolean} asCondition 是否为完整条件
 */
function insertText(snippet, asCondition = false) {
  const cm = sqlEditorRef.value?.editor;
  if (!cm) {
    text.value = text.value ? `${text.value} ${snippet}` : snippet;
    return;
  }
  const doc = cm.getDoc();
  const from = doc.getCursor("from");
  const to = doc.getCursor("to");
  const value = doc.getValue();
  const before = value.slice(0, doc.indexFromPos(from));
  const after = value.slice(doc.indexFromPos(to));
  let piece = snippet;
  const head = before.trimEnd();
  if (asCondition && head && !/(\bAND|\bOR|\()$/i.test(head)) piece = `AND ${piece}`;
  if (before && !/[\s(]$/.test(before)) piece = ` ${piece}`;
  if (after && !/^[\s)]/.test(after)) piece = `${piece} `;
  // replaceRange 会触发 SqlEditor 的 change, 由 changeTextarea 回写 v-model
  doc.replaceRange(piece, from, to);
  cm.focus();
}

/**
 * 复制文本, 交互与业务限定编辑区一致
 * @param {string} value 待复制内容
 * @param {HTMLElement} target 兼容复制时文本框的容器，保持在当前弹窗内
 */
async function copyText(value, target) {
  if (!value) {
    ElMessage.warning("内容为空");
    return;
  }
  try {
    await writeClipboardText(value, target);
    ElMessage.success("复制成功");
  } catch {
    ElMessage.error("复制失败");
  }
}

const handleCopy = (event) => copyText(text.value, event.currentTarget.parentElement);

// ── 预计执行 SQL: 与提交口径一致, 有条件时为 SELECT * FROM 表 WHERE 条件; 参数翻译由 SqlParamPreview 完成 ──
const previewTable = computed(() => props.tableNames[0] || "");
const previewTip = computed(() => {
  const sample = props.tableNames.length > 1 ? `以 ${previewTable.value} 为例，` : "";
  return `${sample}参数按当前时间推算，实际以调度时间为准；表名执行时会带库/模式并按数据库规则加引号`;
});
const previewSql = computed(() => {
  const condition = String(text.value || "").trim();
  const head = `SELECT * FROM ${previewTable.value}`;
  if (!condition) return head;
  return `${head}\n${/^where\b/i.test(condition) ? condition : `WHERE ${condition}`}`;
});

defineExpose({ insertText });

// ── 字段 ──
const fields = ref([]);
const fieldsLoading = ref(false);
const fieldsError = ref(false);
const fieldSearch = ref("");
const tooManyTables = computed(() => props.tableNames.length > MAX_BATCH_TABLES);
let loadId = 0;

const fieldsHint = computed(() => {
  if (props.tableNames.length <= 1 || tooManyTables.value) return "";
  return ` ${props.tableNames.length} 张表的共同字段`;
});

// 排序: 主键最上, 其次有快捷条件的日期类字段, 其余在后; 组内保持原字段顺序
const sortedFields = computed(() => {
  const keys = [];
  const quick = [];
  const rest = [];
  for (const field of fields.value) {
    if (field.primaryKey) keys.push(field);
    else if (templatesOf(field).length) quick.push(field);
    else rest.push(field);
  }
  return [...keys, ...quick, ...rest];
});

const shownFields = computed(() => {
  const keyword = fieldSearch.value.trim().toLowerCase();
  if (!keyword) return sortedFields.value;
  return sortedFields.value.filter((field) =>
    `${field.name} ${field.comment}`.toLowerCase().includes(keyword)
  );
});

const fieldsEmptyText = computed(() => {
  if (tooManyTables.value) {
    return `已勾选超过 ${MAX_BATCH_TABLES} 张表，不展示共同字段，可直接输入字段名`;
  }
  if (fieldsLoading.value) return "字段加载中";
  return fieldSearch.value ? "没有匹配的字段" : "暂无字段";
});

/**
 * 加载字段: 单表直接取; 批量按并发分批取后求共同字段（按字段名忽略大小写, 类型取首张表）
 */
/**
 * 统一字段结构: 兼容 columnsList(engName/cnName/pkFlag) 与页面已归一的 name/comment/primaryKey
 * @param {Object} field 字段
 * @returns {{name: string, type: string, comment: string, primaryKey: boolean}}
 */
function normalizeField(field) {
  return {
    name: String(field.name || field.columnName || field.engName || ""),
    type: String(field.type || field.columnType || ""),
    comment: String(field.comment || field.cnName || field.columnComment || ""),
    primaryKey: field.primaryKey === true || String(field.pkFlag) === "1",
  };
}

async function loadFields() {
  const requestId = ++loadId;
  fields.value = [];
  fieldsError.value = false;
  if (Array.isArray(props.readyFields)) {
    fields.value = props.readyFields.map(normalizeField).filter((field) => field.name);
    return;
  }
  if (!props.columnLoader || !props.tableNames.length || tooManyTables.value) return;
  fieldsLoading.value = true;
  try {
    const lists = [];
    for (let offset = 0; offset < props.tableNames.length; offset += LOAD_CONCURRENCY) {
      const batch = props.tableNames.slice(offset, offset + LOAD_CONCURRENCY);
      lists.push(...(await Promise.all(batch.map((name) => props.columnLoader(name)))));
      if (requestId !== loadId) return;
    }
    const [first = [], ...rest] = lists;
    const fieldKey = (field) => props.realtime ? field.name : field.name.toLowerCase();
    const restSets = rest.map((list) => new Set(list.map(fieldKey)));
    fields.value = first.filter((field) =>
      restSets.every((names) => names.has(fieldKey(field)))
    );
  } catch {
    if (requestId === loadId) fieldsError.value = true;
  } finally {
    if (requestId === loadId) fieldsLoading.value = false;
  }
}

// 单表页面字段随选表异步加载, 传入的字段变化时同步刷新
watch(() => props.readyFields, () => {
  if (Array.isArray(props.readyFields)) loadFields();
});

onMounted(() => {
  loadFields();
  // 回显已有条件时光标放到末尾, 首次插入接在已有条件之后
  nextTick(() => {
    const cm = sqlEditorRef.value?.editor;
    if (!cm) return;
    const last = cm.lastLine();
    cm.setCursor({ line: last, ch: cm.getLine(last).length });
    // SqlEditor 默认 autofocus, 只读预览后挂载会抢走焦点, 这里交还给条件编辑器
    cm.focus();
  });
});

// ── 快捷条件 ──
// Oracle 系日期比较不能依赖会话日期格式, 用 TO_DATE 明确格式
const ORACLE_LIKE = ["oracle", "oceanbase_oracle", "dm8"];
const DATE_TYPES = new Set(["DATE"]);
const DATETIME_TYPES = new Set([
  "DATETIME", "DATETIME2", "SMALLDATETIME", "TIMESTAMP", "TIMESTAMPTZ",
  "TIMESTAMP WITH TIME ZONE", "TIMESTAMP WITHOUT TIME ZONE", "TIMESTAMP WITH LOCAL TIME ZONE",
]);
const STRING_TYPES = new Set([
  "CHAR", "VARCHAR", "VARCHAR2", "NVARCHAR", "NVARCHAR2", "NCHAR", "TEXT", "STRING",
  "CHARACTER", "CHARACTER VARYING",
]);
const INTEGER_TYPES = new Set(["INT", "INTEGER", "BIGINT", "NUMBER", "NUMERIC", "DECIMAL", "INT4", "INT8"]);
// 字符串/整数字段只有名称像日期分区键时才给日期模板, 避免对普通编码字段误推荐
const DATE_LIKE_NAME = /(^|_)(dt|ds|pt|date|day|biz_?date|stat_?date|data_?date)(_|$)/i;

/**
 * 归一字段类型: 去掉长度/精度与 UNSIGNED
 * @param {string} type 原始类型
 * @returns {string} 大写基础类型
 */
function baseType(type) {
  return String(type || "")
    .toUpperCase()
    .replace(/\([^)]*\)/g, "")
    .replace(/\s+UNSIGNED\b/g, "")
    .replace(/\s+/g, " ")
    .trim();
}

/**
 * 日期字面量: 默认带引号字符串, Oracle 系用 TO_DATE
 * @param {string} expression 参数表达式
 * @param {boolean} withTime 是否带时分秒
 * @returns {string} SQL 字面量
 */
function dateLiteral(expression, withTime = false) {
  if (!ORACLE_LIKE.includes(props.connectorId)) return `'${expression}'`;
  return `TO_DATE('${expression}', '${withTime ? "YYYY-MM-DD HH24:MI:SS" : "YYYY-MM-DD"}')`;
}

// 名称像月/小时分区键的字符串或整数字段
const MONTH_LIKE_NAME = /(^|_)(month|mon|ym|yyyymm|stat_?month|data_?month)(_|$)/i;
const HOUR_LIKE_NAME = /(^|_)(hour|hh|hr)(_|$)/i;

/**
 * 字段是否为日期/时间类型（Oracle 系 DATE 带时分秒, 按时间类处理）
 * @param {Object} field 字段
 * @returns {"date"|"datetime"|""}
 */
function timeKindOf(field) {
  const type = baseType(field.type);
  if (DATE_TYPES.has(type)) return ORACLE_LIKE.includes(props.connectorId) ? "datetime" : "date";
  if (DATETIME_TYPES.has(type)) return "datetime";
  return "";
}

/**
 * 按字段类型给出快捷条件; 分组之间用分割线隔开; 非时间类字段返回空数组
 * 表达式只用「参数设置」里已有的内置参数与日历函数
 * @param {Object} field 字段
 * @returns {Array<{label: string, snippet: string, divided?: boolean}>}
 */
function templatesOf(field) {
  const name = field.name;
  const type = baseType(field.type);
  const kind = timeKindOf(field);
  const today = dateLiteral("$[yyyy-MM-dd]");
  const range = (from, to = today) => `${name} >= ${from} AND ${name} < ${to}`;
  const dayBefore = dateLiteral("$[yyyy-MM-dd-1]");
  const weekBefore = dateLiteral("$[yyyy-MM-dd-7]");
  const weekStart = dateLiteral("$[week_first_day(yyyy-MM-dd,0)]");
  const monthStart = dateLiteral("$[month_first_day(yyyy-MM-dd,0)]");
  const lastMonthStart = dateLiteral("$[month_first_day(yyyy-MM-dd,-1)]");
  if (kind === "date") {
    return [
      { label: "业务日期（前一天）", snippet: `${name} = ${dayBefore}` },
      { label: "调度当天", snippet: `${name} = ${today}` },
      { label: "近 7 天", snippet: range(weekBefore), divided: true },
      { label: "本周至今", snippet: range(weekStart) },
      { label: "本月至今", snippet: range(monthStart) },
      { label: "上月整月", snippet: range(lastMonthStart, monthStart) },
    ];
  }
  if (kind === "datetime") {
    const now = dateLiteral("$[yyyy-MM-dd HH:mm:ss]", true);
    const hoursAgo = (hours) => dateLiteral(`$[yyyy-MM-dd HH:mm:ss-${hours}/24]`, true);
    return [
      ...[1, 2, 6, 12].map((hours) => ({
        label: `近 ${hours} 小时`,
        snippet: range(hoursAgo(hours), now),
      })),
      { label: "前一天整天", snippet: range(dayBefore), divided: true },
      { label: "当天至今", snippet: `${name} >= ${today}` },
      { label: "近 7 天", snippet: range(weekBefore), divided: true },
      { label: "本周至今", snippet: range(weekStart) },
      { label: "本月至今", snippet: range(monthStart) },
      { label: "上月整月", snippet: range(lastMonthStart, monthStart) },
    ];
  }
  const isString = STRING_TYPES.has(type);
  const isInteger = INTEGER_TYPES.has(type);
  if (!isString && !isInteger) return [];
  // 字符串分区键带引号, 整数分区键不带
  const literal = (expression) => (isString ? `'${expression}'` : expression);
  if (HOUR_LIKE_NAME.test(name)) {
    return [{ label: "上一小时 yyyyMMddHH", snippet: `${name} = ${literal("$[yyyyMMddHH-1/24]")}` }];
  }
  if (MONTH_LIKE_NAME.test(name)) {
    return [{ label: "上月 yyyyMM", snippet: `${name} = ${literal("$[add_months(yyyyMM,-1)]")}` }];
  }
  if (!DATE_LIKE_NAME.test(name)) return [];
  if (isString) {
    return [
      { label: "业务日期 yyyyMMdd", snippet: `${name} = '\${system.biz.date}'` },
      { label: "业务日期 yyyy-MM-dd", snippet: `${name} = '$[yyyy-MM-dd-1]'` },
    ];
  }
  return [{ label: "业务日期 yyyyMMdd", snippet: `${name} = \${system.biz.date}` }];
}

// ── 推荐条件: 按常见的创建/更新时间字段名识别, 给出前一天的增量条件 ──
const UPDATE_TIME_NAME =
  /^(update_?time|updated_?at|update_?date|modify_?time|modified_?time|modify_?date|gmt_?modified|last_?update(_?time)?|last_?modified(_?time)?|upd_?time|mod_?time)$/i;
const CREATE_TIME_NAME = /^(create_?time|created_?at|create_?date|gmt_?create|insert_?time|crt_?time)$/i;

const recommendations = computed(() => {
  const timeFields = fields.value.filter((field) => timeKindOf(field));
  const updateField = timeFields.find((field) => UPDATE_TIME_NAME.test(field.name));
  const createField = timeFields.find((field) => CREATE_TIME_NAME.test(field.name));
  const dayBefore = dateLiteral("$[yyyy-MM-dd-1]");
  const today = dateLiteral("$[yyyy-MM-dd]");
  const dayRange = (name) => `${name} >= ${dayBefore} AND ${name} < ${today}`;
  const list = [];
  if (updateField) {
    list.push({ label: "按更新时间增量（前一天）", snippet: dayRange(updateField.name) });
  }
  if (createField) {
    list.push({ label: "按创建时间增量（前一天）", snippet: dayRange(createField.name) });
  }
  if (updateField && createField) {
    list.push({
      label: "新增或更新（前一天）",
      snippet: `((${dayRange(updateField.name)}) OR (${dayRange(createField.name)}))`,
    });
  }
  return list;
});
</script>

<style scoped lang="scss">
.filter-condition-editor {
  width: 100%;
}

// 与业务限定计算逻辑一致: 左编辑器 + 右字段表双栏, 覆盖全局 .editor-section 的单栏纵向布局
.editor-section {
  flex-direction: row;
  height: 400px;
  gap: 10px;
  background: transparent;
  border: none;
}

.editor-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  background-color: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: var(--qt-radius-small);
  overflow: hidden;
}

// 其余样式走全局 qdata.scss 的 .editor-toolbar
.editor-toolbar {
  gap: var(--qt-space-4);

  // el-icon 与全局 .btn-icon(16px) 保持同尺寸、同间距
  .toolbar-icon {
    font-size: 16px;
    margin-right: var(--qt-space-1);
  }
}

.editor-right {
  display: flex;
  flex-direction: column;
  width: 500px;
  background-color: var(--el-bg-color);
  overflow: hidden;
}

.field-search {
  padding: 0 0 var(--qt-space-3) 0;
}

.field-table {
  flex: 1;
  overflow: hidden;

  .btn-icon {
    width: 14px;
    height: 14px;
    margin-right: var(--qt-space-1);
  }

  .toolbar-icon {
    margin-right: var(--qt-space-1);
  }
}

.editor-extra {
  margin-top: 15px;
}

.menu-group-title {
  font-size: 12px;
  color: var(--el-text-color-secondary) !important;
  cursor: default;
}
</style>
