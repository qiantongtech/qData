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
    <el-descriptions title="" :column="2" border>
      <el-descriptions-item
        v-for="(item, index) in fileDesc"
        :key="index"
        label-class-name="base-label"
        :span="item.span"
        class-name="base-content"
      >
        <template #label>
          <div class="cell-item">{{ item.label }}</div>
        </template>
        <div v-if="item.key == 'logo'">
          <qt-image-preview :src="item.value" :width="50" :height="50" />
        </div>
        <div v-else-if="item.key == 'type'">
          <qt-dict-tag :options="auth_app_type" :value="clientDetail.type" />
        </div>
        <div v-else-if="item.key == 'publicFlag'">
          <qt-dict-tag :options="auth_public" :value="clientDetail.publicFlag" />
        </div>
        <div v-else>{{ getDescValue(item) }}</div>
      </el-descriptions-item>
    </el-descriptions>
  </div>
</template>

<script setup name="BasicInfo">
import useDefaultLang from "@/composables/useDefaultLang";

import moment from "moment";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { auth_public, auth_app_type } = proxy.useDict("auth_public", "auth_app_type");
const props = defineProps({
  clientDetail: {
    type: Object,
    default: () => { },
  },
});
const fileDesc = computed(() => {
  return table.value;
});
const table = ref([
  // {
  //   key: "name",
  //   label: "Application Name",
  //   value: "",
  // },
  {
    key: "type",
    label: td('ds.client.details.appType'),
    value: "",
  },
  {
    key: "publicFlag",
    label: td('ds.client.details.isPublic'),
    value: "",
  },

  // {
  //   key: "allowUrl",
  //   label: "Authorization path",
  //   value: "",
  // },
  {
    key: "createBy",
    label: td('common.texts.createdBy'),
    value: "",
  },
  {
    key: "createTime",
    label: td('common.texts.createdTime'),
    value: "",
    type: "time",
  },
  {
    key: "updateBy",
    label: td('common.texts.updatedBy'),
    value: "",
  },
  {
    key: "updateTime",
    label: td('common.texts.updatedTime'),
    value: "",
    type: "time",
  },
  {
    key: "remark",
    label: td('common.texts.remark'),
    value: "",
    span: 24,
  },
]);
const getDescValue = (row) => {
  let detail = { ...props.clientDetail };
  if (props.clientDetail) {
    if (row.type == "time") {
      row.value = moment(detail[row.key]).format("YYYY-MM-DD");
    } else {
      row.value = detail[row.key];
    }
  }
  return row.value !== null && row.value !== undefined && row.value !== "" ? row.value : "-";
};
</script>

<style lang="scss" scoped>
:deep(.base-label) {
  width: 200px;

  .cell-item {
    font-weight: var(--qt-font-weight-medium);
  }
}
</style>
