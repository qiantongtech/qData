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
<!-- 补录对话框 -->
<template>
  <el-dialog
    v-model="visibleDialog"
    title="单条补推"
    width="600px"
    destroy-on-close
    @close="reset"
  >
    <el-form :model="singlePushForm" label-width="120px">
      <el-form-item label="下游系统">
        <el-input v-model="pushInfo.name" disabled />
      </el-form-item>
      <el-form-item label="主数据对象">
        <el-input v-model="pushInfo.modelCode" disabled />
      </el-form-item>
      <el-form-item label="主数据编码" required>
        <el-input
          v-model="singlePushForm.dataCode"
          placeholder="请输入需要补推的主数据编码"
        />
      </el-form-item>
      <el-form-item label="下游接收地址">
        <el-input v-model="pushInfo.receiverUrl" disabled />
      </el-form-item>
      <el-form-item label="补推说明">
        <el-input
          v-model="singlePushForm.remark"
          type="textarea"
          :rows="3"
          placeholder="请输入补推说明"
          maxlength="256个字符"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="confirmSinglePush">确认补推</el-button>
    </template>
  </el-dialog>
</template>

<script setup name="SinglePushDialog">
import { ref, reactive, computed, getCurrentInstance } from "vue";

const { proxy } = getCurrentInstance();

const props = defineProps({
  visible: { type: Boolean, default: false },
  pushInfo: { type: Object, default: () => ({}) },
});

const emit = defineEmits(["update:visible", "confirm"]);

const singlePushForm = reactive({
  dataCode: "",
  remark: "",
});

const visibleDialog = computed({
  get() {
    return props.visible;
  },
  set(newValue) {
    emit("update:visible", newValue);
  },
});

function reset() {
  singlePushForm.dataCode = "";
}

function closeDialog() {
  emit("update:visible", false);
}

function confirmSinglePush() {
  if (!singlePushForm.dataCode) {
    proxy.$modal.msgError("请输入主数据编码");
    return;
  }
  emit("confirm", { ...singlePushForm });
  closeDialog();
}
</script>
