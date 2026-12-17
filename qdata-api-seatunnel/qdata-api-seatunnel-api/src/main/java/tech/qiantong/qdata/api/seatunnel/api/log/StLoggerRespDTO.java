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

package tech.qiantong.qdata.api.seatunnel.api.log;

import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

import java.util.List;

/**
 * <P>
 * 用途:logger 信息响应 DTO（GET/POST/DELETE /loggers[/:name]）
 * </p>
 *
 * @author: qData
 * @create: 2026-11-06
 **/
@Data
public class StLoggerRespDTO {

    /**
     * logger 名称
     */
    private String name;

    /**
     * 生效级别
     */
    private String level;

    /**
     * 级别来源：file / runtime-override
     */
    private String origin;

    /**
     * 配置文件中的级别（仅运行时覆盖且文件中也配置时返回）
     */
    private String fileLevel;

    /**
     * 节点地址
     */
    private String node;

    /**
     * 修改前级别
     */
    private String previousLevel;

    /**
     * 操作状态：SUCCESS / NO_OVERRIDE 等
     */
    private String status;

    /**
     * 列表接口（GET /loggers）返回的 logger 列表
     */
    private List<StLoggerRespDTO> loggers;

    /**
     * 作用域（cluster 时返回）
     */
    private String scope;

    /**
     * 集群各节点返回（scope=cluster 时返回）
     */
    private List<JSONObject> nodes;
}
