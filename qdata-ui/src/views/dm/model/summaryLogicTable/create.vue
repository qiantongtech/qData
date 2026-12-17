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
  <div class="app-container">
    <summary-model-form ref="formRef" :user-list="userList" @closed="handleClosed" />
  </div>
</template>

<script setup name="SummaryLogicTableAdd">
import { onMounted, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { deptUserTree } from '@/api/system/system/user';
import SummaryModelForm from './add/index.vue';

const route = useRoute();
const router = useRouter();
const formRef = ref(null);
const userList = ref([]);

function queryId(value) {
  const id = Number(value);
  return Number.isSafeInteger(id) && id > 0 ? id : null;
}

function handleClosed() {
  router.replace('/dm/model/summaryLogicTable');
}

onMounted(() => {
  deptUserTree().then((response) => { userList.value = response.data || []; }).catch(() => {});
  const query = route.query;
  const grains = Array.isArray(query.statisticsEntityIds)
    ? query.statisticsEntityIds : String(query.statisticsEntityIds || '').split(',');
  formRef.value.open({
    title: '新增汇总逻辑表',
    info: false,
    ...(query.from === 'derivedMetric' ? {
      prefill: {
        dataSectionId: queryId(query.dataSectionId),
        themeDomainId: queryId(query.themeDomainId),
        dataTimeliness: typeof query.dataTimeliness === 'string' ? query.dataTimeliness : null,
        statisticsEntityIds: [...new Set(grains.map(queryId).filter((id) => id != null))],
      },
    } : {}),
  });
});
</script>
