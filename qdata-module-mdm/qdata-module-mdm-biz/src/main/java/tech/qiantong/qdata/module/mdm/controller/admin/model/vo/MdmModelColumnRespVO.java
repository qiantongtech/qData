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

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import tech.qiantong.qdata.common.annotation.Excel;

import java.util.Date;
import java.io.Serializable;

/**
 * 实体模型-字段 Response VO 对象 MDM_MODEL_COLUMN
 *
 * @author FXB
 * @date 2026-05-22
 */
@Schema(description = "实体模型-字段 Response VO")
@Data
public class MdmModelColumnRespVO implements Serializable {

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

    @Excel(name = "英文名称;表字段名称")
    @Schema(description = "英文名称;表字段名称", example = "")
    private String engName;

    @Excel(name = "中文名称;表字段备注")
    @Schema(description = "中文名称;表字段备注", example = "")
    private String cnName;

    @Excel(name = "数据类型")
    @Schema(description = "数据类型", example = "")
    private String columnType;

    @Excel(name = "属性长度")
    @Schema(description = "属性长度", example = "")
    private Long columnLength;

    @Excel(name = "小数长度")
    @Schema(description = "小数长度", example = "")
    private Long columnScale;

    @Excel(name = "默认值")
    @Schema(description = "默认值", example = "")
    private String defaultValue;

    @Excel(name = "是否主键;是否主键", readConverterExp = "0=否，1是")
    @Schema(description = "是否主键;是否主键", example = "")
    private String pkFlag;

    @Excel(name = "是否必填;是否必填", readConverterExp = "0=否，1是")
    @Schema(description = "是否必填;是否必填", example = "")
    private String nullableFlag;

    @Excel(name = "数据元id")
    @Schema(description = "数据元id", example = "")
    private Long dataElemId;
    @Excel(name = "数据元编码")
    @Schema(description = "数据元编码", example = "")
    private String dataElemCode;
    @Excel(name = "数据元名称")
    @Schema(description = "数据元名称", example = "")
    private String dataElemName;

    @Excel(name = "排序")
    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Excel(name = "是否使用编码规则;0否，1是")
    @Schema(description = "是否使用编码规则;0否，1是", example = "")
    private String codeFlag;

    @Excel(name = "编码生成方式;1:自动生成 2:手工录入 + 唯一校验;字典：mdm_model_column_code_gen_type")
    @Schema(description = "编码生成方式;1:自动生成 2:手工录入 + 唯一校验;字典：mdm_model_column_code_gen_type", example = "")
    private String codeGenType;

    @Excel(name = "编码固定前缀")
    @Schema(description = "编码固定前缀", example = "")
    private String codeFixedPrefix;

    @Excel(name = "编码日期段;yyyy,yyyyMM,yyyyMMdd;字典：mdm_model_column_code_date_format")
    @Schema(description = "编码日期段;yyyy,yyyyMM,yyyyMMdd;字典：mdm_model_column_code_date_format", example = "")
    private String codeDateFormat;

    @Excel(name = "编码流水号长度")
    @Schema(description = "编码流水号长度", example = "")
    private Long codeSerialLength;

    @Excel(name = "流水号重置类型;1:不重置 2:每年 3:每月  4:每日;字典：mdm_model_column_code_time")
    @Schema(description = "流水号重置类型;1:不重置 2:每年 3:每月  4:每日;字典：mdm_model_column_code_time", example = "")
    private String codeRestType;

    @Excel(name = "是否预置字段;0否，1是")
    @Schema(description = "是否预置字段;0否，1是", example = "")
    private String presetFlag;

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
    @Excel(name = "模型名称")
    @Schema(description = "模型名称", example = "")
    private String modelName;
    @Excel(name = "数据元描述")
    @Schema(description = "数据元描述", example = "")
    private String dataElemDesc;
    @Excel(name = "数据元英文名称")
    @Schema(description = "数据元英文名称", example = "")
    private String dataElemEngName;

    @Excel(name = "是否使用标准元数据;0否，1是")
    @Schema(description = "是否使用标准元数据;0否，1是", example = "")
    private String dataElemFlag;

}
