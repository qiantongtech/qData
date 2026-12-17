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

<!-- 
  @component DiagnosisResultHeader
  @description 数据源诊断结果头部组件。用于展示数据源连接性测试或诊断的结果汇总，包括整体状态（通过、警告、错误、跳过）及具体统计数量。
-->
<template>
  <qt-guide-tip-panel type="primary" role="status" aria-live="polite">
    <template #title-append>
      <span class="header-title">诊断结果：</span>

      <div v-if="counts && counts.length > 0" class="counts">
        <template v-for="item in counts" :key="item.type">
          <div v-if="item.show" class="count-wrapper">
            <span class="count-label">{{ item.label }}</span>
            <span class="count-number" :class="item.type.toLowerCase()">{{
              item.count
            }}</span>
            <span class="count-unit">个{{ item.isLast ? "" : "，" }}</span>
          </div>
        </template>
      </div>
    </template>

    <!-- 整体状态 -->
    <template #append>
      <div class="overall-status-wrapper">
        <div
          v-if="overallStatus"
          :class="['value-tag', overallStatus.toLowerCase()]"
        >
          {{ getDiagnosisLabel }}
        </div>
        <span v-else class="status-empty">-</span>
      </div>
    </template>
  </qt-guide-tip-panel>
</template>

<script setup>
import { computed } from 'vue';

import iconPassSvg from "@/assets/modules/da/icons/datasource/success.svg";
import iconWarnSvg from "@/assets/modules/da/icons/datasource/warning.svg";
import iconFailSvg from "@/assets/modules/da/icons/datasource/error.svg";

const props = defineProps({
  overallTitle: {
    type: String,
    default: ''
  },
  overallStatus: {
    type: String,
    default: ''
  },
  counts: {
    type: Array,
    default: () => []
  }
});

const getDiagnosisDictOptions = computed(() => {
  return [
    { label: '通过', value: 'PASS', elTagType: 'success', elTagClass: 'pass', isSpan: true, icon: iconPassSvg },
    { label: '警告', value: 'WARN', elTagType: 'warning', elTagClass: 'warn', isSpan: true, icon: iconWarnSvg },
    { label: '错误', value: 'FAIL', elTagType: 'danger', elTagClass: 'fail', isSpan: true, icon: iconFailSvg },
    { label: '跳过', value: 'SKIPPED', elTagType: 'info', elTagClass: 'skipped', isSpan: true, icon: iconWarnSvg },
    { label: '诊断中', value: 'DIAGNOSING', elTagType: 'info', elTagClass: 'diagnosing', isSpan: true }
  ];
});

const getDiagnosisLabel = computed(() => {
  const option = getDiagnosisDictOptions.value.find(item => item.value === props.overallStatus);
  return option ? option.label : '';
});

</script>

<style lang="scss" scoped>
.header-title {
  color: var(--qt-text-regular);
  font-size: var(--qt-font-size-base);
  line-height: 20px;
}

.counts {
  display: inline-flex;
  align-items: center;
  margin-left: 10px;

  .count-wrapper {
    display: flex;
    align-items: center;
    margin-right: var(--qt-space-1);

    .count-label {
      color: var(--qt-text-regular);
      font-size: var(--qt-font-size-base);
      line-height: 20px;
    }

    .count-number {
      font-size: var(--qt-font-size-base);
      line-height: 20px;
      margin: 0 var(--qt-space-1);

      &.pass {
        color: var(--qt-status-success);
      }
      &.warn {
        color: var(--qt-status-warning);
      }
      &.fail {
        color: var(--qt-status-danger);
      }
      &.skipped {
        color: var(--qt-text-regular);
      }
    }

    .count-unit {
      color: var(--qt-text-regular);
      font-size: var(--qt-font-size-base);
      line-height: 20px;
    }
  }
}

.overall-status-wrapper {
  margin-left: var(--qt-space-5);
  display: flex;
  align-items: center;

  .status-empty {
    margin-left: 10px;
    font-size: var(--qt-font-size-base);
    color: var(--qt-text-regular);
  }

  .value-tag {
    width: 67px;
    height: 22px;
    display: flex;
    justify-content: center;
    align-items: center;
    font-family: PingFang SC;
    font-weight: var(--qt-font-weight-regular);
    font-size: 13px;
    color: var(--qt-text-inverse);
    border-radius: 10px 10px 10px 0;

    &.pass {
      background: #12b369;
    }

    &.warn {
      background: #ffbb00;
    }

    &.fail {
      background: #ff5353;
    }

    &.skipped {
      background: var(--qt-status-info);
    }

    &.diagnosing {
      background: #f0eef9;
      color: #8737a3;
    }
  }
}
</style>
