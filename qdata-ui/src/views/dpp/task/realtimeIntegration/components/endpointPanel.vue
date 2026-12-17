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
  <div class="endpoint-panel">
    <div v-if="status === 'empty'" class="emptyBg">
      <img src="@/assets/common/images/empty-state/empty-nodata.png" alt="" />
      <p>请先选择数据源类型</p>
    </div>

    <div v-if="status === 'loading'" class="mt20 pb15 text-center qt-hint">正在加载数据源表单...</div>

    <el-alert v-if="status === 'error'" :title="errorMessage" type="error" show-icon />

    <div v-if="formComponent" v-show="status === 'ready'">
      <component
        :is="formComponent"
        :key="`${connectorId}:${direction}:${reloadKey}`"
        ref="formRef"
        :model-value="modelValue"
        :readonly="readonly"
        :upstream-fields="upstreamFields"
        :upstream-table-name="direction === 'sink' ? upstreamTableName : undefined"
        v-bind="endpointFormProps"
        @update:model-value="emit('update:modelValue', $event)"
        @schemaChange="forwardSchemaChange"
      />
    </div>
  </div>
</template>

<script setup name="RealtimeSyncEndpointPanel">
import { computed, markRaw, nextTick, ref, shallowRef, watch } from 'vue'

import { getConnector, getFormLoader } from '../connectors/index.js'

/**
 * 端点表单加载容器: 只管按 connectorId + direction 取组件并转发统一接口, 不含业务规则
 * @props connectorId 数据源标识
 * @props direction source | sink
 * @props modelValue 本端配置, 由父层持有
 * @props readonly 是否只读
 * @props upstreamFields 上游字段, 仅输出端表单使用
 * @props upstreamTableName 上游选的表名, 仅输出端表单使用, 自动建表时作为目标表名默认值
 * @props draftType 详情接口 draftJson 里的 originType/targetType, 数据源下拉按它过滤, 优先于连接器声明
 * @emits update:modelValue 本端配置变化
 * @emits schemaChange 本端字段结构变化
 */
const props = defineProps({
  connectorId: { type: String, default: '' },
  sinkConnectorId: { type: String, default: '' },
  insertOnlyCapture: Boolean,
  direction: { type: String, required: true },
  modelValue: { type: Object, default: () => ({}) },
  readonly: { type: Boolean, default: false },
  upstreamFields: { type: Array, default: () => [] },
  mappedFields: Array,
  upstreamTableName: { type: String, default: '' },
  warehouseContext: { type: Object, default: () => ({}) },
  draftType: { type: String, default: '' },
})

const emit = defineEmits(['update:modelValue', 'schemaChange'])
const endpointFormProps = computed(() => {
  const endpoint = getConnector(props.connectorId, props.direction)
  if (props.direction === 'sink' && ['Doris', 'StarRocks'].includes(endpoint?.connectorType)) {
    return {
      warehouseContext: props.warehouseContext,
      mappedFields: props.mappedFields,
    }
  }
  // 数据源下拉的接口传参只取单个具体类型: 详情回显取 draftJson 的 originType/targetType(已回写进 config),
  // 新建取 add 弹窗选的类型; 取不到就不请求, 绝不用连接器声明的整组 datasourceTypes,
  // 否则会拼出 Oracle,Oracle11 这类多值
  const type = props.draftType || props.modelValue.datasourceType || ''
  if (endpoint?.cdc) {
    return {
      cdcProfile: { ...endpoint.cdc, connectorType: endpoint.connectorType },
      sinkConnectorId: props.sinkConnectorId,
      insertOnlyCapture: props.insertOnlyCapture,
      datasourceTypes: type ? [type] : [],
    }
  }
  if (endpoint?.connectorType === 'Jdbc') {
    return { datasourceTypes: type ? [type] : [] }
  }
  return {}
})

const formComponent = shallowRef(null)
const formRef = ref(null)
const status = ref('empty')
const errorMessage = ref('')

// 重新装载本端表单用的序号, 只用于让组件重建一次
const reloadKey = ref(0)

// 所有数据源表单对外的方法, 装载完成后逐个探测
const UNIFORM_METHODS = ['validate', 'getData']

// 快速切换数据源时旧加载结果不能覆盖新组件
let loadId = 0

watch(
  () => [props.connectorId, props.direction],
  async () => {
    const currentId = ++loadId

    formComponent.value = null
    formRef.value = null

    if (!props.connectorId) {
      status.value = 'empty'
      return
    }

    status.value = 'loading'
    errorMessage.value = ''

    try {
      const module = await getFormLoader(props.connectorId, props.direction)()
      if (currentId !== loadId) return

      formComponent.value = markRaw(module.default)

      await nextTick()
      if (currentId !== loadId) return

      if (!formRef.value) throw new Error('表单组件挂载失败')

      // 漏暴露统一方法要在这里拦下, 否则到提交时才抛原生 TypeError, 提示会被兜成"尚未加载完成"
      const missing = UNIFORM_METHODS.filter((name) => typeof formRef.value[name] !== 'function')
      if (missing.length) {
        throw new Error(`${props.connectorId} 表单未实现 ${missing.map((name) => `${name}()`).join(' 与 ')}`)
      }

      status.value = 'ready'
    } catch (error) {
      if (currentId !== loadId) return
      status.value = 'error'
      errorMessage.value = error.message || '表单加载失败'
    }
  },
  { immediate: true }
)

/**
 * 只读态的字段结构回传没有意义: 详情/回填不允许反向清空已存的映射
 * @param {Array<Object>} fields 本端字段结构
 */
function forwardSchemaChange(fields) {
  if (props.readonly) return
  emit('schemaChange', fields)
}

/**
 * 转发本端表单校验
 * @returns {Promise<Boolean>} 是否通过
 */
async function validate() {
  if (status.value !== 'ready' || !formRef.value) {
    throw new Error('数据源表单尚未加载完成')
  }
  return formRef.value.validate()
}

/**
 * 转发本端表单取值
 * @returns {Object} 本端有效提交配置
 */
function getData() {
  if (status.value !== 'ready' || !formRef.value) {
    throw new Error('数据源表单尚未加载完成')
  }
  return formRef.value.getData()
}

/**
 * 重新装载本端表单: 配置由父层持有, 表单重建后会按当前配置重取库表与字段结构
 * 字段是否真的变了由父层的 schemaChange 判断, 容器不碰这条规则
 */
function refresh() {
  if (status.value !== 'ready') return
  reloadKey.value++
}

defineExpose({ validate, getData, refresh })
</script>

<style scoped>
.endpoint-panel :deep(.database-scope-icon),
:global(.realtime-scope-popper .database-scope-icon) {
  width: 18px;
  height: 18px;
  color: var(--qt-primary);
}

:global(.realtime-scope-popper.is-flat .el-tree-node__expand-icon.is-leaf) {
  display: none;
}

:global(.realtime-scope-popper.is-flat .option-content) {
  padding-inline-start: var(--qt-space-5);
}
</style>
