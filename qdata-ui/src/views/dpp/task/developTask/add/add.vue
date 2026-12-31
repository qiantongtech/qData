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
    :title="isShellScript && !info && !taskDetails ? t('dpp.shell.createTitle') : title"
    width="60%"
    :append-to="$refs['app-container']"
  >
    <el-form
      ref="daDiscoveryTaskRef"
      :model="form"
      label-width="146px"
      class="column-form"
      @submit.prevent
      :disabled="taskDetails"
    >
      <div class="h2-title row-full">{{ isShellScript ? t('dpp.shell.basicInfo') : '基本信息' }}</div>
      <el-form-item
        :label="isShellScript ? t('dpp.shell.category') : '任务类目'"
        prop="catCode"
        :rules="[
          {
            required: !taskDetails,
            message: '请选择任务类目',
            trigger: 'change',
          },
        ]"
      >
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
      <el-form-item
        :label="isShellScript ? t('dpp.shell.name') : '任务名称'"
        prop="name"
        :rules="[
          {
            required: true,
            message: '请输入任务名称',
            trigger: 'blur',
          },
          {
            validator: (rule, value, callback) => {
              if (value && value.trim() === '') {
                callback(new Error('请输入任务名称'));
              } else {
                callback();
              }
            },
            trigger: 'blur',
          },
        ]"
      >
        <el-input
          v-if="!taskDetails"
          v-model="form.name"
          :placeholder="
            processType === 'STREAM'
              ? '建议格式：业务域_源到目标_指标名_实时或流式'
              : '建议格式：业务域_源到目标_指标名_全量或增量_周期'
          "
          maxlength="50个字符"
        />
        <div class="form-readonly" v-else>{{ form.name }}</div>
      </el-form-item>

      <el-form-item
        :label="isShellScript ? t('dpp.shell.owner') : '负责人'"
        prop="personCharge"
        :rules="[
          {
            required: !taskDetails,
            message: '请选择负责人',
            trigger: 'change',
          },
        ]"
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
          placeholder="任务维护负责人，用于异常跟进和追溯"
          check-strictly
          @change="handleContactChange"
        />
      </el-form-item>
      <el-form-item
        :label="isShellScript ? t('dpp.shell.contactNumber') : '联系电话'"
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
          v-if="!taskDetails"
          v-model="form.contactNumber"
          placeholder="负责人联系电话，随负责人自动带出"
          disabled
        />
        <div class="form-readonly" v-else>{{ form.contactNumber }}</div>
      </el-form-item>
      <qt-form-item
        :label="isShellScript ? t('dpp.shell.scriptType') : '脚本类型'"
        prop="typaCode"
        :rules="[
          {
            required: !taskDetails,
            message: isShellScript ? t('dpp.shell.chooseTaskType') : '请选择脚本类型',
            trigger: 'change',
          },
        ]"
      >
        <el-select
          filterable
          :disabled="info"
          v-model="form.typaCode"
          :placeholder="taskDetails ? '-' : (isShellScript ? t('dpp.shell.chooseTaskType') : '请选择脚本类型')"
          style="width: 100%"
          @change="handleScriptTypeChange"
        >
          <template #prefix>
            <img
              v-if="form.typaCode"
              :src="getScriptTypeIcon(form.typaCode)"
              class="prefix-icon"
              alt=""
            />
          </template>
          <el-option
            v-for="item in scriptTypeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
            :disabled="item.disabled"
          >
            <div class="option-content">
              <img
                :src="getScriptTypeIcon(item.value)"
                class="option-icon"
                alt=""
              />
              <span class="option-text">{{ item.label }}</span>
            </div>
          </el-option>
        </el-select>
      </qt-form-item>
      <el-form-item v-if="!info && !isShellScript" label="脚本模板">
        <el-input class="form-item-fill" :model-value="templateAct.sqlData?.name" placeholder="未选择模板" disabled />
        <el-button type="primary" :disabled="!form.typaCode" @click="openPicker">选择模板</el-button>
      </el-form-item>
      <qt-form-item
        label="执行策略"
        prop="executionType"
        tip="定义任务节点的执行组织方式"
        :rules="[
          {
            required: !taskDetails,
            message: '请选择执行策略',
            trigger: 'change',
          },
        ]"
      >
        <el-select
          v-if="!taskDetails"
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
      <ScheduleConfig v-if="visibleDialog && showCrontab" v-model="form.crontab" prop="crontab" :readonly="taskDetails">
        <qt-form-item
          label="调度周期"
          prop="crontab"
          tip="定义任务自动触发的时间和频率"
          :rules="[
            {
              required: !taskDetails,
              message: '请配置调度周期',
              trigger: ['blur', 'change'],
            },
          ]"
        >
          <el-input
            v-if="!taskDetails"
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
                <i
                  class="el-icon-time el-icon--right"
                  style="color: inherit !important"
                ></i>
              </el-button>
            </template>
          </el-input>
          <div class="form-readonly" v-else>{{ form.crontab }}</div>
        </qt-form-item>
      </ScheduleConfig>

      <el-form-item label="任务状态" prop="releaseState">
        <el-radio-group
          style="width: 100%"
          v-model="form.releaseState"
          :disabled="!!saveConfig"
          class="el-form-input-width"
          v-if="!taskDetails"
        >
          <el-radio
            v-for="dict in statusOptions"
            :key="dict.value"
            :value="dict.value"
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
      <el-form-item :label="isShellScript ? t('dpp.shell.description') : '描述'" prop="description" class="row-full">
        <el-input
          v-if="!taskDetails"
          v-model="form.description"
          type="textarea"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
        <div class="form-readonly" v-else>
          {{ form.description || "-" }}
        </div>
      </el-form-item>

    </el-form>

    <template #footer>
      <div style="text-align: right">
        <template v-if="info">
          <el-button @click="closeDialog">关闭</el-button>
          <el-button type="primary" @click="saveClose" v-if="!taskDetails && !route.query.info" :loading="saveLoading"
            >保存</el-button
          >
        </template>
        <template v-else>
          <el-button @click="closeDialog">取消</el-button>
          <el-button :loading="saveLoading" @click="saveClose">
            {{ String(form.typaCode) === "6" ? t('dpp.shell.createOnly') : "仅保存" }}
          </el-button>
          <el-button type="primary" :loading="saveLoading" @click="saveData">
            {{ String(form.typaCode) === "6" ? t('dpp.shell.createAndEdit') : "保存并配置流程" }}
          </el-button>
        </template>
      </div>
    </template>
  </el-dialog>
  <el-dialog v-if="pickerVisible" v-model="pickerVisible" title="选择脚本模板"
    width="55%" draggable destroy-on-close class="dialog" :close-on-click-modal="false"
    :show-close="!selecting" :close-on-press-escape="!selecting">
    <qt-search-bar :items="searchItems" :params="filters"
      @query="pickerTable.resetQuery()" @reset="Object.assign(filters, { name: null, catCode: null }); pickerTable.resetQuery()" />
    <qt-table ref="pickerTable" :params="filters" :func="loadTemplates" :columns="columns"
      :config="{ table: { rowKey: 'id', stripe: true, maxHeight: 360, onRowClick: toggleTemplate } }">
      <template #name="{ row }">
        <span class="flex items-center">
          <img :src="getScriptTypeIcon(row.type)" width="16" class="mr5" alt="" />
          {{ row.name }}
        </span>
      </template>
      <template #category="{ row }">{{ categoryNames.get(String(row.catId)) || row.catCode }}</template>
      <template #choose="{ row }">
        <el-checkbox :model-value="selectedId === row.id" :aria-label="row.name" :disabled="selecting"
          @click.stop @change="toggleTemplate(row)" />
      </template>
    </qt-table>
    <template #footer>
      <div class="dialog-footer">
        <el-button :disabled="selecting" @click="pickerVisible = false">取消</el-button>
        <el-button type="primary" :loading="selecting" @click="chooseTemplate">确定</el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog
    title="调度周期"
    width="800px"
    v-model="openCron"
    class="dialog"
    :append-to="$refs['app-container']"
    destroy-on-close
  >
    <crontab
      ref="crontabRef"
      @hide="openCron = false"
      @fill="crontabFill"
      :expression="expression"
    >
    </crontab>
    <!--    <crontab-->
    <!--      ref="crontabRef"-->
    <!--      @hide="openCron = false"-->
    <!--      @fill="crontabFill"-->
    <!--      :expression="expression"-->
    <!--      :Crontab="false"-->
    <!--    >-->
    <!--    </crontab>-->
  </el-dialog>
