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
  <div class="flex-column flex-column-gap">
    <div class="flex-center">
      <StatusTag
        size="small"
        :status="status"
        :style="clickable ? '' : 'cursor: default'"
        @click="clickable && emit('click')"
      />
      <span
        v-if="displayDuration"
        class="ml5 text-ellipsis last-run-duration"
        :title="displayDuration"
      >
        {{ displayDuration }}
      </span>
    </div>
    <!-- 速率按「条速 / 字节速」两段整体换行, 段内不折行, 避免 "B / s" 被拆到下一行 -->
    <div v-if="running" class="desc-text sync-rate" :title="syncDescText">
      <span v-for="(part, i) in syncParts" :key="i" class="sync-rate-part">
        <template v-if="i > 0">· </template>{{ part }}
      </span>
    </div>
  </div>
</template>

<script setup name="LastRunInfo">
/**
 * @file lastRunInfo.vue
 * @description 任务/实例列表「最近执行信息」单元格: 状态标签 + 运行时长, 运行中在
 *              标签下方追加一行同步速率描述。离线/实时/整库同步任务列表与对应
 *              实例列表页共用, 实例页传 durationText 走无前缀口径。
 * @prop {Object}  row          任务行数据(DppEtlTaskRespVO), 取 duration/syncRateRecords/syncRate; 传 durationText 时可省略
 * @prop {String}  status       StatusTag 状态口径, 由各页按自身状态映射计算后传入
 * @prop {String}  durationText 外部算好的时长文本, 传入时直接展示(不加"用时"前缀)
 * @prop {Boolean} starting     是否启动中, 为真时不展示时长
 * @prop {Boolean} running      是否运行中, 为真时展示第二行同步速率
 * @prop {Boolean} clickable    状态标签是否可点击查看日志
 * @emits click 标签可点击时被点击触发
 */
import { computed } from "vue";
import { formatSyncRate } from "@/utils";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";

const props = defineProps({
  row: { type: Object, default: null },
  status: { type: String, default: "" },
  durationText: { type: String, default: "" },
  starting: { type: Boolean, default: false },
  running: { type: Boolean, default: false },
  clickable: { type: Boolean, default: false },
});

const emit = defineEmits(["click"]);

// 标签旁时长: 外部传入 durationText 时直接展示(实例列表口径);
// 否则按任务行 duration 计算, 成功/失败是上次执行耗时加 "用时" 前缀, 运行中/暂停不加
const displayDuration = computed(() => {
  if (props.durationText) return props.durationText;
  // 未运行没有可展示的时长
  if (!props.row?.duration || props.starting || props.status === "idle")
    return "";
  const prefix = ["success", "failed"].includes(props.status) ? "用时 " : "";
  return `${prefix}${props.row.duration}`;
});

// 速率取值: 任务行取 syncRateRecords/syncRate; 实例行无这两个字段时, 回退实例接口的
// 速率字段 writeQps(优先)/receivedQps 与 writeBytesPerSecond/receivedBytesPerSecond
function pickRate(row) {
  let records;
  if (row.syncRateRecords != null && row.syncRateRecords !== "") {
    records = row.syncRateRecords;
  } else if (Number(row.writeQps)) {
    records = row.writeQps;
  } else {
    records = row.receivedQps;
  }
  const bytes =
    row.syncRate != null && row.syncRate !== ""
      ? row.syncRate
      : row.writeBytesPerSecond ?? row.receivedBytesPerSecond;
  return { records, bytes };
}

// 运行中第二行描述: 写入条速与字节速率两段, 形如 ["写入 4,320 条/s", "18.6 MB/s"]
const syncParts = computed(() => {
  if (!props.row) return [];
  const { records, bytes } = pickRate(props.row);
  const recordsText =
    records == null || records === ""
      ? ""
      : `写入 ${Math.round(Number(records)).toLocaleString()} 条/s`;
  // 字节速率按 1024 进制换算: B/s、KB/s 按整数展示(如 "534 B/s"、"126 KB/s"),
  // MB/s 及以上保留两位小数(如 "24.50 MB/s")
  const bytesText = formatBytesRate(bytes);
  const parts = [recordsText, bytesText === "-" ? "" : bytesText].filter(Boolean);
  return parts.length ? parts : ["-"];
});

function formatBytesRate(value) {
  const n = Number(value);
  if (n > 0 && n < 1024) return `${Math.round(n)} B/s`;
  if (n >= 1024 && n < 1024 * 1024) return `${Math.round(n / 1024)} KB/s`;
  return formatSyncRate(value).replace(" / s", "/s");
}

const syncDescText = computed(() => syncParts.value.join(" · "));
</script>

<style scoped>
/* 标签旁时长: StatusTag 内部 el-tag 为 align-self: flex-start, 文本行高与 20px 小标签同高才能垂直对齐 */
.last-run-duration {
  font-size: 12px;
  line-height: 20px;
}

/* 列宽不足时只在两段之间换行, 每段保持完整 */
.sync-rate {
  display: flex;
  flex-wrap: wrap;
  column-gap: var(--qt-space-1);
}
.sync-rate-part {
  white-space: nowrap;
}
</style>
