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
  <div class="qt-search-bar" :class="{ 'qt-search-bar--auto': autoLayout }">
    <el-form
      ref="formRef"
      :model="params"
      :inline="true"
      @submit.prevent
      v-bind="props.config?.form"
      :style="autoLayout ? { flexWrap: store.expand && !measuring ? 'wrap' : 'nowrap' } : undefined"
    >
      <slot name="fields" />
      <el-form-item
        :label="item.label"
        :prop="item.prop"
        v-for="(item, index) in items"
        :key="item.prop"
        v-bind="getFormItemProps(item)"
        :ref="(element) => setItemRef(element, index)"
        v-show="measuring || store.expand || index < visibleCount"
      >
        <slot :name="item.prop" :item="item" :params="params">
          <!-- Input box -->
          <el-input
            class="search-content"
            v-if="item.component.is == 'input'"
            v-model="params[item.prop]"
            clearable
            :placeholder="t('components.qtSearchBar.inputPlaceholder', { label: item.label })"
            v-bind="item.component"
            @keyup.enter="handleQueryClick"
          />
          <!-- 数据源列表选择器 -->
          <DatasourceList
            class="search-content"
            v-if="
              item.component.is == 'DatasourceList' ||
              item.prop == 'datasourceType'
            "
            v-model="params[item.prop]"
            :selectionMode="
              item.component.selectionMode ||
              (item.prop == 'datasourceType' ? 'type' : 'instance')
            "
            :hideTypeCount="
              item.component.hideTypeCount ?? item.prop == 'datasourceType'
            "
            :clearable="true"
            :placeholder="t('components.qtSearchBar.selectPlaceholder', { label: item.label })"
            v-bind="item.component"
            @change="handleQueryClick"
          />
          <!-- drop down box -->
          <el-select
            class="search-content"
            v-if="item.component.is == 'select' && item.prop != 'datasourceType'"
            v-model="params[item.prop]"
            clearable
            filterable
            :placeholder="t('components.qtSearchBar.selectPlaceholder', { label: item.label })"
            v-bind="item.component"
          >
            <el-option
              v-for="(option, index) in item.component.options"
              :key="index"
              v-bind="option"
            />
          </el-select>

          <!-- time picker -->
          <el-date-picker
            class="search-content"
            v-if="item.component.is == 'date-picker'"
            v-model="params[item.prop]"
            :type="item.component.type || 'date'"
            clearable
            :placeholder="t('components.qtSearchBar.selectPlaceholder', { label: item.label })"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            v-bind="item.component"
          />

          <!-- tree selection box -->
          <el-tree-select
            class="search-content"
            v-if="item.component.is == 'tree-select'"
            v-model="params[item.prop]"
            clearable
            filterable
            :placeholder="t('components.qtSearchBar.selectPlaceholder', { label: item.label })"
            v-bind="item.component"
            :ref="(el) => setTreeSelectRef(el, item.prop)"
            @node-click="() => handleNodeClick(item.prop, item.component)"
          />
        </slot>
      </el-form-item>
      <slot name="actions">
        <el-form-item ref="actionRef" class="search-btns">
          <el-button plain type="primary" @click="handleQueryClick">
            <i class="iconfont-mini icon-a-zu22377 mr5"></i>{{ t('common.button.query') }}
          </el-button>
          <el-button @click="handleResetClick">
            <i class="iconfont-mini icon-a-zu22378 mr5"></i>{{ t('common.button.reset') }}
          </el-button>
          <el-button
            plain
            type="primary"
            v-show="props.collapsible && (measuring || hasOverflow)"
            @click="store.expand = !store.expand"
            class="extend-btn"
          >
            <qt-svg-icon v-if="store.expand && !measuring" icon-class="toggle" />
            <qt-svg-icon v-else icon-class="expand" />
            <span>{{ t(store.expand && !measuring ? 'common.button.fold' : 'common.button.expand') }}</span>
          </el-button>
        </el-form-item>
      </slot>
    </el-form>
  </div>
</template>

<script setup name="QtSearchBar">
import { useI18n } from "vue-i18n";
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, useSlots, watch } from "vue";
import { useEventListener, useResizeObserver } from "@vueuse/core";
import DatasourceList from "@/components/QtDatasource/List.vue";

const { t } = useI18n();

