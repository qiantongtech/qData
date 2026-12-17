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
    :class="{ 'file-resource-empty-page': !selectedDatasourceId }"
  >
    <GuideTip tip-id="da/fileResource.list" />
    <div class="pagecont-top" v-show="showSearch">
      <el-form
        class="btn-style"
        :model="queryParams"
        ref="queryRef"
        :inline="true"
        label-width="68px"
      >
        <el-form-item label="文件名" prop="fileName">
          <el-input
            v-model="queryParams.fileName"
            placeholder="请输入文件名称"
            clearable
            class="el-form-input-width"
          />
        </el-form-item>
        <el-form-item label="文件类型" prop="fileType">
          <el-select
            v-model="queryParams.fileType"
            placeholder="请选择文件类型"
            clearable
            class="el-form-input-width"
          >
            <el-option
              v-for="dict in da_file_resource_type"
              :key="dict.value"
              :label="dict.label"
              :value="dict.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button
            plain
            type="primary"
            @click="handleQuery"
            @mousedown="(e) => e.preventDefault()"
          >
            <i class="iconfont-mini icon-a-zu22377 mr5"></i>查询
          </el-button>
          <el-button @click="resetQuery" @mousedown="(e) => e.preventDefault()">
            <i class="iconfont-mini icon-a-zu22378 mr5"></i>重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    <!-- 数据连接 -->
    <ConnectionStatusBar
      :stats="statistics"
      :loading="loading.stats"
      :connection-state="connectionState"
      @change="handleDatasourceChange"
    />
    <el-container
      :class="{ 'file-resource-empty-container': !selectedDatasourceId }"
    >
      <FileResourceTree
        :datasource-id="selectedDatasourceId"
        :current-path="currentPath"
        ref="fileResourceTreeRef"
        v-model:leftWidth="leftWidth"
        @path-change="handlePathChange"
        @mutation-success="refreshAfterMutation"
      />
      <el-main class="main-content">
        <div class="pagecont-bottom">
          <div class="justify-between mb15">
            <el-row :gutter="10" class="btn-style">
              <el-col :span="1.5">
                <el-button
                  v-hasPermi="['da:dataSource:edit']"
                  type="primary"
                  plain
                  icon="Upload"
                  :disabled="!selectedDatasourceId"
                  @click="openUploadDialog('single')"
                  >上传文件</el-button
                >
              </el-col>
              <el-col :span="1.5">
                <el-button
                  v-hasPermi="['da:dataSource:edit']"
                  type="primary"
                  plain
                  icon="Upload"
                  :disabled="!selectedDatasourceId"
                  @click="openUploadDialog('batch')"
                  >批量上传</el-button
                >
              </el-col>
              <el-col :span="1.5">
                <el-button
                  v-hasPermi="['da:dataSource:query']"
                  type="primary"
                  plain
                  icon="Download"
                  :disabled="selectedRows.length === 0 || loading.batchDownload"
                  :loading="loading.batchDownload"
                  @click="handleBatchDownload"
                  >批量下载</el-button
                >
              </el-col>
              <el-col :span="1.5">
                <el-button
                  v-hasPermi="['da:dataSource:edit']"
                  type="danger"
                  plain
                  icon="Delete"
                  :disabled="selectedRows.length === 0 || loading.batchDelete"
                  :loading="loading.batchDelete"
                  @click="handleBatchDelete"
                  >批量删除</el-button
                >
              </el-col>
            </el-row>
            <right-toolbar
              v-model:showSearch="showSearch"
              @queryTable="handleQuery"
              :columns="columns"
            ></right-toolbar>
          </div>
          <qt-table v-bind="tableStore" ref="tableRef">
            <template #empty>
              <div class="emptyBg">
                <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
                <p>{{ selectedDatasourceId ? "暂无记录" : "请选择数据连接" }}</p>
              </div>
            </template>
            <template #fileType="{ row }">
              <qt-dict-tag v-if="row.directory" value="文件夹" type="primary" />
              <qt-dict-tag v-else :value="row.fileType || '-'" type="primary" />
            </template>

            <template #fileSize="{ row }">
              {{ row.directory ? "-" : formatSize(row.size) || "-" }}
            </template>

            <template #lastModified="{ row }">
              {{ row.lastModified || "-" }}
            </template>
            <template #action="{ row }">
              <el-button
                v-hasPermi="['da:dataSource:query']"
                link
                type="primary"
                @click="handlePreview(row)"
                icon="View"
              >
                预览
              </el-button>
              <el-button
                v-hasPermi="['da:dataSource:query']"
                link
                type="primary"
                @click="handleDownload(row)"
                icon="Download"
              >
                下载
              </el-button>
              <el-button
                v-hasPermi="['da:dataSource:edit']"
                link
                type="primary"
                @click="handleRename(row)"
                icon="Edit"
              >
                重命名
              </el-button>
              <el-button
                v-hasPermi="['da:dataSource:edit']"
                link
                type="danger"
                @click="handleDelete(row)"
                icon="Delete"
              >
                删除
              </el-button>
            </template>
          </qt-table>
        </div>
      </el-main>
    </el-container>

    <!-- 文件上传对话框 -->
    <el-dialog
      :title="upload.title"
      v-model="upload.open"
      width="900px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
      @closed="handleUploadDialogClosed"
    >
      <el-upload
        ref="uploadRef"
        v-model:file-list="uploadFileList"
        :multiple="uploadMode === 'batch'"
        :limit="uploadMode === 'single' ? 1 : 20"
        :on-exceed="handleUploadExceed"
        :headers="upload.headers"
        :action="upload.url"
        :data="{
          datasourceId: selectedDatasourceId,
          path: currentPath,
          updateSupport: upload.updateSupport,
        }"
        :disabled="upload.isUploading"
        :on-progress="handleFileUploadProgress"
        :on-success="handleFileSuccess"
        :on-error="handleFileError"
        :on-change="handleUploadFileChange"
        :auto-upload="false"
        drag
      >
        <el-icon class="el-icon--upload">
          <upload-filled />
        </el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
          <div class="el-upload__tip text-center">
            <div class="el-upload__tip">
              <el-checkbox v-model="upload.updateSupport" />
              是否更新已经存在的文件数据
            </div>
            <div v-if="uploadMode === 'batch'">
              单次最多20个文件，文件总大小不超过500MB
            </div>
          </div>
        </template>
      </el-upload>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="upload.open = false">取 消</el-button>
          <el-button
            type="primary"
            @click="submitFileForm"
            :loading="upload.isUploading"
            >确 定</el-button
          >
        </div>
      </template>
    </el-dialog>

    <BatchUploadResultDialog
      v-model="batchResultOpen"
      :results="batchResults"
      :loading="batchRetrying"
      :retrying-file-index="retryingFileIndex"
      @retry-one="handleRetryBatchItem"
      @completed="closeBatchResult"
    />

    <!-- 重命名对话框 -->
    <el-dialog
      title="重命名"
      v-model="renameDialogVisible"
      width="500px"
      :append-to="$refs['app-container']"
      draggable
      destroy-on-close
      @closed="closeRenameDialog"
      v-loading="loading.action"
    >
      <el-form
        ref="renameFormRef"
        :model="renameForm"
        :rules="renameFormRules"
        label-width="80px"
        @submit.prevent
      >
        <el-form-item label="文件名" prop="name">
          <el-input
            v-model="renameForm.name"
            placeholder="请输入文件名称"
            clearable
            maxlength="50个字符"
            @blur="trimRenameName"
            @keyup.enter="handleRenameSubmit"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="closeRenameDialog">取消</el-button>
          <el-button
            type="primary"
            :loading="loading.action"
            @click="handleRenameSubmit"
          >
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="FileResource">
import { computed, nextTick, reactive, ref, getCurrentInstance } from "vue";
import { ElMessage } from "element-plus";
import {
  UploadFilled,
  View,
  Download,
  Edit,
  Delete,
  FolderOpened,
} from "@element-plus/icons-vue";
import { saveAs } from "file-saver";
import ConnectionStatusBar from "./components/ConnectionStatusBar.vue";
import FileResourceTree from "./components/FileResourceTree.vue";
import BatchUploadResultDialog from "./components/BatchUploadResultDialog.vue";
import { openFilePreview } from "@/utils/filePreview.js";
import { formatFileSize } from "@/utils";
import { batchDelete } from "@/utils/batchDelete";
import { getFileResourceStatistics } from "@/api/da/fileResource/fileResource";
import {
  listFileResource,
  downloadFileResource,
  batchDownloadFileResource,
  renameFileResource,
  deleteFileResource,
  batchDeleteFileResource,
  batchUploadFileResource,
} from "@/api/da/fileResource/fileResource";
import { getToken } from "@/utils/auth";

