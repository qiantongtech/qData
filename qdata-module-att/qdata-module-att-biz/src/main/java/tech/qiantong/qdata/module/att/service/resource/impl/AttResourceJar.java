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

import lombok.Getter;
import org.springframework.asm.ClassReader;
import tech.qiantong.qdata.common.exception.ServiceException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.regex.Pattern;

final class AttResourceJar {

    static final long MAX_BYTES = 500L * 1024 * 1024;
    private static final int MAX_MANIFEST_BYTES = 1024 * 1024;
    private static final int MAX_CLASS_BYTES = 4 * 1024 * 1024;
    private static final int MAX_CLASSES = 100000;
    private static final Pattern FILE_NAME = Pattern.compile("[A-Za-z0-9_.-]{1,60}\\.[jJ][aA][rR]");
    static final Pattern CLASS_NAME = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*");

    private AttResourceJar() {
    }

    static Metadata inspectUpload(String name, InputStream input, Path file) throws IOException {
        return inspectUpload(name, input, file, true);
    }

    static Metadata inspectUpload(String name, InputStream input, Path file, boolean jarFile) throws IOException {
        AttResourceFormats.typeOf(name);
        if (jarFile && !FILE_NAME.matcher(name).matches()) {
            throw new ServiceException("att.resource.jarName", "Use up to 64 letters, digits, periods, hyphens or underscores in the JAR file name.");
        }
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
        long size = 0;
        try (DigestInputStream source = new DigestInputStream(input, digest);
             OutputStream output = Files.newOutputStream(file)) {
            byte[] buffer = new byte[64 * 1024];
            for (int count; (count = source.read(buffer)) != -1; ) {
                size += count;
                if (size > MAX_BYTES) {
                    throw new ServiceException("att.resource.fileLimit", "A resource file cannot exceed 500 MB.");
                }
                output.write(buffer, 0, count);
            }
        }
        String mainClass = null;
        if (jarFile) {
            mainClass = inspectMainClass(file);
        }
        StringBuilder sha256 = new StringBuilder(64);
        for (byte value : digest.digest()) {
            sha256.append(String.format(Locale.ROOT, "%02x", value & 0xff));
        }
        return new Metadata(name, size, sha256.toString(), mainClass);
    }

    private static String inspectMainClass(Path file) {
        String mainClass = null;
        try (JarFile jar = new JarFile(file.toFile(), false)) {
            JarEntry manifestEntry = jar.getJarEntry(JarFile.MANIFEST_NAME);
            if (manifestEntry != null) {
                try (InputStream stream = jar.getInputStream(manifestEntry)) {
                    Manifest manifest = new Manifest(new ByteArrayInputStream(readEntry(stream, MAX_MANIFEST_BYTES)));
                    String candidate = manifest.getMainAttributes().getValue(Attributes.Name.MAIN_CLASS);
                    if (candidate != null && candidate.trim().length() <= 255
                            && CLASS_NAME.matcher(candidate.trim()).matches()) {
                        mainClass = candidate.trim();
                    }
                }
            }
            if (jar.size() == 0) {
                throw new ServiceException("att.resource.emptyJar", "The JAR file is empty.");
            }
        } catch (IOException e) {
            throw new ServiceException("att.resource.invalidJar", "The JAR is invalid or its manifest is damaged.");
        }
        return mainClass;
    }

    static Map<String, String> classes(Path file) throws IOException {
        Map<String, String> result = new TreeMap<>();
        try (JarFile jar = new JarFile(file.toFile(), false)) {
            Enumeration<JarEntry> entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.isDirectory() || !entry.getName().endsWith(".class")
                        || entry.getName().startsWith("META-INF/") || entry.getSize() > MAX_CLASS_BYTES) {
                    continue;
                }
                if (result.size() >= MAX_CLASSES) {
                    throw new ServiceException("att.resource.jarClassLimit", "The JAR contains too many classes to list.");
                }
                try (InputStream input = jar.getInputStream(entry)) {
                    ClassReader reader = new ClassReader(readEntry(input, MAX_CLASS_BYTES));
                    String name = reader.getClassName().replace('/', '.');
                    if (CLASS_NAME.matcher(name).matches() && reader.getSuperName() != null
                            && entry.getName().equals(reader.getClassName() + ".class")) {
                        result.put(name, reader.getSuperName().replace('/', '.'));
                    }
                } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                    throw new ServiceException("att.resource.unsupportedClass", "The JAR contains an unsupported class file: {0}", entry.getName());
                }
            }
        }
        return result;
    }

    static Set<String> functionTypes(String engine, String className, Map<String, String> classes) {
        Set<String> visited = new HashSet<>();
        String parent = classes.get(className);
        while (parent != null && visited.add(parent)) {
            if ("SPARK".equals(engine)) {
                switch (parent) {
                    case "org.apache.hadoop.hive.ql.exec.UDF":
                    case "org.apache.hadoop.hive.ql.udf.generic.GenericUDF":
                        return Collections.singleton("SCALAR");
                    case "org.apache.hadoop.hive.ql.udf.generic.GenericUDTF":
                        return Collections.singleton("TABLE");
                    case "org.apache.hadoop.hive.ql.exec.UDAF":
                    case "org.apache.hadoop.hive.ql.udf.generic.AbstractGenericUDAFResolver":
                        return Collections.singleton("AGGREGATE");
                    default:
                        break;
                }
            } else if ("FLINK".equals(engine)) {
                switch (parent) {
                    case "org.apache.flink.table.functions.ScalarFunction":
                        return Collections.singleton("SCALAR");
                    case "org.apache.flink.table.functions.TableFunction":
                        return Collections.singleton("TABLE");
                    case "org.apache.flink.table.functions.AggregateFunction":
                        return Collections.singleton("AGGREGATE");
                    default:
                        break;
                }
            }
            parent = classes.get(parent);
        }
        return Collections.emptySet();
    }

    private static byte[] readEntry(InputStream input, int maximum) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int count; (count = input.read(buffer)) != -1; ) {
            if (bytes.size() + count > maximum) {
                throw new IOException("JAR 条目超过大小限制");
            }
            bytes.write(buffer, 0, count);
        }
        return bytes.toByteArray();
    }

    @Getter
    static final class Metadata {

        private final String name;
        private final long size;
        private final String sha256;
        private final String mainClass;

        private Metadata(String name, long size, String sha256, String mainClass) {
            this.name = name;
            this.size = size;
            this.sha256 = sha256;
            this.mainClass = mainClass;
        }
    }
}
