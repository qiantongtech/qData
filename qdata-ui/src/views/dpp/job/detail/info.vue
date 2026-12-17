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
    <QtDescriptionsInfo
      :column="2"
      :data="dppEtlTaskDetail"
      :items="items"
      :border="true"
    >
      <template #cronExpression="{ item }">
        {{ cronToZh(dppEtlTaskDetail.crontab) || "-" }}
      </template>
    </QtDescriptionsInfo>
  </div>
</template>
<script setup name="BasicInfo">
import { cronToZh } from "@/utils/cronUtils";
const { proxy } = getCurrentInstance();
const { dpp_etl_task_status } = proxy.useDict("dpp_etl_task_status");
const props = defineProps({
  dppEtlTaskDetail: {
    type: Object,
    default: () => ({}),
  },
});
const items = computed(() => [
  { key: "lastRunTime", label: "最近运行时间", type: "time" },
  { key: "cronExpression", label: "调度周期", slot: "cronExpression" },
  { key: "personChargeName", label: "责任人" },
  { key: "contactNumber", label: "责任电话" },
  { key: "createBy", label: "创建人" },
  { key: "createTime", label: "创建时间", type: "time" },
  { key: "updateBy", label: "更新人" },
  { key: "updateTime", label: "更新时间", type: "time" },
]);
</script>
