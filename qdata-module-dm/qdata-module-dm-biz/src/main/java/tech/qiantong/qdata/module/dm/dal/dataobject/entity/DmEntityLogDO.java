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

package tech.qiantong.qdata.module.dm.dal.dataobject.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * 业务实体-日志 DO 对象 DM_ENTITY_LOG
 *
 * @author liuhaoyu
 * @date 2026-10-12
 */
@Data
@TableName(value = "DM_ENTITY_LOG")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_ENTITY_LOG_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmEntityLogDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 实体ID */
    private Long entityId;

    /** 版本号 */
    private Long version;

    /** 数据板块ID */
    private Long dataSectionId;

    /** 所属数据板块当前中文名称，仅用于查询返回。 */
    @TableField(exist = false)
    private String dataSectionName;

    /** 所属主题域ID */
    private Long themeDomainId;

    /** 所属主题域当前中文名称，仅用于查询返回。 */
    @TableField(exist = false)
    private String themeDomainName;

    /** 所属主题域层级编码 */
    private String themeDomainCode;

    /** 名称 */
    private String name;

    /** 英文名称 */
    private String engName;

    /** 实体类型;1：业务对象 2：业务活动；字典：dm_entity_type */
    private String entityType;

    /** 对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type */
    private String objType;

    /** 业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type */
    private String businessType;

    /** 负责人ID */
    private Long ownerUserId;

    /** 联系电话 */
    private String ownerUserContactNumber;

    /** 继承实体id(实体id) */
    private Long parentEntityId;

    /** 关联实体ID */
    private Long relEntityId;

    /** 前序业务流程ID(实体id) */
    private Long beforeEntityId;

    /** 变更类型;1:初次新增 2:手动修改；字典：dm_update_type */
    private String updateType;

    /** 变更说明 */
    private String updateMsg;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;


}
