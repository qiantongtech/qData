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
  <div class="app-container data-query" ref="containerRef">
    <GuideTip tip-id="da/executeSqlQuery" />

    <el-container class="query-container" :style="{ height: `${workspaceHeight}px` }">
      <!-- 树：数据源 -> 表 -> 字段 -->
      <DeptTreeLazy
        :deptOptions="TablesByDataSource"
        :leftWidth="leftWidth"
        :placeholder="'请输入数据源名称'"
        :wrapHeight="`${workspaceHeight}px`"
        :loading="treeLoading"
        @node-click="handleTreeNodeClick"
        @nodeload-click="loadTreeData"
        :builtin-context-menu="false"
        @node-contextmenu="openNodeMenu"
      />

      <el-main class="query-workspace">
        <div class="query-top-card">
          <!-- 查询页签 -->
          <div class="query-tabs-row">
            <div class="query-tabs-list">
              <div
                v-for="tab in tabs"
                :key="tab.id"
                class="query-tab"
                :class="{ active: tab.id === activeTabId }"
                :title="tab.title"
                @click="switchTab(tab.id)"
                @contextmenu.prevent.stop="openTabMenu($event, tab)"
              >
                <img :src="queryTabIcon" alt="" />
                <span class="query-tab-name">{{ tab.title }}</span>
                <el-icon v-if="tab.running" class="is-loading query-tab-running"><Loading /></el-icon>
                <button class="query-tab-close" type="button" title="关闭" @click.stop="closeTab(tab.id)">×</button>
              </div>
            </div>
            <button class="query-tab-add" type="button" title="新建查询" @click="createTab()">+</button>
          </div>

          <!-- 操作栏 -->
          <div class="query-action-row">
            <div class="action-datasource">
              <span class="action-label">数据源</span>
              <DatasourceList
                v-model="activeTab.datasourceId"
                :data="TablesByDataSource"
                flag="daDataQuery"
                placeholder="请选择数据源"
                style="width: 240px"
              />
            </div>
            <span class="action-divider"></span>
            <!-- 分体按钮：点「运行」直接执行，点右侧箭头展开运行方式（点击触发，菜单不会因鼠标移动而消失） -->
            <el-dropdown
              trigger="click"
              placement="bottom-start"
              popper-class="dq-run-menu"
              :popper-options="runMenuPopperOptions"
              :disabled="activeTab.running"
              @command="runQuery"
            >
              <span class="query-run-group" :class="{ disabled: activeTab.running }">
                <button
                  class="query-action-button is-primary"
                  :class="{ disabled: activeTab.running }"
                  type="button"
                  title="有选中内容时运行选中内容，否则运行光标所在语句"
                  @click.stop="!activeTab.running && runQuery('auto')"
                >
                  <el-icon class="query-action-icon"><VideoPlay /></el-icon>
                  <span>运行</span>
                </button>
                <button class="query-run-caret" type="button" title="更多运行方式">
                  <el-icon><ArrowDown /></el-icon>
                </button>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="current">
                    运行当前语句<span class="dropdown-shortcut">Ctrl+Enter</span>
                  </el-dropdown-item>
                  <el-dropdown-item command="selected">
                    运行选中语句<span class="dropdown-shortcut">Ctrl+Shift+Enter</span>
                  </el-dropdown-item>
                  <el-dropdown-item command="all">
                    运行全部<span class="dropdown-shortcut">Ctrl+Alt+Enter</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <button
              v-for="item in actionList"
              :key="item.key"
              class="query-action-button"
              type="button"
              :title="item.tip"
              @click="item.handler"
            >
              <el-icon v-if="item.iconComponent" class="query-action-icon"><component :is="item.iconComponent" /></el-icon>
              <!-- svg 图标以遮罩方式着色，跟随文字颜色（悬停时一起变为主题色） -->
              <i v-else class="query-action-svg" :style="{ '--icon-url': `url(&quot;${item.icon}&quot;)` }"></i>
              <span>{{ item.label }}</span>
            </button>
          </div>
        </div>

        <div class="query-body" ref="bodyRef">
          <div class="query-editor" :style="{ height: `calc(100% - ${panelHeight}px)` }">
            <Editor
              ref="editorRef"
              model-value=""
              autoWrap="off"
              :enableQuery="false"
              :config="editorConfig"
              @ready="handleEditorReady"
            />
          </div>
          <div class="query-resize-bar" @mousedown.prevent="startPanelResize"></div>
          <div class="query-result" :style="{ height: `${panelHeight}px` }">
            <QueryResultPanel
              v-model:activeKey="activeTab.activeResultKey"
              :results="activeTab.results"
              :logs="runLogs"
              :collapsed="panelCollapsed"
              @page-change="(item) => executeResult(item, { log: false })"
              @refresh="(item) => executeResult(item, { log: true })"
              @close-result="closeResult"
              @clear-logs="runLogs = []"
              @toggle-collapse="togglePanel"
            />
          </div>
        </div>

        <!-- 状态栏 -->
        <div class="query-status-bar">
          <div class="status-left">
            <span class="status-state" :class="statusInfo.cls">
              <i class="status-dot"></i>{{ statusInfo.text }}
            </span>
            <span v-if="activeResult?.status === 'success'">耗时：{{ formatElapsed(activeResult.elapsed) }}</span>
            <span v-if="activeResult?.status === 'success'">返回行数：{{ activeResult.total }}</span>
            <span v-if="activeResult?.executedAt">执行时间：{{ activeResult.executedAt }}</span>
          </div>
          <div class="status-right">
            <span>
              当前数据源：
              <img v-if="activeDatasource" :src="getDatasourceIcon(activeDatasource.datasourceType)" alt="" />
              {{ activeDatasource ? activeDatasource.name : "未选择" }}
            </span>
            <span>行 {{ cursor.line }}，列 {{ cursor.column }}</span>
            <span>语句 {{ statementCount }} 条</span>
          </div>
        </div>
      </el-main>
    </el-container>

    <!-- 库表树右键菜单 -->
    <TreeNodeMenu
      :visible="nodeMenu.visible"
      :x="nodeMenu.x"
      :y="nodeMenu.y"
      :title="nodeMenu.title"
      :title-icon="nodeMenu.titleIcon"
      :groups="nodeMenuGroups"
      @command="handleNodeMenu"
      @close="nodeMenu.visible = false"
    />
    <TableStructureDialog
      v-model:visible="structure.visible"
      :table-name="structure.tableName"
      :columns="structure.columns"
      :loading="structure.loading"
      @command="handleStructureCommand"
    />

    <!-- 页签右键菜单 -->
    <div
      v-if="tabMenu.visible"
      class="query-tab-context-menu"
      :style="{ left: `${tabMenu.x}px`, top: `${tabMenu.y}px` }"
      @click.stop
    >
      <button class="query-tab-context-item" type="button" @click="handleTabMenu('run')">
        <img :src="runOnceIcon" alt="" /><span>运行全部</span>
      </button>
      <button class="query-tab-context-item has-separator" type="button" @click="handleTabMenu('close')">
        <img :src="closeTabIcon" alt="" /><span>关闭</span>
      </button>
      <button class="query-tab-context-item" type="button" @click="handleTabMenu('closeOthers')">
        <img :src="closeOtherTabsIcon" alt="" /><span>关闭其他</span>
      </button>
    </div>
  </div>
