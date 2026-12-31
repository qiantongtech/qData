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
  <el-popover v-model:visible="visible" :disabled="disabled" placement="bottom-start" trigger="click"
              width="min(500px, calc(100vw - 24px))" :persistent="false"
              popper-class="resource-file-type-popper" @after-enter="searchInput?.focus()"
  >
    <template #reference>
      <el-input ref="triggerInput" class="file-type-trigger" :model-value="modelValue" :disabled="disabled"
                :placeholder="placeholder || t('att.resource.fileTypePlaceholder')" :validate-event="validateEvent" readonly
                aria-haspopup="dialog" :aria-controls="panelId" :aria-expanded="visible"
                @keydown.enter.stop.prevent="visible = !visible"
                @keydown.space.stop.prevent="visible = !visible"
                @keydown.down.stop.prevent="visible = true"
      >
        <template #prefix><ResourceFileIcon :type="modelValue" /></template>
        <template #suffix><el-icon><ArrowUp v-if="visible" /><ArrowDown v-else /></el-icon></template>
      </el-input>
    </template>
    <div :id="panelId" class="file-type-selector" role="dialog" :aria-label="t('att.resource.fileTypeDialog')"
         @keydown.esc.stop.prevent="close"
    >
      <el-input ref="searchInput" v-model="keyword" :prefix-icon="Search" :validate-event="false" clearable maxlength="20"
                :placeholder="t('att.resource.fileTypeInput')" :aria-label="t('att.resource.fileTypeSearch')"
                @input="activeCategory = ''" @keydown.enter.stop.prevent="chooseSearch"
      />
      <div class="selector-columns">
        <nav class="type-categories" :aria-label="t('att.resource.fileTypeCategories')">
          <button type="button" class="category-option" :class="{ active: !activeCategory }"
                  :aria-pressed="!activeCategory" @click="activeCategory = ''"
          >
            <span class="category-icon" :style="{ '--category-icon': iconMask(allIcon) }" aria-hidden="true"></span><span>{{ t('att.resource.all') }}</span><small>({{ allMatches.length }})</small>
          </button>
          <button v-for="category in categories" :key="category.name" type="button"
                  class="category-option" :class="{ active: activeCategory === category.name }"
                  :aria-pressed="activeCategory === category.name" @click="activeCategory = category.name"
          >
            <span class="category-icon" :style="{ '--category-icon': iconMask(category.icon) }" aria-hidden="true"></span>
            <span>{{ t('att.resource.' + category.name) }}</span><small>({{ category.types.length }})</small>
          </button>
        </nav>
        <div class="type-results">
          <div class="type-list">
            <el-radio-group :model-value="modelValue" :validate-event="false" :aria-label="t('att.resource.fileType')" @change="choose">
              <el-radio v-for="type in visibleTypes" :key="type" :value="type" class="type-option"
                        :class="{ active: modelValue === type }"
              >
                <ResourceFileIcon :type="type" /><span>{{ type }}</span>
              </el-radio>
              <el-radio v-if="customType" :value="customType" class="type-option"
                        :class="{ active: modelValue === customType }"
              >
                <ResourceFileIcon :type="customType" /><span>{{ t('att.resource.customType', { type: customType }) }}</span>
              </el-radio>
            </el-radio-group>
            <p v-if="!visibleTypes.length && !customType" class="type-empty">{{ t('att.resource.emptyTypes') }}</p>
          </div>
          <div class="type-footer">
            <span>{{ t('att.resource.typeCount', { count: visibleTypes.length }) }}</span>
            <el-button v-if="modelValue" link type="primary" @click="choose('')">{{ t('att.resource.clear') }}</el-button>
          </div>
        </div>
      </div>
    </div>
  </el-popover>
</template>

<script setup>
import { useI18n } from 'vue-i18n';
import { computed, nextTick, ref, useId, watch } from 'vue';
import { ArrowDown, ArrowUp, Search } from '@element-plus/icons-vue';
import allIcon from '@/assets/common/icons/datasource/db/all.svg';
import documentIcon from '@/assets/modules/att/icons/file-category/document.svg';
import configIcon from '@/assets/modules/att/icons/file-category/config.svg';
import scriptIcon from '@/assets/modules/att/icons/file-category/script.svg';
import archiveIcon from '@/assets/modules/att/icons/file-category/archive.svg';
import ResourceFileIcon from './ResourceFileIcon.vue';
import { fileTypeGroups, normalizeFileType, validFileType } from './resourceDisplay';

const { t } = useI18n();
const iconMask = url => `url("${url}")`;

