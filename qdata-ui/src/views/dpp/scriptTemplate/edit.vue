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
  <div class="app-container" ref="app-container" v-loading="loading" @keydown.ctrl.s.prevent="save">
    <div v-if="projectReady" class="workspace">
      <DevelopResourceTree ref="resources" :left-width="width" @update:left-width="width = $event"
        :extra-params="{ projectCode: user.projectCode, projectId: user.projectId }"
        :api="{ loadDevTree: loadResources }" :recent-tabs="recent" :fit-to-qt-wrap="false"
        @clear-bottom-toolbar="bottom = null" height="100%" placeholder="请输入模板或数据连接名称" @node-click="openNode">
        <template #header-toolbar>
          <div class="resource-pane-titlebar">
            <div class="resource-pane-titlebar-space"></div>
            <div class="resource-pane-window-actions">
              <el-tooltip content="定位" placement="bottom" popper-class="category-toolbar-tooltip">
                <button class="resource-pane-window-button" type="button" @click="form?.id && resources.locateTaskNode(form)">
                  <img :src="locateCurrentTabIcon" alt="" />
                </button>
              </el-tooltip>
              <el-tooltip content="最小化" placement="bottom" popper-class="category-toolbar-tooltip">
                <button class="resource-pane-window-button" type="button" @click="resources.collapseCategoryPanel()">
                  <el-icon><Minus /></el-icon>
                </button>
              </el-tooltip>
            </div>
          </div>
        </template>
        <template #bottom-toolbar>
          <el-tooltip v-for="tool in bottomTools" :key="tool.type" :content="tool.name"
            placement="right" popper-class="category-toolbar-tooltip">
            <button type="button" class="tree-toolbar-action" :aria-label="tool.name"
              :class="{ active: bottom === tool.type }" :disabled="!form"
              @click="bottom = bottom === tool.type ? null : tool.type">
              <img :src="tool.icon" alt="" />
            </button>
          </el-tooltip>
        </template>
      </DevelopResourceTree>
      <main v-if="form" :style="{ '--develop-left-width': width + 'px' }">
        <DefineTabBar v-slot="{ group }">
          <div class="tabs">
            <el-dropdown v-for="tab in group ? splitTabs[group] : tabs" :key="tab.key" class="tab-menu" trigger="contextmenu"
              placement="bottom-start" popper-class="script-template-tab-menu"
              @command="command => tabCommand(command, tab, group)">
              <div class="script-tab" :class="{ active: tab === panes[group] }" @click="switchTo(tab, group)">
                <img :src="getScriptTypeIcon(tab.form.type)" alt="" />
                <span :title="tab.form.name">{{ tab.form.name || '新建 ' + types[tab.form.type] + ' 模板' }}</span>
                <i :class="{ enabled: tab.form.validFlag }"></i>
                <el-button link icon="Close" title="关闭" @click.stop="tabCommand('close', tab, group)" />
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="item in tabMenu" :key="item.key" :command="item.key" :divided="item.divided"
                    :disabled="saving || (item.edit && tab.form.validFlag) || (item.key === 'debug' && tab.run && !tab.run.finished)">
                    <img v-if="item.icon" :src="item.icon" width="14" height="14" alt="" class="mr5" />
                    <el-icon v-else><CopyDocument /></el-icon>{{ item.label }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-dropdown trigger="click" @command="type => { focusPane(group); createDialog.open(type, panes[group].form.catCode); }">
              <el-button link icon="Plus" title="新增模板" />
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-for="(label, key) in types" :key="key" :command="key">新增 {{ label }} 模板</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </DefineTabBar>
        <div class="tab-tracks">
          <div class="tab-track" :style="panes[1] ? { width: leftWidth + 'px' } : null">
            <TabBar :group="0" />
          </div>
          <div v-if="panes[1]" class="tab-track">
            <TabBar :group="1" />
          </div>
        </div>
        <div class="toolbar task-action-row" :class="{ 'has-datasource': scope && runtime }">
          <template v-if="scope && runtime">
            <div class="source-field">
              <span>数据源</span>
              <div class="connection">
                <DatasourceList :key="active.key" v-model="runtime.form.datasourceId" flag="datasource" :project="true"
                  :datasource-type="runtime.datasourceTypeScope" placeholder="请选择数据源" clearable @change="runtime.handleDatasourceChange" />
              </div>
            </div>
            <div class="source-field">
              <span>数据库</span>
              <el-select v-model="runtime.form.dbName" class="database" filterable clearable
                :disabled="!runtime.form.datasourceId" :placeholder="database || '请先选择数据源'"
                :loading="databaseLoading" @visible-change="loadDatabases">
                <el-option v-for="name in databaseOptions" :key="name" :label="name" :value="name" />
              </el-select>
            </div>
          </template>
          <template v-for="item in actions" :key="item.key">
            <span v-if="item.key === 'save' || item.key === 'clear'" class="job-action-sep" aria-hidden="true" />
            <button
              class="task-action-button"
              :class="{ disabled: item.disabled }"
              :style="{
                '--task-action-icon-size': '14px',
                '--task-action-icon-scale': item.iconScale || 1,
              }"
              type="button"
              :disabled="item.disabled"
              @click="item.handler()"
            >
              <el-icon v-if="item.iconComponent" class="task-action-icon">
                <component :is="item.iconComponent" />
              </el-icon>
              <img v-else :src="item.icon" alt="" />
              <span>{{ item.label }}</span>
            </button>
          </template>
        </div>
        <div class="body">
          <div ref="paneContainer" class="panes">
            <template v-for="(groups, column) in columns" :key="column">
              <div v-if="column" class="split-resize-bar split-right"
                @pointerdown="startSplitResize" @pointermove="resizeSplit($event, 'right')" />
              <div class="editor-column" :style="!column && panes[1] ? { flexBasis: leftWidth + 'px', flexGrow: 0 } : null">
                <template v-for="{ index, tab } in groups" :key="index">
                  <div v-if="index >= 2" class="split-resize-bar split-down"
                    @pointerdown="startSplitResize" @pointermove="resizeSplit($event, 'down', column)" />
                  <div class="editor" @mousedown.capture="focusPane(index)"
                    :style="index < 2 && groups.length > 1 ? { flexBasis: topSizes[column] + '%', flexGrow: 0 } : null">
                    <TabBar v-if="index >= 2" :group="index" />
                    <Editor :key="tab.key + ':' + tab.version" :ref="el => editors[index] = el" v-model="tab.form.content"
                      :language="({ 6: 'shell', 7: 'python' })[tab.form.type] || 'flinksql'"
                      :read-only="tab.form.validFlag" :config="editorConfig(tab)" :enable-query="Number(tab.form.type) <= 3" @query="queryTemplate(tab, index)"
                      @ready="(instance, monaco) => onEditorReady(instance, monaco, tab, index)"
                      @readonly-attempt="handleReadonlyAttempt"
                      @cursor-change="index === paneIndex && Object.assign(position, $event)"
                      @model-info-change="index === paneIndex && Object.assign(position, $event)" />
                  </div>
                </template>
              </div>
            </template>
          </div>
          <aside v-show="panelVisible" :style="{ width: panelWidth + 'px' }">
            <div class="right-panel-resize" @pointerdown="startSplitResize" @pointermove="resizePanel" />
            <div class="panel-header flex items-center">
              <div class="h2-title">{{ panel === "base" ? "基础信息" : "模板配置" }}</div>
              <el-button link icon="Minus" @click="panelVisible = false" title="收起配置" />
            </div>
            <div v-show="panel === 'base'" class="panel-base">
              <el-form class="column-form" :model="form" label-width="94px" label-suffix=":" :disabled="templateReadOnly">
                <el-form-item class="row-full" label="模板类型"><el-input :model-value="types[form.type]" disabled /></el-form-item>
                <el-form-item class="row-full" label="任务类目" required>
                  <el-tree-select v-model="form.catId" :data="tree" node-key="id" :props="{ label: 'name' }"
                    check-strictly filterable default-expand-all @change="changeCategory" />
                </el-form-item>
                <el-form-item class="row-full" label="模板名称" required><el-input v-model="form.name" /></el-form-item>
                <el-form-item class="row-full" label="负责人" prop="ownerUserId">
                  <el-tree-select v-model="form.ownerUserId" :data="userList" filterable check-strictly
                    :props="{ value: 'userId', label: 'nickName', children: 'children' }"
                    node-key="userId" placeholder="任务维护负责人，用于异常跟进和追溯"
                    @change="handleOwnerChange" />
                </el-form-item>
                <el-form-item class="row-full" label="联系电话" prop="contactNumber">
                  <el-input v-model="form.contactNumber" disabled placeholder="负责人联系电话，随负责人自动带出" />
                </el-form-item>
                <el-form-item class="row-full" label="模板描述" prop="description"
                  :rules="[{ max: 256, message: '模板描述不能超过256个字符', trigger: 'blur' }]">
                  <el-input v-model="form.description" type="textarea" :rows="8"
                    maxlength="256个字符" show-word-limit /></el-form-item>
              </el-form>
            </div>
            <ConfigView v-show="panel === 'params'" :key="active.key + ':' + active.version" ref="runtime"
              :curr-value="active.runtime" parameter-title="模板参数" temporary-run fill :show-header="false" :show-resize="false">
              <template #parameters>
                <ScheduleParamsPanel v-model="active.localParams" :code="form.content"
                  :read-only="templateReadOnly" title="" />
              </template>
            </ConfigView>

          </aside>
          <div class="rail">
            <el-tooltip v-for="item in panelTools" :key="item.key" :content="item.label"
              placement="left" popper-class="category-toolbar-tooltip">
              <button type="button" class="tree-toolbar-action" :class="{ active: panelVisible && panel === item.key }"
                :aria-label="item.label" :aria-expanded="panelVisible && panel === item.key"
                @mousedown.prevent @click="togglePanel(item.key)">
                <el-icon><component :is="item.icon" /></el-icon>
              </button>
            </el-tooltip>
            <el-tooltip content="代码缩略图" placement="left" popper-class="category-toolbar-tooltip">
              <button type="button" class="tree-toolbar-action" :class="{ active: active.config.minimap.enabled }"
                aria-label="代码缩略图" @mousedown.prevent @click="toggleMap"><img :src="mapIcon" alt="" /></button>
            </el-tooltip>
          </div>
        </div>
        <div v-if="bottom" class="bottom-console-overlay">
          <Console v-if="bottom === 'result'" :key="active.key" :curr-value="resultPanel" @close="bottom = null" />
          <section v-else class="run-log" :style="{ height: logHeight + 'px' }">
            <div class="resize" @pointerdown="startResize" @pointermove="resizeLog" />
            <header>
              <span>日志控制台</span>
              <el-button link type="primary" icon="Minus" title="收起日志" @click="bottom = null" />
            </header>
            <div class="log-content">
              <CodeShow v-if="active.run?.log" :key="active.run.id" :model-value="active.run.log"
                enable-mini-map enable-auto-scroll language="javalog" :config="codeConfig" />
              <div v-else class="empty-log">
                <span class="empty-bg-image" aria-hidden="true"></span>
                <span>{{ active.run?.logError || '暂无日志' }}</span>
              </div>
            </div>
          </section>
        </div>
        <footer>
          <div class="status-path" :title="path">
            <img :src="statusPathIcon" alt="" />
            <span>{{ path }}</span>
          </div>
          <div class="status-meta">
            <span v-if="active.run">
              {{ active.run.message }}{{ active.run.instanceId ? ' · 实例 ID ' + active.run.instanceId : '' }}
              <el-button v-if="active.run.retry" link type="primary" @click="poll(active)">刷新状态</el-button>
            </span>
            <span>模板状态：{{ form.validFlag ? '启用' : '禁用' }}</span>
            <span class="status-edit-state">
              <img :src="templateReadOnly ? taskLockedIcon : taskUnlockedIcon" alt="" />
              {{ templateReadOnly ? "不可编辑" : "可编辑" }}
            </span>
            <span>{{ !form.id || dirty(active) ? '未保存' : '已保存' }}</span>
            <span>行 {{ position.line }}，列 {{ position.column }}</span>
            <span>空格：{{ position.tabSize }}</span><span>UTF-8</span><span>{{ position.eol }}</span>
            <span>{{ types[form.type] }}</span>
            <span
              v-if="isSqlScript"
              class="status-syntax"
              :class="{ invalid: !syntaxCheckState.valid, warning: syntaxCheckState.valid && syntaxCheckState.warnings.length }"
              :title="syntaxCheckTitle"
            >
              <img :src="syntaxCheckIcon" alt="" />
              {{ syntaxCheckStatusText }}
            </span>
          </div>
        </footer>
      </main>
      <el-empty v-else-if="!loading" description="未找到脚本模板"><el-button @click="back">返回列表</el-button></el-empty>
    </div>
    <el-empty v-else description="当前项目已切换"><el-button @click="back">返回列表</el-button></el-empty>
    <el-dialog v-model="debugVisible" title="调试参数" v-if="debugVisible" class="dialog" draggable destroy-on-close
      :append-to="$refs['app-container']" :close-on-click-modal="false">
      <QtGuideTipPanel type="hint" title="本次调度参数值仅用于此次运行，不会修改模板中保存的参数。" allow-wrap class="mb15" />
      <ScheduleParamsPanel v-model="debugParams" run-mode />
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="debugVisible = false">取消</el-button>
          <el-button type="primary" :disabled="running" @click="run(debugParams, debugCode)">开始调试</el-button>
        </div>
      </template>
    </el-dialog>
    <TemplateCreateDialog ref="createDialog" :project-code="user.projectCode"
      :categories="categories" @created="onCreated" @updated="onUpdated" />
  </div>
