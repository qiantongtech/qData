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
  <JdbcSourceForm
    ref="innerRef"
    :model-value="modelValue"
    :readonly="readonly"
    :upstream-fields="upstreamFields"
    :datasource-types="meta.source.datasourceTypes"
    @update:model-value="emit('update:modelValue', $event)"
    @schemaChange="emit('schemaChange', $event)"
  />
</template>

<script setup name="DorisSourceForm">
import { ref } from 'vue'

import JdbcSourceForm from '../shared/jdbcSourceForm.vue'
import meta from './meta.js'

defineProps({
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
})

const emit = defineEmits(['update:modelValue', 'schemaChange'])

const innerRef = ref(null)

async function validate() {
  return innerRef.value ? innerRef.value.validate() : false
}

function getData() {
  if (!innerRef.value) throw new Error('Doris 输入表单尚未就绪')
  return innerRef.value.getData()
}

defineExpose({ validate, getData })
</script>
