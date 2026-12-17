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
    :draggable="true"
    class="medium-dialog"
    :title="form.taskParams.typeName"
    showCancelButton
    :show-close="false"
    destroy-on-close
  >
    <template #header>
      <div class="justify">
        <span class="el-dialog__title">{{ currentNode?.data?.name }}</span>
      </div>
    </template>
    <el-form
      ref="dpModelRefs"
      :model="form"
      label-width="110px"
      @submit.prevent
      v-loading="loading"
      :disabled="info"
    >
      <div class="hasMsg">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              label="节点名称"
              prop="name"
              :rules="[
                {
                  required: true,
                  message: '请输入节点名称',
                  trigger: 'change',
                },
                { pattern: /^(?!\s+$)/, message: '节点名称不能为空格', trigger: 'change' }
              ]"
            >
              <el-input
                v-if="!info"
                v-model="form.name"
                placeholder="请输入节点名称"
              />
              <div v-else class="form-readonly">{{ form.name }}</div>
              <span class="msg"
                >
<!--                <el-icon> <InfoFilled /> </el-icon-->
                用于标识当前子流程节点，建议填写清晰的业务名称，便于查看和排查。</span
              >
            </el-form-item>
          </el-col>
          <!-- <el-col :span="24">
          <el-form-item label="类型" prop="typeName">
            <el-select
              v-if="!info"
              v-model="form.taskParams.typeName"
              placeholder="请输入类型"
              filterable
              disabled
            >
              <el-option
                v-for="dict in typeList"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
            <div v-else class="form-readonly">
              {{ form.taskParams.typeName }}
            </div>
          </el-form-item>
        </el-col> -->
        </el-row>
      </div>
      <div class="hasMsg">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item
              label="子流程"
              prop="taskParams.subTaskTaskCode"
              :rules="[
                {
                  required: true,
                  message: '请选择子流程',
                  trigger: 'change',
                },
              ]"
            >
              <el-select
                v-if="!info"
                v-model="form.taskParams.subTaskTaskCode"
                placeholder="请选择子流程"
                filterable
                @change="handleSubTaskCodeChange"
              >
                <el-option
                  v-for="item in subProcessList"
                  :key="item.code"
                  :label="item.label"
                  :value="item.code"
                />
              </el-select>
              <div v-else class="form-readonly">
                {{ form.taskParams.subTaskTaskName }}
              </div>
              <span class="msg"
                >
<!--                <el-icon> <InfoFilled /> </el-icon-->
                子流程用于调用已有流程，适合封装公共处理逻辑，实现流程复用。注意：子流程变更不会自动同步，需重新打开并保存当前节点以使配置生效。</span
              >
            </el-form-item>
          </el-col>
          <!-- <el-col :span="24">
          <el-form-item label="子任务名称" prop="taskParams.subTaskTaskName">
            <el-input
              v-if="!info"
              v-model="form.taskParams.subTaskTaskName"
              placeholder="子任务名称"
              :disabled="true"
            />
            <div v-else class="form-readonly">
              {{ form.taskParams.subTaskTaskName }}
            </div>
          </el-form-item>
        </el-col> -->
        </el-row>
      </div>
      <!-- <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="子任务参数" prop="taskParams.mainArgs">
            <el-input
              v-if="!info"
              v-model="form.taskParams.mainArgs"
              type="textarea"
              maxlength="1000个字符"
              show-word-limit
              placeholder="子任务参数将根据子任务编码自动获取"
              :disabled="true"
            />
            <div v-else class="form-readonly textarea">
              {{ form.taskParams.mainArgs || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row> -->
      <el-row :gutter="20">
        <el-col :span="24">
          <el-form-item label="描述" prop="description">
            <el-input
              v-if="!info"
              v-model="form.description"
              type="textarea"
              maxlength="256个字符"
              show-word-limit
              placeholder="可填写该节点的用途、处理逻辑、输入输出说明或维护注意事项。"
            />
            <div v-else class="form-readonly textarea">
              {{ form.description || "-" }}
            </div>
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>

    <template #footer>
      <div style="text-align: right">
        <el-button @click="closeDialog">关闭</el-button>
        <el-button type="primary" @click="saveData" v-if="!info" :loading="loading"
          >保存</el-button
        >
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import CreateEditModal from "../fieldMergeModal.vue";
import FieldConflictDialog from "../fieldDetection.vue";
import {
  defineProps,
  defineEmits,
  ref,
  computed,
  watchEffect,
  getCurrentInstance,
} from "vue";

import { getNodeUniqueKey } from "@/api/dpp/task/index.js";
import {
  getMainArgsByTaskCode,
  getSubProcessList,
} from "@/api/dpp/task/etlTask.js";
import useUserStore from "@/store/system/user.js";
import { createNodeSelect } from "@/utils/dpp/opBase.js";
import {verifyEtlComponent} from "../../../../../../api/dpp/componentVerify/componentVerify.js";
const { proxy } = getCurrentInstance();
const userStore = useUserStore();

const props = defineProps({
  visible: { type: Boolean, default: true },
  title: { type: String, default: "表单标题" },
  currentNode: { type: Object, default: () => ({}) },
  info: { type: Boolean, default: false },
  graph: { type: Object, default: () => ({}) },
  taskData: { type: Object, default: () => ({}) },
});

const emit = defineEmits(["update", "confirm"]);

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update", newValue);
  },
});

