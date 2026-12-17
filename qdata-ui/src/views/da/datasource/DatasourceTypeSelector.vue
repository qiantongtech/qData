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
  <div class="ds-step">
    <div class="ds-step__tip">
      第一步：请选择要接入的数据连接类型，您可以通过左侧分类浏览或在搜索框中输入关键词快速查找。
    </div>
    <div class="ds-selector">
      <div class="ds-selector__sidebar">
        <div class="category-list">
          <div
            class="category-item"
            :class="{ 'category-item--active': activeCategory === 'all' }"
            @mouseenter="handleCategoryMouseEnter('all')"
            @mouseleave="handleCategoryMouseLeave('all')"
            @click="handleCategoryClick('all')"
          >
            <img
              :src="
                getThemeCategoryIcon(
                  'all.svg',
                  activeCategory === 'all' || hoveredCategory === 'all'
                )
              "
              alt="全部"
              class="category-item__icon"
            />
            <span class="category-item__label">全部</span>
            <span class="category-item__count">({{ totalDatasourceCount }})</span>
          </div>

          <div
            v-for="cat in visibleCategories"
            :key="cat.key"
            class="category-item"
            :class="{ 'category-item--active': activeCategory === cat.key }"
            @mouseenter="handleCategoryMouseEnter(cat.key)"
            @mouseleave="handleCategoryMouseLeave(cat.key)"
            @click="handleCategoryClick(cat.key)"
          >
            <img
              :src="
                getThemeCategoryIcon(
                  cat.icon,
                  activeCategory === cat.key || hoveredCategory === cat.key
                )
              "
              :alt="cat.label"
              class="category-item__icon"
            />
            <span class="category-item__label">{{ cat.label }}</span>
            <span class="category-item__count">
              ({{ getDatasourceTypesByCategory(cat.key).length }})
            </span>
          </div>
          <div v-if="visibleCategories.length === 0" class="ds-empty">
            暂无数据库分类
          </div>
        </div>
      </div>
      <div ref="rightPanelRef" class="ds-selector__main">
        <!-- 搜索框固定渲染，避免筛选结果变化时被销毁并丢失焦点 -->
        <div class="ds-search">
          <el-input
            v-model="datasourceSearchKeyword"
            placeholder="搜索数据源类型，如 MySQL、Oracle"
            clearable
            class="ds-search__input"
            :prefix-icon="Search"
          />
        </div>
        <div
          v-for="cat in rightVisibleCategories"
          :key="cat.key"
          class="category-group"
        >
          <div :id="`category-${cat.key}`" class="category-group__header">
            <span class="category-group__title">{{ cat.label }}</span>
          </div>
          <div class="ds-grid">
            <div
              v-for="item in getDatasourceTypesByCategory(cat.key)"
              :key="item.key"
              class="ds-card"
              :class="{ 'ds-card--selected': modelValue === item.value }"
              @click="handleSelectDatasourceType(item)"
            >
              <div class="ds-card__check" v-if="modelValue === item.value">
                <el-icon><CircleCheckFilled /></el-icon>
              </div>
              <div class="ds-card__header">
                <div class="ds-card__icon">
                  <img :src="getDatasourceIcon(item.value)" :alt="item.label" />
                </div>
                <div class="ds-card__title">{{ item.label }}</div>
              </div>
              <div class="ds-card__desc">{{ item.description }}</div>
            </div>
          </div>
        </div>
        <div
          v-if="rightVisibleCategories.length === 0"
          class="ds-empty ds-empty--large"
        >
          暂无数据连接类型
        </div>
      </div>
    </div>
    <div class="ds-step__footer">
      共 {{ totalDatasourceCount }} 种数据连接类型
    </div>
  </div>
</template>

