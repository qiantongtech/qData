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
  <Codemirror
    v-model:value="code"
    :options="cmOptions"
    ref="editor"
    :readonly="readonly"
    :height="height"
    :width="width"
    @ready="onReady"
    @blur="onInput"
  />
</template>

<script setup name="QtShellEditor">
import { ref, computed, nextTick } from "vue";

import Codemirror from "codemirror-editor-vue3";
// Import css files
import "codemirror/lib/codemirror.css";
// Introduce the topic
import "codemirror/theme/idea.css";
// Introduce language mode
import "codemirror/mode/shell/shell.js";
// Code prompt function
import "codemirror/addon/hint/show-hint.css";

import "codemirror/addon/hint/show-hint";
import "codemirror/addon/hint/anyword-hint";
import "codemirror/addon/display/placeholder.js";
// Define props
const props = defineProps({
  readonly: {
    type: Boolean,
    default: false, // The default is false, indicating editable
  },
  width: {
    type: String,
    default: "100%", // Default width is 100%
  },
  height: {
    type: String,
    default: "300px",
  },
  placeholder: {
    type: String,
    default: "",
  },
});

// Define reactive variables
const code = ref("");

// Calculated property dynamic setting `readOnly`
const cmOptions = computed(() => ({
  mode: "shell", // Language and Grammar Patterns
  theme: "default", // Topic
  lineNumbers: true, // Show line number
  lineWrapping: true, // soft line break
  tabSize: 4, // tab width
  readOnly: props.readonly ? "nocursor" : false, // read-only mode
  placeholder: props.placeholder,
  hintOptions: {
    zindex: 9999, // Make sure it's high enough
    completeSingle: false, // Avoid autofill
    tables: {
      BPSuv: ["DocEntry", "Subject", "DocStatus", "Remarks"],
      BPSuvA: ["DocEntry", "LineNum", "Question", "QstType"],
      BPSuvB: ["DocEntry", "LineNum", "UserID", "UserName"],
    },
  },
}));
const emit = defineEmits(["changeTextarea"]);
const onInput = () => {
  code.value;
  emit("changeTextarea", code.value); // Manually update the value of the parent component
};
// Bind events during initialization
const onReady = (editor) => {
  editor.on("inputRead", (cm, location) => {
    if (/[a-zA-Z]/.test(location.text[0])) {
      cm.showHint();
    }
  });
  nextTick(() => {
    editor.refresh(); // Make sure that CodeMirror refreshes the size correctly after the pop-up window is opened.
  });
};
const clear = () => {
  code.value = "";
  emit("changeTextarea", ""); // Notify parent component synchronously
};
defineExpose({ clear });
</script>

<style>
.CodeMirror-hints {
  z-index: 9999 !important; /* Make sure it's high enough to avoid being obscured */
  position: absolute !important;
}
</style>
