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
  <div
    class="app-container"
    ref="app-container"
    v-loading="loading"
    style="overflow: hidden !important"
  >
    <div
      class="sql-row"
      :style="{
        '--develop-left-width': `${isResourcePaneFloating ? 54 : leftWidth}px`,
      }"
    >
      <div
        ref="resourcePaneShellRef"
        class="resource-pane-shell"
        :class="{ 'is-floating': isResourcePaneFloating }"
      >
        <DevelopResourceTree
          ref="resourceTreeRef"
          :api="categoryApi"
          :process-type="treeProcessType"
          :extraParams="{
            projectCode: userStore.projectCode,
            projectId: userStore.projectId,
          }"
          :left-width="isResourcePaneFloating ? 54 : leftWidth"
          :fit-to-qt-wrap="false"
          height="100%"
          :show-bottom-toolbar="!route.query.info"
          :show-resize-bar="!isResourcePaneFloating"
          :panel-floating="isResourcePaneFloating"
          :panel-style="resourcePaneFloatingPanelStyle"
          :recent-tabs="recentTaskTabs"
          :allow-debug="!route.query.info && !debugPending"
          :allow-sql-insert="!isPython"
          :placeholder="'请输入数据开发或数据查询信息'"
          @node-click="handleResourceNodeClick"
          @node-menu-command="handleResourceNodeMenuCommand"
          @category-change="getDeptTree"
          @clear-bottom-toolbar="closeConsoleDialog"
          @update:leftWidth="leftWidth = $event"
          @update:left-width="leftWidth = $event"
        >
          <template #header-toolbar>
            <div
              class="resource-pane-titlebar"
              @mousedown="startResourcePaneDrag"
            >
              <div class="resource-pane-titlebar-space"></div>
              <div class="resource-pane-window-actions" @mousedown.stop>
                <el-tooltip
                  content="定位"
                  placement="bottom"
                  popper-class="category-toolbar-tooltip"
                >
                  <button
                    class="resource-pane-window-button"
                    type="button"
                    @click="locateCurrentTaskInTree"
                  >
                    <img :src="locateCurrentTabIcon" alt="" />
                  </button>
                </el-tooltip>
                <el-tooltip
                  v-if="isResourcePaneFloating"
                  content="左侧停靠"
                  placement="bottom"
                  popper-class="category-toolbar-tooltip"
                >
                  <button
                    class="resource-pane-window-button"
                    type="button"
                    @click="dockResourcePane"
                  >
                    <img :src="dockLeftIcon" alt="" />
                  </button>
                </el-tooltip>
                <el-tooltip
                  content="最小化"
                  placement="bottom"
                  popper-class="category-toolbar-tooltip"
                >
                  <button
                    class="resource-pane-window-button"
                    type="button"
                    @click="minimizeResourcePane"
                  >
                    <el-icon><Minus /></el-icon>
                  </button>
                </el-tooltip>
              </div>
            </div>
          </template>
          <template #bottom-toolbar>
            <el-tooltip
              v-for="item in filteredIconList"
              :key="item.type"
              :content="item.name"
              placement="right"
              popper-class="category-toolbar-tooltip"
            >
              <button
                class="tree-toolbar-action"
                :class="{ active: activeValue.name == item.name }"
                type="button"
                @click="handleIcon(item)"
              >
                <img :src="item.iconImg" alt="" />
              </button>
            </el-tooltip>
          </template>
        </DevelopResourceTree>
      </div>
      <div class="workspace-main">
        <div class="task-top-card">
          <div
            class="task-tabs-row"
            :class="{
              'has-overflow': hasTaskTabOverflow,
              'has-right-split':
                splitPane.visible && splitPane.direction === 'right',
            }"
            :style="taskTabsRowStyle"
          >
            <div
              class="task-tabs-primary-track"
              :style="primaryTabTrackStyle"
              @wheel.prevent="handleTaskTrackWheel($event, 'primary')"
            >
              <div
                class="task-tabs-viewport"
                ref="taskTabsViewport"
                :style="taskTabsViewportStyle"
                @wheel.prevent.stop="handleTaskTabsWheel"
              >
                <div class="task-tabs-list" ref="taskTabsList">
                  <div
                    v-for="tab in taskTabs"
                    :key="tab.id"
                    class="task-tab"
                    :class="{
                      active: tab.id === activeTaskTabId,
                      dragging: tab.id === draggingTaskTabId,
                    }"
                    :title="tab.name || '数据开发任务'"
                    :data-tab-id="tab.id"
                    :style="taskTabStyle"
                    draggable="true"
                    @click="switchTaskTab(tab)"
                    @dragstart="handleTaskTabDragStart($event, tab)"
                    @dragover.prevent
                    @drop.prevent="handleTaskTabDrop(tab)"
                    @dragend="handleTaskTabDragEnd"
                    @contextmenu.prevent.stop="
                      openTaskTabContextMenu($event, tab, 'primary')
                    "
                  >
                    <span
                      class="required-dot"
                      v-if="tab.id === activeTaskTabId && hasUnsavedChanges"
                      >*</span
                    >
                    <img :src="getDevelopTaskIcon(tab)" alt="" />
                    <span class="task-tab-name">{{
                      tab.name || "数据开发任务"
                    }}</span>
                    <span
                      class="task-status-dot"
                      :class="{ 'is-online': isTaskOnline(tab) }"
                      :title="isTaskOnline(tab) ? '已上线' : '未上线'"
                    ></span>
                    <button
                      class="task-tab-close"
                      type="button"
                      title="关闭"
                      @click.stop="closeTaskTab(tab)"
                    >
                      ×
                    </button>
                  </div>
                </div>
              </div>
              <button
                class="task-tab-add"
                type="button"
                title="新增任务"
                @click="handlePrimaryTaskTabAdd"
              >
                +
              </button>
              <div class="task-tab-more-wrap" v-if="hasTaskTabOverflow">
                <button
                  class="task-tab-more"
                  type="button"
                  title="已打开任务"
                  @click.stop="toggleTaskTabDropdown"
                >
                  <span></span>
                </button>
                <div class="task-tab-dropdown" v-show="taskTabDropdownVisible">
                  <button
                    v-for="tab in taskTabs"
                    :key="tab.id"
                    class="task-tab-dropdown-item"
                    :class="{ active: tab.id === activeTaskTabId }"
                    type="button"
                    :title="tab.name || '数据开发任务'"
                    @click="switchTaskTabFromDropdown(tab)"
                    @contextmenu.prevent.stop="
                      openTaskTabContextMenu($event, tab, 'primary')
                    "
                  >
                    <img :src="getDevelopTaskIcon(tab)" alt="" />
                    <span class="task-tab-name">{{
                      tab.name || "数据开发任务"
                    }}</span>
                    <span
                      class="task-status-dot"
                      :class="{ 'is-online': isTaskOnline(tab) }"
                      :title="isTaskOnline(tab) ? '已上线' : '未上线'"
                    ></span>
                    <i
                      class="task-tab-dropdown-close"
                      title="关闭"
                      @click.stop="closeTaskTabFromDropdown(tab)"
                      >×</i
                    >
                  </button>
                </div>
              </div>
            </div>
            <div
              class="task-tabs-group-separator"
              v-if="splitPane.visible && splitPane.direction === 'right'"
            ></div>
            <div
              class="task-tabs-split-track"
              v-if="splitPane.visible && splitPane.direction === 'right'"
              :style="splitTabTrackStyle"
              @wheel.prevent="handleTaskTrackWheel($event, 'split')"
            >
              <div
                class="split-tabs-viewport"
                ref="splitTabsViewport"
                :style="splitTabsViewportStyle"
                @wheel.prevent.stop="handleSplitTaskTabsWheel"
              >
                <div class="split-tabs-row" ref="splitTabsList">
                  <div
                    v-for="tab in splitTabs"
                    :key="tab.id"
                    class="split-task-tab"
                    :class="{
                      active: tab.id === splitPane.activeTabId,
                      dragging: tab.id === splitDraggingTaskTabId,
                    }"
                    :title="tab.name || '数据开发任务'"
                    :data-tab-id="tab.id"
                    :style="splitTaskTabStyle"
                    draggable="true"
                    @click.stop="switchSplitTaskTab(tab)"
                    @dragstart="handleSplitTaskTabDragStart($event, tab)"
                    @dragover.prevent
                    @drop.prevent="handleSplitTaskTabDrop(tab)"
                    @dragend="handleSplitTaskTabDragEnd"
                    @contextmenu.prevent.stop="
                      openTaskTabContextMenu($event, tab, 'split')
                    "
                  >
                    <span class="required-dot" v-if="tab.hasUnsavedChanges"
                      >*</span
                    >
                    <img :src="getDevelopTaskIcon(tab)" alt="" />
                    <span class="task-tab-name">{{
                      tab.name || "数据开发任务"
                    }}</span>
                    <span
                      class="task-status-dot"
                      :class="{ 'is-online': isTaskOnline(tab) }"
                      :title="isTaskOnline(tab) ? '已上线' : '未上线'"
                    ></span>
                    <button
                      class="task-tab-close"
                      type="button"
                      title="关闭"
                      @click.stop="closeSplitTaskTab(tab)"
                    >
                      ×
                    </button>
                  </div>
                </div>
              </div>
              <button
                class="task-tab-add"
                type="button"
                title="新增任务"
                @click="handleSplitTaskTabAdd"
              >
                +
              </button>
              <div class="task-tab-more-wrap" v-if="hasSplitTabOverflow">
                <button
                  class="task-tab-more"
                  type="button"
                  title="已打开任务"
                  @click.stop="toggleSplitTaskTabDropdown"
                >
                  <span></span>
                </button>
                <div
                  class="task-tab-dropdown split-tab-dropdown"
                  v-show="splitTaskTabDropdownVisible"
                >
                  <button
                    v-for="tab in splitTabs"
                    :key="tab.id"
                    class="task-tab-dropdown-item"
                    :class="{ active: tab.id === splitPane.activeTabId }"
                    type="button"
                    :title="tab.name || '数据开发任务'"
                    @click="switchSplitTaskTabFromDropdown(tab)"
                    @contextmenu.prevent.stop="
                      openTaskTabContextMenu($event, tab, 'split')
                    "
                  >
                    <img :src="getDevelopTaskIcon(tab)" alt="" />
                    <span class="task-tab-name">{{
                      tab.name || "数据开发任务"
                    }}</span>
                    <span
                      class="task-status-dot"
                      :class="{ 'is-online': isTaskOnline(tab) }"
                      :title="isTaskOnline(tab) ? '已上线' : '未上线'"
                    ></span>
                    <i
                      class="task-tab-dropdown-close"
                      title="关闭"
                      @click.stop="closeSplitTaskTabFromDropdown(tab)"
                      >×</i
                    >
                  </button>
                </div>
              </div>
            </div>
          </div>
          <div
            v-show="taskTabContextMenuVisible"
            class="task-tab-context-menu"
            :style="taskTabContextMenuStyle"
            @click.stop
            @contextmenu.prevent.stop
          >
            <button
              v-for="item in taskTabContextMenuItems"
              :key="item.command"
              class="task-tab-context-item"
              :class="{
                'has-separator': item.separatorBefore,
                disabled: item.disabled,
              }"
              type="button"
              :disabled="item.disabled"
              @click="handleTaskTabContextCommand(item.command)"
            >
              <img :src="item.icon" alt="" />
              <span>{{ item.label }}</span>
            </button>
          </div>
          <div class="task-action-row" :class="{ 'with-versions': isPythonScript(debugTarget?.typaCode) }" :style="taskActionRowStyle">
            <button
              v-for="item in topActionList"
              :key="item.key"
              class="task-action-button"
              :class="{ disabled: item.disabled || batchTaskNotReady }"
              :disabled="batchTaskNotReady"
              :style="{
                '--task-action-icon-size': '14px',
                '--task-action-icon-scale': item.iconScale || 1,
              }"
              type="button"
              @click="handleTopAction(item)"
            >
              <el-icon v-if="item.iconComponent" class="task-action-icon">
                <component :is="item.iconComponent" />
              </el-icon>
              <img v-else :src="item.icon" alt="" />
              <span>{{ item.label }}</span>
            </button>
          </div>
        </div>
        <div class="workspace-content">
          <div class="editor-warp">
            <div
              class="editor-con"
              ref="editorConRef"
              :style="`width: calc(100%  - ${configWidth}px);`"
            >
              <div
                class="editor-main"
                :class="{
                  'is-split': splitPane.visible,
                  'split-right': splitPane.direction === 'right',
                  'split-down': splitPane.direction === 'down',
                }"
                v-loading="taskLoading"
                ref="editorMain"
                :style="`height: calc(100% - ${consoleHeight}px);`"
              >
                <div
                  class="editor-split-pane primary-pane"
                  :style="primarySplitPaneStyle"
                  @click.capture="setActiveEditorGroup('primary')"
                >
                  <div class="editor-group-stack">
                    <div
                      class="editor-group-main"
                      :style="getEditorGroupMainStyle('primary')"
                    >
                      <Editor
                        ref="editorRef"
                        :key="isPython || currentShell ? editorLanguage(nodeData) : canQuery(nodeData)"
                        :model-value="form.sql"
                        @update:model-value="changeTextarea"
                        :style="{
                          borderBottom: activeValue.type ? 'none' : '',
                        }"
                        :readOnly="isTaskSqlReadOnly()"
                        :config="{ readOnlyMessage: taskSqlReadOnlyMessage }"
                        autoWrap="off"
                        @query="handleQuery"
                        @ready="handleEditorReady"
                        @readonly-attempt="handleReadOnlyEditorAttempt"
                        @cursor-change="handleEditorCursorChange"
                        @model-info-change="handleEditorModelInfoChange"
                        :language="editorLanguage(nodeData)"
                        :enableQuery="canQuery(nodeData)"
                      />
                    </div>
                    <div
                      v-if="downSplitPanes.primary.visible"
                      class="split-resize-bar split-resize-bar-down"
                      @mousedown.prevent.stop="
                        startGroupDownResize('primary', $event)
                      "
                    ></div>
                    <div
                      v-if="downSplitPanes.primary.visible"
                      class="editor-group-down-pane"
                      :style="getEditorGroupDownStyle('primary')"
                      @click.capture="setActiveEditorGroup('primary-down')"
                    >
                      <div
                        class="down-split-tabs-track"
                        @wheel.prevent="
                          handleDownSplitTaskTabsWheel($event, 'primary')
                        "
                      >
                        <div
                          class="down-split-tabs-viewport"
                          :ref="(el) => setDownSplitTabsViewport('primary', el)"
                          :style="getDownSplitTabsViewportStyle('primary')"
                          @wheel.prevent.stop="
                            handleDownSplitTaskTabsWheel($event, 'primary')
                          "
                        >
                          <div
                            class="split-tabs-row"
                            :ref="(el) => setDownSplitTabsList('primary', el)"
                          >
                            <div
                              v-for="tab in downSplitPanes.primary.tabs"
                              :key="tab.id"
                              class="split-task-tab"
                              :class="{
                                active:
                                  tab.id === downSplitPanes.primary.activeTabId,
                                dragging:
                                  tab.id ===
                                  getDownSplitTabUi('primary').draggingId,
                              }"
                              :title="tab.name || '数据开发任务'"
                              :data-tab-id="tab.id"
                              :style="getDownSplitTaskTabStyle('primary')"
                              draggable="true"
                              @click.stop="
                                switchDownSplitTaskTab('primary', tab)
                              "
                              @dragstart="
                                handleDownSplitTaskTabDragStart(
                                  $event,
                                  'primary',
                                  tab
                                )
                              "
                              @dragover.prevent
                              @drop.prevent="
                                handleDownSplitTaskTabDrop('primary', tab)
                              "
                              @dragend="
                                handleDownSplitTaskTabDragEnd('primary')
                              "
                              @contextmenu.prevent.stop="
                                openTaskTabContextMenu(
                                  $event,
                                  tab,
                                  'primary-down'
                                )
                              "
                            >
                              <span
                                class="required-dot"
                                v-if="tab.hasUnsavedChanges"
                                >*</span
                              >
                              <img
                                :src="getDevelopTaskIcon(tab)"
                                alt=""
                              />
                              <span class="task-tab-name">{{
                                tab.name || "数据开发任务"
                              }}</span>
                              <span
                                class="task-status-dot"
                                :class="{ 'is-online': isTaskOnline(tab) }"
                                :title="isTaskOnline(tab) ? '已上线' : '未上线'"
                              ></span>
                              <button
                                class="task-tab-close"
                                type="button"
                                title="关闭"
                                @click.stop="
                                  closeDownSplitTaskTab('primary', tab)
                                "
                              >
                                ×
                              </button>
                            </div>
                          </div>
                        </div>
                        <button
                          class="task-tab-add"
                          type="button"
                          title="新增任务"
                          @click="handleDownSplitTaskTabAdd('primary')"
                        >
                          +
                        </button>
                        <div
                          class="task-tab-more-wrap"
                          v-if="getDownSplitTabUi('primary').hasOverflow"
                        >
                          <button
                            class="task-tab-more"
                            type="button"
                            title="已打开任务"
                            @click.stop="
                              toggleDownSplitTaskTabDropdown('primary')
                            "
                          >
                            <span></span>
                          </button>
                          <div
                            class="task-tab-dropdown"
                            v-show="
                              getDownSplitTabUi('primary').dropdownVisible
                            "
                          >
                            <button
                              v-for="tab in downSplitPanes.primary.tabs"
                              :key="tab.id"
                              class="task-tab-dropdown-item"
                              :class="{
                                active:
                                  tab.id === downSplitPanes.primary.activeTabId,
                              }"
                              type="button"
                              :title="tab.name || '数据开发任务'"
                              @click="
                                switchDownSplitTaskTabFromDropdown(
                                  'primary',
                                  tab
                                )
                              "
                              @contextmenu.prevent.stop="
                                openTaskTabContextMenu(
                                  $event,
                                  tab,
                                  'primary-down'
                                )
                              "
                            >
                              <img
                                :src="getDevelopTaskIcon(tab)"
                                alt=""
                              />
                              <span class="task-tab-name">{{
                                tab.name || "数据开发任务"
                              }}</span>
                              <span
                                class="task-status-dot"
                                :class="{ 'is-online': isTaskOnline(tab) }"
                                :title="isTaskOnline(tab) ? '已上线' : '未上线'"
                              ></span>
                              <i
                                class="task-tab-dropdown-close"
                                title="关闭"
                                @click.stop="
                                  closeDownSplitTaskTabFromDropdown(
                                    'primary',
                                    tab
                                  )
                                "
                                >×</i
                              >
                            </button>
                          </div>
                        </div>
                      </div>
                      <Editor
                        v-if="getActiveDownSplitTab('primary')"
                        :ref="(el) => setDownSplitEditorRef('primary', el)"
                        :key="getDownSplitPaneKey('primary')"
                        :model-value="getDownSplitPaneSql('primary')"
                        @update:model-value="
                          changeDownSplitPaneTextarea('primary', $event)
                        "
                        :readOnly="
                          isTaskSqlReadOnly(getActiveDownSplitTab('primary'))
                        "
                        :config="{ readOnlyMessage: taskSqlReadOnlyMessage }"
                        autoWrap="off"
                        @query="handleQuery"
                        @ready="
                          (...args) =>
                            handleDownSplitEditorReady('primary', ...args)
                        "
                        @readonly-attempt="
                          () =>
                            handleReadOnlyEditorAttempt(
                              getActiveDownSplitTab('primary')
                            )
                        "
                        :language="editorLanguage(getActiveDownSplitTab('primary'))"
                        :enableQuery="canQuery(getActiveDownSplitTab('primary'))"
                      />
                    </div>
                  </div>
                </div>
                <div
                  v-if="splitPane.visible && splitPane.direction === 'down'"
                  class="split-resize-bar split-resize-bar-down"
                  @mousedown.prevent="startSplitDownResize"
                ></div>
                <div
                  v-if="splitPane.visible && splitPane.direction === 'right'"
                  class="split-resize-bar split-resize-bar-right"
                  @mousedown.prevent="startSplitRightResize"
                ></div>
                <div
                  class="editor-split-pane secondary-pane"
                  v-if="splitPane.visible"
                  :style="secondarySplitPaneStyle"
                  @click.capture="setActiveEditorGroup('split')"
                >
                  <template v-if="splitPane.direction === 'right'">
                    <div class="editor-group-stack">
                      <div
                        class="editor-group-main"
                        :style="getEditorGroupMainStyle('split')"
                      >
                        <Editor
                          v-if="activeSplitTab"
                          ref="splitEditorRef"
                          :key="splitPaneKey"
                          :model-value="splitPaneSql"
                          @update:model-value="changeSplitPaneTextarea"
                          :readOnly="isTaskSqlReadOnly(activeSplitTab)"
                          :config="{ readOnlyMessage: taskSqlReadOnlyMessage }"
                          autoWrap="off"
                          @query="handleQuery"
                          @ready="handleSplitEditorReady"
                          @readonly-attempt="
                            () => handleReadOnlyEditorAttempt(activeSplitTab)
                          "
                          :language="editorLanguage(activeSplitTab)"
                          :enableQuery="canQuery(activeSplitTab)"
                        />
                      </div>
                      <div
                        v-if="downSplitPanes.split.visible"
                        class="split-resize-bar split-resize-bar-down"
                        @mousedown.prevent.stop="
                          startGroupDownResize('split', $event)
                        "
                      ></div>
                      <div
                        v-if="downSplitPanes.split.visible"
                        class="editor-group-down-pane"
                        :style="getEditorGroupDownStyle('split')"
                        @click.capture="setActiveEditorGroup('split-down')"
                      >
                        <div
                          class="down-split-tabs-track"
                          @wheel.prevent="
                            handleDownSplitTaskTabsWheel($event, 'split')
                          "
                        >
                          <div
                            class="down-split-tabs-viewport"
                            :ref="(el) => setDownSplitTabsViewport('split', el)"
                            :style="getDownSplitTabsViewportStyle('split')"
                            @wheel.prevent.stop="
                              handleDownSplitTaskTabsWheel($event, 'split')
                            "
                          >
                            <div
                              class="split-tabs-row"
                              :ref="(el) => setDownSplitTabsList('split', el)"
                            >
                              <div
                                v-for="tab in downSplitPanes.split.tabs"
                                :key="tab.id"
                                class="split-task-tab"
                                :class="{
                                  active:
                                    tab.id === downSplitPanes.split.activeTabId,
                                  dragging:
                                    tab.id ===
                                    getDownSplitTabUi('split').draggingId,
                                }"
                                :title="tab.name || '数据开发任务'"
                                :data-tab-id="tab.id"
                                :style="getDownSplitTaskTabStyle('split')"
                                draggable="true"
                                @click.stop="
                                  switchDownSplitTaskTab('split', tab)
                                "
                                @dragstart="
                                  handleDownSplitTaskTabDragStart(
                                    $event,
                                    'split',
                                    tab
                                  )
                                "
                                @dragover.prevent
                                @drop.prevent="
                                  handleDownSplitTaskTabDrop('split', tab)
                                "
                                @dragend="
                                  handleDownSplitTaskTabDragEnd('split')
                                "
                                @contextmenu.prevent.stop="
                                  openTaskTabContextMenu(
                                    $event,
                                    tab,
                                    'split-down'
                                  )
                                "
                              >
                                <span
                                  class="required-dot"
                                  v-if="tab.hasUnsavedChanges"
                                  >*</span
                                >
                                <img
                                  :src="getDevelopTaskIcon(tab)"
                                  alt=""
                                />
                                <span class="task-tab-name">{{
                                  tab.name || "数据开发任务"
                                }}</span>
                                <span
                                  class="task-status-dot"
                                  :class="{ 'is-online': isTaskOnline(tab) }"
                                  :title="
                                    isTaskOnline(tab) ? '已上线' : '未上线'
                                  "
                                ></span>
                                <button
                                  class="task-tab-close"
                                  type="button"
                                  title="关闭"
                                  @click.stop="
                                    closeDownSplitTaskTab('split', tab)
                                  "
                                >
                                  ×
                                </button>
                              </div>
                            </div>
                          </div>
                          <button
                            class="task-tab-add"
                            type="button"
                            title="新增任务"
                            @click="handleDownSplitTaskTabAdd('split')"
                          >
                            +
                          </button>
                          <div
                            class="task-tab-more-wrap"
                            v-if="getDownSplitTabUi('split').hasOverflow"
                          >
                            <button
                              class="task-tab-more"
                              type="button"
                              title="已打开任务"
                              @click.stop="
                                toggleDownSplitTaskTabDropdown('split')
                              "
                            >
                              <span></span>
                            </button>
                            <div
                              class="task-tab-dropdown"
                              v-show="
                                getDownSplitTabUi('split').dropdownVisible
                              "
                            >
                              <button
                                v-for="tab in downSplitPanes.split.tabs"
                                :key="tab.id"
                                class="task-tab-dropdown-item"
                                :class="{
                                  active:
                                    tab.id === downSplitPanes.split.activeTabId,
                                }"
                                type="button"
                                :title="tab.name || '数据开发任务'"
                                @click="
                                  switchDownSplitTaskTabFromDropdown(
                                    'split',
                                    tab
                                  )
                                "
                                @contextmenu.prevent.stop="
                                  openTaskTabContextMenu(
                                    $event,
                                    tab,
                                    'split-down'
                                  )
                                "
                              >
                                <img
                                  :src="getDevelopTaskIcon(tab)"
                                  alt=""
                                />
                                <span class="task-tab-name">{{
                                  tab.name || "数据开发任务"
                                }}</span>
                                <span
                                  class="task-status-dot"
                                  :class="{ 'is-online': isTaskOnline(tab) }"
                                  :title="
                                    isTaskOnline(tab) ? '已上线' : '未上线'
                                  "
                                ></span>
                                <i
                                  class="task-tab-dropdown-close"
                                  title="关闭"
                                  @click.stop="
                                    closeDownSplitTaskTabFromDropdown(
                                      'split',
                                      tab
                                    )
                                  "
                                  >×</i
                                >
                              </button>
                            </div>
                          </div>
                        </div>
                        <Editor
                          v-if="getActiveDownSplitTab('split')"
                          :ref="(el) => setDownSplitEditorRef('split', el)"
                          :key="getDownSplitPaneKey('split')"
                          :model-value="getDownSplitPaneSql('split')"
                          @update:model-value="
                            changeDownSplitPaneTextarea('split', $event)
                          "
                          :readOnly="
                            isTaskSqlReadOnly(getActiveDownSplitTab('split'))
                          "
                          :config="{ readOnlyMessage: taskSqlReadOnlyMessage }"
                          autoWrap="off"
                          @query="handleQuery"
                          @ready="
                            (...args) =>
                              handleDownSplitEditorReady('split', ...args)
                          "
                          @readonly-attempt="
                            () =>
                              handleReadOnlyEditorAttempt(
                                getActiveDownSplitTab('split')
                              )
                          "
                          :language="editorLanguage(getActiveDownSplitTab('split'))"
                          :enableQuery="canQuery(getActiveDownSplitTab('split'))"
                        />
                      </div>
                    </div>
                  </template>
                  <template v-else>
                    <div
                      class="split-tabs-row"
                      v-if="splitPane.direction === 'down'"
                    >
                      <div
                        v-for="tab in splitTabs"
                        :key="tab.id"
                        class="split-task-tab"
                        :class="{ active: tab.id === splitPane.activeTabId }"
                        :title="tab.name || '数据开发任务'"
                        @click.stop="switchSplitTaskTab(tab)"
                        @contextmenu.prevent.stop="
                          openTaskTabContextMenu($event, tab, 'split')
                        "
                      >
                        <span class="required-dot" v-if="tab.hasUnsavedChanges"
                          >*</span
                        >
                        <img :src="getDevelopTaskIcon(tab)" alt="" />
                        <span class="task-tab-name">{{
                          tab.name || "数据开发任务"
                        }}</span>
                        <span
                          class="task-status-dot"
                          :class="{ 'is-online': isTaskOnline(tab) }"
                          :title="isTaskOnline(tab) ? '已上线' : '未上线'"
                        ></span>
                        <button
                          class="task-tab-close"
                          type="button"
                          title="关闭"
                          @click.stop="closeSplitTaskTab(tab)"
                        >
                          ×
                        </button>
                      </div>
                    </div>
                    <Editor
                      v-if="activeSplitTab"
                      ref="splitEditorRef"
                      :key="splitPaneKey"
                      :model-value="splitPaneSql"
                      @update:model-value="changeSplitPaneTextarea"
                      :readOnly="isTaskSqlReadOnly(activeSplitTab)"
                      :config="{ readOnlyMessage: taskSqlReadOnlyMessage }"
                      autoWrap="off"
                      @query="handleQuery"
                      @ready="handleSplitEditorReady"
                      @readonly-attempt="
                        () => handleReadOnlyEditorAttempt(activeSplitTab)
                      "
                      :language="editorLanguage(activeSplitTab)"
                      :enableQuery="canQuery(activeSplitTab)"
                    />
                  </template>
                </div>
                <div
                  v-if="false"
                  class="full-screen"
                  :title="isFullscreen ? '退出全屏' : '全屏'"
                  @click="fullScreenCallBack"
                >
                  <i
                    :class="
                      isFullscreen
                        ? 'iconfont icon-fullscreen-exit-line'
                        : 'iconfont icon-a-quanpingxianxing'
                    "
                    style="font-size: 20px"
                  ></i>
                </div>
              </div>
            </div>
            <div
              v-show="activeValueR.type"
              ref="rightPanelShellRef"
              class="right-floating-panel"
              :class="{ 'is-floating': isRightPanelFloating }"
              :style="rightPanelStyle"
            >
              <div
                class="right-panel-resize"
                @mousedown.prevent="startRightPanelResize"
              ></div>
              <div class="right-panel-header" @mousedown="startRightPanelDrag">
                <span class="right-panel-title">{{ rightPanelTitle }}</span>
                <div class="right-panel-actions" @mousedown.stop>
                  <el-tooltip
                    v-if="isRightPanelFloating"
                    content="右侧停靠"
                    placement="bottom"
                    popper-class="category-toolbar-tooltip"
                  >
                    <button
                      class="right-panel-action"
                      type="button"
                      @click="dockRightPanel"
                    >
                      <img class="right-dock-icon" :src="dockLeftIcon" alt="" />
                    </button>
                  </el-tooltip>
                  <el-tooltip
                    content="最小化"
                    placement="bottom"
                    popper-class="category-toolbar-tooltip"
                  >
                    <button
                      class="right-panel-action"
                      type="button"
                      @click="minimizeRightPanel"
                    >
                      <el-icon><Minus /></el-icon>
                    </button>
                  </el-tooltip>
                </div>
              </div>
              <ConfigView
                :key="isPython ? activeTaskTabId : 'default'"
                ref="configViewRef"
                class="right-config-content"
                :currValue="activeValueR"
                :python-runtime="form.pythonRuntime"
                :python-schedule="form.pythonSchedule"
                @runtime-change="changePythonSetting('pythonRuntime', $event)"
                @schedule-change="changePythonSetting('pythonSchedule', $event)"
                @insert-param="insertPythonParam"
                :python-environment="form.pythonEnvironment"
                :python-environments="form.pythonEnvironments || []"
                :python-files="form.pythonFiles"
                :python-resources="form.pythonResources || []"
                :python-packages="form.pythonPackages || {}"
                :python-requirements="form.pythonRequirements"
                @environment-change="changePythonSetting('pythonEnvironment', $event)"
                @files-change="changePythonSetting('pythonFiles', $event)"
                @requirements-change="changePythonSetting('pythonRequirements', $event)"
                :parameter-title="isPython ? '' : '参数配置'"
                @close="closeConsoleDialogR"
                v-if="configPanelMounted && !currentShell"
                v-show="activeValueR.type && !taskLoading"
                :readOnly="!!route.query.info || (isPython && currentTaskOnline)"
                :show-header="false"
                :show-resize="false"
                fill
              >
                <template v-if="!isPython" #parameters>
                  <ScheduleParamsPanel
                    v-model="form.localParams"
                    title=""
                    :code="form.sql"
                    :read-only="isTaskSqlReadOnly()"
                  />
                </template>
              </ConfigView>
              <div
                v-else-if="configPanelMounted && currentShell && form.shell"
                v-show="activeValueR.type && !taskLoading"
                class="right-config-content container-content shell-config-content"
              >
                <ShellConfig
                  :task-id="form.id"
                  :config="form.shell"
                  :readonly="!!route.query.info || currentTaskOnline"
                  sidebar
                />
              </div>
            </div>
            <div class="sideConfig sideConfig-r">
              <el-tooltip
                v-for="item in filteredIconListR"
                :key="item.type"
                :content="getRightIconTitle(item)"
                placement="left"
                popper-class="category-toolbar-tooltip"
              >
                <div
                  class="icon"
                  :class="{
                    act:
                      activeValueR.type === item.type ||
                      (item.type === 'minimap' && minimapVisible),
                  }"
                  @mousedown.prevent
                  @selectstart.prevent
                  @dragstart.prevent
                  @click="handleIconR(item)"
                >
                  <img
                    v-if="item.iconImg"
                    :src="item.iconImg"
                    alt=""
                    draggable="false"
                  />
                  <el-icon v-else>
                    <component :is="item.icon" />
                  </el-icon>
                </div>
              </el-tooltip>
            </div>
          </div>
        </div>
        <div
          class="bottom-console-overlay"
          v-if="activeValue.type && consoleVisible"
        >
          <Console
            ref="consoleRef"
            :key="isPython ? activeTaskTabId : 'default'"
            :currValue="activeValue"
            @run-instance="handleRunInstance"
            @close="closeConsoleDialog"
          >
            <PythonDebugConsole
              v-if="debugConsoleActive"
              :key="debugRun.debugId"
              :run="debugRun"
              :pending="debugPending"
              :can-stop="canStopDebug"
              :stopping="debugStopping"
              @stop="stopDebug"
              @locate="locatePythonError"
            />
          </Console>
        </div>
        <div class="editor-status-bar">
          <div class="status-path" :title="statusPathText">
            <img :src="statusPathIcon" alt="" />
            <span>{{ statusPathText }}</span>
          </div>
          <div v-if="!batchTaskNotReady" class="status-meta">
            <el-button
              v-if="debugRun"
              link
              :type="debugTagType"
              :title="t('dpp.python.openDebugLog')"
              @click="openDebugConsole"
            >
              <span role="status">{{ debugStatusLabel }}</span>
            </el-button>
            <span class="status-task-state">
              任务状态：
              <i
                class="task-status-dot"
                :class="{ 'is-online': currentTaskOnline }"
              ></i>
              {{ currentTaskOnline ? "已上线" : "未上线" }}
            </span>
            <span class="status-edit-state">
              <img
                :src="currentTaskOnline ? taskLockedIcon : taskUnlockedIcon"
                alt=""
              />
              {{ currentTaskOnline ? "不可编辑" : "可编辑" }}
            </span>
            <span
              >行 {{ editorStatus.line }}，列 {{ editorStatus.column }}</span
            >
            <span
              >{{ editorStatus.insertSpaces ? "空格" : "制表符" }}:
              {{ editorStatus.tabSize }}</span
            >
            <span>UTF-8</span>
            <span>{{ editorStatus.eol }}</span>
            <span>{{ isPython ? "Python" : currentShell ? "Shell" : "SQL" }}</span>
            <span v-if="!isPython" class="status-datasource">
              <img v-if="datasourceTypeIcon" :src="datasourceTypeIcon" alt="" />
              {{ datasourceTypeText }}
            </span>
            <span
              v-if="!isPython && !currentShell"
              class="status-syntax"
              :class="{
                invalid: !syntaxCheckState.valid,
                warning:
                  syntaxCheckState.valid && syntaxCheckState.warnings.length,
              }"
              :title="syntaxCheckTitle"
            >
              <img :src="syntaxCheckIcon" alt="" />
              {{ syntaxCheckStatusText }}
            </span>
          </div>
        </div>
      </div>
    </div>
    <div class="tabs-container" v-bind:style="tabAreaStyle">
      <!-- 图标放置在最右侧 -->
      <el-icon class="icon-right" @click="minimizeAction">
        <Minus />
      </el-icon>
      <el-tabs v-model="activeTab" class="custom-tabs">
        <el-tab-pane v-for="(tab, index) in tabs" :key="index" :name="tab.name">
          <template #label>
            <span>{{ tab.label }}</span>
          </template>
          <div class="tab-content" v-html="tab.content"></div>
        </el-tab-pane>
      </el-tabs>
    </div>
    <PythonRunDialog ref="pythonRunDialog" />
    <PythonVersion
      v-if="versionLoaded"
      :task="versionTask"
      @close="versionTask = null"
    />
    <add
      :visible="taskConfigDialogVisible"
      :read-only="!!route.query.info || ((currentShell || isPython) && currentTaskOnline)"
      :title="currentShell
        ? (route.query.info || currentTaskOnline ? t('dpp.shell.taskInfo') : t('dpp.shell.editConfig'))
        : (route.query.info || (isPython && currentTaskOnline) ? '任务详情' : '修改配置')"
      @update:visible="taskConfigDialogVisible = $event"
      @save="handletaskConfig"
      :save-config="currentShell && !currentTaskOnline ? saveShellFromDialog : undefined"
      :data="currentShell ? { ...nodeData, crontab: form.shell.crontab,
        executionType: form.shell.executionType } : nodeData"
      :userList="userList"
      :deptOptions="deptOptions"
      :info="true"
      :process-type="currentProcessType"
    />
    <add
      :visible="createTaskDialogVisible"
      title="新增任务"
      @update:visible="createTaskDialogVisible = $event"
      @save="handleCreateTaskSave"
      @confirm="handleCreateTaskConfirm"
      :data="taskForm"
      :userList="userList"
      :deptOptions="deptOptions"
      :info="route.query.info"
      :process-type="currentProcessType"
    />
    <el-dialog v-model="shellDetailsVisible" :title="t('dpp.shell.detailsTitle')" width="1000px" destroy-on-close>
      <ShellDetails :task="form" @restored="applyRestoredShell" />
    </el-dialog>
    <el-dialog v-model="shellRunVisible" :title="t('dpp.shell.runTitle')" width="560px" destroy-on-close>
      <el-form label-width="140px">
        <el-form-item v-for="param in publishedShellParams" :key="param.prop" :label="param.prop">
          <el-input v-model="shellOverrides[param.prop]" :placeholder="param.value || t('dpp.shell.defaultParameter')" />
        </el-form-item>
        <p v-if="!publishedShellParams.length">{{ t('dpp.shell.noRunParameters') }}</p>
      </el-form>
      <template #footer>
        <el-button @click="shellRunVisible = false">{{ t('dpp.shell.cancel') }}</el-button>
        <el-button type="primary" :loading="loading" @click="runShell">{{ t('dpp.shell.run') }}</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="shellDebugVisible" :title="t('dpp.shell.debugTitle')" width="850px" destroy-on-close>
      <p>{{ shellDebugState }}</p>
      <p v-if="shellDebugResult.startTime">{{ t('dpp.shell.debugTimeRange', { start: proxy.parseTime(shellDebugResult.startTime),
        end: shellDebugResult.endTime ? proxy.parseTime(shellDebugResult.endTime) : t('dpp.shell.running') }) }}</p>
      <pre class="shell-debug-log">{{ shellDebugResult.logUnavailable ? t('dpp.shell.debugLogUnavailable') : shellDebugResult.log }}</pre>
    </el-dialog>
    <el-dialog
      :title="t('dpp.shell.schedule')"
      v-model="openCron"
      width="800px"
      destroy-on-close
    >
      <ScheduleConfig dialog
        ref="crontabRef"
        @hide="openCron = false"
        @fill="crontabFill"
        :expression="expression"
      />
    </el-dialog>
  </div>
