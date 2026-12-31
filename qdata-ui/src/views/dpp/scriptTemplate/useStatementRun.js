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

import { splitSqlStatements } from "@/views/da/dataQuery/utils/sqlStatement";

export function bindStatementRun(editor, monaco, run) {
  const glyphs = editor.createDecorationsCollection();
  const byLine = new Map();
  let statements = [];
  let previous;

  function refresh() {
    const model = editor.getModel();
    if (!model) {
      byLine.clear();
      return glyphs.clear();
    }
    const offset = model.getOffsetAt(editor.getPosition());
    const current = statements.find(item => item.end >= offset) || statements[statements.length - 1];
    if (current && previous === current) return;
    previous = current;
    byLine.clear();
    for (const item of statements) {
      const line = model.getPositionAt(item.start).lineNumber;
      // 同一行有多条语句时，优先运行光标所在语句。
      if (!byLine.has(line) || item === current) byLine.set(line, item);
    }
    glyphs.set(Array.from(byLine, ([line, item]) => ({
      range: new monaco.Range(line, 1, line, 1),
      options: {
        glyphMarginClassName: item === current ? "template-run-glyph is-current" : "template-run-glyph",
        glyphMarginHoverMessage: { value: "运行此语句" },
      },
    })));
  }

  function split() {
    statements = splitSqlStatements(editor.getValue());
    refresh();
  }

  const subscriptions = [
    editor.onDidChangeModel(split),
    editor.onDidChangeModelContent(split),
    editor.onDidChangeCursorPosition(refresh),
    editor.onMouseDown(({ target, event }) => {
      if (!event.leftButton || target.type !== monaco.editor.MouseTargetType.GUTTER_GLYPH_MARGIN) return;
      const item = byLine.get(target.position?.lineNumber);
      if (item) run(item.sql);
    }),
  ];
  editor.onDidDispose(() => subscriptions.forEach(sub => sub.dispose()));
  split();
}
