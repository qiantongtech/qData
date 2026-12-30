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
    <!-- 只读详情: 用 QtTable 渲染, 由 QtWrap 提供显隐列按钮, 不展示计数与搜索框 -->
    <qt-wrap
      v-if="readonly"
      :columns="qtColumns"
      :tableRef="qtTableRef"
      :config="{
        fullContent: false,
        actions: { table: { search: false, refresh: true } },
      }"
    >
      <template #actions-data>
        <QtGuideTipPanel
          type="plain"
          :title="
            showSplitField
              ? '展示同步表的字段数与分片字段，取自任务修改快照。'
              : '展示任务保存的同步表和过滤条件。'
          "
        />
      </template>
      <qt-table v-bind="qtStore" ref="qtTableRef" :params="qtStore.params">
        <template #fieldCount="{ row }">
          {{ row.fields?.length || row.columnCount || "-" }}
        </template>
        <template #splitField="{ row }">
          <qt-dict-tag
            :value="splitFieldOf(row).text"
            :type="splitFieldOf(row).type"
          />
        </template>
        <template #primaryKeys="{ row }">
          {{ primaryKeyText(row) }}
        </template>
        <template #filter="{ row }">
          {{ tableFilters[row.tableName] || "-" }}
        </template>
        <template #action="{ row }">
          <el-button
            link
            type="primary"
            icon="View"
            @click="emit('detail', row)"
          >
            详情
          </el-button>
        </template>
      </qt-table>
    </qt-wrap>

    <template v-else>
      <qt-wrap
        v-loading="loading"
        :columns="editColumns"
        :tableRef="editTableRef"
        :config="{
          fullContent: false,
          actions: { table: { search: false, refresh: false, columns: false } },
        }"
      >
        <template #actions-data>
          <el-button
            v-if="syncScope === 'selected'"
            type="primary"
            plain
            @click="emit('pick')"
          >
            <i class="iconfont-mini icon-xinzeng mr5"></i>
            选择表
          </el-button>
          <slot name="table-actions" />
          <!-- 批量勾选: 跨分页保留, 「全选」作用于当前搜索结果 -->
          <el-checkbox
            class="batch-check-all"
            :model-value="checkState.all"
            :indeterminate="checkState.some"
            :disabled="!checkableTables.length"
            @change="toggleAllFiltered"
          >
            {{ tableSearch.trim() ? "全选搜索结果" : "全选" }}
          </el-checkbox>
          <el-button
            type="primary"
            plain
            icon="Filter"
            :disabled="!checkedCount"
            @click="handleBatchCommand('setFilter')"
          >
            批量设置过滤
          </el-button>
          <el-button
            type="danger"
            plain
            icon="Delete"
            :disabled="!checkedCount"
            @click="handleBatchCommand('clearFilter')"
          >
            清空过滤
          </el-button>
          <el-button
            v-if="showSplitField"
            type="primary"
            plain
            icon="RefreshLeft"
            :disabled="!checkedCount"
            @click="handleBatchCommand('resetSplit')"
          >
            恢复自动分片
          </el-button>
          <el-button
            v-if="checkedCount"
            link
            type="primary"
            @click="handleBatchCommand('uncheck')"
          >
            取消勾选（{{ checkedCount }}）
          </el-button>
          <span class="qt-hint">{{ tableCountText }}</span>
          <div class="flex items-center gap-2 top-right-btn">
            <el-input
              v-model="tableSearch"
              placeholder="表名称或说明，表名支持 * ? 通配"
              clearable
              prefix-icon="Search"
              class="qt-search"
            />
          </div>
        </template>
        <qt-table v-bind="editStore" ref="editTableRef">
          <template #check="{ row }">
            <el-checkbox
              :model-value="checked.has(row.tableName)"
              :disabled="isExcluded(row)"
              @change="(value) => toggleChecked(row.tableName, value)"
            />
          </template>
          <template #fieldCount="{ row }">
            {{ row.fields?.length || row.columnCount || "-" }}
          </template>
          <template #splitField="{ row }">
            <span v-if="isExcluded(row)">-</span>
            <qt-dict-tag
              v-else
              :value="splitFieldOf(row).text"
              :type="splitFieldOf(row).type"
              @click="emit('configure', row)"
            />
          </template>
          <template #primaryKeys="{ row }">
            {{ primaryKeyText(row) }}
          </template>
          <template #filter="{ row }">
            <!-- 只读文本 + 点击编辑: 已配置/未配置一眼可辨, 编辑走弹窗 -->
            <span v-if="isExcluded(row)">-</span>
            <div v-else class="filter-cell" @click="openFilterEditor([row.tableName])">
              <span
                v-if="tableFilters[row.tableName]"
                class="filter-text"
                :title="tableFilters[row.tableName]"
              >
                {{ tableFilters[row.tableName] }}
              </span>
              <span v-else class="filter-empty">未配置</span>
              <el-icon class="filter-edit"><Edit /></el-icon>
            </div>
          </template>
          <template #action="{ row }">
            <el-button
              link
              type="primary"
              icon="View"
              @click="emit('detail', row)"
            >
              详情
            </el-button>
            <el-button
              v-if="showSplitField || showTableSettings"
              :disabled="isExcluded(row)"
              link
              type="primary"
              icon="Setting"
              @click="emit('configure', row)"
            >
              修改
            </el-button>
            <el-button
              v-if="syncScope === 'selected'"
              link
              type="danger"
              icon="Delete"
              @click="emit('remove', row.tableName)"
            >
              删除
            </el-button>
          </template>
          <template #empty>
            <div class="emptyBg">
              <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
              <p>暂无数据</p>
            </div>
          </template>
        </qt-table>
      </qt-wrap>

      <!-- 过滤条件编辑: 单表与批量共用 -->
      <!-- 不挂到 body: 项目弹窗样式挂在 .app-container 下, 挂出去会丢失统一样式 -->
      <el-dialog
        v-model="filterEditor.visible"
        :title="filterEditorTitle"
        class="medium-dialog"
        draggable
        destroy-on-close
      >
        <template #header>
          <span role="heading" aria-level="2" class="el-dialog__title">
            {{ filterEditorTitle }}
          </span>
        </template>
        <el-form label-width="110px" @submit.prevent>
          <filter-condition-editor
            ref="conditionEditorRef"
            v-model="filterEditor.value"
            :table-names="filterEditor.names"
            :column-loader="columnLoader"
            :connector-id="connectorId"
            :realtime="mysqlSync"
            @open-presets="paramPresetsVisible = true"
          >
            <el-form-item v-if="filterEditor.names.length > 1" label="应用范围">
              <el-radio-group v-model="filterEditor.mode">
                <el-radio value="overwrite">覆盖全部已勾选的表</el-radio>
                <el-radio value="fillEmpty">
                  仅设置未配置的表（{{ filterEditorEmptyCount }} 张）
                </el-radio>
              </el-radio-group>
            </el-form-item>
          </filter-condition-editor>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="filterEditor.visible = false">取消</el-button>
            <el-button type="primary" @click="confirmFilterEditor">确定</el-button>
          </div>
        </template>
      </el-dialog>

      <el-dialog
        v-model="paramPresetsVisible"
        title="参数设置"
        class="medium-dialog"
        draggable
        destroy-on-close
      >
        <template #header>
          <span role="heading" aria-level="2" class="el-dialog__title">参数设置</span>
        </template>
        <param-presets insertable @insert="handlePresetInsert" />
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="paramPresetsVisible = false">取消</el-button>
          </div>
        </template>
      </el-dialog>
    </template>
  </div>
