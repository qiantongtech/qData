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
      :data="daDiscoveryTaskDetail"
      :items="items"
      :border="true"
    >
      <template #tableType="{ data }">
        <qt-dict-tag :options="table_type" :value="data.tableType" />
      </template>
    </qt-descriptions>
  </div>
</template>

<script setup name="BasicInfo">
import useDefaultLang from "@/composables/useDefaultLang"
import {
  formatModelName,
  formatHierarchyDisplayName,
} from "../../../../utils/dm/utils";
const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { dp_model_create_type, table_name_case, dp_document_type, table_type } =
  proxy.useDict(
    "dp_model_create_type",
    "table_name_case",
    "dp_document_type",
    "table_type"
  );
const props = defineProps({
  daDiscoveryTaskDetail: {
    type: Object,
    default: () => {},
  },
});
const items = computed(() => [
  {
    label: td('dp.model.detail.caseConvention'),
    key: "tableCase",
    dictOptions: table_name_case.value,
  },
  {
    label: td('dp.model.namingConvention'),
    formatter: (val, data) =>
      formatModelName({ ...data, modelName: "", modelNameSuffix: "" }),
  },
  {
    label: td('dp.modelForm.documentType'),
    key: "documentType",
    dictOptions: dp_document_type.value,
  },
  { label: td('dp.modelForm.documentId'), key: "documentName" },
  { label: td('common.texts.createdBy'), key: "createBy" },
  { label: td('dp.model.detail.contactInfo'), key: "createUserPhoneNumber" },
  { label: td('common.texts.updatedBy'), key: "updateBy" },
  { label: td('dp.model.detail.contactInfo'), key: "updateUserPhoneNumber" },
]);
</script>
