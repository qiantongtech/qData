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
  <div class="header-container">
    <div class="header-content">
      <div class="header-left">
        <div class="header-text">
          <span class="header-title">数据资产集市</span>
          <span class="header-desc"
            >统一汇聚数据表、API
            接口等标准化资产形态，提供快速发现、权限申领、授权接入、收藏足迹与审批闭环。</span
          >
        </div>
        <div class="features-wrapper">
          <template v-for="(feature, index) in features" :key="index">
            <div class="feature-item">
              <div class="feature-icon-box">
                <img :src="feature.icon" alt="" class="feature-icon" />
              </div>
              <div class="feature-info">
                <span class="feature-title">{{ feature.title }}</span>
                <span class="feature-desc">{{ feature.desc }}</span>
              </div>
            </div>
          </template>
        </div>
      </div>
      <div class="header-right">
        <div class="search-box">
          <div class="search-type-selector" @click="toggleDropdown">
            <span class="search-type-text">{{ searchTypeLabel }}</span>
            <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            <div v-if="showDropdown" class="dropdown-menu">
              <div
                v-for="(item, index) in searchTypeOptions"
                :key="index"
                class="dropdown-item"
                :class="{ active: isTypeSelected(item.value) }"
                @click.stop="selectSearchType(item)"
              >
                <el-checkbox
                  :model-value="isTypeSelected(item.value)"
                  @change.stop="() => selectSearchType(item)"
                />
                {{ item.label }}
              </div>
            </div>
          </div>
          <div class="search-divider"></div>
          <input
            v-model="searchContent"
            class="search-input"
            placeholder="请输入搜索内容"
            @keyup.enter="handleSearch"
            @input="handleInput"
          />
          <div class="search-button" @click="handleSearch">
            <el-icon class="search-btn-icon"><Search /></el-icon>
            <span class="search-btn-text">搜索</span>
          </div>
        </div>
        <div class="hot-search-wrapper">
          <span class="hot-search-label">大家都在搜：</span>
          <template v-for="(item, index) in hotSearchList" :key="index">
            <div class="hot-search-tag" @click="selectHotSearch(item)">
              <span class="hot-search-text">{{ item }}</span>
            </div>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="DataAssetHeader">
import { Search, ArrowDown, Check } from "@element-plus/icons-vue";
import featureIcon1 from "@/assets/modules/da/icons/assetMart/feature-1.png";
import featureIcon2 from "@/assets/modules/da/icons/assetMart/feature-2.png";
import featureIcon3 from "@/assets/modules/da/icons/assetMart/feature-3.png";
import {
  ref,
  computed,
  onMounted,
  onBeforeUnmount,
  getCurrentInstance,
  watch,
  nextTick,
} from "vue";

const props = defineProps({
  selectedTypes: {
    type: Array,
    default: () => [],
  },
});

const emit = defineEmits(["search", "type-change", "update-content"]);
const { proxy } = getCurrentInstance();

const defaultOptions = ref([
  { label: "全部类型", value: "" },
  { label: "数据表", value: "table" },
  { label: "API", value: "api" },
  { label: "文件", value: "file" },
]);

const searchTypeOptions = ref([...defaultOptions.value]);

let da_asset_mart_type = null;
try {
  const dictResult = proxy.useDict("da_asset_mart_type");
  da_asset_mart_type = dictResult.da_asset_mart_type;
} catch (e) {
  console.log("使用默认搜索类型选项");
}

watch(
  () => da_asset_mart_type,
  (newVal) => {
    if (newVal && newVal.value && newVal.value.length > 0) {
      searchTypeOptions.value = [
        { label: "全部类型", value: "" },
        ...newVal.value,
      ];
    }
  },
  { immediate: true, deep: true }
);

const features = Object.freeze([
  {
    icon: featureIcon1,
    title: "丰富资产",
    desc: "多源汇聚，持续更新",
  },
  {
    icon: featureIcon2,
    title: "安全合规",
    desc: "分级管理，合规可控",
  },
  {
    icon: featureIcon3,
    title: "高效开放",
    desc: "标准接口，便捷接入",
  },
]);
const searchTypes = ref([]);
const searchContent = ref("");
const showDropdown = ref(false);