</template>

<script setup name="ScriptTemplateEdit">
import { createReusableTemplate, useElementSize } from "@vueuse/core";
import { nextTick, onBeforeUnmount, computed, reactive, getCurrentInstance, ref, watch } from "vue";
import { onBeforeRouteLeave, useRouter, useRoute } from "vue-router";
import { format } from "sql-formatter";
import { encrypt } from "@/utils/aesEncrypt";
import Editor from "@/components/QtSqlEditor/editor/index.vue";
import ScheduleParamsPanel from "../components/scheduleParamsPanel.vue";
import TemplateCreateDialog from "./TemplateCreateDialog.vue";
import { bindStatementRun } from "./useStatementRun";
import renameIcon from "@/assets/modules/dpp/icons/developTask/task-rename.svg";
import splitRightIcon from "@/assets/modules/dpp/icons/developTask/split-right.svg";
import splitDownIcon from "@/assets/modules/dpp/icons/developTask/split-down.svg";
import closeTabIcon from "@/assets/modules/dpp/icons/developTask/close-tab.svg";
import closeOtherTabsIcon from "@/assets/modules/dpp/icons/developTask/close-other-tabs.svg";
import { CopyDocument } from "@element-plus/icons-vue";
import { ElMessageBox } from "element-plus";
import { Delete, Refresh } from "@element-plus/icons-vue";
import DatasourceList from "@/components/QtDatasource/List.vue";
import Console from "@/components/QtSqlEditor/console/index.vue";
import { getRealtimeMcTaskScopeList } from "@/api/mc/task/task.js";
import { executeSqlQuery } from "@/api/da/dataSource/dataSource";
import toolbarResultIcon from "@/assets/modules/dpp/icons/developTask/toolbar-result.svg";
import saveIcon from "@/assets/modules/dpp/icons/etl/title (1).svg";
import debugIcon from "@/assets/modules/dpp/icons/developTask/debug.svg";
import stopIcon from "@/assets/modules/dpp/icons/developTask/stop.svg";
import formatIcon from "@/assets/modules/dpp/icons/developTask/format.svg";
import taskConfigIcon from "@/assets/modules/dpp/icons/etl/title (4).svg";
import aiAssistantIcon from "@/assets/modules/dpp/icons/developTask/ai-assistant.svg";
import ConfigView from "@/components/QtSqlEditor/configView/index.vue";
import CodeShow from "@/components/QtSqlEditor/editorShow/index.vue";
import toolbarConsoleIcon from "@/assets/modules/dpp/icons/developTask/toolbar-console.svg";
import { splitSqlStatements, stripComments } from "@/views/da/dataQuery/utils/sqlStatement";
import { resolveParamText } from "@/views/dpp/task/offlineIntegration/connectors/shared/paramExample.js";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat";
import { deptUserTree } from "@/api/system/system/user.js";
import { runTemplate, getTemplateRun, getTemplateRunLog, stopTemplateRun, getTemplate, listTemplates, saveTemplate, types } from "@/api/dpp/scriptTemplate";
import useUserStore from "@/store/system/user";

