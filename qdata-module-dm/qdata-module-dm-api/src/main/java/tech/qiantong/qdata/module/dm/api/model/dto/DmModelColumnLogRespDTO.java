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

package tech.qiantong.qdata.module.dm.api.model.dto;

import lombok.Data;

/**
 * 逻辑模型属性信息-日志 DTO 对象 DM_MODEL_COLUMN_LOG
 *
 * @author FXB
 * @date 2026-10-12
 */
@Data
public class DmModelColumnLogRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** 字段ID */
    private Long columnId;

    /** 版本号 */
    private Long version;

    /** 逻辑模型表ID */
    private Long modelId;

    /** 英文名称;表字段名称 */
    private String engName;

    /** 中文名称;表字段备注 */
    private String cnName;

    /** 数据类型 */
    private String columnType;

    /** 属性长度 */
    private Long columnLength;

    /** 小数长度 */
    private Long columnScale;

    /** 默认值 */
    private String defaultValue;

    /** 是否主键;是否主键（0否，1是） */
    private String pkFlag;

    /** 是否必填;是否必填（0否，1是） */
    private String nullableFlag;

    /** 数据分类ID */
    private Long dataCategoryId;

    /** 数据分级ID */
    private Long dataLevelId;

    /** 数据元ID */
    private Long dataElemId;

    /** 代码表ID */
    private Long dataElemCodeId;

    /** 字段类别;维度逻辑表时：1:主键 2:属性;字典：dim_column_cat
事实逻辑表时：1:主键 2:属性 3:度量 4:事件时间;字典：dwd_column_cat
汇总逻辑表：1:粒度字段 2:派生指标 3:时间字段;字典：dws_column_cat
 */
    private String columnCat;

    /** 实体ID;该字段只有维度、事实逻辑表才有值 */
    private Long entityId;

    /** 指标ID;该字段只有汇总逻辑表才有值 */
    private Long metricId;

    /** 排序 */
    private Long sortOrder;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
