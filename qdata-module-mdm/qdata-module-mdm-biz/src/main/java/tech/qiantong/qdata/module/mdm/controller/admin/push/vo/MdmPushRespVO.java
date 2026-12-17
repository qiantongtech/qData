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

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.annotation.Excel;

import java.util.Date;
import java.io.Serializable;
import java.util.List;

/**
 * 主数据推送 Response VO 对象 MDM_PUSH
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "主数据推送 Response VO")
@Data
public class MdmPushRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "模型id")
    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Excel(name = "模型编码")
    @Schema(description = "模型编码", example = "")
    private String modelCode;

    @Excel(name = "模型名称")
    @Schema(description = "模型名称", example = "")
    private String modelName;

    @Excel(name = "名称")
    @Schema(description = "名称", example = "")
    private String name;

    @Excel(name = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope")
    @Schema(description = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope", example = "")
    private String pushScope;

    @Excel(name = "推送模式;1:增量 2:全量;字典：dmd_push_mode")
    @Schema(description = "推送模式;1:增量 2:全量;字典：dmd_push_mode", example = "")
    private String pushMode;

    @Excel(name = "API路径")
    @Schema(description = "API路径", example = "")
    private String receiverUrl;

    @Excel(name = "请求方式;POST、PUT、GET;字典：dmd_push_http_method")
    @Schema(description = "请求方式;POST、PUT、GET;字典：dmd_push_http_method", example = "")
    private String httpMethod;

    @Excel(name = "超时时间;单位：秒")
    @Schema(description = "超时时间;单位：秒", example = "")
    private Long timeOut;

    @Excel(name = "认证方式;1:Token")
    @Schema(description = "认证方式;1:Token", example = "")
    private String authType;

    @Excel(name = "Token")
    @Schema(description = "Token", example = "")
    private String authToken;

    @Excel(name = "失败自动重试;0：否，1：是")
    @Schema(description = "失败自动重试;0：否，1：是", example = "")
    private String failRetryFlag;

    @Excel(name = "失败重试次数")
    @Schema(description = "失败重试次数", example = "")
    private Long failRetryTimes;

    @Excel(name = "失败重试间隔;单位：分钟")
    @Schema(description = "失败重试间隔;单位：分钟", example = "")
    private Long failRetryInterval;

    @Excel(name = "超出次数处理方式;1:停止任务 2:转人工;字典：dmd_push_retry_out_type")
    @Schema(description = "超出次数处理方式;1:停止任务 2:转人工;字典：dmd_push_retry_out_type", example = "")
    private String failRetryOutType;

    @Excel(name = "是否有效;0：无效，1：有效")
    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Excel(name = "删除标志;1：已删除，0：未删除")
    @Schema(description = "删除标志;1：已删除，0：未删除", example = "")
    private Boolean delFlag;

    @Excel(name = "创建人")
    @Schema(description = "创建人", example = "")
    private String createBy;

    @Excel(name = "创建人id")
    @Schema(description = "创建人id", example = "")
    private Long creatorId;

    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间", example = "")
    private Date createTime;

    @Excel(name = "更新人")
    @Schema(description = "更新人", example = "")
    private String updateBy;

    @Excel(name = "更新人id")
    @Schema(description = "更新人id", example = "")
    private Long updaterId;

    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间", example = "")
    private Date updateTime;

    @Excel(name = "描述")
    @Schema(description = "描述", example = "")
    private String description;

    @Excel(name = "备注")
    @Schema(description = "备注", example = "")
    private String remark;

    @Schema(description = "创建人手机号", example = "")
    private String createPhoneNumber;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "最后推送时间", example = "")
    private Date lastPushTime;

    @Schema(description = "最后推送数量", example = "")
    private Long lastPushTotalCount;

    @Schema(description = "最后成功数量", example = "")
    private Long lastPushSuccessCount;

    @Schema(description = "最后失败数量", example = "")
    private Long lastPushFailCount;

    @Schema(description = "最后失败原因", example = "")
    private String lastPushFailCause;

    @Schema(description = "推送结果;1:推送中 2:失败 9:成功;字典：dmd_push_result", example = "")
    private String lastPushResult;

    /**
     * 表名称
     */
    @Schema(description = "表名称", example = "")
    private String tableName;

    /**
     * 表注释
     */
    @Schema(description = "表注释", example = "")
    private String tableComment;


    @Schema(description = "映射字段列表", example = "")
    private List<MdmPushColumnMappingSaveReqVO> columnList;
}
