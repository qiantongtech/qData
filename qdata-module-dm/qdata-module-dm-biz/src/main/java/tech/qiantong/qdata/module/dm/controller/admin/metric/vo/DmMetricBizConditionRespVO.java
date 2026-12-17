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

package tech.qiantong.qdata.module.dm.controller.admin.metric.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;

/**
 * 指标-业务限定 Response VO 对象 DM_METRIC_BIZ_CONDITION
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "指标-业务限定 Response VO")
@Data
public class DmMetricBizConditionRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private java.util.List<tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionLogicTreeDO> logicTreeList;
    private java.util.List<tech.qiantong.qdata.module.dm.dal.dataobject.metric.DmMetricBizConditionSegmentLogicDO> segmentLogicList;


    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "版本号")
    @Schema(description = "版本号", example = "")
    private Long version;

    @Excel(name = "中文名称")
    @Schema(description = "中文名称", example = "")
    private String name;

    @Excel(name = "英文名称")
    @Schema(description = "英文名称", example = "")
    private String engName;

    @Excel(name = "数据板块ID")
    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Excel(name = "业务板块名称")
    @Schema(description = "业务板块名称", example = "")
    private String dataSectionName;

    @Excel(name = "业务板块图标")
    @Schema(description = "业务板块图标")
    private String dataSectionIcon;

    @Excel(name = "所属主题域ID")
    @Schema(description = "所属主题域ID", example = "")
    private Long themeDomainId;

    @Excel(name = "主题域名称")
    @Schema(description = "主题域名称", example = "")
    private String themeDomainName;

    @Excel(name = "所属主题域层级编码")
    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Excel(name = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type")
    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Excel(name = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type")
    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Excel(name = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type")
    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Excel(name = "实体ID")
    @Schema(description = "实体ID", example = "")
    private Long entityId;

    @Schema(description = "业务实体名称", example = "")
    private String entityName;

    @Excel(name = "负责人ID")
    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Excel(name = "负责人名称")
    @Schema(description = "负责人名称", example = "")
    private String ownerUserName;

    @Excel(name = "联系电话")
    @Schema(description = "联系电话", example = "")
    private String ownerUserContactNumber;

    @Excel(name = "数据时效;1:天", readConverterExp = "T=+1")
    @Schema(description = "数据时效;1:天", example = "")
    private String dataTimeliness;

    @Excel(name = "逻辑模型ID")
    @Schema(description = "逻辑模型ID", example = "")
    private Long modelId;

    @Excel(name = "来源逻辑表物理表名")
    @Schema(description = "来源逻辑表物理表名", example = "")
    private String tableNameNotation;

    @Excel(name = "模型名称")
    @Schema(description = "模型名称", example = "")
    private String modelComment;

    @Excel(name = "配置方式;1：基础限定 2：组合限定")
    @Schema(description = "配置方式;1：基础限定 2：组合限定", example = "")
    private String configurationType;

    @Excel(name = "计算逻辑方式;1：全时段统一 2: 分时段配置")
    @Schema(description = "计算逻辑方式;1：全时段统一 2: 分时段配置", example = "")
    private String computationalLogicWay;

    @Excel(name = "计算逻辑;基础业务限定是才有该值")
    @Schema(description = "计算逻辑;基础业务限定是才有该值", example = "")
    private String computationalLogic;

    @Excel(name = "时间字段ID")
    @Schema(description = "时间字段ID", example = "")
    private Long dateColumnId;

    @Excel(name = "时间字段")
    @Schema(description = "时间字段", example = "")
    private String dateColumn;

    @Excel(name = "时间格式;前端直接传yyyy-MM-dd 等")
    @Schema(description = "时间格式;前端直接传yyyy-MM-dd 等", example = "")
    private String dateFormat;

    @Excel(name = "是否有效;-1:草稿，0：无效，1：有效")
    @Schema(description = "是否有效;-1:草稿，0：无效，1：有效", example = "")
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

    @Schema(description = "创建人联系方式", example = "")
    private String createUserContactNumber;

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

    @Schema(description = "修改人联系方式", example = "")
    private String updateUserContactNumber;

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

}
