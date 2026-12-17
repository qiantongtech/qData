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
    class="entity-type-cards"
    :disabled="disabled"
    @change="handleChange"
  >
    <el-radio
      v-for="item in options"
      :key="item.value"
      :label="item.value"
      class="entity-type-card"
      :disabled="disabled"
    >
      <span v-if="modelValue === item.value" class="entity-type-card__check"></span>
      <span class="type-card-icon">
        <img :src="item.icon" alt="" />
      </span>
      <span class="type-card-content">
        <span class="type-card-name">{{ item.label }}</span>
        <span class="type-card-description">{{ item.description }}</span>
      </span>
    </el-radio>
  </el-radio-group>
</template>

<script setup>
import { computed } from 'vue';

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
  }
});

const emit = defineEmits(['update:modelValue', 'change']);

const modelValue = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
});

function handleChange(val) {
  emit('change', val);
}
</script>

<style scoped lang="scss">
.entity-type-cards {
  display: flex;
  flex-wrap: nowrap;
  gap: 17px;
  width: 100%;
}

.entity-type-card.el-radio {
  position: relative;
  display: flex;
  box-sizing: border-box;
  width: calc((100% - 17px) / 2);
  height: 86px;
  min-width: 0;
  flex: 0 0 calc((100% - 17px) / 2);
  align-items: center;
  margin-right: 0;
  padding: 13px 30px 13px 15px;
  border: 1px solid #d6dae1;
  border-radius: var(--qt-radius-small);
  background-color: var(--qt-surface-background);
  white-space: normal;
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s, background-image 0.2s;
}

.entity-type-card.el-radio:hover:not(.is-disabled) {
  border-color: var(--qt-primary);
  box-shadow: 0 2px 8px rgba(var(--qt-primary-rgb), 0.15);
}

.entity-type-card.el-radio.is-checked {
  border-color: var(--qt-primary);
  background-image: linear-gradient(180deg, rgba(255, 255, 255, 0) 0, var(--qt-primary-light) 100%);
}

.entity-type-card.el-radio.is-disabled {
  border: 1px solid rgba(214, 218, 225, 0.45);
  border-radius: var(--qt-radius-small);
  background: rgba(0, 0, 0, 0.02);
  background-image: none;
  cursor: not-allowed;
}

.entity-type-card.el-radio :deep(.el-radio__input) {
  display: none;
}

.entity-type-card.el-radio :deep(.el-radio__label) {
  display: flex;
  width: 100%;
  min-width: 0;
  flex: 1;
  align-self: stretch;
  align-items: center;
  padding-left: 0;
  color: var(--el-text-color-primary);
}

.entity-type-card__check {
  position: absolute;
  top: 12px;
  right: 11px;
  box-sizing: border-box;
  width: 14px;
  height: 14px;
  border: 4px solid var(--qt-primary);
  border-radius: 50%;
  background-color: var(--qt-surface-background);
}

.type-card-icon {
  width: 36px;
  height: 36px;
  flex: 0 0 auto;
  margin-right: var(--qt-space-3);
  object-fit: contain;
}

.type-card-icon img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.type-card-content {
  display: block;
  width: 0;
  min-width: 0;
  flex: 1;
}

.type-card-name {
  display: block;
  overflow: hidden;
  height: 20px;
  margin-bottom: var(--qt-space-1);
  color: var(--color-third-party-Langfuse);
  font-family: "PingFangSC", "PingFang SC", sans-serif;
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-regular);
  line-height: 20px;
  text-align: left;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-card-description {
  display: -webkit-box;
  overflow: hidden;
  width: 108%;
  color: rgba(0, 0, 0, 0.65);
  font-family: "PingFangSC", "PingFang SC", sans-serif;
  font-size: 12px;
  font-weight: var(--qt-font-weight-regular);
  line-height: 18px;
  text-align: left;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.entity-type-card.el-radio.is-disabled .type-card-content {
  opacity: 0.55;
}
</style>