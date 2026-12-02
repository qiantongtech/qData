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
  <div class="app-container" ref="app-container">
    <el-tabs v-model="activeName" class="demo-tabs">
      <el-tab-pane
        :label="td('dpp.setting.projectUserRel.projectMember')"
        name="first"
      >
        <User ref="userRef"></User>
      </el-tab-pane>
      <el-tab-pane
        :label="td('dpp.setting.projectUserRel.projectRole')"
        name="second"
      >
        <Role ref="roleRef"></Role>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup name="index">
import { ref } from "vue";
import useDefaultLang from "@/composables/useDefaultLang";
import Role from "@/views/dpp/setting/projectUserRel/role.vue";
import User from "@/views/dpp/setting/projectUserRel/user.vue";

const { td } = useDefaultLang();
const activeName = ref("first");
</script>

<style scoped lang="less">
::v-deep(.el-tabs__header) {
  margin: 0 0 0px;
  padding: 0px 15px 0px 15px;
  position: relative;
  background-color: #fff;
}
</style>
