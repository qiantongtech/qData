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

// 整库同步详情只读展示口径: 分组标题与描述项对齐新增/编辑向导的输入、输出配置表单,
// 表单里随读取方式、同步范围、目标端类型变化的显隐, 这里按同一条件展开或收起

import {
  getRealtimeReadCapability,
  INCREMENT_POINT_OPTIONS,
  OFFLINE_TABLE_NAMING_RULE_OPTIONS,
  OFFLINE_WRITE_MODE_OPTIONS,
  REALTIME_READ_MODE_OPTIONS,
  SYNC_SCOPE_OPTIONS,
  TABLE_STRUCTURE_OPTIONS,
  WAREHOUSE_TABLE_STRUCTURE_OPTIONS,
  WAREHOUSE_TYPES,
  WAREHOUSE_WRITE_MODE_OPTIONS,
  withUnit,
} from '../model.js'
import {
  getDatasourceCategoryIcon,
  getDatasourceCategoryLabel,
  getDatasourceTypeLabel,
  getDatasourceTypeTagColor,
} from '../connectors/shared/datasource.js'
import { getDdlEvents } from '../connectors/shared/realtime.js'
import { SINK_ADVANCED_TIP } from '../connectors/shared/detailGroups.js'

// 开关类配置在详情页按「开启/关闭」展示, 与表单的开关文案一致
const yesNo = (value) => (value ? '开启' : '关闭')

// 快照读取参数只在「首次全量 + 增量」时成立, 与表单显隐口径一致
const isInitialRead = (ctx) => ctx.config.readMode === 'initial'

// 开关项的标签口径: 开启为主色, 关闭为中性色
const SWITCH_OPTIONS = [
  { label: '开启', value: '开启', elTagType: 'primary' },
  { label: '关闭', value: '关闭', elTagType: 'info' },
]

/**
 * 端点是否为 Doris/StarRocks 数仓端: 优先看保存的平台数据源类型, 缺失时退回连接器
 * @param {Object} endpoint 端点业务结构
 * @returns {Boolean} 是否数仓端
 */
function isWarehouseEndpoint(endpoint = {}) {
  const type = endpoint.config?.datasourceType
  if (type) return ['Doris', 'StarRocks'].includes(type)
  return Boolean(WAREHOUSE_TYPES[endpoint.connectorId])
}

/**
 * 平台数据源类型标签项
 * @param {String} datasourceType 平台数据源类型标识
 * @returns {Array<Object>} DictTag 的 options
 */
function datasourceTypeOptions(datasourceType) {
  if (!datasourceType) return []
  return [
    {
      value: datasourceType,
      label: getDatasourceTypeLabel(datasourceType),
      elTagType: getDatasourceTypeTagColor(datasourceType),
      datasourceType,
    },
  ]
}

/**
 * 数据源分类标签项: 来源类型/去向类型, 图标取自平台数据源类型
 * @param {String} label 描述项文案
 * @returns {Object} 描述项
 */
function categoryItem(label) {
  return {
    label,
    get: (ctx) => getDatasourceCategoryLabel(ctx.datasourceType),
    dictOptions: (ctx) => {
      const text = getDatasourceCategoryLabel(ctx.datasourceType)
      return text
        ? [
            {
              value: text,
              label: text,
              icon: getDatasourceCategoryIcon(ctx.datasourceType),
              elTagType: 'primary',
            },
          ]
        : []
    },
  }
}

/**
 * 数据库类型标签项
 * @param {String} label 描述项文案
 * @returns {Object} 描述项
 */
function databaseTypeItem(label) {
  return {
    label,
    get: (ctx) => ctx.datasourceType,
    dictOptions: (ctx) => datasourceTypeOptions(ctx.datasourceType),
  }
}

/**
 * 已选数据源标签项, 带数据源图标
 * @param {String} label 描述项文案
 * @returns {Object} 描述项
 */
