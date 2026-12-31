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
  <el-dialog
    v-model="visibleDialog"
    draggable
    class="dialog"
    :title="title"
    width="60%"
    :append-to="appendToContainer"
    destroy-on-close
    @open="handleOpen"
  >
    <el-form
      ref="addFormRef"
      :model="form"
      label-width="146px"
      class="column-form"
      @submit.prevent
    >
      <div class="h2-title row-full">基本信息</div>
      <el-form-item
        label="任务类目"
        prop="catCode"
        :rules="[
          { required: true, message: '请选择任务类目', trigger: 'change' },
        ]"
      >
        <el-tree-select
          filterable
          v-model="form.catCode"
          :data="deptOptions"
          :props="{ value: 'code', label: 'name', children: 'children' }"
          value-key="id"
          placeholder="请选择任务类目"
          check-strictly
        />
      </el-form-item>
      <el-form-item
        label="任务名称"
        prop="name"
        :rules="[
          { required: true, message: '请输入任务名称', trigger: 'blur' },
          { max: 50, message: '任务名称不能超过50个字符', trigger: 'blur' },
        ]"
      >
        <el-input
          v-model="form.name"
          placeholder="建议格式：业务域_源到目标_表名或主题_全量或增量_周期"
          maxlength="50"
        />
      </el-form-item>
      <el-form-item
        label="责任人"
        prop="personCharge"
        :rules="[
          { required: true, message: '请选择责任人', trigger: 'change' },
        ]"
      >
        <el-tree-select
          filterable
          v-model="form.personCharge"
          :data="userList"
          :props="{ value: 'userId', label: 'nickName', children: 'children' }"
          value-key="userId"
          placeholder="任务维护责任人，用于异常跟进和追溯"
          check-strictly
          @change="handleContactChange"
        />
      </el-form-item>
      <el-form-item
        label="联系电话"
        prop="contactNumber"
        :rules="[
          {
            pattern: /^(?:(?:\+|00)86)?1[3-9]\d{9}$/,
            message: '请输入有效的手机号码',
            trigger: 'blur',
          },
        ]"
      >
        <el-input
          v-model="form.contactNumber"
          placeholder="责任人联系电话，随责任人自动带出"
          disabled
        />
      </el-form-item>

      <qt-form-item
        label="输入数据源"
        prop="sourceConnectorId"
        tip="决定第三步加载的输入配置表单"
        :rules="[
          { required: true, message: '请选择输入数据源', trigger: 'change' },
        ]"
      >
        <el-select
          v-model="form.sourceConnectorId"
          filterable
          placeholder="请选择输入数据源类型"
          class="w100"
          @change="handleEndpointTypeChange('source')"
        >
          <el-option-group
            v-for="group in sourceGroups"
            :key="group.category"
            :label="group.label"
          >
            <el-option
              v-for="item in group.options"
              :key="item.id"
              :label="item.label"
              :value="item.id"
            />
          </el-option-group>
        </el-select>
      </qt-form-item>
      <qt-form-item
        label="输入数据源连接"
        prop="sourceDatasourceId"
        tip="只列出该类型可承接的平台数据源连接"
        :rules="[
          {
            required: true,
            message: '请选择输入数据源连接',
            trigger: 'change',
          },
        ]"
      >
        <el-select
          v-model="form.sourceDatasourceId"
          filterable
          clearable
          :loading="datasourceLoading"
          :disabled="!form.sourceConnectorId"
          :placeholder="
            form.sourceConnectorId
              ? '请选择输入数据源连接'
              : '请先选择输入数据源'
          "
          class="w100"
        >
          <template #prefix>
            <img
              v-if="endpointIcon('source')"
              :src="endpointIcon('source')"
              class="prefix-icon"
              alt=""
            />
          </template>
          <el-option
            v-for="item in datasourceOptions('source')"
            :key="item.id"
            :label="item.datasourceName"
            :value="item.id"
          >
            <div class="option-content">
              <img
                v-if="getDatasourceIcon(item.datasourceType)"
                :src="getDatasourceIcon(item.datasourceType)"
                class="option-icon"
              />
              <span class="option-text">{{ item.datasourceName }}</span>
              <span class="option-type">{{ item.datasourceType }}</span>
            </div>
          </el-option>
        </el-select>
      </qt-form-item>
      <qt-form-item
        label="输出数据源"
        prop="sinkConnectorId"
        tip="决定第四步加载的输出配置表单"
        :rules="[
          { required: true, message: '请选择输出数据源', trigger: 'change' },
        ]"
      >
        <el-select
          v-model="form.sinkConnectorId"
          filterable
          placeholder="请选择输出数据源类型"
          class="w100"
          @change="handleEndpointTypeChange('sink')"
        >
          <el-option-group
            v-for="group in sinkGroups"
            :key="group.category"
            :label="group.label"
          >
            <el-option
              v-for="item in group.options"
              :key="item.id"
              :label="item.label"
              :value="item.id"
            />
          </el-option-group>
        </el-select>
      </qt-form-item>
      <qt-form-item
        label="输出数据源连接"
        prop="sinkDatasourceId"
        tip="只列出该类型可承接的平台数据源连接"
        :rules="[
          {
            required: true,
            message: '请选择输出数据源连接',
            trigger: 'change',
          },
        ]"
      >
        <el-select
          v-model="form.sinkDatasourceId"
          filterable
          clearable
          :loading="datasourceLoading"
          :disabled="!form.sinkConnectorId"
          :placeholder="
            form.sinkConnectorId ? '请选择输出数据源连接' : '请先选择输出数据源'
          "
          class="w100"
        >
          <template #prefix>
            <img
              v-if="endpointIcon('sink')"
              :src="endpointIcon('sink')"
              class="prefix-icon"
              alt=""
            />
          </template>
          <el-option
            v-for="item in datasourceOptions('sink')"
            :key="item.id"
            :label="item.datasourceName"
            :value="item.id"
          >
            <div class="option-content">
              <img
                v-if="getDatasourceIcon(item.datasourceType)"
                :src="getDatasourceIcon(item.datasourceType)"
                class="option-icon"
              />
              <span class="option-text">{{ item.datasourceName }}</span>
              <span class="option-type">{{ item.datasourceType }}</span>
            </div>
          </el-option>
        </el-select>
      </qt-form-item>

      <el-form-item
        label="执行方式"
        prop="executionMode"
        :rules="[
          { required: true, message: '请选择执行方式', trigger: 'change' },
        ]"
      >
        <el-radio-group
          v-model="form.executionMode"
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
      <el-form-item label="任务状态" prop="releaseState">
        <el-radio-group class="w100" v-model="form.releaseState">
          <el-radio
            v-for="dict in dpp_etl_task_status"
            :key="dict.value"
            :value="dict.value"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
      </el-form-item>

      <div class="h2-title row-full">
        调度设置<span class="form-item-description">设置任务的调度周期。</span>
      </div>
      <el-form-item v-if="form.executionMode === 'CRON'" label="调度配置方式">
        <el-radio-group
          v-model="form.scheduleMode"
          @change="handleScheduleModeChange"
        >
          <el-radio value="EXISTING">选择已有调度</el-radio>
          <el-radio value="CUSTOM">自定义配置</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item
        v-if="form.executionMode === 'CRON' && form.scheduleMode === 'EXISTING'"
        label="调度配置"
        prop="bindTaskId"
        :rules="[
          { required: true, message: '请选择已有调度', trigger: 'change' },
        ]"
      >
        <schedule-select
          :model-value="form.bindTaskId"
          :label="selectedScheduleLabel"
          :options="scheduleOptions"
          :loading="scheduleLoading"
          @select="handleBindScheduleSelect"
        />
      </el-form-item>
      <qt-form-item
        v-if="form.executionMode === 'CRON' && form.scheduleMode === 'CUSTOM'"
        label="调度周期"
        prop="crontab"
        tip="定义任务自动触发的时间和频率"
        :rules="[
          {
            required: true,
            message: '请配置调度周期',
            trigger: ['blur', 'change'],
          },
        ]"
      >
        <el-input
          :model-value="formatScheduleTime(form.crontab)"
          placeholder="请配置调度周期"
          readonly
        >
          <template #append>
            <el-button
              type="primary"
              class="qt-btn-theme"
              icon="Timer"
              @click="handleShowCron"
            >
              配置
            </el-button>
          </template>
        </el-input>
      </qt-form-item>
    </el-form>

    <template #footer>
      <div class="text-right">
        <el-button @click="closeDialog">取消</el-button>
        <el-button icon="Collection" :loading="saveLoading" @click="handleSave"
          >仅保存</el-button
        >
        <el-button
          type="primary"
          icon="CircleCheck"
          :loading="saveLoading"
          @click="handleConfirm"
        >
          保存并配置流程
        </el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog
    title="设置调度周期"
    v-model="openCron"
    class="dialog"
    :append-to="appendToContainer"
    destroy-on-close
  >
    <crontab
      show-schedule-summary
      :expression="form.crontab"
      @hide="openCron = false"
      @fill="crontabFill"
    />
  </el-dialog>
