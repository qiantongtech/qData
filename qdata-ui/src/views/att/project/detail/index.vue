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
    <qt-detail-header
      :show="showSearch"
      :data="projectDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'name',
        statusKey: 'validFlag',
        statusOptions: statusOptions,
      }"
      :items="detailItems"
      :mode="'free'"
    />

    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs">
        <el-tab-pane :label="td('dpp.setting.projectUserRel.projectMember')" name="first">
          <user v-if="activeName === 'first'" :search-shadow="false" />
        </el-tab-pane>
        <el-tab-pane :label="td('dpp.setting.projectUserRel.projectRole')" name="second">
          <role v-if="activeName === 'second'" :search-shadow="false" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="ProjectDetail">
import { getAttProject } from "@/api/att/project/project.js";
import { useRoute } from "vue-router";
import role from "@/views/dpp/setting/projectUserRel/role.vue";
import user from "@/views/dpp/setting/projectUserRel/user.vue";
import useUserStore from "@/store/system/user";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const route = useRoute();
const userStore = useUserStore();

const showSearch = ref(true);
const activeName = ref("first");
const projectDetail = ref({});

const statusOptions = computed(() => [
  { value: true, label: td('att.common.enable'), listClass: "success" },
  { value: false, label: td('att.common.disable'), listClass: "danger" },
]);

const detailItems = computed(() => [
  { label: td('att.project.texts.manager'), key: "nickName" },
  { label: td('att.project.texts.contact'), key: "managerPhone" },
  { label: td('common.texts.createdBy'), key: "createBy" },
  { label: td('common.texts.createdTime'), key: "createTime", type: "time" },
  { label: td('common.texts.updatedBy'), key: "updateBy" },
  { label: td('common.texts.updatedTime'), key: "updateTime", type: "time" },
  {
    label: td('common.texts.description'),
    key: "description",
    span: 24,
    ellipsisClass: "ellipsis-2",
    className: "mt2 mb2",
  },
]);

// 监听 id 变化
watch(
  () => route.query.id,
  (newId) => {
    if (newId) {
      userStore.projectId = newId; // 传递给 role 和 user 组件
      activeName.value = "first";
      getProjectDetailById(newId);
    }
  },
  { immediate: true }
);

function getProjectDetailById(id) {
  getAttProject(id).then((response) => {
    projectDetail.value = response.data;
  });
}
</script>

<style scoped lang="scss">
.app-container {
  .pagecont-bottom {
    min-height: calc(100vh - 240px);
    margin-top: 15px;
  }
}

::v-deep(.el-tabs__header) {
  margin: 0 0 0px;
  padding: 0px 15px 0px 15px;
  position: relative;
  background-color: var(--qt-surface-background);
}
</style>
