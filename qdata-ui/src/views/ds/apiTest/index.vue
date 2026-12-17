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
    class="api-test-workbench"
    :class="{ 'catalog-collapsed': catalogCollapsed }"
    :style="catalogGridStyle"
  >
    <aside class="api-catalog">
      <el-input
        v-model="treeKeyword"
        class="catalog-search"
        clearable
        maxlength="100"
        placeholder="搜索 API 名称或路径"
        :prefix-icon="Search"
      />
      <div class="tree-area">
        <el-alert
          v-if="treeError"
          title="API 目录加载失败"
          type="error"
          :closable="false"
          show-icon
        >
          <template #default>
            <el-button link type="primary" @click="loadTree"
              >重新加载</el-button
            >
          </template>
        </el-alert>
        <el-tree
          v-else
          ref="treeRef"
          v-loading="treeLoading"
          class="api-tree"
          node-key="treeId"
          :data="treeData"
          :props="treeProps"
          :load="loadTreeNode"
          lazy
          :default-expanded-keys="treeExpandedKeys"
          highlight-current
          empty-text="暂无已发布 API"
          @node-click="handleTreeNodeClick"
        >
          <template #default="{ node, data }">
            <div
              class="api-tree-node"
              :class="{
                'is-api': data.leaf && data.type !== 'LOAD_MORE',
                'is-load-more': data.type === 'LOAD_MORE',
              }"
            >
              <span
                v-if="data.type === 'ROOT' || data.type === 'CAT'"
                class="node-icon-wrapper"
              >
                <img :src="node.expanded ? folderOpenIcon : folderCloseIcon" class="node-icon" alt="" />
              </span>
              <span
                v-else-if="data.leaf && data.type !== 'LOAD_MORE'"
                class="node-icon-wrapper"
              >
                <img :src="lineageApiIcon" class="node-icon" alt="" />
              </span>
              <el-icon v-else class="more-node-icon"><MoreFilled /></el-icon>
              <el-tooltip
                :content="data.apiUrl || data.name"
                placement="top"
                :show-after="500"
              >
                <span class="node-label">{{ data.name }}</span>
              </el-tooltip>
            </div>
          </template>
        </el-tree>
      </div>
    </aside>

    <div
      class="catalog-resizer"
      role="separator"
      aria-label="调整 API 类目宽度"
      @pointerdown="startCatalogResize"
    >
      <button
        type="button"
        class="catalog-collapse-button"
        :aria-label="catalogCollapsed ? '展开 API 类目' : '收起 API 类目'"
        @pointerdown.stop
        @click.stop="toggleCatalog"
      >
        <el-icon
          ><ArrowRight v-if="catalogCollapsed" /><ArrowLeft v-else
        /></el-icon>
      </button>
    </div>

    <main class="workbench-main">
      <div class="tab-strip">
        <div
          ref="tabListRef"
          class="tab-list"
          @wheel.prevent.stop="handleTabWheel"
        >
          <button
            v-for="tab in tabs"
            :key="tab.key"
            type="button"
            class="work-tab"
            :class="{ active: tab.key === activeTabKey, pinned: tab.pinned }"
            :data-tab-key="tab.key"
            @click="handleTabClick(tab)"
            @contextmenu.prevent.stop="openTabContextMenu($event, tab)"
          >
            <span
              class="tab-method"
              :class="methodDictClass(tab.method)"
              :style="methodDictStyle(tab.method)"
              >{{ methodLabel(tab.method) }}</span
            >
            <span class="tab-title">{{ tab.title }}</span>
            <el-icon class="tab-close" @click.stop="closeTab(tab)"
              ><Close
            /></el-icon>
          </button>
        </div>
        <el-tooltip content="新建测试标签" placement="bottom">
          <el-button
            class="new-tab-button"
            text
            :disabled="tabs.length >= 20"
            @click="createBlankTab"
          >
            <el-icon><Plus /></el-icon>
          </el-button>
        </el-tooltip>
      </div>

      <div
        v-show="tabContextMenu.visible"
        class="tab-context-menu"
        :style="tabContextMenuStyle"
        @click.stop
        @contextmenu.prevent.stop
      >
        <button
          class="tab-context-item"
          type="button"
          @click="handleTabContextCommand('pin')"
        >
          <img :src="tabPinIcon" class="context-menu-icon" alt="" />
          <span>{{ contextMenuTab?.pinned ? "取消固定" : "固定标签页" }}</span>
        </button>
        <div class="tab-context-separator"></div>
        <button
          class="tab-context-item"
          type="button"
          @click="handleTabContextCommand('close')"
        >
          <el-icon><Close /></el-icon>
          <span>关闭当前标签页</span>
        </button>
        <button
          class="tab-context-item"
          type="button"
          @click="handleTabContextCommand('close-others')"
        >
          <img :src="closeOtherTabsIcon" class="context-menu-icon" alt="" />
          <span>关闭其他标签页</span>
        </button>
        <button
          class="tab-context-item"
          type="button"
          @click="handleTabContextCommand('close-all')"
        >
          <img :src="closeAllTabsIcon" class="context-menu-icon" alt="" />
          <span>关闭全部标签页</span>
        </button>
      </div>

      <div
        v-if="activeTab"
        class="tab-workspace"
        :class="{ 'response-collapsed': activeTab.responseCollapsed }"
        v-loading="activeTab.definitionLoading"
      >
        <div class="request-command">
          <div class="request-target">
            <el-select
              v-model="activeTab.method"
              class="method-select"
              :class="methodDictClass(activeTab.method)"
              :style="methodDictStyle(activeTab.method)"
              :disabled="activeTab.sending"
              popper-class="api-test-method-popper"
              size="small"
            >
              <el-option
                v-for="method in methodOptions"
                :key="method.value"
                :class="method.elTagClass"
                :style="methodDictStyle(method.value)"
                :label="method.label"
                :value="method.value"
              />
            </el-select>
            <el-input
              :model-value="activeTab.url"
              class="url-input"
              :disabled="activeTab.sending"
              maxlength="8192"
              placeholder="接口路径，‘/’起始"
              size="small"
              @input="handleUrlChange(activeTab, $event)"
              @keyup.enter="sendRequest(activeTab)"
            />
          </div>
          <el-button
            class="send-button api-test-send-button"
            type="primary"
            :loading="activeTab.sending"
            :disabled="activeTab.sending || activeTab.definitionLoading"
            @click="sendRequest(activeTab)"
          >
            发送
          </el-button>
        </div>

        <div
          ref="workspaceSplitRef"
          class="workspace-split"
          :class="{ 'response-collapsed': activeTab.responseCollapsed }"
          :style="splitGridStyle"
        >
          <section class="request-editor">
            <el-tabs v-model="activeTab.requestTab" tab-position="top">
              <el-tab-pane name="params">
                <template #label>
                  <span class="request-tab-label">
                    Params
                    <span
                      v-if="enabledCount(activeTab.queryParams) > 0"
                      class="request-tab-count"
                      >{{ enabledCount(activeTab.queryParams) }}</span
                    >
                  </span>
                </template>
                <KeyValueEditor
                  :model-value="activeTab.queryParams"
                  show-meta
                  :disabled="activeTab.sending"
                  @update:model-value="
                    handleQueryParamsChange(activeTab, $event)
                  "
                />
              </el-tab-pane>
              <el-tab-pane label="Body" name="body">
                <div class="body-editor">
                  <div class="body-type-tabs">
                    <button
                      v-for="bodyType in bodyTypes"
                      :key="bodyType.value || 'none'"
                      type="button"
                      class="body-type-button"
                      :class="{
                        active: isBodyTypeActive(activeTab, bodyType.value),
                      }"
                      :disabled="
                        activeTab.sending || isBodyMethodDisabled(activeTab)
                      "
                      @click="setBodyType(activeTab, bodyType.value)"
                    >
                      {{ bodyType.label }}
                    </button>
                  </div>
                  <div
                    v-if="
                      isBodyMethodDisabled(activeTab) || !activeTab.contentType
                    "
                    class="body-empty"
                  >
                    <img
                      :src="responseEmptyImage"
                      alt=""
                      class="body-empty-image"
                    />
                    <strong>该请求没有 Body</strong>
                  </div>
                  <div
                    v-else-if="isFormBody(activeTab)"
                    class="body-form-editor"
                  >
                    <KeyValueEditor
                      v-model="
                        activeTab.bodyFields[
                          bodyContentKey(activeTab.contentType)
                        ]
                      "
                      :disabled="activeTab.sending"
                    />
                  </div>
                  <div
                    v-else-if="isCodeBody(activeTab)"
                    class="body-content code-body-content"
                  >
                    <div class="code-editor-toolbar">
                      <div class="code-editor-actions">
                        <el-button
                          v-if="canFormatBody(activeTab)"
                          text
                          :disabled="
                            activeTab.sending || !activeTab.body.trim()
                          "
                          @click="formatCodeBody(activeTab)"
                        >
                          <img :src="formatIcon" class="code-editor-action-icon format-icon" alt="" />
                          <span>格式化</span>
                        </el-button>
                        <el-button
                          text
                          :class="{ active: activeTab.bodyWordWrap }"
                          :disabled="activeTab.sending"
                          @click="
                            activeTab.bodyWordWrap = !activeTab.bodyWordWrap
                          "
                        >
                          <img :src="textWrapIcon" class="code-editor-action-icon" alt="" />
                          <span>自动换行</span>
                        </el-button>
                      </div>
                    </div>
                    <div class="code-editor-shell">
                      <BodyCodeEditor
                        ref="bodyEditorRef"
                        v-model="activeTab.body"
                        :language="bodyEditorLanguage(activeTab)"
                        line-numbers="on"
                        :auto-wrap="activeTab.bodyWordWrap ? 'on' : 'off'"
                        :read-only="activeTab.sending"
                        :config="{ ...bodyEditorConfig, readOnly: activeTab.sending }"
                      />
                    </div>
                  </div>
                  <div v-else class="body-content">
                    <el-input
                      v-model="activeTab.body"
                      class="body-textarea"
                      type="textarea"
                      :rows="7"
                      :disabled="activeTab.sending"
                      maxlength="10485760"
                      placeholder="请输入原始请求体"
                    />
                  </div>
                </div>
              </el-tab-pane>
              <el-tab-pane name="headers">
                <template #label>
                  <span class="request-tab-label">
                    Headers
                    <span
                      v-if="enabledCount(activeTab.headers) > 0"
                      class="request-tab-count"
                      >{{ enabledCount(activeTab.headers) }}</span
                    >
                  </span>
                </template>
                <KeyValueEditor
                  v-model="activeTab.headers"
                  :disabled="activeTab.sending"
                  key-placeholder="请输入Header名称"
                  value-placeholder="请输入Header值"
                />
              </el-tab-pane>
              <el-tab-pane name="cookies">
                <template #label>
                  <span class="request-tab-label">
                    Cookies
                    <span
                      v-if="enabledCount(activeTab.cookies) > 0"
                      class="request-tab-count"
                      >{{ enabledCount(activeTab.cookies) }}</span
                    >
                  </span>
                </template>
                <KeyValueEditor
                  v-model="activeTab.cookies"
                  :disabled="activeTab.sending"
                  key-placeholder="请输入Cookie名称"
                  value-placeholder="请输入Cookie值"
                />
              </el-tab-pane>
              <el-tab-pane label="Auth" name="auth">
                <div class="auth-form">
                  <el-form label-width="100px" @submit.prevent>
                    <el-row :gutter="20">
                      <el-col :span="24">
                        <el-form-item label="认证类型">
                          <el-select
                            v-model="activeTab.auth.type"
                            :disabled="activeTab.sending"
                            placeholder="请选择认证类型"
                            popper-class="api-test-auth-popper"
                          >
                            <el-option label="无认证" value="NONE" />
                            <el-option label="Bearer Token" value="BEARER" />
                            <el-option label="Basic Auth" value="BASIC" />
                            <el-option
                              label="API Key（Header）"
                              value="API_KEY"
                            />
                          </el-select>
                        </el-form-item>
                      </el-col>
                      <el-col
                        v-if="activeTab.auth.type === 'BEARER'"
                        :span="24"
                      >
                        <el-form-item label="Token">
                          <el-input
                            v-model="activeTab.auth.token"
                            type="password"
                            show-password
                            :disabled="activeTab.sending"
                            autocomplete="off"
                            placeholder="请输入Token"
                          />
                        </el-form-item>
                      </el-col>
                      <template v-if="activeTab.auth.type === 'BASIC'">
                        <el-col :span="24">
                          <el-form-item label="用户名">
                            <el-input
                              v-model="activeTab.auth.username"
                              :disabled="activeTab.sending"
                              placeholder="请输入用户名"
                            />
                          </el-form-item>
                        </el-col>
                        <el-col :span="24">
                          <el-form-item label="密码">
                            <el-input
                              v-model="activeTab.auth.password"
                              type="password"
                              show-password
                              :disabled="activeTab.sending"
                              autocomplete="off"
                              placeholder="请输入密码"
                            />
                          </el-form-item>
                        </el-col>
                      </template>
                      <template v-if="activeTab.auth.type === 'API_KEY'">
                        <el-col :span="24">
                          <el-form-item label="Header 名称">
                            <el-input
                              v-model="activeTab.auth.key"
                              :disabled="activeTab.sending"
                              placeholder="请输入Header名称"
                            />
                          </el-form-item>
                        </el-col>
                        <el-col :span="24">
                          <el-form-item label="Header 值">
                            <el-input
                              v-model="activeTab.auth.value"
                              type="password"
                              show-password
                              :disabled="activeTab.sending"
                              placeholder="请输入Header值"
                            />
                          </el-form-item>
                        </el-col>
                      </template>
                    </el-row>
                  </el-form>
                </div>
              </el-tab-pane>
              <el-tab-pane label="设置" name="settings">
                <el-form class="settings-form" label-width="120px">
                  <el-form-item label="超时时间">
                    <div class="timeout-field">
                      <el-input-number
                        class="timeout-input"
                        v-model="activeTab.timeoutSeconds"
                        :min="1"
                        :max="120"
                        :step="1"
                        :disabled="activeTab.sending"
                      />
                      <span class="timeout-unit">秒</span>
                    </div>
                  </el-form-item>
                  <el-form-item label="跟随重定向">
                    <el-radio-group
                      v-model="activeTab.followRedirect"
                      :disabled="activeTab.sending"
                    >
                      <el-radio :label="true">启用</el-radio>
                      <el-radio :label="false">禁用</el-radio>
                    </el-radio-group>
                  </el-form-item>
                </el-form>
              </el-tab-pane>
            </el-tabs>
          </section>

          <div
            class="workspace-resizer"
            role="separator"
            aria-label="调整请求参数区和响应区高度"
            aria-orientation="horizontal"
            @pointerdown="startResponseResize"
          ></div>

          <section
            v-if="activeTab.responseCollapsed"
            key="collapsed-response"
            class="response-region collapsed"
          >
            <button
              type="button"
              class="response-collapsed-bar"
              aria-label="展开响应区域"
              @click="expandResponse(activeTab)"
            >
              <span class="response-collapsed-title">
                <span class="response-collapsed-mark"></span>
                <span>返回响应</span>
              </span>
            </button>
          </section>
          <section v-else key="expanded-response" class="response-region">
            <ResponsePanel
              :state="activeTab.responseState"
              :response="activeTab.response"
              @retry="sendRequest(activeTab)"
              @collapse="collapseResponse(activeTab)"
            />
          </section>
        </div>

        <div v-if="activeTab.sending" class="request-executing-mask">
          <div class="request-executing-content">
            <el-icon class="is-loading"><Loading /></el-icon>
            <el-button
              class="request-cancel-button"
              @click="cancelRequest(activeTab)"
              >取消</el-button
            >
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import {
  computed,
  defineAsyncComponent,
  nextTick,
  onBeforeUnmount,
  onMounted,
  reactive,
  ref,
  watch,
} from "vue";
import axios from "axios";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  ArrowLeft,
  ArrowRight,
  Close,
  Loading,
  MoreFilled,
  Plus,
  Search,
} from "@element-plus/icons-vue";
import { executeApiTest, getDsApi, getLineageTree } from "@/api/ds/api/api";
import { useDict } from "@/utils/dict";
import folderOpenIcon from "@/assets/modules/ds/icons/apiTest/folder-open.svg";
import folderCloseIcon from "@/assets/modules/ds/icons/apiTest/folder-close.svg";
import lineageApiIcon from "@/assets/modules/ds/icons/apiTest/api.svg";
import tabPinIcon from "@/assets/modules/ds/icons/apiTest/tab-pin.svg";
import closeAllTabsIcon from "@/assets/modules/ds/icons/apiTest/close-all-tabs.svg";
import textWrapIcon from "@/assets/modules/ds/icons/apiTest/text-wrap.svg";
import closeOtherTabsIcon from "@/assets/modules/ds/icons/apiTest/close-other-tabs.svg";
import formatIcon from "@/assets/modules/ds/icons/apiTest/format.svg";
import responseEmptyImage from "@/assets/common/images/empty-state/empty-nodata.png";
import KeyValueEditor from "./components/KeyValueEditor.vue";
import ResponsePanel from "./components/ResponsePanel.vue";