const hotSearchList = ref(["水位预警", "防汛物资", "大坝安全"]);

const searchTypeLabel = computed(() => {
  const dictOptions = searchTypeOptions.value.filter((opt) => opt.value !== "");
  if (
    searchTypes.value.length === 0 ||
    (dictOptions.length > 0 &&
      dictOptions.every((opt) => searchTypes.value.includes(opt.value)))
  ) {
    return "全部类型";
  }
  const firstOption = searchTypeOptions.value.find((item) =>
    searchTypes.value.includes(item.value)
  );
  return firstOption ? firstOption.label : "全部类型";
});

const toggleDropdown = () => {
  console.log("toggleDropdown called, current state:", showDropdown.value);
  showDropdown.value = !showDropdown.value;
  console.log("new state:", showDropdown.value);
};

const selectSearchType = (item) => {
  const dictOptions = searchTypeOptions.value.filter((opt) => opt.value !== "");

  if (item.value === "") {
    const currentAllSelected = dictOptions.every((opt) =>
      searchTypes.value.includes(opt.value)
    );
    if (currentAllSelected) {
      searchTypes.value = [];
    } else {
      searchTypes.value = dictOptions.map((opt) => opt.value);
    }
  } else {
    const index = searchTypes.value.indexOf(item.value);
    if (index > -1) {
      searchTypes.value.splice(index, 1);
    } else {
      searchTypes.value.push(item.value);
    }
  }
  console.log("Header 选择的类型:", searchTypes.value);
  emit("type-change", [...searchTypes.value]);
};

// 判断是否选中
const isTypeSelected = (value) => {
  if (value === "") {
    const otherOptions = searchTypeOptions.value.filter(
      (opt) => opt.value !== ""
    );
    return (
      otherOptions.length > 0 &&
      otherOptions.every((opt) => searchTypes.value.includes(opt.value))
    );
  }
  return searchTypes.value.includes(value);
};

const handleSearch = () => {
  emit("search", {
    types: searchTypes.value,
    content: searchContent.value,
  });
};

const handleInput = () => {
  emit("update-content", searchContent.value);
  if (!searchContent.value) {
    handleSearch();
  }
};

const selectHotSearch = (text) => {
  searchContent.value = text;
  nextTick(() => {
    handleSearch();
  });
};

const handleClickOutside = (event) => {
  const searchTypeSelector = document.querySelector(".search-type-selector");
  if (searchTypeSelector && !searchTypeSelector.contains(event.target)) {
    showDropdown.value = false;
  }
};

onMounted(() => {
  document.addEventListener("click", handleClickOutside);
});

watch(
  () => props.selectedTypes,
  (newTypes) => {
    console.log("Header 接收到 selectedTypes:", newTypes);
    console.log("Header 当前 searchTypes:", searchTypes.value);
    searchTypes.value = [...newTypes];
    console.log("Header 更新后的 searchTypes:", searchTypes.value);
  },
  { immediate: true, deep: true }
);

onBeforeUnmount(() => {
  document.removeEventListener("click", handleClickOutside);
});
</script>