<script setup name="DatasourceTypeSelector">
import { computed, ref, watch, onMounted, onUnmounted, nextTick } from "vue";
import { Search, CircleCheckFilled } from "@element-plus/icons-vue";
import {
  getDatasourceTypeSelectorCategories,
  getDatasourceTypeSelectorTypes,
} from "@/components/QtDatasource/typeOptions";
import { getDatasourceIcon } from "@/utils/datasource";
import iconAll from "@/assets/common/icons/data-source-category/all.svg";
import iconBigdata from "@/assets/common/icons/data-source-category/bigdata.svg";
import iconEngine from "@/assets/common/icons/data-source-category/engine.svg";
import iconFile from "@/assets/common/icons/data-source-category/file.svg";
import iconMq from "@/assets/common/icons/data-source-category/mq.svg";
import iconNoSql from "@/assets/common/icons/data-source-category/no_sql.svg";
import iconRelational from "@/assets/common/icons/data-source-category/relational.svg";
import iconSemiStructured from "@/assets/common/icons/data-source-category/semi_structured.svg";
import iconTdengine from "@/assets/common/icons/data-source-category/tdengine.svg";
import iconVector from "@/assets/common/icons/data-source-category/vector.svg";
import iconAllActive from "@/assets/common/icons/data-source-category/active/all.svg";
import iconBigdataActive from "@/assets/common/icons/data-source-category/active/bigdata.svg";
import iconEngineActive from "@/assets/common/icons/data-source-category/active/engine.svg";
import iconFileActive from "@/assets/common/icons/data-source-category/active/file.svg";
import iconMqActive from "@/assets/common/icons/data-source-category/active/mq.svg";
import iconNoSqlActive from "@/assets/common/icons/data-source-category/active/no_sql.svg";
import iconRelationalActive from "@/assets/common/icons/data-source-category/active/relational.svg";
import iconSemiStructuredActive from "@/assets/common/icons/data-source-category/active/semi_structured.svg";
import iconTdengineActive from "@/assets/common/icons/data-source-category/active/tdengine.svg";
import iconVectorActive from "@/assets/common/icons/data-source-category/active/vector.svg";

const CATEGORY_ICONS = {
  all: { normal: iconAll, active: iconAllActive },
  bigdata: { normal: iconBigdata, active: iconBigdataActive },
  engine: { normal: iconEngine, active: iconEngineActive },
  file: { normal: iconFile, active: iconFileActive },
  mq: { normal: iconMq, active: iconMqActive },
  no_sql: { normal: iconNoSql, active: iconNoSqlActive },
  relational: { normal: iconRelational, active: iconRelationalActive },
  semi_structured: { normal: iconSemiStructured, active: iconSemiStructuredActive },
  tdengine: { normal: iconTdengine, active: iconTdengineActive },
  vector: { normal: iconVector, active: iconVectorActive },
};

const hoveredCategory = ref(null);
const getThemeCategoryIcon = (iconPath, highlighted = false) => {
  const fileName = String(iconPath || "").split("/").pop();
  const name = fileName.replace(/\.svg$/i, "");
  const entry = CATEGORY_ICONS[name];
  if (!entry) return "";
  return highlighted ? entry.active : entry.normal;
};
const handleCategoryMouseEnter = (categoryKey) => {
  hoveredCategory.value = categoryKey;
};
const handleCategoryMouseLeave = (categoryKey) => {
  if (hoveredCategory.value === categoryKey) hoveredCategory.value = null;
};

const props = defineProps({
  modelValue: {
    type: String,
    default: "",
  },
});

const emit = defineEmits(["update:modelValue"]);

const DATASOURCE_FLAG = "datasource";

// 搜索相关状态
const categorySearchKeyword = ref("");
const datasourceSearchKeyword = ref("");

// 选中与激活状态
const activeCategory = ref("all");
const isUserSelecting = ref(false); // 标记是否为用户主动点击选择，避免触发额外的滚动逻辑

// DOM 引用与控制标志
const rightPanelRef = ref(null);
const isClickScrolling = ref(false); // 标记是否正在通过点击侧边栏进行平滑滚动
const isInitializing = ref(true); // 标记是否处于初始化阶段

// 获取所有可选的数据源类型（带有缓存机制）
const selectableDatasourceTypes = computed(() =>
  getDatasourceTypeSelectorTypes({ flag: DATASOURCE_FLAG })
);

// 过滤掉被禁用的数据源类型
const enabledDatasourceTypes = computed(() =>
  selectableDatasourceTypes.value.filter((item) => !item.disabled)
);

// 数据源总数
const totalDatasourceCount = computed(
  () => enabledDatasourceTypes.value.length
);

// 根据搜索关键字过滤数据源类型
const filteredDatasourceTypes = computed(() => {
  const keyword = datasourceSearchKeyword.value?.toLowerCase();
  if (!keyword) return enabledDatasourceTypes.value;

  return enabledDatasourceTypes.value.filter(
    (item) =>
      item.label.toLowerCase().includes(keyword) ||
      item.key.toLowerCase().includes(keyword)
  );
});

// 将过滤后的数据源按分类分组，使用 Map 提升查找性能 (O(1))
const datasourceTypesByCategory = computed(() => {
  const map = new Map();
  filteredDatasourceTypes.value.forEach((item) => {
    if (!map.has(item.category)) {
      map.set(item.category, []);
    }
    map.get(item.category).push(item);
  });
  return map;
});