import DevelopResourceTree from "@/views/dpp/task/developTask/components/DevelopResourceTree.vue";
import { getScriptTypeIcon } from "@/views/dpp/task/developTask/taskIcon";
import mapIcon from "@/assets/modules/dpp/icons/developTask/code-minimap.svg";
import locateCurrentTabIcon from "@/assets/modules/dpp/icons/developTask/locate-current-tab.svg";
import statusPathIcon from "@/assets/modules/dpp/icons/developTask/status-path.svg";
import taskLockedIcon from "@/assets/modules/dpp/icons/developTask/task-locked.svg";
import taskUnlockedIcon from "@/assets/modules/dpp/icons/developTask/task-unlocked.svg";
import syntaxPassedIcon from "@/assets/modules/dpp/icons/developTask/syntax-check-passed.svg";
import syntaxFailedIcon from "@/assets/modules/dpp/icons/developTask/syntax-check-failed.svg";
import { runLightSqlSyntaxCheck } from "@/utils/dpp/lightSqlSyntaxCheck";

const { proxy } = getCurrentInstance();
const route = useRoute();
const user = useUserStore();
const [DefineTabBar, TabBar] = createReusableTemplate({ inheritAttrs: false });
// 0、1 是左右主编辑区，2、3 分别是对应列的下方编辑区。
const panes = reactive([]);
const splitTabs = reactive([[], [], [], []]);
const paneIndex = ref(0);
const columns = computed(() => (panes[1] ? [0, 1] : [0]).map(i =>
  (panes[i + 2] ? [i, i + 2] : [i]).map(index => ({ index, tab: panes[index] }))
));
const paneContainer = ref();
const { width: paneWidth } = useElementSize(paneContainer);
const leftSize = ref(50);
const topSizes = reactive([50, 50]);
const leftWidth = computed(() => Math.max(0, (paneWidth.value - 1) * leftSize.value / 100));

function startSplitResize(event) {
  event.preventDefault();
  event.currentTarget.setPointerCapture(event.pointerId);
}

function resizeSplit(event, direction, column) {
  if (!event.currentTarget.hasPointerCapture(event.pointerId)) return;
  const rect = event.currentTarget.parentElement.getBoundingClientRect();
  const ratio = direction === "right"
    ? (event.clientX - rect.left) / rect.width
    : (event.clientY - rect.top) / rect.height;
  const percent = Math.min(75, Math.max(25, ratio * 100));
  if (direction === "right") leftSize.value = percent;
  else topSizes[column] = percent;
}
const editors = [];
const editor = () => editors[paneIndex.value];
const router = useRouter();
const resources = ref();
const width = ref(280);
const tabs = ref([]);
const active = ref();
const form = computed(() => active.value?.form);
function templateParams(tab) {
  return tab.localParams.map(({ prop, type, value }) => ({ name: prop, type, value }));
}
function templateNode({ type, validFlag }) {
  // 资源树用字符串标识状态圆点，模板接口只读写 validFlag。
  return { displayIcon: getScriptTypeIcon(type), status: validFlag ? "1" : "0", statusTitle: validFlag ? "启用" : "禁用" };
}
const recent = computed(() => tabs.value.filter(t => t.form.id).map(t => ({
  id: t.form.id, name: t.form.name, nodeData: templateNode(t.form),
})));
const position = reactive({ line: 1, column: 1, tabSize: 4, eol: "LF" });
const projectReady = computed(() => !!user.projectCode && String(user.projectCode) === route.query.projectCode);
const debugVisible = ref(false);
const debugParams = ref([]);
const debugCode = ref("");
const runtime = ref();
const running = computed(() => !!active.value?.run && !active.value.run.finished);
const templateReadOnly = computed(() => form.value?.validFlag);
const actions = computed(() => [
  { key: "save", label: "保存", icon: saveIcon, iconScale: 0.94, handler: save, disabled: saving.value || templateReadOnly.value },
  { key: "config", label: "模板参数", icon: taskConfigIcon, handler: openDebugParams, disabled: running.value },
  running.value
    ? { key: "stop", label: "停止", icon: stopIcon, handler: stop, disabled: active.value.run.stopping }
    : { key: "debug", label: "调试", icon: debugIcon, handler: () => run() },
  { key: "clear", label: "清除", iconComponent: Delete, handler: clearCode, disabled: templateReadOnly.value },
  { key: "format", label: "格式化", icon: formatIcon, iconScale: 1.22, handler: formatCode, disabled: Number(form.value.type) > 5 || templateReadOnly.value },
  { key: "refresh", label: "刷新", iconComponent: Refresh, handler: restoreSaved, disabled: saving.value || running.value },
  { key: "ai", label: "AI助手", icon: aiAssistantIcon, iconScale: 1.02, disabled: true },
]);
const tree = ref([]);
const categories = ref([]);
const userList = ref([]);
deptUserTree().then(({ data }) => { userList.value = data || []; }).catch(() => {});
const panel = ref("base");
const panelVisible = ref(false);
const panelWidth = ref(340);
function resizePanel(event) {
  if (!event.currentTarget.hasPointerCapture(event.pointerId)) return;
  const { right } = event.currentTarget.parentElement.getBoundingClientRect();
  panelWidth.value = Math.min(650, Math.max(300, right - event.clientX));
}
const loading = ref(false);
const saving = ref(false);

