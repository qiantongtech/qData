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

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 * 逻辑模型属性信息-日志 Response VO 对象 DM_MODEL_COLUMN_LOG
 *
 * @author FXB
 * @date 2026-10-12
 */
@Schema(description = "逻辑模型属性信息-日志 Response VO")
@Data
public class DmModelColumnLogRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "字段ID")
    @Schema(description = "字段ID", example = "")
    private Long columnId;

    @Excel(name = "版本号")
    @Schema(description = "版本号", example = "")
    private Long version;

    @Excel(name = "逻辑模型表ID")
    @Schema(description = "逻辑模型表ID", example = "")
    private Long modelId;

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

    @Excel(name = "数据分类ID")
    @Schema(description = "数据分类ID", example = "")
    private Long dataCategoryId;

    @Excel(name = "数据分类名称")
    @Schema(description = "数据分类名称", example = "")
    // 联表查询返回名称文本，使用字符串避免 JDBC 按数值读取时发生类型转换异常。
    private String dataCategoryName;

    @Excel(name = "数据分级ID")
    @Schema(description = "数据分级ID", example = "")
    private Long dataLevelId;

    @Excel(name = "数据分级名称")
    @Schema(description = "数据分级名称", example = "")
    private String dataLevelName;

    @Excel(name = "数据元ID")
    @Schema(description = "数据元ID", example = "")
    private Long dataElemId;

    @Excel(name = "数据元名称")
    @Schema(description = "数据元名称", example = "")
    private String dataElemName;

    @Excel(name = "代码表ID")
    @Schema(description = "代码表ID", example = "")
    private Long dataElemCodeId;

    @Excel(name = "代码表名称")
    @Schema(description = "代码表名称", example = "")
    private String dataElemCodeName;

    @Excel(name = "字段类别;维度逻辑表时：1:主键 2:属性;字典：dim_column_cat 事实逻辑表时：1:主键 2:属性 3:度量 4:事件时间;字典：dwd_column_cat 汇总逻辑表：1:粒度字段 2:派生指标 3:时间字段;字典：dws_column_cat")
    @Schema(description = "字段类别;维度逻辑表时：1:主键 2:属性;字典：dim_column_cat 事实逻辑表时：1:主键 2:属性 3:度量 4:事件时间;字典：dwd_column_cat 汇总逻辑表：1:粒度字段 2:派生指标 3:时间字段;字典：dws_column_cat", example = "")
    private String columnCat;

    @Excel(name = "实体ID;该字段只有维度、事实逻辑表才有值")
    @Schema(description = "实体ID;该字段只有维度、事实逻辑表才有值", example = "")
    private Long entityId;

    @Excel(name = "实体名称")
    @Schema(description = "实体名称", example = "")
    private String entityName;

    @Excel(name = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type")
    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Excel(name = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type")
    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Excel(name = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type")
    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Excel(name = "指标ID;该字段只有汇总逻辑表才有值")
    @Schema(description = "指标ID;该字段只有汇总逻辑表才有值", example = "")
    private Long metricId;

    @Excel(name = "指标名称;该字段只有汇总逻辑表才有值")
    @Schema(description = "指标名称;该字段只有汇总逻辑表才有值", example = "")
    private String metricName;

    @Excel(name = "排序")
    @Schema(description = "排序", example = "")
    private Long sortOrder;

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

    /** 字段的完整关联维度列表；不传保留，空数组清空 */
    private String dimensionRelations;

    /** 字段变更类型；0：无变化，1：新增，2：修改，3：删除。 */
    private String changeType;

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        DmModelColumnLogRespVO that = (DmModelColumnLogRespVO) o;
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
                && Objects.equals(dimensionRelations, that.dimensionRelations);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelId, engName, cnName, columnType, columnLength, columnScale,
                defaultValue, pkFlag, nullableFlag, dataCategoryId, dataLevelId, dataElemId,
                dataElemCodeId, columnCat, entityId, metricId, sortOrder,
                description, dimensionRelations);
    }

}
