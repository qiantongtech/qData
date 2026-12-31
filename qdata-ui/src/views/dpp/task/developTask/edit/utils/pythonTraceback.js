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

// 只解析本次试运行文件。保留最后一个用户帧，即使真正抛错的位置在第三方库中。
export function parsePythonTraceback(log, debugId) {
  if (!/^[0-9a-f]{32}$/.test(debugId)) return null;
  const file = new RegExp(`^qdata_debug_${debugId}_[\\w-]+\\.py$`);
  let line;
  let inTraceback = false;
  let result = null;
  for (const text of log.split(/\r?\n/)) {
    if (text.trim() === "Traceback (most recent call last):") {
      line = undefined;
      result = null;
      inTraceback = true;
      continue;
    }
    const frame = /^\s*File "([^"]+)", line ([1-9]\d*)(?:, in .*)?\s*$/.exec(text);
    if (frame) {
      if (!inTraceback) line = undefined;
      if (file.test(frame[1].split(/[\\/]/).pop())) line = Number(frame[2]);
      continue;
    }
    // 编译阶段的 SyntaxError 等可能只有 File 行，没有 Traceback 标题。
    if (!/^[\w.]+(?::|$)/.test(text)) continue;
    if (line && Number.isSafeInteger(line) &&
        (inTraceback || /^(SyntaxError|IndentationError|TabError):/.test(text))) {
      result = { line, message: text.slice(0, 300) };
    }
    line = undefined;
    inTraceback = false;
  }
  return result;
}
