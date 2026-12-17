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

package tech.qiantong.qdata.module.dpp.utils.webserver;

import lombok.Data;

import java.util.List;

/**
 * 操作信息实体
 * @author wang
 * @date 2026/05/09
 */
@Data
public class OperationInfo {
    /**
     * 操作名称
     */
    private String name;

    /**
     * SOAP Action (仅SOAP方式)
     */
    private String soapAction;

    /**
     * HTTP Location (仅HTTP方式)
     */
    private String httpLocation;

    /**
     * 输入参数列表
     */
    private List<ParamInfo> inputParams;

    /**
     * 输出参数列表
     */
    private List<ParamInfo> outputParams;
}