const props = defineProps({
  config: {
    type: Object,
    default: () => {
      return {};
    },
  },
  items: {
    type: Array,
    default: () => [],
  },
  collapsible: {
    type: Boolean,
    default: true,
  },
  visibleCount: {
    type: Number,
    default: undefined,
  },
  tableRef: {
    type: Object,
    default: () => {
      return {};
    },
  },
});

const params = defineModel("params", {
  type: Object,
  required: true,
});
const emits = defineEmits(["query", "reset"]);
const slots = useSlots();
const items = computed(() => props.items ?? []);
const autoLayout = computed(() => props.collapsible && items.value.length > 0 && !slots.fields && !slots.actions);

const formRef = ref(null);
const treeSelectRefs = ref({});

const actionRef = ref(null);
// 保存每个搜索项对应的真实 DOM，用于测量 label、控件和外边距的总宽度
const itemRefs = [];
// 测量时临时展示全部搜索项，保持不换行以读取每项完整宽度
const measuring = ref(false);

const store = reactive({
  expand: props.config?.defaultExpand === true,
  // 折叠状态下，根据当前容器宽度计算出的最大可见搜索项数量
  visibleCount: items.value.length
});

const visibleCount = computed(() => {
  if (!props.collapsible) return items.value.length;
  return autoLayout.value ? store.visibleCount : props.visibleCount ?? 3;
});
const hasOverflow = computed(() => visibleCount.value < items.value.length);

defineExpose({
  resetFields: () => formRef.value?.resetFields(),
  validate: (...args) => formRef.value?.validate(...args),
});

// 搜索项宽度只有在全部可见时才能准确获取，测量后缓存供容器缩放时重复计算
let itemWidthCache = [];
// 分别缓存不带展开按钮和带展开按钮时的完整按钮区宽度
let actionWidth = 0;
let expandedActionWidth = 0;
let resizeFrame = 0;
let needsMeasurement = true;
let lastAvailableWidth;
// 给每轮异步测量编号，新测量开始或组件销毁后，旧测量不再更新布局。
let measurementVersion = 0;
let actionCheckVersion = 0;

// Element Plus 组件 ref 指向组件实例，原生元素 ref 则直接指向 DOM
function getElement(target) {
  return target?.$el || target || null;
}

function setItemRef(element, index) {
  itemRefs[index] = getElement(element);
}

// 获取元素占用的真实宽度，包含 el-form-item / el-button 的左右外边距
function getOuterWidth(element) {
  if (!element) return 0;

  const style = window.getComputedStyle(element);
  return (
    element.getBoundingClientRect().width +
    (parseFloat(style.marginLeft) || 0) +
    (parseFloat(style.marginRight) || 0)
  );
}

function getFormAvailableWidth() {
  const formElement = getElement(formRef.value);
  if (!formElement) return 0;

  const style = window.getComputedStyle(formElement);
  const formWidth =
    formElement.clientWidth -
    parseFloat(style.paddingLeft || 0) -
    parseFloat(style.paddingRight || 0);
  const barElement = formElement.closest('.qt-search-bar');
  const visibleWidth = Math.max(
    0,
    Math.min(barElement?.getBoundingClientRect().right || Infinity, window.innerWidth) -
      formElement.getBoundingClientRect().left
  );

  // 页面横向内容可能撑大 form，取实际可见区域，避免按钮被算进屏幕外
  return Math.min(formWidth, visibleWidth);
}

// 部分业务页面给表单设置了 column-gap，计算时需要一并计入
function getFormColumnGap() {
  const formElement = getElement(formRef.value);
  if (!formElement) return 0;

  const columnGap = window.getComputedStyle(formElement).columnGap;
  return columnGap === 'normal' ? 0 : parseFloat(columnGap || 0);
}

function getActionWidth(includeExpand = true) {
  const actionElement = getElement(actionRef.value);
  if (!actionElement) return 0;

  const content = actionElement.querySelector('.el-form-item__content');
  const buttons = [...(content?.querySelectorAll('.el-button') || [])].filter(
    (button) => includeExpand || !button.classList.contains('extend-btn')
  );
  const style = window.getComputedStyle(actionElement);
  const contentStyle = content && window.getComputedStyle(content);
  const gap = contentStyle?.columnGap === 'normal' ? 0 : parseFloat(contentStyle?.columnGap || 0);
  const buttonWidth = buttons.reduce((total, button) => total + getOuterWidth(button), 0);

  const horizontalSpace = (elementStyle) =>
    [
      'marginLeft',
      'marginRight',
      'paddingLeft',
      'paddingRight',
      'borderLeftWidth',
      'borderRightWidth'
    ].reduce((total, key) => total + (parseFloat(elementStyle?.[key]) || 0), 0);

  // 使用按钮总宽度和盒模型间距，避免按钮区换行或伸缩后的宽度干扰测量。
  return (
    buttonWidth +
    Math.max(buttons.length - 1, 0) * gap +
    horizontalSpace(style) +
    horizontalSpace(contentStyle)
  );
}

