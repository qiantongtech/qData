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
  <el-form :class="{ 'shell-sidebar': sidebar }" label-width="112px"
    :size="sidebar ? 'small' : undefined" :disabled="readonly">
    <h3 class="h2">{{ t('dpp.shell.basicConfig') }}</h3>
    <el-form-item :label="t('dpp.shell.environment')">
      <div class="shell-fields">
        <el-select v-if="canSelectEnvironment" v-model="config.environment" class="shell-environment">
          <el-option v-for="name in environmentOptions" :key="name" :value="name" :label="environmentLabel(name)" />
        </el-select>
        <span v-else class="shell-environment-value">{{ environmentLabel(config.environment) }}</span>
        <small v-if="environmentError" class="shell-hint">{{ t('dpp.shell.environmentError') }}</small>
      </div>
    </el-form-item>
    <el-form-item :label="t('dpp.shell.workerGroup')">
      <el-input :model-value="environment.workerGroup" :placeholder="environmentLoading ? t('dpp.shell.loading') : '—'" disabled />
    </el-form-item>
    <h3 class="h2">{{ t('dpp.shell.schedulePolicy') }}</h3>
    <el-form-item :label="t('dpp.shell.timeout')">
      <div class="shell-number">
        <el-input-number v-model="config.timeout" :min="1" :max="1440" controls-position="right" />
        <span>{{ t('dpp.shell.minutes') }}</span>
      </div>
    </el-form-item>
    <el-form-item :label="t('dpp.shell.retryCount')">
      <div class="shell-number">
        <el-input-number v-model="config.failRetryTimes" :min="0" :max="10" controls-position="right" />
        <span>{{ t('dpp.shell.times') }}</span>
      </div>
    </el-form-item>
    <el-form-item :label="t('dpp.shell.retryInterval')">
      <div class="shell-number">
        <el-input-number v-model="config.failRetryInterval" :min="1" :max="60" controls-position="right" />
        <span>{{ t('dpp.shell.minutes') }}</span>
      </div>
    </el-form-item>
    <el-form-item :label="t('dpp.shell.failureStrategy')">
      <el-select v-model="config.failureStrategy">
        <el-option value="CONTINUE" :label="t('dpp.shell.continueRun')" />
        <el-option value="END" :label="t('dpp.shell.endWorkflow')" />
      </el-select>
    </el-form-item>
    <el-form-item v-if="!sidebar" :label="t('dpp.shell.executionType')">
      <el-select v-model="config.executionType">
        <el-option value="SERIAL_WAIT" :label="t('dpp.shell.serialWait')" />
        <el-option value="SERIAL_DISCARD" :label="t('dpp.shell.serialDiscard')" />
        <el-option value="PARALLEL" :label="t('dpp.shell.parallel')" />
      </el-select>
    </el-form-item>
    <h3 class="h2">{{ t('dpp.shell.scheduleConfig') }}</h3>
    <el-form-item v-if="!sidebar" :label="t('dpp.shell.schedule')">
      <el-input v-model="config.crontab" :placeholder="t('dpp.shell.cronExample')" />
    </el-form-item>
    <el-form-item :label="t('dpp.shell.timeZone')">
      <el-input v-model="config.timezoneId" placeholder="Asia/Shanghai" />
    </el-form-item>
    <el-form-item :label="t('dpp.shell.scheduleWindow')">
      <div class="shell-row shell-date-range">
        <el-date-picker v-model="config.scheduleStart" type="datetime" :placeholder="t('dpp.shell.startTime')" format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm:ss" />
        <el-date-picker v-model="config.scheduleEnd" type="datetime" :placeholder="t('dpp.shell.endTime')" format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DD HH:mm:ss" />
      </div>
    </el-form-item>
    <h3 class="h2">{{ t('dpp.shell.parameterConfig') }}</h3>
    <el-form-item :label="t('dpp.shell.bizdate')">
      <el-tooltip :content="t('dpp.shell.bizdateHint')" placement="top">
        <el-input model-value="$bizdate" readonly />
      </el-tooltip>
    </el-form-item>
    <el-form-item :label="t('dpp.shell.arguments')">
      <div class="shell-fields">
        <div v-for="(argument, index) in config.arguments" :key="index" class="shell-row">
          <el-input v-model="config.arguments[index]" :placeholder="`$${index + 1}`" />
          <el-button v-if="!readonly" :icon="Delete" text type="danger" :aria-label="t('dpp.shell.deleteArgument')"
            @click="config.arguments.splice(index, 1)" />
        </div>
        <el-button v-if="!readonly" class="add-btn" :icon="Plus" type="primary" plain
          @click="config.arguments.push('')">{{ t('dpp.shell.addItem') }}</el-button>
        <span v-if="readonly && !config.arguments.length">—</span>
        <small v-if="config.arguments.length" class="shell-hint"><i18n-t keypath="dpp.shell.argumentsHint" scope="global"><code>$1</code><code>$2</code></i18n-t></small>
      </div>
    </el-form-item>
    <template v-for="group in groups" :key="group.key">
      <h3 v-if="group.key === 'localParams'" class="h2">{{ t('dpp.shell.localParams') }}</h3>
      <el-form-item :label="t(group.label)">
        <div class="shell-fields">
          <div v-for="(param, index) in config[group.key]" :key="index" class="shell-row shell-parameter-row">
            <el-input v-model="param.prop" :placeholder="t('dpp.shell.parameterName')" />
            <el-select v-if="group.key === 'localParams'" v-model="param.direct" class="shell-param-direction">
              <el-option value="IN" :label="t('dpp.shell.input')" />
              <el-option value="OUT" :label="t('dpp.shell.output')" />
            </el-select>
            <div class="shell-row shell-param-value">
              <el-input v-model="param.value" :placeholder="t('dpp.shell.parameterValue')" />
              <el-button v-if="!readonly" :icon="Delete" text type="danger" :aria-label="t('dpp.shell.deleteParameter')"
                @click="config[group.key].splice(index, 1)" />
            </div>
          </div>
          <el-button v-if="!readonly" class="add-btn" :icon="Plus" type="primary" plain
            @click="config[group.key].push({ prop: '', direct: 'IN', value: '' })">{{ t('dpp.shell.addParameter') }}</el-button>
          <span v-if="readonly && !config[group.key].length">—</span>
          <small v-if="!readonly && group.key === 'localParams' && config.localParams.length" class="shell-hint">
            <i18n-t keypath="dpp.shell.localParamsHint" scope="global">
              <code>${name}</code><code>echo '${setValue(name=value)}'</code>
            </i18n-t>
          </small>
        </div>
      </el-form-item>
    </template>
  </el-form>