defineOptions({ name: "ApiTest" });

const BodyCodeEditor = defineAsyncComponent(() =>
  import("@/components/QtSqlEditor/editorShow/index.vue")
);

const { ds_api_request_type } = useDict("ds_api_request_type");
const methodOptions = computed(() => ds_api_request_type.value || []);
const bodyTypes = [
  { label: "none", value: "" },
  { label: "form-data", value: "multipart/form-data" },
  {
    label: "x-www-form-urlencoded",
    value: "application/x-www-form-urlencoded",
  },
  { label: "JSON", value: "application/json" },
  { label: "XML", value: "application/xml" },
  { label: "Text", value: "text/plain" },
];
const bodyContentKey = (contentType) =>
  String(contentType || "")
    .split(";", 1)[0]
    .trim()
    .toLowerCase();
const bodyEditorConfig = {
  fontSize: 13,
  lineHeight: 22,
  folding: true,
  renderLineHighlight: "line",
  padding: { top: 6, bottom: 6 },
};
const WORKSPACE_RESIZER_HEIGHT = 3;
const RESPONSE_COLLAPSED_HEIGHT = 42;
const RESPONSE_COLLAPSE_THRESHOLD = 80;
const DEFAULT_REQUEST_PANE_RATIO = 0.48;
const API_SERVICE_ROOT_ID = "API_SERVICE:ROOT";
const treeProps = { label: "name", children: "children", isLeaf: "leaf" };
const treeRef = ref();
const tabListRef = ref();
const treeData = ref([]);
const treeExpandedKeys = ref([API_SERVICE_ROOT_ID]);
const treeKeyword = ref("");
const treeLoading = ref(false);
const treeError = ref(false);
const tabs = ref([]);
const bodyEditorRef = ref();
const workspaceSplitRef = ref();
const catalogWidth = ref(280);
const catalogCollapsed = ref(false);
const activeTabKey = ref("");
const tabContextMenu = reactive({
  visible: false,
  left: 0,
  top: 0,
  tabKey: "",
});
let tabSequence = 0;
let treeRequestSequence = 0;
let searchTimer;

