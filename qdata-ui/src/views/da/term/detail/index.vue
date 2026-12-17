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
      <el-tabs :key="termId" v-model="activeName" class="demo-tabs">
        <el-tab-pane label="详细信息" name="1">
          <info :AttTagDetail="AttTagDetail"></info>
        </el-tab-pane>
        <el-tab-pane label="资产字段信息" name="2" lazy>
          <asset v-if="AttTagDetail.id" :term-id="termId" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="Tag">
import { getAttTag } from "@/api/da/term/tag.js";
import { useRoute } from "vue-router";
import asset from "@/views/da/term/detail/asset.vue";
import info from "@/views/da/term/detail/info.vue";
const { proxy } = getCurrentInstance();
const { dp_model_status } = proxy.useDict("dp_model_status");
const showSearch = ref(true);
const route = useRoute();
const termId = computed(() => route.name === "daTermDetail" ? route.query.id : undefined);
const activeName = ref("1");
const AttTagDetail = ref({});

watch(
  termId,
  async (id, _, onCleanup) => {
    activeName.value = "1";
    AttTagDetail.value = {};
    if (!id) return;

    let current = true;
    onCleanup(() => { current = false; });
    const response = await getAttTag(id);
    if (current) AttTagDetail.value = response.data || {};
  },
  { immediate: true }
);

const detailItems = computed(() => [
  { label: "业务术语类目", key: "catName" },
  { label: "近义词", key: "nearSynonyms" },
  { label: "同义词", key: "synonyms" },
  {
    label: "描述",
    key: "description",
    span: 24,
    ellipsisClass: "ellipsis-2",
    className: "mt2 mb2",
  },
]);

</script>
