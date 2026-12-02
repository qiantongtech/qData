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
  <div ref="contentRef" class="markdown-view markdown-body">
    <!-- deep thinking   -->
    <div
      v-html="deepThinking"
      v-if="deepThinking !== ''"
      style="background-color: #ddd; padding: 5px; border-radius: 5px"
    ></div>
    <!-- Dialog output -->
    <div v-html="renderedMarkdown" ref="dialogue"></div>
    <!-- Article citation -->
    <div
      class="quote"
      v-if="documentIdList != null && documentIdList.length > 0"
    >
      <el-divider content-position="left">{{ t('components.markdownView.reference') }}</el-divider>
      <el-popover
        placement="top"
        :width="400"
        trigger="click"
        popper-class="popover"
        popper-style="padding: 0;border-radius: 4px"
      >
        <template #reference>
          <div
            class="content"
            ref="quoteRef"
            v-for="(item, index) in documentIdList"
            @click="showDetail(item, index)"
          >
            <img :src="getFileType(documentNameList[index])" />
            <span>{{ documentNameList[index] }}</span>
          </div>
        </template>
        <div class="title">
          <img :src="getFileType(title)" />
          <span>{{ title }}</span>
        </div>
        <div class="content-body">
          <div class="item" v-for="(item, index) in resourcesList">
            <div class="segment"># {{ item.segmentPosition }}</div>
            <div class="content">
              {{ item.content }}
            </div>
            <el-divider v-if="index + 1 < resourcesList.length" />
          </div>
        </div>
      </el-popover>
    </div>
  </div>
</template>

<script setup>
import { useClipboard } from "@vueuse/core";
import MarkdownIt from "markdown-it";
import "highlight.js/styles/xcode.min.css";
import "@/assets/images/ai/style/dify_table.css";
import hljs from "highlight.js";
import { renderContent, getFileFormat } from "@/utils/app/chat/chat.js";
import { listByMessage } from "@/api/ai/retriever/resources";
import word from "@/assets/images/ai/office/img-word.png";
import excel from "@/assets/images/ai/office/img-ecel.png";
import pdf from "@/assets/images/ai/office/img-pdf.png";
import ppt from "@/assets/images/ai/office/img-ppt.png";
import tet from "@/assets/images/ai/office/img-tet.png";

// Define component properties
const props = defineProps({
  messageId: {
    type: Number,
    required: false,
  },
  content: {
    type: String,
    required: true,
  },
  documentIdList: {
    type: Array,
    required: false,
    default: () => {
      return [];
    },
  },
  documentNameList: {
    type: Array,
    required: false,
    default: () => {
      return [];
    },
  },
});
const { proxy } = getCurrentInstance();
const router = useRouter();
const message = proxy.$modal; // Message pop-up window

const { copy } = useClipboard(); // Initialize copy to pasteboard
const title = ref("");
const resourcesList = ref([]);
const dialogue = ref();

const contentRef = ref();
const popoverRef = ref();
const quoteRef = ref();
const fileImg = {
  doc: word,
  docx: word,
  xlsx: excel,
  xls: excel,
  ppt: ppt,
  pptx: ppt,
  pdf: pdf,
  txt: tet,
};

const md = new MarkdownIt({
  html: true, // Allow parsing HTML (optional)
  highlight: function (str, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        const copyHtml = `<div id="copy" data-copy='${str}' style="position: absolute; right: 10px; top: 5px; color: #fff;cursor: pointer;">${t('components.markdownView.copy')}</div>`;
        return `<pre style="position: relative;">${copyHtml}<code class="hljs">${
          hljs.highlight(lang, str, true).value
        }</code></pre>`;
      } catch (__) {}
    }
    return ``;
  },
});

const showDetail = (id, index) => {
  title.value = props.documentNameList[index];
  listByMessage({
    messageId: props.messageId,
    qtDocumentId: id,
  }).then((response) => {
    resourcesList.value = response.data;
    unref(popoverRef).popperRef?.delayHide?.();
  });
};

const getFileType = (name) => {
  return fileImg[getFileFormat(name)];
};

/** Copy */
const copyContent = async () => {
  await copy(dialogue.value.textContent);
  message.msgSuccess(t('common.message.copySuccess'));
};

const deepThinking = computed(() => {
  const content = props.content;
  const startTag = "<think";
  const endTag = "</think>";
  const startIndex = content.indexOf(startTag);

  if (startIndex === -1) {
    return "";
  }

  const afterStart = content.substring(startIndex, content.length);
  const endIndex = afterStart.indexOf(endTag);
  let remainingContent = "";

  if (endIndex !== -1) {
    remainingContent = afterStart.substring(0, endIndex);
  } else {
    remainingContent = afterStart;
  }
  return (
    '<span style="font-size: 12px;">' + t('components.markdownView.thinking') + '</br></span>' + remainingContent
  );
});

/** render markdown */
const renderedMarkdown = computed(() => {
  const content = props.content;
  let remainingContent = renderContent(content);
  return md.render(remainingContent);
});

/** Initialization **/
onMounted(async () => {
  // Add copy listener
  contentRef.value.addEventListener("click", (e) => {
    if (e.target.id === "copy") {
      copy(e.target?.dataset?.copy);
      message.msgSuccess(t('common.message.copySuccess'));
    }
  });
});

