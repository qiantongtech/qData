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
    ref="rootRef"
    :class="['collapse-tag-list', `collapse-tag-list--${align}`]"
  >
    <!-- 测量容器: 真实渲染全部标签 + 一个最大位数的 +N, 仅用于读取宽度, 不参与布局 -->
    <div ref="measureRef" class="collapse-tag-list__measure" aria-hidden="true">
      <el-tag
        v-for="(tag, index) in normalizedTags"
        :key="`measure-${index}`"
        :size="size"
        :type="type"
        class="collapse-tag-list__tag"
      >
        {{ tag.label }}
      </el-tag>
      <el-tag :size="size" :type="type" class="collapse-tag-list__more">
        +{{ Math.max(normalizedTags.length, 1) }}
      </el-tag>
    </div>

    <div class="collapse-tag-list__tags">
      <el-tag
        v-for="tag in visibleTags"
        :key="tag.index"
        :size="size"
        :type="type"
        :closable="closable"
        class="collapse-tag-list__tag"
        @click="emit('tagClick', { index: tag.index, item: tag.item })"
        @close="emit('remove', { index: tag.index, item: tag.item })"
      >
        {{ tag.label }}
      </el-tag>
      <el-popover
        v-if="hiddenTags.length"
        v-model:visible="panelVisible"
        placement="bottom"
        trigger="click"
        :width="popperWidth"
        popper-class="collapse-tag-list-popper"
      >
        <template #reference>
          <el-tag :size="size" :type="type" class="collapse-tag-list__more">
            +{{ hiddenTags.length }}
          </el-tag>
        </template>
        <div class="collapse-tag-list__panel">
          <el-tag
            v-for="tag in hiddenTags"
            :key="`panel-${tag.index}`"
            :size="size"
            :type="type"
            :closable="closable"
            class="collapse-tag-list__tag"
            @click="handlePanelTagClick(tag)"
            @close="emit('remove', { index: tag.index, item: tag.item })"
          >
            {{ tag.label }}
          </el-tag>
        </div>
      </el-popover>
    </div>

    <!-- 尾部操作区: flex-shrink: 0, 保证按钮不被标签挤压且位置固定 -->
    <div v-if="actionText || $slots.action" ref="actionRef" class="collapse-tag-list__action">
      <slot name="action" :tags="tags">
        <el-button link type="primary" :icon="actionIcon" @click="emit('action')">
          {{ actionText }}
        </el-button>
      </slot>
    </div>
  </div>
</template>
<script setup name="QtCollapseTagList">
import {
  computed,
  nextTick,
  onBeforeUnmount,
  onMounted,
  ref,
  watch,
} from "vue";

const props = defineProps({
  // 标签数据: 字符串数组或对象数组
  tags: { type: Array, default: () => [] },
  // 取文本字段: 字段名 / 字段名数组(按优先级取首个非空) / 取值函数
  labelKey: { type: [String, Array, Function], default: "label" },
  // 最多展示数量, 默认不限制(按可用宽度自适应折叠)
  max: { type: Number, default: Infinity },
  // 标签对齐方式: left / center / right
  align: { type: String, default: "left" },
  closable: { type: Boolean, default: true },
  size: { type: String, default: "default" },
  type: { type: String, default: "primary" },
  popperWidth: { type: [String, Number], default: 240 },
  // 尾部按钮文案, 为空则不渲染按钮
  actionText: { type: String, default: "" },
  actionIcon: { type: [String, Object], default: "" },
});

const emit = defineEmits(["remove", "tagClick", "action"]);

const rootRef = ref(null);
const measureRef = ref(null);
const actionRef = ref(null);
const panelVisible = ref(false);
// 按可用宽度可容纳的标签数; 初始 Infinity 表示未测量前全部展示
const fitCount = ref(Infinity);

// 解析单个标签的展示文案, 兜底规则只在这一处维护
function resolveLabel(item) {
  if (item === null || item === undefined) return "";
  if (typeof item === "string" || typeof item === "number") {
    return String(item);
  }
  const key = props.labelKey;
  if (typeof key === "function") return String(key(item) ?? "");
  if (Array.isArray(key)) {
    for (const name of key) {
      const value = item[name];
      if (value !== undefined && value !== null && value !== "") {
        return String(value);
      }
    }
    return "";
  }
  return String(item[key] ?? "");
}

const normalizedTags = computed(() =>
  (props.tags || []).map((item, index) => ({
    index,
    item,
    label: resolveLabel(item),
  }))
);

