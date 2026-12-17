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
  <div class="connection-status-bar">
    <div class="connection-status-bar__layout">
      <div class="connection-status-bar__left">
        <div class="connection-row connection-row--name">
          <span class="connection-label">当前数据连接：</span>
          <span class="connection-name" :title="currentDatasourceName">{{
            currentDatasourceName
          }}</span>
        </div>
      </div>

      <div class="connection-status-bar__address connection-row">
        <span class="connection-label connection-label--address">
          连接地址：
        </span>
        <span class="connection-address" :title="connectionAddress">{{
          connectionAddress
        }}</span>
      </div>

      <div class="connection-status-bar__state">
        <span class="connection-label">连接状态：</span>
        <qt-dict-tag
          class="connection-status-tag"
          :options="connectionStatusOptions"
          :value="connectionStatus"
        />
      </div>

      <div class="connection-divider connection-divider--after-state"></div>

      <div class="connection-status-bar__stats" v-loading="props.loading">
        <template
          v-for="(item, index) in displayCards"
          :key="item.key || index"
        >
          <StatsCard
            :card="item"
            :class="{ 'stats-card-item--first': index === 0 }"
          />
          <div
            v-if="index < displayCards.length - 1"
            class="connection-divider connection-divider--stat"
            :class="`connection-divider--stat-${index + 1}`"
          ></div>
        </template>
      </div>

      <div class="connection-divider connection-divider--before-action"></div>

      <div class="connection-status-bar__right">
        <el-button
          type="primary"
          icon="Switch"
          size="small"
          @click="openSwitchDialog"
          :loading="localLoading.action"
        >
          {{ selectedDatasourceId ? "切换连接" : "选择连接" }}
        </el-button>
      </div>
    </div>

    <el-dialog
      v-model="switchDialogVisible"
      title="切换连接"
      :append-to="$refs['app-container']"
    >
      <el-form label-width="100px" @submit.prevent>
        <el-form-item label="数据库连接">
          <DatasourceList
            v-model="tempDatasourceId"
            class="datasource-input"
            style="width: 100%"
            :data="datasourceList"
            :datasource-type="supportedDatasourceTypes"
            placeholder="请选择数据库连接"
            :disabled="localLoading.datasource"
            @change="handleTempDatasourceChange"
            :params="{ allowOperate: 0 }"
            :flag="'fileResourceDatasource'"
          />
        </el-form-item>
        <el-form-item label="数据库类型">
          <el-input :model-value="tempDatasourceType" placeholder="" disabled />
        </el-form-item>
        <el-form-item label="数据库地址">
          <el-input
            :model-value="tempDatasourceAddress"
            placeholder=""
            disabled
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeSwitchDialog">取消</el-button>
        <el-button
          type="primary"
          :loading="localLoading.action"
          @click="confirmSwitchDialog"
        >
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="ConnectionStatusBar">
import { ref, computed, reactive, onMounted, watch } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import DatasourceList from "@/components/QtDatasource/List.vue";
import DictTag from "@/components/QtDictTag/index.vue";
import { listDaDatasource } from "@/api/da/dataSource/dataSource";
import fileCountIcon from "@/assets/modules/da/icons/asset/fileResource/icon-total-files.svg";
import todayUploadIcon from "@/assets/modules/da/icons/asset/fileResource/icon-uploaded.svg";
import folderCountIcon from "@/assets/modules/da/icons/asset/fileResource/icon-folder-count.svg";
import storageIcon from "@/assets/modules/da/icons/asset/fileResource/icon-storage-space.svg";
import StatsCard from "./StatsCard.vue";

