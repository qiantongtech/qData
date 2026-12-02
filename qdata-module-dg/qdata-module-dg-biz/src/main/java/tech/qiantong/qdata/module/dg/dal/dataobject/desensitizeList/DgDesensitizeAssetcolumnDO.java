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

package tech.qiantong.qdata.module.dg.dal.dataobject.desensitizeList;

import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * Desensitize List - Asset Column Relation DO entity DG_DESENSITIZE_ASSETCOLUMN
 *
 * @author qdata
 * @date 2026-04-12
 */
@Data
@TableName(value = "DG_DESENSITIZE_ASSETCOLUMN")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DG_DESENSITIZE_ASSETCOLUMN_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DgDesensitizeAssetcolumnDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** Asset ID */
    private Long assetId;

    /** Asset Name */
    @TableField(exist = false)
    private String assetName;
    /** Asset Description */
    @TableField(exist = false)
    private String assetDescription;
    /** Asset English Table Name */
    @TableField(exist = false)
    private String assetTableName;
    /** Asset Table Comment */
    @TableField(exist = false)
    private String assetTableComment;

    /** Asset Column ID */
    private Long assetcolumnId;

    /** Asset Column Name */
    @TableField(exist = false)
    private String assetcolumnName;
    /** Asset Column Description */
    @TableField(exist = false)
    private String assetcolumnComment;
    /** Data Category ID */
    private Long dataCategoryId;
    /** Data Category Name */
    @TableField(exist = false)
    private String dataCategoryName;
    /** Data Level Name */
    @TableField(exist = false)
    private String dataLevelName;
    /** Desensitize Rule Name */
    @TableField(exist = false)
    private String desensitizeRuleName;

    /** Sort Order */
    private Long sortOrder;

    /** Description */
    private String description;

    /** Valid Flag; 0: invalid, 1: valid */
    private Boolean validFlag;

    /** Delete Flag; 1: deleted, 0: not deleted */
    @TableLogic
    private Boolean delFlag;


}
