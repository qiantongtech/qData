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

// 平台数据源连接的基础工具: 类型反查与连接参数解析, 各数据源表单与 payload 共用
import { DatasourceConfig, getCategoryIcon } from '@/components/QtDatasource/config.js'
import { useThemeAsset } from '@/utils/theme'
import {getAssetsFile} from "@/utils/anivia.js";

// 主题资源解析器, 用于取带主题色的分类图标
const themeAsset = useThemeAsset()

// 同一种数据库在平台配置里有 key 与 value 两种标识, 一起登记便于反查
const DATASOURCE_TYPE_INDEX = DatasourceConfig.reduce((index, group) => {
  Object.values(group.types).forEach((type) => {
    ;[type.key, type.value].forEach((id) => {
      if (id) index[String(id).toLowerCase()] = type
    })
  })
  return index
}, {})

function findDatasourceType(datasourceType = '') {
  return DATASOURCE_TYPE_INDEX[String(datasourceType).toLowerCase()]
}

/**
 * 取平台数据源类型的展示名
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} 类型名, 未登记返回传入值
 */
export function getDatasourceTypeLabel(datasourceType = '') {
  return findDatasourceType(datasourceType)?.label || datasourceType
}

/**
 * 取平台数据源类型的标签配色, 与 Datasource/Tag.vue 读的是同一个 type 字段
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} el-tag 的 type
 */
export function getDatasourceTypeTagColor(datasourceType = '') {
  return findDatasourceType(datasourceType)?.type || 'primary'
}

/**
 * 取平台数据源类型的图标
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} 图标地址, 未登记返回空串
 */
export function getDatasourceTypeIcon(datasourceType = '') {
  return findDatasourceType(datasourceType)?.icon || ''
}

/**
 * 取平台数据源类型的说明文案
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} 说明, 未登记返回空串
 */
export function getDatasourceTypeDescription(datasourceType = '') {
  return findDatasourceType(datasourceType)?.description || ''
}

// 分类标识到展示名与分类图标, 供「数据来源类型」这类按分类展示的标签取数
const DATASOURCE_CATEGORY_INDEX = DatasourceConfig.reduce((index, group) => {
  index[group.key] = { label: group.label, icon: group.icon }
  return index
}, {})

/**
 * 取平台数据源类型所属分类的标识, 如 relational、analytics
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} 分类标识, 未登记返回空串
 */
export function getDatasourceCategory(datasourceType = '') {
  return findDatasourceType(datasourceType)?.category || ''
}

/**
 * 取平台数据源类型所属分类的展示名, 如 MySql 归到关系型数据库
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} 分类展示名, 未登记返回空串
 */
export function getDatasourceCategoryLabel(datasourceType = '') {
  const category = findDatasourceType(datasourceType)?.category
  return (category && DATASOURCE_CATEGORY_INDEX[category]?.label) || ''
}

// 实时同步源端把 relational 分类叫「数据库CDC」, 与新增弹窗的分类文案同一口径
export const SOURCE_CATEGORY_LABEL_OVERRIDES = { relational: '数据库CDC' }

/**
 * 取输入端数据源类型所属分类的展示名, 关系型按「数据库CDC」口径展示
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} 分类展示名, 未登记返回空串
 */
export function getSourceCategoryLabel(datasourceType = '') {
  const category = findDatasourceType(datasourceType)?.category
  if (!category) return ''
  return (
    SOURCE_CATEGORY_LABEL_OVERRIDES[category] ||
    DATASOURCE_CATEGORY_INDEX[category]?.label ||
    ''
  )
}

/**
 * 取平台数据源类型所属分类的图标
 * 优先使用主题高亮版本的分类图标, 使其带有主题色; 主题资源缺失时回退到默认灰色图标
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {String} 图标地址, 未登记返回空串
 */
export function getDatasourceCategoryIcon(datasourceType = '') {
  const category = findDatasourceType(datasourceType)?.category
  const iconPath = (category && DATASOURCE_CATEGORY_INDEX[category]?.icon) || ''
  if (!iconPath) return ''
  const fileName = String(iconPath).split('/').pop()
  const activeIconPath = `common/icons/data-source-category/active/${fileName}`
  return (
      themeAsset(activeIconPath) ||
      getAssetsFile(activeIconPath) ||
      getCategoryIcon(iconPath)
  )
}

/**
 * 判断一条平台数据源连接是否属于表单声明的类型范围
 * @param {String} datasourceType 连接记录的平台数据源类型标识
 * @param {Array<String>} declaredTypes 表单声明的类型标识
 * @returns {Boolean} 是否属于
 */
export function isDatasourceOfType(datasourceType, declaredTypes = []) {
  if (!datasourceType || !declaredTypes.length) return false
  const typeConfig = findDatasourceType(datasourceType)
  const candidates = [datasourceType, typeConfig?.key, typeConfig?.value]
    .filter(Boolean)
    .map((item) => String(item).toLowerCase())
  return declaredTypes.some((type) => candidates.includes(String(type).toLowerCase()))
}

/**
 * 解析平台数据源连接的连接参数
 * @param {Object} datasource 数据源连接记录
 * @returns {Object} 连接参数, 解析失败返回空对象
 */
export function parseDatasourceConfig(datasource) {
  const raw = datasource?.datasourceConfig
  if (!raw) return {}
  if (typeof raw === 'object') return raw
  try {
    return JSON.parse(raw)
  } catch {
    return {}
  }
}

/**
 * 取连接对应的库名
 * @param {Object} datasource 数据源连接记录
 * @returns {String} 库名
 */
export function getDatasourceDbname(datasource) {
  const config = parseDatasourceConfig(datasource)
  return config.dbname || config.database || ''
}
