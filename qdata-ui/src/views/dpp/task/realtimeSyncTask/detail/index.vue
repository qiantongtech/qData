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
        <!-- 输入端与输出端按分组标题 + QtDescriptionsInfo 只读回显:
             分组与字段由 detail/detailGroups.js 按同步方式、连接器声明, 与新增页表单同口径 -->
        <el-tab-pane label="输入配置" name="source" lazy>
          <EndpointDetail
            direction="source"
            :endpoint="task.source"
            :task="task"
          />
        </el-tab-pane>

        <el-tab-pane label="输出配置" name="sink" lazy>
          <EndpointDetail direction="sink" :endpoint="task.sink" :task="task" />
        </el-tab-pane>

        <el-tab-pane
          v-if="task.mappings?.length || task.fieldRules?.length"
          label="字段映射"
          name="mapping"
        >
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
            />
          </section>
        </el-tab-pane>

        <el-tab-pane label="运行实例" name="instances">
          <SynchronizeInstanceList
            :task-id="taskId"
            :process-type="task.processType"
            embedded
            hide-detail
            tip="展示当前整库同步任务的历史运行实例，每次执行任务时自动生成记录，可查看实例的执行状态、运行时长及运行日志，便于追踪任务执行情况和排查异常。"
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
import { getDBSyncTaskDetail } from "@/api/dpp/task/offlineIntegration.js";

import {
  createEmptyTask,
  withUnit,
} from "../model.js";
import { parseTaskDetail, readBusinessDetail } from "../payload.js";
import {
  parseOfflineTaskDetail,
  readSyncBusinessDetail,
} from "../payload/offlineRequest.js";
import { getConnector } from "../connectors/index.js";

import EndpointDetail from "./components/endpointDetail.vue";
import FieldMapping from "../../components/fieldMapping.vue";
import FieldRules from "../../components/fieldRules.vue";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import SynchronizeInstanceList from "@/views/dpp/instance/synchronize/index.vue";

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
    label: "负责人",
    formatter: (_, data) =>
      proxy.formatPersonContact(data.personChargeName, data.contactNumber),
  },
  {
    label: "创建人",
    formatter: (_, data) =>
      proxy.formatPersonContact(data.createBy, data.contactNumber),
  },
  { label: "创建时间", key: "createTime", type: "time" },
]);

// 运行管理分组: 并行度取原值, 检查点与异常恢复按开关文案展示
const runGroups = computed(() => {
  const run = task.value.runConfig || {};
  return [
    {
      title: "运行配置",
      items: [
        { label: "全局并行度", value: run.parallelism },
        { label: "读取并行度", value: run.sourceParallelism },
        { label: "写入并行度", value: run.sinkParallelism },
      ],
    },
    {
      title: "检查点配置",
      items: [
        {
          label: "检查点状态",
          value: run.checkpointEnabled === false ? "禁用" : "启用",
        },
        ...(run.checkpointEnabled === false
          ? []
          : [
              { label: "检查点间隔", value: withUnit(run.checkpointInterval, "秒") },
              { label: "检查点超时", value: withUnit(run.checkpointTimeout, "秒") },
            ]),
      ],
    },
    {
      title: "异常恢复配置",
      items: [
        {
          label: "自动恢复",
          value: run.autoRestore === false ? "禁用" : "启用",
        },
        ...(run.autoRestore === false
          ? []
          : [
              {
                label: "最大恢复次数",
                value: withUnit(run.maxRestoreTimes, "次"),
              },
              { label: "恢复间隔", value: withUnit(run.restoreDelay, "秒") },
            ]),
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
  return (
    [
      config.tables?.[0],
      config.target_table,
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
    const business =
      readSyncBusinessDetail(res.data) || readBusinessDetail(res.data);
    if (!business) {
      ElMessage.warning("该任务缺少业务配置快照，无法回显");
      return;
    }
    const parsed =
      business.processType === "1" ||
      business.mappings?.length ||
      business.fieldRules?.length
        ? { ...parseTaskDetail(business), processType: business.processType }
        : parseOfflineTaskDetail(business);
    // 同步表清单随任务快照一起下发给两端只读配置, 不再回调数据源实时查询
    task.value = {
      ...parsed,
      excludedTables: business.excludedTables || [],
      sourceTables: (business.sourceTables || []).map((item) => ({ ...item })),
    };
    raw.value = {
      ...res.data,
      description: business.description ?? res.data.description,
      contactNumber: business.contactNumber ?? res.data.contactNumber,
      personChargeName:
        business.personChargeName ||
        (business.personCharge == null ||
        String(business.personCharge) === String(res.data.personCharge)
          ? res.data.personChargeName || res.data.personCharge
          : business.personCharge),
    };
  } finally {
    loading.value = false;
  }
}

onMounted(loadDetail);
</script>

<style lang="scss" scoped>
/* 字段映射根节点带 -15px 下边距(编辑器页排版需要), 这里补偿回真实 15px 间距 */
.rules-gap {
  margin-top: 30px;
}
</style>
