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
  <div ref="monacoDom" class="read-json-editor monaco-editor-container"></div>
</template>

<script setup>
import beautify from "js-beautify";
import * as monaco from "monaco-editor";
// flinksql syntax
import { FlinkSQLLanguage } from "../languages/flinksql/index";
import { LogLanguage } from "../languages/javalog/index";

const props = defineProps({
  // Binding value
  modelValue: {
    type: String,
    default: "",
  },
  // read only
  readOnly: {
    type: Boolean,
    default: true,
  },
  // Configuration
  config: {
    type: Object,
    default() {
      return {};
    },
  },
  // Language
  language: {
    type: String,
    default: "sql",
  },
  // Enable suggestions
  enableSuggestions: {
    type: Boolean,
    default: true,
  },
  // Enable suggestion preview
  enableSuggestionPreview: {
    type: Boolean,
    default: true,
  },
  autoWrap: {
    type: String,
    default: "on",
  },
  lineNumbers: {
    type: String,
    default: "off",
  },
  enableAutoScroll: {
    type: Boolean,
    default: false,
  },
  enableMiniMap: {
    type: Boolean,
    default: false,
  },
});
const emits = defineEmits(["update:modelValue", "change", "ready"]);
const monacoDom = ref(null);
let monacoInstance = null;

