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
  <div class="modeling-support">
    <div class="modeling-support__header">
      <span class="modeling-support__title">{{ title }}</span>
    </div>
    <div class="modeling-support__body">
      <!-- 中间导图 -->
      <div class="modeling-support__diagram">
        <!-- 左侧 -->
        <div class="modeling-support__diagram__output">
          <img class="modeling-support__diagram__image" :src="outputImg" alt="产出" />
          <span class="modeling-support__diagram__label">数据建模产出</span>
        </div>

        <!-- 右侧 -->
        <div class="modeling-support__diagram__content">
          <div
            v-for="(item, index) in items"
            :key="index"
            class="modeling-support__diagram__row"
          >
            <!-- 节点图形组 -> 替换为图标 -->
            <div
              class="modeling-support__icon-box"
              :class="{
                'modeling-support__icon-box--large': ['数据资产', '数据服务'].includes(item.label),
              }"
            >
              <qt-svg-icon :icon-class="item.icon" />
            </div>

            <!-- 文字说明 -->
            <div class="modeling-support__type-box">
              <span class="modeling-support__type-label" :title="item.label">{{ item.label }}</span>
              <span class="modeling-support__type-desc" :title="item.desc">{{ item.desc }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 建模支持后续模块组件
 */
// 图标资源
import outputImg from "@/assets/modules/dm/images/modeling/support/data_modeling_output.png";

defineProps({
  // 面板标题
  title: {
    type: String,
    default: "建模产出如何支持后续模块",
  },
  // 建模支持项数据
  items: {
    type: Array,
    default: () => [
      {
        label: "数据集成",
        desc: "字段定义、数据规范、作为集成任务的目标依据",
        icon: "sjjc",
      },
      {
        label: "数据开发",
        desc: "提供DWD/DWS/ADS模型参考、字段口径",
        icon: "sjkf",
      },
      {
        label: "数据治理",
        desc: "字段定义、数据规范、作为集成任务的目标依据",
        icon: "sjzl",
      },
      {
        label: "数据资产",
        desc: "提供DWD/DWS/ADS模型参考、字段口径",
        icon: "sjzc",
      },
      {
        label: "数据服务",
        desc: "字段定义、数据规范、作为集成任务的目标依据",
        icon: "sjfw",
      },
      {
        label: "主题域与BI/AI",
        desc: "提供DWD/DWS/ADS模型参考、字段口径",
        icon: "zhutiyu",
      },
    ],
  },
});

defineOptions({
  name: "modelingSupport",
});
</script>

<style lang="scss" scoped>
.modeling-support {
  &__icon-box {
    .svg-icon {
      color: var(--qt-primary);
      fill: currentColor;
    }

    &--large {
      .svg-icon {
        font-size: 20px;
      }
    }
  }
}
</style>

