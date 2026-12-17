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
import tech.qiantong.qdata.common.core.page.PageParam;

/**
 * 实体模型-字段 Request VO 对象 MDM_MODEL_COLUMN
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "实体模型-字段 Request VO")
@Data
public class MdmModelColumnPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
    @Schema(description = "ID", example = "")
    private Long id;
    @Schema(description = "模型id", example = "")
    private Long modelId;

    @Schema(description = "模型编码", example = "")
    private String modelCode;

    @Schema(description = "英文名称;表字段名称", example = "")
    private String engName;

    @Schema(description = "中文名称;表字段备注", example = "")
    private String cnName;

    @Schema(description = "数据类型", example = "")
    private String columnType;

    @Schema(description = "属性长度", example = "")
    private Long columnLength;

    @Schema(description = "小数长度", example = "")
    private Long columnScale;

    @Schema(description = "默认值", example = "")
    private String defaultValue;

    @Schema(description = "是否主键;是否主键", example = "")
    private String pkFlag;

    @Schema(description = "是否必填;是否必填", example = "")
    private String nullableFlag;

    @Schema(description = "数据元id", example = "")
    private Long dataElemId;

    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Schema(description = "是否使用编码规则;0否，1是", example = "")
    private String codeFlag;

    @Schema(description = "编码生成方式;1:自动生成 2:手工录入 + 唯一校验;字典：mdm_model_column_code_gen_type", example = "")
    private String codeGenType;

    @Schema(description = "编码固定前缀", example = "")
    private String codeFixedPrefix;

    @Schema(description = "编码日期段;yyyy,yyyyMM,yyyyMMdd;字典：mdm_model_column_code_date_format", example = "")
    private String codeDateFormat;

    @Schema(description = "编码流水号长度", example = "")
    private Long codeSerialLength;

    @Schema(description = "流水号重置类型;1:不重置 2:每年 3:每月  4:每日;字典：mdm_model_column_code_time", example = "")
    private String codeRestType;

    @Schema(description = "是否预置字段;0否，1是", example = "")
    private String presetFlag;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;


    @Schema(description = "描述", example = "")
    private String description;

    //元数据名称
    @Schema(description = "元数据名称", example = "")
    private String dataElemName;

}