function datasourceItem(label) {
  return {
    label,
    get: (ctx) => ctx.config.datasourceName,
    dictOptions: (ctx) =>
      ctx.config.datasourceName
        ? [
            {
              value: ctx.config.datasourceName,
              label: ctx.config.datasourceName,
              elTagType: getDatasourceTypeTagColor(ctx.datasourceType),
              datasourceType: ctx.datasourceType,
            },
          ]
        : [],
  }
}

/**
 * 同步表数量: 全部表取快照表清单, 指定表取勾选数
 * @param {Object} ctx 展示上下文
 * @returns {String} 展示文本
 */
function tableCountText(ctx) {
  const config = ctx.config || {}
  const count =
    config.syncScope === 'all'
      ? (ctx.task.sourceTables || []).length
      : (config.selectedTables || []).length
  return `${count}张`
}

/**
 * 已选表数量描述项
 * @returns {Object} 描述项
 */
function tableCountItem() {
  return { label: '已选表数', get: (ctx) => tableCountText(ctx) }
}

/**
 * 表名规则前后缀是否成立
 * @param {Object} ctx 展示上下文
 * @returns {{prefix: Boolean, suffix: Boolean}} 显隐结果
 */
function nameRuleFlags(ctx) {
  const rule = ctx.config.namingRule
  return {
    prefix: ['prefix', 'both'].includes(rule),
    suffix: ['suffix', 'both'].includes(rule),
  }
}

/**
 * 目标表命名分组: 表名规则 + 前后缀, 与新增页表单字段保持一致
 * @param {Array<Object>} ruleOptions 表名规则选项
 * @returns {Object} 展示分组
 */
function namingGroup(ruleOptions) {
  return {
    title: '目标表命名',
    items: [
      {
        label: '表名规则',
        get: (ctx) => ctx.config.namingRule,
        dictOptions: ruleOptions,
      },
      {
        label: '表名前缀',
        get: (ctx) => ctx.config.prefix,
        show: (ctx) => nameRuleFlags(ctx).prefix,
      },
      {
        label: '表名后缀',
        get: (ctx) => ctx.config.suffix,
        show: (ctx) => nameRuleFlags(ctx).suffix,
      },
    ],
  }
}

/**
 * 离线整库输入端分组: 来源数据源配置 / 数据读取配置 / 同步表配置
 * @param {Object} task 任务业务结构
 * @returns {Array<Object>} 展示分组
 */
