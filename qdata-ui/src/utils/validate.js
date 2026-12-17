﻿﻿﻿/*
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

/**
 * Determine whether the url is http or https
 * @param {string} path
 * @returns {Boolean}
 */
 export function isHttp(url) {
  return url.indexOf('http://') !== -1 || url.indexOf('https://') !== -1
}

/**
 * Determine whether the path is an external link
 * @param {string} path
 * @returns {Boolean}
 */
 export function isExternal(path) {
  return /^(https?:|mailto:|tel:)/.test(path)
}

/**
 * @param {string} str
 * @returns {Boolean}
 */
export function validUsername(str) {
  const valid_map = ['admin', 'editor']
  return valid_map.indexOf(str.trim()) >= 0
}

/**
 * @param {string} url
 * @returns {Boolean}
 */
export function validURL(url) {
  const reg = /^(https?|ftp):\/\/([a-zA-Z0-9.-]+(:[a-zA-Z0-9.&%$-]+)*@)*((25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9][0-9]?)(\.(25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])){3}|([a-zA-Z0-9-]+\.)*[a-zA-Z0-9-]+\.(com|edu|gov|int|mil|net|org|biz|arpa|info|name|pro|aero|coop|museum|[a-zA-Z]{2}))(:[0-9]+)*(\/($|[a-zA-Z0-9.,?'\\+&%$#=~_-]+))*$/
  return reg.test(url)
}

/**
 * @param {string} str
 * @returns {Boolean}
 */
export function validLowerCase(str) {
  const reg = /^[a-z]+$/
  return reg.test(str)
}

/**
 * @param {string} str
 * @returns {Boolean}
 */
export function validUpperCase(str) {
  const reg = /^[A-Z]+$/
  return reg.test(str)
}

/**
 * @param {string} str
 * @returns {Boolean}
 */
export function validAlphabets(str) {
  const reg = /^[A-Za-z]+$/
  return reg.test(str)
}

/**
 * @param {string} email
 * @returns {Boolean}
 */
export function validEmail(email) {
  const reg = /^(([^<>()[\]\\.,;:\s@"]+(\.[^<>()[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/
  return reg.test(email)
}

/**
 * @param {string} str
 * @returns {Boolean}
 */
export function isString(str) {
  if (typeof str === 'string' || str instanceof String) {
    return true
  }
  return false
}

/**
 * @param {Array} arg
 * @returns {Boolean}
 */
export function isArray(arg) {
  if (typeof Array.isArray === 'undefined') {
    return Object.prototype.toString.call(arg) === '[object Array]'
  }
  return Array.isArray(arg)
}

/**
 * Required validator that ignores blank strings
 * @param {string} message Error message
 * @param {number} [maxLength] Max length after trimming
 * @returns {Function} Element Plus compatible validator
 */
export const validateTrimmedRequired = (message, maxLength) => (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    callback(new Error(message))
    return
  }
  const trimmedValue = String(value).trim()
  if (trimmedValue.length === 0) {
    callback(new Error(message))
  } else if (maxLength && trimmedValue.length > maxLength) {
    callback(new Error(`${message.replace('不能为空', '')}不能超过${maxLength}个字符`))
  } else {
    callback()
  }
}

/**
 * Pattern validator, skips empty values
 * @param {RegExp} pattern Regular expression
 * @param {string} message Error message
 * @returns {Function} Element Plus compatible validator
 */
export const validatePattern = (pattern, message) => (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    callback()
  } else if (!pattern.test(String(value))) {
    callback(new Error(message))
  } else {
    callback()
  }
}

/**
 * String length range validator, skips empty values
 * @param {number} min Min length
 * @param {number} max Max length
 * @param {string} [message] Error message
 * @returns {Function} Element Plus compatible validator
 */
export const validateLengthRange = (min, max, message) => (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    callback()
    return
  }
  const strLen = String(value).length
  if (strLen < min || strLen > max) {
    callback(new Error(message || `长度必须在${min}到${max}个字符之间`))
  } else {
    callback()
  }
}

/**
 * Alpha-numeric-underscore validator
 * @param {string} [message] Error message
 * @returns {Function} Element Plus compatible validator
 */
export const validateAlphaNumUnderscore = (message = '只能包含字母、数字和下划线') => (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    callback()
    return
  }
  const reg = /^[a-zA-Z0-9_]+$/
  if (!reg.test(String(value))) {
    callback(new Error(message))
  } else {
    callback()
  }
}
