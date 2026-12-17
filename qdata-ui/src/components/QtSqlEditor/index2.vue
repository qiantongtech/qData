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

<script setup>
import { ref, computed, nextTick, watch } from "vue";

import Codemirror from "codemirror-editor-vue3";

// Introducing core styles and plug-ins
import "codemirror/lib/codemirror.css";
import "codemirror/theme/idea.css";

import "codemirror/mode/sql/sql.js";

import "codemirror/addon/hint/show-hint.css";

import "codemirror/addon/hint/show-hint";
import "codemirror/addon/hint/sql-hint";
import "codemirror/addon/display/placeholder.js";

// receive props
const props = defineProps({
  modelValue: {
    type: String,
    default: "",
  },
  readonly: {
    type: Boolean,
    default: false,
  },
  width: {
    type: String,
    default: "100%",
  },
  height: {
    type: String,
    default: "300px",
  },
  placeholder: {
    type: String,
    default: "select * FROM log_table where id>${id}",
  },
});

// launch event
const emit = defineEmits(["update:modelValue", "changeTextarea"]);

// local bind variable
const code = ref(props.modelValue);

// Monitor changes in the v-model value passed in from the outside and update the internal code
watch(
  () => props.modelValue,
  (val) => {
    if (val !== code.value) {
      code.value = val;
    }
  }
);

// Monitor changes in internal code and update v-model synchronously
watch(code, (val) => {
  emit("update:modelValue", val);
});

// Handling when code changes
const onInput = () => {
  emit("changeTextarea", code.value);
};

// Codemirror configuration items
const cmOptions = computed(() => ({
  mode: "text/x-sql",
  theme: "default",
  lineNumbers: true,
  lineWrapping: true,
  tabSize: 4,
  readOnly: props.readonly ? "nocursor" : false,
  placeholder: props.placeholder,
  hintOptions: {
    zindex: 9999,
    completeSingle: false,
    tables: {
      BPSuv: ["DocEntry", "Subject", "DocStatus", "Remarks"],
      BPSuvA: ["DocEntry", "LineNum", "Question", "QstType"],
      BPSuvB: ["DocEntry", "LineNum", "UserID", "UserName"],
    },
  },
}));

// Initialization prompt
const onReady = (editor) => {
  editor.on("inputRead", (cm, location) => {
    if (/[a-zA-Z]/.test(location.text[0])) {
      cm.showHint();
    }
  });
  nextTick(() => {
    editor.refresh();
  });
};

// Provide methods for parent components to call
const clear = () => {
  code.value = "";
  emit("changeTextarea", "");
};

defineExpose({ clear });
</script>

<style>
.CodeMirror-hints {
  z-index: 9999 !important;
  position: absolute !important;
}
</style>
