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
    <qt-descriptions
      :title="''"
      :column="2"
      :border="true"
      :data="detailData"
      :items="itemsForDesc"
    >
      <template #tags="{ data }">
        <QtTagGroup type="single" :items="data.tags" />
      </template>
    </qt-descriptions>
  </div>
</template>
<script setup name="Overview">
import { computed } from "vue";

const props = defineProps({
  form1: {
    type: Object,
    default: () => {},
  },
});

const detailData = computed(() => {
  const base = { ...(props.form1 || {}) };
  if (props.form1?.tags) {
    try {
      base.tags = JSON.parse(props.form1.tags);
    } catch (e) {
      base.tags = [];
    }
  }
  return base;
});

const itemsForDesc = computed(() => {
  const commonFields = [
    { key: "createBy", label: "创建人" },
    { key: "createUserPhoneNumber", label: "联系方式" },
    { key: "updateBy", label: "更新人" },
    { key: "updateUserPhoneNumber", label: "联系方式" },
    { key: "dataLayerName", label: "数据分层" },
    { key: "businessCategoryName", label: "业务分类" },
    { key: "dataDomainName", label: "数据分域" },
    { key: "themeDomainName", label: "主题域" },
    { key: "description", label: "描述" },
    { key: "tags", label: "标签", slot: "tags" },
  ];

  if (props.form1.type == 1) {
    return [
      { key: "tableComment", label: "表注释" },
      { key: "fieldCount", label: "列数" },
      ...commonFields,
    ];
  } else if (props.form1.type == 2) {
    return [
      { key: "appName", label: "应用名称" },
      { key: "developerName", label: "开发者" },
      { key: "url", label: "服务地址" },
      ...commonFields,
    ];
  } else if (props.form1.type == 7 || props.form1.type == 4) {
    return [...commonFields];
  }
  return [...commonFields];
});
</script>

