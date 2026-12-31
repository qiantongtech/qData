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
  <el-dialog
    v-model="dialogVisible"
    class="qt-delete-confirm-dialog"
    :title="t('components.deleteConfirmDialog.delete') + (deleTitle ? deleTitle : '')"
    width="520px"
    :close-on-click-modal="false"
    @close="handleClose"
    draggable
  >
    <div class="confirm-content">
      <!-- warning message -->
      <div class="warning-message">
        <qt-svg-icon iconClass="warning" class="tip-icon" /> {{ t('components.deleteConfirmDialog.warning') }}{{
          deleTitle
        }}{{ t('components.deleteConfirmDialog.cannotUndo') }}
      </div>

      <div class="repo-info">
        {{ t('components.deleteConfirmDialog.deletePrompt') }}
        <span class="repo-id">{{ deleteId }}</span>
        {{ t('components.deleteConfirmDialog.deletePromptSuffix') }}<br />
        <br />
        {{ t('components.deleteConfirmDialog.confirmInputPrompt') }}
        <p>
          <span class="delete-id-display">{{ verificationText }}</span>
        </p>
      </div>

      <div class="input-section">
        <el-input
          v-model="inputValue"
          :placeholder="t('components.deleteConfirmDialog.inputPlaceholder', { verificationText })"
          clearable
          @input="handleInput"
          class="input-field"
        />
      </div>

      <div v-if="inputError" class="error-message">
        {{ inputError }}
      </div>
    </div>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="dialogVisible = false">{{ t('common.button.cancel') }}</el-button>
        <el-button
          type="primary"
          @click="confirmDelete"
          :disabled="!isInputValid"
        >
          {{ t('components.deleteConfirmDialog.confirmDelete') }}
        </el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup name="QtDeleteConfirmDialog">
import { useI18n } from 'vue-i18n'

import { ref, computed } from "vue";

const { t } = useI18n();
const dialogVisible = ref(false);
const inputValue = ref("");
const inputError = ref("");
const deleteId = ref(null); // receive id
const deleTitle = ref(); // receive title
const repoName = ref(""); // Verify name

// Calculate the verification text. If no name is passed in, the default is "Delete immediately"
// Remove spaces in repoName
const verificationText = computed(() => {
  const cleanRepoName = (repoName.value || t('components.deleteConfirmDialog.defaultVerifyText')).replace(/\s/g, "");
  // If there is deleteId, add numbering information to the verification text
  return deleteId.value
    ? t('components.deleteConfirmDialog.itemVerificationText', { name: cleanRepoName, id: deleteId.value })
    : cleanRepoName;
});

// Calculate whether the input is valid
const isInputValid = computed(() => {
  return inputValue.value && inputValue.value === verificationText.value;
});
// Open dialog
/**
 * Open delete confirmation dialog
 * @param {string|number} id - ID of the item to delete
 * @param {string} title - Remove the title, displayed in the dialog title and warning message
 * @param {string} [name] - Verification text name, keyword used to confirm the deletion operation, the default is "Delete immediately"
 */
// Open dialog
const open = (id, title, name) => {
  dialogVisible.value = true;
  inputValue.value = "";
  inputError.value = "";
  deleTitle.value = title;
  deleteId.value = id; // set id
  // Remove spaces from the name parameter passed in
  repoName.value = (name || "").replace(/\s/g, "");
};

// Close dialog
const handleClose = () => {
  inputValue.value = "";
  inputError.value = "";
  deleteId.value = null;
  repoName.value = "";
};

// Handling when input changes
const handleInput = () => {
  if (inputValue.value === verificationText.value) {
    inputError.value = "";
  }
};

// Confirm deletion
const confirmDelete = () => {
  if (inputValue.value !== verificationText.value) {
    inputError.value = t('components.deleteConfirmDialog.inputError', { verificationText: verificationText.value });
    return;
  }

  // Trigger the confirmation event and pass the id
  emit("confirm-delete", deleteId.value);
  dialogVisible.value = false;
  inputValue.value = "";
  inputError.value = "";
  deleteId.value = null;
  repoName.value = "";
};

// Expose methods for parent components to use
const emit = defineEmits(["confirm-delete"]);
defineExpose({ open });
</script>

<style scoped lang="less">
.qt-delete-confirm-dialog {
  .warning-message {
    background-color: #ffecec;
    color: #db2828;
    padding: 10px var(--qt-space-5);
    border: 1px solid red;
    border-radius: var(--qt-radius-medium);
    font-weight: var(--qt-font-weight-bold);

    .tip-icon {
      font-size: 16px;
      margin-right: 7px;
    }
  }

  .repo-info {
    background-color: #ffe8e6;
    color: var(--qt-text-primary);
    padding: 10px var(--qt-space-5);
    padding-bottom: 0px;
    margin-top: var(--qt-space-5);
    border: 1px solid red;
    border-radius: var(--qt-radius-medium);
    font-weight: var(--qt-font-weight-regular);
    line-height: 1;
  }

  .repo-id {
    font-weight: var(--qt-font-weight-regular);
    color: var(--qt-text-primary);
    border-bottom: 1px dashed var(--qt-text-primary);
  }

  .delete-id-display {
    margin-top: 10px;
    font-weight: var(--qt-font-weight-regular);
    color: #db2828;

    border-bottom: 1px dashed #db2828;
  }

  .input-section {
    margin-top: 15px;
  }

  .input-field {
    width: 100%;
  }

  .error-message {
    color: #db2828;
    margin-top: 5px;
  }
}
</style>

<style>
.el-dialog.qt-delete-confirm-dialog .el-dialog__body {
  padding: var(--qt-space-5) !important;
}

.el-dialog.qt-delete-confirm-dialog:not(.is-fullscreen) {
  margin-top: 30vh !important;
}
</style>
