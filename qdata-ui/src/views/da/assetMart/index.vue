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
    ref="appContainer"
    :class="{
      'is-physical-1080p': isPhysical1080pScreen,
      'is-small-screen': isSmallScreen,
    }"
  >
    <div class="data-hub-page">
      <div class="page-header">
        <div class="page-content">
          <DataAssetHeader
            @search="handleHeaderSearch"
            @update-content="handleUpdateContent"
            @type-change="handleTypeChange"
            :selected-types="sharedSearchTypes"
          />
          <div class="content-wrapper">
            <DataAssetSidebar
              @type-change="handleTypeChange"
              @permission-change="handlePermissionChange"
              @topic-change="handleTopicChange"
              @nav-click="handleNavClick"
              @search="handleSidebarSearch"
              :selected-types="sharedSearchTypes"
            />
            <div class="main-content">
              <div class="stats-bar">
                <div class="stats-container">
                  <template v-for="(stat, index) in statsList" :key="index">
                    <div class="stat-item">
                      <div class="stat-icon-wrapper">
                        <img
                          :src="statIconMap[stat.icon]"
                          :style="{
                            width: stat.iconWidth + 'px',
                            height: stat.iconHeight + 'px',
                          }"
                        />
                      </div>
                      <div class="stat-content">
                        <div class="stat-label" :title="stat.label">
                          {{ stat.label }}
                        </div>
                        <div class="stat-value">
                          {{ stat.key === "total" ? total : stat.value }}
                        </div>
                      </div>
                    </div>
                    <div
                      v-if="index < statsList.length - 1"
                      class="stat-divider"
                    ></div>
                  </template>
                </div>
                <div class="sort-container">
                  <span class="sort-label">排序方式</span>
                  <el-select
                    v-model="currentSort"
                    class="sort-select"
                    placeholder="请选择"
                    @change="handleSortChange"
                  >
                    <el-option
                      v-for="item in sortOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                    />
                  </el-select>
                </div>
              </div>
              <div v-loading="loading">
                <div v-if="total > 0">
                  <div
                    v-for="(item, index) in assetList"
                    :key="item.id || index"
                    class="asset-card"
                  >
                    <div class="asset-header">
                      <div class="type-icon-wrapper">
                        <img :src="typeIconTable" class="type-icon" alt="" />
                      </div>
                      <div
                        class="asset-name-wrapper"
                        @click="handleDetailClick(item)"
                      >
                        <span class="asset-name" :title="item.name">{{
                          item.name
                        }}</span>
                        <div class="tag-icon-wrapper">
                          <div class="tag-icon-container">
                            <div class="tag-icon-inner">
                              <img
                                v-if="item.martIcon == 1"
                                :src="getAssetsFile('hot.svg')"
                                class="tag-icon"
                              />
                              <img
                                v-else-if="item.martIcon == 2"
                                :src="getAssetsFile('new.svg')"
                                class="tag-icon"
                              />
                              <img
                                v-else-if="item.martIcon == 3"
                                :src="getAssetsFile('recommend.svg')"
                                class="tag-icon"
                              />
                            </div>
                          </div>
                        </div>
                      </div>
                      <div class="fire-icon-wrapper">
                        <img
                          :src="getAssetsFile('fire.svg')"
                          class="fire-icon"
                        />
                      </div>
                      <span class="asset-score" :title="'98.5'"> 98.5 </span>
                      <div
                        class="favorite-icon-wrapper"
                        @click="handleFavoriteClick(item)"
                      >
                        <img
                          :src="
                            getIsFavorited(item)
                              ? getAssetsFile('star-filled.svg')
                              : getAssetsFile('star.svg')
                          "
                          class="favorite-icon"
                          alt="收藏"
                        />
                      </div>
                      <span
                        class="favorite-text"
                        @click="handleFavoriteClick(item)"
                        >{{ getIsFavorited(item) ? "收藏" : "收藏" }}</span
                      >
                    </div>
                    <div class="asset-meta">
                      <div class="meta-info">
                        <span
                          v-for="meta in getMetaInfo(item)"
                          :key="meta.key"
                          class="meta-item"
                        >
                          <span class="meta-label">{{ meta.label }}：</span>

                          <qt-dict-tag
                            v-if="meta.key === 'frequency'"
                            :options="da_asset_mart_frequency"
                            :value="item[meta.key]"
                          />

                          <QtTagGroup
                            v-else-if="meta.key === 'martType'"
                            type="single"
                            :items="getMartTypeNames(item)"
                          />

                          <span
                            v-else-if="meta.key === 'identifier'"
                            class="meta-value"
                            :class="meta.className"
                          >
                            {{ item.assetId ? String(item.assetId) : "-" }}
                          </span>

                          <span
                            v-else-if="meta.key === 'tableName'"
                            class="meta-value"
                            :class="meta.className"
                          >
                            {{
                              item.assetRespVO && item.assetRespVO.tableName
                                ? item.assetRespVO.tableName
                                : item.assetId
                                ? String(item.assetId)
                                : "-"
                            }}
                          </span>

                          <span
                            v-else-if="meta.key === 'fileName'"
                            class="meta-value"
                            :class="meta.className"
                          >
                            {{ getFileInfo(item).name || item.name || "-" }}
                          </span>

                          <span
                            v-else-if="meta.key === 'fileType'"
                            class="meta-value"
                            :class="meta.className"
                          >
                            {{ getFileInfo(item).type || "-" }}
                          </span>

                          <span
                            v-else-if="meta.key === 'publishTime'"
                            class="meta-value"
                            :class="meta.className"
                          >
                            {{
                              parseTime(item.createTime, "{y}-{m}-{d} {h}:{i}")
                            }}
                          </span>

                          <span
                            v-else
                            class="meta-value"
                            :class="meta.className"
                          >
                            {{ item[meta.key] || "-" }}
                          </span>
                        </span>
                      </div>
                    </div>
                    <div class="asset-desc">
                      <span class="desc-label">资产简介：</span>
                      <span
                        class="desc-text"
                        :title="
                          item.assetRespVO && item.assetRespVO.description
                            ? item.assetRespVO.description
                            : ''
                        "
                        >{{
                          item.assetRespVO && item.assetRespVO.description
                            ? item.assetRespVO.description
                            : "-"
                        }}</span
                      >
                    </div>
                    <div class="asset-footer">
                      <span class="tags-label">数据标签：</span>
                      <div class="form-value">
                        <QtTagGroup
                          type="single"
                          :items="
                            item.assetRespVO && item.assetRespVO.tagNames
                              ? item.assetRespVO.tagNames
                              : []
                          "
                        />
                      </div>
                      <div class="detail-btn" @click="handleDetailClick(item)">
                        <span
                          class="button-icon button-icon--view"
                          aria-hidden="true"
                        ></span>
                        <span class="detail-text">详情</span>
                      </div>
                      <div
                        class="apply-btn"
                        @click="handleApplyClick(item)"
                        :class="{
                          'is-disabled': !['1', '4', '6', null].includes(
                            item.applyStatus
                          ),
                        }"
                        v-hasPermi="['da:assetmartapply:add']"
                      >
                        <span
                          class="button-icon button-icon--apply"
                          aria-hidden="true"
                        ></span>
                        <span class="apply-text">申请权限</span>
                      </div>
                    </div>
                  </div>
                </div>
                <div class="empty" v-else>
                  <img
                    src="@/assets/common/images/empty-state/empty-nodata.png"
                    alt=""
                  />
                  <span>暂无记录</span>
                </div>
                <qt-pagination
                  v-show="total > 0"
                  :total="total"
                  v-model:page="queryParams.pageNum"
                  v-model:limit="queryParams.pageSize"
                  @pagination="getList"
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <ApplyDialog
      v-model:visible="applyDialogVisible"
      :asset-id="currentApplyItem?.id"
      :asset-name="currentApplyItem?.name"
      @success="handleApplySuccess"
    />
  </div>
