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
    title="新增离线同步任务"
    width="1100px"
    destroy-on-close
    @open="handleOpen"
  >
    <QtGuideTipPanel type="primary" allow-wrap class="mb15">
      <template #title-append>
        <strong>操作提示</strong>
      </template>
      <div>
        先确认来源和目标类型（如 MySQL 到
        Doris），创建后锁定。<strong>仅保存</strong>先存草稿，<strong>保存并配置流程</strong>继续选连接和同步表。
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
      <el-button @click="visibleDialog = false">取消</el-button>
      <el-button :loading="submitting" @click="saveClose">仅保存</el-button>
      <el-button type="primary" :loading="submitting" @click="saveData"
        >保存并配置流程</el-button
      >
    </template>
  </el-dialog>
</template>

<script setup name="OfflineSyncAddDialog">
/**
 * @file index.vue
 * @description 离线集成新增配置弹窗，校验并传递初始业务模型。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, getCurrentInstance, reactive, ref } from "vue";
import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat.js";
import { deptUserTree } from "@/api/system/system/user.js";
import useUserStore from "@/store/system/user";
import DatasourceList from "@/components/QtDatasource/List.vue";
import { DatasourceConfig } from "@/components/QtDatasource/config";
import { matchConnectorId } from "../connectors/index.js";

const TASK_TYPE_LABEL = "数据集成 - 离线同步";

// 集成任务新增的类型口径, OceanBase（Oracle模式）只在这里默认不展示
const DATASOURCE_FLAG = "dppIntegrationTask";

// 两端仅开放关系型数据库与分析型数据库/数据仓库
const ENDPOINT_CATEGORIES = ["relational", "analytics"];
// 分析型数据库/数据仓库仅开放 Doris、StarRocks 与 GBase 8a
const ANALYTICS_ENABLED_TYPES = ["Doris", "StarRocks", "GBase8a"];

// 分类 key -> 该分类下的数据类型
const typesByCategory = DatasourceConfig.reduce((acc, { key, types }) => {
  acc[key] = Object.values(types);
  return acc;
}, {});

// 类型 key -> 传给后端的类型标识, 下拉回传 key, 草稿里仍写 value
const datasourceTypeValues = DatasourceConfig.reduce((acc, { types }) => {
  Object.values(types).forEach((type) => {
    acc[type.key] = type.value || type.key;
  });
  return acc;
}, {});

// 类型下拉只按配置渲染, 不需要拉取数据连接列表
const EMPTY_DATASOURCE_DATA = [];

/**
 * 取某一端可选的平台数据源类型, 连接器里没有对应表单的类型不出现
 * @param {String} role 端角色 source | sink
 * @returns {Array<String>} 平台数据源类型标识
 */
function getEndpointTypes(role) {
  return ENDPOINT_CATEGORIES.flatMap((key) => typesByCategory[key] || [])
    .filter((type) => {
      const value = type.value || type.key;
      if (
        type.category === "analytics" &&
        !ANALYTICS_ENABLED_TYPES.includes(value)
      ) {
        return false;
      }
      return Boolean(matchConnectorId(value, role));
    })
    .map((type) => type.value || type.key);
}

const sourceTypes = getEndpointTypes("source");
const sinkTypes = getEndpointTypes("sink");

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
import {
  OFFLINE_TASK_TYPE,
  createOfflineIntegrationDraft,
  getOfflineIntegrationNodeCode,
} from "@/api/dpp/task/offlineIntegration.js";
import { createEmptyTask } from "../model.js";
import { buildDraftPayload } from "../payload.js";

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
 * 具体数据源连接留到编辑向导第二、三步再选
 * @returns {Object} 新增任务入参
 */
function buildPayload() {
  // 下拉回传的是类型 key, 写草稿时按后端口径转成 value
  const endpoint = (role, typeKey) => {
    const datasourceType = datasourceTypeValues[typeKey] || typeKey;
    return {
      connectorId: matchConnectorId(datasourceType, role),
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
    executionMode: "MANUAL",
    source: endpoint("source", form.sourceType),
    sink: endpoint("sink", form.sinkType),
  };
}

/**
 * 取后台节点编码, 草稿的节点就用这个真实编码; 取不到时交回 buildDraftPayload 的本地标识
 * @returns {Promise<String|undefined>} 节点编码
 */
async function loadNodeCode() {
  const res = await getOfflineIntegrationNodeCode({
    projectCode: userStore.projectCode,
  }).catch(() => null);
  if (Number(res?.code) !== 200 || res.data == null) return undefined;
  return String(res.data);
}

// 创建基础草稿后进入配置页。
async function handleSubmit(isConfigFlow = true) {
  if (submitting.value) return;
  const formInstance = formRef.value;
  if (!formInstance) return;
  const passed = await formInstance.validate().then(
    () => true,
    () => false
  );
  if (!passed) return;
  submitting.value = true;
  try {
    const initialTask = buildPayload();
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
    const nodeCode = await loadNodeCode();
    const draft = buildDraftPayload(
      { ...createEmptyTask(), ...initialTask },
      {
        projectId: userStore.projectId,
        projectCode: userStore.projectCode,
        ...(nodeCode ? { nodeCode } : {}),
      }
    );
    const res = await createOfflineIntegrationDraft({
      ...basic,
      runMode: draft.runMode,
      type: OFFLINE_TASK_TYPE,
      executionType: "SERIAL_DISCARD",
      draftJson: draft.draftJson,
      taskDefinitionList: draft.taskDefinitionList,
    });
    if (Number(res?.code) !== 200 || !res.data?.id) {
      proxy.$modal.msgError(res?.msg || "创建任务失败");
      return;
    }
    visibleDialog.value = false;
    emit("success", { ...initialTask, id: res.data.id }, isConfigFlow);
  } finally {
    submitting.value = false;
  }
}

const saveClose = () => {
  handleSubmit(false);
};

const saveData = () => {
  handleSubmit(true);
};
</script>