</template>
<script setup>
import {
  ref,
  computed,
  watch,
  nextTick,
  onMounted,
  onActivated,
  onDeactivated,
  onBeforeUnmount,
  defineAsyncComponent,
} from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessageBox } from "element-plus";
import { CircleCheck, Clock, Document, Operation, VideoPlay } from "@element-plus/icons-vue";
import ShellConfig from "../components/ShellConfig.vue";
import add from "../add/add.vue";
import ShellDetails from "../components/ShellDetails.vue";
import { shellConfig } from "../components/shellConfig";
import { shellRequest } from "@/api/dpp/task/shell";
import useUserStore from "@/store/system/user";
import { deptUserTree } from "@/api/system/system/user.js";
import {
  listAttTaskCat,
  getAttTaskCat,
  addAttTaskCat,
  updateAttTaskCat,
  delAttTaskCat,
} from "@/api/att/cat/taskCat/taskCat";
import { treeData as developTaskTypeData } from "@/views/dpp/task/developTask/data";
// sqlEditor
import { useFullscreen } from "@vueuse/core";
import Console from "@/components/QtSqlEditor/console/index.vue";
import Editor from "@/components/QtSqlEditor/editor/index.vue";
import { v4 as uuid } from "uuid";
import SHA256 from "crypto-js/sha256";
import PythonDebugConsole from "../components/PythonDebugConsole.vue";
import PythonRunDialog from "../components/PythonRunDialog.vue";
import ScheduleParamsPanel from "@/views/dpp/components/scheduleParamsPanel.vue";
import ConfigView from "@/components/QtSqlEditor/configView/index.vue";
import { pythonRuntime, pythonParamError } from "@/components/QtSqlEditor/configView/pythonParams";
import { getDatasourceIcon } from "@/utils/datasource";
import { getDevelopTaskIcon, isPythonScript } from "../taskIcon.js";
import { useI18n } from "vue-i18n";
import { isEqual, pick } from "lodash-es";
import { executeSqlQuery } from "@/api/da/dataSource/dataSource";
import { encrypt } from "@/utils/aesEncrypt";
import { runLightSqlSyntaxCheck } from "@/utils/dpp/lightSqlSyntaxCheck";
import DevelopResourceTree from "../components/DevelopResourceTree.vue";
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import toolbarConsoleIcon from "@/assets/modules/dpp/icons/developTask/toolbar-console.svg";
import toolbarResultIcon from "@/assets/modules/dpp/icons/developTask/toolbar-result.svg";
import toolbarRecordIcon from "@/assets/modules/dpp/icons/developTask/toolbar-record.svg";
import locateCurrentTabIcon from "@/assets/modules/dpp/icons/developTask/locate-current-tab.svg";
import dockLeftIcon from "@/assets/modules/dpp/icons/developTask/dock-left.svg";
import saveIcon from "@/assets/modules/dpp/icons/etl/title (1).svg";
import debugIcon from "@/assets/modules/dpp/icons/developTask/debug.svg";
import menuRunIcon from "@/assets/modules/dpp/icons/developTask/run-once.svg";
import menuDebugIcon from "@/assets/modules/dpp/icons/developTask/debug.svg";
import menuTaskConfigIcon from "@/assets/modules/dpp/icons/developTask/task-config.svg";
import menuScheduleIcon from "@/assets/modules/dpp/icons/developTask/task-schedule.svg";
import menuRenameIcon from "@/assets/modules/dpp/icons/developTask/task-rename.svg";
import splitRightIcon from "@/assets/modules/dpp/icons/developTask/split-right.svg";
import splitDownIcon from "@/assets/modules/dpp/icons/developTask/split-down.svg";
import closeTabIcon from "@/assets/modules/dpp/icons/developTask/close-tab.svg";
import closeOtherTabsIcon from "@/assets/modules/dpp/icons/developTask/close-other-tabs.svg";
import stopIcon from "@/assets/modules/dpp/icons/developTask/stop.svg";
import formatIcon from "@/assets/modules/dpp/icons/developTask/format.svg";
import taskConfigIcon from "@/assets/modules/dpp/icons/etl/title (4).svg";
import aiAssistantIcon from "@/assets/modules/dpp/icons/developTask/ai-assistant.svg";
import codeMinimapIcon from "@/assets/modules/dpp/icons/developTask/code-minimap.svg";
import statusPathIcon from "@/assets/modules/dpp/icons/developTask/status-path.svg";
import taskLockedIcon from "@/assets/modules/dpp/icons/developTask/task-locked.svg";
import taskUnlockedIcon from "@/assets/modules/dpp/icons/developTask/task-unlocked.svg";
import syntaxPassedIcon from "@/assets/modules/dpp/icons/developTask/syntax-check-passed.svg";
import syntaxFailedIcon from "@/assets/modules/dpp/icons/developTask/syntax-check-failed.svg";
import {
  createProcessDefinition,
  createEtlTaskFront,
  delDppEtlTask,
  etlTask,
  getColumnByAssetId,
  releaseTaskCrontab,
  renameDppEtlTask,
  updateProcessDefinition,
  debugPythonTask,
  getLatestPythonDebug,
  stopPythonDebug,
  getPythonDebugStatus,
  startDppEtlTask,
  getRunTaskInstance,
  execute,
} from "@/api/dpp/task/index.js";
// import { renderGraph } from "@/utils/opBase";
// import { right } from "@antv/x6/lib/registry/port-layout/line";

const userStore = useUserStore();
const categoryApi = {
  list: listAttTaskCat,
  get: getAttTaskCat,
  add: addAttTaskCat,
  update: updateAttTaskCat,
  del: delAttTaskCat,
};
const { proxy } = getCurrentInstance();
const { t } = useI18n();
const route = useRoute();
const router = useRouter();
let loading = ref(false);
const taskLoading = ref(false);
let taskLoadSeq = 0;
const taskRenaming = ref(false);
let form = ref({
  sql: "",
});
let hasUnsavedChanges = ref(false);
const savedSqlSnapshot = ref("");
let nodeData = ref({ name: "" });

let id = route.query.id || 1;
const activeTaskTabId = ref(route.query.id ? String(route.query.id) : "draft");
// 左侧树按路由区分离线/实时：stream 路由只拉实时任务，batch 路由只拉离线任务
const treeProcessType = computed(() => {
  if (route.path.includes("/stream")) return "STREAM";
  if (route.path.includes("/batch")) return "BATCH";
  return "";
});
// 离线任务详情未返回时，空表单不能当作未上线任务。
const batchTaskNotReady = computed(() =>
  treeProcessType.value === "BATCH" &&
  (taskLoading.value || (!!route.query.id && !form.value.id))
);
const openedTaskTabs = ref([]);
const taskTabs = computed(() => {
  if (openedTaskTabs.value.length) {
    return openedTaskTabs.value;
  }
  return [
    {
      id: activeTaskTabId.value || "draft",
      name: nodeData.value.name || "数据开发任务",
      typaCode: nodeData.value.typaCode,
      status: nodeData.value.status ?? form.value.status,
    },
  ];
});
const recentTaskTabs = computed(() =>
  openedTaskTabs.value
    .filter((tab) => tab?.id && tab.id !== "draft")
    .slice()
    .sort((a, b) => (b.lastVisitedAt || 0) - (a.lastVisitedAt || 0))
);
const taskTabsViewport = ref(null);
const taskTabsList = ref(null);
const splitTabsViewport = ref(null);
const splitTabsList = ref(null);
const hasTaskTabOverflow = ref(false);
const hasSplitTabOverflow = ref(false);
const taskTabDropdownVisible = ref(false);
const splitTaskTabDropdownVisible = ref(false);
const draggingTaskTabId = ref("");
const splitDraggingTaskTabId = ref("");
const taskTabsViewportWidth = ref("");
const splitTabsViewportWidth = ref("");
const taskTabWidth = ref("188px");
const splitTaskTabWidth = ref("188px");
const editorConRef = ref(null);
const editorConWidth = ref(0);
const taskTabContextMenuVisible = ref(false);
const taskTabContextMenuTab = ref(null);
const taskTabContextMenuGroup = ref("primary");
const taskTabContextMenuStyle = ref({});
const activeEditorGroup = ref("primary");
const splitPane = ref({
  visible: false,
  direction: "",
  tabs: [],
  activeTabId: "",
});
const downSplitPanes = ref({
  primary: {
    visible: false,
    tabs: [],
    activeTabId: "",
    size: 50,
  },
  split: {
    visible: false,
    tabs: [],
    activeTabId: "",
    size: 50,
  },
});
const downSplitTabUi = ref({
  primary: {
    viewport: null,
    list: null,
    hasOverflow: false,
    dropdownVisible: false,
    draggingId: "",
    viewportWidth: "",
    tabWidth: "188px",
  },
  split: {
    viewport: null,
    list: null,
    hasOverflow: false,
    dropdownVisible: false,
    draggingId: "",
    viewportWidth: "",
    tabWidth: "188px",
  },
});
const splitDownPrimarySize = ref(50);
const splitRightPrimarySize = ref(50);
const splitDownResizing = ref(false);
const splitRightResizing = ref(false);
const groupDownResizing = ref("");
const groupDownResizeRect = ref(null);
const TASK_TAB_DEFAULT_WIDTH = 188;
const TASK_TAB_MIN_WIDTH = 140;
const TASK_TAB_ADD_WIDTH = 30;
const TASK_TAB_MORE_WIDTH = 30;
const RIGHT_SIDE_TOOLBAR_WIDTH = 50;
const RIGHT_PANEL_DEFAULT_WIDTH = 340;
const RIGHT_PANEL_MIN_WIDTH = 300;
const RIGHT_PANEL_MAX_WIDTH = 650;
const SPLIT_RIGHT_SEPARATOR_WIDTH = 1;
const SPLIT_RIGHT_SEPARATOR_OFFSET = SPLIT_RIGHT_SEPARATOR_WIDTH / 2;
const taskTabContextMenuBaseItems = [
  { command: "run", label: "执行一次", icon: menuRunIcon },
  { command: "debug", label: t("dpp.python.debugOnce"), icon: menuDebugIcon },
  { command: "config", label: "配置", icon: menuTaskConfigIcon },
  { command: "schedule", label: "调度周期", icon: menuScheduleIcon },
  { command: "rename", label: "重命名", icon: menuRenameIcon },
  {
    command: "split-right",
    label: "向右拆分",
    icon: splitRightIcon,
    separatorBefore: true,
  },
  { command: "split-down", label: "向下拆分", icon: splitDownIcon },
  {
    command: "close",
    label: "关闭标签页",
    icon: closeTabIcon,
    separatorBefore: true,
  },
  {
    command: "close-others",
    label: "关闭其他标签页",
    icon: closeOtherTabsIcon,
  },
];
const taskTabContextMenuItems = computed(() =>
  taskTabContextMenuBaseItems.map((item) =>
    (item.command === "config" && isTaskOnline(taskTabContextMenuTab.value || {})) ||
    (item.command === "debug" && !canDebug(taskTabContextMenuTab.value))
      ? { ...item, disabled: true }
      : item
  )
);
const taskTabsViewportStyle = computed(() =>
  taskTabsViewportWidth.value ? { width: taskTabsViewportWidth.value } : {}
);
const taskTabsRowStyle = computed(() => ({
  width: "100%",
}));
const taskTabStyle = computed(() => ({
  flex: `0 0 ${taskTabWidth.value}`,
  width: taskTabWidth.value,
}));
const splitTabsViewportStyle = computed(() =>
  splitTabsViewportWidth.value ? { width: splitTabsViewportWidth.value } : {}
);
const splitTaskTabStyle = computed(() => ({
  flex: `0 0 ${splitTaskTabWidth.value}`,
  width: splitTaskTabWidth.value,
}));
function getRightSplitTrackWidth(size) {
  if (editorConWidth.value) {
    return `${Math.max(
      0,
      (editorConWidth.value * size) / 100 - SPLIT_RIGHT_SEPARATOR_OFFSET
    )}px`;
  }
  return `calc(${size}% - ${SPLIT_RIGHT_SEPARATOR_OFFSET}px)`;
}
const primaryTabTrackStyle = computed(() => {
  if (!splitPane.value.visible || splitPane.value.direction !== "right")
    return {};
  const width = getRightSplitTrackWidth(splitRightPrimarySize.value);
  return {
    flex: `0 0 ${width}`,
    width,
  };
});
const splitTabTrackStyle = computed(() => {
  if (!splitPane.value.visible || splitPane.value.direction !== "right")
    return {};
  const secondarySize = 100 - splitRightPrimarySize.value;
  const width = getRightSplitTrackWidth(secondarySize);
  return {
    flex: `0 0 ${width}`,
    width,
  };
});
const splitPaneKey = computed(() =>
  splitPane.value.visible
    ? `${splitPane.value.direction}-${splitPane.value.activeTabId || "draft"}`
    : "split-empty"
);
const splitTabs = computed(() => splitPane.value.tabs || []);
const activeSplitTab = computed(() =>
  splitTabs.value.find((item) => item.id === splitPane.value.activeTabId)
);
const splitPaneSql = computed(() => {
  const tab = activeSplitTab.value;
  if (!tab || tab.id === activeTaskTabId.value) return form.value.sql || "";
  return tab.form?.sql || "";
});
function getDownSplitPane(group) {
  return downSplitPanes.value[group] || downSplitPanes.value.primary;
}

