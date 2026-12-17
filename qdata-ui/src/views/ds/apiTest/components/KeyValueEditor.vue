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
    <div class="kv-editor" :class="{ 'show-meta': showMeta }">
        <div class="kv-toolbar">
            <el-link
                class="add-link"
                type="primary"
                :disabled="disabled || rows.length >= 500"
                :underline="false"
                @click="addRow"
                @mousedown="(event) => event.preventDefault()"
            >
                新增参数
            </el-link>
        </div>
        <div class="kv-header">
            <el-checkbox
                class="kv-check"
                :model-value="allRowsEnabled"
                :indeterminate="someRowsEnabled"
                :disabled="disabled || rows.length === 0"
                title="全选/全不选"
                aria-label="全选或全不选参数"
                @change="updateAllRows"
            />
            <span>参数名</span>
            <span>参数值</span>
            <template v-if="showMeta">
                <span>类型</span>
            </template>
            <span class="kv-action-header">操作</span>
        </div>
        <div v-for="(row, index) in rows" :key="row.id" class="kv-row">
            <el-checkbox
                class="kv-check"
                :model-value="row.enabled"
                :disabled="disabled"
                @change="updateRow(index, 'enabled', $event)"
            />
            <el-input
                :model-value="row.key"
                :placeholder="keyPlaceholder"
                :disabled="disabled"
                maxlength="512个字符"
                @input="updateRow(index, 'key', $event)"
            />
            <el-input
                :model-value="row.value"
                :placeholder="valuePlaceholder"
                :disabled="disabled"
                @input="updateRow(index, 'value', $event)"
            />
            <template v-if="showMeta">
                <span class="kv-type">{{ formatDataType(row.dataType) }}</span>
            </template>
            <el-button
                class="kv-action"
                link
                type="danger"
                :icon="Delete"
                :disabled="disabled"
                @click="removeRow(index)"
                title="删除参数"
            >
                删除
            </el-button>
        </div>
    </div>
</template>

<script setup>
    import { computed } from 'vue';
    import { Delete } from '@element-plus/icons-vue';

    const props = defineProps({
        modelValue: { type: Array, default: () => [] },
        disabled: { type: Boolean, default: false },
        showMeta: { type: Boolean, default: false },
        keyPlaceholder: { type: String, default: '请输入参数名' },
        valuePlaceholder: { type: String, default: '请输入参数值' }
    });

    const emit = defineEmits(['update:modelValue']);
    const createRow = () => ({
        id: `kv-${Date.now()}-${Math.random().toString(16).slice(2)}`,
        enabled: true,
        key: '',
        value: '',
        dataType: 'string'
    });

    // 空参数区保持一条可直接编辑的记录，便于首次录入参数。
    const emptyRow = createRow();
    const rows = computed(() => (props.modelValue?.length ? props.modelValue : [emptyRow]));
    const enabledRowCount = computed(
        () => rows.value.filter((row) => row.enabled !== false).length
    );
    const allRowsEnabled = computed(
        () => rows.value.length > 0 && enabledRowCount.value === rows.value.length
    );
    const someRowsEnabled = computed(
        () => enabledRowCount.value > 0 && enabledRowCount.value < rows.value.length
    );

    const dataTypeLabels = {
        1: 'String',
        2: 'integer',
        3: 'number',
        4: 'datetime',
        5: 'array'
    };

    const formatDataType = (dataType) => {
        if (String(dataType || '').toLowerCase() === 'string') return 'String';
        return dataTypeLabels[dataType] || dataType || 'String';
    };

    const updateRow = (index, field, value) => {
        const nextRows = rows.value.map((row, rowIndex) =>
            rowIndex === index ? { ...row, [field]: value } : row
        );
        emit('update:modelValue', nextRows);
    };

    const updateAllRows = (enabled) =>
        emit(
            'update:modelValue',
            rows.value.map((row) => ({ ...row, enabled: Boolean(enabled) }))
        );
    const addRow = () => emit('update:modelValue', [...rows.value, createRow()]);
    const removeRow = (index) =>
        emit(
            'update:modelValue',
            rows.value.filter((_, rowIndex) => rowIndex !== index)
        );
</script>

<style scoped lang="scss">
    .kv-editor {
        min-height: 180px;
        color: #39475a;
    }

    .kv-toolbar {
        height: 50px;
        display: flex;
        align-items: flex-start;
        justify-content: flex-start;
        box-sizing: border-box;
        padding: 15px 0;
    }

    .add-link {
        height: 20px;
        margin: 0;
        padding: 0;
        font-size: var(--qt-font-size-base);
    }

    .kv-header,
    .kv-row {
        display: grid;
        grid-template-columns: 42px minmax(180px, 1fr) minmax(240px, 1.4fr) 90px;
        align-items: center;
        column-gap: var(--qt-space-3);
    }

    .show-meta .kv-header,
    .show-meta .kv-row {
        grid-template-columns: 42px minmax(160px, 1fr) minmax(220px, 1.35fr) minmax(
                90px,
                0.5fr
            ) 90px;
    }

    .kv-header {
        height: 40px;
        padding: 0 var(--qt-space-3);
        color: #666666;
        font-size: var(--qt-font-size-base);
        font-weight: 600;
        border-bottom: 1px solid #e9edf3;
        background: #f4f6f9;
    }

    .kv-row {
        min-height: 46px;
        padding: 3px var(--qt-space-3);
        border-bottom: 1px solid #edf0f4;
        transition: background 0.15s ease;
    }

    .kv-row:hover {
        background: #fafcff;
    }

    .kv-check,
    .kv-action,
    .kv-action-header {
        justify-self: center;
    }

    .kv-row :deep(.el-input__wrapper) {
        border-radius: var(--qt-radius-small);
        background: var(--qt-surface-background);
        box-shadow: 0 0 0 1px var(--el-border-color) inset;
    }

    .kv-row :deep(.el-input__wrapper.is-focus) {
        background: var(--qt-surface-background);
        box-shadow: 0 0 0 1px var(--el-color-primary) inset;
    }

    .kv-type {
        font-size: var(--qt-font-size-base);
        color: var(--qt-primary);
    }

    .kv-action {
        margin: 0;
        padding: 0;
        font-size: 13px;
    }

    .kv-action :deep(.el-icon + span) {
        margin-left: var(--qt-space-1);
    }

    @media (max-width: 1200px) {
        .show-meta .kv-header,
        .show-meta .kv-row {
            grid-template-columns: 42px minmax(140px, 1fr) minmax(180px, 1.3fr) 90px 90px;
        }
    }
</style>
