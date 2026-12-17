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
  <div class="distribution-card">
    <div class="distribution-card__header">
      <span class="distribution-card__title">{{ title }}</span>
      <span class="distribution-card__total">
        <span class="distribution-card__total-label">总数</span>
        <span class="distribution-card__total-value">{{ total }}</span>
      </span>
    </div>
    <div v-if="$slots.default" class="distribution-card__body">
      <slot></slot>
    </div>
    <div
      v-else
      class="distribution-card__body distribution-card__body--bars"
    >
      <div v-for="item in items" :key="item.label" class="distribution-item">
        <div class="distribution-item__label-row">
          <span class="distribution-item__label" :title="item.label">{{ item.label }}</span>
          <span class="distribution-item__value" :title="item.value">{{ item.value }}</span>
        </div>
        <div class="distribution-item__track">
          <div
            class="distribution-item__fill"
            :style="getFillStyle(item.percentage)"
          ></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 分布统计卡片
 * 标题、总数与分布项通过 props 配置，内容区可由默认插槽覆盖
 */
defineProps({
  // 卡片标题
  title: {
    type: String,
    default: "",
  },
  // 总数
  total: {
    type: [Number, String],
    default: 0,
  },
  // 分布项列表，结构：{ label 分类名, value 数值文案, percentage 进度百分比(0-100) }
  items: {
    type: Array,
    default: () => [],
  },
});

/**
 * 生成进度条填充宽度样式，百分比自动限制在 0-100 区间
 * @param {number} percentage 原始百分比
 * @returns {Object} 含 CSS 变量 --fill-percent 的样式对象
 */
const getFillStyle = (percentage) => {
  const value = Number(percentage);
  const clamped = Number.isNaN(value) ? 0 : Math.min(Math.max(value, 0), 100);
  return { "--fill-percent": `${clamped}%` };
};

defineOptions({
  name: "distributionCard",
});
</script>

<style lang="scss" scoped>
</style>