function getDownSplitTabUi(group) {
  return downSplitTabUi.value[group] || downSplitTabUi.value.primary;
}

function setDownSplitTabsViewport(group, el) {
  getDownSplitTabUi(group).viewport = el;
}

function setDownSplitTabsList(group, el) {
  getDownSplitTabUi(group).list = el;
}

function getDownSplitTabsViewportStyle(group) {
  const ui = getDownSplitTabUi(group);
  return ui.viewportWidth ? { width: ui.viewportWidth } : {};
}

function getDownSplitTaskTabStyle(group) {
  const ui = getDownSplitTabUi(group);
  return {
    flex: `0 0 ${ui.tabWidth}`,
    width: ui.tabWidth,
  };
}

function getActiveDownSplitTab(group) {
  const pane = getDownSplitPane(group);
  return (pane.tabs || []).find((item) => item.id === pane.activeTabId);
}

function getDownSplitPaneKey(group) {
  const pane = getDownSplitPane(group);
  return `${group}-down-${pane.activeTabId || "draft"}`;
}

function getDownSplitPaneSql(group) {
  const tab = getActiveDownSplitTab(group);
  if (!tab) return "";
  if (group === "primary" && tab.id === activeTaskTabId.value) {
    return form.value.sql || "";
  }
  if (group === "split" && tab.id === splitPane.value.activeTabId) {
    return splitPaneSql.value || "";
  }
  return tab.form?.sql || "";
}

function getEditorGroupMainStyle(group) {
  const pane = getDownSplitPane(group);
  if (!pane.visible) return {};
  return {
    flex: `0 0 calc(${pane.size}% - 3px)`,
    height: `calc(${pane.size}% - 3px)`,
  };
}

function getEditorGroupDownStyle(group) {
  const pane = getDownSplitPane(group);
  if (!pane.visible) return {};
  const secondarySize = 100 - pane.size;
  return {
    flex: `0 0 calc(${secondarySize}% - 3px)`,
    height: `calc(${secondarySize}% - 3px)`,
  };
}
const primarySplitPaneStyle = computed(() => {
  if (!splitPane.value.visible) return {};
  if (splitPane.value.direction === "right") {
    return {
      flex: `0 0 calc(${splitRightPrimarySize.value}% - ${SPLIT_RIGHT_SEPARATOR_OFFSET}px)`,
      width: `calc(${splitRightPrimarySize.value}% - ${SPLIT_RIGHT_SEPARATOR_OFFSET}px)`,
    };
  }
  if (splitPane.value.direction !== "down") return {};
  return {
    flex: `0 0 calc(${splitDownPrimarySize.value}% - 3px)`,
    height: `calc(${splitDownPrimarySize.value}% - 3px)`,
  };
});
const secondarySplitPaneStyle = computed(() => {
  if (!splitPane.value.visible) return {};
  const secondarySize =
    100 -
    (splitPane.value.direction === "right"
      ? splitRightPrimarySize.value
      : splitDownPrimarySize.value);
  if (splitPane.value.direction === "right") {
    return {
      flex: `0 0 calc(${secondarySize}% - ${SPLIT_RIGHT_SEPARATOR_OFFSET}px)`,
      width: `calc(${secondarySize}% - ${SPLIT_RIGHT_SEPARATOR_OFFSET}px)`,
    };
  }
  if (splitPane.value.direction !== "down") return {};
  return {
    flex: `0 0 calc(${secondarySize}% - 3px)`,
    height: `calc(${secondarySize}% - 3px)`,
  };
});

function cloneData(data) {
  return JSON.parse(JSON.stringify(data || {}));
}

function getNodeDataFromTaskDetail(taskData = {}) {
  const draft = taskData.draftJson ? JSON.parse(taskData.draftJson) : {};
  return {
    ...(taskData.taskConfig || {}),
    ...(isPythonScript(draft.datasourceType) ? { runMode: taskData.runMode || "1" } : {}),
    draftJson: taskData.draftJson,
    status: taskData.status,
    typaCode: draft.datasourceType || "",
    processType: draft.processType || "",
  };
}

function getFormDataFromTaskDetail(taskData = {}) {
  const nextForm = {
    ...taskData,
  };
  const draftJson = taskData.draftJson ? JSON.parse(taskData.draftJson) : {};
  if (isPythonScript(draftJson.datasourceType)) {
    nextForm.pythonRuntime = pythonRuntime(taskData.taskDefinitionList?.[0]);
    nextForm.pythonSchedule = draftJson.schedulePanel?.scheduleParams || [];
    nextForm.pythonEnvironment = draftJson.pythonEnvironment || null;
    nextForm.pythonFiles = draftJson.pythonResources || [];
    nextForm.pythonRequirements = draftJson.pythonRequirements || {};
    nextForm.runMode = taskData.runMode || "1";
    nextForm.executionType = taskData.taskConfig?.executionType ?? null;
    nextForm.savedPythonSettings = cloneData(pythonSettings(nextForm));
  }
  if (!taskData.taskDefinitionList?.length) {
    nextForm.sql = draftJson.sqlData?.content || "";
    nextForm.localParams = draftJson.taskParams?.localParams || [];
  } else {
    nextForm.sql = taskData.taskDefinitionList[0]?.taskParams?.sql || "";
    nextForm.localParams = taskData.taskDefinitionList[0]?.taskParams?.localParams || [];
  }
  if (String(JSON.parse(taskData.draftJson || "{}").datasourceType) === "6") {
    const draft = JSON.parse(taskData.draftJson || "{}");
    const published = taskData.taskDefinitionList?.[0]?.taskParams;
    nextForm.shell = shellConfig(draft.shellDraft || published, taskData.crontab);
    if (taskData.crontab && !draft.shellDraft) nextForm.shell.crontab = taskData.crontab;
    nextForm.sql = nextForm.shell.rawScript || "#!/usr/bin/env bash\n";
    nextForm.shellSavedConfig = JSON.stringify(nextForm.shell);
  }
  return nextForm;
}

function createTaskTabData(taskData, fallbackId, overrides = {}) {
  const tabId = getTaskTabId(
    fallbackId || taskData?.taskConfig?.id || taskData?.id
  );
  const draftJson = taskData?.draftJson ? JSON.parse(taskData.draftJson) : {};
  const nextForm = overrides.form || getFormDataFromTaskDetail(taskData);
  const nextNodeData =
    overrides.nodeData || getNodeDataFromTaskDetail(taskData);
  return {
    id: tabId,
    name: taskData?.taskConfig?.name || taskData?.name || "数据开发任务",
    typaCode:
      draftJson.datasourceType || nextNodeData?.typaCode || "",
    form: cloneData(nextForm),
    nodeData: cloneData(nextNodeData),
    formStatus: overrides.formStatus ?? taskData?.status ?? null,
    hasUnsavedChanges: !!overrides.hasUnsavedChanges,
    savedSqlSnapshot: overrides.savedSqlSnapshot ?? nextForm.sql ?? "",
    lastVisitedAt: overrides.lastVisitedAt || Date.now(),
    path: [...(overrides.path || buildTaskPathFromDetail(taskData))],
  };
}

function createCurrentTaskTabData(tab = {}) {
  return {
    id: getTaskTabId(tab.id || form.value?.id || activeTaskTabId.value),
    name: nodeData.value.name || tab.name || "数据开发任务",
    typaCode: nodeData.value.typaCode || tab.typaCode || "",
    form: cloneData(form.value),
    nodeData: cloneData(nodeData.value),
    formStatus: formStatus.value,
    hasUnsavedChanges: hasUnsavedChanges.value,
    savedSqlSnapshot: savedSqlSnapshot.value,
    lastVisitedAt: tab.lastVisitedAt || Date.now(),
    path: [...currentTaskPath.value],
  };
}

function getTaskTabId(taskId) {
  return String(taskId || "");
}

function isTaskOnline(task = {}) {
  const status =
    task.nodeData?.status ??
    task.form?.status ??
    task.form?.taskConfig?.status ??
    task.status ??
    task.raw?.status ??
    task.formStatus;
  return String(status) === "1";
}

function getCurrentTaskStatusContext() {
  return {
    nodeData: nodeData.value,
    form: form.value,
    formStatus: formStatus.value,
  };
}

function isShellTab(task) {
  return String(task?.typaCode || task?.nodeData?.typaCode || "") === "6";
}

function isTaskSqlReadOnly(task) {
  const context = task || getCurrentTaskStatusContext();
  return !!route.query.info || isTaskOnline(context);
}

const taskSqlReadOnlyMessage = {
  value: "当前脚本不可编辑",
};

const sqlReadOnlyWarningEditors = new WeakSet();
let sqlReadOnlyWarningVisible = false;

function showOnlineTaskSqlReadOnlyWarning() {
  if (sqlReadOnlyWarningVisible) return;
  sqlReadOnlyWarningVisible = true;
  proxy.$modal.msgWarning(
    "当前任务已上线，暂不支持修改任务脚本；如需调整，请先将任务下线。"
  );
  window.setTimeout(() => {
    sqlReadOnlyWarningVisible = false;
  }, 2500);
}

function handleReadOnlyEditorAttempt(task) {
  if (isTaskOnline(task || getCurrentTaskStatusContext())) {
    showOnlineTaskSqlReadOnlyWarning();
  }
}

function bindOnlineTaskSqlReadOnlyWarning(editor, getTask) {
  if (!editor || sqlReadOnlyWarningEditors.has(editor)) return;
  sqlReadOnlyWarningEditors.add(editor);
  editor.onDidAttemptReadOnlyEdit?.(() => {
    const task = getTask?.() || getCurrentTaskStatusContext();
    if (isTaskOnline(task)) {
      showOnlineTaskSqlReadOnlyWarning();
    }
  });
}

function getTaskIdFromResourceNode(data) {
  if (!data) return "";
  if (
    data.nodeType !== "DEV_TASK" &&
    data.type !== "3" &&
    data.raw?.type !== "3"
  ) {
    return "";
  }
  return data.raw?.id || data.id || data.treeId || "";
}

function refreshTaskPanels(taskData) {
  const panelData = cloneData(taskData);
  if (!panelData.taskDefinitionList?.length && panelData.draftJson) {
    const { taskParams } = JSON.parse(panelData.draftJson);
    if (taskParams?.localParams) panelData.taskDefinitionList = [{ taskParams }];
  }
  iconListR.value[0].data = panelData;
  iconList.value[0].data = cloneData(taskData);
  iconList.value[2].id = taskData?.code || "";
  if (activeValueR.value.type === "attrConfig") {
    activeValueR.value = { ...iconListR.value[0] };
  }
}

function saveActiveTaskTabState() {
  const tab = openedTaskTabs.value.find(
    (item) => item.id === activeTaskTabId.value
  );
  if (!tab) return;
  tab.name = nodeData.value.name || tab.name;
  tab.typaCode = nodeData.value.typaCode || tab.typaCode;
  tab.form = cloneData(form.value);
  tab.nodeData = cloneData(nodeData.value);
  tab.formStatus = formStatus.value;
  tab.hasUnsavedChanges = hasUnsavedChanges.value;
  tab.savedSqlSnapshot = savedSqlSnapshot.value;
  tab.lastVisitedAt = tab.lastVisitedAt || Date.now();
  tab.path = [...currentTaskPath.value];
}

function restoreTaskTabState(tab) {
  if (!tab?.form || !tab?.nodeData) return false;
  tab.lastVisitedAt = Date.now();
  if (isPython.value && activeTaskTabId.value !== tab.id) handleRunInstance("");
  activeTaskTabId.value = tab.id;
  form.value = cloneData(tab.form);
  nodeData.value = cloneData(tab.nodeData);
  formStatus.value = tab.formStatus;
  hasUnsavedChanges.value = !!tab.hasUnsavedChanges;
  savedSqlSnapshot.value = tab.savedSqlSnapshot ?? tab.form.sql ?? "";
  currentTaskPath.value = [...(tab.path || buildTaskPathFromDetail(tab.form))];
  refreshTaskPanels(form.value);
  refreshTaskTabLayout();
  return true;
}

function upsertTaskTab(taskData, fallbackId) {
  const tabId = getTaskTabId(
    fallbackId || taskData?.taskConfig?.id || taskData?.id
  );
  if (!tabId) return;
  const tabData = {
    ...createTaskTabData(taskData, fallbackId, {
      form: form.value,
      nodeData: nodeData.value,
      formStatus: formStatus.value,
      hasUnsavedChanges: hasUnsavedChanges.value,
      savedSqlSnapshot: savedSqlSnapshot.value,
      lastVisitedAt: Date.now(),
      path: currentTaskPath.value.length ? currentTaskPath.value : undefined,
    }),
    form: cloneData(form.value),
    nodeData: cloneData(nodeData.value),
  };
  const index = openedTaskTabs.value.findIndex((item) => item.id === tabId);
  if (index > -1) {
    openedTaskTabs.value.splice(index, 1, {
      ...openedTaskTabs.value[index],
      ...tabData,
      lastVisitedAt: Date.now(),
    });
  } else {
    openedTaskTabs.value.push(tabData);
  }
  activeTaskTabId.value = tabId;
  refreshTaskTabLayout();
}

function updateTaskTabOverflow() {
  nextTick(() => {
    const viewport = taskTabsViewport.value;
    const list = taskTabsList.value;
    if (!viewport || !list) {
      hasTaskTabOverflow.value = false;
      return;
    }
    const row = viewport.parentElement;
    const rowWidth = row?.clientWidth || 0;
    const tabCount = taskTabs.value.length;
    const defaultListWidth = tabCount * TASK_TAB_DEFAULT_WIDTH;
    const minListWidth = tabCount * TASK_TAB_MIN_WIDTH;
    const reservedActionWidth = TASK_TAB_ADD_WIDTH + TASK_TAB_MORE_WIDTH;
    const normalMaxWidth = Math.max(rowWidth - reservedActionWidth, 0);
    const nextHasOverflow = minListWidth > normalMaxWidth + 1;
    hasTaskTabOverflow.value = nextHasOverflow;
    const availableWidth = Math.max(
      rowWidth -
        TASK_TAB_ADD_WIDTH -
        (nextHasOverflow ? TASK_TAB_MORE_WIDTH : 0),
      0
    );
    if (nextHasOverflow) {
      const visibleCount = Math.max(
        1,
        Math.floor(availableWidth / TASK_TAB_MIN_WIDTH)
      );
      const nextTabWidth = availableWidth / visibleCount;
      taskTabWidth.value = `${nextTabWidth}px`;
      taskTabsViewportWidth.value = `${availableWidth}px`;
    } else {
      const nextTabWidth =
        defaultListWidth > normalMaxWidth
          ? normalMaxWidth / Math.max(tabCount, 1)
          : TASK_TAB_DEFAULT_WIDTH;
      taskTabWidth.value = `${nextTabWidth}px`;
      taskTabsViewportWidth.value = `${Math.min(
        nextTabWidth * tabCount,
        normalMaxWidth
      )}px`;
    }
    if (!hasTaskTabOverflow.value) {
      taskTabDropdownVisible.value = false;
    }
  });
}

function updateSplitTaskTabOverflow() {
  nextTick(() => {
    const viewport = splitTabsViewport.value;
    const list = splitTabsList.value;
    if (!viewport || !list || splitPane.value.direction !== "right") {
      hasSplitTabOverflow.value = false;
      return;
    }
    const row = viewport.parentElement;
    const rowWidth = row?.clientWidth || 0;
    const tabCount = splitTabs.value.length;
    const defaultListWidth = tabCount * TASK_TAB_DEFAULT_WIDTH;
    const minListWidth = tabCount * TASK_TAB_MIN_WIDTH;
    const reservedActionWidth = TASK_TAB_ADD_WIDTH + TASK_TAB_MORE_WIDTH;
    const normalMaxWidth = Math.max(rowWidth - reservedActionWidth, 0);
    const nextHasOverflow = minListWidth > normalMaxWidth + 1;
    hasSplitTabOverflow.value = nextHasOverflow;
    const availableWidth = Math.max(
      rowWidth -
        TASK_TAB_ADD_WIDTH -
        (nextHasOverflow ? TASK_TAB_MORE_WIDTH : 0),
      0
    );
    if (nextHasOverflow) {
      const visibleCount = Math.max(
        1,
        Math.floor(availableWidth / TASK_TAB_MIN_WIDTH)
      );
      const nextTabWidth = availableWidth / visibleCount;
      splitTaskTabWidth.value = `${nextTabWidth}px`;
      splitTabsViewportWidth.value = `${availableWidth}px`;
    } else {
      const nextTabWidth =
        defaultListWidth > normalMaxWidth
          ? normalMaxWidth / Math.max(tabCount, 1)
          : TASK_TAB_DEFAULT_WIDTH;
      splitTaskTabWidth.value = `${nextTabWidth}px`;
      splitTabsViewportWidth.value = `${Math.min(
        nextTabWidth * tabCount,
        normalMaxWidth
      )}px`;
    }
    if (!hasSplitTabOverflow.value) {
      splitTaskTabDropdownVisible.value = false;
    }
  });
}

function updateDownSplitTaskTabOverflow(group) {
  nextTick(() => {
    const pane = getDownSplitPane(group);
    const ui = getDownSplitTabUi(group);
    const viewport = ui.viewport;
    const list = ui.list;
    if (!pane.visible || !viewport || !list) {
      ui.hasOverflow = false;
      return;
    }
    const row = viewport.parentElement;
    const rowWidth = row?.clientWidth || 0;
    const tabCount = pane.tabs.length;
    const defaultListWidth = tabCount * TASK_TAB_DEFAULT_WIDTH;
    const minListWidth = tabCount * TASK_TAB_MIN_WIDTH;
    const reservedActionWidth = TASK_TAB_ADD_WIDTH + TASK_TAB_MORE_WIDTH;
    const normalMaxWidth = Math.max(rowWidth - reservedActionWidth, 0);
    const nextHasOverflow = minListWidth > normalMaxWidth + 1;
    ui.hasOverflow = nextHasOverflow;
    const availableWidth = Math.max(
      rowWidth -
        TASK_TAB_ADD_WIDTH -
        (nextHasOverflow ? TASK_TAB_MORE_WIDTH : 0),
      0
    );
    if (nextHasOverflow) {
      const visibleCount = Math.max(
        1,
        Math.floor(availableWidth / TASK_TAB_MIN_WIDTH)
      );
      const nextTabWidth = availableWidth / visibleCount;
      ui.tabWidth = `${nextTabWidth}px`;
      ui.viewportWidth = `${availableWidth}px`;
    } else {
      const nextTabWidth =
        defaultListWidth > normalMaxWidth
          ? normalMaxWidth / Math.max(tabCount, 1)
          : TASK_TAB_DEFAULT_WIDTH;
      ui.tabWidth = `${nextTabWidth}px`;
      ui.viewportWidth = `${Math.min(
        nextTabWidth * tabCount,
        normalMaxWidth
      )}px`;
    }
    if (!ui.hasOverflow) {
      ui.dropdownVisible = false;
    }
  });
}

function scrollTabIntoView(viewport, selector, tabId, behavior = "smooth") {
  if (!viewport || !tabId) return;
  const activeTab = Array.from(viewport.querySelectorAll(selector)).find(
    (item) => item.dataset.tabId === tabId
  );
  if (!activeTab) return;
  const tabLeft = activeTab.offsetLeft;
  const tabRight = tabLeft + activeTab.offsetWidth;
  const viewLeft = viewport.scrollLeft;
  const viewRight = viewLeft + viewport.clientWidth;
  let nextLeft = viewLeft;
  if (tabLeft < viewLeft) {
    nextLeft = tabLeft;
  } else if (tabRight > viewRight) {
    nextLeft = tabRight - viewport.clientWidth;
  }
  if (nextLeft !== viewLeft) {
    viewport.scrollTo({
      left: nextLeft,
      behavior,
    });
  }
}

function scrollActiveTaskTabIntoView(behavior = "smooth") {
  nextTick(() => {
    const viewport = taskTabsViewport.value;
    scrollTabIntoView(viewport, ".task-tab", activeTaskTabId.value, behavior);
  });
}

function scrollActiveSplitTaskTabIntoView(behavior = "smooth") {
  nextTick(() => {
    const viewport = splitTabsViewport.value;
    scrollTabIntoView(
      viewport,
      ".split-task-tab",
      splitPane.value.activeTabId,
      behavior
    );
  });
}

function scrollActiveDownSplitTaskTabIntoView(group, behavior = "smooth") {
  nextTick(() => {
    const pane = getDownSplitPane(group);
    const ui = getDownSplitTabUi(group);
    scrollTabIntoView(
      ui.viewport,
      ".split-task-tab",
      pane.activeTabId,
      behavior
    );
  });
}

function updateEditorConWidth() {
  editorConWidth.value = editorConRef.value?.clientWidth || 0;
}

function refreshTaskTabLayout(behavior = "smooth") {
  updateEditorConWidth();
  updateTaskTabOverflow();
  scrollActiveTaskTabIntoView(behavior);
  updateSplitTaskTabOverflow();
  scrollActiveSplitTaskTabIntoView(behavior);
  updateDownSplitTaskTabOverflow("primary");
  updateDownSplitTaskTabOverflow("split");
  scrollActiveDownSplitTaskTabIntoView("primary", behavior);
  scrollActiveDownSplitTaskTabIntoView("split", behavior);
}

function handleTaskWindowResize() {
  refreshTaskTabLayout();
}

function handleTaskTabsWheel(event) {
  const viewport = taskTabsViewport.value;
  if (!viewport) return;
  const delta =
    Math.abs(event.deltaX) > Math.abs(event.deltaY)
      ? event.deltaX
      : event.deltaY;
  viewport.scrollLeft += delta;
}

function handleSplitTaskTabsWheel(event) {
  const viewport = splitTabsViewport.value;
  if (!viewport) return;
  const delta =
    Math.abs(event.deltaX) > Math.abs(event.deltaY)
      ? event.deltaX
      : event.deltaY;
  viewport.scrollLeft += delta;
}

function handleDownSplitTaskTabsWheel(event, group) {
  const viewport = getDownSplitTabUi(group).viewport;
  if (!viewport) return;
  const delta =
    Math.abs(event.deltaX) > Math.abs(event.deltaY)
      ? event.deltaX
      : event.deltaY;
  viewport.scrollLeft += delta;
}

function handleTaskTrackWheel(event, group) {
  if (group === "split") {
    handleSplitTaskTabsWheel(event);
    return;
  }
  handleTaskTabsWheel(event);
}

function toggleTaskTabDropdown() {
  taskTabDropdownVisible.value = !taskTabDropdownVisible.value;
}

function toggleSplitTaskTabDropdown() {
  splitTaskTabDropdownVisible.value = !splitTaskTabDropdownVisible.value;
}

function toggleDownSplitTaskTabDropdown(group) {
  const ui = getDownSplitTabUi(group);
  ui.dropdownVisible = !ui.dropdownVisible;
}

function closeTaskTabDropdown() {
  taskTabDropdownVisible.value = false;
}

function closeSplitTaskTabDropdown() {
  splitTaskTabDropdownVisible.value = false;
}

function closeDownSplitTaskTabDropdown(group) {
  getDownSplitTabUi(group).dropdownVisible = false;
}

function closeAllDownSplitTaskTabDropdowns() {
  closeDownSplitTaskTabDropdown("primary");
  closeDownSplitTaskTabDropdown("split");
}

function closeTaskTabContextMenu() {
  taskTabContextMenuVisible.value = false;
  taskTabContextMenuTab.value = null;
  taskTabContextMenuGroup.value = "primary";
}

function handleDocumentClick() {
  closeTaskTabDropdown();
  closeSplitTaskTabDropdown();
  closeAllDownSplitTaskTabDropdowns();
  closeTaskTabContextMenu();
}

function switchTaskTabFromDropdown(tab) {
  switchTaskTab(tab);
  closeTaskTabDropdown();
  scrollActiveTaskTabIntoView("smooth");
}

function closeTaskTabFromDropdown(tab) {
  closeTaskTab(tab);
  closeTaskTabDropdown();
}

function switchSplitTaskTabFromDropdown(tab) {
  switchSplitTaskTab(tab);
  closeSplitTaskTabDropdown();
  scrollActiveSplitTaskTabIntoView("smooth");
}

function closeSplitTaskTabFromDropdown(tab) {
  closeSplitTaskTab(tab);
  closeSplitTaskTabDropdown();
}

function switchDownSplitTaskTabFromDropdown(group, tab) {
  switchDownSplitTaskTab(group, tab);
  closeDownSplitTaskTabDropdown(group);
  scrollActiveDownSplitTaskTabIntoView(group, "smooth");
}

function closeDownSplitTaskTabFromDropdown(group, tab) {
  closeDownSplitTaskTab(group, tab);
  closeDownSplitTaskTabDropdown(group);
}

function openTaskTabContextMenu(event, tab, group = "primary") {
  taskTabDropdownVisible.value = false;
  splitTaskTabDropdownVisible.value = false;
  closeAllDownSplitTaskTabDropdowns();
  taskTabContextMenuTab.value = tab;
  taskTabContextMenuGroup.value = group;
  taskTabContextMenuStyle.value = {
    left: `${event.clientX}px`,
    top: `${event.clientY}px`,
  };
  taskTabContextMenuVisible.value = true;
}

function buildTaskNodeFromTab(tab) {
  return {
    nodeType: "DEV_TASK",
    id: tab?.id,
    treeId: tab?.id,
    name: tab?.name,
    label: tab?.name,
    raw: {
      ...(tab?.nodeData || tab?.form?.taskConfig || {}),
      id: tab?.id,
      name: tab?.name,
      type: "3",
    },
  };
}

function getRecentTabFromNode(node = {}) {
  const tabId = getTaskTabId(
    node.tabId || node.raw?._tab?.id || node.raw?.id || node.id || node.treeId
  );
  return (
    openedTaskTabs.value.find((item) => item.id === tabId) ||
    node.raw?._tab ||
    null
  );
}