function offlineSourceGroups(task, t) {
  const cdc = getRealtimeReadCapability(task.source?.connectorId, task.source?.config?.datasourceType)
  const ddlEvents = getDdlEvents(task.source?.connectorId, task.sink?.connectorId)
  const warehouse = isWarehouseEndpoint(task.source)
  return [
    {
      title: '来源数据源配置',
      items: [
        categoryItem('数据来源类型'),
        databaseTypeItem('数据来源库'),
        datasourceItem('来源数据源'),
        {
          label: '数据库/模式',
          get: ({ config }) => config.database_scope?.schemaName
            ? [config.database_scope.dbName, config.database_scope.schemaName].join('/') : config.database,
        },
      ],
    },
    {
      title: '数据读取配置',
      items: warehouse
        ? [
            {
              label: '读取批次大小',
              get: (ctx) => withUnit(ctx.config.fetchSize, '行'),
            },
            {
              label: '扫描内存上限',
              get: (ctx) =>
                ctx.config.scanMemLimit != null
                  ? withUnit(ctx.config.scanMemLimit, 'MB')
                  : '连接器默认值',
            },
            {
              label: '分片大小',
              get: (ctx) =>
                ctx.config.tabletSize != null
                  ? withUnit(ctx.config.tabletSize, '行')
                  : '连接器默认值',
            },
          ]
        : [
            {
              label: '读取方式',
              get: (ctx) => ctx.config.readMode,
              dictOptions: REALTIME_READ_MODE_OPTIONS,
            },
            {
              label: '增量起点',
              get: (ctx) => ctx.config.startPoint,
              dictOptions: INCREMENT_POINT_OPTIONS,
              show: (ctx) => ctx.config.readMode === 'incremental',
            },
            {
              label: '指定时间',
              get: (ctx) => ctx.config.startTime,
              show: (ctx) =>
                ctx.config.readMode === 'incremental' &&
                ctx.config.startPoint === 'timestamp',
            },
            {
              label: '采集标识',
              get: (ctx) => ctx.config.serverId,
              show: () => cdc?.requiresServerId,
            },
            {
              label: '读取批次大小',
              get: (ctx) => withUnit(ctx.config.fetchSize, '行'),
              show: (ctx) => !ctx.config.readMode,
            },
            {
              label: '并发读取',
              get: (ctx) => yesNo(ctx.config.parallelRead),
              show: (ctx) => !ctx.config.readMode,
            },
          ],
    },
    // 仅增量时仍展示增量读取并行度和限速。
    {
      title: '读取性能',
      show: () => Boolean(cdc),
      items: [
        {
          label: '快照并行读取',
          show: isInitialRead,
          get: (ctx) => yesNo(ctx.config.enableConcurrentRead),
          dictOptions: SWITCH_OPTIONS,
        },
        {
          label: '快照分片大小',
          show: isInitialRead,
          get: (ctx) => withUnit(ctx.config.splitSize, '行'),
        },
        {
          label: '快照读取批次',
          show: isInitialRead,
          get: (ctx) => withUnit(ctx.config.fetchSize, '行 / 批'),
        },
        {
          label: '增量读取并行度',
          get: (ctx) => withUnit(ctx.config.incrementalParallelism, '个'),
        },
        {
          label: '读取限速',
          get: (ctx) =>
            ctx.config.readRate
              ? withUnit(ctx.config.readRate, '行 / 秒')
              : '不限速',
        },
      ],
    },
    {
      title: '同步表配置',
      items: [
        {
          label: '同步范围',
          get: (ctx) => ctx.config.syncScope,
          dictOptions: SYNC_SCOPE_OPTIONS,
        },
        // 全部表时才会按当前库自动匹配新表, 与表单的显隐口径一致; 数仓端始终可配, StarRocks 无该开关
        {
          label: '自动发现表',
          get: (ctx) => yesNo(ctx.config.autoDiscover),
          dictOptions: SWITCH_OPTIONS,
          show: (ctx) => !cdc && (warehouse || ctx.config.syncScope === 'all') && task.source.connectorId !== 'starrocks',
        },
        tableCountItem(),
      ],
      table: 'source',
    },
    ...(cdc ? [
      {
        title: t('dpp.mysqlSync.capture'),
        items: [{
          label: t('dpp.mysqlSync.events'),
          get: ({ config }) => (config.captureEvents || []).map(event => t('dpp.mysqlSync.' + event)).join(', '),
        }],
      },
      {
        title: t('dpp.mysqlSync.ddl'),
        show: () => ddlEvents.length > 0,
        items: [
          { label: t('dpp.mysqlSync.syncDDL'), get: ({ config }) => yesNo(config.syncDDL) },
          {
            label: t('dpp.mysqlSync.scope'),
            show: ({ config }) => config.syncDDL,
            get: ({ config }) => ddlEvents.filter(item => config.ddlEvents?.includes(item.value))
              .map(item => t('dpp.mysqlSync.' + item.label)).join(', '),
          },
        ],
      },
      { title: t('dpp.mysqlSync.options'), advanced: true },
    ] : []),
  ]
}

/**
 * 离线整库输出端分组: 目标数据配置 / 目标表命名 / 全局写入策略 / 写入参数,
 * 数仓端按表单口径换成 目标数据源配置 / 目标表命名 / 目标表结构 / 数据写入 / 写入参数 / 扩展参数
 * @param {Object} task 任务业务结构
 * @returns {Array<Object>} 展示分组
 */
