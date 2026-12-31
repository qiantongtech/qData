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
  <div
    class="container configView"
    :class="{ 'is-embedded': !props.showHeader }"
    :style="{ width: props.fill ? '100%' : `${currWidth}px` }"
  >
    <div
      v-if="props.showResize"
      class="move"
      @mousedown="resizeCurrDialog"
    ></div>
    <div v-if="props.showHeader" class="container-header">
      <span class="title">{{ props.currValue.name }}</span>
      <!-- <div class="icon">
        <el-icon><Operation /></el-icon>
        <span>{{ props.currValue.name }}</span>
      </div> -->
      <span class="close" @click="closeCurrDialog">
        <el-icon>
          <Minus />
        </el-icon>
      </span>
    </div>
    <div class="container-content">
      <template v-if="props.currValue.type == 'attrConfig'">
        <el-form
          ref="configRef"
          :model="form"
          :rules="rules"
          label-width="118px"
          @submit.prevent
          :disabled="readOnly"
        >
          <template v-if="!temporaryRun">
          <div class="h2">
            <img
              class="icon"
              src="@/assets/modules/da/icons/asset/h2 (1).svg"
              alt=""
            />{{ isPythonScript ? t("dpp.python.runtime") : "基础配置" }}
          </div>
          <qt-form-item
            label="任务优先级:"
            prop="taskPriority"
            :tip="{
              content: `设置该任务在系统中的执行优先级，高优先级任务会优先调度<br/>HIGHEST：最高优先级，立即执行<br/>HIGH：高优先级<br/>MEDIUM：中等优先级<br/>LOW：低优先级<br/>LOWEST：最低优先级`,
              custom: true,
            }"
          >
            <el-select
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
          </qt-form-item>
          <template v-if="isPythonScript">
            <qt-form-item :label="t('dpp.python.version')">
              <el-select
                :model-value="pythonEnvironment?.version || 'default'"
                @change="changePythonVersion"
              >
                <el-option :label="t('dpp.python.platformVersion')" value="default" />
                <el-option
                  v-for="version in pythonVersions"
                  :key="version"
                  :label="'Python ' + version"
                  :value="version"
                />
              </el-select>
            </qt-form-item>
            <qt-form-item
              :label="t('dpp.python.environment')"
              :tip="{ content: t('dpp.python.environmentTip') }"
            >
              <el-select
                :model-value="environmentUnavailable ? 'invalid' : pythonEnvironment?.code || 'default'"
                @change="changePythonEnvironment"
              >
                <el-option :label="t('dpp.python.platformEnvironment')" value="default" />
                <el-option
                  v-if="environmentUnavailable"
                  :label="pythonEnvironment.name + ' (' + t('dpp.python.unavailable') + ')'"
                  value="invalid"
                  disabled
                />
                <el-option
                  v-for="item in matchingEnvironments"
                  :key="item.code"
                  :label="item.name"
                  :value="item.code"
                />
              </el-select>
            </qt-form-item>
            <qt-form-item
              :label="t('dpp.python.files')"
              :tip="{ content: t('dpp.python.filesTip') }"
            >
              <el-select
                :model-value="pythonFiles"
                multiple
                filterable
                :placeholder="t('dpp.python.selectFiles')"
                :no-data-text="t('dpp.python.noFiles')"
                @change="emits('filesChange', $event)"
              >
                <el-option v-for="path in pythonResources" :key="path" :value="path" :label="path" />
              </el-select>
              <el-text v-if="pythonFiles.some((path) => !pythonResources.includes(path))" type="warning">
                {{ t("dpp.python.filesUnavailable") }}
              </el-text>
            </qt-form-item>
            <qt-form-item
              :label="t('dpp.python.requirements')"
              :tip="{ content: t('dpp.python.packagesTip') }"
            >
              <el-select
                :model-value="requiredPackages"
                filterable
                multiple
                :placeholder="t('dpp.python.selectPackages')"
                :no-data-text="t('dpp.python.noPackages')"
                @change="changePackages"
              >
                <el-option v-for="item in installedPackages" :key="item" :label="item" :value="item" />
              </el-select>
              <el-text v-if="requiredPackages.some((item) => !installedPackages.includes(item))" type="warning">
                {{ t("dpp.python.packagesUnavailable") }}
              </el-text>
            </qt-form-item>
          </template>
          <qt-form-item
            label="Worker分组:"
            prop="workerGroup"
            :tip="{
              content: `指定该任务运行的 Worker 组，用于资源隔离和负载均衡。<br/>不同分组可分配不同资源池；<br/>支持多租户场景下的任务隔离。<br/>示例：default（默认分组）、data_quality_high（高性能分组）`,
              custom: true,
            }"
          >
            <el-input
              :model-value="isPythonScript ? pythonEnvironment?.workerGroup || 'default' : form.workerGroup"
              placeholder="请输入Worker分组"
              disabled
            />
          </qt-form-item>
          <qt-form-item
            label="失败重试次数:"
            prop="failRetryTimes"
            :tip="{
              content:
                '当任务执行失败时，系统将自动重试的次数。设置合理可避免临时故障导致任务中断。',
            }"
          >
            <el-input-number
              style="width: 85%; margin-right: 5px"
              controls-position="right"
              :min="0"
              :max="isPythonScript ? 2147483647 : undefined"
              :step-strictly="isPythonScript"
              v-model="form.failRetryTimes"
              placeholder="请输入失败重试次数"
            >
            </el-input-number>
            <span>次</span>
          </qt-form-item>
          <qt-form-item
            label="失败重试间隔:"
            prop="failRetryInterval"
            :tip="{ content: isPythonScript ? t('dpp.python.intervalTip') : '两次重试之间的等待时间（单位：秒）' }"
          >
            <el-input-number
              style="width: 85%; margin-right: 5px"
              controls-position="right"
              :min="0"
              :max="isPythonScript ? 2147483647 : undefined"
              :step-strictly="isPythonScript"
              v-model="form.failRetryInterval"
              placeholder="请输入失败重试间隔"
            >
            </el-input-number>
            <span>{{ isPythonScript ? t("dpp.python.minutes") : "秒" }}</span>
          </qt-form-item>
          <qt-form-item
            label="延迟执行时间:"
            prop="delayTime"
            :tip="{
              content:
                isPythonScript ? t('dpp.python.delayTip') : '若任务因资源不足等原因无法立即执行，系统将延迟多久后再次尝试',
            }"
          >
            <el-input-number
              style="width: 85%; margin-right: 5px"
              controls-position="right"
              :min="0"
              :max="isPythonScript ? 2147483647 : undefined"
              :step-strictly="isPythonScript"
              v-model="form.delayTime"
              placeholder="请输入延迟执行时间"
            >
            </el-input-number>
            <span>{{ isPythonScript ? t("dpp.python.minutes") : "分" }}</span>
          </qt-form-item>
          </template>
          <template v-if="isFlinkScript">
            <qt-form-item
              label="JobManager内存数:"
              prop="jobManagerMemory"
              :tip="{
                content: `JobManager 是 Flink 集群的主控节点，负责任务调度、容错管理等。`,
              }"
            >
              <el-input
                v-model="form.jobManagerMemory"
                placeholder="请输入JobManager内存数"
              >
              </el-input>
            </qt-form-item>
            <qt-form-item
              label="TaskManager内存数:"
              prop="taskManagerMemory"
              :tip="{ content: `实际执行计算任务的工作节点` }"
            >
              <el-input
                v-model="form.taskManagerMemory"
                placeholder="请输入TaskManager内存数"
              >
              </el-input>
            </qt-form-item>
            <qt-form-item
              label="Slot数量:"
              prop="slot"
              :tip="{ content: `TaskManager 可以同时运行的任务线程数` }"
            >
              <el-input-number
                placeholder="请输入Slot数量"
                v-model="form.slot"
                controls-position="right"
                :min="0"
              />
            </qt-form-item>
            <qt-form-item
              label="TaskManager数量:"
              prop="taskManager"
              :tip="{ content: `决定任务的最大并行能力` }"
            >
              <el-input
                v-model="form.taskManager"
                placeholder="请输入TaskManager数量"
              >
              </el-input>
            </qt-form-item>
            <qt-form-item
              label="并行度:"
              prop="parallelism"
              :tip="{
                content: `任务的并行执行程度，即有多少个子任务可以同时运行。`,
              }"
            >
              <el-input-number
                placeholder="请输入并行度"
                v-model="form.parallelism"
                controls-position="right"
                :min="0"
              />
            </qt-form-item>
            <qt-form-item
              label="Yarn队列:"
              prop="yarnQueue"
              :tip="{
                content: `指定该任务提交到 YARN 的哪个队列，用于资源隔离和权限控制。`,
              }"
            >
              <el-input
                v-model="form.yarnQueue"
                placeholder="请输入Yarn队列(选填)"
              >
              </el-input>
            </qt-form-item>
          </template>
          <template v-if="isSparkScript">
            <el-form-item label="Driver核心数:" prop="driverCores">
              <el-input-number
                placeholder="请输入Driver核心数"
                v-model="form.driverCores"
                controls-position="right"
                :min="0"
              />
            </el-form-item>
            <el-form-item label="Driver内存数:" prop="driverMemory">
              <el-input
                v-model="form.driverMemory"
                placeholder="请输入Driver内存数"
              >
              </el-input>
            </el-form-item>
            <el-form-item label="Executor数量:" prop="numExecutors">
              <el-input-number
                placeholder="请输入Executor数量"
                v-model="form.numExecutors"
                controls-position="right"
                :min="0"
              />
            </el-form-item>
            <el-form-item label="Executor内存数:" prop="executorMemory">
              <el-input
                v-model="form.executorMemory"
                placeholder="请输入Executor内存数"
              >
              </el-input>
            </el-form-item>
            <el-form-item label="Executor核心数:" prop="executorCores">
              <el-input-number
                placeholder="请输入Executor核心数"
                v-model="form.executorCores"
                controls-position="right"
                :min="0"
              />
            </el-form-item>
            <el-form-item label="Yarn队列:" prop="yarnQueue">
              <el-input
                v-model="form.yarnQueue"
                placeholder="请输入Yarn队列(选填)"
              >
              </el-input>
            </el-form-item>
          </template>
          <div v-if="!isPythonScript && (!temporaryRun || showDatasourcePicker)" class="h2">
            <img
              class="icon"
              src="@/assets/modules/da/icons/asset/h2 (1).svg"
              alt=""
            />其他配置
          </div>
          <el-form-item
            label="数据源连接:"
            prop="datasourceId"
            v-if="showDatasourcePicker"
          >
            <DatasourceList
              v-model="form.datasourceId"
              placeholder="请选择数据连接名称"
              :flag="DATASOURCE_FLAG"
              :datasource-type="datasourceTypeScope"
              :project="true"
              :disabled="readOnly"
              clearable
              class="w-full"
              @change="handleDatasourceChange"
            />
          </el-form-item>
          <qt-form-item
            v-if="!isPythonScript && !isOdpsType && !temporaryRun"
            label="分段执行符号:"
            prop="segm"
            :tip="{
              content:
                '若脚本包含多个独立SQL语句，可用此符号分隔。<br/>示例：;（分号）表示每条语句以分号结尾',
              custom: true,
            }"
          >
            <el-input
              v-model="form.segm"
              placeholder="请输入分段执行符号"
            ></el-input>
          </qt-form-item>
          <template v-if="isPythonScript">
            <div class="h2">
              <img class="icon" src="@/assets/modules/da/icons/asset/h2 (1).svg" alt="" />
              {{ t("dpp.python.schedule") }}
            </div>
            <PythonSchedule
              :rows="pythonSchedule"
              :read-only="readOnly"
              @change="emits('scheduleChange', $event)"
              @insert="emits('insertParam', $event)"
            />
          </template>
          <div v-if="parameterTitle" class="h2">{{ parameterTitle }}</div>
          <slot name="parameters" :types="columnType">
          <div class="h2">
            <img
              class="icon"
              src="@/assets/modules/da/icons/asset/h2 (1).svg"
              alt=""
            />{{ isPythonScript ? t("dpp.python.nodeParams") : "参数配置" }}
          </div>
          <PythonNodeParams
            v-if="isPythonScript"
            :rows="form.localParams"
            :schedule="pythonSchedule"
            :read-only="readOnly"
            @change="form.localParams = $event"
            @insert="emits('insertParam', $event.prop, $event.direct)"
          />
          <qt-form-item
            v-else
            label="自定义参数:"
            prop="localParams"
            :tip="{
              content: `可添加额外的参数，用于动态传参。<br/>示例：@p_username = 'admin'，可在脚本中引用`,
              custom: true,
            }"
          >
            <button class="add-btn" type="button" @click="handleAddDiy">
              <el-icon class="icon">
                <Plus />
              </el-icon>
              添加配置项
            </button>
          </qt-form-item>
          <div
            class="wrap"
            v-for="(item, index) in isPythonScript ? [] : form.localParams"
            :key="index"
          >
            <el-input
              style="width: 30%"
              v-model="item.prop"
              placeholder="参数名称"
            ></el-input>
            <el-select
              style="width: 40%; margin: 0 4px"
              v-model="item.type"
              placeholder="请选择参数类型"
            >
              <el-option
                v-for="dict in columnType"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              ></el-option>
            </el-select>
            <el-input
              style="width: 30%; margin-right: 4px"
              v-model="item.value"
              placeholder="值"
            ></el-input>
            <div v-if="!readOnly" class="del-btn" @click="handleDelDiy(index)">
              <el-icon class="icon">
                <Delete />
              </el-icon>
            </div>
          </div>
          </slot>
          <template v-if="isPythonScript">
            <div class="h2">
              <img class="icon" src="@/assets/modules/da/icons/asset/h2 (1).svg" alt="" />
              {{ t("dpp.python.scriptArgs") }}
            </div>
            <PythonScriptArgs
              :rows="form.scriptArgs"
              :schedule="pythonSchedule"
              :local-params="form.localParams"
              :read-only="readOnly"
              @change="form.scriptArgs = $event"
            />
          </template>
        </el-form>
      </template>
    </div>
  </div>