function calculateVisibleCount() {
  const itemCount = items.value.length;
  const availableWidth = getFormAvailableWidth();
  const columnGap = getFormColumnGap();
  lastAvailableWidth = availableWidth;

  if (!itemCount) {
    store.visibleCount = 0;
    store.expand = false;
    return;
  }

  // 页面尚未显示或条件还没量完时，保留上一轮结果，等拿到真实宽度再调整。
  if (!availableWidth || itemWidthCache.length !== itemCount) return;

  store.visibleCount = getVisibleSearchCount({
    itemWidths: itemWidthCache,
    availableWidth,
    actionWidth,
    expandedActionWidth,
    columnGap,
    limit: props.visibleCount ?? itemCount
  });

  // 所有搜索项都能与完整按钮区共处一行时，不再显示无意义的展开按钮
  if (store.visibleCount === itemCount) store.expand = false;
}

function getVisibleSearchCount({
  itemWidths,
  availableWidth,
  actionWidth,
  expandedActionWidth,
  columnGap = 0,
  limit = itemWidths.length
}) {
  // clientWidth 会取整，预留 1px，避免小数像素让最后一个按钮越界。
  const usableWidth = Math.max(0, availableWidth - 1);
  const allWidth = itemWidths.reduce((total, width) => total + width + columnGap, actionWidth);
  // 全部放得下时不需要“展开”按钮，先按最省空间的按钮组合尝试。
  if (itemWidths.length <= limit && allWidth <= usableWidth) return itemWidths.length;

  let usedWidth = expandedActionWidth;
  // 放不下就先留出“展开”按钮的位置，再从左到右决定保留几个条件。
  let count = 0;
  for (const width of itemWidths) {
    if (count >= limit || usedWidth + columnGap + width > usableWidth) break;
    usedWidth += columnGap + width;
    count++;
  }
  return count;
}

async function ensureActionVisible() {
  // 宽度计算后再看按钮真实位置，避免页面自己的边距或按钮样式把操作区挤出去。
  const version = ++actionCheckVersion;
  while (!store.expand && store.visibleCount > 0) {
    await nextTick();
    if (version !== actionCheckVersion || measuring.value) return;
    const formElement = getElement(formRef.value);
    const actionElement = getElement(actionRef.value);
    const content = actionElement?.querySelector('.el-form-item__content');
    const buttons = [...(content?.querySelectorAll('.el-button') || [])].filter(
      (button) => window.getComputedStyle(button).display !== 'none'
    );
    if (!formElement || !buttons.length) return;
    const firstItem = itemRefs[0]?.getBoundingClientRect();
    const firstButton = buttons[0].getBoundingClientRect();
    const lastButton = buttons[buttons.length - 1].getBoundingClientRect();
    const barRight = formElement.closest('.qt-search-bar')?.getBoundingClientRect().right;
    const visibleRight = Math.min(barRight || Infinity, window.innerWidth);
    const actionWrapped = firstItem && actionElement.getBoundingClientRect().top > firstItem.bottom;
    const buttonsWrapped = lastButton.top >= firstButton.bottom;
    if (lastButton.right <= visibleRight && !actionWrapped && !buttonsWrapped) return;
    // 测量受业务样式影响时，逐项收起到按钮完整落在第一行，不再回退到固定三项。
    store.visibleCount--;
  }
}

async function measureLayout() {
  const version = ++measurementVersion;
  if (!autoLayout.value) {
    measuring.value = false;
    needsMeasurement = true;
    return;
  }

  // v-show 隐藏后的元素宽度为 0，因此测量前需要临时展示所有搜索项和展开按钮
  measuring.value = true;
  itemRefs.length = items.value.length;
  await nextTick();
  if (version !== measurementVersion) return;

  // 隐藏的表单无法测量，等容器显示后再读取搜索项宽度。
  needsMeasurement = getFormAvailableWidth() <= 0;
  if (needsMeasurement) {
    measuring.value = false;
    return;
  }

  itemWidthCache = items.value.map((_, index) => getOuterWidth(itemRefs[index]));

  // 两种按钮组合都要量：全部展开得下时，不应额外预留“展开”按钮的空间。
  actionWidth = getActionWidth(false);
  expandedActionWidth = getActionWidth();

  calculateVisibleCount();
  measuring.value = false;
  await ensureActionVisible();
}

