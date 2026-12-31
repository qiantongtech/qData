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

import org.junit.Test;
import tech.qiantong.qdata.common.exception.ServiceException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AttResourceJarTest {

    @Test
    public void readsManifestDigestAndClassWithoutLoadingJar() throws Exception {
        String name = getClass().getName();
        String entry = name.replace('.', '/') + ".class";
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().put(Attributes.Name.MAIN_CLASS, name);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (JarOutputStream jar = new JarOutputStream(bytes, manifest);
             InputStream original = getClass().getClassLoader().getResourceAsStream(entry)) {
            jar.putNextEntry(new JarEntry(entry));
            byte[] buffer = new byte[4096];
            for (int n; (n = original.read(buffer)) != -1; ) {
                jar.write(buffer, 0, n);
            }
            jar.closeEntry();
        }

        Path file = Files.createTempFile("resource-test-", ".jar");
        try {
            AttResourceJar.Metadata result = AttResourceJar.inspectUpload("sample.jar",
                    new ByteArrayInputStream(bytes.toByteArray()), file);
            assertEquals(name, result.getMainClass());
            assertEquals(bytes.size(), result.getSize());
            assertTrue(result.getSha256().matches("[0-9a-f]{64}"));
            assertEquals("java.lang.Object", AttResourceJar.classes(file).get(name));
        } finally {
            Files.delete(file);
        }
    }

    @Test
    public void acceptsOrdinaryFilesWithCustomTypes() throws Exception {
        String name = "业务字典.custom";
        AttResourceFormats.requireMatch("FILE", name);
        assertEquals("业务字典", AttResourceFormats.fileType("FILE", name, " 业务字典 "));
        assertEquals("TAR.XZ", AttResourceFormats.detectFileType("backup.tar.xz"));

        Path file = Files.createTempFile("resource-test-", ".bin");
        try {
            byte[] bytes = {1, 2, 3};
            AttResourceJar.Metadata first = AttResourceJar.inspectUpload(name, new ByteArrayInputStream(bytes), file, false);
            AttResourceJar.Metadata second = AttResourceJar.inspectUpload("renamed.txt", new ByteArrayInputStream(bytes), file, false);
            assertEquals(first.getSha256(), second.getSha256());
            assertEquals(bytes.length, first.getSize());
            assertEquals(name, first.getName());
        } finally {
            Files.delete(file);
        }
    }

    @Test
    public void acceptsJarWhenOrdinaryFileSelected() {
        AttResourceFormats.requireMatch("FILE", "pipeline.JAR");
        assertEquals("JAR", AttResourceFormats.fileType("FILE", "pipeline.JAR", "JAR"));
    }

    @Test(expected = ServiceException.class)
    public void rejectsNonJarUpload() throws Exception {
        Path file = Files.createTempFile("resource-test-", ".jar");
        try {
            AttResourceJar.inspectUpload("sample.jar", new ByteArrayInputStream(new byte[]{1, 2, 3}), file);
        } finally {
            Files.delete(file);
        }
    }
}
