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
    <DetailInfo
      :show="showSearch"
      :data="businessLayerDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'validFlag',
        statusOptions: [
          { label: td('dm.businessCategory.enableText', 'Enable'), value: 'true', color: '#13ce66' },
          { label: td('dm.businessCategory.disableText', 'Disable'), value: 'false', color: '#ff4949' },
        ],
      }"
      :items="detailItems"
    />

    <div class="pagecont-bottom">
      <el-tabs v-model="activeName">
        <el-tab-pane :label="td('dm.businessCategory.relatedDataDomain', 'Related Data Domain')" name="1">
          <asset :businessLayerDetail="businessLayerDetail"></asset>
        </el-tab-pane>
        <el-tab-pane :label="td('dm.businessCategory.detailInfo', 'Detail Information')" name="2">
          <info :businessLayerDetail="businessLayerDetail"></info>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="BusinessLayerDetail">
import useDefaultLang from "@/composables/useDefaultLang"
import { getBusinessCategory } from "@/api/dm/businessCategory/businessCategory";
import { useRoute } from "vue-router";
import asset from "./asset.vue";
import info from "./info.vue";
import {
  ref,
  reactive,
  toRefs,
  watch,
  computed,
  getCurrentInstance,
} from "vue";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const route = useRoute();

const showSearch = ref(true);
const activeName = ref("1");

const data = reactive({
  businessLayerDetail: {},
});
const { businessLayerDetail } = toRefs(data);

const detailItems = computed(() => [
  { label: td('dm.businessCategory.upperCategory', 'Parent Business Category'), key: "parentName" },
  { label: td('dm.businessCategory.englishAbbr', 'English Abbreviation'), key: "engName" },
  { label: td('dm.businessCategory.ownerId', 'Responsible Person'), key: "ownerName" },
  {
    label: td('common.texts.description', 'Description'),
    key: "description",
    span: 24,
    ellipsisClass: "ellipsis-2",
    className: "mt2 mb2",
  },
  { label: td('common.texts.createdBy', 'Created By'), key: "createBy" },
  { label: td('common.texts.createdTime', 'Created Time'), key: "createTime" },
  { label: td('common.texts.updatedTime', 'Updated Time'), key: "updateTime" },
  { label: td('common.texts.remark', 'Remark'), key: "remark", span: 24 },
]);

function getDetail(id) {
  getBusinessCategory(id).then((res) => {
    businessLayerDetail.value = res.data || {};
  });
}

watch(
  [() => route.name, () => route.query.id],
  ([routeName, newId]) => {
    if (routeName === "BusinessLayerDetail" && newId) {
      getDetail(newId);
    }
  },
  { immediate: true }
);
</script>
