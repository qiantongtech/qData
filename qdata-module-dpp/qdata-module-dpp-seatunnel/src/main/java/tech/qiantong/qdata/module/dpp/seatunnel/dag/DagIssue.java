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

package tech.qiantong.qdata.module.dpp.seatunnel.dag;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** DAG 校验问题，包含严重程度及其在请求中的定位信息。 */
@Getter
public final class DagIssue {
    /** 稳定的问题代码，供调用方区分处理方式。 */
    private final String code;

    /** ERROR 阻止编译，WARNING 提示运行条件或静态信息不足。 */
    private final String severity;

    /** 相关节点标识；请求级或环境级问题可以为空。 */
    private final String nodeId;

    /** 相关连线标识；环路问题按实际环路收集，不包含其下游连线。 */
    private final List<String> edgeIds;

    /** 原始请求中的字段路径，例如 nodes[2].config 或 edges[0]。 */
    private final String fieldPath;

    /** 面向调用方的可读说明。 */
    private final String message;

    /** 创建 ERROR，并复制关联连线列表。 */
    public DagIssue(String code, String nodeId, List<String> edgeIds, String fieldPath, String message) {
        this(code, "ERROR", nodeId, edgeIds, fieldPath, message);
    }

    private DagIssue(String code, String severity, String nodeId, List<String> edgeIds, String fieldPath, String message) {
        this.code = code;
        this.severity = severity;
        this.nodeId = nodeId;
        this.edgeIds = edgeIds == null ? Collections.emptyList() : new ArrayList<>(edgeIds);
        this.fieldPath = fieldPath;
        this.message = message;
    }

    /** 创建无需关联连线的 ERROR。 */
    public static DagIssue of(String code, String nodeId, String path, String message) {
        return new DagIssue(code, nodeId, null, path, message);
    }

    /** 创建不阻止静态编译的 WARNING。 */
    public static DagIssue warning(String code, String nodeId, String path, String message) {
        return new DagIssue(code, "WARNING", nodeId, null, path, message);
    }
}
