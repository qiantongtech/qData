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

<!--
  In-browser file preview built on open-file-viewer (replaces the kkFileView service).
  Opened imperatively through `@/utils/filePreview.js`.
-->
<template>
    <el-dialog v-model="visible" class="qt-file-preview" width="80%" top="5vh" append-to-body :show-close="false"
        destroy-on-close @closed="emit('closed')"
    >
        <template #header>
            <div class="fp-header">
                <el-icon class="fp-header-icon">
                    <Document />
                </el-icon>
                <span class="fp-name" :title="displayName">{{ displayName }}</span>
                <span v-if="sizeText" class="fp-meta">{{ sizeText }}</span>
                <el-button class="fp-close" link :icon="Close" @click="visible = false" />
            </div>
        </template>

        <div class="fp-body" v-loading="loading" :element-loading-text="t('components.filePreview.loading')">
            <div v-if="errorMessage" class="fp-error">
                <el-icon class="fp-error-icon">
                    <WarningFilled />
                </el-icon>
                <p>{{ errorMessage }}</p>
                <el-button @click="load">{{ t('components.filePreview.retry') }}</el-button>
            </div>
            <OpenFileViewer v-else-if="fileBlob" :file="fileBlob" :file-name="displayName" width="100%" height="100%"
                :plugins="plugins" :toolbar="toolbar" :locale="viewerLocale" theme="light" fallback="inline"
            />
        </div>
    </el-dialog>
</template>

<script setup>
import { computed, onMounted, ref, shallowRef } from 'vue';
import { useI18n } from 'vue-i18n';
import { OpenFileViewer } from '@open-file-viewer/vue';
import '@open-file-viewer/core/style.css';
import { Close, Document, WarningFilled } from '@element-plus/icons-vue';
import { getToken } from '@/utils/auth';
import { getPreviewPlugins } from './plugins';

const props = defineProps({
    /** URL of the file (same-origin path or absolute URL). Ignored when `blob` is given. */
    url: { type: String, default: '' },
    /** File content already downloaded by the caller. */
    blob: { type: Blob, default: null },
    /** Display / download name; the viewer detects the format from its extension. */
    fileName: { type: String, default: '' }
});
const emit = defineEmits(['closed']);
const { t, locale } = useI18n();

const plugins = getPreviewPlugins();
const toolbar = { zoom: true, rotate: true, download: true, fullscreen: true, print: true, search: true };

const visible = ref(true);
const loading = ref(false);
const errorMessage = ref('');
const fileBlob = shallowRef(null);

const displayName = computed(() => props.fileName || fileNameFromUrl(props.url) || 'file');
const sizeText = computed(() => (fileBlob.value ? formatBytes(fileBlob.value.size) : ''));
// The viewer ships zh-CN and en-US texts.
const viewerLocale = computed(() => (String(locale.value).startsWith('zh') ? 'zh-CN' : 'en-US'));

function fileNameFromUrl(url) {
    const base = String(url).split(/[?#]/)[0].split('/').pop() || '';
    try {
        return decodeURIComponent(base);
    } catch {
        return base;
    }
}

function formatBytes(bytes) {
    if (bytes < 1024) return `${bytes} B`;
    const units = ['KB', 'MB', 'GB'];
    let value = bytes / 1024;
    let i = 0;
    while (value >= 1024 && i < units.length - 1) {
        value /= 1024;
        i++;
    }
    return `${value.toFixed(value >= 100 ? 0 : 1)} ${units[i]}`;
}

function isSameOrigin(url) {
    try {
        return new URL(url, window.location.href).origin === window.location.origin;
    } catch {
        return false;
    }
}

async function fetchBlob() {
    const headers = {};
    const token = getToken();
    // Only send the token to our own backend.
    if (token && isSameOrigin(props.url)) headers.Authorization = 'Bearer ' + token;
    const res = await fetch(props.url, { headers });
    if (res.status === 404) throw new Error(t('components.filePreview.notFound'));
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const contentType = res.headers.get('content-type') || '';
    const ext = displayName.value.split('.').pop().toLowerCase();
    // A missing file can fall through to the SPA's index.html (nginx try_files / dev server).
    if (contentType.includes('text/html') && !['html', 'htm'].includes(ext)) {
        throw new Error(t('components.filePreview.notFound'));
    }
    // The backend answers errors with a JSON body ({ code, msg }) and status 200.
    if (contentType.includes('application/json') && !['json', 'jsonl'].includes(ext)) {
        const body = await res.clone().json().catch(() => null);
        if (body && body.code && body.code !== 200) throw new Error(body.msg || `code ${body.code}`);
    }
    return res.blob();
}

async function load() {
    errorMessage.value = '';
    loading.value = true;
    try {
        fileBlob.value = props.blob || (await fetchBlob());
    } catch (e) {
        console.error('[QtFilePreview]', e);
        errorMessage.value = t('components.filePreview.loadFailed', { reason: e.message || e });
    } finally {
        loading.value = false;
    }
}

onMounted(load);
</script>

<style lang="scss">
.qt-file-preview {
    max-width: 1600px;
    padding: 0;
    overflow: hidden;

    .el-dialog__header {
        padding: 0;
        margin: 0;
        border-bottom: 1px solid var(--el-border-color-lighter);
    }

    .el-dialog__body {
        padding: 0;
    }

    .fp-header {
        display: flex;
        align-items: center;
        gap: 8px;
        height: 48px;
        padding: 0 12px 0 16px;
    }

    .fp-header-icon {
        font-size: 18px;
        color: var(--el-color-primary);
    }

    .fp-name {
        overflow: hidden;
        font-size: 15px;
        font-weight: 600;
        color: var(--el-text-color-primary);
        white-space: nowrap;
        text-overflow: ellipsis;
    }

    .fp-meta {
        flex-shrink: 0;
        font-size: 12px;
        color: var(--el-text-color-secondary);
    }

    .fp-close {
        margin-left: auto;
        font-size: 18px;
    }

    .fp-body {
        position: relative;
        height: 82vh;
    }

    .fp-error {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        gap: 8px;
        height: 100%;
        padding: 0 24px;
        color: var(--el-text-color-primary);
        text-align: center;
    }

    .fp-error-icon {
        font-size: 56px;
        color: var(--el-color-warning);
    }
}
</style>
