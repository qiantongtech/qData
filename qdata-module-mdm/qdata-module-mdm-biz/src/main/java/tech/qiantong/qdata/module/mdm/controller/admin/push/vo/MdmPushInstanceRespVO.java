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

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.annotation.Excel;

import java.util.Date;
import java.io.Serializable;

/**
 * 主数据推送-实例 Response VO 对象 MDM_PUSH_INSTANCE
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "主数据推送-实例 Response VO")
@Data
public class MdmPushInstanceRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "推送id")
    @Schema(description = "推送id", example = "")
    private Long pushId;

    @Excel(name = "模型id")
    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Excel(name = "模型编码")
    @Schema(description = "模型编码", example = "")
    private String modelCode;

    @Excel(name = "触发类型;1:自动触发 2:手动推送 3:补推 4:重试;字典：dmd_push_trigger_type")
    @Schema(description = "触发类型;1:自动触发 2:手动推送 3:补推 4:重试;字典：dmd_push_trigger_type", example = "")
    private String triggerType;

    @Excel(name = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope")
    @Schema(description = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope", example = "")
    private String pushScope;

    @Excel(name = "推送模式;1:增量 2:全量;字典：dmd_push_mode")
    @Schema(description = "推送模式;1:增量 2:全量;字典：dmd_push_mode", example = "")
    private String pushMode;

    @Excel(name = "推送时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "推送时间", example = "")
    private Date pushTime;

    @Excel(name = "推送结果;1:推送中 2:失败 9:成功;字典：dmd_push_result")
    @Schema(description = "推送结果;1:推送中 2:失败 9:成功;字典：dmd_push_result", example = "")
    private String pushResult;

    @Excel(name = "推送数量")
    @Schema(description = "推送数量", example = "")
    private Long totalCount;

    @Excel(name = "成功数量")
    @Schema(description = "成功数量", example = "")
    private Long successCount;

    @Excel(name = "失败数量")
    @Schema(description = "失败数量", example = "")
    private Long failCount;

    @Excel(name = "失败原因")
    @Schema(description = "失败原因", example = "")
    private String failCause;

    @Excel(name = "重试次数")
    @Schema(description = "重试次数", example = "")
    private Long retryTimes;

    @Excel(name = "补推主数据id;暂无用的字段")
    @Schema(description = "补推主数据id;暂无用的字段", example = "")
    private String pushForwardDataId;

    @Excel(name = "补推说明")
    @Schema(description = "补推说明", example = "")
    private String pushForwardMsg;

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

}
