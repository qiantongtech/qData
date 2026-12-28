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
    <qt-detail-info
      v-loading="loading"
      :data="detail"
      :header="{
        idKey: 'instanceIndex',
        nameKey: 'name',
      }"
      :items="propertyItems"
      mode="free"
    >
      <template #header-status="{ data }">
        <StatusTag v-if="data.id" :status="data.currentStatus" />
      </template>
      <template #sourceSlot="{ data }">
        <div class="flex-center instance-detail__endpoint">
          <img
            v-if="getDatasourceIcon(data.sourceType)"
            class="instance-detail__ds-icon"
            :src="getDatasourceIcon(data.sourceType)"
          />
          <span class="text-ellipsis" :title="data.sourceLabel">
            {{ data.sourceLabel || "-" }}
          </span>
        </div>
      </template>
      <template #sinkSlot="{ data }">
        <div class="flex-center instance-detail__endpoint">
          <img
            v-if="getDatasourceIcon(data.sinkType)"
            class="instance-detail__ds-icon"
            :src="getDatasourceIcon(data.sinkType)"
          />
          <span class="text-ellipsis" :title="data.sinkLabel">
            {{ data.sinkLabel || "-" }}
          </span>
        </div>
      </template>
    </qt-detail-info>

    <div class="pagecont-bottom">
      <el-tabs v-model="activeName">
        <el-tab-pane label="运行指标" name="metrics">
          <run-metrics
            :instance-id="detail.id"
            :status="detail.currentStatus"
            :process-type="'1'"
          />
        </el-tab-pane>
        <el-tab-pane label="运行日志" name="log" lazy>
          <run-log
            :instance="detail"
            actions-left
            :fetch-log="getSynchronizeInstanceLog"
            :download-url="LOG_DOWNLOAD_URL"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="RealtimeSyncInstanceDetail">
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import RunLog from "../../components/runLog.vue";
import RunMetrics from "../components/runMetrics.vue";
import { getDatasourceIcon, getDatasourceTypeLabel } from "@/utils/datasource";
import {
  LOG_DOWNLOAD_URL,
  getSynchronizeInstance,
  getSynchronizeInstanceLog,
} from "@/api/dpp/instance/synchronize.js";
import { getDBSyncTaskDetail } from "@/api/dpp/task/offlineIntegration.js";
import { readBusinessDetail } from "@/views/dpp/task/synchronizeTask/payload.js";
import { readSyncBusinessDetail } from "@/views/dpp/task/synchronizeTask/payload/offlineRequest.js";
import { formatInstanceDuration } from "@/utils/dpp/model.js";

const route = useRoute();

const instanceId = route.query.id;
// 列表页传入的行号, 头部编号方块展示行号而非原始 id
const instanceIndex = route.query.index;
const detail = ref({});
const loading = ref(false);
const activeName = ref("metrics");

const propertyItems = computed(() => [
  { label: "来源数据源", slot: "sourceSlot" },
  { label: "目标数据源", slot: "sinkSlot" },
  { label: "任务类目", key: "catName" },
  {
    label: "运行时长",
    formatter: formatInstanceDuration,
  },
  {
    label: "创建人",
    formatter: (data, _, proxy) =>
      proxy.formatPersonContact(data.createBy, data.createPhone),
  },
  { label: "启动时间", key: "startTime", type: "time" },
]);

// 端点展示名: 数据连接/库/对象, 缺连接名时退回数据源类型
function endpointLabel(endpoint = {}) {
  const config = endpoint.config || {};
  const object = [
    config.tables?.[0],
    config.target_table,
    config.target_table_name,
    config.path,
    config.topic,
  ].find(Boolean);
  return (
    [config.datasourceName, config.database, object]
      .filter(Boolean)
      .join(" / ") ||
    getDatasourceTypeLabel(config.datasourceType || endpoint.connectorId)
  );
}

// 实例接口未带两端数据源时, 按整库同步任务的业务配置快照补齐来源/目标
async function loadTaskEndpoints(taskId) {
  if (!taskId) return null;
  try {
    const res = await getDBSyncTaskDetail(taskId);
    if (Number(res?.code) !== 200 || !res.data) return null;
    const business =
      readSyncBusinessDetail(res.data) || readBusinessDetail(res.data);
    if (!business) return null;
    return {
      sourceLabel: endpointLabel(business.source),
      sourceType:
        business.source?.config?.datasourceType || business.source?.connectorId,
      sinkLabel: endpointLabel(business.sink),
      sinkType: business.sink?.config?.datasourceType || business.sink?.connectorId,
    };
  } catch {
    return null;
  }
}

async function loadDetail() {
  if (!instanceId) return;

  loading.value = true;
  try {
    // 整库实时实例固定 processType=1, 走专用详情接口 /dpp/allDbSyncTaskInstance/{id}
    const res = await getSynchronizeInstance(instanceId, "1");
    if (Number(res?.code) !== 200 || !res.data) {
      ElMessage.error("未找到该运行实例");
      return;
    }
    detail.value = { ...res.data, instanceIndex };
    if (!res.data.sourceLabel || !res.data.sinkLabel) {
      const endpoints = await loadTaskEndpoints(res.data.taskId);
      if (endpoints) {
        detail.value = {
          ...detail.value,
          sourceLabel: detail.value.sourceLabel || endpoints.sourceLabel,
          sourceType: detail.value.sourceType || endpoints.sourceType,
          sinkLabel: detail.value.sinkLabel || endpoints.sinkLabel,
          sinkType: detail.value.sinkType || endpoints.sinkType,
        };
      }
    }
  } catch {
    // 请求层已显示错误。
  } finally {
    loading.value = false;
  }
}

onMounted(loadDetail);
</script>

<style lang="scss" scoped>
.instance-detail__ds-icon {
  width: 16px;
  height: 16px;
  margin-right: 6px;
  flex-shrink: 0;
}
</style>
