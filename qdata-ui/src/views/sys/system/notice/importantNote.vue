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
    class="important-note-dialog"
    :title="td('sys.system.notice.platformName')"
    v-model="visible"
    @close="close"
    width="842px"
    :show-close="false"
    :close-on-click-modal="false"
    :append-to="$refs['app-container']"
    draggable
    destroy-on-close
  >
    <template #header>
      <div class="header-title">
        <div class="title-text">
          <img src="@/assets/modules/sys/images/notice/img-icon-ten.png" alt="" />
          <span>{{ td('sys.system.notice.platformName') }}</span>
        </div>
        <div class="close">
          <img src="@/assets/modules/sys/images/notice/action-close.png" alt="" @click="close" />
        </div>
      </div>
    </template>
    <div class="content">
      <div class="content-text" v-html="notice.noticeContentText"></div>
      <div class="content-line"></div>
      <div class="href" @click="openDocs">{{ td('sys.system.notice.getMoreInfo') }}</div>
    </div>
  </el-dialog>
</template>

<script setup name="ImportantNote">
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
const visible = ref(false);
const notice = ref({});

/** Show popup */
function show(row) {
  visible.value = true;
  notice.value = row;
}
function close() {
  visible.value = false;
  notice.value = {};
}
function openDocs() {
  window.open("https://qdata.qiantong.tech", "_blank");
}

defineExpose({
  show,
});
</script>

<style lang="scss">
.important-note-dialog {
  padding: 0;
  border-radius: var(--qt-radius-medium);
  margin: auto;
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  height: fit-content;
  &:not(.is-fullscreen){
    margin: auto !important;
  }
  .el-dialog__header {
    padding: 0;
  }
  .header-title {
    height: 50px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: url("@/assets/modules/sys/images/notice/bg-head.png") no-repeat;
    background-size: 100% 100%;
    color: var(--qt-text-inverse);
    padding: 0 24px 0 35px;
    .title-text {
      display: flex;
      align-items: center;
      img {
        width: 40px;
        margin-right: var(--qt-space-3);
      }
      span {
        font-family: PingFang SC;
        font-weight: 800;
        font-size: 20px;
      }
    }
    .close {
      img {
        cursor: pointer;
        width: 18px;
      }
    }
  }
  .content {
    padding: 30px;
    p {
      margin: 10px 0 10px;
    }
    .content-text {
      min-height: 250px;
      max-height: 500px;
      overflow-y: auto;
      &::-webkit-scrollbar {
        width: 4px;
      }
    }
    .content-line {
      height: 1px;
      background: #eeeff0;
      margin: var(--qt-space-4) 0;
    }
    .href {
      cursor: pointer;
      font-family: Microsoft YaHei;
      font-size: var(--qt-font-size-base);
      color: #108ee9;
      &:hover {
        color: var(--qt-primary);
      }
    }
  }
}
</style>
