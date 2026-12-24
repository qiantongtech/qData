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
  <el-form
    ref="formRef"
    :model="config"
    :disabled="readonly"
    label-width="120px"
    class="column-form"
    @submit.prevent
  >
    <div class="h2-titles row-full">
      并行度设置
      <span class="form-item-description">
        合理设置并行度，提升数据同步效率，根据源端读取能力、目标端写入能力及集群资源进行设置。
      </span>
    </div>
    <qt-form-item
      v-for="item in parallelismFields"
      :key="item.key"
      :label="item.label"
      :tip="item.tip"
    >
      <el-input-number
        v-bind="bind(item.key)"
        :min="item.min"
        controls-position="right"
        :placeholder="`请输入${item.label}`"
        class="w100"
      />
    </qt-form-item>

    <div class="h2-titles row-full">失败处理</div>
    <qt-form-item
      label="表级失败处理"
      prop="tableFailStrategy"
      :rules="rules.tableFailStrategy"
      :tip="tableFailStrategyTip"
    >
      <el-radio-group v-bind="bind('tableFailStrategy')">
        <el-radio
          v-for="item in TABLE_FAIL_STRATEGY_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      v-for="item in retryFields"
      :key="item.key"
      :label="item.label"
      :tip="item.tip"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind(item.key)"
          :min="item.min"
          controls-position="right"
          :placeholder="`请输入${item.label}`"
          class="unit-input__control"
        />
        <span class="unit-input__unit">{{ item.unit }}</span>
      </div>
    </qt-form-item>

    <div class="h2-titles row-full">
      资源限制
      <span class="form-item-description">
        配置任务资源使用上限与延时执行。参数保留默认值即可执行任务，也可根据资源情况进行调整。
      </span>
    </div>
    <qt-form-item
      v-for="item in resourceFields"
      :key="item.key"
      :label="item.label"
      :tip="item.tip"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind(item.key)"
          :min="item.min"
          controls-position="right"
          :placeholder="`请输入${item.label}`"
          class="unit-input__control"
        />
        <span class="unit-input__unit">{{ item.unit }}</span>
      </div>
    </qt-form-item>
  </el-form>
</template>

<script setup name="OfflineSyncRunConfig">
/**
 * @file runConfigForm.vue
 * @description 离线整库同步运行管理：并行度、表级失败处理与资源限制。
 */
import { computed, ref } from "vue";

import { useModelForm } from "../connectors/shared/useModelForm.js";
import { DEFAULT_RUN_CONFIG, TABLE_FAIL_STRATEGY_OPTIONS } from "../model.js";

const props = defineProps({
  // 运行管理配置对象由父层持有, 本组件只读并按字段写回
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue"]);

const { config, bind } = useModelForm(props, emit, DEFAULT_RUN_CONFIG);

const formRef = ref(null);

// 并行度三项结构一致, 只按字段渲染
const parallelismFields = [
  {
    key: "parallelism",
    label: "全局并行度",
    min: 1,
    tip: "建议 1-10，先确认任务稳定运行，再根据数据库连接承载能力逐步提高。",
  },
  {
    key: "sourceParallelism",
    label: "读取并行度",
    min: 1,
    tip: "源端读取的并行度，实际并发受可用分片数量影响。",
  },
  {
    key: "sinkParallelism",
    label: "写入并行度",
    min: 1,
    tip: "目标端写入的并行度。",
  },
];

const tableFailStrategyTip = computed(() =>
  config.value.tableFailStrategy === "continue"
    ? "隔离异常表并继续同步健康表；存在失败表时，任务最终仍为失败。连接中断等共享故障仍会终止任务。"
    : "任一表同步失败即停止整个任务，已写入的数据不会自动回滚。"
);

const retryFields = [
  {
    key: "failRetryTimes",
    label: "失败重试次数",
    unit: "次",
    min: 0,
    tip: "任务执行失败后的重试次数，0 表示不重试。",
  },
  {
    key: "failRetryInterval",
    label: "失败重试间隔",
    unit: "秒",
    min: 0,
    tip: "两次失败重试之间的等待时间。",
  },
];

// -1 为「不限制」的字段把 min 放到 -1, 否则数字框会拦掉默认值
const resourceFields = [
  {
    key: "cpuQuota",
    label: "CPU配额",
    unit: "%",
    min: -1,
    tip: "-1 表示不限制 CPU 配额。",
  },
  {
    key: "maxMemory",
    label: "最大内存",
    unit: "MB",
    min: -1,
    tip: "-1 表示不限制内存配额。",
  },
  {
    key: "delayExecTime",
    label: "延时执行时间",
    unit: "分",
    min: -1,
    tip: "任务触发后延迟开始执行，-1 表示不延时。",
  },
];

const rules = {
  tableFailStrategy: [
    { required: true, message: "请选择表级失败处理", trigger: "change" },
  ],
};

/**
 * 校验运行管理配置
 * @returns {Promise<Boolean>} 是否通过校验
 */
async function validate() {
  if (!formRef.value) return false;
  return formRef.value
    .validate()
    .then(() => true)
    .catch(() => false);
}

/**
 * 取回当前运行管理配置
 * @returns {Object} 运行参数副本
 */
function getData() {
  return { ...config.value };
}

defineExpose({ validate, getData });
</script>
