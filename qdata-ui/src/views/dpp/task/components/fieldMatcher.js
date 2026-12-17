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
 * @file 字段智能匹配
 * @description 为目标字段推荐来源字段: 名称(拆词/缩写/同义词/字符串相似度)、注释、类型兼容、主键综合打分,
 * 再做一对一全局分配。目标字段名大多无意义(a/b/c、col1)时, 退回按字段顺序对齐。
 * 纯函数, 不依赖 Vue, 只产出推荐结果, 是否采纳由调用方决定。
 */

import { checkConversion, parseFieldType } from "./fieldTypeCheck.js";

// 低于该分数不推荐
export const MATCH_THRESHOLD = 0.45;
const HIGH_SCORE = 0.8;
const MEDIUM_SCORE = 0.6;
// 第二候选与最佳候选分差小于该值时视为有歧义, 不判高置信
const AMBIGUOUS_GAP = 0.04;
// 按顺序对齐时的基础分: 只到中置信, 必须用户确认
const POSITION_SCORE = 0.62;
// 全局最优分配的规模上限, 超过退回贪心
const HUNGARIAN_LIMIT = 400;

// 同义词/缩写组: 组内任一写法归一到第一个词
const SYNONYM_GROUPS = [
  ["code", "cd", "cde"],
  ["time", "tm"],
  ["timestamp", "ts"],
  ["date", "dt"],
  ["name", "nm", "nme"],
  ["number", "no", "num", "nbr"],
  ["type", "tp", "typ"],
  ["amount", "amt", "amnt"],
  ["quantity", "qty"],
  ["count", "cnt"],
  ["begin", "bgn", "beg", "start", "strt"],
  ["end", "fin", "finish"],
  ["address", "addr", "adr"],
  ["description", "desc", "dsc"],
  ["create", "crt", "created", "creat"],
  ["update", "upd", "updated", "modify", "modified", "mdf"],
  ["status", "stat", "sts", "state"],
  ["flag", "flg", "ind", "indicator"],
  ["remark", "rmk", "memo", "note", "notes"],
  ["object", "obj"],
  ["user", "usr"],
  ["organization", "org", "organ"],
  ["department", "dept", "dep"],
  ["phone", "tel", "telephone", "mobile", "mob"],
  ["email", "mail"],
  ["sequence", "seq"],
  ["version", "ver"],
  ["value", "val"],
  ["price", "prc"],
  ["total", "tot"],
  ["level", "lvl"],
  ["delete", "del", "deleted"],
  ["card", "crd"],
  ["customer", "cust", "cus", "client"],
  ["person", "psn"],
  ["account", "acct", "acc"],
  ["balance", "bal"],
  ["year", "yr"],
  ["month", "mth"],
  ["group", "grp"],
  ["source", "src"],
  ["target", "tgt", "dest"],
  ["message", "msg"],
  ["image", "img", "pic", "picture"],
  ["index", "idx"],
  ["category", "cat", "catg"],
  ["gender", "sex"],
  ["birthday", "birth", "bday", "brth"],
  ["certificate", "cert"],
  ["operator", "oper", "opr"],
  ["transaction", "trans", "txn", "trd", "trade"],
  ["batch", "bat"],
  ["system", "sys"],
  ["parent", "prnt"],
  ["product", "prod"],
  ["province", "prov"],
  ["company", "comp", "corp"],
  ["branch", "brch"],
  ["employee", "emp", "staff"],
  ["approve", "appr"],
  ["check", "chk"],
  ["effective", "eff"],
  ["expire", "exp"],
  ["password", "pwd"],
  ["identifier", "id"],
];

// 仅用于把连写的大写缩写(CARDCD/BGNTM)切开的常见词, 不参与同义归一
const EXTRA_WORDS = [
  "info", "order", "item", "goods", "store", "shop", "city", "country", "area",
  "region", "zone", "title", "content", "text", "url", "path", "file", "size",
  "max", "min", "avg", "last", "first", "next", "prev", "login", "token", "sign",
  "pay", "fee", "cost", "tax", "score", "grade", "class", "school", "bank",
  "fax", "zip", "post", "valid", "open", "close", "audit", "apply", "biz",
  "serial", "task", "job", "log", "data", "key", "unit", "sub", "main", "short",
  "full", "alias", "nick", "real", "home", "work", "age", "rate", "day", "week",
  "hour", "minute", "second", "sum", "avg", "list", "detail", "dtl", "rel",
  "ref", "map", "std", "mark", "role", "dict", "label", "tag", "lat", "lng",
  "lon", "geo", "plan", "real", "act", "actual", "dept", "card", "id", "pk",
];

