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
  <div class="instance-log">
    <LogViewer
      ref="logViewerRef"
      :log-list="logData.logList"
      :log="logData.log"
      :loading="loading"
      :actions-left="actionsLeft"
      empty-text="暂无运行日志"
      @download="handleDownload"
      @refresh="loadLog"
    />
  </div>
</template>

<script setup name="InstanceRunLog">
import { getCurrentInstance, ref, watch } from "vue";
import LogViewer from "@/views/dpp/components/logs/logViewer.vue";
import {
  isLogRunning,
  useSeaTunnelLogPolling,
} from "@/composables/useSeaTunnelLogPolling.js";

const { proxy } = getCurrentInstance();

// 列表行或详情接口返回的实例, 需要 id / name / status
const props = defineProps({
  instance: { type: Object, default: () => ({}) },
  // 详情页签内按钮靠左、搜索框靠右; 列表弹窗保持搜索框在左
  actionsLeft: { type: Boolean, default: false },
  // 拉取日志的接口函数, 与查看日志弹窗返回一致: { data: { log, logList } }
  fetchLog: { type: Function, required: true },
  // 下载日志的 URL
  downloadUrl: { type: String, required: true },
  downloadParam: { type: String, default: "taskInstanceId" },
});

const loading = ref(false);
const logData = ref({});
const logViewerRef = ref(null);

// 运行中定时刷新日志, 结束后自动停止; 刷新时不清空已有内容
const logPolling = useSeaTunnelLogPolling(
  (id) => props.fetchLog(id),
  (res) => {
    const follow = logViewerRef.value?.isNearBottom?.() ?? false;
    logData.value = res?.data || {};
    if (follow) logViewerRef.value?.scrollToBottom?.();
  }
);

async function loadLog() {
  logPolling.stop();
  const id = props.instance?.id;
  if (!id) {
    logData.value = {};
    return;
  }
  loading.value = true;
  logData.value = {};
  try {
    const res = await props.fetchLog(id);
    if (id !== props.instance?.id) return;
    logData.value = res?.data || {};
    if (isLogRunning(res)) logPolling.start(id);
  } catch {
    // 请求层已显示错误，日志可以手动刷新。
  } finally {
    loading.value = false;
  }
}

function handleDownload() {
  proxy.download(
    props.downloadUrl,
    { [props.downloadParam]: props.instance?.id },
    `${props.instance?.name || "instance"}.log`
  );
}

watch(
  () => props.instance?.id,
  () => {
    logViewerRef.value?.resetSearch();
    loadLog();
  },
  { immediate: true }
);
</script>

<style lang="scss" scoped>
.instance-log {
  display: flex;
  flex-direction: column;
  height: 600px;
}
</style>
