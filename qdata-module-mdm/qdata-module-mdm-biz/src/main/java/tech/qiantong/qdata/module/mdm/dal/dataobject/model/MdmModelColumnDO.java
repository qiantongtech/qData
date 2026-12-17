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

package tech.qiantong.qdata.module.mdm.dal.dataobject.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.annotation.Excel;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 实体模型-字段 DO 对象 MDM_MODEL_COLUMN
 *
 * @author FXB
 * @date 2026-05-22
 */
@Data
@TableName(value = "MDM_MODEL_COLUMN")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("MDM_MODEL_COLUMN_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MdmModelColumnDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模型id
     */
    private Long modelId;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 英文名称;表字段名称
     */
    private String engName;

    /**
     * 中文名称;表字段备注
     */
    private String cnName;

    /**
     * 数据类型
     */
    private String columnType;

    /**
     * 属性长度
     */
    private Long columnLength;

    /**
     * 小数长度
     */
    private Long columnScale;

    /**
     * 默认值
     */
    private String defaultValue;

    /**
     * 是否主键;是否主键（0否，1是）
     */
    private String pkFlag;

    /**
     * 是否必填;是否必填（0否，1是）
     */
    private String nullableFlag;

    /**
     * 数据元id
     */
    private Long dataElemId;

    @TableField(exist = false)
    private String dataElemCode;
    @TableField(exist = false)
    private String dataElemName;

    /**
     * 排序
     */
    private Long sortOrder;

    /**
     * 是否使用编码规则;0否，1是
     */
    private String codeFlag;

    /**
     * 编码生成方式;1:自动生成 2:手工录入 + 唯一校验;字典：mdm_model_column_code_gen_type
     */
    private String codeGenType;

    /**
     * 编码固定前缀
     */
    private String codeFixedPrefix;

    /**
     * 编码日期段;yyyy,yyyyMM,yyyyMMdd;字典：mdm_model_column_code_date_format
     */
    private String codeDateFormat;

    /**
     * 编码流水号长度
     */
    private Long codeSerialLength;

    /**
     * 流水号重置类型;1:不重置 2:每年 3:每月  4:每日;字典：mdm_model_column_code_time
     */
    private String codeRestType;

    /**
     * 是否预置字段;0否，1是
     */
    private String presetFlag;

    /**
     * 是否有效;0：无效，1：有效
     */
    private Boolean validFlag;

    /**
     * 删除标志;1：已删除，0：未删除
     */
    @TableLogic
    private Boolean delFlag;

    /**
     * 描述
     */
    private String description;
    @TableField(exist = false)
    private String modelName;
    @TableField(exist = false)
    private String dataElemDesc;
    @TableField(exist = false)
    private String dataElemEngName;

    /**
     * 是否使用标准元数据;0否，1是
     */
    private String dataElemFlag;
}