const bottom = ref(null);
const bottomTools = [
  { type: "console", name: "日志控制台", icon: toolbarConsoleIcon },
  { type: "result", name: "查询结果", icon: toolbarResultIcon },
];
const resultPanel = computed(() => ({ type: "result", name: "查询结果", data: active.value?.result }));
const logHeight = ref(345);
let resizeOrigin;
function startResize(event) {
  event.currentTarget.setPointerCapture(event.pointerId);
  resizeOrigin = event.clientY + logHeight.value;
}
function resizeLog(event) {
  if (event.currentTarget.hasPointerCapture(event.pointerId)) {
    logHeight.value = Math.min(720, Math.max(150, resizeOrigin - event.clientY));
  }
}
const codeConfig = {
    readOnly: true,
    domReadOnly: true,
    renderLineHighlight: 'none',
    occurrencesHighlight: false,
    selectionHighlight: false,
    matchBrackets: 'never',
    cursorStyle: 'line-thin',
    cursorBlinking: 'solid',
    hideCursorInOverviewRuler: true,
    overviewRulerLanes: 0
};

watch(bottom, value => {
  if (value === "console") refreshLog(active.value);
});


const scope = computed(() => Number(form.value?.type) <= 3);
const isSqlScript = computed(() => Number(form.value?.type) <= 5);
const syntaxCheckState = computed(() => {
  if (!isSqlScript.value) return { valid: true, errors: [], warnings: [] };
  const issues = runLightSqlSyntaxCheck(form.value?.content || "");
  const errors = issues.filter(item => item.severity !== "warning");
  const warnings = issues.filter(item => item.severity === "warning");
  return { valid: !errors.length, errors, warnings };
});
const syntaxCheckStatusText = computed(() => {
  if (!syntaxCheckState.value.valid) return "语法检测未通过";
  if (syntaxCheckState.value.warnings.length) return "语法检测有提示";
  return "语法检测通过";
});
const syntaxCheckTitle = computed(() => {
  if (syntaxCheckState.value.valid && !syntaxCheckState.value.warnings.length) {
    return "语法检测通过";
  }
  const issues = syntaxCheckState.value.errors.length
    ? syntaxCheckState.value.errors
    : syntaxCheckState.value.warnings;
  return issues
    .slice(0, 3)
    .map(item => `第${item.line}行：${item.message}`)
    .join("\n");
});
const syntaxCheckIcon = computed(() =>
  syntaxCheckState.value.valid ? syntaxPassedIcon : syntaxFailedIcon
);
const templateReadOnlyMessage = { value: "当前模板不可编辑" };
function editorConfig(tab) {
  return { ...tab.config, value: tab.form.content || "", glyphMargin: Number(tab.form.type) <= 5,
    readOnlyMessage: templateReadOnlyMessage };
}
function onEditorReady(instance, monaco, tab, index) {
  instance.onDidFocusEditorText(() => focusPane(index));
  if (Number(tab.form.type) <= 5) {
    bindStatementRun(instance, monaco, async sql => {
      focusPane(index);
      await nextTick();
      if (active.value === tab) run(undefined, sql);
    });
  }
}
let readOnlyWarningVisible = false;
function handleReadonlyAttempt() {
  if (!templateReadOnly.value || readOnlyWarningVisible) return;
  readOnlyWarningVisible = true;
  proxy.$modal.msgWarning("当前模板已启用，暂不支持修改模板脚本；如需调整，请先禁用。");
  window.setTimeout(() => {
    readOnlyWarningVisible = false;
  }, 2500);
}
const path = computed(() => {
  const parts = [form.value.name || "新建模板"];
  const byId = new Map(categories.value.map(cat => [String(cat.id), cat]));
  let cat = byId.get(String(form.value.catId));
  while (cat) {
    parts.unshift(cat.name);
    byId.delete(String(cat.id));
    cat = byId.get(String(cat.parentId));
  }
  return parts.join(" > ");
});

async function loadResources() {
  const projectCode = user.projectCode;
  const [cats, templates] = await Promise.all([
    listAttTaskCat({ projectId: user.projectId, projectCode, validFlag: true }),
    listTemplates({ projectCode, pageNum: 1, pageSize: -1 }),
  ]);
  if (projectCode !== user.projectCode) return [];
  categories.value = cats.data;
  tree.value = proxy.handleTree(cats.data.map(cat => ({ ...cat })), "id", "parentId");
  const folders = cats.data.map(({ id, parentId, name }) => ({ id, parentId, name, children: [] }));
  const roots = proxy.handleTree(folders, "id", "parentId");
  const byId = new Map(folders.map(cat => [String(cat.id), cat]));
  for (const { id, name, catId, type, validFlag } of templates.data.rows) {
    const folder = byId.get(String(catId));
    const children = folder ? (folder.children ||= []) : roots;
    children.push({ id, name, type: "3", ...templateNode({ type, validFlag }) });
  }
  return roots;
}

function payload(tab) {
  const { id, projectCode, catId, catCode, type, name, description, content, ownerUserId, contactNumber } = tab.form;
  return { id, projectCode, catId, catCode, type, name, description, content, ownerUserId, contactNumber, parameters: JSON.stringify(templateParams(tab)) };
}
function dirty(tab) {
  return JSON.stringify(payload(tab)) !== tab.saved;
}

