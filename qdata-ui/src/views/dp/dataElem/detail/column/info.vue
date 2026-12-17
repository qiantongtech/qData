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
  <div class="basicInfo">
    <qt-descriptions-info
      :column="2"
      :data="daDiscoveryTaskDetail"
      :items="table"
      :border="true"
    />
  </div>
</template>
<script setup name="BasicInfo">
const { proxy } = getCurrentInstance();
const { column_type } = proxy.useDict("column_type");
const props = defineProps({
  daDiscoveryTaskDetail: {
    type: Object,
    default: () => {},
  },
});
const table = ref([
  {
    label: "字段类型",
    key: "columnType",
    dictOptions: column_type.value,
  },
  { label: "责任人", key: "personChargeName" },
  { label: "联系电话", key: "contactNumber" },
  { label: "更新人", key: "updateBy" },
]);
</script>

