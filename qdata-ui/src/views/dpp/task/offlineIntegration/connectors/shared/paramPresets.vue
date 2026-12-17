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
  <div class="param-presets">
    <el-tabs v-if="!isDetail" v-model="activeTab" @tab-change="handleTabChange">
      <el-tab-pane
        v-for="item in PARAM_TABS"
        :key="item.key"
        :label="item.label"
        :name="item.key"
      />
    </el-tabs>
    <qt-table v-bind="tableStore" ref="tableRef">
      <template #name="{ row }">
        <div>{{ row.name }}</div>
        <div class="qt-hint">{{ row.usage }}</div>
      </template>
      <template #paramType="{ row }">
        <qt-dict-tag :options="PARAM_TYPE_TAG_OPTIONS" :value="row.paramType" />
      </template>
      <template #action="{ row }">
        <el-button
          v-if="insertable"
          link
          type="primary"
          icon="EditPen"
          @click="emit('insert', row.expression)"
        >
          插入
        </el-button>
        <el-button
          link
          type="primary"
          icon="DocumentCopy"
          @click="handleCopy(row.expression, $event)"
        >
          复制
        </el-button>
      </template>
    </qt-table>
  </div>
</template>

<script setup name="ParamPresets">
import { getCurrentInstance, reactive, ref } from "vue";
import { writeClipboardText } from "@/directive/common/copyText.js";
import { evaluateParamExample } from "./paramExample.js";

/**
 * 调度参数速查表: 只读展示 DolphinScheduler 内置参数与衍生时间表达式, 复制后粘到过滤条件里使用
 * 表达式与示例值口径对齐官方文档 /zh-cn/docs/3.4.3/guide/parameter/built-in
 * @props mode form=新增/修改页(分类页签, 无参数类型列), detail=详情页(平铺分页, 带参数类型列)
 * @props insertable 是否额外提供「插入」按钮（默认关闭, 不影响其他引用页）
 * @emits insert(expression) 点击「插入」时抛出引用表达式, 由调用方插入到编辑框
 */
const props = defineProps({
  mode: { type: String, default: "form" },
  insertable: { type: Boolean, default: false },
});

const emit = defineEmits(["insert"]);

const isDetail = props.mode === "detail";

const { proxy } = getCurrentInstance();

// 示例值以打开弹窗时的当前时间作为调度时间动态推算; 任务路径、实例 ID 等无法推算的参数保留静态示例
const NOW = new Date();
const DATE_FORMAT = "yyyy-MM-dd";
const TIMESTAMP_FORMAT = "yyyy-MM-dd HH:mm:ss";

const systemRef = (name) => `\${system.${name}}`;
const timeRef = (format) => `$[${format}]`;
const toRows = (list) =>
  list.map(([name, expression, example, usage]) => ({
    name,
    expression,
    example: evaluateParamExample(expression, NOW) ?? example,
    usage,
  }));

const systemParams = toRows([
  [
    "业务日期（前一天）",
    systemRef("biz.date"),
    "20261106",
    "取调度前一个自然日",
  ],
  ["调度日期", systemRef("biz.curdate"), "20261107", "按调度当天取数"],
  ["调度时间", systemRef("datetime"), "20261107020000", "精确到秒的调度时间"],
  [
    "任务执行路径",
    systemRef("task.execute.path"),
    "/tmp/ds/task/39721",
    "本次任务运行时使用的目录",
  ],
  ["任务实例 ID", systemRef("task.instance.id"), "39721", "匹配任务运行批次"],
  [
    "任务定义名称",
    systemRef("task.definition.name"),
    "orders_sync",
    "引用调度任务名称",
  ],
  [
    "任务定义编码",
    systemRef("task.definition.code"),
    "830101",
    "引用调度任务编码",
  ],
  [
    "工作流实例 ID",
    systemRef("workflow.instance.id"),
    "6508",
    "匹配工作流运行批次",
  ],
  [
    "工作流定义名称",
    systemRef("workflow.definition.name"),
    "warehouse_daily",
    "引用所属工作流名称",
  ],
  [
    "工作流定义编码",
    systemRef("workflow.definition.code"),
    "930001",
    "引用所属工作流编码",
  ],
  ["项目名称", systemRef("project.name"), "warehouse", "引用所属项目名称"],
  ["项目编码", systemRef("project.code"), "10001", "引用所属项目编码"],
]);

