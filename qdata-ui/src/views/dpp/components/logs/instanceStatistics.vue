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

<!--
  执行实例弹窗顶部统计: 运行中/成功/失败数量与最后刷新时间。
  与旧实例弹窗 guide-tip 口径一致, 按任务维度取 /dpp/etlTaskInstance/statistics。
-->
<template>
  <QtGuideTipPanel type="primary" class="instance-statistics">
    <template #title-append>
      <span>
        当前共有 运行中
        <span class="stat-running">{{ statistics.runningCount || 0 }}</span>
        个，成功
        <span class="stat-success">{{ statistics.successCount || 0 }}</span>
        个，失败
        <span class="stat-failed">{{ statistics.failCount || 0 }}</span>
        个实例
      </span>
    </template>
    <template #append>
      <div class="refresh-info">
        <span>最后刷新时间：{{ statistics.refreshTime || "-" }}</span>
        <el-button
          :icon="Refresh"
          link
          type="primary"
          :loading="loading"
          @click="loadStatistics"
        />
      </div>
    </template>
  </QtGuideTipPanel>
</template>

<script setup name="InstanceStatistics">
import { onMounted, ref, watch } from "vue";
import { Refresh } from "@element-plus/icons-vue";
import useUserStore from "@/store/system/user";
import { getEtlTaskInstanceStatistics } from "@/api/dpp/instance/job.js";

const props = defineProps({
  taskId: { type: [String, Number], default: "" },
  taskType: { type: [String, Number], default: "" },
  // 整库实时等场景需补 processType=1; 不传时保持原有请求参数不变
  processType: { type: [String, Number], default: "" },
});

const userStore = useUserStore();
const loading = ref(false);
const statistics = ref({});

async function loadStatistics() {
  if (!props.taskId) return;
  loading.value = true;
  try {
    const res = await getEtlTaskInstanceStatistics({
      taskId: props.taskId,
      taskType: props.taskType,
      ...(props.processType !== "" ? { processType: props.processType } : {}),
      projectId: userStore.projectId,
      projectCode: userStore.projectCode,
    });
    if (Number(res?.code) === 200) {
      statistics.value = res.data || {};
    }
  } catch {
    // 请求层已提示错误
  } finally {
    loading.value = false;
  }
}

onMounted(loadStatistics);

// 弹窗未销毁时切换任务, 按新 taskId 重新统计
watch(() => props.taskId, loadStatistics);
</script>

<style scoped>
.stat-running {
  color: var(--el-color-primary);
}

.stat-success {
  color: var(--qt-status-success);
}

.stat-failed {
  color: var(--qt-status-danger);
}

.refresh-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: var(--qt-font-size-base);
  color: var(--qt-text-regular);
}
</style>