const props = defineProps({
  cards: {
    type: Array,
    default: () => [],
  },
  stats: {
    type: Object,
    default: () => ({}),
  },
  connectionState: {
    type: String,
    default: "正常",
  },
  loading: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["change"]);
const route = useRoute();

const connectionStatusOptions = [
  { value: "正常", label: "正常", elTagType: "success" },
  { value: "异常", label: "异常", elTagType: "danger" },
];

const statIconMap = {
  fileCount: fileCountIcon,
  todayUploadCount: todayUploadIcon,
  folderCount: folderCountIcon,
  remainingStorage: storageIcon,
};

const supportedDatasourceTypes = ["FTP", "HDFS"];
const localLoading = reactive({
  datasource: false,
  action: false,
});

const datasourceList = ref([]);
const selectedDatasourceId = ref("");
const currentDatasource = ref(null);

const switchDialogVisible = ref(false);
const tempDatasourceId = ref("");
const tempDatasource = ref(null);

const displayCards = computed(() => {
  const cardsSource =
    props.cards.length > 0 ? props.cards : internalStatsCards.value;
  return cardsSource.map((item) => ({
    ...item,
    iconSrc: item.iconSrc || statIconMap[item.key] || fileCountIcon,
  }));
});

const internalStatsCards = computed(() => {
  if (!selectedDatasourceId.value) {
    return [
      { key: "fileCount", name: "文件总数", value: "-" },
      { key: "todayUploadCount", name: "今日上传", value: "-" },
      { key: "folderCount", name: "目录总数", value: "-" },
      { key: "remainingStorage", name: "存储空间", value: "-" },
    ];
  }

  const stats = props.stats;

  const formatStorage = (bytes) => {
    if (bytes === null || bytes === undefined || isNaN(bytes) || bytes < 0)
      return "0 B";
    if (bytes === 0) return "0 B";
    const k = 1024;
    const sizes = ["B", "KB", "MB", "GB", "TB"];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + " " + sizes[i];
  };

  const cards = [];
  cards.push({
    key: "fileCount",
    name: "文件总数",
    value: stats.fileCount ?? 0,
  });
  if (stats.todayUploadCount !== undefined) {
    cards.push({
      key: "todayUploadCount",
      name: "今日上传",
      value: stats.todayUploadCount,
    });
  }
  cards.push({
    key: "folderCount",
    name: "目录总数",
    value: stats.folderCount ?? 0,
  });
  const storageValue = stats.usedStorage ?? stats.remainingStorage;
  if (storageValue !== undefined) {
    const formattedStorage = formatStorage(storageValue);
    const [value, unit] = formattedStorage.split(" ");
    cards.push({
      key: "remainingStorage",
      name: "存储空间",
      value: value,
      unit: unit,
    });
  }
  return cards;
});

const tempDatasourceType = computed(() => {
  if (!tempDatasource.value) return "";
  return tempDatasource.value.datasourceType || tempDatasource.value.type || "";
});

const tempDatasourceAddress = computed(() => {
  if (!tempDatasource.value) return "";
  const ds = tempDatasource.value;
  const ip = ds.ip || ds.host || "";
  const port = ds.port ? `:${ds.port}` : "";
  return ip ? `${ip}${port}` : "";
});

const currentDatasourceName = computed(() => {
  if (!selectedDatasourceId.value) return "-";
  return (
    currentDatasource.value?.datasourceName ||
    currentDatasource.value?.name ||
    "-"
  );
});

const connectionStatus = computed(() => {
  if (!selectedDatasourceId.value) return "-";
  return props.connectionState;
});

const connectionAddress = computed(() => {
  if (!selectedDatasourceId.value) return "-";
  const ds = currentDatasource.value;
  if (!ds) return "-";
  const ip = ds.ip || ds.host || "-";
  const port = ds.port ? `:${ds.port}` : "";
  return `${ip}${port}`;
});

async function handleDatasourceChange(value, datasource) {
  selectedDatasourceId.value = value || "";
  currentDatasource.value =
    datasource ||
    datasourceList.value.find((item) => String(item.id) === String(value)) ||
    null;

  if (!value) {
    currentDatasource.value = null;
    emit("change", "");
    return;
  }
  emit("change", value);
}

async function fetchDatasources() {
  localLoading.datasource = true;
  try {
    const response = await listDaDatasource({
      validFlag: true,
      pageNum: 1,
      pageSize: 9999,
      orderByColumn: "create_time",
      isAsc: false,
      datasourceType: supportedDatasourceTypes.join(","),
    });
    datasourceList.value = response.data.rows || [];
    const queryDatasourceId = route.query.datasourceId;
    let datasourceToSelect = null;

    if (queryDatasourceId) {
      datasourceToSelect = datasourceList.value.find(
        (item) => String(item.id) === String(queryDatasourceId)
      );
    }

    if (datasourceToSelect) {
      handleDatasourceChange(datasourceToSelect.id, datasourceToSelect);
    } else {
      handleDatasourceChange("", null);
    }
  } finally {
    localLoading.datasource = false;
  }
}

function openSwitchDialog() {
  tempDatasourceId.value = selectedDatasourceId.value;
  tempDatasource.value = currentDatasource.value;
  switchDialogVisible.value = true;
}

function handleTempDatasourceChange(val, datasource) {
  tempDatasourceId.value = val;
  tempDatasource.value = datasource;
}

function closeSwitchDialog() {
  switchDialogVisible.value = false;
}

async function confirmSwitchDialog() {
  if (!tempDatasourceId.value) {
    ElMessage.warning("请选择数据连接");
    return;
  }
  localLoading.action = true;
  try {
    await handleDatasourceChange(tempDatasourceId.value, tempDatasource.value);
    closeSwitchDialog();
  } finally {
    localLoading.action = false;
  }
}

onMounted(() => {
  fetchDatasources();
});

watch(
  () => route.query.datasourceId,
  (newDatasourceId, oldDatasourceId) => {
    if (newDatasourceId !== oldDatasourceId) {
      fetchDatasources();
    }
  }
);
</script>

<style scoped lang="scss">
.connection-status-bar {
  container: status-bar / inline-size;
  background: var(--qt-surface-background);
  box-sizing: border-box;
  width: 100%;
  min-width: 0;
  padding: 0 32px 0 var(--qt-space-5);
  margin-bottom: 15px;
  border-radius: var(--qt-radius-small);

  &__layout {
    box-sizing: border-box;
    min-width: 0;
    min-height: 108px;
    display: grid;
    grid-template-columns: 150px 178px 1px minmax(0, 1fr) 1px 232px;
    grid-template-rows: repeat(2, 30px);
    align-items: center;
    align-content: center;
    column-gap: var(--qt-space-4);
    row-gap: var(--qt-space-2);
  }

  &__left {
    grid-column: 1;
    grid-row: 1;
    min-width: 0;
  }

  &__address {
    grid-column: 1 / 3;
    grid-row: 2;
    min-width: 0;
  }

  &__state {
    grid-column: 2;
    grid-row: 1;
    min-width: 0;
    height: 30px;
    display: flex;
    align-items: center;
  }

  &__stats {
    grid-column: 4;
    grid-row: 1 / 3;
    min-width: 0;
    display: flex;
    align-items: center;
    justify-content: space-around;
    gap: clamp(var(--qt-space-3), 2vw, 40px);
  }

  &__right {
    grid-column: 6;
    grid-row: 1 / 3;
    justify-self: end;
    width: 100px;
    height: 32px;
    display: flex;
    justify-content: flex-end;
    align-items: center;
  }
}

:deep(.connection-status-bar__right .el-button) {
  width: 100px;
  height: var(--qt-control-height);
  padding: 0 11px;
  border-radius: var(--qt-radius-small);
  font-size: var(--qt-font-size-base);
  font-family: PingFang SC, PingFangSC-Regular, sans-serif;
  font-weight: var(--qt-font-weight-regular);
  line-height: 22px;
}

:deep(.connection-status-bar__right .el-icon) {
  font-size: 16px;
}

.connection-row {
  display: flex;
  align-items: center;
  height: 30px;
  line-height: 30px;
}

.connection-label {
  flex-shrink: 0;
  font-size: var(--qt-font-size-base);
  color: rgba(0, 0, 0, 0.5);
  font-weight: var(--qt-font-weight-regular);
  font-family: PingFang SC, PingFangSC-Regular, sans-serif;
  letter-spacing: 0;
  line-height: 30px;
}

.connection-status-bar__state .connection-label {
}

.connection-name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-regular);
  color: var(--qt-primary);
  font-family: PingFang SC, PingFangSC-Regular, sans-serif;
  letter-spacing: 0;
  line-height: 30px;
}