</template>

<script setup name="DataQuery">
import {
  computed,
  markRaw,
  nextTick,
  onBeforeUnmount,
  onMounted,
  reactive,
  ref,
  watch,
} from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  ArrowDown,
  CopyDocument,
  DataAnalysis,
  Delete,
  Document,
  Download,
  EditPen,
  Histogram,
  Loading,
  Plus,
  Refresh,
  VideoPlay,
} from "@element-plus/icons-vue";
import useClipboard from "vue-clipboard3";
import Editor from "@/components/QtSqlEditor/editor/index1.vue";
import DeptTreeLazy from "@/components/QtLazyTree/index.vue";
import DatasourceList from "@/components/QtDatasource/List.vue";
import QueryResultPanel from "./components/QueryResultPanel.vue";
import TreeNodeMenu from "./components/TreeNodeMenu.vue";
import TableStructureDialog from "./components/TableStructureDialog.vue";
import {
  buildCountSql,
  buildDdlSql,
  buildDeleteSql,
  buildInsertSql,
  buildPreviewSql,
  buildSelectSql,
  buildUpdateSql,
  qualifyTableName,
} from "./utils/sqlGenerator";
import { getColumnByAssetId } from "@/api/dpp/task/index.js";
import { tableList } from "@/api/dp/model/model";
import { executeSqlQuery } from "@/api/da/dataSource/dataSource";
import { getDatasourceData, getAvailableDatasource } from "@/components/QtDatasource/utils.js";
import useUserStore from "@/store/system/user";
import { getDatasourceIcon } from "@/utils/datasource";
import { encrypt } from "@/utils/aesEncrypt";
import { parseTime } from "@/utils/anivia";
import {
  getStatementAtOffset,
  normalizeStatement,
  splitSqlStatements,
  summarizeSql,
} from "./utils/sqlStatement";
import queryTabIcon from "@/assets/modules/dpp/icons/developTask/toolbar-query.svg";
import formatIcon from "@/assets/modules/dpp/icons/developTask/format.svg";
import runOnceIcon from "@/assets/modules/dpp/icons/developTask/run-once.svg";
import closeTabIcon from "@/assets/modules/dpp/icons/developTask/close-tab.svg";
import closeOtherTabsIcon from "@/assets/modules/dpp/icons/developTask/close-other-tabs.svg";
import tableIcon from "@/assets/common/images/img-sr.png";
import columnIcon from "@/assets/common/images/img-zt.png";
import select100Icon from "@/assets/modules/dpp/icons/developTask/query-select-100.svg";
import genSelectIcon from "@/assets/modules/dpp/icons/developTask/query-generate-select.svg";
import genInsertIcon from "@/assets/modules/dpp/icons/developTask/query-generate-insert.svg";
import genUpdateIcon from "@/assets/modules/dpp/icons/developTask/query-generate-update.svg";
import genDeleteIcon from "@/assets/modules/dpp/icons/developTask/query-generate-delete.svg";
import tableStructureIcon from "@/assets/modules/dpp/icons/developTask/query-table-structure.svg";
import copyTableIcon from "@/assets/modules/dpp/icons/developTask/query-copy-table.svg";

// 本页面所有状态仅保存在内存中，刷新或离开页面即清空
const PANEL_HEADER_HEIGHT = 33;
const DEFAULT_PANEL_HEIGHT = 320;
const MIN_EDITOR_HEIGHT = 120;

const leftWidth = ref(280);

// 运行下拉菜单紧贴按钮弹出（默认为箭头预留约 12px 空隙）
const runMenuPopperOptions = {
  modifiers: [{ name: "offset", options: { offset: [0, 2] } }],
};

// 编辑器配置：显示语句运行按钮；缩略图收窄为色块（默认按 120 列渲染文字，过宽）
const editorConfig = {
  glyphMargin: true,
  lineNumbersMinChars: 2, // 运行按钮紧挨行号，超过 99 行时自动加宽
  lineDecorationsWidth: 10, // 行号与代码之间留出选中范围竖线的位置
  // 回车只沿用当前行缩进：flinksql 语言的缩进规则几乎匹配所有含空格的行，会导致回车后光标被自动右移
  autoIndent: "keep",
  // 关闭顶部吸附的语句标题，避免滚动时遮挡代码行
  stickyScroll: { enabled: false },
  minimap: {
    enabled: true,
    maxColumn: 40,
    renderCharacters: false,
    showSlider: "mouseover",
  },
};
const userStore = useUserStore();
const treeLoading = ref(false);
const TablesByDataSource = ref([]);

const containerRef = ref(null);
const bodyRef = ref(null);
const editorRef = ref(null);
const workspaceHeight = ref(600);

let monacoApi = null;
let editorIns = null;
let glyphDecorations = null;

/* ------------------------------ 查询页签 ------------------------------ */
let tabSeed = 1;
let resultSeed = 1;
const tabs = ref([]);
const activeTabId = ref("");
const runLogs = ref([]);

