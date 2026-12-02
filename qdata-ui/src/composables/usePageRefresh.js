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

import { onActivated } from "vue";

/**
 * Page automatic refresh Hook
 * Used to handle the automatic refresh logic when returning to the list page from the details page/new page
 * @param {string} key - a unique identifier used to distinguish the refresh tags of different pages
 * @param {Function} [callback] - The refresh callback function of the list page. When this parameter is passed in, Hook will automatically check and perform refresh in onActivated.
 * @returns {Object} returns an object containing setRefreshNeeded
 */
export function usePageRefresh(key, callback) {
  if (!key) {
    console.warn("usePageRefresh: key is required");
  }

  const storageKey = `page_refresh_${key}`;

  // If the callback function is passed in, it means that it is used on the list page and is automatically registered onActivated
  if (typeof callback === "function") {
    onActivated(() => {
      const needRefresh = sessionStorage.getItem(storageKey);
      if (needRefresh === "true") {
        callback();
        sessionStorage.removeItem(storageKey);
      }
    });
  }

  /**
   * Set refresh flag
   * Usually called after the details page/new page is successfully saved.
   */
  const setRefreshNeeded = () => {
    sessionStorage.setItem(storageKey, "true");
  };

  return {
    setRefreshNeeded,
  };
}
