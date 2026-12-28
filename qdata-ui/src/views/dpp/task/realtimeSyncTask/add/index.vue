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
    title="新增整库实时同步任务"
    width="1100px"
    destroy-on-close
    :show-close="!submitting"
    :close-on-click-modal="!submitting"
    :close-on-press-escape="!submitting"
    @open="handleOpen"
  >
    <QtGuideTipPanel type="primary" allow-wrap class="mb15">
      <template #title-append>
        <strong>操作提示</strong>
      </template>
      <div>
        整库实时任务按批次同步全部表或指定表，创建后锁定两端类型。<strong>仅保存</strong>先存草稿，<strong>保存并配置流程</strong>继续选连接和同步范围。
      </div>
    </QtGuideTipPanel>
    <el-form ref="formRef" :model="form" label-width="130px" @submit.prevent>
      <el-form-item label="任务类型">
        <el-input :model-value="TASK_TYPE_LABEL" disabled />
      </el-form-item>
      <el-form-item label="任务类目" prop="catCode" :rules="rules.catCode">
        <el-tree-select
          v-model="form.catCode"
          :data="catOptions"
          :props="{ value: 'code', label: 'name', children: 'children' }"
          value-key="id"
          check-strictly
          filterable
          placeholder="请选择任务类目"
          class="w-full"
        />
      </el-form-item>
      <el-form-item label="任务名称" prop="name" :rules="rules.name">
        <el-input
          v-model="form.name"
          placeholder="请输入任务名称"
          maxlength="50"
        />
      </el-form-item>
      <el-form-item
        label="数据来源类型"
        prop="sourceType"
        :rules="rules.sourceType"
      >
        <DatasourceList
          v-model="form.sourceType"
          placeholder="请选择数据来源类型"
          selection-mode="type"
          hide-type-count
          :flag="DATASOURCE_FLAG"
          :datasource-type="sourceTypes"
          :data="EMPTY_DATASOURCE_DATA"
          :category-label-overrides="CDC_CATEGORY_LABEL_OVERRIDES"
          clearable
          class="w-full"
        />
      </el-form-item>
      <el-form-item
        label="数据目标类型"
        prop="sinkType"
        :rules="rules.sinkType"
      >
        <DatasourceList
          v-model="form.sinkType"
          placeholder="请选择数据目标类型"
          selection-mode="type"
          hide-type-count
          :flag="DATASOURCE_FLAG"
          :datasource-type="sinkTypes"
          :data="EMPTY_DATASOURCE_DATA"
          :category-label-overrides="SINK_CATEGORY_LABEL_OVERRIDES"
          clearable
          class="w-full"
        />
      </el-form-item>
      <el-form-item
        label="负责人"
        prop="personCharge"
        :rules="rules.personCharge"
      >
        <el-tree-select
          v-model="form.personCharge"
          :data="userList"
          :props="{ value: 'userId', label: 'nickName', children: 'children' }"
          check-strictly
          filterable
          placeholder="请选择负责人"
          class="w-full"
          @change="handleOwnerChange"
        />
      </el-form-item>
      <el-form-item label="联系方式" prop="contactNumber">
        <el-input
          v-model="form.contactNumber"
          placeholder="请输入联系方式"
          disabled
        />
      </el-form-item>
      <el-form-item label="描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="3"
          maxlength="256个字符"
          show-word-limit
          placeholder="请输入描述"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="submitting" @click="visibleDialog = false"
        >取消</el-button
      >
      <el-button :loading="submitting" @click="handleSubmit(false)"
        >仅保存</el-button
      >
      <el-button
        type="primary"
        :loading="submitting"
        @click="handleSubmit(true)"
        >保存并配置流程</el-button
      >
    </template>
  </el-dialog>
</template>

<script setup name="SynchronizeTaskAddDialog">
/**
 * 整库同步新增弹窗: 只落任务基本信息与两端数据库类型,
 * 具体数据源连接与表配置留给后面的配置向导。
 */