const activeTab = computed(() => tabs.value.find((t) => t.id === activeTabId.value) || tabs.value[0]);
const activeResult = computed(() =>
  activeTab.value?.results.find((r) => r.key === activeTab.value.activeResultKey)
);
const activeDatasource = computed(() =>
  TablesByDataSource.value.find((ds) => ds.id === activeTab.value?.datasourceId)
);

function newTab(datasourceId = "", sql = "") {
  const id = `query_${tabSeed}`;
  const tab = reactive({
    id,
    title: `查询${tabSeed}`,
    datasourceId,
    model: null,
    pendingSql: sql,
    viewState: null,
    results: [],
    activeResultKey: "",
    running: false,
  });
  tabSeed++;
  if (monacoApi) attachModel(tab);
  return tab;
}

function attachModel(tab) {
  tab.model = markRaw(monacoApi.editor.createModel(tab.pendingSql || "", "flinksql"));
  tab.pendingSql = "";
}

function createTab(sql = "") {
  const tab = newTab(activeTab.value?.datasourceId || "", sql);
  tabs.value.push(tab);
  switchTab(tab.id);
  return tab;
}

function switchTab(id) {
  if (editorIns && activeTab.value?.model) {
    activeTab.value.viewState = markRaw(editorIns.saveViewState() || {});
  }
  activeTabId.value = id;
  nextTick(() => {
    const tab = activeTab.value;
    if (!editorIns || !tab?.model) return;
    editorIns.setModel(tab.model);
    if (tab.viewState) editorIns.restoreViewState(tab.viewState);
    editorIns.focus();
    refreshEditorMeta();
  });
}

function disposeTab(tab) {
  tab.model?.dispose();
}

async function closeTab(id) {
  const index = tabs.value.findIndex((t) => t.id === id);
  const tab = tabs.value[index];
  if (!tab) return;
  if (tab.model?.getValue().trim()) {
    try {
      await ElMessageBox.confirm(`关闭「${tab.title}」后其中的 SQL 将不会保留，是否继续？`, "提示", {
        type: "warning",
        confirmButtonText: "关闭",
        cancelButtonText: "取消",
      });
    } catch {
      return;
    }
  }
  if (tabs.value.length === 1) {
    // 保留至少一个页签：关闭最后一个时以空白页签替换
    const blank = newTab(tab.datasourceId);
    tabs.value.splice(0, 1, blank);
    switchTab(blank.id);
  } else {
    tabs.value.splice(index, 1);
    if (activeTabId.value === id) {
      switchTab(tabs.value[Math.max(0, index - 1)].id);
    }
  }
  disposeTab(tab);
}

function closeOtherTabs(id) {
  const keep = tabs.value.find((t) => t.id === id);
  tabs.value.filter((t) => t.id !== id).forEach(disposeTab);
  tabs.value = [keep];
  switchTab(id);
}

const tabMenu = reactive({ visible: false, x: 0, y: 0, tabId: "" });
function openTabMenu(event, tab) {
  tabMenu.visible = true;
  tabMenu.x = Math.min(event.clientX, window.innerWidth - 170);
  tabMenu.y = event.clientY;
  tabMenu.tabId = tab.id;
}
function hideTabMenu() {
  tabMenu.visible = false;
}
function handleTabMenu(command) {
  const id = tabMenu.tabId;
  hideTabMenu();
  if (command === "close") closeTab(id);
  else if (command === "closeOthers") closeOtherTabs(id);
  else if (command === "run") {
    if (activeTabId.value !== id) switchTab(id);
    nextTick(() => runQuery("all"));
  }
}

/* ------------------------------ 编辑器 ------------------------------ */
const cursor = reactive({ line: 1, column: 1 });
const statementCount = ref(0);

function handleEditorReady(editor, monaco) {
  editorIns = markRaw(editor);
  monacoApi = markRaw(monaco);
  tabs.value.forEach((tab) => {
    if (!tab.model) attachModel(tab);
  });
  editor.setModel(activeTab.value.model);

  const { KeyMod, KeyCode } = monaco;
  editor.addAction({
    id: "dq-run-current",
    label: "运行当前语句",
    keybindings: [KeyMod.CtrlCmd | KeyCode.Enter],
    contextMenuGroupId: "0_run",
    contextMenuOrder: 1,
    run: () => runQuery("current"),
  });
  editor.addAction({
    id: "dq-run-selected",
    label: "运行选中语句",
    keybindings: [KeyMod.CtrlCmd | KeyMod.Shift | KeyCode.Enter],
    contextMenuGroupId: "0_run",
    contextMenuOrder: 2,
    precondition: "editorHasSelection",
    run: () => runQuery("selected"),
  });
  editor.addAction({
    id: "dq-run-all",
    label: "运行全部",
    keybindings: [KeyMod.CtrlCmd | KeyMod.Alt | KeyCode.Enter],
    contextMenuGroupId: "0_run",
    contextMenuOrder: 3,
    run: () => runQuery("all"),
  });

  glyphDecorations = markRaw(editor.createDecorationsCollection([]));
  editor.onMouseDown((e) => {
    if (e.target.type !== monaco.editor.MouseTargetType.GUTTER_GLYPH_MARGIN) return;
    const line = e.target.position?.lineNumber;
    const model = editor.getModel();
    if (!line || !model) return;
    // 选中内容首行的按钮：运行选中内容
    if (selectionRunLine && line === selectionRunLine) {
      runQuery("selected");
      return;
    }
    const stmt = splitSqlStatements(model.getValue()).find(
      (item) => model.getPositionAt(item.start).lineNumber === line
    );
    if (stmt) executeStatements([stmt.sql]);
  });
  const refreshCurrentGlyph = debounce(refreshEditorMeta, 80);
  editor.onDidChangeCursorSelection((e) => {
    cursor.line = e.selection.positionLineNumber;
    cursor.column = e.selection.positionColumn;
    refreshCurrentGlyph();
  });
  editor.onDidChangeModelContent(debounce(refreshEditorMeta, 200));
  editor.onDidChangeModel(() => refreshEditorMeta());
  refreshEditorMeta();
  editor.focus();
}

