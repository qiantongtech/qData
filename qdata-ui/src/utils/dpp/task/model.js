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

import { listSchedules } from '@/api/att/schedulerTemp'

// 任务侧三个 model.js 逐字相同的展示口径与结构工厂: 只收完全一致的定义,
// 各任务差异化的运行默认值、写入方式、读取方式等仍留在各自目录的 model.js 中

export const WAREHOUSE_WRITE_MODES = [
  { label: '追加写入', value: 'insert' },
  { label: '覆盖写入', value: 'overwrite' },
  { label: '更新写入', value: 'upsert' },
]

export const EXECUTION_MODE_OPTIONS = [
  { label: '手动执行', value: 'MANUAL', elTagType: 'info' },
  { label: '自动调度', value: 'CRON', elTagType: 'primary' },
]

// 调度配置方式: 基本信息表单与详情页调度块共用
export const SCHEDULE_MODE_OPTIONS = [
  { label: '选择已有调度', value: 'EXISTING', elTagType: 'primary' },
  { label: '自定义配置', value: 'CUSTOM', elTagType: 'success' },
]

/**
 * Load schedule periods maintained in schedule management for selecting an existing schedule.
 * Only enabled schedules are returned; disabled ones cannot be newly selected.
 * @returns {Promise<Array<{id:Number,name:String,cronExpression:String,validFlag:Boolean}>>} schedule options
 */
export async function fetchScheduleOptions() {
  const rows = []
  for (let pageNum = 1; ; pageNum++) {
    // PageParam caps pageSize at 100; paginate by total to load all rows
    const res = await listSchedules({ pageNum, pageSize: 100, validFlag: true, orderByColumn: 'sortOrder', isAsc: 'asc' })
    const page = res.data?.rows || []
    rows.push(...page)
    if (page.length < 100 || rows.length >= (res.data?.total || 0)) break
  }
  return rows
    .filter((item) => item.content && item.validFlag === true)
    .map((item) => ({
      ...item,
      cronExpression: item.content,
      validFlag: true,
    }))
}

// 开关型配置的统一展示口径: 启用/禁用 与 是/否
export const ENABLE_OPTIONS = [
  { label: '启用', value: 'true', elTagType: 'success' },
  { label: '禁用', value: 'false', elTagType: 'info' },
]

export const YES_NO_OPTIONS = [
  { label: '是', value: 'true', elTagType: 'primary' },
  { label: '否', value: 'false', elTagType: 'info' },
]

// 全局参数的类型口径: 配置弹窗与详情的参数表格共用
export const PARAM_TYPE_OPTIONS = [
  { value: 'fixed', label: '固定参数', elTagType: 'primary' },
  { value: 'time', label: '时间类型参数', elTagType: 'warning' },
  { value: 'id', label: 'ID增量参数', elTagType: 'success' },
]

export const PARAM_TYPE_PREFIX = {
  fixed: '参数值：',
  time: '时间算法：',
  id: '初始值：',
}

/**
 * 带单位展示数值, 空值交给组件显示占位符
 * @param {Number|String} value 参数值
 * @param {String} unit 单位
 * @returns {String} 展示文本
 */
export function withUnit(value, unit) {
  return value === null || value === undefined || value === '' ? '' : `${value} ${unit}`
}

/**
 * 布尔开关归一成 ENABLE_OPTIONS / YES_NO_OPTIONS 的取值
 * @param {Boolean|String} value 开关值
 * @returns {String} 'true' | 'false' | 空串
 */
export function toYesNo(value) {
  if (value === undefined || value === null || value === '') return ''
  return value === true || value === 'true' ? 'true' : 'false'
}

/**
 * 资源上限展示: -1 表示不限制
 * @param {Number|String} value 上限值
 * @param {String} unit 单位
 * @returns {String} 展示文本
 */
export function limitText(value, unit) {
  if (value === null || value === undefined || value === '') return ''
  return Number(value) === -1 ? '不限制' : withUnit(value, unit)
}

/**
 * 生成端点初始数据
 * @param {String} connectorId 数据源标识, 空表示第二步尚未选择
 * @returns {Object} { connectorId, config, fields }
 */
export function createEndpoint(connectorId = '') {
  return { connectorId, config: {}, fields: [] }
}

/**
 * 按各任务自己的运行默认值生成新建任务的空结构, 外层结构三类任务统一
 * @param {Object} defaultRunConfig 运行管理默认值
 * @returns {Object} 任务业务结构
 */
export function buildEmptyTask(defaultRunConfig) {
  return {
    id: null,
    // 第一步: 基本信息与调度
    catCode: '',
    name: '',
    description: '',
    personCharge: '',
    contactNumber: '',
    releaseState: '0',
    executionMode: 'MANUAL',
    schedule: { mode: 'CUSTOM', bindTaskId: null, cronExpression: '' },
    // 顶部弹窗维护的全局参数
    globalParams: [],
    // 第五步: 运行管理
    runConfig: { ...defaultRunConfig },
    // 第二、三步: 输入与输出端点
    source: createEndpoint(),
    sink: createEndpoint(),
    // 第四步: 字段映射, 每项 { sourceFieldId, sinkFieldId }
    mappings: [],
    // 第四步: 字段处理规则, 每项 { name, field, ruleCode, config }
    fieldRules: [],
  }
}