<style scoped lang="scss">
.header-container {
  display: flex;
  flex-direction: column;
  background-color: rgba(255, 255, 255, 1);
  background-image: var(--qt-da-asset-mart-header-background-image);
  background-size: cover;
  background-position: right center;
  background-repeat: no-repeat;
  border-radius: var(--qt-radius-small);
  min-height: 201px;
  padding: 31px 30px;
  box-sizing: border-box;

  .header-content {
    display: flex;
    flex-direction: row;
    flex: 1;
    width: 100%;
    gap: 30px;
    align-items: center;
    flex-wrap: nowrap;
    min-width: 0;

    .header-left {
      display: flex;
      flex-direction: column;
      flex: 1 1 auto;
      min-width: 0;
      gap: 29px;

      .header-text {
        display: flex;
        flex-direction: column;
        justify-content: space-between;
        min-width: 0;

        .header-title {
          height: 33px;
          overflow-wrap: break-word;
          color: var(--qt-text-primary);
          font-size: 24px;
          font-family: PingFangSC, PingFang SC;
          font-weight: var(--qt-font-weight-medium);
          text-align: left;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          line-height: 33px;
          width: 100%;
        }

        .header-desc {
          height: 22px;
          overflow-wrap: break-word;
          color: var(--qt-text-regular);
          font-size: 16px;
          font-family: PingFangSC, PingFang SC;
          font-weight: var(--qt-font-weight-medium);
          text-align: left;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
          line-height: 22px;
          margin-top: var(--qt-space-3);
          width: 100%;
        }
      }

      .features-wrapper {
        display: flex;
        flex-direction: row;
        flex-wrap: wrap;
        align-items: center;
        gap: 50px;

        .feature-item {
          display: flex;
          flex-direction: row;
          flex-shrink: 0;

          .feature-icon-box {
            display: flex;
            flex-direction: column;
            background-color: transparent;
            border-radius: var(--qt-radius-small) var(--qt-radius-medium) 30px
              30px;
            height: 42px;
            width: 42px;
            display: flex;
            justify-content: center;
            align-items: center;
            flex-shrink: 0;

            .feature-icon {
              width: 42px;
              height: 42px;
            }
          }

          .feature-info {
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            height: 43px;
            margin: 0 0 0 var(--qt-space-3);

            .feature-title {
              height: 20px;
              overflow-wrap: break-word;
              color: var(--qt-text-primary);
              font-size: var(--qt-font-size-base);
              font-family: PingFangSC, PingFang SC;
              font-weight: var(--qt-font-weight-bold);
              text-align: left;
              white-space: nowrap;
              line-height: 20px;
            }

            .feature-desc {
              height: 17px;
              overflow-wrap: break-word;
              color: var(--qt-text-secondary);
              font-size: 12px;
              font-family: PingFangSC, PingFang SC;
              font-weight: var(--qt-font-weight-medium);
              text-align: left;
              white-space: nowrap;
              line-height: 17px;
              margin-top: 6px;
            }
          }
        }
      }
    }

    .header-right {
      display: flex;
      flex-direction: column;
      gap: var(--qt-space-3);
      flex: 0 0 auto;
      min-width: 320px;
      max-width: 500px;
      flex-shrink: 0;

      .search-box {
        display: flex;
        flex-direction: row;
        align-items: center;
        background-color: rgba(255, 255, 255, 1);
        border: 1px solid rgba(var(--qt-primary-rgb), 0.12);
        box-shadow: 0px 2px 8px 0px rgba(var(--qt-primary-rgb), 0.08);
        border-radius: var(--qt-radius-small);
        width: 100%;
        height: 42px;
        flex-shrink: 0;
        overflow: visible;
        position: relative;

        .search-type-selector {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: var(--qt-space-1);
          cursor: pointer;
          position: relative;
          user-select: none;
          padding: 0 19px;
          height: 100%;
          flex-shrink: 0;

          .search-type-text {
            width: auto;
            height: 20px;
            overflow-wrap: break-word;
            color: rgba(0, 0, 0, 0.65);
            font-size: var(--qt-font-size-base);
            font-weight: var(--qt-font-weight-regular);
            text-align: left;
            white-space: nowrap;
            line-height: 20px;
          }

          .dropdown-icon {
            color: #999;
            font-size: 12px;
            width: 12px;
            height: 12px;
          }

          .dropdown-menu {
            position: absolute;
            top: calc(100% + var(--qt-space-1));
            left: 0;
            background: var(--qt-surface-background);
            border: 1px solid #e0e0e0;
            border-radius: var(--qt-radius-small);
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
            z-index: 9999;
            min-width: 180px;
            max-height: 300px;
            overflow-y: auto;

            .dropdown-item {
              padding: var(--qt-space-1) var(--qt-space-4);
              font-size: var(--qt-font-size-base);
              color: var(--qt-text-primary);
              cursor: pointer;
              transition: background 0.2s;
              display: flex;
              align-items: center;
              gap: var(--qt-space-2);

              &:hover {
                background: #f5f7fa;
              }

              &.active {
                color: var(--qt-primary);
              }

              .check-icon {
                font-size: var(--qt-font-size-base);
                flex-shrink: 0;
              }
            }
          }
        }

        .search-divider {
          width: 1px;
          height: 29px;
          background: #e0e0e0;
          margin: 0 17px;
          flex-shrink: 0;
        }

        .search-input {
          height: 100%;
          border: none;
          outline: none;
          background: transparent;
          color: rgba(0, 0, 0, 0.65);
          font-size: var(--qt-font-size-base);
          font-weight: var(--qt-font-weight-regular);
          line-height: 20px;
          margin: 0 0 0 19px;
          flex: 1;
          padding: 0;

          &::placeholder {
            color: rgba(0, 0, 0, 0.45);
          }
        }

        .search-button {
          display: flex;
          flex-direction: row;
          box-shadow: 0px 2px 4px 0px rgba(48, 113, 239, 0.3);
          background-color: var(--qt-primary);
          border-radius: var(--qt-radius-small);
          width: 86px;
          height: 28px;
          margin: 0 7px 0 auto;
          align-items: center;
          justify-content: center;
          gap: 5px;
          flex-shrink: 0;
          cursor: pointer;

          .search-btn-icon {
            width: 12px;
            height: 12px;
            color: var(--qt-text-inverse);
          }

          .search-btn-text {
            height: 20px;
            overflow-wrap: break-word;
            color: var(--qt-text-inverse);
            font-size: var(--qt-font-size-base);
            font-family: PingFangSC, PingFang SC;
            font-weight: var(--qt-font-weight-medium);
            text-align: left;
            white-space: nowrap;
            line-height: 20px;
          }
        }
      }

      .hot-search-wrapper {
        display: flex;
        flex-direction: row;
        align-items: center;
        flex-wrap: wrap;
        gap: var(--qt-space-3);

        .hot-search-label {
          height: 17px;
          overflow-wrap: break-word;
          color: var(--qt-text-regular);
          font-size: 12px;
          font-family: PingFangSC, PingFang SC;
          font-weight: var(--qt-font-weight-medium);
          text-align: left;
          white-space: nowrap;
          line-height: 17px;
          flex-shrink: 0;
        }

        .hot-search-tag {
          display: flex;
          flex-direction: column;
          background-color: rgba(var(--qt-primary-rgb), 0.08);
          border-radius: var(--qt-radius-small);
          height: 24px;
          width: auto;
          flex-shrink: 0;
          padding: 0 var(--qt-space-3);
          cursor: pointer;

          .hot-search-text {
            height: 17px;
            overflow-wrap: break-word;
            color: var(--qt-primary);
            font-size: 12px;
            font-family: PingFangSC, PingFang SC;
            font-weight: var(--qt-font-weight-medium);
            text-align: left;
            white-space: nowrap;
            line-height: 17px;
            margin: var(--qt-space-1) 0 0 0;
          }
        }
      }
    }
  }
}

