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

// 平台数据源连接下拉: 按数据源表单声明的类型范围请求接口, 筛选由后端完成, 各端表单共用同一份取数逻辑
import { computed, onMounted, reactive, ref, toValue, watch } from 'vue'

import { listDaDatasource } from '@/api/da/dataSource/dataSource.js'
import useUserStore from '@/store/system/user.js'

/**
 * 取本数据源可选的平台数据源连接
 * @param {Array<String>|Function} declaredTypes 本表单承接的平台数据源类型标识，
 *        支持传静态数组或 getter：connectorId 异步回填时（实时任务向导）类型范围需响应式跟随
 * @param {Object|Function} [project] 指定项目时，等待项目编码就绪并跟随项目切换刷新
 * @returns {Object} options 可选连接、loading 加载态、find 按 id 取连接
 */
export function useDatasourceOptions(declaredTypes = [], project) {
  const userStore = useUserStore()

  const allDatasources = ref([])
  const loading = ref(false)

  const types = computed(() => {
    const raw = typeof declaredTypes === 'function' ? declaredTypes() : declaredTypes
    return Array.isArray(raw) ? raw : []
  })

  // 类型筛选已由后端完成(请求带 datasourceType), 返回的列表即可选连接
  const options = computed(() => allDatasources.value)

  /**
   * 按 id 取连接记录, 供表单带出库名与连接参数
   * @param {Number|String} datasourceId 连接 id
   * @returns {Object|null} 连接记录
   */
  function find(datasourceId) {
    return allDatasources.value.find((item) => item.id === datasourceId) || null
  }

  async function load([datasourceType], _, onCleanup) {
    const { projectId, projectCode } = toValue(project) ?? userStore
    if (!datasourceType || (project && !projectCode)) {
      allDatasources.value = []
      loading.value = false
      return
    }

    // 项目或类型变化后，旧请求不能覆盖新的连接列表。
    if (project) allDatasources.value = []
    let expired = false
    onCleanup(() => { expired = true })
    loading.value = true
    try {
      const res = await listDaDatasource({ pageSize: 9999, projectId, projectCode, datasourceType })
      if (!expired) allDatasources.value = res.data?.rows || []
    } catch {
      // 请求失败由全局拦截器提示
    } finally {
      if (!expired) loading.value = false
    }
  }

  onMounted(() => {
    watch([() => types.value.join(','), () => toValue(project)?.projectCode], load, { immediate: true })
  })

  // 表单在模板里直接写 datasource.options, 用 reactive 收口才能自动解包
  return reactive({ options, loading, find })
}