// 获取指定分类下的所有数据源
function getDatasourceTypesByCategory(categoryKey) {
  return datasourceTypesByCategory.value.get(categoryKey) || [];
}

// 获取所有分类，并根据分类搜索关键字进行过滤
const visibleCategories = computed(() => {
  let categories = getDatasourceTypeSelectorCategories(
    selectableDatasourceTypes.value
  );
  const keyword = categorySearchKeyword.value?.toLowerCase();

  if (keyword) {
    categories = categories.filter(
      (cat) =>
        cat.label.toLowerCase().includes(keyword) ||
        cat.key.toLowerCase().includes(keyword)
    );
  }
  return categories;
});

// 右侧面板实际可见的分类（隐藏没有匹配数据源的空分类）
const rightVisibleCategories = computed(() => {
  if (!datasourceSearchKeyword.value) return visibleCategories.value;

  return visibleCategories.value.filter(
    (cat) => (datasourceTypesByCategory.value.get(cat.key)?.length || 0) > 0
  );
});

// 点击左侧分类，平滑滚动右侧面板至对应区域
function handleCategoryClick(category) {
  activeCategory.value = category;
  categorySearchKeyword.value = "";
  datasourceSearchKeyword.value = "";

  isClickScrolling.value = true;
  const targetElement = document.getElementById(`category-${category}`);

  if (targetElement) {
    targetElement.scrollIntoView({ behavior: "smooth", block: "start" });
  } else if (category === "all" && rightPanelRef.value) {
    rightPanelRef.value.scrollTop = 0;
  }

  // 等待平滑滚动完成后解除锁定
  setTimeout(() => {
    isClickScrolling.value = false;
  }, 500);
}

// 选择具体的数据源类型
function handleSelectDatasourceType(item) {
  activeCategory.value = item.category;
  isUserSelecting.value = true;
  emit("update:modelValue", item.value);

  // 在下一个 DOM 更新周期结束后重置标记
  nextTick(() => {
    isUserSelecting.value = false;
  });
}

let observer = null;
let scrollTicking = false;

// 计算当前滚动位置下，最上方可见的分类
function performScrollCheck() {
  if (!rightPanelRef.value || rightVisibleCategories.value.length === 0) return;

  const { scrollTop, clientHeight, scrollHeight } = rightPanelRef.value;

  // 触顶判断
  if (scrollTop < 50) {
    activeCategory.value = "all";
    return;
  }

  // 触底判断 (容差 2px)
  if (Math.ceil(scrollTop + clientHeight) >= scrollHeight - 2) {
    const lastCategory =
      rightVisibleCategories.value[rightVisibleCategories.value.length - 1];
    if (lastCategory) {
      activeCategory.value = lastCategory.key;
      return;
    }
  }

  // 基于元素的边界框 (BoundingClientRect) 计算最上方可见的分类
  const containerRect = rightPanelRef.value.getBoundingClientRect();
  let topmostVisibleCategory = rightVisibleCategories.value[0].key;
  let topmostPosition = Infinity;

  for (const cat of rightVisibleCategories.value) {
    const element = document.getElementById(`category-${cat.key}`);
    if (element) {
      const rect = element.getBoundingClientRect();
      // 判断元素是否在容器的可视区域内
      if (rect.bottom > containerRect.top && rect.top < containerRect.bottom) {
        if (rect.top < topmostPosition) {
          topmostPosition = rect.top;
          topmostVisibleCategory = cat.key;
        }
      }
    }
  }

  activeCategory.value = topmostVisibleCategory;
}

// 处理容器滚动事件，使用 requestAnimationFrame 进行节流优化
function handleScroll() {
  if (!rightPanelRef.value || isClickScrolling.value) return;

  if (!scrollTicking) {
    window.requestAnimationFrame(() => {
      performScrollCheck();
      scrollTicking = false;
    });
    scrollTicking = true;
  }
}