let tableFields = ref([]);
let originalTableFieldsBackup = ref([]);
let inputFields = ref([]);
let loading = ref(false);
let dpModelRefs = ref();
let form = ref({});
let subProcessList = ref([]);

const off = () => {
  proxy.resetForm("dpModelRefs");
  tableFields.value = [];
  inputFields.value = [];
  originalTableFieldsBackup.value = [];
};

const saveData = async () => {
  // 进入直接开启loading转圈
  loading.value = true;
  try {
    const valid = await dpModelRefs.value.validate();
    if (!valid) return;
    // 组件校验
    const verifyPassed = await verifyEtlComponent(form.value);
    if (!verifyPassed) return;
    // 判断表格是否为空
    if (!form.value.code) {
      loading.value = true;
      const response = await getNodeUniqueKey({
        projectCode: userStore.projectCode,
        projectId: userStore.projectId,
      });
      loading.value = false;
      form.value.code = response.data;
    }

    const taskParams = form.value?.taskParams || {};
    taskParams.tableFields = tableFields.value;
    emit("confirm", form.value);
  } catch (error) {
    loading.value = false;
  } finally {
    loading.value = false;
  }
};

const closeDialog = () => {
  off();
  emit("update", false);
};

const fetchMainArgs = async (taskCode) => {
  if (!taskCode) return;
  try {
    loading.value = true;
    const response = await getMainArgsByTaskCode(taskCode);
    if (response.data) {
      form.value.taskParams.mainArgs = response.data;
    }
  } catch (error) {
  } finally {
    loading.value = false;
  }
};

const fetchSubProcessList = async () => {
  try {
    loading.value = true;
    const response = await getSubProcessList({
      id: props.taskData?.id,
      projectCode: userStore.projectCode,
      projectId: userStore.projectId,
    });
    if (response.data) {
      subProcessList.value = response.data;
    }
  } catch (error) {
    console.error("获取子流程列表失败:", error);
  } finally {
    loading.value = false;
  }
};

const handleSubTaskCodeChange = async () => {
  const taskCode = form.value.taskParams?.subTaskTaskCode;
  if (taskCode) {
    const selected = subProcessList.value.find(
      (item) => item.code === taskCode
    );
    if (selected) {
      form.value.taskParams.subTaskTaskName = selected.label;
    }
    await fetchMainArgs(taskCode);
  }
};

function deepCopy(data) {
  if (data === undefined || data === null) {
    return {};
  }
  try {
    return JSON.parse(JSON.stringify(data));
  } catch (e) {
    return {};
  }
}

let nodeOptions = ref([]);
watchEffect(async () => {
  if (!props.visible) {
    off();
    return;
  }
  form.value = deepCopy(props.currentNode?.data || {});
  nodeOptions.value = createNodeSelect(props.graph, props.currentNode.id);
  originalTableFieldsBackup.value = deepCopy(
    props.currentNode?.data?.taskParams?.inputFields || []
  );
  inputFields.value = props.currentNode?.data?.taskParams?.inputFields;

  await fetchSubProcessList();

  const taskCode = form.value.taskParams?.subTaskTaskCode;
  if (taskCode) {
    const selected = subProcessList.value.find(
      (item) => item.code === taskCode
    );
    if (selected) {
      form.value.taskParams.subTaskTaskName = selected.label;
    }
    await fetchMainArgs(taskCode);
  }
});
</script>


