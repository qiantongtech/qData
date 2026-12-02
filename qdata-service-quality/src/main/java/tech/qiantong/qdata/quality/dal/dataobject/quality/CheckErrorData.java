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

package tech.qiantong.qdata.quality.dal.dataobject.quality;

import com.alibaba.fastjson2.JSONObject;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Date;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@Document("quality_error_data")
public class CheckErrorData implements Serializable {
    @Id
    private String id;

    /**
     * Report id
     */
    private String reportId;


    /**
     * Number of erroneous data
     */
    @Field("count")
    private Integer count;


    /**
     * Number of erroneous data
     */
    @Field("error_count")
    private Integer errorCount;


    /**
     * Error data json list
     */
    @Field("data_json")
    private String dataJsonStr;

    /**
     * Check time
     */
    @Field("time")
    private Date time;

    /**
     * Error data json list
     */
    @Field("json_data")
    private JSONObject jsonData;

    /**
     * Error data json list
     */
    @Field("json_data_old")
    private JSONObject jsonDataOld;
    /**
     * Error data json list
     */
    @Field("data_json_old")
    private String dataJsonStrOLd;

    /**
     * Has it been fixed? 0: No 1: Yes 2: Ignore
     */
    @Field("repair")
    private Integer repair;


    /**
     * Remarks
     */
    @Field("remark")
    private String remark;

}
