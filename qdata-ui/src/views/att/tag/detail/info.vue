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
  <div class="basic-info">
    <qt-descriptions
      :column="2"
      :data="AttTagDetail"
      :items="items"
      :border="true"
    />
  </div>
</template>

<script setup name="BasicInfo">
import useDefaultLang from "@/composables/useDefaultLang.js";

const { td } = useDefaultLang();
const { AttTagDetail } = defineProps({
  AttTagDetail: {
    type: Object,
    default: () => ({}),
  },
});

const items = computed(() => [
  { key: "createBy", label: td('common.texts.createdBy') },
  { key: "createTime", label: td('common.texts.createdTime'), type: "time" },
  { key: "updateBy", label: td('common.texts.updatedBy') },
  { key: "updateTime", label: td('common.texts.updatedTime'), type: "time" },
  { key: "remark", label: td('common.texts.remark'), span: 24 },
]);
</script>
