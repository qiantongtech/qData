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

<!--
  Copyright © 2025-present Jiangsu Qiantong Technology Co., Ltd.

  QtTagGroup Component Notes:
  This component is used to display tag groups. It supports automatic
  collapsing and shows the full content in a tooltip.
  It is commonly used for data source lists, tag lists, and similar cases.

  Usage Examples:
  1. Basic usage (string array):
     <QtTagGroup :items="['tag1', 'tag2', 'tag3']" />

  2. Object array (auto-mapped fields):
     Field mapping: label/DATASOURCE_NAME/name, datasourceType/DATASOURCE_TYPE/type
     <QtTagGroup :items="[{ name: 'MySQL', type: 'MYSQL' }, { name: 'Oracle', type: 'ORACLE' }]" />

  3. Custom maximum display count:
     <QtTagGroup :items="items" :max-count="3" />

  4. Force data source style:
     <QtTagGroup :items="['MySQL', 'Oracle']" is-datasource />

  5. Horizontal alignment (left / center / right, default left):
     <QtTagGroup :items="['MySQL', 'Oracle']" align="center" />
-->

<template>
  <div
    ref="rootRef"
    class="qt-tag-group"
    :class="[{ 'is-block': type !== 'none' }]"
    :style="rootStyle"
    v-if="items && items.length"
  >
    <el-tooltip
      v-if="overflow > 0"
      placement="top"
      effect="light"
      popper-class="qt-tag-group-popper"
    >
      <template #content>
        <div class="tooltip-content">
          <qt-dict-tag
            v-for="(item, idx) in items"
            :key="'full-' + idx"
            :options="[getItemProps(item)]"
            :value="getItemProps(item).value"
          />
        </div>
      </template>
      <div
        class="tag-container"
        :class="[size, { 'is-clamped': type !== 'none' }]"
        :style="[containerStyle, alignStyle]"
        ref="containerRef"
      >
        <qt-dict-tag
          v-for="(item, idx) in displayItems"
          :key="idx"
          :options="[item]"
          :value="item.value"
          :size="size"
          class="qt-tag-item"
        />
        <el-tag
          v-if="overflow > 0"
          :size="size"
          :type="moreTagType"
          class="more"
        >
          +{{ overflow }}
        </el-tag>
      </div>
    </el-tooltip>
    <div
      v-else
      class="tag-container"
      :class="[size]"
      :style="alignStyle"
      ref="containerRef"
    >
      <qt-dict-tag
        v-for="(item, idx) in displayItems"
        :key="idx"
        :options="[item]"
        :value="item.value"
        :size="size"
        class="qt-tag-item"
      />
    </div>

    <!-- 隐藏的 +N 宽度测量元素, 保证折叠时 +N 不会换行 -->
    <span ref="moreMeasureRef" class="more-measure" aria-hidden="true">
      <el-tag :size="size" :type="moreTagType">+{{ items.length }}</el-tag>
    </span>
  </div>
  <span v-else class="empty-placeholder">-</span>
</template>

<script setup name="QtTagGroup">
import {
  computed,
  ref,
  onMounted,
  onBeforeUnmount,
  watch,
  nextTick,
} from "vue";

const props = defineProps({
  /** Tag data array (can be a string array or object array) */
  items: { type: Array, default: () => [] },
  /** Maximum display quantity (only takes effect when type is 'none') */
  maxCount: { type: Number, default: 2 },
  /**
   * Display type:
   * - 'none': use maxCount logic
   * - 'single': automatically display one line
   * - 'double': automatically display two lines
   */
  type: { type: String, default: "single" },
  /** Whether to force data source mode */
  isDatasource: { type: Boolean, default: false },
  /** Tag size: large / default / small */
  size: { type: String, default: "default" },
  /** Tag alignment: left / center / right */
  align: { type: String, default: "left" },
});

const containerRef = ref(null);
const rootRef = ref(null);
const moreMeasureRef = ref(null);
const visibleCount = ref(props.items.length);

