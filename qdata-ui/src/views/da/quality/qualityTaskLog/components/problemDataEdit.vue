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
      v-model="visible"
      :title="td('da.qualityTaskLog.problemDataEdit.title')"
      class="medium-dialog"
      @close="handleClose"
      destroy-on-close
    >
        <el-form :model="formData" label-width="240px" :label-position="labelPosition">
            <el-form-item
              v-for="item in parsedFields"
              :key="item.name"
              :label="item.name"
              :label-position="labelPosition"
            >
                <el-input v-model="formData[item.name]" :disabled="!item.editable" />
            </el-form-item>
        </el-form>

        <template #footer>
            <el-button @click="handleClose">{{ td('common.button.close') }}</el-button>
            <el-button type="primary" @click="handleok">{{ td('common.button.save') }}</el-button>
        </template>
    </el-dialog>
</template>

<script setup>
import useDefaultLang from "@/composables/useDefaultLang"

import { ref, defineExpose, defineEmits } from 'vue'

const { td } = useDefaultLang();
const emit = defineEmits(['ok'])

const visible = ref(false)
const detailData = ref(null)
const parsedFields = ref([])
const formData = ref({})

function open(data, value, columnName) {
    detailData.value = data
    visible.value = true

    try {
        const json = JSON.parse(data.dataJsonStr || '{}')
        console.log("🚀 ~ open ~ json:", json)

        const labelMap = (value && Array.isArray(value.evaColumns))
            ? value.evaColumns.reduce((map, col) => {
                map[col.name.toLowerCase()] = col.label || col.name
                return map
            }, {})
            : {}

        const editableFields = columnName
            ? columnName.split(',').map(n => n.trim().toLowerCase())
            : []

        formData.value = {}
        parsedFields.value = Object.entries(json).map(([key, val]) => {
            const lowerKey = key.toLowerCase()
            const label = labelMap[lowerKey] || key

            formData.value[label] = val

            const isEditable = editableFields.includes(lowerKey)

            return {
                label: key,
                name: label,
                value: val,
                editable: isEditable,
            }
        })
    } catch (e) {
        parsedFields.value = []
        formData.value = {}
    }
}

function handleClose() {
    visible.value = false
    detailData.value = null
    parsedFields.value = []
    formData.value = {}
}

function handleok() {
    const originalJson = JSON.parse(detailData.value?.dataJsonStr || '{}')
    const keyWordData = {}

    for (const field of parsedFields.value) {
        if (!field.editable) continue

        const label = field.name   // Chinese display name
        const newValue = formData.value[label]
        const originKey = Object.keys(originalJson).find(
            k => k.toLowerCase() === field.label.toLowerCase()
        )
        const oldValue = originalJson[originKey]

        // Use field.label as key
        if (newValue != oldValue) {
            keyWordData[field.label] = newValue
        }
    }

    if (Object.keys(keyWordData).length === 0) {
        ElMessage.warning(td('da.qualityTaskLog.problemDataEdit.noChanges'))
        return
    }

    // Final formData converted to label-key object
    const result = Object.entries(formData.value).reduce((acc, [key, val]) => {
        const field = parsedFields.value.find(f => f.name === key)
        if (field) {
            acc[field.label] = val
        }
        return acc
    }, {})

    emit('ok', { ...result }, detailData.value, keyWordData)
    console.log("🚀 ~ handleok ~ result:", result)
    console.log("🚀 ~ handleok ~ keyWordData:", keyWordData)
    handleClose()
}

defineExpose({
    open,
    close: handleClose,
})
</script>

<style scoped lang="scss">
.el-form-item {
    margin-bottom: var(--qt-space-5);
}
</style>
