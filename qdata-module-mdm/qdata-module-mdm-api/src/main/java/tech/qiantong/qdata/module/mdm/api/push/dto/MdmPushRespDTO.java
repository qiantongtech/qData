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

package tech.qiantong.qdata.module.mdm.api.push.dto;

import lombok.*;

/**
 * 主数据推送 DTO 对象 MDM_PUSH
 *
 * @author FXB
 * @date 2026-05-22
 */
@Data
public class MdmPushRespDTO {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    private Long id;

    /**
     * 模型id
     */
    private Long modelId;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 名称
     */
    private String name;

    /**
     * 推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope
     */
    private String pushScope;

    /**
     * 推送模式;1:增量 2:全量;字典：dmd_push_mode
     */
    private String pushMode;

    /**
     * API路径
     */
    private String receiverUrl;

    /**
     * 请求方式;POST、PUT、GET;字典：dmd_push_http_method
     */
    private String httpMethod;

    /**
     * 超时时间;单位：秒
     */
    private Long timeOut;

    /**
     * 认证方式;1:Token
     */
    private String authType;

    /**
     * Token
     */
    private String authToken;

    /**
     * 失败自动重试;0：否，1：是
     */
    private String failRetryFlag;

    /**
     * 失败重试次数
     */
    private Long failRetryTimes;

    /**
     * 失败重试间隔;单位：分钟
     */
    private Long failRetryInterval;

    /**
     * 超出次数处理方式;1:停止任务 2:转人工;字典：dmd_push_retry_out_type
     */
    private String failRetryOutType;

    /**
     * 是否有效;0：无效，1：有效
     */
    private Boolean validFlag;

    /**
     * 删除标志;1：已删除，0：未删除
     */
    private Boolean delFlag;

    /**
     * 描述
     */
    private String description;


}
