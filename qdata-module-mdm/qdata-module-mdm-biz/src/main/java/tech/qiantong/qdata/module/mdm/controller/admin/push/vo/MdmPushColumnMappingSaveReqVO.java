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

import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 主数据推送字段映射明细 创建/修改 Request VO MDM_PUSH_COLUMN_MAPPING
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "主数据推送字段映射明细 Response VO")
@Data
public class MdmPushColumnMappingSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "推送id", example = "")
    private Long pushId;

    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "模型编码", example = "")
    @Size(max = 256, message = "模型编码长度不能超过256个字符")
    private String modelCode;

    @Schema(description = "实体模型字段id", example = "")
    private Long columnId;

    @Schema(description = "qData 字段名", example = "")
    @Size(max = 256, message = "qData 字段名长度不能超过256个字符")
    private String sourceColumn;

    @Schema(description = "下游字段名", example = "")
    @Size(max = 256, message = "下游字段名长度不能超过256个字符")
    private String targetColumn;

    @Schema(description = "转换规则;1:原值 2：标准字典转换;字典：mdm_push_column_mapping_transform_rule", example = "")
    @Size(max = 256, message = "转换规则;1:原值 2：标准字典转换;字典：mdm_push_column_mapping_transform_rule长度不能超过256个字符")
    private String transformRule;

    @Schema(description = "默认值", example = "")
    @Size(max = 256, message = "默认值长度不能超过256个字符")
    private String defaultValue;

    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Schema(description = "是否推送;0：否，1：是", example = "")
    @Size(max = 256, message = "是否推送;0：否，1：是长度不能超过256个字符")
    private String pushFlag;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;


}
