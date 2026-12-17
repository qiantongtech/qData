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
  <!-- :model-value="modelValue" -->
  <el-dialog
    :model-value="modelValue"
    title="批量上传结果"
    :append-to="$refs['app-container']"
    destroy-on-close
    :close-on-click-modal="!loading"
    :close-on-press-escape="!loading"
    :show-close="!loading"
    @close="handleClose"
    width="900px"
  >
    <GuideTipPanel
      :title="resultTip.title"
      :content="resultTip.content"
      :type="resultTip.type"
      :noBorder="true"
    />

    <el-table class="result-table" :data="results" max-height="320px" border>
      <el-table-column type="index" label="序号" width="60" align="center" />
      <el-table-column
        prop="fileName"
        label="文件名"
        min-width="210"
        show-overflow-tooltip
      />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{ row }">
          <qt-dict-tag :value="row.status" :type="statusTagType(row.status)">
            {{ getTranslatedStatus(row.status) }}
          </qt-dict-tag>
        </template>
      </el-table-column>
      <el-table-column
        prop="message"
        label="处理结果"
        width="230"
        show-overflow-tooltip
      />
      <el-table-column label="操作" width="100" align="center">
        <template #default="{ row }">
          <el-button
            v-if="row.retryable || row.overwriteRequired"
            link
            type="primary"
            :loading="retryingFileIndex === row.index"
            :disabled="loading"
            @click="$emit('retryOne', row)"
          >
            {{ row.overwriteRequired ? "覆盖上传" : "重试" }}
          </el-button>
          <span v-else class="empty-action">--</span>
        </template>
      </el-table-column>
    </el-table>

    <template #footer>
      <div class="dialog-footer">
        <span v-if="hasFailedFiles" class="footer-tip"
          >成功文件不会重复上传，重试默认覆盖失败残留文件。</span
        >
        <span v-else class="footer-tip"></span>
        <div class="dialog-buttons">
          <el-button @click="$emit('completed')">取消</el-button>
          <el-button
            type="primary"
            :disabled="loading"
            @click="$emit('completed')"
            >完成</el-button
          >
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from "vue";
import GuideTipPanel from "@/components/QtGuideTip/GuideTipPanel.vue";
import { tryOnMounted } from "@vueuse/core/index.cjs";

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  results: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false },
  retryingFileIndex: { type: Number, default: null },
});

const emit = defineEmits(["update:modelValue", "retryOne", "completed"]);

const resultTip = computed(() => getBatchUploadResultTip(props.results));

const hasFailedFiles = computed(() =>
  props.results.some((item) => item.status === "FAILED")
);

function getBatchUploadResultTip(results) {
  const list = Array.isArray(results) ? results : [];
  const successCount = list.filter((item) => item.status === "SUCCESS").length;
  const failedCount = list.filter((item) => item.status === "FAILED").length;

  if (list.length > 0 && successCount === list.length) {
    return {
      type: "primary",
      title: `全部文件上传成功（成功${successCount}个）`,
      content: "所有文件均已上传完成。",
    };
  }

  if (successCount === 0) {
    return {
      type: "danger",
      title: `文件上传失败（失败${failedCount}个）`,
      content: "请查看下方处理结果，失败文件未影响其他文件上传。",
    };
  }

  return {
    type: "remind",
    title: `上传完成，部分文件未成功（成功${successCount}个，失败${failedCount}个）`,
    content: "请查看下方处理结果，失败文件未影响其他文件上传。",
  };
}

function statusTagType(status) {
  return (
    { SUCCESS: "success", FAILED: "danger", TIMEOUT: "warning" }[status] ||
    "info"
  );
}

function getTranslatedStatus(status) {
  switch (status) {
    case "SUCCESS":
      return "成功";
    case "FAILED":
      return "失败";
    default:
      return status;
  }
}

function handleClose() {
  if (!props.loading) {
    emit("update:modelValue", false);
    emit("completed");
  }
}
</script>

<style scoped lang="scss">
.footer-tip,
.empty-action {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.dialog-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