// 初始化交叉观察器，用于监听分类标题是否进入可视区域
function initIntersectionObserver() {
  if (!rightPanelRef.value) return;

  observer = new IntersectionObserver(
    (entries) => {
      // 若当前是点击触发的滚动或仍在初始化阶段，则忽略交叉事件
      if (isClickScrolling.value || isInitializing.value) return;

      const { scrollTop, clientHeight, scrollHeight } = rightPanelRef.value;

      // 处理触顶情况
      if (scrollTop < 50 && rightVisibleCategories.value.length > 0) {
        activeCategory.value = "all";
        return;
      }

      // 处理触底情况
      if (
        rightVisibleCategories.value.length > 0 &&
        Math.ceil(scrollTop + clientHeight) >= scrollHeight - 2
      ) {
        const lastCategory =
          rightVisibleCategories.value[rightVisibleCategories.value.length - 1];
        if (lastCategory) {
          activeCategory.value = lastCategory.key;
          return;
        }
      }

      // 筛选出当前可见的分类元素，并按页面从上到下的顺序排序
      const visibleEntries = entries.filter((entry) => entry.isIntersecting);
      if (visibleEntries.length > 0) {
        visibleEntries.sort((a, b) => a.target.offsetTop - b.target.offsetTop);
        const categoryKey = visibleEntries[0].target.id.replace(
          "category-",
          ""
        );
        activeCategory.value = categoryKey;
      }
    },
    {
      root: rightPanelRef.value,
      threshold: 0.5, // 元素可见度达到 50% 时触发
      rootMargin: "-10% 0% -40% 0%", // 缩小观察区域，使其更聚焦于容器中上部
    }
  );

  // 观察所有右侧可见分类的标题元素
  rightVisibleCategories.value.forEach((cat) => {
    const element = document.getElementById(`category-${cat.key}`);
    if (element) {
      observer.observe(element);
    }
  });
}

// 重新初始化交叉观察器 (常用于搜索后分类列表发生变化)
function reinitObserver() {
  if (observer) {
    observer.disconnect();
  }
  nextTick(() => {
    initIntersectionObserver();
  });
}

// 监听 v-model 的值，用于外部传入初始值或外部修改时同步内部状态
watch(
  () => props.modelValue,
  (newValue) => {
    if (isUserSelecting.value) return;

    if (newValue) {
      const type = selectableDatasourceTypes.value.find(
        (t) => t.value === newValue
      );
      if (type) {
        activeCategory.value = type.category;
        isClickScrolling.value = true;

        const targetElement = document.getElementById(
          `category-${type.category}`
        );
        if (targetElement) {
          targetElement.scrollIntoView({ behavior: "smooth", block: "start" });
        }

        setTimeout(() => {
          isClickScrolling.value = false;
        }, 500);
      }
    } else {
      activeCategory.value = "all";
      categorySearchKeyword.value = "";
      datasourceSearchKeyword.value = "";
      if (rightPanelRef.value) {
        rightPanelRef.value.scrollTop = 0;
      }
    }
  },
  { immediate: true }
);

// 搜索关键字变化时重新计算交叉观察器
watch([categorySearchKeyword, datasourceSearchKeyword], () => {
  reinitObserver();
});

onMounted(() => {
  nextTick(() => {
    if (rightVisibleCategories.value.length > 0 && !props.modelValue) {
      activeCategory.value = "all";
    }

    initIntersectionObserver();

    setTimeout(() => {
      isInitializing.value = false;
    }, 100);

    if (rightPanelRef.value) {
      rightPanelRef.value.addEventListener("scroll", handleScroll, {
        passive: true,
      });
    }
  });
});

onUnmounted(() => {
  if (observer) {
    observer.disconnect();
  }
  if (rightPanelRef.value) {
    rightPanelRef.value.removeEventListener("scroll", handleScroll);
  }
});
</script>

<style lang="scss" scoped>
// ==========================================
// 样式变量
// ==========================================
$font-family-base: PingFangSC;
$font-family-medium: PingFang SC;

$color-text-main: #333333;
$color-text-title: #000000;
$color-text-secondary: rgba(0, 0, 0, 0.65);
$color-text-muted: rgba(0, 0, 0, 0.45);
$color-primary: var(--qt-primary);
$color-primary-light: rgba(var(--qt-primary-rgb), 0.06);
$color-primary-alt: var(--qt-primary);

$border-light: rgba(232, 232, 232, 0.45);
$border-base: rgba(214, 218, 225, 0.45);

// ==========================================
// 样式混入 (Mixins)
// ==========================================
@mixin text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@mixin flex-center {
  display: flex;
  align-items: center;
  justify-content: center;
}

@mixin font-style($size, $color, $weight: 400, $lh: normal) {
  font-family: if($weight == 500, $font-family-medium, $font-family-base);
  font-size: $size;
  font-weight: $weight;
  color: $color;
  line-height: $lh;
}

.ds-step {
  font-family: $font-family-base;

  &__tip {
    @include font-style(14px, $color-text-secondary, 400, 18px);
    margin: 0px auto var(--qt-space-4);
  }

  &__footer {
    @include font-style(14px, $color-text-muted, 400, 18px);
    margin: var(--qt-space-4) auto 0;
  }
}

