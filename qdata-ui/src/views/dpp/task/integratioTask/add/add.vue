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
    width="60%"
    v-model="visibleDialog"
    draggable
    class="dialog"
    :title="title"
    destroy-on-close
    :append-to="$refs['app-container']"
  >
    <el-form
      ref="daDiscoveryTaskRef"
      :model="form"
      :rules="title == '任务详情' ? {} : rules"
      label-width="146px"
      @submit.prevent
      :disabled="title == '任务详情'"
      class="column-form"
    >
      <div class="h2-title row-full">基本信息</div>
      <el-form-item label="任务类目" prop="catCode">
        <el-tree-select
          :default-expanded-keys="defaultExpandedCats"
          filterable
          v-model="form.catCode"
          :data="deptOptions"
          :props="{ value: 'code', label: 'name', children: 'children' }"
          value-key="id"
          placeholder="请选择任务类目"
          check-strictly
          @node-click="handleNodeClick"
        />
      </el-form-item>
      <el-form-item label="任务名称" prop="name">
        <el-input
          v-if="title != '任务详情'"
          v-model="form.name"
          :placeholder="
            props.mode === 'stream'
              ? '建议格式：业务域_实时源端到目标端_表名'
              : '建议格式：业务域_源端到目标端_表名'
          "
          maxlength="50个字符"
        />
        <div class="form-readonly" v-else>{{ form.name }}</div>
      </el-form-item>
      <el-form-item
        label="责任人"
        prop="personCharge"
        tip="任务维护责任人，用于异常跟进和追溯"
      >
        <el-tree-select
          filterable
          v-model="form.personCharge"
          :data="userList"
          :props="{
            value: 'userId',
            label: 'nickName',
            children: 'children',
          }"
          value-key="ID"
          placeholder="请选择责任人"
          check-strictly
          @change="handleContactChange"
        />
      </el-form-item>
      <el-form-item
        label="联系电话"
        prop="contactNumber"
        tip="责任人联系电话，随责任人自动带出"
      >
        <el-input
          v-if="title != '任务详情'"
          v-model="form.contactNumber"
          placeholder="请输入联系电话"
          disabled
        >
        </el-input>
        <div class="form-readonly" v-else>{{ form.contactNumber }}</div>
      </el-form-item>
      <el-form-item label="任务状态" prop="releaseState">
        <el-radio-group
          v-if="title != '任务详情'"
          v-model="form.releaseState"
          class="el-form-input-width"
        >
          <el-radio
            v-for="dict in statusOptions"
            :key="dict.value"
            :label="dict.value"
            :disabled="dict.value == 1"
          >
            {{ dict.label }}
          </el-radio>
        </el-radio-group>
        <div class="form-readonly" v-else>
          {{
            dpp_etl_task_status.find((item) => item.value == form.releaseState)
              ?.label || "-"
          }}
        </div>
      </el-form-item>
      <el-form-item label="描述" prop="description" class="row-full">
        <el-input
          v-if="title != '任务详情'"
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
        <div class="form-readonly textarea" v-else>
          {{ form.description || "-" }}
        </div>
      </el-form-item>

      <div class="h2-title row-full">
        执行设置
        <span class="form-item-description">
          选择任务运行的引擎，不同引擎适用于不同的计算场景与技术栈。
        </span>
      </div>
      <qt-form-item label="执行引擎" prop="taskType" class="row-full">
        <OptionCardGroup
          v-if="title != '任务详情'"
          v-model="form.taskType"
          type="engine"
          :mode="props.mode"
          :options="actuatorOptions"
        />
        <div class="form-readonly" v-else>{{ form.taskType || "-" }}</div>
      </qt-form-item>

      <qt-form-item
        v-if="props.mode !== 'stream' && title !== '任务详情'"
        label="预计同步数据量"
        class="row-full"
        tip="选择预计同步数据量将自动匹配当前引擎资源参数。"
      >
        <el-select
          :model-value="syncVolume"
          :loading="syncDictLoading"
          :disabled="syncDictLoading || syncVolumeApplying"
          clearable
          placeholder="请选择预计同步数据量"
          :no-data-text="syncDictMessage || '当前引擎暂无资源预设，请手动配置'"
          @change="changeSyncVolume"
        >
          <el-option
            v-for="item in syncVolumeOptions"
            :key="item.key"
            :label="item.label"
            :value="item.key"
          />
        </el-select>
      </qt-form-item>

      <template v-if="form.taskType == 'DATAX'">
        <qt-form-item
          label="JVM初始内存"
          prop="xms"
          tip="DataX 进程启动时申请的 JVM 堆内存"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="xmsInput"
            inputmode="numeric"
            placeholder="请输入JVM初始内存"
          >
            <template #append>MB</template>
          </el-input>
          <div class="form-readonly" v-else>
            {{ formatDataXMemoryMb(form.xms) }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="JVM最大内存"
          prop="xmx"
          tip="DataX 进程可使用的 JVM 最大堆内存"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="xmxInput"
            inputmode="numeric"
            placeholder="请输入JVM最大内存"
          >
            <template #append>MB</template>
          </el-input>
          <div class="form-readonly" v-else>
            {{ formatDataXMemoryMb(form.xmx) }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Channel并发数"
          prop="dataXChannel"
          tip="Reader 与 Writer 同时运行的数据传输通道数"
        >
          <el-input-number
            v-if="title != '任务详情'"
            v-model="form.dataXChannel"
            controls-position="right"
            :min="1"
            :max="128"
            style="width: 100%"
          />
          <div class="form-readonly" v-else>
            {{ form.dataXChannel ?? "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="字节限速"
          prop="dataXByteSpeed"
          tip="每秒最大传输字节数，0 表示不限速"
        >
          <el-input-number
            v-if="title != '任务详情'"
            v-model="form.dataXByteSpeed"
            controls-position="right"
            :min="0"
            style="width: 100%"
          />
          <div class="form-readonly" v-else>
            {{ form.dataXByteSpeed ?? "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="记录限速"
          prop="dataXRecordSpeed"
          tip="每秒最大传输记录数，0 表示不限速"
        >
          <el-input-number
            v-if="title != '任务详情'"
            v-model="form.dataXRecordSpeed"
            controls-position="right"
            :min="0"
            style="width: 100%"
          />
          <div class="form-readonly" v-else>
            {{ form.dataXRecordSpeed ?? "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="脏数据上限"
          prop="dataXErrorLimit"
          tip="允许的最大脏数据条数，超过后任务失败"
        >
          <el-input-number
            v-if="title != '任务详情'"
            v-model="form.dataXErrorLimit"
            controls-position="right"
            :min="0"
            style="width: 100%"
          />
          <div class="form-readonly" v-else>
            {{ form.dataXErrorLimit ?? "-" }}
          </div>
        </qt-form-item>
      </template>
      <template v-if="form.taskType == 'FLINK'">
        <qt-form-item
          label="JobManager内存数"
          prop="jobManagerMemory"
          tip="主控节点内存大小，如 1G、2G"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.jobManagerMemory"
            placeholder="请输入JobManager内存数"
          >
          </el-input>
          <div class="form-readonly" v-else>
            {{ form.jobManagerMemory || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="TaskManager内存数"
          prop="taskManagerMemory"
          tip="工作节点内存大小，如 2G、4G"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.taskManagerMemory"
            placeholder="请输入TaskManager内存数"
          >
          </el-input>
          <div class="form-readonly" v-else>
            {{ form.taskManagerMemory || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Slot数量"
          prop="slot"
          tip="单节点任务槽数，建议设为CPU核数"
        >
          <el-input-number
            v-if="title != '任务详情'"
            placeholder="请输入Slot数量"
            v-model="form.slot"
            controls-position="right"
            :min="0"
            style="width: 100%"
          />
          <div class="form-readonly" v-else>{{ form.slot || "-" }}</div>
        </qt-form-item>
        <qt-form-item
          label="TaskManager数量"
          prop="taskManager"
          tip="运行任务的工作节点总数"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.taskManager"
            placeholder="请输入TaskManager数量"
            style="width: 100%"
          >
          </el-input>
          <div class="form-readonly" v-else>
            {{ form.taskManager || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="并行度"
          prop="parallelism"
          tip="全局并发数，建议 ≤ 节点数×Slot数"
        >
          <el-input-number
            v-if="title != '任务详情'"
            placeholder="请输入并行度"
            v-model="form.parallelism"
            controls-position="right"
            :min="0"
            style="width: 100%"
          />
          <div class="form-readonly" v-else>
            {{ form.parallelism || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Yarn队列"
          prop="yarnQueue"
          tip="Flink使用的Yarn队列，默认default"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.yarnQueue"
            placeholder="请输入Yarn队列(选填)"
          >
          </el-input>
          <div class="form-readonly" v-else>
            {{ form.yarnQueue || "-" }}
          </div>
        </qt-form-item>
      </template>
      <template v-if="form.taskType == 'SPARK'">
        <qt-form-item
          label="Driver核心数"
          prop="driverCores"
          tip="定义任务节点的执行组织方式"
        >
          <el-input-number
            v-if="title != '任务详情'"
            placeholder="请输入Driver核心数"
            v-model="form.driverCores"
            controls-position="right"
            :min="0"
            style="width: 100%"
          />
          <div class="form-readonly" v-else>
            {{ form.driverCores || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Driver内存数"
          prop="driverMemory"
          tip="单个 Spark Executor 的内存大小"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.driverMemory"
            placeholder="请输入Driver内存数"
            style="width: 100%"
          >
          </el-input>
          <div class="form-readonly" v-else>
            {{ form.driverMemory || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Executor数量"
          prop="numExecutors"
          tip="Spark Executor 的进程数量"
        >
          <el-input-number
            v-if="title != '任务详情'"
            placeholder="请输入Executor数量"
            v-model="form.numExecutors"
            controls-position="right"
            style="width: 100%"
            :min="0"
          />
          <div class="form-readonly" v-else>
            {{ form.numExecutors || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Executor内存数"
          prop="executorMemory"
          tip="单个 Spark Executor 的内存大小"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.executorMemory"
            placeholder="请输入Executor内存数"
            style="width: 100%"
          >
          </el-input>
          <div class="form-readonly" v-else>
            {{ form.executorMemory || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Executor核心数"
          prop="executorCores"
          tip="单个 Executor 使用的 CPU 核心数"
        >
          <el-input-number
            v-if="title != '任务详情'"
            placeholder="请输入Executor核心数"
            v-model="form.executorCores"
            controls-position="right"
            style="width: 100%"
            :min="0"
          />
          <div class="form-readonly" v-else>
            {{ form.executorCores || "-" }}
          </div>
        </qt-form-item>
        <qt-form-item
          label="Yarn队列"
          prop="yarnQueue"
          tip="Spark 作业提交使用的 Yarn 资源队列"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.yarnQueue"
            placeholder="请输入Yarn队列(选填)"
          >
          </el-input>
          <div class="form-readonly" v-else>
            {{ form.yarnQueue || "-" }}
          </div>
        </qt-form-item>
      </template>

      <template v-if="props.mode !== 'stream'">
        <div class="h2-title scheduler-section-title row-full">
          调度设置
          <span class="form-item-description"
            >设置任务的调度周期及调度系统。</span
          >
        </div>
        <el-form-item label="调度系统" prop="scheduler" class="row-full">
          <OptionCardGroup
            v-if="title != '任务详情'"
            v-model="form.scheduler"
            type="scheduler"
            :options="schedulerOptions"
          />
          <div class="form-readonly" v-else>{{ form.scheduler || "-" }}</div>
        </el-form-item>
        <ScheduleConfig v-if="visibleDialog" v-model="form.crontab" prop="crontab" :readonly="title === '任务详情'">
          <qt-form-item
            label="调度周期"
            prop="crontab"
            tip="定义任务自动触发的时间和频率"
            :rules="[
              {
                required: title != '任务详情',
                message: '请配置调度周期',
                trigger: ['blur', 'change'],
              },
            ]"
          >
            <el-input
              v-if="title != '任务详情'"
              v-model="form.crontab"
              placeholder="请配置调度周期"
              readonly
            >
              <template #append>
                <el-button
                  type="primary"
                  @click="handleShowCron"
                  class="qt-btn-theme"
                >
                  配置
                  <i class="el-icon-time el-icon--right"></i>
                </el-button>
              </template>
            </el-input>
            <div class="form-readonly" v-else>{{ form.crontab }}</div>
          </qt-form-item>
        </ScheduleConfig>
        <qt-form-item
          label="Worker分组"
          prop="workerGroup"
          tip="指定该任务运行的 Worker 组，用于资源隔离和负载均衡"
        >
          <el-input
            v-if="title != '任务详情'"
            v-model="form.workerGroup"
            placeholder="请输入Worker分组"
            disabled
          />
          <div class="form-readonly" v-else>
            {{ form.workerGroup ?? "-" }}
          </div>
        </qt-form-item>
      </template>

      <div class="h2-title row-full">
        运行策略
        <span class="form-item-description">配置任务运行时的容错策略。</span>
      </div>
      <qt-form-item
        label="任务优先级"
        prop="taskPriority"
        tip="用于资源竞争时确定任务调度顺序，优先级越高越优先执行"
      >
        <el-select
          v-if="title != '任务详情'"
          clearable
          v-model="form.taskPriority"
          placeholder="请选择任务优先级"
        >
          <el-option
            v-for="(item, index) in dpp_etl_task_priority"
            :key="index"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
        <div class="form-readonly" v-else>
          {{
            dpp_etl_task_priority.find(
              (item) => item.value == form.taskPriority
            )?.label || "-"
          }}
        </div>
      </qt-form-item>
      <qt-form-item
        label="失败重试次数"
        prop="failRetryTimes"
        tip="定义任务失败后的最大自动重试次数"
      >
        <el-input
          v-if="title != '任务详情'"
          type="number"
          v-model="form.failRetryTimes"
          placeholder="请输入失败重试次数"
        >
          <template #append>次</template>
        </el-input>
        <div class="form-readonly" v-else>
          {{ form.failRetryTimes || "-" }}
        </div>
      </qt-form-item>
      <qt-form-item
        label="失败重试间隔"
        prop="failRetryInterval"
        tip="定义相邻两次失败重试的间隔分钟数"
      >
        <el-input
          v-if="title != '任务详情'"
          type="number"
          v-model="form.failRetryInterval"
          placeholder="请输入失败重试间隔"
        >
          <template #append>分</template>
        </el-input>
        <div class="form-readonly" v-else>
          {{ form.failRetryInterval || "-" }}
        </div>
      </qt-form-item>
      <qt-form-item
        label="延迟执行时间"
        prop="delayTime"
        tip="定义调度触发后的延迟执行分钟数"
      >
        <el-input
          v-if="title != '任务详情'"
          type="number"
          v-model="form.delayTime"
          placeholder="请输入延迟执行时间"
        >
          <template #append>分</template>
        </el-input>
        <div class="form-readonly" v-else>{{ form.delayTime || "-" }}</div>
      </qt-form-item>
      <qt-form-item
        label="执行策略"
        prop="executionType"
        tip="定义任务节点的执行组织方式"
      >
        <el-select
          v-if="title != '任务详情'"
          class="el-form-input-width"
          v-model="form.executionType"
          placeholder="请选择执行策略"
          style="width: 100%"
        >
          <el-option
            v-for="dict in dpp_etl_task_execution_type"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          ></el-option>
        </el-select>
        <div class="form-readonly" v-else>
          {{
            dpp_etl_task_execution_type.find(
              (item) => item.value == form.executionType
            )?.label || "-"
          }}
        </div>
      </qt-form-item>
    </el-form>
    <template #footer>
      <div style="text-align: right">
        <template v-if="info">
          <el-button @click="closeDialog">关闭</el-button>
          <el-button type="primary" v-if="!route.query.info" @click="saveClose"
            >保存</el-button
          >
        </template>
        <template v-else>
          <el-button @click="closeDialog">取消</el-button>
          <el-button :loading="saveLoading" @click="saveClose"
            >仅保存</el-button
          >
          <el-button type="primary" :loading="saveLoading" @click="saveData"
            >保存并配置流程</el-button
          >
        </template>
      </div>
    </template>
  </el-dialog>

  <el-dialog
    title="Cron表达式生成器"
    v-model="openCron"
    class="dialog"
    :append-to="$refs['app-container']"
    destroy-on-close
  >
    <!--    <crontab ref="crontabRef" @hide="openCron = false" @fill="crontabFill" :expression="expression" :Crontab="false">-->
    <crontab
      ref="crontabRef"
      @hide="openCron = false"
      @fill="crontabFill"
      :expression="expression"
    >
    </crontab>
  </el-dialog>
</template>

<script setup>
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import Crontab from "@/components/QtCrontab/index.vue";
import QtTagGroup from "@/components/QtTagGroup/index.vue";
import OptionCardGroup from "./components/OptionCardGroup.vue";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { getDicts } from "@/api/system/system/dict/data";
import {
  getSyncVolumeOptions,
  parseSyncVolumeConfig,
  syncVolumeDictTypes,
} from "./syncVolume";
const { proxy } = getCurrentInstance();
const { setRefreshNeeded } = usePageRefresh("integratioTask");
const {
  dpp_etl_task_execution_type,
  dpp_etl_task_status,
  dpp_etl_task_priority,
} = proxy.useDict(
  "dpp_etl_task_execution_type",
  "dpp_etl_task_status",
  "dpp_etl_task_priority"
);

// 任务状态选项：新增/修改表单不展示草稿(-1)
const statusOptions = computed(() =>
  (dpp_etl_task_status.value || []).filter(
    (item) => String(item.value) !== "-1"
  )
);
import { useRoute, useRouter } from "vue-router";
const route = useRoute();
const router = useRouter();

const actuator_type = computed(() => {
  if (props.mode === "stream") {
    return [{ label: "Flink", value: "FLINK" }];
  }
  return [
    { label: "DataX", value: "DATAX" },
    { label: "Spark", value: "SPARK" },
    { label: "Flink", value: "FLINK" },
  ];
});

const scheduler_type = [
  { label: "DolphinScheduler", value: "DOLPHINSCHEDULER" },
  { label: "Quartz", value: "QUARTZ" },
];

const actuatorOptions = computed(() => {
  return actuator_type.value.map((item) => {
    return {
      ...item,
      disabled: !!props.data.id,
    };
  });
});

const schedulerOptions = computed(() => {
  return scheduler_type.map((item) => {
    return {
      ...item,
      disabled: item.value === "QUARTZ" || !!props.data.id,
    };
  });
});

const dataXDefaultConfig = {
  xms: "1024m",
  xmx: "2048m",
  dataXChannel: 1,
  dataXByteSpeed: 0,
  dataXRecordSpeed: 0,
  dataXErrorLimit: 0,
};

const getDataXMemoryMbValue = (value) => {
  const matched = String(value ?? "")
    .trim()
    .match(/^(\d+)([mMgG])?$/);
  if (!matched) return "";
  return matched[2]?.toLowerCase() === "g"
    ? String(Number(matched[1]) * 1024)
    : matched[1];
};

const formatDataXMemoryMb = (value) => {
  const memoryMb = getDataXMemoryMbValue(value);
  return memoryMb ? `${memoryMb} MB` : "-";
};

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  data: { type: Object, default: () => ({}) },
  deptOptions: { type: Object, default: () => ({}) },
  userList: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  catCode: { type: String, default: "" },
  mode: { type: String, default: "" }, // 'batch' | 'stream' | ''
});

const emit = defineEmits(["update:visible", "confirm", "save"]);

// 定义表单验证规则
const rules = computed(() => {
  const baseRules = {
    name: [
      { required: true, message: "请输入任务名称", trigger: "blur" },
      {
        validator: (rule, value, callback) => {
          if (value && value.trim() === "") {
            callback(new Error("请输入任务名称"));
          } else {
            callback();
          }
        },
        trigger: "blur",
      },
    ],
    catCode: [{ required: true, message: "请选择任务类目", trigger: "change" }],
    executionType: [
      { required: true, message: "请选择执行策略", trigger: "change" },
    ],
    taskType: [
      { required: true, message: "请选择执行引擎", trigger: "change" },
    ],
    releaseState: [
      { required: true, message: "请选择任务状态", trigger: "change" },
    ],
    personCharge: [
      { required: true, message: "请选择责任人", trigger: "change" },
    ],
  };
  return baseRules;
});
const form = ref({
  catId: "",
  name: "",
  catCode: "", // Can be initialized to empty or set to default value
  executionType: "SERIAL_DISCARD", // Initialized to empty or default value
  scheduler: "DOLPHINSCHEDULER",
  crontab: "0 0 0 * * ?",
  releaseState: "0",
  description: "",
  contactNumber: "",
  personCharge: "",
  // Newly added
  taskPriority: "HIGH",
  workerGroup: "default",
  failRetryTimes: 0,
  failRetryInterval: 0,
  delayTime: 0,
  taskType: "SPARK",
  // DataX configuration
  ...dataXDefaultConfig,
  // Fink配置
  taskExecuteType: "", // SPARK引擎时为空
  jobManagerMemory: "1G",
  taskManagerMemory: "2G",
  slot: 2,
  taskManager: 2,
  parallelism: 2,
  // Spark configuration
  driverCores: 1,
  driverMemory: "512m",
  numExecutors: 1,
  executorMemory: "512m",
  executorCores: 1,
  yarnQueue: "",
});

const createDataXMemoryMbModel = (field) =>
  computed({
    get: () => getDataXMemoryMbValue(form.value[field]),
    set: (value) => {
      const memoryMb = String(value ?? "").replace(/\D/g, "");
      form.value[field] = memoryMb ? `${memoryMb}m` : "";
    },
  });

const xmsInput = createDataXMemoryMbModel("xms");
const xmxInput = createDataXMemoryMbModel("xmx");

// 档位是本次配置的辅助状态，不加入任务提交对象，也不从历史资源参数反推。
const syncVolume = ref("");
const syncVolumeApplying = ref(false);
const syncDictLoading = ref(false);
const syncDictMessage = ref("");
const syncDictItems = ref([]);
const syncVolumeOptions = computed(() =>
  getSyncVolumeOptions(syncDictItems.value)
);
let syncVolumeRevision = 0;
const syncDictCache = new Map();

const applySyncVolume = (key) => {
  const option = syncVolumeOptions.value.find((item) => item.key === key);
  if (!option) {
    proxy.$modal.msgWarning(
      "当前引擎没有对应的数据量配置，已保留原有资源参数，请手动检查。"
    );
    return false;
  }
  try {
    const resources = parseSyncVolumeConfig(form.value.taskType, option.value);
    if (!Object.keys(resources).length) {
      let keys = "";
      try {
        let config =
          typeof option.value === "string"
            ? JSON.parse(option.value)
            : option.value;
        if (typeof config === "string") config = JSON.parse(config);
        keys = Object.keys(config || {}).join(", ");
      } catch {
        keys = "无法解析配置 JSON";
      }
      throw new Error(
        `当前引擎=${form.value.taskType}，字典配置字段=${keys || "空"}`
      );
    }
    Object.assign(form.value, resources);
    return true;
  } catch (error) {
    proxy.$modal.msgWarning(
      `资源字典配置无效，已保留原有参数：${error.message}`
    );
    return false;
  }
};

const changeSyncVolume = (key) => {
  if (!key) {
    syncVolumeRevision++;
    syncVolume.value = "";
    return;
  }
  if (syncDictLoading.value) return;
  const revision = ++syncVolumeRevision;
  syncVolumeApplying.value = true;
  try {
    if (revision === syncVolumeRevision && applySyncVolume(key)) {
      syncVolume.value = key;
    }
  } finally {
    syncVolumeApplying.value = false;
  }
};

watch(
  () => [form.value.taskType, props.visible, props.mode],
  async ([engine, visible, mode]) => {
    const revision = ++syncVolumeRevision;
    syncDictItems.value = [];
    syncDictMessage.value = "";
    syncDictLoading.value = false;
    if (!visible || mode === "stream" || props.title === "任务详情") return;
    const dictType = syncVolumeDictTypes[engine];
    if (!dictType) return;
    syncDictLoading.value = true;
    try {
      let items = syncDictCache.get(dictType);
      if (!items) {
        const response = await getDicts(dictType);
        items = (response.data || []).map((item) => ({
          label: item.dictLabel,
          value: item.dictValue,
          remark: item.remark,
          elTagType: item.listClass,
          elTagClass: item.cssClass,
        }));
        syncDictCache.set(dictType, items);
      }
      if (revision !== syncVolumeRevision) return;
      syncDictItems.value = items;
      if (!syncVolumeOptions.value.length) {
        syncDictMessage.value =
          "当前引擎暂无可识别的资源预设，请手动配置；字典备注应填写档位编码。";
      }
      if (syncVolume.value) applySyncVolume(syncVolume.value);
    } catch {
      if (revision === syncVolumeRevision) {
        syncDictMessage.value =
          "资源字典加载失败，已保留原有参数，请手动配置或重新打开后重试。";
        proxy.$modal.msgWarning(syncDictMessage.value);
      }
    } finally {
      if (revision === syncVolumeRevision) syncDictLoading.value = false;
    }
  },
  { immediate: true }
);

const defaultFormState = {
  name: "",
  catId: "",
  catCode: "",
  executionType: "SERIAL_DISCARD",
  scheduler: "DOLPHINSCHEDULER",
  crontab: "0 0 0 * * ?",
  releaseState: "0",
  description: "",
  contactNumber: "",
  personCharge: "",
  taskPriority: "HIGH",
  workerGroup: "default",
  failRetryTimes: 0,
  failRetryInterval: 0,
  delayTime: 0,
  taskType: "SPARK",
  taskExecuteType: "",
  jobManagerMemory: "1G",
  taskManagerMemory: "2G",
  slot: 2,
  taskManager: 2,
  parallelism: 2,
  driverCores: 1,
  driverMemory: "512m",
  numExecutors: 1,
  executorMemory: "512m",
  executorCores: 1,
  yarnQueue: "",
};

const reset = () => {
  syncVolumeRevision++;
  syncVolume.value = "";
  proxy.resetForm("daDiscoveryTaskRef");
  form.value = {
    ...defaultFormState,
    ...dataXDefaultConfig,
  };
};

watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      syncVolume.value = "";
      if (props.data.id) {
        let data = JSON.parse(JSON.stringify(props.data.taskConfig));
        console.log("🚀 ~ props.data.taskConfig:", props.data.taskConfig);
        let draftJson = JSON.parse(data.draftJson || "{}");
        form.value = {
          ...defaultFormState,
          ...dataXDefaultConfig,
          ...data,
          ...draftJson,
        };
        form.value.personCharge = Number(form.value.personCharge) || "";
        form.value.crontab = props?.data.taskConfig?.crontab;
      } else {
        form.value.catCode = props?.catCode || "";
      }
      // stream 模式：执行引擎固定 FLINK，执行类型固定 流处理 STREAM
      if (props.mode === "stream") {
        form.value.taskType = "FLINK";
        form.value.taskExecuteType = "STREAM";
        // 实时集成任务不需要调度周期，设置默认值避免后端校验
        if (!form.value.crontab) {
          form.value.crontab = "0 * * * * ?";
        }
      }
      // 非 stream 模式：FLINK、DATAX 使用批处理 BATCH；SPARK 不需要执行类型
      if (props.mode !== "stream") {
        if (["FLINK", "DATAX"].includes(form.value.taskType)) {
          form.value.taskExecuteType = "BATCH";
        } else if (form.value.taskType === "SPARK") {
          form.value.taskExecuteType = "";
        }
      }
    } else {
      reset();
    }
  }
);

// 非 stream 模式下监听 taskType 变化：FLINK、DATAX 设为 BATCH，SPARK 清空
watch(
  () => [form.value.taskType, props.mode],
  ([taskType, mode]) => {
    if (mode !== "stream") {
      if (["FLINK", "DATAX"].includes(taskType)) {
        form.value.taskExecuteType = "BATCH";
      } else if (taskType === "SPARK") {
        form.value.taskExecuteType = "";
      }
    }
  }
);
const handleNodeClick = (val) => {
  console.log("任务类目改变了，当前值：", val);
  form.value.catId = val.id;
};
// Computed property handling v-model
const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});
let daDiscoveryTaskRef = ref();
const saveLoading = ref(false);
const closeDialog = () => {
  emit("update:visible", false);
};
const saveClose = () => {
  daDiscoveryTaskRef.value.validate((valid) => {
    if (valid) {
      saveLoading.value = true;
      setRefreshNeeded();
      emit("save", form.value);
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  });
};
// How to save data
const saveData = () => {
  daDiscoveryTaskRef.value.validate((valid) => {
    if (valid) {
      saveLoading.value = true;
      setRefreshNeeded();
      emit("confirm", form.value);
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  });
};

let openCron = ref(false);
const expression = ref("");
/** Scheduling cycle button operation */
function handleShowCron() {
  expression.value = form.value.crontab;
  openCron.value = true;
}
/** Return value after confirmation */
function crontabFill(value) {
  form.value.crontab = value;
}
const handleContactChange = (selectedValue) => {
  const selectedUser = props.userList.find(
    (user) => user.userId == selectedValue
  );
  console.log("🚀 ~ handleContactChange ~ selectedUser:", selectedUser);
  form.value.contactNumber = selectedUser?.phonenumber || "";
};
const defaultExpandedCats = computed(() => {
  return props.deptOptions.map((item) => item.id);
});
</script>
<style lang="scss" scoped>
:deep(.el-divider--horizontal) {
  margin: var(--qt-space-2) 0 var(--qt-space-3);
}

.engine-config-grid {
  margin-top: 2px;

  :deep(.el-form-item) {
    margin-bottom: var(--qt-space-3);
  }
}
</style>
