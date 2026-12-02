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

package tech.qiantong.qdata.module.dpp.controller.admin.etl.vo;

import com.alibaba.fastjson.JSONArray;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <P>
 * Purpose:
 * </p>
 *
 * @author: FXB
 * @create: 2024-05-24 16:01
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DppOnlDesformDataBaseRequestVO implements Serializable {

//    @ApiModelProperty(value = "Associated data source ID")
    protected Integer datasourceId;

//    @ApiModelProperty(value = "Database name")
    protected String databaseName;

//    @ApiModelProperty(value = "Database table name")
    protected String tableNames;

//    @ApiModelProperty(value = "Field")
    protected JSONArray fieldName;

//    @ApiModelProperty(value = "Unique identifier field (for update and delete)")
    protected String uniFieldName;
}