/**
 * 刷新编辑器左侧标识并统计语句数：
 * - 每条语句首行显示运行按钮，光标所在语句的按钮常亮，其余淡显
 * - 有选中时，选中行左侧显示蓝色竖线，首行按钮改为运行选中内容
 */
let selectionRunLine = 0;
function refreshEditorMeta() {
  const model = editorIns?.getModel();
  if (!model || !glyphDecorations) return;
  const text = model.getValue();
  const statements = splitSqlStatements(text);
  statementCount.value = statements.length;

  const selection = editorIns.getSelection();
  const hasSelection = selection && !selection.isEmpty() && model.getValueInRange(selection).trim();
  const pos = editorIns.getPosition();
  const current = !hasSelection && pos ? getStatementAtOffset(text, model.getOffsetAt(pos)) : null;
  const decorations = [];

  if (hasSelection) {
    const startLine = selection.startLineNumber;
    // 选区止于下一行行首时，不把该行计入
    const endLine =
      selection.endColumn === 1 && selection.endLineNumber > startLine ? selection.endLineNumber - 1 : selection.endLineNumber;
    selectionRunLine = startLine;
    decorations.push(
      {
        range: new monacoApi.Range(startLine, 1, endLine, 1),
        options: { isWholeLine: true, linesDecorationsClassName: "dq-range-line is-selection" },
      },
      {
        range: new monacoApi.Range(startLine, 1, startLine, 1),
        options: {
          glyphMarginClassName: "dq-glyph-run is-current",
          glyphMarginHoverMessage: { value: "运行选中内容" },
        },
      }
    );
  } else {
    selectionRunLine = 0;
  }

  statements.forEach((item) => {
    const line = model.getPositionAt(item.start).lineNumber;
    if (line === selectionRunLine) return;
    const isCurrent = current && current.start === item.start;
    decorations.push({
      range: new monacoApi.Range(line, 1, line, 1),
      options: {
        glyphMarginClassName: isCurrent ? "dq-glyph-run is-current" : "dq-glyph-run",
        glyphMarginHoverMessage: { value: "运行此语句" },
      },
    });
  });
  glyphDecorations.set(decorations);

  if (pos) {
    cursor.line = pos.lineNumber;
    cursor.column = pos.column;
  }
}

function insertText(text) {
  if (!editorIns) return;
  const selection = editorIns.getSelection();
  editorIns.executeEdits("data-query-insert", [{ range: selection, text, forceMoveMarkers: true }]);
  editorIns.focus();
}

function formatSql() {
  editorIns?.getAction("format")?.run();
}

function clearSql() {
  const model = editorIns?.getModel();
  if (!model) return;
  editorIns.executeEdits("data-query-clear", [{ range: model.getFullModelRange(), text: "" }]);
  editorIns.focus();
}

