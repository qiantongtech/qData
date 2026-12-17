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

import { onBeforeUnmount } from "vue";
import { PollTimer } from "@/utils/poll";

// 同步任务和实例列表共用。手动查询交给 QtTable，状态轮询直接更新当前页。
export function useSyncListPolling(fetchPage, needsPolling, reloadPage) {
  let queue = Promise.resolve();
  let query;
  let rows;
  let total;
  let pageReady = false;
  let polling = false;
  let disposed = false;
  const timer = new PollTimer(poll);

  function request(params) {
    queue = queue.catch(() => {}).then(() =>
      disposed ? { data: { rows: [], total: 0 } } : fetchPage(params)
    );
    return queue;
  }

  function loadList(params) {
    timer.stop();
    rows = null;
    pageReady = false;
    const snapshot = { ...params };
    query = snapshot;
    return request(snapshot).then((response) => {
      if (query === snapshot) {
        total = response.data.total;
        pageReady = true;
      }
      return response;
    });
  }

  function onDataLoaded(data) {
    if (disposed || !pageReady) return;
    rows = data;
    timer.toggle(rows, needsPolling);
  }

  async function poll() {
    if (disposed || polling || !rows) return;
    polling = true;
    const snapshot = query;
    try {
      const { data } = await request(snapshot);
      if (disposed || snapshot !== query) return;
      // 总数变化时由表格同步分页，包括当前页已超出末页的情况。
      if (data.total !== total) {
        await reloadPage();
        return;
      }
      const existing = new Map(rows.map((row) => [row.id, row]));
      const nextRows = data.rows.map((fresh) => {
        const current = existing.get(fresh.id);
        if (!current) return fresh;
        for (const key of Object.keys(current)) {
          if (!Object.hasOwn(fresh, key)) delete current[key];
        }
        return Object.assign(current, fresh);
      });
      if (nextRows.length !== rows.length || nextRows.some((row, i) => row !== rows[i])) {
        rows.splice(0, rows.length, ...nextRows);
      }
      timer.toggle(rows, needsPolling);
    } catch {
      // 保留已显示的数据，定时器会在下一周期重试。
    } finally {
      polling = false;
    }
  }

  function resume() {
    if (!disposed && rows) timer.toggle(rows, needsPolling);
  }

  onBeforeUnmount(() => {
    disposed = true;
    timer.stop();
  });

  return { loadList, onDataLoaded, resume };
}
