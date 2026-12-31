/*
 * This file is part of qData.
 *
 * Copyright (c) 2025-present Jiangsu Qiantong Technology Co., Ltd.
 *
 * Use, reproduction, modification, and distribution of this file are
 * subject to the terms of the LICENSE file in the project root directory.
 *
 * For both commercial and non-commercial use, you must comply with the
 * requirements in LICENSE to retain the qData logo, copyright notices,
 * license notices, and attribution information. Any removal, concealment,
 * obscuring, replacement, or modification of such marks or notices requires
 * a separate commercial license obtained in advance from
 * Jiangsu Qiantong Technology Co., Ltd.
 *
 * When reproducing, modifying, or distributing this file or derivative
 * source code, you must retain this file header notice in its entirety.
 *
 * This notice is a summary of the license terms. The LICENSE file governs
 * the specific rights and obligations.
 *
 * Commercial licensing inquiries: https://docs.qdata.tech/business/policy.html
 */

// 受控表单的读写: 配置对象由父层持有, 表单只读 props.modelValue、改动一律 emit 新对象
import { computed, ref, watch } from 'vue'

/**
 * 表单配置读写
 * @param {Object} props 表单 props, 需含 modelValue 与 readonly
 * @param {Function} emit 组件 emit
 * @param {Object} defaults 本表单的参数默认值, 只参与展示与取值, 不写回配置对象
 * @returns {Object} config 带默认值的配置视图、update 局部写回、bind 控件绑定
 */
export function useModelForm(props, emit, defaults = {}) {
  // 展示口径与提交口径都从这里取值, 避免为补齐默认值再改父层数据
  const config = computed(() => ({ ...defaults, ...(props.modelValue || {}) }))

  /**
   * 写回一处或多处配置, 只合并传入的键
   * @param {Object} patch 配置增量
   */
  function update(patch) {
    if (props.readonly) return
    emit('update:modelValue', { ...props.modelValue, ...patch })
  }

  /**
   * 生成控件绑定: v-bind="bind('fetch_size')"
   * @param {String} key 配置键
   * @returns {Object} modelValue 与更新回调
   */
  function bind(key) {
    return {
      modelValue: config.value[key],
      'onUpdate:modelValue': (value) => update({ [key]: value }),
    }
  }

  return { config, update, bind }
}

/** JDBC 默认参数行只初始化一次；表格始终直接使用 AdvancedConfigTable。 */
export function useJdbcAdvancedRows({ config, update, options, datasourceType, isJdbc, readonly }) {
  const rows = ref([])
  let seeded = false
  const toRow = (item) => {
    const value = item.value ?? ''
    return { ...item, value: typeof value === 'object' ? JSON.stringify(value) : String(value) }
  }
  watch(
    () => [config.value.advancedConfig, config.value.jdbcAdvancedInitialized, datasourceType.value, isJdbc.value],
    () => {
      if (!isJdbc.value) return
      const saved = config.value.advancedConfig || []
      if (!seeded && !config.value.jdbcAdvancedInitialized) {
        const savedNames = new Set(saved.map((item) => item.name))
        const defaults = options
          .filter((item) => !item.database || datasourceType.value.toLowerCase().includes(item.database))
          .filter((item) => !savedNames.has(item.name))
          .map((item) => ({ name: item.name, value: '', description: [item.label, item.description].filter(Boolean).join('；') }))
        rows.value = [...saved, ...defaults].map(toRow)
        seeded = true
        if (!readonly()) update({ advancedConfig: rows.value, jdbcAdvancedInitialized: true })
      } else {
        seeded = true
        rows.value = saved.map(toRow)
      }
    },
    { immediate: true },
  )
  return rows
}