</template>

<script setup name="OfflineTableList">
/**
 * @file offlineTableList.vue
 * @description 离线同步表清单：按同步范围过滤展示来源表，支持关键字搜索、
 *              分片字段标签、行内过滤条件与详情/修改/移除行操作；
 *              过滤条件弹窗内置字段/参数/快捷条件插入（filterConditionEditor）。
 * @props tables 来源表全量列表；loading 加载态；syncScope 同步范围；
 *              selectedTables 已勾选表名；tableOverrides 按表分片字段；tableFilters 按表过滤条件；
 *              showDetailAction 只读态是否追加「操作-详情」列
 * @emits pick 打开选表弹窗；remove(tableName)删除已选表；detail(row) 打开表详情；
 *             configure(row) 打开表修改；filter-change(tableName, value) 单表过滤条件变更；
 *             batch-filter-change(patch) 批量过滤条件变更 { 表名: 条件, 空串表示清除 }；
 *             batch-split-reset(tableNames) 批量恢复自动识别分片
 */
import { computed, reactive, ref, watch } from "vue";
import { useI18n } from "vue-i18n";
import { ElMessage, ElMessageBox } from "element-plus";

import ParamPresets from "@/views/dpp/task/offlineIntegration/connectors/shared/paramPresets.vue";
import FilterConditionEditor from "../../components/sqlCondition/FilterConditionEditor.vue";

