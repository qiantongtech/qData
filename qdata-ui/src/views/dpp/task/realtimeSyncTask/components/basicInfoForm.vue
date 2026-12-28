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
    class="db-sync-form column-form"
    @submit.prevent
  >
    <div class="h2-titles row-full mt15">基础信息</div>
    <el-form-item label="任务类目" prop="catCode" :rules="rules.catCode">
      <el-tree-select
        v-bind="bind('catCode')"
        :data="catOptions"
        :props="{ value: 'code', label: 'name', children: 'children' }"
        value-key="id"
        check-strictly
        filterable
        placeholder="请选择任务类目"
        class="form-item-fill"
      />
    </el-form-item>
    <el-form-item label="任务名称" prop="name" :rules="rules.name">
      <el-input
        v-bind="bind('name')"
        placeholder="建议格式：业务域_源库到目标层_表名/主题_同步策略(全量/增量)_调度周期"
        maxlength="50"
        class="form-item-fill"
      />
    </el-form-item>
    <el-form-item
      label="责任人"
      prop="personCharge"
      :rules="rules.personCharge"
    >
      <el-tree-select
        :model-value="config.personCharge"
        :data="userList"
        :props="{ value: 'userId', label: 'nickName', children: 'children' }"
        value-key="userId"
        check-strictly
        filterable
        placeholder="请选择责任人"
        class="form-item-fill"
        @update:model-value="handlePersonChargeChange"
      />
    </el-form-item>
    <el-form-item
      label="责任电话"
      prop="contactNumber"
      :rules="rules.contactNumber"
    >
      <el-input
        v-bind="bind('contactNumber')"
        placeholder="请选择责任电话"
        disabled
        class="form-item-fill"
      />
    </el-form-item>
    <el-form-item label="任务状态" prop="releaseState">
      <el-radio-group v-bind="bind('releaseState')">
        <el-radio
          v-for="item in statusOptions"
          :key="item.value"
          :value="item.value"
        >
          {{ item.label }}
        </el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item
      label="描述"
      prop="description"
      :rules="rules.description"
      class="row-full"
    >
      <el-input
        v-bind="bind('description')"
        type="textarea"
        :rows="4"
        maxlength="256个字符"
        show-word-limit
        resize="none"
        placeholder="请输入描述"
      />
    </el-form-item>

    <template v-if="showSchedule">
      <div class="h2-titles row-full">
        调度配置
        <span class="form-item-description">
          选择自动调度后，可按每天、每小时等周期运行任务。
        </span>
      </div>
      <el-form-item
        label="执行方式"
        prop="executionMode"
        :rules="rules.executionMode"
      >
        <el-radio-group
          :model-value="config.executionMode"
          @change="handleExecutionModeChange"
        >
          <el-radio
            v-for="mode in EXECUTION_MODE_OPTIONS"
            :key="mode.value"
            :value="mode.value"
          >
            {{ mode.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item
        v-if="config.executionMode === 'CRON'"
        label="调度配置方式"
        prop="schedule.mode"
      >
        <el-radio-group
          :model-value="schedule.mode"
          @change="handleScheduleModeChange"
        >
          <!-- 已有调度暂不开放, 保留选项只做置灰 -->
          <el-radio value="EXISTING" disabled>选择已有调度</el-radio>
          <el-radio value="CUSTOM">自定义配置</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item
        v-if="config.executionMode === 'CRON' && schedule.mode === 'EXISTING'"
        label="调度配置"
        prop="schedule.bindTaskId"
        :rules="rules.bindTaskId"
        class="row-full"
      >
        <el-select
          :model-value="schedule.bindTaskId"
          filterable
          :loading="scheduleLoading"
          placeholder="请选择已有调度的任务"
          class="form-item-fill"
          @change="handleBindScheduleChange"
        >
          <el-option
            v-for="item in scheduleOptions"
            :key="item.id"
            :label="
              item.cronExpression
                ? `${item.name} / ${formatScheduleTime(item.cronExpression)}`
                : item.name
            "
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <qt-form-item
        v-if="config.executionMode === 'CRON' && schedule.mode === 'CUSTOM'"
        label="调度周期"
        prop="schedule.cronExpression"
        :rules="rules.cronExpression"
        tip="定义任务自动触发的时间和频率"
      >
        <el-input
          :model-value="formatScheduleTime(schedule.cronExpression)"
          readonly
          placeholder="请配置调度周期"
        >
          <template #append>
            <el-button
              ref="cronTriggerRef"
              type="primary"
              class="qt-btn-theme"
              @click="openCronVisible = true"
            >
              配置
            </el-button>
          </template>
        </el-input>
      </qt-form-item>

      <el-dialog
        v-model="openCronVisible"
        title="设置调度周期"
        class="dialog"
        destroy-on-close
        @closed="handleCronDialogClosed"
      >
        <crontab
          show-schedule-summary
          :expression="schedule.cronExpression"
          @hide="openCronVisible = false"
          @fill="handleCronFill"
        />
      </el-dialog>
    </template>
  </el-form>
</template>

<script setup name="OfflineSyncBasicInfoForm">
/**
 * @file basicInfoForm.vue
 * @description 任务基础信息、责任人及调度配置表单。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, getCurrentInstance, onMounted, ref, toValue } from "vue";

import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat.js";
import { listDppEtlTask } from "@/api/dpp/task/index.js";
import { deptUserTree } from "@/api/system/system/user.js";
import { EXECUTION_MODE_OPTIONS } from "@/utils/dpp/task/model.js";
import { formatScheduleTime } from "@/utils/cronUtils";
import useUserStore from "@/store/system/user";
import Crontab from "@/components/QtCrontab/index.vue";

import { useModelForm } from "../connectors/shared/useModelForm.js";

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({}),
  },
  showSchedule: {
    type: Boolean,
    default: true,
  },
});

const emit = defineEmits(["update:modelValue"]);

const { proxy } = getCurrentInstance();
const userStore = useUserStore();
const dict = proxy.useDict("dpp_etl_task_status");

const DEFAULT_CONFIG = {
  catCode: "",
  name: "",
  description: "",
  personCharge: null,
  contactNumber: "",
  releaseState: "0",
  executionMode: "MANUAL",
  schedule: { mode: "CUSTOM", bindTaskId: null, cronExpression: "" },
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);

const formRef = ref(null);
const catOptions = ref([]);
const userList = ref([]);
const scheduleOptions = ref([]);
const scheduleLoading = ref(false);
const openCronVisible = ref(false);
const cronTriggerRef = ref(null);

// 调度项是嵌套结构, 统一从这里取, 避免 undefined
const schedule = computed(
  () => config.value.schedule || DEFAULT_CONFIG.schedule
);

// 任务状态选项: 草稿状态(-1)不允许在向导中直接选择
const statusOptions = computed(() =>
  (toValue(dict.dpp_etl_task_status) || []).filter(
    (item) => String(item.value) !== "-1"
  )
);

function required(message, trigger = "change") {
  return { required: true, message, trigger };
}

const rules = {
  catCode: [required("请选择任务类目")],
  name: [
    required("请输入任务名称", "blur"),
    { max: 50, message: "任务名称不能超过50个字符", trigger: "blur" },
  ],
  personCharge: [required("请选择责任人")],
  contactNumber: [required("请选择责任人")],
  description: [
    { max: 256, message: "描述不能超过256个字符", trigger: "blur" },
  ],
  executionMode: [required("请选择执行方式")],
  bindTaskId: [required("请选择已有调度")],
  cronExpression: [required("请配置调度周期", ["blur", "change"])],
};

const userMap = computed(() => {
  const map = {};
  const walk = (nodes = []) =>
    nodes.forEach((node) => {
      if (node.userId) map[node.userId] = node;
      walk(node.children);
    });
  walk(userList.value);
  return map;
});

/**
 * 责任人变更时一并写回选中值与联系方式: 受控表单一次 emit 合并两个键,
 * 避免分两次 emit 时后一次基于旧 modelValue 覆盖掉刚选的责任人
 * @param {Number} userId 责任人 id
 */
function handlePersonChargeChange(userId) {
  update({
    personCharge: userId,
    contactNumber: userMap.value[userId]?.phonenumber || "",
  });
}

/**
 * 切换执行方式一律重置调度配置, 避免残留另一种模式的校验项
 * @param {String} mode 执行方式
 */
function handleExecutionModeChange(mode) {
  update({
    executionMode: mode,
    schedule: { mode: "CUSTOM", bindTaskId: null, cronExpression: "" },
  });
  if (mode === "CRON" && !scheduleOptions.value.length) loadScheduleOptions();
}

/**
 * 切换调度配置方式时清空另一种方式已选的值
 * @param {String} mode 调度配置方式
 */
function handleScheduleModeChange(mode) {
  update({ schedule: { mode, bindTaskId: null, cronExpression: "" } });
}

/**
 * 选择已有调度: 直接沿用目标任务上的 Cron
 * @param {Number} taskId 被绑定的任务 id
 */
function handleBindScheduleChange(taskId) {
  const target = scheduleOptions.value.find((item) => item.id === taskId);
  update({
    schedule: {
      mode: "EXISTING",
      bindTaskId: taskId,
      cronExpression: target?.cronExpression || "",
    },
  });
}

/**
 * Cron 生成器回填
 * @param {String} value Cron 表达式
 */
function handleCronFill(value) {
  update({ schedule: { ...schedule.value, cronExpression: value } });
}

/**
 * 弹窗关闭后焦点会回到"配置"按钮, 主动失焦避免残留选中态
 */
function handleCronDialogClosed() {
  cronTriggerRef.value?.blur();
}

/**
 * 校验基础信息与调度配置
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
 * 暂存校验: 只校验基本信息必填项, 不校验调度配置（与 offline 同口径）
 * @returns {Promise<Boolean>} 是否通过校验
 */
async function validateDraft() {
  if (!formRef.value) return false;
  return formRef.value
    .validateField([
      "catCode",
      "name",
      "personCharge",
      "contactNumber",
      "description",
    ])
    .then(() => true)
    .catch(() => false);
}

async function loadCatOptions() {
  const res = await listAttTaskCat({
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    validFlag: true,
  });
  catOptions.value = proxy.handleTree(res.data || [], "id", "parentId");
}

async function loadUserList() {
  const res = await deptUserTree();
  userList.value = res.data || [];
}

async function loadScheduleOptions() {
  scheduleLoading.value = true;
  try {
    const res = await listDppEtlTask({
      pageNum: 1,
      pageSize: 9999,
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
    });
    scheduleOptions.value = (res.data?.rows || []).filter(
      (item) => item.cronExpression
    );
  } finally {
    scheduleLoading.value = false;
  }
}

onMounted(() => {
  loadCatOptions();
  loadUserList();
});

defineExpose({ validate, validateDraft });
</script>