const activeTab = computed(() =>
  tabs.value.find((tab) => tab.key === activeTabKey.value)
);
const contextMenuTab = computed(() =>
  tabs.value.find((tab) => tab.key === tabContextMenu.tabKey)
);
const tabContextMenuStyle = computed(() => ({
  left: `${tabContextMenu.left}px`,
  top: `${tabContextMenu.top}px`,
}));
const catalogGridStyle = computed(() => ({
  "--catalog-width": catalogCollapsed.value ? "0px" : `${catalogWidth.value}px`,
}));
let stopCatalogResize;

const toggleCatalog = () => {
  catalogCollapsed.value = !catalogCollapsed.value;
};

const startCatalogResize = (event) => {
  if (event.button !== 0 || catalogCollapsed.value) return;
  event.preventDefault();
  stopCatalogResize?.();
  const startX = event.clientX;
  const startWidth = catalogWidth.value;
  const previousCursor = document.body.style.cursor;
  const previousUserSelect = document.body.style.userSelect;

  const handlePointerMove = (moveEvent) => {
    catalogWidth.value = Math.min(
      500,
      Math.max(220, startWidth + moveEvent.clientX - startX)
    );
  };
  const handlePointerUp = () => stopCatalogResize?.();
  document.body.style.cursor = "ew-resize";
  document.body.style.userSelect = "none";
  document.addEventListener("pointermove", handlePointerMove);
  document.addEventListener("pointerup", handlePointerUp);
  document.addEventListener("pointercancel", handlePointerUp);

  stopCatalogResize = () => {
    document.removeEventListener("pointermove", handlePointerMove);
    document.removeEventListener("pointerup", handlePointerUp);
    document.removeEventListener("pointercancel", handlePointerUp);
    document.body.style.cursor = previousCursor;
    document.body.style.userSelect = previousUserSelect;
    stopCatalogResize = null;
  };
};

const createKeyValue = (
  key = "",
  value = "",
  enabled = true,
  metadata = {}
) => ({
  id: `kv-${Date.now()}-${Math.random().toString(16).slice(2)}`,
  key,
  value: value == null ? "" : String(value),
  enabled,
  dataType: metadata.dataType || "string",
});

const splitUrlParts = (url) => {
  const source = String(url || "");
  const fragmentIndex = source.indexOf("#");
  const fragment = fragmentIndex >= 0 ? source.slice(fragmentIndex) : "";
  const withoutFragment =
    fragmentIndex >= 0 ? source.slice(0, fragmentIndex) : source;
  const queryIndex = withoutFragment.indexOf("?");
  return {
    baseUrl:
      queryIndex >= 0 ? withoutFragment.slice(0, queryIndex) : withoutFragment,
    queryString: queryIndex >= 0 ? withoutFragment.slice(queryIndex + 1) : "",
    fragment,
  };
};

const parseUrlQueryEntries = (url) =>
  Array.from(new URLSearchParams(splitUrlParts(url).queryString).entries());

const reconcileQueryRowsFromUrl = (url, currentRows = []) => {
  const rowPools = new Map();
  currentRows.forEach((row) => {
    const key = String(row.key || "");
    if (!rowPools.has(key)) rowPools.set(key, []);
    rowPools.get(key).push(row);
  });
  const usedRowIds = new Set();
  const enabledRows = parseUrlQueryEntries(url).map(([key, value]) => {
    const matchedRow = rowPools.get(key)?.shift();
    if (!matchedRow) return createKeyValue(key, value);
    usedRowIds.add(matchedRow.id);
    return { ...matchedRow, key, value, enabled: true };
  });
  // 地址栏不展示禁用参数，但用户在表格中禁用的行需要继续保留。
  const disabledRows = currentRows.filter(
    (row) => row.enabled === false && !usedRowIds.has(row.id)
  );
  return [...enabledRows, ...disabledRows];
};

const mergeUrlValuesIntoQueryRows = (url, currentRows = []) => {
  const nextRows = currentRows.map((row) => ({ ...row }));
  const rowPools = new Map();
  nextRows.forEach((row) => {
    const key = String(row.key || "");
    if (!rowPools.has(key)) rowPools.set(key, []);
    rowPools.get(key).push(row);
  });
  parseUrlQueryEntries(url).forEach(([key, value]) => {
    const matchedRow = rowPools.get(key)?.shift();
    if (matchedRow) {
      matchedRow.value = value;
      matchedRow.enabled = true;
    } else {
      nextRows.push(createKeyValue(key, value));
    }
  });
  return nextRows;
};

const buildUrlWithQueryRows = (url, rows = []) => {
  const { baseUrl, fragment } = splitUrlParts(url);
  const searchParams = new URLSearchParams();
  rows
    .filter((row) => row.enabled !== false && row.key?.trim())
    .forEach((row) =>
      searchParams.append(row.key.trim(), String(row.value ?? ""))
    );
  const queryString = searchParams.toString();
  return `${baseUrl}${queryString ? `?${queryString}` : ""}${fragment}`;
};

const stripUrlQuery = (url) => {
  const { baseUrl, fragment } = splitUrlParts(url);
  return `${baseUrl}${fragment}`;
};

const handleUrlChange = (tab, url) => {
  tab.url = url;
  tab.queryParams = reconcileQueryRowsFromUrl(url, tab.queryParams);
};

const handleQueryParamsChange = (tab, rows) => {
  tab.queryParams = rows;
  tab.url = buildUrlWithQueryRows(tab.url, rows);
};

const createTabState = (source = {}) => {
  tabSequence += 1;
  // 标签创建后还会被异步详情接口持续更新，必须直接持有响应式对象，否则加载遮罩不会及时关闭。
  return reactive({
    key: `api-test-${Date.now()}-${tabSequence}`,
    pinned: Boolean(source.pinned),
    title: source.title || "新建测试",
    apiId: source.apiId || null,
    treeId: source.treeId || null,
    sourceName: source.sourceName || "",
    apiVersion: source.apiVersion || "",
    method: normalizeMethod(source.method || "GET"),
    url: source.url || "",
    queryParams: source.queryParams || [],
    headers: source.headers || [createKeyValue()],
    cookies: source.cookies || [createKeyValue()],
    body: source.body || "",
    contentType: source.contentType ?? "",
    bodyContents: {
      ...(source.bodyContents || {}),
      [bodyContentKey(source.contentType ?? "")]: source.body || "",
    },
    bodyFields: {
      "multipart/form-data": source.bodyFields?.["multipart/form-data"] || [
        createKeyValue(),
      ],
      "application/x-www-form-urlencoded": source.bodyFields?.[
        "application/x-www-form-urlencoded"
      ] || [createKeyValue()],
    },
    multipartBoundary:
      source.multipartBoundary ||
      `----QDataFormBoundary${Math.random().toString(16).slice(2)}`,
    bodyWordWrap: source.bodyWordWrap ?? true,
    auth: {
      type: "NONE",
      token: "",
      username: "",
      password: "",
      key: "X-Api-Key",
      value: "",
    },
    timeoutSeconds: 60,
    followRedirect: false,
    requestTab: "params",
    requestPaneRatio: source.requestPaneRatio ?? DEFAULT_REQUEST_PANE_RATIO,
    responseExpandedRatio:
      source.responseExpandedRatio ?? source.requestPaneRatio ?? DEFAULT_REQUEST_PANE_RATIO,
    responseCollapsed: source.responseCollapsed ?? true,
    responseState: "IDLE",
    response: null,
    sending: false,
    cancelSource: null,
    definitionLoading: Boolean(source.apiId),
    initialSignature: "",
  });
};

const createBlankTab = () => {
  if (tabs.value.length >= 20) {
    ElMessage.warning("最多同时打开 20 个测试标签");
    return;
  }
  const tab = createTabState();
  tab.initialSignature = configSignature(tab);
  tabs.value.push(tab);
  activeTabKey.value = tab.key;
  treeRef.value?.setCurrentKey(null);
  scrollTabIntoView(tab);
};

const hasTemporaryChanges = (tab) =>
  Boolean(
    tab?.initialSignature && tab.initialSignature !== configSignature(tab)
  );

const confirmBatchClose = async (closingTabs) => {
  const changedCount = closingTabs.filter(hasTemporaryChanges).length;
  if (!changedCount) return true;
  try {
    await ElMessageBox.confirm(
      `将关闭 ${closingTabs.length} 个标签，其中 ${changedCount} 个存在临时修改，关闭后将无法恢复，是否继续？`,
      "批量关闭测试标签",
      {
        type: "warning",
        confirmButtonText: "继续关闭",
        cancelButtonText: "取消",
      }
    );
    return true;
  } catch (_) {
    return false;
  }
};

const removeTabs = (closingTabs) => {
  const closingKeys = new Set(closingTabs.map((tab) => tab.key));
  if (!closingKeys.size) return;
  const activeIndex = tabs.value.findIndex(
    (tab) => tab.key === activeTabKey.value
  );
  tabs.value = tabs.value.filter((tab) => !closingKeys.has(tab.key));
  if (!tabs.value.length) {
    createBlankTab();
    return;
  }
  if (closingKeys.has(activeTabKey.value)) {
    const nextTab =
      tabs.value[Math.min(Math.max(activeIndex, 0), tabs.value.length - 1)];
    activeTabKey.value = nextTab.key;
    locateApiTreeNode(nextTab);
    scrollTabIntoView(nextTab);
  }
};

const closeTab = async (tab) => {
  if (tab.sending) {
    ElMessage.warning("请先取消正在发送的请求");
    return;
  }
  const changed = hasTemporaryChanges(tab);
  if (changed) {
    try {
      await ElMessageBox.confirm(
        "当前标签存在未保存的临时修改，关闭后将无法恢复，是否继续？",
        "关闭测试标签",
        {
          type: "warning",
          confirmButtonText: "继续关闭",
          cancelButtonText: "取消",
        }
      );
    } catch (_) {
      return;
    }
  }
  const index = tabs.value.findIndex((item) => item.key === tab.key);
  if (index < 0) return;
  tabs.value.splice(index, 1);
  if (!tabs.value.length) {
    createBlankTab();
  } else if (activeTabKey.value === tab.key) {
    const nextTab = tabs.value[Math.min(index, tabs.value.length - 1)];
    activeTabKey.value = nextTab.key;
    locateApiTreeNode(nextTab);
  }
};

