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

package tech.qiantong.qdata.module.att.service.resource.impl;

import tech.qiantong.qdata.common.exception.ServiceException;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

final class AttResourceFormats {

    private static final Map<String, String> EXTENSIONS = new LinkedHashMap<>();

    static {
        register("FILE", "xls xlsx doc docx txt csv json xml yaml yml properties conf ini pdf");
        register("JAR", "jar");
        register("PYTHON", "py");
        register("CPLUS", "cpp cc cxx h hpp");
        register("ARCHIVE", "zip tar tar.gz tgz gz 7z rar");
    }

    private AttResourceFormats() {
    }

    private static void register(String type, String suffixes) {
        for (String suffix : suffixes.split(" ")) {
            EXTENSIONS.put("." + suffix, type);
        }
    }

    static String typeOf(String name) {
        if (name == null || name.trim().isEmpty() || name.length() > 255 || ".".equals(name) || "..".equals(name)
                || name.contains("/") || name.contains("\\") || name.chars().anyMatch(Character::isISOControl)) {
            throw new ServiceException("att.resource.invalidFileName", "The file name is invalid or longer than 255 characters.");
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return EXTENSIONS.entrySet().stream().filter(item -> lower.endsWith(item.getKey()))
                .map(Map.Entry::getValue).findFirst().orElse("OTHERS");
    }

    // 存储文件名避免把原始文件名直接拼进 Worker 命令。下载时仍使用原名。
    static String storageName(String name) {
        String type = typeOf(name);
        if (name.matches("[a-zA-Z0-9_-][a-zA-Z0-9._-]{0,63}")) {
            return name;
        }
        if ("OTHERS".equals(type)) {
            return "resource.bin";
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return "resource" + EXTENSIONS.keySet().stream().filter(lower::endsWith).findFirst().get();
    }

    static String fileType(String type, String name, String value) {
        if ("JAR".equals(type)) {
            return "JAR";
        }
        String normalized = value == null ? "" : value.trim().replaceFirst("^\\.+", "").toUpperCase(Locale.ROOT);
        if (normalized.isEmpty() && !"FILE".equals(type)) {
            return detectFileType(name);
        }
        if (!normalized.matches("[a-zA-Z0-9_.+#\\-\\u4e00-\\u9fa5]{1,20}")) {
            throw new ServiceException("att.resource.invalidFileType", "Enter a valid file type of up to 20 characters.");
        }
        return normalized;
    }

    static String detectFileType(String name) {
        if (name == null || !name.contains(".")) {
            return null;
        }
        String upper = name.toUpperCase(Locale.ROOT);
        for (String suffix : new String[]{"TAR.GZ", "TAR.BZ2", "TAR.XZ"}) {
            if (upper.endsWith("." + suffix)) {
                return suffix;
            }
        }
        return upper.substring(upper.lastIndexOf('.') + 1);
    }

    static void requireMatch(String type, String fileName) {
        String actual = typeOf(fileName);
        if (!"FILE".equals(type) && !actual.equals(type)) {
            throw new ServiceException("att.resource.fileTypeMismatch", "The file format does not match the selected resource type.");
        }
    }
}
