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
      mode="free"
    >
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
      <template #statisticsStr="{ data }">
        <div class="flex-center text-ellipsis">
          <qt-tag-clamp
            v-if="data.statisticsStr"
            :maxLines="1"
            :tags="
              Array.isArray(data.statisticsStr)
                ? data.statisticsStr.map((i) => i.name)
                : typeof data.statisticsStr === 'string' &&
                  data.statisticsStr.startsWith('[')
                ? JSON.parse(data.statisticsStr).map((i) => i.name)
                : data.statisticsStr.split(',')
            "
          />
          <span v-else>-</span>
        </div>
      </template>
      <template #columnAndMetricCount="{ data }">
        {{ data.columnCount ?? 0 }} / {{ data.metricCount ?? 0 }}
      </template>
    </qt-detail-header>
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <el-tab-pane label="派生指标字段" name="1" lazy>
          <fieldGroup fieldType="derived" :dpModelDetail="dpModelDetail" />
        </el-tab-pane>
        <el-tab-pane label="时间字段" name="2" lazy>
          <fieldGroup fieldType="time" :dpModelDetail="dpModelDetail" />
        </el-tab-pane>
        <el-tab-pane label="粒度字段" name="3" lazy>
          <fieldGroup fieldType="granularity" :dpModelDetail="dpModelDetail" />
        </el-tab-pane>
        <el-tab-pane label="版本与变更" name="4" >
          <versionChange v-if="activeName === '4'" :dpModelDetail="dpModelDetail" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="SummaryLogicTableDetail">
import {
  ref,
  reactive,
  toRefs,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import { useRoute } from "vue-router";
// 引入字段分组组件（按 fieldType 展示派生指标 / 时间 / 粒度字段）
import fieldGroup from "./fieldGroup.vue";
// 引入版本与变更组件
import versionChange from "@/views/dm/model/components/version/versionChange.vue";
import { getDmModel } from "@/api/dm/model/model";
import { listDmModelColumn } from "@/api/dm/modelColumn/modelColumn";
import QtTagClamp from "@/components/QtTagClamp/index.vue";
import { getAssetIconPath } from "@/utils/dm/utils";
const { proxy } = getCurrentInstance();
const { dp_model_status, dm_model_data_timeliness } = proxy.useDict(
  "dp_model_status",
  "dm_model_data_timeliness"
);

const route = useRoute();

const activeName = ref("1");
const showSearch = ref(true);

const data = reactive({
  dpModelDetail: {},
});

const { dpModelDetail } = toRefs(data);

const detailItems = computed(() => [
  { label: "汇总表英文名", key: "tableNameNotation" },
  { label: "归属信息", key: "belongInfo", slot: "belongInfo" },
  {
    label: "统计时效",
    key: "dataTimeliness",
    dictOptions: dm_model_data_timeliness.value,
  },
  { label: "描述", key: "description", span: 24, className: "row-full mt2 mb2" },
  { label: "统计粒度", key: "statisticsStr", slot: "statisticsStr" ,span: 16, },
  { label: "字段 / 指标数", key: "columnAndMetricCount", slot: "columnAndMetricCount" },
]);

let id = route.query.id || -1;

watch(
  () => route.query.id,
  (newId) => {
    id = newId || -1;
    activeName.value = "1";
    getDetailById();
  },
  { immediate: true }
);

function getDetailById() {
  if (id == -1) return;
  getDmModel(id).then((response) => {
    const resData = response.data || {};
    resData.belongInfo =
      (resData.dataSectionName || "-") +
      " / " +
      (resData.themeDomainName || "-");

    // 调接口拉取列数据并合并到 dpModelDetail
    listDmModelColumn({ tableType: "DWS", modelId: id, pageSize: 500 })
      .then((colRes) => {
        resData.columnList = colRes.data?.rows || [];
        dpModelDetail.value = resData;
      })
      .catch(() => {
        dpModelDetail.value = resData;
      });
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

.separator {
  color: var(--qt-text-secondary);
}
</style>
