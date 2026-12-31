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

package tech.qiantong.qdata.module.dpp.utils;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import tech.qiantong.qdata.common.exception.ServiceException;
import tech.qiantong.qdata.module.dpp.controller.admin.etl.vo.DppEtlTaskStartReqVO;
import tech.qiantong.qdata.module.dpp.dal.dataobject.etl.DppEtlTaskDO;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.TreeSet;

/** 校验 Python 调度参数和节点引用，并转换为 DS 流程、节点和子流程参数。 */
public final class PythonScheduleParams {

    private PythonScheduleParams() {
    }

    static JSONArray declarations(String draftJson) {
        JSONObject draft = JSON.parseObject(draftJson);
        Object panel = draft.get("schedulePanel");
        if (panel == null) {
            return new JSONArray();
        }
        if (!(panel instanceof JSONObject)) {
            throw invalid();
        }
        Object rows = ((JSONObject) panel).get("scheduleParams");
        if (rows == null) {
            return new JSONArray();
        }
        if (!(rows instanceof JSONArray)) {
            throw invalid();
        }

        return (JSONArray) rows;
    }

    /** 仅允许覆盖当前上线版本明确开放的入参。未传的值由 DS 按原工作流定义解析。 */
    public static String startParams(DppEtlTaskDO task, DppEtlTaskStartReqVO request) {
        if (!TaskConverter.isPythonScript(task.getType(), task.getDraftJson())
                || request.getVersion() == null || !request.getVersion().equals(task.getVersion())) {
            throw new ServiceException("dpp.python.runVersion", "任务版本已变化，请刷新后重新运行");
        }
        return buildOverrides(task.getDraftJson(), request.getOverrides());
    }

    /** 试运行只认本次提交的参数声明，正式运行先检查已上线版本。 */
    public static String buildOverrides(String draftJson, Map<String, Object> overrides) {
        if (overrides == null) {
            throw invalid();
        }
        if (overrides.isEmpty()) {
            return null;
        }
        JSONObject values = new JSONObject();
        for (Object row : declarations(draftJson)) {
            if (!(row instanceof JSONObject)) {
                throw invalid();
            }
            JSONObject param = (JSONObject) row;
            String name = param.getString("name");
            if (!overrides.containsKey(name)) {
                continue;
            }
            Object value = overrides.get(name);
            if (!Boolean.TRUE.equals(param.get("allowOverride")) || !(value instanceof String)
                    || name == null || !name.matches("[A-Za-z_][A-Za-z0-9_]{0,63}") || values.containsKey(name)) {
                throw invalid();
            }
            // 业务日期只允许具体日期，不能借此修改调度时间或传入 DS 表达式。
            String type = param.getString("type");
            values.put(name, "bizdate".equals(name) && "BIZDATE".equals(type)
                    ? date((String) value) : defaultValue(name, type, (String) value));
        }
        if (values.size() != overrides.size()) {
            throw invalid();
        }
        return values.toJSONString();
    }

    static String globalParams(JSONArray declarations, Map<String, Object> node) {
        validateRuntime(node);
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        JSONArray properties = new JSONArray();
        for (Object row : declarations) {
            if (!(row instanceof JSONObject)) {
                throw invalid();
            }
            JSONObject param = (JSONObject) row;
            String name = param.getString("name");
            if (!(param.get("name") instanceof String) || !name.matches("[A-Za-z_][A-Za-z0-9_]{0,63}")
                    || !names.add(name) || !(param.get("value") instanceof String)
                    || !(param.get("allowOverride") instanceof Boolean)) {
                throw invalid();
            }
            String value = defaultValue(name, param.getString("type"), param.getString("value"));
            properties.add(JSONObject.of("prop", name, "direct", "IN", "type", "VARCHAR", "value", value));
        }
        // 更新时显式发送空数组，避免删除最后一项后继续使用旧定义的参数。
        return properties.toJSONString();
    }

