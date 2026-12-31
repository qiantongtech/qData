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
  <div class="container console">
    <CodeShow
      v-model="currCode.log"
      enableMiniMap
      enableAutoScroll
      :language="language"
      :config="codeConfig"
      v-if="currCode.log"
    />
  </div>
</template>
<script setup name="">
import CodeShow from "@/components/QtSqlEditor/editorShow/index.vue";
defineProps({ language: { type: String, default: "javalog" } });
const currCode = ref({
  log: "",
});
const codeConfig = {
  readOnly: true,
  domReadOnly: true,
  renderLineHighlight: "none",
  occurrencesHighlight: false,
  selectionHighlight: false,
  matchBrackets: "never",
  cursorStyle: "line-thin",
  cursorBlinking: "solid",
  hideCursorInOverviewRuler: true,
  overviewRulerLanes: 0,
};
const updateLog = (newLog) => {
  currCode.value.log = newLog || "";
};
defineExpose({ updateLog });
</script>
<style lang="scss" scoped>
.console {
  display: flex;
  flex-direction: column;
  height: 50vh;

  .container-content {
    flex: 1;
    overflow: hidden;

    .console-view {
      width: 100%;
      height: 100%;
      display: flex;

      .codeEdit {
        flex: 1;
        position: relative;

        .read-json-editor {
          width: 100%;
          height: 100%;

          :deep(.monaco-scrollable-element > .scrollbar > .slider) {
            background: var(--el-color-primary) !important;
          }
        }
      }
    }
  }
}
</style>