const CANONICAL = new Map();
SYNONYM_GROUPS.forEach((group) => group.forEach((word) => CANONICAL.set(word, group[0])));

const DICTIONARY = new Set([...CANONICAL.keys(), ...EXTRA_WORDS]);
const MAX_WORD_LENGTH = Math.max(...[...DICTIONARY].map((word) => word.length));

// 字段名常见的无意义前缀
const NOISE_PREFIXES = new Set(["f", "c", "t", "col", "fld", "field"]);

const CJK = /[一-龥]/;

// ------------------------------------------------------------------ 文本工具

function normalize(text) {
  return String(text ?? "").replace(/[^a-zA-Z0-9一-龥]/g, "").toLowerCase();
}

function canonical(token) {
  return CANONICAL.get(token) ?? token;
}

/**
 * 把连写的单词按词典切分(要求完全覆盖, 词数最少), 如 cardcd → card cd; 切不开返回原词
 * @param {String} token 小写单词
 * @returns {Array<String>}
 */
function segment(token) {
  if (token.length < 4 || DICTIONARY.has(token) || /\d/.test(token)) return [token];
  const best = new Array(token.length + 1).fill(null);
  best[0] = [];
  for (let end = 1; end <= token.length; end += 1) {
    for (let start = Math.max(0, end - MAX_WORD_LENGTH); start < end; start += 1) {
      const word = token.slice(start, end);
      if (best[start] === null || word.length < 2 || !DICTIONARY.has(word)) continue;
      const candidate = [...best[start], word];
      if (best[end] === null || candidate.length < best[end].length) best[end] = candidate;
    }
  }
  return best[token.length] ?? [token];
}

/**
 * 字段名拆词: 驼峰、下划线等分隔符、字母数字边界, 再切开连写缩写; 去掉 f_/c_/col_ 这类前缀
 * @param {String} name 字段名
 * @returns {Array<String>} 小写词
 */
function tokenize(name) {
  const raw = String(name ?? "")
    .replace(/([a-z0-9])([A-Z])/g, "$1 $2")
    .replace(/([A-Z]+)([A-Z][a-z])/g, "$1 $2")
    .replace(/([a-zA-Z])(\d)/g, "$1 $2")
    .replace(/(\d)([a-zA-Z])/g, "$1 $2")
    .toLowerCase()
    .split(/[^a-z0-9]+/)
    .filter(Boolean);
  const tokens = raw.flatMap(segment);
  return tokens.length > 1 && NOISE_PREFIXES.has(tokens[0]) ? tokens.slice(1) : tokens;
}

// 辅音骨架: 首字母保留, 其后去元音, begin → bgn
function skeleton(token) {
  return token[0] + token.slice(1).replace(/[aeiou]/g, "");
}

function isSubsequence(short, long) {
  let index = 0;
  for (const char of long) {
    if (char === short[index]) index += 1;
    if (index === short.length) return true;
  }
  return false;
}

export function jaroWinkler(a, b) {
  if (!a || !b) return 0;
  if (a === b) return 1;
  const window = Math.max(0, Math.floor(Math.max(a.length, b.length) / 2) - 1);
  const matchedA = new Array(a.length).fill(false);
  const matchedB = new Array(b.length).fill(false);
  let matches = 0;
  for (let i = 0; i < a.length; i += 1) {
    const from = Math.max(0, i - window);
    const to = Math.min(b.length - 1, i + window);
    for (let j = from; j <= to; j += 1) {
      if (matchedB[j] || a[i] !== b[j]) continue;
      matchedA[i] = matchedB[j] = true;
      matches += 1;
      break;
    }
  }
  if (!matches) return 0;
  let transpositions = 0;
  let k = 0;
  for (let i = 0; i < a.length; i += 1) {
    if (!matchedA[i]) continue;
    while (!matchedB[k]) k += 1;
    if (a[i] !== b[k]) transpositions += 1;
    k += 1;
  }
  const jaro =
    (matches / a.length + matches / b.length + (matches - transpositions / 2) / matches) / 3;
  let prefix = 0;
  while (prefix < Math.min(4, a.length, b.length) && a[prefix] === b[prefix]) prefix += 1;
  return jaro + prefix * 0.1 * (1 - jaro);
}

/**
 * 两个词的相似度: 同义 1, 缩写(前缀/辅音骨架/子序列) 0.7~0.85, 拼写接近按 Jaro-Winkler 打折
 */
const tokenCache = new Map();