</template>
<script setup name="EditorConfigView">
//
import { cloneDeep, isEqual, pick } from "lodash-es";
import PythonScriptArgs from "./PythonScriptArgs.vue";
import PythonNodeParams from "./PythonNodeParams.vue";
import PythonSchedule from "./PythonSchedule.vue";
import { useI18n } from "vue-i18n";
import DatasourceList from "@/components/QtDatasource/List.vue";
const { t } = useI18n();
const { proxy } = getCurrentInstance();
const { dpp_etl_task_priority, dpp_script_type } = proxy.useDict(
  "dpp_etl_task_priority",
  "dpp_script_type"
);
// 数据源类型下拉的展示口径，与系统数据源管理保持一致
const DATASOURCE_FLAG = "datasource";
// RDS SQL 脚本：关系型数据库
const RELATIONAL_DATASOURCE_TYPES = [
  "MySql",
  "Oracle",
  "PostgreSQL",
  "SQL_Server",
  "DB2",
  "DM8",
  "Kingbase8",
  "OCEAN_BASE",
  "OCEAN_BASE_ORACLE",
];
// 分析型数据库和 SQL 引擎
const ANALYTICS_DATASOURCE_TYPES = [
  "SAP-HANA",
  "Doris",
  "ClickHouse",
  "Hive",
  "StarRocks",
];
const emits = defineEmits([
  "close", "environmentChange", "filesChange", "requirementsChange",
  "runtimeChange", "scheduleChange", "insertParam",
]);
const props = defineProps({
  pythonRuntime: { type: Object, default: null },
  pythonSchedule: { type: Array, default: () => [] },
  pythonFiles: { type: Array, default: () => [] },
  pythonResources: { type: Array, default: () => [] },
  pythonPackages: { type: Object, default: () => ({}) },
  pythonRequirements: { type: Object, default: () => ({}) },
  pythonEnvironment: { type: Object, default: null },
  pythonEnvironments: {
    type: Array,
    default: () => [],
  },
  temporaryRun: Boolean,
  parameterTitle: String,
  currValue: {
    type: Object,
    default: () => {
      return {
        name: "",
        taskDefinitionList: [],
      };
    },
  },
  readOnly: {
    type: Boolean,
    default: false,
  },
  showHeader: {
    type: Boolean,
    default: true,
  },
  showResize: {
    type: Boolean,
    default: true,
  },
  fill: {
    type: Boolean,
    default: false,
  },
});
// 脚本类型：取自任务草稿 draftJson 的 datasourceType（新增弹窗里选的脚本类型，即字典 dpp_script_type 的值）
const scriptTypeCode = ref("");
// 处理类型：draftJson.processType（BATCH 离线 / STREAM 实时）
const scriptProcessType = ref("");
// 字典 dpp_script_type 的值 → 属性配置：kind 决定显示哪块属性，scope 是可选的数据源类型（空数组 = 不需要选数据源连接）
const SCRIPT_TYPE_BY_VALUE = {
  1: { kind: "rds", scope: RELATIONAL_DATASOURCE_TYPES }, // RDS SQL脚本
  2: { kind: "doris", scope: ["Doris"] }, // Doris SQL脚本
  3: { kind: "hive", scope: ["Hive"] }, // Hive SQL脚本
  4: { kind: "spark", scope: [] }, // Spark SQL脚本
  5: { kind: "flink", scope: [] }, // Flink SQL脚本
  6: { kind: "shell", scope: [] }, // Shell脚本
  7: { kind: "python", scope: [] }, // Python脚本
};
const scriptTypeRule = computed(() => {
  const code = String(scriptTypeCode.value || "");
  if (!code) return null;
  // 兼容个别草稿存的是标签（如 "RDS SQL脚本"），先按字典换成值再查表
  const dictItem = (dpp_script_type.value || []).find(
    (item) => String(item.value) === code || String(item.label) === code
  );
  const rule = SCRIPT_TYPE_BY_VALUE[dictItem ? String(dictItem.value) : code];
  if (rule) return rule;
  // 历史任务：草稿里存的是数据连接类型（MySql、Hive）或历史名称（FlinkStream）
  const lower = code.toLowerCase();
  if (lower.includes("flink")) return { kind: "flink", scope: [] };
  if (lower.includes("spark")) return { kind: "spark", scope: [] };
  const legacyType = [
    ...RELATIONAL_DATASOURCE_TYPES,
    ...ANALYTICS_DATASOURCE_TYPES,
  ].find((type) => type.toLowerCase() === lower);
  if (legacyType) {
    return {
      kind: RELATIONAL_DATASOURCE_TYPES.includes(legacyType) ? "rds" : "legacy",
      scope: [legacyType],
    };
  }
  return null;
});
const scriptKind = computed(() => scriptTypeRule.value?.kind || "");
const isRelationalScript = computed(() => scriptKind.value === "rds");
const isPythonScript = computed(() => scriptKind.value === "python");
const pythonVersions = computed(() => [
  ...new Set(props.pythonEnvironments.map((item) => item.version)),
]);
const matchingEnvironments = computed(() =>
  props.pythonEnvironments.filter((item) => item.version === props.pythonEnvironment?.version)
);
const environmentUnavailable = computed(() =>
  !!props.pythonEnvironment &&
  !matchingEnvironments.value.some((item) => isEqual(item, props.pythonEnvironment))
);