</template>

<script setup>
import ScheduleConfig from "@/components/QtScheduleSelect/ScheduleConfig.vue";
import { useI18n } from "vue-i18n";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import { listTemplates, getTemplate } from "@/api/dpp/scriptTemplate";
import Crontab from "@/components/QtCrontab/index.vue";
import { usePageRefresh } from "@/composables/usePageRefresh";
import { useRoute, useRouter } from "vue-router";
const route = useRoute();
const { proxy } = getCurrentInstance();
const { setRefreshNeeded } = usePageRefresh("developTask");
import { getNodeUniqueKey } from "@/api/dpp/task/index.js";
const { dpp_etl_task_status, dpp_etl_task_execution_type, dpp_script_type } =
  proxy.useDict(
    "dpp_etl_task_status",
    "dpp_etl_task_execution_type",
    "dpp_script_type"
  );

// 任务状态选项：新增/修改表单不展示草稿(-1)
const statusOptions = computed(() =>
  (dpp_etl_task_status.value || []).filter(
    (item) => String(item.value) !== "-1"
  )
);
import useUserStore from "@/store/system/user";
const userStore = useUserStore();
import { getScriptTypeIcon } from "../taskIcon.js";

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  data: { type: Object, default: () => ({}) },
  deptOptions: { type: Object, default: () => ({}) },
  userList: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  // 允许的脚本类型范围，由父组件传入（按字典项的 value/label 模糊匹配）；为空表示不限制
  allowedScriptTypes: { type: Array, default: () => [] },
  // 处理类型：由父组件决定（离线批任务 BATCH / 实时流任务 STREAM）
  processType: { type: String, default: "BATCH" },
  saveConfig: Function,
  readOnly: { type: Boolean, default: undefined },
});