const closeTabContextMenu = () => {
  tabContextMenu.visible = false;
  tabContextMenu.tabKey = "";
};

const openTabContextMenu = (event, tab) => {
  const menuWidth = 150;
  const menuHeight = 160;
  const viewportPadding = 8;
  tabContextMenu.tabKey = tab.key;
  tabContextMenu.left = Math.max(
    viewportPadding,
    Math.min(event.clientX, window.innerWidth - menuWidth - viewportPadding)
  );
  tabContextMenu.top = Math.max(
    viewportPadding,
    Math.min(event.clientY, window.innerHeight - menuHeight - viewportPadding)
  );
  tabContextMenu.visible = true;
};

const scrollTabIntoView = (tab, behavior = "smooth") => {
  nextTick(() => {
    const viewport = tabListRef.value;
    const element = Array.from(
      viewport?.querySelectorAll(".work-tab") || []
    ).find((item) => item.dataset.tabKey === tab?.key);
    if (!viewport || !element) return;
    const left = element.offsetLeft;
    const right = left + element.offsetWidth;
    if (left < viewport.scrollLeft) {
      viewport.scrollTo({ left, behavior });
    } else if (right > viewport.scrollLeft + viewport.clientWidth) {
      viewport.scrollTo({ left: right - viewport.clientWidth, behavior });
    }
  });
};

const handleTabWheel = (event) => {
  const viewport = tabListRef.value;
  if (!viewport) return;
  const delta =
    Math.abs(event.deltaX) > Math.abs(event.deltaY)
      ? event.deltaX
      : event.deltaY;
  viewport.scrollLeft += delta;
  closeTabContextMenu();
};

const pinTab = (tab) => {
  const index = tabs.value.findIndex((item) => item.key === tab.key);
  if (index < 0) return;
  tab.pinned = !tab.pinned;
  const [current] = tabs.value.splice(index, 1);
  const lastPinnedIndex = tabs.value.reduce(
    (result, item, itemIndex) => (item.pinned ? itemIndex : result),
    -1
  );
  tabs.value.splice(lastPinnedIndex + 1, 0, current);
  scrollTabIntoView(current);
};

const closeTabsByContext = async (targetTab, command) => {
  // 固定标签和正在发送请求的标签不参与批量关闭，避免误关重要上下文或中断请求。
  const closingTabs = tabs.value.filter((tab) => {
    if (tab.sending || tab.pinned) return false;
    return command === "close-all" || tab.key !== targetTab.key;
  });
  if (!closingTabs.length) {
    ElMessage.info(
      command === "close-all" ? "暂无可关闭的标签页" : "暂无其他可关闭的标签页"
    );
    return;
  }
  if (!(await confirmBatchClose(closingTabs))) return;
  removeTabs(closingTabs);
  const skippedSending = tabs.value.filter((tab) => tab.sending).length;
  if (skippedSending)
    ElMessage.warning("正在发送请求的标签已保留，请取消请求后再关闭");
};

const handleTabContextCommand = async (command) => {
  const tab = contextMenuTab.value;
  closeTabContextMenu();
  if (!tab) return;
  if (command === "pin") {
    pinTab(tab);
  } else if (command === "close") {
    await closeTab(tab);
  } else if (command === "close-others" || command === "close-all") {
    await closeTabsByContext(tab, command);
  }
};

const normalizeMethod = (method) => {
  const value = String(method || "GET").toUpperCase();
  // API 定义中的请求方式使用字典值存储：1-GET、2-POST。
  return { 1: "GET", 2: "POST" }[value] || value;
};
const findMethodOption = (method) =>
  methodOptions.value.find(
    (option) => String(option.value).toUpperCase() === normalizeMethod(method)
  );
const methodLabel = (method) =>
  findMethodOption(method)?.label || normalizeMethod(method);
const methodDictClass = (method) => findMethodOption(method)?.elTagClass || "";
const methodColorMap = {
  success: { color: "#009e21", background: "rgba(0, 158, 33, 0.1)" },
  warning: { color: "#ffb800", background: "rgba(255, 184, 0, 0.1)" },
  danger: { color: "#ec544d", background: "rgba(236, 84, 77, 0.1)" },
  info: { color: "#8737a3", background: "#f0eef9" },
  primary: { color: "var(--qt-primary)", background: "rgba(var(--qt-primary-rgb), 0.08)" },
  default: { color: "var(--qt-text-regular)", background: "#f4f4f5" },
};
const methodDictStyle = (method) => {
  const dictType = findMethodOption(method)?.elTagType || "default";
  const colors = methodColorMap[dictType] || methodColorMap.default;
  return {
    color: colors.color,
    "--method-color": colors.color,
    "--method-bg": colors.background,
  };
};
const enabledCount = (rows) =>
  (rows || []).filter((row) => row.enabled && row.key?.trim()).length;
const splitGridStyle = computed(() => {
  const ratio = activeTab.value?.requestPaneRatio ?? DEFAULT_REQUEST_PANE_RATIO;
  return {
    "--request-pane-size": `calc(${ratio * 100}% - ${
      ratio * WORKSPACE_RESIZER_HEIGHT
    }px)`,
  };
});
let stopResponseResize;
const startResponseResize = (event) => {
  if (event.button !== 0 || !activeTab.value || !workspaceSplitRef.value)
    return;
  event.preventDefault();
  stopResponseResize?.();

  const tab = activeTab.value;
  const startExpandedRatio = tab.responseExpandedRatio ?? tab.requestPaneRatio;
  const splitRect = workspaceSplitRef.value.getBoundingClientRect();
  const availableHeight = Math.max(
    splitRect.height - WORKSPACE_RESIZER_HEIGHT,
    1
  );
  const minRequestHeight = Math.min(160, availableHeight * 0.45);
  const minResponseHeight = Math.min(
    RESPONSE_COLLAPSED_HEIGHT,
    availableHeight * 0.45
  );
  const minRequestRatio = minRequestHeight / availableHeight;
  const maxRequestRatio =
    (availableHeight - minResponseHeight) / availableHeight;

  const handlePointerMove = (moveEvent) => {
    const pointerOffset = moveEvent.clientY - splitRect.top;
    const nextRatio = Math.min(
      maxRequestRatio,
      Math.max(minRequestRatio, pointerOffset / availableHeight)
    );
    const nextResponseHeight = availableHeight * (1 - nextRatio);
    if (
      tab.responseCollapsed &&
      nextResponseHeight <= RESPONSE_COLLAPSE_THRESHOLD
    )
      return;
    tab.responseCollapsed = false;
    tab.requestPaneRatio = nextRatio;
    if (nextResponseHeight > RESPONSE_COLLAPSE_THRESHOLD)
      tab.responseExpandedRatio = nextRatio;
  };
  const handlePointerUp = () => {
    const responseHeight = availableHeight * (1 - tab.requestPaneRatio);
    if (
      !tab.responseCollapsed &&
      responseHeight <= RESPONSE_COLLAPSE_THRESHOLD
    ) {
      tab.responseCollapsed = true;
      tab.requestPaneRatio = startExpandedRatio;
      tab.responseExpandedRatio = startExpandedRatio;
    }
    stopResponseResize?.();
  };
  const previousCursor = document.body.style.cursor;
  const previousUserSelect = document.body.style.userSelect;
  document.body.style.cursor = "row-resize";
  document.body.style.userSelect = "none";
  document.addEventListener("pointermove", handlePointerMove);
  document.addEventListener("pointerup", handlePointerUp);
  document.addEventListener("pointercancel", handlePointerUp);

  stopResponseResize = () => {
    document.removeEventListener("pointermove", handlePointerMove);
    document.removeEventListener("pointerup", handlePointerUp);
    document.removeEventListener("pointercancel", handlePointerUp);
    document.body.style.cursor = previousCursor;
    document.body.style.userSelect = previousUserSelect;
    stopResponseResize = null;
  };
};
// GET 请求在接口测试工作台中允许携带 Body，与 POST 等方法保持一致；
// HEAD 按协议语义继续不提供请求体编辑与发送能力。
const isBodyMethodDisabled = (tab) => normalizeMethod(tab?.method) === "HEAD";
const normalizedContentType = bodyContentKey;
const isBodyTypeActive = (tab, contentType) => {
  if (isBodyMethodDisabled(tab)) return !contentType;
  return (
    normalizedContentType(tab?.contentType) ===
    normalizedContentType(contentType)
  );
};
const setBodyType = (tab, contentType) => {
  if (!tab || tab.sending || isBodyMethodDisabled(tab)) return;
  tab.bodyContents ||= {};
  tab.bodyContents[bodyContentKey(tab.contentType)] = tab.body;
  tab.contentType = contentType;
  if (
    ["multipart/form-data", "application/x-www-form-urlencoded"].includes(
      bodyContentKey(contentType)
    )
  ) {
    tab.bodyFields ||= {};
    tab.bodyFields[bodyContentKey(contentType)] ||= [createKeyValue()];
  }
  tab.body = tab.bodyContents[bodyContentKey(contentType)] || "";
};
const isFormBody = (tab) =>
  ["multipart/form-data", "application/x-www-form-urlencoded"].includes(
    normalizedContentType(tab?.contentType)
  );
const isJsonBody = (tab) =>
  normalizedContentType(tab?.contentType).includes("json");
const isXmlBody = (tab) =>
  normalizedContentType(tab?.contentType).includes("xml");