@media (min-width: 1400px) {
  .header-container {
    .header-content {
      padding-right: 204px;
    }
  }
}

@media (max-width: 1400px) {
  .header-container {
    padding: 31px 24px;

    .header-content {
      padding-right: 150px;
    }
  }
}

@media (max-width: 1200px) {
  .header-container {
    padding: 31px var(--qt-space-5);

    .header-content {
      padding-right: 100px;
    }
  }

  .header-content {
    gap: 24px;
  }
}

@media (max-width: 960px) {
  .header-container {
    padding: var(--qt-space-5) var(--qt-space-4);
  }

  .header-content {
    flex-direction: column;
    gap: var(--qt-space-4);
    flex-wrap: wrap;
    padding-right: 0 !important;

    .header-left {
      width: 100%;
      align-items: center;
      text-align: center;
      flex: none;
      min-width: auto;
      gap: var(--qt-space-4);

      .header-text {
        text-align: center;
        width: 100%;
        min-width: 0;

        .header-title {
          font-size: 20px;
          white-space: normal;
          height: auto;
          overflow: visible;
          text-overflow: unset;
        }

        .header-desc {
          font-size: var(--qt-font-size-base);
          white-space: normal;
          overflow: visible;
          text-overflow: unset;
          height: auto;
          margin-top: var(--qt-space-2);
        }
      }

      .features-wrapper {
        justify-content: center;
        gap: var(--qt-space-4) !important;
        flex-wrap: wrap;

        .feature-item {
          margin-left: 0;
          min-width: 180px;
        }
      }
    }

    .header-right {
      width: 100%;
      max-width: 100%;
      min-width: auto;
      align-items: center;
      flex: none;
      gap: var(--qt-space-2);

      .hot-search-wrapper {
        justify-content: center;
      }
    }
  }
}