function exportSqlFile() {
  const sql = editorIns?.getModel()?.getValue() || "";
  if (!sql.trim()) {
    ElMessage.warning("当前编辑器没有 SQL 内容");
    return;
  }
  const blob = new Blob([sql], { type: "text/plain;charset=utf-8" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = `${activeTab.value.title}.sql`;
  link.click();
  URL.revokeObjectURL(url);
}

const actionList = [
  { key: "format", label: "格式化", icon: formatIcon, tip: "格式化 SQL（Ctrl+Alt+L）", handler: formatSql },
  { key: "clear", label: "清除", iconComponent: markRaw(Delete), tip: "清空当前编辑器（可 Ctrl+Z 撤销）", handler: clearSql },
  { key: "export", label: "导出SQL", iconComponent: markRaw(Download), tip: "将当前 SQL 下载为 .sql 文件", handler: exportSqlFile },
];

/* ------------------------------ 执行查询 ------------------------------ */
/**
 * @param {'auto'|'current'|'selected'|'all'} mode auto：有选中运行选中，否则运行光标所在语句
 */
function runQuery(mode = "auto") {
  const model = editorIns?.getModel();
  if (!model) return;
  const selection = editorIns.getSelection();
  const hasSelection = selection && !selection.isEmpty();
  let statements = [];

  if (mode === "selected" || (mode === "auto" && hasSelection)) {
    if (!hasSelection) {
      ElMessage.warning("请先选中需要执行的 SQL");
      return;
    }
    statements = splitSqlStatements(model.getValueInRange(selection)).map((s) => s.sql);
  } else if (mode === "all") {
    statements = splitSqlStatements(model.getValue()).map((s) => s.sql);
  } else {
    const offset = model.getOffsetAt(editorIns.getPosition());
    const stmt = getStatementAtOffset(model.getValue(), offset);
    if (stmt) statements = [stmt.sql];
  }
  executeStatements(statements);
}

async function executeStatements(statements, { pageSize = 20 } = {}) {
  const tab = activeTab.value;
  const list = statements.map(normalizeStatement).filter(Boolean);
  if (tab.running) return;
  if (!list.length) {
    ElMessage.warning("请输入 SQL 语句！");
    return;
  }
  if (!tab.datasourceId) {
    ElMessage.warning("请选择数据源！");
    return;
  }
  const datasource = TablesByDataSource.value.find((ds) => ds.id === tab.datasourceId);
  // 每次运行替换上一次的结果页签，运行日志累积保留
  tab.results = list.map((sql, i) =>
    reactive({
      key: `result_${resultSeed++}`,
      index: i + 1,
      sql,
      sqlSummary: summarizeSql(sql, 200),
      datasourceId: tab.datasourceId,
      datasourceType: datasource?.datasourceType || "",
      datasourceName: datasource?.name || "",
      status: "running",
      errorMsg: "",
      columns: [],
      rows: [],
      total: 0,
      pageNum: 1,
      pageSize,
      elapsed: null,
      executedAt: "",
      view: "table",
      keyword: "",
      hiddenColumns: [],
      selectedIndex: 0,
      fields: null,
      fieldsLoading: false,
      fieldsError: "",
    })
  );
  tab.activeResultKey = tab.results[0].key;
  if (panelCollapsed.value) togglePanel();
  tab.running = true;
  try {
    // 依次执行，单条失败不影响后续语句
    for (const item of tab.results) {
      await executeResult(item, { log: true });
    }
    // 有失败时定位到第一个失败的结果，方便排查
    const firstError = tab.results.find((r) => r.status === "error");
    if (firstError) tab.activeResultKey = firstError.key;
  } finally {
    tab.running = false;
  }
}

async function executeResult(item, { log }) {
  item.status = "running";
  item.errorMsg = "";
  const start = performance.now();
  item.executedAt = parseTime(new Date());
  try {
    const res = await executeSqlQuery({
      id: item.datasourceId,
      datasourceType: item.datasourceType,
      pageNum: item.pageNum,
      pageSize: item.pageSize,
      sqlText: encrypt(item.sql),
    });
    const rows = Array.isArray(res?.data?.data) ? res.data.data : [];
    item.rows = rows;
    if (rows.length) item.columns = Object.keys(rows[0]);
    item.total = Number(res?.data?.total || 0);
    item.status = "success";
    if (item.selectedIndex >= rows.length) item.selectedIndex = Math.max(0, rows.length - 1);
  } catch {
    item.status = "error";
    item.errorMsg = resolveErrorMessage(e);
  } finally {
    item.elapsed = Math.round(performance.now() - start);
  }
  if (log) {
    runLogs.value.unshift({
      executedAt: item.executedAt,
      datasourceName: item.datasourceName,
      sqlSummary: summarizeSql(item.sql),
      status: item.status,
      elapsed: item.elapsed,
      total: item.total,
      message: item.status === "success" ? "查询执行完成" : item.errorMsg,
    });
  }
}

function resolveErrorMessage(e) {
  if (!e) return "查询失败";
  if (typeof e === "string") return e === "error" ? "查询失败" : e;
  return e.message || e.msg || "查询失败";
}

function closeResult(key) {
  const tab = activeTab.value;
  const index = tab.results.findIndex((r) => r.key === key);
  if (index < 0) return;
  tab.results.splice(index, 1);
  if (tab.activeResultKey === key) {
    tab.activeResultKey = tab.results[Math.max(0, index - 1)]?.key || "__logs__";
  }
}

const statusInfo = computed(() => {
  const tab = activeTab.value;
  if (tab?.running) return { text: "执行中", cls: "is-running" };
  const item = activeResult.value;
  if (!item) return { text: "就绪", cls: "" };
  if (item.status === "error") return { text: "执行失败", cls: "is-error" };
  if (item.status === "running") return { text: "执行中", cls: "is-running" };
  return { text: "执行成功", cls: "is-success" };
});

function formatElapsed(ms) {
  if (ms === undefined || ms === null) return "-";
  return ms >= 1000 ? `${(ms / 1000).toFixed(2)} s` : `${ms} ms`;
}

/* ------------------------------ 左侧库表树 ------------------------------ */
const getDatasourcesTree = async (projectCode, _previousProjectCode, onCleanup) => {
  TablesByDataSource.value = [];
  tabs.value.forEach((tab) => {
    tab.datasourceId = "";
  });
  if (!projectCode) {
    treeLoading.value = false;
    return;
  }

  let current = true;
  onCleanup(() => {
    current = false;
  });
  treeLoading.value = true;
  try {
    const data = await getDatasourceData(
      { projectId: userStore.projectId, projectCode, pageSize: -1 },
      "dpp"
    );
    if (!current) return;
    TablesByDataSource.value = getAvailableDatasource(data, "daDataQuery").map((ds) => ({
      id: ds.id,
      name: ds.datasourceName,
      isLeaf: false,
      children: [],
      dbname: ds?.datasourceConfig?.dbname,
      sid: ds?.datasourceConfig?.sid,
      catalogName: ds?.datasourceConfig?.catalogName,
      datasourceType: ds.datasourceType,
      level: 1,
      disabled: ds.disabled,
    }));
  } catch (error) {
    if (current) console.error(error);
  } finally {
    if (current) treeLoading.value = false;
  }
};

// 懒加载表或字段；展开数据源即切换当前页签的数据源
const loadTreeData = async (node, resolveSuccess, resolveFail) => {
  if (!node) return resolveSuccess([]);
  try {
    if (node.level == 1) {
      activeTab.value.datasourceId = node.data.id;
      const res = await tableList(node.data.id, -1);
      resolveSuccess(
        res.data.map((table) => ({
          id: table.tableName,
          name: table.tableName,
          isLeaf: false,
          children: [],
          level: 2,
          datasourceType: node.data.datasourceType,
        }))
      );
    } else if (node.level == 2) {
      const columns = await fetchColumns(node.parent.data.id, node.data.id);
      resolveSuccess(columns.map((col) => ({ id: col.columnName, name: col.columnName, level: 3, isLeaf: true })));
    } else {
      resolveSuccess([]);
    }
  } catch {
    resolveFail();
  }
};

// 双击表/字段：把名称插入到光标处
function handleTreeNodeClick({ type, expandedRootId, payload }) {
  if (expandedRootId) activeTab.value.datasourceId = expandedRootId;
  if (type === "node" && payload?.name && payload.level !== 1) {
    insertText(payload.name);
  }
}

/* ------------------------------ 库表树右键菜单 ------------------------------ */
const { toClipboard } = useClipboard();
// 字段元数据按「数据源 + 表」缓存在内存中，避免右键时重复请求
const columnCache = new Map();

function fetchColumns(datasourceId, tableName) {
  const key = `${datasourceId}::${tableName}`;
  if (!columnCache.has(key)) {
    const task = getColumnByAssetId({ id: datasourceId, tableName })
      .then((res) => res.data || [])
      .catch((e) => {
        columnCache.delete(key);
        throw e;
      });
    columnCache.set(key, task);
  }
  return columnCache.get(key);
}

const nodeMenu = reactive({ visible: false, x: 0, y: 0, title: "", titleIcon: "", level: 0, node: null });

function openNodeMenu(event, data, node) {
  hideTabMenu();
  Object.assign(nodeMenu, {
    visible: true,
    x: event.clientX,
    y: event.clientY,
    level: node.level,
    node: markRaw(node),
    title: data.name,
    titleIcon: node.level === 1 ? getDatasourceIcon(data.datasourceType) : node.level === 2 ? tableIcon : columnIcon,
  });
}

const nodeMenuGroups = computed(() => {
  if (nodeMenu.level === 1) {
    return [
      {
        key: "ds",
        items: [
          { command: "newTab", label: "新建查询页签", iconComponent: markRaw(Plus) },
          { command: "refresh", label: "刷新表列表", iconComponent: markRaw(Refresh) },
          { command: "copyName", label: "复制数据源名称", iconComponent: markRaw(CopyDocument) },
        ],
      },
    ];
  }
  if (nodeMenu.level === 2) {
    return [
      {
        key: "query",
        label: "查询",
        items: [
          { command: "preview", label: "查看前100条数据", icon: select100Icon, hint: "运行" },
          { command: "count", label: "统计总行数", iconComponent: markRaw(DataAnalysis), hint: "运行" },
          { command: "previewNewTab", label: "在新页签中查询", iconComponent: markRaw(Plus) },
        ],
      },
      {
        key: "generate",
        label: "生成 SQL",
        items: [
          { command: "select", label: "SELECT 查询语句", icon: genSelectIcon },
          { command: "insert", label: "INSERT 插入语句", icon: genInsertIcon },
          { command: "update", label: "UPDATE 更新语句", icon: genUpdateIcon },
          { command: "delete", label: "DELETE 删除语句", icon: genDeleteIcon },
          { command: "ddl", label: "CREATE 建表语句", iconComponent: markRaw(Document) },
        ],
      },
      {
        key: "other",
        items: [
          { command: "structure", label: "查看表结构", icon: tableStructureIcon },
          { command: "insertName", label: "插入表名到编辑器", iconComponent: markRaw(EditPen) },
          { command: "copyName", label: "复制表名", icon: copyTableIcon },
          { command: "copyColumns", label: "复制全部字段名", iconComponent: markRaw(CopyDocument) },
        ],
      },
    ];
  }
  if (nodeMenu.level === 3) {
    return [
      {
        key: "column",
        items: [
          { command: "columnDistinct", label: "统计值分布", iconComponent: markRaw(Histogram), hint: "运行" },
          { command: "insertName", label: "插入字段名到编辑器", iconComponent: markRaw(EditPen) },
          { command: "copyName", label: "复制字段名", iconComponent: markRaw(CopyDocument) },
        ],
      },
    ];
  }
  return [];
});

/** 解析右键节点对应的数据源与表 */
function resolveNodeContext(node) {
  const dsNode = node.level === 1 ? node : node.level === 2 ? node.parent : node.parent.parent;
  const tableNode = node.level === 2 ? node : node.level === 3 ? node.parent : null;
  const ds = dsNode.data;
  const tableName = tableNode?.data?.name || "";
  return {
    ds,
    tableName,
    fullName: tableName ? qualifyTableName(ds, tableName) : "",
    columnName: node.level === 3 ? node.data.name : "",
  };
}

/** 在编辑器末尾追加一条语句，光标定位到该语句，便于直接 Ctrl+Enter 运行 */
function appendStatement(sql) {
  const model = editorIns?.getModel();
  if (!model) return;
  const current = model.getValue();
  const prefix = current.trim() ? (current.endsWith("\n") ? "\n" : "\n\n") : "";
  const end = model.getFullModelRange().getEndPosition();
  const range = new monacoApi.Range(end.lineNumber, end.column, end.lineNumber, end.column);
  editorIns.executeEdits("data-query-generate", [{ range, text: prefix + sql, forceMoveMarkers: true }]);
  const startLine = end.lineNumber + (prefix ? prefix.split("\n").length - 1 : 0);
  editorIns.setPosition({ lineNumber: startLine, column: 1 });
  editorIns.revealLineInCenterIfOutsideViewport(startLine);
  editorIns.focus();
}

async function copy(text, tip) {
  try {
    await toClipboard(text);
    ElMessage.success(tip);
  } catch {
    ElMessage.warning("复制失败，浏览器未允许访问剪贴板");
  }
}

async function loadColumnsWithTip(ds, tableName) {
  try {
    return await fetchColumns(ds.id, tableName);
  } catch {
    ElMessage.warning("字段信息获取失败，已按 * 生成");
    return [];
  }
}

const structure = reactive({ visible: false, loading: false, tableName: "", columns: [], context: null });

async function openStructure(ctx) {
  Object.assign(structure, { visible: true, loading: true, tableName: ctx.fullName, columns: [], context: ctx });
  try {
    structure.columns = await fetchColumns(ctx.ds.id, ctx.tableName);
  } catch {
    structure.columns = [];
  } finally {
    structure.loading = false;
  }
}

async function handleStructureCommand(command) {
  if (command !== "ddl" || !structure.context) return;
  activeTab.value.datasourceId = structure.context.ds.id;
  appendStatement(buildDdlSql(structure.context.fullName, structure.columns));
  structure.visible = false;
}

async function handleNodeMenu(command) {
  const node = nodeMenu.node;
  if (!node) return;
  const ctx = resolveNodeContext(node);
  const name = node.data.name;

  // 不涉及编辑器的操作
  if (command === "copyName") return copy(name, "名称已复制");
  if (command === "refresh") {
    node.loaded = false;
    node.childNodes = [];
    node.expand();
    return;
  }
  if (command === "structure") return openStructure(ctx);
  if (command === "copyColumns") {
    const columns = await loadColumnsWithTip(ctx.ds, ctx.tableName);
    if (columns.length) copy(columns.map((c) => c.columnName).join(", "), `已复制 ${columns.length} 个字段名`);
    return;
  }

  // 以下操作作用于编辑器：新页签或当前页签，并切换到节点所属数据源
  if (command === "newTab" || command === "previewNewTab") createTab();
  activeTab.value.datasourceId = ctx.ds.id;
  await nextTick();

  if (command === "newTab") return;
  if (command === "insertName") return insertText(name);

  if (command === "preview" || command === "previewNewTab") {
    const sql = buildPreviewSql(ctx.fullName);
    appendStatement(sql);
    return executeStatements([sql], { pageSize: 100 });
  }
  if (command === "count") {
    const sql = buildCountSql(ctx.fullName);
    appendStatement(sql);
    return executeStatements([sql]);
  }
  if (command === "columnDistinct") {
    const sql = `SELECT ${ctx.columnName}, COUNT(*) AS cnt\nFROM ${ctx.fullName}\nGROUP BY ${ctx.columnName}\nORDER BY cnt DESC;`;
    appendStatement(sql);
    return executeStatements([sql]);
  }

  const builders = {
    select: buildSelectSql,
    insert: buildInsertSql,
    update: buildUpdateSql,
    delete: buildDeleteSql,
    ddl: buildDdlSql,
  };
  if (builders[command]) {
    const columns = await loadColumnsWithTip(ctx.ds, ctx.tableName);
    appendStatement(builders[command](ctx.fullName, columns));
  }
}

/* ------------------------------ 布局 ------------------------------ */
const panelHeight = ref(DEFAULT_PANEL_HEIGHT);
const panelCollapsed = ref(false);
let lastPanelHeight = DEFAULT_PANEL_HEIGHT;

function togglePanel() {
  if (panelCollapsed.value) {
    panelCollapsed.value = false;
    panelHeight.value = lastPanelHeight;
  } else {
    lastPanelHeight = panelHeight.value;
    panelCollapsed.value = true;
    panelHeight.value = PANEL_HEADER_HEIGHT;
  }
}

function startPanelResize(event) {
  const startY = event.clientY;
  const startHeight = panelHeight.value;
  const bodyHeight = bodyRef.value?.clientHeight || 600;
  const onMove = (e) => {
    const next = startHeight + (startY - e.clientY);
    panelHeight.value = Math.max(PANEL_HEADER_HEIGHT, Math.min(bodyHeight - MIN_EDITOR_HEIGHT, next));
    panelCollapsed.value = panelHeight.value <= PANEL_HEADER_HEIGHT;
  };
  const onUp = () => {
    document.removeEventListener("mousemove", onMove);
    document.removeEventListener("mouseup", onUp);
    if (!panelCollapsed.value) lastPanelHeight = panelHeight.value;
  };
  document.addEventListener("mousemove", onMove);
  document.addEventListener("mouseup", onUp);
}

// 工作区撑满可视区域：随引导提示的显隐、窗口大小变化自适应
function measureWorkspace() {
  const el = containerRef.value?.querySelector(".query-container");
  if (!el) return;
  const top = el.getBoundingClientRect().top;
  workspaceHeight.value = Math.max(420, Math.floor(window.innerHeight - top - 15));
}
let resizeObserver = null;

function debounce(fn, wait) {
  let timer = null;
  return (...args) => {
    clearTimeout(timer);
    timer = setTimeout(() => fn(...args), wait);
  };
}

/* ------------------------------ 生命周期 ------------------------------ */
tabs.value.push(newTab());
activeTabId.value = tabs.value[0].id;
watch(() => userStore.projectCode, getDatasourcesTree, { immediate: true });

onMounted(() => {
  measureWorkspace();
  window.addEventListener("resize", measureWorkspace);
  window.addEventListener("click", hideTabMenu);
  resizeObserver = new ResizeObserver(() => measureWorkspace());
  if (containerRef.value) resizeObserver.observe(containerRef.value);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", measureWorkspace);
  window.removeEventListener("click", hideTabMenu);
  resizeObserver?.disconnect();
  tabs.value.forEach(disposeTab);
});
</script>

<style scoped lang="scss">
.query-container :deep(.dept-tree .el-tree-node__content) {
  height: var(--el-tree-node-content-height) !important;
}
/* 颜色、字号、字体统一取框架变量（src/styles/variables.scss），布局沿用数据开发 IDE */
.data-query {
  font-family: var(--qt-font-family);

  .query-container {
    min-height: 420px;
    background: var(--qt-surface-background);
  }
}

.query-workspace {
  padding: 0;
  min-width: 0;
  display: flex;
  flex-direction: column;
  background: var(--qt-surface-background);
  border-left: 1px solid var(--qt-border-color);
  overflow: hidden;
}

.query-top-card {
  flex: 0 0 auto;
  border-bottom: 1px solid var(--qt-border-color);
}

/* 页签 */
.query-tabs-row {
  height: var(--qt-control-height);
  display: flex;
  align-items: center;
  background: #fafafa;
}

.query-tabs-list {
  flex: 0 1 auto;
  min-width: 0;
  height: var(--qt-control-height);
  display: flex;
  overflow-x: auto;
  overflow-y: hidden;

  &::-webkit-scrollbar {
    height: 0;
  }
}

.query-tab {
  height: var(--qt-control-height);
  flex: 0 0 168px;
  padding: 0 var(--qt-space-2) 0 var(--qt-space-3);
  border-right: 1px solid var(--qt-border-color);
  border-top: 2px solid transparent;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--qt-text-secondary);
  background: #f4f6fa;
  font-size: var(--qt-font-size-base);
  box-sizing: border-box;
  cursor: pointer;
  user-select: none;

  &:hover {
    color: var(--el-color-primary);
  }

  &.active {
    border-top-color: var(--el-color-primary);
    color: var(--el-color-primary);
    background: var(--qt-surface-background);
  }

  img {
    width: 14px;
    height: 14px;
    flex-shrink: 0;
  }

  .query-tab-name {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .query-tab-running {
    color: var(--el-color-primary);
  }
}

.query-tab-close,
.query-tab-add {
  border: 0;
  background: transparent;
  color: var(--qt-text-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  cursor: pointer;

  &:hover {
    color: var(--el-color-primary);
  }

  &:focus,
  &:focus-visible {
    outline: none;
  }
}

.query-tab-close {
  width: 22px;
  height: 22px;
  margin-left: auto;
  font-size: 18px;
}

.query-tab-add {
  flex: 0 0 30px;
  width: 30px;
  height: 30px;
  font-size: 20px;
}

/* 操作栏 */
.query-action-row {
  height: 48px;
  padding: 0 var(--qt-space-3);
  border-top: 1px solid var(--qt-border-color);
  display: flex;
  align-items: center;
  gap: var(--qt-space-5);
  box-sizing: border-box;
  white-space: nowrap;
}

.action-datasource {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);

  .action-label {
    color: var(--qt-text-regular);
    font-size: var(--qt-font-size-base);
  }
}

.action-divider {
  width: 1px;
  height: 16px;
  background: var(--qt-border-color);
  margin: 0 calc(var(--qt-space-2) * -1);
}

.query-action-button {
  height: var(--qt-control-height);
  padding: 0;
  border: 0;
  background: transparent;
  color: var(--qt-text-primary);
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: var(--qt-font-size-base);
  font-family: inherit;
  cursor: pointer;

  &:hover {
    color: var(--el-color-primary);
  }

  &:focus,
  &:focus-visible {
    outline: none;
  }

  &.is-primary {
    color: var(--el-color-primary);
  }

  &.disabled {
    color: var(--qt-text-secondary);
    cursor: not-allowed;
  }

  .query-action-svg {
    width: 14px;
    height: 14px;
    flex-shrink: 0;
    background-color: currentColor;
    -webkit-mask: var(--icon-url) center / contain no-repeat;
    mask: var(--icon-url) center / contain no-repeat;
  }

  .query-action-icon {
    font-size: var(--qt-font-size-base);
  }

}

.query-run-group {
  display: inline-flex;
  align-items: center;
  gap: 2px;

  .query-run-caret {
    width: 20px;
    height: 24px;
    padding: 0;
    border: 0;
    border-radius: var(--qt-radius-medium);
    background: transparent;
    color: var(--el-color-primary);
    display: inline-flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    cursor: pointer;

    &:hover {
      background: var(--el-color-primary-light-9);
    }

    &:focus,
    &:focus-visible {
      outline: none;
    }
  }

  &.disabled .query-run-caret {
    color: var(--qt-text-secondary);
    cursor: not-allowed;
  }
}

.dropdown-shortcut {
  margin-left: var(--qt-space-5);
  color: var(--qt-text-secondary);
  font-size: 12px;
}

/* 编辑器 + 结果 */
.query-body {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  position: relative;
}

.query-editor {
  min-height: 0;

  :deep(.json-editor) {
    box-sizing: border-box;
    height: 100%;
    /* 运行按钮与左侧边框留出间距 */
    padding-left: var(--qt-space-2);
  }
}

.query-resize-bar {
  flex: 0 0 5px;
  margin-top: -2px;
  margin-bottom: -3px;
  cursor: row-resize;
  position: relative;
  z-index: 2;

  &:hover {
    background: var(--el-color-primary-light-7);
  }
}

.query-result {
  flex: 0 0 auto;
  min-height: 0;
  border-top: 1px solid var(--qt-border-color);
}

/* 状态栏 */
.query-status-bar {
  flex: 0 0 28px;
  height: 28px;
  padding: 0 var(--qt-space-3);
  border-top: 1px solid var(--qt-border-color);
  background: #fafafa;
  color: var(--qt-text-regular);
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--qt-space-4);
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;

  .status-left,
  .status-right {
    display: flex;
    align-items: center;
    gap: var(--qt-space-4);
    min-width: 0;
  }

  .status-right span {
    display: inline-flex;
    align-items: center;
    gap: var(--qt-space-1);
  }

  img {
    width: 14px;
    height: 14px;
  }

  .status-state {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    color: var(--qt-text-secondary);

    .status-dot {
      width: 7px;
      height: 7px;
      border-radius: 50%;
      background: currentColor;
    }

    &.is-success {
      color: var(--qt-status-success);
    }

    &.is-error {
      color: var(--qt-status-danger);
    }

    &.is-running {
      color: var(--el-color-primary);
    }
  }
}

/* 页签右键菜单：与数据开发保持一致 */
.query-tab-context-menu {
  position: fixed;
  z-index: 3000;
  width: 160px;
  padding: 6px 0;
  background: var(--qt-surface-background);
  border: 1px solid var(--qt-border-color);
  border-radius: var(--qt-radius-medium);
  box-shadow: var(--el-box-shadow-light);
}

.query-tab-context-item {
  width: 100%;
  height: 34px;
  padding: 0 14px;
  border: 0;
  background: transparent;
  color: var(--qt-text-primary);
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: var(--qt-font-size-base);
  font-family: inherit;
  text-align: left;
  cursor: pointer;

  &.has-separator {
    border-top: 1px solid var(--qt-divider-color);
    margin-top: 5px;
  }

  &:hover {
    color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);
  }

  img {
    width: 14px;
    height: 14px;
  }
}
</style>

