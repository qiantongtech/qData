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

package tech.qiantong.qdata.module.dm.controller.admin.recentActivity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
@Schema(description = "数据建模-最近动态创建/修改请求")
public class DmRecentActivitySaveReqVO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID，修改时必传")
    private Long id;

    @NotNull(message = "业务ID不能为空")
    @Schema(description = "业务ID")
    private Long bizId;

    @NotBlank(message = "业务类型不能为空")
    @Size(max = 10, message = "业务类型长度不能超过10个字符")
    @Schema(description = "业务类型；编码见DmRecentActivityBizType枚举")
    private String bizType;

    @NotBlank(message = "操作类型不能为空")
    @Size(max = 10, message = "操作类型长度不能超过10个字符")
    @Schema(description = "操作类型；编码见DmRecentActivityOperationType枚举")
    private String operationType;

    @NotBlank(message = "动态描述不能为空")
    @Size(max = 512, message = "动态描述长度不能超过512个字符")
    @Schema(description = "动态描述")
    private String description;

    @Schema(description = "是否有效")
    private Boolean validFlag;

    @Size(max = 512, message = "备注长度不能超过512个字符")
    @Schema(description = "备注")
    private String remark;
}
