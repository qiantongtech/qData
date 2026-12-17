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
      :data="daAssetDetail"
      :header="{
        className: 'clearfixs',
        idKey: 'assetId',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: da_assetmart_apply_status,
      }"
      :items="detailItems"
      mode="free"
    >
      <template #martType="{ data }">
        <qt-dict-tag
          v-for="(type, index) in (data.martType || '')
            .split(',')
            .filter(type => type && !['3'].includes(type))"
          :key="index"
          :options="toValue(da_asset_mart_type)"
          :value="type"
          style="margin-right: var(--qt-space-2)"
        />
      </template>
      <template #frequency="{ data }">
        <qt-dict-tag
          :options="toValue(da_asset_mart_frequency)"
          :value="data.frequency"
        />
      </template>
      <template #belongInfo="{ data }">
        <div class="flex-center text-ellipsis">
          <img
            :src="
              getAssetIconPath(
                data.themeDomainIcon,
                'data-section-default-icon-small.svg'
              )
            "
            alt=""
            width="16"
            class="mr5 ml5"
          />
          <span class="mr5">{{ data.dataSectionName || "-" }}</span>
          <span class="mr5"> / </span>
          <span>{{ data.themeDomainName || "-" }}</span>
        </div>
      </template>
    </qt-detail-header>
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <qt-tab-pane
          v-for="pane in tabPanes"
          :key="pane.name"
          :label="pane.label"
          :name="pane.name"
          :tip="pane.tip"
        >
          <component
            v-if="
              activeName === pane.name &&
              (daAssetDetail.status == 3 ||
                route.name === 'assetMartAuditetail')
            "
            :is="pane.component"
            :form1="daAssetDetail"
            :asset-id="daAssetDetail.realAssetId"
            :show-actions="pane.component == ComponentOne ? false : undefined"
            :is-from-mart="pane.component == ComponentTwo ? true : undefined"
          />
          <el-empty description="暂无权限" v-else>
            <el-button
              v-if="
                route.name !== 'assetMartAuditetail' &&
                ['1', '4', '6', null].includes(daAssetDetail.applyStatus)
              "
              type="primary"
              @click="handleApplyClick"
              v-hasPermi="['da:assetmartapply:add']"
            >
              <i class="iconfont-mini icon-xinzeng mr5"></i>
              申请权限
            </el-button>
          </el-empty>
        </qt-tab-pane>
      </el-tabs>
    </div>
    <ApplyDialog
      v-model:visible="applyDialogVisible"
      :asset-id="id"
      :asset-name="daAssetDetail.name"
      @success="handleApplySuccess"
    />
  </div>
</template>
<script setup name="DaAsset">
import { getAssetMart } from "@/api/da/assetMart/assetMart";
import { useRoute } from "vue-router";
import {
  toValue,
  ref,
  reactive,
  computed,
  watch,
  getCurrentInstance,
  onActivated,
  onBeforeUnmount,
  toRefs,
} from "vue";
import QtDetailHeader from "@/components/QtDetailHeader/index.vue";
import ComponentOne from "@/views/da/asset/detail/table/column.vue";
import ComponentTwo from "@/views/da/asset/detail/table/preview.vue";
import ComponentFour from "@/views/da/asset/detail/file/index.vue";
import overview from "./overview.vue";
import ApiParameter from "./apiParameter.vue";
import QtTagGroup from "@/components/QtTagGroup/index.vue";
import { getAssetIconPath } from "@/utils/dm/utils";
import ApplyDialog from "@/views/da/assetMartApply/ApplyDialog.vue";

const { proxy } = getCurrentInstance();
const {
  da_assets_status,
  da_asset_gis_type,
  da_asset_api_method,
  da_asset_type,
  table_type,
  da_asset_mart_type,
  da_asset_mart_frequency,
  da_assetmart_apply_status,
} = proxy.useDict(
  "da_assets_status",
  "da_asset_gis_type",
  "da_asset_api_method",
  "da_asset_type",
  "table_type",
  "da_asset_mart_type",
  "da_asset_mart_frequency",
  "da_assetmart_apply_status"
);

const applyDialogVisible = ref(false);
const applyId = ref(null);

function handleApplyClick() {
  applyDialogVisible.value = true;
}

function handleApplySuccess() {
  getDaAssetDetailById();
}
const activeName = ref("1");
const showSearch = ref(true);
const route = useRoute();
let id = route.query.id || null;

const data = reactive({
  daAssetDetail: {},
  form: {},
});

const { daAssetDetail } = toRefs(data);

