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

import java.util.Objects;

/**
 * 逻辑模型 DO 对象 DM_MODEL
 *
 * @author qdata
 * @date 2026-09-11
 */
@Data
@TableName(value = "DM_MODEL")
// 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
// @KeySequence("DM_MODEL_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DmModelDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 版本号 */
    private Long version;

    /** 模型编码（逻辑表名）;表名称（不带任何拼接原始表名） */
    private String modelName;

    /** 模型名称（中文名称）;表注释/表描述 */
    private String modelComment;

    /** 数据源id */
    private Long datasourceId;

    /** 数据库类型 */
    private String dbType;

    /** 数据库名称 */
    private String dbName;

    /** 模式名;可空 */
    private String schemaName;

    /** 表类型;DIM:维度逻辑表 DWD: 事实逻辑表 DWS:汇总逻辑表（不添加字典，使用DM_DATA_LAYER 表） */
    private String tableType;

    /** 来源系统ID */
    private Long sourceSystemId;

    /** 数据板块ID */
    private Long dataSectionId;

    /** 所属主题域id */
    private Long themeDomainId;

    /** 所属主题域层级编码 */
    private String themeDomainCode;

    /** 实体类型;1：业务对象 2：业务活动；字典：dm_entity_type */
    private String entityType;

    /** 对象类型;1：普通对象 2：层级对象；字典：dm_entity_obj_type */
    private String objType;

    /** 业务类型;1：业务事件 2:业务流程；字典：dm_entity_business_type */
    private String businessType;

    /** 实体ID */
    private Long entityId;

    /** 数据时效;1:天（T+1）2：小时（T+h） 3：分钟（T+h）；字典：dm_model_data_timeliness */
    private String dataTimeliness;

    /** 表名大小写;1：大写 2：小写；字典：dm_model_table_case */
    private String tableCase;

    /** 联系人（负责人） */
    private String contact;

    /** 联系电话 */
    private String contactNumber;

    /** 表命名规范，自动拼接后的表名 */
    private String tableNameNotation;

    /** 状态;0:未发布，1:已发布 */
    private String status;

    /** 是否有效;0：无效，1：有效 */
    private Boolean validFlag;

    /** 删除标志;1：已删除，0：未删除 */
    @TableLogic
    private Boolean delFlag;

    /** 描述 */
    private String description;

    /** 标准信息登记表id */
    private Long documentId;


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        DmModelDO dmModelDO = (DmModelDO) o;
        return Objects.equals(modelName, dmModelDO.modelName) && Objects.equals(modelComment, dmModelDO.modelComment) && Objects.equals(datasourceId, dmModelDO.datasourceId) && Objects.equals(dbType, dmModelDO.dbType) && Objects.equals(dbName, dmModelDO.dbName) && Objects.equals(schemaName, dmModelDO.schemaName) && Objects.equals(tableType, dmModelDO.tableType) && Objects.equals(sourceSystemId, dmModelDO.sourceSystemId) && Objects.equals(dataSectionId, dmModelDO.dataSectionId) && Objects.equals(themeDomainId, dmModelDO.themeDomainId) && Objects.equals(themeDomainCode, dmModelDO.themeDomainCode) && Objects.equals(entityType, dmModelDO.entityType) && Objects.equals(objType, dmModelDO.objType) && Objects.equals(businessType, dmModelDO.businessType) && Objects.equals(entityId, dmModelDO.entityId) && Objects.equals(dataTimeliness, dmModelDO.dataTimeliness) && Objects.equals(tableCase, dmModelDO.tableCase) && Objects.equals(contact, dmModelDO.contact) && Objects.equals(contactNumber, dmModelDO.contactNumber) && Objects.equals(tableNameNotation, dmModelDO.tableNameNotation) && Objects.equals(status, dmModelDO.status) && Objects.equals(description, dmModelDO.description) && Objects.equals(documentId, dmModelDO.documentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(modelName, modelComment, datasourceId, dbType, dbName, schemaName, tableType, sourceSystemId, dataSectionId, themeDomainId, themeDomainCode, entityType, objType, businessType, entityId, dataTimeliness, tableCase, contact, contactNumber, tableNameNotation, status, description, documentId);
    }
}
