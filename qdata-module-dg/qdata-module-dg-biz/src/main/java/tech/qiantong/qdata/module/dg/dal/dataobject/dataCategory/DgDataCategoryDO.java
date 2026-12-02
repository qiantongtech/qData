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

package tech.qiantong.qdata.module.dg.dal.dataobject.dataCategory;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

/**
 * Data Category DO entity DG_DATA_CATEGORY
 *
 * @author qdata
 * @date 2026-04-07
 */
@Data
@TableName(value = "DG_DATA_CATEGORY")
// Used for auto-increment primary keys in Oracle, PostgreSQL, Kingbase, DB2, H2 databases. Can be omitted for MySQL and similar databases.
// @KeySequence("DG_DATA_CATEGORY_seq")
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DgDataCategoryDO extends BaseEntity {
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Category ID
     */
    private Long catId;

    /**
     * Category Code
     */
    private String catCode;

    /**
     * Category Name
     */
    private String name;

    /** Category Short Name */
    private String shortName;

    /**
     * Data Level ID
     */
    private Long dataLevelId;

    /**
     * Task Priority; HIGHEST, HIGH, MEDIUM, LOW, LOWEST
     */
    private String priority;

    /**
     * Description
     */
    private String description;

    /**
     * Valid Flag; 0: invalid, 1: valid
     */
    private Boolean validFlag;

    /**
     * Delete Flag; 1: deleted, 0: not deleted
     */
    @TableLogic
    private Boolean delFlag;

    /**
     * Category Name
     */
    @TableField(exist = false)
    private String catName;

    /**
     * Data Level Short Name
     */
    @TableField(exist = false)
    private String dataLevelShortName;

    /**
     * Desensitization Rules Flag (0: No, 1: Yes)
     */
    @TableField(exist = false)
    private String desensitizationRulesFlag;

    @TableField(exist = false)
    @Schema(description = "Desensitization Rule ID")
    private Long desensitizationRulesId;

}
