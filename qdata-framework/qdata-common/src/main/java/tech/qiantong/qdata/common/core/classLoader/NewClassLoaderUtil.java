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

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import tech.qiantong.qdata.common.exception.ServiceException;

import javax.tools.*;
import javax.tools.JavaCompiler.CompilationTask;
import java.io.*;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.Charset;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.*;
import java.util.jar.JarFile;

/**
 * <P>
 * 用途:
 * </p>
 *
 * @author: FXB
 * @create: 2025-10-11 17:56
 **/
@Slf4j
public class NewClassLoaderUtil {

    private static ClassLoader parentClassLoader = Thread.currentThread().getContextClassLoader();
    private static JavaCompiler javaCompiler = ToolProvider.getSystemJavaCompiler();
    private static String classpath = null;
    private static boolean isWindows = false;
    private static String compilePath = "";

    public NewClassLoaderUtil() {
    }

    public static void buildClassPath() throws Exception {
        classpath = null;
        StringBuilder sbClassPath = new StringBuilder();
        getJvmLoadJarPath(sbClassPath);
        String libPath = compilePath + File.separator + "lib";
        log.info(libPath);
        File file = new File(libPath);
        if (!file.exists()) {
            log.info(compilePath + File.separator + "lib");
            log.info(getClassOptions() + File.separator + "lib");
            sbClassPath.append(listJarFile(getClassOptions() + File.separator + "lib"));
            log.info(sbClassPath.toString());
            Class cls = null;
            try {
                cls = Class.forName("tech.qiantong.qdata.server.QDataApplication");
            } catch (ClassNotFoundException e) {

            }
            if (cls != null) {
                String jarPath = getJarPath(cls);
                log.info(jarPath);
                File jarFile = new File(jarPath);//获取当前jar包路径
                log.info(jarFile.getAbsolutePath());
                String destDir = jarFile.getParentFile().getAbsolutePath();
                log.info(destDir);
                if (jarFile.exists()) {
                    //解压 jar包
                    unJar(jarFile.getAbsolutePath(), destDir);
                    File extCompileClassPath = new File(getExtCompileClassPath() + File.separator + "lib");
                    log.info(extCompileClassPath.getAbsolutePath());
                    File libFile = new File(destDir + File.separator + "BOOT-INF" + File.separator + "lib");
                    if (libFile.exists()) {
                        FileUtil.copyContent(libFile, extCompileClassPath, true);
                    }
                    File libCPFile = new File(destDir + File.separator + "BOOT-INF" + File.separator + "classes" + File.separator + "lib-cp");
                    if (libCPFile.exists()) {
                        log.info("复制文件》》》》》》" + destDir + File.separator + "BOOT-INF" + File.separator + "classes" + File.separator + "lib-cp");
                        FileUtil.copyContent(libCPFile, extCompileClassPath, true);
                    }
                    if (new File(extCompileClassPath.getAbsolutePath()).exists()) {
                        sbClassPath.append(listJarFile(extCompileClassPath.getAbsolutePath()));
                    }
                }
            }
        } else {
            sbClassPath.append(listJarFile(libPath));
        }
        classpath = sbClassPath.toString();
    }

