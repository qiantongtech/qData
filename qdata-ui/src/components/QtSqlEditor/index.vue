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
  <div class="sql-editor-wrapper">
    <textarea ref="mycode" class="codesql" :value="value" />
  </div>
</template>


<script>
import "codemirror/lib/codemirror.css";
import "codemirror/theme/blackboard.css";
import "codemirror/addon/hint/show-hint.css";
import CodeMirror from "codemirror/lib/codemirror";

// 导入所需的附加功能和模式
import "codemirror/addon/edit/matchbrackets";
import "codemirror/addon/selection/active-line";
import "codemirror/mode/sql/sql";
import "codemirror/addon/hint/show-hint";
import "codemirror/addon/hint/sql-hint";
import "codemirror/addon/display/placeholder";

// 如果需要引入样式文件（例如主题），也可以用同样的方式：
import "codemirror/lib/codemirror.css";
import "codemirror/addon/hint/show-hint.css";

import { format } from "sql-formatter";
import { markRaw } from "vue";

export default {
  name: "SqlEditor",
  props: {
    value: {
      type: String,
      default: "",
    },
    sqlStyle: {
      type: String,
      default: "default",
    },
    readOnly: {
      type: [Boolean, String],
    },
    theme: {
      type: String,
      default: "blackboard",
    },
    placeholder: {
      type: String,
      default: "",
    },
  },
  data() {
    return {
      // editor: null, // 不放在 data 中，避免 Vue 3 的 Proxy 深度代理破坏 CodeMirror 的内部状态导致无法选中文本
    };
  },
  computed: {
    // newVal() {
    //     if (this.editor) {
    //         return this.editor.getValue()
    //     }
    // }
  },
  watch: {
    value(newVal) {
      if (this.editor && newVal !== this.editor.getValue()) {
        this.editor.setValue(newVal || "");
      }
    },
    placeholder(newVal) {
      if (this.editor) {
        this.editor.setOption("placeholder", newVal);
      }
    },
  },
  //设置失焦后自动执行 this.$emit('changeTextarea', this.editor.getValue())

  mounted() {
    const mime = "text/x-mariadb";
    const editorInstance = CodeMirror.fromTextArea(this.$refs.mycode, {
      value: this.value,
      placeholder: this.placeholder,
      mode: mime, // 选择对应代码编辑器的语言，我这边选的是数据库，根据个人情况自行设置即可
      indentWithTabs: true,
      smartIndent: true,
      lineNumbers: true,
      matchBrackets: true,
      cursorHeight: 1,
      lineWrapping: true,
      readOnly: this.readOnly,
      theme: this.theme,
      autofocus: true,
      extraKeys: { Ctrl: "autocomplete" }, // 自定义快捷键
      hintOptions: {
        // 自定义提示选项
        completeSingle: false,
      },
    });
    
    // 使用 markRaw 标记，防止 CodeMirror 实例被 Vue3 深度代理
    this.editor = markRaw(editorInstance);

    // 代码自动提示功能，记住使用cursorActivity事件不要使用change事件，这是一个坑，那样页面直接会卡死
    // this.editor.on('inputRead', () => {
    //     this.editor.showHint()
    // })
    // 监听 change 事件
    this.editor.on("change", () => {
      this.$emit("changeTextarea", this.editor.getValue());
    });
    // 监听 blur 事件
    this.editor.on("blur", () => {
      this.$emit("changeTextarea", this.editor.getValue());
    });

    // 延迟刷新，解决在弹窗或隐藏元素中初始化时，行号和内容显示不全/重叠的问题
    setTimeout(() => {
      if (this.editor) {
        this.editor.refresh();
      }
    }, 100);

    // 在 v-show 隐藏面板里初始化时 CodeMirror 测不到尺寸, 已有内容不会绘制;
    // 容器拿到尺寸(面板显示/窗口缩放)后刷新一次, 回显的 SQL 才能直接可见而不必先点进去
    this.resizeObserver = new ResizeObserver(() => {
      if (this.editor) this.editor.refresh();
    });
    this.resizeObserver.observe(this.$el);
  },
  beforeUnmount() {
    if (this.resizeObserver) {
      this.resizeObserver.disconnect();
      this.resizeObserver = null;
    }
  },
  methods: {
    refresh() {
      if (this.editor) {
        this.editor.refresh();
      }
    },
    insertText(text) {
       if (this.editor) {
         const doc = this.editor.getDoc();
         const cursor = doc.getCursor();
         doc.replaceRange(text, cursor);
         this.editor.focus();
         // 手动触发 change 以更新父组件
         this.$emit("changeTextarea", this.editor.getValue());
       }
     },
     format() {
      if (this.editor) {
        try {
          const formatted = format(this.editor.getValue(), {
            language: "mysql",
            uppercase: true,
          });
          this.editor.setValue(formatted);
          this.$emit("changeTextarea", formatted);
        } catch (e) {
          console.error("SQL format error:", e);
        }
      }
    },
  },
};
</script>

<style lang="scss" scoped>
.sql-editor-wrapper {
  width: 100%;
  height: 100%;

  :deep(.CodeMirror) {
    height: 100%;
    border: 1px solid var(--qt-border-color);
    font-size: 13px;
    // 屏蔽 el-form-item__content 默认 40px 行高的继承, 与系统编辑器(13px 字号/16px 行高)一致
    line-height: 16px;
  }
}

// 这句为了解决匹配框显示有问题而加
.CodeMirror-hints {
  z-index: 9999 !important;
}

:deep(.CodeMirror-placeholder) {
  color: #999 !important;
}
</style>
