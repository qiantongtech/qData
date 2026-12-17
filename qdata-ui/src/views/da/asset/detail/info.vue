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
      :title="''"
      :column="2"
      :border="true"
      :data="detailData"
      :items="itemsForDesc"
    >
      <template #tagNames="{ data }">
        <QtTagGroup type="single" :items="data.tagNames || []" />
      </template>
    </QtDescriptionsInfo>
  </div>
</template>
<script setup name="BasicInfo">
const { proxy } = getCurrentInstance();
const { table_type } = proxy.useDict("table_type");

const props = defineProps({
  form1: {
    type: Object,
    default: () => {},
  },
});
const detailData = computed(() => {
  const base = { ...(props.form1 || {}) };
  if (props.form1?.type == 2 && props.form1?.daAssetApi) {
    Object.assign(base, props.form1.daAssetApi);
  }
  if (props.form1?.type == 7 && props.form1?.fileInfo) {
    Object.assign(base, {
      fileName: props.form1.fileInfo?.name,
      filePath: props.form1.fileInfo?.path,
      fileType: props.form1.fileInfo?.type,
      fileSize: props.form1.fileInfo?.size,
      fileCreateTime: props.form1.fileInfo?.createTime,
      fileLastModified: props.form1.fileInfo?.lastModified,
      fileTime: props.form1.fileInfo?.time,
    });
  }
  return base;
});

const itemsForDesc = computed(() => {
  const commonFields = [
    { key: "tagNames", label: "数据标签", slot: "tagNames" },
    { key: "createBy", label: "创建人" },
    { key: "createUserPhoneNumber", label: "创建人联系方式" },
    { key: "updateBy", label: "更新人" },
    { key: "updateUserPhoneNumber", label: "更新人联系方式" },
  ];

  if (props.form1.type == 1) {
    return [
      { key: "datasourceName", label: "数据连接名称" },
      { key: "datasourceType", label: "数据连接类型" },
      { key: "datasourceIp", label: "数据连接IP" },
      { key: "dataCount", label: "行数" },
      { key: "fieldCount", label: "列数" },
      { key: "tableType", label: "资产表类型", dictOptions: table_type.value },
      ...commonFields,
    ];
  } else if (props.form1.type == 2) {
    return [
      { key: "appName", label: "应用名称" },
      { key: "developerName", label: "开发者" },
      { key: "url", label: "服务地址" },
      { key: "httpMethod", label: "请求类型" },
      ...commonFields,
    ];
  } else if (props.form1.type == 7) {
    return [
      { key: "datasourceName", label: "数据连接名称" },
      { key: "datasourceType", label: "数据连接类型" },
      { key: "fileName", label: "文件名" },
      { key: "fileType", label: "文件类型" },
      { key: "fileSize", label: "文件大小" },
      { key: "filePath", label: "文件路径" },
      { key: "fileLastModified", label: "更新时间", type: "time" },
      ...commonFields,
    ];
  }
  return [...commonFields];
});
</script>

