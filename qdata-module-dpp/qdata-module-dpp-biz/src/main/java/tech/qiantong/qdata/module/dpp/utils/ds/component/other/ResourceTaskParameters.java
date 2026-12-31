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
import tech.qiantong.qdata.module.att.api.resource.AttResolvedResource;
import tech.qiantong.qdata.module.att.api.resource.AttResourceSelection;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;

public final class ResourceTaskParameters {

    public static final String RESOLVED = "_resolvedAttResources";
    private static final String ROOT = "dolphinscheduler/default/resources/";
    private static final String FOLDER = "qdata/";
    private static final String JAVA_NAME = "[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*";

    private ResourceTaskParameters() {
    }

    public static void applySql(Map<String, Object> input, Map<String, Object> output, boolean spark) {
        List<AttResolvedResource> functions = resolved(input);
        Map<String, Map<String, String>> jars = resources(functions);
        Object legacy = output.get("resourceList");
        List<Object> files = new ArrayList<>();
        if (legacy instanceof Collection) {
            for (Object file : (Collection<?>) legacy) {
                if (String.valueOf(file).contains(ROOT + FOLDER)) {
                    throw new ServiceException("att.resource.versionRequired", "Select a resource version by ID.");
                }
                files.add(file);
            }
        }
        String sql = String.valueOf(output.get("rawScript"));
        Set<Long> scriptJarIds = ScriptJarReferences.versionIds(sql);
        if (!scriptJarIds.isEmpty()) {
            Set<Long> resolvedJarIds = functions.stream().filter(item -> AttResourceSelection.DEPEND_JAR.equals(item.getRefType()))
                    .map(AttResolvedResource::getVersionId).collect(Collectors.toSet());
            if (!resolvedJarIds.containsAll(scriptJarIds)) {
                throw new ServiceException("att.resource.jarUnresolved", "The script's JAR reference could not be resolved. Save the task again.");
            }
            sql = ScriptJarReferences.strip(sql);
            output.put("rawScript", sql);
        }
        if (jars.isEmpty()) {
            return;
        }
        files.addAll(jars.values());
        output.put("resourceList", files);
        StringJoiner script = new StringJoiner("\n");
        for (AttResolvedResource function : functions) {
            if (!AttResourceSelection.FUNCTION.equals(function.getRefType())) {
                continue;
            }
            if (!function.getFunctionName().matches("[A-Za-z_][A-Za-z0-9_]*")
                    || !function.getClassName().matches(JAVA_NAME)) {
                throw new ServiceException("att.resource.invalidFunctionClass", "The registered function name or implementation class is invalid.");
            }
            script.add("CREATE TEMPORARY FUNCTION " + function.getFunctionName() + " AS '"
                    + function.getClassName() + "'" + (spark ? ";" : " LANGUAGE JAVA;"));
        }
        if (spark) {
            appendJarOptions(output, "--jars " + jars.keySet().stream().map(ResourceTaskParameters::relativePath)
                    .collect(Collectors.joining(",")));
            if (script.length() > 0) {
                output.put("rawScript", script + "\n" + sql);
            }
        } else {
            appendJarOptions(output, jars.keySet().stream().map(path -> "--jar " + relativePath(path))
                    .collect(Collectors.joining(" ")));
            if (script.length() > 0) {
                output.put("initScript", output.get("initScript") + "\n" + script);
            }
        }
    }

    private static void appendJarOptions(Map<String, Object> output, String jarOptions) {
        String options = Objects.toString(output.get("others"), "").trim();
        output.put("others", options.isEmpty() ? jarOptions : options + " " + jarOptions);
    }