async function handleTaskTabContextCommand(command) {
  const tab = taskTabContextMenuTab.value;
  const group = taskTabContextMenuGroup.value;
  closeTaskTabContextMenu();
  if (!tab) return;
  if (command === "debug") return handleDebug(tab);
  if (["run", "config", "schedule", "rename"].includes(command)) {
    await handleResourceNodeMenuCommand({
      command,
      node: buildTaskNodeFromTab(tab),
    });
    return;
  }
  if (command === "split-right" || command === "split-down") {
    if (
      command === "split-down" &&
      splitPane.value.visible &&
      splitPane.value.direction === "right"
    ) {
      openDownSplitPane(tab, getDownSplitTargetGroup(group));
      return;
    }
    openSplitPane(tab, command === "split-right" ? "right" : "down");
    return;
  }
  if (command === "close") {
    if (group.endsWith("-down")) {
      closeDownSplitTaskTab(getDownSplitTargetGroup(group), tab);
      return;
    }
    group === "split" ? closeSplitTaskTab(tab) : closeTaskTab(tab);
    return;
  }
  if (command === "close-others") {
    if (group.endsWith("-down")) {
      closeOtherDownSplitTaskTabs(getDownSplitTargetGroup(group), tab);
      return;
    }
    group === "split" ? closeOtherSplitTaskTabs(tab) : closeOtherTaskTabs(tab);
  }
}

async function handleRecentTaskTabCommand(command, node) {
  const tab = getRecentTabFromNode(node);
  if (!tab) return;
  if (command === "debug") return handleDebug(tab);
  if (["run", "config", "schedule", "rename"].includes(command)) {
    await handleResourceNodeMenuCommand({
      command,
      node: buildTaskNodeFromTab(tab),
    });
    return;
  }
  if (command === "split-right" || command === "split-down") {
    if (
      command === "split-down" &&
      splitPane.value.visible &&
      splitPane.value.direction === "right"
    ) {
      openDownSplitPane(tab, "primary");
      return;
    }
    openSplitPane(tab, command === "split-right" ? "right" : "down");
    return;
  }
  if (command === "close") {
    closeTaskTab(tab);
    return;
  }
  if (command === "close-others") {
    closeOtherTaskTabs(tab);
  }
}

function getDownSplitTargetGroup(group = activeEditorGroup.value) {
  return String(group || "").startsWith("split") ? "split" : "primary";
}

function migrateTopDownSplitToPrimaryGroup() {
  if (!splitPane.value.visible || splitPane.value.direction !== "down") return;
  const pane = downSplitPanes.value.primary;
  pane.visible = true;
  pane.tabs = cloneData(splitPane.value.tabs || []);
  pane.activeTabId = splitPane.value.activeTabId || pane.tabs[0]?.id || "";
  pane.size = splitDownPrimarySize.value;
}

function openSplitPane(tab, direction) {
  if (!tab) return;
  saveActiveTaskTabState();
  const splitTab = getTaskTabForSplit(tab);
  if (splitPane.value.visible && splitPane.value.direction === direction) {
    upsertSplitTaskTab(splitTab);
    activeEditorGroup.value = "split";
    nextTick(() => {
      refreshTaskTabLayout();
      syncAllEditorMinimap();
    });
    return;
  }
  if (direction === "right") {
    migrateTopDownSplitToPrimaryGroup();
  }
  splitPane.value = {
    visible: true,
    direction,
    tabs: [splitTab],
    activeTabId: splitTab.id,
  };
  activeEditorGroup.value = "split";
  nextTick(() => {
    refreshTaskTabLayout();
    syncAllEditorMinimap();
  });
}

function changeSplitPaneTextarea(value) {
  const tab = activeSplitTab.value;
  if (!tab || tab.id === activeTaskTabId.value) {
    changeTextarea(value);
    return;
  }
  tab.form = {
    ...(tab.form || {}),
    sql: value,
  };
  tab.hasUnsavedChanges = taskHasChanges(tab.form, tab.savedSqlSnapshot ?? "");
  nextTick(refreshSplitSyntaxMarkers);
}

function changeDownSplitPaneTextarea(group, value) {
  const tab = getActiveDownSplitTab(group);
  if (!tab) return;
  if (group === "primary" && tab.id === activeTaskTabId.value) {
    changeTextarea(value);
    return;
  }
  if (group === "split" && tab.id === splitPane.value.activeTabId) {
    changeSplitPaneTextarea(value);
    return;
  }
  tab.form = {
    ...(tab.form || {}),
    sql: value,
  };
  tab.hasUnsavedChanges = taskHasChanges(tab.form, tab.savedSqlSnapshot ?? "");
  nextTick(() => refreshDownSplitSyntaxMarkers(group));
}

function setActiveEditorGroup(group) {
  activeEditorGroup.value = group;
}

function getTaskTabForSplit(tab) {
  if (tab?.id === activeTaskTabId.value) {
    return createCurrentTaskTabData(tab);
  }
  const openedTab = openedTaskTabs.value.find((item) => item.id === tab?.id);
  return cloneData(openedTab || tab);
}

function switchSplitTaskTab(tab) {
  if (!tab) return;
  activeEditorGroup.value = "split";
  splitPane.value.activeTabId = tab.id;
  nextTick(() => {
    refreshTaskTabLayout();
    syncAllEditorMinimap();
    refreshSplitSyntaxMarkers();
  });
}

function closeSplitTaskTab(tab) {
  if (!tab) return;
  const tabs = splitPane.value.tabs || [];
  const closeIndex = tabs.findIndex((item) => item.id === tab.id);
  if (closeIndex === -1) return;
  tabs.splice(closeIndex, 1);
  if (!tabs.length) {
    splitPane.value = {
      visible: false,
      direction: "",
      tabs: [],
      activeTabId: "",
    };
    activeEditorGroup.value = "primary";
    refreshTaskTabLayout();
    return;
  }
  if (splitPane.value.activeTabId === tab.id) {
    const nextTab = tabs[closeIndex] || tabs[closeIndex - 1];
    splitPane.value.activeTabId = nextTab.id;
  }
  refreshTaskTabLayout();
}

function closeOtherSplitTaskTabs(tab) {
  if (!tab) return;
  const targetTab =
    splitPane.value.tabs.find((item) => item.id === tab.id) || tab;
  splitPane.value.tabs = [targetTab];
  splitPane.value.activeTabId = targetTab.id;
  refreshTaskTabLayout();
}

function upsertSplitTaskTab(tabData) {
  const index = splitPane.value.tabs.findIndex(
    (item) => item.id === tabData.id
  );
  if (index > -1) {
    splitPane.value.tabs.splice(index, 1, {
      ...splitPane.value.tabs[index],
      ...tabData,
    });
  } else {
    splitPane.value.tabs.push(tabData);
  }
  splitPane.value.activeTabId = tabData.id;
  refreshTaskTabLayout();
}

function loadSplitTaskById(taskId, path = []) {
  const tabId = getTaskTabId(taskId);
  const openedTab = splitPane.value.tabs.find((item) => item.id === tabId);
  if (openedTab) {
    switchSplitTaskTab(openedTab);
    return Promise.resolve();
  }
  loading.value = true;
  return etlTask(taskId)
    .then((response) => {
      if (!response?.data) return;
      const tabData = createTaskTabData(response.data, taskId, {
        path: path.length ? path : undefined,
      });
      upsertSplitTaskTab(tabData);
      activeEditorGroup.value = "split";
    })
    .finally(() => {
      loading.value = false;
    });
}

function openDownSplitPane(tab, group = "primary") {
  if (!tab) return;
  saveActiveTaskTabState();
  const pane = getDownSplitPane(group);
  const splitTab = getTaskTabForSplit(tab);
  const index = pane.tabs.findIndex((item) => item.id === splitTab.id);
  if (index > -1) {
    pane.tabs.splice(index, 1, {
      ...pane.tabs[index],
      ...splitTab,
    });
  } else {
    pane.tabs.push(splitTab);
  }
  pane.visible = true;
  pane.activeTabId = splitTab.id;
  activeEditorGroup.value = `${group}-down`;
  refreshTaskTabLayout();
}

function switchDownSplitTaskTab(group, tab) {
  if (!tab) return;
  const pane = getDownSplitPane(group);
  activeEditorGroup.value = `${group}-down`;
  pane.activeTabId = tab.id;
  refreshTaskTabLayout();
  nextTick(() => refreshDownSplitSyntaxMarkers(group));
}

function closeDownSplitTaskTab(group, tab) {
  if (!tab) return;
  const pane = getDownSplitPane(group);
  const closeIndex = pane.tabs.findIndex((item) => item.id === tab.id);
  if (closeIndex === -1) return;
  pane.tabs.splice(closeIndex, 1);
  if (!pane.tabs.length) {
    pane.visible = false;
    pane.activeTabId = "";
    activeEditorGroup.value = group;
    refreshTaskTabLayout();
    return;
  }
  if (pane.activeTabId === tab.id) {
    const nextTab = pane.tabs[closeIndex] || pane.tabs[closeIndex - 1];
    pane.activeTabId = nextTab.id;
  }
  refreshTaskTabLayout();
}

function closeOtherDownSplitTaskTabs(group, tab) {
  if (!tab) return;
  const pane = getDownSplitPane(group);
  const targetTab = pane.tabs.find((item) => item.id === tab.id) || tab;
  pane.tabs = [targetTab];
  pane.activeTabId = targetTab.id;
  refreshTaskTabLayout();
}

function upsertDownSplitTaskTab(group, tabData) {
  const pane = getDownSplitPane(group);
  const index = pane.tabs.findIndex((item) => item.id === tabData.id);
  if (index > -1) {
    pane.tabs.splice(index, 1, {
      ...pane.tabs[index],
      ...tabData,
    });
  } else {
    pane.tabs.push(tabData);
  }
  pane.visible = true;
  pane.activeTabId = tabData.id;
  refreshTaskTabLayout();
}

function loadDownSplitTaskById(group, taskId, path = []) {
  const pane = getDownSplitPane(group);
  const tabId = getTaskTabId(taskId);
  const openedTab = pane.tabs.find((item) => item.id === tabId);
  if (openedTab) {
    switchDownSplitTaskTab(group, openedTab);
    return Promise.resolve();
  }
  loading.value = true;
  return etlTask(taskId)
    .then((response) => {
      if (!response?.data) return;
      const tabData = createTaskTabData(response.data, taskId, {
        path: path.length ? path : undefined,
      });
      upsertDownSplitTaskTab(group, tabData);
      activeEditorGroup.value = `${group}-down`;
    })
    .finally(() => {
      loading.value = false;
    });
}

function handleSplitEditorReady(editor, monacoIns) {
  editorMarkerRefs.split = {
    editor,
    monaco: monacoIns,
  };
  bindOnlineTaskSqlReadOnlyWarning(editor, () => activeSplitTab.value);
  refreshSplitSyntaxMarkers();
  syncAllEditorMinimap();
}

function handleDownSplitEditorReady(group, editor, monacoIns) {
  editorMarkerRefs.down[group] = {
    editor,
    monaco: monacoIns,
  };
  bindOnlineTaskSqlReadOnlyWarning(editor, () => getActiveDownSplitTab(group));
  refreshDownSplitSyntaxMarkers(group);
  nextTick(() => {
    downSplitEditorRefs.value[group]?.setMinimapEnabled?.(minimapVisible.value);
  });
}

function startSplitDownResize() {
  if (splitPane.value.direction !== "down") return;
  splitDownResizing.value = true;
  document.body.classList.add("develop-split-resizing");
  window.addEventListener("mousemove", handleSplitDownResizeMove);
  window.addEventListener("mouseup", stopSplitDownResize);
}

function handleSplitDownResizeMove(event) {
  if (!splitDownResizing.value || !editorMain.value) return;
  const rect = editorMain.value.getBoundingClientRect();
  if (!rect.height) return;
  const nextSize = ((event.clientY - rect.top) / rect.height) * 100;
  splitDownPrimarySize.value = Math.min(75, Math.max(25, nextSize));
}

function stopSplitDownResize() {
  splitDownResizing.value = false;
  document.body.classList.remove("develop-split-resizing");
  window.removeEventListener("mousemove", handleSplitDownResizeMove);
  window.removeEventListener("mouseup", stopSplitDownResize);
}

function startGroupDownResize(group, event) {
  const pane = getDownSplitPane(group);
  if (!pane.visible) return;
  groupDownResizing.value = group;
  groupDownResizeRect.value =
    event?.currentTarget?.parentElement?.getBoundingClientRect?.() || null;
  document.body.classList.add("develop-split-resizing");
  window.addEventListener("mousemove", handleGroupDownResizeMove);
  window.addEventListener("mouseup", stopGroupDownResize);
}

function handleGroupDownResizeMove(event) {
  const group = groupDownResizing.value;
  const rect = groupDownResizeRect.value;
  if (!group || !rect?.height) return;
  const nextSize = ((event.clientY - rect.top) / rect.height) * 100;
  getDownSplitPane(group).size = Math.min(75, Math.max(25, nextSize));
}

function stopGroupDownResize() {
  groupDownResizing.value = "";
  groupDownResizeRect.value = null;
  document.body.classList.remove("develop-split-resizing");
  window.removeEventListener("mousemove", handleGroupDownResizeMove);
  window.removeEventListener("mouseup", stopGroupDownResize);
}

function startSplitRightResize() {
  if (splitPane.value.direction !== "right") return;
  splitRightResizing.value = true;
  document.body.classList.add("develop-split-resizing-x");
  window.addEventListener("mousemove", handleSplitRightResizeMove);
  window.addEventListener("mouseup", stopSplitRightResize);
}

function handleSplitRightResizeMove(event) {
  if (!splitRightResizing.value || !editorMain.value) return;
  const rect = editorMain.value.getBoundingClientRect();
  if (!rect.width) return;
  const nextSize = ((event.clientX - rect.left) / rect.width) * 100;
  splitRightPrimarySize.value = Math.min(75, Math.max(25, nextSize));
  refreshTaskTabLayout();
}

function stopSplitRightResize() {
  splitRightResizing.value = false;
  document.body.classList.remove("develop-split-resizing-x");
  window.removeEventListener("mousemove", handleSplitRightResizeMove);
  window.removeEventListener("mouseup", stopSplitRightResize);
}

function handleTaskTabDragStart(event, tab) {
  draggingTaskTabId.value = tab.id;
  event.dataTransfer.effectAllowed = "move";
  event.dataTransfer.setData("text/plain", tab.id);
}

function handleTaskTabDrop(targetTab) {
  const sourceId = draggingTaskTabId.value;
  if (!sourceId || sourceId === targetTab.id) return;
  const sourceIndex = openedTaskTabs.value.findIndex(
    (item) => item.id === sourceId
  );
  const targetIndex = openedTaskTabs.value.findIndex(
    (item) => item.id === targetTab.id
  );
  if (sourceIndex === -1 || targetIndex === -1) return;
  const [sourceTab] = openedTaskTabs.value.splice(sourceIndex, 1);
  openedTaskTabs.value.splice(targetIndex, 0, sourceTab);
  refreshTaskTabLayout();
}

function handleTaskTabDragEnd() {
  draggingTaskTabId.value = "";
}

function handleSplitTaskTabDragStart(event, tab) {
  splitDraggingTaskTabId.value = tab.id;
  event.dataTransfer.effectAllowed = "move";
  event.dataTransfer.setData("text/plain", tab.id);
}

function handleSplitTaskTabDrop(targetTab) {
  const sourceId = splitDraggingTaskTabId.value;
  if (!sourceId || sourceId === targetTab.id) return;
  const tabs = splitPane.value.tabs || [];
  const sourceIndex = tabs.findIndex((item) => item.id === sourceId);
  const targetIndex = tabs.findIndex((item) => item.id === targetTab.id);
  if (sourceIndex === -1 || targetIndex === -1) return;
  const [sourceTab] = tabs.splice(sourceIndex, 1);
  tabs.splice(targetIndex, 0, sourceTab);
  refreshTaskTabLayout();
}

function handleSplitTaskTabDragEnd() {
  splitDraggingTaskTabId.value = "";
}

function handleSplitTaskTabAdd() {
  activeEditorGroup.value = "split";
  openCreateTaskDialog();
}

function handleDownSplitTaskTabDragStart(event, group, tab) {
  const ui = getDownSplitTabUi(group);
  ui.draggingId = tab.id;
  event.dataTransfer.effectAllowed = "move";
  event.dataTransfer.setData("text/plain", tab.id);
}

function handleDownSplitTaskTabDrop(group, targetTab) {
  const pane = getDownSplitPane(group);
  const ui = getDownSplitTabUi(group);
  const sourceId = ui.draggingId;
  if (!sourceId || sourceId === targetTab.id) return;
  const sourceIndex = pane.tabs.findIndex((item) => item.id === sourceId);
  const targetIndex = pane.tabs.findIndex((item) => item.id === targetTab.id);
  if (sourceIndex === -1 || targetIndex === -1) return;
  const [sourceTab] = pane.tabs.splice(sourceIndex, 1);
  pane.tabs.splice(targetIndex, 0, sourceTab);
  refreshTaskTabLayout();
}

function handleDownSplitTaskTabDragEnd(group) {
  getDownSplitTabUi(group).draggingId = "";
}

function handleDownSplitTaskTabAdd(group) {
  activeEditorGroup.value = `${group}-down`;
  openCreateTaskDialog();
}
// 监听 id 变化
watch(
  [() => route.query.id, () => userStore.projectCode],
  ([newId, newCode], [oldId, oldCode]) => {
    if (newId) {
      id = newId || 1;
      const normalizedId = String(id);
      const currentFormTaskId = String(form.value?.id || "");
      const projectChanged = newCode !== oldCode;
      if (
        id &&
        (projectChanged ||
          normalizedId !== activeTaskTabId.value ||
          normalizedId !== currentFormTaskId)
      ) {
        getList();
      }
    }

    if (newCode && newCode !== oldCode) {
      getDeptTree();
    }
  }
);
watch(
  () => taskTabs.value.map((item) => item.id).join(","),
  () => refreshTaskTabLayout(),
  { flush: "post" }
);
let loadings = ref(false);
let sql = ref();
const leftWidth = ref(280);
const resourceTreeRef = ref(null);
const resourcePaneShellRef = ref(null);
const isResourcePaneFloating = ref(false);
const RESOURCE_PANE_FLOATING_MIN_WIDTH = 300;
const resourcePanePosition = ref({
  left: 225,
  top: 110,
  width: RESOURCE_PANE_FLOATING_MIN_WIDTH,
  height: 640,
});
const currentTaskPath = ref([]);
let resourcePaneDragState = null;
const resourcePaneFloatingWidth = computed(() =>
  Math.max(
    RESOURCE_PANE_FLOATING_MIN_WIDTH,
    resourcePanePosition.value.width || leftWidth.value
  )
);
const resourcePaneFloatingPanelStyle = computed(() => {
  if (!isResourcePaneFloating.value) return {};
  return {
    left: `${resourcePanePosition.value.left}px`,
    top: `${resourcePanePosition.value.top}px`,
    width: `${resourcePaneFloatingWidth.value}px`,
    height: `${resourcePanePosition.value.height}px`,
  };
});
const rightPanelShellRef = ref(null);
const isRightPanelFloating = ref(false);
const rightPanelPosition = ref({
  left: 1515,
  top: 110,
  width: RIGHT_PANEL_DEFAULT_WIDTH,
  height: 640,
});
let rightPanelDragState = null;
let rightPanelResizeState = null;
const editorStatus = ref({
  line: 1,
  column: 1,
  tabSize: 4,
  insertSpaces: true,
  eol: "LF",
});
const syntaxCheckState = ref({
  valid: true,
  errors: [],
  warnings: [],
});
const editorMarkerRefs = {
  primary: {
    editor: null,
    monaco: null,
  },
  split: {
    editor: null,
    monaco: null,
  },
  down: {},
};
const SQL_MARKER_OWNER = "qdata-light-sql-syntax";
const syntaxCheckTitle = computed(() => {
  if (syntaxCheckState.value.valid && !syntaxCheckState.value.warnings.length) {
    return "语法检测通过";
  }
  const issues = syntaxCheckState.value.errors.length
    ? syntaxCheckState.value.errors
    : syntaxCheckState.value.warnings;
  return issues
    .slice(0, 3)
    .map((item) => `第${item.line}行：${item.message}`)
    .join("\n");
});
const syntaxCheckStatusText = computed(() => {
  if (!syntaxCheckState.value.valid) return "语法检测未通过";
  if (syntaxCheckState.value.warnings.length) return "语法检测有提示";
  return "语法检测通过";
});
const syntaxCheckIcon = computed(() =>
  syntaxCheckState.value.valid ? syntaxPassedIcon : syntaxFailedIcon
);
const statusPathText = computed(() => {
  const path = currentTaskPath.value.filter(Boolean);
  if (path.length) return path.join(" > ");
  const fallbackPath = buildTaskPathFromDetail();
  return fallbackPath.length ? fallbackPath.join(" > ") : "数据开发任务";
});
const datasourceTypeText = computed(() => {
  const type = datasourceTypeCode.value;
  if (!type) return "-";
  return (
    developTaskTypeData.find(
      (item) => item.value === type || item.type === type
    )?.label || type
  );
});
const datasourceTypeCode = computed(() => {
  const type =
    configViewRef.value?.form?.typaCode ||
    nodeData.value?.typaCode ||
    form.value?.typaCode ||
    "";
  return type;
});
const datasourceTypeIcon = computed(() => {
  const type = datasourceTypeCode.value;
  return type ? getDatasourceIcon(type) : "";
});

function buildPathFromTreeNode(node) {
  const path = [];
  let current = node;
  while (current && current.level > 0) {
    const label = current.data?.label || current.label;
    if (label) {
      path.unshift(label);
    }
    current = current.parent;
  }
  return path;
}

function findCategoryPathByCode(list = [], code) {
  if (!code) return [];
  for (const item of list) {
    const itemCode = item.code || item.value;
    if (itemCode === code) {
      return [item.name || item.label].filter(Boolean);
    }
    const childPath = findCategoryPathByCode(item.children || [], code);
    if (childPath.length) {
      return [item.name || item.label, ...childPath].filter(Boolean);
    }
  }
  return [];
}

function buildTaskPathFromDetail(taskData = form.value) {
  const taskConfig = taskData?.taskConfig || nodeData.value || {};
  const catCode =
    taskConfig.catCode || taskData?.catCode || nodeData.value?.catCode;
  const categoryRoots =
    deptOptions.value?.[0]?.children || deptOptions.value || [];
  const categoryPath = findCategoryPathByCode(categoryRoots, catCode);
  const taskName = taskConfig.name || nodeData.value?.name || taskData?.name;
  return [...categoryPath, taskName].filter(Boolean);
}

function handleResourceNodeClick(data, node) {
  const taskId = getTaskIdFromResourceNode(data);
  if (!taskId) return;
  const nextPath = buildPathFromTreeNode(node);
  activeEditorGroup.value = "primary";
  if (nextPath.length) {
    currentTaskPath.value = nextPath;
  }
  const tabId = getTaskTabId(taskId);
  const openedTab = openedTaskTabs.value.find((item) => item.id === tabId);
  if (openedTab) {
    switchTaskTab(openedTab);
    return;
  }
  saveActiveTaskTabState();
  loadTaskById(taskId);
}

function startResourcePaneDrag(event) {
  if (event.button !== 0) return;
  const panel = resourcePaneShellRef.value?.querySelector?.(".category-panel");
  const rect = panel?.getBoundingClientRect?.();
  if (!rect) return;
  const panelWidth = isResourcePaneFloating.value
    ? rect.width || resourcePaneFloatingWidth.value
    : Math.max(RESOURCE_PANE_FLOATING_MIN_WIDTH, leftWidth.value);
  resourcePaneDragState = {
    startX: event.clientX,
    startY: event.clientY,
    initialLeft: rect.left,
    initialTop: rect.top,
    width: panelWidth,
    height: Math.max(360, rect.height || window.innerHeight - rect.top - 28),
    floatingAtStart: isResourcePaneFloating.value,
  };
  document.body.style.userSelect = "none";
  document.addEventListener("mousemove", updateResourcePaneDrag);
  document.addEventListener("mouseup", stopResourcePaneDrag);
}

function updateResourcePaneDrag(event) {
  if (!resourcePaneDragState) return;
  const deltaX = event.clientX - resourcePaneDragState.startX;
  const deltaY = event.clientY - resourcePaneDragState.startY;
  if (
    !resourcePaneDragState.floatingAtStart &&
    Math.abs(deltaX) < 4 &&
    Math.abs(deltaY) < 4
  ) {
    return;
  }
  if (!isResourcePaneFloating.value) {
    isResourcePaneFloating.value = true;
    resourcePanePosition.value = {
      left: resourcePaneDragState.initialLeft,
      top: resourcePaneDragState.initialTop,
      width: resourcePaneDragState.width,
      height: resourcePaneDragState.height,
    };
  }
  resourcePanePosition.value = {
    ...resourcePanePosition.value,
    left: resourcePaneDragState.initialLeft + deltaX,
    top: resourcePaneDragState.initialTop + deltaY,
    width: resourcePaneDragState.width,
    height: resourcePaneDragState.height,
  };
}

function stopResourcePaneDrag() {
  resourcePaneDragState = null;
  document.body.style.userSelect = "";
  document.removeEventListener("mousemove", updateResourcePaneDrag);
  document.removeEventListener("mouseup", stopResourcePaneDrag);
}

function dockResourcePane() {
  isResourcePaneFloating.value = false;
  nextTick(() => {
    resourceTreeRef.value?.expandCategoryPanel?.();
  });
}

function getCurrentLocateTask() {
  const activeTab = openedTaskTabs.value.find(
    (item) => item.id === activeTaskTabId.value
  );
  return {
    id:
      activeTab?.form?.id ||
      activeTab?.nodeData?.id ||
      form.value?.id ||
      nodeData.value?.id ||
      activeTaskTabId.value,
    name:
      activeTab?.nodeData?.name ||
      activeTab?.form?.taskConfig?.name ||
      activeTab?.name ||
      nodeData.value?.name ||
      form.value?.taskConfig?.name ||
      form.value?.name ||
      "",
  };
}

async function locateCurrentTaskInTree() {
  const task = getCurrentLocateTask();
  if (!task.id || task.id === "draft") return;
  resourceTreeRef.value?.expandCategoryPanel?.();
  await nextTick();
  await resourceTreeRef.value?.locateTaskNode?.(task);
}

function minimizeResourcePane() {
  resourceTreeRef.value?.collapseCategoryPanel?.();
}

