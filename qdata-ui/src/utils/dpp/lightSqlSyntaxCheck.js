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
 * 数据开发离线脚本编辑器使用的轻量 SQL 语法检查。
 * 供数据开发编辑页和脚本模板编辑页共用，保持两处状态栏口径一致。
 */

const SQL_STATEMENT_START_KEYWORDS = new Set([
  "SELECT",
  "WITH",
  "INSERT",
  "UPDATE",
  "DELETE",
  "CREATE",
  "DROP",
  "ALTER",
  "TRUNCATE",
  "MERGE",
  "EXPLAIN",
  "DESCRIBE",
  "SHOW",
  "USE",
]);
const SQL_KEYWORDS = new Set([
  ...SQL_STATEMENT_START_KEYWORDS,
  "ADD",
  "ALL",
  "AND",
  "AS",
  "ASC",
  "BETWEEN",
  "BY",
  "CASE",
  "CAST",
  "COLUMN",
  "COLUMNS",
  "DATABASE",
  "DATABASES",
  "DESC",
  "DISTINCT",
  "ELSE",
  "END",
  "EXISTS",
  "FALSE",
  "FROM",
  "FULL",
  "GROUP",
  "HAVING",
  "IF",
  "IN",
  "INNER",
  "INTO",
  "IS",
  "JOIN",
  "LEFT",
  "LIKE",
  "LIMIT",
  "NOT",
  "NULL",
  "ON",
  "OR",
  "ORDER",
  "OUTER",
  "OVER",
  "PARTITION",
  "RIGHT",
  "ROW",
  "ROWS",
  "SET",
  "TABLE",
  "TABLES",
  "THEN",
  "TRUE",
  "UNION",
  "VALUES",
  "VIEW",
  "WHEN",
  "WHERE",
  "WINDOW",
]);
const SQL_DATA_TYPES = new Set([
  "ARRAY",
  "BIGINT",
  "BINARY",
  "BIT",
  "BLOB",
  "BOOLEAN",
  "BOOL",
  "BYTE",
  "BYTES",
  "CHAR",
  "CHARACTER",
  "CLOB",
  "DATE",
  "DATETIME",
  "DEC",
  "DECIMAL",
  "DOUBLE",
  "FLOAT",
  "INT",
  "INTEGER",
  "INTERVAL",
  "LONG",
  "MAP",
  "MULTISET",
  "NCHAR",
  "NUMBER",
  "NUMERIC",
  "NVARCHAR",
  "NVARCHAR2",
  "REAL",
  "ROW",
  "SHORT",
  "SMALLINT",
  "STRING",
  "TEXT",
  "TIME",
  "TIMESTAMP",
  "TINYINT",
  "VARBINARY",
  "VARCHAR",
  "VARCHAR2",
]);
const SQL_ALLOWED_IDENTIFIERS = new Set([
  "DBTABLE",
  "DRIVER",
  "FETCHSIZE",
  "LOWERBOUND",
  "NUMPARTITIONS",
  "PARTITIONCOLUMN",
  "PASSWORD",
  "QUERY",
  "URL",
  "UPPERBOUND",
  "USER",
]);
const SQL_KEYWORD_SUGGESTIONS = [
  "SELECT",
  "FROM",
  "WHERE",
  "INSERT",
  "INTO",
  "UPDATE",
  "DELETE",
  "CREATE",
  "TABLE",
  "DROP",
  "ALTER",
  "JOIN",
  "LEFT",
  "RIGHT",
  "INNER",
  "OUTER",
  "GROUP",
  "ORDER",
  "HAVING",
  "LIMIT",
  "VALUES",
  "WITH",
  "UNION",
  "DISTINCT",
  "PARTITION",
  "OVER",
];

function getLineStartIndexes(text = "") {
  const starts = [0];
  for (let index = 0; index < text.length; index += 1) {
    if (text[index] === "\n") {
      starts.push(index + 1);
    }
  }
  return starts;
}

function getPositionByIndex(lineStarts, index) {
  let low = 0;
  let high = lineStarts.length - 1;
  while (low <= high) {
    const mid = Math.floor((low + high) / 2);
    if (lineStarts[mid] <= index) {
      low = mid + 1;
    } else {
      high = mid - 1;
    }
  }
  const lineIndex = Math.max(0, high);
  return {
    line: lineIndex + 1,
    column: index - lineStarts[lineIndex] + 1,
  };
}