function packageLabels(packages) {
  return Object.entries(packages).map(([name, version]) => name + "==" + version);
}

const installedPackages = computed(() =>
  packageLabels(props.pythonPackages[props.pythonEnvironment?.code] || {})
);
const requiredPackages = computed(() => packageLabels(props.pythonRequirements));

function changePackages(labels) {
  const requirements = Object.fromEntries(labels.map((item) => item.split("==")));
  emits("requirementsChange", requirements);
}

function changePythonVersion(version) {
  const selected = props.pythonEnvironments.find((item) => item.version === version);
  emits("environmentChange", selected || null);
}

function changePythonEnvironment(code) {
  const selected = matchingEnvironments.value.find((item) => item.code === code);
  emits("environmentChange", selected || null);
}

const isSparkScript = computed(() => scriptKind.value === "spark");
const isFlinkScript = computed(() => scriptKind.value === "flink");
// 按脚本类型收敛可选的数据源类型；识别不出（历史任务）时放开关系型 + 分析型
const datasourceTypeScope = computed(() => {
  const scope = scriptTypeRule.value?.scope;
  if (scope) return scope;
  return [...RELATIONAL_DATASOURCE_TYPES, ...ANALYTICS_DATASOURCE_TYPES];
});
// Spark / Flink / Shell / Python 脚本不需要选数据源连接
const showDatasourcePicker = computed(
  () => datasourceTypeScope.value.length > 0
);
const configRef = ref();
// 选中一条数据连接：存法与改造前保持一致
// taskParams.typaCode = 数据连接类型（后端执行/血缘读 parameters.typaCode）
// taskParams.datasources = { datasourceType, datasourceConfig, ip, port, dbname, datasource_id, datasourceId }
const handleDatasourceChange = (value, source) => {
  if (!value || !source) {
    form.value.typaCode = "";
    form.value.datasourceId = "";
    form.value.datasources = {};
    return;
  }
  // datasourceConfig 历史上存的是原始 JSON 字符串，dbname 从里面解出来
  let datasourceConfig = source.datasourceConfig ?? source.datasourceConfigs;
  if (datasourceConfig && typeof datasourceConfig !== "string") {
    datasourceConfig = JSON.stringify(datasourceConfig);
  }
  let configValue = {};
  try {
    configValue = datasourceConfig ? JSON.parse(datasourceConfig) : {};
  } catch {
    configValue = {};
  }
  form.value.typaCode = source.datasourceType || "";
  form.value.datasources = {
    datasourceType: source.datasourceType,
    datasourceConfig,
    ip: source.ip,
    port: source.port,
    dbname: configValue.dbname,
    datasource_id: source.id,
    datasourceId: source.id,
  };
};
// ODPS 不支持分段执行符号
const isOdpsType = computed(
  () => String(form.value.typaCode || "").toUpperCase() === "ODPS"
);
const normalizeOdpsSqlType = () => {
  if (isOdpsType.value) {
    form.value.segm = "";
  }
};
const columnType = ref([
  {
    value: "VARCHAR",
    label: "VARCHAR",
  },
  {
    value: "INTEGER",
    label: "INTEGER",
  },
  {
    value: "LONG",
    label: "LONG",
  },
  {
    value: "FLOAT",
    label: "FLOAT",
  },
  {
    value: "DOUBLE",
    label: "DOUBLE",
  },
  {
    value: "DATE",
    label: "DATE",
  },
  {
    value: "TIME",
    label: "TIME",
  },
  {
    value: "TIMESTAMP",
    label: "TIMESTAMP",
  },
  {
    value: "BOOLEAN",
    label: "BOOLEAN",
  },
]);