const { proxy } = getCurrentInstance();

const { da_file_resource_type } = proxy.useDict("da_file_resource_type");

const showSearch = ref(true);
const fileResourceTreeRef = ref(null);
const tableRef = ref(null);
const uploadRef = ref(null);
const leftWidth = ref(280);
const selectedDatasourceId = ref("");
const selectedRows = ref([]);
const currentPath = ref("/");
const uploadFileList = ref([]);
const uploadMode = ref("single");
const connectionState = ref("正常");
const batchResultOpen = ref(false);
const batchResults = ref([]);
const batchUploadRawFiles = ref([]);
const retryingFileIndex = ref(null);
const batchRetrying = computed(() => retryingFileIndex.value !== null);

const MAX_BATCH_UPLOAD_FILE_COUNT = 20;
const MAX_BATCH_UPLOAD_TOTAL_SIZE = 500 * 1024 * 1024;

const upload = reactive({
  open: false,
  title: "上传文件",
  isUploading: false,
  updateSupport: false,
  headers: { Authorization: "Bearer " + getToken() },
  url: import.meta.env.VITE_APP_BASE_API + "/da/fileResource/upload",
});

const renameDialogVisible = ref(false);
const renameFormRef = ref(null);
const renameForm = reactive({
  name: "",
});
const renameFormRules = reactive({
  name: [
    { required: true, message: "文件名称不能为空", trigger: "blur" },
    { max: 50, message: "文件名称不能超过50个字符", trigger: "blur" },
    {
      validator: (rule, value, callback) => {
        const error = validateResourceName(value);
        if (error) {
          callback(new Error(error));
        } else {
          callback();
        }
      },
      trigger: "blur",
    },
  ],
});
let renameCurrentNode = null;