const tabMenu = [
  { key: "debug", label: "调试一次", icon: debugIcon },
  { key: "save", label: "保存模板", icon: saveIcon, edit: true },
  { key: "copy", label: "复制模板" },
  { key: "config", label: "配置", icon: taskConfigIcon, divided: true, edit: true },
  { key: "rename", label: "重命名", icon: renameIcon, edit: true },
  { key: "right", label: "向右拆分", icon: splitRightIcon, divided: true },
  { key: "down", label: "向下拆分", icon: splitDownIcon },
  { key: "close", label: "关闭标签页", icon: closeTabIcon, divided: true },
  { key: "others", label: "关闭其他标签页", icon: closeOtherTabsIcon },
  { key: "all", label: "关闭所有标签页", icon: closeTabIcon },
];
async function tabCommand(command, tab, group) {
  if (saving.value) return;
  if (group) {
    if (command === "close") return closeSplitTab(tab, group);
    if (command === "all") return closeSplit(group);
    if (command === "others") {
      splitTabs[group] = [tab];
      return switchTo(tab, group);
    }
  }
  if (command === "close") return closeTab(tab);
  if (command === "all") return closeAll();
  if (command === "others") {
    const others = tabs.value.filter(item => item !== tab);
    if (others.some(item => item.run && !item.run.finished)) return proxy.$modal.msgWarning("请先停止其他标签页的调试");
    if (others.some(dirty) && !await confirmLeave()) return;
    resetPanes();
    tabs.value = [tab];
    return switchTo(tab, 0);
  }
  if (command === "copy") return createDialog.value.openCopy(payload(tab));
  if (command === "right" || command === "down") {
    return switchTo(tab, command === "right" ? 1 : group % 2 + 2);
  }
  switchTo(tab, group);
  await nextTick();
  if (active.value !== tab) return;
  if (command === "debug") return run(undefined, tab.form.content || "");
  if (command === "config") {
    if (!tab.form.validFlag) createDialog.value.openEdit(tab.form, JSON.parse(tab.saved));
    return;
  }
  if (command === "save") return save();
  if (command === "rename") {
    const name = await ElMessageBox.prompt("", "重命名", {
      inputValue: tab.form.name, inputPlaceholder: "请输入模板名称",
      inputValidator: value => !!value?.trim() || "请输入模板名称",
    }).then(({ value }) => value.trim(), () => null);
    if (name && active.value === tab && name !== tab.form.name) {
      const saved = JSON.parse(tab.saved);
      if (name !== saved.name) await persist(tab, { ...saved, name });
      tab.form.name = name;
    }
  }
}
function focusPane(index) {
  const tab = panes[index];
  if (!tab) return;
  paneIndex.value = index;
  activate(tab);
}
function closeSplitTab(tab, group) {
  const list = splitTabs[group];
  const index = list.indexOf(tab);
  if (index < 0) return;
  list.splice(index, 1);
  if (!list.length) return closeSplit(group);
  if (panes[group] === tab) {
    panes[group] = list[Math.max(0, index - 1)];
    if (paneIndex.value === group) focusPane(group);
  }
}

function closeSplit(group) {
  splitTabs[group] = [];
  panes[group] = null;
  if (group === 1) {
    splitTabs[3] = [];
    panes[3] = null;
  }
  if (!panes[paneIndex.value]) focusPane(group === 3 ? 1 : 0);
}

function resetPanes() {
  panes.length = 0;
  for (const list of splitTabs) list.length = 0;
  paneIndex.value = 0;
}

function switchTo(tab, group = paneIndex.value) {
  if (group && !splitTabs[group].includes(tab)) splitTabs[group].push(tab);
  panes[group] = tab;
  focusPane(group);
}
function activate(tab) {
  if (tab === active.value) return;
  bottom.value = null;
  if (active.value && runtime.value) {
    const { datasourceId, datasources, typaCode } = runtime.value.form;
    active.value.runtime.data.taskDefinitionList = [{ taskParams: { datasourceId, datasources, typaCode, ...runOptions() } }];
  }
  active.value = tab;
  panel.value = "base";
  panelVisible.value = false;
}

function createTab(data, key) {
  const localParams = JSON.parse(data.parameters || "[]").map(({ name, type, value }) => ({
    prop: name, type: !type || type === "自定义参数" ? "VARCHAR" : type, value, direct: "IN",
  }));
  const tab = reactive({ key, version: 0, form: data, localParams,
    config: { minimap: { enabled: false } }, runtime: { type: "attrConfig", data: { id: key, taskDefinitionList: [{ taskParams: {} }], draftJson: JSON.stringify({ datasourceType: data.type }) } } });
  tab.saved = JSON.stringify(payload(tab));
  return tab;
}
function addTab(data, key) {
  const tab = createTab(data, key);
  tabs.value.push(tab);
  switchTo(tab);
}

const createDialog = ref();
function onCreated(id) {
  resources.value.refreshTree();
  openTemplate(id);
}

function onUpdated({ id, catId, catCode, name, ownerUserId, contactNumber, description }) {
  const tab = tabs.value.find(item => item.form.id === id);
  if (tab) {
    const fields = { catId, catCode, name, ownerUserId, contactNumber, description };
    Object.assign(tab.form, fields);
    tab.saved = JSON.stringify({ ...JSON.parse(tab.saved), ...fields });
  }
  resources.value.refreshTree();
}

async function openTemplate(id) {
  const existing = tabs.value.find(tab => String(tab.form.id) === String(id));
  if (existing) return switchTo(existing);
  const code = user.projectCode;
  loading.value = true;
  try {
    const { data } = await getTemplate(id, code);
    if (data && code === user.projectCode && projectReady.value) addTab(data, String(id));
  } finally {
    loading.value = false;
  }
}

watch(() => [route.fullPath, user.projectCode], () => {
  debugVisible.value = false;
  if (route.path !== "/dpp/scriptTemplate/edit") return;
  if (!projectReady.value) {
    tabs.value = [];
    resetPanes();
    active.value = null;
    return;
  }
  if (route.query.id) openTemplate(route.query.id);
}, { immediate: true });

function openNode(node) {
  if (node.nodeType === "DEV_TASK") openTemplate(node.id);
  if (node.nodeType === "TABLE" && scope.value) editor().insertText(node.tableName);
}

const panelTools = [
  { key: "base", label: "属性", icon: "Document" },
  { key: "params", label: "配置", icon: "Operation" },
];
function togglePanel(name) {
  if (panelVisible.value && panel.value === name) panelVisible.value = false;
  else openPanel(name);
}
function openPanel(name) {
  panel.value = name;
  panelVisible.value = true;
}
function toggleMap() {
  const map = active.value.config.minimap;
  map.enabled = !map.enabled;
  editor().setMinimapEnabled(map.enabled);
}

function changeCategory(id) {
  form.value.catCode = categories.value.find(item => String(item.id) === String(id))?.code;
}

function handleOwnerChange(id) {
  const owner = userList.value.find(item => String(item.userId) === String(id));
  form.value.contactNumber = owner?.phonenumber || "";
}

async function save() {
  const tab = active.value;
  if (!tab || saving.value || debugVisible.value || createDialog.value?.visible) return;
  if (tab.form.validFlag) {
    return proxy.$modal.msgWarning("启用中的模板不可修改，请先禁用");
  }
  if ((tab.form.description || "").length > 256) {
    openPanel("base");
    return proxy.$modal.msgWarning("模板描述不能超过256个字符");
  }
  if (!tab.form.catId || !tab.form.name?.trim()) {
    openPanel("base");
    return proxy.$modal.msgWarning(!tab.form.catId ? "请选择任务类目" : "请输入模板名称");
  }
  return persist(tab, payload(tab));
}

async function persist(tab, data) {
  saving.value = true;
  try {
    await saveTemplate(data);
    if (!tabs.value.includes(tab)) return;
    tab.saved = JSON.stringify(data);
    proxy.$modal.msgSuccess("保存成功");
    resources.value.refreshTree();
  } finally {
    saving.value = false;
  }
}