const radioOptions = ref([
  { componentType: "51", label: "查询", taskType: "SQL", id: "0", show: true },
  {
    componentType: "51",
    label: "非查询",
    taskType: "SQL",
    id: "1",
    show: true,
  },
  {
    componentType: "52",
    label: "储存过程",
    taskType: "PROCEDURE",
    id: "2",
    show: true,
  },
  {
    componentType: "53",
    label: "SparkSql开发",
    taskType: "SPARK",
    id: "4",
    show: false,
  },
  {
    componentType: "55",
    label: "FlinkSql开发",
    taskType: "FLINK",
    id: "5",
    show: false,
  },
]);

const visibleRadioOptions = computed(() =>
  radioOptions.value.filter((option) => option.show)
);
const closeCurrDialog = () => {
  emits("close");
};

// #region curr弹框拖拽
const currWidth = ref(340); // 初始左侧宽度
const isCurrResizing = ref(false); // 判断是否正在拖拽
let startX = 0; // 鼠标按下时的初始位置
const resizeCurrDialog = (event) => {
  isCurrResizing.value = true;
  startX = event.clientX;
  // 使用 requestAnimationFrame 减少重绘频率
  document.addEventListener("mousemove", updateCurrResize);
  document.addEventListener("mouseup", stopCurrResize);
};
const updateCurrResize = (event) => {
  if (isCurrResizing.value) {
    const delta = startX - event.clientX; // 计算鼠标移动距离
    currWidth.value += delta; // 修改左侧宽度
    startX = event.clientX; // 更新起始位置
    if (currWidth.value > 650) {
      currWidth.value = 650;
      return;
    } else if (currWidth.value < 300) {
      currWidth.value = 300;
      return;
    }
    // 使用 requestAnimationFrame 来减少页面重绘频率
    requestAnimationFrame(() => {});
  }
};
const stopCurrResize = () => {
  isCurrResizing.value = false;
  document.removeEventListener("mousemove", resizeCurrDialog);
  document.removeEventListener("mouseup", stopCurrResize);
};
// #endregion