const { t } = useI18n();
const taskDetails = computed(() => props.readOnly ?? (props.title === "任务详情"));

const emit = defineEmits(["update:visible", "confirm", "save"]);

// 字典值大小写、空格、下划线等写法不统一，统一归一化后再匹配
const normalizeScriptType = (val) =>
  String(val || "")
    .toLowerCase()
    .replace(/[\s_\-./]/g, "");

// 离线任务不支持的脚本类型：按字典 dpp_script_type 的值精确匹配
// 7 为暂未开放的 Python 脚本
const OFFLINE_DISABLED_SCRIPT_VALUES = new Set(["7"]);

// 脚本类型下拉：选项完全来自字典 dpp_script_type
const scriptTypeOptions = computed(() => {
  const isOffline = (props.processType || "BATCH") !== "STREAM";
  const list = (dpp_script_type.value || []).map((item) => ({
    label: item.label,
    value: item.value,
    disabled:
      (isOffline && OFFLINE_DISABLED_SCRIPT_VALUES.has(String(item.value))) ||
      (!isOffline && String(item.value) === "6"),
  }));
  const allowed = (props.allowedScriptTypes || [])
    .map(normalizeScriptType)
    .filter(Boolean);
  if (!allowed.length) return list;
  // 只保留父组件允许的脚本类型（如实时任务只允许 Flink SQL），按标签匹配
  return list.filter((item) =>
    allowed.some((target) => normalizeScriptType(item.label).includes(target))
  );
});

// 处理类型：BATCH=离线，STREAM=实时
const processType = computed(() => props.processType || "BATCH");

// 取第一个可选项（跳过不可用的脚本类型）
const getFirstEnabledValue = (options) =>
  (options.find((item) => !item.disabled) || options[0] || {}).value || "";


// 实时任务不显示调度周期
const showCrontab = computed(() => processType.value !== "STREAM");

// 调度系统固定为 DolphinScheduler（不再提供选择）
const SCHEDULER_TYPE = "DOLPHINSCHEDULER";

const form = ref({
  // 表单数据
  name: "",
  catCode: "",
  catId: "",
  personCharge: "",
  contactNumber: "",
  scheduler: SCHEDULER_TYPE,
  crontab: "0 0 0 * * ?",
  releaseState: "0",
  description: "",
  // json值
  typaCode: "", // 脚本类型（字典 dpp_script_type），打开弹窗时回填
  // 固定值
  executionType: "SERIAL_DISCARD", // 初始化为空或默认值
  status: "0",
  datasources: { datasourceId: "" },
});
const isShellScript = computed(() => String(form.value.typaCode) === "6");