const isTextBody = (tab) =>
  normalizedContentType(tab?.contentType) === "text/plain";
const isCodeBody = (tab) =>
  isJsonBody(tab) || isXmlBody(tab) || isTextBody(tab);
const canFormatBody = (tab) => isJsonBody(tab) || isXmlBody(tab);
const bodyEditorLanguage = (tab) =>
  isJsonBody(tab) ? "json" : isXmlBody(tab) ? "xml" : "plaintext";
const formatCodeBody = (tab) => {
  if (!tab?.body?.trim()) return;
  try {
    if (isJsonBody(tab)) {
      JSON.parse(tab.body);
    } else if (isXmlBody(tab)) {
      const xmlDocument = new DOMParser().parseFromString(
        tab.body,
        "application/xml"
      );
      if (xmlDocument.querySelector("parsererror"))
        throw new Error("INVALID_XML");
    }
    if (bodyEditorRef.value?.format) {
      bodyEditorRef.value.format();
    }
  } catch (_) {
    ElMessage.warning(
      `请求体不是有效的 ${isJsonBody(tab) ? "JSON" : "XML"}，无法格式化`
    );
  }
};

const formatTreeNode = (node, parentTreeId = null) => {
  const type = node.type || "CAT";
  return {
    ...node,
    type,
    parentTreeId,
    treeId: node.treeId || `API_SERVICE:${type}:${node.id}`,
    leaf: ["TABLE", "TASK", "API"].includes(type),
    children: (node.children || []).map((child) =>
      formatTreeNode(child, node.treeId)
    ),
  };
};

const treeQuery = (extra = {}) => ({
  sceneType: "API_SERVICE",
  ...extra,
});

const createApiServiceRoot = (nodes) => ({
  id: "API_SERVICE",
  treeId: API_SERVICE_ROOT_ID,
  type: "ROOT",
  sceneType: "API_SERVICE",
  name: "数据服务",
  leaf: false,
  children: nodes.map((node) => formatTreeNode(node, API_SERVICE_ROOT_ID)),
});

const collectTreeNodeIds = (nodes, ids = []) => {
  (nodes || []).forEach((node) => {
    if (node.treeId) ids.push(node.treeId);
    if (node.children?.length) collectTreeNodeIds(node.children, ids);
  });
  return ids;
};

const loadTree = async () => {
  const requestId = ++treeRequestSequence;
  treeLoading.value = true;
  treeError.value = false;
  try {
    const response = await getLineageTree(
      treeQuery({ keyword: treeKeyword.value.trim() || undefined })
    );
    if (requestId !== treeRequestSequence) return;
    if (response.code !== 200) throw new Error(response.msg || "目录加载失败");
    const nextTreeData = [createApiServiceRoot(response.data?.rows || [])];
    treeData.value = nextTreeData;
    treeExpandedKeys.value = treeKeyword.value.trim()
      ? collectTreeNodeIds(nextTreeData)
      : [API_SERVICE_ROOT_ID];
  } catch (error) {
    if (requestId !== treeRequestSequence) return;
    treeData.value = [];
    treeError.value = true;
    console.error("加载 API 目录失败", error);
  } finally {
    if (requestId === treeRequestSequence) treeLoading.value = false;
  }
};

const loadTreeNode = async (node, resolve) => {
  if (node.level === 0) {
    resolve(treeData.value);
    return;
  }
  // API_SERVICE 是前端构造的虚拟根节点，不对应后端的分类 ID
  if (node.data?.type === "ROOT") {
    resolve(node.data.children || []);
    return;
  }
  if (node.data.children?.length) {
    resolve(node.data.children);
    return;
  }
  if (node.data?.leaf || node.data?.type === "LOAD_MORE") {
    resolve([]);
    return;
  }
  try {
    const response = await getLineageTree(
      treeQuery({
        nodeType: node.data.type,
        nodeId: node.data.id,
        keyword: node.data.keyword,
      })
    );
    const rows = response.data?.rows || [];
    const children = rows.map((item) => formatTreeNode(item, node.data.treeId));
    if (Number(response.data?.total || 0) > rows.filter((row) => row.type === "API").length) {
      children.push(createLoadMoreNode(node.data, 2));
    }
    node.data.children = children;
    resolve(children);
  } catch (error) {
    ElMessage.error("加载类目下的 API 失败");
    resolve([]);
  }
};

const createLoadMoreNode = (parent, pageNum) => ({
  id: `${parent.id}-${pageNum}`,
  treeId: `${parent.treeId}:MORE:${pageNum}`,
  type: "LOAD_MORE",
  name: "加载更多 API",
  leaf: true,
  parentTreeId: parent.treeId,
  parentId: parent.id,
  parentCode: parent.catCode || parent.code,
  pageNum,
});

const loadMoreApis = async (moreNode) => {
  const parentNode = treeRef.value?.getNode(moreNode.parentTreeId);
  if (!parentNode) return;
  try {
    const response = await getLineageTree(
      treeQuery({
        nodeType: parentNode.data.type,
        nodeId: moreNode.parentId,
        keyword: parentNode.data.keyword,
        pageNum: moreNode.pageNum,
      })
    );
    const rows = response.data?.rows || [];
    const existing = (parentNode.data.children || []).filter(
      (item) => item.type !== "LOAD_MORE"
    );
    const nextChildren = [
      ...existing,
      ...rows.map((item) => formatTreeNode(item, parentNode.data.treeId)),
    ];
    if (Number(response.data?.total || 0) > nextChildren.filter((row) => row.type === "API").length) {
      nextChildren.push(
        createLoadMoreNode(parentNode.data, moreNode.pageNum + 1)
      );
    }
    parentNode.data.children = nextChildren;
    treeRef.value.updateKeyChildren(parentNode.data.treeId, nextChildren);
  } catch (_) {
    ElMessage.error("加载更多 API 失败，请重试");
  }
};

const handleTreeNodeClick = (data) => {
  if (data.type === "LOAD_MORE") {
    loadMoreApis(data);
  } else if (data.leaf) {
    openApiTab(data);
  }
};

const openApiTab = async (node) => {
  const apiId = String(node.apiId || node.id);
  const existing = tabs.value.find((tab) => tab.apiId === apiId);
  if (existing) {
    existing.treeId = node.treeId;
    activeTabKey.value = existing.key;
    scrollTabIntoView(existing);
    return;
  }
  if (tabs.value.length >= 20) {
    ElMessage.warning("最多同时打开 20 个测试标签，请先关闭不需要的标签");
    return;
  }
  const tab = createTabState({
    apiId,
    treeId: node.treeId,
    title: node.apiName || node.name,
    sourceName: node.apiName || node.name,
    apiVersion: node.apiVersion,
    method: node.reqMethod,
    url: normalizeApiUrl(buildPublishedApiPath(node.apiVersion, node.apiUrl)),
  });
  tabs.value.push(tab);
  activeTabKey.value = tab.key;
  scrollTabIntoView(tab);
  try {
    const response = await getDsApi(apiId);
    if (response.code !== 200 || !response.data)
      throw new Error(response.msg || "API 定义加载失败");
    initializeFromApi(tab, response.data);
  } catch (error) {
    ElMessage.error("API 定义加载失败，请刷新目录后重试");
    tab.responseState = "REQUEST_ERROR";
    tab.response = {
      errorSummary: "API 定义加载失败",
      errorDetail: error?.message || "",
    };
  } finally {
    tab.definitionLoading = false;
    tab.initialSignature = configSignature(tab);
  }
};

const locateApiTreeNode = async (tab) => {
  const tree = treeRef.value;
  if (!tree) return;
  if (!tab?.apiId || !tab.treeId) {
    tree.setCurrentKey(null);
    return;
  }

  const targetNode = tree.getNode(tab.treeId);
  if (!targetNode) return;
  let parentNode = targetNode.parent;
  while (parentNode?.level > 0) {
    parentNode.expanded = true;
    parentNode = parentNode.parent;
  }
  tree.setCurrentKey(tab.treeId);
  await nextTick();
  tree.$el
    ?.querySelector(".el-tree-node.is-current")
    ?.scrollIntoView({ block: "nearest", behavior: "smooth" });
};

const handleTabClick = (tab) => {
  activeTabKey.value = tab.key;
  locateApiTreeNode(tab);
  scrollTabIntoView(tab);
};

const safeParse = (value, fallback) => {
  if (value == null || value === "") return fallback;
  let parsed = value;
  if (typeof value === "string") {
    try {
      parsed = JSON.parse(value);
    } catch (_) {
      return fallback;
    }
  }
  if (parsed == null) return fallback;
  if (Array.isArray(fallback)) return Array.isArray(parsed) ? parsed : fallback;
  if (typeof fallback === "object") {
    return typeof parsed === "object" && !Array.isArray(parsed)
      ? parsed
      : fallback;
  }
  return parsed;
};

const flattenParams = (params, result = []) => {
  (params || []).forEach((item) => {
    const children = item.daAssetApiParamList || item.children;
    if (Array.isArray(children) && children.length) {
      flattenParams(children, result);
    } else {
      result.push(item);
    }
  });
  return result;
};

