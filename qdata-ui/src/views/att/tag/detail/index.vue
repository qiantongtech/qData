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
      :data="AttTagDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: dp_model_status,
      }"
      :items="detailItems"
      :mode="'free'"
    />

    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane :label="td('att.common.assetInfo')" name="1" lazy>
          <asset v-if="activeName === '1'" :ids="AttTagDetail"></asset>
        </el-tab-pane>
        <el-tab-pane :label="td('att.common.detailInfo')" name="2" lazy>
          <info v-if="activeName === '2'" :AttTagDetail="AttTagDetail"></info>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="Tag">
import useDefaultLang from "@/composables/useDefaultLang";
import { getAttTag } from "@/api/att/tag/tag.js";

import { useRoute } from "vue-router";

import asset from "@/views/att/tag/detail/asset.vue";
import info from "@/views/att/tag/detail/info.vue";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { dp_model_status } = proxy.useDict("dp_model_status");
const handleClick = (tab, event) => {
  console.log(AttTagDetail.value);
};

const showSearch = ref(true);
const route = useRoute();
const activeName = ref("0");
let id = route.query.id || 1;
// Monitor id changes
watch(
  () => route.query.id,
  (newId) => {
    id = newId || 1; // If id is empty, the default value 1 is used
    activeName.value = "0";
    getAttTagDetailById();
  },
  { immediate: true } // `immediate` is true, which means that a watch will be executed immediately when the page is loaded.
);
const data = reactive({
  AttTagDetail: {},
  form: {},
});

const { AttTagDetail, rules } = toRefs(data);
const detailItems = computed(() => [
  { label: td('att.tag.detail.catName'), key: "catName" },
  { label: td('att.tag.detail.nearSynonyms'), key: "nearSynonyms" },
  { label: td('att.tag.detail.synonyms'), key: "synonyms" },
  {
    label: td('common.texts.description'),
    key: "description",
    span: 24,
    ellipsisClass: "ellipsis-2",
    className: "mt2 mb2",
  },
]);

/** Form query at the top of the complex details page */
function getAttTagDetailById() {
  const _id = id;
  getAttTag(_id).then((response) => {
    activeName.value = "1";
    AttTagDetail.value = response.data;
  });
}

// getAttTagDetailById();
</script>
