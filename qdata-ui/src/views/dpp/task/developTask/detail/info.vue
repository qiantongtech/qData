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
    <div class="h2-titles">基础配置</div>
    <DescriptionsInfo
      :column="2"
      :data="dppEtlTaskDetail"
      :items="baseItems"
      :border="true"
    />
    <div class="h2-titles">其他配置</div>
    <DescriptionsInfo
      :column="2"
      :data="dppEtlTaskDetail"
      :items="otherItems"
      :border="true"
    />
    <div class="h2-titles">参数配置</div>
    <DescriptionsInfo
      :column="2"
      :data="dppEtlTaskDetail"
      :items="paramItems"
      :border="true"
    />
  </div>
</template>
<script setup name="BasicInfo">
import { isPythonScript } from "../taskIcon.js";
import moment from "moment";
import { useI18n } from "vue-i18n";
import { cronToZh } from "@/utils/cronUtils";
import { treeData } from "@/views/dpp/task/developTask/data";
const { t } = useI18n();
const { proxy } = getCurrentInstance();
const { dpp_etl_task_instance } = proxy.useDict("dpp_etl_task_instance");
const props = defineProps({
  dppEtlTaskDetail: {
    type: Object,
    default: () => ({}),
  },
});
const baseTable = [
  {
    key: "taskPriority",
    label: "任务优先级",
    value: "",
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
    value: "",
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
    key: "failRetryTimes",
    label: "失败重试次数",
    value: "",
    tip: {
      content: `
            定义任务失败后的最大自动重试次数。设置合理可避免临时故障导致任务中断<br/>
            失败重试间隔：定义相邻两次失败重试的间隔分钟数。
        `,
      custom: true,
    },
  },
  { key: "failRetryInterval", label: "失败重试间隔", value: "" },
  {
    key: "delayTime",
    label: "延迟执行时间",
    value: "",
    tip: {
      content: `
            定义调度触发后的延迟执行分钟数
        `,
      custom: true,
    },
  },
  { key: "executionType", label: "执行策略", value: "" },
  { key: "contactNumber", label: "联系电话", value: "" },
  { key: "updateBy", label: "更新人", value: "" },
  { key: "updateTime", label: "更新时间", value: "", type: "time" },
  { key: "crontab", label: "策略与调度", value: "" },
  { key: "lastExecuteTime", label: "最近运行时间", value: "", type: "time" },
  { key: "lastExecuteStatus", label: "最近执行结果", value: "" },
  {
    key: "yarnQueue",
    label: "Yarn队列",
    value: "",
    tip: {
      content: `
              Spark 作业提交使用的 Yarn 资源队列
            `,
      custom: true,
    },
  },
  {
    key: "sqlType",
    label: "SQL类型",
    value: "",
    tip: {
      content: `
            选择脚本的执行类型：<br/>
            查询：仅执行 SELECT 语句，返回结果集<br/>
            非查询：执行 INSERT、UPDATE、DELETE、CALL 等非查询语句<br/>
            储存过程：执行存储过程或函数调用
        `,
      custom: true,
    },
  },
];
const sparkFields = [
  { key: "driverCores", label: "Driver核心数", value: "" },
  { key: "driverMemory", label: "Driver内存数", value: "" },
  { key: "numExecutors", label: "Executor数量", value: "" },
  { key: "executorMemory", label: "Executor内存数", value: "" },
  { key: "executorCores", label: "Executor核心数", value: "" },
];
const flinkFields = [
  {
    key: "jobManagerMemory",
    label: "JobManager内存数",
    value: "",
    tip: {
      content: `
                JobManager 是 Flink 集群的主控节点，负责任务调度、容错管理等。
            `,
      custom: true,
    },
  },
  {
    key: "taskManagerMemory",
    label: "TaskManager内存数",
    value: "",
    tip: {
      content: `
            实际执行计算任务的工作节点
        `,
      custom: true,
    },
  },
  {
    key: "slot",
    label: "Slot数量",
    value: "",
    tip: {
      content: `
                TaskManager 可以同时运行的任务线程数
            `,
      custom: true,
    },
  },
  {
    key: "taskManager",
    label: "TaskManager数量",
    value: "",
    tip: {
      content: `
            决定任务的最大并行能力
        `,
      custom: true,
    },
  },
  {
    key: "parallelism",
    label: "并行度",
    value: "",
    tip: {
      content: `
                任务的并行执行程度，即有多少个子任务可以同时运行
            `,
      custom: true,
    },
  },
];
const fileDesc = computed(() => {
  const type = props.dppEtlTaskDetail?.taskType;
  let table = [...baseTable];
  if (type === "SPARK") {
    table = table.concat(sparkFields);
  } else if (type === "FLINK") {
    table = table.concat(flinkFields);
  }
  return table;
});
const sqlTypeText = computed(() => {
  const v = String(props.dppEtlTaskDetail?.sqlType ?? "");
  if (v === "0") return "查询";
  if (v === "1") return "更新";
  return "-";
});
const isPython = computed(() => isPythonScript(props.dppEtlTaskDetail?.typaCode));
const typaName = computed(() => {
  if (isPython.value) return "Python";
  const code = props.dppEtlTaskDetail?.typaCode;
  const item = treeData.find((t) => t.value === code);
  // 脚本类型来自字典 dpp_script_type，内置列表里没有时直接展示字典值
  return item?.label || code || "-";
});
const baseItems = computed(() => {
  const items = [
    {
      label: "任务优先级",
      key: "taskPriority",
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
      label: "Worker分组",
      key: "workerGroup",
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
      label: "失败重试次数",
      key: "failRetryTimes",
      formatter: (v) =>
        v !== null && v !== undefined && v !== "" ? `${v}次` : "-",
      tip: {
        content: `
                定义任务失败后的最大自动重试次数。设置合理可避免临时故障导致任务中断<br/>
                失败重试间隔：定义相邻两次失败重试的间隔分钟数。
            `,
        custom: true,
      },
    },
    {
      label: "失败重试间隔",
      key: "failRetryInterval",
      formatter: (v) =>
        v !== null && v !== undefined && v !== "" ? `${v}分` : "-",
    },
    {
      label: "延迟执行时间",
      key: "delayTime",
      formatter: (v) =>
        v !== null && v !== undefined && v !== "" ? `${v}分` : "-",
      tip: {
        content: `
                定义调度触发后的延迟执行分钟数
            `,
        custom: true,
      },
    },
    { label: "执行策略", key: "executionType" },
    { label: "联系电话", key: "contactNumber" },
    { label: "更新人", key: "updateBy" },
    { label: "更新时间", key: "updateTime", type: "time" },
    {
      label: "策略与调度",
      key: "crontab",
      formatter: (_, data) => cronToZh(data.crontab) || "-",
    },
    { label: "最近运行时间", key: "lastExecuteTime", type: "time" },
    {
      label: "最近执行结果",
      key: "lastExecuteStatus",
      dictOptions: dpp_etl_task_instance.value,
    },
    {
      label: "Yarn队列",
      key: "yarnQueue",
      tip: {
        content: `
                指定该任务提交到 YARN 的哪个队列，用于资源隔离和权限控制。
            `,
        custom: true,
      },
    },
    {
      label: "SQL类型",
      key: "sqlType",
      formatter: () => sqlTypeText.value,
      tip: {
        content: `
                选择脚本的执行类型：<br/>
                查询：仅执行 SELECT 语句，返回结果集<br/>
                非查询：执行 INSERT、UPDATE、DELETE、CALL 等非查询语句<br/>
                储存过程：执行存储过程或函数调用
            `,
        custom: true,
      },
    },
  ];
  const type = props.dppEtlTaskDetail?.taskType;
  if (isPython.value) {
    return items.filter((item) => !["sqlType", "yarnQueue"].includes(item.key));
  }
  if (type === "SPARK") {
    items.push(
      { label: "Driver核心数", key: "driverCores" },
      { label: "Driver内存数", key: "driverMemory" },
      { label: "Executor数量", key: "numExecutors" },
      { label: "Executor内存数", key: "executorMemory" },
      { label: "Executor核心数", key: "executorCores" }
    );
  } else if (type === "FLINK") {
    items.push(
      {
        label: "JobManager内存数",
        key: "jobManagerMemory",
        tip: {
          content: `
                JobManager 是 Flink 集群的主控节点，负责任务调度、容错管理等。
            `,
          custom: true,
        },
      },
      {
        label: "TaskManager内存数",
        key: "taskManagerMemory",
        tip: {
          content: `
                实际执行计算任务的工作节点
            `,
          custom: true,
        },
      },
      {
        label: "Slot数量",
        key: "slot",
        tip: {
          content: `
                TaskManager 可以同时运行的任务线程数
            `,
          custom: true,
        },
      },
      {
        label: "TaskManager数量",
        key: "taskManager",
        tip: {
          content: `
                决定任务的最大并行能力
            `,
          custom: true,
        },
      },
      {
        label: "并行度",
        key: "parallelism",
        tip: {
          content: `
                任务的并行执行程度，即有多少个子任务可以同时运行
            `,
          custom: true,
        },
      }
    );
  }
  return items;
});
const otherItems = computed(() => isPython.value ? [
  { label: t("dpp.python.scriptType"), value: typaName.value },
] : [
  { label: t("dpp.python.scriptType"), value: typaName.value },
  { label: "数据源连接", key: "datasourceId" },
  {
    label: "SQL类型",
    formatter: () => sqlTypeText.value,
    tip: {
      content: `
            选择脚本的执行类型：<br/>
            查询：仅执行 SELECT 语句，返回结果集<br/>
            非查询：执行 INSERT、UPDATE、DELETE、CALL 等非查询语句<br/>
            储存过程：执行存储过程或函数调用
        `,
      custom: true,
    },
  },
  {
    label: "分段执行符号",
    key: "segm",
    tip: {
      content: `
            若脚本包含多个独立SQL语句，可用此符号分隔。<br/>
            示例：;（分号）表示每条语句以分号结尾
        `,
      custom: true,
    },
  },
]);
const paramItems = computed(() => {
  const list = Array.isArray(props.dppEtlTaskDetail?.localParams)
    ? props.dppEtlTaskDetail.localParams
    : [];
  if (!list.length)
    return [
      { label: "参数名", value: "-" },
      { label: "参数类型", value: "-" },
      { label: "参数值", value: "-", span: 2 },
    ];
  const ret = [];
  list.forEach((p) => {
    ret.push({ label: "参数名", value: p?.prop ?? "-" });
    ret.push({ label: "参数类型", value: p?.type ?? "-" });
    ret.push({ label: "参数值", value: p?.value ?? "-", span: 2 });
  });
  return ret;
});
</script>