const loading = reactive({
  stats: false,
  action: false,
  batchDownload: false,
  batchDelete: false,
  mainContent: false, // 用于控制整个主内容区域的加载
});

const statistics = reactive({
  fileCount: 0,
  todayUploadCount: 0,
  folderCount: 0,
  remainingStorage: 0,
  remainingStorageSupported: false,
});

const queryParams = reactive({
  fileName: "",
  fileType: "",
});

const columns = ref([
  { key: -1, label: `编号`, visible: true },
  { key: 0, label: `文件名`, visible: true },
  { key: 1, label: `文件类型`, visible: true },
  { key: 2, label: `所在路径`, visible: true },
  { key: 3, label: `文件大小`, visible: true },
  { key: 4, label: `更新时间`, visible: true },
  { key: 5, label: `操作`, visible: true },
]);

const tableStore = reactive({
  config: {
    initResquest: false,
    table: {
      stripe: true,
      rowKey: "path",
      height: "100%",
      onSelectionChange: handleSelectionChange,
      onRowDblclick: handleRowDblclick,
    },
  },
  columns: [
    { type: "selection", width: 45 },
    {
      label: "编号",
      type: "index",
      width: 60,
      align: "center",
      get hide() {
        return !columns.value[0].visible;
      },
    },
    {
      label: "文件名",
      prop: "name",
      align: "left",
      width: 260,
      showOverflowTooltip: { effect: "light" },
      get hide() {
        return !columns.value[1].visible;
      },
      info: {
        title: "name",
        click: (row) => {
          if (row.directory) {
            handlePathChange(row.path);
          } else {
            handlePreview(row);
          }
        },
      },
    },
    {
      label: "文件类型",
      prop: "fileType",
      align: "left",
      width: 120,
      slot: "fileType",
      get hide() {
        return !columns.value[2].visible;
      },
    },
    {
      label: "所在路径",
      prop: "path",
      align: "left",
      minWidth: 260,
      showOverflowTooltip: { effect: "light" },
      get hide() {
        return !columns.value[3].visible;
      },
    },

    {
      label: "文件大小",
      prop: "size",
      width: 100,
      slot: "fileSize",
      get hide() {
        return !columns.value[4].visible;
      },
    },
    {
      label: "更新时间",
      prop: "lastModified",
      width: 170,
      sortable: true,
      sortableKey: "create_time",
      date: true,
      get hide() {
        return !columns.value[5].visible;
      },
    },
    {
      label: "操作",
      width: 300,
      fixed: "right",
      slot: "action",
      get hide() {
        return !columns.value[6].visible;
      },
    },
  ],
  func: fetchFileList,
  params: queryParams,
});

