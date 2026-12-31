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

package tech.qiantong.qdata.module.dpp.utils.ds.component.other;

import tech.qiantong.qdata.common.exception.ServiceException;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ScriptJarReferences {

    private static final Pattern HEADER = Pattern.compile("\\A(?:[ \\t]*(?:--[^\\r\\n]*)?\\R)*+[ \\t]*(?:--[^\\r\\n]*\\z)?");
    private static final Pattern REFERENCE = Pattern.compile("(?m)^[ \\t]*--[ \\t]*@qdata-jar\\b([^\\r\\n]*)$");
    private static final Pattern VERSION_ID = Pattern.compile("[1-9][0-9]{0,18}");

    private ScriptJarReferences() {
    }

    public static Set<Long> versionIds(String sql) {
        if (sql == null || !sql.contains("@qdata-jar")) {
            return Collections.emptySet();
        }
        Set<Long> versionIds = new LinkedHashSet<>();
        Matcher references = REFERENCE.matcher(header(sql));
        while (references.find()) {
            String value = references.group(1).trim();
            if (!VERSION_ID.matcher(value).matches()) {
                throw new ServiceException("att.resource.invalidJarMarker", "Invalid JAR reference. Copy it again from Resource Management.");
            }
            try {
                versionIds.add(Long.valueOf(value));
            } catch (NumberFormatException e) {
                throw new ServiceException("att.resource.invalidJarMarker", "Invalid JAR reference. Copy it again from Resource Management.");
            }
        }
        return versionIds;
    }

    static String strip(String sql) {
        String header = header(sql);
        return REFERENCE.matcher(header).replaceAll("") + sql.substring(header.length());
    }

    private static String header(String sql) {
        Matcher header = HEADER.matcher(sql);
        return header.lookingAt() ? header.group() : "";
    }
}