defineExpose({ copyContent }); // Provide methods for parent to call
</script>

<style lang="scss" scoped>
// Introduce css

.markdown-view {
  font-family: PingFang SC;
  font-size: 0.95rem;
  font-weight: 400;
  line-height: 1.6rem;
  letter-spacing: 0em;
  text-align: left;
  color: #f0f0f6;
  max-width: 100%;

  pre {
    position: relative;
  }

  pre code.hljs {
    width: auto;
  }

  code.hljs {
    border-radius: 6px;
    padding-top: 20px;
    width: auto;
    @media screen and (min-width: 1536px) {
      width: 960px;
    }

    @media screen and (max-width: 1536px) and (min-width: 1024px) {
      width: calc(100vw - 400px - 64px - 32px * 2);
    }

    @media screen and (max-width: 1024px) and (min-width: 768px) {
      width: calc(100vw - 32px * 2);
    }

    @media screen and (max-width: 768px) {
      width: calc(100vw - 16px * 2);
    }
  }

  p,
  code.hljs {
    margin-bottom: 16px;
  }

  p {
    //margin-bottom: 1rem !important;
    margin: 0;
    margin-bottom: 3px;
  }

  /* General format for titles */
  h1,
  h2,
  h3,
  h4,
  h5,
  h6 {
    color: var(--color-G900);
    margin: 24px 0 8px;
    font-weight: 600;
  }

  h1 {
    font-size: 22px;
    line-height: 32px;
  }

  h2 {
    font-size: 20px;
    line-height: 30px;
  }

  h3 {
    font-size: 18px;
    line-height: 28px;
  }

  h4 {
    font-size: 16px;
    line-height: 26px;
  }

  h5 {
    font-size: 16px;
    line-height: 24px;
  }

  h6 {
    font-size: 16px;
    line-height: 24px;
  }

  /* List (ordered, unordered) */
  ul,
  ol {
    margin: 0 0 8px 0;
    padding: 0;
    font-size: 16px;
    line-height: 24px;
    color: #3b3e55; // var(--color-CG600);
  }

  li {
    margin: 4px 0 0 20px;
    margin-bottom: 1rem;
  }

  ol > li {
    list-style-type: decimal;
    margin-bottom: 1rem;
    // Expression, fix the problem of incomplete display of sequence numbers in ordered lists
    // &:nth-child(n + 10) {
    //     margin-left: 30px;
    // }

    // &:nth-child(n + 100) {
    //     margin-left: 30px;
    // }
  }

  ul > li {
    list-style-type: disc;
    font-size: 16px;
    line-height: 24px;
    margin-right: 11px;
    margin-bottom: 1rem;
    color: #3b3e55; // var(--color-G900);
  }

  ol ul,
  ol ul > li,
  ul ul,
  ul ul li {
    // list-style: circle;
    font-size: 16px;
    list-style: none;
    margin-left: 6px;
    margin-bottom: 1rem;
  }

  ul ul ul,
  ul ul ul li,
  ol ol,
  ol ol > li,
  ol ul ul,
  ol ul ul > li,
  ul ol,
  ul ol > li {
    list-style: square;
  }

  //  Quote
  .quote {
    :deep(.el-divider__text) {
      background-color: #f0f0f6;
      padding: 0 10px;
    }
    .content {
      display: inline-flex;
      align-items: center;
      background: #fff;
      width: auto;
      padding: 5px;
      border-radius: 5px;
      cursor: pointer;
      img {
        width: 20px;
        margin-right: 5px;
      }
    }
  }

  // Resource file
  :deep(.file-resources),
  :deep(.system-resources),
  :deep(.other-resources) {
    cursor: pointer;
    color: var(--el-color-primary);
    &:hover {
      text-decoration: underline;
    }
  }
}
.popover {
  .title {
    display: flex;
    align-items: center;
    background-color: rgb(249, 250, 251);
    padding: 12px 16px 8px 16px;
    border-top-left-radius: 4px;
    border-top-right-radius: 4px;
    img {
      width: 20px;
      margin-right: 5px;
    }
    span {
      --tw-text-opacity: 1;
      color: rgb(52 64 84 / var(--tw-text-opacity));
      font-weight: 500;
      text-overflow: ellipsis;
      overflow: hidden;
      white-space: nowrap;
    }
  }
  .content-body {
    padding: 8px 16px 8px 16px;
    --tw-bg-opacity: 1;
    background-color: rgb(255 255 255 / var(--tw-bg-opacity));
    border-radius: 4px;
    overflow-y: auto;
    max-height: 450px;
    .item {
      .segment {
        justify-content: space-between;
        align-items: center;
        display: inline-flex;
        border-width: 1px;
        --tw-border-opacity: 1;
        border-color: rgb(234 236 240 / var(--tw-border-opacity));
        border-radius: 6px;
        height: 20px;
        --tw-text-opacity: 1;
        color: rgb(102 112 133 / var(--tw-text-opacity));
        font-weight: 500;
        font-size: 11px;
        border-style: solid;
        padding: 5px;
        margin-bottom: 5px;
      }
      .content {
        --tw-text-opacity: 1;
        color: rgb(29 41 57 / var(--tw-text-opacity));
        font-size: 13px;
        overflow-wrap: break-word;
      }
    }
  }
}
</style>