/**
 * 标准化路径，确保以 / 开头，且没有多余的斜杠
 * @param {string} path 待处理路径
 * @returns {string} 标准化后的路径
 */
function normalizePath(path) {
  let target = String(path || "/")
    .replace(/\\/g, "/")
    .replace(/\/+/g, "/");
  if (!target.startsWith("/")) target = `/${target}`;
  if (target.length > 1 && target.endsWith("/")) {
    target = target.slice(0, -1);
  }
  return target || "/";
}

/**
 * 格式化文件大小
 * @param {number|string} size 文件大小字节数
 * @returns {string} 格式化后的大小（如 KB, MB）
 */
function formatSize(size) {
  if (size === 0 || size === "0") return "0 B";
  return formatFileSize(size);
}

/**
 * 安全获取响应数据中的列表
 * @param {any} data 响应数据
 * @returns {Array} 数据列表
 */
function getResponseRows(data) {
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.rows)) return data.rows;
  return [];
}

/**
 * 安全获取响应数据中的总数
 * @param {any} data 响应数据
 * @returns {number} 数据总数
 */
function getResponseTotal(data) {
  if (typeof data?.total === "number") return data.total;
  return getResponseRows(data).length;
}

/**
 * 标准化文件列表数据，添加预览状态
 * @param {any} data 原始响应数据
 * @returns {Array} 标准化后的文件列表
 */
function normalizeFileRows(data) {
  return getResponseRows(data).map((item) => ({
    ...item,
  }));
}

/**
 * 校验资源名称（文件夹或文件）是否合法
 * @param {string} value 资源名称
 * @returns {string} 校验失败的错误提示，为空表示校验通过
 */
function validateResourceName(value) {
  const name = String(value || "").trim();
  if (!name) return "文件名称不能为空";
  if (name === "." || name === "..") return "名称不能为 . 或 ..";
  if (/[\\/]/.test(name) || name.includes("..")) {
    return "名称不能包含路径分隔符或上级目录";
  }
  return "";
}

/**
 * 确保已选择数据连接
 * @param {boolean} showWarning 是否显示警告提示
 * @returns {boolean} 是否已选择
 */
function ensureDatasource(showWarning = true) {
  if (selectedDatasourceId.value) return true;
  if (showWarning) {
    ElMessage.warning("请选择数据连接");
  }
  return false;
}

/**
 * 判断错误是否为用户取消操作
 * @param {any} error 错误对象
 * @returns {boolean} 是否为取消操作
 */
function isCancelAction(error) {
  return error === "cancel" || error === "close";
}

/**
 * 处理数据连接变更事件
 * @param {string} value 连接ID
 */
async function handleDatasourceChange(value) {
  selectedDatasourceId.value = value || "";
  currentPath.value = "/";
  selectedRows.value = [];
  connectionState.value = "正常";

  // 清空统计数据
  Object.assign(statistics, {
    fileCount: 0,
    todayUploadCount: 0,
    folderCount: 0,
    remainingStorage: 0,
    remainingStorageSupported: false,
  });

  if (!value) {
    reloadFileTable(true);
    return;
  }

  const isConnected = await fetchStatistics();
  if (isConnected) {
    reloadFileTable(true);
  } else {
    // 数据连接失败时，清空列表
    reloadFileTable(true);
  }
}

/**
 * 获取文件统计信息
 * @returns {Promise<boolean>} 是否连接成功
 */
async function fetchStatistics() {
  if (!ensureDatasource(false)) return false;
  loading.stats = true;
  try {
    const response = await getFileResourceStatistics({
      datasourceId: selectedDatasourceId.value,
    });
    if (response.data) {
      Object.assign(statistics, response.data);
      // The backend does not return `remainingStorageSupported`, so we retain its default value or set it as needed.
      statistics.remainingStorage = response.data.usedStorage || 0; // Map usedStorage to remainingStorage
    }
    connectionState.value = "正常";
    return true;
  } catch (error) {
    connectionState.value = "异常";
    return false;
  } finally {
    loading.stats = false;
  }
}

/**
 * 获取文件列表数据
 * @param {Object} params 查询参数
 * @returns {Object} 包含列表和总数的对象
 */
