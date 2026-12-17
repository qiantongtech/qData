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
  <!-- Create table -->
  <el-dialog
    :title="td('sys.tool.genCreate.title')"
    v-model="visible"
    width="800px"
    top="5vh"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <span>{{ td('sys.tool.genCreate.createTableStmt') }}</span>
    <el-input
      type="textarea"
      :rows="10"
      :placeholder="td('sys.tool.genCreate.inputTextPlaceholder')"
      v-model="content"
    ></el-input>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">{{ td('common.button.cancel') }}</el-button>
        <el-button type="primary" @click="handleImportTable">{{ td('common.button.confirm') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";
import { createTable } from "@/api/system/tool/gen.js";

const { td } = useDefaultLang();
const visible = ref(false);
const content = ref("");
const { proxy } = getCurrentInstance();
const emit = defineEmits(["ok"]);

/** Show popup */
function show() {
  visible.value = true;
}

/** Import button actions */
function handleImportTable() {
  if (content.value === "") {
    proxy.$modal.msgError(td('sys.tool.genCreate.inputCreateStmt'));
    return;
  }
  createTable({ sql: content.value }).then(res => {
    proxy.$modal.msgSuccess(res.msg);
    if (res.code === 200) {
      visible.value = false;
      emit("ok");
    }
  });
}

defineExpose({
  show,
});
</script>
