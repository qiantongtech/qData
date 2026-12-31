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
  <div class="data-processing-dag-node">
    <!-- 数据血缘节点 -->
    <div
      class="main-area"
      :class="{
        act: nodeData.highlightStatus === 'selected',
        related: nodeData.highlightStatus === 'related',
        'is-task': true,
        'is-new': nodeData.isNewNode,
        'is-dragged-new': nodeData.isDragged,
      }"
    >
      <!-- 任务节点 -->
      <div
        class="task-node-container flex-row"
        :style="taskNodeContainerStyle"
      >
        <div class="task-left-bar flex-col" :style="taskLeftBarStyle">
          <span v-if="nodeData.instance" class="instance-type" :title="nodeData.typeLabel">{{ nodeData.typeLabel }}</span>
          <span v-else class="task-type-text" v-html="verticalTaskTypeText"></span>
        </div>
        <div class="task-right-content flex-col">
          <div class="task-title-row flex-row align-center">
            <img v-if="!nodeData.instance || nodeIconSrc" class="node-icon" :src="nodeIconSrc || nodeData.taskParams?.icon || ''" alt="" />
            <el-tooltip
              :content="nodeData.name"
              placement="top"
              effect="light"
            >
              <span class="task-name-text">{{ nodeData.name }}</span>
            </el-tooltip>
            <QtDictTag
              v-if="nodeData.instance && nodeData.releaseState"
              class="instance-release"
              :options="dpp_etl_task_status"
              :value="nodeData.releaseState"
              size="small"
            />
          </div>
          <div class="task-info-card flex-col" :class="taskInfoItems.length === 1 ? 'justify-center' : 'justify-between'">
            <div
              v-for="(item, index) in taskInfoItems"
              :key="index"
              class="info-item flex-row info-item-full align-center"
            >
              <img class="node-mini-icon" :src="item.icon" alt="" />
              <span class="info-label shrink-0">{{ item.label }}：</span>
              <div class="info-value">
                <StatusTag v-if="item.slot === 'run-status'" :status="item.value" />
                <template v-else-if="item.slot === 'exec-status'">
                  <QtDictTag
                    :options="dpp_etl_task_status"
                    :value="item.value"
                    size="small"
                  />
                </template>
                <template v-else-if="item.slot === 'description'">
                  <el-tooltip
                    :content="item.value"
                    placement="top"
                    effect="light"
                  >
                    <span class="owner-text">{{ item.value }}</span>
                  </el-tooltip>
                </template>
                <template v-else>
                  <span class="owner-text">{{ item.value }}</span>
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup name="DataProcessingDagNode">
import { ref, computed, onMounted } from "vue";
import { useI18n } from "vue-i18n";
import StatusTag from "@/views/dpp/components/logs/statusTag.vue";
import { getAssetsFile } from "@/utils/anivia";
import { useDict } from "@/utils/dict";
import QtDictTag from "@/components/QtDictTag/index.vue";
import { ElTooltip } from "element-plus";
import msBlueSvg from '@/assets/modules/dpp/icons/job/desc-blue.svg';
import msGreenSvg from '@/assets/modules/dpp/icons/job/desc-green.svg';
import msRedSvg from '@/assets/modules/dpp/icons/job/desc-red.svg';
const { dpp_etl_task_status } = useDict("dpp_etl_task_status");

