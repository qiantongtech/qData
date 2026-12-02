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

package tech.qiantong.qdata.module.da.api.asset.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Data Asset DTO DA_ASSET
 *
 * @author lhs
 * @date 2025-01-21
 */
@Data
public class DaAssetReqDTO {

    private static final long serialVersionUID = 1L;

    /** ID */
    private Long id;

    /** Asset Name */
    private String name;

    @Schema(description = "资产类型", example = "")
    private String type;

    /** Category Code */
    private String catCode;

    /** Datasource ID */
    private Long datasourceId;

    /** Table Name */
    private String tableName;

    /** Table Description */
    private String tableComment;

    /** Data Count */
    private Long dataCount;

    /** Field Count */
    private Long fieldCount;

    /** Source; 1: Data Discovery; 2: Data Model; */
    private String source;

    /** Status */
    private String status;

    /** Description */
    private String description;

    /** Valid Flag */
    private Boolean validFlag;

    /** Delete Flag */
    private Boolean delFlag;

    @TableField(exist = false)
    /** Model ID */
    private Long modelId;


    @Schema(description = "创建类型", example = "")
    private String createType;


}
