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
  <el-form class="column-form mt15" label-width="100px">
    <div class="h2-titles row-full">
      数据链路
      <span class="form-item-description">
        数据来源与数据目标已在任务创建时确定，当前页面不可修改。
      </span>
    </div>
    <el-form-item label="数据来源" required>
      <el-select
        class="form-item-fill"
        :model-value="source.label"
        disabled
        placeholder="请选择"
      >
        <template #prefix>
          <img
            v-if="source.icon"
            :src="source.icon"
            alt=""
            class="option-icon"
          />
        </template>
      </el-select>
    </el-form-item>
    <el-form-item label="数据目标" required>
      <el-select
        class="form-item-fill"
        :model-value="sink.label"
        disabled
        placeholder="请选择"
      >
        <template #prefix>
          <img v-if="sink.icon" :src="sink.icon" alt="" class="option-icon" />
        </template>
      </el-select>
    </el-form-item>
  </el-form>
</template>

<script setup name="TaskDataLink">
import { computed } from "vue";

import { getDatasourceIcon, getDatasourceTypeLabel } from "@/utils/datasource";

/**
 * 数据链路: 只读展示两端数据源类型, 名称与图标取自平台数据源配置
 * @props sourceType 输入端数据源类型标识
 * @props sinkType 输出端数据源类型标识
 * @props syncMode 同步方式文案(保留兼容旧调用, 当前不在页面展示)
 */
const props = defineProps({
  sourceType: { type: String, default: "" },
  sinkType: { type: String, default: "" },
  syncMode: { type: String, default: "实时同步" },
});

/**
 * 取一端的展示数据
 * @param {String} type 数据源类型标识
 * @returns {Object} { label, icon }
 */
function describe(type) {
  return {
    label: type ? getDatasourceTypeLabel(type) : "未选择",
    icon: getDatasourceIcon(type),
  };
}

const source = computed(() => describe(props.sourceType));
const sink = computed(() => describe(props.sinkType));
</script>

<style lang="scss" scoped>
/* 图标复用全局 .option-icon (qdata.scss): 20px, margin-right 8px, 与系统一致 */
</style>