function tokenSimilarity(a, b) {
  const key = a < b ? `${a} ${b}` : `${b} ${a}`;
  if (!tokenCache.has(key)) {
    if (tokenCache.size > 50000) tokenCache.clear();
    tokenCache.set(key, computeTokenSimilarity(a, b));
  }
  return tokenCache.get(key);
}

function computeTokenSimilarity(a, b) {
  if (a === b || canonical(a) === canonical(b)) return 1;
  if (/\d/.test(a) || /\d/.test(b)) return 0;
  const [short, long] = a.length <= b.length ? [a, b] : [b, a];
  if (short[0] !== long[0]) return 0;
  if (short.length >= 3 && long.startsWith(short)) return 0.85;
  if (short.length >= 2 && skeleton(short) === skeleton(long)) return 0.8;
  if (short.length >= 2 && short.length / long.length >= 0.5 && isSubsequence(short, long)) {
    return 0.7;
  }
  const jw = jaroWinkler(a, b);
  return jw >= 0.9 ? jw * 0.8 : 0;
}

// 词集合相似度: 双向取最佳匹配后平均
function tokensSimilarity(left, right) {
  if (!left.length || !right.length) return 0;
  const best = (from, to) =>
    from.reduce((sum, token) => sum + Math.max(...to.map((other) => tokenSimilarity(token, other))), 0);
  return (best(left, right) + best(right, left)) / (left.length + right.length);
}

function bigrams(text) {
  if (text.length < 2) return text ? [text] : [];
  const grams = [];
  for (let i = 0; i < text.length - 1; i += 1) grams.push(text.slice(i, i + 2));
  return grams;
}

// 文本相似度(Dice 系数), 中文注释按两字一组
function textSimilarity(left, right) {
  if (!left || !right) return 0;
  if (left === right) return 1;
  // 一方注释完整包含另一方(如 姓名 / 人员姓名), 视为高度相近
  const [short, long] = left.length <= right.length ? [left, right] : [right, left];
  const contained = short.length >= 2 && long.includes(short) ? 0.6 + 0.3 * (short.length / long.length) : 0;
  const a = bigrams(left);
  const counts = new Map();
  bigrams(right).forEach((gram) => counts.set(gram, (counts.get(gram) ?? 0) + 1));
  let common = 0;
  a.forEach((gram) => {
    const count = counts.get(gram);
    if (!count) return;
    common += 1;
    counts.set(gram, count - 1);
  });
  return Math.max(contained, (2 * common) / (a.length + bigrams(right).length));
}

// 目标字段名是否无意义: 单个字母、两位以内、col1/field_2/f01 这类
function isMeaningless(name) {
  const text = normalize(name);
  return !CJK.test(text) && (text.length <= 2 || /^(col|column|field|fld|f|c)\d+$/.test(text));
}

// ------------------------------------------------------------------ 特征与打分

function featureOf(field, index) {
  const name = normalize(field.name);
  const tokens = tokenize(field.name);
  return {
    field,
    index,
    name,
    tokens,
    canonicalKey: tokens.map(canonical).join(" "),
    cjkName: CJK.test(name) ? name : "",
    comment: normalize(field.comment),
    kind: parseFieldType(field)?.kind ?? null,
    meaningless: isMeaningless(field.name),
  };
}

function nameScore(source, sink) {
  if (!source.name || !sink.name) return { value: 0 };
  if (source.name === sink.name) return { value: 1, reason: "名称相同" };
  if (source.canonicalKey && source.canonicalKey === sink.canonicalKey) {
    return { value: 0.95, reason: `名称等价（${sink.canonicalKey}）` };
  }
  if (source.cjkName || sink.cjkName) {
    const value = textSimilarity(source.name, sink.name);
    return { value, reason: value >= MATCH_THRESHOLD ? "名称相近" : "" };
  }
  const value =
    0.75 * tokensSimilarity(source.tokens, sink.tokens) +
    0.25 * jaroWinkler(source.name, sink.name);
  return { value, reason: value >= MATCH_THRESHOLD ? "名称相近" : "" };
}

// 注释互比, 中文名的字段也拿名称与对方注释比
function commentScore(source, sink) {
  const pairs = [
    [source.comment, sink.comment],
    [source.comment, sink.cjkName],
    [source.cjkName, sink.comment],
  ].filter(([left, right]) => left && right);
  if (!pairs.length) return null;
  return Math.max(...pairs.map(([left, right]) => textSimilarity(left, right)));
}

