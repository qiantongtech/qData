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

package tech.qiantong.qdata.module.dpp.service.etl.impl;

import lombok.Value;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** DS AbstractTask.logHandle 用箭头和制表符分批输出进程日志。忽略 Worker 自身打印的脚本、参数和路径。 */
@Value
class PythonDebugLog {

    private static final Pattern OUTPUT = Pattern.compile("^\\[INFO\\]\\s+\\d{4}-\\d{2}-\\d{2} [\\d:.]+ [+-]\\d{4} -\\s+-> ?(.*)$");
    private static final Pattern SENSITIVE = Pattern.compile(
            "(?i)password|passwd|secret|token|authorization|credential|access[_-]?key|api[_-]?key|private[_-]?key|"
                    + "bearer\\s|://[^\\s/]+:[^\\s/]+@|\\bpwd\\b|密码|密钥");
    private static final int MAX_LINE = 4096;

    int lines;
    boolean continuation;
    String message;

    static PythonDebugLog parse(String raw, int offset, boolean continuation) {
        if (raw == null || raw.isEmpty()) {
            return new PythonDebugLog(0, continuation, "");
        }
        int count = 0;
        StringBuilder text = new StringBuilder();
        String[] lines = raw.split("\\r?\\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (i == 0 && offset == 0 && line.startsWith("[LOG-PATH]:")
                    || i == lines.length - 1 && line.isEmpty()) {
                continue;
            }
            count++;
            if (continuation && line.startsWith("\t")) {
                line = line.substring(1);
            } else {
                Matcher start = OUTPUT.matcher(line);
                continuation = start.matches();
                if (!continuation || start.group(1).isEmpty()) {
                    continue;
                }
                line = start.group(1);
            }
            if (!line.startsWith("#{setValue(")) {
                text.append(safe(line)).append('\n');
            }
        }
        return new PythonDebugLog(count, continuation, text.toString());
    }

    static Map<String, String> outputs(Map<String, String> values) {
        Map<String, String> result = new LinkedHashMap<>();
        values.forEach((key, value) -> result.put(key, SENSITIVE.matcher(key).find() ? "***" : safe(value)));
        return result;
    }

    private static String safe(String value) {
        if (SENSITIVE.matcher(value).find()) {
            return "***";
        }
        return value.length() <= MAX_LINE ? value : value.substring(0, MAX_LINE) + "…";
    }
}