async function fetchFileList({ pageNum, pageSize, ...rest } = {}) {
  if (!selectedDatasourceId.value || connectionState.value === "异常") {
    return { data: { rows: [], total: 0 } };
  }

  const response = await listFileResource({
    pageNum,
    pageSize,
    ...rest,
    datasourceId: selectedDatasourceId.value,
    path: currentPath.value,
    fileName: queryParams.fileName,
    fileType: queryParams.fileType,
  });

  return {
    data: {
      rows: normalizeFileRows(response.data),
      total: getResponseTotal(response.data),
    },
  };
}

/**
 * 重新加载文件列表表格
 * @param {boolean} resetPage 是否重置到第一页
 */
function reloadFileTable(resetPage = false) {
  selectedRows.value = [];
  if (resetPage) {
    tableRef.value?.resetQuery();
    return;
  }
  tableRef.value?.getList();
}

/**
 * 刷新当前视图（统计信息、树结构、文件列表）
 */
async function refreshCurrentView(refreshTree = true) {
  if (!ensureDatasource(false)) return;
  loading.mainContent = true; // 开始加载
  try {
    const isConnected = await fetchStatistics();
    if (isConnected) {
      const tasks = [reloadFileTable(false)];
      if (refreshTree) {
        tasks.push(fileResourceTreeRef.value?.refresh(currentPath.value));
      }
      await Promise.all(tasks);
    } else {
      reloadFileTable(false);
    }
  } finally {
    loading.mainContent = false; // 结束加载
  }
}

/**
 * 在数据变更后刷新视图
 */
async function refreshAfterMutation(options = {}) {
  selectedRows.value = [];
  await refreshCurrentView(options.refreshTree !== false);
}

/**
 * 处理查询操作
 */
function handleQuery() {
  if (!ensureDatasource()) return;
  reloadFileTable(true);
}

/**
 * 重置查询表单
 */
function resetQuery() {
  proxy.resetForm("queryRef");
  handleQuery();
}

/**
 * 处理目录路径变化
 * @param {string} path 目标路径
 */
function handlePathChange(path) {
  if (!ensureDatasource(false)) return;
  currentPath.value = normalizePath(path);
  reloadFileTable(true);
}

/**
 * 处理表格行双击
 * @param {Object} row 行数据
 */
function handleRowDblclick(row) {
  if (row.directory) {
    handlePathChange(row.path);
  } else {
    handlePreview(row);
  }
}

/**
 * 处理表格选择变更
 * @param {Array} selection 选中的行
 */
function handleSelectionChange(selection) {
  selectedRows.value = selection;
}

/**
 * 处理文件预览
 * @param {Object} row 行数据
 */
async function handlePreview(row) {
  // 如果未选择数据源或没有文件路径，直接返回
  if (!ensureDatasource() || !row?.path) return;

  if (row.directory) {
    handlePathChange(row.path);
    return;
  }

  loading.action = true;
  try {
    // 下载文件流后在浏览器内预览
    const data = await downloadFileResource({
      id: row.id,
      datasourceId: selectedDatasourceId.value,
      path: row.path,
    });
    if (!(data instanceof Blob) || data.type?.includes("application/json")) {
      const response = data instanceof Blob ? JSON.parse((await data.text()) || "{}") : data;
      ElMessage.error(response?.msg || "文件预览失败");
      return;
    }
    openFilePreview({ blob: data, fileName: row.name });
  } finally {
    loading.action = false;
  }
}

/**
 * 保存下载的文件流
 * @param {Blob|any} data 响应数据
 * @param {string} filename 文件名
 */
async function saveBlobResponse(data, filename) {
  if (data?.type?.includes("application/json")) {
    const text = await data.text();
    const response = JSON.parse(text || "{}");
    return;
  }
  saveAs(data instanceof Blob ? data : new Blob([data]), filename);
}

/**
 * 处理文件下载
 * @param {Object} row 行数据
 */
async function handleDownload(row) {
  // 如果未选择数据源、没有路径，则不允许下载
  if (!ensureDatasource() || !row?.path) return;

  loading.action = true;
  try {
    if (row.directory) {
      const zipFileName = `${row.name || "directory"}-${Date.now()}.zip`;
      const data = await batchDownloadFileResource({
        datasourceId: selectedDatasourceId.value,
        zipFileName,
        items: [
          {
            path: row.path,
            directory: row.directory,
          },
        ],
      });
      await saveBlobResponse(data, zipFileName);
    } else {
      // 请求后端下载接口获取文件流
      const data = await downloadFileResource({
        id: row.id,
        datasourceId: selectedDatasourceId.value,
        path: row.path,
      });
      // 保存返回的 Blob 数据为文件
      await saveBlobResponse(data, row.name || "download");
    }
  } finally {
    loading.action = false;
  }
}