</template>
<script setup>
import DataAssetHeader from "./components/DataAssetHeader.vue";
import DataAssetSidebar from "./components/DataAssetSidebar.vue";
import {
  ref,
  reactive,
  toRefs,
  onMounted,
  onBeforeUnmount,
  watch,
  getCurrentInstance,
} from "vue";
import { useRouter } from "vue-router";
import { listAssetMart, countByStatus } from "@/api/da/assetMart/assetMart";
import ApplyDialog from "@/views/da/assetMartApply/ApplyDialog.vue";
import typeIconTable from "@/assets/modules/da/images/assetMart/type-icon-table.png";

const isPhysical1080pScreen = ref(false);
const isSmallScreen = ref(false);

function updatePhysicalScreenType() {
  if (typeof window === "undefined") return;
  const devicePixelRatio = window.devicePixelRatio || 1;
  const physicalWidth = Math.round(window.screen.width * devicePixelRatio);
  const physicalHeight = Math.round(window.screen.height * devicePixelRatio);
  isPhysical1080pScreen.value =
    physicalWidth >= 1880 &&
    physicalWidth <= 2000 &&
    physicalHeight >= 1040 &&
    physicalHeight <= 1120;
  isSmallScreen.value = window.innerWidth < 1200;
}

const getAssetsFile = (url) => {
  return /\.svg$/i.test(url)
    ? new URL(
        `../../../assets/modules/da/icons/assetMart/${url}`,
        import.meta.url
      ).href
    : new URL(
        `../../../assets/modules/da/images/assetMart/${url}`,
        import.meta.url
      ).href;
};
const { proxy } = getCurrentInstance();
const router = useRouter();
function handleFavoriteClick(item) {
  item.favorite = item.favorite === 2 ? 1 : 2;
}