function typeAdjust(source, sink) {
  // 可空性不属于类型匹配, 不参与打分
  const { level } = checkConversion({ ...source.field, nullable: undefined }, sink.field);
  if (level === "danger") return { excluded: true };
  if (level === "warning") return { value: -0.1, reason: "类型有转换风险" };
  if (level === "success") {
    return source.kind && source.kind === sink.kind
      ? { value: 0.05, reason: "类型一致" }
      : { value: 0.02 };
  }
  return { value: 0 };
}

function clamp(value) {
  return Math.max(0, Math.min(1, value));
}

/**
 * 预处理两端字段, 返回打分器; 同一组字段可反复打分, 不重复拆词
 * @param {Array<Object>} sourceFields 来源字段 { id, name, type, length, scale, primaryKey, comment }
 * @param {Array<Object>} sinkFields 目标字段, 结构同上
 * @returns {Object} { score(sink, source) → { score, reasons } | null(类型不兼容), positional }
 */
export function createMatcher(sourceFields, sinkFields) {
  const sources = new Map(sourceFields.map((field, index) => [field.id, featureOf(field, index)]));
  const sinks = new Map(sinkFields.map((field, index) => [field.id, featureOf(field, index)]));
  const sinkList = [...sinks.values()];
  // 目标名过半无意义时启用顺序对齐
  const positional =
    sinkList.length > 0 &&
    sinkList.filter((sink) => sink.meaningless).length / sinkList.length >= 0.5;
  const cache = new Map();
  // 类型校验只取决于类型/长度/精度, 字段多但类型组合少, 按组合缓存
  const typeCache = new Map();
  const typeKey = ({ field }) => `${field.type}|${field.length}|${field.scale}`;
  function typeOf(source, sink) {
    const key = `${typeKey(source)}>${typeKey(sink)}`;
    if (!typeCache.has(key)) typeCache.set(key, typeAdjust(source, sink));
    return typeCache.get(key);
  }

  function compute(sink, source) {
    const name = nameScore(source, sink);
    const type = typeOf(source, sink);
    if (type.excluded) {
      // 同名但类型不兼容仍给出推荐(与原同名映射一致), 只到中置信, 交由校验结果提示
      // 分数需高于其他中置信候选, 避免同名来源被别的目标抢走
      return name.value === 1 ? { score: 0.78, reasons: ["名称相同", "类型不兼容"] } : null;
    }
    const reasons = [];
    const comment = commentScore(source, sink);
    let semantic = name.value;
    if (name.reason) reasons.push(name.reason);
    if (comment !== null && comment >= MATCH_THRESHOLD) reasons.push("注释相近");
    if (comment !== null) {
      // 名称与注释取强者, 两者都像时再加一点
      semantic = Math.max(name.value, comment) + 0.1 * Math.min(name.value, comment);
    }
    if (name.value === 1) semantic = 1;

    let score = semantic + type.value;
    if (type.reason && semantic >= 0.3) reasons.push(type.reason);
    if (source.field.primaryKey && sink.field.primaryKey) {
      score += 0.05;
      if (semantic >= 0.3) reasons.push("均为主键");
    } else if (source.field.primaryKey !== sink.field.primaryKey && semantic < 1) {
      score -= 0.03;
    }
    if (positional && sink.meaningless && source.index === sink.index) {
      const byPosition = POSITION_SCORE + type.value;
      if (byPosition > score) {
        score = byPosition;
        reasons.unshift("按字段顺序对齐");
      }
    }
    // 分配时用未截断的分数, 让「同名」能压过「等价」; 展示时再截断到 0~1
    return { score, reasons };
  }

  function score(sinkField, sourceField) {
    const key = `${sinkField.id}\u0000${sourceField.id}`;
    if (!cache.has(key)) {
      const sink = sinks.get(sinkField.id);
      const source = sources.get(sourceField.id);
      cache.set(key, sink && source ? compute(sink, source) : null);
    }
    return cache.get(key);
  }

  return { score, positional };
}

// ------------------------------------------------------------------ 分配

/**
 * 匈牙利算法求最大权一对一匹配; weights[i][j] ≥ 0, 0 表示不配
 * @returns {Array<Number>} 每行分到的列, -1 表示未分配
 */