const visibleCount = computed(() => {
  if (!normalizedTags.value.length) return 0;
  const limited = Math.min(props.max, normalizedTags.value.length);
  // 至少保留 1 个标签, 避免窄列下整行空白
  return Math.max(1, Math.min(limited, fitCount.value));
});
const visibleTags = computed(() =>
  normalizedTags.value.slice(0, visibleCount.value)
);
const hiddenTags = computed(() =>
  normalizedTags.value.slice(visibleCount.value)
);

// 依据隐藏测量容器的真实宽度计算可容纳标签数, 不用固定 max 估算
function calculateFitCount() {
  const root = rootRef.value;
  const measure = measureRef.value;
  if (!root || !measure || !measure.children.length) return;
  const children = Array.from(measure.children);
  // 标签间距从测量容器中相邻两项推导, 避免硬编码
  const gap =
    children.length > 1
      ? children[1].offsetLeft -
        children[0].offsetLeft -
        children[0].offsetWidth
      : 0;
  const actionWidth = actionRef.value ? actionRef.value.offsetWidth + gap : 0;
  const available = root.clientWidth - actionWidth;
  const tagWidths = children
    .slice(0, children.length - 1)
    .map((el) => el.offsetWidth);
  // 末位是 +N 标签, 已按最大可能位数测量, 折叠数量变化后无需反复测量
  const moreWidth = children[children.length - 1].offsetWidth;
  let count = 0;
  let used = 0;
  for (let i = 0; i < tagWidths.length; i += 1) {
    const isLast = i === tagWidths.length - 1;
    const need =
      used +
      (count > 0 ? gap : 0) +
      tagWidths[i] +
      (isLast ? 0 : gap + moreWidth);
    if (need > available) break;
    used += (count > 0 ? gap : 0) + tagWidths[i];
    count += 1;
  }
  fitCount.value = count;
}

// 折叠面板内点击标签: 先关面板再抛事件, 由父组件打开编辑弹窗
function handlePanelTagClick(tag) {
  panelVisible.value = false;
  emit("tagClick", { index: tag.index, item: tag.item });
}

let resizeObserver = null;
onMounted(() => {
  nextTick(calculateFitCount);
  if (typeof ResizeObserver !== "undefined" && rootRef.value) {
    // 监听根容器宽度变化(拖列宽、窗口缩放)后重算
    resizeObserver = new ResizeObserver(() => nextTick(calculateFitCount));
    resizeObserver.observe(rootRef.value);
  }
});
onBeforeUnmount(() => {
  resizeObserver?.disconnect();
  resizeObserver = null;
});

// 标签文案 / max / size / 按钮文案变化后重算
watch(
  () =>
    [
      normalizedTags.value.map((tag) => tag.label).join("\u0001"),
      props.max,
      props.size,
      props.actionText,
    ].join("\u0002"),
  () => nextTick(calculateFitCount)
);
</script>
<style scoped lang="scss">
.collapse-tag-list {
  --collapse-tag-gap: 6px;
  --collapse-tag-min-width: 3.5em;
  --collapse-tag-max-width: 120px;
  --collapse-tag-more-min-width: 34px;

  position: relative;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  gap: var(--collapse-tag-gap);
  width: 100%;
  min-width: 0;

  // 对齐方式: left 由默认 flex-start 承担, 仅声明 center / right
  &--center {
    justify-content: center;
  }

  &--right {
    justify-content: flex-end;
  }

  // 测量容器: 不占布局、不可见、可读取宽度
  &__measure {
    position: absolute;
    top: 0;
    left: 0;
    display: flex;
    gap: var(--collapse-tag-gap);
    width: max-content;
    height: 0;
    overflow: hidden;
    visibility: hidden;
    pointer-events: none;
  }

  // 标签区允许收缩, 否则 +N 会被挤出容器
  &__tags {
    display: flex;
    align-items: center;
    gap: var(--collapse-tag-gap);
    min-width: 0;
    overflow: hidden;
  }

  &__tag {
    flex: 0 1 auto;
    min-width: var(--collapse-tag-min-width);
    max-width: var(--collapse-tag-max-width);

    // el-tag 为 inline-flex, 省略号必须落在内容容器上并允许收缩
    :deep(.el-tag__content) {
      display: block;
      min-width: 0;
      overflow: hidden;
      white-space: nowrap;
      text-overflow: ellipsis;
    }
  }

  // +N 任何情况都不收缩
  &__more {
    flex: none;
    min-width: var(--collapse-tag-more-min-width);
    max-width: none;
    cursor: pointer;
  }

  &__action {
    flex-shrink: 0;
  }

  &__panel {
    display: flex;
    flex-wrap: wrap;
    gap: 6px;
  }
}
</style>
<style>
/* 折叠面板由 el-popover 渲染并 teleport 到 body, 样式需全局声明 */
.collapse-tag-list-popper {
  max-width: 320px;
}
</style>