function handleDetailClick(item) {
  router.push({
    path: "/da/assetMart/detail",
    query: {
      id: item.id,
      martType: item.martType,
      relatedApi: item.relatedApi || "",
    },
  });
}

const { da_asset_mart_type } = proxy.useDict("da_asset_mart_type");
const { da_asset_mart_frequency } = proxy.useDict("da_asset_mart_frequency");

function getType(item) {
  // 按资产自身的类型判断，文件数据(6)和非结构化数据(7)统一按文件类型展示
  const assetType = item.assetRespVO?.type;
  if (assetType == 6 || assetType == 7) {
    return 7;
  }
  if (assetType == 2) {
    return 2;
  }
  return 1;
}

// 文件信息：6 取 daAssetFiles，7 取 fileInfo
function getFileInfo(item) {
  const assetRespVO = item.assetRespVO || {};
  if (assetRespVO.type == 6) {
    return assetRespVO.daAssetFiles || {};
  }
  return assetRespVO.fileInfo || assetRespVO.daAssetFiles || {};
}

function getMartTypeNames(item) {
  const martTypeValues = item.martType ? item.martType.split(",") : [];
  return martTypeValues
    .map((val) => {
      const dict = da_asset_mart_type.value.find((d) => d.value === val);
      return dict ? dict : null;
    })
    .filter((item) => item !== null);
}

function getIsFavorited(item) {
  return item.favorite === 2;
}

const applyDialogVisible = ref(false);
const currentApplyItem = ref(null);

function handleApplyClick(item) {
  currentApplyItem.value = item;
  applyDialogVisible.value = true;
}

function handleApplySuccess() {
  getList();
}

const statsList = ref([
  {
    label: "数据资产总数",
    value: "0",
    key: "total",
    icon: "image1",
    iconWidth: 63,
    iconHeight: 62,
  },
  {
    label: "已授权",
    value: "0",
    key: "passed",
    icon: "image2",
    iconWidth: 52,
    iconHeight: 52,
  },
  {
    label: "收藏",
    value: "0",
    key: "collect",
    icon: "image3",
    iconWidth: 48,
    iconHeight: 49,
  },
  {
    label: "申请中",
    value: "0",
    key: "pending",
    icon: "image4",
    iconWidth: 46,
    iconHeight: 46,
  },
]);

const statIconMap = {
  image1: getAssetsFile("image1.png"),
  image2: getAssetsFile("image2.png"),
  image3: getAssetsFile("image3.png"),
  image4: getAssetsFile("image4.png"),
};

const assetList = ref([]);

const data = reactive({
  queryParams: {
    pageNum: 1,
    pageSize: 10,
    orderByColumn: "create_time",
    isAsc: "descending",
  },
});

const { queryParams } = toRefs(data);

const sortOptions = ref([
  { label: "订阅热度", value: "subscribe" },
  { label: "最新发布", value: "publish" },
  { label: "收藏最多", value: "favorite" },
]);

const currentSort = ref("subscribe");

const filterParams = ref({
  types: [],
  content: "",
  permission: null,
  topic: "featured",
  navId: null,
  orderBy: "subscribe",
});

const sharedSearchTypes = ref([]);
const total = ref(0);
const loading = ref(false);

function handleHeaderSearch(data) {
  filterParams.value.types = data.types;
  filterParams.value.content = data.content;
  resetPageAndFetch();
}

function handleUpdateContent(content) {
  filterParams.value.content = content;
}

function handleTypeChange(types) {
  sharedSearchTypes.value = [...types];
  filterParams.value.types = [...types];
  resetPageAndFetch();
}

function handlePermissionChange(permission) {
  filterParams.value.permission = permission;
  resetPageAndFetch();
}

function handleTopicChange(topic) {
  filterParams.value.topic = topic;
  resetPageAndFetch();
}

function handleNavClick(data) {
  filterParams.value.navId = data.code;
  resetPageAndFetch();
}

function handleSidebarSearch(content) {
  filterParams.value.content = content;
  resetPageAndFetch();
}

function handleSortChange(value) {
  filterParams.value.orderBy = value;
  resetPageAndFetch();
}

function resetPageAndFetch() {
  queryParams.value.pageNum = 1;
  getList();
}