    static void applyJar(Map<String, Object> input, Map<String, Object> output, boolean spark) {
        List<AttResolvedResource> files = resolved(input);
        AttResolvedResource main = files.stream().filter(item -> AttResourceSelection.MAIN_JAR.equals(item.getRefType()))
                .findFirst().orElseThrow(() -> new ServiceException("att.resource.mainJarRequired", "Select a main JAR version."));
        List<AttResolvedResource> dependencies = files.stream().filter(item -> AttResourceSelection.DEPEND_JAR.equals(item.getRefType()))
                .collect(Collectors.toList());
        Map<String, Map<String, String>> jars = resources(dependencies);
        jars.remove(main.getStoragePath());

        String mainClass = text(input, "mainClass", main.getMainClass());
        if (mainClass == null || mainClass.length() > 255 || !mainClass.matches(JAVA_NAME)) {
            throw new ServiceException("att.resource.mainClassRequired", "Enter a valid JAR main class.");
        }

        output.put("programType", "JAVA");
        output.put("userJar", true);
        output.put("mainJar", Collections.singletonMap("resourceName", schedulerPath(main)));
        output.put("mainClass", mainClass);
        output.put("mainArgs", mainArgs(input.get("mainArgs")));
        output.put("resourceList", new ArrayList<>(jars.values()));
        output.put("others", spark && !jars.isEmpty() ? "--jars " + jars.keySet().stream()
                .map(ResourceTaskParameters::relativePath).collect(Collectors.joining(",")) : "");
        String queue = text(input, "yarnQueue", "");
        if (!queue.isEmpty() && !queue.matches("[A-Za-z0-9_.-]+")) {
            throw new ServiceException("att.resource.queueInvalid", "Invalid scheduler queue name.");
        }
        output.put("yarnQueue", queue);
    }

    static String text(Map<String, Object> input, String key, String fallback) {
        Object value = input.get(key);
        return value == null || value.toString().trim().isEmpty() ? fallback : value.toString().trim();
    }

    static int positiveInt(Map<String, Object> params, String key, int fallback) {
        try {
            int value = Integer.parseInt(text(params, key, String.valueOf(fallback)));
            if (value > 0) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // 统一返回属性校验结果。
        }
        throw new ServiceException("任务属性 " + key + " 必须为正整数");
    }

    static String memory(Map<String, Object> params, String key, String fallback) {
        String size = text(params, key, fallback);
        if (!size.matches("[1-9][0-9]*[kKmMgGtT]?")) {
            throw new ServiceException("任务属性 " + key + " 的内存值不合法");
        }
        return size;
    }

    @SuppressWarnings("unchecked")
    private static List<AttResolvedResource> resolved(Map<String, Object> input) {
        return (List<AttResolvedResource>) input.getOrDefault(RESOLVED, Collections.emptyList());
    }

    private static Map<String, Map<String, String>> resources(List<AttResolvedResource> items) {
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        for (AttResolvedResource item : items) {
            relativePath(item.getStoragePath());
            result.putIfAbsent(item.getStoragePath(), Collections.singletonMap("resourceName", schedulerPath(item)));
        }
        return result;
    }

    private static String schedulerPath(AttResolvedResource resource) {
        return Objects.toString(resource.getSchedulerPath(), resource.getStoragePath());
    }

    private static String relativePath(String storagePath) {
        if (storagePath == null || !storagePath.matches(ROOT + "qdata/[1-9][0-9]*/v[1-9][0-9]*/[A-Za-z0-9_.-]+")) {
            throw new ServiceException("att.resource.invalidResourcePath", "Invalid storage path.");
        }
        return storagePath.substring(ROOT.length());
    }

    private static String mainArgs(Object value) {
        if (value == null) {
            return "";
        }
        if (!(value instanceof List)) {
            throw new ServiceException("att.resource.programArgsList", "Enter program arguments individually.");
        }
        StringJoiner args = new StringJoiner(" ");
        for (Object item : (List<?>) value) {
            if (!(item instanceof String) || item.toString().indexOf(0) >= 0) {
                throw new ServiceException("att.resource.programArgsText", "Program arguments must be text.");
            }
            args.add("'" + item.toString().replace("'", "'\"'\"'") + "'");
        }
        return args.toString();
    }
}