const initializeFromApi = (tab, api) => {
  tab.title = api.name || tab.title;
  tab.sourceName = api.name || tab.sourceName;
  tab.apiVersion = api.apiVersion || "";
  tab.method = normalizeMethod(api.reqMethod || tab.method);
  tab.url = normalizeApiUrl(
    buildPublishedApiPath(tab.apiVersion, api.apiUrl || tab.url)
  );
  const params = flattenParams(safeParse(api.reqParams, []));
  tab.queryParams = params.length
    ? params.map((item) =>
        createKeyValue(
          item.name || item.paramName || item.key,
          item.defaultValue ?? item.exampleValue ?? item.paramValue ?? "",
          true,
          { dataType: item.dataType }
        )
      )
    : [];
  tab.queryParams = mergeUrlValuesIntoQueryRows(tab.url, tab.queryParams);
  tab.url = buildUrlWithQueryRows(tab.url, tab.queryParams);
  const headers = safeParse(api.headerJson, []);
  tab.headers = headers.length
    ? headers.map((item) =>
        createKeyValue(
          item.name || item.key,
          item.value ?? item.defaultValue ?? "",
          true
        )
      )
    : [createKeyValue()];
  const config = safeParse(api.configJson, {});
  tab.body = config.bodyParams || config.body || "";
  tab.contentType = config.contentType || "";
  tab.bodyContents = {
    [bodyContentKey(tab.contentType)]: tab.body,
  };
  if (
    bodyContentKey(tab.contentType) === "application/x-www-form-urlencoded" &&
    tab.body
  ) {
    tab.bodyFields["application/x-www-form-urlencoded"] = Array.from(
      new URLSearchParams(tab.body).entries()
    ).map(([key, value]) => createKeyValue(key, value));
  }
};

