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

import init, { PositionEncoding, Workspace } from "@astral-sh/ruff-wasm-web";

// DS 在运行时替换参数。格式化期间用不会和源码冲突的标识符保护参数及日期表达式。
export function formatSource(workspace, source) {
  let prefix = "_qd_";
  while (source.includes(prefix)) prefix += "_";
  const values = [];
  const masked = source.replace(/\$\{[\w.-]+\}|\$\[[^\]\r\n]+\]/g, (value) => {
    values.push(value);
    return `${prefix}${values.length}_`;
  });
  const formatted = workspace.format(masked);
  if (!values.length) return formatted;
  let count = 0;
  const result = formatted.replace(new RegExp(`${prefix}(\\d+)_`, "g"), (_, index) => {
    if (Number(index) !== ++count) throw new Error("Invalid placeholder order");
    return values[count - 1];
  });
  if (count !== values.length) throw new Error("Missing placeholder");
  return result;
}

export async function formatPython(source, version) {
  const { default: url } = await import("@astral-sh/ruff-wasm-web/ruff_wasm_bg.wasm?url");
  await init({ module_or_path: url });
  const minor = /^3\.(\d+)(?:\.|$)/.exec(version)?.[1];
  const options = { format: { "quote-style": "preserve" } };
  if (minor) options["target-version"] = `py3${minor}`;
  const workspace = new Workspace(options, PositionEncoding.Utf16);
  try {
    return formatSource(workspace, source);
  } finally {
    workspace.free();
  }
}