function hungarian(weights) {
  const rows = weights.length;
  const cols = weights[0]?.length ?? 0;
  if (!rows || !cols) return [];
  const transposed = rows > cols;
  const n = transposed ? cols : rows;
  const m = transposed ? rows : cols;
  const cost = (i, j) => -(transposed ? weights[j - 1][i - 1] : weights[i - 1][j - 1]);
  const u = new Array(n + 1).fill(0);
  const v = new Array(m + 1).fill(0);
  const p = new Array(m + 1).fill(0);
  const way = new Array(m + 1).fill(0);
  for (let i = 1; i <= n; i += 1) {
    p[0] = i;
    let j0 = 0;
    const minv = new Array(m + 1).fill(Infinity);
    const used = new Array(m + 1).fill(false);
    do {
      used[j0] = true;
      const i0 = p[j0];
      let delta = Infinity;
      let j1 = 0;
      for (let j = 1; j <= m; j += 1) {
        if (used[j]) continue;
        const current = cost(i0, j) - u[i0] - v[j];
        if (current < minv[j]) {
          minv[j] = current;
          way[j] = j0;
        }
        if (minv[j] < delta) {
          delta = minv[j];
          j1 = j;
        }
      }
      for (let j = 0; j <= m; j += 1) {
        if (used[j]) {
          u[p[j]] += delta;
          v[j] -= delta;
        } else {
          minv[j] -= delta;
        }
      }
      j0 = j1;
    } while (p[j0] !== 0);
    do {
      const j1 = way[j0];
      p[j0] = p[j1];
      j0 = j1;
    } while (j0);
  }
  const assignment = new Array(rows).fill(-1);
  for (let j = 1; j <= m; j += 1) {
    if (!p[j]) continue;
    if (transposed) assignment[j - 1] = p[j] - 1;
    else assignment[p[j] - 1] = j - 1;
  }
  return assignment;
}

// 大规模时按分数从高到低贪心
function greedy(weights) {
  const pairs = [];
  weights.forEach((row, i) => row.forEach((weight, j) => weight > 0 && pairs.push([weight, i, j])));
  pairs.sort((a, b) => b[0] - a[0]);
  const assignment = new Array(weights.length).fill(-1);
  const takenCols = new Set();
  pairs.forEach(([, i, j]) => {
    if (assignment[i] !== -1 || takenCols.has(j)) return;
    assignment[i] = j;
    takenCols.add(j);
  });
  return assignment;
}

/**
 * 为未映射的目标字段推荐来源字段: 已映射的目标与已占用的来源都不参与, 不改动已有映射
 * @param {Object} options
 * @param {Array<Object>} options.sourceFields 来源字段
 * @param {Array<Object>} options.sinkFields 目标字段
 * @param {Array<Object>} options.mappings 已有映射 { sourceFieldId, sinkFieldId }
 * @param {Object} [options.matcher] createMatcher 的结果, 不传则新建
 * @returns {Array<Object>} 按目标字段顺序 { sink, source, score, confidence: high|medium|low, reasons }
 */
export function matchFields({ sourceFields, sinkFields, mappings = [], matcher }) {
  const scorer = matcher ?? createMatcher(sourceFields, sinkFields);
  const mappedSinks = new Set(mappings.map((item) => item.sinkFieldId));
  const usedSources = new Set(mappings.map((item) => item.sourceFieldId));
  const sinks = sinkFields.filter((field) => !mappedSinks.has(field.id));
  const sources = sourceFields.filter((field) => !usedSources.has(field.id));
  if (!sinks.length || !sources.length) return [];

  const results = sinks.map((sink) =>
    sources.map((source) => {
      const result = scorer.score(sink, source);
      return result && result.score >= MATCH_THRESHOLD ? result : null;
    })
  );
  const weights = results.map((row) => row.map((result) => result?.score ?? 0));
  const assignment =
    sinks.length <= HUNGARIAN_LIMIT && sources.length <= HUNGARIAN_LIMIT
      ? hungarian(weights)
      : greedy(weights);

  const assignedCols = new Set(assignment.filter((j) => j >= 0));
  return sinks
    .map((sink, i) => {
      const j = assignment[i];
      const result = j >= 0 ? results[i][j] : null;
      if (!result) return null;
      // 歧义只看仍空闲的候选: 已分给其他目标的来源不算
      const runnerUp = Math.max(
        0,
        ...weights[i].filter((_, k) => k !== j && !assignedCols.has(k))
      );
      const ambiguous = result.score - runnerUp < AMBIGUOUS_GAP;
      let confidence = "low";
      if (result.score >= HIGH_SCORE && !ambiguous) confidence = "high";
      else if (result.score >= MEDIUM_SCORE) confidence = "medium";
      const reasons = ambiguous ? [...result.reasons, "存在相近候选"] : result.reasons;
      return { sink, source: sources[j], score: clamp(result.score), confidence, reasons };
    })
    .filter(Boolean);
}
