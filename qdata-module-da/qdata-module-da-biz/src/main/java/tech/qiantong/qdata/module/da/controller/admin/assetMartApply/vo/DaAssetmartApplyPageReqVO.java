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
import tech.qiantong.qdata.common.core.page.PageParam;

import java.util.Date;

/**
 * 数据集市资产-申请 Request VO 对象 DA_ASSETMART_APPLY
 *
 * @author qdata
 * @date 2026-05-19
 */
@Schema(description = "数据集市资产-申请 Request VO")
@Data
public class DaAssetmartApplyPageReqVO extends PageParam {

    private static final long serialVersionUID = 1L;
        @Schema(description = "ID", example = "")
        private Long id;
    @Schema(description = "资产ID", example = "")
    private Long assetId;

    @Schema(description = "资产集市ID", example = "")
    private Long assetMartId;

    @Schema(description = "申请人ID", example = "")
    private Long applyPersonId;

    @Schema(description = "周期类型;1:长期有效   2:自定义", example = "")
    private String applyType;

    @Schema(description = "开始时间;开始时间", example = "")
    private Date starttime;

    @Schema(description = "结束时间;结束时间", example = "")
    private Date endtime;

    @Schema(description = "状态;1未授权 2待授权 3已通过 4已驳回 5已下架", example = "")
    private String status;

    @Schema(description = "排序", example = "")
    private Long sortOrder;

    @Schema(description = "申请理由;1:未收藏 2:已收藏", example = "")
    private String applyReason;

    @Schema(description = "审批理由", example = "")
    private String approvalReason;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "是否有效;0：无效，1：有效", example = "")
    private Boolean validFlag;

    @Schema(description = "资产集市名称", example = "")
    private String martName;

    @Schema(description = "资产集市类目编码", example = "")
    private String catCode;

    @Schema(description = "资产集市类目类型", example = "")
    private String martType;

    @Schema(description = "资产集市类目名称", example = "")
    private String catName;

    @Schema(description = "资产集市类目频率", example = "")
    private String frequency;

}