// 拖动面板前先收起已展开的下拉/弹层，避免弹层停在原地和面板错位
function closeActivePopovers() {
  const activeEl = document.activeElement;
  if (activeEl && typeof activeEl.blur === "function") {
    activeEl.blur();
  }
  // Element Plus 的「点击外部关闭」靠 mousedown + mouseup 成对触发，这里补一对合成事件
  ["mousedown", "mouseup"].forEach((type) => {
    document.body.dispatchEvent(new MouseEvent(type, { bubbles: true }));
  });
}

function startRightPanelDrag(event) {
  if (event.button !== 0) return;
  const panel = rightPanelShellRef.value;
  const rect = panel?.getBoundingClientRect?.();
  if (!rect) return;
  closeActivePopovers();
  rightPanelDragState = {
    startX: event.clientX,
    startY: event.clientY,
    initialLeft: rect.left,
    initialTop: rect.top,
    width: rect.width || rightPanelWidth.value,
    height: Math.max(360, rect.height || window.innerHeight - rect.top - 28),
    floatingAtStart: isRightPanelFloating.value,
  };
  document.body.style.userSelect = "none";
  document.addEventListener("mousemove", updateRightPanelDrag);
  document.addEventListener("mouseup", stopRightPanelDrag);
}

function updateRightPanelDrag(event) {
  if (!rightPanelDragState) return;
  const deltaX = event.clientX - rightPanelDragState.startX;
  const deltaY = event.clientY - rightPanelDragState.startY;
  if (
    !rightPanelDragState.floatingAtStart &&
    Math.abs(deltaX) < 4 &&
    Math.abs(deltaY) < 4
  ) {
    return;
  }
  if (!isRightPanelFloating.value) {
    isRightPanelFloating.value = true;
  }
  rightPanelPosition.value = {
    left: rightPanelDragState.initialLeft + deltaX,
    top: rightPanelDragState.initialTop + deltaY,
    width: rightPanelDragState.width,
    height: rightPanelDragState.height,
  };
}

function stopRightPanelDrag() {
  rightPanelDragState = null;
  document.body.style.userSelect = "";
  document.removeEventListener("mousemove", updateRightPanelDrag);
  document.removeEventListener("mouseup", stopRightPanelDrag);
}

function dockRightPanel() {
  isRightPanelFloating.value = false;
}

function minimizeRightPanel() {
  activeValueR.value = { name: "" };
}

function handleEditorCursorChange(position) {
  editorStatus.value = {
    ...editorStatus.value,
    line: position?.line || 1,
    column: position?.column || 1,
  };
}

function handleEditorModelInfoChange(info) {
  editorStatus.value = {
    ...editorStatus.value,
    ...info,
  };
}

function toMonacoMarkers(issues = [], monacoIns) {
  return issues.map((item) => ({
    severity:
      item.severity === "warning"
        ? monacoIns?.MarkerSeverity?.Warning || 4
        : monacoIns?.MarkerSeverity?.Error || 8,
    message: item.message,
    startLineNumber: item.line,
    startColumn: item.column,
    endLineNumber: item.endLine,
    endColumn: item.endColumn,
  }));
}

function updateEditorSyntaxMarkers(editor, monacoIns, sqlText = "") {
  const model = editor?.getModel?.();
  if (!model || !monacoIns?.editor?.setModelMarkers) return [];
  if (model.getLanguageId() === "python") return [];
  const issues = runLightSqlSyntaxCheck(sqlText);
  monacoIns.editor.setModelMarkers(
    model,
    SQL_MARKER_OWNER,
    toMonacoMarkers(issues, monacoIns)
  );
  return issues;
}

function clearEditorSyntaxMarkers(editor, monacoIns) {
  const model = editor?.getModel?.();
  if (model && monacoIns?.editor?.setModelMarkers) {
    monacoIns.editor.setModelMarkers(model, SQL_MARKER_OWNER, []);
  }
}

function updateMainSyntaxStatus(
  issues = runLightSqlSyntaxCheck(form.value.sql || "")
) {
  const errors = issues.filter((item) => item.severity !== "warning");
  const warnings = issues.filter((item) => item.severity === "warning");
  syntaxCheckState.value = {
    valid: !errors.length,
    errors,
    warnings,
  };
}

function refreshPrimarySyntaxMarkers() {
  const refs = editorMarkerRefs.primary;
  if (currentShell.value) {
    clearEditorSyntaxMarkers(refs.editor, refs.monaco);
    updateMainSyntaxStatus([]);
    return;
  }
  const issues = updateEditorSyntaxMarkers(
    refs.editor,
    refs.monaco,
    form.value.sql || ""
  );
  updateMainSyntaxStatus(issues);
}

function refreshSplitSyntaxMarkers() {
  const refs = editorMarkerRefs.split;
  const tab = splitPane.value.tabs.find((item) => item.id === splitPane.value.activeTabId);
  if (isShellTab(tab)) {
    clearEditorSyntaxMarkers(refs.editor, refs.monaco);
    return;
  }
  const sqlText = tab?.form?.sql || "";
  updateEditorSyntaxMarkers(refs.editor, refs.monaco, sqlText);
}

function refreshDownSplitSyntaxMarkers(group) {
  const refs = editorMarkerRefs.down[group];
  const pane = getDownSplitPane(group);
  const tab = pane.tabs.find((item) => item.id === pane.activeTabId);
  if (isShellTab(tab)) {
    clearEditorSyntaxMarkers(refs?.editor, refs?.monaco);
    return;
  }
  const sqlText = tab?.form?.sql || "";
  updateEditorSyntaxMarkers(refs?.editor, refs?.monaco, sqlText);
}

function refreshAllSyntaxMarkers() {
  refreshPrimarySyntaxMarkers();
  refreshSplitSyntaxMarkers();
  Object.keys(editorMarkerRefs.down).forEach(refreshDownSplitSyntaxMarkers);
}

function getCatCodeFromResourceNode(data) {
  if (!data) return "";
  if (data.nodeType === "DEV_CAT") {
    return data.raw?.code || data.code || "";
  }
  if (
    data.nodeType === "DEV_TASK" ||
    data.raw?.type === "3" ||
    data.type === "3"
  ) {
    return data.raw?.catCode || data.catCode || "";
  }
  return "";
}

async function ensureResourceTaskActive(data) {
  const taskId = getTaskIdFromResourceNode(data);
  if (!taskId) {
    proxy.$modal.msgWarning("请选择具体任务");
    return false;
  }
  const tabId = getTaskTabId(taskId);
  const openedTab = openedTaskTabs.value.find((item) => item.id === tabId);
  if (openedTab) {
    switchTaskTab(openedTab);
    return true;
  }
  saveActiveTaskTabState();
  await loadTaskById(taskId);
  return true;
}

function openCreateTaskDialogFromResource(data) {
  taskForm.value = {};
  const catCode = getCatCodeFromResourceNode(data);
  if (catCode) {
    taskForm.value.catCode = catCode;
  }
  createTaskDialogVisible.value = true;
}

function getTaskNameFromResourceNode(data) {
  return data?.raw?.name || data?.name || data?.label || data?.raw?.label || "";
}

function updateTaskTabName(tab, taskName) {
  if (!tab) return;
  tab.name = taskName;
  if (tab.nodeData) {
    tab.nodeData.name = taskName;
  }
  if (tab.form) {
    tab.form.name = taskName;
    if (tab.form.taskConfig) {
      tab.form.taskConfig.name = taskName;
    }
  }
  if (Array.isArray(tab.path) && tab.path.length) {
    tab.path.splice(tab.path.length - 1, 1, taskName);
  }
}

function syncRenamedTaskState(taskId, taskName) {
  const tabId = getTaskTabId(taskId);
  openedTaskTabs.value.forEach((tab) => {
    if (tab.id === tabId) {
      updateTaskTabName(tab, taskName);
    }
  });
  splitPane.value.tabs?.forEach((tab) => {
    if (tab.id === tabId) {
      updateTaskTabName(tab, taskName);
    }
  });
  Object.values(downSplitPanes.value).forEach((pane) => {
    pane.tabs?.forEach((tab) => {
      if (tab.id === tabId) {
        updateTaskTabName(tab, taskName);
      }
    });
  });
  if (activeTaskTabId.value === tabId) {
    nodeData.value = {
      ...nodeData.value,
      name: taskName,
    };
    form.value = {
      ...form.value,
      name: taskName,
      taskConfig: {
        ...(form.value?.taskConfig || {}),
        name: taskName,
      },
    };
    if (currentTaskPath.value.length) {
      currentTaskPath.value = [...currentTaskPath.value.slice(0, -1), taskName];
    }
    refreshTaskPanels(form.value);
  }
  refreshTaskTabLayout();
}

async function handleRenameResourceTask(data) {
  if (taskRenaming.value) {
    proxy.$modal.msgWarning("任务正在重命名中，请稍后");
    return;
  }
  const taskId = getTaskIdFromResourceNode(data);
  if (!taskId) {
    proxy.$modal.msgWarning("请选择具体任务");
    return;
  }
  const currentName = String(getTaskNameFromResourceNode(data) || "").trim();
  let renamedTaskName = currentName;
  try {
    await ElMessageBox.prompt("", "重命名", {
      inputValue: currentName,
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      closeOnClickModal: false,
      closeOnPressEscape: false,
      inputValidator: (value) =>
        String(value || "").trim() ? true : "任务名称不能为空",
      beforeClose: async (action, instance, done) => {
        if (action !== "confirm") {
          if (taskRenaming.value) return;
          done();
          return;
        }
        const nextName = String(instance.inputValue || "").trim();
        if (!nextName || nextName === currentName) {
          renamedTaskName = nextName || currentName;
          done();
          return;
        }
        taskRenaming.value = true;
        instance.confirmButtonLoading = true;
        instance.confirmButtonText = "";
        try {
          await renameDppEtlTask({
            id: taskId,
            name: nextName,
          });
          renamedTaskName = nextName;
          done();
        } catch (error) {
          proxy.$modal.msgError(error?.msg || error?.message || "重命名失败");
        } finally {
          instance.confirmButtonLoading = false;
          instance.confirmButtonText = "确定";
          taskRenaming.value = false;
        }
      },
    });
    if (!renamedTaskName || renamedTaskName === currentName) return;
    data.name = renamedTaskName;
    data.label = renamedTaskName;
    if (data.raw) {
      data.raw.name = renamedTaskName;
      data.raw.label = renamedTaskName;
    }
    syncRenamedTaskState(taskId, renamedTaskName);
    resourceTreeRef.value?.refreshTree?.();
    proxy.$modal.msgSuccess("重命名成功");
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      proxy.$modal.msgError(error?.msg || error?.message || "重命名失败");
    }
  }
}

async function handleDeleteResourceTask(data) {
  const taskId = getTaskIdFromResourceNode(data);
  if (!taskId) {
    proxy.$modal.msgWarning("请选择具体任务");
    return;
  }
  try {
    await proxy.$modal.confirm(
      '是否确认删除数据开发任务编号为"' + taskId + '"的数据项？'
    );
    loading.value = true;
    await delDppEtlTask(taskId);

    const tabId = getTaskTabId(taskId);
    const deleteIndex = openedTaskTabs.value.findIndex(
      (item) => item.id === tabId
    );
    const deletingActive = activeTaskTabId.value === tabId;
    if (deleteIndex > -1) {
      openedTaskTabs.value.splice(deleteIndex, 1);
    }
    if (deletingActive) {
      const nextTab =
        openedTaskTabs.value[deleteIndex] ||
        openedTaskTabs.value[deleteIndex - 1];
      if (nextTab) {
        restoreTaskTabState(nextTab);
      } else {
        router.back();
      }
    }
    await resourceTreeRef.value?.refreshTree?.();
    proxy.$modal.msgSuccess("删除成功");
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      proxy.$modal.msgError(error?.msg || error?.message || "删除失败");
    }
  } finally {
    loading.value = false;
  }
}

function getQueryTableName(node) {
  return (
    node?.tableName || node?.raw?.tableName || node?.name || node?.id || ""
  );
}

function quoteSqlName(name) {
  return String(name || "").trim();
}

function getColumnName(column) {
  return (
    column?.columnName || column?.name || column?.label || column?.id || ""
  );
}

async function getQueryTableColumns(node) {
  if (Array.isArray(node?.children) && node.children.length) {
    return node.children.map(getColumnName).filter(Boolean);
  }
  const tableName = getQueryTableName(node);
  if (!node?.datasourceId || !tableName) return [];
  const res = await getColumnByAssetId({
    id: node.datasourceId,
    tableName,
  }).catch(() => ({ data: [] }));
  return (res?.data || []).map(getColumnName).filter(Boolean);
}

function setEditorSql(sqlText) {
  const currentSql = form.value.sql || "";
  form.value.sql = currentSql
    ? `${currentSql.trimEnd()}\n\n${sqlText}`
    : sqlText;
  hasUnsavedChanges.value = taskHasChanges(form.value, savedSqlSnapshot.value);
}

function buildSelectSql(tableName, limit = null) {
  return `SELECT *\nFROM ${quoteSqlName(tableName)}${
    limit ? `\nLIMIT ${limit}` : ""
  };`;
}

function buildInsertSql(tableName, columns) {
  const safeColumns = columns.length ? columns : ["column1", "column2"];
  return `INSERT INTO ${quoteSqlName(tableName)} (\n  ${safeColumns.join(
    ",\n  "
  )}\n) VALUES (\n  ${safeColumns.map(() => "?").join(",\n  ")}\n);`;
}

function buildUpdateSql(tableName, columns) {
  const safeColumns = columns.length ? columns : ["column1", "column2"];
  const setColumns = safeColumns.slice(1);
  const whereColumn = safeColumns[0];
  return `UPDATE ${quoteSqlName(tableName)}\nSET\n  ${setColumns
    .map((column) => `${column} = ?`)
    .join(",\n  ")}\nWHERE ${whereColumn} = ?;`;
}

function buildDeleteSql(tableName, columns) {
  const whereColumn = columns[0] || "id";
  return `DELETE FROM ${quoteSqlName(tableName)}\nWHERE ${whereColumn} = ?;`;
}

function buildDdlSql(tableName, columns) {
  const safeColumns = columns.length ? columns : ["column1", "column2"];
  return `CREATE TABLE ${quoteSqlName(tableName)} (\n  ${safeColumns
    .map((column) => `${column} VARCHAR(255)`)
    .join(",\n  ")}\n);`;
}

async function copyTextToClipboard(text) {
  if (navigator.clipboard?.writeText) {
    await navigator.clipboard.writeText(text);
    return;
  }
  const input = document.createElement("textarea");
  input.value = text;
  input.setAttribute("readonly", "readonly");
  input.style.position = "fixed";
  input.style.opacity = "0";
  document.body.appendChild(input);
  input.select();
  document.execCommand("copy");
  document.body.removeChild(input);
}

async function handleQueryTableCommand(command, node) {
  const tableName = getQueryTableName(node);
  if (!tableName) {
    proxy.$modal.msgWarning("未获取到表名");
    return;
  }
  if (command === "query-copy-table") {
    await copyTextToClipboard(tableName);
    proxy.$modal.msgSuccess("表名已复制");
    return;
  }
  if (isPython.value) return;
  const columns = await getQueryTableColumns(node);
  if (isPython.value) return;
  const sqlMap = {
    "query-show-ddl": () => buildDdlSql(tableName, columns),
    "query-select-100": () => buildSelectSql(tableName, 100),
    "query-generate-select": () => buildSelectSql(tableName),
    "query-generate-insert": () => buildInsertSql(tableName, columns),
    "query-generate-update": () => buildUpdateSql(tableName, columns),
    "query-generate-delete": () => buildDeleteSql(tableName, columns),
  };
  const sqlText = sqlMap[command]?.();
  if (sqlText) {
    setEditorSql(sqlText);
  }
}

async function handleResourceNodeMenuCommand({ command, node }) {
  if (node?.isRecentTask || node?.raw?._isRecentTask) {
    await handleRecentTaskTabCommand(command, node);
    return;
  }
  if (command?.startsWith("query-")) {
    await handleQueryTableCommand(command, node);
    return;
  }
  const actionMap = {
    create: () => openCreateTaskDialogFromResource(node),
    "create-task": () => openCreateTaskDialogFromResource(node),
    run: async () => {
      if (await ensureResourceTaskActive(node)) {
        await handleRun();
      }
    },
    debug: async () => {
      if (await ensureResourceTaskActive(node)) {
        if (String(getTaskIdFromResourceNode(node)) !== String(getCurrentTaskId())) return;
        if (currentShell.value) {
          await handleTopAction({ key: "debug" });
        } else {
          handleDebug(currentDebugTab());
        }
      }
    },
    config: async () => {
      if (await ensureResourceTaskActive(node)) {
        // 已上线任务不允许修改配置
        if (!route.query.info && isTaskOnline(getCurrentTaskStatusContext())) {
          proxy.$modal.msgWarning("任务已上线，暂不支持修改配置");
          return;
        }
        openTaskConfigDialog();
      }
    },
    schedule: async () => {
      if (await ensureResourceTaskActive(node)) {
        openScheduleDialog();
      }
    },
    rename: () => handleRenameResourceTask(node),
    delete: () => handleDeleteResourceTask(node),
  };
  actionMap[command]?.();
}
const createTaskDialogVisible = ref(false);
let taskForm = ref({});
let openCron = ref(false);
let expression = ref("");
const PythonVersion = defineAsyncComponent(() => import("../components/PythonVersion.vue"));
const versionLoaded = ref(false);
const versionTask = ref(null);

const currentShell = computed(() => isShellTab(getCurrentTaskStatusContext()));
watch(() => form.value.shell, () => {
  if (currentShell.value) {
    hasUnsavedChanges.value = taskHasChanges(form.value, savedSqlSnapshot.value);
  }
}, { deep: true });
const shellDetailsVisible = ref(false);
const shellRunVisible = ref(false);
const shellOverrides = ref({});
const shellDebugVisible = ref(false);
const shellFormatting = ref(false);
const shellDebugResult = ref({});
const shellDebugStates = {
  DEBUG_WAITING: "dpp.shell.debugWaiting",
  DEBUG_SUBMISSION_PENDING: "dpp.shell.debugSubmissionPending",
  DEBUG_INSTANCE_MISSING: "dpp.shell.debugInstanceMissing",
};
const shellDebugState = computed(() => {
  const state = shellDebugResult.value.state;
  return shellDebugStates[state] ? t(shellDebugStates[state]) : state;
});
const publishedShellParams = computed(() => form.value.taskDefinitionList?.[0]?.taskParams?.globalParams || []);
let debugPoll;

const topActionList = computed(() => [
  {
    key: "save",
    label: "保存",
    icon: saveIcon,
    iconScale: 0.94,
    disabled: !!route.query.info || (isPython.value && currentTaskOnline.value),
  },
  {
    key: "run",
    label: "运行",
    iconComponent: VideoPlay,
    iconScale: 1.08,
    disabled: !!route.query.info || (isPython.value && !currentTaskOnline.value),
  },
  {
    key: "debug",
    label: t("dpp.python.debug"),
    icon: debugIcon,
    iconScale: 1.22,
    disabled: currentShell.value && !isPythonScript(debugTarget.value?.typaCode)
      ? !!route.query.info : !canDebug(debugTarget.value),
  },
  ...(currentShell.value ? [
    { key: "check", label: t('dpp.shell.syntaxCheck'), iconComponent: CircleCheck, disabled: !!route.query.info },
    { key: "details", label: t('dpp.shell.details'), iconComponent: Document },
  ] : []),
  {
    key: "stop",
    label: "停止",
    icon: stopIcon,
    iconScale: 1.1,
    disabled: debugConsoleActive.value ? !canStopDebug.value : !canStopCurrentTask.value,
  },
  {
    key: "format",
    label: currentShell.value ? t('dpp.shell.format') : "格式化",
    icon: formatIcon,
    iconScale: 1.22,
    disabled: !!route.query.info || formattingPython.value ||
      (currentShell.value && (currentTaskOnline.value || shellFormatting.value)) ||
      (isPythonScript(debugTarget.value?.typaCode) && isTaskSqlReadOnly(debugTarget.value)),
  },
  {
    key: "config",
    label: route.query.info ? "任务详情" : "配置",
    icon: taskConfigIcon,
    iconScale: 0.96,
    // 已上线任务不允许修改配置，只读的任务详情模式除外
    disabled: !route.query.info && isTaskOnline(getCurrentTaskStatusContext()),
  },
  {
    key: "schedule",
    label: "调度周期",
    iconComponent: Operation,
    iconScale: 1.06,
    disabled: !!route.query.info || pythonScheduleDisabled.value,
  },
  ...(isPythonScript(debugTarget.value?.typaCode) ? [{
    key: "versions",
    label: t("dpp.python.history"),
    iconComponent: Clock,
    disabled: loading.value || taskLoading.value || !debugTarget.value.id || debugTarget.value.id === "draft",
  }] : []),
  {
    key: "ai",
    label: "AI助手",
    icon: aiAssistantIcon,
    iconScale: 1.02,
    disabled: true,
    placeholder: true,
  },
]);

async function handleTopAction(item) {
  if (item.placeholder) {
    proxy.$modal.msgWarning("功能开发中");
    return;
  }
  if (item.disabled) {
    return;
  }
  const actionMap = {
    save: handleExportData,
    run: () => handleRun(true),
    debug: currentShell.value && !isPythonScript(debugTarget.value?.typaCode) ? debugShell : () => handleDebug(),
    check: checkShell,
    details: () => { shellDetailsVisible.value = true; },
    stop: handleStop,
    format: handleFormat,
    config: openTaskConfigDialog,
    schedule: openScheduleDialog,
    versions: () => {
      const { id, name } = debugTarget.value;
      versionLoaded.value = true;
      versionTask.value = { id, name };
    },
  };
  const confirmMessageMap = {
    save: "是否确认保存当前任务？",
    debug: actionMap.debug === debugShell ? t('dpp.shell.debugConfirm') : '',
    stop: `确认要停止数据开发任务【${
      nodeData.value?.name || form.value?.name || getCurrentTaskId()
    }】吗？`,
  };
  const confirmMessage = confirmMessageMap[item.key];
  if (confirmMessage) {
    try {
      await proxy.$modal.confirm(confirmMessage);
    } catch {
      return;
    }
  }
  await actionMap[item.key]?.();
}

function switchTaskTab(tab) {
  activeEditorGroup.value = "primary";
  if (!tab || tab.id === activeTaskTabId.value) return;
  saveActiveTaskTabState();
  if (restoreTaskTabState(tab)) return;
  loadTaskById(tab.id);
}

function closeTaskTab(tab) {
  if (!tab) return;
  const closeIndex = openedTaskTabs.value.findIndex(
    (item) => item.id === tab.id
  );
  if (closeIndex === -1) {
    router.back();
    return;
  }
  const isActiveTab = tab.id === activeTaskTabId.value;
  openedTaskTabs.value.splice(closeIndex, 1);
  if (!openedTaskTabs.value.length) {
    router.back();
    return;
  }
  if (isActiveTab) {
    const nextTab =
      openedTaskTabs.value[closeIndex] || openedTaskTabs.value[closeIndex - 1];
    restoreTaskTabState(nextTab);
  }
  refreshTaskTabLayout();
}

function closeOtherTaskTabs(tab) {
  if (!tab) return;
  saveActiveTaskTabState();
  const targetTab =
    openedTaskTabs.value.find((item) => item.id === tab.id) || tab;
  openedTaskTabs.value = [targetTab];
  if (!restoreTaskTabState(targetTab)) {
    loadTaskById(targetTab.id);
  }
  refreshTaskTabLayout();
}

function openCreateTaskDialog() {
  taskForm.value = {};
  createTaskDialogVisible.value = true;
}

function handlePrimaryTaskTabAdd() {
  activeEditorGroup.value = "primary";
  openCreateTaskDialog();
}

function getCreateTaskParams(formData) {
  return {
    ...formData,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    type: "3",
  };
}

function getResourceLocateTask(task = {}, fallbackId = "") {
  const taskConfig = task.taskConfig || {};
  return {
    ...taskConfig,
    ...task,
    id: taskConfig.id || task.id || fallbackId,
    name: taskConfig.name || task.name || "",
  };
}

async function refreshCreatedTaskTree(task, locate = false) {
  const locateTask = getResourceLocateTask(task);
  await resourceTreeRef.value?.refreshTree?.();
  if (locate && locateTask.id) {
    await resourceTreeRef.value?.locateTaskNode?.(locateTask);
  }
}

async function handleCreateTaskSave(formData) {
  const res = await createEtlTaskFront(getCreateTaskParams(formData));
  if (res?.code != 200 || !res.data) return;
  proxy.$modal.msgSuccess("操作成功");
  await refreshCreatedTaskTree(res.data);
}

async function handleCreateTaskConfirm(formData) {
  const targetEditorGroup = activeEditorGroup.value;
  const res = await createEtlTaskFront(getCreateTaskParams(formData));
  if (res?.code != 200 || !res.data?.id) return;
  proxy.$modal.msgSuccess("操作成功");
  createTaskDialogVisible.value = false;

  if (String(targetEditorGroup).endsWith("-down")) {
    await loadDownSplitTaskById(
      getDownSplitTargetGroup(targetEditorGroup),
      res.data.id
    );
    await refreshCreatedTaskTree(res.data, true);
    return;
  }
  if (splitPane.value.visible && targetEditorGroup === "split") {
    await loadSplitTaskById(res.data.id);
    await refreshCreatedTaskTree(res.data, true);
    return;
  }

  saveActiveTaskTabState();
  const detail = await loadTaskById(res.data.id);
  if (!detail?.data) return;
  await refreshCreatedTaskTree(res.data, true);
  await router.replace({
    path: route.path,
    query: {
      ...route.query,
      id: res.data.id,
    },
  });
}

const formattingPython = ref(false);

function activeEditorRefs() {
  const group = activeEditorGroup.value;
  return group.endsWith("-down")
    ? editorMarkerRefs.down[getDownSplitTargetGroup(group)]
    : editorMarkerRefs[group];
}

