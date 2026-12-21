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

package tech.qiantong.qdata.module.mc.dal.dataobject.tableLog;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * Metadata information - Log DO object MC_TABLE_LOG
 *
 * @author qdata
 * @date 2026-03-10
 */
@Data
@TableName(value = "MC_TABLE_LOG")
// Primary key auto-increment for Oracle, PostgreSQL, Kingbase, DB2, H2 databases. If it is a database such as MySQL, you do not need to write it.
// @KeySequence("MC_TABLE_LOG_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class McTableLogDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** Data type; Data type 1: Pre-release 2: Collection, reserved fields, not used temporarily */
    private String dataType;

    /** Collection task id; reserved field, not used temporarily */
    private Long taskId;

    /** table id */
    private Long tableId;

    /** version */
    private String version;

    /** Whether the version is finalized; 0: no, 1: yes */
    private String finalFlag;

    /** Database ID */
    private Long dbId;

    /** Data source id; redundant field */
    private Long datasourceId;

    /** Table name (table English name) */
    private String tableName;

    /** Table comment/table description (table Chinese name) */
    private String tableComment;

    /** Security level id */
    private Long safetyLevelId;

    /** Database name */
    private String dbName;

    /** Pattern name; can be empty */
    private String schemaName;

    /** Storage type */
    private String storageType;

    /** Storage size */
    private Integer storageSize;

    /** Business Responsible Person */
    private Long businessLeader;

    /** Phone number of business person in charge */
    private String businessLeaderPhone;

    /** Technical Responsible Person */
    private Long techLeader;

    /** Telephone number of technical person in charge */
    private String techLeaderPhone;

    /** Whether it is the main table; 0: no, 1: yes */
    private String masterFlag;

    /** Whether it is a temporary table; 0: no, 1: yes */
    private String tempFlag;

    /** Data quality */
    private Integer dataQuality;

    /** Change type */
    private String updateType;

    /** Change description */
    private String updateMsg;

    /** Whether it is valid; 0: invalid, 1: valid */
    private Boolean validFlag;

    /** Deletion flag; 1: deleted, 0: not deleted */
    @TableLogic
    private Boolean delFlag;

    /** Description */
    private String description;


}
