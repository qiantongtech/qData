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

package tech.qiantong.qdata.module.dm.controller.admin.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * 逻辑模型属性信息-日志 创建/修改 Request VO DM_MODEL_COLUMN_LOG
 *
 * @author FXB
 * @date 2026-10-12
 */
@Schema(description = "逻辑模型属性信息-日志 Response VO")
@Data
public class DmModelColumnLogSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "字段ID", example = "")
    private Long columnId;

    @Schema(description = "版本号", example = "")
    private Long version;

    @Schema(description = "逻辑模型表ID", example = "")
    private Long modelId;

    @Schema(description = "英文名称;表字段名称", example = "")
    @Size(max = 512, message = "英文名称;表字段名称长度不能超过512个字符")
    private String engName;

    @Schema(description = "中文名称;表字段备注", example = "")
    @Size(max = 512, message = "中文名称;表字段备注长度不能超过512个字符")
    private String cnName;

    @Schema(description = "数据类型", example = "")
    @Size(max = 512, message = "数据类型长度不能超过512个字符")
    private String columnType;

    @Schema(description = "属性长度", example = "")
    private Long columnLength;

    @Schema(description = "小数长度", example = "")
    private Long columnScale;

    @Schema(description = "默认值", example = "")
    @Size(max = 512, message = "默认值长度不能超过512个字符")
    private String defaultValue;

    @Schema(description = "是否主键;是否主键", example = "")
    @Size(max = 512, message = "是否主键;是否主键长度不能超过512个字符")
    private String pkFlag;

    @Schema(description = "是否必填;是否必填", example = "")
    @Size(max = 512, message = "是否必填;是否必填长度不能超过512个字符")
    private String nullableFlag;

    @Schema(description = "数据分类ID", example = "")
    private Long dataCategoryId;

    @Schema(description = "数据分级ID", example = "")
    private Long dataLevelId;

    @Schema(description = "数据元ID", example = "")
    private Long dataElemId;

    @Schema(description = "代码表ID", example = "")
    private Long dataElemCodeId;

    @Schema(description = "字段类别;维度逻辑表时：1:主键 2:属性;字典：dim_column_cat 事实逻辑表时：1:主键 2:属性 3:度量 4:事件时间;字典：dwd_column_cat 汇总逻辑表：1:粒度字段 2:派生指标 3:时间字段;字典：dws_column_cat", example = "")
    @Size(max = 512, message = "字段类别;维度逻辑表时：1:主键 2:属性;字典：dim_column_cat 事实逻辑表时：1:主键 2:属性 3:度量 4:事件时间;字典：dwd_column_cat 汇总逻辑表：1:粒度字段 2:派生指标 3:时间字段;字典：dws_column_cat 长度不能超过512个字符")
    private String columnCat;

    @Schema(description = "实体ID;该字段只有维度、事实逻辑表才有值", example = "")
    private Long entityId;

    @Schema(description = "指标ID;该字段只有汇总逻辑表才有值", example = "")
    private Long metricId;

    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Schema(description = "描述", example = "")
    @Size(max = 512, message = "描述长度不能超过512个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 512, message = "备注长度不能超过512个字符")
    private String remark;


}
