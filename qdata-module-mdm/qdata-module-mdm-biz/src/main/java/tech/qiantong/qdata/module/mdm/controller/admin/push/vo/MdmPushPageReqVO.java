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

package tech.qiantong.qdata.module.mdm.controller.admin.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

import java.util.Date;

/**
 * 主数据推送 Request VO 对象 MDM_PUSH
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "主数据推送 Request VO")
@Data
public class MdmPushPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "模型编码", example = "")
    private String modelCode;

    @Schema(description = "名称", example = "")
    private String name;

    @Schema(description = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope", example = "")
    private String pushScope;

    @Schema(description = "推送模式;1:增量 2:全量;字典：dmd_push_mode", example = "")
    private String pushMode;

    @Schema(description = "API路径", example = "")
    private String receiverUrl;

    @Schema(description = "请求方式;POST、PUT、GET;字典：dmd_push_http_method", example = "")
    private String httpMethod;

    @Schema(description = "超时时间;单位：秒", example = "")
    private Long timeOut;

    @Schema(description = "认证方式;1:Token", example = "")
    private String authType;

    @Schema(description = "Token", example = "")
    private String authToken;

    @Schema(description = "失败自动重试;0：否，1：是", example = "")
    private String failRetryFlag;

    @Schema(description = "失败重试次数", example = "")
    private Long failRetryTimes;

    @Schema(description = "失败重试间隔;单位：分钟", example = "")
    private Long failRetryInterval;

    @Schema(description = "超出次数处理方式;1:停止任务 2:转人工;字典：dmd_push_retry_out_type", example = "")
    private String failRetryOutType;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "描述", example = "")
    private String description;


    @Schema(description = "开始时间，格式yyyy-MM-dd", example = "")
    private Date startTime;

    @Schema(description = "结束时间，格式yyyy-MM-dd", example = "")
    private Date endTime;

    @Schema(description = "推送结果;1:推送中 2:失败 9:成功;字典：dmd_push_result", example = "")
    private String lastPushResult;
}