.connection-label--address {
  margin-left: 0;
}

.connection-address {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: var(--qt-font-size-base);
   color: var(--qt-text-primary) ;
  font-weight: var(--qt-font-weight-regular);
  font-family: PingFang SC, PingFangSC-Regular, sans-serif;
  letter-spacing: 0;
  line-height: 30px;
}

.connection-status-tag {
  flex-shrink: 0;
  width: 60px;
  height: 24px;
  margin-top: 3px;
}

:deep(.connection-status-tag .el-tag) {
  width: 60px;
  height: 24px;
  padding: 0;
  border: 0;
  border-radius: var(--qt-radius-medium);
  background-color: rgba(42, 165, 42, 0.1);
  color: rgba(42, 165, 42, 1);
  font-size: var(--qt-font-size-base);
  font-family: PingFang SC, PingFangSC-Regular, sans-serif;
  font-weight: var(--qt-font-weight-regular);
  line-height: 20px;
}

:deep(.connection-status-tag .el-tag__content) {
  line-height: 20px;
}

.connection-divider {
  width: 1px;
  height: 44px;
  background: #e5e6eb;
}

.connection-status-bar__stats .stats-card-item {
  flex: 1 1 0;
  min-width: 0;
  max-width: 180px;
  height: 55px;
}

.connection-divider--stat {
  flex: 0 0 1px;
}

