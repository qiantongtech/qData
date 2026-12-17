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
  <div class="basic-info">
    <qt-descriptions
      :column="2"
      :data="ruleDetail"
      :items="items"
      :border="true"
    />

    <!-- <div class="mt20" v-if="ruleDetail.intervalList && ruleDetail.intervalList.length">
      <div class="section-title mb15">Desensitization interval</div>
      <el-table :data="ruleDetail.intervalList" border stripe>
        <el-table-column label="interval number" prop="intervalNo" width="100" />
        <el-table-column label="start position" prop="startNum" />
        <el-table-column label="End position" prop="endNum" />
      </el-table>
    </div> -->
  </div>
</template>

<script setup name="DesensitizationRuleInfo">
import useDefaultLang from "@/composables/useDefaultLang"

import { computed } from "vue";

const { td } = useDefaultLang();
const { ruleDetail } = defineProps({
  ruleDetail: {
    type: Object,
    default: () => ({}),
  },
});

const items = computed(() => [
  { key: "createBy", label: td('common.texts.createdBy') },
  { key: "createTime", label: td('common.texts.createdTime'), type: "time" },
  { key: "updateBy", label: td('common.texts.updatedBy') },
  { key: "updateTime", label: td('common.texts.updatedTime'), type: "time" },
  { key: "remark", label: td('common.texts.remark'), span: 24 },
]);
</script>

<style scoped lang="scss">
.section-title {
  font-size: var(--qt-font-size-base);
  font-weight: var(--qt-font-weight-bold);
  color: #303133;
  position: relative;
  padding-left: 10px;
  &::before {
    content: "";
    position: absolute;
    left: 0;
    top: 50%;
    transform: translateY(-50%);
    width: 3px;
    height: 14px;
    background: #409eff;
  }
}
</style>