// Determine whether the entire group is in data source mode
const isDatasourceGroup = computed(() => {
  if (props.isDatasource) return true;
  // If any item in items contains a data source-specific field, it is considered a data source group
  return props.items.some(
    (item) =>
      typeof item === "object" && (item.datasourceType || item.DATASOURCE_TYPE)
  );
});

// Calculate the actual displayed items
const displayItems = computed(() => {
  const items =
    props.type === "none"
      ? props.items.slice(0, props.maxCount)
      : props.items.slice(0, visibleCount.value);

  return items.map((item) => getItemProps(item));
});

// Count the number of items not shown
const overflow = computed(() => {
  if (props.type === "none") {
    return Math.max(0, props.items.length - props.maxCount);
  }
  return Math.max(0, props.items.length - visibleCount.value);
});

// +N 标签类型与前面的标签保持一致
const moreTagType = computed(() => {
  const tagType = displayItems.value[0]?.elTagType;
  if (tagType && tagType !== "default") return tagType;
  return isDatasourceGroup.value ? "primary" : "info";
});

// Container style, used to control the number of rows
const containerStyle = computed(() => {
  if (props.type === "none") return {};
  // Increase estimated row height to ensure small pixel differences don't cause clipping
  const rowHeight = props.size === "small" ? 32 : 44;
  const maxRows = props.type === "double" ? 2 : 1;
  return {
    maxHeight: `${rowHeight * maxRows}px`,
    overflow: "hidden",
  };
});

// Horizontal alignment of tags inside the container
const alignStyle = computed(() => {
  const justifyContent =
    props.align === "center"
      ? "center"
      : props.align === "right"
        ? "flex-end"
        : "flex-start";
  return { justifyContent };
});

// Fill the cell width when alignment is not left (e.g. type="none" keeps inline-block)
const rootStyle = computed(() =>
  props.align === "left" ? {} : { display: "block", width: "100%" }
);

/**
 * 计算可见数量时的标签间距, 对应 .tag-container 的 gap
 */
const TAG_GAP = 6;

/**
 * 按宽度模拟换行, 返回占用的行数
 */
const countLines = (widths, containerWidth, extraWidth = 0) => {
  const allWidths = extraWidth > 0 ? [...widths, extraWidth] : widths;
  let lines = 1;
  let used = 0;
  allWidths.forEach((width) => {
    if (used === 0) {
      used = width;
      return;
    }
    if (used + TAG_GAP + width <= containerWidth) {
      used += TAG_GAP + width;
      return;
    }
    lines += 1;
    used = width;
  });
  return lines;
};

/**
 * Calculate visible quantity under auto-collapse
 */
const calculateVisibleCount = () => {
  if (props.type === "none" || !containerRef.value) return;

  // 1. Display all items first for measurement (measure offsetTop in hidden state)
  visibleCount.value = props.items.length;

  nextTick(() => {
    if (!containerRef.value) return;
    const container = containerRef.value;
    const tags = Array.from(container.querySelectorAll(".qt-tag-item"));
    if (tags.length === 0 || tags[0].offsetHeight === 0) return;

    const total = tags.length;
    const containerWidth = container.getBoundingClientRect().width;
    if (!containerWidth) return;

    const widths = tags.map((tag) => tag.getBoundingClientRect().width);
    const maxRows = props.type === "double" ? 2 : 1;
    // +N 标签实际渲染带有 margin-left: 2px
    const moreWidth = moreMeasureRef.value
      ? moreMeasureRef.value.getBoundingClientRect().width + 2
      : 40;
    // 容器宽度与标签宽度来自同一次布局, 相加存在亚像素误差, 用 0.5px 容差避免"刚好放得下"被误判为放不下
    const availableWidth = containerWidth + 0.5;

    // 全部标签能放下则直接全量展示
    if (countLines(widths, availableWidth) <= maxRows) {
      visibleCount.value = total;
      return;
    }

    // 折叠时按 "可见标签 + +N" 一起计算行数, 保证 +N 始终在同一行
    let count = total - 1;
    while (
      count > 0 &&
      countLines(widths.slice(0, count), availableWidth, moreWidth) > maxRows
    ) {
      count -= 1;
    }
    visibleCount.value = count;
  });
};