const data = reactive({
  form: {
    // 基础配置
    taskPriority: "MEDIUM",
    workerGroup: "default",
    failRetryTimes: "0",
    failRetryInterval: "1",
    delayTime: "0",
    // Fink配置
    jobManagerMemory: "1G",
    taskManagerMemory: "2G",
    slot: 1,
    taskManager: 2,
    parallelism: 1,
    yarnQueue: "",
    // Spark配置
    driverCores: 1,
    driverMemory: "512M",
    numExecutors: 1,
    executorMemory: "1G",
    executorCores: 1,
    // 其他配置
    typaCode: "",
    datasourceId: "",
    sqlType: "0",
    taskType: "",
    segm: "",
    componentType: "",
    // 参数配置
    localParams: [],
    scriptArgs: [],
  },
  rules: {
    taskPriority: [
      { required: true, message: "请选择任务优先级", trigger: "change" },
    ],
    workerGroup: [
      { required: true, message: "请输入Worker分组", trigger: "change" },
      {
        validator: (rule, value, callback) => {
          if (value && value.trim() === "") {
            callback(new Error("请输入Worker分组"));
          } else {
            callback();
          }
        },
        trigger: "blur",
      },
    ],
    // 只有需要选数据源的脚本类型才校验数据源连接
    datasourceId: [
      {
        validator: (rule, value, callback) => {
          if (showDatasourcePicker.value && !value) {
            callback(new Error("请选择数据连接名称"));
            return;
          }
          callback();
        },
        trigger: "change",
      },
    ],
  },
});
const { form, rules } = toRefs(data);
const lastConfigTaskKey = ref("");

