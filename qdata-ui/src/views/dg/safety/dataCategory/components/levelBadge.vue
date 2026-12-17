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
  <div class="level-badge" :style="{ backgroundColor: badgeColor }">
    <img src="../../../../../assets/modules/dg/icons/safety/dataLevel/icon-anquan.svg" alt="" />
    <span>{{ badgeText }}</span>
  </div>
</template>

<script setup>
import { computed } from 'vue';

const props = defineProps({
  levelData: {
    type: Object,
    required: true
  }
});

const badgeText = computed(() => {
  const row = props.levelData;
  const s = row.sensitiveLevel ?? "";
  if (s !== "") return `L${s}`;
  return "L";
});

const badgeColor = computed(() => {
  const row = props.levelData;
  const colors = String(row.colors || "");
  
  if (colors === "1") return "#00b285"; // Green
  if (colors === "2") return "#1890ff"; // Blue
  if (colors === "3") return "#faad14"; // Orange/Yellow
  if (colors === "4") return "#f5222d"; // Red
  
  return "#faad14"; // Default Yellow
});
</script>

<style lang="scss" scoped>
.level-badge {
  display: flex;
  align-items: center;
  height: 20px;
  padding: 0 var(--qt-space-2);
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  color: var(--qt-text-inverse);
  margin-right: var(--qt-space-2);
  flex-shrink: 0;

  img {
    width: 10px;
    height: 12px;
    margin-right: var(--qt-space-1);
  }

  span {
    line-height: 1;
  }
}
</style>
