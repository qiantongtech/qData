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
<!-- 详情页面 -->
<template>
  <div class="app-container" ref="app-container">
    <QtDetailInfo
      :show="showSearch"
      :data="pushDetailWithName"
      :header="{
        className: 'clearfixs',
        nameKey: 'displayName',
        statusKey: 'validFlag',
        statusOptions: [
          { label: '启用', value: 'true', color: '#13ce66' },
          { label: '禁用', value: 'false', color: '#ff4949' },
        ],
      }"
      :items="detailItems"
      :mode="'free'"
    />
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="REST 接收配置" name="rest">
          <push-rest-config :pushDetail="pushDetail"></push-rest-config>
        </el-tab-pane>
        <el-tab-pane label="字段映射" name="mapping">
          <push-mapping
            v-if="hasId"
            :row="pushDetail"
            @refresh="getPushDetailById"
          ></push-mapping>
        </el-tab-pane>
        <el-tab-pane label="推送日志" name="log">
          <push-log v-if="hasId" :pushId="route.query.id"></push-log>
        </el-tab-pane>
        <el-tab-pane label="详细信息" name="basic">
          <push-basic-info :pushDetail="pushDetail"></push-basic-info>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="PushDetail">
import { getPush, updatePush } from "@/api/mdm/push/push";
import { useRoute } from "vue-router";
import PushLog from "./pushLog.vue";
import PushMapping from "./pushMapping.vue";
import PushBasicInfo from "./basicInfo.vue";
import PushRestConfig from "./restConfig.vue";

const { proxy } = getCurrentInstance();

const {
  dmd_push_scope,
  dmd_push_mode,
  dmd_push_http_method,
  dmd_push_retry_out_type,
  dmd_push_result,
} = proxy.useDict(
  "dmd_push_scope",
  "dmd_push_mode",
  "dmd_push_http_method",
  "dmd_push_retry_out_type",
  "dmd_push_result"
);

const activeName = ref("rest");
const showSearch = ref(true);
const route = useRoute();
let id = route.query.id || -1;
const hasId = computed(() => id && id !== -1);

watch(
  () => route.query.id,
  (newId) => {
    id = newId || -1;
    activeName.value = "rest";
    getPushDetailById();
  },
  { immediate: true }
);

const data = reactive({
  pushDetail: {},
  form: {},
});

const { pushDetail } = toRefs(data);

const pushDetailWithName = computed(() => {
  const detail = pushDetail.value || {};
  return {
    ...detail,
    displayName:
      detail.name && detail.modelName
        ? `${detail.name} - ${detail.modelName}`
        : detail.name || detail.modelName || "",
  };
});

const detailItems = computed(() => [
  {
    label: "实体模型编码",
    key: "modelCode",
  },
  {
    label: "推送范围",
    key: "pushScope",
    dictOptions: dmd_push_scope.value,
  },
  {
    label: "推送模式",
    key: "pushMode",
    dictOptions: dmd_push_mode.value,
  },
  {
    label: "描述",
    key: "description",
    span: 24,
    className: "mt2 mb2",
  },
  { label: "创建人", key: "createBy", span: 8 },
  { label: "创建时间", key: "createTime", type: "time", span: 8 },
  { label: "最近推送时间", key: "lastPushTime", type: "time", span: 8 },
]);

function handleClick(tab, event) {
  console.log(tab, event);
}

function getPushDetailById() {
  const _ID = id;
  if (_ID == -1) {
    return;
  }
  getPush(_ID).then((response) => {
    pushDetail.value = response.data;
  });
}

getPushDetailById();
</script>


<style scoped lang="scss">
.app-container {
  .pagecont-bottom {
    // min-height: calc(100vh - 345px) !important;
  }
}
</style>
