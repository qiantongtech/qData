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
        idKey: 'id',
        nameKey: 'name',
      }"
      mode="free"
      :items="detailItems"
    />
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <qt-tab-pane :label="tabConfig.label" name="1">
          <component
            :is="tabConfig.component"
            v-if="hasId"
            v-bind="tabConfig.props"
            :layerId="idRef"
          />
        </qt-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="DataLayerDetail">
import { ref, reactive, toRefs, computed, watch, getCurrentInstance } from "vue";
import { useRoute } from "vue-router";
import { getDataLayer } from "@/api/dm/dataLayer/dataLayer.js";
import modelList from "./modelList.vue";
import summaryLogicTable from "@/views/dm/model/summaryLogicTable/index.vue";
import DimensionList from "@/views/dm/model/dimension/index.vue";
import FactList from "@/views/dm/model/fact/index.vue";

const { proxy } = getCurrentInstance();

const route = useRoute();

const activeName = ref("1");
const showSearch = ref(true);

const data = reactive({
  dpModelDetail: {},
});

const { dpModelDetail } = toRefs(data);

const detailItems = computed(() => [
  { label: "分层编码", key: "engName", span: 8 },
  { label: "表前缀", key: "prefixName", span: 8 },
  { label: "分层分类", key: "categoryName", span: 8 },
  { label: "描述", key: "description", className: "mt2 mb2", span: 24, ellipsisClass: "ellipsis" },
  { label: "负责人", key: "ownerInfo", span: 8 },
  { label: "创建人", key: "creatorInfo", span: 8 },
  { label: "创建时间", key: "createTime", type: "time", span: 8 },
]);

const idRef = ref(route.query.id || -1);
const hasId = computed(() => idRef.value && idRef.value !== -1 && idRef.value !== '-1');

const tabConfig = computed(() => {
  const currentId = String(idRef.value);
  const label = route.query.tabName || "模型列表";
  let component = modelList;
  let props = {};
  
  if (currentId === "2") {
    component = DimensionList;
  } else if (currentId === "3") {
    component = FactList;
  } else if (currentId === "4") {
    component = summaryLogicTable;
  }
  
  return { label, component, props };
});

watch(
  () => route.query.id,
  (newId) => {
    idRef.value = newId || -1;
    activeName.value = "1";
    getDetailById();
    
    if (route.query.tabName) {
      const _route = Object.assign({}, route, { title: route.query.tabName });
      proxy.$tab.updatePage(_route);
    }
  },
  { immediate: true }
);

function getDetailById() {
  if (idRef.value == -1) return;
  getDataLayer(idRef.value).then((response) => {
    const res = response.data || {};
    dpModelDetail.value = {
      id: res.id || idRef.value,
      name: res.name,
      status: res.status != null ? String(res.status) : '1',
      engName: res.engName,
      prefixName: res.prefixName,
      categoryName: res.categoryName,
      description: res.description,
      ownerInfo: res.ownerUserName ? `${res.ownerUserName}${res.ownerPhone ? `/${res.ownerPhone}` : ''}` : null,
      creatorInfo: res.createBy ? `${res.createBy}${res.createPhone ? `/${res.createPhone}` : ''}` : null,
      createTime: res.createTime,
    };
  });
}
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 345px) !important;
  }
  
  ::v-deep(.demo-tabs .app-container) {
    margin: 0;
    padding: 0;
    box-shadow: none;
  }
}
</style>