const props = defineProps({
  validateEvent: { type: Boolean, default: true },
  modelValue: { type: String, default: '' },
  disabled: Boolean,
  placeholder: { type: String },
  options: { type: Array, default: undefined },
  additionalTypes: { type: Array, default: () => [] },
});
const emit = defineEmits(['update:modelValue']);
const visible = ref(false);
const keyword = ref('');
const activeCategory = ref('');
const triggerInput = ref();
const searchInput = ref();
const panelId = useId();
const categoryIcons = {
  docs: documentIcon,
  dataConfig: configIcon,
  scriptsCode: scriptIcon,
  archivesImages: archiveIcon,
};
const presetTypes = new Set(Object.values(fileTypeGroups).flat());
const query = computed(() => normalizeFileType(keyword.value));
const allowed = computed(() => props.options && new Set(props.options));
const categories = computed(() => Object.entries(fileTypeGroups).map(([name, types]) => ({
  name,
  icon: categoryIcons[name],
  types: types.filter(type => (!allowed.value || allowed.value.has(type)) && type.includes(query.value)),
})));
const allMatches = computed(() => [
  ...categories.value.flatMap(category => category.types),
  ...(props.options ?? props.additionalTypes).filter(type => !presetTypes.has(type) && type.includes(query.value)),
]);
const visibleTypes = computed(() => activeCategory.value
  ? categories.value.find(category => category.name === activeCategory.value).types
  : allMatches.value);
const customType = computed(() => {
  const type = query.value || normalizeFileType(props.modelValue);
  return !allowed.value && !activeCategory.value && validFileType(type)
    && !allMatches.value.includes(type) && !presetTypes.has(type) ? type : '';
});

watch(visible, open => {
  if (!open) return;
  keyword.value = '';
  activeCategory.value = '';
});
function close() {
  visible.value = false;
  nextTick(() => triggerInput.value?.focus());
}
function choose(type) {
  emit('update:modelValue', type);
  close();
}
function chooseSearch() {
  if (query.value && (visibleTypes.value.includes(query.value) || customType.value)) choose(query.value);
}
</script>

<style scoped>
.file-type-trigger:not(.is-disabled) :deep(.el-input__inner) {
  cursor: pointer;
}

:global(.resource-file-type-popper.el-popover.el-popper) {
  box-sizing: border-box;
  padding: 20px;
  border: 0;
  border-radius: 4px;
  box-shadow: 0 4px 17px rgba(0, 0, 0, 0.1);
}

.file-type-selector {
  --type-active-bg: rgba(var(--qt-primary-rgb), 0.06);
}

.selector-columns {
  display: grid;
  grid-template-columns: minmax(0, 54%) minmax(0, 1fr);
  height: min(346px, 48dvh);
  margin-top: 20px;
  overflow: hidden;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: var(--el-border-radius-base);
}

.type-categories {
  overflow: auto;
  border-right: 1px solid var(--el-border-color-lighter);
}

.category-option,
.type-option {
  display: flex;
  align-items: center;
  width: 100%;
  box-sizing: border-box;
  min-height: 40px;
  margin: 0 0 6px;
  padding: 0 10px;
  gap: var(--qt-space-2);
  border: 0;
  border-radius: 2px;
  background: transparent;
  color: var(--qt-text-primary, #333);
  font: inherit;
  cursor: pointer;
}

.category-option {
  gap: 12px;
  text-align: left;
}

.category-option:last-child,
.type-option:last-child {
  margin-bottom: 0;
}

.category-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
  background-color: var(--qt-text-regular, #636363);
  mask: var(--category-icon) center / contain no-repeat;
}

.category-option:hover .category-icon,
.category-option:focus-visible .category-icon,
.category-option.active .category-icon {
  background-color: var(--qt-primary);
}

.category-option.active {
  font-weight: 500;
}

.category-option small {
  flex-shrink: 0;
  margin-left: auto;
  color: var(--el-text-color-secondary);
  font-size: inherit;
  font-weight: 400;
}

.category-option:hover,
.category-option:focus-visible,
.category-option.active,
.type-option:hover,
.type-option.active {
  color: var(--qt-primary);
  background: var(--type-active-bg);
}

.type-results {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: 0;
}

.type-list {
  flex: 1;
  overflow: auto;
}

.type-list .el-radio-group {
  display: block;
}

.type-option :deep(.resource-file-icon) {
  width: 20px;
  height: 20px;
}

.type-option :deep(.el-radio__label) {
  display: flex;
  align-items: center;
  gap: var(--qt-space-2);
  min-width: 0;
}

.type-option :deep(.el-radio__label span) {
  white-space: normal;
  overflow-wrap: anywhere;
}

.type-empty {
  margin: var(--qt-space-3);
  color: var(--el-text-color-secondary);
}

.type-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 28px;
  padding: 0 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}
</style>
