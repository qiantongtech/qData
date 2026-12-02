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

package tech.qiantong.qdata.quality.controller.quality.vo;

import com.alibaba.fastjson2.JSONObject;
import lombok.Data;
import tech.qiantong.qdata.common.database.core.DbColumn;

import java.io.Serializable;
import java.util.List;

@Data
public class ValidationSqlResult  implements Serializable {
    private List<DbColumn> showErrorColumns;
    List<JSONObject> errorList;
    List<JSONObject> dataList;


    /**
     * Pagination parameters (optional)
     */
    private Integer pageNum;

    private Integer pageSize;



    /**
     * Offset (starting at row number), automatically calculated
     */
    private Integer offset;

    /**
     * Limit number of rows (per page size), set automatically
     */
    private Integer limit;
}
