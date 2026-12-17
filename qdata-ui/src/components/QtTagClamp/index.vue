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
    v-show="allTags.length > 0"
    ref="containerRef"
    class="tag-clamp-container"
  >
    <!-- 溢出时显示 Tooltip -->
    <el-tooltip
      v-if="overflowCount > 0"
      placement="top"
      effect="light"
      popper-class="tagclamp-popper"
    >
      <template #content>
        <div class="tooltip-content">
          <el-tag
            v-for="(tag, idx) in allTags"
            :key="'full-' + idx"
            class="tag-full"
            :size="size"
          >
            {{ tag }}
          </el-tag>
        </div>
      </template>
      <div class="tags-wrapper">
        <el-tag
          v-for="(tag, idx) in visibleTags"
          :key="'vis-' + idx"
          class="tag-item tag-original"
          :size="size"
        >
          {{ tag }}
        </el-tag>
        <el-tag class="tag-item more" :size="size">+{{ overflowCount }}</el-tag>
      </div>
    </el-tooltip>

    <!-- 没有溢出时正常显示 -->
    <div v-else class="tags-wrapper">
      <el-tag
        v-for="(tag, idx) in visibleTags"
        :key="'all-' + idx"
        class="tag-item tag-original"
        :size="size"
      >
        {{ tag }}
      </el-tag>
    </div>

    <!-- 隐藏的测量容器 -->
    <div class="tags-measure" aria-hidden="true">
      <el-tag
        v-for="(tag, idx) in allTags"
        :key="'measure-' + idx"
        class="tag-item tag-measure"
        :size="size"
      >
        {{ tag }}
      </el-tag>
      <el-tag class="tag-item more-measure" :size="size">
        +{{ Math.max(allTags.length, 1) }}
      </el-tag>
    </div>
  </div>

  <!-- 空占位放在容器外, 跟随表格单元格的文本对齐 -->
  <span v-if="allTags.length === 0" class="empty-placeholder">-</span>
</template>

<script setup name="QtTagClamp">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from "vue";

const props = defineProps({
  tags: { type: Array, default: () => [] },
  // 兼容旧属性, 当前固定为单行横向排布
  maxLines: { type: Number, default: 1 },
  size: { type: String, default: "" },
});

const allTags = computed(() => (Array.isArray(props.tags) ? props.tags : []));

const containerRef = ref(null);
const visibleCount = ref(allTags.value.length);
const overflowCount = ref(0);

const visibleTags = computed(() => allTags.value.slice(0, visibleCount.value));

let resizeObserver = null;

// 依据父容器宽度计算可完整展示的标签数, 并为末位 +N 预留宽度
function calculateTags() {
  const container = containerRef.value;
  if (!container) return;
  const width = container.clientWidth;
  // 布局未就绪时等待 ResizeObserver 触发重算
  if (!width) return;
  const measureContainer = container.querySelector(".tags-measure");
  if (!measureContainer) return;
  const tagElements = Array.from(
    measureContainer.querySelectorAll(".tag-measure")
  );
  const moreElement = measureContainer.querySelector(".more-measure");
  if (!tagElements.length) {
    visibleCount.value = 0;
    overflowCount.value = 0;
    return;
  }

  const total = tagElements.length;
  const widths = tagElements.map((el) => el.offsetWidth);
  const moreWidth = moreElement ? moreElement.offsetWidth : 35;
  // 对应 tags-wrapper 的 gap
  const gap = 5;

  let count = 0;
  let used = 0;
  for (let i = 0; i < total; i += 1) {
    const isLast = i === total - 1;
    const gapBefore = i > 0 ? gap : 0;
    // 非最后一个标签时, 需要为其后预留 +N 的宽度
    const gapBeforeMore = isLast ? 0 : gap;
    const reservedMore = isLast ? 0 : moreWidth;
    const available = width - (used + gapBefore + gapBeforeMore + reservedMore);

    // 放不下完整标签时不再展示, 直接并入 +N
    if (widths[i] > available) break;
    used += gapBefore + widths[i];
    count = i + 1;
  }

  visibleCount.value = count;
  overflowCount.value = total - count;
}

watch(
  [() => props.tags, () => props.size],
  () => nextTick(calculateTags),
  { deep: true }
);

onMounted(() => {
  nextTick(calculateTags);
  if (containerRef.value) {
    resizeObserver = new ResizeObserver(() => calculateTags());
    resizeObserver.observe(containerRef.value);
  }
});

onBeforeUnmount(() => {
  if (resizeObserver) {
    resizeObserver.disconnect();
    resizeObserver = null;
  }
});
</script>

<style scoped lang="scss">
.tag-clamp-container {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  min-width: 0;
  overflow: hidden;
}

.tags-wrapper {
  display: flex;
  align-items: center;
  width: 100%;
  min-width: 0;
  gap: 5px;
  overflow: hidden;
}

.tag-item {
  flex-shrink: 0;
  white-space: nowrap;
  box-sizing: border-box;

  :deep(.el-tag__content) {
    display: inline-block;
    max-width: 100%;
    overflow: hidden;
    text-overflow: ellipsis;
    vertical-align: bottom;
  }
}

// +N 任何情况都不收缩
.more {
  flex-shrink: 0;
  cursor: pointer;
}

// 隐藏的测量容器: 只读宽度, 不参与可见布局
.tags-measure {
  position: absolute;
  top: 0;
  left: 0;
  z-index: -1;
  display: flex;
  gap: 5px;
  visibility: hidden;
  pointer-events: none;
}

.tag-measure,
.more-measure {
  flex-shrink: 0;
  white-space: nowrap;
}
</style>

<style>
.tagclamp-popper .tooltip-content {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  max-width: 480px;
}
.tagclamp-popper {
  background-color: var(--qt-surface-background) !important;
  color: #303133 !important;
  border: 1px solid var(--qt-element-fixed-table-border) !important;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1) !important;
}
.tagclamp-popper .el-tooltip__content {
  background-color: var(--qt-surface-background) !important;
  color: #303133 !important;
  border: none !important;
}
.tagclamp-popper .tag-full {
  margin-right: 0;
}
</style>