</template>

<script setup name="OfflineSyncAddDialog">
import {
  computed,
  getCurrentInstance,
  onMounted,
  reactive,
  ref,
  toRef,
} from "vue";

import Crontab from "@/components/QtCrontab/index.vue";
import ScheduleSelect from "@/components/QtScheduleSelect/index.vue";
import { getDatasourceIcon } from "@/components/QtDatasource/config.js";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat.js";
import { listDaDatasource } from "@/api/da/dataSource/dataSource.js";
import { deptUserTree } from "@/api/system/system/user.js";
import {
  EXECUTION_MODE_OPTIONS,
  fetchScheduleOptions,
} from "@/utils/dpp/task/model.js";
import { formatScheduleTime } from "@/utils/cronUtils";
import useUserStore from "@/store/system/user";

import { createEmptyTask } from "../model.js";
import { buildDraftPayload } from "../payload.js";
import { listConnectorGroups, matchConnectorId } from "../connectors/index.js";
import {
  getDatasourceDbname,
  parseDatasourceConfig,
} from "../connectors/shared/datasource.js";

const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: "新增离线同步任务" },
});

const emit = defineEmits(["update:visible", "save", "confirm"]);

const { proxy } = getCurrentInstance();
const userStore = useUserStore();
const { dpp_etl_task_status } = proxy.useDict("dpp_etl_task_status");