@media (max-width: 768px) {
  .header-container {
    padding: var(--qt-space-4) 4% var(--qt-space-4) var(--qt-space-4);
  }

  .header-content {
    gap: var(--qt-space-3);

    .header-left {
      gap: var(--qt-space-3);

      .header-text {
        .header-title {
          font-size: 18px;
          white-space: normal;
          height: auto;
          overflow: visible;
          text-overflow: unset;
        }

        .header-desc {
          font-size: 13px;
          white-space: normal;
          overflow: visible;
          text-overflow: unset;
          height: auto;
          margin-top: 6px;
        }
      }

      .features-wrapper {
        gap: var(--qt-space-3) !important;
        flex-wrap: wrap;

        .feature-item {
          margin-left: 0;
          min-width: 160px;
        }
      }
    }

    .header-right {
      .search-box {
        overflow: visible !important;

        .search-type-selector {
          padding: 0 10px;
        }

        .search-divider {
          margin: 0 var(--qt-space-2);
        }

        .search-input {
          margin: 0 0 0 var(--qt-space-2);
        }

        .search-button {
          width: 70px;
          margin: 0 5px 0 auto;
        }
      }
    }
  }
}

@media (max-width: 576px) {
  .header-container {
    padding: var(--qt-space-3) 4% var(--qt-space-3) var(--qt-space-3);
  }

  .header-content {
    gap: 10px;

    .header-left {
      gap: 10px;

      .header-text {
        .header-title {
          font-size: 16px;
        }

        .header-desc {
          font-size: 12px;
          margin-top: var(--qt-space-1);
        }
      }

      .features-wrapper {
        gap: var(--qt-space-2) !important;
        flex-direction: row;
        flex-wrap: wrap;
        justify-content: center;

        .feature-item {
          margin-left: 0;
          min-width: 150px;
        }
      }
    }

    .header-right {
      .search-box {
        .search-button {
          .search-btn-text {
            display: none;
          }
        }
      }
    }
  }
}

@media (max-width: 400px) {
  .header-container {
    padding: 10px 4% 10px var(--qt-space-2);
  }

  .header-content {
    gap: var(--qt-space-2);

    .header-left {
      gap: var(--qt-space-2);

      .header-text {
        .header-title {
          font-size: 15px;
        }

        .header-desc {
          font-size: 11px;
          margin-top: 3px;
        }
      }

      .features-wrapper {
        gap: 6px !important;
        flex-wrap: wrap;

        .feature-item {
          margin-left: 0;
          min-width: 140px;
        }
      }
    }

    .header-right {
      .search-box {
        .search-type-selector {
          padding: 0 6px;

          .search-type-text {
            font-size: 12px;
          }
        }

        .search-divider {
          margin: 0 var(--qt-space-1);
        }

        .search-input {
          margin: 0 0 0 var(--qt-space-1);
          font-size: 13px;
        }

        .search-button {
          width: 50px;
          margin: 0 3px 0 auto;
        }
      }
    }
  }
}
</style>