    /** 源类型和引用名称留在节点配置中，DS 只接收标准属性及解析表达式。 */
    static JSONArray localParams(JSONArray declarations, Object rows) {
        JSONArray result = new JSONArray();
        if (rows == null) {
            return result;
        }
        if (!(rows instanceof List)) {
            throw invalidNode();
        }
        Map<String, String> schedule = new HashMap<>();
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Object row : declarations) {
            if (!(row instanceof JSONObject) || ((JSONObject) row).getString("name") == null) {
                throw invalid();
            }
            JSONObject param = (JSONObject) row;
            String name = param.getString("name");
            schedule.put(name, param.getString("type"));
            names.add(name);
        }
        for (Object row : (List<?>) rows) {
            if (!(row instanceof Map)) {
                throw invalidNode();
            }
            Map<?, ?> param = (Map<?, ?>) row;
            String name = param.get("prop") instanceof String ? (String) param.get("prop") : null;
            if (!validNodeName(name) || !names.add(name)) {
                throw invalidNode();
            }
            String direct = String.valueOf(param.get("direct"));
            String type = String.valueOf(param.get("type"));
            if (!Arrays.asList("VARCHAR", "INTEGER", "DATE").contains(type)) {
                throw invalidNode();
            }
            Object raw = param.get("value");
            String value = raw instanceof String ? (String) raw : "";
            if ("OUT".equals(direct)) {
                if ((raw != null && !"".equals(raw)) || param.containsKey("source")) {
                    throw invalidNode();
                }
            } else if ("IN".equals(direct) && raw instanceof String) {
                Object source = param.get("source");
                if (source == null || "CONSTANT".equals(source)) {
                    value = defaultValue(name, "VARCHAR".equals(type) ? "STRING" : type, value);
                } else if ("SCHEDULE".equals(source)) {
                    String reference = schedule.get(value);
                    if (reference == null || !("VARCHAR".equals(type) || type.equals(reference)
                            || ("DATE".equals(type) && "BIZDATE".equals(reference)))) {
                        throw invalidNode();
                    }
                    value = "${" + value + "}";
                } else if ("UPSTREAM".equals(source)) {
                    throw upstreamError();
                } else {
                    throw invalidNode();
                }
            } else {
                throw invalidNode();
            }
            result.add(JSONObject.of("prop", name, "direct", direct, "type", type, "value", value));
        }
        return result;
    }

    /**
     * 只在下发副本生成启动脚本。DS 仍处理原有占位符，常量按 UTF-8 编码以避开 DS 的变量和时间替换。
     * 独立源码文件保留 future 导入、行号和资源目录。execv 沿用解释器和进程，参数不经过 Shell。
     */
    static String scriptWithArgs(JSONArray declarations, String script, JSONArray localParams, Object rows, String debugId) {
        // 试运行统一使用独立源码文件。通过服务端调试 ID 识别栈帧，避免依赖 Worker 追加的文件头行数。
        if (debugId != null && !debugId.matches("[0-9a-f]{32}")) {
            throw invalidArg();
        }
        if (rows == null) {
            rows = Collections.emptyList();
        }
        if (!(rows instanceof List)) {
            throw invalidArg();
        }
        if (debugId == null && ((List<?>) rows).isEmpty()) {
            return script;
        }
        Set<String> schedule = new HashSet<>();
        for (Object item : declarations) {
            schedule.add(((JSONObject) item).getString("name"));
        }
        Set<String> inputs = new HashSet<>();
        for (Object item : localParams) {
            JSONObject param = (JSONObject) item;
            if ("IN".equals(param.getString("direct"))) {
                inputs.add(param.getString("prop"));
            }
        }
        StringJoiner args = new StringJoiner(",\n    ", "[\n    ", "\n]");
        for (Object item : (List<?>) rows) {
            if (!(item instanceof Map) || !(((Map<?, ?>) item).get("value") instanceof String)) {
                throw invalidArg();
            }
            Map<?, ?> arg = (Map<?, ?>) item;
            Object source = arg.get("source");
            String value = (String) arg.get("value");
            if ("CONSTANT".equals(source) && value.indexOf('\0') < 0) {
                String encoded = Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
                args.add("b64decode('" + encoded + "').decode('utf-8')");
            } else if (("SCHEDULE".equals(source) && schedule.contains(value))
                    || ("INPUT".equals(source) && inputs.contains(value))) {
                args.add("resolve('${" + value + "}')");
            } else {
                throw invalidArg();
            }
        }
        return "import os, re, sys, tempfile\n"
                + "from base64 import b64decode\n"
                + "def resolve(value):\n"
                + "    if not re.fullmatch(r'[A-Za-z0-9_.-]{1,128}', value):\n"
                + "        raise ValueError('Missing or invalid Python script argument')\n"
                + "    return value\n"
                + "args = " + args + "\n"
                + "with tempfile.NamedTemporaryFile(dir=os.path.dirname(os.path.abspath(__file__)), "
                + (debugId == null ? "" : "prefix='qdata_debug_" + debugId + "_', ")
                + "suffix='.py', delete=False) as script:\n"
                + "    script.write(" + JSON.toJSONString(script) + ".encode('utf-8'))\n"
                + "os.execv(sys.executable, [sys.executable, script.name] + args)\n";
    }

    private static ServiceException invalidArg() {
        return new ServiceException("dpp.python.invalidArg", "请检查脚本参数的值和引用来源");
    }

    public static ServiceException upstreamError() {
        return new ServiceException("dpp.python.upstream", "当前版本不支持跨脚本传值，请改为常量或调度参数");
    }

    private static boolean validNodeName(String name) {
        return name != null && name.matches("[A-Za-z_][A-Za-z0-9_]{0,63}")
                && !"bizdate".equalsIgnoreCase(name) && !"system".equalsIgnoreCase(name);
    }

    private static ServiceException invalidNode() {
        return new ServiceException("dpp.python.invalidNode", "请检查节点参数名称、类型、方向及引用来源");
    }

    private static String defaultValue(String name, String type, String value) {
        if ("bizdate".equals(name) && "BIZDATE".equals(type)) {
            if ("PREVIOUS_DAY".equals(value)) {
                return "${system.biz.date}";
            }
            if ("TODAY".equals(value)) {
                return "${system.biz.curdate}";
            }
            return date(value);
        }
        if ("bizdate".equalsIgnoreCase(name) || "system".equalsIgnoreCase(name)) {
            throw invalid();
        }
        // Worker 直接替换 Python 源码中的占位符，不接收任意表达式、引号或换行。
        if ("STRING".equals(type) && value.matches("[A-Za-z0-9_.-]{1,128}")) {
            return value;
        }
        if ("INTEGER".equals(type) && value.matches("-?(0|[1-9][0-9]{0,9})")) {
            try {
                return Integer.valueOf(value).toString();
            } catch (NumberFormatException ex) {
                throw invalid();
            }
        }
        if ("DATE".equals(type)) {
            return date(value);
        }
        throw invalid();
    }

    private static String date(String value) {
        if (!value.matches("[1-9][0-9]{7}")) {
            throw invalid();
        }
        try {
            LocalDate.parse(value, DateTimeFormatter.BASIC_ISO_DATE);
            return value;
        } catch (DateTimeParseException ex) {
            throw invalid();
        }
    }

    private static void validateRuntime(Map<String, Object> node) {
        if (node.containsKey("taskPriority") && !Arrays.asList("HIGHEST", "HIGH", "MEDIUM", "LOW", "LOWEST")
                .contains(node.get("taskPriority"))) {
            throw invalid();
        }
        for (String key : Arrays.asList("failRetryTimes", "failRetryInterval", "delayTime")) {
            if (node.containsKey(key)) {
                String value = String.valueOf(node.get(key));
                if (!value.matches("[0-9]{1,10}") || Long.parseLong(value) > Integer.MAX_VALUE) {
                    throw invalid();
                }
            }
        }
    }

    private static ServiceException invalid() {
        return new ServiceException("dpp.python.invalidParams", "请检查 Python 运行参数、调度参数的名称、类型和默认值");
    }
}