.connection-divider--after-state {
  grid-column: 3;
  grid-row: 1 / 3;
}

.connection-divider--before-action {
  grid-column: 5;
  grid-row: 1 / 3;
}

:deep(.connection-status-bar__stats .stats-icon) {
  width: 50px;
  height: 50px;
}

:deep(.connection-status-bar__stats .stats-value) {
  font-size: 24px;
  line-height: 33px;
}

@container status-bar (max-width: 1279px) {
  .connection-status-bar__layout {
    grid-template-columns: 150px 178px 1px minmax(0, 1fr) 1px 100px;
    column-gap: var(--qt-space-4);
  }

  .connection-status-bar__stats {
    gap: var(--qt-space-3);
  }

  :deep(.connection-status-bar__stats .stats-card-item) {
    gap: 10px;
  }

  :deep(.connection-status-bar__stats .stats-icon) {
    width: 42px;
    height: 42px;
  }
}

@container status-bar (max-width: 959px) {
  .connection-status-bar {
    padding-left: var(--qt-space-4);
    padding-right: 32px;
  }

  .connection-status-bar__layout {
    min-height: 0;
    padding: var(--qt-space-4) 0;
    grid-template-columns: minmax(0, 1fr) auto 100px;
    grid-template-rows: auto auto auto;
    grid-template-areas:
      "left state action"
      "address address action"
      "stats stats stats";
    row-gap: var(--qt-space-4);
  }

  .connection-status-bar__left {
    grid-area: left;
  }

  .connection-status-bar__state {
    grid-area: state;
  }

  .connection-status-bar__address {
    grid-area: address;
  }

  .connection-status-bar__stats {
    grid-area: stats;
    justify-content: space-between;
  }

  .connection-status-bar__right {
    grid-area: action;
  }

  .connection-divider--after-state,
  .connection-divider--before-action {
    display: none;
  }
}

@container status-bar (max-width: 599px) {
  .connection-status-bar__layout {
    grid-template-columns: minmax(0, 1fr) auto;
    grid-template-rows: auto auto auto auto;
    grid-template-areas:
      "left state"
      "address address"
      "action action"
      "stats stats";
    column-gap: var(--qt-space-3);
    row-gap: 10px;
  }

  .connection-status-bar__stats {
    display: grid;
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: var(--qt-space-4) var(--qt-space-3);
  }

  .connection-status-bar__stats .stats-card-item {
    width: 100%;
    max-width: none;
  }

  .connection-divider--stat {
    display: none;
  }
}

@container status-bar (max-width: 359px) {
  .connection-status-bar {
    padding-left: var(--qt-space-3);
    padding-right: 32px;
  }

  .connection-status-bar__layout {
    column-gap: var(--qt-space-2);
  }

  .connection-status-bar__right {
    justify-content: flex-end;
  }

  .connection-status-bar__stats {
    gap: var(--qt-space-3) var(--qt-space-2);
  }

  :deep(.connection-status-bar__stats .stats-card-item) {
    gap: var(--qt-space-2);
  }

  :deep(.connection-status-bar__stats .stats-icon) {
    width: 36px;
    height: 36px;
  }
}
</style>
