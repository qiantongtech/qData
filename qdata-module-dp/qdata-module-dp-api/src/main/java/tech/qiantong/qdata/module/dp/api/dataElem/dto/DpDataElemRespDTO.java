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

package tech.qiantong.qdata.module.dp.api.dataElem.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.Set;

/**
 * Data Element DTO - DP_DATA_ELEM
 *
 * @author qdata
 * @date 2025-01-21
 */
@Data
public class DpDataElemRespDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Code */
    private String code;

    /** Name */
    private String name;

    /** English Name */
    private String engName;

    /** Category Code */
    private String catCode;

    /** Type */
    private String type;

    /** Person in Charge */
    private String personCharge;

    /** Contact Number */
    private String contactNumber;

    /** Column Type */
    private String columnType;

    /** Status */
    private String status;

    /** Description */
    private String description;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;

    @TableField(exist = false)
    private Set<Long> columnId;


    private Long documentId;
}