watch(
  () => props.modelValue,
  (newValue) => {
    const value = monacoInstance?.getValue();
    if (newValue !== value) {
      monacoInstance?.setValue(props.modelValue);
    }
  }
);
watch(
  () => props.readOnly,
  (readOnly) => {
    monacoInstance?.updateOptions({
      readOnly,
    });
  }
);
watch(
  () => props.autoWrap,
  (wordWrap) => {
    monacoInstance?.updateOptions({ wordWrap });
  }
);
watch(
  () => props.language,
  (language) => {
    const model = monacoInstance?.getModel();
    if (model) monaco.editor.setModelLanguage(model, language);
  }
);
const defaultConfig = {
  renderSideBySide: false, //  side by side
  autoIndent: "none", //  auto indent
  fontSize: 14, //  font size
  automaticLayout: true, //  auto layout
  scrollBeyondLastLine: false, //is scroll beyond the last line
  autoDetectHighContrast: true, // auto detect high contrast
};
onMounted(() => {
  monaco.languages.json.jsonDefaults.setDiagnosticsOptions({
    allowComments: true,
    validate: true,
    trailingCommas: "ignore",
    schemaValidation: "warning",
  });
  monaco.languages.json.jsonDefaults.setModeConfiguration({
    completionItems: false,
    tokens: true,
    colors: true,
    foldingRanges: true,
    diagnostics: true,
  });
  monacoInstance = monaco.editor.create(monacoDom.value, {
    ...defaultConfig,
    // scrollBeyondLastLine: props.enableAutoScroll,//Invalid
    readOnly: props.readOnly,
    glyphMargin: false,
    wordWrap: props.autoWrap,
    autoDetectHighContrast: true,
    selectOnLineNumbers: true,
    fixedOverflowWidgets: true,
    autoClosingDelete: "always",
    lineNumbers: props.lineNumbers,
    minimap: {
      enabled: false, // Whether to open the small code window on the right
    },
    // console
    scrollbar: {
      // Subtle shadows to the left & top. Defaults to true.
      useShadows: false,

      // Render vertical arrows. Defaults to false.
      // verticalHasArrows: true,
      // Render horizontal arrows. Defaults to false.
      // horizontalHasArrows: true,

      // Render vertical scrollbar.
      // Accepted values: 'auto', 'visible', 'hidden'.
      // Defaults to 'auto'
      vertical: "visible",
      // Render horizontal scrollbar.
      // Accepted values: 'auto', 'visible', 'hidden'.
      // Defaults to 'auto'
      horizontal: "visible",
      verticalScrollbarSize: 8,
      horizontalScrollbarSize: 8,
      arrowSize: 30,
    },
    value: props.modelValue,
    language: props.language,
    ...props.config,
  });
  // Register javalog language
  FlinkSQLLanguage(monaco.languages, monaco.editor, true);
  LogLanguage(monaco.languages);
  // Register theme color
  convertCodeEditTheme(monaco.editor);
  monaco.editor.setTheme("light");

  monacoInstance.onDidChangeModelContent(() => {
    emits("update:modelValue", monacoInstance?.getValue());
    emits("change", monacoInstance?.getValue());
    if (props.enableAutoScroll) {
      const lineCount = monacoInstance.getModel()?.getLineCount();
      if (lineCount > 20) {
        monacoInstance.revealLine(lineCount);
      } else {
        monacoInstance.revealLine(1);
      }
    }
  });
  emits("ready", monacoInstance, monaco);
});
onActivated(() => {
  monacoInstance?.focus();
});
onBeforeUnmount(() => {
  monacoInstance?.dispose();
});
const format = () => {
  const formatter = ["xml", "html"].includes(props.language) ? beautify.html : beautify;
  const formatStr = formatter(props.modelValue, { indent_size: 4 });
  monacoInstance?.setValue(formatStr);
};
const focus = () => {
  monacoInstance?.focus();
};
const CODE_EDIT_THEME = {
  LIGHT: "light",
  DARK: "vs-dark",
};
function convertCodeEditTheme(editorInstance) {
  if (!editorInstance) {
    // eslint-disable-next-line no-param-reassign
    editorInstance = editor;
  }
  if (editorInstance === undefined) {
    return CODE_EDIT_THEME.LIGHT;
  } else {
    /**
     * Define bright colors, cover vs themes, and add expansion rules
     */
    editorInstance?.defineTheme?.(CODE_EDIT_THEME.LIGHT, {
      base: "vs", // Specify the base theme, optional values: 'vs', 'vs-dark', 'hc-black', base theme
      inherit: true, // Whether to inherit theme configuration
      rules: [
        // Note that the default is not modified because it inherits the parent theme and only adds your own defined ones. Otherwise, the default ones will be overwritten, resulting in inconsistent editor styles.
        { token: "custom-info", foreground: "#808080" },
        { token: "custom-thread", foreground: "#9fa19f" },
        { token: "custom-class", foreground: "#1060d9" },
        { token: "custom-error", foreground: "#ff0000", fontStyle: "bold" },
        { token: "custom-warning", foreground: "#FFA500", fontStyle: "bold" },
        { token: "custom-date", foreground: "#008800" },
        { token: "custom-process", foreground: "#07f313" },
      ],
      colors: {
        "editor.background": "#fcfcfc",
        "minimap.selectionHighlight": "#FFFFFF",
      },
      encodedTokensColors: [],
    });

    /**
     * Define dark color, cover vs-dark theme, add extension rules
     */
    editorInstance?.defineTheme?.(CODE_EDIT_THEME.DARK, {
      base: "vs-dark", // Specify the base theme, optional values: 'vs', 'vs-dark', 'hc-black', base theme
      inherit: true, // Whether to inherit theme configuration
      rules: [
        // Note that the default is not modified because it inherits the parent theme and only adds your own defined ones. Otherwise, the default ones will be overwritten, resulting in inconsistent editor styles.
        { token: "custom-info", foreground: "#008800" },
        { token: "custom-thread", foreground: "#9fa19f" },
        { token: "custom-class", foreground: "#1060d9" },
        { token: "custom-error", foreground: "#ff0000", fontStyle: "bold" },
        { token: "custom-warning", foreground: "#FFA500", fontStyle: "bold" },
        { token: "custom-date", foreground: "#008800" },
        { token: "custom-process", foreground: "#07f313" },
      ],
      colors: {},
      encodedTokensColors: [],
    });
  }

  // const theme = getLocalTheme();
  // switch (theme) {
  //   case THEME.dark:
  //     return CODE_EDIT_THEME.DARK;
  //   case THEME.light:
  //     return CODE_EDIT_THEME.LIGHT;
  //   default:
  //     return CODE_EDIT_THEME.LIGHT;
  // }
  return CODE_EDIT_THEME.LIGHT;
}
defineExpose({
  format,
  focus,
});
</script>

<style lang="scss" scoped>
.read-json-editor {
  width: 100%;
  height: 100%;
  background-color: #FCFCFC;

  :deep(.monaco-scrollable-element > .scrollbar > .slider) {
    background: var(--el-color-primary) !important;
  }
}
</style>
