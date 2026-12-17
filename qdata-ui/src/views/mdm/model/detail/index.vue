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
    <QtDetailInfo
      :show="showSearch"
      :data="dpModelDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: mdm_model_status,
      }"
      :items="detailItems"
      :mode="'free'"
    />
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="系统预设字段" name="2">
          <modelMaterialized
            v-if="hasId"
            ref="modelMaterializedRef"
            :modelId="route.query.id"
            :row="dpModelDetail"
          ></modelMaterialized>
        </el-tab-pane>
        <qt-tab-pane label="业务字段配置" name="3">
          <modelColumn
            v-if="hasId"
            ref="modelColumnRef"
            :is-detail="isMaterializedDetail"
            :modelId="route.query.id"
            :modelCode="dpModelDetail.code"
            :modelStatus="dpModelDetail.status"
          />
        </qt-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="DpModel">
import { getModel } from "@/api/mdm/model/model";
import { formatPersonContact } from "@/utils/index";
import { useRoute } from "vue-router";
import modelColumn from "@/views/mdm/model/detail/businessFields.vue";
import modelMaterialized from "@/views/mdm/model/detail/presetFields.vue";
const { proxy } = getCurrentInstance();
const { mdm_model_status } = proxy.useDict("mdm_model_status");
const activeName = ref("2");
const modelMaterializedRef = ref(null);
const modelColumnRef = ref(null);

const handleClick = (tab, event) => {
  if (tab.name === "2") {
    modelMaterializedRef.value?.getList();
  } else if (tab.name === "3") {
    modelColumnRef.value?.getList();
  }
};

const showSearch = ref(true);
const route = useRoute();
const isMaterializedDetail = computed(
  () => route.path === "/dm/model/materializedModel/detail"
);
let id = route.query.id || -1;
const hasId = computed(() => id && id !== -1);
watch(
  () => route.query.id,
  (newId) => {
    id = newId || -1;
    getModelDetailById();
  },
  { immediate: true }
);
const data = reactive({
  dpModelDetail: {},
});

const { dpModelDetail } = toRefs(data);
const detailItems = computed(() => [
  {
    label: "所属类目",
    key: "catName",
  },
  {
    label: "实体模型编码",
    key: "code",
  },
  {
    label: "字段数",
    formatter: (data) => `${data.fieldCount || 0} 个`,
  },

  {
    label: "描述",
    key: "description",
    span: 24,
    className: "mt2 mb2",
  },
  {
    label: "数据量",
    formatter: (data) => `${data.dataCount || 0} 条`,
  },
  {
    label: "创建人",
    key: "createBy",
    formatter: (name, { createPhone }) => formatPersonContact(name, createPhone || "-"),
  },

  {
    label: "创建时间",
    key: "createTime",
    type: "time",
  },
]);
function getModelDetailById() {
  const _ID = id;
  if (_ID == -1) {
    return;
  }
  getModel(_ID).then((response) => {
    dpModelDetail.value = response.data;
  });
}
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 345px) !important;
  }
}
</style>
