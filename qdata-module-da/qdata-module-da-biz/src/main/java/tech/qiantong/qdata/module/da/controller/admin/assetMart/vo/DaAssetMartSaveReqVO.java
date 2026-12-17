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

package tech.qiantong.qdata.module.da.controller.admin.assetMart.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;

/**
 * 数据资产集市 创建/修改 Request VO DA_ASSET_MART
 *
 * @author qdata
 * @date 2026-05-18
 */
@Schema(description = "数据资产集市 Response VO")
@Data
public class DaAssetMartSaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "资产展示名称", example = "")
    @Size(max = 256, message = "资产展示名称长度不能超过256个字符")
    private String name;

    @Schema(description = "类目编码", example = "")
    @Size(max = 256, message = "类目编码长度不能超过256个字符")
    private String catCode;

    @Schema(description = "资产ID", example = "")
    private Long assetId;

    @Schema(description = "文件形态;1:数据库表  2:外部API 3: 文件资源", example = "")
    @Size(max = 256, message = "文件形态;1:数据库表  2:外部API 3: 文件资源长度不能超过256个字符")
    private String martType;

    @Schema(description = "审核人ID", example = "")
    private Long contactId;

    @Schema(description = "联系电话;表注释", example = "")
    @Size(max = 256, message = "联系电话;表注释长度不能超过256个字符")
    private String contactNumber;

    @Schema(description = "状态;1:未发布 2:已发布 3:审核中 4:已退回", example = "")
    @Size(max = 256, message = "状态;1:未发布 2:已发布 3:审核中 4:已退回长度不能超过256个字符")
    private String status;

    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Schema(description = "收藏;1:未收藏 2:已收藏", example = "")
    private Long favorite;

    @Schema(description = "频率", example = "")
    @Size(max = 256, message = "频率长度不能超过256个字符")
    private String frequency;

    @Schema(description = "关联API", example = "")
    @Size(max = 256, message = "关联API长度不能超过256个字符")
    private String relatedApi;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;


}