const formatParams = toRows([
  ["年", timeRef("yyyy"), "2026", "年份字段"],
  ["年月", timeRef("yyyyMM"), "202611", "紧凑月份键"],
  ["年月（带横线）", timeRef("yyyy-MM"), "2026-11", "月份字段"],
  ["日期", timeRef("yyyyMMdd"), "20261107", "紧凑日期键"],
  ["日期（带横线）", timeRef(DATE_FORMAT), "2026-11-07", "日期型字段"],
  ["日期和小时", timeRef("yyyyMMddHH"), "2026110702", "小时分区键"],
  ["时间（紧凑）", timeRef("HHmmss"), "020000", "时分秒编码"],
  ["时间（带冒号）", timeRef("HH:mm:ss"), "02:00:00", "时间型字段"],
  ["日期时间（紧凑）", timeRef("yyyyMMddHHmmss"), "20261107020000", "时间编码"],
  [
    "日期时间",
    timeRef(TIMESTAMP_FORMAT),
    "2026-11-07 02:00:00",
    "时间戳字段的时间边界",
  ],
]);

// 天按整数偏移, 小时按 N/24, 分钟按 N/24/60, 月和年走 add_months
const offsetParams = toRows(
  [
    [
      "一年",
      "add_months(yyyy-MM-dd,-12)",
      "2025-11-07",
      "add_months(yyyy-MM-dd,12)",
      "2027-11-07",
      "每年按 12 个月计算",
    ],
    [
      "一个月",
      "add_months(yyyy-MM-dd,-1)",
      "2026-10-07",
      "add_months(yyyy-MM-dd,1)",
      "2026-12-07",
      "按日历月移动",
    ],
    [
      "一周",
      `${DATE_FORMAT}-7`,
      "2026-10-31",
      `${DATE_FORMAT}+7`,
      "2026-11-14",
      "每周按 7 天计算",
    ],
    [
      "一天",
      `${DATE_FORMAT}-1`,
      "2026-11-06",
      `${DATE_FORMAT}+1`,
      "2026-11-08",
      "按天移动",
    ],
    [
      "一小时",
      `${TIMESTAMP_FORMAT}-1/24`,
      "2026-11-07 01:00:00",
      `${TIMESTAMP_FORMAT}+1/24`,
      "2026-11-07 03:00:00",
      "以天的 1/24 计算",
    ],
    [
      "一分钟",
      `${TIMESTAMP_FORMAT}-1/24/60`,
      "2026-11-07 01:59:00",
      `${TIMESTAMP_FORMAT}+1/24/60`,
      "2026-11-07 02:01:00",
      "以天的 1/1440 计算",
    ],
  ].flatMap(([name, before, beforeValue, after, afterValue, usage]) => [
    [`${name}前`, timeRef(before), beforeValue, usage],
    [`${name}后`, timeRef(after), afterValue, usage],
  ])
);

const calendarParams = toRows([
  ["当天", timeRef(`this_day(${DATE_FORMAT})`), "2026-11-07", "调度日期"],
  [
    "前一天",
    timeRef(`last_day(${DATE_FORMAT})`),
    "2026-11-06",
    "调度日期前一天",
  ],
  [
    "年内周次（周一起算）",
    timeRef(`year_week(${DATE_FORMAT})`),
    "2026-45",
    "返回年和周次",
  ],
  [
    "年内周次（周五起算）",
    timeRef(`year_week(${DATE_FORMAT},5)`),
    "2026-45",
    "1 到 7 分别表示周一到周日",
  ],
  ...[
    [
      "week_first_day",
      "周",
      "周一",
      ["2026-10-26", "2026-11-02", "2026-11-09"],
    ],
    ["week_last_day", "周", "周日", ["2026-11-01", "2026-11-08", "2026-11-15"]],
    [
      "month_first_day",
      "月",
      "首日",
      ["2026-10-01", "2026-11-01", "2026-12-01"],
    ],
    [
      "month_last_day",
      "月",
      "末日",
      ["2026-10-31", "2026-11-30", "2026-12-31"],
    ],
  ].flatMap(([fn, unit, edge, examples]) =>
    ["上", "本", "下"].map((prefix, index) => [
      `${prefix}${unit}${unit === "周" ? `（${edge}）` : edge}`,
      timeRef(`${fn}(${DATE_FORMAT},${index - 1})`),
      examples[index],
      `自然${unit}的${edge}`,
    ])
  ),
]);

