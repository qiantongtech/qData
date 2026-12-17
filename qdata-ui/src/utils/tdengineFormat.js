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

export const isTDengineType = (type) =>
  String(type || "").toLowerCase() === "tdengine";

const timestampColumnPattern =
  /(^|_)(ts|time|timestamp|date|datetime|dt|tm)($|_)|idtm$/i;

const toTimestampMilliseconds = (value) => {
  if (value === null || value === undefined || value === "") return null;
  const text = String(value).trim();
  if (!/^\d{10,19}$/.test(text)) return null;
  const numberValue = Number(text);
  if (!Number.isFinite(numberValue)) return null;
  if (text.length === 10) return numberValue * 1000;
  if (text.length === 13) return numberValue;
  if (text.length === 16) return Math.floor(numberValue / 1000);
  if (text.length === 19) return Math.floor(numberValue / 1000000);
  return null;
};

const formatTDengineTimestamp = (value) => {
  const timestamp = toTimestampMilliseconds(value);
  if (!timestamp) return value ?? "-";
  const date = new Date(timestamp + 8 * 60 * 60 * 1000);
  if (Number.isNaN(date.getTime())) return value ?? "-";
  return `${date.toISOString().replace("Z", "")}+08:00`;
};

const isFloatPrecisionArtifact = (value) => {
  if (value === null || value === undefined || value === "") return false;
  const text = String(value).trim();
  if (!/^-?\d+\.\d{8,}$/.test(text)) return false;
  const decimal = text.split(".")[1] || "";
  return /0{5,}|9{5,}/.test(decimal);
};

const formatTDengineFloat = (value) => {
  const numberValue = Number(value);
  if (!Number.isFinite(numberValue)) return value ?? "-";
  return parseFloat(numberValue.toPrecision(7)).toString();
};

export const formatTDengineCellValue = (value, column) => {
  if (
    timestampColumnPattern.test(String(column || "")) &&
    toTimestampMilliseconds(value) !== null
  ) {
    return formatTDengineTimestamp(value);
  }
  if (isFloatPrecisionArtifact(value)) {
    return formatTDengineFloat(value);
  }
  return value ?? "-";
};
