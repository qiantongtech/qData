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
  <div class="process-flow">
    <div class="process-flow__header">
      <span class="process-flow__title">{{ title }}</span>
      <div v-if="$slots.extra" class="process-flow__extra">
        <slot name="extra"></slot>
      </div>
    </div>
    <div class="process-flow__body">
      <!-- 主流程步骤卡片 -->
      <div class="process-flow__steps">
        <template v-for="(step, index) in steps" :key="index">
          <div class="process-step">
            <div class="process-step__head">
              <span class="process-step__badge">{{ index + 1 }}</span>
              <img
                v-if="step.icon"
                :src="step.icon"
                class="process-step__icon"
                alt=""
              />
              <span class="process-step__halo"></span>
            </div>
            <div class="process-step__content">
              <span class="process-step__title" :title="step.title">{{ step.title }}</span>
              <span
                v-for="item in step.items"
                :key="item"
                class="process-step__item"
                :title="item"
                >{{ item }}</span
              >
            </div>
          </div>
          <!-- 步骤间箭头 -->
          <div
            v-if="index < steps.length - 1 && arrowIcon"
            class="process-flow__arrow"
          >
            <img :src="arrowIcon" alt="" />
          </div>
        </template>
      </div>
      <!-- 底部统一原则条 -->
      <div class="process-flow__principles">
        <div
          v-for="(principle, index) in principles"
          :key="index"
          class="process-flow__principle"
        >
          <img
            v-if="typeof principle === 'object' && principle.icon"
            :src="principle.icon"
            class="process-flow__principle-icon"
            alt=""
          />
          <span v-else class="process-flow__principle-icon"></span>
          <span class="process-flow__principle-label">{{
            typeof principle === "object" ? principle.label : principle
          }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import arrowIcon from "@/assets/modules/dm/images/modeling/processFlow/content.png";
/**
 * 建模规范主流程面板
 * 步骤与原则数据通过 props 配置，支持标题栏右侧 extra 插槽
 */
defineProps({
  // 面板标题
  title: {
    type: String,
    default: "建模规范主流程",
  },
  // 流程步骤列表，结构：{ title 步骤标题, items 步骤说明文案列表 }
  steps: {
    type: Array,
    default: () => [],
  },
  // 底部统一原则文案列表
  principles: {
    type: Array,
    default: () => [],
  },
});

defineOptions({
  name: "processFlow",
});
</script>


