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

/**
 * @file poll.js
 * @description 通用轮询定时器, 用于列表自动刷新场景: 数据满足条件时启动轮询, 不满足时自动停止。
 */

/**
 * 轮询定时器
 */
export class PollTimer {
  /**
   * @param {Function} handler 轮询回调, 每个间隔执行一次
   * @param {number} [interval=3000] 轮询间隔, 单位毫秒
   */
  constructor(handler, interval = 3000) {
    this.handler = handler;
    this.interval = interval;
    this.timer = null;
  }

  /**
   * 按最新数据决定是否需要继续轮询: 存在满足条件的行则启动, 否则停止
   * @param {Array} data 最新的列表数据
   * @param {Function} predicate 单行数据的条件判断
   */
  toggle(data, predicate) {
    this.stop();
    const active = Array.isArray(data) && data.some(predicate);
    if (active) this.timer = setInterval(this.handler, this.interval);
  }

  /**
   * 停止轮询, 可重复调用
   */
  stop() {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
  }
}