function createSyntaxIssue(
  lineStarts,
  startIndex,
  endIndex,
  message,
  severity = "error"
) {
  const start = getPositionByIndex(lineStarts, startIndex);
  const end = getPositionByIndex(
    lineStarts,
    Math.max(startIndex + 1, endIndex)
  );
  return {
    line: start.line,
    column: start.column,
    endLine: end.line,
    endColumn: Math.max(end.column, start.column + 1),
    message,
    severity,
  };
}

function sanitizeSqlForLightCheck(sqlText = "") {
  const chars = Array.from(sqlText);
  const issues = [];
  const lineStarts = getLineStartIndexes(sqlText);
  const stack = [];
  let index = 0;
  let stringQuote = "";
  let stringStart = 0;
  let blockCommentStart = -1;
  while (index < chars.length) {
    const char = chars[index];
    const next = chars[index + 1];
    if (stringQuote) {
      if (char === "\n") {
        issues.push(
          createSyntaxIssue(lineStarts, stringStart, index, "引号未闭合")
        );
        stringQuote = "";
        index += 1;
        continue;
      }
      chars[index] = char === "\n" ? "\n" : " ";
      if (char === stringQuote) {
        if (next === stringQuote) {
          chars[index + 1] = " ";
          index += 2;
          continue;
        }
        stringQuote = "";
      }
      index += 1;
      continue;
    }
    if (blockCommentStart > -1) {
      chars[index] = char === "\n" ? "\n" : " ";
      if (char === "*" && next === "/") {
        chars[index + 1] = " ";
        blockCommentStart = -1;
        index += 2;
        continue;
      }
      index += 1;
      continue;
    }
    if (char === "-" && next === "-") {
      chars[index] = " ";
      chars[index + 1] = " ";
      index += 2;
      while (index < chars.length && chars[index] !== "\n") {
        chars[index] = " ";
        index += 1;
      }
      continue;
    }
    if (char === "/" && next === "*") {
      blockCommentStart = index;
      chars[index] = " ";
      chars[index + 1] = " ";
      index += 2;
      continue;
    }
    if (char === "'" || char === '"' || char === "`") {
      stringQuote = char;
      stringStart = index;
      chars[index] = " ";
      index += 1;
      continue;
    }
    if (char === "(") {
      stack.push(index);
    } else if (char === ")") {
      if (stack.length) {
        stack.pop();
      } else {
        issues.push(
          createSyntaxIssue(
            lineStarts,
            index,
            index + 1,
            "括号未匹配：多余的右括号"
          )
        );
      }
    }
    index += 1;
  }
  if (stringQuote) {
    issues.push(
      createSyntaxIssue(lineStarts, stringStart, stringStart + 1, "引号未闭合")
    );
  }
  if (blockCommentStart > -1) {
    issues.push(
      createSyntaxIssue(
        lineStarts,
        blockCommentStart,
        blockCommentStart + 2,
        "块注释未闭合"
      )
    );
  }
  stack.forEach((startIndex) => {
    issues.push(
      createSyntaxIssue(lineStarts, startIndex, startIndex + 1, "括号未闭合")
    );
  });
  return {
    sanitized: chars.join(""),
    issues,
    lineStarts,
  };
}

function getDamerauDistance(source = "", target = "") {
  const a = source.toUpperCase();
  const b = target.toUpperCase();
  const dp = Array.from({ length: a.length + 1 }, () =>
    Array(b.length + 1).fill(0)
  );
  for (let i = 0; i <= a.length; i += 1) dp[i][0] = i;
  for (let j = 0; j <= b.length; j += 1) dp[0][j] = j;
  for (let i = 1; i <= a.length; i += 1) {
    for (let j = 1; j <= b.length; j += 1) {
      const cost = a[i - 1] === b[j - 1] ? 0 : 1;
      dp[i][j] = Math.min(
        dp[i - 1][j] + 1,
        dp[i][j - 1] + 1,
        dp[i - 1][j - 1] + cost
      );
      if (i > 1 && j > 1 && a[i - 1] === b[j - 2] && a[i - 2] === b[j - 1]) {
        dp[i][j] = Math.min(dp[i][j], dp[i - 2][j - 2] + 1);
      }
    }
  }
  return dp[a.length][b.length];
}

