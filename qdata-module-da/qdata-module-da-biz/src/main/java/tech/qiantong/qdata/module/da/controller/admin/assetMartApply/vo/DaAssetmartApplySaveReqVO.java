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

package tech.qiantong.qdata.module.da.controller.admin.assetMartApply.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import tech.qiantong.qdata.common.core.domain.BaseEntity;

import javax.validation.constraints.Size;
import java.util.Date;

/**
 * 数据集市资产-申请 创建/修改 Request VO DA_ASSETMART_APPLY
 *
 * @author qdata
 * @date 2026-05-19
 */
@Schema(description = "数据集市资产-申请 Response VO")
@Data
public class DaAssetmartApplySaveReqVO extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "资产ID", example = "")
    private Long assetId;

    @Schema(description = "资产集市ID", example = "")
    private Long assetMartId;

    @Schema(description = "申请人ID", example = "")
    private Long applyPersonId;

    @Schema(description = "周期类型;1:长期有效   2:自定义", example = "")
    @Size(max = 256, message = "周期类型;1:长期有效   2:自定义长度不能超过256个字符")
    private String applyType;

    @Schema(description = "开始时间;开始时间", example = "")
    private Date starttime;

    @Schema(description = "结束时间;结束时间", example = "")
    private Date endtime;

    @Schema(description = "状态;1未授权 2待授权 3已通过 4已驳回 5已下架", example = "")
    @Size(max = 256, message = "状态;1未授权 2待授权 3已通过 4已驳回 5已下架长度不能超过256个字符")
    private String status;

    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Schema(description = "申请理由;1:未收藏 2:已收藏", example = "")
    @Size(max = 256, message = "申请理由;1:未收藏 2:已收藏长度不能超过256个字符")
    private String applyReason;

    @Schema(description = "审批理由", example = "")
    @Size(max = 256, message = "审批理由长度不能超过256个字符")
    private String approvalReason;

    @Schema(description = "描述", example = "")
    @Size(max = 256, message = "描述长度不能超过256个字符")
    private String description;

    @Schema(description = "备注", example = "")
    @Size(max = 256, message = "备注长度不能超过256个字符")
    private String remark;


}
