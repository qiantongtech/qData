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
  <div class="flex-column flex-column-gap">
    <span class="text-ellipsis" :title="row.sourceSystemName">
      {{ row.sourceSystemName || "–" }}
    </span>
    <qt-tag-group
      v-if="datasourceType"
      :items="[{ label: row.datasourceName || datasourceType, datasourceType }]"
      :title="[datasourceType, row.datasourceName].filter(Boolean).join(' · ')"
      type="none"
      size="small"
    />
    <span v-else-if="row.datasourceName" class="desc-text" :title="row.datasourceName">
      {{ row.datasourceName }}
    </span>
  </div>
</template>

<script setup>
import { computed } from "vue";

const props = defineProps({ row: { type: Object, required: true } });
const datasourceType = computed(() => props.row.datasourceType || props.row.dbType);
</script>