async function formatPythonScript(tab) {
  if (formattingPython.value || isTaskSqlReadOnly(tab)) return;
  const { editor } = activeEditorRefs() || {};
  const model = editor?.getModel();
  if (model?.getLanguageId() !== "python") return;
  const source = model.getValue();
  if (!source.trim()) return;
  const revision = model.getVersionId();
  formattingPython.value = true;
  try {
    const { formatPython } = await import("./utils/pythonFormat.js");
    const formatted = await formatPython(source, tab.form?.pythonEnvironment?.version);
    if (debugTarget.value?.id !== tab.id || activeEditorRefs()?.editor !== editor ||
        editor.getModel() !== model || model.getVersionId() !== revision ||
        model.getLanguageId() !== "python" || isTaskSqlReadOnly(debugTarget.value)) {
      proxy.$modal.msgWarning(t("dpp.python.formatChanged"));
      return;
    }
    if (formatted !== source) {
      editor.pushUndoStop();
      editor.executeEdits("python-format", [{ range: model.getFullModelRange(), text: formatted }]);
      editor.pushUndoStop();
    }
    editor.focus();
  } catch {
    proxy.$modal.msgWarning(t("dpp.python.formatFailed"));
  } finally {
    formattingPython.value = false;
  }
}

async function handleFormat() {
  if (isPythonScript(debugTarget.value?.typaCode)) return formatPythonScript(debugTarget.value);
  if (isTaskOnline(getCurrentTaskStatusContext())) {
    showOnlineTaskSqlReadOnlyWarning();
    return;
  }
  if (currentShell.value) {
    const id = form.value.id;
    const script = form.value.sql;
    if (route.query.info || shellFormatting.value || !script?.trim()) return;
    shellFormatting.value = true;
    try {
      const { formatShell } = await import("../components/shellFormatter.js");
      const formatted = await formatShell(script);
      if (form.value.id === id && form.value.sql === script && !currentTaskOnline.value && !route.query.info) {
        changeTextarea(formatted);
      }
    } catch (error) {
      if (form.value.id === id && form.value.sql === script) {
        proxy.$modal.msgError(error?.code === "SH_SYNTAX_PARSE"
          ? t('dpp.shell.formatSyntaxError', { message: error.message })
          : t('dpp.shell.formatError'));
      }
    } finally {
      shellFormatting.value = false;
    }
    return;
  }
  editorRef.value?.format?.();
}

const pythonScheduleDisabled = computed(() =>
  isPython.value && (String(nodeData.value.runMode) === "2" || String(form.value.schedulerState) === "1")
);

function openScheduleDialog() {
  if (route.query.info || pythonScheduleDisabled.value) return;
  expression.value =
    (isPython.value && nodeData.value?.crontab) ||
    form.value?.shell?.crontab ||
    form.value?.crontab ||
    form.value?.cronExpression ||
    nodeData.value?.crontab ||
    nodeData.value?.cronExpression ||
    "";
  openCron.value = true;
}

// 配置面板可能已经修改 nodeData，校验使用上次读取或成功保存的周期。
function pythonSaveVersion() {
  return { version: form.value.version, expectedCrontab: form.value.crontab ?? "" };
}

async function crontabFill(value) {
  const taskId = form.value?.id || route.query.id;
  if (!taskId) {
    proxy.$modal.msgWarning("无效的任务id，请刷新后重试");
    return;
  }
  const tabId = activeTaskTabId.value;
  const projectId = userStore.projectId;
  try {
    await releaseTaskCrontab({
      crontab: value,
      ...(isPython.value ? pythonSaveVersion() : {}),
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
      id: taskId,
    });
  } catch {
    // 拦截器已提示失败，保留原值。
    return;
  }
  if (tabId !== activeTaskTabId.value || projectId !== userStore.projectId) return;
  form.value.crontab = value;
  form.value.cronExpression = value;
  nodeData.value.crontab = value;
  if (currentShell.value) {
    const saved = JSON.parse(form.value.shellSavedConfig);
    form.value.shellSavedConfig = JSON.stringify({ ...saved, crontab: value });
    form.value.shell.crontab = value;
  }
  nodeData.value.cronExpression = value;
  openCron.value = false;
  proxy.$modal.msgSuccess("操作成功");
}
// 5. 查询按钮
async function handleQuery() {
  if (isPython.value || currentShell.value) return;
  sql.value = editorRef.value?.getEditorSelectedOrAll();
  const errors = [];
  if (!sql.value) {
    errors.push("请选择 SQL 语句！");
  }
  // 属性配置面板为按需挂载，首次查询不能依赖其组件实例。
  // 面板已打开时优先使用用户未保存的修改，否则回退到当前任务已持久化的配置。
  const taskParams = form.value?.taskDefinitionList?.[0]?.taskParams || {};
  let draftTaskParams = {};
  try {
    const draftJson = form.value?.draftJson
      ? JSON.parse(form.value.draftJson)
      : {};
    draftTaskParams = draftJson.taskParams || draftJson;
  } catch (error) {
    draftTaskParams = {};
  }
  const datasourceId =
    configViewRef.value?.form?.datasourceId ||
    taskParams.datasourceId ||
    taskParams.datasources?.datasourceId ||
    draftTaskParams.datasourceId ||
    draftTaskParams.datasources?.datasourceId ||
    form.value?.datasourceId;
  // 校验数据源 id
  if (!datasourceId) {
    errors.push("请选择数据源！");
  }
  if (errors.length) {
    ElMessage.warning(errors.join("，"));
    return;
  }

  // 执行 SQL 查询
  // dialogVisible.value = false;
  try {
    loading.value = true;
    const queryParams = {
      id: datasourceId,
      sqlText: encrypt(sql.value),
      pageNum: 1,
      pageSize: 20,
    };
    const res = await executeSqlQuery(queryParams);
    // sqlText: encrypt(spl),
    if (res.code === 200) {
      // 找到查询结果面板
      const resultItem = iconList.value.find((item) => item.type === "result");
      if (resultItem) {
        // 更新查询结果数据，包含原始查询参数和分页信息
        resultItem.data = {
          ...res.data,
          id: datasourceId,
          sqlText: queryParams.sqlText,
          pageNum: 1,
          pageSize: 20,
        };
        // 切换到查询结果面板
        activeValue.value = resultItem;
        consoleVisible.value = true;
        // 触发组件更新
        activeValue.value = { ...activeValue.value };
      }
    } else {
      ElMessage.warning(res.msg || "查询失败");
    }
  } finally {
    loading.value = false;
  }
}

// 配置
const taskConfigDialogVisible = ref(false);
let editorRef = ref("");
let splitEditorRef = ref("");
const downSplitEditorRefs = ref({
  primary: null,
  split: null,
});

function setDownSplitEditorRef(group, editorInstance) {
  downSplitEditorRefs.value[group] = editorInstance;
}

function syncAllEditorMinimap() {
  nextTick(() => {
    editorRef.value?.setMinimapEnabled?.(minimapVisible.value);
    splitEditorRef.value?.setMinimapEnabled?.(minimapVisible.value);
    Object.values(downSplitEditorRefs.value).forEach((editor) => {
      editor?.setMinimapEnabled?.(minimapVisible.value);
    });
  });
}

function handleEditorReady(editor, monacoIns) {
  editorMarkerRefs.primary = {
    editor,
    monaco: monacoIns,
  };
  bindOnlineTaskSqlReadOnlyWarning(editor, getCurrentTaskStatusContext);
  refreshPrimarySyntaxMarkers();
  syncAllEditorMinimap();
}
function pythonSettings(task) {
  return pick(task, [
    "pythonRuntime", "pythonSchedule", "pythonEnvironment", "pythonFiles",
    "pythonRequirements", "runMode", "executionType",
  ]);
}

function taskHasChanges(taskForm, savedSql) {
  return taskForm.sql !== savedSql ||
    (!!taskForm.shell && JSON.stringify(taskForm.shell) !== taskForm.shellSavedConfig) ||
    (!!taskForm.savedPythonSettings && !isEqual(pythonSettings(taskForm), taskForm.savedPythonSettings));
}

function insertPythonParam(name, direct) {
  if (!isPython.value || isTaskSqlReadOnly()) return;
  const text = direct === "OUT"
    ? `print("#{setValue(${name}=" + str(${name}) + ")}")`
    : "${" + name + "}";
  editorRef.value?.insertText(text);
}

function changePythonSetting(key, value) {
  form.value[key] = value;
  hasUnsavedChanges.value = taskHasChanges(form.value, savedSqlSnapshot.value);
  saveActiveTaskTabState();
}

function changeTextarea(val) {
  form.value.sql = val;
  hasUnsavedChanges.value = taskHasChanges(form.value, savedSqlSnapshot.value);
  nextTick(refreshPrimarySyntaxMarkers);
}
const formStatus = ref(null);
const createdProcessDefinitionTaskIds = new Set();
const currentTaskOnline = computed(() =>
  isTaskOnline({
    nodeData: nodeData.value,
    form: form.value,
    formStatus: formStatus.value,
  })
);
const currentTaskInstanceId = computed(
  () =>
    currentTaskRunInstanceId.value ||
    nodeData.value?.taskInstanceId ||
    form.value?.taskInstanceId ||
    form.value?.taskConfig?.taskInstanceId ||
    ""
);
// 脚本类型字典值（字典 dpp_script_type）：4=Spark SQL脚本，5=Flink SQL脚本
const SCRIPT_TYPE_SPARK = "4";
const SCRIPT_TYPE_FLINK = "5";

/**
 * 按 datasourceType（字典 dpp_script_type 的值）判断是否 Spark 脚本
 * @param {string} datasourceType 脚本类型值
 * @returns {boolean} 是否 Spark 脚本
 */
function isSparkScript(datasourceType) {
  return String(datasourceType || "") === SCRIPT_TYPE_SPARK;
}

/**
 * 按 datasourceType（字典 dpp_script_type 的值）判断是否 Flink 脚本
 * @param {string} datasourceType 脚本类型值
 * @returns {boolean} 是否 Flink 脚本
 */
function isFlinkScript(datasourceType) {
  return String(datasourceType || "") === SCRIPT_TYPE_FLINK;
}

// Python 只允许停止当前控制台已绑定的实例，避免误停其他执行。
function handleRunInstance(instanceId) {
  if (!isPython.value) return;
  currentTaskRunInstanceId.value = instanceId;
  currentTaskRunInstanceTaskId.value = String(getCurrentTaskId() || "");
}
const canStopCurrentTask = computed(
  () =>
    (currentProcessType.value === "STREAM" || isPython.value) &&
    !!currentTaskRunInstanceId.value &&
    currentTaskRunInstanceTaskId.value === String(getCurrentTaskId() || "")
);
const currentTaskRunInstanceId = ref("");
const currentTaskRunInstanceTaskId = ref("");
let taskRunInstanceFetchSeq = 0;

async function refreshCurrentTaskRunInstance(taskId) {
  const normalizedTaskId = String(taskId || "");
  const requestSeq = ++taskRunInstanceFetchSeq;
  currentTaskRunInstanceId.value = "";
  currentTaskRunInstanceTaskId.value = normalizedTaskId;
  if (!normalizedTaskId || currentProcessType.value !== "STREAM") return;
  try {
    const response = await getRunTaskInstance({ taskId: normalizedTaskId });
    if (
      requestSeq !== taskRunInstanceFetchSeq ||
      String(getCurrentTaskId() || "") !== normalizedTaskId
    ) {
      return;
    }
    currentTaskRunInstanceId.value = response?.data?.id ?? response?.data ?? "";
  } catch {
    if (requestSeq === taskRunInstanceFetchSeq) {
      currentTaskRunInstanceId.value = "";
    }
  }
}

function applyTaskDetail(responseData, taskId) {
  const resolvedTaskId =
    taskId || responseData?.taskConfig?.id || responseData?.id || "";
  // 配置
  nodeData.value = getNodeDataFromTaskDetail(responseData);
  // 修改或新增标记
  formStatus.value = responseData.status;
  form.value = getFormDataFromTaskDetail(responseData);
  refreshCurrentTaskRunInstance(resolvedTaskId);
  const detailPath = buildTaskPathFromDetail(responseData);
  const taskName = responseData.taskConfig?.name || responseData.name;
  if (
    detailPath.length &&
    (!currentTaskPath.value.length ||
      currentTaskPath.value[currentTaskPath.value.length - 1] !== taskName)
  ) {
    currentTaskPath.value = detailPath;
  }
  savedSqlSnapshot.value = form.value.sql ?? "";
  hasUnsavedChanges.value = false;
  refreshTaskPanels(responseData);
  upsertTaskTab(responseData, resolvedTaskId);
}

async function loadTaskById(taskId) {
  const requestSeq = ++taskLoadSeq;
  taskLoading.value = true;
  await nextTick();
  await new Promise((resolve) => window.requestAnimationFrame(resolve));
  try {
    const response = await etlTask(taskId);
    // 切换路由会取消在途请求，公共拦截器返回 null。
    if (requestSeq !== taskLoadSeq || !response?.data) return;
    applyTaskDetail(response.data, taskId);
    return response;
  } finally {
    if (requestSeq === taskLoadSeq) {
      taskLoading.value = false;
    }
  }
}

async function getList() {
  const response = await loadTaskById(route.query.id);
  if (response?.data) {
    await refreshCreatedTaskTree(
      getResourceLocateTask(response.data, route.query.id),
      true
    );
  }
  return response;
}

let userList = ref([]);
let deptOptions = ref([]);
function getDeptTree() {
  Promise.all([
    listAttTaskCat({
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
      validFlag: true,
    }).catch((err) => {
      console.error("获取类别数据失败", err);
      return { data: [] };
    }),
    deptUserTree().catch((err) => {
      console.error("获取用户数据失败", err);
      return { data: [] };
    }),
  ])
    .then(([taskCatRes, userRes]) => {
      if (!taskCatRes?.data || !userRes?.data) return;
      // 处理部门类别数据
      deptOptions.value = [
        {
          id: 0,
          name: "任务类目",
          value: "",
          children: proxy.handleTree(taskCatRes.data, "id", "parentId"),
        },
      ];
      if (currentTaskPath.value.length <= 1) {
        const detailPath = buildTaskPathFromDetail();
        if (detailPath.length) {
          currentTaskPath.value = detailPath;
        }
      }

      // 处理用户数据
      userList.value = userRes.data;
    });
}

if (route.query.id) {
  getList();
}
// 试运行绑定发起时的文档。分屏里打开同一任务时，主标签持有最新正文和属性。
const debugTarget = computed(() => {
  const group = activeEditorGroup.value;
  if (group === "primary-down") return getActiveDownSplitTab("primary");
  if (group === "split-down") return getActiveDownSplitTab("split");
  if (group === "split") return activeSplitTab.value;
  return currentDebugTab();
});

watch([() => debugTarget.value?.id, () => userStore.projectId], () => {
  versionTask.value = null;
});
onDeactivated(() => { versionTask.value = null; });

function currentDebugTab() {
  return {
    id: activeTaskTabId.value,
    name: nodeData.value?.name || form.value?.name,
    typaCode: nodeData.value?.typaCode,
    ...getCurrentTaskStatusContext(),
  };
}

const debugRun = ref(null);
let disposePythonMarker;
function clearPythonMarker() {
  disposePythonMarker?.();
  disposePythonMarker = null;
}

function locatePythonError({ line, message }) {
  const run = debugRun.value;
  const { editor, monaco } = activeEditorRefs() || {};
  const model = editor?.getModel();
  if (!run?.sourceHash || debugTarget.value?.id !== run.taskId ||
      model?.getLanguageId() !== "python" || line > model.getLineCount() ||
      SHA256(model.getValue()).toString() !== run.sourceHash) {
    proxy.$modal.msgWarning(t("dpp.python.debugSourceChanged"));
    return;
  }
  clearPythonMarker();
  // Worker 不同版本的指示符宽度可能不同，只标记确定的源码行。
  const column = model.getLineFirstNonWhitespaceColumn(line) || 1;
  const owner = "qdata-python-debug";
  monaco.editor.setModelMarkers(model, owner, [{
    severity: monaco.MarkerSeverity.Error,
    message,
    startLineNumber: line,
    startColumn: column,
    endLineNumber: line,
    endColumn: model.getLineMaxColumn(line),
  }]);
  const changed = editor.onDidChangeModelContent(clearPythonMarker);
  const switched = editor.onDidChangeModel(clearPythonMarker);
  disposePythonMarker = () => {
    changed.dispose();
    switched.dispose();
    if (!model.isDisposed()) monaco.editor.setModelMarkers(model, owner, []);
  };
  editor.setPosition({ lineNumber: line, column });
  editor.revealLineInCenter(line);
  editor.focus();
}

watch([debugRun, activeEditorGroup], clearPythonMarker);
onBeforeUnmount(clearPythonMarker);

const debugConsoleActive = computed(() =>
  !!debugRun.value && activeValue.value.type === "debug" && consoleVisible.value
);
const debugStopping = ref(false);
const canStopDebug = computed(() => !debugStopping.value &&
  ["WAITING", "RUNNING", "UNKNOWN", "STOP_FAILED"].includes(debugRun.value?.status)
);

function openDebugConsole() {
  if (!debugRun.value) return;
  activeValue.value = { type: "debug", name: t("dpp.python.debugResult"), data: {} };
  consoleVisible.value = true;
}

async function stopDebug() {
  if (!canStopDebug.value) return;
  const run = debugRun.value;
  debugStopping.value = true;
  clearTimeout(debugTimer);
  try {
    const { data } = await stopPythonDebug(run.taskId, run.debugId);
    if (run !== debugRun.value || data?.debugId !== run.debugId) return;
    run.status = data.status;
    if (["STOP_REQUESTED", "STOPPING"].includes(run.status)) {
      proxy.$modal.msgSuccess(t("dpp.python.stopSubmitted"));
    }
  } catch {
    // 请求层提示失败。继续查询原记录，避免把响应丢失当作已经停止。
  } finally {
    debugStopping.value = false;
    scheduleDebugStatus();
  }
}

const debugPending = computed(() => debugRun.value &&
  !["SUCCESS", "FAILURE", "STOP", "REJECTED"].includes(debugRun.value.status));
const debugStatusLabel = computed(() => {
  if (!debugRun.value) return "";
  const { name, status } = debugRun.value;
  return t("dpp.python.debugState", {
    name: name?.length > 16 ? name.slice(0, 15) + "…" : name,
    state: t(`dpp.python.debugStatus.${status}`),
  });
});
const debugTagType = computed(() => {
  if (debugPending.value) return "info";
  return debugRun.value?.status === "SUCCESS" ? "success" : "danger";
});

function canDebug(tab) {
  return tab?.id && tab.id !== "draft" && isPythonScript(tab.typaCode) &&
    !isTaskSqlReadOnly(tab) && !loading.value && !taskLoading.value && !debugPending.value;
}

function debugSnapshot(task) {
  const runtime = task.pythonRuntime;
  return cloneData({
    source: task.sql,
    scheduleParams: task.pythonSchedule,
    taskPriority: runtime.taskPriority,
    localParams: runtime.localParams,
    scriptArgs: runtime.scriptArgs,
    pythonEnvironment: task.pythonEnvironment,
    pythonResources: task.pythonFiles,
    pythonRequirements: task.pythonRequirements,
  });
}

function handleDebug(target = debugTarget.value) {
  const tab = target?.id === activeTaskTabId.value ? currentDebugTab() : target;
  if (!canDebug(tab)) return;
  const task = tab.form;
  if (!task.sql?.trim()) return proxy.$modal.msgWarning(t("dpp.python.empty"));
  const error = pythonParamError(task.pythonRuntime, task.pythonSchedule, t);
  if (error) return proxy.$modal.msgWarning(error);
  const snapshot = debugSnapshot(task);
  let requestId = uuid();
  const project = userStore.projectId;
  const activeId = activeTaskTabId.value;
  pythonRunDialog.value.open(tab, async ({ overrides }) => {
    const latest = tab.id === activeTaskTabId.value ? currentDebugTab() : target;
    if (project !== userStore.projectId || activeId !== activeTaskTabId.value || !canDebug(latest) ||
        !isEqual(snapshot, debugSnapshot(latest.form))) {
      proxy.$modal.msgWarning(t("dpp.python.debugChanged"));
      return false;
    }
    let result;
    try {
      result = await debugPythonTask(tab.id, snapshot, requestId, overrides);
    } catch {
      // 请求层已提示错误。保留输入和请求标识，避免响应丢失后再次启动。
      return false;
    }
    if (!result?.data?.debugId) return false;
    if (project !== userStore.projectId || activeId !== activeTaskTabId.value) return true;
    debugRun.value = { ...result.data, taskId: tab.id, name: tab.name };
    if (debugPending.value) {
      proxy.$modal.msgSuccess(t("dpp.python.debugSubmitted"));
      scheduleDebugStatus();
    } else if (debugRun.value.status === "REJECTED") {
      requestId = uuid();
      proxy.$modal.msgWarning(t("dpp.python.debugStatus.REJECTED"));
      return false;
    }
    openDebugConsole();
    return true;
  }, snapshot.scheduleParams);
}

let debugTimer;
let debugPageActive = true;
function scheduleDebugStatus() {
  clearTimeout(debugTimer);
  if (!debugPageActive || !debugPending.value) return;
  const run = debugRun.value;
  debugTimer = setTimeout(async () => {
    try {
      const previous = run.status;
      const result = await getPythonDebugStatus(run.taskId, run.debugId);
      if (result?.data?.debugId === run.debugId && !debugStopping.value && run.status === previous) {
        run.status = result.data.status;
      }
    } catch {
      if (!debugStopping.value && !["STOP_REQUESTED", "STOPPING", "STOP_FAILED"].includes(run.status)) {
        run.status = "UNKNOWN";
      }
    }
    if (run === debugRun.value && !debugStopping.value) scheduleDebugStatus();
  }, run.status === "UNKNOWN" ? 10000 : 3000);
}

function pauseDebugStatus() {
  debugPageActive = false;
  clearTimeout(debugTimer);
}

onBeforeUnmount(pauseDebugStatus);
onDeactivated(pauseDebugStatus);
onActivated(() => {
  debugPageActive = true;
  scheduleDebugStatus();
});

const pythonRunDialog = ref();
const handleRun = async (confirmDefault = false) => {
  if (loading.value) return;
  if (isPython.value && !currentTaskOnline.value) {
    return proxy.$modal.msgWarning(t("dpp.python.publishFirst"));
  }
  if (currentShell.value) {
    if (String(formStatus.value) !== "1") {
      proxy.$modal.msgWarning(t('dpp.shell.publishFirst'));
      return;
    }
    shellOverrides.value = {};
    shellRunVisible.value = true;
    return;
  }
  let id =
    form.value?.id ||
    (activeTaskTabId.value !== "draft" ? activeTaskTabId.value : "") ||
    route.query.id;
  if (!id) {
    proxy.$modal.msgWarning("无效的任务id，请刷新后重试");
    return;
  }
  if (isPython.value && pythonRunDialog.value.open(form.value, (params) => runTask(id, params))) return;
  // 有可覆盖参数时，运行参数弹窗本身就是执行确认。
  if (confirmDefault) {
    try {
      await proxy.$modal.confirm("是否确认运行当前任务？");
    } catch {
      return;
    }
  }
  await runTask(id, isPython.value ? { version: form.value.version, overrides: {} } : undefined);
};

const runTask = async (id, params) => {
  if (loading.value || (params && String(id) !== String(getCurrentTaskId()))) return false;
  loading.value = true;
  try {
    // 本次运行的开始时间，日志控制台按该时间匹配本次运行实例
    const startTime = proxy.parseTime(new Date(), "{y}-{m}-{d} {h}:{i}:{s}");
    const res = await startDppEtlTask(id, params);
    if (!res) return false;
    if (res.code == 200) {
      if (String(id) !== String(getCurrentTaskId())) return true;
      handleRunInstance("");
      if (isPython.value && !res.triggerCode) {
        proxy.$modal.msgWarning(t("dpp.python.unconfirmed"));
        return true;
      }
      proxy.$modal.msgSuccess(isPython.value ? t("dpp.python.submitted") : "操作成功");
      // 延迟执行：任务不会立即运行，打开执行历史记录查看调度状态
      if (Number(getCurrentTaskParams().delayTime || 0) > 0) {
        const historyItem = iconList.value.find(
          (item) => item.type === "history"
        );
        const wasHistoryActive = activeValue.value?.type === "history";
        historyItem.id =
          historyItem.id ||
          iconList.value[0]?.data?.code ||
          form.value?.code ||
          "";
        activeValue.value = historyItem;
        consoleVisible.value = true;
        await nextTick();
        // 面板已停留在执行历史记录时手动刷新，否则由表格挂载时自动请求
        if (wasHistoryActive) {
          consoleRef.value?.refreshHistory(historyItem.id);
        }
        return true;
      }
      // 打开控制台
      activeValue.value = iconList.value[0];
      consoleVisible.value = true;
      // 任务实例由调度端异步创建：轮询实例 ID（最多 2 分钟），拿到后按实例渲染日志
      await nextTick();
      if (String(id) !== String(getCurrentTaskId())) return true;
      consoleRef.value?.loadRunLog(id, startTime, res.triggerCode);
      return true;
    }
    proxy.$modal.msgWarning(res?.msg || "执行失败，请联系管理员");
    return false;
  } finally {
    loading.value = false;
  }
};

const handleStop = async () => {
  if (debugConsoleActive.value) return stopDebug();
  if (isPython.value && !canStopCurrentTask.value) return;
  const taskInstanceId = isPython.value ? currentTaskRunInstanceId.value : currentTaskInstanceId.value;
  if (!taskInstanceId) {
    proxy.$modal.msgWarning("当前任务无法停止，请刷新后重试");
    return;
  }
  loading.value = true;
  try {
    const taskId = getCurrentTaskId();
    const python = isPython.value;
    const res = await execute(taskInstanceId, "STOP");
    if (!res) return;
    if (Number(res.code) === 200) {
      proxy.$modal.msgSuccess(python ? t("dpp.python.stopSubmitted") : "停止成功");
      // Python 的终态由控制台跟随当前实例更新，重载定义会打断日志跟随。
      if (!python && taskId && taskId === getCurrentTaskId()) {
        await loadTaskById(taskId);
      }
    } else {
      proxy.$modal.msgWarning(res?.msg || "停止失败，请联系管理员");
    }
  } finally {
    loading.value = false;
  }
};
// 运行实例保存
const handletaskConfig = (obj) => {
  const previousName = String(nodeData.value?.name || "").trim();
  nodeData.value = {
    ...nodeData.value,
    ...obj,
  };
  form.value = {
    ...form.value,
    executionType: nodeData.value.executionType,
    taskConfig: {
      ...(form.value?.taskConfig || {}),
      ...nodeData.value,
    },
  };
  if (isPython.value) {
    form.value.runMode = obj.runMode;
    form.value.executionType = obj.executionType ?? null;
    hasUnsavedChanges.value = taskHasChanges(form.value, savedSqlSnapshot.value);
  }
  saveActiveTaskTabState();
  refreshTaskPanels(form.value);
  // 配置内改名后同步页签标题、面包屑与表单名称，保持与重命名一致的无感体验
  const nextName = String(obj?.name || "").trim();
  if (!nextName || nextName === previousName) return;
  const taskId = getCurrentTaskId();
  if (taskId) {
    syncRenamedTaskState(taskId, nextName);
    return;
  }
  form.value = {
    ...form.value,
    name: nextName,
    taskConfig: {
      ...(form.value?.taskConfig || {}),
      name: nextName,
    },
  };
  if (currentTaskPath.value.length) {
    currentTaskPath.value = [...currentTaskPath.value.slice(0, -1), nextName];
  }
  refreshTaskPanels(form.value);
  refreshTaskTabLayout();
};

