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
  <el-tag
    v-if="currentStatusInfo.name"
    :type="currentStatusInfo.type"
    :size="size"
    :class="currentStatusInfo.className"
  >
    <el-icon v-if="currentStatusInfo.component" class="status-icon">
      <component :is="currentStatusInfo.component" />
    </el-icon>
    <span
      v-else
      class="status-icon status-icon--masked"
      :class="currentStatusInfo.iconClass"
    ></span>
    <span class="status-text">{{ currentStatusInfo.name }}</span>
  </el-tag>
</template>

<script setup>
import { computed } from "vue";
import { Document, VideoPause } from "@element-plus/icons-vue";

import { useDict } from "@/utils/dict";

const props = defineProps({
  // 状态值: 取 dpp_task_current_status 字典的 dictValue
  status: {
    type: String,
    default: "idle",
  },
  size: {
    type: String,
    default: "default",
  },
});

// 运行状态取 dpp_task_current_status 字典, 草稿取任务状态字典 dpp_etl_task_status 的 -1 项
const {
  dpp_task_current_status: statusDict,
  dpp_etl_task_status: taskStatusDict,
} = useDict("dpp_task_current_status", "dpp_etl_task_status");

// 状态值 -> 图标: 文案与颜色全部取字典, 组件只补充图标
const statusIconMap = {
  idle: { iconClass: "status-icon--idle" },
  starting: { iconClass: "status-icon--starting" },
  running: { iconClass: "status-icon--running" },
  failed: { iconClass: "status-icon--failed" },
  success: { iconClass: "status-icon--success" },
  stopped: { iconClass: "status-icon--stopped" },
  pause: { component: VideoPause },
  draft: { component: Document },
};

// 字典项 -> 标签文本、颜色、自定义类
const toTagInfo = (item) => ({
  type: item.elTagType || "",
  className: item.elTagClass || "",
  name: item.label,
});

// dpp_task_current_status 字典项索引
const dictStatusMap = computed(() => {
  const map = {};
  (statusDict.value || []).forEach((item) => {
    map[String(item.value)] = toTagInfo(item);
  });
  return map;
});

// 草稿不在运行状态字典里, 取 dpp_etl_task_status 的 -1 项
const draftDictInfo = computed(() => {
  const item = (taskStatusDict.value || []).find(
    (opt) => String(opt.value) === "-1"
  );
  return item ? toTagInfo(item) : null;
});

const currentStatusInfo = computed(() => {
  const key = String(props.status ?? "");
  const dictInfo =
    key === "draft" ? draftDictInfo.value : dictStatusMap.value[key];
  // 文案与颜色只认字典, 图标取本地映射
  return { ...dictInfo, ...(statusIconMap[key] || statusIconMap.idle) };
});
</script>

<style scoped lang="scss">
.el-tag {
  display: inline-flex;
  align-items: center;
  align-self: flex-start;
  width: fit-content;
  vertical-align: middle;
  cursor: pointer;

  :deep(.el-tag__content) {
    display: inline-flex;
    align-items: center;
    gap: var(--qt-space-1);
  }

  &.el-tag--small {
    height: 20px;
    padding: 3px 6px;
    font-size: 10px !important;
    line-height: 18px;

    :deep(.el-tag__content) {
      gap: 3px;
      font-size: 12px;
    }

    .status-icon {
      width: 12px;
      height: 12px;
      // el-icon 内部 svg 按 1em 缩放, 字号对齐盒子尺寸
      font-size: 12px;
    }
  }
}

.status-icon {
  width: 15px;
  height: 15px;
  flex-shrink: 0;
  font-size: 15px;
}

/* 单色图标用遮罩着色, 颜色跟随标签文字色 */
.status-icon--masked {
  display: inline-block;
  background-color: currentColor;
  -webkit-mask: var(--status-icon-url) no-repeat center / contain;
  mask: var(--status-icon-url) no-repeat center / contain;
}

/* 各状态图标地址, 由 .status-icon--masked 统一着色 */
.status-icon--idle {
  --status-icon-url: url("@/assets/modules/dpp/icons/etl/instance/idle.svg");
}

.status-icon--starting {
  --status-icon-url: url("@/assets/modules/dpp/icons/etl/instance/starting.svg");
  // 遮罩图标内的 svg 动画不生效, 用整体旋转保留「启动中」的转圈效果
  animation: status-icon-spin 1s linear infinite;
}

.status-icon--running {
  --status-icon-url: url("@/assets/modules/dpp/icons/etl/instance/running-wave.svg");
}

.status-icon--success {
  --status-icon-url: url("@/assets/modules/dpp/icons/etl/instance/success.svg");
}

.status-icon--failed {
  --status-icon-url: url("@/assets/modules/dpp/icons/etl/instance/failed.svg");
}

.status-icon--stopped {
  --status-icon-url: url("@/assets/modules/dpp/icons/etl/instance/stopped.svg");
}

@keyframes status-icon-spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