// 编号按分类各自从 1起算, 常用参数复用的是别的分类的行, 不能沿用原编号
const PARAM_TABS = [
  {
    key: "common",
    label: "常用参数",
    rows: [
      systemParams[0],
      systemParams[1],
      systemParams[2],
      offsetParams[6],
      formatParams[4],
    ],
  },
  { key: "system", label: "系统参数", rows: systemParams },
  { key: "format", label: "时间格式", rows: formatParams },
  { key: "offset", label: "时间偏移", rows: offsetParams },
  { key: "calendar", label: "业务日历", rows: calendarParams },
].map((tab) => ({
  ...tab,
  // 参数类型取所属分类, 详情页平铺时用它渲染 qt-dict-tag
  rows: tab.rows.map((row, index) => ({
    ...row,
    id: `${tab.key}-${index + 1}`,
    no: index + 1,
    paramType: tab.key,
  })),
}));

// 详情页不做分类, 五类参数平铺成一张表, 编号连续
const ALL_ROWS = PARAM_TABS.flatMap((tab) => tab.rows).map((row, index) => ({
  ...row,
  no: index + 1,
}));

// 参数类型标签走项目统一的 qt-dict-tag / el-tag 配色, 与全局参数表同一口径
const PARAM_TYPE_TAG_OPTIONS = PARAM_TABS.map((tab) => ({
  value: tab.key,
  label: tab.label,
  elTagType: {
    common: "info", // 紫
    system: "primary", // 蓝
    format: "success", // 绿
    offset: "success", // 绿
    calendar: "warning", // 橙
  }[tab.key],
}));

const activeTab = ref(PARAM_TABS[0].key);
const tableRef = ref(null);

const tableStore = reactive({
  // 详情页平铺 + 前端分页; 表单页分类页签 + 前端分页
  config: { autoPagination: true, table: { rowKey: "id" } },
  func: (params) => {
    const rows = isDetail
      ? ALL_ROWS
      : PARAM_TABS.find((item) => item.key === activeTab.value).rows;
    return Promise.resolve({
      data: params.isAsc === "descending" ? [...rows].reverse() : rows,
    });
  },
  columns: [
    {
      label: "编号",
      prop: "no",
      sortable: "custom",
      width: 80,
      align: "center",
    },
    { label: "参数名称", slot: "name", minWidth: 200, align: "left" },
    {
      label: "引用表达式",
      prop: "expression",
      minWidth: 220,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    {
      label: "示例值（按当前时间）",
      prop: "example",
      minWidth: 200,
      align: "left",
      showOverflowTooltip: { effect: "light" },
    },
    ...(isDetail
      ? [{ label: "参数类型", slot: "paramType", minWidth: 120, align: "left" }]
      : []),
    {
      label: "操作",
      slot: "action",
      width: props.insertable ? 180 : 90,
      minWidth: props.insertable ? 180 : 90,
    },
  ],
});

/**
 * 切换分类: 重新取当前分类的参数
 */
function handleTabChange() {
  tableRef.value?.resetQuery();
}

/**
 * 复制引用表达式, 粘贴到过滤条件后由调度运行时替换
 * @param {String} expression 引用表达式
 * @param {MouseEvent} event 复制按钮的点击事件
 */
async function handleCopy(expression, event) {
  try {
    await writeClipboardText(expression, event.currentTarget.parentElement);
    proxy.$modal.msgSuccess("已复制引用表达式");
  } catch {
    proxy.$modal.msgError("复制失败");
  }
}
</script>
