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

    <div class="h2-titles row-full">
      检查点配置
      <span class="form-item-description">
        定期保存运行状态和读取进度。
      </span>
    </div>
    <qt-form-item
      label="检查点状态"
      tip="开启后按间隔定期保存运行状态与读取进度, 任务异常退出后可从保存点继续。"
    >
      <el-radio-group v-bind="bind('checkpointEnabled')">
        <el-radio :value="true">启用</el-radio>
        <el-radio :value="false">禁用</el-radio>
      </el-radio-group>
    </qt-form-item>
    <template v-if="config.checkpointEnabled">
      <qt-form-item
        label="检查点间隔"
        prop="checkpointInterval"
        :rules="rules.checkpointInterval"
        tip="两次检查点之间的时间间隔, 生成配置时换算为毫秒。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('checkpointInterval')"
            :min="1"
            controls-position="right"
            class="unit-input__control"
          />
          <span class="unit-input__unit">秒</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="检查点超时"
        prop="checkpointTimeout"
        :rules="rules.checkpointTimeout"
        tip="单次检查点执行的超时时间, 生成配置时换算为毫秒。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('checkpointTimeout')"
            :min="1"
            controls-position="right"
            class="unit-input__control"
          />
          <span class="unit-input__unit">秒</span>
        </div>
      </qt-form-item>
    </template>

    <div class="h2-titles row-full">异常恢复配置</div>
    <qt-form-item
      label="自动恢复"
      tip="开启后任务异常退出时按配置的恢复次数自动重试, 关闭后不做恢复。"
    >
      <el-radio-group v-bind="bind('autoRestore')">
        <el-radio :value="true">启用</el-radio>
        <el-radio :value="false">禁用</el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      v-if="config.autoRestore"
      label="最大恢复次数"
      prop="maxRestoreTimes"
      :rules="rules.maxRestoreTimes"
      tip="自动恢复开启时生效, 0 表示不恢复。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('maxRestoreTimes')"
          :min="0"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">次</span>
      </div>
    </qt-form-item>
    <qt-form-item
      v-if="config.autoRestore"
      label="恢复间隔"
      prop="restoreDelay"
      :rules="rules.restoreDelay"
      tip="两次恢复尝试之间的等待时间。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('restoreDelay')"
          :min="0"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">秒</span>
      </div>
    </qt-form-item>
  </el-form>
</template>

<script setup name="OfflineSyncRunConfig">
/**
 * @file runConfigForm.vue
 * @description 整库实时同步运行管理：并行度、检查点配置与异常恢复配置。
 */
import { ref } from "vue";

import { useModelForm } from "../connectors/shared/useModelForm.js";
import { DEFAULT_RUN_CONFIG } from "../model.js";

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
    tip: "源端读取的并行度, MySQL 采集标识数量须覆盖该值, 实际并发受可用分片数量影响。",
  },
  {
    key: "sinkParallelism",
    label: "写入并行度",
    min: 1,
    tip: "目标端写入的并行度。",
  },
];

const required = (message) => [{ required: true, message, trigger: "change" }];
const rules = {
  checkpointInterval: required("请输入检查点间隔"),
  checkpointTimeout: required("请输入检查点超时"),
  maxRestoreTimes: required("请输入最大恢复次数"),
  restoreDelay: required("请输入恢复间隔"),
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