const { t } = useI18n();
const props = defineProps({
  // 来源表全量列表
  tables: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  // 同步范围：all 全部表 / selected 指定表
  syncScope: { type: String, default: "all" },
  selectedTables: { type: Array, default: () => [] },
  // 按表手动指定的分片字段映射 { tableName: fieldName }
  tableOverrides: { type: Object, default: () => ({}) },
  tableFilters: { type: Object, default: () => ({}) },
  // 只读模式：详情页复用, 隐藏选择表/参数设置并把过滤条件渲染为文本
  readonly: { type: Boolean, default: false },
  // 只读模式是否追加「操作」列（仅「详情」按钮）；默认关闭, 避免误伤其他只读复用页
  showDetailAction: { type: Boolean, default: false },
  mysqlSync: { type: Boolean, default: false },
  showSplitField: { type: Boolean, default: true },
  showTableSettings: { type: Boolean, default: false },
  fitContent: { type: Boolean, default: false },
  // 过滤条件编辑器读取表字段: (tableName) => Promise<fields>; 未传时字段面板为空, 仍可手动输入
  columnLoader: { type: Function, default: null },
  // 来源连接器, 决定快捷条件里日期字面量的写法
  connectorId: { type: String, default: "" },
});

const emit = defineEmits([
  "pick",
  "remove",
  "detail",
  "configure",
  "filterChange",
  "batchFilterChange",
  "batchSplitReset",
]);

const tableSearch = ref("");
const paramPresetsVisible = ref(false);

// 编辑态表格: QtTable 前端分页 + 编号列排序
const PAGE_SIZES = [10, 20, 50, 100];
const editTableRef = ref(null);
// 编号列排序方向（sortable="custom" 由 QtTable 触发后回填）
const sortOrder = ref(null);
const editEvents = {
  onSortChange: (params) => {
    sortOrder.value = params.isAsc || null;
  },
};