function buildQueryParams() {
  const params = {
    pageNum: queryParams.value.pageNum,
    pageSize: queryParams.value.pageSize,
    orderByColumn: queryParams.value.orderByColumn,
    isAsc: queryParams.value.isAsc,
  };

  if (filterParams.value.content) {
    params.name = filterParams.value.content;
  }

  if (filterParams.value.types && filterParams.value.types.length > 0) {
    params.martType = filterParams.value.types.join(",");
  }

  if (
    filterParams.value.permission !== undefined &&
    filterParams.value.permission !== null
  ) {
    params.status = filterParams.value.permission;
  }

  if (filterParams.value.navId) {
    params.catCode = filterParams.value.navId;
  }

  if (filterParams.value.orderBy) {
    params.orderBy = filterParams.value.orderBy;
  }

  return params;
}

const metaConfig = {
  2: [
    {
      key: "identifier",
      label: "服务标识",
      className: "meta-value-identifier",
    },
    {
      // frequency
      key: "frequency",
      label: "更新频率",
      className: "meta-value-update-freq",
    },
    { key: "martType", label: "交付形态" },
    { key: "publishTime", label: "发布时间" },
  ],
  1: [
    { key: "tableName", label: "表名称", className: "meta-value-table-name" },
    {
      key: "frequency",
      label: "更新频率",
      className: "meta-value-update-freq",
    },
    {
      key: "martType",
      label: "交付形态",
    },
    { key: "publishTime", label: "发布时间" },
  ],
  7: [
    { key: "fileName", label: "文件名称", className: "meta-value-table-name" },
    { key: "fileType", label: "文件类型", className: "meta-value-update-freq" },
    {
      key: "frequency",
      label: "更新频率",
    },
    { key: "publishTime", label: "发布时间" },
  ],
};

function getMetaInfo(item) {
  const type = getType(item);
  return metaConfig[type] || [];
}

function getList() {
  loading.value = true;
  const params = buildQueryParams();
  const statsParams = { ...params };
  delete statsParams.pageNum;
  delete statsParams.pageSize;
  Promise.all([listAssetMart(params), getStats(statsParams)])
    .then(([response]) => {
      let data = [];
      let count = 0;
      if (response && response.data && response.data.rows) {
        data = response.data.rows;
        count = response.data.total || response.data.rows.length;
      } else if (response && response.rows) {
        data = response.rows;
        count = response.total || response.rows.length;
      } else if (response && response.data) {
        data = response.data;
        count = response.data.length;
      }
      assetList.value = data;
      total.value = count;
    })
    .catch((error) => {
      console.error("获取列表失败:", error);
      assetList.value = [];
      total.value = 0;
    })
    .finally(() => {
      loading.value = false;
    });
}

function getStats(queryParams) {
  return countByStatus(queryParams)
    .then((response) => {
      const data = response.data || response;
      statsList.value.forEach((stat) => {
        if (data[stat.key] !== undefined) {
          stat.value = String(data[stat.key]);
        }
      });
    })
    .catch((error) => {
      console.error("获取统计数据失败:", error);
    });
}

