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

import org.apache.commons.lang.StringUtils;

import javax.tools.*;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.Locale;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-10-11 18:03
 **/
public class ClassLoaderUtil {
    private static ClassLoader parentClassLoader = Thread.currentThread().getContextClassLoader();
    private static JavaCompiler javaCompiler = ToolProvider.getSystemJavaCompiler();
    private static String classpath = null;
    private static String compilePath = "";
    private static boolean isWindowsFlag = false;

    public ClassLoaderUtil() {
    }

    public static String getClasspath() {
        return classpath;
    }

    public static String getExtCompileClassPath() {
        return "/usr/app/compile";
    }

    public static String getClassFilePath(String compilePath, String classPath) throws Exception {
        StringBuilder classPathStr = new StringBuilder();
        classPathStr.append(compilePath);
        if (!compilePath.endsWith(File.separator)) {
            classPathStr.append(File.separator);
        }
        classPathStr.append(classPath.replace(".", File.separator)).append(".class");
        return classPathStr.toString();
    }

    //
    public static String getCompilePath() throws Exception {
        if (StringUtils.isBlank(compilePath)) {
            if (StringUtils.isBlank(compilePath)) {
                URL url = ClassLoaderUtil.class.getResource("");
                if (url == null) {
                    compilePath = ClassLoaderUtil.class.getResource("/").getPath();
                } else {
                    compilePath = ClassLoaderUtil.class.getResource("").getPath();
                }

                int spos = compilePath.indexOf("/classes/");
                if (spos != -1) {
                    compilePath = compilePath.substring(1, spos + 9);
                }

                if (!compilePath.startsWith("/")) {
                    compilePath = "/" + compilePath;
                }
            }
        }

        return compilePath;
    }

    public static String getCompilePath(Class clazz) throws Exception {
        if (StringUtils.isBlank(compilePath)) {
            if (StringUtils.isBlank(compilePath)) {
                URL url = clazz.getResource("");
                if (url == null) {
                    compilePath = clazz.getResource("/").getPath();
                } else {
                    compilePath = clazz.getResource("").getPath();
                }

                int spos = compilePath.indexOf("/classes/");
                if (spos != -1) {
                    compilePath = compilePath.substring(1, spos + 9);
                }

                if (!compilePath.startsWith("/")) {
                    compilePath = "/" + compilePath;
                }
            }
        }

        return compilePath;
    }

    public static void setCompilePath(String compilePath) {
        ClassLoaderUtil.compilePath = compilePath;
    }

    private static void buildClassPath() throws Exception {
        classpath = null;
        StringBuilder sb = new StringBuilder();
        int i = getJvmLoadJarPath(sb);
        String configLibJarList;
        if (i < 10) {
            configLibJarList = compilePath.replace("/classes/", "/lib/");
            sb.append(compilePath).append(File.pathSeparator);
            sb.append(listJarFile(configLibJarList));
        }

//        if (sb.length() < 200) {
//            configLibJarList = ConfigUtil.getConfig("ConfigLibJarList");
//            sb.append(configLibJarList);
//        }

        classpath = sb.toString();
    }

    public static int getJvmLoadJarPath(StringBuilder sb) throws Exception {
        int jarCnt = 0;                         // 原来返回值 i
        ClassLoader sysLoader = ClassLoader.getSystemClassLoader();

        if (sysLoader instanceof URLClassLoader) {
            URLClassLoader urlLoader = (URLClassLoader) sysLoader;
            URL[] jarUrls = urlLoader.getURLs();
            for (URL oneUrl : jarUrls) {
                jarCnt++;
                sb.append(oneUrl.getFile()).append(File.pathSeparator);
            }

            // 如果系统类加载器里 jar 太少，再把自己所在的类加载器里的 jar 也扫进来
            if (jarCnt < 10) {
                URLClassLoader ctxLoader = (URLClassLoader) ClassLoaderUtil.class.getClassLoader();
                jarUrls = ctxLoader.getURLs();   // 复用同一个本地变量
                for (URL oneUrl : jarUrls) {
                    jarCnt++;
                    sb.append(oneUrl.getFile()).append(File.pathSeparator);
                }
            }
        } else {
            /* 非 URLClassLoader 分支，走 META-INF 枚举方式 */
            ClassLoader ctxLoader = ClassLoaderUtil.class.getClassLoader();
            Enumeration<URL> resources = ctxLoader.getResources("META-INF");
            while (resources.hasMoreElements()) {
                String path = resources.nextElement().toString();
                if (path.contains("jdk")) {          // 跳过 jdk 自身的 jar
                    continue;
                }
                // 去掉前缀，拿到真正的文件路径
                if (path.contains("file:/")) {
                    path = isWindowsFlag
                            ? StringUtils.substringAfter(path, "file:/")
                            : StringUtils.substringAfter(path, "file:");
                }
                if (path.contains("!/META-INF")) {
                    path = StringUtils.substringBefore(path, "!/META-INF");
                }
                if (path.contains("META-INF")) {
                    path = StringUtils.substringBeforeLast(path, "/");
                }
                sb.append(path).append(File.pathSeparator);
                jarCnt++;
            }
        }
        return jarCnt;
    }

