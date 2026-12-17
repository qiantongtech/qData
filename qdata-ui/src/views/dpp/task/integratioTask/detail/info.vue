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
  <div class="basicInfo">
    <QtDescriptionsInfo
      :title="''"
      :column="2"
      :data="dppEtlTaskDetail"
      :items="items"
      :border="true"
    >
      <template #status="{ data }">
        <el-tag :type="String(data.status) == '-1' ? 'warning' : 'success'">
          {{ String(data.status) == "-1" ? "草稿" : "完成" }}
        </el-tag>
      </template>
    </QtDescriptionsInfo>
  </div>
</template>
<script setup name="BasicInfo">
import { cronToZh } from "@/utils/cronUtils";
const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance, dpp_etl_task_execution_type } = proxy.useDict(
  "dpp_etl_task_instance",
  "dpp_etl_task_execution_type"
);

const props = defineProps({
  dppEtlTaskDetail: {
    type: Object,
    default: () => ({}),
  },
});

const baseItems = computed(() => [
  { key: "status", label: "配置状态", slot: "status" },
  {
    key: "crontab",
    label: "策略与调度",
    formatter: (v) => cronToZh(v),
    tip: { content: "支持Cron表达式，如 0 0 * * * 表示每天0点执行" },
  },
  {
    key: "executionType",
    label: "执行策略",
    dictOptions: dpp_etl_task_execution_type.value,
    tip: {
      content: `
            控制多个子任务或批次之间的执行顺序，常见选项包括：<br/>
            并行：所有任务同时启动，提升效率<br/>
            串行等待：前一个任务完成后才开始下一个，保证顺序<br/>
            串行抛弃：前一个任务失败则跳过后续任务<br/>
            串行优先：按优先级顺序依次执行
        `,
      custom: true,
    },
  },
  { key: "lastExecuteTime", label: "最近运行时间" },
  {
    key: "lastExecuteStatus",
    label: "最近执行结果",
    dictOptions: dpp_etl_task_instance.value,
  },
  {
    key: "taskPriority",
    label: "任务优先级",
    tip: {
      content: `
            用于资源竞争时确定任务调度顺序，优先级越高越优先执行<br/>
            HIGHEST：最高优先级，立即执行<br/>
            HIGH：高优先级<br/>
            MEDIUM：中等优先级<br/>
            LOW：低优先级<br/>
            LOWEST：最低优先级
        `,
      custom: true,
    },
  },
  {
    key: "workerGroup",
    label: "Worker分组",
    tip: {
      content: `
            指定该任务运行的 Worker 组，用于资源隔离和负载均衡。<br/>
            不同分组可分配不同资源池<br/>
            支持多租户场景下的任务隔离<br/>
            示例：default（默认分组）、data_integration_high（高性能分组）
        `,
      custom: true,
    },
  },
  {
    key: "yarnQueue",
    label: "Yarn队列",
    tip: {
      content: `
            指定该任务提交到 YARN 的哪个队列，用于资源隔离和权限控制。<br/>
            示例：default、data_integration_queue
        `,
      custom: true,
    },
  },
  {
    key: "failRetryTimes",
    label: "失败重试次数",
    tip: {
      content:
        "定义任务失败后的最大自动重试次数。设置合理可避免临时故障导致任务中断",
    },
  },
  { key: "failRetryInterval", label: "失败重试间隔" },
  {
    key: "delayTime",
    label: "延迟执行时间",
    type: "time",
    tip: {
      content: "定义调度触发后的延迟执行分钟数",
    },
  },
  {
    key: "taskType",
    label: "执行引擎",
    tip: {
      content: `
            SPARK：适合批处理、大规模数据计算<br/>
            FLINK：适合流式处理、实时计算<br/>
            示例：若需实时同步，应选“FLINK”；若为每日全量同步，可选“SPARK”
        `,
      custom: true,
    },
  },
]);

