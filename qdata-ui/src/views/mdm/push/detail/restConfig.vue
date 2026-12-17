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
<!-- 基本信息 -->
<template>
  <div class="restConfig">
    <QtDescriptionsInfo
      :column="2"
      :data="pushDetail"
      :items="items"
      :border="true"
    />
  </div>
</template>
<script setup name="PushRestConfig">
const props = defineProps({
  pushDetail: {
    type: Object,
    default: () => {},
  },
});

const items = computed(() => [
  {
    label: "下游接收地址",
    key: "receiverUrl",
    span: 2,
  },
  {
    label: "请求方式",
    key: "httpMethod",
  },
  {
    label: "认证方式",
    formatter: (val, data) => (data.authType === "1" ? "Token" : data.authType),
  },
  {
    label: "超时时间",
    formatter: (val, data) => `${data.timeOut || 30} 秒`,
  },
  {
    label: "请求内容",
    value: "JSON",
  },
  // {
  //   label: "重试机制配置",
  //   span: 2,
  //   formatter: (val, data) => {
  //     if (data.failRetryFlag === "1") {
  //       const outType = data.failRetryOutType === "1" ? "停止任务" : "转人工";
  //       return `失败自动重试，最大重试次数 ${data.failRetryTimes || 3} 次，重试间隔 ${data.failRetryInterval || 5} 分钟，超出后${outType}。`;
  //     }
  //     return "不自动重试";
  //   },
  // },
  // {
  //   label: "请求示例",
  //   span: 2,
  //   value: '{"vendorCode":"SUP-0001","vendorName":"上海启明材料有限公司","enableStatus":"启用"}',
  // },
  // {
  //   label: "响应处理",
  //   span: 2,
  //   value: "HTTP 2xx 视为成功；非 2xx 或超时记录失败原因，支持失败重试和单条补推。",
  // },
]);
</script>
