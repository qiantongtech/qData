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

import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import com.alibaba.fastjson2.JSON;
import tech.qiantong.qdata.common.exception.ServiceException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <P>
 * Purpose: SHELL
 * </p>
 **/
public class ShellComponent implements ComponentItem {

    private static final int MAX_SCRIPT_LENGTH = 128 * 1024;

    @Override
    public Map<String, Object> parse(Map<String, Object> params) {
        String script = String.valueOf(params.getOrDefault("rawScript", ""));
        if (script.trim().isEmpty() || script.length() > MAX_SCRIPT_LENGTH || script.indexOf(0) >= 0) {
            throw new ServiceException("dpp.shell.scriptInvalid", "The Shell script is empty, too long, or contains a null byte.");
        }
        Map<String, Object> taskParams = new LinkedHashMap<>();
        taskParams.put("localParams", params.getOrDefault("localParams", Collections.emptyList()));
        taskParams.put("resourceList", Collections.emptyList());

        // DS substitutes its placeholders in rawScript. Encode literal arguments so it
        // cannot interpret their content as scheduler parameters or as Bash code.
        StringBuilder preamble = new StringBuilder("#!/usr/bin/env bash\n");
        if (params.get("configRevision") != null) {
            preamble.append("# qData config ").append(params.get("configRevision")).append('\n');
        }
        preamble.append("export bizdate='${system.biz.date}'\n");
        Object argv = params.get("arguments");
        if (argv != null) {
            List<String> arguments = JSON.parseArray(JSON.toJSONString(argv), String.class);
            if (arguments.size() > 100) {
                throw new ServiceException("dpp.shell.argumentCount", "Shell supports up to 100 command-line arguments.");
            }
            if (!arguments.isEmpty()) {
                preamble.append("set --\n");
                for (String argument : arguments) {
                    if (argument == null || argument.indexOf(0) >= 0 || argument.length() > 4096) {
                        throw new ServiceException("dpp.shell.argumentInvalid", "A Shell command-line argument is invalid or too long.");
                    }
                    String encoded = Base64.getEncoder().encodeToString(argument.getBytes(StandardCharsets.UTF_8));
                    // read preserves trailing line breaks. EOF is expected without a NUL delimiter.
                    preamble.append("IFS= read -r -d '' _qdata_arg < <(printf '%s' '").append(encoded)
                            .append("' | base64 -d) || :\nset -- \"$@\" \"$_qdata_arg\"\n");
                }
                preamble.append("unset _qdata_arg\n");
            }
        }
        String normalized = script.replace("\r\n", "\n");
        if (normalized.startsWith("#!")) {
            int newline = normalized.indexOf('\n');
            normalized = newline < 0 ? "" : normalized.substring(newline + 1);
        }
        taskParams.put("rawScript", preamble.append(normalized).toString());
        return taskParams;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.SHELL_DEV.getCode();
    }
}