const normalizeApiUrl = (url) => {
  if (!url) return "";
  if (/^https?:\/\//i.test(url)) return url;
  const baseApi = import.meta.env.VITE_APP_BASE_API || "/";
  const baseUrl = new URL(
    baseApi.endsWith("/") ? baseApi : `${baseApi}/`,
    window.location.origin
  );
  return new URL(String(url).replace(/^\//, ""), baseUrl).toString();
};

const buildPublishedApiPath = (apiVersion, apiUrl) => {
  if (!apiUrl) return "";
  const path = String(apiUrl).trim();
  if (/^https?:\/\//i.test(path) || /^\/services\//i.test(path)) return path;
  const version = String(apiVersion || "v1.0.0").replace(/^\/+|\/+$/g, "");
  // 与 API 发布时的动态路由保持一致：/services/{版本}/{API路径}。
  return `/services/${version}${path.startsWith("/") ? path : `/${path}`}`;
};

const isBodyValid = (tab) => {
  if (isBodyMethodDisabled(tab) || !tab.body.trim()) return true;
  try {
    if (isJsonBody(tab)) {
      JSON.parse(tab.body);
    } else if (isXmlBody(tab)) {
      const xmlDocument = new DOMParser().parseFromString(
        tab.body,
        "application/xml"
      );
      if (xmlDocument.querySelector("parsererror")) return false;
    }
    return true;
  } catch (_) {
    return false;
  }
};

const isAuthValid = (tab) => {
  if (tab.auth.type === "BEARER") return Boolean(tab.auth.token);
  if (tab.auth.type === "BASIC")
    return Boolean(tab.auth.username && tab.auth.password);
  if (tab.auth.type === "API_KEY")
    return Boolean(tab.auth.key && tab.auth.value);
  return true;
};

const buildAuthHeader = (tab) => {
  if (tab.auth.type === "BEARER" && tab.auth.token)
    return createKeyValue("Authorization", `Bearer ${tab.auth.token}`);
  if (tab.auth.type === "BASIC") {
    const bytes = new TextEncoder().encode(
      `${tab.auth.username}:${tab.auth.password}`
    );
    const binary = Array.from(bytes, (byte) => String.fromCharCode(byte)).join(
      ""
    );
    return createKeyValue("Authorization", `Basic ${btoa(binary)}`);
  }
  if (tab.auth.type === "API_KEY" && tab.auth.key)
    return createKeyValue(tab.auth.key, tab.auth.value);
  return null;
};

const buildPayload = (tab) => {
  const headers = [...tab.headers];
  const authHeader = buildAuthHeader(tab);
  if (authHeader) headers.push(authHeader);
  const cleanRows = (rows) =>
    (rows || []).map(({ enabled, key, value }) => ({ enabled, key, value }));
  const enabledBodyFields = (
    tab.bodyFields?.[bodyContentKey(tab.contentType)] || []
  ).filter((row) => row.enabled && row.key?.trim());
  let requestBody =
    !isBodyMethodDisabled(tab) && tab.contentType ? tab.body : "";
  let requestContentType = !isBodyMethodDisabled(tab) ? tab.contentType : "";
  const requestBodyType = bodyContentKey(requestContentType);
  if (requestBodyType === "application/x-www-form-urlencoded") {
    const encodeFormValue = (value) =>
      encodeURIComponent(String(value ?? "")).replace(/%20/g, "+");
    requestBody = enabledBodyFields
      .map(
        (row) =>
          `${encodeFormValue(row.key.trim())}=${encodeFormValue(row.value)}`
      )
      .join("&");
  } else if (requestBodyType === "multipart/form-data") {
    const boundary = tab.multipartBoundary;
    requestContentType = `multipart/form-data; boundary=${boundary}`;
    requestBody =
      enabledBodyFields
        .map((row) => {
          const fieldName = row.key.trim().replace(/[\r\n"]/g, "_");
          return `--${boundary}\r\nContent-Disposition: form-data; name="${fieldName}"\r\n\r\n${
            row.value ?? ""
          }\r\n`;
        })
        .join("") + `--${boundary}--\r\n`;
  }
  return {
    apiId: tab.apiId,
    method: normalizeMethod(tab.method),
    // 查询参数由结构化列表交给后端拼接，避免地址栏参数被重复追加。
    url: stripUrlQuery(tab.url.trim()),
    queryParams: cleanRows(tab.queryParams),
    headers: cleanRows(headers),
    cookies: cleanRows(tab.cookies),
    body: requestBody,
    contentType: requestContentType,
    timeoutSeconds: tab.timeoutSeconds,
    followRedirect: tab.followRedirect,
  };
};

function configSignature(tab) {
  if (!tab) return "";
  return JSON.stringify(buildPayload(tab));
}

const sendRequest = async (tab) => {
  if (!isBodyValid(tab)) {
    ElMessage.warning(
      `请求体不是有效的 ${isJsonBody(tab) ? "JSON" : "XML"}，请检查后再发送`
    );
    tab.requestTab = "body";
    return;
  }
  if (String(tab.body || "").length > 10485760) {
    ElMessage.warning("请求体不能超过10485760个字符");
    tab.requestTab = "body";
    return;
  }
  if (
    !Number.isInteger(tab.timeoutSeconds) ||
    tab.timeoutSeconds < 1 ||
    tab.timeoutSeconds > 120
  ) {
    ElMessage.warning("超时时间应为1-120秒的正整数");
    tab.requestTab = "settings";
    return;
  }
  if (!isAuthValid(tab)) {
    ElMessage.warning("请完整填写当前认证方式所需信息");
    tab.requestTab = "auth";
    return;
  }
  if (tab.sending || tab.definitionLoading) return;
  const payload = buildPayload(tab);

  const source = axios.CancelToken.source();
  // 初始响应区保持简洁，实际发送时自动展开，确保用户可以及时看到请求状态和结果。
  if (tab.responseCollapsed) {
    tab.responseCollapsed = false;
    tab.requestPaneRatio = DEFAULT_REQUEST_PANE_RATIO;
    tab.responseExpandedRatio = DEFAULT_REQUEST_PANE_RATIO;
  }
  tab.cancelSource = source;
  tab.sending = true;
  tab.responseState = "SENDING";
  tab.response = null;
  try {
    const response = await executeApiTest(payload, {
      cancelToken: source.token,
      timeout: (tab.timeoutSeconds + 5) * 1000,
    });
    if (response.code !== 200 || !response.data)
      throw new Error(response.msg || "接口测试执行失败");
    tab.response = response.data;
    tab.responseState = response.data.resultType || "REQUEST_ERROR";
  } catch (error) {
    if (axios.isCancel(error)) {
      tab.responseState = "CANCELLED";
      tab.response = { errorSummary: "本次请求已由用户主动取消" };
    } else {
      tab.responseState = "REQUEST_ERROR";
      tab.response = {
        errorSummary: error?.msg || error?.message || "接口测试执行失败",
      };
    }
  } finally {
    tab.sending = false;
    tab.cancelSource = null;
  }
};

const cancelRequest = (tab) => {
  tab.cancelSource?.cancel("API test cancelled by user");
};

const collapseResponse = (tab) => {
  if (!tab) return;
  tab.responseCollapsed = true;
};

const expandResponse = (tab) => {
  if (!tab) return;
  tab.requestPaneRatio = tab.responseExpandedRatio ?? DEFAULT_REQUEST_PANE_RATIO;
  tab.responseCollapsed = false;
};

watch(treeKeyword, () => {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(loadTree, 500);
});

onMounted(() => {
  createBlankTab();
  loadTree();
  document.addEventListener("click", closeTabContextMenu);
  window.addEventListener("resize", closeTabContextMenu);
  window.addEventListener("blur", closeTabContextMenu);
});

onBeforeUnmount(() => {
  clearTimeout(searchTimer);
  stopCatalogResize?.();
  stopResponseResize?.();
  document.removeEventListener("click", closeTabContextMenu);
  window.removeEventListener("resize", closeTabContextMenu);
  window.removeEventListener("blur", closeTabContextMenu);
  tabs.value.forEach((tab) =>
    tab.cancelSource?.cancel("Route change: Request canceled")
  );
});
</script>

<style scoped lang="scss">
.api-test-workbench {
  --workbench-green: #128b78;
  --workbench-ink: #233047;
  height: calc(100vh - 94px - 24px);
  min-height: 0;
  display: grid;
  grid-template-columns: var(--catalog-width, 280px) 15px minmax(0, 1fr);
  margin: var(--qt-space-3);
  overflow: hidden;
  border: 0;
  border-radius: 0;
  background: var(--qt-surface-background);
  box-shadow: none;
}
.api-test-workbench.catalog-collapsed {
  grid-template-columns: 0 15px minmax(0, 1fr);
  margin-left: 0;
}

.api-catalog {
  display: flex;
  min-width: 0;
  flex-direction: column;
  overflow: hidden;
  background: var(--qt-surface-background);
}
.catalog-resizer {
  position: relative;
  z-index: 6;
  width: 15px;
  min-width: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: ew-resize;
  background: var(--qt-page-background);
}
.catalog-collapse-button {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 28px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
  border: 0;
  color: #aaa;
  background: transparent;
  font-size: 20px;
  cursor: pointer;
  transform: translate(-50%, -50%);
}
.catalog-collapse-button:hover {
  color: var(--el-color-primary);
}
.catalog-search {
  width: auto;
  margin: 10px 10px 15px;
}
.catalog-search :deep(.el-input__wrapper) {
  border-radius: var(--qt-radius-small);
}
.tree-area {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 0 10px var(--qt-space-3);
  scrollbar-width: thin;
}
.api-tree {
  min-width: 100%;
  background: transparent;
  color: var(--qt-text-primary);
}
.api-tree-node {
  width: 100%;
  min-width: 0;
  display: flex;
  flex: 1;
  align-items: center;
  padding-right: var(--qt-space-3);
  line-height: 1;
}
.node-icon-wrapper {
  width: 18px;
  height: 18px;
  flex: none;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 6px;
}
.node-icon {
  width: 18px;
  height: 18px;
  display: block;
  object-fit: contain;
}
.node-label {
  min-width: 0;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-family: "PingFang SC", sans-serif;
  font-size: var(--qt-font-size-base);
  line-height: 18px;
  color: var(--qt-text-primary);
}
.more-node-icon {
  flex: none;
  margin-right: 6px;
  color: #7d899a;
}
.is-load-more .node-label {
  color: var(--qt-primary);
}
.api-tree :deep(.el-tree-node__content:hover) {
  background: #f5f7fa;
}
.api-tree :deep(.el-tree-node.is-current > .el-tree-node__content) {
  border: none;
  background: var(--qt-primary-light);
}
.api-tree :deep(.el-tree-node.is-current > .el-tree-node__content .node-label) {
  color: var(--qt-primary);
}
.api-tree :deep(.el-tree-node__expand-icon) {
  position: relative;
  width: 14px;
  height: 24px !important;
  flex: none;
  padding: 0 var(--qt-space-1) 0 0;
  line-height: 24px !important;
  color: transparent;
  transform: none !important;
}
.api-tree :deep(.el-tree-node__expand-icon svg) {
  display: none;
}
.api-tree :deep(.el-tree-node__expand-icon::before) {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 4px;
  height: 4px;
  content: "";
  border-right: 1.3px solid var(--qt-text-primary);
  border-bottom: 1.3px solid var(--qt-text-primary);
  transform: translate(-60%, -50%) rotate(-45deg);
  transition: transform 0.16s ease;
}
.api-tree :deep(.el-tree-node__expand-icon.expanded::before) {
  transform: translate(-50%, -65%) rotate(45deg);
}
.api-tree :deep(.el-tree-node__expand-icon.is-leaf::before) {
  display: none;
}

.workbench-main {
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--qt-surface-background);
}
.tab-strip {
  height: var(--qt-control-height);
  flex: none;
  display: flex;
  align-items: center;
  overflow: hidden;
  border-bottom: 1px solid #d8dee9;
  background: var(--qt-surface-background);
}
.tab-list {
  min-width: 0;
  max-width: calc(100% - 30px);
  flex: 0 1 auto;
  display: flex;
  overflow-x: auto;
  background: #fafafa;
  scrollbar-width: none;
}
.tab-list::-webkit-scrollbar {
  display: none;
}
.work-tab {
  position: relative;
  min-width: 140px;
  max-width: 280px;
  height: var(--qt-control-height);
  flex: 0 0 188px;
  display: flex;
  align-items: center;
  gap: 6px;
  box-sizing: border-box;
  padding: 0 var(--qt-space-2) 0 var(--qt-space-3);
  border: 0;
  border-top: 2px solid transparent;
  border-right: 1px solid #d8dee9;
  border-radius: 0;
  outline: none;
  color: #8b95a5;
  background: #f4f6fa;
  font-size: var(--qt-font-size-base);
  cursor: pointer;
  user-select: none;
}
.work-tab.active {
  border-top-color: var(--el-color-primary);
  color: var(--el-color-primary);
  background: var(--qt-surface-background);
}
.work-tab.pinned::after {
  position: absolute;
  top: 3px;
  right: 3px;
  width: 4px;
  height: 4px;
  content: "";
  border-radius: 50%;
  background: var(--el-color-primary);
}
.tab-method {
  height: 18px;
  flex: none;
  display: inline-block;
  font-size: 12px;
  font-weight: 650;
  line-height: 18px;
}
.tab-title {
  min-width: 0;
  height: 18px;
  flex: 1;
  display: block;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-regular);
  line-height: 18px;
  text-align: left;
}
.tab-close {
  width: 22px;
  height: 22px;
  flex: none;
  margin-left: auto;
  border-radius: 0;
  font-size: var(--qt-font-size-base);
}
.tab-close:hover {
  color: var(--el-color-primary);
}
.new-tab-button {
  width: 30px;
  height: 30px;
  flex: 0 0 30px;
  margin: 0;
  padding: 0;
  border-radius: 0;
  color: #8b95a5;
  font-size: 18px;
}
.tab-context-menu {
  position: fixed;
  z-index: 3000;
  width: 150px;
  box-sizing: border-box;
  padding: 6px 0;
  border: 1px solid #e3e7ee;
  border-radius: var(--qt-radius-medium);
  background: var(--qt-surface-background);
  box-shadow: 0 8px 24px rgba(15, 35, 70, 0.16);
}
.tab-context-item {
  width: 100%;
  height: 34px;
  display: flex;
  align-items: center;
  gap: 9px;
  box-sizing: border-box;
  padding: 0 14px;
  border: 0;
  color: #303846;
  background: var(--qt-surface-background);
  font-size: 13px;
  line-height: 34px;
  text-align: left;
  cursor: pointer;
}
.tab-context-item:hover {
  color: var(--el-color-primary);
  background: rgba(var(--qt-primary-rgb), 0.08);
}
.tab-context-item > .el-icon,
.context-icon-placeholder,
.context-menu-icon {
  width: 14px;
  height: 14px;
  flex: 0 0 14px;
}
.tab-context-item > .el-icon,
.context-menu-icon {
  color: #303133;
  opacity: 0.88;
}
.tab-context-item > .el-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: var(--qt-font-size-base);
}
.tab-context-item > .el-icon > svg {
  width: 14px;
  height: 14px;
}
.context-menu-icon {
  display: block;
  object-fit: contain;
  filter: brightness(0) saturate(100%);
}
.tab-context-separator {
  height: 1px;
  margin: 5px 0;
  background: #ebeef5;
}
.tab-workspace {
  position: relative;
  flex: 1;
  min-height: 0;
  display: grid;
  grid-template-rows: 52px minmax(0, 1fr);
  overflow: hidden;
  padding: 0 18px var(--qt-space-3);
}
.tab-workspace.response-collapsed {
  padding-bottom: 0;
}
.request-command {
  height: var(--qt-control-height);
  align-self: center;
  display: flex;
  align-items: stretch;
  gap: var(--qt-space-2);
  box-sizing: border-box;
}
.request-target {
  min-width: 0;
  height: var(--qt-control-height);
  flex: 1;
  display: flex;
  align-items: center;
  box-sizing: border-box;
  padding: 2px var(--qt-space-1);
  border-radius: var(--qt-radius-small);
  background: var(--el-fill-color-blank, var(--qt-surface-background));
  box-shadow: 0 0 0 1px
    var(--el-input-border-color, var(--el-border-color, var(--qt-border-color))) inset;
  transition: box-shadow 0.2s cubic-bezier(0.645, 0.045, 0.355, 1);
}
.request-target:focus-within {
  box-shadow: 0 0 0 1px
    var(--el-input-focus-border-color, var(--el-color-primary)) inset;
}
.method-select {
  width: 104px;
  flex: none;
}
.method-select :deep(.el-input__wrapper),
.method-select :deep(.el-select__wrapper) {
  min-height: 24px;
  border-radius: var(--qt-radius-small);
  background: var(--method-bg, var(--qt-surface-background));
  box-shadow: none;
}
.method-select :deep(.el-input__inner),
.method-select :deep(.el-select__selected-item) {
  color: var(--method-color, var(--qt-text-regular));
  font-weight: 650;
}
.method-select :deep(.el-select__caret) {
  color: var(--method-color, #a8abb2);
}
.url-input {
  flex: 1;
  font-size: var(--el-font-size-base, 14px);
}
.url-input :deep(.el-input__wrapper),
.url-input :deep(.el-input__wrapper.is-focus) {
  min-height: 26px;
  padding-right: var(--qt-space-2);
  border-radius: 0;
  background: transparent;
  box-shadow: none;
}
.url-input :deep(.el-input__inner) {
  color: var(--el-text-color-regular, var(--qt-text-regular));
  font-size: var(--el-font-size-base, 14px);
}
.url-input :deep(.el-input__inner::placeholder) {
  color: var(--el-text-color-placeholder, #a8abb2);
}
.send-button {
  flex: none;
  align-self: center;
}
:global(.api-test-send-button) {
  min-width: 54px;
  height: var(--qt-control-height);
  margin: 0;
  padding: var(--qt-space-2) 11px;
  border-radius: var(--qt-radius-small);
  font-size: 12px;
}
.request-executing-mask {
  position: absolute;
  z-index: 20;
  inset: 0;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  box-sizing: border-box;
  padding-top: 78px;
  background: rgb(255 255 255 / 78%);
}
.request-executing-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--qt-space-5);
}
.request-executing-content > .el-icon {
  color: var(--el-color-primary);
  font-size: 28px;
}
.request-cancel-button {
  min-width: 66px;
  height: var(--qt-control-height);
  margin: 0;
  border-radius: var(--qt-radius-medium);
  color: #3f4d61;
  background: var(--qt-surface-background);
}
:global(.api-test-method-popper .el-select-dropdown__item) {
  height: 30px;
  padding: 0 var(--qt-space-3);
  font-size: 12px;
  line-height: 30px;
  font-weight: 600;
}
:global(.api-test-method-popper .el-select-dropdown__item.is-selected) {
  background: var(--method-bg, #f4f4f5);
}
.tree-area :deep(.el-button--primary.is-link) {
  color: var(--el-color-primary);
}
.workspace-split {
  min-height: 0;
  display: grid;
  grid-template-rows: minmax(160px, var(--request-pane-size)) 3px minmax(
      50px,
      1fr
    );
  margin: 0 -18px;
  overflow: hidden;
}
.workspace-split.response-collapsed {
  grid-template-rows: minmax(0, 1fr) 3px 42px;
}
.request-editor {
  position: relative;
  z-index: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  padding-top: 2px;
  background: var(--qt-surface-background);
}
.request-editor > :deep(.el-tabs) {
  min-height: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
}
.request-editor :deep(.el-tabs__header) {
  margin-bottom: 0;
}
.request-editor :deep(.el-tabs__nav) {
  margin-left: 18px;
}
.request-editor :deep(.el-tabs__content) {
  min-height: 0;
  flex: 1;
  box-sizing: border-box;
  overflow: auto;
  padding: 0 18px;
}
.request-editor :deep(.el-tab-pane) {
  height: 100%;
}
.request-editor :deep(.el-tabs__item) {
  height: 42px;
  padding: 0 14px;
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
}
.request-editor :deep(.el-tabs__item.is-active) {
  color: var(--qt-text-primary);
}
.request-editor :deep(.el-tabs__active-bar) {
  height: 2px;
  background: var(--el-color-primary);
}
.request-tab-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.request-tab-count {
  min-width: 16px;
  height: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  box-sizing: border-box;
  padding: 0 var(--qt-space-1);
  border-radius: 8px;
  color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
  font-size: 11px;
  line-height: 16px;
}
.body-editor {
  height: 100%;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.body-type-tabs {
  height: 48px;
  display: flex;
  align-items: flex-start;
  gap: var(--qt-space-1);
  box-sizing: border-box;
  padding: 13px 0 9px;
  overflow-x: auto;
  border-bottom: 1px solid #edf0f4;
}
.body-type-button {
  height: 26px;
  flex: none;
  padding: 0 10px;
  border: 0;
  border-radius: var(--qt-radius-small);
  color: var(--qt-text-primary);
  background: transparent;
  font: inherit;
  font-size: 12px;
  cursor: pointer;
}
.body-type-button:not(.active):hover:not(:disabled) {
  color: var(--qt-text-primary);
  background: transparent;
}
.body-type-button.active {
  color: var(--qt-text-inverse);
  background: var(--el-color-primary);
}
.body-type-button:disabled {
  cursor: not-allowed;
  opacity: 0.55;
}
.body-type-button.active:disabled {
  opacity: 1;
}
.body-empty {
  min-height: 122px;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--qt-space-2);
  margin-top: var(--qt-space-2);
  border: 1px solid #edf0f4;
  border-radius: var(--qt-radius-small);
  background: var(--qt-surface-background);
}
.body-empty-image {
  width: 180px;
  height: 110px;
  flex: none;
  object-fit: contain;
}
.body-empty strong {
  color: #8090a8;
  font-size: 16px;
  line-height: 22px;
}
.body-form-editor {
  min-height: 0;
  flex: 1;
  margin-top: 0;
  overflow: auto;
}
.body-content {
  position: relative;
  margin-top: var(--qt-space-2);
}
.body-textarea :deep(.el-textarea__inner) {
  min-height: 150px !important;
  padding: 10px var(--qt-space-3);
  border-radius: var(--qt-radius-small);
  background: #fafbfd;
  font-family: "JetBrains Mono", "Cascadia Code", monospace;
  line-height: 1.6;
  box-shadow: 0 0 0 1px #e3e8ef inset;
}
.body-textarea :deep(.el-textarea__inner:focus) {
  background: var(--qt-surface-background);
  box-shadow: 0 0 0 1px var(--el-color-primary) inset;
}
.code-body-content {
  min-height: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  border: 1px solid #e3e8ef;
  border-radius: var(--qt-radius-small);
  background: var(--qt-surface-background);
}
.code-editor-toolbar {
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 var(--qt-space-2);
  border-bottom: 1px solid #edf0f4;
}
.code-editor-actions {
  display: flex;
  align-items: center;
}
.code-editor-actions .el-button {
  --el-button-hover-bg-color: transparent;
  --el-button-active-bg-color: transparent;
  --el-fill-color-light: transparent;
  height: var(--qt-control-height);
  margin: 0;
  padding: 0 var(--qt-space-2);
  border-radius: 0;
  color: #303133;
  font-size: 13px;
}
.code-editor-actions .el-button :deep(> span) {
  display: inline-flex;
  align-items: center;
  gap: var(--qt-space-2);
}
.code-editor-action-icon {
  display: block;
  width: 14px;
  height: 14px;
  flex: 0 0 14px;
  object-fit: contain;
}
.code-editor-action-icon.format-icon {
  transform: scale(1.22);
  transform-origin: center;
}
.code-editor-actions .el-button:not(.is-disabled):hover,
.code-editor-actions .el-button.active {
  color: var(--el-color-primary);
  background: transparent !important;
}
.code-editor-actions .el-button:focus,
.code-editor-actions .el-button:focus-visible,
.code-editor-actions .el-button:active {
  outline: none;
  background: transparent !important;
  box-shadow: none;
}
.code-editor-actions
  .el-button:not(.is-disabled):hover
  .code-editor-action-icon,
.code-editor-actions .el-button.active .code-editor-action-icon {
  filter: brightness(0) saturate(100%) invert(42%) sepia(98%) saturate(2922%)
    hue-rotate(207deg) brightness(100%) contrast(95%);
}
.code-editor-shell {
  min-height: 0;
  flex: 1;
  overflow: hidden;
}
.code-editor-shell :deep(.read-json-editor) {
  background: var(--qt-surface-background);
}
.auth-form {
  max-width: 800px;
  padding-top: var(--qt-space-4);
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
}
.auth-form :deep(.el-form-item) {
  margin-bottom: var(--qt-space-4);
}
.auth-form :deep(.el-form-item__label) {
  color: var(--qt-text-primary);
  font-family: "PingFang SC", sans-serif;
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-regular) !important;
  white-space: nowrap;
}
.auth-form :deep(.el-input) {
  --el-input-border-radius: var(--el-border-radius-small) !important;
}
.auth-form :deep(.el-input__wrapper) {
  border-radius: var(--qt-radius-small) !important;
  box-shadow: 0 0 0 1px var(--qt-border-color) inset;
}
.auth-form :deep(.el-select__wrapper) {
  border-radius: var(--qt-radius-small) !important;
}
.auth-form :deep(.el-input__inner),
.auth-form :deep(.el-select__selected-item) {
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
}
:global(.api-test-auth-popper .el-select-dropdown__item) {
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
}
:global(.api-test-auth-popper .el-select-dropdown__item.is-selected) {
  color: var(--qt-text-primary);
}
.settings-form {
  max-width: 720px;
  padding-top: var(--qt-space-4);
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
}
.settings-form :deep(.el-form-item__label) {
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-regular) !important;
}
.settings-form :deep(.el-radio__label),
.settings-form :deep(.el-radio__input.is-checked + .el-radio__label),
.timeout-input :deep(.el-input__inner),
.timeout-unit {
  color: var(--qt-text-primary);
  font-size: var(--qt-font-size-base);
}
.timeout-field {
  display: inline-flex;
  align-items: center;
  gap: var(--qt-space-2);
}
.timeout-input {
  width: 220px;
}
.workspace-resizer {
  position: relative;
  z-index: 3;
  min-height: 3px;
  box-sizing: border-box;
  cursor: row-resize;
  touch-action: none;
  background: transparent;
}
.response-region {
  position: relative;
  z-index: 2;
  min-height: 0;
  overflow: hidden;
  background: var(--qt-surface-background);
  contain: paint;
}
.response-region.collapsed {
  border-top: 1px solid #e8edf3;
}
.response-collapsed-bar {
  width: 100%;
  height: 42px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-sizing: border-box;
  padding: 0 18px;
  border: 0;
  color: #263347;
  background: #f9f9f9;
  cursor: pointer;
}
.response-collapsed-title {
  display: inline-flex;
  align-items: center;
  gap: var(--qt-title-marker-gap);
  font-size: var(--qt-font-size-base);
  font-weight: 650;
}
.response-collapsed-mark {
  flex: 0 0 var(--qt-title-marker-width);
  width: var(--qt-title-marker-width);
  height: var(--qt-title-marker-height);
  border-radius: var(--qt-title-marker-radius);
  background: var(--qt-title-marker-color);
}

@media (max-width: 1100px) {
  .api-test-workbench {
    grid-template-columns: var(--catalog-width, 240px) 15px minmax(0, 1fr);
  }
}

@media (max-width: 760px) {
  .api-test-workbench {
    height: auto;
    min-height: calc(100vh - 70px);
    grid-template-columns: 1fr;
    overflow: visible;
  }
  .api-catalog {
    min-height: 260px;
    max-height: 360px;
    border-right: 0;
    border-bottom: 1px solid #e1e7ef;
  }
  .workbench-main {
    min-height: 720px;
  }
  .tab-workspace {
    grid-template-rows: 58px minmax(520px, 1fr);
  }
}
</style>