.ds-selector {
  display: flex;
  width: 100%;
  height: 496px;
  margin: 0 auto;
  border-radius: var(--qt-radius-small);
  overflow: hidden;
  border: 1px solid $border-light;

  &__sidebar {
    width: 308px;
    background-color: var(--qt-surface-background);
    display: flex;
    flex-direction: column;
    overflow-y: auto;
    scrollbar-width: thin;
    -ms-overflow-style: none;
  }

  &__main {
    position: relative;
    flex: 1;
    padding: var(--qt-space-5);
    border-left: 1px solid $border-base;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
  }
}

.category-list {
  flex: 1;
  padding: var(--qt-space-5) var(--qt-space-5) 0;
}

.category-item {
  display: flex;
  align-items: center;
  width: 268px;
  height: 40px;
  margin-bottom: 6px;
  padding: 0 10px 0 var(--qt-space-5);
  border-radius: var(--qt-radius-small);
  cursor: pointer;
  @include font-style(14px, $color-text-main, 400, 20px);
  transition: all 0.2s;
  @include text-ellipsis;

  &__label {
    flex: 1;
    margin-right: var(--qt-space-2);
    min-width: 0;
    @include text-ellipsis;
  }

  &__icon {
    margin-right: var(--qt-space-3);
    width: 18px;
    height: 18px;
    flex-shrink: 0;
    object-fit: contain;
  }

  &__count {
    @include font-style(14px, $color-text-muted, 400, 20px);
    flex-shrink: 0;
  }

  &:hover {
    background: $color-primary-light;
    color: $color-primary;
  }

  &--active {
    background: $color-primary-light;
    color: $color-primary;
    font-family: $font-family-medium;
    font-weight: var(--qt-font-weight-medium);
  }
}

.ds-empty {
  @include flex-center;
  height: 100px;
  color: var(--el-text-color-secondary);
  font-size: var(--qt-font-size-base);

  &--large {
    height: 200px;
  }
}

.ds-search {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 1;
  margin-bottom: 0;
  flex-shrink: 0;
  display: flex;
  justify-content: flex-end;

  &__input {
    width: 300px;

    :deep(.el-input__wrapper) {
      height: var(--qt-control-height);
      border-radius: var(--qt-radius-small);
      box-shadow: 0 0 0 1px rgba(214, 218, 225, 1) inset;
    }

    :deep(.el-input__inner) {
      font-size: var(--qt-font-size-base);
      line-height: 22px;
    }
  }
}

.category-group {
  margin-bottom: 24px;

  &:last-child {
    margin-bottom: 0;
  }

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: var(--qt-space-4);
    min-height: 22px;
    margin: 6px 320px 24px 0;
    @include font-style(16px, $color-text-main, 500, 22px);
  }

  &__title {
    flex: 1;
    text-align: left;
  }
}

.ds-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--qt-space-5);
}

.ds-card {
  position: relative;
  display: grid;
  grid-template-columns: 36px minmax(0, 1fr);
  grid-template-rows: 20px 37px;
  column-gap: 14px;
  row-gap: var(--qt-space-1);
  width: 100%;
  height: 86px;
  padding: 13px 15px var(--qt-space-3);
  overflow: hidden;
  border: 1px solid $border-base;
  border-radius: var(--qt-radius-small);
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: $color-primary-alt;
    box-shadow: 0 2px 8px rgba(var(--qt-primary-rgb), 0.15);
  }

  &--selected {
    border: 1px solid $border-light;
    background-image: linear-gradient(
      180deg,
      rgba(255, 255, 255, 0) 0,
      rgba(var(--qt-primary-rgb), 0.05) 100%
    );
  }

  &__check {
    position: absolute;
    top: 12px;
    right: 11px;
    width: 14px;
    height: 14px;
    border: 4px solid $color-primary-alt;
    border-radius: 50%;
    background-color: var(--qt-surface-background);
    color: transparent;
    font-size: 0;
    line-height: 0;

    :deep(.el-icon) {
      display: none;
    }
  }

  &__header {
    display: contents;
  }

  &__icon {
    grid-row: 1 / span 2;
    align-self: center;
    width: 36px;
    height: 36px;
    font-size: 36px;
    flex-shrink: 0;
    @include flex-center;

    img {
      width: 36px !important;
      height: 36px !important;
      object-fit: contain;
    }
  }

  &__title {
    grid-column: 2;
    width: 100%;
    height: 20px;
    @include text-ellipsis;
    @include font-style(14px, $color-text-title, 400, 20px);
  }

  &__desc {
    grid-column: 2;
    width: 100%;
    height: 37px;
    @include font-style(12px, $color-text-secondary, 400, 18px);
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}
</style>
