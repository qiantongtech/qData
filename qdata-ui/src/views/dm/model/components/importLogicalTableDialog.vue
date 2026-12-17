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
    v-model="state.visible"
    :title="state.title"
    width="1000px"
    draggable
    destroy-on-close
    @close="closeDialog"
  >
    <qt-guide-tip-panel
      title="可从已有逻辑表中批量选择字段，引入到当前模型中作为初始字段。引入后可继续补充字段名称、类型、标准数据元等及其他属性配置，已引入字段不会自动同步来源表后续变更。"
      type="hint"
      allow-wrap
      class="mb15"
    />

    <div class="form-container">
      <el-form ref="formRef" :model="state" :rules="rules" label-width="100px">
        <el-form-item label="来源逻辑表" prop="selectedModelId">
          <el-select
            v-model="state.selectedModelId"
            placeholder="请选择来源逻辑表"
            filterable
            remote
            :remote-method="fetchModelList"
            :loading="state.modelLoading"
            @change="handleModelChange"
            style="width: 100%"
          >
            <el-option
              v-for="item in state.modelList"
              :key="item.id"
              :label="item.modelName + (item.modelComment ? `(${item.modelComment})` : '')"
              :value="item.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="字段选择" prop="selectedColumns">
          <div class="transfer-container" v-loading="state.loading" style="width: 100%">
            <el-transfer
              v-model="state.selectedColumns"
              :data="state.columnList"
              filterable
              :filter-method="onFilterTransfer"
              filter-placeholder="请输入字段中文，英文名称"
              :titles="['来源字段', '已选字段']"
              :props="{
                key: 'id',
                label: 'label'
              }"
            >
              <template #default="{ option }">
                <span :title="option.label">{{ option.label }}</span>
              </template>
            </el-transfer>
          </div>
        </el-form-item>
      </el-form>
    </div>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup name="ImportLogicalTableDialog">
import { reactive, ref } from 'vue'
import { listDmModel } from '@/api/dm/model/model'
import { listModelColumn } from '@/api/dm/model/column'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['success'])

const formRef = ref(null)
const rules = reactive({
  selectedModelId: [{ required: true, message: '请选择来源逻辑表', trigger: 'submit' }],
  selectedColumns: [{ type: 'array', required: true, message: '请至少选择一个字段', trigger: 'submit' }]
})

const state = reactive({
  visible: false,
  title: '从来源逻辑表引入',
  loading: false,
  modelLoading: false,
  selectedModelId: null,
  modelList: [],
  columnList: [],
  selectedColumns: [],
  currentModelId: null
})

const open = async (config) => {
  Object.assign(state, {
    visible: true,
    title: config?.title || '从来源逻辑表引入',
    loading: false,
    modelLoading: false,
    selectedModelId: null,
    columnList: [],
    selectedColumns: [],
    currentModelId: config?.id || null
  })
  
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  
  await fetchModelList()
}

const fetchModelList = async (query = '') => {
  state.modelLoading = true
  try {
    const params = { pageNum: 1, pageSize: 20, keywords: query }
    if (state.currentModelId) {
      params.id = state.currentModelId
    }
    const res = await listDmModel(params)
    state.modelList = res.rows || res.data?.rows || res.data || []
  } catch (error) {
    console.error('获取来源逻辑表列表失败:', error)
  } finally {
    state.modelLoading = false
  }
}

const handleModelChange = async (val) => {
  state.selectedColumns = []
  if (!val) {
    state.columnList = []
    return
  }
  
  state.loading = true
  try {
    const res = await listModelColumn({ modelId: val, pageNum: 1, pageSize: 1000 })
    const rows = res.rows || res.data?.rows || res.data || []
    state.columnList = rows.map(item => ({
      ...item,
      label: item.engName + (item.cnName ? `(${item.cnName})` : '')
    }))
  } catch (error) {
    console.error('获取字段列表失败:', error)
  } finally {
    state.loading = false
  }
}

const onFilterTransfer = (query, item) => {
  if (!query) return true
  return item.label.toLowerCase().includes(query.toLowerCase())
}

const closeDialog = () => {
  state.visible = false
  reset()
}

const reset = () => {
  state.selectedModelId = null
  state.columnList = []
  state.selectedColumns = []
  state.currentModelId = null
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const handleConfirm = () => {
  if (!formRef.value) return
  formRef.value.validate((valid) => {
    if (valid) {
      const selectedData = state.columnList
        .filter(item => state.selectedColumns.includes(item.id))
        .map(item => {
          // 剔除不需要的字段
          const {
            sortOrder,
            validFlag,
            delFlag,
            createBy,
            creatorId,
            createTime,
            updateBy,
            updaterId,
            updateTime,
            id,
            version,
            label,
            ...rest
          } = item
          return rest
        })
      emit('success', selectedData)
      closeDialog()
    }
  })
}

defineExpose({ open })
</script>

<style lang="scss" scoped>

.transfer-container {
  display: flex;
  justify-content: center;
  :deep(.el-transfer) {
    --el-transfer-panel-width: 350px;
    --el-transfer-panel-body-height: 400px;
    width: 100%;
    display: flex;
    justify-content: center;
    align-items: center;
    .el-transfer-panel {
      width: var(--el-transfer-panel-width);
    }
    .el-transfer__buttons {
      .el-button {
        display: flex;
        width: 64px;
        justify-content: center;
        align-items: center;
        font-weight: var(--qt-font-weight-bold);
        margin-bottom: var(--qt-space-5);
      }
      .el-button + .el-button {
        margin-left: 0;
      }
    }
  }
}
</style>
