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

package tech.qiantong.qdata.module.mdm.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.Date;

import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 实体模型-字段 创建/修改 Request VO MDM_MODEL_COLUMN
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "实体模型-字段 Response VO")
@Data
public class MdmModelColumnSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "模型编码", example = "")
    @Size(max = 256, message = "模型编码长度不能超过256个字符")
    private String modelCode;

    @Schema(description = "英文名称;表字段名称", example = "")
    @Size(max = 256, message = "英文名称;表字段名称长度不能超过256个字符")
    private String engName;

    @Schema(description = "中文名称;表字段备注", example = "")
    @Size(max = 256, message = "中文名称;表字段备注长度不能超过256个字符")
    private String cnName;

    @Schema(description = "数据类型", example = "")
    @Size(max = 256, message = "数据类型长度不能超过256个字符")
    private String columnType;

    @Schema(description = "属性长度", example = "")
    private Long columnLength;

    @Schema(description = "小数长度", example = "")
    private Long columnScale;

    @Schema(description = "默认值", example = "")
    @Size(max = 256, message = "默认值长度不能超过256个字符")
    private String defaultValue;

    @Schema(description = "是否主键;是否主键", example = "")
    @Size(max = 256, message = "是否主键;是否主键长度不能超过256个字符")
    private String pkFlag;

    @Schema(description = "是否必填;是否必填", example = "")
    @Size(max = 256, message = "是否必填;是否必填长度不能超过256个字符")
    private String nullableFlag;

    @Schema(description = "数据元id", example = "")
    private Long dataElemId;

    @Schema(description = "是否使用标准数据元;0否，1是", example = "0")
    @Pattern(regexp = "^[01]$", message = "标准数据元状态只能为0或1")
    private String dataElemFlag;

    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Schema(description = "是否使用编码规则;0否，1是", example = "")
    @Size(max = 256, message = "是否使用编码规则;0否，1是长度不能超过256个字符")
    private String codeFlag;

    @Schema(description = "编码生成方式;1:自动生成 2:手工录入 + 唯一校验;字典：mdm_model_column_code_gen_type", example = "")
    @Size(max = 256, message = "编码生成方式;1:自动生成 2:手工录入 + 唯一校验;字典：mdm_model_column_code_gen_type长度不能超过256个字符")
    private String codeGenType;

    @Schema(description = "编码固定前缀", example = "")
    @Size(max = 256, message = "编码固定前缀长度不能超过256个字符")
    private String codeFixedPrefix;

    @Schema(description = "编码日期段;yyyy,yyyyMM,yyyyMMdd;字典：mdm_model_column_code_date_format", example = "")
    @Size(max = 256, message = "编码日期段;yyyy,yyyyMM,yyyyMMdd;字典：mdm_model_column_code_date_format长度不能超过256个字符")
    private String codeDateFormat;

    @Schema(description = "编码流水号长度", example = "")
    private Long codeSerialLength;

    @Schema(description = "流水号重置类型;1:不重置 2:每年 3:每月  4:每日;字典：mdm_model_column_code_time", example = "")
    @Size(max = 256, message = "流水号重置类型;1:不重置 2:每年 3:每月  4:每日;字典：mdm_model_column_code_time长度不能超过256个字符")
    private String codeRestType;

    @Schema(description = "是否预置字段;0否，1是", example = "")
    @Size(max = 256, message = "是否预置字段;0否，1是长度不能超过256个字符")
    private String presetFlag;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
