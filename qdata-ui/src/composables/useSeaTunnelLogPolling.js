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

import { onBeforeUnmount, onDeactivated } from "vue";

/** 实例运行中状态：0 提交成功 / 1 运行中 / 12 等待 */
export const RUNNING_STATUSES = [0, 1, 12];

/** 日志响应是否仍在运行 */
export const isLogRunning = (res) =>
  RUNNING_STATUSES.includes(Number(res?.data?.status));

/**
 * 运行中日志定时轮询。
 * 每次拉取后按返回状态决定是否继续：运行中按间隔再拉，结束后自动停止。
 * 组件卸载或页面切走时停止，同一时刻只保留一条轮询链。
 *
 * @param {Function} fetcher (id) => Promise<{ data: { status, log, logList } }>
 * @param {Function} onData  每次拉取成功后的回调 (res) => void
 * @param {Object}   [options]
 * @param {number}   [options.interval=3000] 轮询间隔毫秒
 */
export function useSeaTunnelLogPolling(fetcher, onData, options = {}) {
  const interval = options.interval ?? 3000;
  let timer = null;
  // 每次 start/stop 递增，旧链路的迟到响应直接丢弃
  let generation = 0;

  const stop = () => {
    generation++;
    if (timer) {
      clearTimeout(timer);
      timer = null;
    }
  };

  const tick = async (id, gen) => {
    timer = null;
    let res;
    try {
      res = await fetcher(id);
    } catch {
      // 网络或接口偶发失败时不中断轮询，下一轮重试
      if (gen === generation) timer = setTimeout(() => tick(id, gen), interval);
      return;
    }
    if (gen !== generation) return;
    onData?.(res);
    if (isLogRunning(res)) {
      timer = setTimeout(() => tick(id, gen), interval);
    }
  };

  /** 从下一个间隔开始轮询（首屏数据由调用方自己加载） */
  const start = (id) => {
    stop();
    if (!id) return;
    const gen = generation;
    timer = setTimeout(() => tick(id, gen), interval);
  };

  onBeforeUnmount(stop);
  onDeactivated(stop);

  return { start, stop };
}
