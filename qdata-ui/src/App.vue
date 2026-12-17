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
  <!-- Page content -->
  <el-watermark
    v-if="watermarkText"
    :font="config.font"
    :content="watermarkText"
    :gap="[200, 200]"
    style="width: 100%; height: 100%; position: ''"
  >
    <router-view />
  </el-watermark>
  <router-view v-else />
</template>

<script setup>
import useSettingsStore from "@/store/system/settings";
import { handleThemeStyle } from "@/utils/theme";

import { useRoute } from "vue-router"; // Introduce useRoute hook
import useUserStore from "@/store/system/user";
import defaultSettings from '@/settings'
import {i18n} from '@/plugins/vueI18n'
import { printConsoleBanner } from '@/utils/consoleBanner'
// import useAppStore from "@/store/system/app";
// const appStore = useAppStore();
const userStore = useUserStore();
// import { alertEffects } from "element-plus";
// Use the useRoute hook to get the current route object
const route = useRoute();
// const storedUser = useUserStore();
;
const title = () => i18n.global.t('common.html.appTitle') || defaultSettings.title;
document.title = title();
const whiteList = ["/login", "/register", "/sso/login", "/sso",];
// Calculate the watermark text and dynamically obtain the name of the current route
const watermarkText = computed(() => {
  if (localStorage.getItem("username")) {
    if (route.path != "/login" && route.path != "/sso/login") {
      return localStorage.getItem("username") || "Default Watermark"; //Watermark assignment is required and does not need to be empty.
    } else {
      return "";
    }
  }
});
const config = reactive({
  content: "Element Plus",
  font: {
    fontSize: 16,
    color: "rgba(0, 0, 0, 0.15)",
  },
});
onMounted(() => {
  nextTick(() => {
    // Initialize theme style
    handleThemeStyle(useSettingsStore().theme);
    printConsoleBanner();
  });
});
</script>
