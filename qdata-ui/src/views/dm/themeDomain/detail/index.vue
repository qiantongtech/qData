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
      :data="detailData"
      :header="{ className: 'clearfixs', nameKey: 'name', statusKey: 'validFlag', statusOptions }"
      :items="detailItems"
      mode="free"
    >
      <template #dataSection="{ data }">
        <div class="flex-center text-ellipsis">
          <img :src="getDataSectionIconUrl(data.dataSectionIcon)" alt="" width="16" class="mr5">
          <span class="mr5">{{ data.dataSectionName || "-" }}</span>
        </div>
      </template>
    </qt-detail-header>

    <div class="pagecont-bottom entity-section">
      <el-tabs v-model="activeName" class="detail-tabs">
        <el-tab-pane label="业务实体" name="entity">
          <business-entity-tab
            v-if="detailData.id && detailData.dataSectionId"
            :data-section-id="detailData.dataSectionId"
            :data-section-name="detailData.dataSectionName || ''"
            :theme-domain="detailData"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="ThemeDomainDetail">
import { computed, ref, watch } from "vue";
import { useRoute } from "vue-router";
import { getThemeDomain, listThemeDomain } from "@/api/dm/themeDomain/themeDomain.js";
import BusinessEntityTab from "../components/businessEntityTab.vue";
import dataSectionDefaultIcon from "@/assets/modules/dm/icons/model/data-section-default-icon-small.svg";

const route = useRoute();
const showSearch = ref(true);
const activeName = ref("entity");
const detailData = ref({});
const statusOptions = ref([
  { value: true, label: "启用", elTagType: "success" },
  { value: false, label: "禁用", elTagType: "danger" },
]);
const detailItems = computed(() => [
  { label: "主题域编码", key: "code" },
  { label: "英文缩写", key: "engName" },
  { label: "所属板块", key: "dataSectionName", slot: "dataSection" },
  { label: "描述", key: "description", span: 24, ellipsisClass: "ellipsis-2", className: "mt2 mb2" },
  {
    label: "负责人",
    formatter: (_, data, proxy) =>
      proxy.formatPersonContact(
        data.ownerUserName,
        data.ownerUserPhoneNumber || data.ownerUserContactNumber
      ),
  },
  {
    label: "创建人",
    formatter: (_, data, proxy) =>
      proxy.formatPersonContact(data.createBy, data.createUserContactNumber),
  },
  { label: "创建时间", key: "createTime", type: "date" },
]);

watch(
  () => route.query.id,
  async (id) => {
    if (!id) return;
    const response = await getThemeDomain(id);
    const detail = response.data || {};
    const optionsResponse = await listThemeDomain({ dataSectionId: detail.dataSectionId });
    const domains = Array.isArray(optionsResponse?.data) ? optionsResponse.data : [];
    const listDetail = findDomain(domains, id);
    detailData.value = { ...(listDetail || {}), ...detail };
  },
  { immediate: true }
);

function findDomain(nodes, id) {
  for (const node of nodes || []) {
    if (String(node.id) === String(id)) return node;
    const match = findDomain(node.children, id);
    if (match) return match;
  }
  return null;
}
function getDataSectionIconUrl(icon) {
  const path = icon ? `${import.meta.env.VITE_APP_BASE_API}${icon}` : dataSectionDefaultIcon;
  return new URL(path, window.location.origin).href;
}
</script>

<style scoped lang="scss">
.app-container .pagecont-bottom { min-height: calc(100vh - 240px); margin-top: 15px; }
.entity-section { display: flex; flex-direction: column; }
.detail-tabs { flex: 1; }
</style>