function getConfigTaskKey(value = {}) {
  const taskData = value.data || {};
  return String(
    taskData.taskConfig?.id ||
      taskData.id ||
      taskData.taskConfig?.code ||
      taskData.code ||
      ""
  );
}

watch(
  () => props.currValue,
  (val) => {
    if (val.type == "attrConfig") {
      const taskKey = getConfigTaskKey(val);
      // Preserve unsaved values when the same task's panel is minimized and reopened.
      if (taskKey && taskKey === lastConfigTaskKey.value) {
        return;
      }
      let taskParams =
        val.data.taskDefinitionList.length > 0 &&
        val.data.taskDefinitionList[0].taskParams;
      // 脚本类型：草稿里存的是 datasourceType，历史数据兼容 typaCode
      let draft = {};
      try {
        draft = val.data.draftJson ? JSON.parse(val.data.draftJson) || {} : {};
      } catch {
        draft = {};
      }
      scriptTypeCode.value = draft.datasourceType || draft.typaCode || "";
      scriptProcessType.value = String(draft.processType || "").toUpperCase();
      form.value = {
        ...form.value,
        ...taskParams,
      };
      // Flink 脚本的执行模式：优先取草稿里的处理类型，历史数据按脚本名兜底
      form.value.executeMode = isFlinkScript.value
        ? scriptProcessType.value === "STREAM" ||
          (!scriptProcessType.value &&
            String(scriptTypeCode.value || "")
              .toLowerCase()
              .includes("stream"))
          ? "STREAM"
          : "BATCH"
        : "";
      let obj;
      if (isPythonScript.value) {
        Object.assign(form.value, cloneDeep(props.pythonRuntime));
        obj = { taskType: "PYTHON", componentType: "54" };
      } else if (isSparkScript.value) {
        obj = radioOptions.value?.find((option) => option.id == 4);
      } else if (isFlinkScript.value) {
        obj = radioOptions.value?.find((option) => option.id == 5);
      } else {
        obj = radioOptions.value?.find(
          (option) => option.id == form.value.sqlType
        );
      }
      form.value.taskType = obj?.taskType;
      form.value.componentType = obj?.componentType;
      lastConfigTaskKey.value = taskKey;
      normalizeOdpsSqlType();
    }
  },
  {
    immediate: true,
  }
);

