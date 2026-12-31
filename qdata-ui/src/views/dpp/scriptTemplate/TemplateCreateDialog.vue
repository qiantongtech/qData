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
  <el-dialog v-model="visible" :title="(editing ? '修改 ' : copying ? '复制 ' : '新增 ') + types[form.type] + ' 模板'" class="dialog"
    :show-close="!busy" :close-on-press-escape="!busy" destroy-on-close :close-on-click-modal="!busy">
    <el-form ref="formRef" :model="form" label-width="120px" class="column-form" @submit.prevent>
      <el-form-item class="row-full" label="模板类型">
        <el-input :model-value="types[form.type]" disabled />
      </el-form-item>
      <el-form-item class="row-full" label="任务类目" prop="catId" :rules="[{ required: true, message: '请选择任务类目' }]">
        <el-tree-select v-model="form.catId" :data="options" node-key="id" :props="{ label: 'name' }"
          placeholder="请选择任务类目" filterable check-strictly style="width: 100%" />
      </el-form-item>
      <el-form-item class="row-full" label="模板名称" prop="name" :rules="[{ required: true, message: '请输入模板名称' }]">
        <el-input v-model.trim="form.name" placeholder="请输入模板名称" />
      </el-form-item>
      <el-form-item class="row-full" label="负责人" prop="ownerUserId">
        <el-tree-select v-model="form.ownerUserId" :data="userList" filterable check-strictly
          :props="{ value: 'userId', label: 'nickName', children: 'children' }"
          node-key="userId" placeholder="任务维护负责人，用于异常跟进和追溯"
          @change="handleContactChange" />
      </el-form-item>
      <el-form-item class="row-full" label="联系电话" prop="contactNumber">
        <el-input v-model="form.contactNumber" disabled placeholder="负责人联系电话，随负责人自动带出" />
      </el-form-item>
      <el-form-item class="row-full" label="模板描述" prop="description"
        :rules="[{ max: 256, message: '模板描述不能超过256个字符', trigger: 'blur' }]">
        <el-input v-model="form.description" type="textarea" :rows="4"
          maxlength="256个字符" show-word-limit placeholder="请输入模板用途、适用场景及使用说明" />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false" :disabled="busy">取消</el-button>
        <el-button type="primary" :loading="busy" @click="submit">{{ editing ? "确定" : "保存并配置模版" }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, getCurrentInstance, ref, watch } from "vue";
import { deptUserTree } from "@/api/system/system/user.js";
import { saveTemplate, types } from "@/api/dpp/scriptTemplate";

const props = defineProps({
  projectCode: [String, Number],
  categories: { type: Array, required: true },
});
const emit = defineEmits(["created", "updated"]);
const { proxy } = getCurrentInstance();
const visible = ref(false);
const copying = ref(false);
const busy = ref(false);
const formRef = ref();
const form = ref({});
const editing = computed(() => form.value.id != null);
const available = computed(() => props.categories.filter(item => item.validFlag !== false));
const options = computed(() => proxy.handleTree(available.value.map(item => ({ ...item })), "id", "parentId"));

const userList = ref([]);
function handleContactChange(id) {
  const owner = userList.value.find(item => item.userId === id);
  form.value.contactNumber = owner?.phonenumber || "";
}

function openCopy(data) {
  open(data.type, data.catCode, { ...data, id: undefined, name: data.name + "_副本" });
}

function openEdit(data, saved) {
  open(data.type, data.catCode, { ...data, content: saved.content, parameters: saved.parameters });
}

function open(type, catCode, source) {
  copying.value = !!source && source.id == null;
  const cat = catCode && available.value.find(item => item.code === catCode);
  form.value = {
    id: source?.id, type, catId: source?.catId ?? cat?.id, name: source?.name ?? "",
    ownerUserId: source?.ownerUserId, contactNumber: source?.contactNumber ?? "",
    description: source?.description ?? "", content: source?.content ?? "", parameters: source?.parameters ?? "[]",
  };
  visible.value = true;
  deptUserTree().then(({ data }) => { userList.value = data; });
}

async function submit() {
  if (busy.value) return;
  busy.value = true;
  const projectCode = props.projectCode;
  try {
    if (!await formRef.value.validate().catch(() => false) || !visible.value) return;
    const cat = available.value.find(item => item.id === form.value.catId);
    const payload = { ...form.value, projectCode, catCode: cat?.code };
    const { data } = await saveTemplate(payload);
    if (projectCode !== props.projectCode || !visible.value) return;
    visible.value = false;
    if (editing.value) {
      proxy.$modal.msgSuccess("修改成功");
      emit("updated", payload);
    } else {
      proxy.$modal.msgSuccess(copying.value ? "复制成功" : "新增成功");
      emit("created", data);
    }
  } finally {
    busy.value = false;
  }
}

watch(() => props.projectCode, () => { visible.value = false; });
defineExpose({ open, openCopy, openEdit, visible });
</script>