function selectedCode() {
  return editor()?.getEditorSelectedOrAll() ?? form.value.content;
}
function openDebugParams() {
  debugParams.value = templateParams(active.value);
  debugCode.value = selectedCode();
  debugVisible.value = true;
}
async function clearCode() {
  const tab = active.value;
  if (!tab.form.content || templateReadOnly.value) return;
  if (await proxy.$modal.confirm("确定清空当前模板的全部代码吗？").then(() => true, () => false)) {
    tab.form.content = "";
  }
}
function restoreSaved() {
  const tab = active.value;
  const restored = createTab({ ...tab.form, ...JSON.parse(tab.saved) }, tab.key);
  tab.form = restored.form;
  tab.localParams = restored.localParams;
  tab.runtime = restored.runtime;
  tab.result = null;
  tab.version++;
  bottom.value = null;
}
const databaseOptions = ref([]);
const databaseLoading = ref(false);
let databaseRequest = 0;

watch([runtime, () => runtime.value?.form.datasourceId], ([editor, id], [previous, oldId]) => {
  if (editor && editor === previous && id !== oldId) editor.form.dbName = undefined;
  databaseRequest++;
  databaseOptions.value = [];
  databaseLoading.value = false;
}, { flush: "post" });

async function loadDatabases(visible) {
  const id = runtime.value?.form.datasourceId;
  if (!visible || !id || databaseLoading.value) return;
  const request = ++databaseRequest;
  databaseLoading.value = true;
  databaseOptions.value = [];
  try {
    const res = await getRealtimeMcTaskScopeList(id);
    if (request !== databaseRequest) return;
    databaseOptions.value = [...new Set((res.data || []).map(row => row.dbName).filter(Boolean))];
  } finally {
    if (request === databaseRequest) databaseLoading.value = false;
  }
}

const database = computed(() => {
  const source = runtime.value?.form.datasources;
  if (!runtime.value?.form.datasourceId) return "";
  if (source?.dbname) return source.dbname;
  let config = source?.datasourceConfig;
  if (typeof config === "string") {
    try { config = JSON.parse(config); } catch { config = null; }
  }
  return config?.database || config?.sid || "连接默认库";
});

function resolveCode(code, params = templateParams(active.value)) {
  if (scope.value && !runtime.value?.form.datasourceId) {
    proxy.$modal.msgWarning("请选择数据源");
    return;
  }
  if (!code?.trim()) {
    proxy.$modal.msgWarning("请输入脚本内容");
    return;
  }
  const result = resolveParamText(code, { taskParams: params });
  if (result.unresolved.length) {
    openPanel("params");
    proxy.$modal.msgWarning("未定义参数：" + result.unresolved.join("、"));
    return;
  }
  return result.text;
}

async function queryTemplate(tab, index) {
  focusPane(index);
  await nextTick();
  if (active.value !== tab || !scope.value || loading.value || running.value) return;
  const sql = resolveCode(selectedCode());
  if (!sql) return;
  const query = { id: runtime.value.form.datasourceId, dbName: runtime.value.form.dbName, sqlText: encrypt(sql), pageNum: 1, pageSize: 20 };
  loading.value = true;
  try {
    const res = await executeSqlQuery(query);
    if (Number(res.code) !== 200) return proxy.$modal.msgWarning(res.msg || "查询失败");
    tab.result = { ...res.data, ...query };
    if (active.value === tab) bottom.value = "result";
  } finally {
    loading.value = false;
  }
}

function runOptions() {
  const config = runtime.value?.form || {};
  const options = {};
  for (const key of ["dbName", "driverCores", "driverMemory", "numExecutors", "executorMemory",
    "executorCores", "yarnQueue", "jobManagerMemory", "taskManagerMemory", "slot", "taskManager", "parallelism"]) {
    options[key] = config[key];
  }
  return options;
}

async function run(params, code = selectedCode()) {
  if (running.value) return;
  const tab = active.value;
  const content = resolveCode(code, params);
  if (!content) return;
  const options = runOptions();
  const statements = scope.value
    ? splitSqlStatements(content).map(item => item.sql) : [content];
  const sql = statements.pop();
  if (!sql) return proxy.$modal.msgWarning("请输入有效脚本");
  if (scope.value) options.sqlType = /^(select|show|desc|describe|explain|with)\b/i.test(stripComments(sql).trim()) ? "0" : "1";
  debugVisible.value = false;
  bottom.value = "console";
  tab.run = { message: "正在提交单次运行…" };
  try {
    const { data } = await runTemplate({ projectCode: tab.form.projectCode, type: tab.form.type,
      content: encrypt(sql), preStatements: statements.length ? encrypt(JSON.stringify(statements)) : undefined,
      datasourceId: runtime.value?.form.datasourceId || undefined, options });
    tab.run.id = data;
    if (tab.run.stopping) stop(tab);
    poll(tab);
  } catch {
    tab.run = { finished: true, message: "提交失败，请检查运行配置" };
  }
}

async function refreshLog(tab) {
  const record = tab?.run;
  if (!record?.instanceId || record.loadingLog || record.finalLog || active.value !== tab || bottom.value !== "console") return;
  const finished = record.finished;
  record.loadingLog = true;
  try {
    const { data } = await getTemplateRunLog(tab.form.projectCode, record.id);
    if (data?.trim() && (finished || data.length >= (record.log?.length || 0))) {
      record.log = data;
      record.finalLog = finished;
    }
    record.logError = "";
  } catch {
    record.logError = "执行日志暂不可用";
  } finally {
    record.loadingLog = false;
    if (!finished && record.finished && tab.run === record) refreshLog(tab);
  }
}

async function poll(tab) {
  const record = tab.run;
  if (!tabs.value.includes(tab) || !record.id || record.finished) return;
  record.retry = false;
  try {
    const { data } = await getTemplateRun(tab.form.projectCode, record.id);
    Object.assign(record, data);
    refreshLog(tab);
    if (!record.finished && tabs.value.includes(tab)) record.timer = setTimeout(() => poll(tab), 3000);
  } catch {
    record.message = "获取运行状态失败";
    record.retry = true;
  }
}

async function stop(tab = active.value) {
  const record = tab.run;
  record.stopping = true;
  record.message = "正在停止…";
  if (!record.id) return;
  try {
    await stopTemplateRun(tab.form.projectCode, record.id);
    if (!record.finished) record.message = "正在停止…";
  } catch {
    record.stopping = false;
    record.message = "停止失败，请重试";
  }
}

onBeforeUnmount(() => {
  tabs.value.forEach(tab => clearTimeout(tab.run?.timer));
  tabs.value = [];
});

function formatCode() {
  try {
    form.value.content = format(form.value.content, { paramTypes: { custom: [{ regex: "\\$\\{\\w+\\}" }] } });
  } catch {
    proxy.$modal.msgWarning("当前 SQL 无法格式化");
  }
}

