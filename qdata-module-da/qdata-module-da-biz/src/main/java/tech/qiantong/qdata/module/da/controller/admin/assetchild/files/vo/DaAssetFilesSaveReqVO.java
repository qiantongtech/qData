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

package tech.qiantong.qdata.module.da.controller.admin.assetchild.files.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * Data Asset - File Service Create/Update Request VO DA_ASSET_FILES
 *
 * @author qdata
 * @date 2025-06-26
 */
@Schema(description = "数据资产-文件服务 Response VO")
@Data
public class DaAssetFilesSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "资产id", example = "")
    private Long assetId;
    @Schema(description = "起始列", example = "")
    private Integer startColumn;
    @Schema(description = "起始行", example = "")
    private Integer startData;

    @Schema(description = "文件名称", example = "")
    @Size(max = 256, message = "文件名称长度不能超过256个字符")
    private String name;

    @Schema(description = "文件地址", example = "")
    @Size(max = 256, message = "文件地址长度不能超过256个字符")
    private String url;

    @Schema(description = "文件类型", example = "")
    @Size(max = 256, message = "文件类型长度不能超过256个字符")
    private String type;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;


}