import { computed, getCurrentInstance, reactive, ref } from "vue";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat.js";
import { deptUserTree } from "@/api/system/system/user.js";
import useUserStore from "@/store/system/user";
import DatasourceList from "@/components/QtDatasource/List.vue";
import { DatasourceConfig } from "@/components/QtDatasource/config";
import { matchConnectorId } from "../connectors/index.js";
import { createRealtimeDraft } from "../api/index.js";
import { MOCK_TASK_ID, MOCK_PG_TASK_ID } from "../mockTask.js";

const TASK_TYPE_LABEL = "数据集成 - 整库实时同步";
// 后端处理类型口径: 1 流处理(实时)
const PROCESS_TYPE_REALTIME = "1";

// 集成任务新增的类型口径, OceanBase（Oracle模式）只在这里默认不展示
const DATASOURCE_FLAG = "dppIntegrationTask";

// 整库实时同步: 来源只开放数据库 CDC 类型, 目标开放全部关系型数据库
const REALTIME_CDC_SOURCE_TYPES = [
  "MySql",
  "PostgreSQL",
  "Oracle",
  "SQL_Server",
  "openGauss",
  "TiDB",
  "DB2",
];
const REALTIME_SINK_TYPES = [
  "MySql",
  "PostgreSQL",
  "Oracle",
  "SQL_Server",
  "DM8",
  "Kingbase8",
  "HighGo",
  "openGauss",
  "OCEANBASE",
  "TIDB",
  "DB2",
  "GBase8a",
];
// 两端分别归到各自分类名, 让下拉里只出现对应的一个分类
const CDC_CATEGORY_LABEL_OVERRIDES = { relational: "数据库CDC" };
const SINK_CATEGORY_LABEL_OVERRIDES = { relational: "关系型数据库" };

// 类型 key -> 传给后端的类型标识, 下拉回传 key, 草稿里仍写 value
const datasourceTypeValues = DatasourceConfig.reduce((acc, { types }) => {
  Object.values(types).forEach((type) => {
    acc[type.key] = type.value || type.key;
  });
  return acc;
}, {});

// 类型下拉只按配置渲染, 不需要拉取数据连接列表
const EMPTY_DATASOURCE_DATA = [];

const rules = {
  catCode: [{ required: true, message: "请选择任务类目", trigger: "change" }],
  name: [{ required: true, message: "请输入任务名称", trigger: "blur" }],
  sourceType: [
    { required: true, message: "请选择数据来源类型", trigger: "change" },
  ],
  sinkType: [
    { required: true, message: "请选择数据目标类型", trigger: "change" },
  ],
  personCharge: [
    { required: true, message: "请选择负责人", trigger: "change" },
  ],
};

const props = defineProps({ modelValue: { type: Boolean, default: false } });
const emit = defineEmits(["update:modelValue", "success"]);
const { proxy } = getCurrentInstance();
const userStore = useUserStore();

const visibleDialog = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value),
});

function createForm() {
  return {
    catCode: "",
    name: "",
    sourceType: null,
    sinkType: null,
    personCharge: "",
    contactNumber: "",
    description: "",
  };
}

const formRef = ref(null);
const form = reactive(createForm());
const submitting = ref(false);
const catOptions = ref([]);
const userList = ref([]);

/**
 * 解析整库实时连接器。
 * @param {string} datasourceType 平台数据源类型。
 * @param {string} role 端点方向。
 * @returns {string} 连接器 ID。
 */
function resolveConnectorId(datasourceType, role) {
  return matchConnectorId(datasourceType, role);
}

/**
 * 按端角色取可选的平台数据源类型: 来源限数据库 CDC, 目标限关系型数据库, 再按连接器可用性收敛
 * @param {String} role 端角色 source | sink
 * @returns {Array<String>} 平台数据源类型标识
 */
function getEndpointTypes(role) {
  if (!["source", "sink"].includes(role)) return [];
  const whitelist =
    role === "sink" ? REALTIME_SINK_TYPES : REALTIME_CDC_SOURCE_TYPES;
  return whitelist.filter((datasourceType) =>
    Boolean(resolveConnectorId(datasourceType, role))
  );
}

const sourceTypes = computed(() => getEndpointTypes("source"));
const sinkTypes = computed(() => getEndpointTypes("sink"));

// deptUserTree 是部门+人员的树, 联系方式要按人员 id 递归查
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

function handleOwnerChange(userId) {
  form.contactNumber = userMap.value[userId]?.phonenumber || "";
}