// 运行参数的草稿由父页面持有，切换标签重建面板时从对应任务恢复。
watch(
  () => {
    if (!isPythonScript.value || !props.pythonRuntime) return null;
    return pick(form.value, Object.keys(props.pythonRuntime));
  },
  (runtime) => {
    if (runtime && !props.readOnly && !isEqual(runtime, props.pythonRuntime)) {
      emits("runtimeChange", runtime);
    }
  },
  { deep: true }
);

const handleSqlTypeChange = () => {
  normalizeOdpsSqlType();
  let obj = radioOptions.value?.find(
    (option) => option.id == form.value.sqlType
  );
  form.value.taskType = obj?.taskType;
  form.value.componentType = obj?.componentType;
};
watch(
  () => form.value.typaCode,
  () => {
    normalizeOdpsSqlType();
  }
);
const handleAddDiy = () => {
  form.value.localParams.push({
    prop: "",
    type: "",
    value: "",
    direct: "IN",
  });
};
const handleDelDiy = (index) => {
  form.value.localParams.splice(index, 1);
};
defineExpose({ currWidth, form, configRef, datasourceTypeScope, handleDatasourceChange });
</script>
<style lang="scss" scoped>
.configView {
  //   position: absolute;
  //   bottom: 15px;
  position: relative;
  user-select: auto;
  height: 100%;
  margin-top: 0px;
  border-radius: 5px;
  background-color: #fbfbfb;
  // max-width: 650px;
  // min-width: 200px;
  box-sizing: border-box;
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-left: none;
  border-top: none;

  .move {
    position: absolute;
    user-select: none;
    width: 10px;
    height: 100%;
    top: 0px;
    left: -5px;
    cursor: col-resize;
  }

  .container-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 40px;
    padding: 0 15px;
    border-bottom: 1px solid rgb(147 147 147 / 6%);
    background-color: #f9f9f9;
    box-sizing: border-box;

    .title {
      overflow: visible;
      font-weight: var(--qt-font-weight-medium);
      font-size: 16px;
      font-family: xPingFang SC;
      white-space: nowrap;
      text-overflow: ellipsis;
      color: var(--qt-text-primary);
      display: flex;
      align-items: center;

      &::before {
        display: inline-block;
        content: "";
        width: var(--qt-title-marker-width);
        height: var(--qt-title-marker-height);
        border-radius: var(--qt-title-marker-radius);
        background: var(--qt-title-marker-color);
        margin-right: var(--qt-title-marker-gap);
      }
    }

    .close {
      cursor: pointer;
      display: inline-flex;
      justify-content: center;
      align-items: center;
      width: var(--qt-control-height);
      height: var(--qt-control-height);
      border-radius: 50%;
      font-size: 16px;
      color: var(--el-color-primary);

      &:hover {
        background-color: rgb(0, 0, 0, 0.06);
      }
    }

    .icon {
      width: 110px;
      height: 32px;
      display: flex;
      justify-content: center;
      align-items: center;
      background: #eaf0ff;
      border-radius: var(--qt-radius-small);
      border: 1px solid var(--el-color-primary);
      color: var(--el-color-primary);
      font-size: var(--qt-font-size-base);
    }
  }

  .container-content {
    height: calc(100% - 40px);
    overflow: hidden auto;
    padding: 14px 10px 10px;
    background-color: var(--qt-surface-background);

    &::-webkit-scrollbar {
      width: 4px;
    }

    .h2 {
      min-height: 30px;
      padding: 0;
      background: transparent;
      border-radius: 0;
      display: flex;
      align-items: center;
      font-weight: 600;
      font-size: var(--qt-font-size-base);
      font-family: PingFang SC;
      margin: 0 0 var(--qt-space-2);
      color: var(--el-color-primary);
      line-height: 20px;
      white-space: nowrap;

      // span {
      //   display: inline-block;
      //   width: 20px;
      //   height: 20px;
      //   line-height: 18px;
      //   border-radius: 50%;
      //   background-color: var(--el-color-primary);
      //   text-align: center;
      //   font-size: 14px;
      //   margin-right: 5px;
      //   color: #fff;
      // }
      .icon {
        display: none;
        // height: 20px;
        // background: url("@/assets/modules/da/icons/asset/h2 (1).svg") no-repeat;
      }
    }

    :deep(.el-form-item) {
      margin-bottom: 10px;

      .el-form-item__label {
        height: 30px;
        padding-right: var(--qt-space-2);
        color: var(--qt-text-regular);
        font-size: 13px;
        line-height: 30px;
        text-align: right;
        white-space: nowrap;
        word-break: keep-all;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }

    .add-btn {
      cursor: pointer;
      width: 100%;
      height: 30px;
      padding: 0 10px;
      border-radius: var(--qt-radius-small);
      display: flex;
      justify-content: center;
      align-items: center;
      border: 1px solid var(--el-color-primary);
      background: var(--qt-surface-background);
      font-size: 13px;
      line-height: 28px;
      color: var(--el-color-primary);
      box-sizing: border-box;

      .icon {
        margin-right: 5px;
        color: var(--el-color-primary);
      }

      &:hover,
      &:focus,
      &:active {
        color: var(--el-color-primary);
        border-color: var(--el-color-primary);
        background: var(--qt-surface-background);
        outline: none;
      }
    }

    .del-btn {
      cursor: pointer;

      .icon {
        color: #f00;
      }
    }

    .wrap {
      width: 100%;
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 10px;
    }
  }

  &.is-embedded {
    border: 0;
    border-radius: 0;

    .container-content {
      height: 100%;
    }
  }
}
</style>
