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
  <div class="layer-info-card">
    <h3 class="layer-info-card-title">
      {{ layer.name }}
      <span v-if="layer.engName">({{ layer.engName }})</span>
    </h3>
    <div class="layer-info-card-body">
      <div class="layer-info-card-row">
        <span class="layer-info-card-label layer-info-card-label--short">
          {{ td('dm.dataLayer.businessDefinition') }}：
        </span>
        <span
          class="layer-info-card-value text-ellipsis"
          :title="layer.description"
          >{{ layer.description || td('common.noDescription') }}</span
        >
      </div>
      <div v-if="layer.engName" class="layer-info-card-row">
        <span class="layer-info-card-label layer-info-card-label--long">
          {{ td('dm.dataLayer.namingStandard') }}：
        </span>
        <el-tag ype="info"> {{ td('dm.dataLayer.tablePrefixFixed') }} {{ layer.engName }}_ </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup name="layerInfoCard">
import { computed } from "vue";
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();

const props = defineProps({
  layer: {
    type: Object,
    required: true,
  },
});

const layer = computed(() => props.layer || {});
</script>

<style scoped lang="scss">
.layer-info-card {
  padding: 15px 15px;
  background-color: #ffffff;
  border-radius: 2px;
}

.layer-info-card-title {
  display: flex;
  align-items: center;
  margin-top: 0;
  font-weight: 600;
  color: #000;
}

.layer-info-card-icon {
  font-size: 18px;
}

.layer-info-card-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 14px;
  color: #666;
  font-weight: 400;
}

.layer-info-card-row {
  display: flex;
  align-items: center;
}

.layer-info-card-label {
  font-weight: 600;
  color: #666666;
}

.layer-info-card-label--short {
  min-width: 70px;
}

.layer-info-card-label--long {
  min-width: 90px;
}

.layer-info-card-value {
  flex: 1 1 auto;
}

.layer-info-card-badge {
  padding: 2px 8px;
  color: #1890ff;
  background: #e8f4ff;
  border-radius: 4px;
}
</style>