/**
 * 处理批量下载
 */
async function handleBatchDownload() {
  if (!ensureDatasource() || selectedRows.value.length === 0) return;
  loading.batchDownload = true;
  try {
    const zipFileName = `file-resource-${Date.now()}.zip`;
    const data = await batchDownloadFileResource({
      datasourceId: selectedDatasourceId.value,
      zipFileName,
      items: selectedRows.value.map((item) => ({
        path: item.path,
        directory: item.directory,
      })),
    });
    await saveBlobResponse(data, zipFileName);
  } finally {
    loading.batchDownload = false;
  }
}

/**
 * 处理重命名按钮点击
 * @param {Object} row 行数据
 */
async function handleRename(row) {
  if (!ensureDatasource() || !row?.path) return;
  renameForm.name = row.name;
  renameCurrentNode = row;
  renameDialogVisible.value = true;
}

function closeRenameDialog() {
  renameDialogVisible.value = false;
  renameForm.name = "";
  renameFormRef.value?.resetFields();
  renameCurrentNode = null;
}

function trimRenameName() {
  if (typeof renameForm.name === "string") {
    renameForm.name = renameForm.name.trim();
  }
}

async function handleRenameSubmit() {
  trimRenameName();
  const name = renameForm.name;

  const valid = await renameFormRef.value.validate();

  if (!valid) {
    return;
  }

  if (name === renameCurrentNode.name) {
    ElMessage.info("新名称与原名称相同");
    closeRenameDialog();
    return;
  }

  loading.action = true;
  try {
    await renameFileResource({
      datasourceId: selectedDatasourceId.value,
      oldPath: renameCurrentNode.path,
      newName: name,
    });
    closeRenameDialog(); // 提前关闭弹窗
    await refreshAfterMutation();
  } catch (error) {
    if (!isCancelAction(error)) throw error;
  } finally {
    loading.action = false;
  }
}

/** 行数据转成 batchDelete 需要的 id（文件资源以 path 作为唯一标识） */
const toDeleteRow = (row) => ({ ...row, id: row.path });

/** 把 path 还原成后端批量删除需要的 { path, directory } */
const toDeleteItem = (path) => {
  const row = selectedRows.value.find((item) => item.path === path);
  return { path, directory: row ? !!row.directory : false };
};

/** loading 是 reactive 对象，包一层 computed 适配 batchDelete 的 loading.value 用法 */
const actionDeleteLoading = computed({
  get: () => loading.action,
  set: (value) => (loading.action = value),
});
const batchDeleteLoading = computed({
  get: () => loading.batchDelete,
  set: (value) => (loading.batchDelete = value),
});

/**
 * 处理单项删除按钮点击
 * @param {Object} row 行数据
 */
function handleDelete(row) {
  if (!ensureDatasource() || !row?.path) return Promise.resolve();
  return batchDelete({
    rows: [toDeleteRow(row)],
    remove: () =>
      deleteFileResource({
        id: row.id,
        datasourceId: selectedDatasourceId.value,
        path: row.path,
        directory: row.directory,
      }),
    loading: actionDeleteLoading,
    onSuccess: () => refreshAfterMutation(),
    texts: {
      title: "删除",
      confirm: () =>
        row.directory
          ? `是否确认删除文件夹“${row.name}”？删除文件夹会同时删除其下所有文件和子文件夹。`
          : `是否确认删除“${row.name}”？`,
      success: () => "删除成功",
    },
  });
}

/** 批量删除：确认文案与结果提示统一走 @/utils/batchDelete */
function handleBatchDelete() {
  if (!ensureDatasource() || selectedRows.value.length === 0) {
    return Promise.resolve();
  }
  return batchDelete({
    rows: selectedRows.value.map(toDeleteRow),
    remove: (paths) =>
      batchDeleteFileResource({
        datasourceId: selectedDatasourceId.value,
        items: paths.map(toDeleteItem),
      }),
    loading: batchDeleteLoading,
    onSuccess: () => refreshAfterMutation(),
  });
}

/**
 * 打开上传文件对话框
 */
