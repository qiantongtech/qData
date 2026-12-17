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
    <div class="h2-titles row-full">
      并行度设置
      <span class="form-item-description">
        合理设置并行度，提升数据同步效率。根据源端读取能力、目标端写入能力及集群资源进行设置。
      </span>
    </div>
    <qt-form-item
      v-for="item in parallelismFields"
      :key="item.key"
      :label="item.label"
      :tip="serverIdCapacityError?.field === item.key ? undefined : item.tip"
      :error="serverIdCapacityError?.field === item.key ? serverIdCapacityError.message : ''"
      class="parallelism-field"
    >
      <!-- 读取/写入并行度留空即跟随全局 -->
      <el-input-number
        v-bind="bind(item.key)"
        :min="item.min"
        controls-position="right"
        :placeholder="item.inherit ? PARALLELISM_INHERIT_TEXT : `请输入${item.label}`"
        class="w100"
      />
    </qt-form-item>

    <div class="h2-titles row-full">检查点配置</div>
    <qt-form-item label="检查点状态" :tip="checkpointStateTip">
      <el-radio-group v-bind="bind('checkpointEnabled')">
        <el-radio
          v-for="item in ENABLE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <template v-if="checkpointEnabled">
      <qt-form-item
        v-for="item in checkpointFields"
        :key="item.key"
        :label="item.label"
        :prop="item.key"
        :rules="rules[item.key]"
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
    </template>

    <div class="h2-titles row-full">异常恢复配置</div>
    <qt-form-item
      label="自动恢复"
      prop="autoRecovery"
      :rules="rules.autoRecovery"
      :tip="autoRecoveryTip"
      class="row-full"
    >
      <el-radio-group v-bind="bind('autoRecovery')">
        <el-radio
          v-for="item in ENABLE_OPTIONS"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </qt-form-item>
    <template v-if="autoRecoveryEnabled">
      <qt-form-item
        v-for="item in recoveryFields"
        :key="item.key"
        :label="item.label"
        :prop="item.key"
        :rules="rules[item.key]"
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
    </template>
  </el-form>
</template>

<script setup name="RealtimeSyncRunConfig">
import { computed, ref } from "vue";

import {
  DEFAULT_RUN_CONFIG,
  ENABLE_OPTIONS,
  PARALLELISM_INHERIT_TEXT,
} from "../model.js";
import { useModelForm } from "../connectors/shared/useModelForm.js";

const props = defineProps({
  // 运行管理配置对象由父层持有, 本组件只读并按字段写回
  modelValue: {
    type: Object,
    default: () => ({}),
  },
  serverIdCapacityError: {
    type: Object,
    default: null,
  },
});

const emit = defineEmits(["update:modelValue"]);

const checkpointStateTip =
  "定期保存任务运行状态及数据处理进度，用于任务异常后的恢复。实时任务必须启用";
const autoRecoveryTip = "任务异常后自动尝试恢复执行，优先从有效的检查点恢复。";

const { config, bind } = useModelForm(props, emit, DEFAULT_RUN_CONFIG);

const formRef = ref(null);

// 检查点与自动恢复关闭时, 对应的时长参数不展示也不参与校验
const checkpointEnabled = computed(() => String(config.value.checkpointEnabled) === "true");
const autoRecoveryEnabled = computed(() => String(config.value.autoRecovery) === "true");

// 全局并行度手工录入, 读取/写入并行度留空则继承全局
const parallelismFields = [
  {
    key: "parallelism",
    label: "全局并行度",
    min: 1,
    tip: "任务默认并行度，建议 1-16。",
  },
  { key: "sourceParallelism", label: "读取并行度", min: 1, inherit: true },
  { key: "sinkParallelism", label: "写入并行度", min: 1, inherit: true },
];

// 检查点与恢复的时长参数结构一致, 单位随字段给出
const checkpointFields = [
  {
    key: "checkpointTimeout",
    label: "检查点超时",
    unit: "秒",
    min: 1,
    tip: "设置单次检查点允许的最长执行时间。超时将导致本次检查点失败",
  },
  {
    key: "checkpointInterval",
    label: "检查点间隔",
    unit: "秒",
    min: 1,
    tip: "设置两次检查点计划触发的时间间隔，间隔过短可能增加系统开销",
  },
];

const recoveryFields = [
  {
    key: "maxRestoreTimes",
    label: "最大恢复次数",
    unit: "次",
    min: 0,
    tip: "设置任务异常后允许自动重试的最大次数，超过上限后任务失败",
  },
  {
    key: "restoreInterval",
    label: "恢复间隔",
    unit: "秒",
    min: 1,
    tip: "设置相邻两次自动恢复尝试之间的等待时间",
  },
];

const required = (message) => [{ required: true, message, trigger: "blur" }];
// 必填口径按原型: 检查点超时/间隔与自动恢复/恢复间隔
const rules = {
  checkpointTimeout: required("请输入检查点超时"),
  checkpointInterval: required("请输入检查点间隔"),
  autoRecovery: [
    { required: true, message: "请选择自动恢复", trigger: "change" },
  ],
  restoreInterval: required("请输入恢复间隔"),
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

<style scoped>
.parallelism-field :deep(.el-form-item__error) {
  position: static;
  width: 100%;
  line-height: 1.4;
}
</style>
