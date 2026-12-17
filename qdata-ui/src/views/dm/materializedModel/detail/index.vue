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
  <div class="app-container">
    <qt-detail-header
      :data="modelDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'modelComment',
        statusKey: 'releaseStatus',
        statusOptions: releaseStatusOptions,
      }"
      :items="detailItems"
      mode="free"
    >
      <template #belongInfo="{ data }">
        <div class="flex-center">
          <img
            :src="getAssetIconPath(data.themeDomainIcon, 'data-section-default-icon-small.svg')"
            alt=""
            width="16"
            class="mr5 ml5"
          />
          <span class="text-ellipsis">
            {{ data.dataSectionName || '-' }} / {{ data.themeDomainName || '-' }}
          </span>
        </div>
      </template>
    </qt-detail-header>
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <qt-tab-pane :label="td('dp.modelForm.attributeFields')" name="1">
          <modelColumn is-detail />
        </qt-tab-pane>
        <el-tab-pane :label="td('dp.document.releaseLog')" name="2">
          <modelMaterialized :model-id="route.query.id" :row="modelDetail" />
        </el-tab-pane>
        <el-tab-pane :label="td('dp.document.detailInfo')" name="3">
          <info :model-detail="modelDetail" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="DmPublishedModelDetail">
import { getDmModel } from "@/api/dm/model/model";
import useDefaultLang from "@/composables/useDefaultLang";
import { useRoute } from "vue-router";
import modelColumn from "./modelColumn.vue";
import modelMaterialized from "./materializationLog.vue";
import info from "./info.vue";
import { formatTableTypeDictWithIcon, getAssetIconPath } from "@/utils/dm/utils.js";

const { td } = useDefaultLang();
const { proxy } = getCurrentInstance();
const { dm_table_type } = proxy.useDict("dm_table_type");
const route = useRoute();
const activeName = ref("1");
const modelDetail = ref({});

const releaseStatusOptions = computed(() => [
  { label: td('dp.materializedModel.unpublished'), value: "1", elTagType: "info" },
  { label: td('dp.materializedModel.publishSuccess'), value: "3", elTagType: "success" },
  { label: td('dp.materializedModel.publishFailed'), value: "4", elTagType: "danger" },
]);
const tableTypeDict = computed(() => formatTableTypeDictWithIcon(dm_table_type.value));
const detailItems = computed(() => [
  { label: td('dp.model.detail.englishName'), key: "tableNameNotation" },
  { label: td('dp.model.tableType'), key: "tableType", dictOptions: tableTypeDict.value },
  { label: td('dp.model.detail.belongInfo'), slot: "belongInfo" },
  {
    label: td('common.texts.description'),
    key: "description",
    span: 24,
    className: "mt2 mb2",
  },
  { label: td('common.texts.createdBy'), key: "createBy" },
  { label: td('common.texts.createdTime'), key: "createTime" },
  { label: td('common.texts.updatedTime'), key: "updateTime" },
]);

watch(
  () => route.query.id,
  async (id, _, onCleanup) => {
    activeName.value = "1";
    modelDetail.value = {};
    if (!id) return;

    let current = true;
    onCleanup(() => {
      current = false;
    });
    const response = await getDmModel(id).catch(() => null);
    if (current && response?.data) {
      modelDetail.value = response.data;
    }
  },
  { immediate: true }
);
</script>

<style scoped lang="scss">
.app-container {
  margin: 15px 15px 0px 15px;

  .pagecont-bottom {
    min-height: calc(100vh - 345px) !important;
  }
}

.flex-center {
  display: flex;
  align-items: center;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
