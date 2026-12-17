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

import org.apache.commons.collections4.MapUtils;
import tech.qiantong.qdata.common.enums.TaskComponentTypeEnum;
import tech.qiantong.qdata.common.utils.JSONUtils;
import tech.qiantong.qdata.module.dpp.utils.ds.component.ComponentItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * <P>
 * Purpose: Development task component
 * </p>
 **/
public class SubProcessComponent implements ComponentItem {

    /**
     *
     * taskParams SUB_PROCESS (subtask, same for development tasks)
     * {
     *     "localParams": [],//default []
     *     "resourceList": [],//default []
     *     "processDefinitionCode": 135576103357024//subtask code
     * }
     * @param params
     * @return
     */
    @Override
    public Map<String, Object> parse(Map<String, Object> params) {
        Map<String, Object> taskParams = new LinkedHashMap<>();
        taskParams.put("localParams", params.getOrDefault("localParams", new ArrayList<>())); // default empty list
        taskParams.put("resourceList", params.getOrDefault("resourceList", new ArrayList<>())); // default empty list
        String processDefinitionCode = MapUtils.getString(params,"processDefinitionCode", "");
        taskParams.put("processDefinitionCode", JSONUtils.convertToLong(processDefinitionCode)); // default empty string
        return taskParams;
    }

    @Override
    public String code() {
        return TaskComponentTypeEnum.SUB_PROCESS.getCode();
    }


    /**
     * Convert string to long type
     *
     * @param processDefinitionCode string to convert
     * @return converted long value, returns -1 if conversion fails
     */
    public static long convertToLong(String processDefinitionCode) {
        if (processDefinitionCode == null || processDefinitionCode.trim().isEmpty()) {
            return -1;
        }
        try {
            return Long.parseLong(processDefinitionCode.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