// 只读详情用的 QtTable: 数据来自 filteredTables(本地快照), 前端分页, 显隐列由 QtWrap 提供
// 必须用 reactive 包装列数组: QtWrap 显隐列是直接改写列对象的 hide 属性,
// computed 返回的普通对象不具备响应式, 勾选后 QtTable 不会重新渲染
const qtTableRef = ref(null);
const qtColumns = computed(() =>
  reactive([
    {
      label: "编号",
      prop: "rowIndex",
      width: 80,
      align: "left",
      sortable: true,
    },
    {
      label: "表名称",
      prop: "tableName",
      minWidth: 150,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "表描述",
      prop: "tableComment",
      minWidth: 130,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    { label: "字段数", slot: "fieldCount", width: 80, align: "left" },
    ...(props.showSplitField
      ? [
          {
            label: "分片字段",
            slot: "splitField",
            minWidth: 120,
            align: "left",
          },
        ]
      : []),
    ...(props.mysqlSync ? [{ label: t("dpp.mysqlSync.primary"), slot: "primaryKeys", minWidth: 160 }] : []),
    {
      label: "过滤条件",
      slot: "filter",
      minWidth: 160,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    // 仅 showDetailAction 时追加「操作」列, 由父组件监听 detail 打开表详情弹窗
    ...(props.showDetailAction
      ? [{ label: "操作", slot: "action", width: 90, align: "center" }]
      : []),
  ])
);
const qtStore = reactive({
  config: {
    initResquest: true,
    autoPagination: true,
    table: { rowKey: "tableName" },
  },
  params: {},
  func: () => Promise.resolve({ data: filteredTables.value }),
  columns: qtColumns,
});

// 详情/编辑数据变化后刷新两个 QtTable
watch(
  () => [
    props.tables,
    props.selectedTables,
    props.tableOverrides,
    props.tableFilters,
  ],
  () => {
    qtTableRef.value?.getList();
    editTableRef.value?.getList();
  }
);

// ── 批量勾选: 以表名集合保存, 跨分页/搜索保留 ──
const checked = ref(new Set());
const checkedCount = computed(() => checked.value.size);

/**
 * 勾选/取消单表
 * @param {string} tableName 表名
 * @param {boolean} value 是否勾选
 */
function toggleChecked(tableName, value) {
  const next = new Set(checked.value);
  if (value) next.add(tableName);
  else next.delete(tableName);
  checked.value = next;
}

// 无主键表仍保留详情和移除入口，不参与分片或过滤配置。
const isExcluded = (row) => props.mysqlSync && row.primaryKeys?.length === 0;
const checkableTables = computed(() => filteredTables.value.filter((row) => !isExcluded(row)));

// 「全选」复选框状态: 针对当前搜索结果
const checkState = computed(() => {
  const list = checkableTables.value;
  if (!list.length || !checked.value.size) return { all: false, some: false };
  let hit = 0;
  for (const { tableName } of list) if (checked.value.has(tableName)) hit++;
  return { all: hit === list.length, some: hit > 0 && hit < list.length };
});

/**
 * 全选/取消当前搜索结果, 不影响搜索结果外已勾选的表
 * @param {boolean} value 是否勾选
 */
function toggleAllFiltered(value) {
  const next = new Set(checked.value);
  for (const { tableName } of checkableTables.value) {
    if (value) next.add(tableName);
    else next.delete(tableName);
  }
  checked.value = next;
}

// 参与同步的表名集合: 用于剔除失效勾选
const activeNames = computed(() => {
  const names = props.tables.filter((row) => !isExcluded(row)).map((row) => row.tableName);
  if (props.syncScope !== "selected") return new Set(names);
  const selected = new Set(props.selectedTables);
  return new Set(names.filter((name) => selected.has(name)));
});

// 表清单或同步范围变化后, 只保留仍参与同步的勾选
watch(activeNames, (names) => {
  if (!checked.value.size) return;
  const next = new Set([...checked.value].filter((name) => names.has(name)));
  if (next.size !== checked.value.size) checked.value = next;
});

// ── 过滤条件编辑弹窗: 单表与批量共用 ──
const filterEditor = reactive({ visible: false, names: [], value: "", mode: "overwrite" });

const conditionEditorRef = ref(null);

/**
 * 「参数设置」里点插入: 写入编辑器光标处并关闭参数弹窗
 * @param {string} expression 引用表达式
 */
function handlePresetInsert(expression) {
  conditionEditorRef.value?.insertText(expression);
  paramPresetsVisible.value = false;
}

const filterEditorTitle = computed(() =>
  filterEditor.names.length > 1
    ? `批量设置过滤条件（${filterEditor.names.length} 张表）`
    : `设置过滤条件 · ${filterEditor.names[0] || ""}`
);

const filterEditorEmptyCount = computed(
  () => filterEditor.names.filter((name) => !props.tableFilters[name]).length
);

/**
 * 打开过滤条件弹窗: 单表回显已有条件, 批量从空白开始
 * @param {string[]} names 表名
 */
function openFilterEditor(names) {
  filterEditor.names = names;
  filterEditor.value = names.length === 1 ? props.tableFilters[names[0]] || "" : "";
  filterEditor.mode = "overwrite";
  filterEditor.visible = true;
}

/**
 * 确认过滤条件: 单表沿用 filter-change（留空即清除）; 批量合并为一次 batch-filter-change
 */
function confirmFilterEditor() {
  const { names, value, mode } = filterEditor;
  if (names.length === 1) {
    // 未改动不回写, 与原行内输入框「无变更不触发 change」保持一致
    if ((value ?? "") !== (props.tableFilters[names[0]] ?? "")) {
      emit("filterChange", names[0], value ?? "");
    }
    filterEditor.visible = false;
    return;
  }
  if (!value.trim()) {
    ElMessage.warning("请输入过滤条件，清除请使用「清空过滤条件」");
    return;
  }
  const targets = mode === "fillEmpty" ? names.filter((name) => !props.tableFilters[name]) : names;
  if (!targets.length) {
    ElMessage.warning("已勾选的表都已配置过滤条件");
    return;
  }
  emit("batchFilterChange", Object.fromEntries(targets.map((name) => [name, value])));
  filterEditor.visible = false;
  ElMessage.success(`已为 ${targets.length} 张表设置过滤条件`);
}

/**
 * 批量操作入口
 * @param {string} command setFilter / clearFilter / resetSplit / uncheck
 */
async function handleBatchCommand(command) {
  const names = [...checked.value];
  if (command === "uncheck") {
    checked.value = new Set();
    return;
  }
  if (command === "setFilter") {
    openFilterEditor(names);
    return;
  }
  const isFilter = command === "clearFilter";
  const source = isFilter ? props.tableFilters : props.tableOverrides;
  const targets = names.filter((name) => source[name]);
  const label = isFilter ? "过滤条件" : "手动分片字段";
  if (!targets.length) {
    ElMessage.info(`已勾选的表没有配置${label}`);
    return;
  }
  try {
    await ElMessageBox.confirm(
      isFilter
        ? `将清空 ${targets.length} 张表的过滤条件，确定继续？`
        : `将 ${targets.length} 张表的分片字段恢复为自动识别，确定继续？`,
      "提示",
      { type: "warning" }
    );
  } catch {
    return;
  }
  if (isFilter) {
    emit("batchFilterChange", Object.fromEntries(targets.map((name) => [name, ""])));
  } else {
    emit("batchSplitReset", targets);
  }
  ElMessage.success(`已处理 ${targets.length} 张表`);
}

/**
 * 关键字转匹配函数: 含 * ? 时按通配符整体匹配表名, 否则对表名+说明做包含匹配
 * @param {string} keyword 搜索关键字
 * @returns {Function|null} (row) => boolean; 无关键字返回 null
 */
function buildMatcher(keyword) {
  const text = keyword.trim().toLowerCase();
  if (!text) return null;
  if (/[*?]/.test(text)) {
    const source = text
      .replace(/[.+^${}()|[\]\\]/g, "\\$&")
      .replace(/\*/g, ".*")
      .replace(/\?/g, ".");
    const pattern = new RegExp(`^${source}$`);
    return (t) => pattern.test(String(t.tableName || "").toLowerCase());
  }
  return (t) => `${t.tableName} ${t.tableComment || ""}`.toLowerCase().includes(text);
}

// 指定表同步：只展示已勾选的表（默认为空，经「选择表」弹窗添加）；
// 全部表：默认渲染数据源当前的所有表
const filteredTables = computed(() => {
  const matcher = buildMatcher(tableSearch.value);
  const all = props.tables || [];
  // 用 Set 判断已选, 避免表数 × 已选数的线性查找(上万张表时会卡死页面)
  let active = all;
  if (props.syncScope === "selected") {
    const selected = new Set(props.selectedTables);
    active = all.filter((t) => selected.has(t.tableName));
  }
  const list = matcher ? active.filter(matcher) : active;
  // rowIndex 记录当前筛选结果中的顺序，供「编号」列排序使用
  return list.map((t, i) => ({ ...t, rowIndex: i + 1 }));
});

// 编号列排序：custom 模式下先排序再分页，保证跨页排序正确
const sortedTables = computed(() => {
  if (sortOrder.value === "descending")
    return [...filteredTables.value].reverse();
  return filteredTables.value;
});

// 编辑态列定义: 分片字段列按 showSplitField 显隐, 操作列宽随同步范围变化
const editColumns = computed(() =>
  reactive([
    { label: "", slot: "check", width: 48, minWidth: 48, align: "center" },
    {
      label: "编号",
      prop: "rowIndex",
      width: 60,
      minWidth: 60,
      align: "center",
      sortable: "custom",
    },
    { label: "表名称", prop: "tableName", className: "db-sync-table-column", minWidth: 150, align: "left" },
    { label: "表说明", prop: "tableComment", minWidth: 130, align: "left" },
    {
      label: "字段数",
      slot: "fieldCount",
      width: 80,
      minWidth: 80,
      align: "center",
    },
    ...(props.showSplitField
      ? [
          {
            label: "分片字段",
            slot: "splitField",
            minWidth: 180,
            align: "left",
          },
        ]
      : []),
    ...(props.mysqlSync ? [{ label: t("dpp.mysqlSync.primary"), slot: "primaryKeys", minWidth: 160, align: "left" }] : []),
    { label: "过滤条件", slot: "filter", minWidth: 160, align: "left" },
    {
      label: "操作",
      slot: "action",
      fixed: props.mysqlSync ? "right" : undefined,
      width: props.syncScope === "selected" ? 220 : 150,
      minWidth: props.syncScope === "selected" ? 220 : 150,
      align: "center",
    },
  ])
);

// 编辑态 QtTable: 前端分页, 排序与筛选都在本地完成
const editStore = reactive({
  config: {
    autoPagination: true,
    table: {
      rowKey: "tableName",
      // 非 fitContent 不再固定 280 高度: 一页行数完整展开, 避免「页内滚动 + 分页」双重翻找
      maxHeight: props.fitContent ? 280 : undefined,
    },
    pagination: {
      pageSizes: PAGE_SIZES,
      notAutoScroll: true,
    },
  },
  func: () => Promise.resolve({ data: sortedTables.value }),
  events: editEvents,
  columns: editColumns,
});

// 切换范围或搜索后回到第一页并重新取数
watch([tableSearch, () => props.syncScope], () => {
  editTableRef.value?.resetQuery();
});

function primaryKeyText(row) {
  if (!Array.isArray(row.primaryKeys)) return "-";
  return row.primaryKeys.join(", ") || t("dpp.mysqlSync.excluded");
}

const tableCountText = computed(() => {
  const total = (props.tables || []).length;
  // 计数文案对齐原型: 共X张表　已选Y / Z 张表(Z 为当前可见表数)
  // 全部表模式同步全部可见表, selectedTables 可能残留切换前「指定表」的勾选, 不能参与计数
  const selected = props.syncScope === "all" ? total : props.selectedTables.length;
  if (props.mysqlSync) {
    const names = new Set(props.selectedTables);
    const rows = props.syncScope === "all" ? props.tables : props.tables.filter(row => names.has(row.tableName));
    const excluded = rows.filter(isExcluded).length;
    return t("dpp.mysqlSync.count", { total, selected, excluded });
  }
  const base = `共 ${total} 张表　已选 ${selected} / ${filteredTables.value.length} 张表`;
  // 配置概况: 仅统计参与同步的表, 纯展示
  const { filtered, overridden } = configSummary.value;
  const extras = [
    filtered ? `已配置过滤 ${filtered} 张` : "",
    overridden ? `手动分片 ${overridden} 张` : "",
  ].filter(Boolean);
  return extras.length ? `${base}　${extras.join("　")}` : base;
});

// 参与同步的表中, 配置了过滤条件 / 手动指定分片字段的数量
const configSummary = computed(() => {
  const all = props.tables || [];
  const selected = props.syncScope === "selected" ? new Set(props.selectedTables) : null;
  const filters = props.tableFilters || {};
  const overrides = props.tableOverrides || {};
  let filtered = 0;
  let overridden = 0;
  for (const { tableName } of all) {
    if (selected && !selected.has(tableName)) continue;
    if (String(filters[tableName] ?? "").trim()) filtered++;
    if (overrides[tableName]) overridden++;
  }
  return { filtered, overridden };
});

/**
 * 分片字段列展示值：手动指定显示「手动 · 字段」；已查到主键显示「主键 · 列名」供参考；
 * 其余（主键未查到/查询中/无主键）仍显示「自动识别」占位。
 * 仅为展示, 实际分片字段仍由运行时自动识别决定, 不改变任何提交内容。
 * @param {Object} row 表行
 * @returns {{text: string, type: string}} 标签文本与标签类型
 */
function splitFieldOf(row) {
  // 颜色区分来源: 手动指定(蓝) / 识别到主键(绿) / 待运行时识别(紫)
  const override = props.tableOverrides[row.tableName];
  if (override) return { text: `手动 · ${override}`, type: "primary" };
  const keys = Array.isArray(row.primaryKeys) ? row.primaryKeys.filter(Boolean) : [];
  // DictTag 以逗号拆分多标签, 联合主键改用「+」连接
  if (keys.length > 1) return { text: `联合主键 · ${keys.join("+")}`, type: "success" };
  if (keys.length) return { text: `主键 · ${keys[0]}`, type: "success" };
  return { text: "自动识别", type: "info" };
}
</script>

<style scoped lang="scss">
.batch-check-all {
  margin: 0 var(--qt-space-1) 0 var(--qt-space-2);
}

.filter-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  min-height: 24px;
  cursor: pointer;

  // 文本不撑满单元格, 编辑图标紧跟文字; 超长时文本收缩省略, 图标保持可见
  .filter-text {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    color: var(--el-text-color-primary);
  }

  .filter-empty {
    color: var(--el-text-color-placeholder);
  }

  .filter-edit {
    flex-shrink: 0;
    color: var(--el-color-primary);
    opacity: 0;
    transition: opacity 0.15s;
  }

  &:hover .filter-edit {
    opacity: 1;
  }
}
</style>