function findSimilarSqlKeyword(word = "") {
  const upper = word.toUpperCase();
  if (
    SQL_KEYWORDS.has(upper) ||
    SQL_DATA_TYPES.has(upper) ||
    SQL_ALLOWED_IDENTIFIERS.has(upper) ||
    upper.length < 3 ||
    /[_\d]/.test(upper)
  ) {
    return "";
  }
  let matched = "";
  let matchedDistance = Infinity;
  SQL_KEYWORD_SUGGESTIONS.forEach((keyword) => {
    if (Math.abs(keyword.length - upper.length) > 2) return;
    const distance = getDamerauDistance(upper, keyword);
    if (distance < matchedDistance) {
      matched = keyword;
      matchedDistance = distance;
    }
  });
  const maxDistance = upper.length <= 5 ? 1 : 2;
  return matchedDistance <= maxDistance ? matched : "";
}

function collectSqlTokens(sanitized = "") {
  const tokens = [];
  const tokenReg = /\b[A-Za-z][A-Za-z0-9_]*\b/g;
  let match;
  while ((match = tokenReg.exec(sanitized))) {
    tokens.push({
      value: match[0],
      upper: match[0].toUpperCase(),
      start: match.index,
      end: match.index + match[0].length,
    });
  }
  return tokens;
}

function isLikelyKeywordTypoContext(sanitized, token, prevToken, nextToken) {
  const before = sanitized.slice(Math.max(0, token.start - 16), token.start);
  const after = sanitized.slice(
    token.end,
    Math.min(sanitized.length, token.end + 16)
  );
  if (before.trim().endsWith(".")) return false;
  if (/^\s*\(/.test(after)) return false;
  if (!prevToken) return true;
  if (
    SQL_KEYWORDS.has(prevToken.upper) ||
    SQL_KEYWORDS.has(nextToken?.upper || "")
  ) {
    return true;
  }
  return /[;\n]\s*$/.test(before);
}

function checkSqlKeywordTypos(sanitized, lineStarts) {
  const issues = [];
  const tokens = collectSqlTokens(sanitized);
  tokens.forEach((token, index) => {
    const suggestion = findSimilarSqlKeyword(token.value);
    if (!suggestion) return;
    if (
      !isLikelyKeywordTypoContext(
        sanitized,
        token,
        tokens[index - 1],
        tokens[index + 1]
      )
    ) {
      return;
    }
    issues.push(
      createSyntaxIssue(
        lineStarts,
        token.start,
        token.end,
        `疑似关键字拼写错误：${token.value}，是否为 ${suggestion}`,
        "warning"
      )
    );
  });
  return issues;
}

function checkSqlStatementSeparators(sanitized, lineStarts) {
  const issues = [];
  const lines = sanitized.split("\n");
  let offset = 0;
  lines.forEach((line) => {
    const starts = [];
    let depth = 0;
    const reg =
      /\b(SELECT|WITH|INSERT|UPDATE|DELETE|CREATE|DROP|ALTER|TRUNCATE|MERGE|EXPLAIN|DESCRIBE|SHOW|USE)\b/gi;
    let match;
    const depthAtIndex = [];
    for (let index = 0; index < line.length; index += 1) {
      depthAtIndex[index] = depth;
      if (line[index] === "(") depth += 1;
      if (line[index] === ")") depth = Math.max(0, depth - 1);
    }
    while ((match = reg.exec(line))) {
      if (depthAtIndex[match.index] > 0) continue;
      starts.push({
        keyword: match[1],
        index: match.index,
      });
    }
    starts.forEach((item, index) => {
      if (index === 0) return;
      const between = line.slice(starts[index - 1].index, item.index).trim();
      const previousLooksComplete =
        /\bFROM\s+[`"\w.]+/i.test(between) ||
        /\bVALUES\s*\(/i.test(between) ||
        /\bSET\b/i.test(between) ||
        /\bTABLE\s+[`"\w.]+/i.test(between);
      if (between && !between.endsWith(";") && previousLooksComplete) {
        issues.push(
          createSyntaxIssue(
            lineStarts,
            offset + item.index,
            offset + item.index + item.keyword.length,
            "同一行存在多条 SQL 时，请使用分号分隔"
          )
        );
      }
    });
    offset += line.length + 1;
  });
  return issues;
}

function runLightSqlSyntaxCheck(sqlText = "") {
  if (!String(sqlText || "").trim()) {
    return [];
  }
  const { sanitized, issues, lineStarts } = sanitizeSqlForLightCheck(sqlText);
  return [
    ...issues,
    ...checkSqlKeywordTypos(sanitized, lineStarts),
    ...checkSqlStatementSeparators(sanitized, lineStarts),
  ];
}

export { runLightSqlSyntaxCheck };
