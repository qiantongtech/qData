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
 * @file 字段名自动匹配
 * 从 opBase.js 抽离：匹配与排序只依赖字段名称，旧集成任务与同步任务的字段映射共用同一套规则
 */

/**
 * 左右两侧字段按名称相似度全局配对，配对项按匹配度从高到低排到两侧的同序号行，未匹配字段留在末尾
 * @param {Array<Object>} leftList 左侧字段列表
 * @param {Array<Object>} rightList 右侧字段列表
 * @param {Function} [getName] 取字段名称，默认取 columnName
 * @returns {Object} { left, right } 重排后的两侧列表，配对项的 isChecked 已置 true
 */
export const autoMatchFields = (
  leftList,
  rightList,
  getName = (item) => item.columnName
) => {
  if (!leftList || !leftList.length || !rightList || !rightList.length) {
    return { left: leftList, right: rightList };
  }

  // 去除所有非字母数字字符并转大写
  const cleanName = (name) => {
    return name ? name.replace(/[^a-zA-Z0-9]/g, "").toUpperCase() : "";
  };

  // 计算匹配度指标 (支持双向匹配)
  const getMatchMetrics = (key, text) => {
    const s = cleanName(key);
    const t = cleanName(text);
    if (!s || !t) return null;

    // 内部辅助函数：紧凑度
    const calcCompactness = (src, dest) => {
      let srcIdx = 0;
      let firstIndex = -1;
      let lastIndex = -1;

      for (let destIdx = 0; destIdx < dest.length && srcIdx < src.length; destIdx++) {
        if (src[srcIdx] === dest[destIdx]) {
          if (firstIndex === -1) firstIndex = destIdx;
          lastIndex = destIdx;
          srcIdx++;
        }
      }

      if (srcIdx < src.length) return null; // 未完全匹配

      const span = lastIndex - firstIndex + 1;
      return {
        compactness: span - src.length,
        firstIndex
      };
    };

    // 1. 尝试正向匹配
    const forwardMatch = calcCompactness(s, t);
    if (forwardMatch) {
      return {
        type: 1, // 1: 正向匹配
        compactness: forwardMatch.compactness,
        lengthDiff: Math.abs(s.length - t.length),
        firstIndex: forwardMatch.firstIndex
      };
    }

    // 2. 尝试反向匹配
    const reverseMatch = calcCompactness(t, s);
    if (reverseMatch) {
      return {
        type: 2,
        compactness: reverseMatch.compactness,
        lengthDiff: Math.abs(s.length - t.length),
        firstIndex: reverseMatch.firstIndex
      };
    }

    // 3. 尝试模糊匹配 (字符重叠度/乱序)
    const getCharCount = (str) => {
      const cnt = {};
      for (const c of str) cnt[c] = (cnt[c] || 0) + 1;
      return cnt;
    };
    const sCnt = getCharCount(s);
    const tCnt = getCharCount(t);
    let intersect = 0;
    for (const k in sCnt) {
      if (tCnt[k]) intersect += Math.min(sCnt[k], tCnt[k]);
    }
    const maxLen = Math.max(s.length, t.length);
    const similarity = maxLen ? intersect / maxLen : 0;

    const getLCS = (s1, s2) => {
      const m = s1.length, n = s2.length;
      const dp = Array(m + 1).fill(0).map(() => Array(n + 1).fill(0));
      let maxLen = 0;
      for (let i = 1; i <= m; i++) {
        for (let j = 1; j <= n; j++) {
          if (s1[i - 1] === s2[j - 1]) {
            dp[i][j] = dp[i - 1][j - 1] + 1;
            maxLen = Math.max(maxLen, dp[i][j]);
          }
        }
      }
      return maxLen;
    };

    const lcsLen = getLCS(s, t);
    const lcsSimilarity = maxLen ? lcsLen / maxLen : 0;
    const minLen = Math.min(s.length, t.length);
    const isSignificantLCS = lcsLen >= 3 && minLen > 0 && (lcsLen / minLen >= 0.4);

    const finalSimilarity = Math.max(similarity, lcsSimilarity);

    if (finalSimilarity >= 0.6 || isSignificantLCS) {
      return {
        type: 3, // 
        compactness: 0,
        lengthDiff: Math.abs(s.length - t.length),
        firstIndex: 0,
        similarity: finalSimilarity + (isSignificantLCS ? 0.1 : 0)
      };
    }

    // 4. 尝试乱序全包含 
    let matchCount = 0;
    const tChars = t.split("");
    for (const char of s) {
      const idx = tChars.indexOf(char);
      if (idx !== -1) {
        matchCount++;
        tChars.splice(idx, 1); // 避免重复匹配
      }
    }
    const coverage = s.length ? matchCount / s.length : 0;

    // 阈值：70% 包含 (0.7)
    if (coverage >= 0.7) {
      return {
        type: 4,
        compactness: 0,
        lengthDiff: Math.abs(s.length - t.length),
        firstIndex: 0,
        similarity: coverage
      };
    }

    return null;
  };

  const usedRight = new Set();
  const usedLeft = new Set();
  const matchedPairs = [];
  const allPotentialMatches = []; // 存放所有可能的匹配组合

  // 1. 计算所有可能的匹配组合
  leftList.forEach((leftItem) => {
    rightList.forEach((rightItem) => {
      const metrics = getMatchMetrics(getName(leftItem), getName(rightItem));
      if (metrics) {
        allPotentialMatches.push({
          left: leftItem,
          right: rightItem,
          metrics
        });
      }
    });
  });

  // 计算匹配质量得分
  const calculateMatchScore = (metrics) => {
    let score = 0;

    if (metrics.type === 1) {
      if (metrics.compactness === 0) {
        score = 1000 - metrics.lengthDiff;
      } else {
        score = 800 - metrics.compactness;
      }
    } else if (metrics.type === 2) {

      score = 600 - metrics.lengthDiff;
    } else if (metrics.type === 3) {
      score = 400 + (metrics.similarity * 100);
    } else if (metrics.type === 4) {
      score = 10 + (metrics.similarity * 100);
    }
    return score;
  };

  // 2. 对所有组合进行全局排序
  allPotentialMatches.sort((a, b) => {
    const scoreA = calculateMatchScore(a.metrics);
    const scoreB = calculateMatchScore(b.metrics);

    if (scoreA !== scoreB) {
      return scoreB - scoreA; // 降序
    }
    return a.metrics.firstIndex - b.metrics.firstIndex;
  });

  allPotentialMatches.forEach((match) => {
    if (!usedLeft.has(match.left) && !usedRight.has(match.right)) {
      usedLeft.add(match.left);
      usedRight.add(match.right);

      match.left.isChecked = true;
      match.right.isChecked = true;
      matchedPairs.push({
        left: match.left,
        right: match.right,
        type: match.metrics.type,
        score: calculateMatchScore(match.metrics) // 记录分数
      });
    }
  });

  // 4. 排序：完全按照匹配分数降序排列
  // 匹配越低的越往下
  matchedPairs.sort((a, b) => {
    // 如果分数有显著差异，按分数降序
    if (Math.abs(a.score - b.score) > 0.01) {
      return b.score - a.score;
    }
    // 分数相同时，按 leftList 原始顺序
    return leftList.indexOf(a.left) - leftList.indexOf(b.left);
  });

  // 找出 Left 未匹配的项
  const leftUnmatched = [];
  leftList.forEach((item) => {
    if (!usedLeft.has(item)) {
      item.isChecked = false;
      leftUnmatched.push(item);
    }
  });

  // 找出 Right 未匹配的项
  const rightUnmatched = [];
  rightList.forEach((item) => {
    if (!usedRight.has(item)) {
      rightUnmatched.push(item);
    }
  });
  // 构建新的列表  匹配的项放在最前面
  const newLeft = [...matchedPairs.map((p) => p.left), ...leftUnmatched];
  const newRight = [...matchedPairs.map((p) => p.right), ...rightUnmatched];

  return { left: newLeft, right: newRight };
};