<style lang="scss">
/* 选中内容左侧的蓝色竖线 */
.data-query .dq-range-line::before {
  content: "";
  position: absolute;
  top: 0;
  bottom: 0;
  left: 3px;
  width: 2px;
  background: var(--el-color-primary);
}

/* 运行下拉菜单紧贴按钮，不显示箭头 */
.dq-run-menu .el-popper__arrow {
  display: none;
}

/* 行号居中显示（Monaco 默认右对齐） */
.data-query .monaco-editor .margin-view-overlays .line-numbers {
  text-align: center;
}

/* Monaco 行号旁的「运行此语句」按钮（装饰类名需全局生效）：主题色圆角方块 + 白色三角 */
.data-query .dq-glyph-run {
  cursor: pointer;

  &::before {
    content: "";
    position: absolute;
    top: 50%;
    left: 50%;
    width: 14px;
    height: 14px;
    margin: -7px 0 0 -7px;
    border-radius: 3px;
    background: var(--el-color-primary);
    opacity: 0.28;
    transition: opacity var(--qt-motion-duration), transform var(--qt-motion-duration);
  }

  &::after {
    content: "";
    position: absolute;
    top: 50%;
    left: 50%;
    margin: calc(0px - var(--qt-space-1)) 0 0 -2px;
    border-style: solid;
    border-width: 4px 0 4px 6px;
    border-color: transparent transparent transparent var(--qt-text-inverse);
  }

  &.is-current::before {
    opacity: 1;
  }

  &:hover::before {
    opacity: 1;
    transform: scale(1.08);
    background: var(--el-color-primary-dark-2, var(--el-color-primary));
  }
}
</style>