// 弹窗挂在列表页的 .app-container 上, 与开发任务新增弹窗同一口径
const appendToContainer = toRef(proxy.$parent?.$refs || {}, "app-container");

const visibleDialog = computed({
  get: () => props.visible,
  set: (value) => emit("update:visible", value),
});

function createForm() {
  return {
    catCode: "",
    name: "",
    personCharge: "",
    contactNumber: "",
    description: "",
    releaseState: "0",
    executionMode: "MANUAL",
    sourceConnectorId: "",
    sourceDatasourceId: null,
    sinkConnectorId: "",
    sinkDatasourceId: null,
    scheduleMode: "CUSTOM",
    bindTaskId: null,
    crontab: "",
  };
}

const addFormRef = ref(null);
const form = reactive(createForm());
const saveLoading = ref(false);
const openCron = ref(false);

const deptOptions = ref([]);
const userList = ref([]);
const datasourceList = ref([]);
const datasourceLoading = ref(false);
const scheduleOptions = ref([]);
const scheduleLoading = ref(false);

const sourceGroups = listConnectorGroups("source");
const sinkGroups = listConnectorGroups("sink");

// Display text for the selected schedule: prefer its name, fall back to Cron if the schedule was deleted
const selectedScheduleLabel = computed(() => {
  const target = scheduleOptions.value.find(
    (item) => item.id === form.bindTaskId
  );
  if (target?.name) {
    return target.cronExpression
      ? `${target.name} / ${formatScheduleTime(target.cronExpression)}`
      : target.name;
  }
  return form.crontab ? formatScheduleTime(form.crontab) : "";
});

// 责任人树是部门+人员混合结构, 联系电话要按人员 id 递归查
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
 * 某端可选的平台数据源连接: 由连接器声明的平台类型反查收敛
 * @param {String} direction source | sink
 * @returns {Array<Object>} 数据源连接列表
 */
function datasourceOptions(direction) {
  const connectorId =
    direction === "source" ? form.sourceConnectorId : form.sinkConnectorId;
  if (!connectorId) return [];
  return datasourceList.value.filter(
    (item) => matchConnectorId(item.datasourceType, direction) === connectorId
  );
}

function endpointIcon(direction) {
  const id =
    direction === "source" ? form.sourceDatasourceId : form.sinkDatasourceId;
  const item = datasourceOptions(direction).find((entry) => entry.id === id);
  return getDatasourceIcon(item?.datasourceType);
}

function handleContactChange(userId) {
  form.contactNumber = userMap.value[userId]?.phonenumber || "";
}

/**
 * 换数据源类型后原连接不再属于该类型
 * @param {String} direction source | sink
 */
function handleEndpointTypeChange(direction) {
  if (direction === "source") form.sourceDatasourceId = null;
  else form.sinkDatasourceId = null;
}