function getCurrentTaskParams() {
  let taskParams = {};
  if (configViewRef.value?.form && (!isPython.value || configViewRef.value.form.taskType === "PYTHON")) {
    taskParams = configViewRef.value.form;
  } else {
    const taskDefinition = Array.isArray(form.value?.taskDefinitionList)
      ? form.value.taskDefinitionList[0]
      : {};
    taskParams = taskDefinition?.taskParams || {};
  }

  let draftJson = {};
  try {
    draftJson = form.value?.draftJson ? JSON.parse(form.value.draftJson) : {};
  } catch (error) {
    draftJson = {};
  }

  if (!Object.keys(taskParams).length && draftJson.taskParams) {
    taskParams = draftJson.taskParams;
  }

  const typaCode =
    taskParams.typaCode ||
    nodeData.value?.typaCode ||
    form.value?.typaCode ||
    "";
  // 脚本类型：取草稿的 datasourceType（字典 dpp_script_type 的值）
  const datasourceType =
    draftJson.datasourceType || nodeData.value?.typaCode || "";
  // 处理类型：草稿的 processType（BATCH 离线 / STREAM 实时）
  const draftProcessType = String(
    draftJson.processType || nodeData.value?.processType || ""
  ).toUpperCase();
  if (isPythonScript(datasourceType)) {
    // 仅提交 Python 节点实际使用的属性，避免混入其他标签页的 SQL 配置。
    return {
      typaCode: "7",
      taskType: "PYTHON",
      componentType: "54",
      ...form.value.pythonRuntime,
      // 自定义 Worker 分组由服务端按项目环境解析，节点不接收用户指定的分组。
      workerGroup: "default",
      resourceList: [],
    };
  }
  const sqlType = String(taskParams.sqlType ?? "0");
  let taskType = sqlType === "2" ? "PROCEDURE" : "SQL";
  let componentType = sqlType === "2" ? "52" : "51";
  let executeMode = taskParams.executeMode;

  if (isSparkScript(datasourceType)) {
    taskType = "SPARK";
    componentType = "53";
  } else if (isFlinkScript(datasourceType)) {
    taskType = "FLINK";
    componentType = "55";
    executeMode =
      executeMode || (draftProcessType === "STREAM" ? "STREAM" : "BATCH");
  }

  return {
    taskPriority: "MEDIUM",
    workerGroup: "default",
    failRetryTimes: "0",
    failRetryInterval: "1",
    delayTime: "0",
    ...taskParams,
    localParams: form.value.localParams,
    // 默认非查询
    sqlType: "1",
    typaCode,
    taskType: taskParams.taskType || taskType,
    componentType: taskParams.componentType || componentType,
    ...(executeMode ? { executeMode } : {}),
  };
}

async function validateCurrentTaskConfig() {
  const configFormRef = configViewRef.value?.configRef;
  if (!configFormRef?.validate) return true;
  return configFormRef.validate();
}

const dataJson = () => {
  const taskParams = getCurrentTaskParams();
  const pythonNode = isPython.value ? form.value.taskDefinitionList?.[0] : null;
  const pythonDraft = isPython.value ? JSON.parse(form.value.draftJson) : {};
  const nodeCode = pythonNode?.code || form.value.code;
  const nodeVersion = pythonNode?.version ?? form.value.version;
  const taskDefinitionList = {
    taskParams: taskParams,
    // 配置
    id: form.value.id,
    name: nodeData.value.name,
    code: nodeCode,
    version: nodeVersion,
    description: nodeData.value.description,
    // flag: taskParams.flag,
    // isCache: taskParams.isCache,
    // taskExecuteType: taskParams.taskExecuteType,
    // 基本配置
    taskPriority: taskParams.taskPriority,
    workerGroup: taskParams.workerGroup,
    failRetryTimes: taskParams.failRetryTimes,
    failRetryInterval: taskParams.failRetryInterval,
    delayTime: taskParams.delayTime,
    // 其他配置
    taskType: taskParams.taskType,
    componentType: taskParams.componentType,
  };
  taskDefinitionList.taskParams.sql = encrypt(form.value.sql);
  // 配置
  nodeData.value.componentType = taskParams.componentType;
  nodeData.value.taskType = taskParams.taskType;
  // 准备需要返回的数据
  const taskRelationData = {
    name: "",
    preTaskCode: 0,
    preTaskVersion: 0,
    postTaskCode: nodeCode || 0,
    postTaskVersion: nodeVersion || 0,
    conditionType: "NONE",
    conditionParams: {},
  };
  const locations = [{ taskCode: nodeCode, x: 0, y: 0 }];
  // Python 正文仅在加密的节点参数中提交，避免回传表单里的明文副本。
  const { localParams, ...taskForm } = form.value;
  return {
    ...(isPython.value ? {} : taskForm),
    taskRelationJson: JSON.stringify([taskRelationData]),
    locations,
    taskDefinitionList: JSON.stringify([taskDefinitionList]),
    projectCode: userStore.projectCode,
    projectId: userStore.projectId,
    type: "3",
    ...nodeData.value,
    ...(isPython.value ? {
      ...pythonSaveVersion(),
      id: form.value.id,
      code: form.value.code,
      draftJson: JSON.stringify({
        ...pythonDraft,
        schedulePanel: {
          ...pythonDraft.schedulePanel,
          scheduleParams: form.value.pythonSchedule,
        },
        pythonEnvironment: form.value.pythonEnvironment || undefined,
        pythonResources: form.value.pythonFiles?.length ? form.value.pythonFiles : undefined,
        pythonRequirements: Object.keys(form.value.pythonRequirements || {}).length
          ? form.value.pythonRequirements
          : undefined,
      }),
    } : {}),
  };
};

function syncSavedTaskId(res = {}) {
  const savedData = res.data || {};
  const savedTaskId =
    savedData.id || savedData.taskId || savedData.taskConfig?.id;
  const savedStatus =
    savedData.status ??
    (String(formStatus.value) === "-1" ? "0" : formStatus.value);
  if (savedTaskId) {
    form.value.id = savedTaskId;
    nodeData.value.id = savedTaskId;
    id = savedTaskId;
    createdProcessDefinitionTaskIds.add(String(savedTaskId));
  }
  if (savedStatus !== undefined && savedStatus !== null) {
    formStatus.value = String(savedStatus);
    form.value.status = String(savedStatus);
    nodeData.value.status = String(savedStatus);
  }

  const activeTab = openedTaskTabs.value.find(
    (item) => item.id === activeTaskTabId.value
  );
  if (activeTab) {
    activeTab.formStatus = formStatus.value;
    activeTab.form = cloneData(form.value);
    activeTab.nodeData = cloneData(nodeData.value);
  }
}

function markCurrentSqlSaved() {
  savedSqlSnapshot.value = form.value.sql ?? "";
  hasUnsavedChanges.value = false;
  const activeTab = openedTaskTabs.value.find(
    (item) => item.id === activeTaskTabId.value
  );
  if (activeTab) {
    activeTab.savedSqlSnapshot = savedSqlSnapshot.value;
    activeTab.hasUnsavedChanges = false;
  }
}

function shouldCreateProcessDefinition() {
  const taskId = String(form.value?.id || nodeData.value?.id || "");
  if (taskId && createdProcessDefinitionTaskIds.has(taskId)) return false;
  if (String(formStatus.value) === "-1") return true;
  return (
    !Array.isArray(form.value?.taskDefinitionList) ||
    form.value.taskDefinitionList.length === 0
  );
}
// 大保存
const handleExportData = async () => {
  if (loading.value || (isPython.value && currentTaskOnline.value)) return;
  if (currentShell.value) return saveShell();
  loading.value = true;
  try {
    if (!String(form.value.sql || "").trim()) {
      return proxy.$modal.msgWarning(
        isPython.value ? t("dpp.python.empty") : "任务脚本不能为空，请输入 SQL 后再保存"
      );
    }
    if (!nodeData.value?.name) {
      taskConfigDialogVisible.value = true;
      return;
    }
    const saveTabId = activeTaskTabId.value;
    if (isPython.value) {
      const error = pythonParamError(form.value.pythonRuntime, form.value.pythonSchedule, t);
      if (error) {
        configPanelMounted.value = true;
        activeValueR.value = iconListR.value[0];
        return proxy.$modal.msgWarning(error);
      }
    }
    const valid = await validateCurrentTaskConfig();
    if (saveTabId !== activeTaskTabId.value) return;
    if (!valid) {
      return proxy.$modal.msgWarning("保存失败，请检查属性配置必填项");
    }
    const pythonSave = isPython.value;
    const submittedSql = form.value.sql;
    const savedPythonSettings = pythonSave ? cloneData(pythonSettings(form.value)) : null;
    const submitted = dataJson();
    // 根据 nodeData.id 判断是更新还是创建
    const res = shouldCreateProcessDefinition()
      ? await createProcessDefinition(submitted)
      : await updateProcessDefinition({
          ...submitted,
          id: form.value?.id,
        });

    if (!res) return;
    if (res.code == "200" && (!pythonSave || res.data?.id)) {
      if (pythonSave) {
        // 只同步已保存的版本和节点信息，保留等待响应期间新输入的正文。
        const tab = openedTaskTabs.value.find((item) => item.id === saveTabId);
        const saved = res.data;
        const metadata = {
          code: saved.code,
          version: saved.version,
          crontab: submitted.crontab ?? submitted.expectedCrontab,
          status: saved.status,
          draftJson: submitted.draftJson,
          savedPythonSettings,
        };
        if (saveTabId === activeTaskTabId.value) {
          Object.assign(form.value, metadata);
          syncSavedTaskId(res);
          savedSqlSnapshot.value = submittedSql;
          nodeData.value.draftJson = metadata.draftJson;
          hasUnsavedChanges.value = taskHasChanges(form.value, submittedSql);
          saveActiveTaskTabState();
          refreshTaskPanels(form.value);
        } else if (tab) {
          Object.assign(tab.form, metadata);
          tab.nodeData.status = tab.formStatus = saved.status;
          tab.savedSqlSnapshot = submittedSql;
          tab.nodeData.draftJson = metadata.draftJson;
          tab.hasUnsavedChanges = taskHasChanges(tab.form, submittedSql);
        }
        proxy.$modal.msgSuccess("操作成功");
        const detail = await etlTask(saved.id);
        const definitions = detail?.data?.taskDefinitionList;
        if (!Array.isArray(definitions) || !definitions.length) return;
        if (tab) tab.form.taskDefinitionList = definitions;
        if (saveTabId === activeTaskTabId.value) {
          form.value.taskDefinitionList = definitions;
          refreshTaskPanels(form.value);
        }
      } else if (saveTabId === activeTaskTabId.value) {
        syncSavedTaskId(res);
        handleSuccess();
      }
    } else {
      proxy.$modal.msgWarning("操作失败，请联系管理员");
    }
  } catch (error) {
    handleError(error);
  } finally {
    loading.value = false;
  }
};

const handleSuccess = () => {
  taskConfigDialogVisible.value = false;
  markCurrentSqlSaved();
  const message = form.value?.id ? "操作成功" : "操作成功";
  proxy.$modal.msgSuccess(message);
};

const handleError = (error) => {
  console.error("操作失败:", error);
};

const openTaskConfigDialog = () => {
  taskConfigDialogVisible.value = true;
};

function currentShellConfig() {
  return { ...form.value.shell, rawScript: form.value.sql };
}

function saveShellFromDialog({ crontab, executionType, name, catCode, personCharge, contactNumber, description }) {
  return saveShell({ ...currentShellConfig(), crontab, executionType,
    task: { name, catCode, personCharge: String(personCharge), contactNumber, description } });
}

async function saveShell(config = currentShellConfig()) {
  const id = form.value.id;
  const snapshot = JSON.stringify(currentShellConfig());
  loading.value = true;
  try {
    await shellRequest(id, "definition", "put", config);
    if (form.value.id === id && JSON.stringify(currentShellConfig()) === snapshot) {
      await loadTaskById(id);
    }
    proxy.$modal.msgSuccess(t('dpp.shell.saved'));
  } finally {
    loading.value = false;
  }
}

async function checkShell() {
  await shellRequest(form.value.id, "check", "post", { script: form.value.sql });
  proxy.$modal.msgSuccess(t('dpp.shell.syntaxPassed'));
}

async function runShell() {
  const id = form.value.id;
  loading.value = true;
  try {
    const startTime = proxy.parseTime(new Date(), "{y}-{m}-{d} {h}:{i}:{s}");
    const overrides = Object.fromEntries(Object.entries(shellOverrides.value).filter(([, value]) => value !== ""));
    await shellRequest(id, "run", "post", overrides);
    if (form.value.id !== id) return;
    shellRunVisible.value = false;
    activeValue.value = iconList.value[0];
    consoleVisible.value = true;
    await nextTick();
    consoleRef.value?.loadRunLog(id, startTime);
  } finally {
    loading.value = false;
  }
}

function applyRestoredShell(config) {
  form.value.shell = shellConfig(config);
  changeTextarea(config.rawScript);
  form.value.shellSavedConfig = JSON.stringify(form.value.shell);
  markCurrentSqlSaved();
  shellDetailsVisible.value = false;
}

async function debugShell() {
  const id = form.value.id;
  let response;
  loading.value = true;
  try {
    response = await shellRequest(id, "debug", "post", currentShellConfig());
  } finally {
    loading.value = false;
  }
  if (form.value.id !== id) return;
  const token = response.data;
  shellDebugResult.value = { state: "DEBUG_WAITING" };
  shellDebugVisible.value = true;
  clearTimeout(debugPoll);
  const poll = async () => {
    if (!shellDebugVisible.value || form.value.id !== id) return;
    try {
      const status = await shellRequest(id, `debug/${token}`);
      if (!shellDebugVisible.value || form.value.id !== id) return;
      shellDebugResult.value = status.data;
      if (!status.data.finished) debugPoll = setTimeout(poll, 3000);
    } catch {
      if (shellDebugVisible.value) debugPoll = setTimeout(poll, 5000);
    }
  };
  await poll();
}

const minimizeAction = () => {
  tabAreaStyle.value.bottom = "-9999px";
};

// 初始化函数
onMounted(() => {
  if (userStore.projectId) {
    getDeptTree();
  }
  refreshTaskTabLayout();
  window.addEventListener("resize", handleTaskWindowResize);
  document.addEventListener("click", handleDocumentClick);
});
onBeforeUnmount(() => {
  clearTimeout(debugPoll);
  window.removeEventListener("resize", handleTaskWindowResize);
  document.removeEventListener("click", handleDocumentClick);
  stopSplitDownResize();
  stopGroupDownResize();
  stopSplitRightResize();
  stopRightPanelResize();
  stopRightPanelDrag();
  stopResourcePaneDrag();
});
const isPython = computed(() => isPythonScript(nodeData.value?.typaCode));
function editorLanguage(tab) {
  if (isShellTab(tab)) return "shell";
  return isPythonScript(tab?.typaCode) ? "python" : "flinksql";
}

function canQuery(tab) {
  const scriptType = tab?.typaCode;
  return !isShellTab(tab) && !isPythonScript(scriptType) && !isSparkScript(scriptType) && !isFlinkScript(scriptType);
}
// 离开页面时提示
onBeforeRouteLeave((to, from, next) => {
  if (hasUnsavedChanges.value) {
    ElMessageBox.confirm(
      "您已经编辑部分任务内容，是否放弃已编辑内容？",
      "提示",
      {
        confirmButtonText: "保存",
        cancelButtonText: "放弃",
        type: "warning",
        beforeClose: (action, instance, done) => {
          if (action === "confirm") {
            // 点击保存
            Promise.resolve(handleExportData()).then(() => {
              done();
              next(false);
            }).catch(() => {
              instance.confirmButtonLoading = false;
            });
          } else if (action === "cancel") {
            // 点击放弃
            done(); // 关闭弹窗
            next(); // 允许路由离开
          } else if (action === "close") {
            // 点击 X 号，只关闭弹窗，不阻止路由
            done(); // 关闭弹窗
            next(false); // 阻止路由离开
            // 不调用 next()，路由不会受影响
          }
        },
      }
    );
  } else {
    next();
  }
});

// #region sql编辑器
// 左侧图标
const iconList = ref([
  {
    name: "日志控制台",
    type: "console",
    icon: "Tickets",
    iconImg: toolbarConsoleIcon,
    data: {},
  },
  {
    name: "查询结果",
    type: "result",
    icon: "Odometer",
    iconImg: toolbarResultIcon,
    data: [],
  },
  {
    name: "执行历史记录",
    type: "history",
    icon: "Timer",
    iconImg: toolbarRecordIcon,
    data: [],
  },
]);
const filteredIconList = computed(() => {
  if (!canQuery(nodeData.value)) {
    return iconList.value.filter((item) => item.type !== "result");
  }
  return iconList.value;
});
const activeValue = ref({ name: "" });
const minimapVisible = ref(false);
const handleIcon = (item) => {
  if (activeValue.value.name == item.name) {
    closeConsoleDialog();
  } else {
    if (item.type === "history" && !item.id) {
      item.id = iconList.value[0]?.data?.code || form.value?.code || "";
    }
    activeValue.value = item;
    consoleVisible.value = true; // 显示控制台
  }
};
const closeConsoleDialog = () => {
  activeValue.value = { name: "" }; // 重置选中
  consoleVisible.value = false; // 高度归零
};
// 右侧图标
const iconListR = ref([
  {
    name: "属性配置",
    type: "attrConfig",
    icon: "Operation",
    data: {
      taskDefinitionList: [],
    },
  },
  {
    name: "代码缩略图",
    type: "minimap",
    iconImg: codeMinimapIcon,
  },
]);
// 处理类型：取任务自身的 processType（BATCH 离线 / STREAM 实时），其次兼容 executeMode，都没有时默认离线
const currentProcessType = computed(() => {
  const node = nodeData.value || {};
  if (node.processType) return String(node.processType).toUpperCase();
  const taskParams = form.value?.taskParams;
  const executeMode =
    typeof taskParams === "string"
      ? (() => {
          try {
            return JSON.parse(taskParams).executeMode;
          } catch {
            return "";
          }
        })()
      : taskParams?.executeMode;
  if (executeMode === "STREAM" || executeMode === "BATCH") return executeMode;
  return "BATCH";
});
const filteredIconListR = computed(() => iconListR.value);
const activeValueR = ref({ name: "" });
const configPanelMounted = ref(false);
const rightPanelTitle = computed(() => activeValueR.value.name || "");
function getRightIconTitle(item = {}) {
  return item.name;
}
const handleIconR = async (item) => {
  if (item.type === "minimap") {
    minimapVisible.value = !minimapVisible.value;
    syncAllEditorMinimap();
    return;
  }
  if (item.type === "attrConfig") {
    configPanelMounted.value = true;
  }
  if (activeValueR.value.type === item.type) {
    activeValueR.value = { name: "" };
  } else {
    activeValueR.value = item;
  }
};
const closeConsoleDialogR = () => {
  activeValueR.value = { name: "" };
};
const rightPanelWidth = ref(RIGHT_PANEL_DEFAULT_WIDTH);
const rightPanelResizing = ref(false);
const rightPanelStyle = computed(() => {
  if (isRightPanelFloating.value) {
    return {
      left: `${rightPanelPosition.value.left}px`,
      top: `${rightPanelPosition.value.top}px`,
      width: `${rightPanelWidth.value}px`,
      height: `${rightPanelPosition.value.height}px`,
    };
  }
  return {
    width: `${rightPanelWidth.value}px`,
    flexBasis: `${rightPanelWidth.value}px`,
    minWidth: `${rightPanelWidth.value}px`,
    maxWidth: `${rightPanelWidth.value}px`,
    height: `calc(100% - ${consoleHeight.value}px)`,
  };
});

function startRightPanelResize(event) {
  const rect = rightPanelShellRef.value?.getBoundingClientRect?.();
  rightPanelResizeState = {
    startX: event.clientX,
    initialWidth: rightPanelWidth.value,
    initialRight: (rect?.left || 0) + rightPanelWidth.value,
  };
  rightPanelResizing.value = true;
  document.body.classList.add("develop-split-resizing-x");
  document.addEventListener("mousemove", updateRightPanelResize);
  document.addEventListener("mouseup", stopRightPanelResize);
}

function updateRightPanelResize(event) {
  if (!rightPanelResizing.value || !rightPanelResizeState) return;
  const delta = rightPanelResizeState.startX - event.clientX;
  const nextWidth = Math.max(
    RIGHT_PANEL_MIN_WIDTH,
    Math.min(RIGHT_PANEL_MAX_WIDTH, rightPanelResizeState.initialWidth + delta)
  );
  rightPanelWidth.value = nextWidth;
  // 浮动时左边缘固定，改宽度要同步回写 left，否则面板会往右跑
  if (isRightPanelFloating.value) {
    rightPanelPosition.value = {
      ...rightPanelPosition.value,
      left: rightPanelResizeState.initialRight - nextWidth,
    };
  }
}

function stopRightPanelResize() {
  rightPanelResizing.value = false;
  rightPanelResizeState = null;
  document.body.classList.remove("develop-split-resizing-x");
  document.removeEventListener("mousemove", updateRightPanelResize);
  document.removeEventListener("mouseup", stopRightPanelResize);
}

function getCurrentTaskId() {
  const currentId = id && String(id) !== "1" ? id : "";
  const activeTabId =
    activeTaskTabId.value && activeTaskTabId.value !== "draft"
      ? activeTaskTabId.value
      : "";
  return (
    activeTabId ||
    form.value?.taskConfig?.id ||
    form.value?.id ||
    nodeData.value?.id ||
    route.query.id ||
    currentId ||
    ""
  );
}
const consoleVisible = ref(false);
// 控制台和配置页的自定义宽高
const consoleRef = ref(null);
const consoleHeight = computed(() => {
  if (!consoleVisible.value) return 0;
  return consoleRef.value?.currHeight || 0;
});
const configViewRef = ref(null);
const configWidth = computed(() => {
  const panelWidth =
    activeValueR.value.type && !isRightPanelFloating.value
      ? rightPanelWidth.value
      : 0;
  return panelWidth + RIGHT_SIDE_TOOLBAR_WIDTH;
});
const EDITOR_MINIMAP_WIDTH = 129;
const taskActionRowStyle = computed(() => ({
  paddingRight: `${
    configWidth.value + (minimapVisible.value ? EDITOR_MINIMAP_WIDTH : 0) + 12
  }px`,
}));

// 全屏
// 只恢复当前项目、当前脚本、本人最近一次调试。切换标签后旧响应不得覆盖新的控制台。
watch([activeTaskTabId, isPython, () => userStore.projectId], async ([id, python], _, onCleanup) => {
  clearTimeout(debugTimer);
  if (activeValue.value.type === "debug") closeConsoleDialog();
  debugRun.value = null;
  if (!python || !id || id === "draft" || route.query.info) return;
  let stale = false;
  onCleanup(() => { stale = true; });
  try {
    const { data } = await getLatestPythonDebug(id);
    if (stale || debugRun.value || !data?.debugId) return;
    debugRun.value = { ...data, taskId: id, name: currentDebugTab().name };
    scheduleDebugStatus();
  } catch {
    // 无法读取历史记录时保留编辑器正常操作。
  }
}, { immediate: true });

watch(configWidth, () => {
  nextTick(() => refreshTaskTabLayout("auto"));
});

const editorMain = ref(null);
const { isFullscreen, toggle } = useFullscreen(editorMain);
const fullScreenCallBack = () => {
  toggle();
};

// #endregion
</script>

<style lang="less" scoped>
.app-container {
  position: relative;
  height: calc(87vh - 7px);
  overflow: hidden !important;

  .tabs-container {
    position: relative;
  }

  .right-pane {
    min-height: 864px;
  }

  .icon-right {
    position: absolute;
    top: 10px;
    right: 30px;
    cursor: pointer;
    font-size: 20px;
    color: #666;
    z-index: 1000000;
  }

  .head-container {
    height: 50px;
    background: var(--qt-surface-background);
    box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1);
    padding: 0px 15px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;

    .head-title {
      font-family: PingFang SC;
      font-size: 16px;
      color: #000000;
      display: flex;
      align-items: center;

      &::before {
        content: "";
        display: none;
      }

      .head-icon {
        width: 30px;
        margin-left: 5px;
        margin-right: 10px;
      }
    }

    .head-btns {
      img {
        margin-right: 6px;
      }

      .currImg {
        display: inline-block;
      }

      .act {
        display: none;
      }

      .el-button {
        height: 28px;

        &:hover {
          .act {
            display: inline-block;
          }

          .currImg {
            display: none;
          }
        }
      }
    }
  }
}

.left-pane {
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1) !important;
  background-color: var(--qt-surface-background);
  height: 80vh;
  overflow: hidden;

  .left-tree {
    padding: 15px 15px 15px 15px;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .icon-img {
    width: 15px;
    height: 15px;
  }
}

.el-aside {
  padding: 2px 0;
  margin-bottom: 0;
  background-color: var(--qt-page-background);
}

.resource-pane-shell {
  position: relative;
  flex: 0 0 auto;
  height: 100%;
  display: flex;
  z-index: 5;

  &.is-floating {
    z-index: 10000;
  }
}

.resource-pane-titlebar {
  height: 33px;
  display: flex;
  align-items: center;
  padding: 0 7px;
  box-sizing: border-box;
  cursor: move;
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

.custom-tree-node {
  display: flex;
  align-items: center;
  width: 200px;
  user-select: none;
}

.treelable {
  margin-left: 5px;
}

.zjiconimg {
  font-size: 12px;
}

.colorxz {
  color: var(--qt-primary);
}

.colorwxz {
  color: rgba(var(--qt-primary-rgb), 0.35);
}

.iconimg {
  font-size: 15px;
}

.highlight {
  stroke: red;
  stroke-width: 2px;
}

// .icon-img {
//   width: 20px;
//   height: 20px;
//   display: inline-block;
//   vertical-align: middle;
// }
.custom-tabs {
  font-size: var(--qt-font-size-base);
  padding-left: var(--qt-space-5);
}

#graphContainer {
  margin-left: 15px;
}