// 弹窗封装的草稿参数，序列化后作为 draftJson 提交：
// { datasourceType: 脚本类型, processType: 处理类型, sqlData: 模板/SQL 数据 }
const createEmptyDraftParams = () => ({
  datasourceType: "",
  processType: props.processType || "BATCH",
  sqlData: { content: "" },
});
const templateAct = ref(createEmptyDraftParams());
const selectedId = ref(null);
const pickerVisible = ref(false);
const pickerTable = ref();
const filters = ref({});
const selecting = ref(false);
const searchItems = computed(() => [
  { label: "任务类目", prop: "catCode", component: {
    is: "tree-select", data: props.deptOptions, checkStrictly: true, nodeKey: "code",
    props: { value: "code", label: "name", children: "children" },
  } },
  { label: "模板名称", prop: "name", component: { is: "input" } },
]);
const columns = [
  { label: "", slot: "choose", width: 48, minWidth: 48, align: "left" },
  { label: "编号", prop: "id", width: 80, minWidth: 80 },
  { label: "模板名称", prop: "name", slot: "name", minWidth: 150, align: "left" },
  { label: "任务类目", prop: "catId", slot: "category", minWidth: 140, align: "left" },
  { label: "模板描述", prop: "description", minWidth: 180, align: "left" },
];
const categoryNames = computed(() => {
  const names = new Map();
  function visit(nodes) {
    for (const node of nodes || []) {
      names.set(String(node.id), node.name);
      visit(node.children);
    }
  }
  visit(props.deptOptions);
  return names;
});
function toggleTemplate(row) {
  if (selecting.value) return;
  selectedId.value = selectedId.value === row.id ? null : row.id;
}
function openPicker() {
  selectedId.value = templateAct.value.sqlData?.id ?? null;
  filters.value = {};
  pickerVisible.value = true;
}
function clearTemplate() {
  templateAct.value.sqlData = { content: "" };
  delete templateAct.value.taskParams;
}
function loadTemplates(params) {
  return listTemplates({ ...params, type: form.value.typaCode, validFlag: true, projectCode: userStore.projectCode });
}
async function chooseTemplate() {
  if (selecting.value) return;
  if (selectedId.value == null) {
    clearTemplate();
    pickerVisible.value = false;
    return;
  }
  const project = userStore.projectCode;
  selecting.value = true;
  try {
    const { data } = await getTemplate(selectedId.value, project);
    if (!pickerVisible.value || project !== userStore.projectCode) return;
    if (data?.validFlag !== true || String(data.type) !== String(form.value.typaCode)) {
      proxy.$modal.msgWarning("模板状态或类型已变更，请重新选择");
      selectedId.value = null;
      pickerTable.value.resetQuery();
      return;
    }
    const localParams = JSON.parse(data.parameters || "[]").map(({ name, type, value }) => ({
      prop: name, type: !type || type === "自定义参数" ? "VARCHAR" : type, value, direct: "IN",
    }));
    templateAct.value.sqlData = { id: data.id, name: data.name, content: data.content };
    templateAct.value.taskParams = { localParams };
    pickerVisible.value = false;
  } finally {
    selecting.value = false;
  }
}

function handleScriptTypeChange() {
  templateAct.value.datasourceType = form.value.typaCode;
  // 数据源连接不在弹窗内选择，切换脚本类型后清空已选值
  form.value.datasources.datasourceId = "";
  clearTemplate();
}
watch(
  () => props.visible,
  (newVal) => {
    pickerVisible.value = false;
    if (newVal) {
      form.value = { ...form.value, ...props.data };
      // 调度系统固定为 DolphinScheduler，忽略历史数据中的其他调度系统
      form.value.scheduler = SCHEDULER_TYPE;
      // 回填草稿参数 { datasourceType, processType, sqlData }
      let draft = {};
      if (props.info && form.value.draftJson) {
        try {
          draft = JSON.parse(form.value.draftJson) || {};
        } catch {
          draft = {};
        }
      }
      templateAct.value = {
        datasourceType: draft.datasourceType || "",
        processType: draft.processType || processType.value,
        sqlData: draft.sqlData || { content: "" },
        taskParams: draft.taskParams,
      };
      // 脚本类型：不做旧数据反解，取不到或不在字典中时回退到第一个可选项
      const options = scriptTypeOptions.value;
      const scriptType = templateAct.value.datasourceType;
      const matchingOption = options.find((item) => String(item.value) === String(scriptType));
      form.value.typaCode = matchingOption || (props.info && scriptType)
        ? matchingOption?.value ?? String(scriptType)
        : getFirstEnabledValue(options);
      templateAct.value.datasourceType = form.value.typaCode;

      form.value.personCharge = Number(form.value.personCharge) || "";
      // 任务状态
      if (form.value.status != null && form.value.status != undefined) {
        form.value.releaseState =
          form.value.status == "-1" ? "0" : form.value.status;
      }
    } else {
      proxy.resetForm("daDiscoveryTaskRef");
    }
  }
);

