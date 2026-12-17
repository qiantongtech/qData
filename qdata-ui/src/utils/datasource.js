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

import {
  DatasourceConfig,
  getCategoryIcon,
  getDatasourceIcon,
  getDatasourceTagType
} from '@/components/QtDatasource/config'

// 同一种数据库在平台配置里有 key 与 value 两种标识, 一起登记便于反查
const DATASOURCE_TYPE_INDEX = DatasourceConfig.reduce((index, group) => {
  Object.values(group.types).forEach((type) => {
    ;[type.key, type.value].forEach((id) => {
      if (id) index[String(id).toLowerCase()] = type
    })
  })
  return index
}, {})

/**
 * 根据数据源类型反查配置
 * @param {string} datasourceType 数据源类型标识
 * @returns {Object|undefined} 数据源类型配置
 */
function findDatasourceType(datasourceType = '') {
  return DATASOURCE_TYPE_INDEX[String(datasourceType).toLowerCase()]
}

/**
 * 获取数据源类型展示名称
 * @param {string} datasourceType 数据源类型标识
 * @returns {string} 展示名称
 */
export function getDatasourceTypeLabel(datasourceType = '') {
  return findDatasourceType(datasourceType)?.label || datasourceType
}

/**
 * 获取数据源类型描述
 * @param {string} datasourceType 数据源类型标识
 * @returns {string} 类型描述
 */
export function getDatasourceTypeDescription(datasourceType = '') {
  return findDatasourceType(datasourceType)?.description || ''
}

// 从新的配置文件重新导出
export { getCategoryIcon, getDatasourceIcon, getDatasourceTagType }

/**
 * 按分类 key 从 DatasourceConfig 生成分类选项
 * @param {Array<String>} keys 分类 key 列表, 顺序即展示顺序
 * @param {Object} [options] 可选项
 * @param {Object} [options.labelOverrides] 分类名覆盖
 * @param {Array<String>} [options.disabledKeys] 需要置灰的分类 key
 * @returns {Array<{value: String, label: String, icon: String, disabled: Boolean|undefined}>}
 */
export function getCategoryOptions(keys = [], { labelOverrides = {}, disabledKeys = [] } = {}) {
  const disabled = new Set(disabledKeys)
  return keys
    .map((key) => {
      const category = DatasourceConfig.find((item) => item.key === key)
      if (!category) return null
      return {
        value: category.key,
        label: labelOverrides[key] || category.label,
        icon: category.icon,
        disabled: disabled.has(key) || undefined
      }
    })
    .filter(Boolean)
}