    public static StringBuilder listJarFile(String libPath) {
        StringBuilder sb = new StringBuilder();
        File libDir = new File(libPath);
        if (!libDir.exists() || !libDir.isDirectory()) {
            return sb;
        }
        File[] children = libDir.listFiles();
        if (children == null) {
            return sb;
        }
        for (File child : children) {
            if (child.isFile() && child.getName().endsWith(".jar")) {
                sb.append(child.getAbsolutePath()).append(File.pathSeparator);
            }
        }
        return sb;
    }

    public static Object javaCodeToObject(String fullClassName, String javaCode, boolean creatClass) throws Exception {
        if (javaCompiler == null) {
            throw new IllegalStateException("无法获取 JavaCompiler，请确认运行环境是 JDK 而不是 JRE，或 tools.jar 是否缺失");
        }
        return NewClassLoaderUtil.compileToObject(fullClassName, javaCode, creatClass, true);
    }

    public static DefaultClassFileManager getFileManager(DiagnosticCollector<JavaFileObject> diagnostics, boolean creatClass) {
        StandardJavaFileManager fm = javaCompiler.getStandardFileManager(diagnostics, (Locale) null, (Charset) null);
        return new DefaultClassFileManager(fm, creatClass);
    }

    public static String getClassdoptions() {
        String classdoptions = compilePath;
        if (classdoptions.indexOf(".jar") != -1) {
            classdoptions = getExtCompileClassPath();
        }

        if (isWindowsFlag && classdoptions.startsWith("/")) {
            classdoptions = StringUtils.substringAfter(classdoptions, "/");
        }

        return classdoptions;
    }

    public static Object getObjectByJvm(String className) throws Exception {
        Class<?> cls = Class.forName(className);
        return cls.newInstance();
    }

    public static String encode(String str) throws Exception {
        try {
            return URLEncoder.encode(str, "utf-8");
        } catch (Exception e) {
            throw new Exception(str + " can not encode to utf-8");
        }
    }

    private static String compilePrint(Diagnostic diagnostic) {
        System.out.println("Code:" + diagnostic.getCode());
        System.out.println("Kind:" + diagnostic.getKind());
        System.out.println("Position:" + diagnostic.getPosition());
        System.out.println("Start Position:" + diagnostic.getStartPosition());
        System.out.println("End Position:" + diagnostic.getEndPosition());
        System.out.println("Source:" + diagnostic.getSource());
        System.out.println("Message:" + diagnostic.getMessage((Locale) null));
        System.out.println("LineNumber:" + diagnostic.getLineNumber());
        System.out.println("ColumnNumber:" + diagnostic.getColumnNumber());
        StringBuffer res = new StringBuffer();
        res.append("代码:[" + diagnostic.getCode() + "]<br>");
        res.append("类型:[" + diagnostic.getKind() + "]<br/>");
        res.append("消息:[" + diagnostic.getMessage((Locale) null) + "]<br>");
        res.append("错误行:[" + diagnostic.getLineNumber() + "]<br/>");
        res.append("错误列:[" + diagnostic.getColumnNumber() + "]<br/>");
        return res.toString();
    }

    static {
        try {
            String os = System.getProperty("os.name");
            if (os.toLowerCase().startsWith("win")) {
                isWindowsFlag = true;
            }

//            getCompilePath();
            buildClassPath();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

}
