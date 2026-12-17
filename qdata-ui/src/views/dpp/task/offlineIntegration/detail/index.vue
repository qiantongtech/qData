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
  <div v-loading="loading" class="app-container">
    <QtDetailInfo
      :data="raw"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'status',
        statusOptions: toValue(dict.dpp_etl_task_status),
      }"
      :items="headerItems"
      mode="free"
    >
      <template #header-status>
        <!-- 草稿态用带图标的标签, 其余沿用任务状态字典 -->
        <StatusTag v-if="raw.status == '-1'" status="draft" />
        <qt-dict-tag
          v-else
          :options="toValue(dict.dpp_etl_task_status)"
          :value="raw.status"
        />
      </template>
      <template #sourceSlot>
        <div class="flex-center detail-endpoint">
          <img
            v-if="endpointIcon(task.source)"
            class="datasource-icon"
            :src="endpointIcon(task.source)"
          />
          <span class="text-ellipsis" :title="endpointPath(task.source)">
            {{ endpointPath(task.source) || "-" }}
          </span>
        </div>
      </template>
      <template #sinkSlot>
        <div class="flex-center detail-endpoint">
          <img
            v-if="endpointIcon(task.sink)"
            class="datasource-icon"
            :src="endpointIcon(task.sink)"
          />
          <span class="text-ellipsis" :title="endpointPath(task.sink)">
            {{ endpointPath(task.sink) || "-" }}
          </span>
        </div>
      </template>
    </QtDetailInfo>

    <div class="pagecont-bottom">
      <el-tabs v-model="activeTab" class="demo-tabs">
        <el-tab-pane label="输入配置" name="source">
          <EndpointDetail
            :connector-id="task.source.connectorId"
            direction="source"
            :endpoint="task.source"
            :task="task"
            :raw="raw"
          />
        </el-tab-pane>

        <el-tab-pane label="输出配置" name="sink">
          <EndpointDetail
            :connector-id="task.sink.connectorId"
            direction="sink"
            :endpoint="task.sink"
            :task="task"
            :raw="raw"
          />
        </el-tab-pane>

        <el-tab-pane label="字段映射" name="mapping">
          <FieldMapping
            v-model="task.mappings"
            :source-fields="task.source.fields"
            :sink-fields="task.sink.fields"
            readonly
          />
          <FieldRules
            v-model="task.fieldRules"
            :source-fields="task.source.fields"
            readonly
            class="rules-gap"
          />
        </el-tab-pane>

        <el-tab-pane label="运行管理" name="run">
          <section
            v-for="(group, index) in runGroups"
            :key="group.title"
            :class="index > 0 ? 'mt15' : ''"
          >
            <div class="h2-titles row-full mb15">
              {{ group.title }}
            </div>
            <QtDescriptionsInfo
              :data="{}"
              :items="group.items"
              :column="2"
              :border="true"
              class="basicInfo"
            />
          </section>
        </el-tab-pane>

        <el-tab-pane label="执行实例" name="instances">
          <OfflineInstanceList
            :task-id="taskId"
            embedded
            hide-detail
            tip="展示当前离线同步任务的历史执行实例，每次执行任务时自动生成记录，可查看实例的执行状态、运行时长及运行日志，便于追踪任务执行情况和排查异常。"
          />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="OfflineSyncDetail">
import { computed, getCurrentInstance, onMounted, ref, toValue } from "vue";
import { useRoute } from "vue-router";
import { ElMessage } from "element-plus";

import { getDatasourceIcon } from "@/utils/datasource";
import { formatScheduleTime } from "@/utils/cronUtils";
import { getDBSyncTaskDetail } from "@/api/dpp/task/offlineIntegration.js";

import {
  EXECUTION_MODE_OPTIONS,
  SCHEDULE_MODE_OPTIONS,
  createEmptyTask,
  limitText,
  withUnit,
} from "../model.js";
import { normalizeBackendDetail } from "../payload.js";
import { getConnector } from "../connectors/index.js";

import EndpointDetail from "./components/endpointDetail.vue";
import FieldMapping from "../../components/fieldMapping.vue";
import FieldRules from "../../components/fieldRules.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import OfflineInstanceList from "@/views/dpp/instance/offlineIntegration/index.vue";

const { proxy } = getCurrentInstance();
const dict = proxy.useDict("dpp_etl_task_status");

const route = useRoute();

const taskId = computed(() => route.query.id);
const raw = ref({});
const task = ref(createEmptyTask());
const loading = ref(false);
const activeTab = ref("source");

// 头部信息行: 两端数据源走插槽带图标, 其余展示接口返回的任务字段
const headerItems = computed(() => [
  { label: "来源数据源", slot: "sourceSlot" },
  { label: "目标数据源", slot: "sinkSlot" },
  { label: "任务类目", key: "catName" },
  {
    label: "描述",
    key: "description",
    span: 24,
    ellipsisClass: "ellipsis",
    className: "mt2 mb2",
  },
  {
    label: "创建人",
    formatter: (_, data) =>
      proxy.formatPersonContact(data.createBy, data.contactNumber),
  },
  {
    label: "负责人",
    formatter: (_, data) =>
      proxy.formatPersonContact(data.personChargeName, data.contactNumber),
  },
  { label: "创建时间", key: "createTime", type: "time" },
]);

