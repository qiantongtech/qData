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
  <div class="summary-card">
    <div class="summary-card__main">
      <div class="summary-card__info">
        <span class="summary-card__title" :title="title">{{ title }}</span>
        <span class="summary-card__value" :title="value + unit">{{ value }}<span v-if="unit" class="summary-card__unit">{{ unit }}</span></span>
      </div>
      <slot name="icon">
        <img
          v-if="icon"
          class="summary-card__icon"
          :src="icon"
          alt=""
        />
      </slot>
    </div>
    <div class="summary-card__divider"></div>
    <div v-if="change || $slots.footer" class="summary-card__footer">
      <slot name="footer">
        <span class="summary-card__compare">{{ compareLabel }}</span>
        <span class="summary-card__change" :title="change">{{ change }}</span>
        <span
          v-if="showTrend"
          :class="['summary-card__trend', `summary-card__trend--${trend}`]"
        ></span>
      </slot>
    </div>
  </div>
</template>

<script setup>
import { computed } from "vue";

/**
 * 数据概览统计卡片
 * 标题、数值、图标与环比变化通过 props 配置，图标区与底部行均可由插槽覆盖
 */
const props = defineProps({
  // 卡片标题
  title: {
    type: String,
    default: "",
  },
  // 指标数值
  value: {
    type: [Number, String],
    default: "",
  },
  // 数值单位（如 %）
  unit: {
    type: String,
    default: "",
  },
  // 图标图片地址
  icon: {
    type: String,
    default: "",
  },
  // 环比标签文案
  compareLabel: {
    type: String,
    default: "较上周",
  },
  // 环比变化幅度文案
  change: {
    type: [Number, String],
    default: "",
  },
  // 变化趋势：up 上升 / down 下降 / flat 持平（持平不展示箭头）
  trend: {
    type: String,
    default: "up",
    validator: (val) => ["up", "down", "flat"].includes(val),
  },
});

// 仅上升、下降趋势展示方向箭头
const showTrend = computed(() => {
  return props.trend === "up" || props.trend === "down";
});

defineOptions({
  name: "summaryCard",
});
</script>
