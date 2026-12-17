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
    <div class="progress-container">
        <div class="progress-bar">
            <div class="progress completed" :style="{ width: completedWidth + '%' }"></div>
            <div class="progress in-progress" :style="{ width: inProgressWidth + '%' }"></div>
            <div class="progress not-started" :style="{ width: notStartedWidth + '%' }"></div>
        </div>
        <div class="labels">
            <div class="label ">
                <span class="dot" :style="{ backgroundColor: '#4CAF50' }"></span> {{ td('da.discovery.submitted') }} {{ completed }}
            </div>
            <div class="label ">
                <span class="dot" :style="{ backgroundColor: '#FFA500' }"></span> {{ td('da.discovery.pending') }} {{ inProgress }}
            </div>
            <div class="label ">
                <span class="dot" :style="{ backgroundColor: '#B0B0B0' }"></span> {{ td('da.discovery.ignored') }} {{ notStarted }}
            </div>
        </div>
    </div>
</template>

<script setup>
import { computed } from 'vue';

import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();

const props = defineProps({
    completed: {
        type: Number,
        required: true,
        default: 0
    },
    inProgress: {
        type: Number,
        required: true,
        default: 0
    },
    notStarted: {
        type: Number,
        required: true,
        default: 0

    },
});

// Ensure total is valid number, avoid NaN
const total = computed(() => {
    const validCompleted = Number(props.completed) || 0;
    const validInProgress = Number(props.inProgress) || 0;
    const validNotStarted = Number(props.notStarted) || 0;
    return validCompleted + validInProgress + validNotStarted;
});

const completedWidth = computed(() => {
    return total.value ? (props.completed / total.value) * 100 : 0;
});

const inProgressWidth = computed(() => {
    return total.value ? (props.inProgress / total.value) * 100 : 0;
});

const notStartedWidth = computed(() => {
    return total.value ? (props.notStarted / total.value) * 100 : 0;
});
</script>

<style scoped>
.progress-container {
    width: 100%;
    max-width: 600px;
    margin: 0 auto;
}

.progress-bar {
    display: flex;
    height: 10px;
    overflow: hidden;
    margin-bottom: 5px;
}

.progress {
    height: 100%;
}

.completed {
    background-color: #4CAF50;
}

.in-progress {
    background-color: #FFA500;
}

.not-started {
    background-color: #B0B0B0;
}

.labels {
    display: flex;
    justify-content: space-between;
}

.label {
    font-size: var(--qt-font-size-base);
}

.dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    margin-right: 6px;
    display: inline-block;
    vertical-align: middle;
}
</style>
