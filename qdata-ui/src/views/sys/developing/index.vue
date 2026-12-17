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
  <div :class="['app-container', { 'is-tab': type === 'tab' }]">
    <div class="developing-wrapper">
      <BuildingScene class="developing-scene" />
    </div>
  </div>
</template>

<script setup>
import BuildingScene from "./BuildingScene.vue";

defineProps({
  type: {
    type: String,
    default: "page",
  },
});
</script>

<style scoped>
.developing-wrapper {
  width: 100%;
  height: calc(100vh - 125px);
  background-color: var(--qt-surface-background);
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: var(--qt-radius-medium);
  overflow: hidden;
}

.developing-scene {
  width: 100%;
  max-width: 500px;
  margin-top: -46px;
}

.is-tab.app-container {
  padding: 0;
}

.is-tab .developing-wrapper {
  height: 500px;
}

.is-tab .developing-scene {
  max-width: 400px;
  margin-top: 0;
}
</style>
