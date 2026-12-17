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
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 主数据推送-实例 Request VO 对象 MDM_PUSH_INSTANCE
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "主数据推送-实例 Request VO")
@Data
public class MdmPushInstancePageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "推送id", example = "")
    private Long pushId;

    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "模型编码", example = "")
    private String modelCode;

    @Schema(description = "触发类型;1:自动触发 2:手动推送 3:补推 4:重试;字典：dmd_push_trigger_type", example = "")
    private String triggerType;

    @Schema(description = "推送范围;1:启用数据 2:全部数据;字典：dmd_push_scope", example = "")
    private String pushScope;

    @Schema(description = "推送模式;1:增量 2:全量;字典：dmd_push_mode", example = "")
    private String pushMode;

    @Schema(description = "推送时间", example = "")
    private Date pushTime;

    @Schema(description = "推送结果;1:推送中 2:失败 9:成功;字典：dmd_push_result", example = "")
    private String pushResult;

    @Schema(description = "推送数量", example = "")
    private Long totalCount;

    @Schema(description = "成功数量", example = "")
    private Long successCount;

    @Schema(description = "失败数量", example = "")
    private Long failCount;

    @Schema(description = "失败原因", example = "")
    private String failCause;

    @Schema(description = "重试次数", example = "")
    private Long retryTimes;

    @Schema(description = "补推主数据id;暂无用的字段", example = "")
    private String pushForwardDataId;

    @Schema(description = "补推说明", example = "")
    private String pushForwardMsg;


    @Schema(description = "描述", example = "")
    private String description;


}
