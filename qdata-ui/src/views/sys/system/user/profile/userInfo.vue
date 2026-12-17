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
    ref="userRef"
    :model="form"
    :rules="rules"
    label-width="80px"
    :label-position="labelPosition"
  >
    <el-form-item
      :label="td('sys.system.userInfo.userNickName')"
      prop="nickName"
    >
      <el-input v-model="form.nickName" maxlength="30" />
    </el-form-item>
    <el-form-item :label="td('sys.system.userInfo.phone')" prop="phonenumber">
      <el-input v-model="form.phonenumber" maxlength="11" />
    </el-form-item>
    <el-form-item :label="td('sys.system.userInfo.email')" prop="email">
      <el-input v-model="form.email" maxlength="50" />
    </el-form-item>
    <el-form-item :label="td('sys.system.userInfo.gender')">
      <el-radio-group v-model="form.sex">
        <el-radio value="0">{{ td("sys.system.userInfo.male") }}</el-radio>
        <el-radio value="1">{{ td("sys.system.userInfo.female") }}</el-radio>
      </el-radio-group>
    </el-form-item>
    <el-form-item :label="td('sys.system.userInfo.token')">
      <el-input
        v-model="form.apiToken"
        readonly
        :placeholder="td('sys.system.userInfo.tokenPlaceholder')"
      >
        <template #append>
          <el-button
            type="primary"
            class="qt-btn-theme"
            @click="handleUpdateTokenClick"
          >
            {{ td("sys.system.userInfo.tokenUpdate") }}
          </el-button>
        </template>
      </el-input>
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="submit">{{
        td("common.button.save")
      }}</el-button>
      <el-button type="danger" @click="close">{{
        td("common.button.close")
      }}</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";
import { updateUserProfile, updateApiToken } from "@/api/system/system/user.js";

const { td } = useDefaultLang();
const user = defineModel("user", { type: Object, default: undefined });

const { proxy } = getCurrentInstance();

const form = ref({});
const rules = ref({
  nickName: [
    {
      required: true,
      message: td("sys.system.userInfo.userNameRequired"),
      trigger: "blur",
    },
  ],
  email: [
    {
      required: true,
      message: td("sys.system.userInfo.emailRequired"),
      trigger: "blur",
    },
    {
      type: "email",
      message: td("sys.system.userInfo.emailFormat"),
      trigger: ["blur", "change"],
    },
  ],
  phonenumber: [
    {
      required: true,
      message: td("sys.system.userInfo.phoneRequired"),
      trigger: "blur",
    },
    {
      pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/,
      message: td("sys.system.userInfo.phoneFormat"),
      trigger: "blur",
    },
  ],
});

/** Update apiToken */
function handleUpdateTokenClick() {
  updateApiToken().then((res) => {
    if (res.code !== 200) return;
    proxy.$modal.msgSuccess(td("sys.system.userInfo.tokenUpdateSuccess"));
    form.value.apiToken = res.data;
  });
}

/** submit button */
function submit() {
  proxy.$refs.userRef.validate((valid) => {
    if (valid) {
      updateUserProfile(form.value).then((response) => {
        proxy.$modal.msgSuccess(td("common.message.editSuccess"));
        user.value.phonenumber = form.value.phonenumber;
        user.value.email = form.value.email;
      });
    }
  });
}

/** close button */
function close() {
  proxy.$tab.closePage();
}

// Return current logged in user information
watch(
  () => user.value,
  (user) => {
    if (user) {
      form.value = {
        nickName: user.nickName,
        phonenumber: user.phonenumber,
        email: user.email,
        sex: user.sex,
        apiToken: user.apiToken,
      };
    }
  },
  { immediate: true }
);
</script>