function openUploadDialog(mode = "single") {
  if (!ensureDatasource()) return;
  uploadMode.value = mode;
  upload.title = mode === "batch" ? "批量上传" : "上传文件";
  upload.open = true;
  upload.isUploading = false;
  upload.updateSupport = false;
  uploadFileList.value = [];
  nextTick(() => {
    uploadRef.value?.clearFiles();
  });
}

/**
 * 上传弹窗关闭时重置loading状态
 */
function handleUploadDialogClosed() {
  upload.isUploading = false;
}

/**
 * 下载模板操作
 */
function importTemplate() {
  ElMessage.info("暂无可用模板");
}

function isTextUploadFile(file) {
  if (isDirectoryUploadFile(file)) return false;
  const fileType = String(file?.type || "");
  return (
    fileType.startsWith("text/") ||
    fileType === "application/msword" ||
    fileType ===
      "application/vnd.openxmlformats-officedocument.wordprocessingml.document" ||
    fileType === "application/pdf"
  );
}

function isDirectoryUploadFile(file) {
  return (
    file?.isDirectory === true ||
    file?.raw?.isDirectory === true ||
    String(
      file?.webkitRelativePath || file?.raw?.webkitRelativePath || ""
    ).includes("/")
  );
}

function handleUploadExceed(files) {
  if (uploadMode.value === "single" && files.length > 0) {
    uploadFileList.value = [files[0]];
    return;
  }
  ElMessage.warning(`单次最多上传${MAX_BATCH_UPLOAD_FILE_COUNT}个文件`);
}

function handleUploadFileChange(file, fileList) {
  uploadFileList.value = fileList;
}

/**
 * 重置el-upload内部失败文件的状态，使其可以被重新提交
 */
function resetFailedFileStatus() {
  if (!uploadRef.value) return false;
  const uploadFiles = uploadRef.value.uploadFiles;
  if (!Array.isArray(uploadFiles)) return false;
  let hasFailed = false;
  uploadFiles.forEach((file) => {
    if (file.status === "fail") {
      file.status = "ready";
      hasFailed = true;
    }
  });
  return hasFailed;
}

/**
 * 提交文件上传表单
 */
async function submitFileForm() {
  if (uploadFileList.value.length === 0) {
    ElMessage.warning("请选择要上传的文件");
    return;
  }

  const hasFailedFiles = resetFailedFileStatus();

  if (uploadMode.value === "batch") {
    await submitBatchUpload();
    return;
  }

  if (hasFailedFiles && uploadRef.value) {
    const submittable = uploadRef.value.uploadFiles?.some(
      (f) => f.status === "ready"
    );
    if (!submittable) {
      ElMessage.warning("没有可提交的文件，请重新选择");
      return;
    }
  }

  upload.isUploading = true;
  uploadRef.value?.submit();
}

async function submitBatchUpload() {
  const rawFiles = uploadFileList.value.map((item) => item.raw).filter(Boolean);
  if (rawFiles.length !== uploadFileList.value.length) {
    ElMessage.warning("存在无法读取的文件，请重新选择");
    return;
  }
  if (rawFiles.length > MAX_BATCH_UPLOAD_FILE_COUNT) {
    ElMessage.warning(`单次最多上传${MAX_BATCH_UPLOAD_FILE_COUNT}个文件`);
    return;
  }
  const totalSize = rawFiles.reduce((total, file) => total + file.size, 0);
  if (totalSize > MAX_BATCH_UPLOAD_TOTAL_SIZE) {
    ElMessage.warning("单次上传文件总大小不能超过500MB");
    return;
  }

  upload.isUploading = true;
  try {
    const response = await batchUploadFileResource(
      buildBatchUploadFormData(rawFiles, upload.updateSupport)
    );
    batchUploadRawFiles.value = rawFiles;
    batchResults.value = response.data || [];
    batchResultOpen.value = true;
    upload.open = false;
    uploadFileList.value = [];
    uploadRef.value?.clearFiles();
    if (batchResults.value.some((item) => item.status === "SUCCESS")) {
      await refreshAfterMutation();
    }
  } catch {
    // 请求层已统一提示错误，保留当前文件列表方便用户再次提交。
  } finally {
    upload.isUploading = false;
  }
}

function buildBatchUploadFormData(files, updateSupport) {
  const formData = new FormData();
  formData.append("datasourceId", selectedDatasourceId.value);
  formData.append("path", currentPath.value || "/");
  formData.append("updateSupport", String(Boolean(updateSupport)));
  files.forEach((file) => formData.append("files", file, file.name));
  return formData;
}

