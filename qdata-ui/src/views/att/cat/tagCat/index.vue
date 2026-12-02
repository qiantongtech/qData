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
  <div class="app-container">
    <CatPage
      :list-func="listAttTagCat"
      :get-func="getAttTagCat"
      :del-func="delAttTagCat"
      :add-func="addAttTagCat"
      :update-func="updateAttTagCat"
      :name-label="td('att.common.tagCatName')"
      :title-base="td('att.common.tagCatName')"
      perm-base="att:tagCat"
    />
  </div>
</template>

<script setup name="TagCat">
import CatPage from "../components/CatPage.vue";
import {
  listAttTagCat,
  getAttTagCat,
  delAttTagCat,
  addAttTagCat,
  updateAttTagCat,
} from "@/api/att/cat/tagCat/tagCat";
import useDefaultLang from "@/composables/useDefaultLang";

const { td } = useDefaultLang();
</script>