.toolbar {
  position: absolute;
  top: 16px;
  right: unset;
  bottom: unset;
  left: 18.9%;
  display: flex;
  align-items: center;
  justify-content: center;
  // opacity: 0.65;
  z-index: 100;

  .toolbar-item {
    display: inline-block;
    width: 34px;
    height: var(--qt-control-height);
    cursor: pointer;
    box-sizing: content-box;
    margin-right: 5px;

    &:hover {
      background-color: rgba(255, 255, 255, 0.2);
    }

    img {
      width: 100%;
      height: 100%;
    }
  }

  .search {
    :deep(.el-input__wrapper) {
      background: transparent;

      .el-input__inner {
        color: var(--qt-text-inverse);
      }
    }
  }
}

.graph-container {
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1) !important;
  min-height: 70vh !important;
}

:deep(.x6-widget-selection-box) {
  fill: rgba(var(--qt-primary-rgb), 0.3);
  /* 设置选中框的填充颜色 */
  stroke: var(--qt-primary);
  /* 设置选中框的边框颜色 */
  opacity: 1;
  /* 设置选中框的透明度 */
  pointer-events: none !important;
}

:deep(.x6-graph-background) {
  background-color: var(--qt-surface-background) !important;
  box-shadow: 0 5px 8px rgba(128, 145, 165, 0.1) !important;
}

:deep(.x6-graph-grid) {
  display: none;
}
</style>
<style lang="scss" scoped>
.sql-row {
  width: 100%;
  height: 100%;
  display: flex;
  background: var(--qt-surface-background);
  position: relative;
  --develop-divider-color: #e6eaf2;
  --develop-left-toolbar-divider: 54px;
  --develop-resize-width: 8px;
  --develop-top-gap: 0px;
  --develop-top-card-height: 64px;
  --develop-right-panel-lift: calc(
    var(--develop-top-card-height) - var(--develop-top-gap)
  );

  .workspace-main {
    flex: 1 1 auto;
    min-width: 0;
    height: 100%;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    position: relative;
    border-left: 1px solid var(--develop-divider-color);
    background: var(--qt-surface-background);
  }

  .task-top-card {
    flex: 0 0 auto;
    background: var(--qt-surface-background);
    border-bottom: 1px solid var(--develop-divider-color);
  }

  .task-tabs-row {
    height: var(--qt-control-height);
    display: flex;
    align-items: center;
    position: relative;
    overflow: visible;

    &.has-overflow {
      .task-tabs-viewport {
        flex-shrink: 0;
      }
    }

    &.has-right-split {
      .task-tabs-primary-track,
      .task-tabs-split-track {
        flex: 1 1 0;
      }
    }
  }

  .task-tabs-primary-track {
    flex: 1 1 auto;
    min-width: 0;
    height: var(--qt-control-height);
    display: flex;
    align-items: center;
  }

  .task-tabs-group-separator {
    flex: 0 0 1px;
    align-self: stretch;
    background: #d8dee9;
  }

  .task-tabs-split-track {
    min-width: 0;
    height: var(--qt-control-height);
    display: flex;
    align-items: center;
    overflow: visible;

    .split-tabs-viewport {
      flex: 0 1 auto;
      min-width: 0;
      max-width: calc(100% - 30px);
      height: var(--qt-control-height);
      overflow: hidden;
      scroll-behavior: smooth;
    }

    .split-tabs-row {
      width: max-content;
      height: var(--qt-control-height);
      display: flex;
      align-items: center;
      overflow: hidden;
      background: #f4f6fa;
    }

    .split-task-tab {
      flex: 0 1 188px;
      min-width: 120px;
      max-width: 280px;
      height: var(--qt-control-height);
      padding: 0 var(--qt-space-2) 0 var(--qt-space-3);
      border-right: 1px solid var(--develop-divider-color);
      border-top: 2px solid transparent;
      color: #8b95a5;
      background: #f4f6fa;
      display: inline-flex;
      align-items: center;
      gap: 6px;
      font-size: var(--qt-font-size-base);
      box-sizing: border-box;
      cursor: pointer;
      user-select: none;

      &.active {
        border-top-color: var(--el-color-primary);
        color: var(--el-color-primary);
        background: var(--qt-surface-background);
      }

      &.dragging {
        opacity: 0.55;
      }

      img {
        width: 14px;
        height: 14px;
        object-fit: contain;
        flex-shrink: 0;
      }

      .task-tab-name {
        flex: 0 1 auto;
        min-width: 0;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
    }
  }

  .task-tabs-viewport {
    flex: 0 1 auto;
    min-width: 0;
    max-width: calc(100% - 30px);
    height: var(--qt-control-height);
    overflow: hidden;
    scroll-behavior: smooth;
    background: var(--qt-surface-background);
  }

  .task-tabs-list {
    height: var(--qt-control-height);
    display: flex;
    align-items: center;
    width: max-content;
    background: #fafafa;
  }

  .task-tab {
    height: var(--qt-control-height);
    flex: 0 0 var(--task-tab-width, 188px);
    min-width: 140px;
    max-width: 280px;
    padding: 0 var(--qt-space-2) 0 var(--qt-space-3);
    border-right: 1px solid var(--develop-divider-color);
    border-top: 2px solid transparent;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    color: #8b95a5;
    background: #f4f6fa;
    font-size: var(--qt-font-size-base);
    box-sizing: border-box;
    cursor: pointer;
    user-select: none;

    &.active {
      border-top-color: var(--el-color-primary);
      color: var(--el-color-primary);
      background: var(--qt-surface-background);
    }

    &.dragging {
      opacity: 0.55;
    }

    img {
      width: 14px;
      height: 14px;
      object-fit: contain;
      flex-shrink: 0;
    }

    .task-tab-name {
      flex: 0 1 auto;
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .required-dot {
    color: var(--qt-status-danger);
    font-weight: 600;
  }

  .task-status-dot {
    width: 7px;
    height: 7px;
    flex: 0 0 7px;
    border-radius: 50%;
    background: #b8bec8;

    &.is-online {
      background: var(--qt-status-success);
    }
  }

  .task-tab-close,
  .task-tab-add,
  .task-tab-more {
    border: 0;
    background: transparent;
    color: #8b95a5;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    box-sizing: border-box;

    &:hover {
      color: var(--el-color-primary);
    }

    &:focus,
    &:focus-visible,
    &:active {
      outline: none;
      box-shadow: none;
    }
  }

  .task-tab-close {
    width: 22px;
    height: 22px;
    margin-left: auto;
    padding: 0;
    font-size: 18px;
    line-height: 22px;

    &:focus,
    &:focus-visible,
    &:active {
      outline: none;
      box-shadow: none;
    }
  }

  .task-tab-more-wrap {
    position: relative;
    flex: 0 0 30px;
    height: 30px;
    border-left: 1px solid var(--develop-divider-color);
    border-right: 1px solid var(--develop-divider-color);
  }

  .task-tab-more {
    width: 30px;
    height: 30px;
    padding: 0;

    span {
      width: 7px;
      height: 7px;
      border-right: 1px solid currentColor;
      border-bottom: 1px solid currentColor;
      transform: rotate(45deg);
      margin-top: calc(0px - var(--qt-space-1));
    }
  }

  .task-tab-add {
    flex: 0 0 30px;
    width: 30px;
    height: 30px;
    margin-left: 0;
    margin-right: 0;
    padding: 0;
    font-size: 20px;
    line-height: 30px;
  }

  .task-tab-dropdown {
    position: absolute;
    top: 31px;
    right: 0;
    width: 260px;
    max-height: 360px;
    padding: var(--qt-space-1);
    overflow: hidden auto;
    background: var(--qt-surface-background);
    border: 1px solid var(--qt-border-color);
    box-shadow: 0 4px 14px rgba(15, 35, 70, 0.14);
    z-index: 1600;
  }

  .task-tab-dropdown-item {
    width: 100%;
    height: 28px;
    padding: 0 var(--qt-space-2);
    border: 0;
    background: var(--qt-surface-background);
    color: var(--qt-text-primary);
    display: flex;
    align-items: center;
    gap: 6px;
    text-align: left;
    cursor: pointer;

    &:hover,
    &.active {
      background: rgba(var(--qt-primary-rgb), 0.1);
      color: var(--el-color-primary);
    }

    img {
      width: 14px;
      height: 14px;
      object-fit: contain;
      flex-shrink: 0;
    }

    .task-tab-name {
      flex: 0 1 auto;
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .task-tab-dropdown-close {
    width: 20px;
    height: 20px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    color: #8b95a5;
    font-style: normal;
    font-size: 16px;
    line-height: 20px;
    margin-left: auto;

    &:hover {
      color: var(--el-color-primary);
    }
  }

  .task-tab-context-menu {
    position: fixed;
    z-index: 3000;
    width: 160px;
    padding: 6px 0;
    background: var(--qt-surface-background);
    border: 1px solid var(--qt-border-color);
    box-shadow: 0 6px 18px rgba(15, 35, 70, 0.16);
  }

  .task-tab-context-item {
    width: 100%;
    height: 34px;
    padding: 0 14px;
    border: 0;
    background: var(--qt-surface-background);
    color: #303133;
    display: flex;
    align-items: center;
    gap: 9px;
    font-size: 13px;
    line-height: 34px;
    text-align: left;
    cursor: pointer;

    &.has-separator {
      border-top: 1px solid #ebeef5;
      margin-top: 5px;
      padding-top: 1px;
    }

    &:hover {
      color: var(--el-color-primary);
      background: rgba(var(--qt-primary-rgb), 0.08);
    }

    &.disabled {
      color: rgba(0, 0, 0, 0.447059);
      cursor: not-allowed;

      img {
        filter: brightness(0) saturate(100%);
        opacity: 0.447059;
      }

      &:hover {
        color: rgba(0, 0, 0, 0.447059);
        background: var(--qt-surface-background);
      }
    }

    img {
      width: 14px;
      height: 14px;
      object-fit: contain;
      flex: 0 0 14px;
    }

    span {
      flex: 1 1 auto;
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  }

  .task-action-row {
    height: var(--qt-control-height);
    padding: 0 var(--qt-space-3);
    border-top: 1px solid var(--develop-divider-color);
    display: flex;
    align-items: center;
    justify-content: flex-start;
    gap: clamp(var(--qt-space-5), 1.7vw, 32px);
    box-sizing: border-box;
  }

  .task-action-row.with-versions {
    overflow-x: auto;
    gap: var(--qt-space-4);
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

  .workspace-content {
    flex: 1 1 auto;
    min-height: 0;
    display: flex;
    margin-bottom: 28px;
  }

  .editor-status-bar {
    position: absolute;
    left: calc(0px - var(--develop-left-width));
    right: 0;
    bottom: 0;
    z-index: 2000;
    width: auto;
    height: 28px;
    border-top: 1px solid var(--develop-divider-color);
    background: rgba(250, 250, 250, 1);
    color: var(--qt-text-regular);
    display: flex;
    align-items: center;
    justify-content: space-between;
    box-sizing: border-box;
    font-size: 12px;
    line-height: 28px;
    overflow: hidden;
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

    img {
      width: 14px;
      height: 14px;
      object-fit: contain;
      flex-shrink: 0;
    }

    span {
      min-width: 0;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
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
      border-left: 1px solid var(--develop-divider-color);
      display: inline-flex;
      align-items: center;
      gap: 6px;
      line-height: 16px;
    }

    .status-task-state,
    .status-edit-state {
      padding: 0 10px;
    }

    .status-edit-state img {
      width: 13px;
      height: 13px;
      flex: 0 0 13px;
      object-fit: contain;
    }
  }

  .status-datasource {
    color: #4f5d75;

    img {
      width: 14px;
      height: 14px;
      object-fit: contain;
      flex-shrink: 0;
    }
  }

  .status-syntax {
    color: var(--qt-text-regular);

    img {
      width: 15px;
      height: 15px;
      object-fit: contain;
      flex-shrink: 0;
    }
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

  .sideConfig {
    width: 50px;
    flex: 0 0 50px;
    box-sizing: border-box;
    padding: 10px;
    display: flex;
    flex-direction: column;
    justify-content: flex-end;

    // border-top: 1px solid rgba(0, 0, 0, 0.06);
    .icon {
      cursor: pointer;
      width: 30px;
      height: 30px;
      border-radius: var(--qt-radius-small);
      border: 1px solid var(--el-color-primary);
      display: flex;
      justify-content: center;
      align-items: center;
      margin-top: var(--qt-space-4);
      background-color: rgba(var(--qt-primary-rgb), 0.1);

      &:hover {
        background-color: var(--el-color-primary);

        .el-icon {
          color: var(--qt-text-inverse);
        }

        img {
          filter: brightness(0) invert(1);
        }
      }

      &.act {
        background-color: var(--el-color-primary);

        .el-icon {
          color: var(--qt-text-inverse);
        }

        img {
          filter: brightness(0) invert(1);
        }
      }

      .el-icon {
        color: var(--el-color-primary);
      }

      img {
        width: 16px;
        height: 16px;
        display: block;
        object-fit: contain;
      }
    }

    &.sideConfig-r {
      justify-content: flex-start;
      height: 100%;
      padding: 10px 10px 10px;
      border-left: 1px solid var(--develop-divider-color);

      .icon {
        background-color: rgba(var(--qt-primary-rgb), 0.1);
        margin-top: 0;
        margin-bottom: 15px;
        user-select: none;
        -webkit-user-select: none;
        -webkit-tap-highlight-color: transparent;

        &:hover {
          background-color: var(--el-color-primary) !important;
          border-color: var(--el-color-primary) !important;

          .el-icon {
            color: var(--qt-text-inverse) !important;
          }

          img {
            filter: brightness(0) invert(1) !important;
          }
        }

        &.act {
          background-color: var(--el-color-primary) !important;
          border-color: var(--el-color-primary) !important;

          .el-icon {
            color: var(--qt-text-inverse) !important;
          }

          img {
            filter: brightness(0) invert(1) !important;
          }
        }

        img {
          user-select: none;
          -webkit-user-drag: none;
          pointer-events: none;
        }

        &::selection,
        *::selection {
          background: transparent;
        }
      }
    }
  }

  .editor-warp {
    flex: 1 1 auto;
    min-width: 0;
    height: 100%;
    position: relative;
    background: var(--qt-surface-background);
    display: flex;

    .editor-con {
      width: 100%;
      height: 100%;
      border-right: 1px solid var(--develop-divider-color);

      .editor-main {
        position: relative;
        width: 100%;
        height: 100%;
        display: flex;
        flex-direction: column;

        &.is-split.split-right {
          flex-direction: row;
        }

        &.is-split.split-down {
          flex-direction: column;
        }

        .editor-split-pane {
          position: relative;
          min-width: 0;
          min-height: 0;
          flex: 1 1 0;
          height: 100%;
        }

        &.is-split .editor-split-pane {
          height: auto;
        }

        &.is-split.split-right .editor-split-pane {
          height: 100%;
        }

        &.split-right .secondary-pane {
          border-left: 0;
        }

        &.split-down .secondary-pane {
          border-top: 1px solid var(--develop-divider-color);
        }

        .split-resize-bar {
          flex: 0 0 6px;
          background: #f4f6fa;
          border-top: 1px solid var(--develop-divider-color);
          border-bottom: 1px solid var(--develop-divider-color);
          box-sizing: border-box;
          z-index: 2;
        }

        .split-resize-bar-down {
          cursor: row-resize;

          &:hover {
            background: rgba(var(--qt-primary-rgb), 0.1);
          }
        }

        .split-resize-bar-right {
          flex: 0 0 1px;
          width: 1px;
          height: 100%;
          border-top: 0;
          border-bottom: 0;
          border-left: 0;
          border-right: 0;
          background: #d8dee9;
          cursor: col-resize;

          &:hover {
            background: #aeb8c8;
          }
        }

        .secondary-pane {
          display: flex;
          flex-direction: column;
        }

        .editor-group-stack {
          width: 100%;
          height: 100%;
          min-width: 0;
          min-height: 0;
          display: flex;
          flex-direction: column;
        }

        .editor-group-main,
        .editor-group-down-pane {
          position: relative;
          min-width: 0;
          min-height: 0;
          flex: 1 1 0;
          display: flex;
          flex-direction: column;
        }

        .down-split-tabs-track {
          flex: 0 0 28px;
          height: 28px;
          border-bottom: 1px solid var(--develop-divider-color);
          background: #f7f9fc;
          display: flex;
          align-items: stretch;
          overflow: visible;
        }

        .down-split-tabs-viewport {
          flex: 0 1 auto;
          min-width: 0;
          max-width: calc(100% - 30px);
          height: 28px;
          overflow: hidden;
          scroll-behavior: smooth;
        }

        .down-split-tabs-track .split-tabs-row {
          width: max-content;
          border-bottom: 0;
        }

        .down-split-tabs-track .task-tab-add,
        .down-split-tabs-track .task-tab-more-wrap {
          height: 28px;
        }

        .down-split-tabs-track .task-tab-add {
          height: 28px;
          line-height: 28px;
        }

        .split-tabs-row {
          flex: 0 0 28px;
          height: 28px;
          border-bottom: 1px solid var(--develop-divider-color);
          background: #f7f9fc;
          display: flex;
          align-items: stretch;
          overflow: hidden;
        }

        .split-task-tab {
          flex: 0 1 188px;
          min-width: 120px;
          max-width: 240px;
          height: 28px;
          padding: 0 var(--qt-space-2) 0 10px;
          border-right: 1px solid var(--develop-divider-color);
          border-top: 2px solid transparent;
          color: #8b95a5;
          background: #f4f6fa;
          display: inline-flex;
          align-items: center;
          gap: 6px;
          font-size: var(--qt-font-size-base);
          box-sizing: border-box;
          cursor: pointer;
          user-select: none;
        }

        .split-task-tab.active {
          border-top-color: var(--el-color-primary);
          color: var(--el-color-primary);
          background: var(--qt-surface-background);
        }

        .split-task-tab img {
          width: 14px;
          height: 14px;
          object-fit: contain;
          flex: 0 0 14px;
        }

        .split-task-tab .task-tab-name {
          min-width: 0;
          flex: 0 1 auto;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .secondary-pane :deep(.json-editors) {
          flex: 1 1 auto;
          min-height: 0;
        }

        // padding: 15px 0;
        .json-editor {
          padding: 15px 0;
        }
      }
    }
  }
}

.bottom-console-overlay {
  position: absolute !important;
  left: calc(var(--develop-left-toolbar-divider) - var(--develop-left-width));
  right: 0;
  bottom: 28px;
  height: 0;
  z-index: 1999 !important;

  :deep(.console) {
    left: 0 !important;
    right: 0 !important;
    width: 100% !important;
    max-width: 100% !important;
    bottom: 0 !important;
    box-shadow: 0 -2px 8px rgba(128, 145, 165, 0.12);
  }
}

:global(body.develop-split-resizing) {
  cursor: row-resize !important;
  user-select: none;
}

:global(body.develop-split-resizing-x) {
  cursor: col-resize !important;
  user-select: none;
}

.right-floating-panel {
  flex: 0 0 auto;
  border-left: 1px solid var(--develop-divider-color);
  background: #f9f9f9;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 4;

  &.is-floating {
    position: fixed;
    // 低于 Element Plus 弹层（2000 起），拖出来时下拉/气泡仍能盖在面板上
    z-index: 1900;
    border: 1px solid #dfe5f1;
    box-shadow: 0 8px 24px rgba(54, 70, 96, 0.18);
  }
}

.right-panel-resize {
  position: absolute;
  left: -5px;
  top: 0;
  width: 10px;
  height: 100%;
  cursor: col-resize;
  user-select: none;
  z-index: 6;
  &:hover, &:active {
    background: linear-gradient(var(--el-color-primary), var(--el-color-primary)) center / 2px 100% no-repeat;
  }
}

.right-panel-header {
  flex: 0 0 42px;
  height: 42px;
  padding: 0 var(--qt-space-3) 0 10px;
  border-bottom: 1px solid #edf0f6;
  background: #f9f9f9;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
  cursor: move;
  user-select: none;
}

.right-panel-title {
  min-width: 0;
  color: var(--el-color-primary);
  font-size: 15px;
  font-weight: 600;
  line-height: 20px;
  display: inline-flex;
  align-items: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;

  &::before {
    content: "";
    display: inline-block;
    width: var(--qt-title-marker-width);
    height: var(--qt-title-marker-height);
    border-radius: var(--qt-title-marker-radius);
    background: var(--qt-title-marker-color);
    margin-right: var(--qt-title-marker-gap);
  }
}

.right-panel-actions {
  flex: 0 0 auto;
  display: inline-flex;
  align-items: center;
  gap: 0;
}

.right-panel-action {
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

  .right-dock-icon {
    transform: rotate(180deg);
  }

  .el-icon {
    width: 15px;
    height: 15px;
    font-size: 15px;
    color: #8b95a5;
  }
}

.shell-config-content {
  overflow: auto;
  padding: 10px;
}

.right-config-content {
  flex: 1 1 auto;
  min-height: 0;
  --right-config-label-width: 134px;

  :deep(.configView),
  :deep(.container-content) {
    background-color: #f9f9f9;
  }

  :deep(.container-content) {
    padding-top: 10px;
    font-size: 13px;
  }

  :deep(.el-form) {
    width: 100%;
  }

  :deep(.h2) {
    min-height: 28px;
    margin-bottom: 6px;
    font-size: var(--qt-font-size-base);
    line-height: 20px;
  }

  :deep(.el-form-item) {
    margin-bottom: var(--qt-space-2);
    padding-right: 6px;
    align-items: center;
    box-sizing: border-box;
  }

  :deep(.el-form-item__label) {
    flex: 0 0 var(--right-config-label-width);
    width: var(--right-config-label-width) !important;
    height: 26px;
    padding-right: var(--qt-space-1);
    font-size: 13px;
    line-height: 26px;
    justify-content: flex-end;
    overflow: visible;
    text-overflow: clip;
  }

  :deep(.label-wrap) {
    width: auto;
    max-width: 100%;
    flex: 0 0 auto;
    justify-content: flex-end;
    white-space: nowrap;
  }

  :deep(.el-form-item__content) {
    flex: 1 1 0;
    width: 0;
    min-width: 0;
    min-height: 26px;
    font-size: 13px;
    line-height: 26px;
    display: flex;
    align-items: center;
  }

  :deep(.default-wrap) {
    width: 100%;
    min-width: 0;
    display: flex;
    align-items: center;
    gap: 6px;
  }

  :deep(.el-input__wrapper),
  :deep(.el-select__wrapper),
  :deep(.el-input-number) {
    min-height: 26px;
    height: 26px;
    font-size: 13px;
  }

  :deep(.el-input),
  :deep(.el-select),
  :deep(.el-input-number) {
    width: 100%;
  }

  :deep(.add-btn) {
    min-height: 26px !important;
    height: 26px !important;
    line-height: 24px !important;
  }

  :deep(.el-input-number[style*="85%"]) {
    flex: 1 1 0;
    width: 0 !important;
    min-width: 0;
    margin-right: 0 !important;
  }

  :deep(.default-wrap > span),
  :deep(.el-form-item__content > span) {
    flex: 0 0 auto;
    white-space: nowrap;
  }

  :deep(.el-input__inner),
  :deep(.el-select__placeholder),
  :deep(.el-select__selected-item),
  :deep(.el-input-number .el-input__inner) {
    height: 15px;
    font-size: 13px;
    line-height: 15px;
  }

  :deep(.el-input-number__decrease),
  :deep(.el-input-number__increase) {
    width: 24px;
    height: 13px;
    line-height: 13px;
  }
}

.shell-config-content :deep(.el-form-item) {
  align-items: flex-start;
}

.shell-config-content :deep(.el-form-item__label) {
  min-height: 26px;
  height: auto;
  align-items: center;
  line-height: 16px;
  white-space: normal;
  text-align: right;
  color: var(--qt-text-regular);
  font-weight: var(--qt-font-weight-regular);
}


.app-container {
  :deep(*::-webkit-scrollbar) {
    width: 6px;
    height: 6px;
  }

  :deep(*::-webkit-scrollbar-track) {
    background: transparent;
  }

  :deep(*::-webkit-scrollbar-thumb) {
    border-radius: var(--qt-radius-medium);
    background: transparent;
  }

  :deep(*::-webkit-scrollbar-thumb:hover) {
    background: rgba(139, 149, 165, 0.72);
  }

  :deep(.el-scrollbar__bar) {
    opacity: 0 !important;
    transition: opacity 0.15s ease;
  }

  :deep(.el-scrollbar:hover > .el-scrollbar__bar) {
    opacity: 0 !important;
  }

  // 表格内滚动条保持系统默认的悬停显示，避免被编辑器无滚动条规则强制透明
  :deep(.qt-table .el-scrollbar__bar) {
    opacity: 1 !important;
  }

  :deep(.el-scrollbar__bar.is-vertical) {
    width: 6px;
    right: 0;
  }

  :deep(.el-scrollbar__bar.is-horizontal) {
    height: 6px;
    bottom: 0;
  }

  :deep(.el-scrollbar__bar:hover) {
    opacity: 1 !important;
  }

  :deep(.el-scrollbar__thumb) {
    background: rgba(139, 149, 165, 0.72);
  }

  :deep(.tree-wrapper) {
    scrollbar-width: thin;
    scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
  }

  :deep(.tree-wrapper::-webkit-scrollbar) {
    width: 6px;
  }

  :deep(.tree-wrapper::-webkit-scrollbar-thumb) {
    border-radius: 3px;
    background: rgba(0, 0, 0, 0.2);
  }

  :deep(.tree-wrapper::-webkit-scrollbar-track) {
    background: transparent;
  }
}

.full-screen {
  cursor: pointer;
  position: absolute;
  top: 30px;
  right: 10%;
  z-index: 10;
  box-shadow: rgb(204, 204, 204) 0px 0px 10px;
  padding: 5px 5px;
  border-radius: var(--qt-radius-medium);
}
</style>

<style scoped>
.shell-debug-log { max-height: 420px; overflow: auto; white-space: pre-wrap; }
</style>