const sparkItems = [
  {
    key: "driverCores",
    label: "Driver核心数",
    tip: {
      content: `
            Driver 是任务的主控节点，负责任务调度、任务分发和结果汇总。<br/>
            设置其 CPU 核心数，影响任务启动速度和调度能力。<br/>
            推荐值：1~4，一般任务设为 1 即可<br/>
            复杂任务或大作业可适当提高<br/>
            输入框下方加小字说明：“定义任务节点的执行组织方式”
        `,
      custom: true,
    },
  },
  {
    key: "driverMemory",
    label: "Driver内存数",
    tip: {
      content: `
            Driver 的内存大小，用于存储任务元数据、调度信息等。<br/>
            单位为 MB，如 512m 表示 512MB。<br/>
            小任务：512m<br/>
            大任务：1024m 或更高<br/>
            输入框下方加小字说明：“单个 Spark Executor 的内存大小”
        `,
      custom: true,
    },
  },
  {
    key: "numExecutors",
    label: "Executor数量",
    tip: {
      content: `
            Executor 是实际执行计算任务的工作节点。<br/>
            每个 Executor 可以处理一部分数据，数量越多，并行度越高。<br/>
            推荐值：1~10，根据数据量和集群资源调整<br/>
            示例：2 表示启动 2 个执行节点<br/>
            输入框下方加小字说明：“并行执行的节点数量，决定任务并行度”
        `,
      custom: true,
    },
  },
  {
    key: "executorMemory",
    label: "Executor内存数",
    tip: {
      content: `
            单个 Executor 使用的 CPU 核心数，影响单个节点的处理能力。<br/>
            推荐值：1~8，通常设为 1 或 2<br/>
            多线程任务可设为 2~4<br/>
            输入框下方加小字说明：“单个 Executor 使用的 CPU 核心数”
        `,
      custom: true,
    },
  },
  {
    key: "executorCores",
    label: "Executor核心数",
    tip: {
      content: `
            每个 Executor 的内存大小，用于存储中间计算结果和缓存数据。<br/>
            单位为 MB，如 512m 表示 512MB。<br/>
            小任务：512m<br/>
            大任务：1024m 或更高<br/>
            输入框下方加小字说明：“单个 Spark Executor 的内存大小”
        `,
      custom: true,
    },
  },
];

const flinkItems = [
  { key: "jobManagerMemory", label: "JobManager内存数" },
  { key: "taskManagerMemory", label: "TaskManager内存数" },
  { key: "slot", label: "Slot数量" },
  { key: "taskManager", label: "TaskManager数量" },
  { key: "parallelism", label: "并行度" },
];

const formatDataXMemoryMb = (value) => {
  const matched = String(value ?? "")
    .trim()
    .match(/^(\d+)([mMgG])?$/);
  if (!matched) return "";
  const memoryMb =
    matched[2]?.toLowerCase() === "g"
      ? Number(matched[1]) * 1024
      : matched[1];
  return `${memoryMb} MB`;
};

const dataxItems = [
  {
    key: "xms",
    label: "JVM初始内存",
    formatter: formatDataXMemoryMb,
  },
  {
    key: "xmx",
    label: "JVM最大内存",
    formatter: formatDataXMemoryMb,
  },
  { key: "dataXChannel", label: "Channel并发数" },
  { key: "dataXByteSpeed", label: "字节限速" },
  { key: "dataXRecordSpeed", label: "记录限速" },
  { key: "dataXErrorLimit", label: "脏数据上限" },
];

const items = computed(() => {
  const type = props.dppEtlTaskDetail?.taskType;
  let table = [...baseItems.value];
  if (type === "SPARK") {
    table = table.concat(sparkItems);
  } else if (type === "FLINK") {
    table = table.concat(flinkItems);
  } else if (type === "DATAX") {
    table = table.concat(dataxItems);
  }
  return table;
});
</script>
<style lang="scss" scoped></style>