// 字典是异步加载的：选项就绪后如果当前脚本类型不在范围内，自动选中第一个可选项
watch(scriptTypeOptions, (options) => {
  if (!options.length || !props.visible || props.info) return;
  const values = options.map((item) => item.value);
  if (values.includes(form.value.typaCode)) return;
  const firstEnabled = getFirstEnabledValue(options);
  form.value.typaCode = firstEnabled;
  templateAct.value.datasourceType = firstEnabled;
  if (!props.info) clearTemplate();
});

// 计算属性处理 v-model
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
// 提交前统一封装草稿参数：{ datasourceType, processType, sqlData }
const buildDraftJson = () => {
  const draft = templateAct.value || {};
  return JSON.stringify({
    datasourceType: form.value.typaCode || draft.datasourceType || "",
    processType: draft.processType || processType.value,
    sqlData: draft.sqlData || { content: "" },
    taskParams: draft.taskParams,
  });
};
// 关闭对话框的方法
const closeDialog = () => {
  emit("update:visible", false);
};
const saveClose = async () => {
  try {
    const valid = await daDiscoveryTaskRef.value.validate();
    if (valid) {
      saveLoading.value = true;
      if (!form.value.code) {
        const response = await getNodeUniqueKey({
          projectCode: userStore.projectCode,
          projectId: userStore.projectId,
        });
        if (response && response.data) {
          form.value.code = response.data; // Set unique code
        }
      }
      const formData = JSON.parse(JSON.stringify(form.value));
      formData.draftJson = buildDraftJson();
      console.log("🚀 ~ saveData ~ formData:", formData);
      if (!form.value.id) {
        setRefreshNeeded();
      }
      if (props.saveConfig) {
        await props.saveConfig(formData);
      } else {
        emit("save", formData);
      }
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  } catch (error) {
    saveLoading.value = false;
    console.error("保存数据时出错:", error);
  }
};
// 保存数据的方法
const saveData = async () => {
  try {
    const valid = await daDiscoveryTaskRef.value.validate();
    if (valid) {
      saveLoading.value = true;
      if (!form.value.code) {
        const response = await getNodeUniqueKey({
          projectCode: userStore.projectCode,
          projectId: userStore.projectId,
        });
        if (response && response.data) {
          form.value.code = response.data; // Set unique code
        }
      }
      const formData = JSON.parse(JSON.stringify(form.value));
      formData.draftJson = buildDraftJson();
      console.log("🚀 ~ saveData ~ formData:", formData);
      if (!form.value.id) {
        setRefreshNeeded();
      }
      emit("confirm", formData);
      emit("update:visible", false);
      saveLoading.value = false;
    } else {
      console.log("表单校验未通过");
    }
  } catch (error) {
    saveLoading.value = false;
    console.error("保存数据时出错:", error);
  }
};

let openCron = ref(false);
const expression = ref("");
/** 调度周期按钮操作 */
function handleShowCron() {
  expression.value = form.value.crontab;
  openCron.value = true;
}
/** 确定后回传值 */
function crontabFill(value) {
  form.value.crontab = value;
}

const handleNodeClick = (val) => {
  console.log("任务类目改变了，当前值：", val);
  form.value.catId = val.id;
};

const defaultExpandedCats = computed(() => {
  return props.deptOptions.map((item) => item.id);
});

const handleContactChange = (selectedValue) => {
  const selectedUser = props.userList.find(
    (user) => user.userId == selectedValue
  );
  console.log("🚀 ~ handleContactChange ~ selectedUser:", selectedUser);
  form.value.contactNumber = selectedUser?.phonenumber || "";
};
// 定义表单验证规则额
</script>