function handleClick(tab) {
  console.log("Tab clicked:", tab);
}

const detailItems = computed(() => {
  const commonItems = [
    {
      label: "资产名称",
      key: "assetName",
      ellipsisClass: "ellipsis",
    },
    { label: "所属集市", key: "catName", ellipsisClass: "ellipsis" },
    {
      label: "归属信息",
      key: "belongInfo",
      slot: "belongInfo",
      ellipsisClass: "ellipsis",
    },
    {
      label: "资产类型",
      key: "type",
      dictOptions: da_asset_type.value,
      ellipsisClass: "ellipsis",
      className: "mt2 mb2",
    },
    {
      label: "更新频率",
      slot: "frequency",
      className: "mt2 mb2",
    },
    {
      label: "交付形态",
      slot: "martType",
      className: "mt2 mb2",
    },

    {
      label: "数据量",
      key: "dataCount",
      ellipsisClass: "ellipsis",
      formatter: (value) => value || "-",
    },
    {
      label: "创建时间",
      key: "createTime",
      ellipsisClass: "ellipsis",
    },
  ];

  return commonItems;
});

// 计算属性生成 tab pane 数组
const tabPanes = computed(() => {
  const martTypeStr = daAssetDetail.value.martType || "";
  const martTypes = martTypeStr.split(",").filter(Boolean);

  const paneMap = {
    1: [
      {
        label: "资产字段",
        name: "1",
        component: ComponentOne,
        tip: {
          content:
            "查看和编辑该资产的所有字段信息，包括中文名、英文名、类型、长度等",
        },
      },
      {
        label: "数据预览",
        name: "2",
        component: ComponentTwo,
        tip: { content: "查看该资产的实时数据样例，帮助理解数据内容" },
      },
    ],
    2: [
      {
        label: "API接口文档",
        name: "3",
        component: ApiParameter,
        tip: { content: "查看该接口的实际返回数据样例，帮助理解数据内容" },
      },
    ],
    3: [{ label: "文件", name: "4", component: ComponentFour }],
    6: [{ label: "资产字段", name: "1", component: ComponentOne }],
  };

  const allPanes = [];
  const seenNames = new Set();

  for (const type of martTypes) {
    const panes = paneMap[type];
    if (panes) {
      for (const pane of panes) {
        if (!seenNames.has(pane.name)) {
          seenNames.add(pane.name);
          allPanes.push(pane);
        }
      }
    }
  }

  return allPanes;
});

// 监听 id 和 applyId 变化
watch(
  [() => route.query.id, () => route.query.applyId],
  ([newId, newApplyId]) => {
    id = newId || null;
    applyId.value = newApplyId || null;
    getDaAssetDetailById();
  },
  { immediate: true }
);

// 监听 tabPanes 变化，默认选中第一个
watch(
  tabPanes,
  (newPanes) => {
    if (newPanes.length > 0) {
      if (!newPanes.find((p) => p.name === activeName.value)) {
        activeName.value = newPanes[0].name;
      }
    }
  },
  { immediate: true, deep: true }
);

/** 复杂详情页面上方表单查询 */
function getDaAssetDetailById() {
  if (!id) {
    return;
  }
  const _id = id;
  getAssetMart(_id, applyId.value || 0).then((response) => {
    const martData = response.data;
    const assetData = martData.assetRespVO || {};
    daAssetDetail.value = {
      ...assetData,
      assetId: martData.id,
      realAssetId: martData.assetId || assetData.id,
      name: martData.name,
      assetName: assetData.name,
      catName: martData.catName,
      martType: martData.martType,
      relatedApi: martData.relatedApi,
      createTime: martData.createTime,
      updateTime: martData.updateTime,
      status: martData.status,
      frequency: martData.frequency,
      applyStatus: martData.applyStatus,
    };
  });
}

onBeforeUnmount(() => {
  // 清空参数或重置状态
  data.daAssetDetail = {};
  data.form = {};
  activeName.value = ""; // 重置tab页
});
// listDaAssetColumn();
</script>
<style lang="scss" scoped>
.li-type {
  display: flex;
  align-items: center;

  img {
    width: 18px;
    margin: 0 5px;
  }
}
.pagecont-bottom {
  min-height: calc(100vh - 340px) !important;
}

:deep(.infotop-row-value) {
  height: auto !important;
  min-height: 40px;
  align-items: flex-start;
  padding-top: 7px;
  padding-bottom: 7px;
}

.emptyBg {
  color: var(--qt-text-secondary);
  font-size: var(--qt-font-size-base);
}
</style>
