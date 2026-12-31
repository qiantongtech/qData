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

package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo;

import lombok.Data;
import lombok.ToString;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Map;

/** 当前编辑内容。项目、租户、工作流及节点编码只从服务端获取。 */
@Data
@ToString(onlyExplicitlyIncluded = true)
public class PythonDebugReqVO {

    @NotBlank
    @Pattern(regexp = "[a-zA-Z0-9_-]{16,64}")
    private String requestId;

    @NotBlank
    @Size(max = 1048576)
    private String source;

    @NotNull
    private List<Map<String, Object>> scheduleParams;
    @NotNull
    private Map<String, Object> overrides;

    private String taskPriority;
    private List<Map<String, Object>> localParams;
    private List<Map<String, Object>> scriptArgs;
    private Map<String, Object> pythonEnvironment;
    private List<String> pythonResources;
    private Map<String, String> pythonRequirements;
}
