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
  <div class="app-container" ref="app-container">
    <qt-detail-header
      :show="showSearch"
      :data="dpModelDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'modelComment',
        statusKey: 'status',
        statusOptions: dp_model_status,
      }"
      :items="detailItems"
    />
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <qt-tab-pane
          :label="td('dp.modelForm.attributeFields')"
          name="1"
        >
          <modelColumn :is-detail="isMaterializedDetail" />
        </qt-tab-pane>
        <el-tab-pane :label="td('dp.document.releaseLog')" name="2" v-if="isMaterializedDetail">
          <modelMaterialized
            :modelId="route.query.id"
            :row="dpModelDetail"
          ></modelMaterialized>
        </el-tab-pane>
        <el-tab-pane :label="td('dp.document.detailInfo')" name="3">
          <info :daDiscoveryTaskDetail="dpModelDetail"></info>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="DpModel">
import useDefaultLang from "@/composables/useDefaultLang";
import { getDpModel } from "@/api/dp/model/model";

import { useRoute, useRouter } from "vue-router";

import { deptUserTree } from "@/api/system/system/user.js";
import modelColumn from "@/views/dp/model/detail/modelColumn.vue";
import modelMaterialized from "@/views/dp/model/detail/materializationLog.vue";
import info from "@/views/dp/model/detail/info.vue";
import {
  formatHierarchyDisplayName,
  formatModelName,
} from "../../../../utils/dm/utils.js";
const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { dp_model_status, dp_model_create_type, table_type } = proxy.useDict(
  "dp_model_status",
  "dp_model_create_type",
  "table_type"
);
const router = useRouter();
const activeName = ref("1");
const getNickNameById = (userId) => {
  if (!userList.value || !Array.isArray(userList.value)) {
    return null;
  }

  if (!userId) return null;

  const user = userList.value.find((user) => user.userId == userId);
  return user ? user.nickName : null;
};

const handleClick = (tab, event) => {
  console.log(tab, event);
};

const showSearch = ref(true);
const route = useRoute();
const isMaterializedDetail = computed(
  () => route.path === "/dm/model/materializedModel/detail"
);
let id = route.query.id || 1;
// Monitor id changes
watch(
  () => route.query.id,
  (newId) => {
    id = newId || -1;
    activeName.value = "1";
    getDpModelDetailById();
  },
  { immediate: true } // `immediate` is true, which means that a watch will be executed immediately when the page is loaded.
);
const data = reactive({
  dpModelDetail: {},
  form: {},
});

const { dpModelDetail, rules } = toRefs(data);
const detailItems = computed(() => [
  {
    key: "modelName",
    label: td('dp.model.detail.englishName'),
  },
  { label: td('dp.model.tableType'), key: "tableType", dictOptions: table_type.value },
  {
    label: td('dp.model.hierarchy'),
    formatter: (data) => formatHierarchyDisplayName(data, data.tableType),
  },
  {
    label: td('dp.model.namingConvention'),
    formatter: (data) =>
      formatModelName({ ...data, modelName: "", modelNameSuffix: "" }),
  },
]);
const userList = ref();
/** Form query at the top of the complex details page */
function getDpModelDetailById() {
  const _ID = id;
  if (_ID == -1) {
    return;
  }
  getDpModel(_ID).then((response) => {
    dpModelDetail.value = response.data;
  });
  deptUserTree().then((res) => {
    userList.value = res.data;
  });
}

getDpModelDetailById();
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 345px) !important;
  }
}
</style>
