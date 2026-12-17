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

package tech.qiantong.qdata.module.dm.controller.admin.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.annotation.Excel;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 实体 Response VO 对象 DM_ENTITY
 *
 * @author qdata
 * @date 2026-09-11
 */
@Schema(description = "实体 Response VO")
@Data
public class DmEntityRespVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Excel(name = "ID")
    @Schema(description = "ID")
    private Long id;

    @Excel(name = "版本号")
    @Schema(description = "版本号", example = "")
    private Long version;

    @Excel(name = "数据板块ID")
    @Schema(description = "数据板块ID", example = "")
    private Long dataSectionId;

    @Excel(name = "数据板块名称")
    @Schema(description = "所属数据板块中文名称")
    private String dataSectionName;

    @Excel(name = "所属主题域ID")
    @Schema(description = "所属主题域ID", example = "")
    private Long themeDomainId;

    @Excel(name = "主题域名称")
    @Schema(description = "所属主题域中文名称")
    private String themeDomainName;

    @Excel(name = "所属主题域层级编码")
    @Schema(description = "所属主题域层级编码", example = "")
    private String themeDomainCode;

    @Excel(name = "名称")
    @Schema(description = "名称", example = "")
    private String name;

    @Excel(name = "英文名称")
    @Schema(description = "英文名称", example = "")
    private String engName;

    @Excel(name = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type")
    @Schema(description = "实体类型;1：业务对象 2：业务活动；字典：dm_entity_type", example = "")
    private String entityType;

    @Excel(name = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type")
    @Schema(description = "对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type", example = "")
    private String objType;

    @Excel(name = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type")
    @Schema(description = "业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type", example = "")
    private String businessType;

    @Excel(name = "负责人ID")
    @Schema(description = "负责人ID", example = "")
    private Long ownerUserId;

    @Schema(description = "负责人中文名称")
    private String ownerUserName;

    @Excel(name = "联系电话")
    @Schema(description = "联系电话", example = "")
    private String ownerUserContactNumber;

    @Excel(name = "继承实体id(实体id)")
    @Schema(description = "继承实体id(实体id)", example = "")
    private Long parentEntityId;

    @Excel(name = "关联实体ID")
    @Schema(description = "关联实体ID", example = "")
    private Long relEntityId;

    @Excel(name = "前序业务流程ID(实体id)")
    @Schema(description = "前序业务流程ID(实体id)", example = "")
    private Long beforeEntityId;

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

    // ====================== 多选关系配置（从三张 REL 表补查回来） ======================

    @Schema(description = "关联实体ID列表（来自 DM_ENTITY_REL）")
    private List<Long> relEntityIds;

    @Schema(description = "指向当前实体的关联方ID，仅用于详情展示")
    private List<Long> relatedByEntityIds;

    @Schema(description = "出向及入向关联实体名称映射，仅用于详情展示")
    private java.util.Map<Long, String> relatedEntityNames;

    @Schema(description = "前序业务流程实体ID列表（来自 DM_ENTITY_PROCESS_REL，按 sortOrder 排序）")
    private List<Long> beforeEntityIds;

    @Schema(description = "流程事件实体ID列表（来自 DM_ENTITY_FLOW_EVENT_REL，按 sortOrder 排序）")
    private List<Long> flowEventIds;

    @Schema(description = "相关逻辑表数量（直接关联和汇总逻辑表统计粒度关联去重）")
    private Long relationCount;

    @Schema(description = "关系树节点唯一标识")
    private String treeKey;

    @Schema(description = "关系类型：ROOT、INHERIT、CONTAIN")
    private String relationType;

    @Schema(description = "关系树中的父实体ID")
    private Long relationParentId;

    @Schema(description = "直接继承子实体数量")
    private Integer inheritChildCount;

    @Schema(description = "直接包含事件数量")
    private Integer containChildCount;

    @Schema(description = "标签展示关系类型：CONTAIN、INHERIT，包含优先，无子节点时为空")
    private String displayRelationType;

    @Schema(description = "标签展示的直接子节点数量，仅统计展示关系类型")
    private Integer displayRelationCount;

    @Schema(description = "是否存在关系子节点")
    private Boolean hasChildren;

    @Schema(description = "关系树子节点")
    private List<DmEntityRespVO> children;

    @Schema(description = "是否已建模")
    private Boolean hasCreatedModel;

}