/**
 * 切回手动执行时调度字段作废
 * @param {String} mode 执行方式
 */
function handleExecutionModeChange(mode) {
  form.scheduleMode = "CUSTOM";
  form.bindTaskId = null;
  form.crontab = "";
  if (mode === "CRON" && !scheduleOptions.value.length) loadScheduleOptions();
}

function handleScheduleModeChange() {
  form.bindTaskId = null;
  form.crontab = "";
}

/**
 * Select an existing schedule and reuse its Cron expression
 * @param {Number} taskId selected schedule id
 */
function handleBindScheduleSelect(taskId) {
  const target = scheduleOptions.value.find((item) => item.id === taskId);
  addFormRef.value?.clearValidate("bindTaskId");
  form.bindTaskId = taskId;
  form.crontab = target?.cronExpression || "";
}

function handleShowCron() {
  openCron.value = true;
}

function crontabFill(value) {
  form.crontab = value;
}

function closeDialog() {
  emit("update:visible", false);
}

/**
 * 端点草稿: 只落连接器与选中的连接, 库表与字段配置由向导补全
 * @param {String} direction source | sink
 * @returns {Object} { connectorId, config, fields }
 */
function buildEndpoint(direction) {
  const connectorId =
    direction === "source" ? form.sourceConnectorId : form.sinkConnectorId;
  const datasourceId =
    direction === "source" ? form.sourceDatasourceId : form.sinkDatasourceId;
  const datasource = datasourceList.value.find(
    (item) => item.id === datasourceId
  );
  const database = getDatasourceDbname(datasource);

  return {
    connectorId,
    config: {
      datasourceId,
      datasourceName: datasource?.datasourceName || "",
      datasourceType: datasource?.datasourceType || "",
      datasourceConfig: parseDatasourceConfig(datasource),
      ...(database ? { database } : {}),
    },
    fields: [],
  };
}

/**
 * 组装暂存请求体: 结构与向导的暂存完全一致
 * @returns {Object} 后端请求体
 */
function buildPayload() {
  const task = {
    ...createEmptyTask(),
    catCode: form.catCode,
    name: form.name,
    description: form.description,
    personCharge: form.personCharge,
    contactNumber: form.contactNumber,
    releaseState: form.releaseState,
    executionMode: form.executionMode,
    schedule:
      form.executionMode === "CRON"
        ? {
            mode: form.scheduleMode,
            bindTaskId: form.bindTaskId,
            cronExpression: form.crontab,
          }
        : { mode: "CUSTOM", bindTaskId: null, cronExpression: "" },
    source: buildEndpoint("source"),
    sink: buildEndpoint("sink"),
  };
  return buildDraftPayload(task, {
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
  });
}

/**
 * 校验后把请求体交给父层, 由父层决定只刷新还是继续进向导
 * @param {String} event save | confirm
 */
async function submitEvent(event) {
  if (saveLoading.value) return;
  const passed = await addFormRef.value
    ?.validate()
    .then(() => true)
    .catch(() => false);
  if (!passed) return;

  saveLoading.value = true;
  try {
    emit(event, buildPayload());
  } finally {
    saveLoading.value = false;
  }
}

function handleSave() {
  submitEvent("save");
}

function handleConfirm() {
  submitEvent("confirm");
}

/**
 * 每次打开重置表单并补齐下拉
 */
async function handleOpen() {
  Object.assign(form, createForm());
  addFormRef.value?.clearValidate();
  await Promise.all([
    loadCatOptions(),
    loadUserList(),
    loadDatasourceList(),
    loadScheduleOptions(),
  ]);
}

async function loadCatOptions() {
  const res = await listAttTaskCat({
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    validFlag: true,
  });
  deptOptions.value = proxy.handleTree(res.data || [], "id", "parentId");
}

async function loadUserList() {
  const res = await deptUserTree();
  userList.value = res.data || [];
}

async function loadDatasourceList() {
  datasourceLoading.value = true;
  try {
    const res = await listDaDatasource({
      pageSize: 9999,
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
    });
    datasourceList.value = res.data?.rows || [];
  } finally {
    datasourceLoading.value = false;
  }
}

async function loadScheduleOptions() {
  scheduleLoading.value = true;
  try {
    scheduleOptions.value = await fetchScheduleOptions();
  } catch {
    scheduleOptions.value = [];
  } finally {
    scheduleLoading.value = false;
  }
}

onMounted(loadUserList);
</script>
