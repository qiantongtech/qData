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
  <div class="flex-center datasource-link">
    <!-- <el-tag size="small" class="ds-tag ds-source"> -->
    <img
      v-if="getDbIcon(sourceType || sourceLabel)"
      :src="getDbIcon(sourceType || sourceLabel)"
      class="ds-icon"
    />
    <span class="text-ellipsis ds-label" :title="sourceLabel">{{
      sourceLabel || "-"
    }}</span>
    <!-- </el-tag> -->
    <el-icon class="ds-arrow"><Right /></el-icon>
    <!-- <el-tag size="small" class="ds-tag ds-target"> -->
    <img
      v-if="getDbIcon(targetType || targetLabel)"
      :src="getDbIcon(targetType || targetLabel)"
      class="ds-icon"
    />
    <span class="text-ellipsis ds-label" :title="targetLabel">{{
      targetLabel || "-"
    }}</span>
    <!-- </el-tag>、 -->
  </div>
</template>

<script setup name="DatasourceLink">
import { getDatasourceIcon as getDbIcon } from "@/utils/datasource";
import { Right } from "@element-plus/icons-vue";

defineProps({
  sourceType: {
    type: String,
    default: "",
  },
  sourceLabel: {
    type: String,
    default: "",
  },
  targetType: {
    type: String,
    default: "",
  },
  targetLabel: {
    type: String,
    default: "",
  },
});
</script>

<style lang="scss" scoped>
.datasource-link {
  display: flex;
  align-items: center;
  flex-wrap: nowrap;
  gap: 5px;
  width: 100%;
}

.ds-tag {
  display: inline-flex;
  align-items: center;
  justify-content: flex-start;
  padding: 0 var(--qt-space-2);
  height: 24px !important;
  border: 1px solid transparent;
  border-radius: var(--qt-radius-medium);
  cursor: default;
  flex: 0 1 auto;
  max-width: calc(50% - 10px);
  min-width: 0;

  :deep(.el-tag__content) {
    display: flex;
    align-items: center;
    line-height: 1;
    min-width: 0;
    width: 100%;
  }

  &.ds-source {
    background-color: #f8fafc;
    border-color: #e2e8f0;
    color: #475569;
  }

  &.ds-target {
    background-color: #eff6ff;
    border-color: #bfdbfe;
    color: #1d4ed8;
  }
}

.ds-arrow {
  color: #3b82f6;
  font-size: var(--qt-font-size-base);
  flex-shrink: 0;
}

.ds-icon {
  width: 14px;
  height: 14px;
  object-fit: contain;
  flex-shrink: 0;
  display: block;
}

.ds-label {
  flex: 0 1 auto;
  min-width: 0;
  font-size: 12px;
  font-weight: var(--qt-font-weight-regular);
  line-height: 18px;
  color: var(--qt-text-secondary, #999);
  display: inline-block;
}

.text-ellipsis {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.flex-center {
  display: flex;
  align-items: center;
}
</style>