function offlineSinkGroups(task) {
  const warehouse = isWarehouseEndpoint(task.sink)
  const sourceData = {
    title: warehouse ? '目标数据源配置' : '目标数据配置',
    items: warehouse
      ? [
          categoryItem('数据目标类型'),
          databaseTypeItem('数据源类型'),
          datasourceItem('目标数据源'),
          { label: '目标数据库', get: (ctx) => ctx.config.targetDatabase },
        ]
      : [
          categoryItem('数据目标类型'),
          databaseTypeItem('数据目标库'),
          datasourceItem('目标数据源'),
          { label: '目标数据库', get: ({ config }) => [config.targetDatabase, config.targetSchema].filter(Boolean).join('/') },
        ],
  }
  const naming = namingGroup(OFFLINE_TABLE_NAMING_RULE_OPTIONS)

  if (!warehouse) {
    return [
      sourceData,
      naming,
      {
        title: '全局写入策略',
        items: [
          {
            label: '目标表结构',
            get: (ctx) => ctx.config.tableStructure,
            dictOptions: TABLE_STRUCTURE_OPTIONS,
          },
          {
            label: '写入方式',
            get: (ctx) => ctx.config.writeMode,
            dictOptions: OFFLINE_WRITE_MODE_OPTIONS,
          },
        ],
      },
      {
        title: '写入参数',
        items: [
          {
            label: '写入批次大小',
            get: (ctx) => withUnit(ctx.config.batchSize, '行'),
          },
          {
            label: '批次间隔',
            get: (ctx) => withUnit(ctx.config.batchInterval, '毫秒'),
          },
          {
            label: '批次失败重试',
            get: (ctx) => withUnit(ctx.config.retryTimes, '次'),
          },
        ],
      },
      // 目标表清单: 由来源表 + 表名规则 + 逐表覆盖推导, 先隐藏待确认后恢复
      // { title: '目标表清单', table: 'targetTables' },
    ]
  }

  return [
    sourceData,
    naming,
    {
      title: '目标表结构',
      items: [
        {
          label: '目标表处理',
          get: (ctx) => ctx.config.tableStructure,
          dictOptions: WAREHOUSE_TABLE_STRUCTURE_OPTIONS,
        },
        {
          label: '分桶数量',
          get: (ctx) => withUnit(ctx.config.bucketCount, '个'),
          show: (ctx) => ctx.config.tableStructure === 'auto',
        },
        {
          label: '副本数量',
          get: (ctx) => withUnit(ctx.config.replicaCount, '个'),
          show: (ctx) => ctx.config.tableStructure === 'auto',
        },
      ],
    },
    {
      title: '数据写入',
      items: [
        {
          label: '已有数据处理',
          get: (ctx) => ctx.config.writeMode,
          dictOptions: WAREHOUSE_WRITE_MODE_OPTIONS,
        },
      ],
    },
    {
      title: '写入参数',
      items: [
        {
          label: '写入批次大小',
          get: (ctx) => withUnit(ctx.config.batchSize, '行'),
        },
        {
          label: '写入重试次数',
          get: (ctx) => withUnit(ctx.config.retryTimes, '次'),
        },
        {
          label: '写入缓存大小',
          get: (ctx) => withUnit(ctx.config.bufferMB, 'MB'),
        },
      ],
    },
    // 目标表清单: 建表模板与逐表覆盖只读回显, 先隐藏待确认后恢复
    // { title: '目标表清单', table: 'targetTables' },
    {
      title: '扩展参数',
      advanced: true,
      tip: SINK_ADVANCED_TIP,
    },
  ]
}

/**
 * 按方向取整库实时同步的展示分组
 * @param {Object} task 任务业务结构
 * @param {String} direction source | sink
 * @returns {Array<Object>} 展示分组
 */
export function buildDetailGroups(task, direction, t) {
  if (direction === 'source') return offlineSourceGroups(task, t)
  return offlineSinkGroups(task)
}
