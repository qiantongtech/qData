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
  <div class="app-container" ref="appContainer">
    <QtDetailInfo
      :show="showSearch"
      :data="daDatasourceDetail"
      :header="{
        className: 'clearfixs',
        nameKey: 'datasourceName',
        statusKey: 'validFlag',
        statusOptions: [
          { label: '启用', value: 'true', color: '#13ce66' },
          { label: '禁用', value: 'false', color: '#ff4949' },
        ],
      }"
      :items="detailItems"
    />
    <div class="pagecont-bottom">
      <el-tabs v-model="activeName" class="demo-tabs" @tab-click="handleClick">
        <el-tab-pane label="运行监控" name="1">
          <RuntimeMonitor :ids="daDatasourceDetail" />
        </el-tab-pane>
        <el-tab-pane label="读写日志" name="2">
          <readWriteLog :ids="daDatasourceDetail" />
        </el-tab-pane>
        <el-tab-pane label="告警记录" name="3">
          <alarmRecord :ids="daDatasourceDetail" />
        </el-tab-pane>
        <el-tab-pane label="告警规则" name="4">
          <warningRule :ids="daDatasourceDetail" />
        </el-tab-pane>
        <el-tab-pane label="基本信息" name="5">
          <info :daDatasourceDetail="daDatasourceDetail" />
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup name="DaDatasourceDetail">
import {
  ref,
  reactive,
  toRefs,
  computed,
  watch,
  getCurrentInstance,
} from "vue";
import { getDaDatasource } from "@/api/da/dataSource/dataSource.js";
import { useRoute } from "vue-router";
import RuntimeMonitor from "@/views/dpp/datasource/detail/RuntimeMonitor.vue";
import info from "@/views/dpp/datasource/detail/info.vue";
import readWriteLog from "@/views/dpp/datasource/detail/ReadWriteLog.vue";
import alarmRecord from "@/views/dpp/datasource/detail/AlarmRecord.vue";
import warningRule from "@/views/dpp/datasource/detail/WarningRule.vue";

const { proxy } = getCurrentInstance();
const { dp_model_status } = proxy.useDict("dp_model_status");

const showSearch = ref(true);
const route = useRoute();
const activeName = ref("1");
let id = route.query.id || 1;

const data = reactive({
  daDatasourceDetail: {},
});

const { daDatasourceDetail } = toRefs(data);

const detailItems = computed(() => [
  { label: "数据连接类型", key: "datasourceType" },
  { label: "IP地址", key: "ip" },
  { label: "端口号", key: "port" },
  {
    label: "描述",
    key: "description",
    span: 24,
    ellipsisClass: "ellipsis-2",
    className: "mt2 mb2",
  },
]);

const handleClick = (tab, event) => {
  console.log(daDatasourceDetail.value);
};

watch(
  () => route.query.id,
  (newId) => {
    id = newId || 1;
    getDaDatasourceDetailById();
  },
  { immediate: true }
);

function getDaDatasourceDetailById() {
  const _id = id;
  getDaDatasource(_id).then((response) => {
    const form = response.data;
    if (form.datasourceConfig) {
      const config = JSON.parse(form.datasourceConfig);
      form.username = config.username;
      form.password = config.password;
      form.dbname = config.dbname || config.projectName || config.project_name;
      form.accessId = config.accessId || config.access_id || config.accessKeyId || config.username || form.username;
      form.accessKey = config.accessKey || config.access_key || config.accessKeySecret || config.password || form.password;
      form.sid = config.sid;
      if (config.keyId) {
        form.keyId = config.keyId;
      }
      if (config.keySecret) {
        form.keySecret = config.keySecret;
      }
      if (config.feHttpPort) {
        form.feHttpPort = config.feHttpPort;
      }
      if (config.bucket) {
        form.bucket = config.bucket;
      }
      if (config.endpoint) {
        form.endpoint = config.endpoint;
      }
      if (config.domain) {
        form.domain = config.domain;
      }

      if (config.config) {
        if (typeof config.config === "string") {
          try {
            const inner = JSON.parse(config.config);
            if (inner && inner.protocol) {
              form.protocol = inner.protocol;
            }
          } catch (e) {}
        } else if (typeof config.config === "object" && config.config) {
          if (config.config.protocol) {
            form.protocol = config.config.protocol;
          }
        }
        form.config = config.config;
      }

      form.allowOperate =
        config.allowOperate !== undefined ? config.allowOperate : 0;

      // 从 datasourceConfig 中读取 useKerberos 和 kerberosConfig
      form.useKerberos =
        config.useKerberos !== undefined ? config.useKerberos : 0;
      if (config.kerberosConfig) {
        form.kerberosConfig = config.kerberosConfig;
      } else {
        form.kerberosConfig = {};
      }

      // 从 datasourceConfig 中读取 useSSL 和 sslConfig
      form.useSSL = config.useSSL !== undefined ? config.useSSL : 0;
      if (config.sslConfig) {
        if (typeof config.sslConfig === "string") {
          try {
            form.sslConfig = JSON.parse(config.sslConfig);
          } catch (e) {
            form.sslConfig = {};
          }
        } else {
          form.sslConfig = config.sslConfig;
        }
      } else {
        form.sslConfig = {};
      }
    }
    daDatasourceDetail.value = form;
  });
}
</script>
