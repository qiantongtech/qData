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

package tech.qiantong.qdata.common.core.classLoader;

import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-10-11 18:01
 **/
@Slf4j
public class DefaultClassLoader extends ClassLoader {
    public DefaultClassLoader(ClassLoader parent) {
        super(parent);
    }

    public Class<?> loadClass(String fullName, DefaultJavaClassObject jco) throws Exception {
        try {
            byte[] classData = jco.getBytes();
            return this.defineClass(fullName, classData, 0, classData.length);
        } catch (Exception e) {
            throw new Exception(fullName + " can not loadClass");
        }
    }

    public Class<?> loadClassByName(String fullName, File classFile) throws Exception {
        byte[] classData = this.getBytes(classFile);
        return classData == null ? null : this.defineClass(fullName, classData, 0, classData.length);
    }

    public Class<?> loadClassByName(String compilePath, String fullName) throws Exception {
        byte[] classData = this.getBytes(compilePath, fullName);
        log.info(compilePath);
        log.info(fullName);
        if (classData == null) {
            log.info(">>>>>>>>>>>>>classData is null");
        }
        return classData == null ? null : this.defineClass(fullName, classData, 0, classData.length);
    }

    private byte[] getBytes(String compilePath, String classPath) throws Exception {
        classPath = ClassLoaderUtil.getClassFilePath(compilePath, classPath);
        if (classPath.indexOf(".jar") != -1) {
            return null;
        } else {
            File file = new File(classPath);
            return !file.exists() ? null : this.getBytes(file);
        }
    }

    private byte[] getBytes(File file) throws Exception {
        long len = file.length();
        byte[] raw = new byte[(int) len];

        try {
            FileInputStream fin = new FileInputStream(file);
            int r = fin.read(raw);
            if ((long) r != len) {
                throw new Exception("Error:can't read class file ! " + file.getPath());
            } else {
                return raw;
            }
        } catch (Exception e) {
            throw new Exception("Error:can't read class file ! " + file.getPath());
        }
    }
}