    public static void unJar(String jarPath, String destDir) throws IOException {
        JarFile jar = new JarFile(jarPath);
        new File(destDir).mkdirs();
        jar.stream().forEach(entry -> {
            File outFile = new File(destDir, entry.getName());
            if (entry.isDirectory()) {
                outFile.mkdirs();
                return;
            }

            outFile.getParentFile().mkdirs();
            try (InputStream is = jar.getInputStream(entry);
                 FileOutputStream fos = new FileOutputStream(outFile)) {
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) != -1) {
                    fos.write(buffer, 0, len);
                }
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    public static String getJarPath(Class<?> clazz) {
        ProtectionDomain protectionDomain = clazz.getProtectionDomain();
        CodeSource codeSource = protectionDomain.getCodeSource();
        URL location = codeSource.getLocation();// 服务器：// file:/usr/local/test/api/app-api-0.0.1-SNAPSHOT.jar!/BOOT-INF/classes!/
        String jarPath = location.getPath();// 截取有效路径：// /usr/local/test/api/app-api-0.0.1-SNAPSHOT.jar
        String reallyPath = jarPath;
        if (jarPath.startsWith("file:")) {
            reallyPath = jarPath.substring(jarPath.indexOf(":") + 1, jarPath.indexOf("!"));
        }
        return reallyPath;
    }

    public static int getJvmLoadJarPath(StringBuilder sbClassPath) throws Exception {
        int jarCount = 0;

        ClassLoader sysLoader = ClassLoader.getSystemClassLoader();
        if (sysLoader instanceof URLClassLoader) {
            URLClassLoader urlLoader = (URLClassLoader) sysLoader;
            URL[] jarUrls = urlLoader.getURLs();
            for (URL oneUrl : jarUrls) {
                jarCount++;
                sbClassPath.append(oneUrl.getFile()).append(File.pathSeparator);
            }

            // 如果系统类加载器里 jar 太少，再把自己所在的类加载器里的 jar 也扫进来
            if (jarCount < 10) {
                urlLoader = (URLClassLoader) NewClassLoaderUtil.class.getClassLoader();
                jarUrls = urlLoader.getURLs();            // 复用同一个本地变量
                for (URL oneUrl : jarUrls) {
                    jarCount++;
                    sbClassPath.append(oneUrl.getFile()).append(File.pathSeparator);
                }
            }
        } else {
            ClassLoader ctxLoader = NewClassLoaderUtil.class.getClassLoader();
            Enumeration<URL> resources = ctxLoader.getResources("META-INF");
            while (resources.hasMoreElements()) {
                String path = resources.nextElement().toString();
                if (path.contains("jdk")) {
                    continue;
                }
                if (path.contains("file:/")) {
                    path = isWindows
                            ? StringUtils.substringAfter(path, "file:/")
                            : StringUtils.substringAfter(path, "file:");
                }
                if (path.contains("!/META-INF")) {
                    path = StringUtils.substringBefore(path, "!/META-INF");
                }
                if (path.contains("META-INF")) {
                    path = StringUtils.substringBeforeLast(path, "/");
                }
                sbClassPath.append(path).append(File.pathSeparator);
                jarCount++;
            }
        }
        return jarCount;
    }

    public static StringBuilder listJarFile(String path) {
        StringBuilder sbJarPath = new StringBuilder();
        File dir = new File(path);
        if (!dir.exists() || !dir.isDirectory()) {
            return sbJarPath;
        }
        File[] children = dir.listFiles();
        if (children == null || children.length == 0) {
            return sbJarPath;
        }
        for (File child : children) {
            if (child.isFile() && child.getName().endsWith(".jar")) {
                sbJarPath.append(child.getAbsolutePath()).append(File.pathSeparator);
            }
        }
        return sbJarPath;
    }

    public static Object loadClass(String classFullPath) throws Exception {
        Class<?> cls = Class.forName(classFullPath);
        return cls.newInstance();
    }

    public static Class<?> loadSystemClass(String classFullPath) throws Exception {
        return ClassLoader.getSystemClassLoader().loadClass(classFullPath);
    }

    public static String getClassFilePath(String classFullPath) throws Exception {
        return getCompilePath() + classFullPath.replace(".", "/") + ".class";
    }

    public static String getCompilePath() {
        if (StringUtils.isBlank(compilePath)) {
            compilePath = ""; //ConfigUtil.getLocalConfig("sys.compile.classPath");
            if (StringUtils.isBlank(compilePath)) {
                compilePath = runPath();
            }
        }
        return compilePath;
    }

    public static String runPath() {
        String path = String.valueOf(Thread.currentThread().getContextClassLoader().getResource("")).replaceAll("file:/", "").replaceAll("%20", " ").trim();
        if (path.indexOf(":") != 1) {
            path = File.separator + path;
        }

        return path;
    }

    public static File getClassFile(String fullClassPath) {
        String classPath = fullClassPath.replace(".", "/") + ".class";
        String classFilePath = getCompilePath() + classPath;
        File file = new File(classFilePath);

        try {
            return file.exists() ? file : null;
        } catch (Exception e) {
            return null;
        }
    }

    public static Object javaCodeToObject(String classFullName, String javaCode) throws Exception {
        return compileToObject(classFullName, javaCode, false, false);
    }

    public static Object javaCodeToObject(String classFullName, String javaCode, boolean creatClass) throws Exception {
        return compileToObject(classFullName, javaCode, creatClass, false);
    }

    public static boolean compile(String classFullName, String javaCode) throws Exception {
        compileToObject(classFullName, javaCode, true, true);
        return true;
    }

    public static boolean compile(String classFullName, String javaCode, boolean compileThrowException) throws Exception {
        compileToObject(classFullName, javaCode, true, compileThrowException);
        return true;
    }

    /**
     * @param classFullName         类全名
     * @param javaCode              脚本代码
     * @param creatClass            是否创建类
     * @param compileThrowException
     * @return
     * @throws Exception
     */
    public static Object compileToObject(String classFullName, String javaCode, boolean creatClass, boolean compileThrowException) throws Exception {
        if (javaCompiler == null) {
            throw new IllegalStateException("无法获取 JavaCompiler，请确认运行环境是 JDK 而不是 JRE，或 tools.jar 是否缺失");
        }
        DefaultClassLoader defaultClassLoader = new DefaultClassLoader(parentClassLoader);
        Object instance = null;
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector();
        DefaultClassFileManager fileManager = getFileManager(diagnostics, creatClass);
        List<JavaFileObject> javaFileObjects = new ArrayList();
        javaFileObjects.add(new DefaultJavaFileObject(classFullName, javaCode));
        List<String> options = new ArrayList();
        options.add("-encoding");
        options.add("UTF-8");
        options.add("-d");
        options.add(getClassOptions());
        options.add("-classpath");
        options.add(classpath);
        options.add("-XDuseUnsharedTable");
        options.add("-XDuseJavaUtilZip");
        options.add("-parameters");
        options.add("-g");
        CompilationTask task = javaCompiler.getTask((Writer) null, fileManager, diagnostics, options, (Iterable) null, javaFileObjects);
        boolean success = task.call();
        if (success) {
            if (!creatClass) {
                return null;
            }
            Class clazz = defaultClassLoader.loadClassByName(getClassOptions(), classFullName);
            if (Objects.nonNull(clazz) && !clazz.isInterface()) {
                instance = clazz.newInstance();
            }
        } else {
            String error = "";

            Diagnostic diagnostic;
            for (Iterator iterator = diagnostics.getDiagnostics().iterator(); iterator.hasNext(); ) {
                diagnostic = (Diagnostic) iterator.next();
                if (StringUtils.equals("compiler.warn.proc.messager", diagnostic.getCode())) {
                    continue;
                }
                error = error + compilePrint(diagnostic);
            }

            if (compileThrowException) {
                throw new ServiceException(error);
            }
        }
        return instance;
    }

    public static DefaultClassFileManager getFileManager(DiagnosticCollector<JavaFileObject> diagnostics, boolean creatClass) {
        StandardJavaFileManager javaFileManager = javaCompiler.getStandardFileManager(diagnostics, (Locale) null, (Charset) null);
        return new DefaultClassFileManager(javaFileManager, creatClass);
    }

    public static String getClassOptions() {
        String classOptions = compilePath;
        log.info("classOptions:{}", classOptions);
        if (classOptions.contains(".jar")) {
            classOptions = getExtCompileClassPath();
        }

        if (isWindows && classOptions.startsWith("/")) {
            classOptions = StringUtils.substringAfter(classOptions, "/");
        }

        return classOptions;
    }

    public static String getExtCompileClassPath() {
        String compilePath = System.getenv("QDATA_JAVA_SCRIPT_COMPILE");
        if (StringUtils.isBlank(compilePath)) {
            compilePath = "/usr/app/compile";
            log.info("未设置环境变量QDATA_JAVA_SCRIPT_COMPILE，使用默认路径：{}", compilePath);
        }
        return compilePath;
    }

    private static String compilePrint(Diagnostic diagnostic) {
        return "代码:[" + diagnostic.getCode() + "]<br>" +
                "类型:[" + diagnostic.getKind() + "]<br/>" +
                "消息:[" + diagnostic.getMessage((Locale) null) + "]<br>" +
                "错误行:[" + diagnostic.getLineNumber() + "]<br/>" +
                "错误列:[" + diagnostic.getColumnNumber() + "]<br/>";
    }

    static {
        try {
            String os = System.getProperty("os.name");
            if (os.toLowerCase().startsWith("win")) {
                isWindows = true;
            }

            getCompilePath();
            buildClassPath();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