// 调度块: 手动执行没有 Cron 与调度配置方式, 调度状态沿用任务状态字典
const scheduleItems = computed(() => {
  const items = [
    {
      label: "执行方式",
      value: task.value.executionMode,
      dictOptions: EXECUTION_MODE_OPTIONS,
    },
  ];
  if (task.value.executionMode === "CRON") {
    items.push(
      {
        label: "调度配置方式",
        value: task.value.schedule?.mode,
        dictOptions: SCHEDULE_MODE_OPTIONS,
      },
      {
        label: "调度周期",
        value: formatScheduleTime(task.value.schedule?.cronExpression),
      }
    );
  }
  items.push({
    label: "调度状态",
    value: task.value.releaseState === "1" ? "1" : "0",
    dictOptions: toValue(dict.dpp_etl_task_status),
  });
  return items;
});

// 运行管理分组: 首组复用调度配置项, 并行度取原值, 资源上限的 -1 按不限制展示
const runGroups = computed(() => {
  const run = task.value.runConfig || {};
  return [
    { title: "调度配置", items: scheduleItems.value },
    {
      title: "运行配置",
      items: [
        { label: "全局并行度", value: run.parallelism },
        { label: "Source并行度", value: run.sourceParallelism },
        { label: "Sink并行度", value: run.sinkParallelism },
      ],
    },
    {
      title: "运行参数",
      items: [
        { label: "失败重试次数", value: withUnit(run.failRetryTimes, "次") },
        { label: "失败重试间隔", value: withUnit(run.failRetryInterval, "秒") },
        { label: "CPU配额", value: limitText(run.cpuQuota, "%") },
        { label: "最大内存", value: limitText(run.maxMemory, "MB") },
        { label: "延时执行时间", value: limitText(run.delayExecTime, "分") },
      ],
    },
  ];
});

/**
 * 端点的本端对象名: 各连接器表单的表/目标表/路径/主题键里取第一个有值的
 * @param {Object} config 端点配置
 * @returns {String} 对象名
 */
function endpointObject(config = {}) {
  const tables = Array.isArray(config.tables)
    ? config.tables.filter(Boolean)
    : [];
  const table =
    config.target_table_mode === "new"
      ? config.target_table_name
      : config.target_table;
  return (
    [
      tables.join("、"),
      table,
      config.target_table_name,
      config.path,
      config.topic,
    ].find(Boolean) || ""
  );
}

/**
 * 端点的数据源展示: 连接名 / 库 / 本端对象, 未选连接时退回连接器声明的类型名
 * @param {Object} endpoint 端点业务结构
 * @returns {String} 展示文本
 */
function endpointPath(endpoint) {
  const config = endpoint.config || {};
  return (
    [
      config.datasourceName || config.datasourceType,
      config.targetDatabase || config.database,
      endpointObject(config),
    ]
      .filter(Boolean)
      .join(" / ") ||
    getConnector(endpoint.connectorId)?.label ||
    ""
  );
}

/**
 * 端点的数据源图标: 按平台数据源类型取, 缺失时退回连接器声明的类型
 * @param {Object} endpoint 端点业务结构
 * @returns {String} 图标地址
 */
function endpointIcon(endpoint) {
  return getDatasourceIcon(
    endpoint.config?.datasourceType || endpoint.connectorId || ""
  );
}

/**
 * 按 id 拉详情, 原始返回供头部展示, 业务配置快照归一化后供各页签只读渲染。
 * 详细版.md 14.2 / 14.3: 回填只读保存下来的业务配置, 不反向解析 SeaTunnel 执行配置。
 */
async function loadDetail() {
  if (!taskId.value) return;

  loading.value = true;
  try {
    const res = await getDBSyncTaskDetail(taskId.value);
    if (Number(res?.code) !== 200 || !res.data) {
      ElMessage.error(res?.msg || "任务详情加载失败");
      return;
    }
    raw.value = res.data;
    // 草稿任务没有节点快照, normalizeBackendDetail 会退回 draftJson 摘要还原两端类型
    task.value = normalizeBackendDetail(res.data).task;
  } finally {
    loading.value = false;
  }
}

onMounted(loadDetail);
</script>

<style lang="scss" scoped>
/* flex 子项默认 min-width:auto 撑不开省略号, 需显式归零 */
.detail-endpoint {
  min-width: 0;

  .text-ellipsis {
    min-width: 0;
  }
}

/* 字段映射根节点带 -15px 下边距(编辑器页排版需要), 这里补偿回真实 15px 间距 */
.rules-gap {
  margin-top: 30px;
}
</style>
