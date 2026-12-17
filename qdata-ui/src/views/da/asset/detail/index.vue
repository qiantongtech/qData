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
      :data="daAssetDetail"
      :header="{
        className: 'clearfixs',
        idKey: 'id',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: da_assets_status,
      }"
      :items="detailItems"
      :mode="'free'"
    >
      <template #belongInfo="{ data }">
        <div class="flex-center text-ellipsis">
          <img :src="getAssetIconPath(data.themeDomainIcon, 'data-section-default-icon-small.svg')" alt="" width="16" class="mr5 ml5">
          <span class="mr5">{{ data.dataSectionName || '-' }}</span>
          <span class="mr5"> / </span>
          <span>{{ data.themeDomainName || '-' }}</span>
        </div>
      </template>
      <template #dataSection="{ data }">
        <div class="flex-center text-ellipsis">
          <img :src="getAssetIconPath(data.dataSectionIcon, 'data-section-default-icon-small.svg')" alt="" width="16" class="mr5">
          <span>{{ data.dataSectionName || '-' }}</span>
        </div>
      </template>
    </DetailInfo>
    <div class="pagecont-bottom">
      <el-tabs
        v-model="activeName"
        class="demo-tabs"
        v-if="
          !daAssetDetail.daAssetFiles ||
          ['.xlsx', '.xls', '.csv'].includes(daAssetDetail.daAssetFiles.type)
        "
      >
        <qt-tab-pane
          v-for="pane in tabPanes"
          :key="pane.name"
          :label="pane.label"
          :name="pane.name"
          :tip="pane.tip"
        >
          <component
            v-if="activeName === pane.name"
            :is="pane.component"
            v-bind="pane.props || {}"
            :form1="daAssetDetail"
          />
        </qt-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>
<script setup name="DaAsset">
import { getDaAsset } from "@/api/da/asset/asset";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import DetailInfo from "@/components/QtDetailHeader/index.vue";
import ComponentOne from "./table/column.vue";
import DataQualityControl from "./table/quality.vue";
import ComponentTwo from "./table/preview.vue";
import ComponentThree from "./api/simulation.vue";
import authParams from "./api/authParams";
import RequestParamsForm from "./api/requestParamsForm";
import ResponseFormatConfig from "./api/responseFormatConfig";
import info from "./info.vue";
import { formatHierarchyDisplayName, getTableTypeIconPath, getAssetIconPath, formatTableTypeDictWithIcon } from "@/utils/dm/utils";
import {
  ref,
  reactive,
  computed,
  getCurrentInstance,
  watch,
  onMounted,
  onBeforeUnmount,
  toRefs,
  onActivated,
} from "vue";

const { proxy } = getCurrentInstance();
const {
  da_assets_status,
  da_asset_gis_type,
  da_asset_api_method,
  da_asset_type,
  dm_table_type,
  dm_model_data_timeliness,
} = proxy.useDict(
  "da_assets_status",
  "da_asset_gis_type",
  "da_asset_api_method",
  "da_asset_type",
  "dm_table_type",
  "dm_model_data_timeliness"
  );

const tableTypeDict = computed(() => formatTableTypeDictWithIcon(dm_table_type.value || []));

const activeName = ref("0");

const detailItems = computed(() => {
  const data = daAssetDetail.value;
  const type = String(data.type);

  if (type === "1") {
    // 数据库表
    return [
      { label: "表名称", key: "tableName", ellipsisClass: "ellipsis" },
      {
        label: "资产类型",
        key: "type",
        dictOptions: da_asset_type.value,
        ellipsisClass: "ellipsis",
      },
      {
        label: "归属信息",
        key: "belongInfo",
        slot: "belongInfo",
        ellipsisClass: "ellipsis",
      },
      { label: "描述", key: "description", span: 24, ellipsisClass: "ellipsis",className: "mt2 mb2", },
      {
        label: "表类型",
        key: "tableType",
        dictOptions: tableTypeDict.value,
        ellipsisClass: "ellipsis",
      },
      {
        label: "数据时效",
        key: "dataTimeliness",
        dictOptions: dm_model_data_timeliness.value,
        ellipsisClass: "ellipsis",
      },
      { label: "更新时间", key: "updateTime", ellipsisClass: "ellipsis" },
    ];
  } else if (type === "2") {
    // API
    return [
      { label: "应用名称", key: "appName", ellipsisClass: "ellipsis" },
      {
        label: "业务板块",
        key: "dataSection",
        slot: "dataSection",
        ellipsisClass: "ellipsis",
      },
      { label: "主题域", key: "themeDomainName", ellipsisClass: "ellipsis" },
      { label: "描述", key: "description", span: 24, ellipsisClass: "ellipsis" ,className: "mt2 mb2",},
      { label: "创建人", key: "createBy", ellipsisClass: "ellipsis" },
      { label: "创建时间", key: "createTime", ellipsisClass: "ellipsis" },
      { label: "更新时间", key: "updateTime", ellipsisClass: "ellipsis" },
    ];
  } else if (type === "7" || type === "4") {
    // 文件
    return [
      { label: "文件名称", key: "name", ellipsisClass: "ellipsis" },
      {
        label: "业务板块",
        key: "dataSection",
        slot: "dataSection",
        ellipsisClass: "ellipsis",
      },
      { label: "主题域", key: "themeDomainName", ellipsisClass: "ellipsis" },
      { label: "描述", key: "description", span: 24, ellipsisClass: "ellipsis" ,className: "mt2 mb2",},
      { label: "创建人", key: "createBy", ellipsisClass: "ellipsis" },
      { label: "创建时间", key: "createTime", ellipsisClass: "ellipsis" },
      { label: "更新时间", key: "updateTime", ellipsisClass: "ellipsis" },
    ];
  }

  // 默认展示
  return [
    { label: "所属类目", key: "catName", ellipsisClass: "ellipsis" },
    {
      label: "资产类型",
      key: "type",
      dictOptions: da_asset_type.value,
      ellipsisClass: "ellipsis",
    },
    {
      label: "所属主题",
      formatter: (_, data) =>
        Array.isArray(data?.daAssetThemeRelList) &&
        data.daAssetThemeRelList.length
          ? data.daAssetThemeRelList.map((ele) => ele.themeName).join(", ")
          : "-",
      ellipsisClass: "ellipsis",
    },
  ];
});

