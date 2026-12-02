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

package tech.qiantong.qdata.module.ds.dal.dataobject.dto;


import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;


@Data
public class ResParam implements Serializable {

    private static final long serialVersionUID=1L;

    private String fieldId;
    /**
     * Field name
     */
    @NotBlank(message = "字段名称不能为空")
    private String fieldName;

    /**
     * Description
     */
    @NotBlank(message = "描述不能为空")
    private String fieldComment;

    /**
     * Data type
     */
    @NotBlank(message = "数据类型不能为空")
    private String dataType;

    /**
     * Time format, for example yyyy-MM-dd HH:mm:ss
     */
    private String dateFormat;

    private String exampleValue;

//    @ApiModelProperty(value = "Example value")
//    @NotBlank(message = "Example value cannot be empty")
//    private String exampleValue;

    private String fieldAliasName;

    private List<ResParam> resParamList;

}