function confirmLeave() {
  return proxy.$modal.confirm("模板尚未保存，确定离开吗？").then(() => true, () => false);
}
async function closeTab(tab) {
  if (saving.value) return;
  if (tab.run && !tab.run.finished) return proxy.$modal.msgWarning("请先停止运行");
  if (tabs.value.length === 1) return closeAll();
  if (dirty(tab) && !await confirmLeave()) return;
  const index = tabs.value.indexOf(tab);
  tabs.value.splice(index, 1);
  if (panes[0] === tab) switchTo(tabs.value[Math.max(0, index - 1)], 0);
  for (const group of [3, 2, 1]) closeSplitTab(tab, group);
}
onBeforeRouteLeave(() => {
  if (tabs.value.some(tab => tab.run && !tab.run.finished)) {
    return proxy.$modal.confirm("离开后任务仍会在调度端执行，未保存内容将丢失，确定离开吗？").then(() => true, () => false);
  }
  return tabs.value.some(dirty) ? confirmLeave() : true;
});
async function closeAll() {
  if (await back()) return;
  tabs.value.forEach(tab => clearTimeout(tab.run?.timer));
  tabs.value = [];
  resetPanes();
  active.value = null;
}
function back() {
  return router.push("/dpp/developTask/developScriptTemplates");
}
</script>

<style scoped lang="scss">

.app-container { height: calc(87vh - 7px); min-height: 400px; }
.workspace {
  position: relative;
  --divider: 1px solid #e6eaf2;
  display: flex;
  height: 100%;
  overflow: hidden;
  background: var(--qt-surface-background);
}
.tree-toolbar-action {
  width: 28px;
  height: 28px;
  padding: 0;
  border: 1px solid var(--el-color-primary);
  border-radius: var(--qt-radius-small);
  background: rgba(var(--qt-primary-rgb), 0.1);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;

  img {
    width: 16px;
    height: 16px;
    object-fit: contain;
  }

  &:hover,
  &.active {
    background: var(--el-color-primary);
    border-color: var(--el-color-primary);

    img {
      filter: brightness(0) invert(1);
    }
  }
}
.resource-pane-titlebar {
  height: 33px;
  display: flex;
  align-items: center;
  padding: 0 7px;
  box-sizing: border-box;
  user-select: none;
}

.resource-pane-titlebar-space {
  flex: 1 1 auto;
  min-width: 0;
}

.resource-pane-window-actions {
  flex: 0 0 auto;
  min-width: 38px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0;
}

