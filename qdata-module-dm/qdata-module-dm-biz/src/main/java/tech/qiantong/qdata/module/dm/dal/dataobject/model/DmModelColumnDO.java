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

package tech.qiantong.qdata.module.dm.dal.dataobject.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import java.util.List;
import java.util.Objects;

/**
 * 逻辑模型属性信息 DO 对象 DM_MODEL_COLUMN
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
@TableName(value = "DM_MODEL_COLUMN")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_MODEL_COLUMN_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmModelColumnDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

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
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long dataElemId;

    /** 代码表ID */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long dataElemCodeId;

    /** 字段类别;维度逻辑表时：1:主键 2:属性;字典：dim_column_cat
事实逻辑表时：1:主键 2:属性 3:度量 4:事件时间;字典：dwd_column_cat
汇总逻辑表：1:粒度字段 2:派生指标 3:时间字段;字典：dws_column_cat
 */
    private String columnCat;

    /** 实体ID;该字段只有维度、事实逻辑表汇总才有值 */
    private Long entityId;

    /** 指标ID;该字段只有汇总逻辑表才有值 */
    private Long metricId;

    /** 排序 */
    private Long sortOrder;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;

    @TableField(exist = false)
    /** 字段的完整关联维度列表；不传保留，空数组清空 */
    private List<DmModelColumnLogicModelRelDO> dimensionRelations;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        DmModelColumnDO that = (DmModelColumnDO) o;
        return Objects.equals(modelId, that.modelId)
                && Objects.equals(engName, that.engName)
                && Objects.equals(cnName, that.cnName)
                && Objects.equals(columnType, that.columnType)
                && Objects.equals(columnLength, that.columnLength)
                && Objects.equals(columnScale, that.columnScale)
                && Objects.equals(defaultValue, that.defaultValue)
                && Objects.equals(pkFlag, that.pkFlag)
                && Objects.equals(nullableFlag, that.nullableFlag)
                && Objects.equals(dataCategoryId, that.dataCategoryId)
                && Objects.equals(dataLevelId, that.dataLevelId)
                && Objects.equals(dataElemId, that.dataElemId)
                && Objects.equals(dataElemCodeId, that.dataElemCodeId)
                && Objects.equals(columnCat, that.columnCat)
                && Objects.equals(entityId, that.entityId)
                && Objects.equals(metricId, that.metricId)
                && Objects.equals(sortOrder, that.sortOrder)
                && Objects.equals(description, that.description)
                && Objects.equals(buildDimensionRelationsKey(), that.buildDimensionRelationsKey());
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelId, engName, cnName, columnType, columnLength, columnScale,
                defaultValue, pkFlag, nullableFlag, dataCategoryId, dataLevelId, dataElemId,
                dataElemCodeId, columnCat, entityId, metricId, sortOrder,
                description, buildDimensionRelationsKey());
    }

    /**
     * 按列表顺序拼接逻辑模型ID与角色名称，避免关联记录ID等信息影响属性变更判断。
     * equals 与 hashCode 共用此结果，确保相等对象的哈希值一致。
     */
    private String buildDimensionRelationsKey() {
        if (dimensionRelations == null) {
            return "";
        }
        StringBuilder key = new StringBuilder();
        for (DmModelColumnLogicModelRelDO relation : dimensionRelations) {
            if (relation == null) {
                key.append("null;");
                continue;
            }
            key.append(relation.getLogicModelId())
                    .append(":")
                    .append(relation.getLogicModelName())
                    .append(";");
        }
        return key.toString();
    }
}