onMounted(() => {
  updatePhysicalScreenType();
  window.addEventListener("resize", updatePhysicalScreenType);
  getList();
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", updatePhysicalScreenType);
});
</script>
<style lang="scss" scoped>
.data-hub-page {
  display: flex;
  flex-direction: column;
  position: relative;
  overflow-x: hidden;

  .page-header {
    display: flex;
    flex-direction: column;
    width: 100%;
    flex: 1;

    .page-content {
      display: flex;
      flex-direction: column;
      width: 100%;
      flex: 1;

      .content-wrapper {
        display: flex;
        flex-direction: row;
        gap: var(--qt-space-4);
        margin-top: var(--qt-space-4);
        flex: 1;
        min-height: 0;
        align-items: stretch;

        .main-content {
          display: flex;
          flex-direction: column;
          flex: 1;
          min-width: 0;
          .pagination-container {
            height: 60px;
            background: var(--qt-surface-background);
            border-radius: var(--qt-radius-small);
            margin: 15px 0 0;
            padding: 14px var(--qt-space-5) !important;
            :deep(.el-pagination) {
              right: 20px;
            }
          }
          .stats-bar {
            display: flex;
            flex-direction: row;
            align-items: center;
            justify-content: space-between;
            background-color: var(--qt-surface-background);
            border-radius: var(--qt-radius-small);
            width: 100%;
            min-height: clamp(60px, 72px, 80px);
            padding: 10px var(--qt-space-3) var(--qt-space-2) 0px;
            box-sizing: border-box;
            gap: clamp(var(--qt-space-4), 24px, 32px);

            .stats-container {
              display: flex;
              flex-direction: row;
              align-items: center;
              gap: 0;
              flex: 1;

              .stat-item {
                display: flex;
                flex-direction: row;
                align-items: center;
                gap: clamp(var(--qt-space-2), 15px, var(--qt-space-5));
                flex: 1;
                min-width: 0;
                padding-left: clamp(var(--qt-space-5), 35px, 45px);

                &:first-child {
                  padding-left: clamp(15px, 27px, 35px);
                }

                .stat-icon-wrapper {
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  flex-shrink: 0;
                  .stat-icon {
                    height: clamp(32px, 50px, 60px);
                  }
                }

                .stat-content {
                  display: flex;
                  flex-direction: column;
                  gap: 2px;
                  min-width: 0;

                  .stat-label {
                    color: rgba(0, 0, 0, 0.45);
                    font-size: clamp(11px, 13px, 15px);
                    font-weight: var(--qt-font-weight-regular);
                    line-height: clamp(16px, 18px, 22px);
                    white-space: nowrap;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  }

                  .stat-value {
                    color: rgba(0, 0, 0, 0.88);
                    font-size: clamp(16px, 22px, 26px);
                    font-family: PingFangSC, PingFang SC;
                    font-weight: var(--qt-font-weight-medium);
                    line-height: clamp(24px, 30px, 36px);
                    white-space: nowrap;
                    overflow: hidden;
                    text-overflow: ellipsis;
                  }
                }
              }

              .stat-divider {
                width: 1px;
                height: 44px;
                background: rgba(0, 0, 0, 0.06);
                flex-shrink: 0;
              }
            }

            .sort-container {
              display: flex;
              flex-direction: row;
              align-items: center;
              gap: var(--qt-space-2);
              flex-shrink: 0;

              .sort-label {
                color: rgba(0, 0, 0, 0.45);
                font-size: var(--qt-font-size-base);
                font-weight: var(--qt-font-weight-regular);
                line-height: 20px;
                white-space: nowrap;
              }

              .sort-select {
                width: 120px;
              }
            }
          }

          .asset-card {
            display: flex;
            flex-direction: column;
            background-color: rgba(255, 255, 255, 1);
            border-radius: var(--qt-radius-small);
            width: 100%;
            min-height: clamp(140px, 168px, 200px);
            margin-top: var(--qt-space-4);
            padding: clamp(var(--qt-space-3), 17px, 24px);
            box-sizing: border-box;

            .asset-header {
              display: flex;
              flex-direction: row;
              align-items: center;
              flex-wrap: wrap;
              width: 100%;
              gap: 10px;

              .type-icon-wrapper {
                display: flex;
                align-items: center;
                justify-content: center;
                width: 24px;
                height: 24px;
                flex-shrink: 0;

                .type-icon {
                  width: 18px;
                  height: 18px;
                  object-fit: contain;
                }
              }

              .asset-name-wrapper {
                display: flex;
                align-items: center;
                flex: 1;
                min-width: 0;
                gap: var(--qt-space-1);
              }

              .asset-name {
                height: 22px;
                overflow-wrap: break-word;
                color: var(--qt-primary);
                font-size: 16px;
                font-family: PingFangSC, PingFang SC;
                font-weight: var(--qt-font-weight-medium);
                text-align: left;
                white-space: nowrap;
                overflow: hidden;
                text-overflow: ellipsis;
                line-height: 22px;
                cursor: pointer;

                &:hover {
                  color: var(--qt-primary-hover);
                }
              }

              .tag-icon-wrapper {
                display: flex;
                align-items: center;
                justify-content: center;
                background-color: rgba(0, 0, 0, 0);
                height: 22px;
                width: 24px;
                flex-shrink: 0;

                .tag-icon-container {
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  height: 22px;
                  width: 21px;

                  .tag-icon-inner {
                    display: flex;
                    align-items: center;
                    justify-content: center;
                    position: relative;
                    width: 21px;
                    height: 22px;
                  }
                }
              }

              .tag-icon {
                width: 16px;
                height: 16px;
                object-fit: contain;
              }

              .fire-icon-wrapper {
                display: flex;
                flex-direction: column;
                height: 16px;
                width: 16px;
                flex-shrink: 0;

                .fire-icon {
                  width: 16px;
                  height: 16px;
                }
              }

              .asset-score {
                height: 30px;
                overflow-wrap: break-word;
                color: rgba(249, 177, 7, 1);
                font-size: var(--qt-font-size-base);
                font-weight: var(--qt-font-weight-regular);
                text-align: left;
                line-height: 30px;
                flex-shrink: 0;
              }

              .favorite-icon-wrapper {
                display: flex;
                flex-direction: column;
                height: 16px;
                width: 16px;
                flex-shrink: 0;
              }

              .favorite-icon {
                width: 16px;
                height: 16px;
                object-fit: contain;
              }

              .favorite-text {
                height: 30px;
                overflow-wrap: break-word;
                color: rgba(0, 0, 0, 0.5);
                font-family: PingFangSC, PingFang SC;
                font-weight: var(--qt-font-weight-regular);
                font-size: var(--qt-font-size-base);
                line-height: 30px;
                text-align: left;
                font-style: normal;
                flex-shrink: 0;
              }
            }

            .asset-meta {
              display: flex;
              flex-direction: row;
              align-items: center;
              flex-wrap: wrap;
              width: 100%;
              margin-top: 6px;
              gap: var(--qt-space-5);

              .meta-info {
                display: flex;
                flex-wrap: wrap;
                width: 100%;
                gap: var(--qt-space-5) 40px;
                overflow-wrap: break-word;
                font-size: 0;
                font-weight: var(--qt-font-weight-regular);
                text-align: left;
                line-height: 30px;

                .meta-item {
                  display: flex;
                  align-items: center;
                  white-space: nowrap;

                  .meta-label {
                    color: rgba(0, 0, 0, 0.5);
                    font-size: var(--qt-font-size-base);
                    font-weight: var(--qt-font-weight-regular);
                    text-align: left;
                    line-height: 30px;
                  }
                  .meta-value {
                    color: var(--qt-text-primary);
                    font-size: var(--qt-font-size-base);
                    font-weight: var(--qt-font-weight-regular);
                    text-align: left;
                    line-height: 30px;
                    overflow: hidden;
                    text-overflow: ellipsis;
                    white-space: nowrap;

                    &.meta-value-identifier,
                    &.meta-value-table-name {
                      width: 250px;
                      min-width: 250px;
                    }

                    &.meta-value-update-freq,
                    &.meta-value-file-type {
                      width: 120px;
                      min-width: 120px;
                    }
                  }
                }
              }

              .meta-spacer {
                display: flex;
                flex-direction: column;
                height: 16px;
                width: 16px;
                flex-shrink: 0;

                .meta-spacer-inner {
                  display: flex;
                  flex-direction: column;
                  background-color: rgba(255, 255, 255, 1);
                  height: 14px;
                  width: 10px;
                  margin: 1px 0 0 3px;

                  .meta-spacer-bg {
                    display: flex;
                    flex-direction: column;
                    height: 14px;
                    width: 10px;

                    .meta-spacer-icon {
                      display: flex;
                      flex-direction: column;
                      width: 7px;
                      height: 11px;
                      margin: 2px 0 0 1px;
                    }
                  }
                }
              }
            }

            .asset-desc {
              display: flex;
              flex-direction: row;
              width: 100%;
              min-height: 30px;
              line-height: 30px;
              margin-top: var(--qt-space-1);

              .desc-label {
                white-space: nowrap;
                color: rgba(0, 0, 0, 0.5);
                font-size: var(--qt-font-size-base);
                font-weight: var(--qt-font-weight-regular);
                text-align: left;
                line-height: 30px;
              }

              .desc-text {
                flex: 1;
                min-width: 0;
                color: var(--qt-text-primary);
                font-size: var(--qt-font-size-base);
                font-weight: var(--qt-font-weight-regular);
                text-align: left;
                line-height: 30px;
                white-space: normal;
                display: -webkit-box !important;
                overflow: hidden;
                text-overflow: ellipsis;
                word-break: break-all;
                -webkit-line-clamp: 1;
                -webkit-box-orient: vertical !important;
              }
            }

            .asset-footer {
              display: flex;
              flex-direction: row;
              align-items: center;
              flex-wrap: wrap;
              width: 100%;
              margin-top: var(--qt-space-1);
              gap: 10px;

              .tags-label {
                height: 30px;
                overflow-wrap: break-word;
                color: rgba(0, 0, 0, 0.5);
                font-size: var(--qt-font-size-base);
                font-weight: var(--qt-font-weight-regular);
                text-align: left;
                line-height: 30px;
                flex-shrink: 0;
              }

              .form-value {
                display: flex;
                flex-wrap: wrap;
                gap: 10px;
                flex: 1;
                min-width: 0;
              }

              .detail-btn {
                display: flex;
                flex-direction: row;
                background-color: var(--qt-primary);
                border-radius: var(--qt-radius-small);
                width: 78px;
                height: 24px;
                border: 1px solid var(--qt-primary);
                margin-left: auto;
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
                gap: 5px;
                cursor: pointer;
                color: var(--qt-text-inverse);
                transition: background-color 0.2s, border-color 0.2s;

                &:hover {
                  background-color: var(--qt-primary-hover);
                  border-color: var(--qt-primary-hover);
                }

                &:active {
                  background-color: var(--qt-primary-active);
                  border-color: var(--qt-primary-active);
                }

                .detail-text {
                  color: inherit;
                  font-size: 12px;
                  font-family: PingFangSC, PingFang SC;
                  font-weight: var(--qt-font-weight-medium);
                  text-align: left;
                  white-space: nowrap;
                  line-height: 24px;
                }
              }

              .apply-btn {
                display: flex;
                flex-direction: row;
                border-radius: var(--qt-radius-small);
                width: 100px;
                height: 24px;
                border: 1px solid var(--qt-primary);
                align-items: center;
                justify-content: center;
                flex-shrink: 0;
                gap: var(--qt-space-1);
                cursor: pointer;
                color: var(--qt-primary);
                transition: background-color 0.2s, border-color 0.2s, color 0.2s;

                &:not(.is-disabled):hover {
                  background-color: var(--qt-primary-light);
                  border-color: var(--qt-primary-hover);
                  color: var(--qt-primary-hover);
                }

                &:not(.is-disabled):active {
                  border-color: var(--qt-primary-active);
                  color: var(--qt-primary-active);
                }

                &.is-disabled {
                  opacity: 0.5;
                  cursor: not-allowed;
                  pointer-events: none;
                }

                .apply-text {
                  color: inherit;
                  font-size: 12px;
                  font-family: PingFangSC, PingFang SC;
                  font-weight: var(--qt-font-weight-medium);
                  text-align: left;
                  white-space: nowrap;
                  line-height: 24px;
                }
              }

              .button-icon {
                display: inline-block;
                width: 14px;
                height: 14px;
                flex-shrink: 0;
                background-color: currentColor;
                -webkit-mask-position: center;
                mask-position: center;
                -webkit-mask-repeat: no-repeat;
                mask-repeat: no-repeat;
                -webkit-mask-size: contain;
                mask-size: contain;
              }

              .button-icon--view {
                -webkit-mask-image: url("../../../assets/modules/da/icons/assetMart/view.svg");
                mask-image: url("../../../assets/modules/da/icons/assetMart/view.svg");
              }

              .button-icon--apply {
                -webkit-mask-image: url("../../../assets/modules/da/icons/assetMart/send.svg");
                mask-image: url("../../../assets/modules/da/icons/assetMart/send.svg");
              }
            }
          }
        }
      }
    }
  }
}
.empty {
  margin-top: var(--qt-space-4);
  min-height: calc(100vh - 230px);
  background: var(--qt-surface-background);
  border-radius: var(--qt-radius-small);
  display: flex;
  flex-direction: column;
  align-items: center;

  img {
    width: clamp(120px, 200px, 240px);
    height: clamp(100px, 180px, 220px);
    margin: clamp(120px, 240px, 280px) 0 40px;
  }

  span {
    font-family: PingFang SC;
    font-weight: var(--qt-font-weight-regular);
    font-size: clamp(14px, 18px, 22px);
    color: var(--qt-text-secondary, #909399);
  }
}

@media screen and (max-width: 1400px) {
  .data-hub-page {
    .page-header {
      .page-content {
        .content-wrapper {
          .main-content {
            .stats-bar {
              .stats-container {
                .stat-item {
                  width: auto;
                  padding-left: var(--qt-space-5);

                  &:first-child {
                    padding-left: var(--qt-space-5);
                  }

                  .stat-icon-wrapper {
                    img {
                      width: 40px;
                      height: 40px;
                    }
                  }

                  .stat-content {
                    .stat-label {
                      font-size: 12px;
                    }

                    .stat-value {
                      font-size: 18px;
                    }
                  }
                }
              }
            }

            .asset-card {
              .asset-header {
                gap: var(--qt-space-2);

                .asset-name {
                  font-size: var(--qt-font-size-base);
                }
              }

              .asset-meta {
                .meta-info {
                  gap: 10px;

                  .meta-item {
                    .meta-value {
                      &.meta-value-identifier,
                      &.meta-value-table-name {
                        width: 180px;
                        min-width: 180px;
                      }

                      &.meta-value-update-freq,
                      &.meta-value-file-type {
                        width: 80px;
                        min-width: 80px;
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@media screen and (max-width: 1200px) {
  .data-hub-page {
    .page-header {
      .page-content {
        .content-wrapper {
          flex-direction: column;

          .main-content {
            width: 100%;
          }
        }
      }
    }
  }
}

@media screen and (max-width: 992px) {
  .data-hub-page {
    .page-header {
      .page-content {
        .content-wrapper {
          .main-content {
            .stats-bar {
              flex-direction: column;
              align-items: flex-start;
              gap: var(--qt-space-3);

              .stats-container {
                flex-wrap: wrap;
                width: 100%;

                .stat-item {
                  width: 50%;
                  padding-left: 15px;

                  &:first-child {
                    padding-left: 15px;
                  }

                  .stat-content {
                    .stat-label {
                      font-size: 12px;
                    }

                    .stat-value {
                      font-size: 18px;
                    }
                  }
                }

                .stat-divider {
                  display: none;
                }
              }

              .sort-container {
                width: 100%;
                justify-content: flex-start;
              }
            }

            .asset-card {
              .asset-meta {
                .meta-info {
                  .meta-item {
                    .meta-value {
                      &.meta-value-identifier,
                      &.meta-value-table-name {
                        width: 160px;
                        min-width: 160px;
                      }

                      &.meta-value-update-freq,
                      &.meta-value-file-type {
                        width: 70px;
                        min-width: 70px;
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@media screen and (max-width: 768px) {
  .data-hub-page {
    .page-header {
      .page-content {
        .content-wrapper {
          .main-content {
            .stats-bar {
              padding: 10px;

              .stats-container {
                .stat-item {
                  width: 50%;
                  padding-left: 10px;
                  gap: var(--qt-space-2);

                  &:first-child {
                    padding-left: 10px;
                  }

                  .stat-icon-wrapper {
                    img {
                      width: 32px;
                      height: 32px;
                    }
                  }

                  .stat-content {
                    .stat-label {
                      font-size: 11px;
                    }

                    .stat-value {
                      font-size: 16px;
                    }
                  }
                }

                .stat-divider {
                  display: none;
                }
              }
            }

            .asset-card {
              padding: var(--qt-space-3);

              .asset-header {
                flex-wrap: wrap;

                .asset-name {
                  font-size: 13px;
                }

                .favorite-text {
                  font-size: 12px;
                }

                .asset-score {
                  font-size: 12px;
                }
              }

              .asset-meta {
                .meta-info {
                  gap: var(--qt-space-2);

                  .meta-item {
                    .meta-label,
                    .meta-value {
                      font-size: 12px;
                    }

                    .meta-value {
                      &.meta-value-identifier,
                      &.meta-value-table-name {
                        width: 120px;
                        min-width: 120px;
                      }

                      &.meta-value-update-freq,
                      &.meta-value-file-type {
                        width: 60px;
                        min-width: 60px;
                      }
                    }
                  }
                }
              }

              .asset-desc {
                .desc-label,
                .desc-text {
                  font-size: 12px;
                }
              }

              .asset-footer {
                flex-direction: column;
                align-items: flex-start;
                gap: 10px;

                .detail-btn,
                .apply-btn {
                  margin-left: 0;
                  width: 100%;
                }
              }
            }
          }
        }
      }
    }
  }
}

@media screen and (max-width: 576px) {
  .data-hub-page {
    .page-header {
      .page-content {
        .content-wrapper {
          .main-content {
            .stats-bar {
              .stats-container {
                .stat-item {
                  width: 100%;
                  padding: var(--qt-space-2) 10px;
                }
              }
            }

            .asset-card {
              padding: 10px;

              .asset-header {
                .asset-name {
                  font-size: 12px;
                }

                .asset-score {
                  font-size: 11px;
                }

                .favorite-text {
                  font-size: 11px;
                }

                .type-icon-wrapper {
                  width: 20px;
                  height: 20px;

                  .type-icon {
                    width: 16px;
                    height: 16px;
                  }
                }
              }

              .asset-meta {
                .meta-info {
                  .meta-item {
                    .meta-label,
                    .meta-value {
                      font-size: 11px;
                    }

                    .meta-value {
                      &.meta-value-identifier,
                      &.meta-value-table-name {
                        width: 100px;
                        min-width: 100px;
                      }

                      &.meta-value-update-freq,
                      &.meta-value-file-type {
                        width: 50px;
                        min-width: 50px;
                      }
                    }
                  }
                }
              }

              .asset-desc {
                .desc-label,
                .desc-text {
                  font-size: 11px;
                }
              }

              .asset-footer {
                .tags-label {
                  font-size: 11px;
                }
              }
            }
          }
        }
      }
    }
  }
}

@media screen and (min-width: 1025px) {
  .data-hub-page {
    .page-header {
      .page-content {
        .content-wrapper {
          .main-content {
            .stats-bar {
              .stats-container {
                .stat-item {
                  width: min(280px, 25%);
                }
              }
            }
          }
        }
      }
    }
  }
}

@media screen and (min-width: 1400px) and (max-width: 1620px) and (min-height: 680px) and (max-height: 820px) {
  .data-hub-page {
    &.is-physical-1080p {
      .page-header {
        .page-content {
          .content-wrapper {
            .main-content {
              .stats-bar {
                min-height: 64px;
              }

              .asset-card {
                padding: 14px 18px;
              }
            }
          }
        }
      }
    }
  }
}

@media screen and (min-width: 1680px) and (max-width: 1790px) and (min-height: 780px) and (max-height: 1020px) {
  .data-hub-page {
    &.is-physical-1080p {
      .page-header {
        .page-content {
          .content-wrapper {
            gap: var(--qt-space-5);
          }
        }
      }
    }
  }
}

@media screen and (min-width: 1791px) and (min-height: 780px) and (max-height: 1020px) {
  .data-hub-page {
    &.is-physical-1080p {
      .page-header {
        .page-content {
          .content-wrapper {
            gap: 24px;
          }
        }
      }
    }
  }
}
</style>