// 计算属性生成 tab pane 数组
const tabPanes = computed(() => {
  console.log(
    "🚀 ~ tabPanes ~ daAssetDetail.value.type:",
    daAssetDetail.value.type
  );
  switch (daAssetDetail.value.type) {
    case "1":
      return [
        {
          label: "资产字段",
          name: "0",
          component: ComponentOne,
          tip: {
            content:
              "查看和编辑该资产的所有字段信息，包括中文名、英文名、类型、长度等",
          },
        },
        {
          label: "资产预览",
          name: "2",
          component: ComponentTwo,
          tip: { content: "查看该资产的实时数据样例，帮助理解数据内容" },
        },
        {
          label: "资产质量",
          name: "3",
          component: DataQualityControl,
          tip: {
            content: "查看该资产的数据质量指标，如完整性、准确性、一致性等",
          },
        },
        {
          label: "资产概览",
          name: "5",
          component: info,
          tip: {
            content: "查看该资产的整体信息，如创建时间 、责任人、访问次数等",
          },
        },
      ];
    case "2":
      return [
        {
          label: "鉴权参数",
          name: "0",
          component: authParams,
          tip: {
            content:
              "查看调用该接口所需的认证信息，如 Token、AppKey、签名算法等",
          },
        },
        {
          label: "请求参数",
          name: "1",
          component: RequestParamsForm,
          tip: {
            content: "查看调用该接口时需要传入的参数，如 key、location 等",
          },
        },
        {
          label: "返回格式",
          name: "2",
          component: ResponseFormatConfig,
          tip: {
            content:
              "查看接口返回的数据结构，如 JSON、XML 格式，包含字段名、类型、示例等",
          },
        },
        {
          label: "预览数据",
          name: "3",
          component: ComponentThree,
          tip: { content: "查看该接口的实际返回数据样例，帮助理解数据内容" },
        },
        {
          label: "资产概览",
          name: "4",
          component: info,
          tip: {
            content: "查看该资产的整体信息，如创建时间、责任人、访问次数等",
          },
        },
      ];
    case "3":
      return [{ label: "资产概览", name: "0", component: info }];
    case "4":
      return [
        { label: "资产概览", name: "0", component: info },
        { label: "资产预览", name: "1", component: ComponentTwo },
      ];
    case "7":
      return [{ label: "资产概览", name: "0", component: info }];
    default:
  }
});
const showSearch = ref(true);
const route = useRoute();
let id = route.query.id || null;
// 监听 id 变化
watch(
  () => route.query.id,
  (newId) => {
    id = newId || null; // 如果 id 为空，使用默认值 1
    getDaAssetDetailById();
  },
  { immediate: true } // `immediate` 为 true 表示页面加载时也会立即执行一次 watch
);
const data = reactive({
  daAssetDetail: {},
  form: {},
});

const { daAssetDetail } = toRefs(data);

/** 复杂详情页面上方表单查询 */
function getDaAssetDetailById() {
  if (!id) {
    return;
  }
  const _id = id;
  getDaAsset(_id).then((response) => {
    daAssetDetail.value = response.data;
  });
}

onActivated(() => {
  activeName.value = "0";
  getDaAssetDetailById();
});
onBeforeUnmount(() => {
  // 清空参数或重置状态
  data.daAssetDetail = {};
  data.form = {};
  activeName.value = "0"; // 重置tab页
});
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
</style>