const assetUrl = (path) => {
  if (!path) return '';
  return getAssetsFile(path.replace(/^@\/assets\//, ''));
};

const SCENE_STYLE_MAP = {
  "1": { barColor: "#6271F2", bgColor: "#EAEEFF" },
  "8": { barColor: "#6271F2", bgColor: "#EAEEFF" },
  "9": { barColor: "#6271F2", bgColor: "#EAEEFF" },
  "3": { barColor: "#12b369", bgColor: "#eff9f6" },
  "5": { barColor: "#EC544D", bgColor: "#FFF1EA" },
  DEFAULT: { barColor: "#12b369", bgColor: "#eff9f6" },
};

// 1/2 数据集成(离线/实时), 3 数据开发, 5 整库同步
const INTEGRATION_TASK_ICON = {
  text: "数据集成",
  icon: assetUrl("@/assets/modules/da/icons/asset/lineage/DataIntegrationTask.svg"),
  inactiveIcon: assetUrl(
    "@/assets/modules/da/icons/asset/lineage/inactive/DataIntegrationTaskInactive.svg"
  ),
};

const taskTypeMap = {
  "1": INTEGRATION_TASK_ICON,
  "2": INTEGRATION_TASK_ICON,
  "3": {
    text: "数据开发",
    icon: assetUrl("@/assets/modules/da/icons/asset/lineage/DataDevelopmentTask.svg"),
    inactiveIcon: assetUrl(
      "@/assets/modules/da/icons/asset/lineage/inactive/DataDevelopmentTaskInactive.svg"
    ),
  },
  "5": {
    text: "整库同步",
    icon: assetUrl("@/assets/modules/da/icons/asset/lineage/all-db-sync-icon.svg"),
    inactiveIcon: assetUrl(
      "@/assets/modules/da/icons/asset/lineage/inactive/all-db-sync-icon-inactive.svg"
    ),
  },
};

const DRAGGED_ICON_MAP = {
  lastExecStatus: {
    active: assetUrl("@/assets/modules/da/icons/asset/lineage/LastExecutionStatus.svg"),
    inactive: assetUrl(
      "@/assets/modules/da/icons/asset/lineage/inactive/LastExecutionStatusInactive.svg"
    ),
  }
};

const toVerticalText = (str = "-") =>
  String(str).substring(0, 4).split("").join("<br />");

function getTaskTypeText(type) {
  return taskTypeMap[String(type)]?.text || "-";
}

// Props
const props = defineProps({
  node: { type: Object, default: null },
  isNewNode: { type: Boolean, default: false },
  isDragged: { type: Boolean, default: false },
});

const getCellData = () => {
  if (typeof props.node?.getData === "function") {
    return props.node.getData() || {};
  }
  return {};
};
const nodeData = ref({ ...getCellData(), collapsed: true });

const nodeIconSrc = computed(() => {
  const isDragged = nodeData.value?.isDragged;
  const iconKey = isDragged ? "inactiveIcon" : "icon";
  const tKey = String(nodeData.value?.taskParams?.type || nodeData.value?.type);
  return taskTypeMap[tKey]?.[iconKey];
});

const lastExecStatusIconSrc = computed(() => {
  const nodeType = String(nodeData.value?.taskParams?.type || nodeData.value?.type);
  if (!nodeData.value?.isDragged && nodeType === "3") {
    return assetUrl("@/assets/modules/da/icons/asset/lineage/LastExecutionStatus.svg");
  }
  if (!nodeData.value?.isDragged && nodeType === "5") {
    return assetUrl("@/assets/modules/da/icons/asset/lineage/latest-exec-status.svg");
  }
  return nodeData.value?.isDragged
    ? DRAGGED_ICON_MAP.lastExecStatus.inactive
    : assetUrl("@/assets/modules/da/icons/asset/lineage/LastExecutionStatuss.svg");
});

const currentSceneStyle = computed(() => {
  const tKey = String(nodeData.value?.taskParams?.type || nodeData.value?.type);
  return SCENE_STYLE_MAP[tKey] || SCENE_STYLE_MAP.DEFAULT;
});
const taskLeftBarStyle = computed(() => {
  const style = currentSceneStyle.value;
  return style ? { backgroundColor: style.barColor } : {};
});
const taskNodeContainerStyle = computed(() => {
  const style = currentSceneStyle.value;
  if (nodeData.value.instance) {
    return {
      backgroundColor: style.bgColor,
      border: `1px solid ${style.barColor}80`,
      overflow: "hidden",
    };
  }
  return style ? { backgroundColor: style.bgColor } : {};
});

const verticalTaskTypeText = computed(() => {
  const tKey = String(nodeData.value?.taskParams?.type || nodeData.value?.type);
  return toVerticalText(getTaskTypeText(tKey));
});

const { t } = useI18n();
const taskInfoItems = computed(() => {
  if (nodeData.value.instance) {
    return [
      {
        label: t("dpp.jobList.status"),
        icon: lastExecStatusIconSrc.value,
        slot: "run-status",
        value: nodeData.value.runStatus,
      },
    ];
  }
  const execStatusRow = {
    label: "状态",
    icon: lastExecStatusIconSrc.value,
    slot: "exec-status",
    value: nodeData.value?.releaseState ?? "-",
  };

  const tKey = String(nodeData.value?.taskParams?.type || nodeData.value?.type);
  let descIcon = msGreenSvg;
  if (tKey === "1") descIcon = msBlueSvg;
  if (tKey === "5") descIcon = msRedSvg;
  const descRow = {
    label: "描述",
    icon: descIcon,
    slot: "description",
    value: nodeData.value?.description  || "-",
  };

  return [execStatusRow, descRow];
});

const cellChanged = (cell) => {
  cell?.on?.("change:data", ({ current }) => {
    nodeData.value = { ...current, collapsed: true };
  });
};

onMounted(() => {
  if (props.node) cellChanged(props.node);
});
</script>

<style lang="scss" scoped>
.instance-release {
  flex-shrink: 0;
  margin-left: auto;
  padding-left: var(--qt-space-1);
}
.instance-type {
  color: var(--qt-text-inverse);
  writing-mode: vertical-rl;
  font-size: 12px;
  white-space: nowrap;
  max-height: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
}
// 设计变量
$text-dark: #000;
$text-primary: rgba(0, 0, 0, 0.85);
$text-secondary: rgba(0, 0, 0, 0.45);
$text-inverse: var(--qt-text-inverse);
$text-disabled: rgba(0, 0, 0, 0.45);
$bg-card: #fff;
$bg-task-default: #eff9f6;
$bg-bar-default: #12b369;
$border-dashed-new: #d9d9d9;
$selected-color: #3164ff;
$related-color: #67c23a;
$dragged-overlay: rgba(0, 0, 0, 0.45);
$dragged-bg: rgba(0, 0, 0, 0.02);

$space-1: 2px;
$space-2: 4px;
$space-3: 6px;
$space-4: 8px;
$space-5: 10px;
$space-6: 11px;

$radius-sm: 2px;
$radius-md: 4px;
$radius-left-md: $radius-md 0 0 $radius-md;

$font-medium: PingFangSC-Medium, PingFang SC;
$font-regular: PingFangSC, PingFang SC;
$weight-medium: 500;
$weight-regular: 400;
$fs-xs: 12px;
$lh-xs: 20px;
$fs-sm: 14px;
$lh-sm: 20px;
$fs-md: 16px;
$lh-md: 22px;

$shadow-outline-base: 0 0 0 2px;
$shadow-outline-selected: $shadow-outline-base $selected-color;
$shadow-outline-related: $shadow-outline-base $related-color;

$task-node-width: 320px;
$task-node-height: 122px;
$task-left-bar-width: 26px;
$task-card-height: 70px;
$task-title-row-height: 22px;
$node-icon-size: 16px;
$mini-icon-size: 14px;

// 可复用抽象样式
%text-ellipsis {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
%icon-base {
  flex-shrink: 0;
}
%node-title {
  color: $text-dark;
  font-size: $fs-md;
  line-height: $lh-md;
  font-family: $font-medium;
  font-weight: $weight-medium;
  @extend %text-ellipsis;
}
%info-label {
  color: $text-secondary;
  font-size: $fs-xs;
  line-height: $lh-xs;
  @extend %text-ellipsis;
}
%info-value-text {
  color: $text-primary;
  font-size: $fs-xs;
  line-height: $lh-xs;
  @extend %text-ellipsis;
}
%node-container-outline {
  .task-node-container {
    box-shadow: $shadow-outline-selected;
  }
}

// Flex 工具类
.flex-col {
  display: flex;
  flex-direction: column;
}
.flex-row {
  display: flex;
  flex-direction: row;
}
.align-center {
  align-items: center;
}
.justify-between {
  justify-content: space-between;
}
.justify-center {
  justify-content: center;
}
.info-item-full {
  width: 100%;
}
.shrink-0 {
  flex-shrink: 0;
}

// 外层容器
.main-area {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  background: transparent;
  position: relative;

  &.is-task {
    width: $task-node-width;
    height: $task-node-height;
  }

  &.is-new {
    .task-node-container {
      background-color: $dragged-bg;
      border: 1px dashed $border-dashed-new;
    }
  }

  &.is-dragged-new {
    .task-node-container {
      background-color: $dragged-bg !important;
    }
    .task-left-bar {
      background-color: $dragged-bg !important;
      .task-type-text {
        color: $dragged-overlay !important;
      }
    }
    .task-name-text {
      font-family: $font-regular !important;
      color: $dragged-overlay !important;
    }
    .node-mini-icon {
      filter: grayscale(100%);
      opacity: 0.45;
    }
  }

  &.act {
    @extend %node-container-outline;
  }

  &.related {
    .task-node-container {
      box-shadow: $shadow-outline-related;
    }
  }
}

.x6-node-selected .main-area {
  @extend %node-container-outline;
}

// 任务节点
.task-node-container {
  background-color: $bg-task-default;
  border-radius: $radius-md;
  width: $task-node-width;
  height: $task-node-height;

  .task-left-bar {
    background-color: $bg-bar-default;
    border-radius: $radius-left-md;
    width: $task-left-bar-width;
    height: $task-node-height;
    align-items: center;
    justify-content: center;

    .task-type-text {
      color: $text-inverse;
      font-size: $fs-sm;
      line-height: $lh-xs;
      font-family: $font-medium;
      font-weight: $weight-medium;
      text-align: center;
    }
  }

  .task-right-content {
    flex: 1;
    padding: $space-5;
    overflow: hidden;

    .task-title-row {
      height: $task-title-row-height;
      margin-bottom: $space-5;

      .node-icon {
        width: $node-icon-size;
        height: $node-icon-size;
        @extend %icon-base;
      }

      .task-name-text {
        @extend %node-title;
      }
    }

    .task-info-card {
      background-color: $bg-card;
      border-radius: $radius-md;
      height: $task-card-height;
      padding: $space-5 $space-4;

      .node-mini-icon {
        width: $mini-icon-size;
        height: $mini-icon-size;
        flex-shrink: 0;
        display: inline-block;
      }

      .info-label {
        @extend %info-label;
        margin: 0 $space-2;
      }

      .info-value {
        flex: 1;
        overflow: hidden;
        min-width: 0; // 修复 flex 嵌套 ellipsis 失效
        line-height: $lh-xs;

        .owner-text {
          @extend %info-value-text;
          display: block;
        }
      }
    }
  }
}
</style>

<style lang="scss">
// 全局 tooltip 样式（非 scoped，作用域与上面隔离，无法共享 scss 变量）
.tooltip-content {
  font-size: 12px;
  line-height: 1.8;

  div {
    margin-bottom: var(--qt-space-1);

    &:last-child {
      margin-bottom: 0;
    }
  }
}
</style>