.resource-pane-window-button {
  width: 28px;
  height: 28px;
  padding: 0;
  border: 0;
  border-radius: var(--qt-radius-small);
  background: transparent;
  color: #8b95a5;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;

  &:hover,
  &:active,
  &:focus-visible {
    background: transparent;
    outline: none;

    img {
      filter: brightness(0) saturate(100%) invert(35%) sepia(96%)
        saturate(2263%) hue-rotate(216deg) brightness(100%) contrast(94%);
    }

    .el-icon {
      color: var(--el-color-primary);
    }
  }

  img {
    width: 15px;
    height: 15px;
    object-fit: contain;
    filter: brightness(0) saturate(100%) invert(61%) sepia(10%) saturate(506%)
      hue-rotate(178deg) brightness(94%) contrast(89%);
  }

  .el-icon {
    width: 15px;
    height: 15px;
    font-size: 15px;
    color: #8b95a5;
  }
}
.panes { display: flex; flex: 1; min-width: 0; min-height: 0; }
.tab-tracks { display: flex; min-width: 0; flex: none; }
.tab-track { min-width: 0; flex: none; }
.tab-track:last-child { flex: 1; }
.tab-track + .tab-track { border-left: 1px solid #d8dee9; }
.editor-column { display: flex; flex-direction: column; flex: 1; min-width: 0; min-height: 0; }
.split-resize-bar {
  position: relative;
  z-index: 2;
  touch-action: none;
  user-select: none;
  &.split-right {
    flex: 0 0 1px;
    background: #d8dee9;
    cursor: col-resize;
    &::after { content: ""; position: absolute; inset: 0 -3px; }
    &:hover { background: #aeb8c8; }
  }
  &.split-down {
    flex: 0 0 6px;
    box-sizing: border-box;
    border-block: var(--divider);
    background: #f4f6fa;
    cursor: row-resize;
    &:hover { background: rgba(var(--qt-primary-rgb), 0.1); }
  }
}
.editor { display: flex; flex-direction: column; overflow: hidden; isolation: isolate; }
.editor > .tabs { border-bottom: var(--divider); }
.editor :deep(.template-run-glyph) {
  cursor: pointer;
  opacity: .28;
  &:hover, &.is-current { opacity: 1; }
  &::before {
    content: "▶";
    display: block;
    margin: auto;
    width: 14px;
    line-height: 14px;
    text-align: center;
    font-size: 10px;
    border-radius: 3px;
    color: var(--el-color-white);
    background: var(--el-color-primary);
  }
}
main, .body, .editor { flex: 1; min-width: 0; min-height: 0; }
main {
  --develop-left-toolbar-divider: 54px;
  display: flex;
  position: relative;
  flex-direction: column;
  box-sizing: border-box;
  padding-bottom: 28px;
  border-left: var(--divider);
}
.tabs {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  overflow-x: auto;
  white-space: nowrap;
}
.tabs { min-height: var(--qt-control-height); }
.tabs .tab-menu { flex: 0 0 188px; min-width: 0; }
.tabs > .el-dropdown:not(.tab-menu) { margin: 0 10px; }
:global(.script-template-tab-menu .el-dropdown-menu__item img) {
  filter: brightness(0) saturate(100%);
}
:global(.script-template-tab-menu .el-dropdown-menu__item.is-disabled img) {
  opacity: 0.447059;
}
.script-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 0 8px 0 12px;
  flex: 1;
  min-width: 0;
  height: var(--qt-control-height);
  font-size: var(--qt-font-size-base);
  border-right: var(--divider);
  border-top: 2px solid transparent;
  background: #f4f6fa;
  cursor: pointer;
  &.active { background: var(--qt-surface-background); color: var(--el-color-primary); border-top-color: currentColor; }
  img { width: 14px; }
  i { flex: 0 0 7px; height: 7px; border-radius: 50%; background: var(--el-color-info); }
  i.enabled { background: var(--el-color-success); }
}
.script-tab span { flex: 1; overflow: hidden; text-overflow: ellipsis; }
.job-action-sep {
  flex: 0 0 1px;
  width: 1px;
  height: 14px;
  background: var(--qt-border-color);
}
.task-action-row {
  height: 32px;
  padding: 0 var(--qt-space-2);
  border-top: 1px solid var(--develop-divider-color);
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: var(--qt-space-4);
  overflow-x: auto;
  overflow-y: hidden;
  scrollbar-width: none;
  &::-webkit-scrollbar { display: none; }
  white-space: nowrap;
  font-size: 13px;
  &.has-datasource {
    height: 48px;
    padding: 0 var(--qt-space-3);
    border-top-color: var(--qt-border-color);
  }
  .source-field {
    flex: none;
    display: flex;
    align-items: center;
    gap: var(--qt-space-2);
    color: var(--qt-text-regular);
    font-size: var(--qt-font-size-base);
  }
  .connection { width: 240px; }
  .database { width: 155px; }
  .task-action-button { flex: none; }
  box-sizing: border-box;
}

.task-action-button {
  height: var(--qt-control-height);
  padding: 0;
  border: 0;
  background: transparent;
  color: #000;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--qt-space-2);
  font-size: 13px;
  line-height: 16px;
  font-family: inherit;
  white-space: nowrap;
  cursor: pointer;

  &:focus,
  &:focus-visible,
  &:active {
    outline: none;
    box-shadow: none;
  }

  img {
    width: var(--task-action-icon-size);
    height: var(--task-action-icon-size);
    flex: 0 0 var(--task-action-icon-size);
    display: block;
    object-fit: contain;
    transform: scale(var(--task-action-icon-scale));
    transform-origin: center;
    filter: brightness(0) saturate(100%);
  }

  .task-action-icon {
    width: var(--task-action-icon-size);
    height: var(--task-action-icon-size);
    flex: 0 0 var(--task-action-icon-size);
    color: currentColor;
    font-size: var(--task-action-icon-size);
    transform: scale(var(--task-action-icon-scale));
    transform-origin: center;
  }

  span {
    display: inline-flex;
    align-items: center;
    height: 16px;
    line-height: 16px;
  }

  &:hover {
    color: var(--el-color-primary);

    img {
      filter: brightness(0) saturate(100%) invert(42%) sepia(98%)
        saturate(2922%) hue-rotate(207deg) brightness(100%) contrast(95%);
    }
  }

  &.disabled {
    color: rgba(0, 0, 0, 0.447059);
    cursor: not-allowed;

    img {
      filter: brightness(0) saturate(100%);
      opacity: 0.447059;
    }
  }
}

.toolbar {
  --develop-divider-color: #e6eaf2;
  flex: none;
  overflow-x: auto;
  border-bottom: var(--divider);
}
.bottom-console-overlay {
  position: absolute;
  left: calc(var(--develop-left-toolbar-divider) - var(--develop-left-width));
  right: 0;
  bottom: 28px;
  height: 0;
  z-index: 1999;
  :deep(.console), .run-log { box-shadow: 0 -2px 8px rgba(128, 145, 165, 0.12); }
}
.run-log {
  position: absolute;
  inset: auto 0 0;
  background: var(--qt-surface-background);
  border-top: 1px solid rgba(0, 0, 0, 0.06);
  box-sizing: border-box;
  .resize { position: absolute; top: -5px; width: 100%; height: 10px; cursor: row-resize; touch-action: none; }
  header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 40px;
    padding: 0 var(--qt-space-5);
    background: #f9f9f9;
    border-bottom: 1px solid rgb(147 147 147 / 6%);
    font-size: 16px;
    font-weight: var(--qt-font-weight-medium);
    color: var(--qt-text-primary);
    span { display: flex; align-items: center; }
    span::before {
      content: "";
      width: var(--qt-title-marker-width);
      height: var(--qt-title-marker-height);
      border-radius: var(--qt-title-marker-radius);
      background: var(--qt-title-marker-color);
      margin-right: var(--qt-title-marker-gap);
    }
  }
  .log-content { height: calc(100% - 40px); padding: 15px var(--qt-space-5); box-sizing: border-box; }
  .empty-log {
    display: flex; flex-direction: column; align-items: center; justify-content: center; height: 100%;
    color: var(--qt-text-secondary); font-size: var(--qt-font-size-base);
    .empty-bg-image { width: min(214px, 35%); max-height: calc(100% - 28px); }
  }
}
.body { display: flex; position: relative; }
.right-panel-resize {
  position: absolute;
  top: 0;
  left: -5px;
  width: 10px;
  height: 100%;
  cursor: col-resize;
  touch-action: none;
  user-select: none;
  z-index: 6;
  &:hover, &:active {
    background: linear-gradient(var(--el-color-primary), var(--el-color-primary)) center / 2px 100% no-repeat;
  }
}
aside {
  position: relative;
  flex: none;
  display: flex;
  flex-direction: column;
  max-width: 85%;
  box-sizing: border-box;
  border-left: var(--divider);
  background: var(--qt-surface-background);
  .panel-base { overflow: auto; }
  .panel-header {
    flex: 0 0 42px;
    justify-content: space-between;
    padding: 0 var(--qt-space-3) 0 10px;
    border-bottom: 1px solid #edf0f6;
    box-sizing: border-box;
    .h2-title {
      color: var(--el-color-primary);
      font-size: 15px;
      font-weight: 600;
      line-height: 20px;
    }
    .el-button { width: 28px; height: 28px; color: #8b95a5; }
  }
  > .configView {
    flex: 1;
    min-height: 0;
    background-color: inherit;
    :deep(.container-content) { background-color: inherit; }
    :deep(.el-form-item .el-input__inner) { font-size: 13px; }
  }
  :deep(.container-content > .el-form) {
    display: flex;
    flex-direction: column;
    height: 100%;
  }
  .column-form {
    padding: 10px 16px 10px 10px;
    --column-form-row-gap: 14px;
    --el-component-size: 26px;
    --el-font-size-base: 13px;
    :deep(.el-form-item__label) {
      padding-right: var(--qt-space-2);
      height: 26px;
      color: var(--qt-text-regular);
      font-family: var(--qt-font-family);
      font-weight: var(--qt-font-weight-regular);
    }
    :deep(.el-input__inner), :deep(.el-select__placeholder), :deep(.el-select__selected-item) {
      height: 15px;
      font-size: 13px;
      line-height: 15px;
    }
    :deep(.el-form-item__label), :deep(.el-form-item__content) {
      min-height: 26px;
      line-height: 26px;
      font-size: 13px;
    }
    :deep(.el-input__wrapper), :deep(.el-select__wrapper) {
      min-height: 26px;
      height: 26px;
      font-size: 13px;
    }
  }
}
.rail {
  flex: 0 0 50px;
  box-sizing: border-box;
  border-left: var(--divider);
  padding: 10px;
  .tree-toolbar-action {
    display: flex;
    width: 30px;
    height: 30px;
    margin-bottom: 15px;
    font-size: 14px;
    color: var(--el-color-primary);
    &:hover, &.active { color: var(--qt-text-inverse); }
  }
}
footer {
  position: absolute;
  left: calc(0px - var(--develop-left-width));
  right: 0;
  bottom: 0;
  z-index: 2000;
  width: auto;
  height: 28px;
  box-sizing: border-box;
  background: rgba(250, 250, 250, 1);
  border-top: var(--divider);
  color: var(--qt-text-regular);
  font-size: 12px;
  line-height: 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  overflow: hidden;
  white-space: nowrap;
}
.status-path {
  flex: 1 1 260px;
  min-width: 0;
  max-width: 42%;
  padding: 0 14px 0 var(--qt-space-2);
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  overflow: hidden;

  img { width: 14px; height: 14px; object-fit: contain; flex-shrink: 0; }
  span { min-width: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
}
.status-meta {
  flex: 0 1 auto;
  min-width: 0;
  height: 100%;
  display: flex;
  align-items: center;
  white-space: nowrap;
  overflow: hidden;

  > span {
    flex: 0 0 auto;
    height: 16px;
    padding: 0 14px;
    border-left: 1px solid #e6eaf2;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    line-height: 16px;
  }
}
.status-syntax img {
  width: 15px;
  height: 15px;
  object-fit: contain;
  flex-shrink: 0;
}
.status-edit-state img {
  width: 13px;
  height: 13px;
  flex: 0 0 13px;
  object-fit: contain;
}
@media (max-width: 1300px) {
  aside { position: absolute; right: 50px; inset-block: 0; z-index: 3; }
}
</style>
