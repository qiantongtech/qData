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

<!-- Allow a new conversation to be created in the message area when no chat conversation exists -->
<template>
  <div class="new-chat">
    <div class="box-center">
      <div class="tip">{{ td('ai.chat.startConversation') }}</div>
      <div class="btns">
        <el-button type="primary" round @click="handlerNewChat">{{ td('ai.chat.newConversation') }}</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang";
const { td } = useDefaultLang();

const emits = defineEmits(["onNewConversation"]);

/** Create a new conversation chat conversation */
const handlerNewChat = () => {
  emits("onNewConversation");
};
</script>

<style scoped lang="scss">
.new-chat {
  display: flex;
  flex-direction: row;
  justify-content: center;
  width: 100%;
  height: 100%;

  .box-center {
    display: flex;
    flex-direction: column;
    justify-content: center;

    .tip {
      font-size: var(--qt-font-size-base);
      color: #858585;
    }

    .btns {
      display: flex;
      flex-direction: row;
      justify-content: center;
      margin-top: var(--qt-space-5);
    }
  }
}
</style>