/**
 * 弹窗每次打开重置表单并补齐下拉数据
 */
async function handleOpen() {
  Object.assign(form, createForm());
  formRef.value?.clearValidate();
  await Promise.all([loadCatOptions(), loadUserList()]);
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

/**
 * 组装配置页初始模型，不落库；端点直接对齐编辑向导的业务结构
 * 数据库类型在这里定死, 编辑向导没有改类型的入口, 所以 connectorId 必须写全
 * @returns {Object} 新增任务入参
 */
function buildPayload() {
  // 下拉回传的是类型 key, 写草稿时按后端口径转成 value
  const endpoint = (role, typeKey) => {
    const datasourceType = datasourceTypeValues[typeKey] || typeKey;
    return {
      connectorId: resolveConnectorId(datasourceType, role),
      config: { datasourceType },
      fields: [],
    };
  };
  return {
    name: form.name,
    description: form.description,
    catCode: form.catCode,
    personCharge: form.personCharge,
    contactNumber: form.contactNumber,
    projectId: userStore.projectId,
    projectCode: userStore.projectCode,
    // 整库实时任务: 处理类型固定为流处理(1)
    processType: PROCESS_TYPE_REALTIME,
    executionMode: "MANUAL",
    source: endpoint("source", form.sourceType),
    sink: endpoint("sink", form.sinkType),
  };
}

async function handleSubmit(configure) {
  if (submitting.value) return;
  const formInstance = formRef.value;
  if (!formInstance) return;
  submitting.value = true;
  try {
    const passed = await formInstance.validate().catch(() => false);
    if (!passed) return;
    const initialTask = buildPayload();
    if (!sourceTypes.value.includes(initialTask.source.config.datasourceType)) {
      proxy.$modal.msgError("当前同步方式不支持所选数据来源类型，请重新选择");
      return;
    }
    if (!sinkTypes.value.includes(initialTask.sink.config.datasourceType)) {
      proxy.$modal.msgError("当前同步方式不支持所选数据目标类型，请重新选择");
      return;
    }
    const basic = Object.fromEntries(
      [
        "name",
        "description",
        "catCode",
        "personCharge",
        "contactNumber",
        "projectId",
        "projectCode",
      ].map((key) => [key, initialTask[key]])
    );
    // 预建草稿: draftJson.type=2 表示实时向导, formState 携带两端类型与处理类型
    const draftEndpoint = ({ connectorId, config }) => ({
      connectorId,
      config: { datasourceType: config.datasourceType },
    });
    const res = await createRealtimeDraft({
      ...basic,
      type: "5",
      draftJson: JSON.stringify({
        type: "2",
        formState: {
          processType: PROCESS_TYPE_REALTIME,
          source: draftEndpoint(initialTask.source),
          sink: draftEndpoint(initialTask.sink),
        },
      }),
    });
    if (Number(res?.code) !== 200 || !res.data?.id) {
      if (configure) return enterWithMockDraft(initialTask);
      proxy.$modal.msgError(res?.msg || "创建任务失败");
      return;
    }
    visibleDialog.value = false;
    emit("success", { ...initialTask, id: res.data.id }, configure);
  } catch {
    // 请求失败由全局拦截器提示；配置流程场景下用本地假数据兜底进入编辑页。
    if (configure) enterWithMockDraft(initialTask);
  } finally {
    submitting.value = false;
  }
}

/**
 * 联调临时兜底: 后端新增失败时, 按所选来源类型用本地假数据进入配置向导
 * @param {Object} initialTask 弹窗组装的草稿
 */
function enterWithMockDraft(initialTask) {
  const isPg =
    initialTask.source?.connectorId === "postgresql" ||
    initialTask.source?.config?.datasourceType === "PostgreSQL";
  const label = isPg ? "PostgreSQL → PostgreSQL" : "MySQL → MySQL";
  const mockId = isPg ? MOCK_PG_TASK_ID : MOCK_TASK_ID;
  proxy.$modal.msgWarning(
    `后端新增失败，已使用本地假数据进入配置页（${label}）`
  );
  visibleDialog.value = false;
  emit("success", { ...initialTask, id: mockId }, true);
}
</script>

