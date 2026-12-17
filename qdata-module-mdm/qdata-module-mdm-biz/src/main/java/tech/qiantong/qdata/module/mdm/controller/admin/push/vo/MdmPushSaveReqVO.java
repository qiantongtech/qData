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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 主数据推送 创建/修改 Request VO MDM_PUSH
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "主数据推送 Response VO")
@Data
public class MdmPushSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "模型编码", example = "")
    @Size(max = 256, message = "模型编码长度不能超过256个字符")
    private String modelCode;

    @Schema(description = "名称", example = "")
    @Size(max = 256, message = "名称长度不能超过256个字符")
    private String name;

    @Schema(description = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope", example = "")
    @Size(max = 256, message = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope长度不能超过256个字符")
    private String pushScope;

    @Schema(description = "推送模式;1:增量 2:全量;字典：dmd_push_mode", example = "")
    @Size(max = 256, message = "推送模式;1:增量 2:全量;字典：dmd_push_mode长度不能超过256个字符")
    private String pushMode;

    @Schema(description = "API路径", example = "")
    @Size(max = 256, message = "API路径长度不能超过256个字符")
    private String receiverUrl;

    @Schema(description = "请求方式;POST、PUT、GET;字典：dmd_push_http_method", example = "")
    @Size(max = 256, message = "请求方式;POST、PUT、GET;字典：dmd_push_http_method长度不能超过256个字符")
    private String httpMethod;

    @Schema(description = "超时时间;单位：秒", example = "")
    private Long timeOut;

    @Schema(description = "认证方式;1:Token", example = "")
    @Size(max = 256, message = "认证方式;1:Token长度不能超过256个字符")
    private String authType;

    @Schema(description = "Token", example = "")
    @Size(max = 256, message = "Token长度不能超过256个字符")
    private String authToken;

    @Schema(description = "失败自动重试;0：否，1：是", example = "")
    @Size(max = 256, message = "失败自动重试;0：否，1：是长度不能超过256个字符")
    private String failRetryFlag;

    @Schema(description = "失败重试次数", example = "")
    private Long failRetryTimes;

    @Schema(description = "失败重试间隔;单位：分钟", example = "")
    private Long failRetryInterval;

    @Schema(description = "超出次数处理方式;1:停止任务 2:转人工;字典：dmd_push_retry_out_type", example = "")
    @Size(max = 256, message = "超出次数处理方式;1:停止任务 2:转人工;字典：dmd_push_retry_out_type长度不能超过256个字符")
    private String failRetryOutType;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;

    @Schema(description = "映射字段列表", example = "")
    private List<MdmPushColumnMappingSaveReqVO> columnList;
}
