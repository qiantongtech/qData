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

// 离线同步字段处理规则开放的白名单: 弹窗复用清洗模块 SideMenu 卡片选类型后,
// 这里既是卡片列表的过滤依据, 也是各类型的默认参数与展示文案来源
// 注意: 下游 payload/fieldRules.js 只承诺了这几种编码的 SQL 转换, 扩类型需同步补协议

export const FIELD_RULE_TYPES = [
  {
    code: '002',
    label: '字段/值替换',
    description: '将不符合预设规则的数据值，替换为指定的默认值或空值',
    config: {
      mode: '1',
      allowed: [''],
      defaultValue: '',
      ignoreNullValue: '1',
      caseSensitive: '1',
      ignoreCase: '1',
    },
  },
  {
    code: '001',
    label: '数值边界调整',
    description: '将超出预设范围的数据调整，为范围的边界值',
    config: { min: '', max: '', handleType: '1' },
  },
  {
    code: '010',
    label: '字段前缀/后缀统一',
    description: '对字段值统一添加前缀或后缀，或去除掉非业务所需的标记',
    config: { stringValue: '', handleType: '1' },
  },
  {
    code: '007',
    label: '日期格式统一',
    description: '统一各种日期格式为标准日期格式(如yyyy-MM-dd)',
    config: {
      selectedOption: 'yyyy-MM-dd',
      targetFormat: 'yyyy-MM-dd',
      inputFormats: [
        'yyyyMMdd',
        'yyyy-MM-dd',
        'yyyy/MM/dd',
        'yyyy.MM.dd',
        'yyyy-MM-dd HH:mm:ss',
        'timestamp',
      ],
    },
  },
  {
    code: '008',
    label: '小数位数统一',
    description: '将数值字段统一保留指定的小数位数(如保留两位小数)',
    config: { stringValue: '2' },
  },
]

/**
 * 按编码取规则类型
 * @param {String} code 规则类型编码
 * @returns {Object|null} 规则类型
 */
export function getFieldRuleType(code) {
  return FIELD_RULE_TYPES.find((item) => item.code === code) || null
}
