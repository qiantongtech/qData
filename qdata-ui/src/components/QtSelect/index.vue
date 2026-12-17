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
  <el-select
    ref="selectRef"
    :class="collapseClass"
    v-bind="selectProps"
    @focus="handleFocus"
    @blur="handleBlur"
  >
    <!-- 全部插槽原样透传: 默认选项插槽及 header/footer/label 等扩展插槽 -->
    <template v-for="(_, name) in $slots" #[name]="slotScope">
      <slot :name="name" v-bind="slotScope || {}" />
    </template>
  </el-select>
</template>

<script setup>
/**
 * @file index.vue (QtSelect)
 * @description el-select 多选封装: 聚焦输入时展开全部标签, 失焦后按可用宽度
 * 自适应折叠为单行「尽量多标签 + 剩余归入 +N」, 绝不换行撑高。
 * 非多选时纯透传, 不接管 collapse-tags。
 * @props 全部透传给 el-select, v-model 经 attrs.modelValue 自动穿透
 * @example <QtSelect v-model="list" multiple filterable>...</QtSelect>
 * @author lhy
 * @created 2026-11-16
 */
import {
  computed,
  nextTick,
  onBeforeUnmount,
  onMounted,
  ref,
  useAttrs,
  watch,
} from "vue";

const attrs = useAttrs();
const selectRef = ref(null);
const focused = ref(false);
const maxCollapseTags = ref(1);

// 仅多选时启用自适应折叠
const isMultiple = computed(
  () => "multiple" in attrs && attrs.multiple !== false
);

// 折叠态类名: 供样式硬约束选中区不换行
const collapseClass = computed(() =>
  isMultiple.value && !focused.value ? "qt-select--collapsed" : ""
);

// 透传属性: 多选时接管折叠相关 props, 聚焦时保持全部展开
const selectProps = computed(() => {
  if (!isMultiple.value) return attrs;
  return {
    ...attrs,
    collapseTags: !focused.value,
    maxCollapseTags: maxCollapseTags.value,
    collapseTagsTooltip: attrs.collapseTagsTooltip ?? true,
  };
});

/**
 * 当前已选数量
 * @returns {Number} 已选标签数
 */
function selectedCount() {
  return Array.isArray(attrs.modelValue) ? attrs.modelValue.length : 0;
}

/**
 * 查询选中区容器
 * @returns {HTMLElement|null} .el-select__selection 元素
 */
function querySelection() {
  return selectRef.value?.$el?.querySelector(".el-select__selection") || null;
}

/**
 * 判断折叠行内容是否超出选择区右边界(按真实布局)
 * @returns {Boolean} 是否溢出
 */
function isSelectionOverflow() {
  const selection = querySelection();
  if (!selection) return false;
  // 只比较参与布局的可见项, 隐藏态输入框为绝对定位需排除
  const items = Array.from(selection.children).filter(
    (el) => el.offsetWidth > 0 && getComputedStyle(el).position !== "absolute"
  );
  if (!items.length) return false;
  const rect = selection.getBoundingClientRect();
  const lastRect = items[items.length - 1].getBoundingClientRect();
  return lastRect.right - rect.right > 1;
}

// 适配进行中收到的新请求先记挂, 完成后补做一次, 避免并发调整互相干扰
let fitting = false;
let fitPending = false;

/**
 * 按真实布局自适应: 先逐个放出标签直至溢出或全部展示, 再回退到单行放得下。
 * 全部在微任务内完成, 浏览器不会绘制中间态。
 */
async function fitToLayout() {
  if (!isMultiple.value || focused.value) return;
  if (fitting) {
    fitPending = true;
    return;
  }
  fitting = true;
  try {
    await nextTick();
    const selection = querySelection();
    // 隐藏挂载(v-show 步骤页)时无宽度可测, 等可见后由 ResizeObserver 触发
    if (!selection || !selection.getBoundingClientRect().width) return;
    const total = Math.max(1, selectedCount());
    if (maxCollapseTags.value > total) maxCollapseTags.value = total;
    while (
      !focused.value &&
      maxCollapseTags.value < total &&
      !isSelectionOverflow()
    ) {
      maxCollapseTags.value += 1;
      await nextTick();
    }
    while (
      !focused.value &&
      maxCollapseTags.value > 1 &&
      isSelectionOverflow()
    ) {
      maxCollapseTags.value -= 1;
      await nextTick();
    }
  } finally {
    fitting = false;
    if (fitPending) {
      fitPending = false;
      fitToLayout();
    }
  }
}

/**
 * 聚焦: 展开全部标签供输入勾选
 */
function handleFocus() {
  focused.value = true;
}

/**
 * 失焦: 恢复单行自适应折叠
 */
function handleBlur() {
  focused.value = false;
}

// 失焦折叠后按真实布局重新适配
watch(focused, (val) => {
  if (!val) fitToLayout();
});

// 勾选变化后重新适配折叠数量
watch(
  () => attrs.modelValue,
  () => fitToLayout(),
  { deep: true }
);

let resizeObserver = null;

onMounted(() => {
  if (!isMultiple.value) return;
  fitToLayout();
  const el = selectRef.value?.$el;
  if (el && window.ResizeObserver) {
    // 表单/弹窗宽度变化, 或 v-show 步骤页由隐藏变可见时, 重新适配
    resizeObserver = new ResizeObserver(() => fitToLayout());
    resizeObserver.observe(el);
  }
});

onBeforeUnmount(() => {
  resizeObserver?.disconnect();
  resizeObserver = null;
});

defineExpose({
  focus: () => selectRef.value?.focus(),
  blur: () => selectRef.value?.blur(),
});
</script>

<style lang="scss" scoped>
/* 折叠态硬约束: 选中区不换行, 放不下的标签一律归入 +N */
.qt-select--collapsed {
  :deep(.el-select__selection) {
    flex-wrap: nowrap;
    overflow: hidden;
  }
  /* 标签不被压缩, 才能按真实宽度判断是否溢出 */
  :deep(.el-select__selected-item) {
    flex-shrink: 0;
  }
}
</style>
