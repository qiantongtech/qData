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
  <div class="stats-card-item">
    <img class="stats-icon" :src="card.iconSrc" :alt="card.name" />
    <div class="stats-content">
      <span class="stats-name" :title="card.name">{{ card.name }}</span>
      <span class="stats-value">
        <span class="stats-value-num" :title="String(card.value)">{{
          card.value
        }}</span>
        <span v-if="card.unit" class="stats-unit">{{ card.unit }}</span>
      </span>
    </div>
  </div>
</template>

<script setup name="StatsCard">
defineProps({
  card: {
    type: Object,
    required: true,
  },
});
</script>

<style scoped lang="scss">
.stats-card-item {
  box-sizing: border-box;
  display: flex;
  align-items: flex-start;
  gap: var(--qt-space-4);
  padding: 0;
}

.stats-icon {
  width: 50px;
  height: 50px;
  margin-top: 3px;
  flex-shrink: 0;
  object-fit: contain;
}

.stats-content {
  flex: 1;
  min-width: 0;
  min-height: 55px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 0;
}

.stats-name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: var(--qt-font-size-base);
  color: rgba(0, 0, 0, 0.45);
  font-family: PingFang SC, PingFangSC-Regular, sans-serif;
  font-weight: var(--qt-font-weight-regular);
  line-height: 20px;
}

.stats-value {
  min-width: 0;
  display: flex;
  align-items: baseline;
  overflow: hidden;
  color: rgba(0, 0, 0, 0.75);
  font-size: 24px;
  font-family: PingFang SC, PingFangSC-Medium, sans-serif;
  font-weight: var(--qt-font-weight-medium);
  white-space: nowrap;
  line-height: 33px;
}

.stats-value-num {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stats-unit {
  flex-shrink: 0;
  margin-left: 2px;
  font-size: var(--qt-font-size-base);
  color: rgba(0, 0, 0, 0.75);
  font-family: PingFang SC, PingFangSC-Medium, sans-serif;
  font-weight: var(--qt-font-weight-medium);
}
</style>
