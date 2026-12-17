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
  <el-radio-group
    v-model="modelValue"
    class="option-card-group"
    :disabled="disabled"
  >
    <el-radio
      v-for="(item, index) in mergedOptions"
      :key="index"
      :label="item.value"
      class="option-card"
      :disabled="item.disabled"
    >
      <div class="option-card__check" v-if="modelValue === item.value"></div>
      <div class="option-card__icon" :class="{ 'is-disabled': item.disabled }">
        <img
          class="rule-icon"
          :src="item.icon"
          :alt="item.label"
        />
      </div>
      <span class="option-card__content">
        <span class="option-card__heading">
          <span class="option-card__name">{{ item.label }}</span>
          <qt-dict-tag
            size="small"
            class="tag-label"
            :options="[{ label: item.tag, value: '1', elTagType: 'primary', elTagClass: 'tag-label' }]"
            value="1"
          />
        </span>
        <span class="option-card__description">
          {{ item.description }}
        </span>
      </span>
    </el-radio>
  </el-radio-group>
</template>

<script setup>
import { computed } from 'vue';
import { getDatasourceIcon } from "@/components/QtDatasource/config.js";
import quartzIcon from "@/assets/common/images/img-quartz.png";
import dolphinSchedulerIcon from "@/assets/common/images/img-ds.png";

const props = defineProps({
  modelValue: {
    type: [String, Number],
    default: ''
  },
  options: {
    type: Array,
    default: () => []
  },
  disabled: {
    type: Boolean,
    default: false
  },
  type: {
    type: String,
    default: ''
  },
  mode: {
    type: String,
    default: ''
  }
});

const emit = defineEmits(['update:modelValue']);

const modelValue = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
});

const engineMeta = {
  DATAX: {
    icon: getDatasourceIcon('DATAX'),
    tag: "轻量级",
    description: "轻量级数据同步引擎，单机运行，部署简单，适合关联数据抽取与导入场景。",
  },
  SPARK: {
    icon: getDatasourceIcon('SPARK'),
    tag: "分布式",
    description: "适合批处理、大规模数据计算。若为每日全量同步，可选“SPARK”。",
  },
  FLINK: {
    icon: getDatasourceIcon('FLINK'),
    tag: "流处理",
    description: "适合处理实时流计算任务。",
  },
};

const schedulerMeta = {
  QUARTZ: {
    icon: quartzIcon,
    tag: "轻量级",
    description: "轻量级调度，适用于简单定时任务。",
  },
  DOLPHINSCHEDULER: {
    icon: dolphinSchedulerIcon,
    tag: "企业级",
    description: "企业级调度，适用于复杂工作流编排。",
  },
};

const mergedOptions = computed(() => {
  return props.options.map(item => {
    let meta = {};
    if (props.type === 'engine') {
      meta = engineMeta[item.value] || {};
      debugger
      if (item.value === 'FLINK') {
        if (props.mode === 'stream') {
          meta = { ...meta, tag: '流处理', description: '适合处理实时流计算任务。' };
        } else {
          meta = { ...meta, tag: '批处理', description: '适合处理大规模离线数据与定时批处理任务。' };
        }
      }
    } else if (props.type === 'scheduler') {
      meta = schedulerMeta[item.value] || {};
    }

    return {
      ...meta,
      ...item
    };
  });
});
</script>

<style lang="scss">
@import "@/styles/common/option-card.scss";
</style>
