/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

import { editor, KeyCode, KeyMod } from "monaco-editor";
import { format } from "sql-formatter";
import { i18n } from "@/plugins/vueI18n";

const labels = {
  "shortcut.title": () => i18n.global.t('common.shortcut.title'),
  "shortcut.key.save": () => i18n.global.t('common.shortcut.save'),
  "shortcut.key.check": () => i18n.global.t('common.shortcut.check'),
  "shortcut.key.format": () => i18n.global.t('common.shortcut.format'),
  "shortcut.key.formatSelection": () => i18n.global.t('common.shortcut.formatSelection'),
  "shortcut.key.notes": () => i18n.global.t('common.shortcut.notes'),
  "shortcut.key.upperCase": () => i18n.global.t('common.shortcut.upperCase'),
  "shortcut.key.lowerCase": () => i18n.global.t('common.shortcut.lowerCase'),
  "shortcut.key.query": () => i18n.global.t('common.shortcut.query'),
};

/**
 * Get the tag value (call the function to get the translation string)
 */
function getLabel(key) {
  const labelFunc = labels[key];
  if (typeof labelFunc === 'function') {
    try {
      return labelFunc();
    } catch (e) {
      console.warn(`Failed to get label for key: ${key}`, e);
      return key;
    }
  }
  return labelFunc || key;
}

/**
 * Register editor shortcut keys
 */
function registerEditorKeyBinding(editorInstance, enableSqlFormat) {
  // Cancel
  editorInstance?.addCommand(KeyMod.CtrlCmd | KeyCode.KeyZ, () => {
    editorInstance?.trigger("anyString", "undo", "");
  });
  // restore
  editorInstance?.addCommand(KeyMod.CtrlCmd | KeyCode.KeyY, () => {
    editorInstance?.trigger("anyString", "redo", "");
  });
  if (!enableSqlFormat) return;
  // Format all
  editorInstance?.addCommand(KeyMod.Alt | KeyCode.Digit3, () => {
    editorInstance?.trigger("anyString", "editor.action.formatDocument", "");
    editorInstance?.setValue(format(editorInstance?.getValue()));
  });
  // Format selected
  editorInstance?.addCommand(KeyMod.Alt | KeyCode.Digit4, () => {
    editorInstance?.trigger("anyString", "editor.action.formatSelection", "");
    editorInstance?.setValue(format(editorInstance?.getValue()));
  });
}

/**
 * Register right-click menu & other functions
 */
function registerSqlFormatActions(editorInstance) {
  // Format all
  editorInstance?.addAction({
    id: "format",
    label: getLabel("shortcut.key.format"),
    keybindings: [KeyMod.CtrlCmd | KeyMod.Alt | KeyCode.KeyL],
    contextMenuGroupId: "custom",
    contextMenuOrder: 1.5,
    run: () => {
      editorInstance?.trigger("anyString", "editor.action.formatDocument", "");
      editorInstance?.setValue(format(editorInstance?.getValue(), { language: "spark" }));
    },
  });

  // Format selected
  editorInstance?.addAction({
    id: "formatSelection",
    label: getLabel("shortcut.key.formatSelection"),
    keybindings: [KeyMod.CtrlCmd | KeyCode.Digit4],
    contextMenuGroupId: "custom",
    contextMenuOrder: 1.6,
    run: () => {
      editorInstance?.trigger("anyString", "editor.action.formatSelection", "");
      editorInstance?.setValue(format(editorInstance?.getValue(), { language: "spark" }));
    },
  });
}

function registerEditorAction(editorInstance, enableQuery = true) {
  // Comment
  editorInstance?.addAction({
    id: "commentLine",
    label: getLabel("shortcut.key.notes"),
    keybindings: [KeyMod.CtrlCmd | KeyCode.Slash],
    contextMenuGroupId: "custom",
    contextMenuOrder: 1.7,
    run: () => {
      editorInstance?.trigger("anyString", "editor.action.commentLine", "");
    },
  });

  // uppercase
  editorInstance?.addAction({
    id: "upperCase",
    label: getLabel("shortcut.key.upperCase"),
    keybindings: [KeyMod.CtrlCmd | KeyCode.KeyU],
    contextMenuGroupId: "custom",
    contextMenuOrder: 1.8,
    run: () => {
      editorInstance?.trigger("anyString", "editor.action.transformToUppercase", "");
    },
  });

  // lowercase
  editorInstance?.addAction({
    id: "lowerCase",
    label: getLabel("shortcut.key.lowerCase"),
    keybindings: [KeyMod.CtrlCmd | KeyCode.KeyL],
    contextMenuGroupId: "custom",
    contextMenuOrder: 1.9,
    run: () => {
      editorInstance?.trigger("anyString", "editor.action.transformToLowercase", "");
    },
  });

  // Keep the query right-click menu (can be triggered by clicking), but do not register the shortcut keys
if (enableQuery) {
  editorInstance?.addAction({
    id: "query",
    label: getLabel("shortcut.key.query"),
    contextMenuGroupId: "custom",
    contextMenuOrder: 2.0,
    run: () => {
      const domNode = editorInstance.getDomNode();
      if (domNode) {
        const selection = editorInstance.getSelection();
        let selectedText = "";
        if (selection && !selection.isEmpty()) {
          selectedText = editorInstance.getModel().getValueInRange(selection);
        } else {
          selectedText = editorInstance.getValue();
        }

        const event = new CustomEvent("editor-query", {
          bubbles: true,
          detail: { value: selectedText },
        });
        domNode.dispatchEvent(event);
      } else {
        console.warn("Monaco editor DOM node not found; the query event cannot be triggered");
      }
    },
  });
}
}

/**
 * Register shortcut keys and right-click menu
 */
export function registerEditorKeyBindingAndAction(editorInstance, enableQuery = true, enableSqlFormat = true) {
  registerEditorKeyBinding(editorInstance, enableSqlFormat);
  if (enableSqlFormat) registerSqlFormatActions(editorInstance);
  registerEditorAction(editorInstance, enableQuery);
}
