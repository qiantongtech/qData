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
  <div v-loading="true" style="height: 100vh; display: flex; align-items: center; justify-content: center;">
    跳转中...
  </div>
</template>

<script setup>
import { onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();

onMounted(() => {
  const nodeType = route.query.nodeType;
  // 通过 query 参数或路由名称判断是否来自业务模型
  const fromConceptual = route.query.from === "conceptual" || route.name === "新增逻辑表FromConceptual";

  if (nodeType === "BUSINESS_EVENT" || nodeType === "BUSINESS_PROCESS") {
    const targetName = fromConceptual ? "FactAddFromConceptual" : "FactAdd";
    router.replace({ name: targetName, query: route.query });
  } else if (nodeType === "COMMON_OBJECT" || nodeType === "HIERARCHICAL_OBJECT") {
    const targetName = fromConceptual ? "DimensionAddFromConceptual" : "DimensionAdd";
    router.replace({ name: targetName, query: route.query });
  } else {
    // 如果没有匹配的类型，返回上一页
    router.back();
  }
});
</script>
