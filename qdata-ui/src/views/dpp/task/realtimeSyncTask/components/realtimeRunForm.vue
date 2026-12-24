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
        快照可并行分片，日志读取并发取决于来源连接器。
      </span>
    </div>
    <qt-form-item
      label="全局并行度"
      prop="parallelism"
      :rules="rules.parallelism"
      tip="快照可并行分片，日志读取并发取决于来源连接器。"
    >
      <div class="unit-input">
        <el-input-number
          v-bind="bind('parallelism')"
          :min="1"
          controls-position="right"
          class="unit-input__control"
        />
        <span class="unit-input__unit">个</span>
      </div>
    </qt-form-item>
    <qt-form-item label="读取并行度">
      <el-input-number
        v-bind="bind('sourceParallelism')"
        :min="1"
        controls-position="right"
        placeholder="请输入读取并行度"
        class="w100"
      />
    </qt-form-item>
    <qt-form-item label="写入并行度">
      <el-input-number
        v-bind="bind('sinkParallelism')"
        :min="1"
        controls-position="right"
        placeholder="请输入写入并行度"
        class="w100"
      />
    </qt-form-item>

    <div class="h2-titles row-full">
      检查点配置
      <span class="form-item-description">
        实时任务必须启用检查点，定期保存运行状态和读取进度。
      </span>
    </div>
    <qt-form-item label="检查点状态" class="row-full">
      <el-radio-group model-value="on">
        <el-radio value="on">启用</el-radio>
        <el-radio value="off" disabled>禁用</el-radio>
      </el-radio-group>
    </qt-form-item>
    <qt-form-item
      label="检查点间隔"
      prop="checkpointInterval"
      tip="两次计划触发检查点之间的时间。留空表示继承集群配置。"
    >
      <div class="unit-input">
        <el-input
          v-bind="bind('checkpointInterval')"
          type="number"
          placeholder="继承集群配置"
          class="unit-input__control"
        />
        <span class="unit-input__unit">秒</span>
      </div>
    </qt-form-item>
    <qt-form-item
      label="检查点超时"
      prop="checkpointTimeout"
      tip="单次检查点允许的最长完成时间。留空表示继承集群配置。"
    >
      <div class="unit-input">
        <el-input
          v-bind="bind('checkpointTimeout')"
          type="number"
          placeholder="继承集群配置"
          class="unit-input__control"
        />
        <span class="unit-input__unit">秒</span>
      </div>
    </qt-form-item>

    <div class="h2-titles row-full">
      异常恢复配置
      <span class="form-item-description">
        作业异常时，尝试从有效检查点恢复；相应来源日志需仍然可读。
      </span>
    </div>
    <qt-form-item
      label="自动恢复"
      prop="autoRestore"
      :rules="rules.autoRestore"
      :tip="autoRestoreTip"
      class="row-full"
    >
      <el-radio-group v-bind="bind('autoRestore')">
        <el-radio :value="true">启用</el-radio>
        <el-radio :value="false">禁用</el-radio>
      </el-radio-group>
    </qt-form-item>
    <template v-if="config.autoRestore">
      <qt-form-item
        label="最大恢复次数"
        prop="maxRestoreTimes"
        :rules="rules.maxRestoreTimes"
        tip="同一管道的重试预算按失败恢复尝试累计。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('maxRestoreTimes')"
            :min="1"
            controls-position="right"
            class="unit-input__control"
          />
          <span class="unit-input__unit">次</span>
        </div>
      </qt-form-item>
      <qt-form-item
        label="恢复间隔"
        prop="restoreDelay"
        :rules="rules.restoreDelay"
        tip="两次恢复尝试之间的等待时间。"
      >
        <div class="unit-input">
          <el-input-number
            v-bind="bind('restoreDelay')"
            :min="1"
            controls-position="right"
            class="unit-input__control"
          />
          <span class="unit-input__unit">秒</span>
        </div>
      </qt-form-item>
    </template>
    <qt-form-item label="暂停后恢复" class="row-full" tip="主动暂停成功后，用该作业的 Savepoint 恢复。">
      <span class="text-muted">从保存点继续</span>
    </qt-form-item>
  </el-form>
</template>

<script setup name="RealtimeRunForm">
/**
 * @file realtimeRunForm.vue
 * @description 实时整库同步运行管理：并行度、检查点与异常恢复。
 */
import { computed, ref } from "vue";

import { useModelForm } from "../connectors/shared/useModelForm.js";
import { DEFAULT_REALTIME_RUN_CONFIG } from "../model.js";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue"]);

const { config, bind } = useModelForm(props, emit, DEFAULT_REALTIME_RUN_CONFIG);

const formRef = ref(null);

const autoRestoreTip = computed(() =>
  config.value.autoRestore
    ? "作业异常时，尝试从有效检查点恢复；相应来源日志需仍然可读。"
    : "作业异常后结束运行。"
);

const required = (message, trigger = "change") => [
  { required: true, message, trigger },
];
const rules = {
  parallelism: required("请输入全局并行度"),
  autoRestore: required("请选择自动恢复"),
  maxRestoreTimes: required("请输入最大恢复次数"),
  restoreDelay: required("请输入恢复间隔"),
};

async function validate() {
  if (!formRef.value) return false;
  return formRef.value.validate().then(
    () => true,
    () => false
  );
}

function getData() {
  return { ...config.value };
}

defineExpose({ validate, getData });
</script>
