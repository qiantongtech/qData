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

export const syncVolumeDictTypes = {
  DATAX: "sync_datax",
  SPARK: "sync_spark",
  FLINK: "sync_flink",
};

// 兼容未填写备注编码的既有字典；不依赖字典排序推断档位。
const labelKeys = {
  "1GB以内": "LT_1GB",
  "1GB～10GB": "1GB_10GB",
  "10GB～100GB": "10GB_100GB",
  "100GB以上": "GTE_100GB",
};

export function getSyncVolumeOptions(items = []) {
  const seen = new Set();
  return items.flatMap((item) => {
    const label = String(item.label ?? "");
    const normalizedLabel = label.replace(/\s/g, "").replace(/[~〜—–-]/g, "～");
    const key = String(item.remark ?? "").trim() || labelKeys[normalizedLabel];
    if (!key || seen.has(key)) return [];
    seen.add(key);
    return [{ key, label, value: item.value }];
  });
}

// 只映射当前引擎实际支持的资源字段；校验全部通过后才交给表单原子更新。
export function parseSyncVolumeConfig(engine, value) {
  let config = typeof value === "string" ? JSON.parse(value) : value;
  // Accept values that were accidentally JSON-encoded twice in the dictionary.
  if (typeof config === "string") config = JSON.parse(config);
  if (!config || typeof config !== "object" || Array.isArray(config)) return {};
  const normalizeKey = (key) => String(key).toLowerCase().replace(/[\s_-]/g, "");
  const valueOf = (...keys) => {
    for (const key of keys) {
      const actualKey = Object.keys(config).find((item) => normalizeKey(item) === normalizeKey(key));
      if (actualKey !== undefined) return config[actualKey];
    }
    return undefined;
  };
  const dataXMemory = (key) => {
    const value = valueOf(key);
    if (value === undefined || value === null || value === "") return value;
    const text = String(value).trim().replace(/\s+/g, "");
    const match = text.match(/^(.*?)(mb|gb|m|g)?$/i);
    if (!match) return text;
    const unit = match[2]?.toLowerCase();
    return `${match[1]}${unit?.startsWith("g") ? "g" : "m"}`;
  };
  const compact = (fields) => Object.fromEntries(
    Object.entries(fields).filter(([, item]) => item !== undefined && item !== null)
  );
  if (engine === "DATAX") {
    return compact({
      xms: dataXMemory("xms"),
      xmx: dataXMemory("xmx"),
      dataXChannel: valueOf("ch", "channel", "dataXChannel"),
    });
  }
  if (engine === "SPARK") {
    return compact({
      driverCores: valueOf("dc"), driverMemory: valueOf("dm"),
      numExecutors: valueOf("ec"), executorCores: valueOf("cc"),
      executorMemory: valueOf("em"),
    });
  }
  if (engine === "FLINK") {
    return compact({
      jobManagerMemory: valueOf("jm"), taskManagerMemory: valueOf("tm"),
      taskManager: valueOf("tc"), slot: valueOf("sc"), parallelism: valueOf("p"),
    });
  }
  throw new Error("当前执行引擎不支持资源预设");
}