</template>

<script setup>
import { useI18n } from "vue-i18n";
import { computed, ref, watch } from "vue";
import { Delete, Plus } from "@element-plus/icons-vue";
import { shellRequest } from "@/api/dpp/task/shell";

const { t } = useI18n();

const props = defineProps({
  taskId: [Number, String],
  config: { type: Object, required: true },
  readonly: Boolean,
  sidebar: Boolean,
});
const environment = ref({});
const environmentLoading = ref(false);
const environmentError = ref(false);
const environmentOptions = computed(() => Object.keys(environment.value.environments || {}));
const canSelectEnvironment = computed(() => {
  if (props.readonly || environmentLoading.value || environmentError.value) return false;
  const options = environmentOptions.value;
  return options.length > 1 || (options.length === 1 && !options.includes(props.config.environment));
});

function environmentLabel(name) {
  return name === "default" ? t('dpp.shell.defaultEnvironment') : name;
}

const groups = [
  { key: "globalParams", label: "dpp.shell.globalParams" },
  { key: "localParams", label: "dpp.shell.nodeParameters" },
];
watch(() => props.taskId, (id, _, onCleanup) => {
  let active = true;
  onCleanup(() => { active = false; });
  environment.value = {};
  environmentError.value = false;
  environmentLoading.value = Boolean(id);
  if (!id) return;
  shellRequest(id, "environment").then((res) => {
    if (active) environment.value = res.data || {};
  }).catch(() => {
    if (active) environmentError.value = true;
  }).finally(() => {
    if (active) environmentLoading.value = false;
  });
}, { immediate: true });
</script>

<style scoped>
.shell-fields { width: 100%; min-width: 0; }
.shell-row, .shell-number {
  display: flex;
  align-items: center;
  gap: var(--qt-space-1);
}
.shell-row { margin-bottom: var(--qt-space-1); }
.shell-row :deep(.el-input),
.shell-number :deep(.el-input-number),
.shell-param-value { flex: 1; min-width: 0; }
.shell-param-value { margin-bottom: 0; }
.shell-param-direction { width: 155px; }
.shell-number { width: 100%; }
.shell-number > span { flex: none; }
.shell-hint {
  display: block;
  margin-top: var(--qt-space-1);
  color: var(--qt-text-secondary);
  line-height: 1.5;
  overflow-wrap: anywhere;
}
.shell-environment { width: min(240px, 100%); }
.shell-environment-value {
  color: var(--qt-text-regular);
  overflow-wrap: anywhere;
}
.h2 {
  display: flex;
  align-items: center;
  margin: 0;
  color: var(--el-color-primary);
  font-weight: 600;
}
.shell-sidebar :deep(.el-button.add-btn) {
  width: 100%;
  background: var(--qt-surface-background);
  border-color: var(--el-color-primary);
}
.shell-sidebar .shell-parameter-row,
.shell-sidebar .shell-date-range {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
}
.shell-sidebar .shell-date-range,
.shell-sidebar .shell-date-range :deep(.el-date-editor) {
  width: 100%;
  min-width: 0;
}
</style>
