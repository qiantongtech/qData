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

import java.util.Objects;

/**
 * 实体 DO 对象 DM_ENTITY
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
@TableName(value = "DM_ENTITY")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_ENTITY_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmEntityDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 版本号 */
    private Long version;

    /** 数据板块ID */
    private Long dataSectionId;

    /** 所属数据板块中文名称，仅用于查询返回。 */
    @TableField(exist = false)
    private String dataSectionName;

    /** 所属主题域ID */
    private Long themeDomainId;

    /** 所属主题域中文名称，仅用于查询返回。 */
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

    /** 负责人中文名称，仅用于查询返回。 */
    @TableField(exist = false)
    @EqualsAndHashCode.Exclude
    private String ownerUserName;

    /** 联系电话 */
    private String ownerUserContactNumber;

    /** 继承实体id(实体id) */
    private Long parentEntityId;

    /** 关联实体ID */
    private Long relEntityId;

    /** 前序业务流程ID(实体id) */
    private Long beforeEntityId;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;

    /** 相关逻辑表数量 */
    @TableField(exist = false)
    private Long relationCount;

    /** 仅比较参与业务版本的持久化字段，ID、版本、审计信息及查询展示字段不参与判断。 */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DmEntityDO that = (DmEntityDO) o;
        return Objects.equals(dataSectionId, that.dataSectionId)
                && Objects.equals(themeDomainId, that.themeDomainId)
                && Objects.equals(themeDomainCode, that.themeDomainCode)
                && Objects.equals(name, that.name)
                && Objects.equals(engName, that.engName)
                && Objects.equals(entityType, that.entityType)
                && Objects.equals(objType, that.objType)
                && Objects.equals(businessType, that.businessType)
                && Objects.equals(ownerUserId, that.ownerUserId)
                && Objects.equals(ownerUserContactNumber, that.ownerUserContactNumber)
                && Objects.equals(parentEntityId, that.parentEntityId)
                && Objects.equals(relEntityId, that.relEntityId)
                && Objects.equals(beforeEntityId, that.beforeEntityId)
                && Objects.equals(validFlag, that.validFlag)
                && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dataSectionId, themeDomainId, themeDomainCode, name, engName,
                entityType, objType, businessType, ownerUserId, ownerUserContactNumber,
                parentEntityId, relEntityId, beforeEntityId, validFlag, description);
    }

}
