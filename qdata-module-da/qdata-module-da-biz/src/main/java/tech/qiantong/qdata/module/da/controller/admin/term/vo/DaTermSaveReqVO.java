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

package tech.qiantong.qdata.module.da.controller.admin.term.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * 术语管理 创建/修改 Request VO ATT_TAG
 *
 * @author qdata
 * @date 2025-07-11
 */
@Schema(description = "术语管理 Response VO")
@Data
public class DaTermSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "id")
    private Long id;

    @Schema(description = "名称", example = "")
    @Size(max = 256, message = "名称长度不能超过256个字符")
    private String name;

    @Schema(description = "编号", example = "")
    @Size(max = 256, message = "编号长度不能超过256个字符")
    private String code;

    @Schema(description = "租户id", example = "")
    private Long tenantId;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "类目编码", example = "")
    @Size(max = 256, message = "类目编码长度不能超过256个字符")
    private String catCode;

    @Schema(description = "类目名称", example = "")
    @Size(max = 256, message = "类目编码长度不能超过256个字符")
    private String catName;

    @Schema(description = "资产数量", example = "")
    private Long aeestCount;

    @Schema(description = "状态", example = "")
    @Size(max = 256, message = "状态长度不能超过256个字符")
    private String status;

    @Schema(description = "扩展信息别名", example = "")
    @Size(max = 256, message = "扩展信息别名长度不能超过256个字符")
    private String alias;

    @Schema(description = "近义词", example = "")
    @Size(max = 256, message = "近义词长度不能超过256个字符")
    private String nearSynonyms;

    @Schema(description = "同义词", example = "")
    @Size(max = 256, message = "同义词长度不能超过256个字符")
    private String synonyms;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;


}
