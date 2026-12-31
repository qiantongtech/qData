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

package tech.qiantong.qdata.module.att.controller.admin.schedulerTemp.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.*;

/**
 * Scheduler Temp Create/Update Request VO ATT_SCHEDULER_TEMP
 */
@Schema(description = "调度周期模板新增、修改请求 VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class AttSchedulerTempSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "调度名称", example = "")
    @NotBlank(message = "调度名称不能为空")
    @Size(max = 256, message = "调度名称长度不能超过256个字符")
    private String name;

    @Schema(description = "Cron 表达式", example = "")
    @NotBlank(message = "Cron 表达式不能为空")
    @Size(max = 128, message = "Cron 表达式长度不能超过128个字符")
    private String content;

    @Schema(description = "负责人用户ID", example = "")
    @Positive(message = "负责人用户ID必须为正数")
    private Long ownerUserId;

    @Schema(description = "联系电话", example = "")
    @Size(max = 32, message = "联系电话长度不能超过32个字符")
    private String contactNumber;

    @Schema(description = "排序", example = "")
    @NotNull(message = "排序不能为空")
    @Min(value = 0, message = "排序值不合法，请输入非负整数")
    private Integer sortOrder;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "是否有效", example = "")
    @NotNull(message = "状态不能为空")
    private Boolean validFlag;
}