// ResizeObserver 可能在一次布局变化中连续触发，合并到下一帧只计算一次
function scheduleCalculate() {
  cancelAnimationFrame(resizeFrame);
  resizeFrame = requestAnimationFrame(() => {
    const availableWidth = getFormAvailableWidth();
    if (!autoLayout.value || measuring.value || availableWidth <= 0) return;
    if (needsMeasurement) {
      measureLayout();
      return;
    }
    if (availableWidth === lastAvailableWidth) return;
    calculateVisibleCount();
    ensureActionVisible();
  });
}

useResizeObserver(formRef, scheduleCalculate);
useEventListener('resize', scheduleCalculate);

// 搜索配置发生变化后，控件或 label 宽度可能改变，需要重新获取真实宽度
watch(
  [items, autoLayout, () => props.config?.form, () => props.visibleCount],
  () => measureLayout(),
  { deep: true, flush: 'post' }
);

// 挂载后才能量到真实宽度，首次计算不能在页面还没渲染时进行。
onMounted(measureLayout);

onBeforeUnmount(() => {
  // 取消排队中的计算，并让正在等待 DOM 更新的旧测量失效。
  measurementVersion++;
  actionCheckVersion++;
  cancelAnimationFrame(resizeFrame);
});

function setTreeSelectRef(el, prop) {
  if (el) {
    treeSelectRefs.value[prop] = el;
  }
}

function handleNodeClick(prop, component) {
  if (!component.multiple) {
    const el = treeSelectRefs.value[prop];
    if (el && typeof el.blur === 'function') {
      el.blur();
    }
  }
}

// Filter form parameters
function getFormItemProps(item) {
  const data = { ...item };
  delete data.component;
  return data;
}

// Query
function handleQueryClick() {
  emits("query");
  props.tableRef?.getList?.();
}

// reset
function handleResetClick() {
  formRef.value.resetFields();
  emits("reset");
  props.tableRef?.resetQuery?.();
}
</script>

<style lang="scss">
/* 非 scoped: search-content 需要穿透 DatasourceList(el-popover→el-tooltip→slot)
   等多层组件才能落到触发器元素上, scoped 属性选择器在这种链路会丢失,
   故用全局后代选择器统一锁宽; 否则 .el-input 默认 width:100% 落到内容自适应的
   inline 表单项上, 选中回显文案越长触发器就被撑得越长 */
.qt-search-bar .search-content {
  width: 210px;
}
</style>

<style lang="scss" scoped>
// 搜索项本身不压缩，折叠态由可见数量控制宽度，避免按钮被挤到第二行。
.qt-search-bar--auto :deep(.el-form) {
  display: flex;
  align-items: flex-start;
}

.qt-search-bar--auto :deep(.el-form > .el-form-item) {
  flex: none;
}

.qt-search-bar--auto .search-btns :deep(.el-form-item__content) {
  flex-wrap: nowrap;
  white-space: nowrap;
}

.search-content {
  width: 210px;

  /* filterable 下拉选中后, 内部测量输入框按回显文案宽度撑开, 会把触发器顶长;
     统一锁死触发器宽度并裁剪内部内容, 回显过长时省略号截断 */
  :deep(.el-select__wrapper) {
    width: 100%;
    overflow: hidden;
  }

  :deep(.el-select__selection) {
    flex-wrap: nowrap;
    overflow: hidden;
  }

  :deep(.el-select__input) {
    max-width: 100%;
  }
}

/* inline 表单项默认 margin-right:32px; 换行判定按 margin box 计算,
   末尾按钮组的右边距会白白占位, 导致视觉上放得下却被挤到下一行 */
.el-form--inline .el-form-item {
  margin-right: 24px;
}

.el-form--inline .el-form-item.search-btns {
  margin-right: 0;
}

.search-btns {
  .el-button {
    height: 30px;
    padding: var(--qt-space-2) 11px;
    font-size: 12px;
  }
}
.extend-btn {
  .svg-icon {
    font-size: 12px;
    margin-right: 6px;
  }
}
</style>
