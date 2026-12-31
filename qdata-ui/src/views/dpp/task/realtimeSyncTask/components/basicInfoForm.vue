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
  </el-form>
</template>

<script setup name="RealtimeSyncBasicInfoForm">
/**
 * @file basicInfoForm.vue
 * @description 整库实时任务基础信息表单；任务默认手动执行，不含调度配置。
 * @author lhy
 * @created 2026-11-04
 */
import { computed, getCurrentInstance, onMounted, ref, toValue } from "vue";

import { listAttTaskCat } from "@/api/att/cat/taskCat/taskCat.js";
import { deptUserTree } from "@/api/system/system/user.js";
import useUserStore from "@/store/system/user";

import { useModelForm } from "../connectors/shared/useModelForm.js";

const props = defineProps({
  modelValue: {
    type: Object,
    default: () => ({}),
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
};

const { config, update, bind } = useModelForm(props, emit, DEFAULT_CONFIG);

const formRef = ref(null);
const catOptions = ref([]);
const userList = ref([]);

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
 * 校验基础信息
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
 * 暂存校验: 只校验基本信息必填项, 允许后续步骤尚未配置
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

onMounted(() => {
  loadCatOptions();
  loadUserList();
});

defineExpose({ validate, validateDraft });
</script>
