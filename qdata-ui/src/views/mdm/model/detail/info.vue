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
<!-- 详情信息 -->
<template>
  <div class="basicInfo">
    <QtDescriptionsInfo
      :column="2"
      :data="daDiscoveryTaskDetail"
      :items="items"
      :border="true"
    >
      <template #status="{ data }">
        <qt-dict-tag :options="mdm_model_status" :value="data.status" />
      </template>
    </QtDescriptionsInfo>
  </div>
</template>
<script setup name="BasicInfo">
const { proxy } = getCurrentInstance();
const { mdm_model_status } = proxy.useDict("mdm_model_status");
const props = defineProps({
  daDiscoveryTaskDetail: {
    type: Object,
    default: () => {},
  },
});
const items = computed(() => [
  {
    label: "实体模型名称",
    key: "name",
  },
  {
    label: "实体模型编码",
    key: "code",
  },
  {
    label: "所属类目",
    key: "catName",
  },
  {
    label: "当前状态",
    key: "status",
    slot: "status",
  },
  {
    label: "字段数",
    formatter: (val, data) => `${data.fieldCount || 0} 个`,
  },
  {
    label: "数据量",
    formatter: (val, data) => `${data.dataCount || 0} 条`,
  },
  { label: "创建人", key: "createBy" },
  { label: "联系方式", key: "createUserPhoneNumber" },
  { label: "更新人", key: "updateBy" },
  { label: "联系方式", key: "updateUserPhoneNumber" },
  // {
  //   label: "模型说明",
  //   key: "description",
  //   span: 2,
  // },
]);
</script>
