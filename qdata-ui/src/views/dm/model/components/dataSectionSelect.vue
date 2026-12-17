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
  <div class="data-section-select">
    <el-select
      v-if="!readonly"
      v-model="internalValue"
      :loading="localLoading || loading"
      :placeholder="placeholder"
      filterable
      clearable
      remote
      remote-show-suffix
      :suffix-icon="selectVisible ? ArrowUp : ArrowDown"
      :remote-method="remoteMethod"
      :disabled="disabled"
      @change="handleChange"
      @visible-change="selectVisible = $event"
    >
      <template #prefix>
        <div v-if="internalValue && internalValue !== -1" class="selected-icon-wrapper">
          <img :src="resolveIcon(selectedIcon)" class="selected-icon" />
        </div>
      </template>
      <el-option
        v-for="item in mergedOptions"
        :key="item.id"
        :label="item.displayName"
        :value="item.id"
      >
        <div class="flex-center">
          <img
            v-if="item.id !== -1"
            :src="resolveIcon(item.icon)"
            class="option-icon"
          />
          <span>{{ item.displayName }}</span>
        </div>
      </el-option>
    </el-select>
    <div class="form-readonly flex-center" v-else>
      <div class="flex-center" style="flex: 1; overflow: hidden;">
        <template v-if="internalValue && internalValue !== -1">
          <div class="selected-icon-wrapper no-padding">
            <img :src="resolveIcon(selectedIcon)" class="selected-icon" />
          </div>
          <span class="text-ellipsis">{{ selectedLabel }}</span>
        </template>
        <template v-else-if="internalValue === -1">
          <span class="text-ellipsis">{{ selectedLabel }}</span>
        </template>
        <template v-else>-</template>
      </div>
      <el-icon class="readonly-arrow-icon"><ArrowDown /></el-icon>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch, onMounted } from 'vue';
import { ArrowDown, ArrowUp } from '@element-plus/icons-vue';
import { listDataSection, getDataSection } from '@/api/dm/dataSection/dataSection';
import defaultIcon from '@/assets/modules/dm/icons/model/data-section-default-icon-small.svg';

const props = defineProps({
  modelValue: { type: [Number, String], default: null },
  options: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  disabled: { type: Boolean, default: false },
  readonly: { type: Boolean, default: false },
  placeholder: { type: String, default: '请选择数据板块' },
});

const emit = defineEmits(['update:modelValue', 'change']);

const baseUrl = import.meta.env.VITE_APP_BASE_API;

const internalValue = ref(props.modelValue);
const remoteOptions = ref([]);
const localLoading = ref(false);
const searchQuery = ref('');
const selectVisible = ref(false);

watch(() => props.modelValue, (val) => {
  internalValue.value = val;
  if (val) fetchSelectedItem(val);
});

const mergedOptions = computed(() => {
  const map = new Map();

  // 1. 合并 props.options
  props.options.forEach(item => {
    const normalizedItem = { ...item, displayName: item.displayName || item.name || item.engName || item.code || '-' };
    map.set(String(normalizedItem.id), normalizedItem);
  });

  // 2. 合并远程加载/搜索的数据
  remoteOptions.value.forEach(item => {
    const normalizedItem = { ...item, displayName: item.displayName || item.name || item.engName || item.code || '-' };
    map.set(String(normalizedItem.id), normalizedItem);
  });

  // 3. 确保当前选中的项在列表中，以防被搜索过滤掉
  // Map.set 会保留已存在项的顺序，新项则添加到末尾
  if (selectedItem.value) {
    map.set(String(selectedItem.value.id), selectedItem.value);
  }

  return Array.from(map.values());
});

const selectedItem = computed(() => {
  if (internalValue.value === null || internalValue.value === undefined || internalValue.value === '') return null;

  const valStr = String(internalValue.value);

  // 优先从 props.options 查找
  let item = props.options.find(o => String(o.id) === valStr);

  // 其次从远程数据查找
  if (!item) {
    item = remoteOptions.value.find(o => String(o.id) === valStr);
  }

  if (item) {
    return { ...item, displayName: item.displayName || item.name || item.engName || item.code || '-' };
  }
  return null;
});

const selectedIcon = computed(() => selectedItem.value?.icon || null);
const selectedLabel = computed(() => selectedItem.value?.displayName || '-');

const resolveIcon = (icon) => {
  if (!icon || icon === 'default') return defaultIcon;
  return /^https?:\/\//.test(icon) ? icon : `${baseUrl}${icon}`;
};

const remoteMethod = (query) => {
  searchQuery.value = query;
  localLoading.value = true;
  listDataSection({
    keyword: query,
    pageNum: 1,
    pageSize: 10,
    validFlag: true,
    orderByColumn: 'create_time',
    isAsc: 'desc'
  })
    .then(res => {
      if (res.code === 200) {
        const list = res.rows || res.data?.rows || (Array.isArray(res.data) ? res.data : []);
        remoteOptions.value = list.map(item => ({
          ...item,
          displayName: item.displayName || item.name || item.engName || item.code || '-'
        }));
      }
    })
    .finally(() => {
      localLoading.value = false;
    });
};

const fetchSelectedItem = (id) => {
  if (!id) return;
  // 如果已经在 mergedOptions 中存在，则不需要重复获取
  if (mergedOptions.value.some(item => String(item.id) === String(id))) return;

  getDataSection(id).then(res => {
    if (res.code === 200 && res.data) {
      const item = {
        ...res.data,
        displayName: res.data.displayName || res.data.name || res.data.engName || res.data.code || '-'
      };
      if (!remoteOptions.value.some(o => String(o.id) === String(item.id))) {
        remoteOptions.value.push(item);
      }
    }
  });
};

const handleChange = (val) => {
  emit('update:modelValue', val);
  emit('change', val);
};

onMounted(() => {
  remoteMethod('');
  if (internalValue.value) {
    fetchSelectedItem(internalValue.value);
  }
});
</script>

<script>
export default {
  name: 'DataSectionSelect'
}
</script>

<style scoped>
.option-icon {
  width: 18px;
  height: 18px;
  margin-right: var(--qt-space-2);
  object-fit: contain;
  flex-shrink: 0;
}

.selected-icon-wrapper {
  display: flex;
  align-items: center;
  height: 100%;
  padding-left: var(--qt-space-1);
}

.selected-icon-wrapper.no-padding {
  padding-left: 0;
  margin-right: var(--qt-space-2);
}

.selected-icon {
  width: 16px;
  height: 16px;
  object-fit: contain;
}

.flex-center {
  display: flex;
  align-items: center;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.readonly-arrow-icon {
  color: #a8abb2;
  font-size: var(--qt-font-size-base);
  margin-left: var(--qt-space-2);
  flex-shrink: 0;
}

:deep(.el-input__prefix) {
  display: flex;
  align-items: center;
}
</style>