let resizeObserver = null;
let observedElement = null;

// 始终监听宽度稳定的根节点, 避免折叠态切换导致监听元素被卸载而失去响应
const observeRoot = () => {
  const element = rootRef.value;
  if (!element || observedElement === element) return;
  if (resizeObserver) resizeObserver.disconnect();
  resizeObserver = new ResizeObserver(() => {
    calculateVisibleCount();
  });
  resizeObserver.observe(element);
  observedElement = element;
};

onMounted(() => {
  if (props.type !== "none") {
    observeRoot();
    calculateVisibleCount();
  }
});

onBeforeUnmount(() => {
  if (resizeObserver) {
    resizeObserver.disconnect();
    resizeObserver = null;
    observedElement = null;
  }
});

watch(
  () => props.items,
  () => {
    if (props.type === "none") return;
    // 数据变化时根节点可能刚创建, 需等渲染完成后再监听与测量
    nextTick(() => {
      observeRoot();
      calculateVisibleCount();
    });
  },
  { deep: true }
);

watch(
  () => props.type,
  (newVal) => {
    if (newVal !== "none") {
      nextTick(() => {
        observeRoot();
        calculateVisibleCount();
      });
    } else if (resizeObserver) {
      resizeObserver.disconnect();
      resizeObserver = null;
      observedElement = null;
    }
  }
);

/**
 * Conversion item properties
 * Supports multiple field formats: DATASOURCE_NAME, label, name, DATASOURCE_TYPE, datasourceType, type, etc.
 */
const getItemProps = (item) => {
  if (typeof item === "string") {
    return { label: item, value: item, elTagType: "primary" };
  }
  const label = item.label || item.DATASOURCE_NAME || item.name || "";
  return {
    ...item,
    label,
    value: item.value || label,
    // If it is data source mode and no type is specified, primary is used by default (aligned with the blue label of DictTag)
    elTagType:
      item.elTagType ||
      item.tagType ||
      item.tag_type ||
      item.type ||
      (props.isDatasource || !!(item.DATASOURCE_TYPE || item.datasourceType)
        ? "primary"
        : ""),
    elTagClass: item.elTagClass || item.tagClass || item.class || "",
    datasourceType:
      item.datasourceType ||
      item.DATASOURCE_TYPE ||
      item.type ||
      item.dbType ||
      "",
  };
};
</script>

<style lang="scss" scoped>
.qt-tag-group {
  display: inline-block;
  vertical-align: middle;
  &.is-block {
    display: block;
    width: 100%;
  }
}

.tag-container {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;
  width: 100%;
}

.empty-placeholder {
  color: #999;
}

.more {
  cursor: pointer;
  margin-left: 2px;
}

// 隐藏的 +N 宽度测量元素, 仅用于测量, 不参与布局
.more-measure {
  position: absolute;
  visibility: hidden;
  pointer-events: none;
  white-space: nowrap;
}

/* Truncate with ellipsis when the label is wider than the container */
.qt-tag-item {
  max-width: 100%;
  min-width: 0;

  :deep(.el-tag) {
    max-width: 100%;
    min-width: 0;
  }

  :deep(.el-tag__content) {
    min-width: 0;
  }

  :deep(.el-tag__content > span) {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}
</style>

<style lang="scss">
.qt-tag-group-popper {
  background-color: var(--qt-surface-background) !important;
  padding: var(--qt-space-2) !important;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1) !important;
  border: 1px solid var(--qt-element-fixed-table-border) !important;

  .el-popper__arrow::before {
    background-color: var(--qt-surface-background) !important;
    border: 1px solid var(--qt-element-fixed-table-border) !important;
  }

  .tooltip-content {
    display: flex;
    flex-wrap: wrap;
    gap: var(--qt-space-2);
    max-width: 400px;
  }
}
</style>
