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

// 无表结构的端(HDFS 文件、Kafka 消息)用一段文本描述字段, 这里统一文本与字段结构的互转
// 文本口径: 每行或每逗号一段, 形如 name type, type 缺省为 string

/**
 * 字段结构文本解析为统一字段数组
 * @param {String} text 字段结构文本
 * @returns {Array<Object>} 每项 { id, name, type, nullable, primaryKey }
 */
export function parseSchemaFields(text = '') {
  return String(text)
    .split(/[,;\n]/)
    .map((segment) => segment.trim())
    .filter(Boolean)
    .reduce((fields, segment) => {
      const [name, type = 'string'] = segment.split(/[\s:]+/)
      if (!name || fields.some((field) => field.name === name)) return fields
      // 文本结构没有主键概念, primaryKey 恒为 false, 与表元数据字段保持同一形状
      fields.push({ id: name, name, type: type.toLowerCase(), nullable: true, primaryKey: false })
      return fields
    }, [])
}

/**
 * 统一字段数组还原为字段结构文本
 * @param {Array<Object>} fields 字段数组
 * @returns {String} 字段结构文本
 */
export function stringifySchemaFields(fields = []) {
  return fields.map((field) => `${field.name} ${field.type || 'string'}`).join(', ')
}