async function handleRetryBatchItem(item) {
  const file = batchUploadRawFiles.value[item.index];
  if (!file) {
    ElMessage.warning("原文件已失效，请重新选择文件上传");
    return;
  }
  if (item.overwriteRequired) {
    try {
      await proxy.$modal.confirm(
        `当前目录已存在“${item.fileName}”，是否覆盖上传？`
      );
    } catch {
      return;
    }
  }
  await retryBatchItem(item, file);
}

async function retryBatchItem(item, file) {
  retryingFileIndex.value = item.index;
  try {
    const response = await batchUploadFileResource(
      buildBatchUploadFormData([file], true)
    );
    mergeBatchRetryResult(item, response.data || {});
    if (response.data?.[0]?.status === "SUCCESS") {
      await refreshAfterMutation();
    }
  } catch {
    // 请求层已统一提示错误，结果弹窗继续保留原失败项。
  } finally {
    retryingFileIndex.value = null;
  }
}

function mergeBatchRetryResult(originalItem, retryResult) {
  const replacement = retryResult?.[0];
  if (!replacement) return;
  batchResults.value = batchResults.value.map((item) =>
    item.index === originalItem.index
      ? { ...replacement, index: originalItem.index }
      : item
  );
}

function closeBatchResult() {
  batchResultOpen.value = false;
  batchResults.value = [];
  batchUploadRawFiles.value = [];
  retryingFileIndex.value = null;
}

/**
 * 文件上传进度处理
 * @param {Event} event 进度事件
 * @param {Object} file 文件对象
 * @param {Array} fileList 文件列表
 */
const handleFileUploadProgress = (event, file, fileList) => {
  upload.isUploading = true;
};

/**
 * 文件上传成功处理
 * @param {Object} response 响应数据
 * @param {Object} file 文件对象
 * @param {Array} fileList 文件列表
 */
const handleFileSuccess = (response, file, fileList) => {
  if (response.code === 200) {
    proxy.$modal.msgSuccess("文件上传成功");
  } else {
    proxy.$modal.msgError(response.msg || "文件上传失败");
    file.status = "fail"; // Mark file as failed for checkUploadCompletion
  }
  checkUploadCompletion(fileList);
};

/**
 * 文件上传失败处理
 * @param {Error} err 错误对象
 * @param {Object} file 文件对象
 * @param {Array} fileList 文件列表
 */
const handleFileError = (err, file, fileList) => {
  proxy.$modal.msgError("文件上传失败");
  file.status = "fail"; // Mark file as failed for checkUploadCompletion
  checkUploadCompletion(fileList);
};

/**
 * 检查所有文件是否上传完成
 * @param {Array} fileList 文件列表
 */
function checkUploadCompletion(fileList) {
  const isAllProcessed = fileList.every(
    (f) => f.status === "success" || f.status === "fail"
  );
  const hasFailures = fileList.some((f) => f.status === "fail");

  if (isAllProcessed) {
    upload.isUploading = false;
    refreshAfterMutation();
    uploadFileList.value = fileList.filter((f) => f.status === "fail");
    if (uploadFileList.value.length === 0) {
      upload.open = false;
    }
    if (uploadFileList.value.length === 0 || !upload.open) {
      uploadRef.value?.clearFiles();
    }
  }
}
</script>

<style scoped lang="scss">
.file-resource-empty-page {
  min-height: auto;
}

.file-resource-empty-container {
  overflow: hidden;

  .pagecont-bottom {
    min-height: 530px;
  }

  :deep(.left-pane),
  :deep(.resize-bar) {
    height: 530px;
  }

  :deep(.qt-table .el-table__body-wrapper),
  :deep(.qt-table .el-scrollbar__wrap) {
    overflow: hidden !important;
  }

  :deep(.qt-table .el-scrollbar__bar) {
    display: none;
  }
}

.content-panel {
  flex: 1;
  min-height: 0;
  display: flex;
}

.file-name-cell {
  display: flex;
  align-items: center;
  min-width: 0;

  .file-icon {
    width: 25px;
    height: 31px;
    margin-right: var(--qt-space-3);
    flex-shrink: 0;
  }

  span {
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .directory-name {
    color: var(--el-color-primary);
    cursor: pointer;
  }
}
</style>
