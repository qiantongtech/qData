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
    label-width="100px"
    class="column-form"
    @submit.prevent
  >
    <QtGuideTipPanel
      type="primary"
      class="row-full"
      title="运行管理配置说明"
      content="用于配置任务运行时的并发执行策略、失败重试机制及资源使用限制，合理的参数配置有助于提升任务执行效率和运行稳定性。建议结合数据规模、源端与目标端处理能力以及运行环境进行设置。"
    />
    <div class="h2-titles row-full">并行度设置</div>
    <qt-form-item
      v-for="item in parallelismFields"
      :key="item.key"
      :label="item.label"
      :tip="item.tip"
      :prop="item.key"
      :rules="item.rules"
    >
      <el-input-number
        v-bind="bind(item.key)"
        :min="item.min"
        controls-position="right"
        :placeholder="`请输入${item.label}`"
        class="w-full"
      />
    </qt-form-item>

    <div class="h2-titles row-full">运行参数</div>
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

    <div class="h2-titles row-full">执行控制</div>
    <qt-form-item
      v-for="item in executionControlFields"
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
import { ref } from "vue";

import { useModelForm } from "../connectors/shared/useModelForm.js";
import { DEFAULT_RUN_CONFIG } from "../model.js";

const props = defineProps({
  // 运行管理配置对象由父层持有, 本组件只读并按字段写回
  modelValue: {
    type: Object,
    default: () => ({}),
  },
});

const emit = defineEmits(["update:modelValue"]);

// 默认值只参与展示与取值, 不写回父层数据
const DEFAULT_CONFIG = DEFAULT_RUN_CONFIG;

const { config, bind } = useModelForm(props, emit, DEFAULT_CONFIG);

const formRef = ref(null);

// 并行度三项结构一致, 只按字段渲染
const parallelismFields = [
  {
    key: "parallelism",
    label: "全局并行度",
    min: 1,
    rules: [{ required: true, message: "请输入全局并行度", trigger: "blur" }],
    tip: "默认 1，先确认任务稳定运行，再根据数据库连接承载能力逐步提高。",
  },
  {
    key: "sourceParallelism",
    label: "Source并行度",
    min: 1,
  },
  {
    key: "sinkParallelism",
    label: "Sink并行度",
    min: 1,
  },
];

const retryFields = [
  {
    key: "failRetryTimes",
    label: "失败重试次数",
    unit: "次",
    min: 0,
    tip: "执行失败后的重试次数，0 表示不重试。",
  },
  {
    key: "failRetryInterval",
    label: "失败重试间隔",
    unit: "秒",
    min: 0,
  },
];

// -1 为「不限制」的字段把 min 放到 -1, 否则数字框会拦掉默认值
const executionControlFields = [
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
    tip: "任务触发后延迟开始执行，0 表示立即执行。",
  },
];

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
